package org.core;

import javafx.animation.PauseTransition;
import javafx.util.Duration;
import lombok.Getter;
import lombok.Setter;
import org.Network.Network;
import org.Network.NetworkServer;
import org.constants.PlayerType;
import org.ui.*;
import org.ui.cycled_windows.MultiPlayerWindow;
import org.ui.cycled_windows.MultiPlayerSelectWindow;
import org.ui.prestyled_views.StyledOverlayPane;
import org.util.Coordinates;

import static org.ui.CycledWindowController.multiPlayer;

/**
 * Game controller for the multiplayer Battleship game mode.
 * <p>
 * Manages the game flow between two human players or combinations of human and AI players.
 * Handles turn switching, delays, network synchronization, and game over logic.
 */
@Getter
@Setter
public class GameControllerMultiplayer extends GameController {

    /** Flag indicating whether the last move from the opponent resulted in a "miss" (zero hit). */
    private Boolean lastAnswerFromOpponentWasZero = false;

    /**
     * Starts the multiplayer game.
     * <p>
     * Initializes the multiplayer battlefield, players, sets the active player depending
     * on network role (server/client), and begins the game loop by calling {@link #next()}.
     */
    @Override
    public void start() {
        MultiPlayerSelectWindow selectView = CycledWindowController.multiPlayerSelect;
        CycledWindowController.refreshMultiPlayer();
        CycledWindowController.startBattleMusic();

        selectView.callNext("multiplayer");

        CycledWindowController.multiPlayer.initializeMultiplayer(
                selectView.grids.get(selectView.getActiveFieldSize())
        );

        this.player_1 = CycledWindowController.multiPlayer.player_1;
        this.player_2 = CycledWindowController.multiPlayer.player_2;

        if (Network.getNetworkActor() instanceof NetworkServer) {
            this.activePlayer = player_1;
        } else {
            this.activePlayer = player_2;
        }

        CycledWindowController.refreshMultiPlayerChoice();
        next();
    }

    /**
     * Advances the game to the next step.
     * <p>
     * Handles:
     * <ul>
     *     <li>Game over checks</li>
     *     <li>Player or AI moves</li>
     *     <li>Passive wait for network opponents</li>
     *     <li>Overlay management</li>
     * </ul>
     */
    @Override
    public void next() {
        PauseTransition pause = new PauseTransition(Duration.seconds(3));
        pause.setOnFinished(e -> {

            if (isGameOver()) return;

            if (this.activePlayer.getType() == PlayerType.PLAYER) {
                if (!lastAnswerFromOpponentWasZero) {
                    multiPlayer.addChoiceViewAsOverlay();
                } else {
                    multiPlayer.bringChoiceIntoEffect(activePlayer, new Coordinates(-1, -1));
                }
            } else if (this.activePlayer.getType() == PlayerType.AI) {
                if (!lastAnswerFromOpponentWasZero) {
                    activePlayer.ai.move(activePlayer);
                    next();
                } else {
                    multiPlayer.bringChoiceIntoEffect(activePlayer, new Coordinates(-1, -1));
                }
            } else {
                multiPlayer.executePassiveRoleWaitForShot();
            }
        });
        pause.play();
    }

    /**
     * Checks whether the multiplayer game is over.
     *
     * @return true if the game is over, false otherwise
     */
    boolean isGameOver() {
        MultiPlayerWindow multiPlayer = CycledWindowController.multiPlayer;

        if (multiPlayer.isGameOver()) {
            CycledWindowController.multiPlayer.removeChoiceViewAsOverlaw();
            System.out.println("Game Over!");

            PauseTransition delay = new PauseTransition(Duration.seconds(2));
            delay.setOnFinished(event -> {
                StyledOverlayPane overlay;
                if (CycledWindowController.multiPlayer.getBattlefieldViewPlayer_2().getBattlefield().getTotalHealth() == 0) {
                    overlay = multiPlayer.addGameOverOverlay(true);
                } else {
                    overlay = multiPlayer.addGameOverOverlay(false);
                }
            });
            delay.play();

            return true;
        }
        return false;
    }

    /**
     * Switches the active player to the other player.
     */
    public void switchActivePlayer() {
        if (activePlayer == player_1) {
            this.activePlayer = player_2;
        } else {
            this.activePlayer = player_1;
        }
    }
}
