package net.gazeplay.games.soundsoflife;

import javafx.scene.Scene;
import lombok.extern.slf4j.Slf4j;
import net.gazeplay.commons.utils.FixationPoint;
import net.gazeplay.commons.utils.stats.LifeCycle;
import net.gazeplay.commons.utils.stats.RoundsDurationReport;
import net.gazeplay.commons.utils.stats.SavedStatsInfo;
import net.gazeplay.stats.SelectionGamesStats;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Statistics of the game "SoundsOfLife" (see {@code SelectionGamesStats}).
 */
@Slf4j
public class SoundsOfLifeStats extends SelectionGamesStats {

    /**
     * Statistics of a game being played.
     */
    public SoundsOfLifeStats(Scene gameContextScene) {
        super(gameContextScene);
        this.gameName = "SoundsOfLife";
    }

    /**
     * Statistics of a replayed game, read from its replayData.json.
     */
    public SoundsOfLifeStats(Scene gameContextScene, int nbGoalsReached, int nbGoalsToReach, int nbUnCountedGoalsReached, ArrayList<LinkedList<FixationPoint>> fixationSequence, LifeCycle lifeCycle, RoundsDurationReport roundsDurationReport, SavedStatsInfo savedStatsInfo) {
        super(gameContextScene, nbGoalsReached, nbGoalsToReach, nbUnCountedGoalsReached, fixationSequence, lifeCycle, roundsDurationReport, savedStatsInfo);
        this.gameName = "SoundsOfLife";
    }

    @Override
    public SavedStatsInfo saveStats() throws IOException {
        SavedStatsInfo statsInfo = super.saveStats();
        log.debug("Stats saved");
        return statsInfo;
    }
}
