package se233.project2.view;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import se233.project2.model.GameCharacter;
import se233.project2.model.Keys;
import se233.project2.model.Platform;
import se233.project2.model.item.Bullet;
import java.util.ArrayList;
import java.util.List;

public class GameStage extends Pane {
    public static final int WIDTH = 1280;
    public static final int HEIGHT = 720;

    private ImageView backgroundImageView;
    private GameCharacter player;
    private Keys keys;
    private Score scoreLabel;
    private List<Bullet> bullets;
    private List<Platform> platforms;
    private Image bulletSprite;

    private int shootCooldown = 0;
    private final int SHOOT_DELAY = 15;

    public GameStage() {
        this.setPrefWidth(WIDTH);
        this.setPrefHeight(HEIGHT);

        // stage 1
        Image backgroundImage = loadImage("stage/Stage1.png");
        if (backgroundImage != null) {
            backgroundImageView = new ImageView(backgroundImage);
            backgroundImageView.setFitWidth(WIDTH);
            backgroundImageView.setFitHeight(HEIGHT);
            backgroundImageView.setPreserveRatio(false);
        } else {
            backgroundImageView = new ImageView();
            Rectangle bg = new Rectangle(WIDTH, HEIGHT, Color.SKYBLUE);
            this.getChildren().add(0, bg);
        }

        // Bullet sprite
        bulletSprite = loadImage("effect/image.png");

        // Initialize platforms (ตามตำแหน่งใน Stage1.png)
        platforms = new ArrayList<>();
        createPlatforms();

        // Initialize
        keys = new Keys();
        bullets = new ArrayList<>();
        player = new GameCharacter(100, 100);  // เริ่มที่ตำแหน่งสูง
        scoreLabel = new Score(20, 20);

        // Add to pane
        this.getChildren().addAll(backgroundImageView, player, scoreLabel);

        // Key listeners
        this.setOnKeyPressed(event -> keys.update(event.getCode(), true));
        this.setOnKeyReleased(event -> keys.update(event.getCode(), false));
        this.setFocusTraversable(true);
    }

    private void createPlatforms() {

        platforms.add(new Platform(0, 260, 352, 96));      // Platform 1: ซ้ายบน
        platforms.add(new Platform(364, 408, 176, 60));    // Platform 2: กลาง-ซ้าย (เล็ก)
        platforms.add(new Platform(0, 488, 360, 96));      // Platform 3: ซ้ายล่าง
        platforms.add(new Platform(544, 516, 168, 96));    // Platform 4: กลาง
        platforms.add(new Platform(712, 552, 568, 116));   // Platform 5: ขวาล่าง (ยาว)
        platforms.add(new Platform(360, 556, 184, 104));   // Platform 6: กลางล่าง
    }

    public void update() {
        player.update(keys, platforms);

        // Shooting
        shootCooldown--;
        if (player.isShooting() && shootCooldown <= 0) {
            shoot();
            shootCooldown = SHOOT_DELAY;
        }

        // Update bullets
        List<Bullet> bulletsToRemove = new ArrayList<>();
        for (Bullet bullet : bullets) {
            bullet.update();
            if (!bullet.isActive()) {
                bulletsToRemove.add(bullet);
                this.getChildren().remove(bullet);
            }
        }
        bullets.removeAll(bulletsToRemove);
    }

    private void shoot() {
        double bulletX = player.getCenterX() + (player.isFacingRight() ? 30 : -30);
        double bulletY = player.getCenterY();

        Bullet bullet = new Bullet(bulletSprite, bulletX, bulletY, player.isFacingRight());
        bullets.add(bullet);
        this.getChildren().add(bullet);

        scoreLabel.addScore(1);
    }

    private Image loadImage(String filename) {
        try {
            String path = "/se233/project2/assets/" + filename;
            var stream = getClass().getResourceAsStream(path);
            if (stream != null) {
                return new Image(stream);
            }
        } catch (Exception e) {
            System.err.println("Error loading " + filename + ": " + e.getMessage());
        }
        return null;
    }

    public Keys getKeys() {
        return keys;
    }

    public GameCharacter getPlayer() {
        return player;
    }

    public Score getScore() {
        return scoreLabel;
    }

    public List<Platform> getPlatforms() {
        return platforms;
    }
}