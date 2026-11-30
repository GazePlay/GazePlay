package net.gazeplay.games.TowerDefense.towers;

import javafx.geometry.Point2D;
import javafx.scene.shape.Circle;
import net.gazeplay.IGameContext;
import net.gazeplay.games.TowerDefense.enemies.Enemy;
import net.gazeplay.games.TowerDefense.Projectile;

import java.util.ArrayList;

/**
 * A tower of the Tower Defense game, on a tower place: it turns to the first enemy in its range and shoots at it at a
 * regular rate.
 */
public abstract class Tower {

    protected double fireTickLimit;
    protected int tick;
    protected final int col;
    protected final int row;

    public double damage;
    public double projSpeed;
    public double projSize;
    public double rotation;
    public double cost;
    public int range;

    protected final ArrayList<Projectile> projectiles;
    private final ArrayList<Enemy> enemies;

    /**
     * Creates a tower on a tile; its projectiles are added to the list of the game, aimed at its enemies.
     */
    public Tower(int col, int row, ArrayList<Projectile> projectiles, ArrayList<Enemy> enemies){
        this.col = col;
        this.row = row;
        this.projectiles = projectiles;
        this.enemies = enemies;
        tick = 0;
        rotation = 0;

        // Tower characteristics
        fireTickLimit = 40;
        damage = 5;
        cost = 25;
        projSpeed = 5.0/60; // In Tile/tick
        projSize = 0.2;
        range = 3;
    }

    /**
     * Turns to the first enemy in range and shoots at it when the tower is ready.
     */
    public void fire(IGameContext context){
        Enemy target = findEnemyInRange();
        if(target!=null){
            double towerCenterX = getCenter().getX();
            double towerCenterY = getCenter().getY();

            Point2D targetCenter = target.getCenter();

            double tx = targetCenter.getX() - towerCenterX;
            double ty = targetCenter.getY() - towerCenterY;

            // If target isn't frozen, tower needs to shoot ahead of the target
            if(!target.isFrozen()){
                double estimatedTicksToReachTarget = Math.sqrt(Math.pow(tx, 2)+Math.pow(ty, 2))/projSpeed;
                double estimatedTargetX = targetCenter.getX() + target.getSpeedX()*estimatedTicksToReachTarget;
                double estimatedTargetY = targetCenter.getY() + target.getSpeedY()*estimatedTicksToReachTarget;

                // Correct translation based on predicted position
                tx = estimatedTargetX - towerCenterX;
                ty = estimatedTargetY - towerCenterY;
            }

            // Aim at enemy
            rotation = Math.toDegrees(Math.atan2(ty, tx)) + 90;

            // Fire a projectile
            if(tick++>= fireTickLimit){
                resetTick();

                double xratio = tx / (Math.abs(tx)+Math.abs(ty));
                double yratio = ty / (Math.abs(tx)+Math.abs(ty));

               createProjectile(getProjectileStart().getX(), getProjectileStart().getY(), xratio*projSpeed, yratio*projSpeed, projSize, damage);
               context.getSoundManager().add(this.getSoundsFire());
            }
        }
    }

    /**
     * @return the first enemy in the range of the tower, null when there is none
     */
    private Enemy findEnemyInRange(){
        Circle circle = new Circle(getCenter().getX(), getCenter().getY(), range);
        for (Enemy enemy : enemies) {
            if(circle.contains(enemy.getCenter())){
                return enemy;
            }
        }
        return null;
    }

    /**
     * @return the angle of the tower towards its target, in degrees
     */
    public double getRotation() {
        return rotation;
    }

    /**
     * @return the ticks between two shots, less one (a shot every fireTickLimit + 1 ticks)
     */
    public double getFireTickLimit() {
        return fireTickLimit;
    }

    /**
     * @return where the projectiles start
     */
    public Point2D getProjectileStart(){
        return getCenter();
    }

    /**
     * Restarts the delay before the next shot.
     */
    public void resetTick(){
        tick = 0;
    }

    /**
     * Adds a projectile to the game.
     */
    public void createProjectile(double x, double y, double speedX, double speedY, double size, double damage){
        projectiles.add(new Projectile(x, y, speedX, speedY, size, damage));
    }

    /**
     * @return the column of its tile
     */
    public int getCol() {
        return col;
    }

    /**
     * @return the row of its tile
     */
    public int getRow() {
        return row;
    }

    /**
     * @return the center of the tower
     */
    public Point2D getCenter(){
        return new Point2D(col + 0.5, row + 0.5);
    }

    /**
     * @return the sound of a shot
     */
    public abstract String getSoundsFire();
    /**
     * @return the sound of the construction of the tower
     */
    public abstract String getSoundsConstruction();
}
