package org.util;

import lombok.Getter;
import lombok.Setter;

/**
 * Represents a 2D coordinate on the battlefield grid.
 */
@Getter
@Setter
public class Coordinates {

    /**
     * The X-coordinate
     */
    public int x;

    /**
     * The Y-coordinate
     */
    public int y;

    /**
     * Constructs a coordinate with the specified X and Y values.
     *
     * @param x the X-coordinate
     * @param y the Y-coordinate
     */
    public Coordinates(int x, int y) {
        this.x = x;
        this.y = y;
    }
}