package org.ui.views;

import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import lombok.Getter;
import lombok.Setter;
import org.constants.GameMode;
import org.constants.ShipDirection;
import org.core.*;
import org.ui.CycledWindowController;
import org.ui.cycled_windows.PlayerSelectWindow;
import org.util.OffsetCalculatorForDraggables;
import org.util.ShipController;

import java.io.Serializable;

/**
 * Represents a single cell in the battlefield grid for the Battleship game.
 * <p>
 * Each {@code BattlefieldCellView} corresponds to a specific row and column on the battlefield
 * and handles drag-and-drop interactions for ship placement. It provides visual feedback
 * (hover effects, valid/invalid placement colors) and coordinates updates with the
 * {@link BattlefieldView} and {@link PlayerSelectWindow}.
 * The class tracks cell color, placement state, and references the underlying {@link BattlefieldCell} data.
 * It also provides methods to calculate offsets for multi-cell ships, apply hover styles,
 * and reset cell appearance after drag operations.
 */
public class BattlefieldCellView extends Pane {


    /**
     * Stores the CSS style string for the cell color.
     */
    private String cellColorProperty;

    /**
     * Indicates whether this cell belongs to a playable field.
     */
    private boolean isField = true;

    /**
     * The row index of this cell in the battlefield grid.
     */
    private final int rowIndex;

    /**
     * The column index of this cell in the battlefield grid.
     */
    private final int columnIndex;

    /**
     * Stores the original CSS style of the cell.
     */
    private final String scpy = this.getStyle();

    /**
     * Reference to the parent {@link BattlefieldView}.
     */
    private BattlefieldView parentField = null;

    /**
     * The underlying {@link BattlefieldCell} data for this view.
     */
    @Getter
    private BattlefieldCell cellData;

    /**
     * Sets the current cell color as a CSS style string.
     *
     * @param cellColor the new cell color/style
     */
    void setCellColor(String cellColor) {
        this.cellColorProperty = cellColor;
    }

    /**
     * Sets whether this cell belongs to the battlefield field.
     *
     * @param newValue {@code true} if the cell is part of the battlefield, {@code false} otherwise
     */
    void setIsField(boolean newValue) {
        this.isField = newValue;
    }

    /**
     * Constructs a new {@code BattlefieldCellView} at the specified row and column, linked to a parent battlefield.
     * <p>
     * This constructor also sets up mouse drag and hover event handlers for ship placement and visual feedback.
     *
     * @param rowIndex the row index of this cell in the battlefield grid
     * @param columnIndex the column index of this cell in the battlefield grid
     * @param parent the parent {@link BattlefieldView} containing this cell
     */
    public BattlefieldCellView(int rowIndex, int columnIndex, BattlefieldView parent) {
        this.parentField = parent;
        try {
            cellData = parentField.getBattlefield().getCellData(rowIndex, columnIndex);
        } catch (ArrayIndexOutOfBoundsException ignored) {
        }
        this.rowIndex = rowIndex;
        this.columnIndex = columnIndex;
        this.parentField.setBottomCell(this, rowIndex, columnIndex);

        this.setOnMouseDragReleased(event -> {
            PlayerSelectWindow playerSelect = null;
            if (CycledWindowController.activeGameMode == GameMode.SINGLEPLAYER) {
                playerSelect = CycledWindowController.singlePlayerSelect;
                playerSelect.setCanProcessKey(false);
            }
            else if (CycledWindowController.activeGameMode == GameMode.MULTIPLAYER) {
                playerSelect = CycledWindowController.multiPlayerSelect;
                playerSelect.setCanProcessKey(false);
            }

            // get event source and create new dummy draggable
            DraggableShipView eventSource = (DraggableShipView) event.getGestureSource();
            DraggableShipView newDrag = this.parentField.createDummyDraggable();
            newDrag.setOpacity(0);

            // get a second draggable for translation
            DraggableShipView translationDrag = new DraggableShipView(playerSelect, eventSource.getShip().getSize(), eventSource.getFilePath());
            translationDrag.setOpacity(0);
            this.getChildren().add(translationDrag);

            ShipController shipController = playerSelect.getShipController();

            translationDrag.setRotate(shipController.getActiveCpy().getRotate());
            translationDrag.getShip().setDirectionTo(shipController.getActiveCpy().getShipDirection());

            int x = this.rowIndex;
            int y = this.columnIndex;

            newDrag.getShip().setDirectionTo(translationDrag.getShip().getDirection());

            try {
                int shipSize = newDrag.getShip().getSize();
                int[] actualShipCounts = this.parentField.getActualShipCounts();

                // Only proceed if placement is valid AND ship count is > 0
                if (this.parentField.getBattlefield().checkShipPlacement(newDrag.getShip(), x, y) && actualShipCounts[shipSize] > 0) {

                    this.parentField.getBattlefield().setShipPlacement(newDrag.getShip(), x, y);
                    CycledWindowController.splashSound();

                    this.parentField.decrementActualShipCountsByOne(newDrag.getShip());

                    if (actualShipCounts[shipSize] == 0) {
                        playerSelect.getShipSlots()[shipSize].setOpacity(0.7);
                        playerSelect.getShipSlots()[shipSize].setMouseTransparent(true);
                    }

                    ((BattlefieldView) ((GridPane) this.getParent()).getParent()).getShipDisplaySurface().getChildren().add(newDrag);
                    this.parentField.addDraggable(newDrag);

                    Pane shipDisplaySurface = ((BattlefieldView) ((GridPane) this.getParent()).getParent()).getShipDisplaySurface();
                    if (!shipDisplaySurface.getChildren().contains(newDrag)) {
                        shipDisplaySurface.getChildren().add(newDrag);
                    }
                    // Only update UI if placement succeeded:
                    Platform.runLater(() -> {
                        double cellWidth = this.getWidth();
                        double cellHeight = this.getHeight();

                        // Reset translation to zero
                        translationDrag.setTranslateX(0);
                        translationDrag.setTranslateY(0);

                        // Center translationDrag in cell
                        Bounds bounds = translationDrag.getBoundsInLocal();
                        double dragWidth = bounds.getWidth();
                        double dragHeight = bounds.getHeight();

                        double layoutX = (cellWidth - dragWidth) / 2;
                        double layoutY = (cellHeight - dragHeight) / 2;

                        translationDrag.setLayoutX(layoutX);
                        translationDrag.setLayoutY(layoutY);

                        // Calculate offset
                        double offset = OffsetCalculatorForDraggables.getShipOffset(
                                translationDrag.getShip().getSize(),
                                this.parentField.getBattlefield().getFieldSize()
                        );

                        ShipDirection dir = translationDrag.getShip().getDirection();

                        // Apply offset translation once on translationDrag
                        switch (dir) {
                            case UP -> translationDrag.setTranslateY(-offset);
                            case DOWN -> translationDrag.setTranslateY(+offset);
                            case LEFT -> translationDrag.setTranslateX(-offset);
                            case RIGHT -> translationDrag.setTranslateX(+offset);
                        }

                        // Apply rotation
                        translationDrag.setRotate(shipController.getActiveCpy().getRotate());
                        translationDrag.getShip().setDirectionTo(shipController.getActiveCpy().getShipDirection());

                        // Calculate center of translationDrag in local coords
                        Point2D centerLocal = new Point2D(bounds.getMinX() + dragWidth / 2, bounds.getMinY() + dragHeight / 2);

                        // Convert center point from translationDrag local coords to scene coords
                        Point2D centerInScene = translationDrag.localToScene(centerLocal);

                        Pane shipDisplaySurfaceInner = ((BattlefieldView) ((GridPane) this.getParent()).getParent()).getShipDisplaySurface();

                        // Convert scene coords to shipDisplaySurface local coords
                        Point2D centerInSurface = shipDisplaySurfaceInner.sceneToLocal(centerInScene);

                        // Position newDrag so its center aligns with centerInSurface
                        Bounds newDragBounds = newDrag.getBoundsInLocal();
                        double newDragWidth = newDragBounds.getWidth();
                        double newDragHeight = newDragBounds.getHeight();

                        newDrag.setLayoutX(centerInSurface.getX() - newDragWidth / 2);
                        newDrag.setLayoutY(centerInSurface.getY() - newDragHeight / 2);

                        // Reset translation on newDrag
                        newDrag.setTranslateX(0);
                        newDrag.setTranslateY(0);

                        // Copy rotation and direction
                        newDrag.setRotate(translationDrag.getRotate());
                        newDrag.getShip().setDirectionTo(translationDrag.getShip().getDirection());

                        this.getChildren().remove(translationDrag);

                        ((BattlefieldView) this.getParent().getParent()).getPlacedDraggables().put(newDrag.getShip().getShipId(), newDrag);

                        newDrag.setOpacity(1);
                    });

                } else {
                    // Placement invalid or no ships left of this size
                    CycledWindowController.noPlaceSound();

                    if (actualShipCounts[newDrag.getShip().getSize()] != 0) {
                        playerSelect.getShipSlots()[newDrag.getShip().getSize()].setOpacity(1);
                        playerSelect.getShipSlots()[newDrag.getShip().getSize()].setMouseTransparent(false);
                    }
                }

                playerSelect.updateShipLabels();
                playerSelect.checkStart();
            } catch (Exception ignored) {
            }

            System.out.println(newDrag.getShip().getDirection());

            ((BattlefieldView) ((GridPane) this.getParent()).getParent()).getShipDisplaySurface().setMouseTransparent(false);
            ((BattlefieldView) ((GridPane) this.getParent()).getParent()).setMouseTransparent(false);

            newDrag.setCoordinates(x, y);

            if (eventSource.getParent() instanceof ShipDisplaySurfaceView) {
                ((Pane) eventSource.getParent()).getChildren().remove(eventSource);
            }
            shipController.getActiveCpy().setVisible(false);
        });

        this.setOnMouseDragEntered(event -> {
            this.applyHoverStyle();
        });

        this.setOnMouseDragExited(e -> {
            ShipController shipController = null;
            if (CycledWindowController.activeGameMode == GameMode.SINGLEPLAYER) {
             shipController = CycledWindowController.singlePlayerSelect.getShipController();
            }
            else if (CycledWindowController.activeGameMode == GameMode.MULTIPLAYER) {
                shipController = CycledWindowController.multiPlayerSelect.getShipController();
            }

            this.parentField.setIsHover(false);
            this.setOpacity(1);
            if (this.isField) {
                this.setStyle(scpy);
                int shipSize = shipController.getActiveCpy().getShipSize();
                ShipDirection direction = shipController.getActiveCpy().getShipDirection();

                for (int i = 0; i < shipSize; i++) {
                    int x = this.getXOffset(i, direction);
                    int y = this.getYOffset(i, direction);

                    resetCellColorToNormal(x, y);

                    if ((shipSize == 2 && i == 0) || (shipSize == 3 && i == 1) || (shipSize == 4 && i == 2) || (shipSize == 5 && i == 3)) {
                        break;
                    }
                }
            }
        });
    }


    /**
     * Applies hover styling to indicate whether a ship can be placed in this cell.
     * <p>
     * Changes the cell color and opacity to provide feedback during drag-and-drop operations.
     * Also applies the hover style to neighboring cells based on ship size and direction.
     */
    public void applyHoverStyle() {
        ShipController shipController = null;

        if (CycledWindowController.activeGameMode == GameMode.SINGLEPLAYER) {
            shipController = CycledWindowController.singlePlayerSelect.getShipController();
        }
        else if (CycledWindowController.activeGameMode == GameMode.MULTIPLAYER) {
            shipController = CycledWindowController.multiPlayerSelect.getShipController();
        }

        this.parentField.setIsHover(true);
        BattlefieldView parentBattlefieldView = ((BattlefieldView) ((GridPane) this.getParent()).getParent());
        parentBattlefieldView.setTouchedCell(this);

        if (this.isField) {

            int shipSize = shipController.getActiveCpy().getShipSize();
            ShipDirection direction = shipController.getActiveCpy().getShipDirection();
            Ship dummy = new Ship(direction, -2, shipSize);

            if (parentBattlefieldView.getBattlefield().checkShipPlacement(dummy , this.rowIndex, this.columnIndex) == false) {
                this.setStyle("-fx-background-color: rgba(190, 59, 42, 0.9);");
            }
            else {
                this.setStyle("-fx-background-color: rgba(106, 166, 47, 0.9);");
            }
            this.setOpacity(0.7);

            for (int i = 0; i < 5; i++) {
                int x = this.getXOffset(i, direction);
                int y = this.getYOffset(i, direction);

                this.setCellColorTo(x, y, this.getStyle());

                if ((shipSize == 2 && i == 0) || (shipSize == 3 && i == 1) || (shipSize == 4 && i == 2) || (shipSize == 5 && i == 3)) {
                    break;
                }
            }
        }
    }

    /**
     * Resets the cell and its neighboring cells to their default or green styles.
     *
     * @param option if {@code true}, resets to original style; if {@code false}, applies a green style
     */
    public void resetField(boolean option) {
        ShipController shipController = null;

        if (CycledWindowController.activeGameMode == GameMode.SINGLEPLAYER) {
            shipController = CycledWindowController.singlePlayerSelect.getShipController();
        }
        else if (CycledWindowController.activeGameMode == GameMode.MULTIPLAYER) {
            shipController = CycledWindowController.multiPlayerSelect.getShipController();
        }

        String style = option ? this.scpy : "-fx-background-color: GREEN";
        double opacity = option ? 1 : 0.7;

        BattlefieldCellView cell = ((BattlefieldView) ((GridPane) this.getParent()).getParent()).getTouchedCell();
        this.setOpacity(opacity);

        if (cell.isField) {
            int shipSize = shipController.getActiveCpy().getShipSize();
            ShipDirection direction = shipController.getActiveCpy().getShipDirection();

            for (int i = 0; i < 5; i++) {
                int x = this.getXOffset(i, direction);
                int y = this.getYOffset(i, direction);

                this.resetCellColorToNormal(x, y);

                if ((shipSize == 2 && i == 0) || (shipSize == 3 && i == 1) || (shipSize == 4 && i == 2) || (shipSize == 5 && i == 3)) {
                    break;
                }
            }
        }
    }


    /**
     * Calculates the X-offset for neighboring cells based on the ship's index and direction.
     *
     * @param i the offset index (0–4)
     * @param direction the {@link ShipDirection} of the ship
     * @return the X-offset for this cell relative to the ship's reference cell
     */
    public int getXOffset(int i, ShipDirection direction) {
        int x;
        if (i == 0) x = 1;
        else if (i == 1) x = -1;
        else if (i == 2) x = 2;
        else x = -2;

        if (direction == ShipDirection.LEFT) {
            x = -x;
        }
        return (direction == ShipDirection.LEFT || direction == ShipDirection.RIGHT) ? x : 0;
    }

    /**
     * Calculates the Y-offset for neighboring cells based on the ship's index and direction.
     *
     * @param i the offset index (0–4)
     * @param direction the {@link ShipDirection} of the ship
     * @return the Y-offset for this cell relative to the ship's reference cell
     */
    public int getYOffset(int i, ShipDirection direction) {
        int y;
        if (i == 0) y = 1;
        else if (i == 1) y = -1;
        else if (i == 2) y = 2;
        else y = -2;

        if (direction == ShipDirection.DOWN) {
            y = -y;
        }
        return (direction == ShipDirection.UP || direction == ShipDirection.DOWN) ? y : 0;
    }


    /**
     * Resets the style and opacity of a cell at a specified offset to its normal state.
     *
     * @param x the X-offset relative to this cell
     * @param y the Y-offset relative to this cell
     */
    void resetCellColorToNormal(int x, int y) {
        BattlefieldCellView hoveredCell = this.parentField.getBottomCell(rowIndex + x, columnIndex - y);
        try {
            if (hoveredCell.isField) {
                hoveredCell.setStyle(scpy);
                hoveredCell.setOpacity(0.7);
            }
        } catch (Exception ignored) {}
    }

    /**
     * Sets the style and opacity of a cell at a specified offset to a given style.
     *
     * @param x the X-offset relative to this cell
     * @param y the Y-offset relative to this cell
     * @param colorAsStyle the CSS style string to apply
     */
    void setCellColorTo(int x, int y, String colorAsStyle) {
        BattlefieldCellView hoveredCell = this.parentField.getBottomCell(rowIndex + x, columnIndex - y);
        try {
            if (hoveredCell.isField) {
                hoveredCell.setStyle(colorAsStyle);
                hoveredCell.setOpacity(0.7);
            }
        } catch (Exception ignored) {}
    }
}

