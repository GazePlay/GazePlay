package net.gazeplay.games.TowerDefense;

import javafx.scene.shape.Circle;
import javafx.scene.shape.Shape;

/**
 * A projectile shot by a tower, moving in a straight line; positions and speeds in tiles (per frame).
 */
public class Projectile {

    private double x;
    private double y;
    private final double size;
    private double speedX;
    private double speedY;
    private double damage;

    /**
     * Creates a projectile at a position (in tiles), moving at a speed per frame, of a size, with its damage.
     */
    public Projectile(double x, double y, double speedX, double speedY, double size, double damage){
        this.x = x;
        this.y = y;
        this.size = size;
        this.speedX = speedX;
        this.speedY = speedY;
        this.damage = damage;
    }

    /**
     * Moves the projectile by its speed.
     */
    public void move(){
        x += speedX;
        y += speedY;
    }

    /**
     * @return the horizontal position, in tiles
     */
    public double getX() {
        return x;
    }

    /**
     * @return the vertical position, in tiles
     */
    public double getY() {
        return y;
    }

    /**
     * @return the size of the projectile, in tiles
     */
    public double getSize() {
        return size;
    }

    /**
     * @return the health the projectile takes from the enemy it hits
     */
    public double getDamage() {
        return damage;
    }

    /**
     * @return the zone where the projectile hits an enemy
     */
    public Shape getHitbox(){
        return new Circle(x, y, size);
    }
}
