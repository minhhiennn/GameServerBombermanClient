package org.boomer.boomergame.helpers;

import javafx.fxml.FXMLLoader;
import javafx.scene.layout.Pane;
import org.boomer.boomergame.Main;
import org.boomer.boomergame.screens.lobby.RoomDetails;

import java.io.IOException;

public class ResourceLoader {

    public static FXMLLoader loader(String resourceURL) {
        return new FXMLLoader(Main.class.getResource(resourceURL));
    }

    public RoomDetails loadRoomDetailsController() throws IOException {
        FXMLLoader fxmlLoader = loader("fxml/RoomDetails.fxml");
        fxmlLoader.load();
        return fxmlLoader.getController();
    }

    public static Pane loadMainMenu() throws IOException {
        return loader("fxml/MainMenu.fxml").load();
    }

    public static Pane loadRoomList() throws IOException {
        return loader("fxml/RoomList.fxml").load();
    }

    public static Pane loadRoomDetails() throws IOException {
        return loader("fxml/RoomDetails.fxml").load();
    }
}
