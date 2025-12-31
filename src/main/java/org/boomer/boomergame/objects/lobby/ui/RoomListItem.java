package org.boomer.boomergame.objects.lobby.ui;

import javafx.concurrent.Task;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Paint;
import javafx.scene.text.Text;
import org.boomer.boomergame.Main;
import org.boomer.boomergame.helpers.ResourceLoader;
import org.boomer.boomergame.network.GameWebSocketClient;
import org.boomer.boomergame.network.HttpClient;
import org.boomer.boomergame.screens.lobby.RoomDetails;

import java.io.IOException;
import java.util.Objects;

public class RoomListItem extends Pane {
    private String roomCode;
    private String ownerName;
    private int currentPlayer;
    private int maxPlayer;

    private GameWebSocketClient.MessageListener roomListListener;

    private VBox parentContainer;

    private ImageView avatarView;
    private Label ownerLabel;
    private Text slotText;

    public RoomListItem(String roomCode, String ownerName, int currentPlayer, int maxPlayer, VBox parentContainer, GameWebSocketClient.MessageListener roomListListener) {
        this.roomCode = roomCode;
        this.ownerName = ownerName;
        this.currentPlayer = currentPlayer;
        this.maxPlayer = maxPlayer;
        this.parentContainer = parentContainer;
        this.roomListListener = roomListListener;

        // ================= UI =================
        initUI();

        // ================= LOGIC =================
        initLogic();
    }

    private void initLogic() {
        this.setOnMouseClicked((event) -> {
            // Xử lý khi người dùng click vào item phòng
            System.out.println("Clicked on room: " + roomCode);
            parentContainer.setDisable(true);
            // Thêm logic tham gia phòng ở đây
            String reqJson = "\"" + roomCode + "\"";

            Task<Void> task = new Task<>() {
                @Override
                protected Void call() throws Exception {
                    HttpClient.post("/api/room/join", reqJson);
                    return null;
                }
            };

            task.setOnSucceeded(e -> {
                parentContainer.setDisable(false);

                GameWebSocketClient ws = GameWebSocketClient.getInstance();
                ws.removeListener(roomListListener);
                // chuyển scene hoặc tiếp tục logic join room
                try {
                    Main.root.getChildren().clear();
                    FXMLLoader loader = ResourceLoader.loader("fxml/RoomDetails.fxml");
                    Parent roomDetailsPane = loader.load();
                    RoomDetails roomDetailsController = loader.getController();
                    roomDetailsController.getData(roomCode);
                    Main.root.getChildren().add(roomDetailsPane);
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }

            });

            task.setOnFailed(e -> {
                parentContainer.setDisable(false);
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Join Room Error");
                alert.setHeaderText(null);
                alert.setContentText("Cannot join room, please try again!");
                alert.show();
            });

            new Thread(task).start();
        });
    }

    private void initUI() {
        this.setPrefSize(636, 50);
        this.setStyle(
                "-fx-border-color: gray;" +
                        "-fx-border-radius: 4;" +
                        "-fx-cursor: hand;"
        );

        // Avatar
        avatarView = new ImageView(
                new Image(Objects.requireNonNull(Main.class.getResource("images/iconAvartar.png")).toExternalForm())
        );
        avatarView.setLayoutX(14);
        avatarView.setLayoutY(7);
        avatarView.setFitWidth(36);
        avatarView.setFitHeight(36);
        avatarView.setPreserveRatio(true);

        // Owner name
        ownerLabel = new Label(ownerName);
        ownerLabel.setAlignment(Pos.CENTER);
        ownerLabel.setTextFill(Paint.valueOf("black"));
        ownerLabel.setLayoutX(62);
        ownerLabel.setLayoutY(20);
        ownerLabel.setPrefWidth(150);

        // Slot text
        slotText = new Text(formatSlot());
        slotText.setLayoutX(223);
        slotText.setLayoutY(31);
        slotText.setFill(Paint.valueOf("#bac127"));

        this.getChildren().addAll(avatarView, ownerLabel, slotText);
        this.setCursor(javafx.scene.Cursor.HAND);
    }

    // ================= LOGIC =================
    private String formatSlot() {
        return "(" + currentPlayer + "/" + maxPlayer + ")";
    }

    public String getRoomCode() {
        return roomCode;
    }

    public int getCurrentPlayer() {
        return currentPlayer;
    }

    public void updateSlot(int currentPlayer) {
        this.currentPlayer = currentPlayer;
        slotText.setText(formatSlot());
    }
}
