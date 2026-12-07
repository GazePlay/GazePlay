package net.gazeplay.games.oddoneout;

import javafx.animation.AnimationTimer;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.geometry.Dimension2D;
import javafx.scene.Group;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Path;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.transform.Scale;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.gazeplay.GameLifeCycle;
import net.gazeplay.IGameContext;
import net.gazeplay.MenuSetting;
import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.gaze.EyeTracker;
import net.gazeplay.commons.gaze.devicemanager.GazeEvent;
import net.gazeplay.commons.ui.Translator;
import net.gazeplay.commons.utils.games.GazePlayDirectories;
import net.gazeplay.commons.utils.games.MenuUtils;
import net.gazeplay.commons.utils.stats.Stats;
import net.gazeplay.components.CssUtil;
import net.gazeplay.components.RingThickness;
import net.gazeplay.games.session.SessionFolder;
import net.gazeplay.games.session.SessionRecorder;
import net.gazeplay.games.session.SessionResultsWriter;
import net.gazeplay.games.session.TouchButtons;

import java.io.IOException;
import java.nio.file.Files;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * "Trouvez l'intrus" (name code OddOneOut), the third game of GazePlayEmmanuel (decisions of the maintainer and mockups
 * validated on 7/12/2026). Made again for GazePlayEmmanuel, nothing taken from the game of GazePlay Learning.
 * <p>
 * A level ({@link OddOneOutLevel}, from 2 × 2 to 3 × 3 images) is made of 5 series. A series shows images of one theme
 * and one image of another theme, the odd one out ({@link OddOneOutDeck}).
 * <ul>
 * <li>An image is chosen by a fixation: the orange ring goes round its card (as in the former GazePlay). When the gaze
 * leaves it, the ring starts again from zero or keeps its progress (setting "Si le regard quitte la cible"); looking at
 * another image starts its own ring from zero.</li>
 * <li>A wrong image: a mistake, a red cross on it, and it can no longer be chosen; another image can be chosen.</li>
 * <li>The odd one out: a green check on it for 2.5 seconds, then the next series comes by itself.</li>
 * <li>After the 5 series: "Bravo, vous avez terminé le niveau x". Then back to the menu, or, when the levels are chained,
 * "Pour passer au niveau supérieur...", then the instruction of the next level; on "Bravo", Enter or the house stops
 * there.</li>
 * </ul>
 * Only the examiner goes from a screen to the next, with Space (during a series, it passes the series) or the arrow at
 * the bottom right of every screen but a series; the gear at the bottom left opens the menu of the game, as Esc
 * ({@link TouchButtons}). The progress of the series ("Série 2 sur 5") is shown next to the level, unless the setting
 * of the games hides it ({@link Configuration#isOddOneOutProgressShown()}). No life, no time limit, no voice. Everything is drawn on a screen of 1280 × 720 pixels, scaled to the game
 * area.
 * <p>
 * The results are written as those of "Suivre le chemin", in
 * Documents\GazePlay_Emmanuel\resultats\&lt;day&gt;\&lt;day&gt;_&lt;time&gt;_TrouvezLIntrus_Niveau&lt;n&gt;\ (one level) or
 * ..._TrouvezLIntrus_Enchainement_Niveau&lt;n&gt;\: session.json and a summary resultats.csv (a row per level) at the
 * top, then a folder per level with its files, a row per screen (the measures of each series, {@link #MEASURES}), its
 * heatmaps and the series played (series.json).
 */
@Slf4j
public class OddOneOut implements GameLifeCycle {

    /**
     * The screens of the game, in their order: the instruction, the 5 series, the end of the level; when the levels are
     * chained, then the page announcing the next level, and its instruction.
     */
    enum Screen { INSTRUCTION, SERIES, LEVEL_END, NEXT_LEVEL, OVER }

    static final double WIDTH = 1280;
    static final double HEIGHT = 720;
    static final int SERIES_PER_LEVEL = 5;

    /**
     * The room of the images: from under the label of the level to above the touch buttons; the largest size of a card,
     * and the gap between two.
     */
    static final double GRID_TOP = 88;
    static final double GRID_BOTTOM = TouchButtons.BAND_TOP - 8;
    static final double GRID_WIDTH = 1100;
    static final double CARD_MAX = 260;
    static final double CARD_GAP = 28;

    static final double INSTRUCTION_TOP = 40;
    static final double INSTRUCTION_BOTTOM = TouchButtons.BAND_TOP - 2;
    static final double INSTRUCTION_WIDTH = 1120;
    static final double INSTRUCTION_TEXT_SIZE = 40;

    /**
     * In milliseconds: how long the check of the odd one out stays before the next series (2 to 3 seconds, maintainer's
     * decision).
     */
    static final double RIGHT_PAUSE = 2500;

    static final String INSTRUCTION_TYPE = "consigne";
    static final String SERIES_TYPE = "serie";
    static final String LEVEL_END_TYPE = "fin_niveau";
    static final String NEXT_LEVEL_TYPE = "niveau_suivant";
    static final String LEVEL_FOLDER = "Niveau";
    static final String SERIES_FILE = "series.json";

    static final String END_SUCCEEDED = "réussi";
    static final String END_SPACE = "espace";
    static final String END_PASSED = "passé par l'examinateur";
    static final String END_BUTTON = "bouton";
    static final String END_STOPPED = "arrêt demandé";

    static final String ONE_LEVEL_MODE = "un seul niveau";
    static final String CHAINED_MODE = "enchaîner les niveaux";

    /**
     * The measures, columns of resultats.csv after the common ones. A series gives its own; the end of a level gives the
     * totals of the level (its row is that of the summary of the session). The times in milliseconds from the start of
     * the series.
     */
    static final String SAMPLES = "Échantillons";
    static final String SERIES = "Série";
    static final String THEME = "Thème";
    static final String ODD_THEME = "Thème de l'intrus";
    static final String ODD = "Intrus";
    static final String ODD_PLACE = "Place de l'intrus";
    static final String IMAGES = "Images (ligne par ligne)";
    static final String FIRST_LOOK_ODD = "Premier regard sur l'intrus (ms)";
    static final String ODD_LOOK_TIME = "Temps de regard sur l'intrus (ms)";
    static final String LOOKED = "Images regardées (dans l'ordre)";
    static final String FIXATION_TIME = "Temps de fixation (ms)";
    static final String MISTAKES = "Erreurs";
    static final String CHOSEN = "Images choisies (dans l'ordre)";
    static final String FOUND = "Intrus trouvé (ms)";
    static final String SERIES_PLAYED = "Séries jouées";
    static final String ODD_FOUND = "Intrus trouvés";
    static final String SERIES_TIME = "Temps des séries (ms)";
    static final List<String> MEASURES = List.of(SAMPLES, SERIES, THEME, ODD_THEME, ODD, ODD_PLACE, IMAGES,
        FIRST_LOOK_ODD, ODD_LOOK_TIME, LOOKED, FIXATION_TIME, MISTAKES, CHOSEN, FOUND, SERIES_PLAYED, ODD_FOUND,
        SERIES_TIME);

    private static final Color LIGHT_BACKGROUND = Color.web("#F6F3EC");
    private static final Color LIGHT_INK = Color.web("#1B2230");
    private static final Color LIGHT_SOFT_INK = Color.web("#4A5262");
    private static final Color LIGHT_ACCENT = Color.web("#1F5FAF");
    private static final Color LIGHT_CARD_BORDER = Color.web("#E3DCCB");
    private static final Color DARK_BACKGROUND = Color.web("#10151D");
    private static final Color DARK_INK = Color.web("#F6F3EC");
    private static final Color DARK_SOFT_INK = Color.web("#C4C9D4");
    private static final Color DARK_ACCENT = Color.web("#5B9BF0");
    private static final Color DARK_CARD_BORDER = Color.web("#4A5468");

    /**
     * A card of the grid: its place on the screen of 1280 × 720, its drawing, and whether it is crossed out.
     */
    static final class Card {
        final int place;
        final double x;
        final double y;
        final double size;
        final Group node;
        final Rectangle face;
        final ImageView image;
        final Path ring;
        boolean crossed;

        Card(final int place, final double x, final double y, final double size, final Group node,
             final Rectangle face, final ImageView image, final Path ring) {
            this.place = place;
            this.x = x;
            this.y = y;
            this.size = size;
            this.node = node;
            this.face = face;
            this.image = image;
            this.ring = ring;
        }

        boolean contains(final double px, final double py) {
            return px >= x && px <= x + size && py >= y && py <= y + size;
        }
    }

    private final IGameContext gameContext;
    private final Configuration configuration;
    private final Translator translator;
    private final Stats stats;
    private final OddOneOutLevel startLevel;
    @Getter
    private final boolean chained;
    @Getter
    private final long seed;
    @Getter
    private OddOneOutLevel level;
    private OddOneOutDeck deck;
    @Getter
    private OddOneOutDeck.Series series;
    /**
     * The number of the series in the level, from 1 to {@link #SERIES_PER_LEVEL}.
     */
    @Getter
    private int seriesNumber;
    @Getter
    private Screen screen = Screen.OVER;

    @Getter
    private final List<Card> cards = new ArrayList<>();
    /**
     * The card looked at, -1 for none; the card whose ring is filling, -1 for none (it stays when the gaze leaves it and
     * the fixation keeps its progress); the progress in milliseconds.
     */
    @Getter
    private int looked = -1;
    private int ringCard = -1;
    @Getter
    private double fixation;
    /**
     * In milliseconds: what remains of the pause after the odd one out is found; nothing can be chosen meanwhile.
     */
    private double pause;

    private boolean dark;
    private Color ink;
    private Color softInk;
    private Color accent;

    private Rectangle background;
    private Group stage;
    private Group content;
    private Rectangle area;
    private Group buttons;

    // The results of the session
    @Getter
    private SessionRecorder recorder;
    @Getter
    private SessionFolder sessionFolder;
    private String inputSource;
    private double scale;
    private boolean menuOpen;
    private final List<Integer> levelsPlayed = new ArrayList<>();
    private final List<Map<String, Object>> seriesPlayed = new ArrayList<>();
    // The measures of the series
    private long firstLookOdd;
    private double oddLookTime;
    private final List<String> lookedPictures = new ArrayList<>();
    private double fixationTotal;
    @Getter
    private int mistakes;
    private final List<String> chosen = new ArrayList<>();
    private long foundAt;
    private boolean selectionPossible;
    // The totals of the level
    private int levelSeries;
    @Getter
    private int levelFound;
    private int levelMistakes;
    private long levelSeriesTime;

    private final EventHandler<Event> aimHandler = this::aim;
    private final EventHandler<KeyEvent> keyHandler = this::onKey;

    private final AnimationTimer loop = new AnimationTimer() {
        private long last = -1;

        @Override
        public void handle(final long now) {
            final double seconds = last < 0 ? 0 : Math.min(0.05, (now - last) / 1e9);
            last = now;
            tick(seconds);
        }

        @Override
        public void stop() {
            super.stop();
            last = -1;
        }
    };
    private boolean loopRunning;

    /**
     * One level.
     */
    OddOneOut(final IGameContext gameContext, final Stats stats, final OddOneOutLevel level, final long seed) {
        this(gameContext, stats, level, false, seed);
    }

    /**
     * @param level         the level chosen
     * @param chained       whether the levels follow each other from it
     */
    OddOneOut(final IGameContext gameContext, final Stats stats, final OddOneOutLevel level, final boolean chained,
              final long seed) {
        this.gameContext = gameContext;
        this.configuration = gameContext.getConfiguration();
        this.translator = gameContext.getTranslator();
        this.stats = stats;
        this.startLevel = level;
        this.level = level;
        this.chained = chained;
        this.seed = seed;
    }

    @Override
    public void launch() {
        dispose();
        dark = CssUtil.isDarkTheme(configuration);
        ink = dark ? DARK_INK : LIGHT_INK;
        softInk = dark ? DARK_SOFT_INK : LIGHT_SOFT_INK;
        accent = dark ? DARK_ACCENT : LIGHT_ACCENT;
        level = startLevel;
        deck = new OddOneOutDeck(seed);
        levelsPlayed.clear();
        seriesPlayed.clear();
        stats.setGameSeed(seed);
        stats.countMistakes();

        final Dimension2D dimension = gameContext.getGamePanelDimensionProvider().getDimension2D();
        background = new Rectangle(0, 0, dimension.getWidth(), dimension.getHeight());
        background.setMouseTransparent(true);
        background.setFill(dark ? DARK_BACKGROUND : LIGHT_BACKGROUND);
        scale = Math.min(dimension.getWidth() / WIDTH, dimension.getHeight() / HEIGHT);
        content = new Group();
        content.setMouseTransparent(true);
        // The whole screen receives the gaze and the mouse, in the coordinates of the screen of 1280 × 720
        area = new Rectangle(0, 0, WIDTH, HEIGHT);
        area.setFill(Color.TRANSPARENT);
        buttons = new Group();
        stage = new Group(content, area, buttons);
        stage.getTransforms().add(new Scale(scale, scale, 0, 0));
        stage.setLayoutX((dimension.getWidth() - WIDTH * scale) / 2);
        stage.setLayoutY((dimension.getHeight() - HEIGHT * scale) / 2);
        gameContext.getChildren().addAll(background, stage);

        gameContext.getGazeDeviceManager().addEventFilter(area);
        area.addEventFilter(GazeEvent.ANY, aimHandler);
        area.addEventFilter(MouseEvent.ANY, aimHandler);
        gameContext.getPrimaryScene().addEventHandler(KeyEvent.KEY_PRESSED, keyHandler);
        gameContext.getGazeDeviceManager().addStats(stats);

        startSession(dimension);
        loop.start();
        loopRunning = true;
        showInstruction();
    }

    /**
     * Starts recording the session: its settings and its folder of results.
     */
    private void startSession(final Dimension2D dimension) {
        final EyeTracker input = EyeTracker.fromConfigValue(configuration.getEyeTracker());
        // The gaze only with the eye tracker, the mouse only with the mouse (as the other games)
        inputSource = input.usesGaze() ? SessionRecorder.GAZE : SessionRecorder.MOUSE;
        recorder = new SessionRecorder("Trouvez l'intrus", System::currentTimeMillis);
        final var context = recorder.getContext();
        context.put("nomCode", OddOneOutStats.NAME_CODE);
        context.put("modeNiveaux", chained ? CHAINED_MODE : ONE_LEVEL_MODE);
        context.put("niveauDepart", startLevel.getNumber());
        context.put("niveauxJoues", levelsPlayed);
        context.put("seriesParNiveau", SERIES_PER_LEVEL);
        context.put("avancementAffiche", configuration.isOddOneOutProgressShown());
        context.put("application", MenuUtils.versionText());
        context.put("modeEntree", input.name());
        context.put("sourceEnregistree", inputSource);
        context.put("dureeFixationMs", configuration.getFixationLength());
        context.put("delaiAvantSelectionMs", configuration.getGameStartDelay());
        context.put("fixationGardeeSiRegardQuitteImage", configuration.isMovingFixationKept());
        context.put("pauseApresIntrusMs", RIGHT_PAUSE);
        context.put("ecranDeReference", (int) WIDTH + "x" + (int) HEIGHT);
        context.put("largeurZoneJeu", Math.round(dimension.getWidth()));
        context.put("hauteurZoneJeu", Math.round(dimension.getHeight()));
        context.put("echelle", scale);
        context.put("theme", dark ? "sombre" : "clair");
        final LocalDateTime start = LocalDateTime.ofInstant(Instant.ofEpochMilli(recorder.getStartTime()),
            ZoneId.systemDefault());
        try {
            sessionFolder = new SessionFolder(GazePlayDirectories.getResultsFolder().toPath(), start,
                "TrouvezLIntrus" + (chained ? "_Enchainement" : "") + "_Niveau" + startLevel.getNumber());
            context.put("dossierResultats", sessionFolder.getFolder().toAbsolutePath().toString());
            log.info("Session of Trouvez l'intrus (level {}{}) started, results in {}", startLevel.getNumber(),
                chained ? ", chained" : "", sessionFolder.getFolder());
        } catch (IOException e) {
            log.error("Cannot create the folder of the results of Trouvez l'intrus", e);
            sessionFolder = null;
        }
    }

    private boolean recording() {
        return recorder != null && !recorder.isFinished();
    }

    private void beginScreen(final String type) {
        beginScreen(type, level.getNumber());
    }

    /**
     * Starts the record of a screen of a given level (the page announcing the next level belongs to that level).
     */
    private void beginScreen(final String type, final int levelNumber) {
        if (!recording()) {
            return;
        }
        recorder.beginScreen(type, levelNumber);
        firstLookOdd = -1;
        oddLookTime = 0;
        lookedPictures.clear();
        fixationTotal = 0;
        mistakes = 0;
        chosen.clear();
        foundAt = -1;
        selectionPossible = false;
    }

    /**
     * Ends the record of the current screen: its measures (those of a series, or the totals of the level), its heatmap,
     * taken now, and why it ended.
     */
    private void closeScreen(final String reason) {
        if (!recording()) {
            return;
        }
        final SessionRecorder.ScreenRecord record = recorder.getCurrentScreen();
        if (record == null || record.getEnd() >= 0) {
            return;
        }
        final List<SessionRecorder.Sample> samples = recorder.samplesOf(record.getScreen());
        record.measure(SAMPLES, samples.size());
        if (record.getType().equals(SERIES_TYPE) && series != null) {
            final long start = record.getStart();
            record.measure(SERIES, seriesNumber);
            record.measure(THEME, series.theme().getResultsName());
            record.measure(ODD_THEME, series.oddTheme().getResultsName());
            record.measure(ODD, series.oddPicture());
            record.measure(ODD_PLACE, placeText(series.odd()));
            record.measure(IMAGES, String.join(" | ", series.pictures()));
            record.measure(FIRST_LOOK_ODD, firstLookOdd >= 0 ? firstLookOdd - start : "");
            record.measure(ODD_LOOK_TIME, Math.round(oddLookTime));
            record.measure(LOOKED, String.join(" > ", lookedPictures));
            record.measure(FIXATION_TIME, Math.round(fixationTotal));
            record.measure(MISTAKES, mistakes);
            record.measure(CHOSEN, String.join(" > ", chosen));
            record.measure(FOUND, foundAt >= 0 ? foundAt - start : "");
            levelSeries++;
            levelMistakes += mistakes;
            levelSeriesTime += recorder.elapsed() - start;
        } else if (record.getType().equals(LEVEL_END_TYPE)) {
            record.measure(SERIES_PLAYED, levelSeries);
            record.measure(ODD_FOUND, levelFound);
            record.measure(MISTAKES, levelMistakes);
            record.measure(SERIES_TIME, levelSeriesTime);
        }
        if (sessionFolder != null && stage != null) {
            final long number = recorder.getScreens().stream()
                .filter(screen -> screen.getStep() == record.getStep()).count();
            sessionFolder.saveHeatmaps(LEVEL_FOLDER + record.getStep(), gameContext.getRoot().snapshot(null, null),
                samples, String.format("ecran-%02d-%s", number, record.getType()), configuration, scale,
                stage.getLayoutX(), stage.getLayoutY());
        }
        recorder.endScreen(reason);
    }

    /**
     * @return the place of an image in the grid, in the words of the results ("ligne 2, colonne 1")
     */
    String placeText(final int place) {
        return "ligne " + (place / level.getColumns() + 1) + ", colonne " + (place % level.getColumns() + 1);
    }

    /**
     * Ends the session and writes its results, once.
     *
     * @param completed false when the game is left before the end
     */
    private void finishSession(final boolean completed) {
        if (!recording()) {
            return;
        }
        recorder.finish(completed);
        if (sessionFolder == null) {
            return;
        }
        sessionFolder.close();
        try {
            SessionResultsWriter.writeByStep(recorder, MEASURES, sessionFolder.getFolder(), LEVEL_FOLDER,
                LEVEL_END_TYPE);
            for (final int number : levelsPlayed) {
                final List<Map<String, Object>> ofLevel = seriesPlayed.stream()
                    .filter(plan -> plan.get("niveau").equals(number)).toList();
                final java.nio.file.Path levelFolder = sessionFolder.getFolder().resolve(LEVEL_FOLDER + number);
                Files.createDirectories(levelFolder);
                SessionResultsWriter.writeJson(ofLevel, levelFolder.resolve(SERIES_FILE));
            }
            log.info("Results of Trouvez l'intrus written in {}", sessionFolder.getFolder());
        } catch (IOException e) {
            log.error("Cannot write the results of Trouvez l'intrus in {}", sessionFolder.getFolder(), e);
        }
    }

    private void event(final String name, final String source, final String target, final String detail) {
        if (recording()) {
            recorder.event(name, source, target, null, null, detail);
        }
    }

    /**
     * @return what is under a position of the screen of 1280 × 720 during a series: the image ("image_pomme", or
     *   "intrus_marteau" for the odd one out); "-" elsewhere
     */
    String targetAt(final double x, final double y) {
        if (screen != Screen.SERIES || series == null) {
            return "-";
        }
        for (final Card card : cards) {
            if (card.contains(x, y)) {
                return (card.place == series.odd() ? "intrus_" : "image_") + series.pictures().get(card.place);
            }
        }
        return "-";
    }

    private void recordSample(final String source, final double x, final double y) {
        if (!recording() || menuOpen || !source.equals(inputSource)) {
            return;
        }
        recorder.sample(recorder.elapsed(), source, x, y, targetAt(x, y), null, null);
    }

    /**
     * The menu of the game (Esc): the length of the fixations, what happens when the gaze leaves an image, and the ring.
     */
    @Override
    public Set<MenuSetting> menuSettings() {
        return MenuSetting.fixationWithOwnRing(MenuSetting.MOVING_FIXATION);
    }

    // --- The screens ---

    /**
     * The instruction of the level (the same text for the 4 levels for now, one translation key per level).
     */
    void showInstruction() {
        screen = Screen.INSTRUCTION;
        clearSeries();
        if (levelsPlayed.isEmpty() || levelsPlayed.getLast() != level.getNumber()) {
            levelsPlayed.add(level.getNumber());
        }
        levelSeries = 0;
        levelFound = 0;
        levelMistakes = 0;
        levelSeriesTime = 0;
        seriesNumber = 0;
        beginScreen(INSTRUCTION_TYPE);
        final Text label = OddOneOutDrawings.text(levelText(), 28, true, softInk);
        final String instruction = translator.translate("OddOneOutInstruction" + level.getNumber());
        double size = INSTRUCTION_TEXT_SIZE;
        double gap = 36;
        Text text;
        while (true) {
            text = OddOneOutDrawings.text(instruction, size, false, ink);
            text.setWrappingWidth(INSTRUCTION_WIDTH);
            final double height = label.getBoundsInParent().getHeight() + text.getBoundsInParent().getHeight() + gap;
            if (height <= INSTRUCTION_BOTTOM - INSTRUCTION_TOP || size <= 24) {
                break;
            }
            size -= 2;
            gap = Math.max(20, gap - 4);
        }
        OddOneOutDrawings.stack(WIDTH, HEIGHT, INSTRUCTION_TOP, INSTRUCTION_BOTTOM, gap, label, text);
        content.getChildren().setAll(label, text);
        showButtons(true, false);
    }

    /**
     * A series: its images drawn ({@link OddOneOutDeck}), the cards in a grid, nothing chosen yet.
     */
    void showSeries() {
        screen = Screen.SERIES;
        clearSeries();
        seriesNumber++;
        series = deck.next(level.getImages());
        final Map<String, Object> plan = new LinkedHashMap<>();
        plan.put("niveau", level.getNumber());
        plan.put("serie", seriesNumber);
        plan.put("theme", series.theme().getResultsName());
        plan.put("themeIntrus", series.oddTheme().getResultsName());
        plan.put("images", series.pictures());
        plan.put("intrus", series.oddPicture());
        plan.put("placeIntrus", series.odd() + 1);
        seriesPlayed.add(plan);
        beginScreen(SERIES_TYPE);
        stats.incrementNumberOfGoalsToReach();
        event("serie", SessionRecorder.SYSTEM, "", "série " + seriesNumber + " : " + series.theme().getResultsName()
            + ", intrus " + series.oddPicture());

        final int lines = level.getLines();
        final int columns = level.getColumns();
        final double size = cardSize(level);
        final double gridWidth = columns * size + (columns - 1) * CARD_GAP;
        final double gridHeight = lines * size + (lines - 1) * CARD_GAP;
        final double left = (WIDTH - gridWidth) / 2;
        final double top = GRID_TOP + (GRID_BOTTOM - GRID_TOP - gridHeight) / 2;
        cards.clear();
        final List<javafx.scene.Node> nodes = new ArrayList<>();
        for (int place = 0; place < lines * columns; place++) {
            // The line and the column of the place (integer division, wanted)
            final int line = place / columns;
            final int column = place % columns;
            final double x = left + column * (size + CARD_GAP);
            final double y = top + line * (size + CARD_GAP);
            final Card card = card(place, x, y, size);
            cards.add(card);
            nodes.add(card.node);
        }
        final Text label = OddOneOutDrawings.text(seriesLabel(), 24, true, softInk);
        label.setLayoutX(36);
        label.setLayoutY(26);
        nodes.add(label);
        content.getChildren().setAll(nodes);
        showButtons(false, false);
        // Nothing can be chosen for the delay of the settings (the game area is disabled meanwhile)
        gameContext.onGameStarted();
        stats.notifyNewRoundReady();
    }

    /**
     * @return in pixels of the screen of 1280 × 720: the side of a card of a level, as large as the room allows
     */
    static double cardSize(final OddOneOutLevel level) {
        return Math.floor(Math.min(CARD_MAX, Math.min(
            (GRID_WIDTH - (level.getColumns() - 1) * CARD_GAP) / level.getColumns(),
            (GRID_BOTTOM - GRID_TOP - (level.getLines() - 1) * CARD_GAP) / level.getLines())));
    }

    private Card card(final int place, final double x, final double y, final double size) {
        final double radius = Math.round(size * 0.09);
        final Rectangle face = new Rectangle(0, 0, size, size);
        face.setArcWidth(2 * radius);
        face.setArcHeight(2 * radius);
        face.setFill(Color.WHITE);
        face.setStroke(dark ? DARK_CARD_BORDER : LIGHT_CARD_BORDER);
        face.setStrokeWidth(3);
        final ImageView image = new ImageView(new Image(series.themeAt(place).path(series.pictures().get(place))));
        image.setPreserveRatio(true);
        image.setSmooth(true);
        image.setFitWidth(size * 0.72);
        image.setFitHeight(size * 0.72);
        image.setLayoutX(size * 0.14);
        image.setLayoutY(size * 0.14);
        final Path ring = OddOneOutDrawings.outline(size, radius);
        ring.setStyle("-fx-stroke: -gp-ring;");
        RingThickness.apply(ring, Math.max(6, size * 0.045));
        ring.setVisible(false);
        final Group node = new Group(face, image, ring);
        node.setLayoutX(x);
        node.setLayoutY(y);
        return new Card(place, x, y, size, node, face, image, ring);
    }

    /**
     * "Bravo, vous avez terminé le niveau x."
     */
    void showLevelEnd() {
        screen = Screen.LEVEL_END;
        clearSeries();
        beginScreen(LEVEL_END_TYPE);
        final Group check = OddOneOutDrawings.check(70, OddOneOutDrawings.RIGHT);
        final Text bravo = OddOneOutDrawings.text(translator.translate("OddOneOutBravo"), 80, true, ink);
        final Text done = OddOneOutDrawings.text(translator.translate("OddOneOutLevelDone")
            .replace("{0}", String.valueOf(level.getNumber())), 46, false, softInk);
        OddOneOutDrawings.stack(WIDTH, HEIGHT, 150, INSTRUCTION_BOTTOM, 40, check, bravo, done);
        content.getChildren().setAll(check, bravo, done);
        showButtons(true, hasNextLevel());
    }

    /**
     * When the levels are chained, between two levels: "Niveau x", "Pour passer au niveau supérieur, appuyez sur la
     * flèche.", then the instruction of that level.
     */
    void showNextLevelPage() {
        screen = Screen.NEXT_LEVEL;
        clearSeries();
        beginScreen(NEXT_LEVEL_TYPE, level.next().getNumber());
        final Text label = OddOneOutDrawings.text(translator.translate("OddOneOutLevelLabel")
            .replace("{0}", String.valueOf(level.next().getNumber())), 80, true, ink);
        final Text text = OddOneOutDrawings.text(translator.translate("OddOneOutNextLevel"), 46, false, softInk);
        text.setWrappingWidth(INSTRUCTION_WIDTH);
        OddOneOutDrawings.stack(WIDTH, HEIGHT, 150, INSTRUCTION_BOTTOM, 40, label, text);
        content.getChildren().setAll(label, text);
        showButtons(true, false);
    }

    /**
     * @return whether another level comes after this one (the levels chained, before level 4)
     */
    boolean hasNextLevel() {
        return chained && level.next() != null;
    }

    private void showButtons(final boolean withNext, final boolean withHome) {
        buttons.getChildren().setAll(TouchButtons.gear(accent, this::openMenuByButton));
        if (withHome) {
            buttons.getChildren().add(TouchButtons.home(accent, this::stopByButton));
        }
        if (withNext) {
            buttons.getChildren().add(TouchButtons.next(accent, this::nextByButton));
        }
    }

    /**
     * For the examiner only, ignored while the menu of the game is open: Space, the next screen (during a series, it is
     * passed); Enter, on "Bravo" when another level comes, stops there and goes back to the menu.
     */
    void onKey(final KeyEvent event) {
        if (Stats.isConfigMenuOpen()) {
            return;
        }
        if (event.getCode() == KeyCode.ENTER && screen == Screen.LEVEL_END && hasNextLevel()) {
            event.consume();
            if (recording()) {
                recorder.event("touche", SessionRecorder.KEYBOARD, "entree", null, null,
                    "arrêt après le niveau " + level.getNumber());
            }
            stopAfterLevel();
            return;
        }
        if (event.getCode() != KeyCode.SPACE) {
            return;
        }
        event.consume();
        if (recording() && screen != Screen.OVER) {
            recorder.event("touche", SessionRecorder.KEYBOARD, "espace", null, null,
                screen == Screen.SERIES ? "série passée" : "écran suivant");
        }
        next();
    }

    /**
     * The arrow at the bottom right (finger or mouse): the next screen, as Space out of a series.
     */
    void nextByButton() {
        if (Stats.isConfigMenuOpen() || screen == Screen.SERIES || screen == Screen.OVER) {
            return;
        }
        if (recording()) {
            recorder.event("bouton", SessionRecorder.BUTTON, "fleche", null, null, "écran suivant");
        }
        closeScreen(END_BUTTON);
        next();
    }

    /**
     * The house next to the arrow on "Bravo" (finger or mouse): stops after this level, as Enter.
     */
    void stopByButton() {
        if (Stats.isConfigMenuOpen() || screen != Screen.LEVEL_END || !hasNextLevel()) {
            return;
        }
        if (recording()) {
            recorder.event("bouton", SessionRecorder.BUTTON, "maison", null, null,
                "arrêt après le niveau " + level.getNumber());
        }
        stopAfterLevel();
    }

    /**
     * The gear at the bottom left (finger or mouse): opens the menu of the game, as Esc.
     */
    void openMenuByButton() {
        if (recording()) {
            recorder.event("bouton", SessionRecorder.BUTTON, "engrenage", null, null, "menu de la partie");
        }
        gameContext.openGameMenu();
    }

    private void stopAfterLevel() {
        closeScreen(END_STOPPED);
        endSession();
    }

    /**
     * The end: the session written, then back to the menu, without the statistics screen.
     */
    private void endSession() {
        screen = Screen.OVER;
        clearSeries();
        finishSession(true);
        gameContext.backToMenu(stats, this);
    }

    /**
     * Goes to the next screen.
     */
    void next() {
        if (screen != Screen.OVER) {
            closeScreen(screen == Screen.SERIES ? END_PASSED : END_SPACE);
        }
        switch (screen) {
            case INSTRUCTION -> showSeries();
            case SERIES -> nextSeries();
            case LEVEL_END -> {
                if (hasNextLevel()) {
                    showNextLevelPage();
                } else {
                    endSession();
                }
            }
            case NEXT_LEVEL -> {
                level = level.next();
                showInstruction();
            }
            default -> {
            }
        }
    }

    /**
     * After a series: the next one, or the end of the level after the fifth.
     */
    private void nextSeries() {
        if (seriesNumber < SERIES_PER_LEVEL) {
            showSeries();
        } else {
            showLevelEnd();
        }
    }

    // --- The gaze and the images ---

    private void aim(final Event event) {
        final double x;
        final double y;
        if (event instanceof GazeEvent gaze) {
            if (gaze.getEventType() == GazeEvent.GAZE_EXITED) {
                aimAt(-1, -1);
                return;
            }
            x = gaze.getX();
            y = gaze.getY();
            recordSample(SessionRecorder.GAZE, x, y);
        } else if (event instanceof MouseEvent mouse) {
            if (mouse.getEventType() == MouseEvent.MOUSE_EXITED) {
                aimAt(-1, -1);
                return;
            }
            if (mouse.getEventType() != MouseEvent.MOUSE_MOVED && mouse.getEventType() != MouseEvent.MOUSE_DRAGGED
                && mouse.getEventType() != MouseEvent.MOUSE_ENTERED) {
                return;
            }
            x = mouse.getX();
            y = mouse.getY();
            recordSample(SessionRecorder.MOUSE, x, y);
        } else {
            return;
        }
        aimAt(x, y);
    }

    /**
     * @return the card at a position of the screen of 1280 × 720 that can still be chosen, -1 for none
     */
    int cardAt(final double x, final double y) {
        for (final Card card : cards) {
            if (!card.crossed && card.contains(x, y)) {
                return card.place;
            }
        }
        return -1;
    }

    /**
     * The place looked at (or of the mouse), in pixels of the screen of 1280 × 720; outside the screen: -1, -1.
     */
    void aimAt(final double x, final double y) {
        if (screen != Screen.SERIES || pause > 0) {
            return;
        }
        final int card = cardAt(x, y);
        if (card == looked) {
            return;
        }
        if (looked >= 0) {
            leaveCard();
        }
        looked = card;
        if (card >= 0) {
            enterCard(card, x, y);
        }
    }

    /**
     * The gaze enters an image: its entry is recorded, and its ring starts (from zero, unless it is the image whose ring
     * kept its progress).
     */
    private void enterCard(final int place, final double x, final double y) {
        final String picture = series.pictures().get(place);
        lookedPictures.add(picture);
        if (recording()) {
            if (place == series.odd() && firstLookOdd < 0) {
                firstLookOdd = recorder.elapsed();
            }
            recorder.event("entree_image", inputSource, target(place), x, y, gameContext.isSelectionBlocked()
                ? "pendant le délai avant sélection" : "");
        }
        if (ringCard != place) {
            hideRing();
            fixation = 0;
            ringCard = place;
        }
        showRing();
    }

    /**
     * The gaze leaves the image looked at: its fixation stops, and starts again from zero or keeps its progress, as
     * chosen in the settings.
     */
    private void leaveCard() {
        final int place = looked;
        looked = -1;
        final boolean kept = configuration.isMovingFixationKept();
        event("sortie_image", inputSource, target(place), kept
            ? "fixation gardée : " + Math.round(fixation) + " ms" : "fixation reprise de zéro");
        if (!kept) {
            hideRing();
            fixation = 0;
            ringCard = -1;
        }
    }

    private String target(final int place) {
        return (place == series.odd() ? "intrus_" : "image_") + series.pictures().get(place);
    }

    /**
     * One image of the loop: the fixation of the image looked at, and the pause after the odd one out. Nothing happens
     * while the menu of the game is open.
     */
    void tick(final double seconds) {
        watchMenu();
        if (menuOpen || screen != Screen.SERIES || seconds <= 0) {
            return;
        }
        if (!selectionPossible && !gameContext.isSelectionBlocked()) {
            selectionPossible = true;
            event("selection_possible", SessionRecorder.SYSTEM, "", "fin du délai avant sélection");
        }
        if (pause > 0) {
            pause -= seconds * 1000;
            if (pause <= 0) {
                pause = 0;
                closeScreen(END_SUCCEEDED);
                nextSeries();
            }
            return;
        }
        if (looked == series.odd()) {
            oddLookTime += seconds * 1000;
        }
        fixate(seconds);
    }

    /**
     * Fills the ring of the image looked at (not during the delay of the settings before a selection); full, the image
     * is chosen.
     */
    void fixate(final double seconds) {
        if (looked < 0 || gameContext.isSelectionBlocked()) {
            return;
        }
        fixation += seconds * 1000;
        fixationTotal += seconds * 1000;
        showRing();
        if (fixation >= configuration.getFixationLength()) {
            choose(looked);
        }
    }

    private double progress() {
        return Math.min(1, fixation / Math.max(1, configuration.getFixationLength()));
    }

    private void showRing() {
        if (ringCard < 0 || ringCard >= cards.size()) {
            return;
        }
        final Card card = cards.get(ringCard);
        final double radius = Math.round(card.size * 0.09);
        final double length = OddOneOutDrawings.outlineLength(card.size, radius);
        final double filled = progress() * length;
        card.ring.getStrokeDashArray().setAll(Math.max(0.01, filled), length + 1);
        card.ring.setVisible(filled > 0);
    }

    private void hideRing() {
        if (ringCard >= 0 && ringCard < cards.size()) {
            cards.get(ringCard).ring.setVisible(false);
        }
    }

    /**
     * An image chosen (its ring full): the odd one out, a green check and the pause before the next series; another
     * image, a mistake and a red cross, and it can no longer be chosen.
     */
    void choose(final int place) {
        hideRing();
        fixation = 0;
        ringCard = -1;
        looked = -1;
        final Card card = cards.get(place);
        final String picture = series.pictures().get(place);
        chosen.add(picture);
        if (place == series.odd()) {
            if (recording()) {
                foundAt = recorder.elapsed();
            }
            event("intrus_trouve", inputSource, target(place), "");
            stats.incrementNumberOfGoalsReached();
            levelFound++;
            card.face.setStroke(OddOneOutDrawings.RIGHT);
            card.face.setStrokeWidth(Math.max(5, card.size * 0.035));
            card.node.getChildren().add(mark(card, OddOneOutDrawings.check(markRadius(card),
                OddOneOutDrawings.RIGHT)));
            pause = RIGHT_PAUSE;
            return;
        }
        mistakes++;
        stats.incrementNumberOfMistakes();
        event("mauvaise_image", inputSource, target(place), "");
        event("erreur", SessionRecorder.SYSTEM, "", "mauvaise image : " + picture);
        card.crossed = true;
        card.image.setOpacity(0.4);
        card.node.getChildren().add(mark(card, OddOneOutDrawings.cross(markRadius(card))));
    }

    /**
     * @return the radius of the cross or the check of a card
     */
    private static double markRadius(final Card card) {
        return Math.max(20, card.size * 0.14);
    }

    /**
     * Puts a cross or a check in the top right corner of its card, so that the image stays visible (the player sees
     * which image was chosen).
     */
    private static Group mark(final Card card, final Group mark) {
        final double inset = markRadius(card) * 0.72;
        mark.setLayoutX(card.size - inset);
        mark.setLayoutY(inset);
        return mark;
    }

    private void watchMenu() {
        final boolean open = Stats.isConfigMenuOpen();
        if (open == menuOpen) {
            return;
        }
        menuOpen = open;
        if (recording()) {
            recorder.event(open ? "menu_ouvert" : "menu_ferme", SessionRecorder.SYSTEM, "", null, null, "");
        }
    }

    /**
     * Stops the fixation and the pause of the series left.
     */
    private void clearSeries() {
        hideRing();
        looked = -1;
        ringCard = -1;
        fixation = 0;
        pause = 0;
        cards.clear();
    }

    @Override
    public void dispose() {
        // Left before the end (menu Esc): the screen shown and the session are written, marked as interrupted
        closeScreen("interrompu");
        finishSession(false);
        screen = Screen.OVER;
        clearSeries();
        if (loopRunning) {
            loop.stop();
            loopRunning = false;
        }
        if (area != null) {
            gameContext.getGazeDeviceManager().removeEventFilter(area);
            area = null;
        }
        gameContext.getPrimaryScene().removeEventHandler(KeyEvent.KEY_PRESSED, keyHandler);
        if (stage != null) {
            gameContext.getChildren().removeAll(background, stage);
            stage = null;
            background = null;
            buttons = null;
        }
    }

    private String levelText() {
        return translator.translate("OddOneOutLevelLabel").replace("{0}", String.valueOf(level.getNumber()));
    }

    /**
     * @return the label of a series: "Niveau 1", and "Série 2 sur 5" unless the setting hides the progress
     */
    String seriesLabel() {
        if (!configuration.isOddOneOutProgressShown()) {
            return levelText();
        }
        return levelText() + "  ·  " + translator.translate("OddOneOutSeriesLabel")
            .replace("{0}", String.valueOf(seriesNumber)).replace("{1}", String.valueOf(SERIES_PER_LEVEL));
    }

    /**
     * @return whether the game pauses after the odd one out is found
     */
    boolean isPaused() {
        return pause > 0;
    }
}
