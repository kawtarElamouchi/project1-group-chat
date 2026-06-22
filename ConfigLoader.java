package client;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * ConfigLoader — reads network settings from config.properties.
 * Satisfies the requirement: "load settings from a configuration file at runtime."
 */
public class ConfigLoader {

    private final Properties props = new Properties();

    public ConfigLoader() {
        try (InputStream in = ConfigLoader.class
                .getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (in != null) props.load(in);
        } catch (IOException e) {
            System.err.println("config.properties not found, using defaults.");
        }
    }

    public String getServerIp()   { return props.getProperty("server.ip",   "localhost"); }
    public int    getServerPort() { return Integer.parseInt(
                                        props.getProperty("server.port", "3000")); }
}
