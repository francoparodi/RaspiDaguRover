# RaspiDaguRover

[![CI](https://github.com/francoparodi/RaspiDaguRover/actions/workflows/ci.yml/badge.svg)](https://github.com/francoparodi/RaspiDaguRover/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

A Java EE / JSF web application to drive a [Raspberry Pi](https://www.raspberrypi.com/)
rover from a phone or a browser, watching its camera.

![Dagu rover](docs/img/dagu_rover_main.jpg)

> This is the original Java version of the project; it was later rewritten in
> Python/Flask, with GPS tracking and user management, as
> [DaguRoverPi](https://github.com/francoparodi/DaguRoverPi).

| Login | Cockpit |
| --- | --- |
| ![Login](docs/img/login.png) | ![Cockpit](docs/img/cockpit.png) |

## Features

- Mobile-first cockpit (PrimeFaces Mobile): engines on/off, speed up/down,
  steer left/right, straighten, reverse, stop.
- Live camera stream (served by [Motion](https://motion-project.github.io/))
  and a toggle for the front lamp.
- **Fail-safe**: the page polls the server every few seconds; if the polls
  stop (Wi-Fi lost, browser closed) the engines are switched off.
- **Single pilot**: one user drives at a time; the `admin` user can always
  enter and take the cockpit over, sending the current pilot back to the login
  page.
- Runs off the Pi too: the GPIO layer is replaced by a simulated one, so the
  web application can be developed on any machine.

## Architecture

```text
src/main/java/it/dagu/rover/
├── controller/
│   ├── LoginController.java    login / logout, cockpit lock
│   └── DaguController.java     cockpit page: applies commands, activity log, polling
├── model/
│   ├── Engines.java            driving rules: speeds, steering, direction (pure Java)
│   └── UserLogged.java         user of the current session
├── hardware/
│   ├── RoverHardware.java      motors and lamp interface
│   ├── Pi4jRoverHardware.java  implementation over Pi4J / WiringPi
│   └── SimulatedRoverHardware.java
└── service/
    ├── Configuration.java      settings from WEB-INF/pidagurover.properties
    ├── CockpitLock.java        one pilot at a time
    ├── EngineWatchdog.java     stops the engines when polling stops
    ├── Messages.java           user notifications
    └── Network.java            private and public address lookup
src/main/webapp/                Facelets pages (login, cockpit), CSS, JS
```

The driving rules, the cockpit lock, the watchdog and the configuration parser
do not depend on JSF or on the hardware and are covered by JUnit 5 tests; the
controllers only wire them to the pages and to the GPIO.

## Hardware

| Part | Notes |
| --- | --- |
| Pololu Dagu Rover 5 chassis | 4 DC motors |
| Dagu 4-channel motor controller | one DIR line per motor, one PWM line per side |
| Raspberry Pi 3 Model B | |
| Raspberry Pi Camera v2.1 + case | streamed by Motion |
| JQC-3FF-S-Z relay module | pulses the push button of the front lamp |
| Front lamp with 3 × AAA batteries | |
| Push button | restart / shutdown, see below |
| 10000 mAh power bank | powers the Raspberry Pi |
| 7.4 V 5000 mAh LiPo battery | powers the motors |
| Two power switches, a food container as the body | |

### Wiring

![Wiring diagram](docs/img/connection_schema.svg)

The pins are defined in `Pi4jRoverHardware` (WiringPi numbering, as used by
Pi4J 1.x). The restart/shutdown button is not handled by this application: it
can be bound to a clean shutdown by the operating system, for example with
`dtoverlay=gpio-shutdown,gpio_pin=12` in `/boot/firmware/config.txt`.

<details>
<summary>Photos of the parts and of the assembled rover</summary>

| | |
| --- | --- |
| ![Chassis](docs/img/pololu_dagu_rover.jpg) | ![Motor controller](docs/img/4ch_motor_controller.jpg) |
| ![Raspberry Pi 3](docs/img/raspberry_pi_3_B.jpg) | ![Camera](docs/img/raspberry_pi_camera_v21.jpeg) |
| ![Camera case](docs/img/raspberry_pi_camera_case.jpg) | ![Relay](docs/img/raspberry_pi_relay.jpg) |
| ![Front lamp](docs/img/frontal_lamp.jpg) | ![Restart button](docs/img/raspberry_restart_button.jpg) |
| ![Power bank](docs/img/raspberry_pi_supply_battery.jpg) | ![LiPo battery](docs/img/motors_supply_battery.jpg) |
| ![Raspberry switch](docs/img/raspberry_switch.jpg) | ![Motors switch](docs/img/motors_switch.jpg) |
| ![Body](docs/img/food_tapperware.jpg) | ![Lamp](docs/img/lamp.jpg) |
| ![Lamp mounted](docs/img/lamp_tapperware.jpg) | ![Top view](docs/img/top.jpg) |

</details>

## Build

Requirements: JDK 17 or newer and Maven 3.9 (the bytecode targets Java 8, so
the WAR also runs on the Java 8 JVMs available for 32-bit Raspberry Pi OS).

```sh
mvn verify            # compile, run the tests, check formatting, build target/RaspiDaguRover.war
mvn spotless:apply    # format the code (google-java-format, AOSP style)
```

The test coverage report is written to `target/site/jacoco/index.html`.

## Configuration

Settings live in
[`src/main/webapp/WEB-INF/pidagurover.properties`](src/main/webapp/WEB-INF/pidagurover.properties):
users, speed limits and steps, polling interval and engine timeout, network
interface and camera address. **Change the default passwords** before putting
the rover on a network.

## Running

Start the camera stream (a sample configuration is in `docs/motion.conf`):

```sh
sudo apt install motion
sudo motion -c docs/motion.conf
```

Deploy the WAR on a Java EE 8 server, for example
[Payara Micro](https://www.payara.fish/) 5:

```sh
java -jar payara-micro.jar --deploy target/RaspiDaguRover.war
```

and open `http://<rover-address>:8080/RaspiDaguRover/`. GPIO access through
WiringPi requires running the server as root (or as a user in the `gpio`
group).

## Development

```sh
pip install pre-commit && pre-commit install   # whitespace and file hygiene checks
mvn verify
```

CI builds and tests the project on JDK 17 and 21 for every push and pull
request.

## License

[MIT](LICENSE) © Franco Parodi
