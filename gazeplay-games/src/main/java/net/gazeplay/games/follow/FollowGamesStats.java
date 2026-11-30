package net.gazeplay.games.follow;

import javafx.scene.Scene;
import net.gazeplay.commons.utils.FixationPoint;
import net.gazeplay.commons.utils.stats.LifeCycle;
import net.gazeplay.commons.utils.stats.RoundsDurationReport;
import net.gazeplay.commons.utils.stats.SavedStatsInfo;
import net.gazeplay.stats.HiddenItemsGamesStats;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Statistics of the game "Follow", with the info-game.csv file of the games where items are found (see
 * {@code HiddenItemsGamesStats}).
 */
public class FollowGamesStats extends HiddenItemsGamesStats {

    /**
     * Statistics of a game being played.
     */
    public FollowGamesStats(Scene scene) {
        super(scene);
        gameName = "Follow";
    }

    /**
     * Statistics of a replayed game, read from its replayData.json.
     */
    public FollowGamesStats(Scene scene, int nbGoalsReached, int nbGoalsToReach, int nbUnCountedGoalsReached, ArrayList<LinkedList<FixationPoint>> fixationSequence, LifeCycle lifeCycle, RoundsDurationReport roundsDurationReport, SavedStatsInfo savedStatsInfo) {
        super(scene, nbGoalsReached, nbGoalsToReach, nbUnCountedGoalsReached, fixationSequence, lifeCycle, roundsDurationReport, savedStatsInfo);
        gameName = "Follow";
    }

}
