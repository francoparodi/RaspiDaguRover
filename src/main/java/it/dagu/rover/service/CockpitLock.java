package it.dagu.rover.service;

import java.util.Objects;
import java.util.Optional;
import javax.enterprise.context.ApplicationScoped;

/**
 * Makes sure only one pilot at a time drives the rover.
 *
 * <p>The lock is held by user name, so the same user can log in again from another device. The
 * administrator can always take the lock over, which sends the current pilot back to the login page
 * at the next poll.
 */
@ApplicationScoped
public class CockpitLock {

    private String owner;

    /**
     * Acquires the lock for {@code user}.
     *
     * @param force take the lock even if another user holds it
     * @return whether {@code user} now holds the lock
     */
    public synchronized boolean acquire(String user, boolean force) {
        Objects.requireNonNull(user, "user");
        if (owner == null || owner.equals(user) || force) {
            owner = user;
            return true;
        }
        return false;
    }

    /** Releases the lock if {@code user} holds it. */
    public synchronized void release(String user) {
        if (owner != null && owner.equals(user)) {
            owner = null;
        }
    }

    public synchronized boolean isHeldBy(String user) {
        return owner != null && owner.equals(user);
    }

    public synchronized Optional<String> owner() {
        return Optional.ofNullable(owner);
    }
}
