package it.dagu.rover.controller;

import it.dagu.rover.hardware.Pi4jRoverHardware;
import it.dagu.rover.hardware.RoverHardware;
import it.dagu.rover.hardware.SimulatedRoverHardware;
import it.dagu.rover.model.Engines;
import it.dagu.rover.model.UserLogged;
import it.dagu.rover.service.CockpitLock;
import it.dagu.rover.service.Configuration;
import it.dagu.rover.service.EngineWatchdog;
import it.dagu.rover.service.Messages;
import java.io.IOException;
import java.io.Serializable;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;

/**
 * Backing bean of the cockpit page.
 *
 * <p>The driving rules live in {@link Engines}; this class applies them to the hardware, keeps the
 * activity log shown in the page and stops the engines when the browser stops polling.
 */
@Named
@ViewScoped
public class DaguController implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(DaguController.class.getName());

    private static final String LOGIN_PAGE = "login.jsf";
    private static final int LOG_LINES = 50;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Inject private Configuration configuration;
    @Inject private CockpitLock cockpitLock;
    @Inject private Messages messages;
    @Inject private UserLogged userLogged;

    private RoverHardware hardware;
    private Engines engines;
    private transient EngineWatchdog watchdog;
    private boolean engine;
    private volatile boolean stoppedByWatchdog;
    private boolean cameraLog = true;
    private final Deque<String> log = new ArrayDeque<>();

    @PostConstruct
    void init() {
        hardware =
                configuration.isPiExists() ? new Pi4jRoverHardware() : new SimulatedRoverHardware();
        engines =
                new Engines(
                        configuration.getUpperLimitEngines(),
                        configuration.getPercentageSteps(),
                        configuration.getPercentageDeltaSteering());
    }

    @PreDestroy
    void destroy() {
        switchOff();
        if (watchdog != null) {
            watchdog.close();
        }
    }

    // --- engines on/off -----------------------------------------------------------------

    /** Switches the engines on or off (the switch at the top of the page). */
    public synchronized void engineSwitch() {
        if (engine) {
            switchOff();
            cameraLog = true;
            log("engines off.");
        } else {
            engines.reset();
            hardware.start();
            engine = true;
            stoppedByWatchdog = false;
            watchdog().kick();
            log("engines on.");
        }
    }

    private synchronized void switchOff() {
        if (engine) {
            engines.stop();
            hardware.shutdown();
            engine = false;
        }
        if (watchdog != null) {
            watchdog.disarm();
        }
    }

    private EngineWatchdog watchdog() {
        if (watchdog == null) {
            watchdog =
                    new EngineWatchdog(
                            () -> {
                                stoppedByWatchdog = true;
                                switchOff();
                            },
                            configuration.getEnginesTimeout() * 1000L);
        }
        return watchdog;
    }

    // --- driving --------------------------------------------------------------------------

    public synchronized void onAllIncrease() {
        engines.increase();
        applySpeeds("speed increased");
    }

    public synchronized void onAllDecrease() {
        engines.decrease();
        applySpeeds("speed decreased");
    }

    public synchronized void onLeftSteer() {
        engines.steerLeft();
        applySpeeds("steering left");
    }

    public synchronized void onRightSteer() {
        engines.steerRight();
        applySpeeds("steering right");
    }

    public synchronized void onStraight() {
        engines.straighten();
        applySpeeds("straight");
    }

    public synchronized void stopAll() {
        engines.stop();
        applySpeeds("stop");
    }

    public synchronized void reverseAll() {
        if (!engine) {
            return;
        }
        // Stop before reversing to protect motors and gearboxes.
        hardware.setLeftSpeed(Engines.MIN_SPEED);
        hardware.setRightSpeed(Engines.MIN_SPEED);
        engines.reverse();
        hardware.setLeftForward(engines.isLeftForward());
        hardware.setRightForward(engines.isRightForward());
        applySpeeds(engines.isLeftForward() ? "forward" : "backward");
    }

    private void applySpeeds(String action) {
        if (!engine) {
            return;
        }
        hardware.setLeftSpeed(engines.getLeft());
        hardware.setRightSpeed(engines.getRight());
        log(action + ": left " + engines.getLeft() + "%, right " + engines.getRight() + "%.");
    }

    public synchronized void onOffLight() {
        if (engine) {
            hardware.toggleLamp();
            log("lamp toggled.");
        }
    }

    // --- polling ----------------------------------------------------------------------------

    /**
     * Called by the page every {@code pollingTime} seconds: keeps the engines alive and sends the
     * pilot back to the login page if the administrator took over the cockpit.
     */
    public void onPollingTimeout() {
        if (!userLogged.isAdmin() && !cockpitLock.isHeldBy(userLogged.getName())) {
            switchOff();
            userLogged.signOut();
            messages.adminForcedUnlock();
            redirectToLogin();
            return;
        }
        if (stoppedByWatchdog) {
            stoppedByWatchdog = false;
            messages.enginesOffTimeout();
            log("engines stopped: no poll received in time.");
        }
        if (engine) {
            watchdog().kick();
        }
    }

    /** Administrator only: takes the cockpit over from the current pilot. */
    public void unlockCockpit() {
        if (userLogged.isAdmin()) {
            cockpitLock.acquire(userLogged.getName(), true);
            log("cockpit unlocked by admin.");
        }
    }

    private void redirectToLogin() {
        ExternalContext context = FacesContext.getCurrentInstance().getExternalContext();
        try {
            context.redirect(context.getRequestContextPath() + "/" + LOGIN_PAGE);
        } catch (IOException e) {
            LOG.log(Level.WARNING, "Cannot redirect to the login page", e);
        }
    }

    // --- activity log ---------------------------------------------------------------------

    private void log(String message) {
        String line = LocalTime.now().format(TIME) + " " + message;
        LOG.info(line);
        synchronized (log) {
            log.addFirst(line);
            while (log.size() > LOG_LINES) {
                log.removeLast();
            }
        }
    }

    public String getLog() {
        synchronized (log) {
            return String.join("\n", log);
        }
    }

    public void clearLog() {
        synchronized (log) {
            log.clear();
        }
    }

    /** Shows the activity log ({@code "true"}) or the camera ({@code "false"}). */
    public void cameraLog(String showLog) {
        cameraLog = Boolean.parseBoolean(showLog);
    }

    public boolean isCameraLog() {
        return cameraLog;
    }

    // --- read-only properties for the page ------------------------------------------------

    public boolean isEngine() {
        return engine;
    }

    public String getCameraUrl() {
        return configuration.getCameraUrl();
    }

    public int getUpperLimitEngines() {
        return configuration.getUpperLimitEngines();
    }

    public int getPercentageSteps() {
        return configuration.getPercentageSteps();
    }

    public int getPercentageDeltaSteering() {
        return configuration.getPercentageDeltaSteering();
    }

    public int getPollingTime() {
        return configuration.getPollingTime();
    }

    public int getEnginesTimeout() {
        return configuration.getEnginesTimeout();
    }

    public String getRaspberryPrivateIP() {
        return configuration.getInterfaceIP();
    }

    public String getRaspberryPublicIP() {
        return configuration.getPublicIP();
    }

    public String getOs() {
        return System.getProperty("os.name");
    }

    public String getArch() {
        return System.getProperty("os.arch");
    }
}
