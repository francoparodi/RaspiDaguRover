package it.dagu.rover.hardware;

import java.io.Serializable;
import java.util.logging.Logger;

/** Stand-in used when the application does not run on a Raspberry Pi: it only logs. */
public class SimulatedRoverHardware implements RoverHardware, Serializable {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(SimulatedRoverHardware.class.getName());

    @Override
    public void start() {
        LOG.info("simulated hardware started");
    }

    @Override
    public void setLeftSpeed(int speed) {
        LOG.fine(() -> "left speed " + speed + "%");
    }

    @Override
    public void setRightSpeed(int speed) {
        LOG.fine(() -> "right speed " + speed + "%");
    }

    @Override
    public void setLeftForward(boolean forward) {
        LOG.fine(() -> "left " + (forward ? "forward" : "backward"));
    }

    @Override
    public void setRightForward(boolean forward) {
        LOG.fine(() -> "right " + (forward ? "forward" : "backward"));
    }

    @Override
    public void toggleLamp() {
        LOG.info("lamp toggled");
    }

    @Override
    public void shutdown() {
        LOG.info("simulated hardware stopped");
    }
}
