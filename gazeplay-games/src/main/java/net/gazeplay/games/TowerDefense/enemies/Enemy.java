package net.gazeplay.games.TowerDefense.enemies;

import javafx.geometry.Point2D;
import javafx.scene.image.Image;
import javafx.scene.shape.Rectangle;
import lombok.Getter;
import net.gazeplay.games.TowerDefense.maps.Map;

import static net.gazeplay.games.TowerDefense.maps.Map.*;

/**
 * An enemy of the Tower Defense game, following the road of the map from its start to its end. Positions and speeds in
 * tiles (per frame).
 */
public abstract class Enemy {

    private final Map map;
    private final double reward;
    private double x;
    private double y;
    private double speedX;
    private double speedY;
    private double maxHealth;
    private double currentHealth;
    private boolean reachedEnd;
    private boolean isFrozen;
    @Getter
    private final Image enemyImage;

    /**
     * Creates an enemy at a position of the map (in tiles), with its health, the money it gives when destroyed, its
     * speed per frame and its image.
     */
    public Enemy(Map map, double x, double y, double maxHealth, double reward, double speedX,Image enemyImage){
        this.map = map;
        this.x = x;
        this.y = y;
        reachedEnd = false;
        isFrozen = false;

        //Basic enemy : 50
        this.maxHealth = maxHealth;
        currentHealth = maxHealth;
        //Basic enemy : 5
        this.reward = reward;

        // In Tile/tick
        //Basic enemy : 1.0/60
        this.speedX = speedX;
        speedY = 0;

        //Enemy Image
        this.enemyImage = enemyImage;
    }

    /**
     * Moves the enemy along the road, turning at its bends; marks it when it reaches the end. The game does not move
     * the enemies frozen by its blizzard.
     */
    public void move(){
        double newX = x + speedX;
        if(speedX > 0){
            newX += 1;
        }
        double newY = y + speedY;
        if(speedY > 0){
            newY += 1;
        }

        int col = (int) newX;
        int row = (int) newY;
        // Check if next tile is a ROAD
        if(map.getTile(col, row)==ROAD){
            // Continue in the same direction
            x += speedX;
            y += speedY;
        } else if (map.getTile(col, row)==END){
            // Reached the end
            reachedEnd = true;
        } else {
            //// Change direction
            // Need to finish moving to the tile entirely
            if(speedX>0){
                x = Math.ceil(x);
            }
            if(speedX<0){
                x = Math.floor(x);
            }
            if(speedY>0){
                y =  Math.ceil(y);
            }
            if(speedY<0){
                y = Math.floor(y);
            }

            // Choose new direction
            if(speedX!=0){
                speedY = Math.abs(speedX);
                speedX = 0;
                if(map.getTileAbove((int) x, (int) y)==ROAD){
                    speedY = -speedY;
                }
            } else if (speedY!=0){
                speedX = Math.abs(speedY);
                speedY = 0;
                if(map.getTileLeft((int) x, (int) y)==ROAD){
                    speedX = -speedX;
                }
            }
        }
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
     * @return the zone where the projectiles hit the enemy
     */
    public Rectangle getHitbox() {
        return new Rectangle(x + 0.3, y + 0.3, 0.4, 0.4);
    }

    /**
     * @return the center of the enemy
     */
    public Point2D getCenter(){
        return new Point2D(x + 0.5, y + 0.5);
    }

    /**
     * @return the health left, as a fraction of the maximum
     */
    public double getRelativeHeath(){
        return currentHealth/maxHealth;
    }

    /**
     * Removes health.
     */
    public void loseHP(double value){
        currentHealth -= value;
    }

    /**
     * @return the health left
     */
    public double getHealth(){
        return currentHealth;
    }

    /**
     * @return the money given when the enemy is destroyed
     */
    public double getReward() {
        return reward;
    }

    /**
     * @return whether the enemy reached the end of the road (the castle)
     */
    public boolean reachedEnd() {
        return reachedEnd;
    }

    /**
     * Makes the enemy stronger (later waves), its health full.
     */
    public void multiplyHealth(double multiplier){
        maxHealth = maxHealth*multiplier;
        currentHealth = maxHealth;
    }

    /**
     * @return the angle of the enemy, for its direction
     */
    public double getRotation() {
        double rotation = 0;
        if(speedX>0){
            rotation = 0;
        }else if (speedX<0){
            rotation = 180;
        }else if (speedY<0){
            rotation = -90;
        }else if (speedY>0){
            rotation = 90;
        }
        return rotation;
    }

    /**
     * @return the horizontal speed, in tiles per frame
     */
    public double getSpeedX() {
        return speedX;
    }

    /**
     * @return the vertical speed, in tiles per frame
     */
    public double getSpeedY() {
        return speedY;
    }

    /**
     * @return whether the enemy is slowed down by the blizzard
     */
    public boolean isFrozen() {
        return isFrozen;
    }

    /**
     * Sets whether the enemy is slowed down by the blizzard.
     */
    public void setFrozen(boolean frozen) {
        isFrozen = frozen;
    }

}
