package org.ui.prestyled_views;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.paint.Color;
import javafx.scene.effect.DropShadow;

import lombok.Getter;
import org.ui.CycledWindowController;
import org.constants.GameMode;

import java.util.ArrayList;
import java.util.List;

/**
 * Prestyled overlay element for the overlays that are spawned during the game.
 */
public class StyledOverlayPane extends StackPane {

    private StackPane textAndButtonContainer;

    private VBox normalContent;
    private VBox waitingContent;

    @Getter
    private StyledButton okButton;
    private StyledButton abbrechenButton;
    @Getter
    private StyledButton hauptmenuButton;

    private Font customFont;

    public StyledOverlayPane(String textMessage) {
        super();

        this.setStyle("-fx-background-color: rgba(64, 64, 64, 0.5);");
        textAndButtonContainer = new StackPane();
        this.getChildren().add(textAndButtonContainer);

        createNormalContent(textMessage);
    }

    private void createNormalContent(String textMessage) {
        String style =
                "-fx-background-color: rgba(30, 30, 30, 0.8);" +
                        "-fx-background-radius: 8px;" +
                        "-fx-border-radius: 8px;" +
                        "-fx-border-color: #555;" +
                        "-fx-text-fill: #eeeeee;" +
                        "-fx-padding: 10px 20px;" +
                        "-fx-font-size: 20px;" +
                        "-fx-font-family: 'Arial';";

        textAndButtonContainer.setStyle(style);
        textAndButtonContainer.setMinSize(600, 240);
        textAndButtonContainer.setMaxSize(600, 240);

        customFont = Font.loadFont(
                getClass().getResourceAsStream("/org/cs_regular.ttf"), 24
        );

        if (customFont == null) {
            System.err.println("⚠️ Failed to load custom font!");
        }

        Text messageText = new Text(textMessage);
        messageText.setFill(Color.web("#f5f5f5"));
        messageText.setFont(customFont != null ? customFont : Font.font("Arial", 20));

        okButton = new StyledButton("Ok");
        abbrechenButton = new StyledButton("Abbrechen");

        HBox buttonBox = new HBox(20, okButton, abbrechenButton);
        buttonBox.setAlignment(Pos.CENTER);

        normalContent = new VBox(50, messageText, buttonBox);
        normalContent.setAlignment(Pos.CENTER);

        textAndButtonContainer.getChildren().setAll(normalContent);

        DropShadow glowEffect = new DropShadow();
        glowEffect.setColor(Color.web("#d8daaa"));
        glowEffect.setRadius(15);
        glowEffect.setSpread(0.3);
        textAndButtonContainer.setEffect(glowEffect);

    }

    /**
     * Prestyled slider ui element class.
     */
    public void removeAllOverlaysRecursive(Parent parent) {
        if (!(parent instanceof Pane pane)) return;

        List<Node> childrenCopy = new ArrayList<>(pane.getChildren());

        for (Node child : childrenCopy) {
            if (child instanceof StyledOverlayPane) {
                pane.getChildren().remove(child);
            } else if (child instanceof Parent nested) {
                removeAllOverlaysRecursive(nested);
            }
        }
    }


    public void showNormalDialog() {
        textAndButtonContainer.getChildren().setAll(normalContent);
    }

    public void showWaitingForPlayers() {
        StyledLabel label = new StyledLabel("Warte auf Spieler ...");
        label.setFont(customFont != null ? customFont : Font.font("Arial", 20));

        StackPane spinner = CycledWindowController.multiplayerStart.createSpinner(8, 6, 2);

        HBox spinnerBox = new HBox(15, label, spinner);
        spinnerBox.setAlignment(Pos.CENTER);

        hauptmenuButton = new StyledButton("Hauptmenü");
        hauptmenuButton.setOnAction(e -> onHauptmenuClicked());

        waitingContent = new VBox(40, spinnerBox, hauptmenuButton);
        waitingContent.setAlignment(Pos.CENTER);

        textAndButtonContainer.getChildren().setAll(waitingContent);
    }


    public void showResult(boolean victory) {
        if (victory) {
            CycledWindowController.startVictoryMusic();
        } else {
            CycledWindowController.startDefeatMusic();
        }

        String text = victory ? "Sieg!" : "Niederlage";
        Color textColor = victory ? Color.web("#d8daaa") : Color.web("#c96b6b");

        Text resultText = new Text(text);
        resultText.setFill(textColor);
        resultText.setFont(customFont != null ? Font.font(customFont.getFamily(), 48) : Font.font("Arial", 48));

        StyledButton hauptmenuButton = new StyledButton("Hauptmenü");
        hauptmenuButton.setOnAction(e -> onHauptmenuGameOverClicked());

        VBox resultContent = new VBox(40, resultText, hauptmenuButton);
        resultContent.setAlignment(Pos.CENTER);

        textAndButtonContainer.getChildren().setAll(resultContent);

    }

    public StyledButton getQuitButton() {
        return abbrechenButton;
    }


    private void onHauptmenuClicked() {
        if (CycledWindowController.multiPlayerSelect != null) {
            CycledWindowController.multiPlayerSelect.resetToMainMenu();
        }
    }

    private void onHauptmenuGameOverClicked() {
        CycledWindowController.startMenuMusic();

        if (CycledWindowController.activeGameMode == GameMode.SINGLEPLAYER) {
            CycledWindowController.singlePlayer.resetToMainMenu();
        } else {
            CycledWindowController.multiPlayer.resetToMainMenu();
        }
    }

    public void showWaitingOverlayFullscreen() {
        StackPane spinner = CycledWindowController.multiplayerStart.createSpinner(14, 10, 3);

        StyledLabel label = new StyledLabel("Warte auf Spieler ...");
        label.setTextFill(Color.web("#f5f5f5"));
        label.setFont(customFont != null ? customFont : Font.font("Arial", 24));

        VBox content = new VBox(30, spinner, label);
        content.setAlignment(Pos.CENTER);

        this.getChildren().setAll(content);
    }

}

