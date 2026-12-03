package net.gazeplay.games.memory;

import javafx.animation.Animation;
import javafx.animation.PauseTransition;
import javafx.geometry.Dimension2D;
import javafx.scene.Group;
import javafx.scene.image.Image;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.gazeplay.GameLifeCycle;
import net.gazeplay.IGameContext;
import net.gazeplay.commons.gamevariants.GroupedGameVariant;
import net.gazeplay.commons.gamevariants.UserImagesCache;
import net.gazeplay.commons.gamevariants.UserImagesVariant;
import net.gazeplay.commons.random.ReplayablePseudoRandom;
import net.gazeplay.commons.utils.games.ImageLibrary;
import net.gazeplay.commons.utils.games.ImageUtils;
import net.gazeplay.commons.utils.stats.Stats;
import net.gazeplay.components.GameStyle;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Game "Memory" (reviewed on 30/10/2026, docs/suivi/REVUE_DES_JEUX.md; one card in the menu instead of six): pairs of cards
 * showing pictures, letters, digits or the pictures of the user, face down or face up. A fixation chooses a card; two
 * cards of a pair are framed in green and removed; two cards of different pairs are framed in the color "danger", then
 * turn back. When all the pairs are found: "Bravo", then a new round, or, after the last grid of the variant (3, 5 or
 * 10, or never, 3/12/2026), the statistics. (The dynamic difficulty, the size of the grid changing every 3 rounds with
 * the tries, was removed on 3/12/2026, maintainer's decision: it could disturb the child.)
 * <p>
 * Statistics: a goal to reach for each pair of a round, reached when the pair is found.
 */
@Slf4j
public class Memory implements GameLifeCycle {

    /**
     * How long two cards of different pairs stay shown before they turn back (maintainer's choice of 30/10/2026: it
     * used to be 1 s).
     */
    static final Duration WRONG_PAIR_SHOWN = Duration.millis(1500);

    /**
     * How long a pair found stays framed in green before it is removed.
     */
    static final Duration RIGHT_PAIR_SHOWN = Duration.millis(700);

    private static final double CARD_RATIO = 0.75;

    private static final String LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DIGITS = "0123456789";

    private final IGameContext gameContext;
    private final Stats stats;
    /**
     * The images of the user, each decoded once (27/11/2026, as in Bubbles, point 50: a round decoded all its big
     * photos at once, the game stopped between two rounds).
     */
    private final UserImagesCache userImagesCache = new UserImagesCache(600);
    private final ReplayablePseudoRandom random;

    @Getter
    private final MemoryContent content;

    /**
     * Face up cards (the former "Open Memory").
     */
    @Getter
    private final boolean faceUp;

    @Getter
    private int nbLines;

    @Getter
    private int nbColumns;

    @Getter
    private final List<MemoryCard> cards = new ArrayList<>();

    private final List<Animation> pauses = new ArrayList<>();

    private Group layer;
    private Group pairsPill;
    private Dimension2D dimension;
    private MemoryCard firstCard;

    @Getter
    private boolean comparing;

    @Getter
    private int pairs;

    @Getter
    private int pairsFound;

    /**
     * When the game ends (3/12/2026), and the grids done so far.
     */
    private final MemoryEnd end;
    @Getter
    private int gridsDone;

    /**
     * Creates the game with a new random seed.
     */
    public Memory(final IGameContext gameContext, final Stats stats, final GroupedGameVariant variant) {
        this(gameContext, stats, variant, new ReplayablePseudoRandom());
        this.stats.setGameSeed(random.getSeed());
    }

    /**
     * Creates the game with the random seed of a recorded one (replay).
     */
    public Memory(final IGameContext gameContext, final Stats stats, final GroupedGameVariant variant,
                  final double gameSeed) {
        this(gameContext, stats, variant, new ReplayablePseudoRandom(gameSeed));
    }

    /**
     * Creates the game with its random generator (a new one, or that of a replay).
     */
    private Memory(final IGameContext gameContext, final Stats stats, final GroupedGameVariant variant,
                   final ReplayablePseudoRandom random) {
        this.gameContext = gameContext;
        this.stats = stats;
        this.random = random;
        this.content = MemoryContent.ofKey(variant.getGroup());
        this.faceUp = MemoryGameVariantGenerator.VISIBLE.equals(variant.getSubGroup());
        this.end = MemoryEnd.of(variant);
        // A variant of the dynamic difficulty of before 3/12/2026: the smallest grid
        this.nbLines = variant.isSize() ? variant.getLines() : 2;
        this.nbColumns = variant.isSize() ? variant.getColumns() : 2;
        if ((nbLines * nbColumns) % 2 != 0) {
            throw new IllegalArgumentException("Cards count must be an even number in this game");
        }
    }

    @Override
    public void launch() {
        cards.clear();
        pauses.clear();
        firstCard = null;
        comparing = false;
        pairsFound = 0;
        dimension = gameContext.getGamePanelDimensionProvider().getDimension2D();

        final Rectangle background = new Rectangle(dimension.getWidth(), dimension.getHeight());
        background.setStyle("-fx-fill: -gp-bg;");
        background.setMouseTransparent(true);
        layer = new Group(background);
        gameContext.getChildren().add(layer);

        pairs = nbLines * nbColumns / 2;
        final List<Image> images = content == MemoryContent.LETTERS || content == MemoryContent.NUMBERS
            ? null : pickImages(pairs);
        if (images != null && images.isEmpty()) {
            // The pictures of the user, none given (game started without the menu, which asks for them)
            final Group message = GameStyle.card(gameContext.getTranslator().translate("NoUserImages"),
                dimension.getHeight() * 0.04, dimension.getWidth() * 0.6);
            message.setLayoutX((dimension.getWidth() - message.getBoundsInLocal().getWidth()) / 2);
            message.setLayoutY((dimension.getHeight() - message.getBoundsInLocal().getHeight()) / 2);
            layer.getChildren().add(message);
            return;
        }
        final List<String> texts = images == null
            ? pickTexts(content == MemoryContent.LETTERS ? LETTERS : DIGITS, pairs) : null;
        createCards(images, texts);
        updatePairsPill();

        stats.incrementNumberOfGoalsToReach(pairs);
        stats.notifyNewRoundReady();
        gameContext.getGazeDeviceManager().addStats(stats);
        gameContext.onGameStarted();
    }

    @Override
    public void dispose() {
        userImagesCache.dispose();
        pauses.forEach(Animation::stop);
        pauses.clear();
        cards.forEach(MemoryCard::release);
        if (layer != null) {
            gameContext.getChildren().remove(layer);
            layer = null;
        }
    }

    // ----------------------------------------------------------------------------------------------------------------
    // Cards

    /**
     * @return the pictures of the pairs, drawn at random: the default pictures, or the pictures of the user (completed
     *   with default pictures when there are not enough; empty when there are none)
     */
    private List<Image> pickImages(final int count) {
        final List<Image> result = new ArrayList<>();
        if (content == MemoryContent.USER_IMAGES) {
            final List<File> files = new ArrayList<>(UserImagesVariant.images(MemoryContent.USER_IMAGES_FOLDER));
            if (files.isEmpty()) {
                return result;
            }
            while (!files.isEmpty() && result.size() < count) {
                final File file = files.remove(random.nextInt(files.size()));
                result.add(userImagesCache.get(file));
            }
            // The other images decoded in the background for the next rounds
            userImagesCache.preload(files);
        }
        if (result.size() < count) {
            final ImageLibrary library = ImageUtils.createDefaultImageLibrary(null, random);
            result.addAll(library.pickMultipleRandomDistinctImages(count - result.size()));
        }
        return result;
    }

    /**
     * @return letters or digits of the pairs, distinct, drawn at random
     */
    private List<String> pickTexts(final String alphabet, final int count) {
        final List<String> left = new ArrayList<>();
        for (final char character : alphabet.toCharArray()) {
            left.add(String.valueOf(character));
        }
        final List<String> result = new ArrayList<>();
        while (result.size() < count && !left.isEmpty()) {
            result.add(left.remove(random.nextInt(left.size())));
        }
        return result;
    }

    /**
     * The cards of the grid, two per picture (or text), at random places, with room for the label of the pairs at the
     * top and for the button of the settings at the bottom.
     */
    private void createCards(final List<Image> images, final List<String> texts) {
        final List<Integer> ids = new ArrayList<>();
        for (int i = 0; i < pairs; i++) {
            ids.add(i);
            ids.add(i);
        }
        // Shuffled with the generator of the game, for the replay
        for (int i = ids.size() - 1; i > 0; i--) {
            final int j = random.nextInt(i + 1);
            final int swap = ids.get(i);
            ids.set(i, ids.get(j));
            ids.set(j, swap);
        }

        final double top = dimension.getHeight() * 0.1;
        final double bottom = dimension.getHeight() * 0.1;
        final double cellWidth = dimension.getWidth() * 0.96 / nbColumns;
        final double cellHeight = (dimension.getHeight() - top - bottom) / nbLines;
        final double cardHeight = Math.min(cellHeight * 0.9, cellWidth * 0.9 / CARD_RATIO);
        // At least 3/4 of the height wide, up to square when there is room (larger pictures)
        final double cardWidth = Math.max(cardHeight * CARD_RATIO, Math.min(cardHeight, cellWidth * 0.88));
        final double left = dimension.getWidth() * 0.02;
        int index = 0;
        for (int line = 0; line < nbLines; line++) {
            for (int column = 0; column < nbColumns; column++) {
                final int id = ids.get(index++);
                final double x = left + column * cellWidth + (cellWidth - cardWidth) / 2;
                final double y = top + line * cellHeight + (cellHeight - cardHeight) / 2;
                final MemoryCard card = new MemoryCard(x, y, cardWidth, cardHeight, id,
                    images == null ? null : images.get(id), texts == null ? null : texts.get(id), faceUp, this,
                    gameContext);
                cards.add(card);
            }
        }
        layer.getChildren().addAll(cards);
    }

    /**
     * Shows at the top the pairs found, out of all of them.
     */
    private void updatePairsPill() {
        if (pairsPill != null && layer != null) {
            layer.getChildren().remove(pairsPill);
        }
        pairsPill = GameStyle.pill(gameContext.getTranslator().translate("MemoryPairs") + " " + pairsFound + " / "
            + pairs, dimension.getHeight() * 0.032);
        pairsPill.setLayoutX((dimension.getWidth() - pairsPill.getBoundsInLocal().getWidth()) / 2);
        pairsPill.setLayoutY(dimension.getHeight() * 0.02);
        pairsPill.setMouseTransparent(true);
        layer.getChildren().add(pairsPill);
    }

    // ----------------------------------------------------------------------------------------------------------------
    // Turns

    /**
     * @return whether a card can be chosen now: not while two cards are compared, nor a card chosen or found
     */
    boolean canChoose(final MemoryCard card) {
        return !comparing && !card.isSelected() && !card.isFound();
    }

    /**
     * A card chosen by a fixation: the first one of a try waits for the second one; then both are compared.
     */
    void cardFixated(final MemoryCard card) {
        if (!canChoose(card)) {
            return;
        }
        card.select();
        if (firstCard == null) {
            firstCard = card;
            return;
        }
        final MemoryCard other = firstCard;
        firstCard = null;
        comparing = true;
        if (other.getPairId() == card.getPairId()) {
            pairsFound++;
            stats.incrementNumberOfGoalsReached();
            updatePairsPill();
            other.showRight();
            card.showRight();
            later(RIGHT_PAIR_SHOWN, () -> {
                other.remove();
                card.remove();
                comparing = false;
                if (pairsFound == pairs) {
                    roundWon();
                }
            });
        } else {
            other.showWrong();
            card.showWrong();
            later(WRONG_PAIR_SHOWN, () -> {
                other.reset(!faceUp);
                card.reset(!faceUp);
                comparing = false;
                // The cards can be chosen again, one of them under the pointer, which the turning card leaves and
                // enters again: nothing is chosen during the delay of the settings (tester's feedback of 20/11/2026,
                // point 22)
                gameContext.onGameStarted();
            });
        }
    }

    /**
     * All the pairs are found: "Bravo", then a new round, or the statistics after the last grid of the game.
     */
    void roundWon() {
        gridsDone++;
        final boolean last = end.getGrids() > 0 && gridsDone >= end.getGrids();
        gameContext.playWinTransition(500, event -> {
            if (last) {
                gameContext.showRoundStats(stats, this);
                return;
            }
            dispose();
            gameContext.clear();
            launch();
        });
    }

    /**
     * Runs an action after a delay, kept to be stopped with the game.
     */
    private void later(final Duration delay, final Runnable action) {
        final PauseTransition pause = new PauseTransition(delay);
        pause.setOnFinished(e -> {
            pauses.remove(pause);
            action.run();
        });
        pauses.add(pause);
        // Paused with the menu Esc (D8): the cards shown stay shown as long as the menu is open
        gameContext.getPause().play(pause);
    }
}
