package org.core;

import lombok.Getter;
import lombok.Setter;


/**
 * Abstract base class for controlling a Battleship game.
 * <p>
 * This class manages the players, the active player, and basic game flow control.
 * It serves as the parent class for specific game modes such as
 * {@link GameControllerSingleplayer} and {@link GameControllerMultiplayer}.
 */
@Getter
@Setter
public abstract class GameController {

    /**
     * The first player in the game.
     */
    protected Player player_1;

    /**
     * The second player in the game.
     */
    protected Player player_2;

    /**
     * The player whose turn is currently active.
     */
    protected Player activePlayer;

    /**
     * Flag to indicate if the current gameplay has been aborted.
     */
    protected boolean gamePlayAborted = false;

    /**
     * Starts the game. Implementation depends on the specific game mode.
     */
    public abstract void start();

    /**
     * Proceeds to the next step or turn in the game.
     * Implementation depends on the specific game mode.
     */
    public abstract void next();

    /**
     * Switches the active player to the other player.
     * Implementation depends on the specific game mode.
     */
    public abstract void switchActivePlayer();

    /**
     * Aborts the current gameplay.
     * Sets the {@link #gamePlayAborted} flag to true.
     */
    public void abortGamePlay() {
        this.gamePlayAborted = true;
    }
}

