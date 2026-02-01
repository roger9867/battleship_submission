package org.constants;

/**
 * Defines the available game modes in the Battleship game.
 * <p>
 * The game mode determines how many human players can participate
 * and how the game flow is controlled.
 */
public enum GameMode {

    /** Single-player mode against an AI-controlled opponent. */
    SINGLEPLAYER,

    /** Multiplayer mode can have any number of human players or AI's. */
    MULTIPLAYER,

    /** No active game mode selected. */
    NONE
}

