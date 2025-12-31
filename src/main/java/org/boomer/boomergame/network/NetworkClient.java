package org.boomer.boomergame.network;

import org.boomer.boomergame.network.core.GameStatePacket;
import org.boomer.boomergame.network.core.ServerWelcomePacket;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class NetworkClient {

    private Socket socket;
    private ObjectInputStream in;
    private ObjectOutputStream out;
    private Thread networkThread;
    private final GameStateHandler gameStateHandler;

    private volatile boolean running = true;

    public NetworkClient(GameStateHandler gameStateHandler) {
        this.gameStateHandler = gameStateHandler;
    }

    public void connect(String host, int port) throws IOException {
        socket = new Socket(host, port);
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());

        networkThread = new Thread(this::readLoop, "Client-Network");
        networkThread.start();
    }

    private void readLoop() {
        try {
            while (running && !socket.isClosed()) {
                Object packet = in.readObject();
                handlePacket(packet);
            }
        } catch (Exception e) {
            System.out.println("Disconnected from server");
        }
    }

    private void handlePacket(Object packet) {
        if (packet instanceof ServerWelcomePacket welcome) {
            System.out.println("Received welcome packet: " + welcome);
            // Initialize local player with server-assigned ID and spawn position
            gameStateHandler.initializeLocalPlayer(welcome.playerId(), welcome.startX(), welcome.startY());
        } else if (packet instanceof GameStatePacket state) {
            // Apply game state from server
            gameStateHandler.applyGameState(state);
        }
    }

    public synchronized void send(Object packet) throws IOException {
        out.writeObject(packet);
        out.flush();
    }
}
