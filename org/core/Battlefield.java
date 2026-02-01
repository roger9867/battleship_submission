package org.core;

import lombok.Getter;
import lombok.Setter;
import org.util.IdSetter;
import org.util.ShipPlacer;
import org.constants.BattlefieldCellState;
import org.constants.PlayerType;
import org.constants.ShipDirection;
import org.ui.CycledWindowController;
import org.constants.GameMode;

import java.util.Hashtable;

/**
 * Represents a battlefield in the Battleship game.
 * <p>
 * The battlefield manages a grid of cells, ship placement, hit detection,
 * total ship health, and game-over conditions. Each battlefield belongs
 * to a specific player and keeps track of all placed ships.
 */
@Getter
@Setter
public class Battlefield {

    /** Size of the battlefield (width and height). */
    private final int size;

    /** Sum of the remaining health of all ships on this battlefield. */
    private int totalHealth = 0;

    /** Owner of this battlefield. */
    private Player player;

    /** Utility for generating unique ship IDs. */
    private final IdSetter idSetter = new IdSetter();

    /** Helper class responsible for ship placement logic. */
    private ShipPlacer shipPlacer = null;

    /** Two-dimensional grid representing the battlefield cells. */
    private BattlefieldCell[][] battlefieldCells;

    /** All ships currently placed on the battlefield, indexed by ship ID. */
    private Hashtable<Integer, Ship> placedShips = new Hashtable<>();

    /**
     * Returns the next available unique ship ID.
     *
     * @return next ship ID
     */
    public int getNextId() {
        return this.idSetter.getNextId();
    }

    /**
     * Returns the size of the battlefield.
     *
     * @return battlefield size
     */
    public int getFieldSize() {
        return this.size;
    }

    /**
     * Returns the data stored in a specific battlefield cell.
     *
     * @param x x-coordinate
     * @param y y-coordinate
     * @return {@link BattlefieldCell} at the given coordinates
     */
    public BattlefieldCell getCellData(int x, int y) {
        return this.battlefieldCells[x][y];
    }

    /**
     * Creates a new battlefield with the given size and player type.
     * <p>
     * All cells are initialized as water and total ship health is calculated
     * based on the available ships for the given field size.
     *
     * @param fieldSize size of the battlefield
     * @param playerType type of the owning player (PLAYER, AI, NETWORK_OPPONENT)
     */
    public Battlefield(int fieldSize, PlayerType playerType) {
        this.size = fieldSize;
        this.player = new Player(playerType);
        this.battlefieldCells = new BattlefieldCell[fieldSize][fieldSize];

        for (int i = 0; i < this.size; i++) {
            for (int j = 0; j < this.size; j++) {
                battlefieldCells[i][j] = new BattlefieldCell();
            }
        }
        this.calculateTotalShipHealth();
    }

    /**
     * Calculates the total health of all ships available on this battlefield.
     * <p>
     * The total health is determined by multiplying ship counts with
     * their respective sizes.
     */
    void calculateTotalShipHealth() {
        try {
            int[] availableShipSizes = getAvailableShips();
            for (int i = 2; i <= 5; i++) {
                this.totalHealth += availableShipSizes[i] * i;
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    /**
     * Reduces the total remaining ship health by one.
     * <p>
     * If the total health reaches zero, the game is marked as over
     * depending on the active game mode.
     */
    public void reduceTotalShipHealth() {

        if (this.totalHealth > 0) {
            this.totalHealth -= 1;

            if (this.totalHealth == 0) {
                System.out.println("Game is over, all ships of this field got destroyed.");

                if (CycledWindowController.activeGameMode == GameMode.SINGLEPLAYER) {
                    CycledWindowController.singlePlayer.setGameOver(true);
                } else if (CycledWindowController.activeGameMode == GameMode.MULTIPLAYER) {
                    CycledWindowController.multiPlayer.setGameOver(true);
                }
            }
        } else {
            System.out.println("Error.");
        }
    }

    /**
     * Checks whether a ship can be placed at the given position.
     * <p>
     * The method ensures that:
     * <ul>
     *   <li>The ship stays within battlefield boundaries</li>
     *   <li>No other ships are adjacent (including diagonals)</li>
     * </ul>
     *
     * @param ship ship to place
     * @param x x-coordinate
     * @param y y-coordinate
     * @return {@code true} if placement is valid, {@code false} otherwise
     */
    public boolean checkShipPlacement(Ship ship, int x, int y) {
        int size = ship.getSize();
        ShipDirection dir = ship.getDirection();

        int startX = getAdjustedStartX(x, size, dir);
        int startY = getAdjustedStartY(y, size, dir);

        int dx = 0, dy = 0;
        switch (dir) {
            case UP -> dy = -1;
            case DOWN -> dy = 1;
            case LEFT -> dx = -1;
            case RIGHT -> dx = 1;
        }

        for (int i = 0; i < size; i++) {
            int cx = startX + dx * i;
            int cy = startY + dy * i;

            if (!inBounds(cx, cy)) return false;

            for (int nx = cx - 1; nx <= cx + 1; nx++) {
                for (int ny = cy - 1; ny <= cy + 1; ny++) {
                    if (inBounds(nx, ny)) {
                        if (battlefieldCells[nx][ny].getFieldCellState()
                                != BattlefieldCellState.WATER) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    /**
     * Checks whether the given coordinates are inside the battlefield.
     *
     * @param x x-coordinate
     * @param y y-coordinate
     * @return {@code true} if inside bounds, {@code false} otherwise
     */
    private boolean inBounds(int x, int y) {
        return x >= 0 && x < size && y >= 0 && y < size;
    }

    /**
     * Calculates the adjusted starting X-coordinate for ship placement
     * based on ship size and direction.
     *
     * @param x original x-coordinate
     * @param size ship size
     * @param direction ship direction
     * @return adjusted starting X-coordinate
     */
    int getAdjustedStartX(int x, int size, ShipDirection direction) {
        int offset = switch (size) {
            case 3, 4 -> 1;
            case 5 -> 2;
            default -> 0;
        };

        return switch (direction) {
            case LEFT -> x + offset;
            case RIGHT -> x - offset;
            default -> x;
        } - 1;
    }

    /**
     * Calculates the adjusted starting Y-coordinate for ship placement
     * based on ship size and direction.
     *
     * @param y original y-coordinate
     * @param size ship size
     * @param direction ship direction
     * @return adjusted starting Y-coordinate
     */
    int getAdjustedStartY(int y, int size, ShipDirection direction) {
        int offset = switch (size) {
            case 3, 4 -> 1;
            case 5 -> 2;
            default -> 0;
        };

        return switch (direction) {
            case UP -> y + offset;
            case DOWN -> y - offset;
            default -> y;
        } - 1;
    }

    /**
     * Places a ship on the battlefield.
     *
     * @param ship ship to place
     * @param x x-coordinate
     * @param y y-coordinate
     */
    public void setShipPlacement(Ship ship, int x, int y) {
        if (!checkShipPlacement(ship, x, y)) {
            System.err.println("Attempted to place ship in invalid location.");
            return;
        }

        int cx = getAdjustedStartX(x, ship.getSize(), ship.getDirection());
        int cy = getAdjustedStartY(y, ship.getSize(), ship.getDirection());

        ship.setXStart(cx);
        ship.setYStart(cy);
        placedShips.put(ship.getShipId(), ship);

        for (int i = 0; i < ship.getSize(); i++) {
            int cellX = cx;
            int cellY = cy;

            switch (ship.getDirection()) {
                case UP    -> cellY -= i;
                case DOWN  -> cellY += i;
                case LEFT  -> cellX -= i;
                case RIGHT -> cellX += i;
            }

            battlefieldCells[cellX][cellY].setFieldState(BattlefieldCellState.SHIP);
            battlefieldCells[cellX][cellY].setCellShipId(ship.getShipId());
        }
    }

    /**
     * Applies a hit to a ship located at the given coordinates.
     *
     * @param x x-coordinate
     * @param y y-coordinate
     * @return {@code true} if the ship was destroyed, {@code false} otherwise
     */
    public Boolean hitShip(int x, int y) {
        int shipId = this.battlefieldCells[x][y].getCellShipId();
        Ship ship = this.placedShips.get(shipId);
        Boolean shipGotDestroyed = ship.reduceHealthByOne();
        this.reduceTotalShipHealth();
        return shipGotDestroyed;
    }

    /**
     * Removes a ship from the battlefield.
     *
     * @param ship ship to remove
     * @param x x-coordinate
     * @param y y-coordinate
     */
    public void removeShipPlacement(Ship ship, int x, int y) {
        int cx = getAdjustedStartX(x, ship.getSize(), ship.getDirection());
        int cy = getAdjustedStartY(y, ship.getSize(), ship.getDirection());

        for (int i = 0; i < ship.getSize(); i++) {
            int cellX = cx;
            int cellY = cy;

            switch (ship.getDirection()) {
                case UP    -> cellY = cy - i;
                case DOWN  -> cellY = cy + i;
                case LEFT  -> cellX = cx - i;
                case RIGHT -> cellX = cx + i;
            }

            battlefieldCells[cellX][cellY].setFieldState(BattlefieldCellState.WATER);
            battlefieldCells[cellX][cellY].setCellShipId(-1);
        }

        placedShips.remove(ship.getShipId());
    }

    /**
     * Clears the battlefield and resets all ships and health values.
     */
    public void clearField() {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                battlefieldCells[i][j].setFieldState(BattlefieldCellState.WATER);
                battlefieldCells[i][j].setCellShipId(-1);
            }
        }
        placedShips.clear();
        totalHealth = 0;
        calculateTotalShipHealth();
    }

    /**
     * Returns the number of available ships for each ship size
     * based on the battlefield size.
     * <p>
     * The returned array uses the ship size as the index:
     * <ul>
     *   <li>Index 2 -> number of size-2 ships</li>
     *   <li>Index 3 -> number of size-3 ships</li>
     *   <li>Index 4 -> number of size-4 ships</li>
     *   <li>Index 5 -> number of size-5 ships</li>
     * </ul>
     *
     * @return array containing available ship counts by size
     * @throws Exception if the battlefield size is invalid
     */
    public int[] getAvailableShips() throws Exception {
        return switch (this.size) {
            case 5 -> new int[]{0, 0, 4, 0, 0, 0};
            case 6 -> new int[]{0, 0, 2, 1, 1, 0};
            case 7 -> new int[]{0, 0, 3, 1, 1, 0};
            case 8 -> new int[]{0, 0, 3, 2, 1, 0};
            case 9 -> new int[]{0, 0, 3, 2, 2, 0};
            case 10 -> new int[]{0, 0, 4, 3, 2, 1};
            case 11 -> new int[]{0, 0, 5, 3, 2, 1};
            case 12 -> new int[]{0, 0, 5, 4, 3, 1};
            case 13 -> new int[]{0, 0, 6, 4, 3, 2};
            case 14 -> new int[]{0, 0, 6, 5, 4, 3};
            case 15 -> new int[]{0, 0, 6, 6, 5, 3};
            case 16 -> new int[]{0, 0, 8, 6, 6, 3};
            case 17 -> new int[]{0, 0, 8, 7, 6, 4};
            case 18 -> new int[]{0, 0, 8, 8, 6, 5};
            case 19 -> new int[]{0, 0, 10, 9, 7, 5};
            case 20 -> new int[]{0, 0, 10, 9, 8, 6};
            case 21 -> new int[]{0, 0, 10, 10, 9, 7};
            case 22 -> new int[]{0, 0, 12, 10, 10, 8};
            case 23 -> new int[]{0, 0, 12, 11, 11, 9};
            case 24 -> new int[]{0, 0, 14, 13, 11, 9};
            case 25 -> new int[]{0, 0, 14, 13, 13, 10};
            case 26 -> new int[]{0, 0, 14, 13, 13, 10};
            case 27 -> new int[]{0, 0, 16, 14, 13, 11};
            case 28 -> new int[]{0, 0, 16, 15, 14, 13};
            case 29 -> new int[]{0, 0, 18, 17, 16, 14};
            case 30 -> new int[]{0, 0, 19, 16, 18, 15};
            default -> throw new Exception("Invalid field size");
        };
    }
}
