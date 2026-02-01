package org.core;

import lombok.Getter;
import lombok.Setter;
import org.ai.AI;
import org.constants.PlayerType;

import lombok.Getter;
import lombok.Setter;

/**
 * Represents a player in the Battleship game.
 * <p>
 * A player can be a human, AI, or network opponent, defined by {@link PlayerType}.
 * If the player is an AI, it may have an {@link AI} strategy assigned.
 */
public class Player {

    /** Type of the player (PLAYER, AI, or NETWORK_OPPONENT). */
    @Getter
    @Setter
    private PlayerType type;

    /** AI strategy assigned to the player, null if human or network opponent. */
    public AI ai = null;

    /**
     * Constructs a new Player with the given type.
     *
     * @param playerType the type of the player ({@link PlayerType})
     */
    public Player(PlayerType playerType) {
        this.type = playerType;
    }
}

