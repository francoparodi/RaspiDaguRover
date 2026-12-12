package it.dagu.rover.service;

import java.util.Timer;
import java.util.TimerTask;
import java.util.logging.Logger;

/**
 * Stops the engines when the pilot's browser stops polling.
 *
 * <p>Every poll calls {@link #kick()}, which restarts the countdown; if no poll arrives within the
 * timeout (Wi-Fi lost, browser closed) {@code onTimeout} runs once.
 */
public class EngineWatchdog {

    private static final Logger LOG = Logger.getLogger(EngineWatchdog.class.getName());

    private final Runnable onTimeout;
    private final long timeoutMillis;
    private final Timer timer = new Timer("engine-watchdog", true);
    private TimerTask pending;

    public EngineWatchdog(Runnable onTimeout, long timeoutMillis) {
        if (timeoutMillis <= 0) {
            throw new IllegalArgumentException("timeout must be positive, got " + timeoutMillis);
        }
        this.onTimeout = onTimeout;
        this.timeoutMillis = timeoutMillis;
    }

    /** (Re)starts the countdown. */
    public synchronized void kick() {
        cancelPending();
        pending =
                new TimerTask() {
                    @Override
                    public void run() {
                        LOG.warning("no poll received in time, stopping the engines");
                        onTimeout.run();
                    }
                };
        timer.schedule(pending, timeoutMillis);
    }

    /** Stops the countdown without firing. */
    public synchronized void disarm() {
        cancelPending();
    }

    /** Stops the countdown and the timer thread; the watchdog cannot be used afterwards. */
    public synchronized void close() {
        cancelPending();
        timer.cancel();
    }

    private void cancelPending() {
        if (pending != null) {
            pending.cancel();
            pending = null;
        }
    }
}
