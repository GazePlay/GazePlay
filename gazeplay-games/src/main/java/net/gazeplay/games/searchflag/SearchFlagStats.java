package net.gazeplay.games.searchflag;

import javafx.scene.Scene;
import net.gazeplay.commons.utils.FixationPoint;
import net.gazeplay.commons.utils.stats.LifeCycle;
import net.gazeplay.commons.utils.stats.RoundsDurationReport;
import net.gazeplay.commons.utils.stats.SavedStatsInfo;
import net.gazeplay.commons.utils.stats.Stats;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * The statistics of "Chercher le drapeau" (folder "SearchFlag"): one goal per series, a mistake per wrong flag chosen.
 */
public class SearchFlagStats extends Stats {

    public static final String NAME_CODE = "SearchFlag";

    /**
     * Statistics of a game being played.
     */
    public SearchFlagStats(final Scene scene) {
        super(scene, NAME_CODE);
    }

    /**
     * Statistics of a replayed game, read from its replayData.json.
     */
    public SearchFlagStats(final Scene scene, final int nbGoalsReached, final int nbGoalsToReach,
                          final int nbUnCountedGoalsReached, final ArrayList<LinkedList<FixationPoint>> fixationSequence,
                          final LifeCycle lifeCycle, final RoundsDurationReport roundsDurationReport,
                          final SavedStatsInfo savedStatsInfo) {
        super(scene, NAME_CODE, nbGoalsReached, nbGoalsToReach, nbUnCountedGoalsReached, fixationSequence, lifeCycle,
            roundsDurationReport, savedStatsInfo);
    }
}
