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
 * The statistics of "Suivre le chemin" (folder "Follow") and of "Suivre le chemin 2" (folder "Follow2"): one goal per level, the mistakes counted (a wrong key picked
 * up, then brought to the door).
 */
public class FollowStats extends Stats {

    /**
     * Statistics of a game being played.
     */
    public FollowStats(final Scene scene) {
        this(scene, FollowVersion.MAZE);
    }

    /**
     * Statistics of a game being played, of a version of the game.
     */
    public FollowStats(final Scene scene, final FollowVersion version) {
        super(scene, version.getNameCode());
    }

    /**
     * Statistics of a replayed game, read from its replayData.json.
     */
    public FollowStats(final Scene scene, final FollowVersion version, final int nbGoalsReached, final int nbGoalsToReach,
                       final int nbUnCountedGoalsReached, final ArrayList<LinkedList<FixationPoint>> fixationSequence,
                       final LifeCycle lifeCycle, final RoundsDurationReport roundsDurationReport,
                       final SavedStatsInfo savedStatsInfo) {
        super(scene, version.getNameCode(), nbGoalsReached, nbGoalsToReach, nbUnCountedGoalsReached, fixationSequence, lifeCycle,
            roundsDurationReport, savedStatsInfo);
    }
}
