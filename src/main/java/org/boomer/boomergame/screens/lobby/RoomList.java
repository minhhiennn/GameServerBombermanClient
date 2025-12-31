package org.boomer.boomergame.screens.lobby;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import org.boomer.boomergame.Main;
import org.boomer.boomergame.helpers.ResourceLoader;
import org.boomer.boomergame.network.GameWebSocketClient;
import org.boomer.boomergame.network.HttpClient;
import org.boomer.boomergame.network.message.BaseMessage;
import org.boomer.boomergame.network.message.RoomCreateMessage;
import org.boomer.boomergame.network.message.RoomJoinMessage;
import org.boomer.boomergame.network.message.RoomLeaveMessage;
import org.boomer.boomergame.objects.lobby.logic.RoomListObject;
import org.boomer.boomergame.objects.lobby.ui.RoomListItem;
import org.boomer.boomergame.screens.Screen;
import org.boomer.boomergame.screens.lobby.RoomDetails;

import java.lang.reflect.Type;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class RoomList implements Screen, Initializable {
    private final GameWebSocketClient.MessageListener roomListListener = this::handleRoomUpdates;

    @FXML
    VBox container_vbox;

    @FXML
    Label btn_create_game, btn_exit_game;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        Task<List<RoomListObject>> task = new Task<>() {
            @Override
            protected List<RoomListObject> call() throws Exception {
                Gson gson = new Gson();
                String res = HttpClient.get("/api/room/list");
                Type type = new TypeToken<List<RoomListObject>>() {
                }.getType();
                return gson.fromJson(res, type);
            }
        };

        task.setOnSucceeded(e -> {
            for (RoomListObject room : task.getValue()) {
                container_vbox.getChildren().add(
                        new RoomListItem(
                                room.getRoomCode(),
                                room.getOwnerUsername(),
                                room.getPlayerCount(),
                                room.getMaxPlayers(),
                                container_vbox,
                                roomListListener
                        )
                );
            }

            GameWebSocketClient ws = GameWebSocketClient.getInstance();

            ws.addListener(roomListListener);
        });

        task.setOnFailed(e -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Load room list failed");
            alert.setHeaderText(null);
            alert.setContentText("Can't load room list, please try again!");
            alert.show();
        });

        new Thread(task).start();
    }


    public void handleRoomUpdates(String json) {
        Gson gson = new Gson();
        try {
            BaseMessage base = gson.fromJson(json, BaseMessage.class);

            if (base == null || base.getType() == null) return;

            switch (base.getType()) {
                case CREATE -> {
                    RoomCreateMessage msg = gson.fromJson(json, RoomCreateMessage.class);

                    Platform.runLater(() -> {
                        container_vbox.getChildren().add(
                                new RoomListItem(
                                        msg.getRoomCode(),
                                        msg.getUserName(),
                                        1,
                                        4,
                                        container_vbox,
                                        roomListListener
                                )
                        );
                    });
                }

                case JOIN -> {
                    RoomJoinMessage msg = gson.fromJson(json, RoomJoinMessage.class);

                    Platform.runLater(() -> {
                        for (var node : container_vbox.getChildren()) {
                            if (node instanceof RoomListItem item) {
                                if (item.getRoomCode().equals(msg.getRoomCode())) {
                                    item.updateSlot(item.getCurrentPlayer() + 1);
                                    break;
                                }
                            }
                        }
                    });
                }

                case LEAVE -> {
                    RoomLeaveMessage msg = gson.fromJson(json, RoomLeaveMessage.class);

                    Platform.runLater(() -> {
                        for (var node : container_vbox.getChildren()) {
                            if (node instanceof RoomListItem item) {
                                if (item.getRoomCode().equals(msg.getRoomCode())) {
                                    if (msg.isOwnerLeaving() == true) {
                                        // remove the room item from the list
                                        container_vbox.getChildren().remove(item);
                                    } else {
                                        item.updateSlot(item.getCurrentPlayer() - 1);
                                    }
                                    break;
                                }
                            }
                        }
                    });
                }
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
            e.printStackTrace();
        }

    }

    public void onCreateGame(MouseEvent mouseEvent) {
        Task<String> createRoomTask = new Task<>() {
            @Override
            protected String call() throws Exception {
                return HttpClient.post("/api/room/create", "{}");
            }
        };

        btn_create_game.disableProperty().bind(createRoomTask.runningProperty());

        createRoomTask.setOnSucceeded(event -> {
            String res = createRoomTask.getValue();
            System.out.println("Room created: " + res);

            GameWebSocketClient ws = GameWebSocketClient.getInstance();
            ws.removeListener(roomListListener);

            try {
                Main.root.getChildren().clear();

                FXMLLoader loader = ResourceLoader.loader("fxml/RoomDetails.fxml");
                Parent roomDetailsPane = loader.load();

                RoomDetails controller = loader.getController();
                controller.getData(res);

                Main.root.getChildren().add(roomDetailsPane);

            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        createRoomTask.setOnFailed(event -> {
            Throwable ex = createRoomTask.getException();
            ex.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Create room failed");
            alert.setHeaderText(null);
            alert.setContentText("Can't create room, please try again!");
            alert.show();
        });

        new Thread(createRoomTask).start();

    }

    public void onExitGame(MouseEvent mouseEvent) {
        GameWebSocketClient ws = GameWebSocketClient.getInstance();
        ws.removeListener(roomListListener);

        ws.close(); // đóng websocket nếu có

        Platform.exit();   // ⬅ đóng JavaFX
        System.exit(0);    // ⬅ đảm bảo JVM tắt hẳn
    }
}
