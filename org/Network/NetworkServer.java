package org.Network;

import javafx.application.Platform;
import org.ui.CycledWindowController;

import java.io.*;

import java.net.ServerSocket;

import javafx.application.Platform;
import lombok.Getter;
import lombok.Setter;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Represents a Battleship network server that waits for a client to connect.
 * <p>
 * Handles communication with the client, including:
 * <ul>
 *     <li>Accepting a client connection</li>
 *     <li>Sending battlefield size and ship layout</li>
 *     <li>Executing the "ready" handshake</li>
 *     <li>Sending and receiving shots via {@link NetworkActor} methods</li>
 * </ul>
 * <p>
 * Follows the multiplayer shot protocol:
 * <ul>
 *     <li>0 = water (miss)</li>
 *     <li>1 = ship hit</li>
 *     <li>2 = ship destroyed</li>
 *     <li>"pass" = opponent continues turn, current player retains turn</li>
 * </ul>
 */
@Getter
@Setter
public class NetworkServer extends NetworkActor {

    /**
     * The {@link ServerSocket} used to accept incoming client connections.
     */
    ServerSocket serverSocket;

    /**
     * Starts the server and waits for a client to connect.
     * Initializes the {@link Socket}, {@link BufferedReader}, and {@link PrintWriter}.
     *
     * @param port the port to listen on
     */
    public void connect(int port) {
        try {
            serverSocket = new ServerSocket(port);
            serverSocket.setReuseAddress(true);
            System.out.println("Server listening on port " + port);

            this.setActorSocket(serverSocket.accept());
            this.setInputBuffer(new BufferedReader(new InputStreamReader(this.getActorSocket().getInputStream())));
            this.setOutputBuffer(new PrintWriter(this.getActorSocket().getOutputStream(), true));

        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
            Network.closeConnection();
        }
    }

    /**
     * Sends the battlefield size to the connected client.
     * Expects a "done" response from the client after sending.
     *
     * @param fieldsize the battlefield size
     */
    public void sendFieldSize(int fieldsize) {
        try {
            this.getOutputBuffer().println("size " + fieldsize);
            this.getOutputBuffer().flush();

            String message = this.getInputBuffer().readLine();

            if ("done".equals(message)) {
                return;
            } else {
                System.err.println("Unexpected response after sending field size: " + message);
                this.getActorSocket().close();
            }

        } catch (IOException e) {
            System.err.println("sendFieldSize readline error: " + e.getMessage());
            try {
                this.getActorSocket().close();
            } catch (IOException ex) {
                System.err.println("Error closing socket after sendFieldSize failure: " + ex.getMessage());
            }
        }
    }

    /**
     * Sends the ship configuration to the connected client.
     * Expects a "done" response from the client after sending.
     *
     * @param shipSize an array representing the number of ships of each size
     */
    public void sendShips(int[] shipSize) {
        StringBuilder sb = new StringBuilder();

        if (shipSize != null) {
            for (int size = shipSize.length - 1; size >= 2; size--) {
                int amount = shipSize[size];
                for (int i = 0; i < amount; i++) {
                    if (sb.length() > 0) sb.append(' ');
                    sb.append(size);
                }
            }
        }

        try {
            this.getOutputBuffer().println("ships " + sb);
            this.getOutputBuffer().flush();

            String message = this.getInputBuffer().readLine();

            if ("done".equals(message)) {
                return;
            } else {
                System.err.println("Unexpected response after sending ships: " + message);
                this.getActorSocket().close();
            }

        } catch (IOException e) {
            System.err.println("sendShips readline error: " + e.getMessage());
            try {
                this.getActorSocket().close();
            } catch (IOException ex) {
                System.err.println("Error closing socket after sendShips failure: " + ex.getMessage());
            }
        }
    }

    /**
     * Performs the "ready" handshake with the connected client.
     * <p>
     * Sends "ready" to the client, then waits for the client to respond with "ready".
     * Once completed, launches the game on the JavaFX thread.
     */
    @Override
    public void handleReadySendAndReceive() {
        String message;
        System.out.println("Ready handshake for Server started, waiting for Client ...");

        try {
            System.out.println("... Sending 'ready' to client ...");
            this.getOutputBuffer().println("ready");
            this.getOutputBuffer().flush();
            System.out.println("... 'ready' sent to client, waiting for Client 'ready' ...");

            message = this.getInputBuffer().readLine();

            if ("ready".equals(message)) {
                System.out.println("... got 'ready' from Client, Ready handshake for Server completed");
                Platform.runLater(() -> CycledWindowController.gameController.start());
                return;
            } else {
                System.err.println("Unexpected message during handshake: " + message);
                this.getActorSocket().close();
            }

        } catch (IOException e) {
            System.err.println("readLine error: " + e.getMessage());
            try {
                this.getActorSocket().close();
            } catch (IOException ex) {
                System.err.println("Error closing socket after handshake failure: " + ex.getMessage());
            }
        }
    }
}
