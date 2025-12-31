package org.boomer.boomergame.core;

import org.boomer.boomergame.Main;
import org.boomer.boomergame.network.GameStateHandler;
import org.boomer.boomergame.network.NetworkClient;
import org.boomer.boomergame.network.core.*;
import org.boomer.boomergame.objects.core.Player;
import org.boomer.boomergame.objects.core.PlayerCommand;
import org.boomer.boomergame.objects.core.TileType;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GameStage implements GameStateHandler {

    private final List<Player> players = new ArrayList<>();
    private Player localPlayer;

    private NetworkClient networkClient;
    private final GameMap gameMap = new GameMap();
    private GameStatePacket lastState;

    public GameStage() {
        addKeyEventListeners();
    }

    public void setNetworkClient(NetworkClient networkClient) {
        this.networkClient = networkClient;
    }

    // =====================
    // INIT
    // =====================
    @Override
    public void initializeLocalPlayer(int playerId, int startX, int startY) {
        localPlayer = new Player(playerId, startX, startY, gameMap);
        players.add(localPlayer);
        System.out.println("[CLIENT] Local player initialized: id=" + playerId + ", spawn=(" + startX + "," + startY + ")");
    }

    // =====================
    // INPUT
    // =====================
    private void addKeyEventListeners() {
        Main.root.getScene().setOnKeyPressed(event -> {
            if (localPlayer == null) return;

            PlayerCommand command = switch (event.getCode()) {
                case W -> PlayerCommand.MOVE_UP;
                case S -> PlayerCommand.MOVE_DOWN;
                case A -> PlayerCommand.MOVE_LEFT;
                case D -> PlayerCommand.MOVE_RIGHT;
                case SPACE -> PlayerCommand.PLACE_BOMB;
                default -> null;
            };

            if (command != null) {
                sendCommand(command);
            }
        });

        Main.root.getScene().setOnKeyReleased(event -> {
            if (localPlayer != null) {
                sendCommand(PlayerCommand.STOP);
            }
        });
    }

    private void sendCommand(PlayerCommand command) {
        try {
            networkClient.send(new PlayerInputPacket(
                    localPlayer.getId(),
                    command,
                    System.currentTimeMillis()
            ));
        } catch (IOException e) {
            System.err.println("[CLIENT] Failed to send command: " + e.getMessage());
        }
    }

    // =====================
    // GAME STATE SYNC
    // =====================
    @Override
    public void applyGameState(GameStatePacket state) {
        this.lastState = state;

        // --- Players ---
        for (PlayerState ps : state.players()) {
            Player p = getPlayerById(ps.id());

            if (p == null) {
                p = new Player(ps.id(), ps.x(), ps.y(), gameMap);
                players.add(p);
            }

            p.setGridPosition(ps.x(), ps.y());
            p.setAlive(ps.alive());
//            p.setBombPower(ps.bombPower());
//            p.setMaxBomb(ps.maxBomb());
        }
    }

    private Player getPlayerById(int id) {
        for (Player p : players) {
            if (p.getId() == id) return p;
        }
        return null;
    }

    // =====================
    // UPDATE & RENDER
    // =====================
    public void update() {
        // Client has NO logic update
        // Everything comes from server
    }

    public void draw() throws InterruptedException {
        Thread.sleep(500);

        TileType[][] map = gameMap.getMapData();

        for (int y = 0; y < map.length; y++) {
            for (int x = 0; x < map[y].length; x++) {

                char drawChar = switch (map[y][x]) {
                    case WALL_HARD -> '#';
                    case WALL_SOFT -> '%';
                    case BOMB -> 'B';
                    case EMPTY -> '.';
                };

                for (Player p : players) {
                    if (p.isAlive() && p.getGridX() == x && p.getGridY() == y) {
                        drawChar = (p == localPlayer) ? 'P' : 'E';
                    }
                }

                System.out.print(drawChar);
            }
            System.out.println();
        }

        if (lastState != null) {
            System.out.println("Tick: " + lastState.serverTick()
                    + " | Players: " + lastState.players().size()
                    + " | Bombs: " + lastState.bombs().size());
        }
    }
}
