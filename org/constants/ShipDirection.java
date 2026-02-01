package org.constants;

import java.io.Serializable;

/**
 * Defines the possible directions a ship can be oriented on the battlefield.
 * <p>
 * The direction determines how a ship occupies cells starting from
 * its initial position.
 */
public enum ShipDirection implements Serializable {

    /** Ship is oriented upwards (decreasing Y-coordinate). */
    UP,

    /** Ship is oriented downwards (increasing Y-coordinate). */
    DOWN,

    /** Ship is oriented to the left (decreasing X-coordinate). */
    LEFT,

    /** Ship is oriented to the right (increasing X-coordinate). */
    RIGHT
}

