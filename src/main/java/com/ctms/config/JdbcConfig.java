package com.ctms.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class JdbcConfig {

    private final String url;
    private final String user;
    private final String password;

    private JdbcConfig(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public static JdbcConfig load() {
        String envUrl = System.getenv("CTMS_JDBC_URL");
        if (envUrl != null && !envUrl.isBlank()) {
            String user = System.getenv().getOrDefault("CTMS_JDBC_USER", "sa");
            String password = System.getenv().getOrDefault("CTMS_JDBC_PASSWORD", "");
            return new JdbcConfig(envUrl.trim(), user, password);
        }

        Properties p = new Properties();
        try (InputStream in = JdbcConfig.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (in == null) {
                throw new IllegalStateException("application.properties not found on classpath");
            }
            p.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load application.properties", e);
        }
        return new JdbcConfig(
                p.getProperty("jdbc.url"),
                p.getProperty("jdbc.user", "sa"),
                p.getProperty("jdbc.password", ""));
    }

    public String url() {
        return url;
    }

    public String user() {
        return user;
    }

    public String password() {
        return password;
    }
}
