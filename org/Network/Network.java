package org.Network;

import lombok.Getter;

import java.io.IOException;
import java.net.*;
import java.util.Enumeration;
import java.util.Scanner;


import lombok.Getter;
import java.io.IOException;
import java.net.*;
import java.util.Enumeration;
import java.util.Scanner;

/**
 * Handles network functionality for multiplayer Battleship.
 * <p>
 * Provides methods to initialize a client or server, close connections,
 * and retrieve local or public IP addresses.
 */
public class Network {

    /** The current network actor (client or server) for multiplayer communication. */
    @Getter
    private static NetworkActor networkActor = null;

    /**
     * Initializes the network actor as a client.
     * <p>
     * Creates a new {@link NetworkClient} and assigns it to {@link #networkActor}.
     */
    public static void initializeClient() {
        networkActor = new NetworkClient();
    }

    /**
     * Initializes the network actor as a server.
     * <p>
     * Creates a new {@link NetworkServer} and assigns it to {@link #networkActor}.
     */
    public static void initializeServer() {
        networkActor = new NetworkServer();
    }

    /**
     * Closes the network connection and cleans up all associated resources.
     * <p>
     * If the actor is a server, its server socket will also be closed.
     * Input/output buffers are cleared, and {@link #networkActor} is set to null.
     */
    public static void closeConnection() {
        if (networkActor != null) {
            try {
                if (networkActor.getActorSocket() != null && !networkActor.getActorSocket().isClosed()) {
                    networkActor.getActorSocket().close();
                }

                if (networkActor instanceof NetworkServer server) {
                    if (server.serverSocket != null && !server.serverSocket.isClosed()) {
                        server.serverSocket.close();
                    }
                    server.serverSocket = null;
                }

            } catch (IOException ignored) {
            }

            networkActor.setActorSocket(null);
            networkActor.setInputBuffer(null);
            networkActor.setOutputBuffer(null);
            networkActor = null;
        }
    }

    /**
     * Returns the local IPv4 address of the machine.
     * <p>
     * Iterates through all network interfaces and returns the first active non-loopback IPv4 address.
     *
     * @return the local IPv4 address as a String, or "127.0.0.1" if none found
     * @throws SocketException if a network interface cannot be accessed
     */
    public static String getLocalIp() throws SocketException {
        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
        while (interfaces.hasMoreElements()) {
            NetworkInterface ni = interfaces.nextElement();
            if (ni.isLoopback() || !ni.isUp()) continue;
            Enumeration<InetAddress> addresses = ni.getInetAddresses();
            while (addresses.hasMoreElements()) {
                InetAddress addr = addresses.nextElement();
                if (addr instanceof Inet4Address) {
                    return addr.getHostAddress();
                }
            }
        }
        return "127.0.0.1";
    }

    /**
     * Returns the public IP address of the machine as seen on the internet.
     * <p>
     * Uses the "https://api.ipify.org" service to fetch the public IP.
     *
     * @return the public IP address as a String, or "Unable to get public IP" if an error occurs
     */
    public static String getPublicIp() {
        try {
            URL url = new URL("https://api.ipify.org");
            try (Scanner s = new Scanner(url.openStream())) {
                return s.nextLine();
            }
        } catch (Exception e) {
            return "Unable to get public IP";
        }
    }
}
