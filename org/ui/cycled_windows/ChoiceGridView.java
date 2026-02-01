package org.ui.cycled_windows;

import javafx.application.Platform;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.RowConstraints;
import org.constants.GameMode;
import org.util.Coordinates;
import org.ui.CycledWindowController;

/**
 * Grid pane representing the selectable battlefield cells for shooting.
 */
public class ChoiceGridView extends GridPane {

    /**
     * 2D array of cells in the grid.
     */
    private ChoiceGridCellView[][] cells;

    /**
     * 2D array of cells in the grid.
     */
    private int fieldsize;

    /**
     * Single cell view in the choice grid representing a selectable coordinate.
     */
    class ChoiceGridCellView extends Pane {

        /** X-coordinate of this cell. */
        int x = -1;

        /** Y-coordinate of this cell. */
        int y = -1;

        /** Whether this cell has been hit. */
        boolean hit = false;

        /**
         * Constructs a cell at the specified coordinates and sets click behavior.
         * @param x X-coordinate of the cell
         * @param y Y-coordinate of the cell
         */
        ChoiceGridCellView(int x, int y) {
            this.x = x;
            this.y = y;

            this.setOnMouseClicked(e -> {
                ChoiceWindow choiceView = CycledWindowController.playerChoice;
                choiceView.setCoordinates(this.x, this.y);
                if (CycledWindowController.activeGameMode == GameMode.SINGLEPLAYER) {
                    CycledWindowController.singlePlayer.bringChoiceIntoEffect(CycledWindowController.getGameController().getActivePlayer(), new Coordinates(choiceView.getY(), choiceView.getX()));
                    CycledWindowController.singlePlayer.removeChoiceViewAsOverlaw();
                    CycledWindowController.getGameController().switchActivePlayer();
                    System.out.println("Switched active Player to " + CycledWindowController.getGameController().getActivePlayer());
                } else if (CycledWindowController.activeGameMode == GameMode.MULTIPLAYER) {

                    int Y = choiceView.getY();
                    int X = choiceView.getX();

                    Coordinates targetCoordinates = new Coordinates(Y, X);
                    CycledWindowController.multiPlayer.bringChoiceIntoEffect(CycledWindowController.getGameController().getActivePlayer(), targetCoordinates);
                    Platform.runLater(() -> {
                        CycledWindowController.multiPlayer.removeChoiceViewAsOverlaw();
                    });
                }
                CycledWindowController.getGameController().next();
            });
        }
    }

    /**
     * Constructs a ChoiceGridView with a specified field size and initializes cells.
     * @param fieldsize number of cells per row/column
     */
    public ChoiceGridView(int fieldsize) {
        System.out.println("ChoiceGrid constructed");
        this.cells = new ChoiceGridCellView[fieldsize][fieldsize];
        this.fieldsize = fieldsize;
        this.setMaxSize(500, 500);
        this.setMinSize(500, 500);
        RowConstraints rowConstraints = new RowConstraints();
        rowConstraints.setPercentHeight(10);
        ColumnConstraints columnConstraints = new ColumnConstraints();
        columnConstraints.setPercentWidth(10);

        for (int col = 0; col < this.fieldsize; col++) {
            for (int row = 0; row < this.fieldsize; row++) {
                ChoiceGridCellView cell = new ChoiceGridCellView(row, col);
                cell.setStyle("-fx-grid-lines-visible: true;" +
                        "-fx-border-color: #d8daaa;" +
                        "-fx-border-width: 1px;" +
                        "-fx-background-color: #32312d");
                this.add(cell, col, row);
                cell.setOnMouseEntered(e -> {
                    cell.setStyle("-fx-grid-lines-visible: true;" +
                            "-fx-border-color: white;" +
                            "-fx-border-width: 1px;" +
                            "-fx-background-color: #d8daaa");
                    cell.setOpacity(0.9);
                });
                cell.setOnMouseExited(e -> {
                    cell.setStyle("-fx-grid-lines-visible: true;" +
                            "-fx-border-color: #d8daaa;" +
                            "-fx-border-width: 1px;" +
                            "-fx-background-color: #32312d");
                    cell.setOpacity(1);
                });

                cell.setPrefSize(160, 160);
                this.cells[row][col] = cell;
            }
        }
    }

    /**
     * Updates a cell's visual state and disables it after being hit.
     * @param x X-coordinate of the cell
     * @param y Y-coordinate of the cell
     * @param colorHex background color to apply
     * @param hit whether the cell was hit
     */
    public void updateCell(int x, int y, String colorHex, boolean hit) {
        if (x < 0 || x >= fieldsize || y < 0 || y >= fieldsize) return;
        ChoiceGridCellView cell = cells[y][x];

        cell.setOnMouseEntered(null);
        cell.setOnMouseExited(null);

        cell.setStyle("-fx-border-color: #d8daaa;" +
                "-fx-border-width: 1px;" +
                "-fx-background-color: " + colorHex + ";");

        cell.hit = hit;
        cell.setDisable(true);
    }

    /**
     * Returns the cell at the specified coordinates, or null if out of bounds.
     * @param x X-coordinate
     * @param y Y-coordinate
     * @return the cell at (x, y) or null
     */
    public ChoiceGridCellView getCell(int x, int y) {
        if (x < 0 || x >= fieldsize || y < 0 || y >= fieldsize) {
            return null;
        }
        return cells[y][x];
    }
}
