package org.ai;

import org.core.Battlefield;
import org.util.Coordinates;
import org.core.Player;
import org.ui.views.BattlefieldView;
import org.ui.CycledWindowController;
import org.constants.GameMode;

import java.util.Random;

/**
 * Easy difficulty AI implementation for the Battleship game.
 * <p>
 * This AI selects random fields on the opponent's battlefield and
 * does not use any strategy or memory beyond avoiding repeated shots.
 */
public class AIEasy implements AI {

    /** Size of the battlefield. */
    private int fieldSize;

    /** View of the AI player's own battlefield. */
    private BattlefieldView fieldGrid;

    /** View of the opponent's battlefield. */
    private BattlefieldView opponentGrid;

    /** Data model of the AI player's battlefield. */
    private Battlefield playerFieldData;

    /** Data model of the opponent's battlefield. */
    private Battlefield opponentFieldData;

    /** Tracks which fields have already been targeted by the AI. */
    private boolean[][] hitFields;

    /**
     * Creates an easy AI instance.
     *
     * @param playerGrid   view of the AI player's battlefield
     * @param opponentGrid view of the opponent's battlefield
     */
    public AIEasy(BattlefieldView playerGrid, BattlefieldView opponentGrid) {
        this.fieldSize = (int) playerGrid.getBattlefield().getFieldSize();
        this.fieldGrid = playerGrid;
        this.opponentGrid = opponentGrid;
        this.playerFieldData = playerGrid.getBattlefield();
        this.opponentFieldData = opponentGrid.getBattlefield();
        this.hitFields = new boolean[fieldSize][fieldSize];
    }

    /**
     * Chooses a random field on the opponent's battlefield that
     * has not been targeted yet.
     *
     * @return an array containing the chosen coordinates {@code [x, y]}
     */
    public int[] chooseRandomField() {
        int size = playerFieldData.getFieldSize();
        Random random = new Random();
        int row, col;

        do {
            row = random.nextInt(size);
            col = random.nextInt(size);
        } while (hitFields[row][col]);

        markFieldAsHit(row, col);
        return new int[]{row, col};
    }

    /**
     * Executes the AI's move.
     * <p>
     * A random valid field is selected and applied to the game
     * depending on the active game mode.
     *
     * @param activePlayer the player controlled by this AI
     */
    @Override
    public void move(Player activePlayer) {
        int[] coordinates = chooseRandomField();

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
     * Marks a field as already targeted by the AI.
     *
     * @param x x-coordinate
     * @param y y-coordinate
     */
    public void markFieldAsHit(int x, int y) {
        hitFields[x][y] = true;
    }
}
