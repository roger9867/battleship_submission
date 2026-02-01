package org.ui.cycled_windows;

import javafx.scene.Cursor;
import javafx.scene.effect.Glow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import lombok.Getter;
import org.constants.GameMode;
import org.util.Coordinates;
import org.ui.CycledWindowController;


/**
 * Overlay window containing a grid for selecting cells to shoot in the game.
 */
public class ChoiceWindow extends CycledWindow {

    /**
     * The grid view displaying selectable choice cells.
     */
    @Getter
    private ChoiceGridView choiceGrid = null;

    /**
     * Vertical guide line that follows the mouse cursor.
     */
    private Line lineVertical = new Line(0, 550 * 1.2 - 2, 0, 2);

    /**
     * Horizontal guide line that follows the mouse cursor.
     */
    private Line lineHorizontal = new Line(890 * 1.2 - 2, 0, 2, 0);

    /**
     * Current X coordinate selected by the player.
     */
    private int xCoordinate = -1;

    /**
     * Current Y coordinate selected by the player.
     */
    private int yCoordinate = -1;

    /**
     * Sets the currently selected coordinates in the choice grid.
     *
     * @param x X-coordinate of the selection
     * @param y Y-coordinate of the selection
     */
    void setCoordinates(int x, int y) {
        this.xCoordinate = x;
        this.yCoordinate = y;
    }


    /**
     * @return the currently selected X-coordinate.
     */
    public int getX() {
        return this.xCoordinate;
    }

    /**
     * @return the currently selected Y-coordinate.
     */
    public int getY() {
        return this.yCoordinate;
    }

    /**
     * Constructs a ChoiceWindow overlay for a player with a choice grid and mouse guides.
     *
     * @param hashcode      unique identifier for this window
     * @param genericPlayer the player for whom the grid is displayed
     */
    ChoiceWindow(String hashcode, GenericPlayerWindow genericPlayer) {
        super(hashcode);

        this.lineVertical.setStroke(Color.valueOf("#d8daaa"));
        this.lineVertical.setStrokeWidth(2.0);
        Glow glow = new Glow();
        glow.setLevel(2.8);
        this.lineVertical.setEffect(glow);
        this.lineVertical.setMouseTransparent(true);

        this.lineHorizontal.setStroke(Color.valueOf("#d8daaa"));
        this.lineHorizontal.setStrokeWidth(2.0);
        this.lineHorizontal.setMouseTransparent(true);

        if (genericPlayer instanceof SinglePlayerWindow) {
            this.choiceGrid = new ChoiceGridView((int) CycledWindowController.singlePlayerSelect.getActiveFieldSize());
        } else {
            this.choiceGrid = new ChoiceGridView((int) CycledWindowController.multiPlayerSelect.getActiveFieldSize());
        }
        Pane p1 = new Pane();
        p1.setMinSize(890 * 1.2, 550 * 1.2);
        p1.setMaxSize(890 * 1.2, 550 * 1.2);

        p1.setStyle("-fx-border-color: #d8daaa;" +
                "-fx-border-width: 2px;" +
                "-fx-background-color: #32312d;");
        Pane p2 = new Pane();
        p2.setMinSize(1980, 1020);
        p2.setStyle("-fx-background-color: #32312d;");
        p2.setOpacity(0.6);

        p1.getChildren().addAll(this.choiceGrid, this.lineVertical, this.lineHorizontal);
        this.choiceGrid.setLayoutX(280.0);
        this.choiceGrid.setLayoutY(80.0);

        BorderPane layout = new BorderPane();
        layout.setCenter(p1);

        this.getChildren().addAll(p2, layout);
        p1.setOnMouseMoved(e -> {
            this.lineVertical.setStartX(e.getX());
            this.lineVertical.setEndX(e.getX());
            this.lineHorizontal.setStartY(e.getY());
            this.lineHorizontal.setEndY(e.getY());
        });
        p1.setOnMouseEntered(e -> {
            p1.setCursor(Cursor.NONE);
        });

        this.createUI();
    }

    /**
     * Adds visual crosses to all cells corresponding to a destroyed ship starting from a hit coordinate.
     *
     * @param start the starting coordinate of the destroyed ship
     */
    public void addCrossesForDestroyedShipFromHit(Coordinates start) {
        runOnFx(() -> {
            ChoiceGridView.ChoiceGridCellView startCell = choiceGrid.getCell(start.getX(), start.getY());
            if (startCell == null || !startCell.hit) return;
            placeCrossInCell(startCell);

            // Trace all 4 directions
            traceDirectionHit(start.getX(), start.getY(), 1, 0);  // right
            traceDirectionHit(start.getX(), start.getY(), -1, 0);  // left
            traceDirectionHit(start.getX(), start.getY(), 0, 1);  // down
            traceDirectionHit(start.getX(), start.getY(), 0, -1);  // up
        });
    }

    /**
     * Places a visual cross inside a specific choice grid cell.
     *
     * @param cell the cell to place the cross in
     */
    void placeCrossInCell(ChoiceGridView.ChoiceGridCellView cell) {
        cell.applyCss();
        cell.layout();

        double size = Math.min(cell.getWidth(), cell.getHeight()) * 0.75;
        if (size <= 0) size = 20; // fallback if layout not done
        Color crossColor = Color.web("#b47474");


        Pane cross = createDiagonalCross(size, 3, crossColor);
        cross.setMouseTransparent(true);

        cross.layoutBoundsProperty().addListener((obs, oldB, newB) -> {
            cross.setLayoutX((cell.getWidth() - newB.getWidth()) / 2);
            cross.setLayoutY((cell.getHeight() - newB.getHeight()) / 2);
        });

        cell.getChildren().add(cross);
    }

    /**
     * Creates a diagonal cross graphic of given size and stroke width.
     *
     * @param size        the size of the cross
     * @param strokeWidth the width of the cross lines
     * @param color       the color of the cross
     * @return a Pane containing the diagonal cross
     */
    public Pane createDiagonalCross(double size, double strokeWidth, Color color) {
        Pane cross = new Pane();

        Line line1 = new Line(0, 0, size, size);
        line1.setStroke(color);
        line1.setStrokeWidth(strokeWidth);

        Line line2 = new Line(0, size, size, 0);
        line2.setStroke(color);
        line2.setStrokeWidth(strokeWidth);

        cross.getChildren().addAll(line1, line2);
        cross.setPrefSize(size, size);

        return cross;
    }

    /**
     * Traces a destroyed ship in a given direction from a starting coordinate,
     * placing visual crosses on all hit cells in that direction.
     *
     * @param startX the starting X-coordinate
     * @param startY the starting Y-coordinate
     * @param dx     the change in X per step (direction)
     * @param dy     the change in Y per step (direction)
     */
    private void traceDirectionHit(int startX, int startY, int dx, int dy) {
        int x = startX + dx;
        int y = startY + dy;

        while (true) {
            ChoiceGridView.ChoiceGridCellView cell = choiceGrid.getCell(x, y);
            if (cell == null) break;

            if (!cell.hit) break;  // stop if hit flag is false

            placeCrossInCell(cell);

            x += dx;
            y += dy;
        }
    }

    @Override
    void createUI() {
        this.setMinSize(1980, 1020);
    }

    /**
     * Creates a fresh instance of ChoiceWindow depending on the active game mode.
     *
     * @return a new ChoiceWindow instance
     */
    @Override
    public ChoiceWindow createFresh() {
        if (CycledWindowController.activeGameMode == GameMode.SINGLEPLAYER) {
            return new ChoiceWindow("playerchoice", CycledWindowController.singlePlayer);
        } else {
            return new ChoiceWindow("playerchoice", CycledWindowController.multiPlayer);
        }
    }

}
