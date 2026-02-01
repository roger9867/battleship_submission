package org.ai;

import org.core.Battlefield;
import org.util.Coordinates;
import org.core.Player;
import org.ui.views.BattlefieldView;
import org.ui.CycledWindowController;
import org.constants.GameMode;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Moderate difficulty AI implementation for the Battleship game.
 * <p>
 * This AI uses a basic targeting strategy:
 * <ul>
 *   <li>Tracks previously hit fields</li>
 *   <li>Tracks fields containing ships</li>
 *   <li>Maintains a hit stack for targeting neighbors of previously hit cells</li>
 *   <li>Marks diagonal fields as unavailable according to Battleship rules</li>
 *   <li>Chooses random fields if no targets are available</li>
 * </ul>
 */
public class AIModerate implements AI {

    private int fieldSize;
    private BattlefieldView playerGrid;
    private BattlefieldView opponentGrid;
    private Battlefield playerFieldData;
    private Battlefield opponentFieldData;

    private boolean[][] hitFields;
    private boolean[][] shipFields;
    private boolean[][] unavailableFields;

    private List<int[]> hitStack;

    /**
     * Constructs a new AIModerate instance with battlefield views.
     *
     * @param playerGrid   AI player's battlefield view
     * @param opponentGrid opponent's battlefield view
     */
    public AIModerate(BattlefieldView playerGrid, BattlefieldView opponentGrid) {
        this.fieldSize = (int) playerGrid.getBattlefield().getFieldSize();
        this.playerGrid = playerGrid;
        this.opponentGrid = opponentGrid;
        this.playerFieldData = playerGrid.getBattlefield();
        this.opponentFieldData = opponentGrid.getBattlefield();

        this.hitFields = new boolean[fieldSize][fieldSize];
        this.shipFields = new boolean[fieldSize][fieldSize];
        this.unavailableFields = new boolean[fieldSize][fieldSize];
        this.hitStack = new ArrayList<>();
    }

    /**
     * Marks a field as containing a ship and updates unavailable diagonal fields.
     *
     * @param x x-coordinate of the ship cell
     * @param y y-coordinate of the ship cell
     */
    public void markFieldAsShip(int x, int y) {
        if (!isValid(x, y)) return;

        shipFields[x][y] = true;

        int[][] diagonals = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};
        for (int[] d : diagonals) {
            int dx = x + d[0];
            int dy = y + d[1];
            if (isValid(dx, dy)) {
                unavailableFields[dx][dy] = true;
            }
        }
    }

    /**
     * Chooses the next field to target.
     * <p>
     * Prioritizes the hit stack for neighbors of previously hit fields.
     * If the stack is empty, selects a random available field.
     *
     * @return an array containing the chosen field coordinates {@code [x, y]}
     */
    public int[] chooseField() {
        Random random = new Random();

        while (!hitStack.isEmpty()) {
            int[] cell = hitStack.remove(0);
            int x = cell[0];
            int y = cell[1];
            if (isAvailable(x, y)) {
                markFieldAsHit(x, y);
                return new int[]{x, y};
            }
        }

        int row, col;
        do {
            row = random.nextInt(fieldSize);
            col = random.nextInt(fieldSize);
        } while (!isAvailable(row, col));

        markFieldAsHit(row, col);
        return new int[]{row, col};
    }

    /**
     * Marks a field as hit and adds available vertical and horizontal neighbors to the hit stack.
     *
     * @param x x-coordinate of the hit field
     * @param y y-coordinate of the hit field
     */
    public void markFieldAsHit(int x, int y) {
        if (!isValid(x, y)) return;

        hitFields[x][y] = true;

        int[][] neighbors = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] n : neighbors) {
            int nx = x + n[0];
            int ny = y + n[1];
            if (isValid(nx, ny) && isAvailable(nx, ny)) {
                hitStack.add(new int[]{nx, ny});
            }
        }
    }

    /**
     * Checks whether a field is available to target.
     *
     * @param x x-coordinate
     * @param y y-coordinate
     * @return true if the field is valid, not hit, not a ship, and not unavailable
     */
    private boolean isAvailable(int x, int y) {
        return isValid(x, y) && !hitFields[x][y] && !shipFields[x][y] && !unavailableFields[x][y];
    }

    /**
     * Checks whether coordinates are valid within battlefield bounds.
     *
     * @param x x-coordinate
     * @param y y-coordinate
     * @return true if inside battlefield bounds
     */
    private boolean isValid(int x, int y) {
        return x >= 0 && x < fieldSize && y >= 0 && y < fieldSize;
    }

    /**
     * Executes the AI's move for the active player.
     *
     * @param activePlayer the AI-controlled player
     */
    public void move(Player activePlayer) {
        int[] coordinates = chooseField();

        if (CycledWindowController.activeGameMode == GameMode.SINGLEPLAYER) {
            CycledWindowController.singlePlayer.bringChoiceIntoEffect(
                    activePlayer,
                    new Coordinates(coordinates[0], coordinates[1])
            );
        } else {
            CycledWindowController.multiPlayer.bringChoiceIntoEffect(
                    activePlayer,
                    new Coordinates(coordinates[0], coordinates[1])
            );
        }
    }

    /**
     * Checks if a ship is present at the specified field.
     *
     * @param x x-coordinate
     * @param y y-coordinate
     * @return true if a ship is present at the field, false otherwise
     */
    public boolean isShipAt(int x, int y) {
        return isValid(x, y) && shipFields[x][y];
    }
}
