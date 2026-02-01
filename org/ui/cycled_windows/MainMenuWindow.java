package org.ui.cycled_windows;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.scene.transform.Scale;
import org.constants.GameMode;
import org.core.GameControllerMultiplayer;
import org.core.GameControllerSingleplayer;
import org.ui.CycledWindowController;
import org.ui.prestyled_views.StyledButton;
//import org.util.GameSaverLoader;

import java.io.Serializable;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.scene.transform.Scale;

/**
 * Main menu window of the Battleship game.
 * <p>
 * Provides options for starting singleplayer or multiplayer games, toggling music and sounds,
 * and exiting the application. Automatically scales its UI elements to fit the window size.
 */
public class MainMenuWindow extends CycledWindow {

    /** Scale used to resize UI elements according to window size. */
    private Scale scale;

    /** Group containing all UI elements that should scale. */
    private Group scalableBox;

    /**
     * Constructs the main menu window and initializes its UI.
     *
     * @param hashcode unique identifier for this window in the view system
     */
    public MainMenuWindow(String hashcode) {
        super(hashcode);
        this.createUI();
    }

    /**
     * Updates the scale of the UI elements based on the current window size.
     * Maintains aspect ratio relative to the virtual design resolution of 1920x1080.
     */
    private void updateScale() {
        double virtualWidth = 1920;
        double virtualHeight = 1080;

        double factor = Math.min(this.getWidth() / virtualWidth, this.getHeight() / virtualHeight);
        scale.setX(factor);
        scale.setY(factor);

        if (scalableBox.getChildren().size() > 0) {
            Node node = scalableBox.getChildren().get(0);
            scalableBox.setLayoutX((this.getWidth() - node.getBoundsInParent().getWidth() * factor) / 2);
            scalableBox.setLayoutY((this.getHeight() - node.getBoundsInParent().getHeight() * factor) / 2);
        }
    }

    /**
     * Creates the UI elements for the main menu, including buttons for:
     * singleplayer, multiplayer, music toggle, sound toggle, and exit.
     * Adds scaling, positions elements, and sets the background image.
     */
    @Override
    void createUI() {

        Button startButton = new StyledButton("Spiel starten");
        startButton.setPrefSize(200, 40);
        startButton.setFont(new Font(20));

        Button soundsToggleButton = new StyledButton("Töne aus");
        soundsToggleButton.setPrefSize(200, 40);
        soundsToggleButton.setFont(new Font(20));
        soundsToggleButton.setTextAlignment(TextAlignment.CENTER);
        soundsToggleButton.setOnAction(event -> {
            CycledWindowController.clickSound();
            boolean enabled = CycledWindowController.toggleSoundEnable();
            soundsToggleButton.setText(enabled ? "Töne aus" : "Töne an");
        });

        Button multiplayerbtn = new StyledButton("Multiplayer");
        multiplayerbtn.setPrefSize(200, 40);
        multiplayerbtn.setFont(new Font(20));
        multiplayerbtn.setOnMouseClicked(e -> {
            CycledWindowController.clickSound();
            CycledWindowController.activeGameMode = GameMode.MULTIPLAYER;
            CycledWindowController.gameController = new GameControllerMultiplayer();
            CycledWindowController.playerChoice = new ChoiceWindow("playerchoice", CycledWindowController.multiPlayer);
            this.callNext("multiplayerstart");
        });

        Button musicToggle = new StyledButton("Musik aus");
        musicToggle.setOnAction(event -> {
            CycledWindowController.clickSound();
            boolean enabled = CycledWindowController.toggleMusicEnable();
            musicToggle.setText(enabled ? "Musik aus" : "Musik an");
        });
        musicToggle.setPrefSize(200, 40);
        musicToggle.setFont(new Font(20));

        Button closebtn = new StyledButton("Spiel Beenden");
        closebtn.setPrefSize(200, 40);
        closebtn.setFont(new Font(20));
        closebtn.setOnMouseClicked(e -> {
            CycledWindowController.clickSound();
            System.exit(1);
        });

        startButton.setOnMouseClicked(e -> {
            CycledWindowController.clickSound();
            CycledWindowController.activeGameMode = GameMode.SINGLEPLAYER;
            CycledWindowController.gameController = new GameControllerSingleplayer();
            CycledWindowController.playerChoice = new ChoiceWindow("playerchoice", CycledWindowController.singlePlayer);
            this.callNext("singleplayerselect");
        });

        VBox vbox = new VBox();
        vbox.setAlignment(Pos.CENTER);
        vbox.setSpacing(25);
        vbox.getChildren().addAll(startButton, multiplayerbtn, musicToggle, soundsToggleButton, closebtn);

        scalableBox = new Group(vbox);
        scale = new Scale(1, 1);
        scalableBox.getTransforms().add(scale);
        this.getChildren().add(scalableBox);

        setCenteredCoverBackground("/org/shipgrey.jpeg");

        this.widthProperty().addListener((obs, oldV, newV) -> updateScale());
        this.heightProperty().addListener((obs, oldV, newV) -> updateScale());

        Platform.runLater(this::updateScale);
    }

    /**
     * Creates a new fresh instance of the main menu window.
     * Used for resetting the main menu to its initial state.
     *
     * @return a new MainMenuWindow instance
     */
    @Override
    public MainMenuWindow createFresh() {
        return new MainMenuWindow("mainmenu");
    }
}
