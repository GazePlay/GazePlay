package net.gazeplay.games.literacy;

import javafx.scene.Scene;
import net.gazeplay.commons.utils.FixationPoint;
import net.gazeplay.commons.utils.stats.LifeCycle;
import net.gazeplay.commons.utils.stats.RoundsDurationReport;
import net.gazeplay.commons.utils.stats.SavedStatsInfo;
import net.gazeplay.stats.HiddenItemsGamesStats;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Statistics of "Identifier les lettres" (folder "letters" since 12/11/2026: before, "blocs", the folder of the game
 * Blocs), with the info-game.csv file of the games where items are found (see
 * {@code HiddenItemsGamesStats}).
 */
public class LettersGamesStats extends HiddenItemsGamesStats {
    /**
     * Statistics of a game being played.
     */
    public LettersGamesStats(Scene scene) {

        super(scene);
        gameName = "letters";
    }

    /**
     * Statistics of a replayed game, read from its replayData.json.
     */
    public LettersGamesStats(Scene scene, int nbGoalsReached, int nbGoalsToReach, int nbUnCountedGoalsReached, ArrayList<LinkedList<FixationPoint>> fixationSequence, LifeCycle lifeCycle, RoundsDurationReport roundsDurationReport, SavedStatsInfo savedStatsInfo) {

        super(scene, nbGoalsReached, nbGoalsToReach, nbUnCountedGoalsReached, fixationSequence, lifeCycle, roundsDurationReport, savedStatsInfo);
        gameName = "letters";
    }
}
