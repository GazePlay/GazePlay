package net.gazeplay.games.oddoneout;

import javafx.scene.Scene;
import net.gazeplay.commons.utils.FixationPoint;
import net.gazeplay.commons.utils.stats.LifeCycle;
import net.gazeplay.commons.utils.stats.RoundsDurationReport;
import net.gazeplay.commons.utils.stats.SavedStatsInfo;
import net.gazeplay.commons.utils.stats.Stats;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * The statistics of "Trouvez l'intrus" (folder "OddOneOut"): one goal per series, a mistake per wrong image chosen.
 */
public class OddOneOutStats extends Stats {

    public static final String NAME_CODE = "OddOneOut";

    /**
     * Statistics of a game being played.
     */
    public OddOneOutStats(final Scene scene) {
        super(scene, NAME_CODE);
    }

    /**
     * Statistics of a replayed game, read from its replayData.json.
     */
    public OddOneOutStats(final Scene scene, final int nbGoalsReached, final int nbGoalsToReach,
                          final int nbUnCountedGoalsReached, final ArrayList<LinkedList<FixationPoint>> fixationSequence,
                          final LifeCycle lifeCycle, final RoundsDurationReport roundsDurationReport,
                          final SavedStatsInfo savedStatsInfo) {
        super(scene, NAME_CODE, nbGoalsReached, nbGoalsToReach, nbUnCountedGoalsReached, fixationSequence, lifeCycle,
            roundsDurationReport, savedStatsInfo);
    }
}
