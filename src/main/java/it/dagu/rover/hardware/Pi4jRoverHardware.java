package it.dagu.rover.hardware;

import com.pi4j.io.gpio.GpioController;
import com.pi4j.io.gpio.GpioFactory;
import com.pi4j.io.gpio.GpioPinDigitalOutput;
import com.pi4j.io.gpio.Pin;
import com.pi4j.io.gpio.PinState;
import com.pi4j.io.gpio.RaspiPin;
import com.pi4j.wiringpi.Gpio;
import com.pi4j.wiringpi.SoftPwm;
import java.io.Serializable;
import java.util.logging.Logger;

/**
 * Rover hardware driven through Pi4J (WiringPi numbering).
 *
 * <p>Pin mapping, see {@code docs/img/connection_schema.svg}:
 *
 * <pre>
 * function             WiringPi  BCM  physical
 * DIR left front           4      23     16
 * DIR left rear            5      24     18
 * DIR right front          0      17     11
 * DIR right rear           2      27     13
 * PWM left (CH2 + CH4)     3      22     15
 * PWM right (CH1 + CH3)    1      18     12
 * lamp relay               6      25     22
 * </pre>
 *
 * Front and rear motors of a side face opposite directions, so "forward" drives the front DIR line
 * high and the rear one low. Speed uses WiringPi software PWM with a range of 0-100.
 */
public class Pi4jRoverHardware implements RoverHardware, Serializable {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(Pi4jRoverHardware.class.getName());

    private static final int PWM_LEFT = 3;
    private static final int PWM_RIGHT = 1;
    private static final int PWM_RANGE = 100;
    private static final long LAMP_PULSE_MILLIS = 500;

    // GPIO handles cannot be serialized; they are re-created by start().
    private transient GpioController gpio;
    private transient GpioPinDigitalOutput leftFront;
    private transient GpioPinDigitalOutput leftRear;
    private transient GpioPinDigitalOutput rightFront;
    private transient GpioPinDigitalOutput rightRear;
    private transient GpioPinDigitalOutput lampRelay;

    @Override
    public void start() {
        gpio = GpioFactory.getInstance();
        Gpio.wiringPiSetup();
        leftFront = output(RaspiPin.GPIO_04, PinState.HIGH);
        leftRear = output(RaspiPin.GPIO_05, PinState.LOW);
        rightFront = output(RaspiPin.GPIO_00, PinState.HIGH);
        rightRear = output(RaspiPin.GPIO_02, PinState.LOW);
        lampRelay = output(RaspiPin.GPIO_06, PinState.LOW);
        SoftPwm.softPwmCreate(PWM_LEFT, 0, PWM_RANGE);
        SoftPwm.softPwmCreate(PWM_RIGHT, 0, PWM_RANGE);
        LOG.info("GPIO initialised, engines on");
    }

    @Override
    public void setLeftSpeed(int speed) {
        SoftPwm.softPwmWrite(PWM_LEFT, speed);
    }

    @Override
    public void setRightSpeed(int speed) {
        SoftPwm.softPwmWrite(PWM_RIGHT, speed);
    }

    @Override
    public void setLeftForward(boolean forward) {
        setDirection(leftFront, leftRear, forward);
    }

    @Override
    public void setRightForward(boolean forward) {
        setDirection(rightFront, rightRear, forward);
    }

    @Override
    public void toggleLamp() {
        lampRelay.high();
        try {
            Thread.sleep(LAMP_PULSE_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            lampRelay.low();
        }
    }

    @Override
    public synchronized void shutdown() {
        if (gpio == null) {
            return;
        }
        SoftPwm.softPwmWrite(PWM_LEFT, 0);
        SoftPwm.softPwmWrite(PWM_RIGHT, 0);
        gpio.shutdown();
        gpio.unprovisionPin(leftFront, leftRear, rightFront, rightRear, lampRelay);
        gpio = null;
        LOG.info("GPIO released, engines off");
    }

    private GpioPinDigitalOutput output(Pin pin, PinState initial) {
        return gpio.provisionDigitalOutputPin(pin, initial);
    }

    private static void setDirection(
            GpioPinDigitalOutput front, GpioPinDigitalOutput rear, boolean forward) {
        front.setState(forward);
        rear.setState(!forward);
    }
}
