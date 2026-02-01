package org.core;

import javafx.animation.PauseTransition;
import javafx.util.Duration;
import org.constants.PlayerType;
import org.ui.CycledWindowController;
import org.ui.cycled_windows.SinglePlayerWindow;
import org.ui.cycled_windows.SinglePlayerSelectWindow;
import org.ui.prestyled_views.StyledOverlayPane;


/**
 * Game controller for the singleplayer Battleship game mode.
 * <p>
 * Manages the game flow between the human player and AI opponent.
 * Handles turn switching, delays after ship hits, game start, and game over logic.
 */
public class GameControllerSingleplayer extends GameController {

    /** Flag to delay switching the player after a ship has been hit. */
    private boolean delayPlayerSwitchAfterShipHit = false;

    /**
     * Extends the current player's turn by one if not already extended.
     * <p>
     * Used to prevent immediate player switch after a ship has been hit.
     */
    void extendPlayerTurnByOne() {
        if (!this.delayPlayerSwitchAfterShipHit) {
            this.delayPlayerSwitchAfterShipHit = true;
        }
    }

    /**
     * Starts the singleplayer game.
     * <p>
     * Initializes the battlefields, players, active player, and music.
     * Calls {@link #next()} to begin the game loop.
     */
    @Override
    public void start() {
        SinglePlayerSelectWindow selectView = CycledWindowController.singlePlayerSelect;

        CycledWindowController.refreshSinglePlayer();
        CycledWindowController.startBattleMusic();

        selectView.callNext("singleplayer");

        CycledWindowController.singlePlayer.initializeSinglePlayer(
                selectView.grids.get(selectView.getActiveFieldSize())
        );

        this.player_1 = CycledWindowController.singlePlayer.player_1;
        this.player_2 = CycledWindowController.singlePlayer.player_2;
        this.activePlayer = player_1;

        CycledWindowController.refreshSinglePlayerChoice();
        next();
    }

    /**
     * Advances the game to the next step.
     * <p>
     * Handles:
     * <ul>
     *     <li>Aborted gameplay check</li>
     *     <li>Ship translation and movement</li>
     *     <li>Game over overlay and music</li>
     *     <li>AI or player moves with delays</li>
     * </ul>
     */
    @Override
    public void next() {
        if (this.isGamePlayAborted()) return;

        SinglePlayerWindow singlePlayer = CycledWindowController.singlePlayer;

        singlePlayer.handleShipTranslation();

        if (singlePlayer.isGameOver()) {
            System.out.println("Game Over!");

            PauseTransition delay = new PauseTransition(Duration.seconds(3));
            delay.setOnFinished(event -> {

                StyledOverlayPane overlay;
                if (singlePlayer.getBattlefieldViewPlayer_2().getBattlefield().getTotalHealth() == 0) {
                    overlay = singlePlayer.addGameOverOverlay(true);
                } else {
                    overlay = singlePlayer.addGameOverOverlay(false);
                }

                overlay.getOkButton().setOnMouseClicked(e -> {
                    CycledWindowController.clickSound();
                    CycledWindowController.singlePlayer.resetToMainMenu();
                    CycledWindowController.startMenuMusic();
                });

                overlay.getQuitButton().setOnMouseClicked(e -> {
                    CycledWindowController.clickSound();
                    CycledWindowController.singlePlayer.removeAllOverlays();
                    CycledWindowController.singlePlayer.getMainMenuButton().setMouseTransparent(false);
                    CycledWindowController.singlePlayer.getMainMenuButton().setOpacity(1);
                });
            });
            delay.play();
            return;
        }

        PauseTransition pause = new PauseTransition(Duration.seconds(3.5));
        pause.setOnFinished(e -> {
            if (activePlayer.getType() == PlayerType.PLAYER) {
                singlePlayer.addChoiceViewAsOverlay();
            } else {
                activePlayer.ai.move(activePlayer);
                this.switchActivePlayer();
                next();
            }
        });
        pause.play();
    }

    /**
     * Switches the active player to the other player.
     * <p>
     * If {@link #delayPlayerSwitchAfterShipHit} is true, the switch is delayed
     * until the flag is reset.
     */
    @Override
    public void switchActivePlayer() {
        if (!this.delayPlayerSwitchAfterShipHit) {
            if (activePlayer == player_1) {
                this.activePlayer = player_2;
            } else {
                this.activePlayer = player_1;
            }
        } else {
            delayPlayerSwitchAfterShipHit = false;
        }
    }
}
