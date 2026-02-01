package org.constants;

import java.io.Serializable;

/**
 * Represents the possible states of a cell on the battlefield.
 * <p>
 * The cell state indicates whether the cell contains water or a ship
 * and whether it has already been hit.
 */
public enum BattlefieldCellState implements Serializable {

    /** Empty water cell that has not been hit. */
    WATER,

    /** Water cell that has been hit by a shot. */
    WATER_HIT,

    /** Cell containing an intact ship segment. */
    SHIP,

    /** Cell containing a ship segment that has been hit. */
    SHIP_HIT
}

