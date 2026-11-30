package net.gazeplay.games.TowerDefense;

import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;

/**
 * Missile of the missile tower: an animated projectile that explodes on impact, damaging the enemies around.
 */
public class Missile extends Projectile {

    private int frameIndex;
    private int tick;
    private boolean isActive;
    private final double rotation;

    /**
     * Creates a missile flying from a position (in tiles), at a speed per frame, turned by an angle, with its damage.
     */
    public Missile(double x, double y, double speedX, double speedY, double rotation, double damage) {
        super(x, y, speedX, speedY, 1, damage);
        tick = 0;
        frameIndex = 0;
        isActive = true;
        this.rotation = rotation;
    }

    @Override
    public void move() {
        if(isActive){
            super.move();
        }else{
            if(tick++>=5){
                frameIndex++;
                tick = 0;
            }
        }
    }

    /**
     * @return the frame of the explosion shown, once the missile has hit
     */
    public int getFrameIndex(){
        return frameIndex;
    }

    /**
     * @return whether the missile is still flying (else it explodes)
     */
    public boolean isActive() {
        return isActive;
    }

    /**
     * Sets whether the missile is still flying; false starts its explosion.
     */
    public void setActive(boolean active) {
        isActive = active;
    }

    /**
     * @return the angle of the missile, in degrees
     */
    public double getRotation() {
        return rotation;
    }

    @Override
    public Shape getHitbox() {
        Rectangle rect = new Rectangle(getX()+0.4, getY()+0.15, 0.2, 0.7);
        rect.setRotate(rotation);
        return rect;
    }
}
