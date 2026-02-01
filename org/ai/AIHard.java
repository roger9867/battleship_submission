package org.ai;

import org.util.Coordinates;
import org.core.Player;
import org.ui.views.BattlefieldView;
import org.ui.CycledWindowController;
import org.constants.GameMode;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Hard difficulty AI implementation for the Battleship game.
 * <p>
 * This AI uses an advanced strategy:
 * <ul>
 *   <li>Tracks previously hit fields</li>
 *   <li>Tracks fields containing ships</li>
 *   <li>Maintains a stack of targetable fields after a hit</li>
 *   <li>Follows Battleship placement rules to mark unavailable fields</li>
 *   <li>Chooses random fields only if no targets are available</li>
 * </ul>
 */
public class AIHard implements AI {

    private int fieldSize;
    private BattlefieldView playerGrid;
    private BattlefieldView opponentGrid;
    private boolean[][] hitFields;
    private boolean[][] shipFields;
    private boolean[][] unavailableFields;
    private List<int[]> targetStack;
    private Random random;

    /**
     * Constructs a new AIHard instance with battlefield views.
     *
     * @param playerGrid   AI player's battlefield view
     * @param opponentGrid opponent's battlefield view
     */
    public AIHard(BattlefieldView playerGrid, BattlefieldView opponentGrid) {
        this.fieldSize = (int) playerGrid.getBattlefield().getFieldSize();
        this.playerGrid = playerGrid;
        this.opponentGrid = opponentGrid;

        this.hitFields = new boolean[fieldSize][fieldSize];
        this.shipFields = new boolean[fieldSize][fieldSize];
        this.unavailableFields = new boolean[fieldSize][fieldSize];

        this.targetStack = new ArrayList<>();
        this.random = new Random();
    }

    /**
     * Marks a field as containing a ship and updates unavailable and targetable fields.
     *
     * @param x x-coordinate of the ship cell
     * @param y y-coordinate of the ship cell
     */
    public void markFieldAsShip(int x, int y) {
        if (!isValid(x, y)) return;

        shipFields[x][y] = true;

        // Mark diagonal fields as unavailable
        int[][] diagonals = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};
        for (int[] d : diagonals) {
            int dx = x + d[0];
            int dy = y + d[1];
            if (isValid(dx, dy)) unavailableFields[dx][dy] = true;
        }

        // Add linear neighbors to target stack
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] dir : directions) {
            int nx = x + dir[0];
            int ny = y + dir[1];
            while (isValid(nx, ny) && !hitFields[nx][ny] && !unavailableFields[nx][ny] && !shipFields[nx][ny]) {
                boolean alreadyInStack = false;
                for (int[] c : targetStack) {
                    if (c[0] == nx && c[1] == ny) {
                        alreadyInStack = true;
                        break;
                    }
                }
                if (!alreadyInStack) targetStack.add(new int[]{nx, ny});

                nx += dir[0];
                ny += dir[1];
            }
        }
    }

    /**
     * Chooses the next field to target.
     * <p>
     * Prioritizes the target stack if it contains fields, otherwise
     * selects a random available field.
     *
     * @return an array containing the chosen field coordinates {@code [x, y]}
     */
    public int[] chooseField() {

        while (!targetStack.isEmpty()) {
            int[] cell = targetStack.remove(0);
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
     * Marks a field as hit and updates the target stack if necessary.
     *
     * @param x x-coordinate of the field
     * @param y y-coordinate of the field
     */
    public void markFieldAsHit(int x, int y) {
        if (!isValid(x, y) || hitFields[x][y]) return;

        hitFields[x][y] = true;

        if (shipFields[x][y]) {
            int[][] neighbors = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
            for (int[] n : neighbors) {
                int nx = x + n[0];
                int ny = y + n[1];
                if (isValid(nx, ny) && !hitFields[nx][ny] && !unavailableFields[nx][ny] && !shipFields[nx][ny]) {
                    boolean alreadyInStack = false;
                    for (int[] c : targetStack) {
                        if (c[0] == nx && c[1] == ny) {
                            alreadyInStack = true;
                            break;
                        }
                    }
                    if (!alreadyInStack) targetStack.add(new int[]{nx, ny});
                }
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
}
