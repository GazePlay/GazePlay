package net.gazeplay.games.colorblend;

import javafx.scene.Scene;
import net.gazeplay.GameLifeCycle;
import net.gazeplay.IGameContext;
import net.gazeplay.IGameLauncher;
import net.gazeplay.commons.gamevariants.GroupedGameVariant;
import net.gazeplay.commons.gamevariants.IGameVariant;
import net.gazeplay.commons.gamevariants.LivesVariant;
import net.gazeplay.commons.utils.FixationPoint;
import net.gazeplay.commons.utils.stats.LifeCycle;
import net.gazeplay.commons.utils.stats.RoundsDurationReport;
import net.gazeplay.commons.utils.stats.SavedStatsInfo;
import net.gazeplay.commons.utils.stats.Stats;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Creates "Mélanger les couleurs" (name code colorblend) and its statistics (folder "ColorBlend", as before), for a new
 * game or for the replay of a saved one (see {@code IGameLauncher}). Without a variant of the review (the game had none
 * before), the challenge (the only mode since 17/11/2026), easy, without end.
 */
public class ColorBlendLauncher implements IGameLauncher<Stats, IGameVariant> {
    @Override
    public Stats createNewStats(Scene scene) {
        return new ColorBlendStats(scene);
    }

    @Override
    public Stats createSavedStats(Scene scene, int nbGoalsReached, int nbGoalsToReach, int nbUnCountedGoalsReached, ArrayList<LinkedList<FixationPoint>> fixationSequence, LifeCycle lifeCycle, RoundsDurationReport roundsDurationReport, SavedStatsInfo savedStatsInfo) {
        return new ColorBlendStats(scene, nbGoalsReached, nbGoalsToReach, nbUnCountedGoalsReached, fixationSequence, lifeCycle, roundsDurationReport, savedStatsInfo);
    }

    @Override
    public GameLifeCycle createNewGame(IGameContext gameContext, IGameVariant gameVariant, Stats stats) {
        return create(gameContext, gameVariant, stats, -1);
    }

    @Override
    public GameLifeCycle replayGame(IGameContext gameContext, IGameVariant gameVariant, Stats stats, double gameSeed) {
        return create(gameContext, gameVariant, stats, gameSeed);
    }

    /**
     * @return the game of a variant, with its hearts
     */
    static ColorBlend create(final IGameContext gameContext, final IGameVariant gameVariant, final Stats stats,
                             final double gameSeed) {
        if (gameVariant instanceof GroupedGameVariant grouped) {
            return withLives(new ColorBlend(gameContext, stats, ColorBlendMode.of(grouped.getGroup()),
                ColorBlendLevel.of(grouped.getValue()), ColorBlendEnd.of(grouped.getSubGroup()), gameSeed), gameVariant);
        }
        return withLives(
            new ColorBlend(gameContext, stats, ColorBlendMode.CHALLENGE, ColorBlendLevel.EASY, ColorBlendEnd.ENDLESS,
            gameSeed), gameVariant);
    }

    /**
     * @return the game, with the hearts or not as chosen in the variant (16/11/2026)
     */
    private static ColorBlend withLives(final ColorBlend game, final IGameVariant gameVariant) {
        game.setWithLives(LivesVariant.withLives(gameVariant));
        return game;
    }
}
