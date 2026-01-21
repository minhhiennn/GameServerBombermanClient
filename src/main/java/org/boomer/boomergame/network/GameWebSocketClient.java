package org.boomer.boomergame.network;

import okhttp3.*;
import org.boomer.boomergame.objects.lobby.logic.SessionUser;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class GameWebSocketClient extends WebSocketListener {

    private static GameWebSocketClient INSTANCE;

    public static synchronized GameWebSocketClient getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new GameWebSocketClient();
        }
        return INSTANCE;
    }

    private static final String WS_URL =
            "ws://146.190.92.30:8080/ws/game?username=";

    private final OkHttpClient client = new OkHttpClient();
    private WebSocket webSocket;

    // heartbeat
    private ScheduledExecutorService scheduler;

    // ===== Observer =====
    public interface MessageListener {
        void onMessage(String text);
    }

    private final List<MessageListener> listeners = new CopyOnWriteArrayList<>();

    private GameWebSocketClient() {}

    /* =========================
       Public API
     ========================= */

    public synchronized void connect() {
        if (webSocket != null) return;

        Request request = new Request.Builder()
                .url(WS_URL + SessionUser.getUser().getUsername())
                .build();

        webSocket = client.newWebSocket(request, this);
    }

    public void send(String msg) {
        if (webSocket != null) {
            webSocket.send(msg);
        }
    }

    public synchronized void close() {
        if (webSocket != null) {
            webSocket.close(1000, "App closed");
            webSocket = null;
        }
    }

    /* =========================
       Observer
     ========================= */

    public void addListener(MessageListener l) {
        listeners.add(l);
    }

    public void removeListener(MessageListener l) {
        listeners.remove(l);
    }

    public void clearListeners() {
        listeners.clear();
    }

    /* =========================
       Heartbeat
     ========================= */

    private void startPingLoop() {
        if (scheduler != null) return;

        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(() -> {
            System.out.println("Sending PING to server");
            if (webSocket != null) {
                webSocket.send("PING");
            }
        }, 0, 5, TimeUnit.SECONDS);
    }

    private void stopPingLoop() {
        if (scheduler != null) {
            scheduler.shutdownNow();
            scheduler = null;
        }
    }

    /* =========================
       WebSocket callbacks
     ========================= */

    @Override
    public void onOpen(WebSocket ws, Response response) {
        System.out.println("WS connected");
        startPingLoop();
    }

    @Override
    public void onMessage(WebSocket ws, String text) {
        for (MessageListener l : listeners) {
            l.onMessage(text);
        }
    }

    @Override
    public void onClosing(WebSocket ws, int code, String reason) {
        System.out.println("WS closing: " + reason);
    }

    @Override
    public void onClosed(WebSocket ws, int code, String reason) {
        System.out.println("WS closed: " + reason);
        stopPingLoop();
        webSocket = null;
    }

    @Override
    public void onFailure(WebSocket ws, Throwable t, Response response) {
        System.out.println("WS failure: " + t.getMessage());
        stopPingLoop();
        webSocket = null;
    }
}
