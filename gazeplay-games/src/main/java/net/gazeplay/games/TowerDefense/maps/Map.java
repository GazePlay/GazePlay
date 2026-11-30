package net.gazeplay.games.TowerDefense.maps;

import javafx.geometry.Point2D;

import java.util.ArrayList;

/**
 * A map of the Tower Defense game: a grid of tiles (grass, road, tower places...), the start of the road and the tower
 * places.
 */
public abstract class Map {

    public static final int START = 8;
    public static final int END = 9;
    public static final int GRASS = 0;
    public static final int ROAD = 1;
    public static final int TURRET = 2;

    private final ArrayList<Point2D> turretsTiles;
    protected int [][] map;
    private int nbCols;
    private int nbRows;
    private int startCol;
    private int startRow;

    /**
     * Creates the map from the tiles of {@code getMap()}: the tiles where a tower can be built, and the start of the
     * road.
     */
    public Map(){
        turretsTiles = new ArrayList<>();
        initLevel();
    }

    /**
     * Reads the grid given by the subclass, and finds the start of the road and the tower places.
     */
    private void initLevel(){
        setStructure();
        nbRows = map.length;
        nbCols = map[0].length;

        for (int row = 0; row < nbRows; row++) {
            for (int col = 0; col < nbCols; col++) {
                if(map[row][col]==START){
                    startCol = col;
                    startRow = row;
                } else if (map[row][col]==TURRET){
                    turretsTiles.add(new Point2D(col, row));
                }
            }
        }
    }

    /**
     * Define the structure of the map itself:
     * 0: GRASS
     * 1: ROAD
     * 2: TOWER SPOT
     * 8: START
     * 9: END (The Castle)
     */
    public abstract void setStructure();

    /**
     * @return the tiles where a tower can be built
     */
    public ArrayList<Point2D> getTurretsTiles() {
        return turretsTiles;
    }

    /**
     * @return the tile at a position; grass outside of the map
     */
    public int getTile(int col, int row){
        if(row<0 || row>=nbRows || col<0 || col>=nbCols){
            return GRASS;
        }
        return map[row][col];
    }

    /**
     * @return the tile above a position
     */
    public int getTileAbove(int col, int row){
        row = row - 1;
        return getTile(col, row);
    }

    /**
     * @return the tile left of a position
     */
    public int getTileLeft(int col, int row){
        col = col - 1;
        return getTile(col, row);
    }

    /**
     * @return the column where the enemies enter the road
     */
    public int getStartCol() {
        return startCol;
    }

    /**
     * @return the row where the enemies enter the road
     */
    public int getStartRow() {
        return startRow;
    }

    /**
     * @return the number of columns of tiles
     */
    public int getNbCols() {
        return nbCols;
    }

    /**
     * @return the number of rows of tiles
     */
    public int getNbRows() {
        return nbRows;
    }
}
