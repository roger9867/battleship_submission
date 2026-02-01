package org.ai;

import org.core.Player;

/**
 * Defines the interface for artificial intelligence behavior in the Battleship game.
 * <p>
 * Implementations of this interface can represent different difficulty levels
 * such as easy, moderate, or hard AI opponents.
 */
public interface AI {

    /**
     * Executes a move for the AI-controlled player.
     * <p>
     * The behavior of this method depends on the AI implementation
     * (e.g. random shots for easy AI, heuristic-based logic for harder AI).
     *
     * @param activePlayer the player whose turn is currently active
     */
    void move(Player activePlayer);
}

