package org.ui.cycled_windows;

import javafx.geometry.Pos;

import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import org.constants.PlayerType;
import org.ui.CycledWindowController;
import org.ui.prestyled_views.*;

/**
 * SinglePlayerSelectWindow represents the player selection screen for single-player mode.
 * It extends {@link PlayerSelectWindow} and provides UI elements to configure the player
 * and AI opponent, including type selection, AI strength, and battlefield size.
 * <p>
 * This screen handles drag-and-drop of ships, displays available ships,
 * and allows the game to be started when the configuration is complete.
 */
public class SinglePlayerSelectWindow extends PlayerSelectWindow {

    /** ComboBox to select strength for player 1 (if AI) */
    private StyledComboBox<String> strengthBox1;

    /** ComboBox to select strength for player 2 (always AI in single-player) */
    private StyledComboBox<String> strengthBox2;

    /**
     * Constructor. Sets up the single-player selection screen with the given hashcode
     * and background image.
     *
     * @param hashcode unique identifier for this window
     * @param backGroundFilePath path to background image
     */
    public SinglePlayerSelectWindow(String hashcode, String backGroundFilePath) {
        super(hashcode, backGroundFilePath);
        setAlignment(Pos.CENTER);
        this.createUI();
    }

    /**
     * Initializes the UI elements for the single-player selection screen.
     * Adds the battlefield size slider, player type and strength dropdowns,
     * and ship slots to the pane.
     */
    void createUI() {
        StyledSlider sizeSlider = this.createSizeSlider();

        VBox dropDownArea = this.createDropDownArea();
        anchorNode(dropDownArea, 36.0, null, null, 30.0);
        anchorNode(sizeSlider, 180.0, null, null, 30.0);

        StyledLabel fieldSizeLabel = new StyledLabel("Feldgrösse");
        fieldSizeLabel.setFont(new Font(25));
        fieldSizeLabel.setTextFill(Color.BLACK);
        AnchorPane.setTopAnchor(fieldSizeLabel, 150.0);
        AnchorPane.setLeftAnchor(fieldSizeLabel, 30.0);

        this.boxForDraggableShips.getChildren().addAll(
                dropDownArea, sizeSlider,
                this.shipSlots[2], this.shipSlots[3], this.shipSlots[4], this.shipSlots[5],
                fieldSizeLabel, shiplabels[0], shiplabels[1], shiplabels[2], shiplabels[3]
        );

        sizeSlider.setOnMouseDragReleased(event -> {
            shipController.getActiveCpy().setVisible(false);
        });

        sizeSlider.valueProperty().addListener((observableValue, oldValue, newValue) -> {

            this.updateActiveBattleFieldView(newValue.intValue(), oldValue.intValue());
            this.checkStart();
        });

        dropDownArea.setOnMouseDragReleased(event -> {
            shipController.getActiveCpy().setVisible(false);
        });
    }


    /**
     * Creates a ComboBox for selecting AI strength.
     *
     * @param defaultValue the default value to display
     * @return a configured StyledComboBox for strength
     */
    public StyledComboBox<String> createComboBoxStrength(String defaultValue) {
        StyledComboBox<String> comboBox = new StyledComboBox<>();
        comboBox.getItems().addAll("Leicht", "Mittel", "Schwer");

        comboBox.setValue(defaultValue);

        comboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.isEmpty()) {
                    setText("");
                } else {
                    setText(item);
                }
                setStyle("-fx-text-fill: #f5f5f5; -fx-background-color: #2b2b2b;");
            }
        });
        comboBox.setOnMouseDragReleased(event -> {
            shipController.getActiveCpy().setVisible(false);
        });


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

    public StyledComboBox<String> createComboBoxType(String defaultValue) {
        StyledComboBox<String> comboBox = new StyledComboBox<>();
        comboBox.getItems().addAll("Spieler", "KI");
        comboBox.setValue(defaultValue);
        comboBox.setOnMouseDragReleased(event -> {
            super.shipController.getActiveCpy().setVisible(false);
        });
        return comboBox;
    }

    public VBox createDropDownArea() {
        // === Erste Zeile ===
        HBox hBox1 = new HBox();
        hBox1.setAlignment(Pos.CENTER);

        StyledLabel player_1 = new StyledLabel("Spieler 1");
        StyledLabel type_1 = new StyledLabel("Typ");
        StyledLabel strength_1 = new StyledLabel("Stärke");
        strength_1.setOpacity(0);

        this.typeBox1 = createComboBoxType("Spieler");
        this.strengthBox1 = createComboBoxStrength("Leicht");


        final String[] prevStrength1 = {strengthBox1.getValue()};

        if ("Spieler".equals(typeBox1.getValue())) {
            strengthBox1.setDisable(true);
            strengthBox1.setValue("");

        } else {
            strengthBox1.setDisable(false);
        }

        typeBox1.valueProperty().addListener((obs, oldVal, newVal) -> {
            if ("KI".equals(newVal)) {
                strengthBox1.setDisable(false);
                strengthBox1.setValue(prevStrength1[0] != null ? prevStrength1[0] : "Leicht");
            } else if ("Spieler".equals(newVal)) {
                strengthBox1.setDisable(true);
                prevStrength1[0] = strengthBox1.getValue();
                strengthBox1.setValue("");
            }
        });

        hBox1.getChildren().addAll(
                player_1,
                spacer(30),
                type_1,
                spacer(5),
                typeBox1,
                spacer(20),
                strength_1,
                spacer(5),
                strengthBox1
        );

        HBox hBox2 = new HBox();
        hBox2.setAlignment(Pos.CENTER);

        StyledLabel player_2 = new StyledLabel("Spieler 2");
        StyledLabel type_2 = new StyledLabel("Typ");
        StyledLabel strength_2 = new StyledLabel("Stärke");
        strength_2.setOpacity(0);

        this.typeBox2 = createComboBoxType("KI");

        this.strengthBox2 = createComboBoxStrength("Leicht");
        typeBox2.getItems().remove("Spieler"); // force AI for player 2

        final String[] prevStrength2 = {strengthBox2.getValue()};

        if (!"KI".equals(typeBox2.getValue())) {
            strengthBox2.setDisable(true);
            strengthBox2.setValue("");
        }

        typeBox2.valueProperty().addListener((obs, oldVal, newVal) -> {
            if ("KI".equals(newVal)) {
                strengthBox2.setDisable(false);
                strengthBox2.setValue(prevStrength2[0] != null ? prevStrength2[0] : "Leicht");
                setOpponentType(PlayerType.AI);
            } else {
                strengthBox2.setDisable(true);
                prevStrength2[0] = strengthBox2.getValue();
                strengthBox2.setValue("");
                setOpponentType(PlayerType.PLAYER);
            }
        });


        hBox2.getChildren().addAll(
                player_2,
                spacer(30),
                type_2,
                spacer(5),
                typeBox2,
                spacer(20),
                strength_2,
                spacer(5),
                strengthBox2
        );

        VBox vBox = new VBox(15);
        vBox.getChildren().addAll(hBox1, hBox2);
        return vBox;
    }

    @Override
    protected Button createStartButton() {
        StyledButton startButton = new StyledButton("Spiel starten");
        startButton.setMinSize(480, 50);
        startButton.setMaxSize(480, 50);
        startButton.setFont(new Font(20));
        startButton.setOpacity(0.6);
        startButton.setMouseTransparent(true);
        startBtn = startButton;
        startButton.setOnMouseClicked(e->{
            CycledWindowController.clickSound();


            StyledOverlayPane overlay = this.addOverlay("Spiel starten ?");

            StyledButton okButton = overlay.getOkButton();
            okButton.setOnMouseClicked(event -> {
                CycledWindowController.clickSound();

                if (this.typeBox1.getValue().equals("Spieler")) {
                    setPlayerType(PlayerType.PLAYER);
                }
                else {
                    setPlayerType(PlayerType.AI);
                }
                CycledWindowController.gameController.start();

            });

            StyledButton quitButton = overlay.getQuitButton();
            quitButton.setOnMouseClicked(event -> {
                CycledWindowController.clickSound();
                this.removeAllOverlays();
            });

        });
        startButton.setOnMouseDragReleased(event -> {
            shipController.getActiveCpy().setVisible(false);
        });

        return startButton;
    }

    /**
     * Returns the AI strength of the given player number.
     *
     * @param playerNumber 1 for player 1, 2 for player 2
     * @return the strength string ("Leicht", "Mittel", "Schwer") or null if disabled
     */
    public String getStrength(int playerNumber) {
        if (playerNumber == 1 && strengthBox1 != null && !strengthBox1.isDisabled()) {
            return strengthBox1.getValue();
        } else if (playerNumber == 2 && strengthBox2 != null && !strengthBox2.isDisabled()) {
            return strengthBox2.getValue();
        }
        return null;
    }
}
