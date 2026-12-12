package it.dagu.rover.model;

import java.io.Serializable;

/**
 * Speed and direction of the two sides of the rover.
 *
 * <p>The rover is skid-steered: the two left motors and the two right motors are driven together,
 * each side with its own speed (a PWM duty cycle in percent) and direction. This class contains
 * only the driving rules, so it can be unit tested without hardware; {@code DaguController} applies
 * the resulting state to the motors.
 */
public class Engines implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int MIN_SPEED = 0;

    private final int maxSpeed;
    private final int step;
    private final int steeringDelta;

    private int left = MIN_SPEED;
    private int right = MIN_SPEED;
    private boolean leftForward = true;
    private boolean rightForward = true;

    /**
     * @param maxSpeed highest speed allowed, in percent
     * @param step speed change of a single increase or decrease, in percent
     * @param steeringDelta speed difference between the two sides while steering, in percent
     */
    public Engines(int maxSpeed, int step, int steeringDelta) {
        if (maxSpeed <= MIN_SPEED || maxSpeed > 100) {
            throw new IllegalArgumentException("maxSpeed must be in 1..100, got " + maxSpeed);
        }
        if (step <= 0 || steeringDelta < 0) {
            throw new IllegalArgumentException("step must be positive, steeringDelta not negative");
        }
        this.maxSpeed = maxSpeed;
        this.step = step;
        this.steeringDelta = steeringDelta;
    }

    /** Increases the speed of both sides by one step. */
    public void increase() {
        left = clamp(left + step);
        right = clamp(right + step);
    }

    /** Decreases the speed of both sides by one step. */
    public void decrease() {
        left = clamp(left - step);
        right = clamp(right - step);
    }

    /** Turns left by slowing down the left side. */
    public void steerLeft() {
        left = steer(left, right);
    }

    /** Turns right by slowing down the right side. */
    public void steerRight() {
        right = steer(right, left);
    }

    /** Goes straight again: the slower side catches up with the faster one. */
    public void straighten() {
        int speed = Math.max(left, right);
        left = speed;
        right = speed;
    }

    /** Inverts the direction of both sides. */
    public void reverse() {
        leftForward = !leftForward;
        rightForward = !rightForward;
    }

    public void stop() {
        left = MIN_SPEED;
        right = MIN_SPEED;
    }

    /** Stops and restores the forward direction, as when the engines are switched on. */
    public void reset() {
        stop();
        leftForward = true;
        rightForward = true;
    }

    /**
     * Speed of the side being slowed down to steer: {@code steeringDelta} below the other side when
     * that one is faster, otherwise one step below the current speed.
     */
    private int steer(int slowed, int other) {
        if (slowed - steeringDelta <= MIN_SPEED) {
            return MIN_SPEED;
        }
        return clamp(other > slowed ? other - steeringDelta : slowed - step);
    }

    private int clamp(int speed) {
        return Math.max(MIN_SPEED, Math.min(maxSpeed, speed));
    }

    public int getLeft() {
        return left;
    }

    public int getRight() {
        return right;
    }

    public boolean isLeftForward() {
        return leftForward;
    }

    public boolean isRightForward() {
        return rightForward;
    }

    public int getMaxSpeed() {
        return maxSpeed;
    }

    public int getStep() {
        return step;
    }

    public int getSteeringDelta() {
        return steeringDelta;
    }
}
