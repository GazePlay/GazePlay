package net.gazeplay.games.TowerDefense.enemies;

import javafx.scene.image.Image;
import net.gazeplay.games.TowerDefense.maps.Map;

/**
 * Enemy of normal speed and health.
 */
public class BasicEnemy extends Enemy {

    /**
     * Creates an enemy of average speed and health at a position of the map (in tiles).
     */
    public BasicEnemy(Map map, double x, double y) {
        super(map, x, y,50,5,1.0/60, new Image("data/towerDefense/images/basicEnemy.png"));
    }
}
