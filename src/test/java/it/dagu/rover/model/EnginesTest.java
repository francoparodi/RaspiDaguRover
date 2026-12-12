package it.dagu.rover.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EnginesTest {

    private final Engines engines = new Engines(100, 10, 50);

    private void assertSpeeds(int left, int right) {
        assertEquals(left, engines.getLeft(), "left");
        assertEquals(right, engines.getRight(), "right");
    }

    private void increase(int times) {
        for (int i = 0; i < times; i++) {
            engines.increase();
        }
    }

    @Test
    void startsStoppedGoingForward() {
        assertSpeeds(0, 0);
        assertTrue(engines.isLeftForward());
        assertTrue(engines.isRightForward());
    }

    @Test
    void increaseAndDecreaseStayWithinLimits() {
        increase(12);
        assertSpeeds(100, 100);
        for (int i = 0; i < 12; i++) {
            engines.decrease();
        }
        assertSpeeds(0, 0);
    }

    @Test
    void upperLimitIsConfigurable() {
        Engines limited = new Engines(75, 10, 50);
        for (int i = 0; i < 10; i++) {
            limited.increase();
        }
        assertEquals(75, limited.getLeft());
    }

    @Test
    void steeringSlowsDownOneSideByTheSteeringDelta() {
        increase(8);
        engines.steerLeft();
        assertSpeeds(70, 80);
        engines.steerLeft();
        assertSpeeds(30, 80);
        engines.steerLeft();
        assertSpeeds(0, 80);
    }

    @Test
    void steeringTheOtherWay() {
        increase(8);
        engines.steerRight();
        assertSpeeds(80, 70);
        engines.steerRight();
        assertSpeeds(80, 30);
    }

    @Test
    void steeringAtLowSpeedStopsTheSide() {
        increase(3);
        engines.steerLeft();
        assertSpeeds(0, 30);
    }

    @Test
    void straightenMatchesTheFasterSide() {
        increase(8);
        engines.steerLeft();
        engines.straighten();
        assertSpeeds(80, 80);
    }

    @Test
    void reverseTogglesBothSides() {
        engines.reverse();
        assertFalse(engines.isLeftForward());
        assertFalse(engines.isRightForward());
        engines.reverse();
        assertTrue(engines.isLeftForward());
    }

    @Test
    void resetStopsAndGoesForward() {
        increase(3);
        engines.reverse();
        engines.reset();
        assertSpeeds(0, 0);
        assertTrue(engines.isLeftForward());
    }

    @ParameterizedTest
    @CsvSource({"0, 10, 50", "101, 10, 50", "100, 0, 50", "100, 10, -1"})
    void rejectsInvalidSettings(int maxSpeed, int step, int delta) {
        assertThrows(IllegalArgumentException.class, () -> new Engines(maxSpeed, step, delta));
    }
}
