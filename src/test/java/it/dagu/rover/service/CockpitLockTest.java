package it.dagu.rover.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class CockpitLockTest {

    private final CockpitLock lock = new CockpitLock();

    @Test
    void firstUserGetsTheLock() {
        assertTrue(lock.acquire("pi", false));
        assertTrue(lock.isHeldBy("pi"));
        assertEquals(Optional.of("pi"), lock.owner());
    }

    @Test
    void otherUsersAreRejectedUnlessForced() {
        lock.acquire("pi", false);
        assertFalse(lock.acquire("pi2", false));
        assertTrue(lock.acquire("admin", true));
        assertFalse(lock.isHeldBy("pi"));
    }

    @Test
    void sameUserCanAcquireAgain() {
        lock.acquire("pi", false);
        assertTrue(lock.acquire("pi", false));
    }

    @Test
    void userNamesAreComparedExactly() {
        lock.acquire("pi2", false);
        assertFalse(lock.isHeldBy("pi"));
    }

    @Test
    void onlyTheOwnerCanRelease() {
        lock.acquire("pi", false);
        lock.release("pi2");
        assertTrue(lock.isHeldBy("pi"));
        lock.release("pi");
        assertEquals(Optional.empty(), lock.owner());
        assertTrue(lock.acquire("pi2", false));
    }
}
