package net.gazeplay.games.bottle;

import javafx.scene.Scene;
import net.gazeplay.commons.utils.FixationPoint;
import net.gazeplay.commons.utils.stats.LifeCycle;
import net.gazeplay.commons.utils.stats.RoundsDurationReport;
import net.gazeplay.commons.utils.stats.SavedStatsInfo;
import net.gazeplay.commons.utils.stats.Stats;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Statistics of the game "Bottle" (see {@code Stats}).
 */
public class BottleGameStats extends Stats {

    /**
     * Statistics of a game being played.
     */
    public BottleGameStats(Scene gameContextScene) {
        super(gameContextScene);
        this.gameName = "BottleGame";
    }

    /**
     * Statistics of a replayed game, read from its replayData.json.
     */
    public BottleGameStats(Scene gameContextScene, int nbGoalsReached, int nbGoalsToReach, int nbUnCountedGoalsReached, ArrayList<LinkedList<FixationPoint>> fixationSequence, LifeCycle lifeCycle, RoundsDurationReport roundsDurationReport, SavedStatsInfo savedStatsInfo) {
        super(gameContextScene, nbGoalsReached, nbGoalsToReach, nbUnCountedGoalsReached, fixationSequence, lifeCycle, roundsDurationReport, savedStatsInfo);
        this.gameName = "BottleGame";
    }

    /**
     * Adds several goals reached at once (several bottles broken).
     */
    public void incrementNumberOfGoalsReached(int increment) {
        nbGoalsReached = increment;
    }
}
