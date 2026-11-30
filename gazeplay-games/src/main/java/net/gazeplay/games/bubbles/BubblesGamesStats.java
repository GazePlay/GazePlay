package net.gazeplay.games.bubbles;

import javafx.scene.Scene;
import net.gazeplay.commons.utils.FixationPoint;
import net.gazeplay.commons.utils.stats.LifeCycle;
import net.gazeplay.commons.utils.stats.RoundsDurationReport;
import net.gazeplay.commons.utils.stats.SavedStatsInfo;
import net.gazeplay.stats.ShootGamesStats;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Statistics of the game "Bubbles", with the info-game.csv file of the games where
 * targets are hit (see {@code ShootGamesStats}).
 */
public class BubblesGamesStats extends ShootGamesStats {

    /**
     * Statistics of a game being played.
     */
    public BubblesGamesStats(Scene scene) {
        super(scene);
        this.gameName = "bubbles";
        setAccidentalShotPreventionPeriod(0);
    }

    /**
     * Statistics of a replayed game, read from its replayData.json.
     */
    public BubblesGamesStats(Scene scene, int nbGoalsReached, int nbGoalsToReach, int nbUnCountedGoalsReached, ArrayList<LinkedList<FixationPoint>> fixationSequence, LifeCycle lifeCycle, RoundsDurationReport roundsDurationReport, SavedStatsInfo savedStatsInfo) {
        super(scene, nbGoalsReached, nbGoalsToReach, nbUnCountedGoalsReached, fixationSequence, lifeCycle, roundsDurationReport, savedStatsInfo);
        this.gameName = "bubbles";
        setAccidentalShotPreventionPeriod(0);
    }

}
