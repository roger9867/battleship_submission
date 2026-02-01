package org.ui.cycled_windows;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import org.Network.Network;
import org.constants.PlayerType;
import org.ui.prestyled_views.*;

import static org.util.LoadingSpinner.createSpinner;

/**
 * MultiPlayerSelectWindow represents the player selection screen for multiplayer mode.
 * It extends {@link PlayerSelectWindow} and provides UI elements to configure
 * the local player, while displaying a waiting area for the remote player.
 * <p>
 * The screen allows selection of player type (human or AI), AI strength,
 * and handles drag-and-drop for ship placement. The start button
 * is disabled until both players are ready and waiting is handled through
 * a network thread.
 */
public class MultiPlayerSelectWindow extends PlayerSelectWindow {

    private HBox startWaitingBox;

    /** ComboBox to select AI strength for player 1 */
    StyledComboBox<String> strengthBox1;

    /**
     * Constructor. Initializes the multiplayer selection screen with the given
     * hashcode and background.
     *
     * @param hashcode unique identifier for this window
     * @param backGroundFilePath path to background image
     */
    public MultiPlayerSelectWindow(String hashcode, String backGroundFilePath) {
        super(hashcode, backGroundFilePath);
        setAlignment(Pos.CENTER);
        createUI();
    }

    /**
     * Initializes the UI elements for the multiplayer selection screen.
     * Adds the battlefield size slider, player type and strength dropdown,
     * and ship slots to the pane.
     */
    void createUI() {
        StyledSlider sizeSlider = createSizeSlider();
        sizeSlider.setMouseTransparent(true);
        sizeSlider.setOpacity(0.6);

        VBox dropDownArea = createDropDownArea();
        anchorNode(dropDownArea, 36.0, null, null, 30.0);
        anchorNode(sizeSlider, 180.0, null, null, 30.0);

        StyledLabel fieldSizeLabel = new StyledLabel("Feldgrösse");
        fieldSizeLabel.setFont(new Font(25));
        AnchorPane.setTopAnchor(fieldSizeLabel, 150.0);
        AnchorPane.setLeftAnchor(fieldSizeLabel, 30.0);

        boxForDraggableShips.getChildren().addAll(
                dropDownArea, sizeSlider,
                shipSlots[2], shipSlots[3], shipSlots[4], shipSlots[5],
                fieldSizeLabel, shiplabels[0], shiplabels[1], shiplabels[2], shiplabels[3]
        );

        sizeSlider.setOnMouseDragReleased(event -> shipController.getActiveCpy().setVisible(false));
        sizeSlider.disableSliderCompletely();

        dropDownArea.setOnMouseDragReleased(event -> shipController.getActiveCpy().setVisible(false));
    }

    /**
     * Creates a ComboBox for selecting AI strength.
     *
     * @param defaultValue default value to display
     * @return a configured StyledComboBox
     */
    public StyledComboBox<String> createComboBoxStrength(String defaultValue) {
        StyledComboBox<String> comboBox = new StyledComboBox<>();
        comboBox.getItems().addAll("Leicht", "Mittel", "Schwer");
        comboBox.setValue(defaultValue);

        comboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null || item.isEmpty() ? "" : item);
                setStyle("-fx-text-fill: #f5f5f5; -fx-background-color: #2b2b2b;");
            }
        });

        comboBox.setOnMouseDragReleased(event -> shipController.getActiveCpy().setVisible(false));
        return comboBox;
    }

    protected static Region spacer(double width) {
        Region region = new Region();
        region.setMinWidth(width);
        return region;
    }

    private StyledSlider createSizeSlider() {
        StyledSlider sizeSlider = new StyledSlider();
        sizeSlider.setPrefSize(500, 40);
        sizeSlider.setMaxWidth(500);
        sizeSlider.setMin(5);
        sizeSlider.setMax(30);
        sizeSlider.setValue(10);
        sizeSlider.setBlockIncrement(100);
        return sizeSlider;
    }

    /**
     * Creates a ComboBox for selecting player type (human or AI).
     *
     * @param defaultValue default type ("Spieler" or "KI")
     * @return a configured StyledComboBox
     */
    public StyledComboBox<String> createComboBoxType(String defaultValue) {
        StyledComboBox<String> comboBox = new StyledComboBox<>();
        comboBox.getItems().addAll("Spieler", "KI");
        comboBox.setValue(defaultValue);
        comboBox.setOnMouseDragReleased(event -> shipController.getActiveCpy().setVisible(false));
        return comboBox;
    }

    /**
     * Creates the UI area for player configuration including type and AI strength.
     * Also includes a waiting area for the remote player.
     *
     * @return a VBox containing the configuration UI
     */
    public VBox createDropDownArea() {
        // Player 1
        HBox hBox1 = new HBox();
        hBox1.setAlignment(Pos.CENTER_LEFT);

        StyledLabel player_1 = new StyledLabel("Spieler 1");
        StyledLabel type_1 = new StyledLabel("Typ");
        StyledLabel strength_1 = new StyledLabel("Stärke");

        this.typeBox1 = createComboBoxType("Spieler");
        this.strengthBox1 = createComboBoxStrength("Leicht");

        final String[] prevStrength1 = {strengthBox1.getValue()};

        if ("Spieler".equals(typeBox1.getValue())) {
            strengthBox1.setDisable(true);
            strengthBox1.setValue("");
        }

        typeBox1.valueProperty().addListener((obs, oldVal, newVal) -> {
            if ("KI".equals(newVal)) {
                strengthBox1.setDisable(false);
                strengthBox1.setValue(prevStrength1[0] != null ? prevStrength1[0] : "Leicht");
            } else {
                strengthBox1.setDisable(true);
                prevStrength1[0] = strengthBox1.getValue();
                strengthBox1.setValue("");
            }
        });

        hBox1.getChildren().addAll(
                player_1, spacer(30), type_1, spacer(5), typeBox1, spacer(20), strength_1, spacer(5), strengthBox1
        );

        // Player 2 (waiting)
        HBox hBox2 = new HBox();
        hBox2.setAlignment(Pos.CENTER_LEFT);

        StyledLabel player_2 = new StyledLabel("Spieler 2");
        StyledLabel waitingLabel = new StyledLabel("Warte auf Spieler");
        waitingLabel.setStyle("-fx-text-fill: #d8daaa; -fx-font-family: 'Counter-Strike'; -fx-font-size: 20px;");
        StackPane waitingSpinner = createSpinner(10, 8, 3);

        HBox waitingBox = new HBox(10, waitingLabel, waitingSpinner);
        waitingBox.setAlignment(Pos.CENTER_LEFT);

        hBox2.getChildren().addAll(player_2, spacer(30), waitingBox);

        VBox vBox = new VBox(15);
        vBox.setAlignment(Pos.CENTER_LEFT);
        vBox.getChildren().addAll(hBox1, hBox2);
        return vBox;
    }

    @Override
    protected Button createStartButton() {
        StyledButton startButton = new StyledButton("Spiel starten");
        startButton.setMinSize(480, 50);
        startButton.setFont(new Font(20));
        startButton.setMouseTransparent(true);
        startButton.setOpacity(0.6);

        startBtn = startButton;

        startButton.setOnMouseClicked(e -> {
            StyledOverlayPane overlay = addOverlay("Spiel starten ?");
            StyledButton okButton = overlay.getOkButton();
            StyledButton quitButton = overlay.getQuitButton();

            okButton.setOnMouseClicked(event -> {
                switchOverlayToWaiting();
                startBtn.setDisable(true);

                if ("Spieler".equals(typeBox1.getValue())) {
                    setPlayerType(PlayerType.PLAYER);
                } else {
                    setPlayerType(PlayerType.AI);
                }

                Thread networkThread = new Thread(() -> {
                    Network.getNetworkActor().handleReadySendAndReceive();

                    Platform.runLater(() -> {
                        startWaitingBox.setVisible(false);
                        startBtn.setDisable(false);
                    });
                });
                networkThread.setDaemon(true);
                networkThread.start();
            });

            quitButton.setOnMouseClicked(event -> removeAllOverlays());
        });

        startButton.setOnMouseDragReleased(event -> shipController.getActiveCpy().setVisible(false));
        return startButton;
    }

    /**
     * Returns the AI strength of player 1 if player 1 is AI.
     *
     * @return the AI strength ("Leicht", "Mittel", "Schwer") or null if not AI
     */
    public String getPlayer1Strength() {
        if ("KI".equals(typeBox1.getValue()) && strengthBox1 != null) {
            return strengthBox1.getValue();
        }
        return null;
    }
}