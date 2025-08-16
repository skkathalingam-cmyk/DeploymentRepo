package com.application.DeploymentApplication;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.MutablePropertySources;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * Reads DB JSON from disk and injects properties with HIGHEST precedence
 * so they override bundled application.properties.
 *
 * JSON path resolution:
 *  1) System property: -Ddb.config.path=/path/to/dbconfig.json
 *  2) Default path below (change to your desired default)
 */
public class DbConfigEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    private static final String PROP_SOURCE_NAME = "externalJsonDbConfig";
    private static final String DB_CONFIG_PATH_PROP = "db.config.path";

    // Change this default to what you prefer on your machine:
    private static final String DEFAULT_JSON_PATH =
            "/Users/sakthibalankathalingam/Desktop/APPDATA/dbconfig.json";

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String jsonPath = environment.getProperty(DB_CONFIG_PATH_PROP);
        if (jsonPath == null || jsonPath.isBlank()) {
            jsonPath = DEFAULT_JSON_PATH;
        }

        System.out.println(jsonPath);

        Path path = Paths.get(jsonPath);
        if (!Files.exists(path)) {
            System.out.println("[DbConfig] JSON not found at: " + jsonPath + " — using bundled application.properties");
            return;
        }

        try {
            byte[] bytes = Files.readAllBytes(path);
            DatabaseConfig cfg = mapper.readValue(bytes, DatabaseConfig.class);

            Map<String, Object> map = new HashMap<>();
            if (nonBlank(cfg.getUrl())) map.put("spring.datasource.url", cfg.getUrl());
            if (nonBlank(cfg.getUsername())) map.put("spring.datasource.username", cfg.getUsername());
            if (nonBlank(cfg.getPassword())) map.put("spring.datasource.password", cfg.getPassword());
            if (nonBlank(cfg.getDriverClassName())) map.put("spring.datasource.driver-class-name", cfg.getDriverClassName());
            if (nonBlank(cfg.getHibernateDdlAuto())) map.put("spring.jpa.hibernate.ddl-auto", cfg.getHibernateDdlAuto());

            if (map.isEmpty()) {
                System.out.println("[DbConfig] JSON at " + jsonPath + " contained no usable DB properties.");
                return;
            }

            MutablePropertySources sources = environment.getPropertySources();
            // add FIRST so JSON overrides everything else
            sources.addFirst(new MapPropertySource(PROP_SOURCE_NAME, map));

            System.out.println("[DbConfig] Applied JSON DB config from: " + jsonPath);
        } catch (Exception e) {
            System.err.println("[DbConfig] Failed to read/parse JSON DB config at " + jsonPath + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE; // run as early as possible
    }

    private static boolean nonBlank(String s) {
        return s != null && !s.isBlank();
    }
}
