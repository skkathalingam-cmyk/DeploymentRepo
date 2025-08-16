package com.application.DeploymentApplication;

import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import lombok.Getter;

import java.io.IOException;
import java.nio.file.*;

public class InitConfigApp extends Application {

    public static String requestedDefaultPath = null;
    private static final ObjectMapper MAPPER = new ObjectMapper();
    @Getter
    private static String lastSavedPath = null;

    public static void launchApp(String[] args) {
        Application.launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Initialize DB Configuration");

        Label info = new Label("Enter database configuration and choose where to save the JSON.");
        info.setWrapText(true);

        GridPane grid = new GridPane();
        grid.setAlignment(Pos.TOP_LEFT);
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(12, 12, 12, 12));
        grid.add(info, 0, 0, 3, 1);

        TextField urlField = new TextField();
        urlField.setPromptText("jdbc:postgresql://host:5432/dbname");
        grid.add(new Label("JDBC URL:"), 0, 1);
        grid.add(urlField, 1, 1, 2, 1);

        TextField userField = new TextField();
        userField.setPromptText("appuser");
        grid.add(new Label("Username:"), 0, 2);
        grid.add(userField, 1, 2, 2, 1);

        PasswordField passField = new PasswordField();
        passField.setPromptText("password");
        grid.add(new Label("Password:"), 0, 3);
        grid.add(passField, 1, 3, 2, 1);

        TextField driverField = new TextField("org.postgresql.Driver");
        grid.add(new Label("Driver Class:"), 0, 4);
        grid.add(driverField, 1, 4, 2, 1);

        TextField ddlField = new TextField("validate");
        grid.add(new Label("Hibernate ddl-auto:"), 0, 5);
        grid.add(ddlField, 1, 5, 2, 1);

        TextField pathField = new TextField();
        pathField.setPrefColumnCount(30);
        if (requestedDefaultPath != null) pathField.setText(requestedDefaultPath);
        grid.add(new Label("Save JSON to:"), 0, 6);
        grid.add(pathField, 1, 6);

        Button chooseBtn = new Button("Choose...");
        grid.add(chooseBtn, 2, 6);

        Label warn = new Label();
        warn.setStyle("-fx-text-fill: #a22;");
        grid.add(warn, 1, 7, 2, 1);

        chooseBtn.setOnAction(ev -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Select DB config file");
            fc.setInitialFileName("dbconfig.json");
            java.io.File chosen = fc.showSaveDialog(primaryStage);
            if (chosen != null) {
                pathField.setText(chosen.getAbsolutePath());
                warn.setText(checkWritable(Paths.get(chosen.getAbsolutePath())));
            }
        });

        pathField.textProperty().addListener((obs, ov, nv) -> {
            try { warn.setText(checkWritable(Paths.get(nv))); } catch (Exception ignored) { warn.setText(""); }
        });

        Button initBtn = new Button("Initialize");
        Button cancelBtn = new Button("Cancel");
        grid.add(initBtn, 1, 8);
        grid.add(cancelBtn, 2, 8);

        initBtn.setOnAction(ev -> {
            String url = urlField.getText();
            String user = userField.getText();
            String pass = passField.getText();
            String driver = driverField.getText();
            String ddl = ddlField.getText();
            String savePath = pathField.getText();

            if (url == null || url.isBlank()) {
                showAlert(Alert.AlertType.ERROR, "Validation error", "JDBC URL is required.");
                return;
            }
            if (savePath == null || savePath.isBlank()) {
                showAlert(Alert.AlertType.ERROR, "Validation error", "JSON file path is required.");
                return;
            }

            Path target = Paths.get(savePath);
            try {
                if (target.getParent() != null) Files.createDirectories(target.getParent());
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Permission error", "Cannot write to the chosen location:\n" + e.getMessage());
                return;
            }

            DatabaseConfig cfg = new DatabaseConfig();
            cfg.setUrl(url);
            cfg.setUsername(user);
            cfg.setPassword(pass);
            cfg.setDriverClassName(driver);
            cfg.setHibernateDdlAuto(ddl);

            try {
                Path tmp = Files.createTempFile("dbconfig", ".json");
                MAPPER.writerWithDefaultPrettyPrinter().writeValue(tmp.toFile(), cfg);
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException io) {
                showAlert(Alert.AlertType.ERROR, "Write error", "Failed to write JSON file:\n" + io.getMessage());
                return;
            }

            // Remember path and expose to Spring in this JVM
            lastSavedPath = savePath;
            System.setProperty("db.config.path", savePath);

            showAlert(Alert.AlertType.INFORMATION, "Success",
                    "DB config written to:\n" + savePath + "\nSpring application will now start.");
            Platform.exit();
        });

        cancelBtn.setOnAction(ev -> {
            showAlert(Alert.AlertType.INFORMATION, "Cancelled", "Initialization cancelled. Application will exit.");
            Platform.exit();
        });

        Scene scene = new Scene(grid);
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    private String checkWritable(Path p) {
        if (p == null) return "";
        Path parent = p.getParent();
        if (parent == null) return "";
        try {
            Files.createDirectories(parent);
            Path test = Files.createTempFile(parent, "permtest", ".tmp");
            Files.deleteIfExists(test);
            return "";
        } catch (Exception ex) {
            return "Warning: location may not be writable (requires elevated privileges). Choose a different folder.";
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(content);
        a.showAndWait();
    }
}
