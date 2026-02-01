package org.ui.cycled_windows;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;
import lombok.Getter;
import lombok.Setter;
import org.Network.Network;
import org.constants.GameMode;
import org.ui.CycledWindowController;
import org.ui.prestyled_views.StyledButton;
import org.ui.prestyled_views.StyledOverlayPane;

import java.util.Hashtable;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.util.Hashtable;

/**
 * Abstract base class for all game windows/screens in the Battleship game.
 * <p>
 * Provides functionality for:
 * <ul>
 *     <li>Switching between views/windows</li>
 *     <li>Adding and removing overlays (popups/messages)</li>
 *     <li>Setting and resizing background images</li>
 *     <li>Resetting to the main menu</li>
 *     <li>Thread-safe JavaFX operations</li>
 * </ul>
 */
public abstract class CycledWindow extends StackPane {

    /** Stores all registered views by a unique string key. */
    protected static Hashtable<String, CycledWindow> views;

    /** Indicates if an overlay (popup) is currently active on this window. */
    private boolean overlayActive = false;

    /**
     * Creates the UI for this window. Must be implemented by subclasses.
     */
    abstract void createUI();

    /**
     * Creates and returns a fresh instance of this window.
     * Useful for resetting windows to their initial state.
     *
     * @return a new instance of the current window
     */
    public abstract CycledWindow createFresh();

    /**
     * Switches the scene to the window associated with the given hashcode.
     * If the scene is not ready, retries after a short delay.
     *
     * @param hashcode the key of the window to switch to
     */
    public void callNext(String hashcode) {
        CycledWindow nextView = views.get(hashcode);
        if (nextView == null) {
            System.err.println("❌ No view found for key: " + hashcode);
            return;
        }

        Scene scene = this.getScene();
        if (scene == null) {
            System.out.println("⚠️ Scene is null. Will retry in 50ms...");
            PauseTransition delay = new PauseTransition(Duration.millis(50));
            delay.setOnFinished(e -> nextView.callNext(hashcode));
            delay.play();
            return;
        }

        System.out.println("✅ Switching to view: " + hashcode + " → " + nextView.getClass().getSimpleName());
        scene.setRoot(nextView);
    }

    /**
     * Registers a window in the view table with a unique hashcode.
     *
     * @param view     the window to register
     * @param hashcode the key for the window
     */
    public void addView(CycledWindow view, String hashcode) {
        views.put(hashcode, view);
    }

    /**
     * Constructor registers this window automatically in the views table.
     *
     * @param hashcode the key to identify this window
     */
    protected CycledWindow(String hashcode) {
        if (views == null) {
            views = new Hashtable<>();
        }

        views.put(hashcode, this);
    }

    /**
     * Sets a centered background image that automatically scales to cover the window.
     * Maintains aspect ratio and dynamically resizes on window resize.
     *
     * @param filePathRelativeToClassPath path to the image relative to the classpath
     */
    public void setCenteredCoverBackground(String filePathRelativeToClassPath) {
        Image image = new Image(getClass().getResource(filePathRelativeToClassPath).toExternalForm());
        ImageView imageView = new ImageView(image);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);

        this.getChildren().add(0, imageView);

        ChangeListener<Number> resizeListener = (obs, oldVal, newVal) -> {
            double paneWidth = this.getWidth();
            double paneHeight = this.getHeight();

            double imageWidth = image.getWidth();
            double imageHeight = image.getHeight();

            if (paneWidth == 0 || paneHeight == 0 || imageWidth == 0 || imageHeight == 0) return;

            double scale = Math.max(paneWidth / imageWidth, paneHeight / imageHeight);

            imageView.setFitWidth(imageWidth * scale);
            imageView.setFitHeight(imageHeight * scale);

            imageView.setLayoutX((paneWidth - imageWidth * scale) / 2);
            imageView.setLayoutY((paneHeight - imageHeight * scale) / 2);
        };

        this.widthProperty().addListener(resizeListener);
        this.heightProperty().addListener(resizeListener);

        resizeListener.changed(null, null, null);
    }

    /**
     * Resets the game and switches the view back to the main menu.
     * Also resets multiplayer/singleplayer selections and closes network connections if needed.
     */
    public void resetToMainMenu() {
        callNext("mainmenu");
        CycledWindowController.resetGameController();
        CycledWindowController.startMenuMusic();

        Platform.runLater(() -> {
            if (CycledWindowController.activeGameMode == GameMode.SINGLEPLAYER) {
                CycledWindowController.singlePlayerSelect = (SinglePlayerSelectWindow) CycledWindowController.singlePlayerSelect.createFresh();
                CycledWindowController.mainMenu.addView(CycledWindowController.singlePlayerSelect, "singleplayerselect");
            } else if (CycledWindowController.activeGameMode == GameMode.MULTIPLAYER) {
                CycledWindowController.multiPlayerSelect = (MultiPlayerSelectWindow) CycledWindowController.multiPlayerSelect.createFresh();
                CycledWindowController.multiplayerStart = new MultiplayerStartWindow("multiplayerstart");
                CycledWindowController.mainMenu.addView(CycledWindowController.multiPlayerSelect, "multiplayerselect");
                Network.closeConnection();
            }
        });
    }

    /**
     * Adds a textual overlay to the window.
     *
     * @param textMessage the message to display
     * @return the created overlay pane
     */
    public StyledOverlayPane addOverlay(String textMessage) {
        StyledOverlayPane overlayPane = new StyledOverlayPane(textMessage);
        overlayPane.setViewOrder(-10);
        this.overlayActive = true;
        this.getChildren().add(overlayPane);
        return overlayPane;
    }

    /**
     * Switches the active overlay to a waiting state (used in multiplayer mode).
     */
    public void switchOverlayToWaiting() {
        StyledOverlayPane overlay = getActiveOverlay();
        if (overlay != null) {
            overlay.showWaitingForPlayers();
        }
    }

    /**
     * Removes all overlay panes from this window.
     */
    public void removeAllOverlays() {
        this.overlayActive = false;
        this.getChildren().removeIf(node -> node instanceof StyledOverlayPane);
    }

    /**
     * Executes a Runnable safely on the JavaFX application thread.
     *
     * @param r the Runnable to execute
     */
    protected void runOnFx(Runnable r) {
        if (Platform.isFxApplicationThread()) {
            r.run();
        } else {
            Platform.runLater(r);
        }
    }

    /**
     * Returns the top-most overlay in this window.
     *
     * @return the active StyledOverlayPane or null if none
     */
    private StyledOverlayPane getActiveOverlay() {
        for (int i = this.getChildren().size() - 1; i >= 0; i--) {
            if (this.getChildren().get(i) instanceof StyledOverlayPane overlay) {
                return overlay;
            }
        }
        return null;
    }

    /**
     * Returns true if an overlay is currently active on this window.
     *
     * @return true if an overlay exists, false otherwise
     */
    public boolean isOverlayActive() {
        return overlayActive;
    }

    /**
     * Sets the overlay active state manually.
     *
     * @param overlayActive true if overlay is active, false otherwise
     */
    public void setOverlayActive(boolean overlayActive) {
        this.overlayActive = overlayActive;
    }

}
