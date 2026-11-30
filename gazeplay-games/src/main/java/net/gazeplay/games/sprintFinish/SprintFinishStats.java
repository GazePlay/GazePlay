package net.gazeplay.games.sprintFinish;

import javafx.scene.Scene;
import net.gazeplay.commons.utils.FixationPoint;
import net.gazeplay.commons.utils.stats.LifeCycle;
import net.gazeplay.commons.utils.stats.RoundsDurationReport;
import net.gazeplay.commons.utils.stats.SavedStatsInfo;
import net.gazeplay.stats.SelectionGamesStats;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Statistics of the game "SprintFinish" (see {@code SelectionGamesStats}).
 */
public class SprintFinishStats extends SelectionGamesStats {

    /**
     * Statistics of a game being played.
     */
    public SprintFinishStats(Scene gameContextScene) {
        super(gameContextScene);
        this.gameName = "SprintFinish";
        setAccidentalShotPreventionPeriod(0);
    }

    /**
     * Statistics of a replayed game, read from its replayData.json.
     */
    public SprintFinishStats(Scene scene, int nbGoalsReached, int nbGoalsToReach, int nbUnCountedGoalsReached, ArrayList<LinkedList<FixationPoint>> fixationSequence, LifeCycle lifeCycle, RoundsDurationReport roundsDurationReport, SavedStatsInfo savedStatsInfo) {
        super(scene, nbGoalsReached, nbGoalsToReach, nbUnCountedGoalsReached, fixationSequence, lifeCycle, roundsDurationReport, savedStatsInfo);
        this.gameName = "SprintFinish";
        setAccidentalShotPreventionPeriod(0);
    }
}
