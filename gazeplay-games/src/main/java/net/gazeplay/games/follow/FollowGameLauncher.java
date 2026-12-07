package net.gazeplay.games.follow;

import javafx.scene.Scene;
import net.gazeplay.GameLifeCycle;
import net.gazeplay.IGameContext;
import net.gazeplay.IGameLauncher;
import net.gazeplay.commons.gamevariants.GroupedGameVariant;
import net.gazeplay.commons.gamevariants.IGameVariant;
import net.gazeplay.commons.gamevariants.generators.IGameVariantGenerator;
import net.gazeplay.commons.utils.FixationPoint;
import net.gazeplay.commons.utils.stats.LifeCycle;
import net.gazeplay.commons.utils.stats.RoundsDurationReport;
import net.gazeplay.commons.utils.stats.SavedStatsInfo;
import net.gazeplay.commons.utils.stats.Stats;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Creates "Suivre le chemin" (name code Follow, the open maze), or "Suivre le chemin 2" (Follow2, the maze; see
 * {@link FollowVersion}), and its statistics, for a new game (a maze drawn at random) or for the replay of a saved one
 * (the same mazes, from the seed saved in replayData.json); see {@code IGameLauncher}.
 * <p>
 * The variants (7/12/2026, client's request): "Niveau uniquement", one level, or "Enchaîner les niveaux", the levels one
 * after the other from the one chosen ({@link #variants}).
 */
public class FollowGameLauncher implements IGameLauncher<Stats, GroupedGameVariant> {

    /**
     * The groups of the variants: one level, or the levels chained (translation keys, switches of the window of the
     * variants).
     */
    static final String ONE_LEVEL = "FollowOneLevel";
    static final String CHAINED_LEVELS = "FollowChainedLevels";

    private final FollowVersion version;

    public FollowGameLauncher(final FollowVersion version) {
        this.version = version;
    }

    /**
     * @return the variants of a version of the game: each level alone, then the levels chained from level 1 or 2 (from
     *   level 3, it would be level 3 alone)
     */
    static IGameVariantGenerator variants(final FollowVersion version) {
        return new IGameVariantGenerator() {
            @Override
            public String getVariantChooseText() {
                return "FollowChooseLevel";
            }

            @Override
            public Set<IGameVariant> getVariants() {
                final Set<IGameVariant> variants = new LinkedHashSet<>();
                for (final FollowLevel level : FollowLevel.values()) {
                    variants.add(variant(version, level, false));
                }
                for (final FollowLevel level : FollowLevel.values()) {
                    if (level.next() != null) {
                        variants.add(variant(version, level, true));
                    }
                }
                return variants;
            }
        };
    }

    /**
     * @return the variant of a level, alone or as the first of the levels chained; the name code of the game as its
     *   sub-group (one only: no switch for it, and not shown on the statistics screen)
     */
    static GroupedGameVariant variant(final FollowVersion version, final FollowLevel level, final boolean chained) {
        return new GroupedGameVariant(chained ? CHAINED_LEVELS : ONE_LEVEL, version.getNameCode(),
            level.getLabelCode(), null);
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
    public GameLifeCycle createNewGame(final IGameContext gameContext, final GroupedGameVariant gameVariant,
                                       final Stats stats) {
        // A seed that a double of replayData.json keeps exactly
        return game(gameContext, gameVariant, stats, ThreadLocalRandom.current().nextLong(1L << 48));
    }

    @Override
    public GameLifeCycle replayGame(final IGameContext gameContext, final GroupedGameVariant gameVariant,
                                    final Stats stats, final double gameSeed) {
        return game(gameContext, gameVariant, stats, (long) gameSeed);
    }

    private FollowThePath game(final IGameContext gameContext, final GroupedGameVariant gameVariant, final Stats stats,
                               final long seed) {
        return new FollowThePath(gameContext, stats, version, FollowLevel.ofLabelCode(gameVariant.getValue()),
            CHAINED_LEVELS.equals(gameVariant.getGroup()), seed);
    }
}
