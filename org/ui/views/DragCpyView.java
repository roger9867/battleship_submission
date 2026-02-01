package org.ui.views;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.constants.ShipDirection;

import java.io.Serializable;

/**
 * Represents a draggable copy of a ship used during drag-and-drop operations in the Battleship game.
 * <p>
 * This class extends {@link ImageView} and is used to visually represent a ship while it is being
 * dragged by the player. Unlike {@link DraggableShipView}, this copy is temporary, non-interactive,
 * and follows the cursor during drag operations.
 */
public class DragCpyView extends ImageView {

    /**
     * The size of the ship in number of cells.
     */
    private final int shipSize;

    /**
     * The current direction of the ship.
     */
    private ShipDirection shipDirection = ShipDirection.RIGHT;

    /**
     * Creates a new {@code DragCpyView} for a ship of a given size and image file path.
     * <p>
     * The copy is initially invisible and mouse-transparent because it is only used for visual
     * feedback during dragging.
     *
     * @param shipSize the size of the ship (number of cells)
     * @param filePath the path to the image file representing the ship
     */
    public DragCpyView(int shipSize, String filePath) {
        super(new Image(filePath));
        this.shipSize = shipSize;
        this.setMouseTransparent(true);
        this.setVisible(false);
    }

    /**
     * Returns the size of the ship in number of cells.
     *
     * @return the ship size
     */
    public int getShipSize() {
        return this.shipSize;
    }

    /**
     * Returns the current direction of the ship.
     *
     * @return the ship direction as a {@link ShipDirection} enum
     */
    public ShipDirection getShipDirection() {
        return this.shipDirection;
    }

    /**
     * Sets the direction of the ship and updates its rotation accordingly.
     *
     * @param newDirection the new {@link ShipDirection} of the ship
     */
    public void setShipDirection(ShipDirection newDirection) {
        this.shipDirection = newDirection;
        updateRotation();
    }

    /**
     * Updates the rotation of the image based on the current {@link #shipDirection}.
     */
    private void updateRotation() {
        switch (shipDirection) {
            case RIGHT -> this.setRotate(0);
            case DOWN -> this.setRotate(90);
            case LEFT -> this.setRotate(180);
            case UP -> this.setRotate(270);
        }
    }

}
