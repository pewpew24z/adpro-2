package se233.project2.model.item;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class Bullet extends ImageView {
    private double velocityX;
    private boolean active = true;

    public Bullet(Image sprite, double x, double y, boolean facingRight) {
        if (sprite != null) {
            this.setImage(sprite);
            this.setFitWidth(20);
            this.setFitHeight(20);
        } else {
            // Fallback: use a circle
            Circle circle = new Circle(10, Color.YELLOW);
        }

        this.setX(x);
        this.setY(y);
        this.velocityX = facingRight ? 8 : -8;
    }

    public void update() {
        this.setX(this.getX() + velocityX);

        // Deactivate if off screen
        if (this.getX() < -50 || this.getX() > 1350) {
            active = false;
        }
    }

    public boolean isActive() {
        return active;
    }
}