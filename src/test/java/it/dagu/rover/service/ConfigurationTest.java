package it.dagu.rover.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.StringReader;
import java.util.Collections;
import java.util.Properties;
import org.junit.jupiter.api.Test;

class ConfigurationTest {

    private static Properties properties(String text) {
        Properties properties = new Properties();
        try {
            properties.load(new StringReader(text));
        } catch (IOException e) {
            throw new AssertionError(e);
        }
        return properties;
    }

    private static Configuration load(String text) {
        Configuration configuration = new Configuration();
        configuration.apply(properties(text), name -> "wlan0".equals(name) ? "192.168.1.10" : "");
        return configuration;
    }

    @Test
    void readsEverySetting() {
        Configuration configuration =
                load(
                        "users=admin:secret,pi:raspberry\n"
                                + "upperLimitEngines=80\n"
                                + "percentageSteps=5\n"
                                + "percentageDeltaSteering=40\n"
                                + "pollingTime=4\n"
                                + "enginesTimeout=9\n"
                                + "netInterface=wlan0\n"
                                + "cameraUrl=netInterface\n"
                                + "cameraPort=18081\n");
        assertEquals(80, configuration.getUpperLimitEngines());
        assertEquals(5, configuration.getPercentageSteps());
        assertEquals(40, configuration.getPercentageDeltaSteering());
        assertEquals(4, configuration.getPollingTime());
        assertEquals(9, configuration.getEnginesTimeout());
        assertEquals("http://192.168.1.10:18081", configuration.getCameraUrl());
    }

    @Test
    void usesDefaultsForMissingValues() {
        Configuration configuration = load("");
        assertEquals(100, configuration.getUpperLimitEngines());
        assertEquals(10, configuration.getPollingTime());
        assertEquals(20, configuration.getEnginesTimeout());
        assertEquals("http://192.168.1.10:8081", configuration.getCameraUrl());
    }

    @Test
    void explicitCameraHost() {
        assertEquals("http://rover.local:8081", load("cameraUrl=rover.local").getCameraUrl());
    }

    @Test
    void authenticatesConfiguredUsers() {
        Configuration configuration = load("users=admin:secret, pi:rasp:berry");
        assertTrue(configuration.authenticate("admin", "secret"));
        assertTrue(configuration.authenticate("pi", "rasp:berry"));
        assertFalse(configuration.authenticate("admin", "wrong"));
        assertFalse(configuration.authenticate("nobody", "secret"));
        assertFalse(configuration.authenticate(null, null));
    }

    @Test
    void parseUsersSkipsMalformedEntries() {
        assertEquals(
                Collections.singletonMap("a", "1"),
                Configuration.parseUsers("a:1,broken,:nameless"));
    }

    @Test
    void rejectsTimeoutNotGreaterThanPolling() {
        assertThrows(
                IllegalArgumentException.class, () -> load("pollingTime=10\nenginesTimeout=10"));
    }

    @Test
    void rejectsNonNumericValues() {
        assertThrows(IllegalArgumentException.class, () -> load("pollingTime=ten"));
    }

    @Test
    void toStringDoesNotLeakPasswords() {
        assertFalse(load("users=admin:secret").toString().contains("secret"));
    }
}
