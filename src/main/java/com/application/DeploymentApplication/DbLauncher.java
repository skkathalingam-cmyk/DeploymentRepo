package com.application.DeploymentApplication;

import javafx.application.Platform;
import org.springframework.boot.SpringApplication;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class DbLauncher {

    private static final String DB_CONFIG_PATH_PROP = "db.config.path";

    // Keep the default in sync with DbConfigEnvironmentPostProcessor
    private static final String DEFAULT_JSON_PATH =
            "/Users/sakthibalankathalingam/Desktop/APPDATA/dbconfig.json";

    public static void main(String[] args) {
        String jsonPath = System.getProperty(DB_CONFIG_PATH_PROP);
        if (jsonPath == null || jsonPath.isBlank()) {
            jsonPath = DEFAULT_JSON_PATH;
        }
        Path cfg = Paths.get(jsonPath);

        // First-run: show UI if JSON missing
        if (!Files.exists(cfg)) {
            InitConfigApp.requestedDefaultPath = jsonPath;
            InitConfigApp.launchApp(args);   // blocks until Platform.exit()

            // After UI closes, verify JSON exists
            if (!Files.exists(cfg)) {
                try { Platform.exit(); } catch (Exception ignored) {}
                System.err.println("Initialization cancelled or failed. Exiting.");
                System.exit(1);
            }
        }

        // Ensure Spring sees the same path (in case user chose a different file in the UI)
        if (InitConfigApp.getLastSavedPath() != null) {
            System.setProperty(DB_CONFIG_PATH_PROP, InitConfigApp.getLastSavedPath());
        } else {
            System.setProperty(DB_CONFIG_PATH_PROP, jsonPath);
        }

        // Start Spring app (EnvironmentPostProcessor reads JSON and overrides properties)
        SpringApplication.run(DeploymentApplication.class, args);
    }
}
