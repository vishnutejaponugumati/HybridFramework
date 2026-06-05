package utils;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {
    private static final Properties prop = new Properties();

    static {
        try (InputStream input = new FileInputStream("src/main/resources/config.properties")) {
            prop.load(input);
        } catch (Exception e) {
            System.out.println("Could not load config.properties: " + e.getMessage());
        }
    }

    public static String get(String key) {
        String sys = System.getProperty(key);
        if (sys != null && !sys.isEmpty()) return sys;
        return prop.getProperty(key);
    }

    public static String get(String key, String defaultValue) {
        String val = get(key);
        return (val == null || val.isEmpty()) ? defaultValue : val;
    }
}