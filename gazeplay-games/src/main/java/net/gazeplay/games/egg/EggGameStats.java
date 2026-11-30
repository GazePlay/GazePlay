package net.gazeplay.games.egg;

import javafx.scene.Scene;
import net.gazeplay.commons.utils.FixationPoint;
import net.gazeplay.commons.utils.stats.LifeCycle;
import net.gazeplay.commons.utils.stats.RoundsDurationReport;
import net.gazeplay.commons.utils.stats.SavedStatsInfo;
import net.gazeplay.stats.ShootGamesStats;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Statistics of the game "EggGame", with the info-game.csv file of the games where targets
 * are hit (see {@code ShootGamesStats}).
 */
public class EggGameStats extends ShootGamesStats {

    /**
     * Statistics of a game being played, saved in the folder of the game of this name.
     */
    public EggGameStats(Scene scene, String gameType) {

        super(scene);
        this.gameName = gameType;
    }

    /**
     * Statistics of a replayed game of this name, read from its replayData.json.
     */
    public EggGameStats(Scene scene, String gameType, int nbGoalsReached, int nbGoalsToReach, int nbUnCountedGoalsReached, ArrayList<LinkedList<FixationPoint>> fixationSequence, LifeCycle lifeCycle, RoundsDurationReport roundsDurationReport, SavedStatsInfo savedStatsInfo) {

        super(scene, nbGoalsReached, nbGoalsToReach, nbUnCountedGoalsReached, fixationSequence, lifeCycle, roundsDurationReport, savedStatsInfo);
        this.gameName = gameType;
    }

}
