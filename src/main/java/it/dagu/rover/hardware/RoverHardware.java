package it.dagu.rover.hardware;

/**
 * Motors and front lamp of the rover.
 *
 * <p>Speeds are PWM duty cycles in percent. Implementations need not be thread-safe: they are
 * driven by a single {@code DaguController}.
 */
public interface RoverHardware {

    /** Configures the pins; the motors start stopped, moving forward. */
    void start();

    void setLeftSpeed(int speed);

    void setRightSpeed(int speed);

    void setLeftForward(boolean forward);

    void setRightForward(boolean forward);

    /** Toggles the front lamp by pulsing the relay wired to its push button. */
    void toggleLamp();

    /** Stops the motors and releases the pins; safe to call more than once. */
    void shutdown();
}
