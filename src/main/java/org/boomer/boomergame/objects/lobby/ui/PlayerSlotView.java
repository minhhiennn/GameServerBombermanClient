package org.boomer.boomergame.objects.lobby.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import org.boomer.boomergame.Main;

public class PlayerSlotView extends Pane {

    private final Label nameLabel;
    private final Label roleLabel;
    private final ImageView avatarView;

    public PlayerSlotView(String playerName, String role) {

        // Kích thước giống FXML cũ
        setPrefWidth(200);
        setPrefHeight(200);
        setStyle("-fx-border-color: black;");

        // Avatar
        avatarView = new ImageView();
        avatarView.setFitWidth(180);
        avatarView.setFitHeight(120);
        avatarView.setLayoutX(97);
        avatarView.setLayoutY(25);
        avatarView.setPreserveRatio(true);

        avatarView.setImage(new Image(
                Main.class.getResource("images/iconAvartar.png").toExternalForm()
        ));

        // Label tên
        nameLabel = new Label(playerName);
        nameLabel.setPrefWidth(100);
        nameLabel.setAlignment(Pos.CENTER);
        nameLabel.setLayoutX(107);
        nameLabel.setLayoutY(159);
        nameLabel.setStyle("-fx-text-fill: #080808;");

        // Label role (Owner / Player)
        roleLabel = new Label(role);
        roleLabel.setPrefWidth(100);
        roleLabel.setAlignment(Pos.CENTER);
        roleLabel.setLayoutX(107);
        roleLabel.setLayoutY(176);
        roleLabel.setStyle("-fx-text-fill: #201d1d;");

        getChildren().addAll(avatarView, nameLabel, roleLabel);
    }

    // ===== Setter để update động =====
    public void setPlayerName(String name) {
        nameLabel.setText(name);
    }

    public void setRole(String role) {
        roleLabel.setText(role);
    }

    public void setAvatar(Image image) {
        avatarView.setImage(image);
    }
}
