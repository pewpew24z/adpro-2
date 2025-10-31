package se233.project2.controller;

import javafx.animation.AnimationTimer;
import se233.project2.view.GameStage;

public class GameLoop extends AnimationTimer {
    private GameStage gameStage;
    private long lastUpdate = 0;
    private final long FRAME_TIME = 16_666_666;

    public GameLoop(GameStage gameStage) {
        this.gameStage = gameStage;
    }

    @Override
    public void handle(long now) {
        if (now - lastUpdate >= FRAME_TIME) {
            gameStage.update();
            lastUpdate = now;
        }
    }
}