package org.boomer.boomergame;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import org.boomer.boomergame.core.GameStage;
import org.boomer.boomergame.helpers.GameConfig;
import org.boomer.boomergame.helpers.ResourceLoader;
import org.boomer.boomergame.network.NetworkClient;
import org.boomer.boomergame.network.core.ClientHelloPacket;
import org.kordamp.bootstrapfx.BootstrapFX;

import java.io.IOException;

public class Main extends Application {
    public static AnchorPane root = new AnchorPane();

    @Override
    public void start(Stage stage) throws IOException {
        Scene scene = new Scene(root, GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
        scene.getStylesheets().add(BootstrapFX.bootstrapFXStylesheet());
        stage.setTitle("Boomer Game");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        Pane mainMenu = ResourceLoader.loadMainMenu();
        root.getChildren().add(mainMenu);

//        // STEP 1: Create GameStage (no-arg constructor, no dependency)
//        GameStage gameStage = new GameStage();
//
//        // STEP 2: Create NetworkClient with GameStage as GameStateHandler
//        NetworkClient nc = new NetworkClient(gameStage);
//
//        // STEP 3: Inject NetworkClient into GameStage (setter injection)
//        gameStage.setNetworkClient(nc);
//
//        // STEP 4: Connect and send hello packet
//        nc.connect("localhost", 5056);
//        nc.send(new ClientHelloPacket("1.0", "Player3", 1));
    }

    public static void main(String[] args) {
        launch();
    }
}
