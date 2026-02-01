package org.core;

import lombok.Getter;
import lombok.Setter;
import org.constants.BattlefieldCellState;


/**
 * Represents a single cell on the battlefield grid in the Battleship game.
 * <p>
 * Each cell can have a state (water, ship, hit, etc.) and optionally
 * be associated with a ship ID if it contains part of a ship.
 */
@Setter
public class BattlefieldCell {

    /**
     * Current state of the cell (e.g., water, ship, hit). Defaults to WATER.
     */
    private BattlefieldCellState fieldState = BattlefieldCellState.WATER;

    /**
     * ID of the ship occupying this cell. Defaults to 0 if no ship is present.
     */
    @Getter
    private int cellShipId = 0;

    /**
     * Returns the current state of the cell.
     *
     * @return the {@link BattlefieldCellState} of this cell
     */
    public BattlefieldCellState getFieldCellState() {
        return this.fieldState;
    }

    /**
     * Returns a string representation of the cell for display purposes.
     * <p>
     * Symbols used:
     * <ul>
     *     <li>o - WATER</li>
     *     <li>O - WATER_HIT</li>
     *     <li>x - SHIP</li>
     *     <li>X - SHIP_HIT</li>
     *     <li># - unknown/invalid state</li>
     * </ul>
     *
     * @return a single-character string representing the cell's state
     */
    @Override
    public String toString() {
        if (this.fieldState == BattlefieldCellState.WATER) return "o";
        if (this.fieldState == BattlefieldCellState.WATER_HIT) return "O";
        if (this.fieldState == BattlefieldCellState.SHIP) return "x";
        if (this.fieldState == BattlefieldCellState.SHIP_HIT) return "X";
        return "#";
    }
}
