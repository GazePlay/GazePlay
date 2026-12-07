package net.gazeplay.games.searchflag;

import javafx.animation.AnimationTimer;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.geometry.Dimension2D;
import javafx.scene.Group;
import javafx.scene.Node;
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
 * "Chercher le drapeau" (name code SearchFlag), the fourth game of GazePlayEmmanuel (decisions of the maintainer of
 * 7/12/2026), on the principle of the game of the former GazePlay, made again by hand, and on the model of "Trouvez
 * l'intrus".
 * <p>
 * A level ({@link SearchFlagLevel}: 2 × 2 flags of Europe, 3 lines of 2 flags of Europe and America, 3 × 3 flags of all
 * the continents) is made of 5 series. A series starts with the name of a country alone, large, in the middle of the
 * screen, for {@link #NAME_TIME} ms; it slides down to the bottom of the screen in {@link #SLIDE_TIME} ms, where it
 * stays, and the flags appear above it ({@link SearchFlagDeck}).
 * <ul>
 * <li>A flag is chosen by a fixation: the orange ring goes round its card. When the gaze leaves it, the ring starts again
 * from zero or keeps its progress (setting "Si le regard quitte la cible"); another flag starts its own ring.</li>
 * <li>A wrong flag: a mistake, a red cross in the corner of its card, the flag pale, and it can no longer be chosen.</li>
 * <li>The flag asked: a green check in the corner of its card for 2.5 seconds, then the next country by itself.</li>
 * <li>After the 5 series: "Bravo, vous avez terminé le niveau x", then back to the menu or, the levels chained, the page
 * of the next level and its instruction; on "Bravo", Enter or the house stops there.</li>
 * </ul>
 * Only the examiner goes from a screen to the next, with Space (during a series, it passes the series) or the arrow at
 * the bottom right of every screen but a series; the gear at the bottom left opens the menu of the game, as Esc. The
 * progress of the series ("Série 2 sur 5") is shown next to the level, unless the setting of the games hides it
 * ({@link Configuration#isSearchFlagProgressShown()}). No life, no time limit, no voice. Everything is drawn on a screen
 * of 1280 × 720 pixels, scaled to the game area.
 * <p>
 * The results are written as those of "Trouvez l'intrus", in
 * Documents\GazePlay_Emmanuel\resultats\&lt;day&gt;\&lt;day&gt;_&lt;time&gt;_ChercherLeDrapeau[_Enchainement]_Niveau&lt;n&gt;\
 * : session.json and a summary resultats.csv (a row per level), then a folder per level (a row per screen, the measures
 * of each series, {@link #MEASURES}), its heatmaps and the series played (series.json).
 */
@Slf4j
public class SearchFlag implements GameLifeCycle {

    /**
     * The screens of the game, in their order: the instruction, the 5 series, the end of the level; when the levels are
     * chained, then the page announcing the next level, and its instruction.
     */
    enum Screen { INSTRUCTION, SERIES, LEVEL_END, NEXT_LEVEL, OVER }

    /**
     * The moments of a series: the name of the country in the middle, its slide to the bottom, the choice of a flag.
     */
    enum Phase { NAME, SLIDE, CHOICE }

    static final double WIDTH = 1280;
    static final double HEIGHT = 720;
    static final int SERIES_PER_LEVEL = 5;

    /**
     * In milliseconds: how long the name stays in the middle, and how long it takes to slide down (maintainer's decision).
     */
    static final double NAME_TIME = 2000;
    static final double SLIDE_TIME = 1000;
    /**
     * The name: its size in the middle, and at the bottom, where its center is at {@link #NAME_BOTTOM_Y}.
     */
    static final double NAME_SIZE = 84;
    static final double NAME_BOTTOM_SIZE = 52;
    static final double NAME_BOTTOM_Y = TouchButtons.BAND_TOP - 38;

    /**
     * The room of the flags: from under the label of the level to above the name; the largest height of a card, its
     * width (a card is 1.5 times wider than high, as a flag), and the gap between two.
     */
    static final double GRID_TOP = 88;
    static final double GRID_BOTTOM = NAME_BOTTOM_Y - 46;
    static final double GRID_WIDTH = 1100;
    static final double CARD_MAX_HEIGHT = 230;
    static final double CARD_RATIO = 1.5;
    static final double CARD_GAP = 28;

    static final double INSTRUCTION_TOP = 40;
    static final double INSTRUCTION_BOTTOM = TouchButtons.BAND_TOP - 2;
    static final double INSTRUCTION_WIDTH = 1120;
    static final double INSTRUCTION_TEXT_SIZE = 40;

    /**
     * In milliseconds: how long the check of the flag asked stays before the next series (as "Trouvez l'intrus").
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
     * totals of the level (its row is that of the summary of the session). The flags appear at the time given by
     * {@link #SHOWN} (from the start of the series); the other times are counted from that moment.
     */
    static final String SAMPLES = "Échantillons";
    static final String SERIES = "Série";
    static final String ASKED = "Pays demandé";
    static final String CONTINENT = "Continent";
    static final String PLACE = "Place du bon drapeau";
    static final String FLAGS = "Drapeaux (ligne par ligne)";
    static final String SHOWN = "Drapeaux affichés (ms)";
    static final String FIRST_LOOK = "Premier regard sur le bon drapeau (ms)";
    static final String LOOK_TIME = "Temps de regard sur le bon drapeau (ms)";
    static final String LOOKED = "Drapeaux regardés (dans l'ordre)";
    static final String FIXATION_TIME = "Temps de fixation (ms)";
    static final String MISTAKES = "Erreurs";
    static final String CHOSEN = "Drapeaux choisis (dans l'ordre)";
    static final String FOUND = "Bon drapeau trouvé (ms)";
    static final String SERIES_PLAYED = "Séries jouées";
    static final String FLAGS_FOUND = "Drapeaux trouvés";
    static final String SERIES_TIME = "Temps des séries (ms)";
    static final List<String> MEASURES = List.of(SAMPLES, SERIES, ASKED, CONTINENT, PLACE, FLAGS, SHOWN, FIRST_LOOK,
        LOOK_TIME, LOOKED, FIXATION_TIME, MISTAKES, CHOSEN, FOUND, SERIES_PLAYED, FLAGS_FOUND, SERIES_TIME);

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
        final double width;
        final double height;
        final Group node;
        final Rectangle face;
        final ImageView image;
        final Path ring;
        boolean crossed;

        Card(final int place, final double x, final double y, final double width, final double height,
             final Group node, final Rectangle face, final ImageView image, final Path ring) {
            this.place = place;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.node = node;
            this.face = face;
            this.image = image;
            this.ring = ring;
        }

        boolean contains(final double px, final double py) {
            return px >= x && px <= x + width && py >= y && py <= y + height;
        }

        double radius() {
            return Math.round(height * 0.12);
        }
    }

    private final IGameContext gameContext;
    private final Configuration configuration;
    private final Translator translator;
    private final Stats stats;
    private final SearchFlagLevel startLevel;
    @Getter
    private final boolean chained;
    @Getter
    private final long seed;
    @Getter
    private SearchFlagLevel level;
    private SearchFlagDeck deck;
    @Getter
    private SearchFlagDeck.Series series;
    /**
     * The number of the series in the level, from 1 to {@link #SERIES_PER_LEVEL}.
     */
    @Getter
    private int seriesNumber;
    @Getter
    private Screen screen = Screen.OVER;
    @Getter
    private Phase phase = Phase.CHOICE;
    /**
     * In milliseconds: the time spent in the phase of the name (in the middle, then sliding).
     */
    private double phaseTime;
    @Getter
    private Text name;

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
     * In milliseconds: what remains of the pause after the flag asked is found; nothing can be chosen meanwhile.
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
    // The measures of the series, the times from the moment the flags appear (shownAt)
    private long shownAt;
    private long firstLook;
    private double lookTime;
    private final List<String> lookedFlags = new ArrayList<>();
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
    SearchFlag(final IGameContext gameContext, final Stats stats, final SearchFlagLevel level, final long seed) {
        this(gameContext, stats, level, false, seed);
    }

    /**
     * @param level   the level chosen
     * @param chained whether the levels follow each other from it
     */
    SearchFlag(final IGameContext gameContext, final Stats stats, final SearchFlagLevel level, final boolean chained,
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
        deck = new SearchFlagDeck(seed);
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
        recorder = new SessionRecorder("Chercher le drapeau", System::currentTimeMillis);
        final var context = recorder.getContext();
        context.put("nomCode", SearchFlagStats.NAME_CODE);
        context.put("modeNiveaux", chained ? CHAINED_MODE : ONE_LEVEL_MODE);
        context.put("niveauDepart", startLevel.getNumber());
        context.put("niveauxJoues", levelsPlayed);
        context.put("seriesParNiveau", SERIES_PER_LEVEL);
        context.put("avancementAffiche", configuration.isSearchFlagProgressShown());
        context.put("application", MenuUtils.versionText());
        context.put("modeEntree", input.name());
        context.put("sourceEnregistree", inputSource);
        context.put("dureeFixationMs", configuration.getFixationLength());
        context.put("delaiAvantSelectionMs", configuration.getGameStartDelay());
        context.put("fixationGardeeSiRegardQuitteDrapeau", configuration.isMovingFixationKept());
        context.put("nomAuMilieuMs", NAME_TIME);
        context.put("glissementDuNomMs", SLIDE_TIME);
        context.put("pauseApresBonDrapeauMs", RIGHT_PAUSE);
        context.put("ecranDeReference", (int) WIDTH + "x" + (int) HEIGHT);
        context.put("largeurZoneJeu", Math.round(dimension.getWidth()));
        context.put("hauteurZoneJeu", Math.round(dimension.getHeight()));
        context.put("echelle", scale);
        context.put("theme", dark ? "sombre" : "clair");
        final LocalDateTime start = LocalDateTime.ofInstant(Instant.ofEpochMilli(recorder.getStartTime()),
            ZoneId.systemDefault());
        try {
            sessionFolder = new SessionFolder(GazePlayDirectories.getResultsFolder().toPath(), start,
                "ChercherLeDrapeau" + (chained ? "_Enchainement" : "") + "_Niveau" + startLevel.getNumber());
            context.put("dossierResultats", sessionFolder.getFolder().toAbsolutePath().toString());
            log.info("Session of Chercher le drapeau (level {}{}) started, results in {}", startLevel.getNumber(),
                chained ? ", chained" : "", sessionFolder.getFolder());
        } catch (IOException e) {
            log.error("Cannot create the folder of the results of Chercher le drapeau", e);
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
        shownAt = -1;
        firstLook = -1;
        lookTime = 0;
        lookedFlags.clear();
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
            record.measure(ASKED, series.asked().getResultsName());
            record.measure(CONTINENT, series.asked().getContinent().getResultsName());
            record.measure(PLACE, placeText(series.place()));
            record.measure(FLAGS, String.join(" | ", series.flags().stream()
                .map(SearchFlagCountry::getResultsName).toList()));
            record.measure(SHOWN, shownAt >= 0 ? shownAt - start : "");
            record.measure(FIRST_LOOK, firstLook >= 0 ? firstLook - shownAt : "");
            record.measure(LOOK_TIME, Math.round(lookTime));
            record.measure(LOOKED, String.join(" > ", lookedFlags));
            record.measure(FIXATION_TIME, Math.round(fixationTotal));
            record.measure(MISTAKES, mistakes);
            record.measure(CHOSEN, String.join(" > ", chosen));
            record.measure(FOUND, foundAt >= 0 ? foundAt - shownAt : "");
            levelSeries++;
            levelMistakes += mistakes;
            levelSeriesTime += recorder.elapsed() - start;
        } else if (record.getType().equals(LEVEL_END_TYPE)) {
            record.measure(SERIES_PLAYED, levelSeries);
            record.measure(FLAGS_FOUND, levelFound);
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
     * @return the place of a flag in the grid, in the words of the results ("ligne 2, colonne 1")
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
            log.info("Results of Chercher le drapeau written in {}", sessionFolder.getFolder());
        } catch (IOException e) {
            log.error("Cannot write the results of Chercher le drapeau in {}", sessionFolder.getFolder(), e);
        }
    }

    private void event(final String eventName, final String source, final String target, final String detail) {
        if (recording()) {
            recorder.event(eventName, source, target, null, null, detail);
        }
    }

    /**
     * @return what is under a position of the screen of 1280 × 720 during a series: a flag ("drapeau_Allemagne", or
     *   "bon_drapeau_France" for the flag asked); "-" elsewhere
     */
    String targetAt(final double x, final double y) {
        if (screen != Screen.SERIES || series == null) {
            return "-";
        }
        for (final Card card : cards) {
            if (card.contains(x, y)) {
                return target(card.place);
            }
        }
        return "-";
    }

    private String target(final int place) {
        return (place == series.place() ? "bon_drapeau_" : "drapeau_") + series.flags().get(place).getResultsName();
    }

    private void recordSample(final String source, final double x, final double y) {
        if (!recording() || menuOpen || !source.equals(inputSource)) {
            return;
        }
        recorder.sample(recorder.elapsed(), source, x, y, targetAt(x, y), null, null);
    }

    /**
     * The menu of the game (Esc): the length of the fixations, what happens when the gaze leaves a flag, and the ring.
     */
    @Override
    public Set<MenuSetting> menuSettings() {
        return MenuSetting.fixationWithOwnRing(MenuSetting.MOVING_FIXATION);
    }

    // --- The screens ---

    /**
     * The instruction of the level (the same text for the 3 levels for now, one translation key per level).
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
        final Text label = SearchFlagDrawings.text(levelText(), 28, true, softInk);
        final String instruction = translator.translate("SearchFlagInstruction" + level.getNumber());
        double size = INSTRUCTION_TEXT_SIZE;
        double gap = 36;
        Text text;
        while (true) {
            text = SearchFlagDrawings.text(instruction, size, false, ink);
            text.setWrappingWidth(INSTRUCTION_WIDTH);
            final double height = label.getBoundsInParent().getHeight() + text.getBoundsInParent().getHeight() + gap;
            if (height <= INSTRUCTION_BOTTOM - INSTRUCTION_TOP || size <= 24) {
                break;
            }
            size -= 2;
            gap = Math.max(20, gap - 4);
        }
        SearchFlagDrawings.stack(WIDTH, HEIGHT, INSTRUCTION_TOP, INSTRUCTION_BOTTOM, gap, label, text);
        content.getChildren().setAll(label, text);
        showButtons(true, false);
    }

    /**
     * A series: the country drawn ({@link SearchFlagDeck}), its name alone in the middle of the screen; the flags come
     * after its slide ({@link #showFlags()}).
     */
    void showSeries() {
        screen = Screen.SERIES;
        clearSeries();
        seriesNumber++;
        series = deck.next(level);
        final Map<String, Object> plan = new LinkedHashMap<>();
        plan.put("niveau", level.getNumber());
        plan.put("serie", seriesNumber);
        plan.put("pays", series.asked().getResultsName());
        plan.put("continent", series.asked().getContinent().getResultsName());
        plan.put("drapeaux", series.flags().stream().map(SearchFlagCountry::getResultsName).toList());
        plan.put("placeBonDrapeau", series.place() + 1);
        seriesPlayed.add(plan);
        beginScreen(SERIES_TYPE);
        stats.incrementNumberOfGoalsToReach();
        event("serie", SessionRecorder.SYSTEM, "", "série " + seriesNumber + " : " + series.asked().getResultsName());

        phase = Phase.NAME;
        phaseTime = 0;
        name = SearchFlagDrawings.text(translator.translate(series.asked().getNameKey()), NAME_SIZE, true, ink);
        final double width = name.getBoundsInLocal().getWidth();
        final double height = name.getBoundsInLocal().getHeight();
        name.setLayoutX((WIDTH - width) / 2);
        name.setLayoutY((HEIGHT - height) / 2);
        final Text label = SearchFlagDrawings.text(seriesLabel(), 24, true, softInk);
        label.setLayoutX(36);
        label.setLayoutY(26);
        content.getChildren().setAll(label, name);
        showButtons(false, false);
    }

    /**
     * Places the name of the country: in the middle at 0, at the bottom and smaller at 1, eased in between.
     */
    private void placeName(final double progress) {
        final double eased = progress * progress * (3 - 2 * progress);
        final double ratio = 1 + eased * (NAME_BOTTOM_SIZE / NAME_SIZE - 1);
        name.setScaleX(ratio);
        name.setScaleY(ratio);
        name.setTranslateY(eased * (NAME_BOTTOM_Y - HEIGHT / 2));
    }

    /**
     * After the slide of the name: the flags in a grid above it, nothing chosen yet.
     */
    void showFlags() {
        phase = Phase.CHOICE;
        placeName(1);
        if (recording()) {
            shownAt = recorder.elapsed();
        }
        event("drapeaux_affiches", SessionRecorder.SYSTEM, "", "");
        final int lines = level.getLines();
        final int columns = level.getColumns();
        final double height = cardHeight(level);
        final double width = Math.floor(height * CARD_RATIO);
        final double gridWidth = columns * width + (columns - 1) * CARD_GAP;
        final double gridHeight = lines * height + (lines - 1) * CARD_GAP;
        final double left = (WIDTH - gridWidth) / 2;
        final double top = GRID_TOP + (GRID_BOTTOM - GRID_TOP - gridHeight) / 2;
        cards.clear();
        final List<Node> nodes = new ArrayList<>();
        for (int place = 0; place < lines * columns; place++) {
            // The line and the column of the place (integer division, wanted)
            final int line = place / columns;
            final int column = place % columns;
            final Card card = card(place, left + column * (width + CARD_GAP), top + line * (height + CARD_GAP), width,
                height);
            cards.add(card);
            nodes.add(card.node);
        }
        content.getChildren().addAll(nodes);
        // Nothing can be chosen for the delay of the settings (the game area is disabled meanwhile)
        gameContext.onGameStarted();
        stats.notifyNewRoundReady();
    }

    /**
     * @return in pixels of the screen of 1280 × 720: the height of a card of a level, as large as the room allows
     */
    static double cardHeight(final SearchFlagLevel level) {
        return Math.floor(Math.min(CARD_MAX_HEIGHT, Math.min(
            (GRID_WIDTH - (level.getColumns() - 1) * CARD_GAP) / level.getColumns() / CARD_RATIO,
            (GRID_BOTTOM - GRID_TOP - (level.getLines() - 1) * CARD_GAP) / level.getLines())));
    }

    private Card card(final int place, final double x, final double y, final double width, final double height) {
        final double radius = Math.round(height * 0.12);
        final Rectangle face = new Rectangle(0, 0, width, height);
        face.setArcWidth(2 * radius);
        face.setArcHeight(2 * radius);
        face.setFill(Color.WHITE);
        face.setStroke(dark ? DARK_CARD_BORDER : LIGHT_CARD_BORDER);
        face.setStrokeWidth(3);
        final ImageView image = new ImageView(new Image(series.flags().get(place).flagPath()));
        image.setPreserveRatio(true);
        image.setSmooth(true);
        image.setFitWidth(width * 0.78);
        image.setFitHeight(height * 0.72);
        final double imageWidth = Math.min(width * 0.78, image.getImage().getWidth() * height * 0.72
            / Math.max(1, image.getImage().getHeight()));
        final double imageHeight = imageWidth * image.getImage().getHeight() / Math.max(1, image.getImage().getWidth());
        image.setLayoutX((width - imageWidth) / 2);
        image.setLayoutY((height - imageHeight) / 2);
        final Path ring = SearchFlagDrawings.outline(width, height, radius);
        ring.setStyle("-fx-stroke: -gp-ring;");
        RingThickness.apply(ring, Math.max(6, height * 0.05));
        ring.setVisible(false);
        final Group node = new Group(face, image, ring);
        node.setLayoutX(x);
        node.setLayoutY(y);
        return new Card(place, x, y, width, height, node, face, image, ring);
    }

    /**
     * "Bravo, vous avez terminé le niveau x."
     */
    void showLevelEnd() {
        screen = Screen.LEVEL_END;
        clearSeries();
        beginScreen(LEVEL_END_TYPE);
        final Group check = SearchFlagDrawings.check(70, SearchFlagDrawings.RIGHT);
        final Text bravo = SearchFlagDrawings.text(translator.translate("SearchFlagBravo"), 80, true, ink);
        final Text done = SearchFlagDrawings.text(translator.translate("SearchFlagLevelDone")
            .replace("{0}", String.valueOf(level.getNumber())), 46, false, softInk);
        SearchFlagDrawings.stack(WIDTH, HEIGHT, 150, INSTRUCTION_BOTTOM, 40, check, bravo, done);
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
        final Text label = SearchFlagDrawings.text(translator.translate("SearchFlagLevelLabel")
            .replace("{0}", String.valueOf(level.next().getNumber())), 80, true, ink);
        final Text text = SearchFlagDrawings.text(translator.translate("SearchFlagNextLevel"), 46, false, softInk);
        text.setWrappingWidth(INSTRUCTION_WIDTH);
        SearchFlagDrawings.stack(WIDTH, HEIGHT, 150, INSTRUCTION_BOTTOM, 40, label, text);
        content.getChildren().setAll(label, text);
        showButtons(true, false);
    }

    /**
     * @return whether another level comes after this one (the levels chained, before level 3)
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

    // --- The gaze and the flags ---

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
     * The place looked at (or of the mouse), in pixels of the screen of 1280 × 720; outside the screen: -1, -1. Only
     * once the flags are shown.
     */
    void aimAt(final double x, final double y) {
        if (screen != Screen.SERIES || phase != Phase.CHOICE || pause > 0) {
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
     * The gaze enters a flag: its entry is recorded, and its ring starts (from zero, unless it is the flag whose ring
     * kept its progress).
     */
    private void enterCard(final int place, final double x, final double y) {
        lookedFlags.add(series.flags().get(place).getResultsName());
        if (recording()) {
            if (place == series.place() && firstLook < 0) {
                firstLook = recorder.elapsed();
            }
            recorder.event("entree_drapeau", inputSource, target(place), x, y, gameContext.isSelectionBlocked()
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
     * The gaze leaves the flag looked at: its fixation stops, and starts again from zero or keeps its progress, as
     * chosen in the settings.
     */
    private void leaveCard() {
        final int place = looked;
        looked = -1;
        final boolean kept = configuration.isMovingFixationKept();
        event("sortie_drapeau", inputSource, target(place), kept
            ? "fixation gardée : " + Math.round(fixation) + " ms" : "fixation reprise de zéro");
        if (!kept) {
            hideRing();
            fixation = 0;
            ringCard = -1;
        }
    }

    /**
     * One image of the loop: the name in the middle then sliding, the fixation of the flag looked at, and the pause after
     * the flag asked is found. Nothing happens while the menu of the game is open.
     */
    void tick(final double seconds) {
        watchMenu();
        if (menuOpen || screen != Screen.SERIES || seconds <= 0) {
            return;
        }
        if (phase != Phase.CHOICE) {
            phaseTime += seconds * 1000;
            if (phase == Phase.NAME && phaseTime >= NAME_TIME) {
                phase = Phase.SLIDE;
                phaseTime -= NAME_TIME;
            }
            if (phase == Phase.SLIDE) {
                if (phaseTime >= SLIDE_TIME) {
                    showFlags();
                } else {
                    placeName(phaseTime / SLIDE_TIME);
                }
            }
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
        if (looked == series.place()) {
            lookTime += seconds * 1000;
        }
        fixate(seconds);
    }

    /**
     * Fills the ring of the flag looked at (not during the delay of the settings before a selection); full, the flag is
     * chosen.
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
        final double length = SearchFlagDrawings.outlineLength(card.width, card.height, card.radius());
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
     * A flag chosen (its ring full): the flag asked, a green check and the pause before the next series; another flag,
     * a mistake and a red cross, and it can no longer be chosen.
     */
    void choose(final int place) {
        hideRing();
        fixation = 0;
        ringCard = -1;
        looked = -1;
        final Card card = cards.get(place);
        final String flag = series.flags().get(place).getResultsName();
        chosen.add(flag);
        if (place == series.place()) {
            if (recording()) {
                foundAt = recorder.elapsed();
            }
            event("bon_drapeau", inputSource, target(place), "");
            stats.incrementNumberOfGoalsReached();
            levelFound++;
            card.face.setStroke(SearchFlagDrawings.RIGHT);
            card.face.setStrokeWidth(Math.max(5, card.height * 0.035));
            card.node.getChildren().add(mark(card, SearchFlagDrawings.check(markRadius(card),
                SearchFlagDrawings.RIGHT)));
            pause = RIGHT_PAUSE;
            return;
        }
        mistakes++;
        stats.incrementNumberOfMistakes();
        event("mauvais_drapeau", inputSource, target(place), "");
        event("erreur", SessionRecorder.SYSTEM, "", "mauvais drapeau : " + flag);
        card.crossed = true;
        card.image.setOpacity(0.4);
        card.node.getChildren().add(mark(card, SearchFlagDrawings.cross(markRadius(card))));
    }

    /**
     * @return the radius of the cross or the check of a card
     */
    private static double markRadius(final Card card) {
        return Math.max(20, card.height * 0.16);
    }

    /**
     * Puts a cross or a check in the top right corner of its card, so that the flag stays visible.
     */
    private static Group mark(final Card card, final Group mark) {
        final double inset = markRadius(card) * 0.72;
        mark.setLayoutX(card.width - inset);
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
     * Stops the name, the fixation and the pause of the series left.
     */
    private void clearSeries() {
        hideRing();
        looked = -1;
        ringCard = -1;
        fixation = 0;
        pause = 0;
        phase = Phase.CHOICE;
        name = null;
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
        return translator.translate("SearchFlagLevelLabel").replace("{0}", String.valueOf(level.getNumber()));
    }

    /**
     * @return the label of a series: "Niveau 1", and "Série 2 sur 5" unless the setting hides the progress
     */
    String seriesLabel() {
        if (!configuration.isSearchFlagProgressShown()) {
            return levelText();
        }
        return levelText() + "  ·  " + translator.translate("SearchFlagSeriesLabel")
            .replace("{0}", String.valueOf(seriesNumber)).replace("{1}", String.valueOf(SERIES_PER_LEVEL));
    }

    /**
     * @return whether the game pauses after the flag asked is found
     */
    boolean isPaused() {
        return pause > 0;
    }
}
