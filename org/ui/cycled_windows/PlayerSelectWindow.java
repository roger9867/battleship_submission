package org.ui.cycled_windows;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.DoubleBinding;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.transform.Scale;
import lombok.Getter;
import lombok.Setter;
import org.Network.Network;
import org.constants.GameMode;
import org.core.Battlefield;
import org.constants.PlayerType;
import org.core.Ship;
import org.constants.ShipDirection;
import org.ui.*;
import org.ui.prestyled_views.*;
import org.ui.views.BattlefieldView;
import org.ui.views.DragCpyView;
import org.ui.views.DraggableShipView;
import org.util.*;

import java.util.ArrayList;
import java.util.Collections;


/**
 * Abstract class representing a player setup window for Battleship-style games.
 * <p>
 * This class provides the UI for selecting ship placement, battlefield size,
 * AI/player type, and starting the game. It handles drag-and-drop of ships,
 * battlefield scaling, and interactive controls like start, reset, and random placement.
 */
public abstract class PlayerSelectWindow extends CycledWindow {

    /**
     * Flag indicating if keyboard input (e.g., ship rotation) can be processed.
     */
    @Setter
    protected boolean canProcessKey = false;

    /**
     * Pane displayed on top of the content, used for drag-and-drop ship copies.
     */
    @Getter
    protected Pane topPane = new Pane();

    /**
     * Root pane for this window (optional, unused in this snippet).
     */
    protected Pane pane;

    /**
     * The button used to start the game.
     */
    protected StyledButton startBtn = null;

    /**
     * Container for draggable ship views on the right-hand side.
     */
    protected AnchorPane boxForDraggableShips;

    /**
     * List of all battlefield views for different field sizes.
     */
    @Getter
    public ArrayList<BattlefieldView> grids = new ArrayList<>();

    /**
     * Currently active field size index.
     */
    protected final int[] activeFieldSize = new int[]{10};

    /**
     * Draggable ship views that can be placed on the battlefield.
     */
    @Getter
    protected DraggableShipView[] shipSlots = new DraggableShipView[6];

    /**
     * Labels displaying the remaining count of each ship type.
     */
    @Getter
    protected Label[] shiplabels = new StyledLabel[4];

    /**
     * Copies of ships used for drag-and-drop visualization.
     */
    @Getter
    protected DragCpyView[] draggedShips = new DragCpyView[6];

    /**
     * Controller managing drag-and-drop and ship selection logic.
     */
    @Getter
    protected ShipController shipController = new ShipController();

    /**
     * ComboBox for selecting player type.
     */
    @Getter
    protected StyledComboBox<String> typeBox1;

    /**
     * ComboBox for selecting opponent type.
     */
    @Getter
    protected StyledComboBox<String> typeBox2;

    // --- Scaling constants
    protected static final double BASE_WIDTH = 1920;
    protected static final double BASE_HEIGHT = 1080;

    /**
     * Pane containing the main content (battlefield and UI elements).
     */
    protected Pane content = new Pane();


    /**
     * Constructs a PlayerSelectWindow with the specified identifier and background.
     *
     * @param hashcode           unique identifier for this window
     * @param backGroundFilePath path to the background image file
     */
    public PlayerSelectWindow(String hashcode, String backGroundFilePath) {
        super(hashcode);
        this.createBoxForDraggableShips();
        this.setCenteredCoverBackground(backGroundFilePath);

        // Root background
        setAlignment(Pos.CENTER);

        // Fixed-size content (wider than tall)
        content.setPrefSize(BASE_WIDTH, BASE_HEIGHT);
        content.setMinSize(BASE_WIDTH, BASE_HEIGHT);
        content.setMaxSize(BASE_WIDTH, BASE_HEIGHT);

        // Scale transform from center
        Scale scale = new Scale(1, 1, BASE_WIDTH / 2, BASE_HEIGHT / 2);
        content.getTransforms().add(scale);

        // Aspect-preserving scale
        DoubleBinding scaleFactor = (DoubleBinding) Bindings.min(
                widthProperty().divide(BASE_WIDTH),
                heightProperty().divide(BASE_HEIGHT)
        );
        scale.xProperty().bind(scaleFactor);
        scale.yProperty().bind(scaleFactor);

        // Initialize grids and add first active battlefield view
        initializeGrids();
        BattlefieldView gridView = grids.get(activeFieldSize[0]);
        gridView.setLayoutY(100);
        gridView.setLayoutX(940);

        this.content.getChildren().addAll(gridView);
        this.content.setViewOrder(-2);

        // Prepare draggable ships container
        this.boxForDraggableShips = this.createBoxForDraggableShips();

        // Build GUI elements like buttons, draggable ships, and overlays
        this.createGUISuper();

        getChildren().addAll(content, this.topPane);
    }

    /**
     * Sets up the GUI elements including buttons, draggable ships, and overlays.
     * Adds key handlers for rotation and mouse drag events.
     */
    void createGUISuper() {
        this.topPane.setMouseTransparent(true);
        this.setMinSize(880, 600);

        // Placeholder panes for spacing
        Pane left = new Pane();
        left.setPrefWidth(40);
        left.setMinWidth(20);
        Pane right = new Pane();
        right.setPrefWidth(40);
        right.setMinWidth(60);
        Pane top = new Pane();
        top.setPrefHeight(60);

        this.createAllGridFields();

        // Create buttons
        Button backButton = this.createBackButton();
        backButton.setTranslateX(160);
        backButton.setTranslateY(1000);
        Button resetButton = this.createResetButton();
        resetButton.setTranslateX(1200);
        resetButton.setTranslateY(1000);
        Button startButton = this.createStartButton();
        startButton.setTranslateX(320);
        startButton.setTranslateY(1000);
        Button randomButton = this.createRandomButton();
        randomButton.setTranslateX(520);
        randomButton.setTranslateY(1000);

        this.content.getChildren().addAll(startButton, backButton, resetButton, top, left, right);

        // Position draggable ships box
        this.boxForDraggableShips.setLayoutY(175);
        this.boxForDraggableShips.setLayoutX(160);
        this.content.getChildren().addAll(this.boxForDraggableShips);
        this.content.setViewOrder(-2);

        // Create ship drag copies and slot images
        this.createDragCopies();
        this.setImagesForDraggableShips();

        // Initialize ship labels
        int[][] shipSupply = new int[1][2];
        try {
            shipSupply[0] = grids.get(activeFieldSize[0]).getBattlefield().getAvailableShips();
        } catch (Exception ignored) {
        }

        shiplabels[0] = new StyledLabel(String.valueOf(shipSupply[0][2]));
        shiplabels[0].setFont(new Font(25));
        shiplabels[0].setTextFill(Color.BLACK);
        AnchorPane.setRightAnchor(shiplabels[0], 60.0);
        AnchorPane.setBottomAnchor(shiplabels[0], 442.0);

        shiplabels[1] = new StyledLabel(String.valueOf(shipSupply[0][3]));
        shiplabels[1].setFont(new Font(25));
        shiplabels[1].setTextFill(Color.BLACK);
        AnchorPane.setRightAnchor(shiplabels[1], 60.0);
        AnchorPane.setBottomAnchor(shiplabels[1], 322.0);

        shiplabels[2] = new StyledLabel(String.valueOf(shipSupply[0][4]));
        shiplabels[2].setFont(new Font(25));
        shiplabels[2].setTextFill(Color.BLACK);
        AnchorPane.setRightAnchor(shiplabels[2], 60.0);
        AnchorPane.setBottomAnchor(shiplabels[2], 202.0);

        shiplabels[3] = new StyledLabel(String.valueOf(shipSupply[0][5]));
        shiplabels[3].setFont(new Font(25));
        shiplabels[3].setTextFill(Color.BLACK);
        anchorNode(shiplabels[3], null, 60.0, 82.0, null);

        positionDraggablesInRightBox();
        this.topPane.getChildren().addAll(draggedShips[2]);
        this.topPane.setViewOrder(-2);

        // Key press for ship rotation
        this.setOnKeyPressed(keyEvent -> {
            if (canProcessKey) {

                DragCpyView cpy = (DragCpyView) PlayerSelectWindow.this.topPane.getChildren().get(0);

                try {
                    grids.get(activeFieldSize[0]).getTouchedCell().resetField(true);
                } catch (Exception ignored) {
                }
                int rotationValue =
                        switch (keyEvent.getCode()) {
                            case UP:
                                yield 90;
                            case DOWN:
                                yield -90;
                            default:
                                yield 0;
                        };

                cpy.setRotate(cpy.getRotate() + rotationValue);
                System.out.println(cpy.getRotate() + rotationValue);
                if (shipController.getActiveCpy().getShipDirection() == ShipDirection.RIGHT) {
                    shipController.getActiveCpy().setShipDirection(ShipDirection.DOWN);
                } else if (shipController.getActiveCpy().getShipDirection() == ShipDirection.DOWN) {
                    shipController.getActiveCpy().setShipDirection(ShipDirection.LEFT);
                } else if (shipController.getActiveCpy().getShipDirection() == ShipDirection.LEFT) {
                    shipController.getActiveCpy().setShipDirection(ShipDirection.UP);
                } else if (shipController.getActiveCpy().getShipDirection() == ShipDirection.UP) {
                    shipController.getActiveCpy().setShipDirection(ShipDirection.RIGHT);
                }
                if (!(shipController.getActiveCpy().getOpacity() == 0) && grids.get(activeFieldSize[0]).isHoverState()) {
                    try {
                        grids.get(activeFieldSize[0]).getTouchedCell().resetField(false);
                        grids.get(activeFieldSize[0]).getTouchedCell().applyHoverStyle();

                    } catch (Exception ignored) {
                    }
                }
                System.out.println(shipController.getActiveCpy().getShipDirection());
                PlayerSelectWindow.this.topPane.getChildren().set(0, cpy);
            }
        });

        // Mouse drag released event
        setOnMouseDragReleased(e -> {
            grids.get(activeFieldSize[0]).getShipDisplaySurface().setMouseTransparent(false);
            this.canProcessKey = false;
            shipController.getActiveCpy().setVisible(false);
        });

        // Back button click handler with confirmation overlay
        backButton.setOnMouseClicked(e -> {
            CycledWindowController.clickSound();
            StyledOverlayPane overlayPane = this.addOverlay("Zurück zum Hauptmenü ?");
            overlayPane.getOkButton().setOnMouseClicked(event -> {
                CycledWindowController.clickSound();
                if (CycledWindowController.activeGameMode == GameMode.MULTIPLAYER && Network.getNetworkActor() != null) {
                    Network.closeConnection();
                }
                this.resetToMainMenu();
            });
            overlayPane.getQuitButton().setOnMouseClicked(event -> {
                CycledWindowController.clickSound();
                this.removeAllOverlays();
            });
        });
    }

    private void createDragCopies() {
        DragCpyView shipCpy2 = new DragCpyView(2, getClass().getResource("/org/schiff2.png").toExternalForm());
        shipCpy2.setRotate(getRotate());
        shipCpy2.setFitHeight(74.55);
        shipCpy2.setFitWidth(74.55 * 2);

        DragCpyView shipCpy3 = new DragCpyView(3, getClass().getResource("/org/schiff3.png").toExternalForm());
        shipCpy3.setFitHeight(74.55);
        shipCpy3.setFitWidth(74.55 * 3);

        DragCpyView shipCpy4 = new DragCpyView(4, getClass().getResource("/org/schiff4.png").toExternalForm());
        shipCpy4.setFitHeight(74.55);
        shipCpy4.setFitWidth(74.55 * 4);

        DragCpyView shipCpy5 = new DragCpyView(5, getClass().getResource("/org/schiff5.png").toExternalForm());
        shipCpy5.setFitHeight(74.55);
        shipCpy5.setFitWidth(74.55 * 5);

        draggedShips[2] = shipCpy2;
        draggedShips[3] = shipCpy3;
        draggedShips[4] = shipCpy4;
        draggedShips[5] = shipCpy5;
    }

    /** Returns the battlefield view for a given size. */
    public BattlefieldView getFieldGrid(int size) { return grids.get(size); }

    /** Updates a ship label with a new string for a given ship. */
    public void setShipLabels(Ship ship, String s) { this.shiplabels[ship.getSize()-2].setText(s); }

    /** Returns the currently active battlefield size. */
    public int getActiveFieldSize() { return this.activeFieldSize[0]; }

    /** Returns the currently active battlefield view. */
    public BattlefieldView getActiveBattlefieldView() { return grids.get(this.activeFieldSize[0]); }

    /** Returns a fresh instance of this select window. */
    @Override
    public PlayerSelectWindow createFresh() {
        if (this instanceof SinglePlayerSelectWindow)
            return new SinglePlayerSelectWindow("singleplayerselect", "/org/shipgrey.jpeg");
        else
            return new MultiPlayerSelectWindow("multiplayerselect", "/org/shipgrey2_1.png");
    }

    private AnchorPane createBoxForDraggableShips() {
        AnchorPane boxForDraggableShips = new StyledAnchorPane();
        boxForDraggableShips.setMinSize(640, 740);
        return boxForDraggableShips;
    }

    private void createAllGridFields() {
        for (int i = 0; i < 31; i++) {
            BattlefieldView grid = new BattlefieldView(new Battlefield(i, PlayerType.PLAYER));
            grid.setLayoutX(1000);
            grid.setLayoutY(100);
            this.grids.add(grid);
        }
    }

    private Button createBackButton() {
        Button backButton = new StyledButton("zurück");
        backButton.setMinSize(120, 50);
        backButton.setMaxSize(120, 50);
        backButton.setFont(new Font(20));
        backButton.setOnMouseDragReleased(event -> {
            shipController.getActiveCpy().setVisible(false);
        });
        return backButton;
    }

    protected abstract Button createStartButton();

    private Button createRandomButton() {
        Button randomButton = new StyledButton("Zufälliges Feld");
        randomButton.setMinSize(380, 50);
        randomButton.setMaxSize(380, 50);
        randomButton.setFont(new Font(20));
        randomButton.setOnMouseDragReleased(event -> {
            shipController.getActiveCpy().setVisible(false);
        });
        randomButton.setOnMouseClicked(e -> {
            if (this.isOverlayActive() == false) {
                this.addOverlay("Text...");
            } else {
                this.removeAllOverlays();
            }
        });
        return randomButton;
    }

    private Button createResetButton() {
        Button resetButton = new StyledButton("Feld zurücksetzen");
        resetButton.setMinSize(380, 50);
        resetButton.setMaxSize(380, 50);
        resetButton.setFont(new Font(20));

        resetButton.setOnAction(e -> {
            CycledWindowController.clickSound();

            StyledOverlayPane overlay = this.addOverlay("Feld zurücksetzen ?");
            overlay.getOkButton().setOnMouseClicked(event -> {
                CycledWindowController.clickSound();
                this.getActiveBattlefieldView().removeAllDraggables();
                this.removeAllOverlays();

            });
            overlay.getQuitButton().setOnMouseClicked(event -> {
                CycledWindowController.clickSound();
                this.removeAllOverlays();
            });


        });
        resetButton.setOnMouseDragReleased(event -> {
            shipController.getActiveCpy().setVisible(false);
        });
        return resetButton;
    }

    /** Updates the active battlefield and ship display when field size changes. */
    public void updateActiveBattleFieldView(int newValue, int oldValue) {
        int newSize = newValue;

        BattlefieldView grid = grids.get(newSize);
        grid.setLayoutY(100);
        grid.setLayoutX(940);

        this.content.getChildren().set(0, grids.get(newSize));

        grids.get(activeFieldSize[0]).setViewOrder(+1);
        boxForDraggableShips.setViewOrder(-1);

        updateShipLabels();
        activeFieldSize[0] = newSize;
        System.out.println("Active field size is now: " + activeFieldSize[0]);

        if (820 / newSize < 82) {
            updateValueToSmallestReadable(oldValue);
        }

        updateDraggedShips(newValue);
    }

    private void setImagesForDraggableShips() {
        for (int size = 2; size <= 5; size++) {
            DraggableShipView shipSlot = new DraggableShipView(this, size, getClass().getResource("/org/schiff" + size + ".png").toExternalForm());
            shipSlot.setFitHeight(74.55);
            shipSlot.setFitWidth(74.55 * size);

            if (size == 5) {
                shipSlot.setStyle("-fx-background-color: black");
            }

            this.shipSlots[size] = shipSlot;
        }
    }

    protected void anchorNode(Node node, Double top, Double right, Double bottom, Double left) {
        if (top != null) AnchorPane.setTopAnchor(node, top);
        if (right != null) AnchorPane.setRightAnchor(node, right);
        if (bottom != null) AnchorPane.setBottomAnchor(node, bottom);
        if (left != null) AnchorPane.setLeftAnchor(node, left);
    }

    private void positionDraggablesInRightBox() {
        anchorNode(this.shipSlots[2], null, null, 420.0, 30.0);
        anchorNode(this.shipSlots[3], null, null, 300.0, 30.0);
        anchorNode(this.shipSlots[4], null, null, 180.0, 30.0);
        anchorNode(this.shipSlots[5], null, null, 60.0, 30.0);
    }

    protected void updateDraggedShips(Number newValue) {
        draggedShips[2].setFitWidth((double) (820 / (newValue.intValue() + 1)) * 2);
        draggedShips[2].setFitHeight((double) (820 / (newValue.intValue() + 1)));
        draggedShips[3].setFitWidth((double) (820 / (newValue.intValue() + 1)) * 3);
        draggedShips[3].setFitHeight((double) (820 / (newValue.intValue() + 1)));
        draggedShips[4].setFitWidth((double) (820 / (newValue.intValue() + 1)) * 4);
        draggedShips[4].setFitHeight((double) (820 / (newValue.intValue() + 1)));
        draggedShips[5].setFitWidth((double) (820 / (newValue.intValue() + 1)) * 5);
        draggedShips[5].setFitHeight((double) (820 / (newValue.intValue() + 1)));
    }

    protected void updateValueToSmallestReadable(Number newValue) {
        shipSlots[2].setFitWidth((double) (820 / (newValue.intValue() + 1)) * 2);
        shipSlots[2].setFitHeight((double) (820 / (newValue.intValue() + 1)));
        draggedShips[2].setFitWidth((double) (820 / (newValue.intValue() + 1)) * 2);
        draggedShips[2].setFitHeight((double) (820 / (newValue.intValue() + 1)));

        shipSlots[3].setFitWidth((double) (820 / (newValue.intValue() + 1)) * 3);
        shipSlots[3].setFitHeight((double) (820 / (newValue.intValue() + 1)));
        draggedShips[3].setFitWidth((double) (820 / (newValue.intValue() + 1)) * 3);
        draggedShips[3].setFitHeight((double) (820 / (newValue.intValue() + 1)));

        shipSlots[4].setFitWidth((double) (820 / (newValue.intValue() + 1)) * 4);
        shipSlots[4].setFitHeight((double) (820 / (newValue.intValue() + 1)));
        draggedShips[4].setFitWidth((double) (820 / (newValue.intValue() + 1)) * 4);
        draggedShips[4].setFitHeight((double) (820 / (newValue.intValue() + 1)));

        shipSlots[5].setFitWidth((double) (820 / (newValue.intValue() + 1)) * 5);
        shipSlots[5].setFitHeight((double) (820 / (newValue.intValue() + 1)));
        draggedShips[5].setFitWidth((double) (820 / (newValue.intValue() + 1)) * 5);
        draggedShips[5].setFitHeight((double) (820 / (newValue.intValue() + 1)));
    }

    protected void setPlayerType(PlayerType type) {
        if (CycledWindowController.singlePlayerSelect != null && this instanceof SinglePlayerSelectWindow) {
            CycledWindowController.singlePlayerSelect.grids
                    .get(CycledWindowController.singlePlayerSelect.activeFieldSize[0])
                    .getBattlefield()
                    .getPlayer()
                    .setType(type);
        } else if (CycledWindowController.multiPlayerSelect != null && this instanceof MultiPlayerSelectWindow) {
            CycledWindowController.multiPlayerSelect.grids
                    .get(CycledWindowController.multiPlayerSelect.getActiveFieldSize())
                    .getBattlefield()
                    .getPlayer()
                    .setType(type);
        }

        System.out.println("Player type " + type);
    }

    protected void setOpponentType(PlayerType type) {
        if (CycledWindowController.singlePlayerSelect != null && this instanceof SinglePlayerSelectWindow) {
            CycledWindowController.singlePlayerSelect.grids
                    .get(CycledWindowController.singlePlayerSelect.activeFieldSize[0])
                    .getBattlefield()
                    .getPlayer()
                    .setType(type);
        } else if (CycledWindowController.multiPlayerSelect != null && this instanceof MultiPlayerSelectWindow) {
            CycledWindowController.multiPlayerSelect.grids
                    .get(CycledWindowController.multiPlayerSelect.getActiveFieldSize())
                    .getBattlefield()
                    .getPlayer()
                    .setType(type);
        }
    }

    /** Updates the ship labels based on remaining ship counts. */
    public void updateShipLabels() {
        int[] counts = this.grids.get(activeFieldSize[0]).getActualShipCounts();
        for (int i=2; i<6; i++) {
            shiplabels[i-2].setText(String.valueOf(counts[i]));
            shipSlots[i].setMouseTransparent(counts[i] == 0);
            shipSlots[i].setOpacity(counts[i] == 0 ? 0.7 : 1);
        }
    }

    /** Checks if the start button should be enabled based on ship placement. */
    public void checkStart() {
        int[] counts = this.grids.get(activeFieldSize[0]).getActualShipCounts();
        int count = 0;
        for (int i=2; i<6; i++) if (counts[i] > 0) count++;
        if (count == 0) {
            startBtn.setMouseTransparent(false);
            startBtn.enableGlowBlinking();
            startBtn.setOpacity(1);
        } else {
            startBtn.setMouseTransparent(true);
            startBtn.disableGlowBlinking();
            startBtn.setOpacity(0.6);
        }
    }

    /** Initializes the battlefield grids if they are empty. */
    public void initializeGrids() {
        if (this.grids.isEmpty()) {
            for (int i = 0; i < 31; i++)
                this.grids.add(new BattlefieldView(new Battlefield(i, PlayerType.PLAYER)));
        }
    }

}

