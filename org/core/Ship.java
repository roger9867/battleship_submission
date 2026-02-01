package org.core;

import javafx.animation.PauseTransition;
import javafx.util.Duration;
import lombok.Getter;
import org.constants.GameMode;
import org.constants.ShipDirection;
import org.ui.*;

/**
 * Represents a ship in the Battleship game.
 * <p>
 * A ship has a fixed size, health, starting coordinates, and a direction
 * in which it occupies cells on the board. The ship can take damage,
 * report which grid cells it occupies, and trigger game events when destroyed.
 */
public class Ship {

    /** Length of the ship (number of grid cells it occupies). */
    @Getter
    private final int size;

    /** Unique identifier for the ship. */
    private final int ID;

    /** Current health of the ship. When it reaches zero, the ship is destroyed. */
    private int health;

    /** X-coordinate of the ship's starting position. */
    private int startX;

    /** Y-coordinate of the ship's starting position. */
    private int startY;

    /** Direction in which the ship is placed on the board. */
    @Getter
    private ShipDirection direction = ShipDirection.RIGHT;

    /**
     * Creates a ship with the given ID and size.
     * The ship starts with full health and default direction (RIGHT).
     *
     * @param shipid   unique identifier of the ship
     * @param shipsize size (length) of the ship
     */
    public Ship(int shipid, int shipsize) {
        this.ID = shipid;
        this.size = shipsize;
        this.health = shipsize;
    }

    /**
     * Creates a ship with a specified direction, ID, and size.
     * The ship starts with full health.
     *
     * @param direction initial placement direction of the ship
     * @param id        unique identifier of the ship
     * @param size      size (length) of the ship
     */
    public Ship(ShipDirection direction, int id, int size) {
        this.direction = direction;
        this.ID = id;
        this.size = size;
        this.health = size;
    }

    /**
     * Returns the unique identifier of this ship.
     *
     * @return ship ID
     */
    public int getShipId() {
        return this.ID;
    }

    /**
     * Sets the starting X-coordinate of the ship.
     * <p>
     * This is only allowed if the ship is facing LEFT
     * and has a size of 2 or 4.
     *
     * @param xcoordinate starting X position on the board
     */
    public void setXStart(int xcoordinate) {
        if (this.getDirection() == ShipDirection.LEFT && (this.size == 2 || this.size == 4)) {
            this.startX = xcoordinate;
        }
    }

    /**
     * Sets the starting Y-coordinate of the ship.
     * <p>
     * This is only allowed if the ship is facing DOWN
     * and has a size of 2 or 4.
     *
     * @param ycoordinate starting Y position on the board
     */
    public void setYStart(int ycoordinate) {
        if (this.getDirection() == ShipDirection.DOWN && (this.size == 2 || this.size == 4)) {
            this.startY = ycoordinate;
        }
    }

    /**
     * Changes the direction of the ship.
     *
     * @param direction new direction for the ship
     */
    public void setDirectionTo(ShipDirection direction) {
        this.direction = direction;
    }

    /**
     * Calculates and returns all grid cells occupied by this ship.
     * <p>
     * The returned array contains one entry per ship segment,
     * where each entry consists of an {@code [x, y]} coordinate pair.
     *
     * @return a 2D array of occupied board coordinates
     */
    public int[][] getOccupiedCells() {
        int[][] occupied = new int[size][2];
        int x = startX;
        int y = startY;

        for (int i = 0; i < size; i++) {
            occupied[i][0] = x;
            occupied[i][1] = y;

            switch (direction) {
                case UP -> y--;
                case DOWN -> y++;
                case LEFT -> x--;
                case RIGHT -> x++;
            }
        }
        return occupied;
    }

    /**
     * Reduces the ship's health by one hit.
     * <p>
     * If the ship's health reaches zero, the ship is considered destroyed
     * and appropriate game logic is triggered depending on the active game mode
     * (singleplayer or multiplayer).
     *
     * @return {@code true} if the ship was destroyed by this hit,
     *         {@code false} otherwise
     */
    public Boolean reduceHealthByOne() {

        if (CycledWindowController.activeGameMode == GameMode.SINGLEPLAYER) {
            ((GameControllerSingleplayer) CycledWindowController.gameController)
                    .extendPlayerTurnByOne();
        }

        if (this.health >= 1) {
            this.health -= 1;

            if (this.health == 0) {
                System.out.println("Ship with ID: " + this.ID +
                        ", size: " + this.size + " has been destroyed.");

                if (CycledWindowController.activeGameMode == GameMode.SINGLEPLAYER) {

                    if (CycledWindowController.getGameController().getActivePlayer()
                            == CycledWindowController.getGameController().getPlayer_1()) {

                        // AI ship destroyed
                        CycledWindowController.singlePlayer
                                .spawnDestroyedShipPlayer2(this.ID);

                        PauseTransition delay = new PauseTransition(Duration.seconds(1.2));
                        delay.setOnFinished(e -> CycledWindowController.destructionSound());
                        delay.play();

                    } else {
                        // Player ship destroyed
                        CycledWindowController.singlePlayer
                                .colorDestroyedShipPlayer1(this.ID);
                    }
                    return true;

                } else if (CycledWindowController.activeGameMode == GameMode.MULTIPLAYER) {

                    if (CycledWindowController.getGameController().getActivePlayer()
                            != CycledWindowController.getGameController().getPlayer_1()) {

                        // Player ship destroyed
                        CycledWindowController.multiPlayer
                                .colorDestroyedShipPlayer1(this.ID);
                    }
                    return true;
                }

                System.out.println("Draggable for ID: " + this.ID +
                        " requested from Opponent");
            }
        } else {
            System.out.println("Error.");
        }
        return false;
    }
}
