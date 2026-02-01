package org.ui.cycled_windows;

import javafx.application.Platform;
import javafx.scene.Node;
import lombok.Getter;
import lombok.Setter;
import org.Network.Network;
import org.ai.*;
import org.constants.BattlefieldCellState;
import org.constants.PlayerType;
import org.constants.ShipDirection;
import org.core.*;
import org.ui.*;
import org.ui.views.BattlefieldCellView;
import org.ui.views.BattlefieldView;
import org.ui.views.DraggableShipView;
import org.util.Coordinates;
import org.util.IdSetter;
import org.util.PlacedShipInfo;

import java.util.ArrayList;
import java.util.Comparator;

/**
 * MultiPlayerWindow handles the gameplay for a networked multiplayer game.
 * <p>
 * Extends {@link GenericPlayerWindow} and provides logic for:
 * <ul>
 *     <li>Tracking opponent ship IDs and destroyed ships</li>
 *     <li>Handling multiplayer networked turns</li>
 *     <li>Updating battlefield visuals for hits and misses</li>
 *     <li>Spawning destroyed ships</li>
 * </ul>
 */
public class MultiPlayerWindow extends GenericPlayerWindow {

    /**
     * Constructs a MultiPlayerWindow with a unique hashcode identifier.
     *
     * @param hashcode the identifier for this window
     */
    public MultiPlayerWindow(String hashcode) {
        super(hashcode);
    }

    /**
     * Creates a fresh instance of MultiPlayerWindow.
     *
     * @return a new MultiPlayerWindow instance
     */
    @Override
    public MultiPlayerWindow createFresh() {
        return new MultiPlayerWindow("multiplayer");
    }

    /**
     * Field map tracking the ship IDs for the opponent.
     * Initialized with -1 to indicate unassigned cells.
     */
    @Getter
    @Setter
    int[][] fieldMapToCollectShipInfoOfOpponent;

    /**
     * Helper for generating unique IDs for opponent ships.
     */
    IdSetter idSetterForOpponent = new IdSetter();


    void printFieldMap() {
        if (fieldMapToCollectShipInfoOfOpponent == null) {
            System.out.println("Field map is null");
            return;
        }
        for (int y = 0; y < fieldMapToCollectShipInfoOfOpponent.length; y++) {
            for (int x = 0; x < fieldMapToCollectShipInfoOfOpponent[y].length; x++) {
                System.out.printf("%3d", fieldMapToCollectShipInfoOfOpponent[y][x]);
            }
            System.out.println();
        }
    }

    /**
     * Assigns a ship ID to a specific cell in the opponent field map.
     *
     * @param shipId the ID to assign
     * @param x      the X coordinate
     * @param y      the Y coordinate
     */
    public void setShipIdInFieldMap(int shipId, int x, int y) {
        fieldMapToCollectShipInfoOfOpponent[x][y] = shipId;
    }

    /**
     * Initializes the opponent field map with default IDs (-1 for unassigned).
     *
     * @param fieldSize the size of the field
     */
    public void initializefieldMapWithDefaultId(int fieldSize) {
        this.fieldMapToCollectShipInfoOfOpponent = new int[fieldSize][fieldSize];

        for (int i = 0; i < fieldSize; i++) {
            for (int j = 0; j < fieldSize; j++) {
                final int UNINITALIZED_SHIP_ID = -1;
                this.fieldMapToCollectShipInfoOfOpponent[i][j] = UNINITALIZED_SHIP_ID;
            }
        }
    }


    /**
     * Copies a known ship ID from a neighboring cell if available.
     *
     * @param coordinatesToCheck the target coordinates
     * @return true if a ship ID was copied; false otherwise
     */
    boolean copyIdIfPartOfShipKnown(Coordinates coordinatesToCheck) {

        final int UNINITIALIZED_SHIP_ID = -1;
        int x = coordinatesToCheck.x;
        int y = coordinatesToCheck.y;

        Coordinates[] neighbors = new Coordinates[]{
                new Coordinates(x + 1, y),  // right
                new Coordinates(x, y + 1),  // down
                new Coordinates(x - 1, y),  // left
                new Coordinates(x, y - 1)   // up
        };

        Integer foundId = null;
        for (Coordinates neighbor : neighbors) {
            try {
                int neighborId = this.fieldMapToCollectShipInfoOfOpponent[neighbor.x][neighbor.y];
                if (neighborId != UNINITIALIZED_SHIP_ID) {
                    foundId = neighborId;
                    break;
                }
            } catch (ArrayIndexOutOfBoundsException ignored) {
            }
        }

        if (foundId == null) return false; // no valid neighbor found
        try {
            this.fieldMapToCollectShipInfoOfOpponent[x][y] = foundId;
        } catch (ArrayIndexOutOfBoundsException ignored) {
        }

        for (Coordinates neighbor : neighbors) {
            try {
                int neighborId = this.fieldMapToCollectShipInfoOfOpponent[neighbor.x][neighbor.y];
                if (neighborId != UNINITIALIZED_SHIP_ID) {
                    this.fieldMapToCollectShipInfoOfOpponent[neighbor.x][neighbor.y] = foundId;
                }
            } catch (ArrayIndexOutOfBoundsException ignored) {
            }
        }
        return true;
    }

    /**
     * Assigns a new ship ID to a hit if no neighbor IDs exist.
     *
     * @param targetCoordinates the coordinates of the hit
     */
    void setIdForHitShip(Coordinates targetCoordinates) {
        boolean idOfShipAlreadyAssigned = this.copyIdIfPartOfShipKnown(targetCoordinates);
        if (idOfShipAlreadyAssigned) {
            return;
        } else {
            int idInCheckedCell = idSetterForOpponent.getNextId();
            this.setShipIdInFieldMap(
                    idInCheckedCell,
                    targetCoordinates.x,
                    targetCoordinates.y
            );
        }
    }

    /**
     * Computes destroyed ship information and updates the battlefield.
     *
     * @param targetCoordinates the coordinates of the destroyed ship hit
     */
    void setShipInfoForDestruction(Coordinates targetCoordinates) {
        ArrayList<Coordinates> shipCoordinatesUnordered = this.collectAllShipCoordinates(targetCoordinates);

        for (Coordinates c : shipCoordinatesUnordered) {
            System.out.println("x: " + c.x + ", y: " + c.y);
        }
        sortShipCoordinates(shipCoordinatesUnordered);

        for (Coordinates c : shipCoordinatesUnordered) {
            System.out.println("x: " + c.x + ", y: " + c.y);
        }
        ShipDirection directionOfDestroyedShip = computeShipDirection(shipCoordinatesUnordered);
        Coordinates startCoordinates = this.computeStartShipCoordinates(directionOfDestroyedShip, shipCoordinatesUnordered);

        PlacedShipInfo placedShipInfo = new PlacedShipInfo(
                this.fieldMapToCollectShipInfoOfOpponent[targetCoordinates.x][targetCoordinates.y],
                startCoordinates.x + 1,
                startCoordinates.y + 1,
                shipCoordinatesUnordered.size(),
                directionOfDestroyedShip
        );
        CycledWindowController.multiPlayer.spawnDestroyedShipPlayer2(placedShipInfo);

        this.placedShips.add(placedShipInfo);
        this.handleShipTranslation();
    }

    /**
     * Collects all connected coordinates of a ship from a starting hit.
     *
     * @param targetCoordinates starting coordinate
     * @return list of coordinates representing the ship
     */
    ArrayList<Coordinates> collectAllShipCoordinates(Coordinates targetCoordinates) {
        ArrayList<Coordinates> collectedShipCoordinates = new ArrayList<>();
        collectedShipCoordinates.add(targetCoordinates);

        this.traceAndCollectShipIdsRight(targetCoordinates, collectedShipCoordinates);
        this.traceAndCollectShipIdsDown(targetCoordinates, collectedShipCoordinates);
        this.traceAndCollectShipIdsLeft(targetCoordinates, collectedShipCoordinates);
        this.traceAndCollectShipIdsUp(targetCoordinates, collectedShipCoordinates);

        return collectedShipCoordinates;
    }


    void traceAndCollectShipIdsRight(Coordinates targetCoordinates, ArrayList<Coordinates> collectedShipCoordinates) {
        int nextX = targetCoordinates.x + 1;
        final int UNINITIALIZED_SHIP_ID = -1;

        while (nextX < fieldMapToCollectShipInfoOfOpponent.length) {
            int shipIdFound = this.fieldMapToCollectShipInfoOfOpponent[nextX][targetCoordinates.y];
            if (shipIdFound != UNINITIALIZED_SHIP_ID) {
                collectedShipCoordinates.add(new Coordinates(nextX, targetCoordinates.y));
                nextX++;
            } else {
                return;
            }
        }
    }

    void traceAndCollectShipIdsLeft(Coordinates targetCoordinates, ArrayList<Coordinates> collectedShipCoordinates) {
        int nextX = targetCoordinates.x - 1;
        final int UNINITIALIZED_SHIP_ID = -1;

        while (nextX >= 0) {
            int shipIdFound = this.fieldMapToCollectShipInfoOfOpponent[nextX][targetCoordinates.y];
            if (shipIdFound != UNINITIALIZED_SHIP_ID) {
                collectedShipCoordinates.add(new Coordinates(nextX, targetCoordinates.y));
                nextX--;
            } else {
                return;
            }
        }
    }

    void traceAndCollectShipIdsDown(Coordinates targetCoordinates, ArrayList<Coordinates> collectedShipCoordinates) {
        int nextY = targetCoordinates.y + 1;
        final int UNINITIALIZED_SHIP_ID = -1;

        while (nextY < fieldMapToCollectShipInfoOfOpponent[0].length) {
            int shipIdFound = this.fieldMapToCollectShipInfoOfOpponent[targetCoordinates.x][nextY];
            if (shipIdFound != UNINITIALIZED_SHIP_ID) {
                collectedShipCoordinates.add(new Coordinates(targetCoordinates.x, nextY));
                nextY++;
            } else {
                return;
            }
        }
    }

    void traceAndCollectShipIdsUp(Coordinates targetCoordinates, ArrayList<Coordinates> collectedShipCoordinates) {
        int nextY = targetCoordinates.y - 1;
        final int UNINITIALIZED_SHIP_ID = -1;

        while (nextY >= 0) {
            int shipIdFound = this.fieldMapToCollectShipInfoOfOpponent[targetCoordinates.x][nextY];
            if (shipIdFound != UNINITIALIZED_SHIP_ID) {
                collectedShipCoordinates.add(new Coordinates(targetCoordinates.x, nextY));
                nextY--;
            } else {
                return;
            }
        }
    }

    /**
     * Sorts ship coordinates either horizontally or vertically.
     *
     * @param coords the ship coordinates to sort
     */
    void sortShipCoordinates(ArrayList<Coordinates> coords) {
        if (coords.size() <= 1) return;

        boolean sameX = true;
        boolean sameY = true;

        int x0 = coords.get(0).getX();
        int y0 = coords.get(0).getY();

        for (Coordinates c : coords) {
            if (c.getX() != x0) sameX = false;
            if (c.getY() != y0) sameY = false;
        }

        if (sameX) {
            coords.sort(Comparator.comparingInt(Coordinates::getY));
        } else if (sameY) {
            coords.sort(Comparator.comparingInt(Coordinates::getX));
        }
    }

    /**
     * Computes the ship direction based on its coordinates.
     *
     * @param coords the coordinates of the ship
     * @return the ship direction (LEFT, RIGHT, UP, DOWN)
     */
    ShipDirection computeShipDirection(ArrayList<Coordinates> coords) {
        if (coords == null || coords.size() < 2) {
            throw new IllegalArgumentException("Need at least 2 coordinates");
        }

        Coordinates first = coords.get(0);
        Coordinates second = coords.get(1);

        boolean horizontal = first.getY() == second.getY();
        boolean vertical = first.getX() == second.getX();

        if (!horizontal && !vertical) {
            throw new IllegalStateException("Coordinates are not aligned");
        }

        boolean random = Math.random() < 0.5;

        if (horizontal) {
            return random ? ShipDirection.LEFT : ShipDirection.RIGHT;
        } else {
            return random ? ShipDirection.UP : ShipDirection.DOWN;
        }
    }

    /**
     * Computes the starting coordinate of the ship based on direction.
     *
     * @param shipDirection      the direction of the ship
     * @param orderedCoordinates the sorted coordinates of the ship
     * @return starting coordinate for the ship
     */
    Coordinates computeStartShipCoordinates(ShipDirection shipDirection, ArrayList<Coordinates> orderedCoordinates) {
        if (shipDirection == ShipDirection.LEFT) {
            return new Coordinates(
                    orderedCoordinates.get(orderedCoordinates.size() - 1).getX(),
                    orderedCoordinates.get(orderedCoordinates.size() - 1).getY()
            );
        } else if (shipDirection == ShipDirection.UP) {
            return new Coordinates(
                    orderedCoordinates.get(orderedCoordinates.size() - 1).getX(),
                    orderedCoordinates.get(orderedCoordinates.size() - 1).getY()
            );
        }

        return orderedCoordinates.get(0);
    }


    /**
     * Initializes the multiplayer battlefield, grids, and player references.
     *
     * @param grid the local player battlefield view
     */
    public void initializeMultiplayer(BattlefieldView grid) {
        int fieldSize = grid.getBattlefield().getFieldSize();
        initializefieldMapWithDefaultId(fieldSize);

        MultiPlayerSelectWindow multiPlayerSelect = CycledWindowController.multiPlayerSelect;
        this.battlefieldViewPlayer_1 = multiPlayerSelect.getActiveBattlefieldView();
        this.battlefieldPlayer_1 = multiPlayerSelect.getActiveBattlefieldView().getBattlefield();
        battlefieldPlayer_2 = new Battlefield((int) grid.getBattlefield().getFieldSize(), PlayerType.NETWORK_OPPONENT);

        try {
            BattlefieldView opponentGrid = new BattlefieldView(battlefieldPlayer_2);
            this.battlefieldViewPlayer_2 = opponentGrid;

            opponentGrid.setLayoutY(100);
            opponentGrid.setLayoutX(940);
            grid.setLayoutY(100);
            grid.setLayoutX(120);

            this.content.getChildren().addAll(grid, opponentGrid);

            player_1 = battlefieldPlayer_1.getPlayer();
            if (player_1 == null) {
                System.out.println("Player 1 is null in multiplayer after def");
            } else {
                System.out.println("Player 1 is not null in multiplayer after def");
            }

            try {
                player_2 = battlefieldPlayer_2.getPlayer();
                if (player_2 == null) {
                    System.out.println("Player 2 is null in multiplayer after def");
                } else {
                    System.out.println("Player 2 is not null in multiplayer after def");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            String aiStrength = CycledWindowController.multiPlayerSelect.getPlayer1Strength();

            if ("Leicht".equals(aiStrength)) {
                this.player_1.ai = new AIEasy(battlefieldViewPlayer_2, battlefieldViewPlayer_1);
                System.out.println("###### Player 1 AI instantiated: AIEasy");
            } else if ("Mittel".equals(aiStrength)) {
                this.player_1.ai = new AIModerate(battlefieldViewPlayer_2, battlefieldViewPlayer_1);
                System.out.println("###### Player 1 AI instantiated: AIModerate");
            } else {
                this.player_1.ai = new AIHard(battlefieldViewPlayer_2, battlefieldViewPlayer_1);
                System.out.println("###### Player 1 AI instantiated: AIHard");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        for (Node node : grid.getChildren()) {
            node.setMouseTransparent(true);
        }

    }


    /**
     * Executes a player choice for attacking or waiting, using threads for network handling.
     *
     * @param activePlayer      the active player
     * @param targetCoordinates coordinates chosen for attack
     */
    public void bringChoiceIntoEffect(Player activePlayer, Coordinates targetCoordinates) {
        System.out.println("Bring choice into effect called for " + activePlayer);

        Thread networkThread = new Thread(() -> {
            bringChoiceInternal(activePlayer, targetCoordinates);
        }, "bring-choice-network-thread");

        networkThread.setDaemon(true);
        networkThread.start();
    }


    private void bringChoiceInternal(Player activePlayer, Coordinates targetCoordinates) {
        GameControllerMultiplayer controllerMultiplayer =
                (GameControllerMultiplayer) CycledWindowController.gameController;

        if (activePlayer == battlefieldPlayer_1.getPlayer()) {

            System.out.println("Its Player 1's turn to shoot or pass");

            if (controllerMultiplayer.getLastAnswerFromOpponentWasZero() == true) {
                System.out.println("--> last answer == 0 , send pass");
                executeChoicePlayer1AfterGot0();
                controllerMultiplayer.setLastAnswerFromOpponentWasZero(false);
            } else {
                System.out.println("--> last answer != 0, shoot ...");
                execucteChoiceForPlayer1IfShooting(activePlayer, targetCoordinates);
            }
        }
        else if (activePlayer == battlefieldPlayer_2.getPlayer()) {
            System.out.println("Its Player 1's turn to wait, execute passive() ...");
            executeChoiceForPlayerPassive(activePlayer, targetCoordinates);
        }
    }


    void executeChoicePlayer1AfterGot0() {
        GameControllerMultiplayer controllerMultiplayer =
                (GameControllerMultiplayer) CycledWindowController.gameController;

        Network.getNetworkActor().sendPass();

        controllerMultiplayer.switchActivePlayer();
        controllerMultiplayer.next();
    }


    void execucteChoiceForPlayer1IfShooting(Player activePlayer, Coordinates targetCoordinates) {

        BattlefieldView view =
                (activePlayer == battlefieldPlayer_1.getPlayer())
                        ? CycledWindowController.multiPlayer.battlefieldViewPlayer_2
                        : CycledWindowController.multiPlayer.battlefieldViewPlayer_1;

        Battlefield field = view.getBattlefield();
        BattlefieldCellView cell = view.getBottomCell(targetCoordinates.x + 1, targetCoordinates.y + 1);

        int networkAnswerCode =
                Network.getNetworkActor().shootAndWaitForAnswer(targetCoordinates.x, targetCoordinates.y);

        System.out.println("Player 1 shot and got answer: " + networkAnswerCode);

        GameControllerMultiplayer controllerMultiplayer =
                (GameControllerMultiplayer) CycledWindowController.gameController;

        if (networkAnswerCode == 1 || networkAnswerCode == 2) {

            setIdForHitShip(targetCoordinates);
            Platform.runLater(() -> {
                spawnExplosionOnCell(view, targetCoordinates);
            });

            if (activePlayer == battlefieldPlayer_1.getPlayer()) {
                if (activePlayer.ai instanceof AIModerate) {
                    ((AIModerate) activePlayer.ai).markFieldAsShip(targetCoordinates.x, targetCoordinates.y);
                } else if (activePlayer.ai instanceof AIHard) {
                    ((AIHard) activePlayer.ai).markFieldAsShip(targetCoordinates.x, targetCoordinates.y);
                }
            }
            this.battlefieldPlayer_2.reduceTotalShipHealth();

            if (networkAnswerCode == 2) {
                setShipInfoForDestruction(targetCoordinates);
                CycledWindowController.destructionSound();

            }

            this.printFieldMap();
            controllerMultiplayer.setLastAnswerFromOpponentWasZero(false);
            System.out.println("Last Anwer to 0 -> false ");

            Platform.runLater(() ->
                    CycledWindowController.playerChoice
                            .getChoiceGrid()
                            .updateCell(targetCoordinates.x, targetCoordinates.y, "#7a2f2f", true)// red

            );

        } else if (networkAnswerCode == 0) {
            CycledWindowController.splashSound();
            controllerMultiplayer.setLastAnswerFromOpponentWasZero(true);
            System.out.println("Last Anwer to 0 -> true ");

            Platform.runLater(() ->
                    CycledWindowController.playerChoice
                            .getChoiceGrid()
                            .updateCell(targetCoordinates.x, targetCoordinates.y, "#9a996d", false) // yellow
            );
        }

        colorCellDarkerBlue(cell);
    }


    void executeChoiceForPlayerPassive(Player activePlayer, Coordinates targetCoordinates) {
        BattlefieldView view =
                (activePlayer == battlefieldPlayer_1.getPlayer())
                        ? CycledWindowController.multiPlayer.battlefieldViewPlayer_2
                        : CycledWindowController.multiPlayer.battlefieldViewPlayer_1;

        Battlefield field = view.getBattlefield();
        BattlefieldCellView cell = view.getBottomCell(targetCoordinates.x + 1, targetCoordinates.y + 1);

        BattlefieldCellState state =
                field.getCellData(targetCoordinates.x, targetCoordinates.y).getFieldCellState();

        int answerCode;
        if (state == BattlefieldCellState.SHIP) {
            boolean destroyed = field.hitShip(targetCoordinates.x, targetCoordinates.y);
            answerCode = destroyed ? 2 : 1;
            Platform.runLater(() -> {
                spawnExplosionOnCell(
                        view,
                        targetCoordinates);
            });

            if (activePlayer == battlefieldPlayer_1.getPlayer()) {
                if (activePlayer.ai instanceof AIModerate) {
                    ((AIModerate) activePlayer.ai).markFieldAsShip(targetCoordinates.x, targetCoordinates.y);
                } else if (activePlayer.ai instanceof AIHard) {
                    ((AIHard) activePlayer.ai).markFieldAsShip(targetCoordinates.x, targetCoordinates.y);
                }
            }

        } else {
            answerCode = 0;
            CycledWindowController.splashSound();
        }

        Network.getNetworkActor().answerAfterShot(answerCode);
        colorCellDarkerBlue(cell);
    }


    public int computeOffsetForDirection(int size, ShipDirection direction) {
        int offset = 0;

        switch (size) {
            case 2 -> offset = 0;
            case 3 -> offset = 1;
            case 4 -> offset = 1;
            case 5 -> offset = 2;
            default -> offset = 0;
        }

        switch (direction) {
            case LEFT, UP -> offset = -offset; // move negatively for left/up
            case RIGHT, DOWN -> offset = offset; // positive for right/down
        }


        return offset;
    }

    /**
     * Spawns the visual representation of a destroyed opponent ship.
     *
     * @param info the ship info for destruction
     */
    public void spawnDestroyedShipPlayer2(PlacedShipInfo info) {
        runOnFx(() -> {
            Coordinates startCoordinates = new Coordinates(
                    info.startXOffset - 1,
                    info.startYOffset - 1
            );

            var allShipCoordinates = collectAllShipCoordinates(startCoordinates);

            for (var coordinates : allShipCoordinates) {
                CycledWindowController.playerChoice.placeCrossInCell(
                        CycledWindowController.playerChoice.getChoiceGrid().getCell(coordinates.x, coordinates.y)
                );
            }

            DraggableShipView redDrag = createDraggableForSize(true, info.size);
            redDrag.getShip().setDirectionTo(info.direction);

            switch (info.direction) {
                case RIGHT -> redDrag.setRotate(0);
                case DOWN -> redDrag.setRotate(90);
                case LEFT -> redDrag.setRotate(180);
                case UP -> redDrag.setRotate(270);
            }

            int correctedY;
            if (info.direction == ShipDirection.UP || info.direction == ShipDirection.DOWN) {

                correctedY = info.startYOffset + computeOffsetForDirection(info.size, info.direction);
            } else {
                correctedY = info.startYOffset;
            }

            int correctedX;
            if (info.direction == ShipDirection.RIGHT || info.direction == ShipDirection.LEFT) {

                correctedX = info.startXOffset + computeOffsetForDirection(info.size, info.direction);
            } else {
                correctedX = info.startXOffset;
            }

            BattlefieldCellView cell =
                    battlefieldViewPlayer_2.getTopCells()[correctedY][correctedX];


            cell.getChildren().add(redDrag);
            battlefieldViewPlayer_2.getPlacedDraggables()
                    .put(info.getShipId(), redDrag);

            redDrag.setOpacity(1);
            redDrag.setMouseTransparent(true);

            DraggableShipView storedDrag = battlefieldViewPlayer_2.getPlacedDraggables().get(info.getShipId());
        });
    }

    /**
     * Colors a battlefield cell darker blue for hit/miss feedback.
     *
     * @param cell the cell to color
     */
    void colorCellDarkerBlue(BattlefieldCellView cell) {
        Platform.runLater(() -> {
            cell.setStyle(
                    "-fx-background-color: #2b6a86; " +
                            "-fx-border-color: rgba(30, 30, 30, 0.8);"
            );
            cell.setOpacity(1);
        });
    }


    /**
     * Waits for the opponent's shot in multiplayer and applies the resulting effects.
     */
    public void executePassiveRoleWaitForShot() {
        GameControllerMultiplayer controllerMultiplayer =
                (GameControllerMultiplayer) CycledWindowController.gameController;

        Thread networkThread = new Thread(() -> {

            Platform.runLater(this::addWaitForOpponentOverlay);
            Coordinates targetCoordinates = Network.getNetworkActor().waitForShot();
            Platform.runLater(this::removeAllOverlays);

            if (targetCoordinates.getX() == -1 && targetCoordinates.getY() == -1) {
                controllerMultiplayer.switchActivePlayer();
            } else {

                Platform.runLater(() -> {
                    CycledWindowController.multiPlayer.bringChoiceIntoEffect(
                            controllerMultiplayer.getActivePlayer(),
                            targetCoordinates
                    );

                });
            }
            System.out.println("Next() from executePassive called ..");
            controllerMultiplayer.next();
        });
        networkThread.setDaemon(true);
        networkThread.start();
    }
}
