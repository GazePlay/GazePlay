package net.gazeplay.games.searchflag;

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
 * Creates "Chercher le drapeau" (name code SearchFlag) and its statistics, for a new game (countries and flags drawn at
 * random) or for the replay of a saved one (the same series, from the seed saved in replayData.json).
 * <p>
 * The variants (decisions of the maintainer of 7/12/2026), as "Suivre le chemin": "Niveau uniquement" or "Enchaîner les
 * niveaux" (from level 1 or 2), and the level ("Niveau 1" to "Niveau 3"). Whether the progress of the series is
 * shown is a setting of the games, not a variant (maintainer's decision of 7/12/2026).
 */
public class SearchFlagGameLauncher implements IGameLauncher<Stats, GroupedGameVariant> {

    static final String ONE_LEVEL = "SearchFlagOneLevel";
    static final String CHAINED_LEVELS = "SearchFlagChainedLevels";

    /**
     * @return the variants: each level alone, then the levels chained from level 1 or 2
     */
    static IGameVariantGenerator variants() {
        return new IGameVariantGenerator() {
            @Override
            public String getVariantChooseText() {
                return "SearchFlagChooseLevel";
            }

            @Override
            public Set<IGameVariant> getVariants() {
                final Set<IGameVariant> variants = new LinkedHashSet<>();
                for (final SearchFlagLevel level : SearchFlagLevel.values()) {
                    variants.add(variant(level, false));
                }
                for (final SearchFlagLevel level : SearchFlagLevel.values()) {
                    if (level.next() != null) {
                        variants.add(variant(level, true));
                    }
                }
                return variants;
            }
        };
    }

    /**
     * @return the variant of a level, alone or as the first of the levels chained; the name code of the game as its
     *   sub-group (one only: no switch for it)
     */
    static GroupedGameVariant variant(final SearchFlagLevel level, final boolean chained) {
        return new GroupedGameVariant(chained ? CHAINED_LEVELS : ONE_LEVEL, SearchFlagStats.NAME_CODE,
            level.getLabelCode(), null);
    }

    @Override
    public Stats createNewStats(final Scene scene) {
        return new SearchFlagStats(scene);
    }

    @Override
    public Stats createSavedStats(final Scene scene, final int nbGoalsReached, final int nbGoalsToReach,
                                  final int nbUnCountedGoalsReached,
                                  final ArrayList<LinkedList<FixationPoint>> fixationSequence,
                                  final LifeCycle lifeCycle, final RoundsDurationReport roundsDurationReport,
                                  final SavedStatsInfo savedStatsInfo) {
        return new SearchFlagStats(scene, nbGoalsReached, nbGoalsToReach, nbUnCountedGoalsReached, fixationSequence,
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

    private SearchFlag game(final IGameContext gameContext, final GroupedGameVariant gameVariant, final Stats stats,
                            final long seed) {
        return new SearchFlag(gameContext, stats, SearchFlagLevel.ofLabelCode(gameVariant.getValue()),
            CHAINED_LEVELS.equals(gameVariant.getGroup()), seed);
    }
}
