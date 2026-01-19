package org.boomer.boomergame.screens.lobby;

import com.google.gson.Gson;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import org.boomer.boomergame.Main;
import org.boomer.boomergame.core.GameStage;
import org.boomer.boomergame.helpers.ResourceLoader;
import org.boomer.boomergame.network.GameWebSocketClient;
import org.boomer.boomergame.network.HttpClient;
import org.boomer.boomergame.network.NetworkClient;
import org.boomer.boomergame.network.core.ClientHelloPacket;
import org.boomer.boomergame.network.message.BaseMessage;
import org.boomer.boomergame.network.message.RoomJoinMessage;
import org.boomer.boomergame.network.message.RoomLeaveMessage;
import org.boomer.boomergame.network.message.RoomStartMessage;
import org.boomer.boomergame.objects.lobby.logic.PlayerDetailsObject;
import org.boomer.boomergame.objects.lobby.logic.RoomDetailsObject;
import org.boomer.boomergame.objects.lobby.logic.RoomPlayerRole;
import org.boomer.boomergame.objects.lobby.logic.SessionUser;
import org.boomer.boomergame.objects.lobby.ui.PlayerSlotView;
import org.boomer.boomergame.screens.Screen;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class RoomDetails implements Screen, Initializable {
    private final GameWebSocketClient.MessageListener roomDetailsListener = this::handleRoomUpdates;

    private String roomCode;

    private RoomDetailsObject roomDetails;

    private String ownerName;

    @FXML
    GridPane root_layout_view;

    @FXML
    Label btn_create_game, btn_exit_game;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        btn_create_game.setVisible(false);
    }

    public void getData(String roomCode) {
        this.roomCode = roomCode;
        Task<RoomDetailsObject> task = new Task<>() {
            @Override
            protected RoomDetailsObject call() throws Exception {
                Gson gson = new Gson();
                String res = HttpClient.get("/api/room/roomDetails/" + roomCode);
                return gson.fromJson(res, RoomDetailsObject.class);
            }
        };

        task.setOnSucceeded(e -> {
            RoomDetailsObject roomDetails = task.getValue();

            this.roomDetails = roomDetails;

            renderPlayer(roomDetails);

            GameWebSocketClient ws = GameWebSocketClient.getInstance();

            ws.addListener(roomDetailsListener);
        });

        task.setOnFailed(e -> {
            System.out.println(e);
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Failed to load room details");
            alert.setContentText(e.getSource().getException().getMessage());
            alert.show();
        });

        new Thread(task).start();
    }

    private void renderPlayer(RoomDetailsObject room) {
        root_layout_view.getChildren().clear();

        List<PlayerDetailsObject> players = room.getPlayers();

        int maxSlots = 4;

        for (int i = 0; i < maxSlots; i++) {
            int col = i % 2;
            int row = i / 2;

            if (i < players.size()) {
                var p = players.get(i);
                if (p.getRole().name().equals("HOST")) {
                    ownerName = p.getUsername();
                }
                root_layout_view.add(
                        new PlayerSlotView(
                                p.getUsername(),
                                p.getRole().name()
                        ),
                        col,
                        row
                );

            }
        }

        // handle visibility of start game button
        // only room host can see the button
        if (SessionUser.getUser().getUsername().equals(ownerName)) {
            btn_create_game.setVisible(true);
        }
    }

    private void handleRoomUpdates(String json) {
        Gson gson = new Gson();
        try {
            BaseMessage base = gson.fromJson(json, BaseMessage.class);

            if (base == null || base.getType() == null) return;

            System.out.println("Received room update: " + base.getType());

            switch (base.getType()) {
                case START -> {
                    RoomStartMessage msg = gson.fromJson(json, RoomStartMessage.class);

                    Platform.runLater(() -> {
                        try {
                            System.out.println("Starting game, connecting to game server...");
                            clearSocketListener();
                            // navigate to game screen
                            Main.root.getChildren().clear();
                            GameStage gameStage = new GameStage();
                            NetworkClient nc = new NetworkClient(gameStage);
                            gameStage.setNetworkClient(nc);
                            nc.connect(msg.getGameServerHost(), msg.getGameServerPort());
                            nc.send(new ClientHelloPacket("1.0", SessionUser.getUser().getUsername(), msg.getRoomCode()));
                        } catch (IOException e) {
                            System.out.println(e.getMessage());
                            e.printStackTrace();
                        }
                    });
                }

                case JOIN -> {
                    RoomJoinMessage msg = gson.fromJson(json, RoomJoinMessage.class);

                    if (msg.getRoomCode().equals(this.roomCode) == false) {
                        return;
                    }

                    Platform.runLater(() -> {
                        roomDetails.getPlayers().add(
                                new PlayerDetailsObject(
                                        msg.getUserName(),
                                        RoomPlayerRole.PLAYER
                                )
                        );

                        renderPlayer(roomDetails);
                    });
                }

                case LEAVE -> {
                    RoomLeaveMessage msg = gson.fromJson(json, RoomLeaveMessage.class);

                    if (msg.getRoomCode().equals(this.roomCode) == false) {
                        return;
                    }

                    Platform.runLater(() -> {
                        System.out.println(msg.isOwnerLeaving());
                        if (msg.isOwnerLeaving() == true) {
                            try {
                                clearSocketListener();
                                // owner leave, go back to room list
                                Main.root.getChildren().clear();
                                Pane roomListPane = ResourceLoader.loadRoomList();
                                Main.root.getChildren().add(roomListPane);
                            } catch (IOException e) {
                                System.out.println(e.getMessage());
                                e.printStackTrace();
                            }
                        } else {
                            roomDetails.getPlayers().removeIf(
                                    p -> p.getUsername().equals(msg.getUserName())
                            );
                            renderPlayer(roomDetails);
                        }
                    });
                }
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
            e.printStackTrace();
        }
    }

    public void onStartGame(MouseEvent event) throws IOException {
        // TODO: implement start game
        HttpClient.post("/api/room/start", "\"" + roomCode + "\"");
    }

    public void onExit(MouseEvent event) {
        String reqJson = "\"" + roomCode + "\"";

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                HttpClient.post("/api/room/leave", reqJson);
                return null;
            }
        };

        btn_exit_game.disableProperty().bind(task.runningProperty());

        task.setOnSucceeded(e -> {
            // remove listener
            clearSocketListener();

            try {
                Main.root.getChildren().clear();
                Pane roomListPane = ResourceLoader.loadRoomList();
                Main.root.getChildren().add(roomListPane);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        });

        task.setOnFailed(e -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Failed to leave room");
            alert.setContentText(e.getSource().getException().getMessage());
            alert.show();
        });

        new Thread(task).start();
    }

    public void clearSocketListener() {
        GameWebSocketClient ws = GameWebSocketClient.getInstance();
        ws.removeListener(roomDetailsListener);
    }
}
