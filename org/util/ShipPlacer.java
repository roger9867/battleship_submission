package org.util;

import java.io.Serializable;
import java.util.*;

import lombok.Getter;
import org.constants.ShipDirection;
import org.core.Battlefield;
import org.core.Ship;

/**
 * Defines a helper class for ship placement.
 * <p>
 * Can fill a battlefield with random ships for the singleplayer AI.
 */
@Getter
public class ShipPlacer  {

    private final int fieldSize;
    private final int[] availableShipSizes;
    private Battlefield field;
    private IdSetter idSetter = new IdSetter();
    private final List<PlacedShipInfo> placedShipInfos = new ArrayList<>();

    private final boolean[][] availableStartCells;
    private final Random random = new Random();

    public ShipPlacer(Battlefield field) throws Exception {
        this.field = field;
        this.fieldSize = field.getFieldSize();
        this.availableShipSizes = field.getAvailableShips();
        this.availableStartCells = new boolean[fieldSize][fieldSize];

        // Initialize all cells as available
        for (int i = 0; i < fieldSize; i++) {
            for (int j = 0; j < fieldSize; j++) {
                availableStartCells[i][j] = true;
            }
        }
    }

    private int[] getRandomAvailableCell() {
        List<int[]> available = new ArrayList<>();
        for (int x = 0; x < fieldSize; x++) {
            for (int y = 0; y < fieldSize; y++) {
                if (availableStartCells[x][y]) {
                    available.add(new int[]{x, y});
                }
            }
        }

        if (available.isEmpty()) return null;

        return available.get(random.nextInt(available.size()));
    }


    private boolean[][] cloneBooleanGrid(boolean[][] grid) {
        boolean[][] copy = new boolean[grid.length][];
        for (int i = 0; i < grid.length; i++) {
            copy[i] = grid[i].clone();
        }
        return copy;
    }

    private void markShipAndAdjacentCells(Ship ship) {
        int[][] coords = ship.getOccupiedCells();

        for (int[] c : coords) {
            int x = c[0];
            int y = c[1];

            // ✅ Only mark if within bounds
            if (x >= 0 && y >= 0 && x < fieldSize && y < fieldSize) {
                availableStartCells[x][y] = false;
            }

            // ✅ Only mark adjacent if within bounds
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    int nx = x + dx;
                    int ny = y + dy;

                    if (nx >= 0 && ny >= 0 && nx < fieldSize && ny < fieldSize) {
                        availableStartCells[nx][ny] = false;
                    }
                }
            }
        }
    }

    private void resetField() {
        field.clearField();  // Use method that clears the field IN-PLACE
        idSetter = new IdSetter();
        placedShipInfos.clear();
        // Reset availableStartCells
        for (int i = 0; i < fieldSize; i++) {
            for (int j = 0; j < fieldSize; j++) {
                availableStartCells[i][j] = true;
            }
        }
    }

    public List<PlacedShipInfo> getPlacedShips() {
        return placedShipInfos;
    }

    /**
     * Fill the provided battlefield with ships.
     */
    public void populateField() {
        List<Integer> ships = new ArrayList<>();
        for (int size = availableShipSizes.length - 1; size >= 2; size--) {
            for (int count = 0; count < availableShipSizes[size]; count++) {
                ships.add(size);
            }
        }

        if (placeAllShips(ships) == false) {
            System.out.println("Failed to populate field with all ships.");
        }
    }

    private boolean placeAllShips(List<Integer> shipSizes) {
        int maxRetries = 1000; // Max number of full retries to avoid infinite loops
        int retries = 0;

        while (retries++ < maxRetries) {
            resetField(); // Clear everything before each attempt
            boolean allPlaced = true;

            for (int size : shipSizes) {
                if (placeShipWithBacktracking(size) == false) {
                    allPlaced = false;
                    break; // Failed to place a ship, restart field
                }
            }

            if (allPlaced) {
                return true;
            } else {
                System.out.println("Restarting field (attempt " + retries + ")");
            }
        }

        System.out.println("Failed to place all ships after " + maxRetries + " attempts.");
        return false;
    }

    private boolean placeShipWithBacktracking(int shipSize) {
        boolean[][] backup = cloneBooleanGrid(availableStartCells);
        int attemptLimit = 500;
        int attempts = 0;

        while (attempts++ < attemptLimit) {
            int[] cell = getRandomAvailableCell();
            if (cell == null) return false;

            if (tryPlaceShipAt(cell[0], cell[1], shipSize)) {
                return true;
            }
        }

        // Backtrack if placement fails
        System.out.println("Backtracking for ship size " + shipSize);
        for (int i = 0; i < fieldSize; i++) {
            System.arraycopy(backup[i], 0, availableStartCells[i], 0, fieldSize);
        }
        return false;
    }

    private boolean tryPlaceShipAt(int x, int y, int shipSize) {
        List<ShipDirection> directions = new ArrayList<>(Arrays.asList(ShipDirection.values()));
        Collections.shuffle(directions);

        for (ShipDirection dir : directions) {
            Ship ship = new Ship(idSetter.getNextId(), shipSize);
            ship.setDirectionTo(dir);

            if (field.checkShipPlacement(ship, x, y)) {
                field.setShipPlacement(ship, x, y);
                markShipAndAdjacentCells(ship);

                // Save the successful placement info
                placedShipInfos.add(new PlacedShipInfo(ship.getShipId(), x, y, shipSize, dir));
                System.out.println("Placed ship size " + shipSize + " at (" + x + "," + y + ") facing " + dir);
                return true;
            }
        }

        availableStartCells[x][y] = false; // No valid direction: mark cell as tried
        idSetter.revertToPrevious();
        return false;
    }
}
