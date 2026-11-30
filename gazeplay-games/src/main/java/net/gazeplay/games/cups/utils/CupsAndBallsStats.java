package net.gazeplay.games.cups.utils;

import javafx.scene.Scene;
import lombok.extern.slf4j.Slf4j;
import net.gazeplay.commons.utils.FixationPoint;
import net.gazeplay.commons.utils.stats.LifeCycle;
import net.gazeplay.commons.utils.stats.RoundsDurationReport;
import net.gazeplay.commons.utils.stats.SavedStatsInfo;
import net.gazeplay.stats.HiddenItemsGamesStats;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Statistics of the game "CupsBalls", with the info-game.csv file of the games where items are found (see
 * {@code HiddenItemsGamesStats}).
 */
@Slf4j
public class CupsAndBallsStats extends HiddenItemsGamesStats {

    /**
     * Statistics of a game being played.
     */
    public CupsAndBallsStats(Scene scene) {
        super(scene);
        this.gameName = "cups";
    }

    /**
     * Statistics of a replayed game, read from its replayData.json.
     */
    public CupsAndBallsStats(Scene scene, int nbGoalsReached, int nbGoalsToReach, int nbUnCountedGoalsReached, ArrayList<LinkedList<FixationPoint>> fixationSequence, LifeCycle lifeCycle, RoundsDurationReport roundsDurationReport, SavedStatsInfo savedStatsInfo) {
        super(scene, nbGoalsReached, nbGoalsToReach, nbUnCountedGoalsReached, fixationSequence, lifeCycle, roundsDurationReport, savedStatsInfo);
        this.gameName = "cups";
    }

}
