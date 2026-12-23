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

/** Fix aur purane tickets ke vaakyon ke "matlab" (numbers) banakar phrase_vectors table mein rakhta hai. */
@Component
class PhraseVectors {
    private static final int BATCH = 50;
    private static final String FIX_PHRASES =
        "select distinct p as phrase from fixes f cross join lateral unnest(f.search_phrases) p where f.status = 'APPROVED'";
    private static final String TICKETS = "select distinct clean_text as phrase from tickets";

    private final JdbcClient jdbc;
    private final MeaningEncoder encoder;
    private final AtomicBoolean encodingTickets = new AtomicBoolean();
    private volatile boolean ticketsReady;

    PhraseVectors(JdbcClient jdbc, MeaningEncoder encoder) {
        this.jdbc = jdbc;
        this.encoder = encoder;
    }

    /** Pehla sawaal dheema na ho, isliye start par hi bana lete hain. */
    @EventListener(ApplicationReadyEvent.class)
    void warmUp() {
        if (!encoder.enabled()) return;
        Thread.startVirtualThread(() -> encodeMissing(FIX_PHRASES));
        encodeTicketsInBackground();
    }

    /** Naye incidents bina restart ke search mein aayein. */
    @TransactionalEventListener
    void on(IncidentsAdded added) {
        ticketsReady = false;
        if (encoder.enabled()) encodeTicketsInBackground();
    }

    /** Fix ke vaakya zaroori hain; tickets baad mein taiyaar hon to bhi chat chalti hai. */
    boolean ready() {
        if (!encoder.enabled()) return false;
        encodeTicketsInBackground();
        return encodeMissing(FIX_PHRASES);
    }

    private void encodeTicketsInBackground() {
        if (ticketsReady || !encodingTickets.compareAndSet(false, true)) return;
        Thread.startVirtualThread(() -> {
            boolean done = false;
            ticketsReady = true; // pehle true, taaki isi beech aaye naye incidents ise wapas false kar sakein
            try {
                done = encodeMissing(TICKETS);
            } finally {
                if (!done) ticketsReady = false;
                encodingTickets.set(false);
            }
        });
    }

    /** true: sab bane hue hain. AI beech mein band ho to false. */
    private boolean encodeMissing(String source) {
        while (true) {
            List<String> missing = jdbc.sql("select phrase from (" + source + ") s where not exists "
                    + "(select 1 from phrase_vectors v where v.phrase = s.phrase and v.model = :model) limit " + BATCH)
                .param("model", encoder.modelName()).query(String.class).list();
            if (missing.isEmpty()) return true;
            var vectors = encoder.encodePhrases(missing);
            if (vectors.isEmpty()) return false;
            for (int i = 0; i < missing.size(); i++) save(missing.get(i), vectors.get().get(i));
        }
    }

    private void save(String phrase, float[] vector) {
        jdbc.sql("""
                insert into phrase_vectors(phrase, model, embedding) values (:phrase, :model, cast(:vector as vector))
                on conflict do nothing""")
            .param("phrase", phrase).param("model", encoder.modelName()).param("vector", Arrays.toString(vector)).update();
    }
}
