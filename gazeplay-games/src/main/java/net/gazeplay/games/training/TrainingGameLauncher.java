package net.gazeplay.games.training;

import javafx.scene.Scene;
import net.gazeplay.GameLifeCycle;
import net.gazeplay.IGameContext;
import net.gazeplay.IGameLauncher;
import net.gazeplay.commons.gamevariants.IGameVariant;
import net.gazeplay.commons.utils.FixationPoint;
import net.gazeplay.commons.utils.stats.LifeCycle;
import net.gazeplay.commons.utils.stats.RoundsDurationReport;
import net.gazeplay.commons.utils.stats.SavedStatsInfo;
import net.gazeplay.commons.utils.stats.Stats;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Creates "Entraînement" (name code Training) and its statistics, for a new game or for the replay of a saved one (see
 * {@code IGameLauncher}). No variant: the three steps, always in the same order.
 */
public class TrainingGameLauncher implements IGameLauncher<Stats, IGameVariant> {

    @Override
    public Stats createNewStats(final Scene scene) {
        return new TrainingStats(scene);
    }

    @Override
    public Stats createSavedStats(final Scene scene, final int nbGoalsReached, final int nbGoalsToReach,
                                  final int nbUnCountedGoalsReached,
                                  final ArrayList<LinkedList<FixationPoint>> fixationSequence,
                                  final LifeCycle lifeCycle, final RoundsDurationReport roundsDurationReport,
                                  final SavedStatsInfo savedStatsInfo) {
        return new TrainingStats(scene, nbGoalsReached, nbGoalsToReach, nbUnCountedGoalsReached, fixationSequence,
            lifeCycle, roundsDurationReport, savedStatsInfo);
    }

    @Override
    public GameLifeCycle createNewGame(final IGameContext gameContext, final IGameVariant gameVariant,
                                       final Stats stats) {
        return new Training(gameContext, stats);
    }

    @Override
    public GameLifeCycle replayGame(final IGameContext gameContext, final IGameVariant gameVariant, final Stats stats,
                                    final double gameSeed) {
        return new Training(gameContext, stats);
    }
}
