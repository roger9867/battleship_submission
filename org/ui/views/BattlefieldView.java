package org.ui.views;

import javafx.geometry.Pos;
import javafx.scene.layout.*;
import lombok.Getter;
import lombok.Setter;
import org.constants.GameMode;
import org.core.Battlefield;
import org.core.Ship;
import org.ui.CycledWindowController;
import org.ui.prestyled_views.StyledLabel;

import java.io.Serializable;
import java.util.Hashtable;
import java.util.Optional;


/**
 * Represents the main battlefield grid in the Battleship game.
 * <p>
 * The {@code BattlefieldView} manages both the visual grid of {@link BattlefieldCellView} cells
 * and the placement of draggable ships ({@link DraggableShipView}) on the battlefield.
 * It handles grid initialization, labeling, ship placement, hover effects, and coordination
 * with the {@link ShipDisplaySurfaceView} for drag-and-drop operations.
 * This class maintains references to both the top and bottom layers of cells,
 * a ship display surface, and tracks the state of placed ships through a
 * {@link Hashtable} of {@link DraggableShipView} objects.
 */
@Getter
public class BattlefieldView extends Pane {

    /**
     * Indicates whether hover state is currently active for the battlefield.
     */
    @Getter
    private boolean hoverState = true;

    /**
     * The currently touched cell during drag-and-drop operations.
     */
    private BattlefieldCellView touchedCell = null;

    /**
     * Tracks the number of ships of each size that remain available for placement.
     */
    @Setter
    private int[] actualShipCounts = null;

    /**
     * Stores all ships currently placed on this battlefield, keyed by ship ID.
     */
    private final Hashtable<Integer, DraggableShipView> placedDraggables = new Hashtable<>();

    /**
     * The underlying {@link Battlefield} data model.
     */
    private final Battlefield battlefield;

    /**
     * The top layer grid of cells, used for UI overlays and drag feedback.
     */
    private final GridPane topGrid = new GridPane();

    /**
     * The bottom layer grid of cells, representing the actual playable battlefield.
     */
    private final GridPane bottomGrid = new GridPane();

    /**
     * The surface used to display draggable ships on top of the grid.
     */
    @Getter
    private final ShipDisplaySurfaceView shipDisplaySurface = new ShipDisplaySurfaceView();

    /**
     * 2D array of bottom cells representing the battlefield.
     */
    private final BattlefieldCellView[][] bottomCell;

    /**
     * 2D array of top cells used for hover and drag effects.
     */
    private final BattlefieldCellView[][] topCells;


    /**
     * Adds a draggable ship to the internal storage of placed ships.
     *
     * @param draggable the {@link DraggableShipView} to add
     */
    void addDraggable(DraggableShipView draggable) {
        this.placedDraggables.put(draggable.getShip().getShipId(), draggable);
    }

    /**
     * Removes a draggable ship from internal storage.
     *
     * @param draggable the {@link DraggableShipView} to remove
     */
    void removeDraggable(DraggableShipView draggable) {
        this.placedDraggables.remove(Optional.of(draggable.getShip().getShipId()));
    }

    /**
     * Sets whether the battlefield is currently in hover state.
     *
     * @param isHover {@code true} if hover is active, {@code false} otherwise
     */
    void setIsHover(Boolean isHover) {
        this.hoverState = isHover;
    }

    /**
     * Associates a {@link BattlefieldCellView} with a specific coordinate in the bottom grid.
     *
     * @param cell the cell to set
     * @param x    the row index
     * @param y    the column index
     */
    void setBottomCell(BattlefieldCellView cell, int x, int y) {
        this.bottomCell[x][y] = cell;
    }

    /**
     * Sets the currently touched cell during drag-and-drop.
     *
     * @param cell the {@link BattlefieldCellView} being touched
     */
    void setTouchedCell(BattlefieldCellView cell) {
        this.touchedCell = cell;
    }

    /**
     * Retrieves the {@link BattlefieldCellView} at the given coordinates in the bottom grid.
     *
     * @param x the row index
     * @param y the column index
     * @return the {@link BattlefieldCellView} at the coordinates, or {@code null} if out of bounds
     */
    public BattlefieldCellView getBottomCell(int x, int y) {
        if (x < 0 || y < 0 || x >= bottomCell.length || y >= bottomCell[0].length) {
            return null;
        }
        return this.bottomCell[x][y];
    }

    /**
     * Creates a temporary {@link DraggableShipView} used for drag-and-drop operations.
     * <p>
     * The created ship has opacity 0 and is used as a placeholder for visual drag feedback.
     *
     * @return a new {@link DraggableShipView} matching the currently active ship size
     */
    DraggableShipView createDummyDraggable() {

        int size = 0;
        if (CycledWindowController.activeGameMode == GameMode.SINGLEPLAYER) {
            size = CycledWindowController.singlePlayerSelect.getShipController().getActiveCpy().getShipSize();
        } else if (CycledWindowController.activeGameMode == GameMode.MULTIPLAYER) {
            size = CycledWindowController.multiPlayerSelect.getShipController().getActiveCpy().getShipSize();
        }

        String imagePath = switch (size) {
            case 2 -> "/org/schiff2.png";
            case 3 -> "/org/schiff3.png";
            case 4 -> "/org/schiff4.png";
            case 5 -> "/org/schiff5.png";
            default -> throw new IllegalArgumentException("Unsupported ship size: " + size);
        };

        if (CycledWindowController.activeGameMode == GameMode.SINGLEPLAYER) {
            return new DraggableShipView(CycledWindowController.singlePlayerSelect, size, getClass().getResource(imagePath).toExternalForm());
        } else if (CycledWindowController.activeGameMode == GameMode.MULTIPLAYER) {
            return new DraggableShipView(CycledWindowController.multiPlayerSelect, size, getClass().getResource(imagePath).toExternalForm());
        }
        return null;
    }

    /**
     * Constructs a new {@code BattlefieldView} for a given {@link Battlefield}.
     * <p>
     * Initializes the top and bottom grids, fills them with {@link BattlefieldCellView} cells,
     * sets up labels for rows and columns, and prepares the ship display surface.
     * </p>
     *
     * @param battlefield the underlying battlefield data
     */
    public BattlefieldView(Battlefield battlefield) {
        this.battlefield = battlefield;

        this.topCells = new BattlefieldCellView[battlefield.getFieldSize() + 2][battlefield.getFieldSize() + 2];
        this.bottomCell = new BattlefieldCellView[battlefield.getFieldSize() + 2][battlefield.getFieldSize() + 2];

        try {
            this.actualShipCounts = battlefield.getAvailableShips();
        } catch (Exception ignored) {
        }

        // Grid initialization
        prepareTopGrid();
        prepareBottomGrid();
        fillGridsWithCells();
        prepareShipDisplaySurface();

        int fieldSize = battlefield.getFieldSize();
        double totalPaneSize = 895.0;
        double cellSize = totalPaneSize / (fieldSize + 2);
        double backgroundSize = cellSize * fieldSize;

        this.getChildren().addAll(shipDisplaySurface, topGrid, bottomGrid);
        this.setMaxSize(895, 895);
        this.setMinSize(895, 895);
    }

    /**
     * Prepares the bottom grid with view order, transparency, size, and shadow effect.
     */
    void prepareBottomGrid() {
        this.bottomGrid.setViewOrder(+1);
        this.bottomGrid.setMouseTransparent(true);
        this.bottomGrid.setMaxSize(895, 895);
        this.bottomGrid.setMinSize(895, 895);
        this.bottomGrid.setStyle("-fx-effect: dropshadow(three-pass-box, grey, 10 , 0, 0, 0);");
    }

    /**
     * Prepares the top grid with view order and size.
     */
    void prepareTopGrid() {
        this.topGrid.setViewOrder(-1);
        this.topGrid.setMaxSize(895, 895);
        this.topGrid.setMinSize(895, 895);
    }

    /**
     * Prepares the ship display surface for showing draggable ships.
     */
    void prepareShipDisplaySurface() {
        this.shipDisplaySurface.setViewOrder(-2);
    }

    /**
     * Fills both top and bottom grids with {@link BattlefieldCellView} cells,
     * sets labels for rows and columns, and styles playable cells.
     */
    void fillGridsWithCells() {
        RowConstraints rowConstraints = new RowConstraints();
        rowConstraints.setPercentHeight(10);
        ColumnConstraints columnConstraints = new ColumnConstraints();
        columnConstraints.setPercentWidth(10);


        for (int col = 0; col < battlefield.getFieldSize() + 2; col++) {
            for (int row = 0; row < battlefield.getFieldSize() + 2; row++) {

                BattlefieldCellView cell = new BattlefieldCellView(col, row, this);
                BattlefieldCellView topCell = new BattlefieldCellView(col, row, this);

                this.bottomGrid.add(cell, col, row);
                this.topGrid.add(topCell, col, row);

                cell.setPrefSize(160, 160);
                topCell.setPrefSize(160, 160);

                System.out.println("TopCell " + cell.getWidth() + " for field size " + battlefield.getFieldSize() + " constructed");

                StyledLabel lbl = new StyledLabel();
                lbl.setPrefSize(cell.getHeight() * 0.45, getWidth() * 0.45);
                lbl.setAlignment(Pos.CENTER);

                // Labeling rows and columns
                if (row == 0 && col != 0 && col <= battlefield.getFieldSize()) {
                    if (col <= 26) {
                        lbl.setText("" + (char) ('A' + col - 1));
                    } else {
                        lbl.setText("" + (char) ('a' + col - 27));
                    }
                    cell.setIsField(false);
                    topCell.setIsField(false);
                    cell.getChildren().addAll(lbl);
                    lbl.layoutXProperty().bind(cell.widthProperty().subtract(lbl.widthProperty()).divide(2));
                    lbl.layoutYProperty().bind(cell.heightProperty().subtract(lbl.heightProperty()).divide(2));
                }

                if ((col == 0 && row == 0) || col > battlefield.getFieldSize() || row > battlefield.getFieldSize()
                        || (col == 0 && row > battlefield.getFieldSize()) || (row == 0 && col > battlefield.getFieldSize())) {
                    cell.setIsField(false);
                    topCell.setIsField(false);
                }
                if (col == 0 && row != 0 && row <= battlefield.getFieldSize()) {
                    lbl.setText("" + row);
                    cell.setIsField(false);
                    topCell.setIsField(false);
                    cell.getChildren().addAll(lbl);
                    lbl.layoutXProperty().bind(cell.widthProperty().subtract(lbl.widthProperty()).divide(2));
                    lbl.layoutYProperty().bind(cell.heightProperty().subtract(lbl.heightProperty()).divide(2));

                }

                if (col > 0 && row > 0 && col < battlefield.getFieldSize() + 1 && row < battlefield.getFieldSize() + 1) {
                    try {
                        this.topCells[row][col] = topCell;
                    } catch (ArrayIndexOutOfBoundsException ignored) {
                    }

                    cell.setStyle(
                            "-fx-border-color: rgba(30, 30, 30, 0.8);" +
                                    "-fx-background-color: #2b6a86;"
                    );

                    cell.setOpacity(0.7);
                }
                lbl.setPrefSize(cell.getPrefWidth(), cell.getPrefHeight());
            }
        }
    }

    /**
     * Increments the count of available ships for a given {@link Ship}.
     *
     * @param ship the ship whose count to increment
     */
    void incrementActualShipCountsByOne(Ship ship) {
        this.actualShipCounts[ship.getSize()] += 1;
    }

    /**
     * Decrements the count of available ships for a given {@link Ship}.
     *
     * @param ship the ship whose count to decrement
     */
    void decrementActualShipCountsByOne(Ship ship) {
        this.actualShipCounts[ship.getSize()] -= 1;
    }


    /**
     * Removes all currently placed draggable ships from the battlefield view
     * and internal storage. Resets ship counts, clears the ship display surface,
     * and updates the UI.
     */
    public void removeAllDraggables() {
        if (getScene() != null && getScene().getFocusOwner() != null) {
            getScene().getRoot().requestFocus();
        }
        for (DraggableShipView draggable : placedDraggables.values()) {
            this.getChildren().remove(draggable);
            this.getBattlefield().removeShipPlacement(draggable.getShip(), draggable.getCoordinates()[0], draggable.getCoordinates()[1]);
            incrementActualShipCountsByOne(draggable.getShip());
        }
        placedDraggables.clear();

        if (CycledWindowController.activeGameMode == GameMode.SINGLEPLAYER) {
            CycledWindowController.singlePlayerSelect
                    .getActiveBattlefieldView()
                    .getShipDisplaySurface()
                    .getChildren()
                    .clear();

            CycledWindowController.singlePlayerSelect.updateShipLabels();
            CycledWindowController.singlePlayerSelect.checkStart();

            System.out.println(
                    CycledWindowController.singlePlayerSelect
                            .getActiveBattlefieldView()
                            .getBattlefield()
            );
        } else if (CycledWindowController.activeGameMode == GameMode.MULTIPLAYER) {
            CycledWindowController.multiPlayerSelect
                    .getActiveBattlefieldView()
                    .getShipDisplaySurface()
                    .getChildren()
                    .clear();

            CycledWindowController.multiPlayerSelect.updateShipLabels();
            CycledWindowController.multiPlayerSelect.checkStart();

            System.out.println(
                    CycledWindowController.multiPlayerSelect
                            .getActiveBattlefieldView()
                            .getBattlefield()
            );
        }
    }
}
