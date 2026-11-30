package net.gazeplay.games.room;

import javafx.scene.Scene;
import lombok.extern.slf4j.Slf4j;
import net.gazeplay.commons.utils.FixationPoint;
import net.gazeplay.commons.utils.stats.LifeCycle;
import net.gazeplay.commons.utils.stats.RoundsDurationReport;
import net.gazeplay.commons.utils.stats.SavedStatsInfo;
import net.gazeplay.stats.ExplorationGamesStats;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Statistics of the game "Room", with the info-game.csv file of the games without goal (see
 * {@code ExplorationGamesStats}).
 */
@Slf4j
public class RoomStats extends ExplorationGamesStats {
    /**
     * Statistics of a game being played.
     */
    public RoomStats(Scene scene) {
        super(scene);
        this.gameName = "room";
    }

    /**
     * Statistics of a replayed game, read from its replayData.json.
     */
    public RoomStats(Scene scene, int nbGoalsReached, int nbGoalsToReach, int nbUnCountedGoalsReached, ArrayList<LinkedList<FixationPoint>> fixationSequence, LifeCycle lifeCycle, RoundsDurationReport roundsDurationReport, SavedStatsInfo savedStatsInfo) {
        super(scene, nbGoalsReached, nbGoalsToReach, nbUnCountedGoalsReached, fixationSequence, lifeCycle, roundsDurationReport, savedStatsInfo);
        this.gameName = "room";
    }
}
