package com.incidentassistant.matching;

import com.incidentassistant.ai.MeaningEncoder;
import com.incidentassistant.incident.IncidentsAdded;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/** Encodes the meaning of fix phrases and past tickets and keeps it in the phrase_vectors table. */
@Component
class PhraseVectors {
    private static final int BATCH = 50;
    private static final String FIX_PHRASES =
            "select distinct p as phrase from fixes f cross join lateral unnest(f.search_phrases) p "
                    + "where f.status = 'APPROVED'";
    private static final String TICKETS =
            "select clean_text as phrase from tickets union select full_text from tickets where full_text is not null";

    private final JdbcClient jdbc;
    private final MeaningEncoder encoder;
    private final FullTexts fullTexts;
    private final AtomicBoolean encodingTickets = new AtomicBoolean();
    private volatile boolean ticketsReady;

    PhraseVectors(JdbcClient jdbc, MeaningEncoder encoder, FullTexts fullTexts) {
        this.fullTexts = fullTexts;
        this.jdbc = jdbc;
        this.encoder = encoder;
    }

    /** Runs at start, so the first question is not slow. */
    @EventListener(ApplicationReadyEvent.class)
    void warmUp() {
        if (!encoder.enabled()) return;
        Thread.startVirtualThread(() -> encodeMissing(FIX_PHRASES));
        encodeTicketsInBackground();
    }

    /** Makes new incidents searchable without a restart. */
    @TransactionalEventListener
    void on(IncidentsAdded added) {
        ticketsReady = false;
        if (encoder.enabled()) encodeTicketsInBackground();
    }

    /** Fix phrases are required. The chat works even if tickets are not ready yet. */
    boolean ready() {
        if (!encoder.enabled()) return false;
        encodeTicketsInBackground();
        return encodeMissing(FIX_PHRASES);
    }

    private void encodeTicketsInBackground() {
        if (ticketsReady || !encodingTickets.compareAndSet(false, true)) return;
        Thread.startVirtualThread(() -> {
            boolean done = false;
            ticketsReady = true; // set first, so incidents that arrive meanwhile can set it back to false
            try {
                fullTexts.fillMissing();
                done = encodeMissing(TICKETS);
            } finally {
                if (!done) ticketsReady = false;
                encodingTickets.set(false);
            }
        });
    }

    /** true: all are encoded. false: the AI stopped on the way. */
    private boolean encodeMissing(String source) {
        while (true) {
            List<String> missing = jdbc.sql("select phrase from (" + source + ") s where not exists "
                            + "(select 1 from phrase_vectors v where v.phrase = s.phrase and v.model = :model) limit "
                            + BATCH)
                    .param("model", encoder.modelName())
                    .query(String.class)
                    .list();
            if (missing.isEmpty()) return true;
            var vectors = encoder.encodePhrases(missing);
            if (vectors.isEmpty()) return false;
            for (int i = 0; i < missing.size(); i++)
                save(missing.get(i), vectors.get().get(i));
        }
    }

    private void save(String phrase, float[] vector) {
        jdbc.sql("""
                insert into phrase_vectors(phrase, model, embedding) values (:phrase, :model, cast(:vector as vector))
                on conflict do nothing""")
                .param("phrase", phrase)
                .param("model", encoder.modelName())
                .param("vector", Arrays.toString(vector))
                .update();
    }
}
