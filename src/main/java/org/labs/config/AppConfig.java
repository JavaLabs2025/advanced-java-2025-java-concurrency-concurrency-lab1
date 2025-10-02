package org.labs.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class AppConfig {
    private static final Properties props = new Properties();

    static {
        try (InputStream input = AppConfig.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (input == null) {
                System.err.println("Config file not found! Using defaults");
                setDefaults();
            } else {
                props.load(input);
            }
        } catch (IOException e) {
            System.err.println("Error loading config: " + e.getMessage());
            setDefaults();
        }
    }

    private static void setDefaults() {
        props.setProperty("num.programmers", "7");
        props.setProperty("num.waiters", "3");
        props.setProperty("max.meals", "1_000_000");
        props.setProperty("executor.type", "VIRTUAL_THREADS");
    }

    public static int getNumProgrammers() {
        return Integer.parseInt(props.getProperty("num.programmers"));
    }

    public static int getNumWaiters() {
        return Integer.parseInt(props.getProperty("num.waiters"));
    }

    public static int getMaxMeals() {
        return Integer.parseInt(props.getProperty("max.meals"));
    }

    public static ExecutorType getExecutorType() {
        try {
            return ExecutorType.valueOf(props.getProperty("executor.type").toUpperCase());
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid executor type in config, using VIRTUAL_THREADS");
            return ExecutorType.VIRTUAL_THREADS;
        }
    }
}
