package org.constants;

import java.io.Serializable;

/**
 * Defines the possible types of players in the Battleship game.
 * <p>
 * The player type determines how actions are controlled
 * (human input, artificial intelligence, or network-based opponent).
 */
public enum PlayerType {

    /** Human-controlled player. */
    PLAYER,

    /** Computer-controlled player using artificial intelligence. */
    AI,

    /** Player controlled by a remote opponent over a network connection. */
    NETWORK_OPPONENT
}

