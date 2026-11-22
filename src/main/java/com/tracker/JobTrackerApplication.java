package com.tracker;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.io.File;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class JobTrackerApplication {

    private static final Logger log = LoggerFactory.getLogger(JobTrackerApplication.class);

    public static void main(String[] args) {
        // Ensure local runtime and upload directories exist
        new File("./data").mkdirs();
        new File("./uploads/resumes").mkdirs();

        SpringApplication app = new SpringApplication(JobTrackerApplication.class);
        app.addInitializers(new ApplicationContextInitializer<ConfigurableApplicationContext>() {
            @Override
            public void initialize(ConfigurableApplicationContext applicationContext) {
                ConfigurableEnvironment env = applicationContext.getEnvironment();
                Map<String, Object> fallbacks = new HashMap<>();

                // 1. Dynamic PORT resolution (for Render / Heroku / Container deployment)
                String port = System.getenv("PORT");
                if (port == null || port.isBlank()) {
                    port = env.getProperty("PORT");
                }
                if (port != null && !port.isBlank()) {
                    log.info("Render dynamic PORT detected: {}. Binding server.port to {}", port, port);
                    fallbacks.put("server.port", port);
                }

                // 2. Cloud Database URL auto-detection and normalization (e.g. Render DATABASE_URL)
                String rawDbUrl = System.getenv("DATABASE_URL");
                if (rawDbUrl == null || rawDbUrl.isBlank()) {
                    rawDbUrl = env.getProperty("DATABASE_URL");
                }
                if (rawDbUrl == null || rawDbUrl.isBlank()) {
                    rawDbUrl = System.getenv("SPRING_DATASOURCE_URL");
                }
                if (rawDbUrl == null || rawDbUrl.isBlank()) {
                    rawDbUrl = env.getProperty("SPRING_DATASOURCE_URL");
                }

                if (rawDbUrl != null && !rawDbUrl.isBlank()) {
                    if (rawDbUrl.startsWith("postgres://") || rawDbUrl.startsWith("postgresql://")) {
                        try {
                            String uriStr = rawDbUrl;
                            if (uriStr.startsWith("postgres://")) {
                                uriStr = "postgresql://" + uriStr.substring("postgres://".length());
                            }
                            URI uri = new URI(uriStr);
                            String host = uri.getHost();
                            int dbPort = uri.getPort() > 0 ? uri.getPort() : 5432;
                            String path = uri.getPath();
                            String query = uri.getQuery();

                            String jdbcUrl = "jdbc:postgresql://" + host + ":" + dbPort + (path != null ? path : "/careerpulse_db_b65s")
                                    + (query != null ? "?" + query : "");
                            fallbacks.put("spring.datasource.url", jdbcUrl);
                            fallbacks.put("spring.datasource.driver-class-name", "org.postgresql.Driver");

                            String userInfo = uri.getUserInfo();
                            if (userInfo != null && userInfo.contains(":")) {
                                String[] parts = userInfo.split(":", 2);
                                fallbacks.put("spring.datasource.username", parts[0]);
                                fallbacks.put("spring.datasource.password", parts[1]);
                            }
                            log.info("Normalized PostgreSQL cloud connection URL to JDBC: {}", jdbcUrl);
                        } catch (Exception ex) {
                            log.warn("Could not parse cloud DATABASE_URL as URI, applying prefix replacement: {}", ex.getMessage());
                            if (rawDbUrl.startsWith("postgres://")) {
                                fallbacks.put("spring.datasource.url", "jdbc:postgresql://" + rawDbUrl.substring("postgres://".length()));
                            } else if (rawDbUrl.startsWith("postgresql://")) {
                                fallbacks.put("spring.datasource.url", "jdbc:postgresql://" + rawDbUrl.substring("postgresql://".length()));
                            }
                            fallbacks.put("spring.datasource.driver-class-name", "org.postgresql.Driver");
                        }
                    }
                }

                // 3. Render / Production profile auto-activation
                String activeProfiles = env.getProperty("spring.profiles.active");
                if (activeProfiles == null || activeProfiles.isBlank()) {
                    if (System.getenv("RENDER") != null || System.getenv("DATABASE_URL") != null) {
                        log.info("Render cloud environment detected. Defaulting spring.profiles.active to 'prod'");
                        fallbacks.put("spring.profiles.active", "prod");
                    }
                }

                // 4. Safe OAuth2 Client placeholders
                String clientId = env.getProperty("spring.security.oauth2.client.registration.google.client-id");
                String clientSecret = env.getProperty("spring.security.oauth2.client.registration.google.client-secret");

                if (clientId == null || clientId.isBlank()) {
                    fallbacks.put("spring.security.oauth2.client.registration.google.client-id", "not-configured");
                }
                if (clientSecret == null || clientSecret.isBlank()) {
                    fallbacks.put("spring.security.oauth2.client.registration.google.client-secret", "not-configured");
                }

                if (!fallbacks.isEmpty()) {
                    env.getPropertySources().addFirst(new MapPropertySource("cloudEnvironmentFallbacks", fallbacks));
                }
            }
        });
        app.run(args);
    }
}
