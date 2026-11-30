package net.gazeplay.games.order;

import javafx.scene.Scene;
import net.gazeplay.commons.utils.FixationPoint;
import net.gazeplay.commons.utils.stats.LifeCycle;
import net.gazeplay.commons.utils.stats.RoundsDurationReport;
import net.gazeplay.commons.utils.stats.SavedStatsInfo;
import net.gazeplay.stats.ShootGamesStats;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Statistics of the game "Order", with the info-game.csv file of the games where targets are hit (see
 * {@code ShootGamesStats}).
 *
 * @author vincent
 */
public class OrderStats extends ShootGamesStats {
    /**
     * Statistics of a game being played.
     */
    public OrderStats(final Scene scene) {
        super(scene);
        this.gameName = "order";
    }

    /**
     * Statistics of a replayed game, read from its replayData.json.
     */
    public OrderStats(final Scene scene, int nbGoalsReached, int nbGoalsToReach, int nbUnCountedGoalsReached, ArrayList<LinkedList<FixationPoint>> fixationSequence, LifeCycle lifeCycle, RoundsDurationReport roundsDurationReport, SavedStatsInfo savedStatsInfo) {
        super(scene, nbGoalsReached, nbGoalsToReach, nbUnCountedGoalsReached, fixationSequence, lifeCycle, roundsDurationReport, savedStatsInfo);
        this.gameName = "order";
    }
}
