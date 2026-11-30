package net.gazeplay.games.cassebrique;

import javafx.scene.Scene;
import net.gazeplay.commons.utils.FixationPoint;
import net.gazeplay.commons.utils.stats.LifeCycle;
import net.gazeplay.commons.utils.stats.RoundsDurationReport;
import net.gazeplay.commons.utils.stats.SavedStatsInfo;
import net.gazeplay.commons.utils.stats.Stats;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Statistics of the game "CasseBrique" (see {@code Stats}).
 */
public class CasseBriqueStats extends Stats {

    /**
     * Statistics of a game being played.
     */
    public CasseBriqueStats(Scene scene) {
        super(scene);
        this.gameName = "CasseBrique";
    }

    /**
     * Statistics of a replayed game, read from its replayData.json.
     */
    public CasseBriqueStats(Scene scene, int nbGoalsReached, int nbGoalsToReach, int nbUnCountedGoalsReached, ArrayList<LinkedList<FixationPoint>> fixationSequence, LifeCycle lifeCycle, RoundsDurationReport roundsDurationReport, SavedStatsInfo savedStatsInfo) {
        super(scene, nbGoalsReached, nbGoalsToReach, nbUnCountedGoalsReached, fixationSequence, lifeCycle, roundsDurationReport, savedStatsInfo);
        this.gameName = "CasseBrique";
    }

}
