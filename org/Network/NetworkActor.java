package org.Network;

import lombok.Getter;
import lombok.Setter;
import org.util.Coordinates;
import org.ui.CycledWindowController;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

import lombok.Getter;
import lombok.Setter;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * Abstract base class for a network participant (client or server) in the multiplayer Battleship game.
 * <p>
 * Handles sending and receiving moves, answers, and passes.
 * Provides utility methods to send shots and wait for responses according to the Battleship multiplayer protocol.
 * <p>
 * Shot protocol codes:
 * <ul>
 *     <li>0 = water hit (miss)</li>
 *     <li>1 = ship hit</li>
 *     <li>2 = ship destroyed</li>
 *     <li>"pass" = opponent continues turn, current player keeps their turn</li>
 * </ul>
 */
@Getter
@Setter
public abstract class NetworkActor {

    /** Socket used to communicate with the opponent. */
    private Socket actorSocket = null;

    /** BufferedReader for reading messages from the opponent. */
    private BufferedReader inputBuffer = null;

    /** PrintWriter for sending messages to the opponent. */
    private PrintWriter outputBuffer = null;

    /**
     * Handles readiness communication with the opponent.
     * <p>
     * Must be implemented by subclasses (e.g., {@link NetworkClient}, {@link NetworkServer}).
     */
    public abstract void handleReadySendAndReceive();

    /**
     * Waits for a shot from the opponent and parses the incoming message.
     * <p>
     * If the message is:
     * <ul>
     *     <li>"shot x y" → returns {@link Coordinates}(x, y)</li>
     *     <li>"pass" → returns {@link Coordinates}(-1, -1)</li>
     *     <li>Invalid or connection lost → returns {@link Coordinates}(-1, -1) and aborts the game</li>
     * </ul>
     *
     * @return Coordinates of the opponent's shot, or (-1, -1) for pass or error
     */
    public Coordinates waitForShot() {
        String message;

        try {
            message = inputBuffer.readLine();

            if (message == null) {
                return new Coordinates(-1, -1);
            }

            String[] command = message.split(" ");

            if ("shot".equals(command[0]) && command.length >= 3) {
                int x = Integer.parseInt(command[1]);
                int y = Integer.parseInt(command[2]);
                return new Coordinates(x, y);
            } else if ("pass".equals(command[0])) {
                return new Coordinates(-1, -1);
            } else {
                throw new Exception("Invalid command");
            }

        } catch (Exception e) {
            CycledWindowController.gameController.abortGamePlay();
        }

        return new Coordinates(-1, -1);
    }

    /**
     * Sends a response to the opponent after their shot.
     * <p>
     * Protocol codes:
     * <ul>
     *     <li>0 = water hit (miss)</li>
     *     <li>1 = ship hit</li>
     *     <li>2 = ship destroyed</li>
     * </ul>
     *
     * @param shotAnswerCode code representing the result of the shot
     */
    public void answerAfterShot(int shotAnswerCode) {
        outputBuffer.println("answer " + shotAnswerCode);
    }

    /**
     * Sends a shot to the opponent and waits for their answer.
     * <p>
     * The opponent responds with one of the protocol codes (0, 1, 2).
     *
     * @param x X-coordinate of the shot
     * @param y Y-coordinate of the shot
     * @return the opponent's shot result code (0, 1, 2) or -1 if a communication error occurs
     */
    public int shootAndWaitForAnswer(int x, int y) {

        try {
            outputBuffer.println("shot " + x + " " + y);
            outputBuffer.flush();

            String message = inputBuffer.readLine();

            if (message == null) {
                throw new IOException("Connection closed while waiting for answer");
            }

            String[] command = message.split(" ");

            if (!"answer".equals(command[0]) || command.length < 2) {
                throw new IllegalStateException(
                        "Protocol violation: expected 'answer', got '" + message + "'"
                );
            }

            int answer = Integer.parseInt(command[1]);

            System.out.println("Got answer for shot " + x + ", " + y + " : " + answer);

            return answer;

        } catch (Exception e) {
            CycledWindowController.gameController.abortGamePlay();
        }

        return -1;
    }

    /**
     * Sends a "pass" message to the opponent.
     * <p>
     * Indicates that the current player does not get to move
     * because the previous shot hit a ship and allows the opponent to make another move.
     */
    public void sendPass() {
        outputBuffer.println("pass");
    }
}

