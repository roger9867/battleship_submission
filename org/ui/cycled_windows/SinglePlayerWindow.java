package org.ui.cycled_windows;

import javafx.application.Platform;
import javafx.scene.Node;
import org.ai.*;
import org.constants.BattlefieldCellState;
import org.constants.PlayerType;
import org.core.*;
import org.ui.*;
import org.ui.views.BattlefieldCellView;
import org.ui.views.BattlefieldView;
import org.ui.views.DraggableShipView;
import org.util.Coordinates;
import org.util.PlacedShipInfo;
import org.util.ShipPlacer;

import java.util.ArrayList;

/**
 * Represents the single-player game window for the Battleship game.
 * <p>
 * This class handles the initialization and control of a single-player game,
 * including setting up the player's and AI's battlefields, managing turns,
 * processing shots, and updating the UI with visual effects (hits, misses, destroyed ships).
 * It extends {@link GenericPlayerWindow} and overrides the {@link #createFresh()}
 * method to return a fresh single-player window instance.
 */
public class SinglePlayerWindow extends GenericPlayerWindow {

    /**
     * Constructs a SinglePlayerWindow with a given hashcode.
     *
     * @param hashcode a unique identifier for this window instance
     */
    public SinglePlayerWindow(String hashcode) {
        super(hashcode);

    }

    /**
     * Creates a new fresh instance of SinglePlayerWindow.
     *
     * @return a fresh SinglePlayerWindow object
     */
    @Override
    public SinglePlayerWindow createFresh() {
        return new SinglePlayerWindow("singleplayer");
    }


    /**
     * Initializes the single-player game by setting up the player's battlefield,
     * the AI opponent battlefield, placing AI ships, and configuring AI difficulty.
     *
     * @param grid the player's battlefield view
     */
    public void initializeSinglePlayer(BattlefieldView grid) {
        this.runOnFx(() -> {
                    SinglePlayerSelectWindow singlePlayerSelect = CycledWindowController.singlePlayerSelect;
                    this.battlefieldViewPlayer_1 = singlePlayerSelect.getActiveBattlefieldView();
                    this.battlefieldPlayer_1 = singlePlayerSelect.getActiveBattlefieldView().getBattlefield();
                    battlefieldPlayer_2 = new Battlefield((int) grid.getBattlefield().getFieldSize(), PlayerType.AI);

                    try {
                        ShipPlacer shipPlacerOpponent = new ShipPlacer(battlefieldPlayer_2);
                        battlefieldPlayer_2.setShipPlacer(shipPlacerOpponent);

                        shipPlacerOpponent.populateField();
                        this.placedShips = shipPlacerOpponent.getPlacedShips();

                        BattlefieldView opponentGrid = new BattlefieldView(battlefieldPlayer_2);
                        this.battlefieldViewPlayer_2 = opponentGrid;

                        for (PlacedShipInfo shipInfo : placedShips) {
                            this.explosionImagesForShipIdsPlayer_2.put(shipInfo.getShipId(), new ArrayList<>());
                        }

                        opponentGrid.setLayoutY(100);
                        opponentGrid.setLayoutX(1000);
                        grid.setLayoutY(100);
                        grid.setLayoutX(60);

                        this.content.getChildren().addAll(grid, opponentGrid);

                        player_1 = battlefieldPlayer_1.getPlayer();
                        try {
                            player_2 = battlefieldPlayer_2.getPlayer();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        String aiStrengthPlayer1 = CycledWindowController.singlePlayerSelect.getStrength(1);

                        if ("Leicht".equals(aiStrengthPlayer1)) {
                            this.player_1.ai = new AIEasy(battlefieldViewPlayer_2, battlefieldViewPlayer_1);
                            System.out.println("###### Player 1 AI instantiated: AIEasy");
                        } else if ("Mittel".equals(aiStrengthPlayer1)) {
                            this.player_1.ai = new AIModerate(battlefieldViewPlayer_2, battlefieldViewPlayer_1);
                        } else {
                            this.player_1.ai = new AIHard(battlefieldViewPlayer_2, battlefieldViewPlayer_1);
                            System.out.println("###### Player 1 AI instantiated: AIHard");
                        }

                        String aiStrengthPlayer2 = CycledWindowController.singlePlayerSelect.getStrength(2);

                        if ("Leicht".equals(aiStrengthPlayer2)) {
                            this.player_2.ai = new AIEasy(battlefieldViewPlayer_1, battlefieldViewPlayer_2);
                            System.out.println("###### Player 2 AI instantiated: AIEasy");
                        } else if ("Mittel".equals(aiStrengthPlayer2)) {
                            this.player_2.ai = new AIModerate(battlefieldViewPlayer_1, battlefieldViewPlayer_2);
                            System.out.println("###### Player 2 AI instantiated: AIModerate");
                        } else {
                            this.player_2.ai = new AIHard(battlefieldViewPlayer_1, battlefieldViewPlayer_2);
                            System.out.println("###### Player 2 AI instantiated: AIHard");
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    for (Node node : grid.getChildren()) {
                        node.setMouseTransparent(true);
                    }
        });
    }

    /**
     * Spawns a destroyed ship overlay for the AI player on the UI.
     * <p>
     * Adds a red ship overlay on the battlefield view corresponding to the destroyed ship.
     * Also triggers destruction sound and updates internal data structures.
     *
     * @param shipId the ID of the destroyed ship
     */
    public void spawnDestroyedShipPlayer2(int shipId) {
        CycledWindowController.destructionSound();
        runOnFx(() -> {

            PlacedShipInfo info = placedShips.stream()
                    .filter(p -> p.shipId == shipId)
                    .findFirst()
                    .orElse(null);

            if (info == null) {
                System.err.println("No PlacedShipInfo for shipId " + shipId);
                return;
            }

            Coordinates startCoordinates = new Coordinates(
                    info.startXOffset-1,
                    info.startYOffset-1
            );
            CycledWindowController.playerChoice.addCrossesForDestroyedShipFromHit(startCoordinates);


            DraggableShipView redDrag = createDraggableForSize(true, info.size);
            redDrag.getShip().setDirectionTo(info.direction);

            switch (info.direction) {
                case RIGHT -> redDrag.setRotate(0);
                case DOWN  -> redDrag.setRotate(90);
                case LEFT  -> redDrag.setRotate(180);
                case UP    -> redDrag.setRotate(270);
            }

            BattlefieldCellView cell =
                    battlefieldViewPlayer_2.getTopCells()[info.startYOffset][info.startXOffset];

            cell.getChildren().add(redDrag);
            //redDrag.setViewOrder(-1);

            battlefieldViewPlayer_2.getPlacedDraggables()
                    .put(shipId, redDrag);

            redDrag.setOpacity(1);
            redDrag.setMouseTransparent(true);
        });
    }


    /**
     * Applies the effect of a player's shot to the battlefield.
     * <p>
     * Updates the UI to show hits, misses, explosions, and updates internal game state.
     * Handles both PlayerType.PLAYER (human) and PlayerType.AI turns.
     *
     * @param activePlayer      the player currently taking a turn
     * @param targetCoordinates the coordinates of the shot
     */
    public void bringChoiceIntoEffect(Player activePlayer, Coordinates targetCoordinates) {
        this.runOnFx(() -> {

            BattlefieldView view;
            Battlefield field;
            AI ai;
            if (activePlayer == battlefieldPlayer_1.getPlayer()) {
                view = battlefieldViewPlayer_2;
                field = battlefieldPlayer_2;
                ai = player_1.ai;
            } else {
                view = battlefieldViewPlayer_1;
                field = battlefieldPlayer_1;
                ai = player_2.ai;
            }

            BattlefieldCellView cell = view.getBottomCell(targetCoordinates.x + 1, targetCoordinates.y + 1);
            BattlefieldCellState state = field.getCellData(targetCoordinates.x, targetCoordinates.y).getFieldCellState();

            if (state == BattlefieldCellState.WATER) {

                CycledWindowController.splashSound();

                if (activePlayer.getType() == PlayerType.PLAYER) {
                    CycledWindowController.playerChoice.getChoiceGrid().updateCell(targetCoordinates.x, targetCoordinates.y, "#9a996d", false); // darker yellow
                }
            } else if (state == BattlefieldCellState.SHIP) {


                Platform.runLater(() -> {
                    spawnExplosionOnCell(view, targetCoordinates);

                });

                if (activePlayer.getType() == PlayerType.PLAYER) {
                    CycledWindowController.playerChoice.getChoiceGrid().updateCell(targetCoordinates.x, targetCoordinates.y, "#7a2f2f", true); // darker red

                }
                if (activePlayer.getType() == PlayerType.AI) {


                if (ai instanceof AIModerate) {
                    ((AIModerate) ai).markFieldAsShip(targetCoordinates.x, targetCoordinates.y);
                }
                else if (ai instanceof AIHard) {
                    ((AIHard) ai).markFieldAsShip(targetCoordinates.x, targetCoordinates.y);
                }
                }
                field.hitShip(targetCoordinates.x, targetCoordinates.y);

            }
            cell.setStyle("-fx-background-color: #2b6a86; -fx-border-color: rgba(30, 30, 30, 0.8);");
            cell.setOpacity(9);
        });
    }
}
