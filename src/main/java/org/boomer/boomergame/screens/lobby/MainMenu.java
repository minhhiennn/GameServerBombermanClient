package org.boomer.boomergame.screens.lobby;

import com.google.gson.Gson;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import org.boomer.boomergame.Main;
import org.boomer.boomergame.helpers.ResourceLoader;
import org.boomer.boomergame.network.GameWebSocketClient;
import org.boomer.boomergame.network.HttpClient;
import org.boomer.boomergame.network.dto.request.UserDTORequest;
import org.boomer.boomergame.objects.lobby.logic.SessionUser;
import org.boomer.boomergame.objects.lobby.logic.User;
import org.boomer.boomergame.screens.Screen;

import java.net.URL;
import java.util.ResourceBundle;

public class MainMenu implements Screen, Initializable {

    @FXML
    Pane root;

    @FXML
    TextField usernameField;

    @FXML
    PasswordField passwordField;

    public void initBgImage() {
        Image bg = new Image(String.valueOf(Main.class.getResource("images/boomerBg.jpg")));

        BackgroundSize bgSize = new BackgroundSize(
                BackgroundSize.AUTO,
                BackgroundSize.AUTO,
                false, false, true, true
        );

        BackgroundImage bgImage = new BackgroundImage(
                bg,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                bgSize
        );

        root.setBackground(new Background(bgImage));
    }

    public MainMenu() {
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initBgImage();
    }

    public void onLogin(MouseEvent mouseEvent) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        new Thread(() -> {
            try {
                Gson gson = new Gson();
                String res = HttpClient.post("/api/user/login",
                        gson.toJson(new UserDTORequest(username, password))
                );

                SessionUser.setUser(gson.fromJson(res, User.class));

                // open socket connection
                GameWebSocketClient.getInstance().connect();
                // loop ping pong to server


                Platform.runLater(() -> {
                    try {
                        Main.root.getChildren().clear();
                        Pane roomListPane = ResourceLoader.loadRoomList();
                        Main.root.getChildren().add(roomListPane);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });

            } catch (Exception e) {
                Platform.runLater(() -> {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Login failed");
                    alert.setHeaderText(null);
                    alert.setContentText(e.getMessage());
                    alert.show();
                });
            }
        }).start();
    }

    public void onRegister(MouseEvent mouseEvent) {
    }
}
