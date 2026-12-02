package net.gazeplay.games.follow;

import javafx.scene.Scene;
import net.gazeplay.GameLifeCycle;
import net.gazeplay.IGameContext;
import net.gazeplay.IGameLauncher;
import net.gazeplay.commons.gamevariants.EnumGameVariant;
import net.gazeplay.commons.utils.FixationPoint;
import net.gazeplay.commons.utils.stats.LifeCycle;
import net.gazeplay.commons.utils.stats.RoundsDurationReport;
import net.gazeplay.commons.utils.stats.SavedStatsInfo;
import net.gazeplay.commons.utils.stats.Stats;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Creates "Suivre le chemin" (name code Follow), or "Suivre le chemin 2" (Follow2, {@link FollowVersion}), and its
 * statistics, for a new game (a maze drawn at random) or for the
 * replay of a saved one (the same maze, from the seed saved in replayData.json); see {@code IGameLauncher}.
 */
public class FollowGameLauncher implements IGameLauncher<Stats, EnumGameVariant<FollowLevel>> {

    private final FollowVersion version;

    public FollowGameLauncher() {
        this(FollowVersion.MAZE);
    }

    public FollowGameLauncher(final FollowVersion version) {
        this.version = version;
    }

    @Override
    public Stats createNewStats(final Scene scene) {
        return new FollowStats(scene, version);
    }

    @Override
    public Stats createSavedStats(final Scene scene, final int nbGoalsReached, final int nbGoalsToReach,
                                  final int nbUnCountedGoalsReached,
                                  final ArrayList<LinkedList<FixationPoint>> fixationSequence,
                                  final LifeCycle lifeCycle, final RoundsDurationReport roundsDurationReport,
                                  final SavedStatsInfo savedStatsInfo) {
        return new FollowStats(scene, version, nbGoalsReached, nbGoalsToReach, nbUnCountedGoalsReached, fixationSequence,
            lifeCycle, roundsDurationReport, savedStatsInfo);
    }

    @Override
    public GameLifeCycle createNewGame(final IGameContext gameContext, final EnumGameVariant<FollowLevel> gameVariant,
                                       final Stats stats) {
        // A seed that a double of replayData.json keeps exactly
        return new FollowThePath(gameContext, stats, version, gameVariant.getEnumValue(),
            ThreadLocalRandom.current().nextLong(1L << 48));
    }

    @Override
    public GameLifeCycle replayGame(final IGameContext gameContext, final EnumGameVariant<FollowLevel> gameVariant,
                                    final Stats stats, final double gameSeed) {
        return new FollowThePath(gameContext, stats, version, gameVariant.getEnumValue(), (long) gameSeed);
    }
}
