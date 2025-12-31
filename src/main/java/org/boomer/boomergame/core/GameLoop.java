package org.boomer.boomergame.core;

import javafx.animation.AnimationTimer;


public class GameLoop extends AnimationTimer {
    final double drawInterval = 1000000000 / 60;
    double delta = 0;
    long lastTime = System.nanoTime();
    long timer = 0;
    long currentTime;
    int drawCount = 0;

    private final GameStage gameStage;
    private static GameLoop instance;

    public GameLoop(GameStage gameStage) {
        this.gameStage = gameStage;
        //get Instance
        instance = this;
    }

    public GameLoop getInstance() {
        return instance;
    }

    @Override
    public void handle(long l) {
        currentTime = System.nanoTime();
        delta += (currentTime - lastTime) / drawInterval;
        timer += (currentTime - lastTime);
        lastTime = currentTime;

        if (delta >= 1) {
            try {
                // handle game update and render here
                gameStage.update();
                gameStage.draw();
                delta--;
                drawCount++;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        if (timer >= 1000000000) {
            drawCount = 0;
            timer = 0;
        }
    }

    public void startLoop() {
        this.start();
    }

    public void stopLoop() {
        this.stop();
    }
}
