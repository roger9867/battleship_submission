package org.ui.cycled_windows;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.DoubleBinding;
import javafx.collections.ObservableList;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.transform.Scale;
import lombok.Getter;
import lombok.Setter;
import org.util.PlacedShipInfo;
import org.core.Battlefield;
import org.util.Coordinates;
import org.core.Player;
import org.constants.ShipDirection;
import org.ui.*;
import org.ui.views.BattlefieldCellView;
import org.ui.views.BattlefieldView;
import org.ui.views.DraggableShipView;
import org.util.OffsetCalculatorForDraggables;
import org.ui.prestyled_views.StyledButton;
import org.ui.prestyled_views.StyledOverlayPane;

import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;
import java.util.Objects;

/**
 * GenericPlayerWindow is the base window for gameplay in both single-player and
 * multiplayer modes. It manages player states, battlefield views, ship placement,
 * explosions, overlays, and turn-based gameplay UI components.
 * <p>
 * This abstract class provides common functionality for:
 * - Scaling content to fit different screen resolutions.
 * - Adding overlays for game over, waiting, and player choice.
 * - Handling ship placement, translation, and visual effects.
 * - Managing main menu interactions.
 */
public abstract class GenericPlayerWindow extends CycledWindow {

    /** Player 1 object representing the local player */
    public Player player_1;

    /** Battlefield object for player 1 */
    protected Battlefield battlefieldPlayer_1;

    /** Battlefield view for player 1 */
    protected BattlefieldView battlefieldViewPlayer_1;

    /** Main menu button */
    @Getter
    protected StyledButton mainMenuButton = new StyledButton("Hauptmenü");

    /** Player 2 object representing the opponent */
    public Player player_2;

    /** Battlefield object for player 2 */
    protected Battlefield battlefieldPlayer_2;

    /** Battlefield view for player 2 */
    @Getter
    protected BattlefieldView battlefieldViewPlayer_2;

    /** Maps ship IDs to their explosion images for player 2 */
    protected Hashtable<Integer, ArrayList<ImageView>> explosionImagesForShipIdsPlayer_2 = new Hashtable<>();

    /** Indicates if the game is over */
    @Getter
    @Setter
    protected boolean gameOver = false;

    /** Base width for scaling calculations */
    protected static final double BASE_WIDTH = 1920;

    /** Base height for scaling calculations */
    protected static final double BASE_HEIGHT = 1080;

    /** Root pane containing all UI elements */
    protected Pane content = new Pane();

    /** List of ships placed by the opponent */
    @Setter
    protected List<PlacedShipInfo> placedShips = new ArrayList<>();

    /**
     * Constructor.
     *
     * @param hashcode unique identifier for this window
     */
    public GenericPlayerWindow(String hashcode) {
        super(hashcode);
        setAlignment(Pos.CENTER);

        // Fixed-size content pane
        content.setPrefSize(BASE_WIDTH, BASE_HEIGHT);
        content.setMinSize(BASE_WIDTH, BASE_HEIGHT);
        content.setMaxSize(BASE_WIDTH, BASE_HEIGHT);

        // Apply scale transform for responsive UI
        Scale scale = new Scale(1, 1, BASE_WIDTH / 2, BASE_HEIGHT / 2);
        content.getTransforms().add(scale);

        DoubleBinding scaleFactor = (DoubleBinding) Bindings.min(
                widthProperty().divide(BASE_WIDTH),
                heightProperty().divide(BASE_HEIGHT)
        );
        scale.xProperty().bind(scaleFactor);
        scale.yProperty().bind(scaleFactor);

        configureMainMenuButton();

        // Add scalable content and main menu button to the window
        this.getChildren().addAll(this.content, this.mainMenuButton);
        this.setAlignment(mainMenuButton, Pos.BOTTOM_LEFT);
        this.setMargin(mainMenuButton, new Insets(30));

        createUI();
    }

    /**
     * Configures the main menu button with size, position, and click actions.
     * Clicking shows a confirmation overlay to return to the main menu.
     */
    private void configureMainMenuButton() {
        this.mainMenuButton.setViewOrder(-9);
        this.mainMenuButton.setPrefSize(200, 80);
        this.mainMenuButton.setMinSize(180, 60);

        this.mainMenuButton.setOnAction(e -> {
            CycledWindowController.clickSound();
            StyledOverlayPane overlay = this.addOverlay("Zurück zum Hauptmenü ?");
            overlay.getOkButton().setOnMouseClicked(event -> {
                CycledWindowController.clickSound();
                CycledWindowController.startMenuMusic();
                this.resetToMainMenu();
            });
            overlay.getQuitButton().setOnMouseClicked(event -> {
                CycledWindowController.clickSound();
                this.removeAllOverlays();
            });
        });
    }

    /**
     * Recursively brings all StyledButton nodes in the given parent to the front of the UI.
     *
     * @param parent the parent node whose child buttons should be brought to front
     */
    private void bringStyledButtonsToFront(Parent parent) {
        for (Node node : parent.getChildrenUnmodifiable()) {
            if (node instanceof StyledButton) {
                node.toFront();
            }
            if (node instanceof Parent) {
                bringStyledButtonsToFront((Parent) node);
            }
        }
    }

    /**
     * Adds a game-over overlay indicating victory or defeat.
     *
     * @param victory true if player won, false otherwise
     * @return the created overlay pane
     */
    public StyledOverlayPane addGameOverOverlay(boolean victory) {
        StyledOverlayPane overlayPane = new StyledOverlayPane("");
        overlayPane.setViewOrder(-10);
        this.setOverlayActive(true);
        this.getChildren().add(overlayPane);
        overlayPane.showResult(victory);
        return overlayPane;
    }

    /**
     * Adds a fullscreen overlay indicating waiting for the opponent.
     *
     * @return the created overlay pane
     */
    public StyledOverlayPane addWaitForOpponentOverlay() {
        StyledOverlayPane overlayPane = new StyledOverlayPane("");
        overlayPane.setViewOrder(-10);
        this.setOverlayActive(true);
        this.getChildren().add(overlayPane);
        overlayPane.showWaitingOverlayFullscreen();
        bringStyledButtonsToFront(overlayPane);
        this.mainMenuButton.setOpacity(1);
        this.mainMenuButton.setMouseTransparent(false);
        this.mainMenuButton.setViewOrder(-11);
        return overlayPane;
    }

    /**
     * Creates a draggable ship image for a given size, optionally as a "destroyed" red variant.
     *
     * @param shipIsDestroyed whether to use the red destroyed ship image
     * @param size the size of the ship
     * @return a new DraggableShipView instance for this ship
     */
    protected DraggableShipView createDraggableForSize(boolean shipIsDestroyed, int size) {
        String imagePath = shipIsDestroyed
                ? getClass().getResource("/org/schiff" + size + "_red.png").toExternalForm()
                : getClass().getResource("/org/schiff" + size + ".png").toExternalForm();

        DraggableShipView draggable = null;
        if (this instanceof SinglePlayerWindow) {
            draggable = new DraggableShipView(CycledWindowController.singlePlayerSelect, size, imagePath);
            try {
                draggable.setOpacity(0);
            } catch (NullPointerException ignored) {
            }
        } else if (this instanceof MultiPlayerWindow) {
            draggable = new DraggableShipView(CycledWindowController.multiPlayerSelect, size, imagePath);
        }
        return draggable;
    }

    /**
     * Colors a ship as destroyed for player 1.
     *
     * @param shipId the ship's ID
     */
    public void colorDestroyedShipPlayer1(int shipId) {
        runOnFx(() -> {
            DraggableShipView drag = battlefieldViewPlayer_1.getPlacedDraggables().get(shipId);
            if (drag == null) {
                System.err.println("Player 1 draggable missing for shipId " + shipId);
                return;
            }

            int size = drag.getShip().getSize();
            Image redImage = new Image(
                    Objects.requireNonNull(getClass().getResource("/org/schiff" + size + "_red.png")).toExternalForm()
            );
            drag.setImage(redImage);
        });
    }

    /** Sets up the basic UI background and minimum size */
    @Override
    void createUI() {
        this.setMinSize(1980, 1020);
        this.setCenteredCoverBackground("/org/shipgrey.jpeg");
    }

    /**
     * Spawns an explosion image at the given cell coordinates on a battlefield view.
     *
     * @param battlefieldView the battlefield view
     * @param targetCoordinates the target coordinates
     */
    void spawnExplosionOnCell(BattlefieldView battlefieldView, Coordinates targetCoordinates) {
        CycledWindowController.explosionSound();
        BattlefieldCellView cell = battlefieldView.getBottomCell()[targetCoordinates.x + 1][targetCoordinates.y + 1];
        Image explosionImage = new Image(
                Objects.requireNonNull(getClass().getResourceAsStream("/org/exp.png"))
        );

        Pane shipSurface = battlefieldView.getShipDisplaySurface();
        double size = Math.min(cell.getWidth(), cell.getHeight()) * 0.8;
        Point2D scenePoint = cell.localToScene(cell.getWidth() / 2, cell.getHeight() / 2);
        Point2D targetPoint = shipSurface.sceneToLocal(scenePoint);

        ImageView explosionView = new ImageView(explosionImage);
        explosionView.setPreserveRatio(true);
        explosionView.setFitWidth(size);
        explosionView.setFitHeight(size);
        explosionView.setLayoutX(targetPoint.getX() - size / 2);
        explosionView.setLayoutY(targetPoint.getY() - size / 2);
        explosionView.setViewOrder(-100);

        shipSurface.getChildren().add(explosionView);
    }

    /** Adds the player choice overlay */
    public void addChoiceViewAsOverlay() {
        this.getChildren().add(CycledWindowController.playerChoice);
        CycledWindowController.playerChoice.setViewOrder(-8);
        this.mainMenuButton.setOpacity(1);
        this.mainMenuButton.setMouseTransparent(false);
    }

    /** Removes the top-most choice overlay */
    public void removeChoiceViewAsOverlaw() {
        ObservableList<Node> children = this.getChildren();
        if (!children.isEmpty()) {
            children.remove(children.size() - 1);
        }
    }

    /**
     * Handles translation of opponent's ships for animation/placement updates.
     * Adjusts position, rotation, and offsets for each draggable ship.
     */
    public void handleShipTranslation() {
        this.runOnFx(() -> {
            for (PlacedShipInfo shipInfo : placedShips) {
                DraggableShipView translationDrag = battlefieldViewPlayer_2.getPlacedDraggables().get(shipInfo.shipId);
                if (translationDrag == null) continue;

                BattlefieldCellView cell = battlefieldViewPlayer_2.getBottomCell(shipInfo.startYOffset, shipInfo.startXOffset);
                if (cell == null) continue;

                cell.applyCss();
                cell.layout();

                double cellWidth = cell.getWidth();
                double cellHeight = cell.getHeight();

                translationDrag.setTranslateX(0);
                translationDrag.setTranslateY(0);

                Bounds bounds = translationDrag.getBoundsInLocal();
                double dragWidth = bounds.getWidth();
                double dragHeight = bounds.getHeight();

                translationDrag.setLayoutX((cellWidth - dragWidth) / 2);
                translationDrag.setLayoutY((cellHeight - dragHeight) / 2);

                double offset = OffsetCalculatorForDraggables.getShipOffset(
                        translationDrag.getShip().getSize(),
                        battlefieldPlayer_1.getFieldSize()
                );

                switch (translationDrag.getShip().getDirection()) {
                    case UP -> translationDrag.setTranslateY(-offset);
                    case DOWN -> translationDrag.setTranslateY(+offset);
                    case LEFT -> translationDrag.setTranslateX(-offset);
                    case RIGHT -> translationDrag.setTranslateX(+offset);
                }

                DraggableShipView newDrag = createDraggableForSize(true, shipInfo.size);

                Point2D centerLocal = new Point2D(bounds.getMinX() + dragWidth / 2, bounds.getMinY() + dragHeight / 2);
                Point2D centerInScene = translationDrag.localToScene(centerLocal);
                Pane surface = battlefieldViewPlayer_2.getShipDisplaySurface();
                Point2D centerInSurface = surface.sceneToLocal(centerInScene);

                Bounds newDragBounds = newDrag.getBoundsInLocal();
                double newDragWidth = newDragBounds.getWidth();
                double newDragHeight = newDragBounds.getHeight();

                newDrag.setLayoutX(centerInSurface.getX() - newDragWidth / 2);
                newDrag.setLayoutY(centerInSurface.getY() - newDragHeight / 2);
                newDrag.setTranslateX(0);
                newDrag.setTranslateY(0);
                newDrag.setRotate(translationDrag.getRotate());
                newDrag.getShip().setDirectionTo(translationDrag.getShip().getDirection());

                battlefieldViewPlayer_2.getChildren().remove(translationDrag);
                surface.getChildren().add(newDrag);

                newDrag.setOpacity(1);
                newDrag.setMouseTransparent(true);
            }
        });
    }
}
