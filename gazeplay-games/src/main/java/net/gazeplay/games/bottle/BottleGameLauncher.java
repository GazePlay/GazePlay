package net.gazeplay.games.bottle;

import javafx.scene.Scene;
import net.gazeplay.IGameContext;
import net.gazeplay.IGameLauncher;
import net.gazeplay.commons.gamevariants.GroupedGameVariant;
import net.gazeplay.commons.gamevariants.IGameVariant;
import net.gazeplay.commons.gamevariants.LivesVariant;
import net.gazeplay.commons.gamevariants.IntStringGameVariant;
import net.gazeplay.commons.utils.FixationPoint;
import net.gazeplay.commons.utils.stats.LifeCycle;
import net.gazeplay.commons.utils.stats.RoundsDurationReport;
import net.gazeplay.commons.utils.stats.SavedStatsInfo;
import net.gazeplay.commons.utils.stats.Stats;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Creates "Bouteille" (name code Bottle) and its statistics (folder "BottleGame", as before), for a new game or for the
 * replay of a saved one (see {@code IGameLauncher}). The variants of before the review (a number of bottles and a type)
 * are read in the right color (the only mode since 17/11/2026), as many, tiny and small bottles small, normal and high
 * ones medium, big ones big, and the bottles "à l'infini" without end (maintainer's choice of 13/11/2026).
 */
public class BottleGameLauncher implements IGameLauncher<BottleGameStats, IGameVariant> {

    @Override
    public BottleGameStats createNewStats(Scene scene) {
        return new BottleGameStats(scene);
    }

    @Override
    public BottleGame createNewGame(IGameContext gameContext, IGameVariant gameVariant, BottleGameStats stats) {
        return create(gameContext, gameVariant, stats, -1);
    }

    @Override
    public BottleGameStats createSavedStats(Scene scene, int nbGoalsReached, int nbGoalsToReach, int nbUnCountedGoalsReached, ArrayList<LinkedList<FixationPoint>> fixationSequence, LifeCycle lifeCycle, RoundsDurationReport roundsDurationReport, SavedStatsInfo savedStatsInfo) {
        return new BottleGameStats(scene, nbGoalsReached, nbGoalsToReach, nbUnCountedGoalsReached, fixationSequence, lifeCycle, roundsDurationReport, savedStatsInfo);
    }

    @Override
    public BottleGame replayGame(IGameContext gameContext, IGameVariant gameVariant, BottleGameStats stats, double gameSeed) {
        return create(gameContext, gameVariant, stats, gameSeed);
    }

    /**
     * @return the game of a variant, with its hearts
     */
    static BottleGame create(final IGameContext gameContext, final IGameVariant gameVariant, final Stats stats,
                             final double gameSeed) {
        if (gameVariant instanceof GroupedGameVariant grouped) {
            final String size = grouped.getExtras().isEmpty() ? null : grouped.getExtras().get(0);
            final BottleGame game = withLives(new BottleGame(gameContext, stats, BottleMode.of(grouped.getGroup()),
                BottleCount.of(grouped.getValue()), BottleSize.of(size), BottleEnd.of(grouped.getSubGroup()), gameSeed), gameVariant);
            // As soon as looked at or after a fixation (24/11/2026), to break them all
            game.setThrowWay(BottleThrow.of(grouped.getExtras()));
            return game;
        }
        if (gameVariant instanceof IntStringGameVariant former) {
            final String type = former.getStringValue();
            final BottleSize size = switch (type) {
                case "TinyBottles", "SmallBottles" -> BottleSize.SMALL;
                case "BigBottles" -> BottleSize.LARGE;
                default -> BottleSize.MEDIUM;
            };
            final BottleEnd end = "InfinityBottles".equals(type) ? BottleEnd.ENDLESS : BottleEnd.SERIES_1;
            return withLives(
                new BottleGame(gameContext, stats, BottleMode.COLOR, BottleCount.of(former.getNumber()), size, end,
                gameSeed), gameVariant);
        }
        return withLives(new BottleGame(gameContext, stats, BottleMode.COLOR, BottleCount.EIGHT, BottleSize.MEDIUM,
            BottleEnd.SERIES_1, gameSeed), gameVariant);
    }

    /**
     * @return the game, with the hearts or not as chosen in the variant (16/11/2026)
     */
    private static BottleGame withLives(final BottleGame game, final IGameVariant gameVariant) {
        game.setWithLives(LivesVariant.withLives(gameVariant));
        return game;
    }
}
