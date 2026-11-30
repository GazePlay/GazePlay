package net.gazeplay.games.blocs;

import javafx.scene.Scene;
import net.gazeplay.commons.utils.FixationPoint;
import net.gazeplay.commons.utils.stats.LifeCycle;
import net.gazeplay.commons.utils.stats.RoundsDurationReport;
import net.gazeplay.commons.utils.stats.SavedStatsInfo;
import net.gazeplay.stats.HiddenItemsGamesStats;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Statistics of the game "Blocks", with the info-game.csv file of the games where items are found (see
 * {@code HiddenItemsGamesStats}).
 */
public class BlocsGamesStats extends HiddenItemsGamesStats {

    /**
     * Statistics of a game being played.
     */
    public BlocsGamesStats(Scene scene) {
        super(scene);
        gameName = "blocs";
    }

    /**
     * Statistics of a replayed game, read from its replayData.json.
     */
    public BlocsGamesStats(Scene scene, int nbGoalsReached, int nbGoalsToReach, int nbUnCountedGoalsReached, ArrayList<LinkedList<FixationPoint>> fixationSequence, LifeCycle lifeCycle, RoundsDurationReport roundsDurationReport, SavedStatsInfo savedStatsInfo) {
        super(scene, nbGoalsReached, nbGoalsToReach, nbUnCountedGoalsReached, fixationSequence, lifeCycle, roundsDurationReport, savedStatsInfo);
        gameName = "blocs";
    }

}
