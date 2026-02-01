package org.util;

import lombok.Getter;
import org.constants.ShipDirection;

import java.io.Serializable;


/**
 * Defines a helper class to hold ship info of already placed ships
 */
@Getter
public class PlacedShipInfo {

    /** The X-coordinate of the ship's starting position on the battlefield grid. */
    public final int startXOffset;

    /** The Y-coordinate of the ship's starting position on the battlefield grid. */
    public final int startYOffset;

    /** The size of the ship (number of cells it occupies). */
    public final int size;

    /** The direction/orientation of the ship (UP, DOWN, LEFT, RIGHT). */
    public final ShipDirection direction;

    /** The unique identifier of the ship. */
    public final int shipId;

    /**
     * Constructs a new PlacedShipInfo object.
     *
     * @param shipId the unique ID of the ship
     * @param startXOffset the X-coordinate of the ship's starting cell
     * @param startYOffset the Y-coordinate of the ship's starting cell
     * @param size the size of the ship (number of cells)
     * @param direction the direction the ship is facing
     */
    public PlacedShipInfo(int shipId, int startXOffset, int startYOffset, int size, ShipDirection direction) {
        this.startXOffset =  startXOffset;
        this.startYOffset = startYOffset;
        this.size = size;
        this.direction = direction;
        this.shipId = shipId;
    }

    @Override
    public String toString() {
        return "PlacedShipInfo{" +
                "startX=" + startXOffset +
                ", startY=" + startYOffset +
                ", size=" + size +
                ", direction=" + direction +
                '}';
    }
}
