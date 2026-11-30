package net.gazeplay.games.whereisit;

import javafx.scene.Scene;
import net.gazeplay.commons.utils.FixationPoint;
import net.gazeplay.commons.utils.stats.LifeCycle;
import net.gazeplay.commons.utils.stats.RoundsDurationReport;
import net.gazeplay.commons.utils.stats.SavedStatsInfo;
import net.gazeplay.stats.HiddenItemsGamesStats;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Statistics of the games "FindTheOddOneOut", "WhereIsIt", "WhereIsTheAnimal", "WhereIsTheColor", "WhereIsTheFlag",
 * "WhereIsTheLetter", "WhereIsTheNumber", "WhereIsTheShape" and "WhereIsTheSound", with the info-game.csv file of the
 * games where items are found (see {@code HiddenItemsGamesStats}).
 */
public class WhereIsItStats extends HiddenItemsGamesStats {

    /**
     * Statistics of a game being played, saved in the folder of the game of this name.
     */
    public WhereIsItStats(Scene scene, String gameName) {
        super(scene);
        this.gameName = gameName;
    }

    /**
     * Statistics of a replayed game of this name, read from its replayData.json.
     */
    public WhereIsItStats(Scene scene, String gameName, int nbGoalsReached, int nbGoalsToReach, int nbUnCountedGoalsReached, ArrayList<LinkedList<FixationPoint>> fixationSequence, LifeCycle lifeCycle, RoundsDurationReport roundsDurationReport, SavedStatsInfo savedStatsInfo) {
        super(scene, nbGoalsReached, nbGoalsToReach, nbUnCountedGoalsReached, fixationSequence, lifeCycle, roundsDurationReport, savedStatsInfo);
        this.gameName = gameName;
    }

    /**
     * Sets the name of the game, which names its folder of statistics.
     */
    protected void setName(String gameName) {
        this.gameName = gameName;
    }

}
