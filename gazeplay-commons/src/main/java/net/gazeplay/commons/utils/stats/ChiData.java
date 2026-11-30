package net.gazeplay.commons.utils.stats;

import javafx.beans.property.*;

/**
 * A line of the chi-squared table of the statistics screen (game "Where is it?" with levels): the chi-squared value
 * observed for a level, and the decision ("good" choices or "random") for each risk level, from 0.5 % to 50 %.
 * <p>
 * The table reads the values by reflection ({@code PropertyValueFactory}: the xxxProperty() methods, else the getters),
 * so these methods look unused but must stay.
 */
public class ChiData {

    private final SimpleIntegerProperty id;

    private final SimpleIntegerProperty level;

    private final SimpleDoubleProperty chiObs;

    private final SimpleStringProperty alpha05, alpha1, alpha5, alpha10, alpha25, alpha50;

    /**
     * @param id     number of the block of the line
     * @param level  level of the game
     * @param chiObs chi-squared value observed for this level
     * @param alpha05 decision ("good" choices or "random") at the risk of 0.5 %, then 1, 5, 10, 25 and 50 % for the
     *                next ones
     */
    public ChiData(int id, int level, double chiObs, String alpha05, String alpha1, String alpha5, String alpha10, String alpha25, String alpha50) {
        this.id = new SimpleIntegerProperty(id);
        this.level = new SimpleIntegerProperty(level);
        this.chiObs = new SimpleDoubleProperty(chiObs);
        this.alpha05 = new SimpleStringProperty(alpha05);
        this.alpha1 = new SimpleStringProperty(alpha1);
        this.alpha5 = new SimpleStringProperty(alpha5);
        this.alpha10 = new SimpleStringProperty(alpha10);
        this.alpha25 = new SimpleStringProperty(alpha25);
        this.alpha50 = new SimpleStringProperty(alpha50);
    }

    /**
     * @return the number of the block of the line
     */
    public final int getId() {
        return this.id.get();
    }

    /**
     * Sets the number of the block of the line.
     */
    public final void setId(int id) {
        this.id.set(id);
    }

    /**
     * @return the property of the number of the block of the line, read by the table
     */
    public final IntegerProperty idProperty() {
        return id;
    }

    /**
     * @return the level of the game of the line
     */
    public final int getLevel() {
        return this.level.get();
    }

    /**
     * Sets the level of the game of the line.
     */
    public final void setLevel(int lvl) {
        this.level.set(lvl);
    }

    /**
     * @return the property of the level of the game of the line, read by the table
     */
    public final IntegerProperty levelProperty() {
        return level;
    }

    /**
     * @return the chi-squared value observed for this level
     */
    public final double getChiObs() {
        return this.chiObs.get();
    }

    /**
     * Sets the chi-squared value observed for this level.
     */
    public final void setChiObs(double chi) {
        this.chiObs.set(chi);
    }

    /**
     * @return the property of the chi-squared value observed for this level, read by the table
     */
    public final DoubleProperty chiObsProperty(){
        return chiObs;
    }

    /**
     * @return the decision at the risk of 0.5 %
     */
    public final String getAlpha05() {
        return this.alpha05.get();
    }

    /**
     * Sets the decision at the risk of 0.5 %.
     */
    public final void setAlpha05(String alpha) {
        this.alpha05.set(alpha);
    }

    /**
     * @return the property of the decision at the risk of 0.5 %, read by the table
     */
    public SimpleStringProperty alpha05Property() {
        return alpha05;
    }

    /**
     * @return the decision at the risk of 1 %
     */
    public final String getAlpha1() {
        return this.alpha1.get();
    }

    /**
     * Sets the decision at the risk of 1 %.
     */
    public final void setAlpha1(String alpha) {
        this.alpha1.set(alpha);
    }

    /**
     * @return the property of the decision at the risk of 1 %, read by the table
     */
    public SimpleStringProperty alpha1Property() {
        return alpha1;
    }

    /**
     * @return the decision at the risk of 5 %
     */
    public final String getAlpha5() {
        return this.alpha5.get();
    }

    /**
     * Sets the decision at the risk of 5 %.
     */
    public final void setAlpha5(String alpha) {
        this.alpha5.set(alpha);
    }

    /**
     * @return the property of the decision at the risk of 5 %, read by the table
     */
    public SimpleStringProperty alpha5Property() {
        return alpha5;
    }

    /**
     * @return the decision at the risk of 10 %
     */
    public final String getAlpha10() {
        return this.alpha10.get();
    }

    /**
     * Sets the decision at the risk of 10 %.
     */
    public final void setAlpha10(String alpha) {
        this.alpha10.set(alpha);
    }

    /**
     * @return the property of the decision at the risk of 10 %, read by the table
     */
    public SimpleStringProperty alpha10Property() {
        return alpha10;
    }

    /**
     * @return the decision at the risk of 25 %
     */
    public final String getAlpha25() {
        return this.alpha25.get();
    }

    /**
     * Sets the decision at the risk of 25 %.
     */
    public final void setAlpha25(String alpha) {
        this.alpha25.set(alpha);
    }

    /**
     * @return the property of the decision at the risk of 25 %, read by the table
     */
    public SimpleStringProperty alpha25Property() {
        return alpha25;
    }

    /**
     * @return the decision at the risk of 50 %
     */
    public final String getAlpha50() {
        return this.alpha50.get();
    }

    /**
     * Sets the decision at the risk of 50 %.
     */
    public final void setAlpha50(String alpha) {
        this.alpha50.set(alpha);
    }

    /**
     * @return the property of the decision at the risk of 50 %, read by the table
     */
    public SimpleStringProperty alpha50Property() {
        return alpha50;
    }
}
