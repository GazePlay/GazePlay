package net.gazeplay.games.follow;

import javafx.scene.Scene;
import net.gazeplay.commons.utils.FixationPoint;
import net.gazeplay.commons.utils.stats.LifeCycle;
import net.gazeplay.commons.utils.stats.RoundsDurationReport;
import net.gazeplay.commons.utils.stats.SavedStatsInfo;
import net.gazeplay.commons.utils.stats.Stats;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * The statistics of "Suivre le chemin" (folder "Follow"): one goal per level, the mistakes counted (a wrong key picked
 * up, then brought to the door).
 */
public class FollowStats extends Stats {

    static final String NAME = "Follow";

    /**
     * Statistics of a game being played.
     */
    public FollowStats(final Scene scene) {
        super(scene, NAME);
    }

    /**
     * Statistics of a replayed game, read from its replayData.json.
     */
    public FollowStats(final Scene scene, final int nbGoalsReached, final int nbGoalsToReach,
                       final int nbUnCountedGoalsReached, final ArrayList<LinkedList<FixationPoint>> fixationSequence,
                       final LifeCycle lifeCycle, final RoundsDurationReport roundsDurationReport,
                       final SavedStatsInfo savedStatsInfo) {
        super(scene, NAME, nbGoalsReached, nbGoalsToReach, nbUnCountedGoalsReached, fixationSequence, lifeCycle,
            roundsDurationReport, savedStatsInfo);
    }
}
