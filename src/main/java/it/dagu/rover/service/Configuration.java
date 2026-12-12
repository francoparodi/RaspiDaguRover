package it.dagu.rover.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.function.UnaryOperator;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.faces.context.FacesContext;

/**
 * Settings read from {@code WEB-INF/pidagurover.properties}; see that file for the meaning of each
 * key.
 */
@ApplicationScoped
public class Configuration {

    private static final Logger LOG = Logger.getLogger(Configuration.class.getName());

    static final String FILE = "/WEB-INF/pidagurover.properties";

    /** Value of {@code cameraUrl} meaning "use the address of {@code netInterface}". */
    static final String AUTO_ADDRESS = "netInterface";

    private Map<String, String> users = Collections.emptyMap();
    private int upperLimitEngines;
    private int percentageSteps;
    private int percentageDeltaSteering;
    private int pollingTime;
    private int enginesTimeout;
    private String publicIpServiceDetector;
    private String netInterface;
    private String cameraUrl;

    @PostConstruct
    void load() {
        Properties properties = new Properties();
        try (InputStream input =
                FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream(FILE)) {
            if (input == null) {
                throw new IllegalStateException(FILE + " not found");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + FILE, e);
        }
        apply(properties, Network::interfaceAddress);
        LOG.info(this::toString);
    }

    /**
     * Reads the settings from {@code properties}.
     *
     * @param interfaceAddress resolves a network interface name to its IPv4 address
     */
    void apply(Properties properties, UnaryOperator<String> interfaceAddress) {
        users = parseUsers(properties.getProperty("users", ""));
        upperLimitEngines = intValue(properties, "upperLimitEngines", 100);
        percentageSteps = intValue(properties, "percentageSteps", 10);
        percentageDeltaSteering = intValue(properties, "percentageDeltaSteering", 50);
        pollingTime = intValue(properties, "pollingTime", 10);
        enginesTimeout = intValue(properties, "enginesTimeout", 20);
        if (enginesTimeout <= pollingTime) {
            throw new IllegalArgumentException("enginesTimeout must be greater than pollingTime");
        }
        publicIpServiceDetector = properties.getProperty("publicIpServiceDetector", "").trim();
        netInterface = properties.getProperty("netInterface", "wlan0").trim();

        String host = properties.getProperty("cameraUrl", AUTO_ADDRESS).trim();
        if (AUTO_ADDRESS.equals(host)) {
            host = interfaceAddress.apply(netInterface);
        }
        cameraUrl = "http://" + host + ":" + intValue(properties, "cameraPort", 8081);
    }

    /** Parses {@code user:password} pairs separated by commas. */
    static Map<String, String> parseUsers(String value) {
        Map<String, String> result = new LinkedHashMap<>();
        for (String entry : value.split(",")) {
            int separator = entry.indexOf(':');
            if (separator > 0) {
                result.put(entry.substring(0, separator).trim(), entry.substring(separator + 1));
            }
        }
        return Collections.unmodifiableMap(result);
    }

    private static int intValue(Properties properties, String key, int defaultValue) {
        String value = properties.getProperty(key, "").trim();
        if (value.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(key + " must be an integer, got '" + value + "'", e);
        }
    }

    /** Checks a user's password, comparing in constant time. */
    public boolean authenticate(String user, String password) {
        String expected = user == null ? null : users.get(user);
        if (expected == null || password == null) {
            return false;
        }
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                password.getBytes(StandardCharsets.UTF_8));
    }

    /** The application runs on a Raspberry Pi: Linux on an ARM processor. */
    public boolean isPiExists() {
        String arch = System.getProperty("os.arch", "").toLowerCase();
        return "Linux".equalsIgnoreCase(System.getProperty("os.name"))
                && (arch.startsWith("arm") || arch.equals("aarch64"));
    }

    public String getInterfaceIP() {
        return Network.interfaceAddress(netInterface);
    }

    public String getPublicIP() {
        return Network.publicAddress(publicIpServiceDetector);
    }

    public int getUpperLimitEngines() {
        return upperLimitEngines;
    }

    public int getPercentageSteps() {
        return percentageSteps;
    }

    public int getPercentageDeltaSteering() {
        return percentageDeltaSteering;
    }

    public int getPollingTime() {
        return pollingTime;
    }

    public int getEnginesTimeout() {
        return enginesTimeout;
    }

    public String getNetInterface() {
        return netInterface;
    }

    public String getCameraUrl() {
        return cameraUrl;
    }

    @Override
    public String toString() {
        // Users and passwords are deliberately left out.
        return "Configuration{piExists="
                + isPiExists()
                + ", upperLimitEngines="
                + upperLimitEngines
                + ", percentageSteps="
                + percentageSteps
                + ", percentageDeltaSteering="
                + percentageDeltaSteering
                + ", pollingTime="
                + pollingTime
                + ", enginesTimeout="
                + enginesTimeout
                + ", netInterface="
                + netInterface
                + ", cameraUrl="
                + cameraUrl
                + "}";
    }
}
