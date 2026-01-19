module org.boomer.boomergame {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires org.kordamp.bootstrapfx.core;
    requires okhttp3;
    requires com.google.gson;
    requires java.desktop;

    opens org.boomer.boomergame to javafx.fxml;
    opens org.boomer.boomergame.screens to javafx.fxml;
    opens org.boomer.boomergame.network.dto.request to com.google.gson;
    opens org.boomer.boomergame.objects.lobby.logic to com.google.gson;
    opens org.boomer.boomergame.network.message to com.google.gson;
    exports org.boomer.boomergame;
    opens org.boomer.boomergame.screens.lobby to javafx.fxml;
    exports org.boomer.boomergame.network;
    opens org.boomer.boomergame.network to javafx.fxml;
}