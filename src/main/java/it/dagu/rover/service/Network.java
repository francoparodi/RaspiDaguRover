package it.dagu.rover.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Network address lookups shown in the cockpit settings. */
public final class Network {

    private static final Logger LOG = Logger.getLogger(Network.class.getName());
    private static final int TIMEOUT_MILLIS = 3000;

    private Network() {}

    /**
     * Returns the public address of the rover as reported by a "what is my IP" service (one that
     * answers with the bare address), or an empty string if it cannot be reached.
     */
    public static String publicAddress(String serviceUrl) {
        if (serviceUrl == null || serviceUrl.isEmpty()) {
            return "";
        }
        try {
            URLConnection connection = new URL(serviceUrl).openConnection();
            connection.setConnectTimeout(TIMEOUT_MILLIS);
            connection.setReadTimeout(TIMEOUT_MILLIS);
            try (BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(
                                    connection.getInputStream(), StandardCharsets.UTF_8))) {
                String line = reader.readLine();
                return line == null ? "" : line.trim();
            }
        } catch (IOException e) {
            LOG.log(Level.WARNING, "Cannot read the public address from " + serviceUrl, e);
            return "";
        }
    }

    /** Returns the first IPv4 address of a network interface, or an empty string. */
    public static String interfaceAddress(String interfaceName) {
        try {
            NetworkInterface networkInterface = NetworkInterface.getByName(interfaceName);
            if (networkInterface == null) {
                return "";
            }
            for (InetAddress address : Collections.list(networkInterface.getInetAddresses())) {
                if (address instanceof Inet4Address) {
                    return address.getHostAddress();
                }
            }
        } catch (SocketException e) {
            LOG.log(Level.WARNING, "Cannot read the address of " + interfaceName, e);
        }
        return "";
    }
}
