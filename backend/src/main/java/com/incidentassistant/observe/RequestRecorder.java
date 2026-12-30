package com.incidentassistant.observe;

import com.incidentassistant.ai.AiCall;
import com.incidentassistant.ai.AiCallListener;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Writes down each request with the AI calls that it caused. If that fails, the chat goes on. */
@Component
public class RequestRecorder implements AiCallListener {
    private static final Logger LOG = LoggerFactory.getLogger(RequestRecorder.class);
    /** The AI calls of the request that runs in this thread. */
    private static final ScopedValue<List<AiCall>> CALLS = ScopedValue.newInstance();

    private final RequestLogRepository log;

    RequestRecorder(RequestLogRepository log) {
        this.log = log;
    }

    /** asked: what is known before the work, in case it fails. describe: what is written down when it succeeds. */
    public <T> T record(Asked asked, Supplier<T> work, Function<T, Answered> describe) {
        List<AiCall> calls = new ArrayList<>();
        long start = System.nanoTime();
        try {
            T result = ScopedValue.where(CALLS, calls).call(work::get);
            save(() -> log.save(asked, describe.apply(result), calls, millisSince(start)));
            return result;
        } catch (RuntimeException e) {
            save(() -> log.saveFailure(asked, e.getClass().getSimpleName(), calls, millisSince(start)));
            throw e;
        }
    }

    @Override
    public void on(AiCall call) {
        if (CALLS.isBound()) CALLS.get().add(call);
        // In a thread of its own: this one may be inside a transaction that must not fail because of the log
        else Thread.startVirtualThread(() -> save(() -> log.saveBackgroundCall(call)));
    }

    private static void save(Runnable write) {
        try {
            write.run();
        } catch (RuntimeException e) {
            LOG.warn("Request could not be logged: {}", e.getClass().getSimpleName());
        }
    }

    private static int millisSince(long start) {
        return (int) ((System.nanoTime() - start) / 1_000_000);
    }
}
