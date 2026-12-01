package net.gazeplay.games.training;

import javafx.scene.Scene;
import net.gazeplay.commons.utils.FixationPoint;
import net.gazeplay.commons.utils.stats.LifeCycle;
import net.gazeplay.commons.utils.stats.RoundsDurationReport;
import net.gazeplay.commons.utils.stats.SavedStatsInfo;
import net.gazeplay.commons.utils.stats.Stats;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * The statistics of "Entraînement" (folder "Training"): one goal per step, no mistake (an exercise to learn, decision of
 * the maintainer of 1/12/2026).
 */
public class TrainingStats extends Stats {

    static final String NAME = "Training";

    /**
     * Statistics of a game being played.
     */
    public TrainingStats(final Scene scene) {
        super(scene, NAME);
    }

    /**
     * Statistics of a replayed game, read from its replayData.json.
     */
    public TrainingStats(final Scene scene, final int nbGoalsReached, final int nbGoalsToReach,
                         final int nbUnCountedGoalsReached, final ArrayList<LinkedList<FixationPoint>> fixationSequence,
                         final LifeCycle lifeCycle, final RoundsDurationReport roundsDurationReport,
                         final SavedStatsInfo savedStatsInfo) {
        super(scene, NAME, nbGoalsReached, nbGoalsToReach, nbUnCountedGoalsReached, fixationSequence, lifeCycle,
            roundsDurationReport, savedStatsInfo);
    }
}
