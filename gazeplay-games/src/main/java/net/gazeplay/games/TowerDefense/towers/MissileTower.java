package net.gazeplay.games.TowerDefense.towers;

import javafx.geometry.Point2D;
import net.gazeplay.games.TowerDefense.enemies.Enemy;
import net.gazeplay.games.TowerDefense.Missile;
import net.gazeplay.games.TowerDefense.Projectile;

import java.util.ArrayList;

/**
 * Tower shooting slow missiles that explode, damaging the enemies around the impact.
 */
public class MissileTower extends Tower {

    public static final String SOUNDS_FIRE = "data/towerDefense/sounds/shot.wav";
    private static final String SOUNDS_BUILD = "data/towerDefense/sounds/build.wav";

    /**
     * Creates a tower on a tile shooting missiles at the enemies.
     */
    public MissileTower(int col, int row, ArrayList<Projectile> projectiles, ArrayList<Enemy> enemies) {
        super(col, row, projectiles, enemies);
        fireTickLimit = 120;
        damage = 5;
        range = 5;
    }

    @Override
    public void createProjectile(double x, double y, double speedX, double speedY, double size, double damage) {
        projectiles.add(new Missile(x, y, speedX, speedY, rotation, damage));
    }

    @Override
    public String getSoundsFire() {
        return SOUNDS_FIRE;
    }

    @Override
    public String getSoundsConstruction() {
        return SOUNDS_BUILD;
    }

    @Override
    public Point2D getProjectileStart() {
        return new Point2D(col, row);
    }
}
