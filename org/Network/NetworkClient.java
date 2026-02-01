package org.Network;

import javafx.application.Platform;
import org.ui.CycledWindowController;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import javafx.application.Platform;
import lombok.Getter;
import lombok.Setter;
import java.io.*;
import java.net.Socket;

/**
 * Represents a Battleship network client that connects to a server.
 * <p>
 * Handles communication with the server, including:
 * <ul>
 *     <li>Connecting to the server</li>
 *     <li>Receiving field size and ship layout</li>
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
public class NetworkClient extends NetworkActor {

    /**
     * Connects to the server at the specified host IP and port.
     * Initializes the {@link Socket}, {@link BufferedReader}, and {@link PrintWriter}.
     *
     * @param hostIp the server IP address
     * @param port   the server port
     */
    public void connect(String hostIp, int port) {
        try {
            this.setActorSocket(new Socket(hostIp, port));
            System.out.println("Connected to server");
            this.setInputBuffer(new BufferedReader(new InputStreamReader(this.getActorSocket().getInputStream())));
            this.setOutputBuffer(new PrintWriter(this.getActorSocket().getOutputStream(), true));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Receives the battlefield size from the server.
     * Expects a message in the format "size N".
     *
     * @return the field size, or -1 if the connection is closed or the message is invalid
     */
    public int receiveFieldSize() {
        String line = null;
        try {
            line = this.getInputBuffer().readLine();

            if (line == null) {
                System.err.println("Connection closed while waiting for field size");
                return -1;
            }

            this.getOutputBuffer().println("done");
            this.getOutputBuffer().flush();

            String[] tokens = line.trim().split("\\s+");
            if (tokens.length != 2 || !"size".equalsIgnoreCase(tokens[0])) {
                System.err.println("Unexpected message while receiving field size: " + line);
                return -1;
            }

            return Integer.parseInt(tokens[1]);

        } catch (NumberFormatException e) {
            System.err.println("Expected integer after 'size', got: " + line);
            return -1;
        } catch (IOException e) {
            System.err.println("IOException while receiving field size: " + e.getMessage());
            return -1;
        }
    }

    /**
     * Receives the ships configuration from the server.
     * Expects a message starting with "ships" followed by ship IDs/counts.
     *
     * @return an array of size 6 representing ship counts at indices 0-5,
     *         or a zeroed array if connection is lost or message is invalid
     */
    public int[] receiveShips() {
        int[] ships = new int[6];

        try {
            String line = this.getInputBuffer().readLine();

            if (line == null) {
                System.err.println("Connection closed while waiting for ships");
                return new int[6];
            }

            String[] tokens = line.trim().split("\\s+");
            if (tokens.length == 0 || !"ships".equals(tokens[0])) {
                System.err.println("Invalid command received while expecting ships: " + line);
                return new int[6];
            }

            for (int i = 1; i < tokens.length; i++) {
                try {
                    int n = Integer.parseInt(tokens[i]);
                    if (n < 0 || n >= ships.length) {
                        System.err.println("Ship index out of range: " + n);
                        return new int[6];
                    }
                    ships[n]++;
                } catch (NumberFormatException e) {
                    System.err.println("Invalid number in ships list: " + tokens[i]);
                    return new int[6];
                }
            }

            this.getOutputBuffer().println("done");
            this.getOutputBuffer().flush();

        } catch (IOException e) {
            System.err.println("IOException while receiving ships: " + e.getMessage());
            try {
                this.getActorSocket().close();
            } catch (IOException ex) {
                System.err.println("Error closing socket after receiveShips failure: " + ex.getMessage());
            }
            return new int[6];
        }

        return ships;
    }

    /**
     * Performs the "ready" handshake with the server.
     * <p>
     * Waits for a "ready" message from the server, then responds with "ready".
     * Once completed, launches the game on the JavaFX thread.
     */
    @Override
    public void handleReadySendAndReceive() {
        String message;
        System.out.println("Ready handshake for Client started, waiting for Server ...");

        try {
            message = this.getInputBuffer().readLine();

            if ("ready".equals(message)) {
                System.out.println("'ready' received from Server, sending 'ready' ...");
                this.getOutputBuffer().println("ready");
                this.getOutputBuffer().flush();
                System.out.println("... 'ready' sent, Ready handshake for Client completed");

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
