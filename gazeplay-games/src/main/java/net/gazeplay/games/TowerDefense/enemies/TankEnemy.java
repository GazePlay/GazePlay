package net.gazeplay.games.TowerDefense.enemies;

import javafx.scene.image.Image;
import net.gazeplay.games.TowerDefense.maps.Map;

/**
 * Enemy with twice the health.
 */
public class TankEnemy extends Enemy {
    /**
     * Creates a slow enemy with a lot of health at a position of the map (in tiles).
     */
    public TankEnemy(Map map, double x, double y) {
        super(map, x, y,100,8,1.0/60, new Image("data/towerDefense/images/tankEnemy.png"));

    }
}
