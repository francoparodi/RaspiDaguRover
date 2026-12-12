package it.dagu.rover.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class EngineWatchdogTest {

    @Test
    void firesOnceAfterTheTimeout() throws InterruptedException {
        CountDownLatch fired = new CountDownLatch(1);
        EngineWatchdog watchdog = new EngineWatchdog(fired::countDown, 50);
        watchdog.kick();
        assertTrue(fired.await(2, TimeUnit.SECONDS));
        watchdog.close();
    }

    @Test
    void kicksPostponeTheTimeout() throws InterruptedException {
        AtomicInteger fired = new AtomicInteger();
        EngineWatchdog watchdog = new EngineWatchdog(fired::incrementAndGet, 200);
        for (int i = 0; i < 5; i++) {
            watchdog.kick();
            Thread.sleep(50);
        }
        assertEquals(0, fired.get());
        watchdog.close();
    }

    @Test
    void disarmPreventsFiring() throws InterruptedException {
        CountDownLatch fired = new CountDownLatch(1);
        EngineWatchdog watchdog = new EngineWatchdog(fired::countDown, 50);
        watchdog.kick();
        watchdog.disarm();
        assertFalse(fired.await(200, TimeUnit.MILLISECONDS));
        watchdog.close();
    }

    @Test
    void rejectsNonPositiveTimeouts() {
        assertThrows(IllegalArgumentException.class, () -> new EngineWatchdog(() -> {}, 0));
    }
}
