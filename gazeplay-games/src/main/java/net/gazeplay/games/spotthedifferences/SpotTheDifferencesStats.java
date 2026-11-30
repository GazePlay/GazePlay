package net.gazeplay.games.spotthedifferences;

import javafx.scene.Scene;
import net.gazeplay.commons.utils.FixationPoint;
import net.gazeplay.commons.utils.stats.LifeCycle;
import net.gazeplay.commons.utils.stats.RoundsDurationReport;
import net.gazeplay.commons.utils.stats.SavedStatsInfo;
import net.gazeplay.stats.ShootGamesStats;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Statistics of the game "SpotDifference", with the info-game.csv file of the games where targets are hit (see
 * {@code ShootGamesStats}).
 */
public class SpotTheDifferencesStats extends ShootGamesStats {

    /**
     * Statistics of a game being played.
     */
    public SpotTheDifferencesStats(Scene scene) {
        super(scene);
        this.gameName = "spotthedifferences";
    }

    /**
     * Statistics of a replayed game, read from its replayData.json.
     */
    public SpotTheDifferencesStats(Scene scene, int nbGoalsReached, int nbGoalsToReach, int nbUnCountedGoalsReached, ArrayList<LinkedList<FixationPoint>> fixationSequence, LifeCycle lifeCycle, RoundsDurationReport roundsDurationReport, SavedStatsInfo savedStatsInfo) {
        super(scene, nbGoalsReached, nbGoalsToReach, nbUnCountedGoalsReached, fixationSequence, lifeCycle, roundsDurationReport, savedStatsInfo);
        this.gameName = "spotthedifferences";
    }

}
