package org.ui.views;

import javafx.scene.Cursor;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import lombok.Setter;
import org.constants.ShipDirection;
import org.core.Ship;
import org.ui.cycled_windows.PlayerSelectWindow;

/**
 * Represents a draggable ship view in the Battleship game.
 * <p>
 * This class extends {@link ImageView} and allows a ship image to be
 * dragged and placed on the battlefield. It handles visual effects
 * like glow on hover, manages ship placement coordinates, and interacts
 * with the {@link PlayerSelectWindow} and ship controller for drag-and-drop
 * functionality.
 * Each {@code DraggableShipView} maintains a reference to its corresponding
 * {@link Ship} object and keeps track of its current coordinates on the battlefield.
 * A glowing effect is applied when the mouse hovers over the ship to enhance
 * user interaction.
 */
public class DraggableShipView extends ImageView {

    /**
     * The file path of the ship's image.
     */
    @Setter
    private String filePath;

    /**
     * The {@link Ship} instance represented by this draggable view.
     */
    private Ship ship = null;

    /**
     * The current coordinates of the ship on the battlefield.
     * Initialized to {-1, -1} to indicate it has not yet been placed.
     */
    private final int[] coordinates = new int[]{-1, -1};

    /**
     * Glow effect displayed when the mouse hovers over the ship.
     */
    private final DropShadow glowEffect = new DropShadow();

    /**
     * Creates a new {@code DraggableShipView} for the given player selection window.
     *
     * @param playerSelect the {@link PlayerSelectWindow} that manages ship selection and placement
     * @param shipSize     the size of the ship (number of cells it occupies)
     * @param filePath     the path to the image file representing the ship
     */
    public DraggableShipView(PlayerSelectWindow playerSelect, int shipSize, String filePath) {
        super(new Image(filePath));
        this.filePath = filePath;
        ship = new Ship(ShipDirection.RIGHT, playerSelect.getShipController().getNextId(), shipSize);

        double cellSize = 780.0 / (playerSelect.getActiveBattlefieldView().getBattlefield().getFieldSize() + 1);
        this.setFitWidth(shipSize * cellSize);
        this.setFitHeight(cellSize);

        // Configure the glow
        glowEffect.setOffsetX(0);
        glowEffect.setOffsetY(0);
        glowEffect.setColor(Color.web("#d8daaa"));
        glowEffect.setRadius(15);
        glowEffect.setSpread(0.3);

        this.hoverProperty().addListener((observable, oldValue, isHovering) -> {
            if (isHovering) {
                this.setCursor(Cursor.OPEN_HAND);
                this.setEffect(glowEffect);
            } else {
                this.setCursor(Cursor.DEFAULT);
                this.setEffect(null);
            }
        });

        this.setOnDragDetected(event -> {
            playerSelect.getShipController()
                    .setActiveCpy(
                            playerSelect.getDraggedShips()[this.ship.getSize()]
                    );
            if (this.getParent() instanceof ShipDisplaySurfaceView) {
                this.setVisible(false);
            }
            if (playerSelect.getShipController().getActiveCpy() != null) {
                BattlefieldView field =
                        playerSelect
                                .getFieldGrid(
                                        playerSelect.getActiveFieldSize()
                                );
            }
            if (this.coordinates[0] >= 0 && this.coordinates[1] >= 0) {
                playerSelect
                        .getFieldGrid(playerSelect.getActiveFieldSize())
                        .getBattlefield()
                        .removeShipPlacement(this.ship, this.coordinates[0], this.coordinates[1]);
            }

            playerSelect
                    .getFieldGrid(
                            playerSelect.getActiveFieldSize()
                    )
                    .getShipDisplaySurface()
                    .setMouseTransparent(true);

            DragCpyView cpy = playerSelect.getShipController().getActiveCpy();
            cpy.setShipDirection(this.ship.getDirection());
            cpy.setRotate(this.getRotate());
            cpy.setVisible(true);

            // Convert scene coords to local coords of topPane
            double localX = playerSelect.getTopPane().sceneToLocal(event.getSceneX(), event.getSceneY()).getX();
            double localY = playerSelect.getTopPane().sceneToLocal(event.getSceneX(), event.getSceneY()).getY();

            // Offset to center the drag copy under cursor
            double offsetX = -cpy.getBoundsInLocal().getWidth() / 2;
            double offsetY = -cpy.getBoundsInLocal().getHeight() / 2;

            cpy.setX(localX + offsetX);
            cpy.setY(localY + offsetY);

            this.startFullDrag();
            playerSelect.setCanProcessKey(true);
            playerSelect.getTopPane().getChildren().set(0, cpy);
            playerSelect
                    .getFieldGrid(playerSelect.getActiveFieldSize())
                    .getShipDisplaySurface()
                    .setMouseTransparent(true);

            if (this.coordinates[0] != -1) {
                playerSelect
                        .getFieldGrid(playerSelect.getActiveFieldSize())
                        .incrementActualShipCountsByOne(this.getShip());
                playerSelect
                        .getFieldGrid(playerSelect.getActiveFieldSize())
                        .removeDraggable(this);
            }
            if (playerSelect
                    .getFieldGrid(playerSelect.getActiveFieldSize())
                    .getActualShipCounts()[this.ship.getSize()]
                    == 1) {
                playerSelect.getShipSlots()[this.ship.getSize()]
                        .setOpacity(0.7);
                playerSelect.getShipSlots()[this.ship.getSize()]
                        .setMouseTransparent(true);
                playerSelect
                        .updateShipLabels();
            } else {
                playerSelect.getShipSlots()[this.ship.getSize()]
                        .setOpacity(1);
                playerSelect.getShipSlots()[this.ship.getSize()]
                        .setMouseTransparent(false);
                playerSelect.updateShipLabels();
            }
            playerSelect.checkStart();
        });

        this.setOnMouseReleased(e -> {
            if (playerSelect
                    .getFieldGrid(playerSelect.getActiveFieldSize())
                    .getActualShipCounts()[this.getShip().getSize()]
                    != 0) {
                playerSelect.getShipSlots()[this.ship.getSize()]
                        .setOpacity(1);
                playerSelect.getShipSlots()[this.ship.getSize()]
                        .setMouseTransparent(false);
            }
        });

        this.setOnMouseDragged((MouseEvent event) -> {
            this.setCursor(Cursor.CLOSED_HAND);
            DragCpyView draggedShip = playerSelect.getDraggedShips()[this.ship.getSize()];

            // Convert scene coordinates to local coordinates of topPane
            double localX = playerSelect.getTopPane().sceneToLocal(event.getSceneX(), event.getSceneY()).getX();
            double localY = playerSelect.getTopPane().sceneToLocal(event.getSceneX(), event.getSceneY()).getY();

            double offsetX = -draggedShip.getBoundsInLocal().getWidth() / 2;
            double offsetY = -draggedShip.getBoundsInLocal().getHeight() / 2;

            draggedShip.setX(localX + offsetX);
            draggedShip.setY(localY + offsetY);
        });

    }

    /**
     * Returns the file path of the image representing this ship.
     *
     * @return the file path as a string
     */
    String getFilePath() {
        return this.filePath;
    }

    /**
     * Returns the current coordinates of the ship on the battlefield.
     * Coordinates are represented as an array of two integers: {x, y}.
     *
     * @return an int array containing the X and Y coordinates
     */
    int[] getCoordinates() {
        return this.coordinates;
    }

    /**
     * Returns the {@link Ship} object represented by this draggable view.
     *
     * @return the Ship instance
     */
    public Ship getShip() {
        return this.ship;
    }

    /**
     * Sets the current coordinates of the ship on the battlefield.
     *
     * @param x the X-coordinate to set
     * @param y the Y-coordinate to set
     */
    void setCoordinates(int x, int y) {
        this.coordinates[0] = x;
        this.coordinates[1] = y;
    }
}


