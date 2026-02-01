package org.ui.cycled_windows;

import javafx.animation.RotateTransition;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.DoubleBinding;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.transform.Scale;
import javafx.util.Duration;

import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.ui.CycledWindowController;
import org.ui.prestyled_views.*;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;

import org.Network.*;




/**
 * Window for setting up and starting a multiplayer game (host or join).
 * Handles network setup, field size, ship selection, and waiting indicators.
 */
public class MultiplayerStartWindow extends CycledWindow {

    /** Base width of the window for scaling. */
    private static final double BASE_WIDTH = 1920;

    /** Base height of the window for scaling. */
    private static final double BASE_HEIGHT = 1080;

    /** Root pane containing all UI elements. */
    private Pane content = new Pane();

    /** Button to host a multiplayer game. */
    private StyledButton buttonHost;

    /** Button to join an existing multiplayer game. */
    private StyledButton buttonJoin;

    /** Button to cancel a multiplayer action. */
    private StyledButton buttonCancel;

    /** Button to return to main menu. */
    private StyledButton buttonMainMenu;

    /** Text field for entering the IP address. */
    private StyledTextField ipField;

    /** Text field for entering the port. */
    private StyledTextField portField;

    /** Spinner for indicating waiting/network activity. */
    private StackPane spinner;

    /** Label displayed while waiting for opponent. */
    private StyledLabel waitingLabel;

    /** Labels for network and field inputs. */
    private StyledLabel[] labels;

    /** Input controls for network and field settings. */
    private Node[] inputs;

    /** Flag indicating if host button was clicked once. */
    private final boolean[] hostClickedOnce = {false};

    /** Flag indicating if join button was clicked once. */
    private final boolean[] joinClickedOnce = {false};

    /**
     * Creates a fresh instance of the multiplayer start window.
     * @return a new MultiplayerStartWindow
     */
    @Override
    public MultiplayerStartWindow createFresh() {
        return new MultiplayerStartWindow("multiplayerstart");
    }

    /**
     * Constructs the multiplayer start window with UI layout and scaling.
     * @param hashcode unique identifier for this window
     */
    public MultiplayerStartWindow(String hashcode) {
        super(hashcode);

        setAlignment(Pos.CENTER);
        content.setPrefSize(BASE_WIDTH, BASE_HEIGHT);
        content.setMinSize(BASE_WIDTH, BASE_HEIGHT);
        content.setMaxSize(BASE_WIDTH, BASE_HEIGHT);

        Scale scale = new Scale(1, 1, BASE_WIDTH / 2, BASE_HEIGHT / 2);
        content.getTransforms().add(scale);

        DoubleBinding scaleFactor = (DoubleBinding) Bindings.min(
                widthProperty().divide(BASE_WIDTH),
                heightProperty().divide(BASE_HEIGHT)
        );
        scale.xProperty().bind(scaleFactor);
        scale.yProperty().bind(scaleFactor);

        this.createUI();

        StyledAnchorPane boxForDraggableShips = this.createBoxForDraggableShips();
        boxForDraggableShips.setLayoutX(720);
        boxForDraggableShips.setLayoutY(100);

        this.content.getChildren().addAll(boxForDraggableShips);
        this.getChildren().add(this.content);
    }

    @Override
    void createUI() {
        this.setCenteredCoverBackground("/org/shipgrey2_1.png");
    }

    private StyledAnchorPane createBoxForDraggableShips() {
        StyledAnchorPane box = new StyledAnchorPane();
        box.setPrefSize(440, 860);
        box.setMaxHeight(760);
        box.setMaxSize(440, 860);

        StyledLabel multiplayerLabel = new StyledLabel("Mehrspieler", 40.0);
        multiplayerLabel.setAlignment(Pos.CENTER);
        AnchorPane.setTopAnchor(multiplayerLabel, 20.0);
        AnchorPane.setLeftAnchor(multiplayerLabel, 0.0);
        AnchorPane.setRightAnchor(multiplayerLabel, 0.0);

        VBox topVBox = new VBox(15);
        topVBox.setAlignment(Pos.TOP_CENTER);
        AnchorPane.setTopAnchor(topVBox, 100.0);
        AnchorPane.setLeftAnchor(topVBox, 0.0);
        AnchorPane.setRightAnchor(topVBox, 0.0);

        double comboWidth = 280.0;

        StyledLabel networkLabel = new StyledLabel("Netzwerk");
        StyledComboBox<String> networkBox = new StyledComboBox<>();
        networkBox.getItems().addAll("LAN", "Internet");
        networkBox.setValue("LAN");
        networkBox.setMinWidth(comboWidth);

        Region networkSpacing = new Region();
        networkSpacing.setMinHeight(8); // reduced spacing

        StyledLabel ipLabel = new StyledLabel("IP Adresse");
        this.ipField = new StyledTextField();
        ipField.setPromptText("192.168.x.x");
        ipField.setEditable(false);
        ipField.setFocusTraversable(false);
        ipField.setStyle(ipField.getStyle() + "-fx-caret-color: transparent;");
        ipField.setPrefWidth(140);

        StyledLabel portLabel = new StyledLabel("Port");
        this.portField = new StyledTextField();
        portField.setMouseTransparent(true);
        portField.setPromptText("50000");
        portField.setEditable(false);
        portField.setFocusTraversable(false);
        portField.setPrefWidth(60);

        VBox ipBox = new VBox(5, ipLabel, ipField);
        VBox portBox = new VBox(5, portLabel, portField);
        portBox.setMouseTransparent(true);
        HBox ipPortRow = new HBox(15, ipBox, portBox);
        ipPortRow.setAlignment(Pos.CENTER);

        StyledLabel fieldSizeLabel = new StyledLabel("Feldgrösse");
        StyledComboBox<Integer> fieldSizeBox = new StyledComboBox<>();
        for (int i = 5; i <= 30; i++) fieldSizeBox.getItems().add(i);
        fieldSizeBox.setValue(10);
        fieldSizeBox.setMinWidth(comboWidth);

        AtomicInteger activeFieldSize = new AtomicInteger(fieldSizeBox.getValue()); // get currently selected value

        fieldSizeBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            activeFieldSize.set(newVal);
            System.out.println("Selected field size: " + activeFieldSize);

            CycledWindowController.multiPlayerSelect.updateActiveBattleFieldView(newVal.intValue(), oldVal.intValue());

        });

        topVBox.getChildren().addAll(
                networkLabel, networkBox,
                networkSpacing,
                ipPortRow,
                fieldSizeLabel, fieldSizeBox
        );

        this.buttonHost = new StyledButton("Spiel erstellen");
        buttonHost.setPrefSize(360, 40.0);

        this.buttonJoin = new StyledButton("Spiel beitreten");
        buttonJoin.setPrefSize(360, 40.0);

        this.buttonCancel = new StyledButton("Abbrechen");
        buttonCancel.setPrefSize(360, 40.0);

        this.buttonMainMenu = new StyledButton("Hauptmenü");
        buttonMainMenu.setPrefSize(360, 40.0);

        buttonMainMenu.setOnMouseClicked(event -> {
            CycledWindowController.clickSound();
            StyledOverlayPane overlayPane = this.addOverlay("Zum Hauptmenü zurück kehren ?");
            overlayPane.getOkButton().setOnMouseClicked(e -> {
                this.callNext("mainmenu");
                CycledWindowController.multiplayerStart = new MultiplayerStartWindow("multiplayerstart");
            });
            overlayPane.getQuitButton().setOnMouseClicked(e -> {
                CycledWindowController.clickSound();
                this.removeAllOverlays();
            });

        });

        VBox hostBox = new VBox(15, buttonHost);
        hostBox.setAlignment(Pos.CENTER);
        AnchorPane.setTopAnchor(hostBox, 440.0);
        AnchorPane.setLeftAnchor(hostBox, 0.0);
        AnchorPane.setRightAnchor(hostBox, 0.0);

        VBox joinBox = new VBox(15, buttonJoin, buttonCancel);
        joinBox.setAlignment(Pos.CENTER);
        AnchorPane.setTopAnchor(joinBox, 500.0);
        AnchorPane.setLeftAnchor(joinBox, 0.0);
        AnchorPane.setRightAnchor(joinBox, 0.0);

        this.spinner = createSpinner(20, 8, 5);
        spinner.setVisible(false);
        AnchorPane.setTopAnchor(spinner, 640.0);
        AnchorPane.setLeftAnchor(spinner, 0.0);
        AnchorPane.setRightAnchor(spinner, 0.0);

        this.waitingLabel = new StyledLabel("Warte auf Spieler ...", 20.0);
        waitingLabel.setVisible(false);
        waitingLabel.setAlignment(Pos.CENTER);
        waitingLabel.setStyle("-fx-text-fill: #d8daaa; -fx-font-size: 20px; -fx-font-family: 'Counter-Strike';");
        AnchorPane.setTopAnchor(waitingLabel, 720.0);
        AnchorPane.setLeftAnchor(waitingLabel, 0.0);
        AnchorPane.setRightAnchor(waitingLabel, 0.0);

        AnchorPane.setBottomAnchor(buttonMainMenu, 40.0);
        AnchorPane.setLeftAnchor(buttonMainMenu, 0.0);
        AnchorPane.setRightAnchor(buttonMainMenu, 0.0);

        this.labels = new StyledLabel[]{networkLabel, ipLabel, portLabel, fieldSizeLabel};
        this.inputs = new Node[]{networkBox, ipField, portField, fieldSizeBox};
        StyledButton[] buttons = {buttonHost, buttonJoin, buttonCancel, buttonMainMenu};

        for (StyledLabel lbl : labels) { lbl.setOpacity(0.6); lbl.setMouseTransparent(true); }
        for (Node n : inputs) { n.setOpacity(0.6); n.setMouseTransparent(true); }
        buttonCancel.setOpacity(0.6); buttonCancel.setMouseTransparent(true);
        //buttonMainMenu.setOpacity(0.6); buttonMainMenu.setMouseTransparent(true);
        buttonHost.setOpacity(1.0); buttonHost.setMouseTransparent(false);
        buttonJoin.setOpacity(1.0); buttonJoin.setMouseTransparent(false);

        String baseButtonStyle = "-fx-background-color: rgba(30,30,30,0.75); -fx-border-color: transparent; -fx-text-fill: #f5f5f5; -fx-cursor: hand; -fx-padding: 10px 20px; -fx-font-size: 22px; -fx-font-family: 'Counter-Strike';";
        String hoverButtonStyle = "-fx-background-color: rgba(30,30,30,0.9); -fx-border-color: transparent; -fx-text-fill: #d8daaa; -fx-cursor: hand; -fx-padding: 10px 20px; -fx-font-size: 22px; -fx-font-family: 'Counter-Strike';";

        for (StyledButton btn : buttons) btn.setStyle(baseButtonStyle);
        for (StyledButton btn : buttons) {
            btn.hoverProperty().addListener((obs, oldVal, newVal) -> {
                if (!btn.isMouseTransparent()) btn.setStyle(newVal ? hoverButtonStyle : baseButtonStyle);
            });
        }

        EventHandler<ActionEvent> showSpinnerHandler = e -> {
            spinner.setVisible(true);
            waitingLabel.setVisible(true);
            for (StyledLabel lbl : labels) lbl.setOpacity(0.5);
            for (Node n : inputs) { n.setOpacity(0.5); n.setMouseTransparent(true); }
            for (StyledButton btn : buttons) {
                if (btn != buttonCancel) { btn.setOpacity(0.5); btn.setMouseTransparent(true); }
                else { btn.setOpacity(1.0); btn.setMouseTransparent(false); }
            }
            buttonHost.disableGlowBlinking();
            buttonJoin.disableGlowBlinking();
        };

        EventHandler<ActionEvent> hideSpinnerHandler = e -> {
            spinner.setVisible(false);
            waitingLabel.setVisible(false);
            for (StyledLabel lbl : labels) { lbl.setOpacity(0.6); lbl.setMouseTransparent(true); }
            for (Node n : inputs) { n.setOpacity(0.6); n.setMouseTransparent(true); }
            buttonCancel.setOpacity(0.6); buttonCancel.setMouseTransparent(true);
            //buttonMainMenu.setOpacity(0.6); buttonMainMenu.setMouseTransparent(true);
            buttonHost.setOpacity(1.0); buttonHost.setMouseTransparent(false);
            buttonJoin.setOpacity(1.0); buttonJoin.setMouseTransparent(false);
            buttonCancel.disableGlowBlinking();

            ipField.clear();
            ipField.setEditable(false);
            ipField.setFocusTraversable(false);
            ipField.setStyle(ipField.getStyle() + "-fx-caret-color: transparent;");

            portField.setEditable(false);
            portField.setFocusTraversable(false);
        };

        final boolean[] hostClickedOnce = {false};
        final boolean[] joinClickedOnce = {false};

        buttonHost.setOnAction(e -> {
            if (!hostClickedOnce[0]) {
                hostClickedOnce[0] = true;
                joinClickedOnce[0] = false;

                for (StyledLabel lbl : labels) { lbl.setOpacity(1.0); lbl.setMouseTransparent(false); }
                for (Node n : inputs) { n.setOpacity(1.0); n.setMouseTransparent(false); }

                buttonHost.setOpacity(1.0); buttonHost.setMouseTransparent(false); buttonHost.enableGlowBlinking();
                buttonCancel.setOpacity(1.0); buttonCancel.setMouseTransparent(false);
                buttonCancel.disableGlowBlinking();
                buttonJoin.setOpacity(0.6); buttonJoin.setMouseTransparent(true);
                //buttonMainMenu.setOpacity(0.6); buttonMainMenu.setMouseTransparent(true);

                ipField.setEditable(false);
                ipField.setFocusTraversable(false);
                ipField.setStyle(ipField.getStyle() + "-fx-caret-color: transparent;");

                //portField.setEditable(true);
                //portField.setFocusTraversable(true);

                try {
                    if ("LAN".equals(networkBox.getValue())) ipField.setText(Network.getLocalIp());
                    else ipField.setText(Network.getPublicIp());
                } catch (Exception ex) { ipField.clear(); }

                networkBox.valueProperty().addListener((obs, oldVal, newVal) -> {
                    if (hostClickedOnce[0]) {
                        try {
                            if ("LAN".equals(newVal)) ipField.setText(Network.getLocalIp());
                            else ipField.setText(Network.getPublicIp());
                        } catch (Exception ex) { ipField.clear(); }
                    }
                });

                return;
            }

            hostClickedOnce[0] = false;
            joinClickedOnce[0] = false;
            showSpinnerHandler.handle(e);
            buttonHost.disableGlowBlinking();


            int port = 50000;

            int fieldSize = CycledWindowController.multiPlayerSelect
                    .getActiveBattlefieldView()
                    .getBattlefield()
                    .getFieldSize();

            int[] ships = CycledWindowController.multiPlayerSelect
                    .getActiveBattlefieldView()
                    .getActualShipCounts();

            int finalPort = port;
            new Thread(() -> {
                try {

                    Network.initializeServer();
                    NetworkServer networkServer =
                            (NetworkServer) Network.getNetworkActor();

                    networkServer.connect(finalPort);

                    networkServer.sendFieldSize(fieldSize);
                    System.out.println("Field size sent");

                    networkServer.sendShips(ships);
                    System.out.println("Ships sent");

                    Platform.runLater(() -> {
                        if (820 / fieldSize < 82) {
                            CycledWindowController.multiPlayerSelect.updateValueToSmallestReadable(fieldSize);
                        }
                        CycledWindowController.multiPlayerSelect.updateDraggedShips(fieldSize);
                        CycledWindowController.multiPlayerSelect.updateShipLabels();
                        this.callNext("multiplayerselect");
                    });

                } catch (Exception ex) {
                    ex.printStackTrace();
                    Platform.runLater(() -> {
                        resetMultiplayerUI();
                        Network.closeConnection();
                    });
                }
            }).start();

        });

        buttonJoin.setOnAction(e -> {
            if (!joinClickedOnce[0]) {
                joinClickedOnce[0] = true;
                hostClickedOnce[0] = false;

                for (StyledLabel lbl : new StyledLabel[]{networkLabel, ipLabel, portLabel}) {
                    lbl.setOpacity(1.0);
                    lbl.setMouseTransparent(false);
                }
                for (Node n : new Node[]{networkBox, ipField, portField}) {
                    n.setOpacity(1.0);
                    n.setMouseTransparent(false);
                }

                fieldSizeLabel.setOpacity(0.6);
                fieldSizeLabel.setMouseTransparent(true);
                fieldSizeBox.setOpacity(0.6);
                fieldSizeBox.setMouseTransparent(true);

                buttonJoin.setOpacity(1.0);
                buttonJoin.setMouseTransparent(false);
                buttonJoin.enableGlowBlinking();
                buttonCancel.setOpacity(1.0);
                buttonCancel.setMouseTransparent(false);
                buttonCancel.disableGlowBlinking();
                buttonHost.setOpacity(0.6);
                buttonHost.setMouseTransparent(true);

                ipField.clear();
                ipField.setEditable(true);
                ipField.setFocusTraversable(true);
                ipField.setStyle(ipField.getStyle() + "-fx-caret-color: black;");

                return;
            }

            joinClickedOnce[0] = false;
            hostClickedOnce[0] = false;

            showSpinnerHandler.handle(e);
            buttonJoin.disableGlowBlinking();

            String ip = ipField.getText();
            int port = 50000;
            int finalPort = port;

            new Thread(() -> {
                boolean connectedSuccessfully = false;

                while (!connectedSuccessfully && !Thread.currentThread().isInterrupted()) {
                    if (!buttonCancel.isVisible() || buttonCancel.isMouseTransparent()) break;

                    try {
                        Network.initializeClient();
                        NetworkClient networkClient = (NetworkClient) Network.getNetworkActor();

                        networkClient.connect(ip, finalPort);

                        int receivedFieldSize = networkClient.receiveFieldSize();
                        if (receivedFieldSize == -1) {
                            Thread.sleep(1000);
                            continue;
                        }

                        int[] receivedShips = networkClient.receiveShips();
                        if (receivedShips == null || receivedShips.length == 0) {
                            Thread.sleep(1000);
                            continue;
                        }

                        connectedSuccessfully = true;
                        Platform.runLater(() -> {
                            if (820 / receivedFieldSize < 82) {
                                CycledWindowController.multiPlayerSelect.updateValueToSmallestReadable(receivedFieldSize);
                            }
                            CycledWindowController.multiPlayerSelect.updateDraggedShips(receivedFieldSize);

                            System.out.println("Received field size: " + receivedFieldSize);
                            System.out.println("Ships received: " + Arrays.toString(receivedShips));
                            CycledWindowController.multiPlayerSelect.updateDraggedShips(receivedFieldSize);

                            CycledWindowController.multiPlayerSelect
                                    .updateActiveBattleFieldView(receivedFieldSize, receivedFieldSize);

                            CycledWindowController.multiPlayerSelect
                                    .getActiveBattlefieldView()
                                    .setActualShipCounts(receivedShips);

                            CycledWindowController.multiPlayerSelect.updateShipLabels();

                            resetMultiplayerUI();

                            this.callNext("multiplayerselect");
                        });

                    } catch (Exception ex) {
                        try {
                            Thread.sleep(1000);
                        } catch (InterruptedException ignored) {}
                    }
                }

                if (!connectedSuccessfully) {
                    Platform.runLater(this::resetMultiplayerUI);
                }
            }).start();
        });

        buttonCancel.setOnAction(e -> {
            hostClickedOnce[0] = false;
            joinClickedOnce[0] = false;

            hideSpinnerHandler.handle(e);
            if (Network.getNetworkActor() != null) {
                Network.closeConnection();
            }

            buttonHost.disableGlowBlinking();
            buttonJoin.disableGlowBlinking();
            buttonCancel.disableGlowBlinking();

            buttonHost.setOpacity(1.0);
            buttonHost.setMouseTransparent(false);

            buttonJoin.setOpacity(1.0);
            buttonJoin.setMouseTransparent(false);

            buttonCancel.setOpacity(0.6);
            buttonCancel.setMouseTransparent(true);

            buttonMainMenu.setOpacity(1.0);
            buttonMainMenu.setMouseTransparent(false);

            for (StyledLabel lbl : labels) lbl.setOpacity(0.6);
            for (Node n : inputs) { n.setOpacity(0.6); n.setMouseTransparent(true); }

            ipField.clear();
            ipField.setEditable(false);
            ipField.setFocusTraversable(false);
            ipField.setStyle(ipField.getStyle() + "-fx-caret-color: transparent;");

            portField.clear();
            portField.setEditable(false);
            portField.setFocusTraversable(false);
        });

        box.getChildren().addAll(multiplayerLabel, topVBox, hostBox, joinBox, spinner, waitingLabel, buttonMainMenu);

        return box;
    }

    /**
     * Creates a rotating spinner for waiting on network events.
     * @param radius radius of spinner circle
     * @param dotCount number of dots in spinner
     * @param dotRadius radius of each dot
     * @return a StackPane containing the animated spinner
     */
    public StackPane createSpinner(double radius, int dotCount, double dotRadius) {
        StackPane spinner = new StackPane();
        spinner.setPrefSize(radius * 2 + dotRadius * 2, radius * 2 + dotRadius * 2);
        spinner.setAlignment(Pos.CENTER);

        for (int i = 0; i < dotCount; i++) {
            Circle dot = new Circle(dotRadius, Color.web("#d8daaa"));
            double angle = 2 * Math.PI / dotCount * i;
            dot.setTranslateX(radius * Math.cos(angle));
            dot.setTranslateY(radius * Math.sin(angle));
            spinner.getChildren().add(dot);
        }

        RotateTransition rotate = new RotateTransition(Duration.seconds(1.2), spinner);
        rotate.setByAngle(360);
        rotate.setCycleCount(RotateTransition.INDEFINITE);
        rotate.play();

        return spinner;
    }

    private void resetMultiplayerUI() {
        hostClickedOnce[0] = false;
        joinClickedOnce[0] = false;

        spinner.setVisible(false);
        waitingLabel.setVisible(false);

        buttonHost.setOpacity(1.0);
        buttonHost.setMouseTransparent(false);
        buttonHost.disableGlowBlinking();

        buttonJoin.setOpacity(1.0);
        buttonJoin.setMouseTransparent(false);
        buttonJoin.disableGlowBlinking();

        buttonCancel.setOpacity(0.6);
        buttonCancel.setMouseTransparent(true);

        buttonMainMenu.setOpacity(1.0);
        buttonMainMenu.setMouseTransparent(false);

        for (StyledLabel lbl : labels) lbl.setOpacity(0.6);
        for (Node n : inputs) { n.setOpacity(0.6); n.setMouseTransparent(true); }

        ipField.clear();
        ipField.setEditable(false);
        ipField.setFocusTraversable(false);
        ipField.setStyle(ipField.getStyle() + "-fx-caret-color: transparent;");

        portField.clear();
        portField.setEditable(false);
        portField.setFocusTraversable(false);
    }

}








