package org.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.*;
import java.util.Map;

/**
 * Main JavaFX application class for the Battleship game.
 * <p>
 * Sets up the main window, scene, and enforces minimal key filtering.
 * Also provides a method to preload required JavaFX native libraries
 * for different operating systems.
 */
public class BattleshipApplication extends Application {

    /**
     * Starts the JavaFX application by setting up the primary stage
     * with the main menu scene.
     *
     * @param stage the primary stage for this application
     */
    @Override
    public void start(Stage stage) {

        Scene scene = new Scene(CycledWindowController.mainMenu, 1920, 1080);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() != KeyCode.UP) {
                event.consume();
            }
        });

        stage.setMinWidth(1800);
        stage.setMinHeight(950);
        stage.setScene(scene);
        stage.setTitle("Battleship");
        stage.show();
    }

    /**
     * Preloads JavaFX native libraries for the current operating system.
     * <p>
     * This method extracts native libraries from the JAR and loads them
     * at runtime to ensure JavaFX works properly across platforms.
     */
    public static void preloadJavaFxNatives() {
        try {
            String os = System.getProperty("os.name").toLowerCase();
            String nativePath = "/native/";

            if (os.contains("win")) {
                nativePath += "windows";
            } else if (os.contains("mac")) {
                nativePath += "macos";
            } else {
                nativePath += "linux";
            }

            Path tempDir = Files.createTempDirectory("javafx-natives");

            URI jarUri = URI.create("jar:" + BattleshipApplication.class
                    .getProtectionDomain()
                    .getCodeSource()
                    .getLocation()
                    .toURI()
                    .toString());

            try (FileSystem fs = FileSystems.newFileSystem(jarUri, Map.of("create", "false"))) {
                Path nativesInJar = fs.getPath(nativePath);

                Files.walk(nativesInJar)
                        .filter(Files::isRegularFile)
                        .forEach(path -> {
                            try {
                                Path out = tempDir.resolve(nativesInJar.relativize(path).toString());
                                Files.createDirectories(out.getParent());
                                Files.copy(path, out, StandardCopyOption.REPLACE_EXISTING);
                                String name = out.getFileName().toString();
                                if (name.matches("lib(javafx_|prism_|glass_|decora_).*\\.(so|dll|dylib)")) {
                                    System.load(out.toAbsolutePath().toString());
                                }

                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        });
            }

        } catch (IOException | URISyntaxException e) {

        }
    }
}
