package se233.project2.model;

import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import se233.project2.view.GameStage;

import java.util.List;

public class GameCharacter extends Pane {
    private AnimatedSprite imageView;
    private Image characterSheet;

    private int x;
    private int y;
    private double velocityX = 0;
    private double velocityY = 0;

    private boolean onGround = false;
    private boolean facingRight = true;
    private boolean isProne = false;
    private boolean isShooting = false;

    private final double GRAVITY = 0.5;
    private final double JUMP_FORCE = -12;
    private final double MOVE_SPEED = 4;
    private final double MAX_FALL_SPEED = 10;

    private int animationTick = 0;
    private final int ANIMATION_SPEED = 5;  // ลดจาก 8 → 5 เพื่อให้เร็วขึ้น

    // Sprite dimensions - แบบง่าย 3 frames
    private static final int SPRITE_WIDTH = 47;   // 141 / 3
    private static final int SPRITE_HEIGHT = 36;

    // Sprite sheet แบบง่าย: 3 columns x 1 row
    private static final int OFFSET_X = 0;
    private static final int OFFSET_Y = 0;
    private static final int SPACING_X = 47;  // 141 / 3
    private static final int SPACING_Y = 36;

    // Animation: ใช้ 3 frames สำหรับเดิน
    // Frame 0, 1, 2 = Walk cycle

    public GameCharacter(int x, int y) {
        this.x = x;
        this.y = y;

        // Load sprite
        characterSheet = loadCharacterSprite();

        if (characterSheet != null) {
            // สร้าง AnimatedSprite แบบง่าย
            imageView = new AnimatedSprite(
                    characterSheet,
                    3,                  // 3 columns
                    3,                  // 3 frames
                    OFFSET_X,           // offsetX = 0
                    OFFSET_Y,           // offsetY = 0
                    SPRITE_WIDTH,       // width = 47
                    SPRITE_HEIGHT,      // height = 36
                    SPACING_X,          // spacingX = 47
                    SPACING_Y           // spacingY = 36
            );

            // แสดงขนาดจริง
            imageView.setFitWidth(SPRITE_WIDTH);
            imageView.setFitHeight(SPRITE_HEIGHT);
            imageView.setPreserveRatio(true);
            imageView.setSmooth(false);

            this.getChildren().add(imageView);
        } else {
            // Fallback
            Rectangle placeholder = new Rectangle(SPRITE_WIDTH, SPRITE_HEIGHT, Color.HOTPINK);
            this.getChildren().add(placeholder);
        }

        this.setTranslateX(x);
        this.setTranslateY(y);
    }

    private Image loadCharacterSprite() {
        try {
            String path = "/se233/project2/assets/player/kitty_walk.png";
            var stream = getClass().getResourceAsStream(path);
            if (stream != null) {
                return new Image(stream);
            }
        } catch (Exception e) {
            System.err.println("Error loading sprite: " + e.getMessage());
        }
        return null;
    }

    public void update(Keys keys, List<Platform> platforms) {
        // Horizontal movement
        velocityX = 0;

        if (!isProne) {
            if (keys.isPressed(KeyCode.LEFT)) {
                velocityX = -MOVE_SPEED;
                facingRight = false;
            } else if (keys.isPressed(KeyCode.RIGHT)) {
                velocityX = MOVE_SPEED;
                facingRight = true;
            }
        }

        // Jump
        if (keys.isPressed(KeyCode.UP) && onGround) {
            velocityY = JUMP_FORCE;
            onGround = false;
        }

        // Prone
        isProne = keys.isPressed(KeyCode.DOWN) && onGround;

        // Shoot
        isShooting = keys.isPressed(KeyCode.SPACE);

        // Gravity
        if (!onGround) {
            velocityY += GRAVITY;
            if (velocityY > MAX_FALL_SPEED) {
                velocityY = MAX_FALL_SPEED;
            }
        }

        // Update position
        x += velocityX;
        y += velocityY;

        // Boundaries (ใช้ SPRITE_WIDTH)
        if (x < 0) x = 0;
        if (x > GameStage.WIDTH - SPRITE_WIDTH) x = GameStage.WIDTH - SPRITE_WIDTH;

        // Platform collision
        onGround = false;
        for (Platform platform : platforms) {
            if (platform.isPlayerOnTop(x, y, SPRITE_WIDTH, SPRITE_HEIGHT) && velocityY >= 0) {
                // วางตัวละครบน platform
                y = platform.getTop() - SPRITE_HEIGHT;
                velocityY = 0;
                onGround = true;
                break;
            }
        }

        // Ground collision (fallback ถ้าตกนอก platform)
        if (y >= GameStage.HEIGHT - SPRITE_HEIGHT) {
            y = GameStage.HEIGHT - SPRITE_HEIGHT;
            velocityY = 0;
            onGround = true;
        }

        // Update animation
        updateAnimation();

        // Update visual position
        this.setTranslateX(x);
        this.setTranslateY(y);

        // Flip sprite
        if (imageView != null) {
            imageView.setScaleX(facingRight ? 1 : -1);
        }
    }

    private void updateAnimation() {
        if (imageView == null) return;

        // เช็ค state ก่อนว่าควรเล่น animation หรือไม่
        boolean isMoving = (velocityX != 0 || velocityY != 0);

        // ถ้ากำลังเคลื่อนไหว → เล่น animation
        if (isMoving) {
            animationTick++;

            if (animationTick >= ANIMATION_SPEED) {
                animationTick = 0;
                imageView.tick();  // ไปเฟรมถัดไป
            }
        } else {
            // หยุดนิ่ง → reset กลับไปเฟรม 0
            animationTick = 0;
            imageView.reset();
        }
    }

    public double getCenterX() {
        return x + (SPRITE_WIDTH / 2);  // 47 / 2 = 23.5
    }

    public double getCenterY() {
        return y + (SPRITE_HEIGHT / 2);  // 36 / 2 = 18
    }

    public boolean isFacingRight() {
        return facingRight;
    }

    public boolean isShooting() {
        return isShooting;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}