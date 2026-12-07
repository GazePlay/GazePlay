package net.gazeplay.games.follow;

import javafx.animation.AnimationTimer;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.geometry.Dimension2D;
import javafx.geometry.VPos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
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
import net.gazeplay.components.FixationRing;
import net.gazeplay.games.session.SessionFolder;
import net.gazeplay.games.session.SessionRecorder;
import net.gazeplay.games.session.SessionResultsWriter;
import net.gazeplay.games.session.TouchButtons;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * "Suivre le chemin" (name code Follow), the second game of GazePlayEmmanuel (decisions of the maintainer of 1/12/2026,
 * mockups validated on 2/12/2026), and "Suivre le chemin 2" ({@link FollowVersion}). One level per variant, or, since
 * 7/12/2026 (client's request), the levels one after the other from the one chosen. A level, from 1 (the easiest) to 3:
 * a maze drawn at random
 * ({@link FollowMaze}), the boy in the square in the middle, the ruby in a corner behind one door, and 1, 3 or 5 keys of
 * colors; the door has the color of the right key.
 * <ul>
 * <li>The boy is selected by a fixation (the ring of the settings, as the key of "Entraînement"), then follows the gaze;
 * the walls stop him.</li>
 * <li>He picks up a key by going over it, and carries one only, shown next to him; going over another one, he exchanges
 * them, and the first goes back to its place. A wrong key picked up counts a mistake.</li>
 * <li>At the door with the right key, the door opens; with a wrong key, a mistake more: a red disc with a cross on the
 * door for a second, then the boy goes back to the start, the key is taken out of the game, and the boy must be selected
 * again.</li>
 * <li>The ruby reached, the level is done: "Bravo, vous avez terminé le niveau x", then back to the menu (no
 * statistics screen since 7/12/2026, client's request). When the levels are chained: "Bravo", then "Pour passer au
 * niveau supérieur...", then the instruction of the next level; on "Bravo", Enter or the house stops there and goes
 * back to the menu.</li>
 * </ul>
 * Only the examiner goes from a screen to the next, with Space (also to pass the level) or the arrow at the bottom
 * right of every screen but the level; the gear at the bottom left of every screen opens the menu of the game, as Esc
 * ({@link TouchButtons}, 7/12/2026, for a tablet without keyboard; the maze leaves a band at the bottom for it).
 * No life, no time limit, no voice. Everything is drawn on a screen of 1280 × 720 pixels, scaled to the game area.
 * <p>
 * Each session writes its results as "Entraînement" does ({@link SessionResultsWriter}), in
 * Documents\GazePlay_Emmanuel\resultats\&lt;day&gt;\&lt;day&gt;_&lt;time&gt;_SuivreLeChemin_Niveau&lt;n&gt;\ (one level) or
 * ..._SuivreLeChemin_Enchainement_Niveau&lt;n&gt;\ (the levels chained from level n): session.json and a summary
 * resultats.csv (a row per level, the measures of each level, {@link #MEASURES}) at the top, then a folder per level
 * (Niveau1, Niveau2...; client's request of 7/12/2026) with its files, its heatmaps and the plan of its maze
 * (labyrinthe.json, {@link FollowMaze#plan()}), times counted from the start of the level
 * ({@link SessionResultsWriter#writeByStep}).
 */
@Slf4j
public class FollowThePath implements GameLifeCycle {

    /**
     * The screens of the game, in their order: the instruction, the level, its end; when the levels are chained, then
     * the page announcing the next level, and its instruction.
     */
    enum Screen { INSTRUCTION, LEVEL, LEVEL_END, NEXT_LEVEL, OVER }

    static final double WIDTH = 1280;
    static final double HEIGHT = 720;

    /**
     * The room of an instruction: from its top to above the touch buttons (at 644), and its width.
     */
    static final double INSTRUCTION_TOP = 40;
    static final double INSTRUCTION_BOTTOM = 630;
    static final double INSTRUCTION_WIDTH = 1120;
    /**
     * The size of the text of an instruction, before it is made smaller to fit.
     */
    static final double INSTRUCTION_TEXT_SIZE = 40;

    /**
     * In pixels of the screen of 1280 × 720 per second, at the speed ratio 1 of the settings: the speed of the boy who
     * follows the gaze (that of the key of "Entraînement").
     */
    static final double SPEED = 300;
    /**
     * In milliseconds: how long the mark of a wrong key stays on the door before the boy goes back to the start, and how
     * long the boy stays by the ruby before the end of the level.
     */
    static final double WRONG_KEY_PAUSE = 1000;
    static final double RUBY_PAUSE = 1000;


    static final String INSTRUCTION_TYPE = "consigne";
    static final String LEVEL_TYPE = "niveau";
    static final String LEVEL_END_TYPE = "fin_niveau";
    static final String NEXT_LEVEL_TYPE = "niveau_suivant";
    /** The folder of a level in the folder of the session (Niveau1...), and the plan of its maze in it. */
    static final String LEVEL_FOLDER = "Niveau";
    static final String MAZE_FILE = "labyrinthe.json";

    static final String END_SUCCEEDED = "réussi";
    static final String END_SPACE = "espace";
    static final String END_PASSED = "passé par l'examinateur";
    static final String END_BUTTON = "bouton";
    static final String END_STOPPED = "arrêt demandé";

    /**
     * The modes of the levels in session.json ("modeNiveaux").
     */
    static final String ONE_LEVEL_MODE = "un seul niveau";
    static final String CHAINED_MODE = "enchaîner les niveaux";

    /**
     * The measures of the level, columns of resultats.csv after the common ones; the times in milliseconds from the start
     * of the level, the distance in pixels of the screen of 1280 × 720.
     */
    static final String SAMPLES = "Échantillons";
    static final String FIRST_LOOK = "Premier regard sur le garçon (ms)";
    static final String BOY_ENTRIES = "Entrées sur le garçon";
    static final String FIXATION_TIME = "Temps de fixation du garçon (ms)";
    static final String BOY_SELECTED = "Garçon sélectionné (ms)";
    static final String SELECTIONS = "Sélections du garçon";
    static final String MISTAKES = "Erreurs";
    static final String WRONG_KEYS = "Mauvaises clés ramassées";
    static final String WRONG_DOOR = "Mauvaise clé à la porte";
    static final String KEYS_ORDER = "Clés ramassées (dans l'ordre)";
    static final String FIRST_KEY = "Première clé (ms)";
    static final String DOOR_OPEN = "Porte ouverte (ms)";
    static final String RUBY_REACHED = "Rubis atteint (ms)";
    static final String RETURNS = "Retours au départ";
    static final String DISTANCE = "Distance parcourue (px)";
    static final String WALL_CONTACTS = "Contacts avec les murs";
    static final String WALL_TIME = "Temps contre les murs (ms)";
    static final List<String> MEASURES = List.of(SAMPLES, FIRST_LOOK, BOY_ENTRIES, FIXATION_TIME, BOY_SELECTED,
        SELECTIONS, MISTAKES, WRONG_KEYS, WRONG_DOOR, KEYS_ORDER, FIRST_KEY, DOOR_OPEN, RUBY_REACHED, RETURNS, DISTANCE,
        WALL_CONTACTS, WALL_TIME);

    /**
     * The colors of the mockups (those of "Entraînement"), in the light and the dark themes of the games.
     */
    /**
     * The color of the key and the door drawn on the instruction: a grey that is none of the keys.
     */
    static final Color INSTRUCTION_GREY = Color.web("#9A9FA8");
    private static final Color LIGHT_BACKGROUND = Color.web("#F6F3EC");
    private static final Color LIGHT_WALL = Color.web("#3A4656");
    private static final Color LIGHT_START = Color.web("#E3DCCB");
    private static final Color LIGHT_TRACK = Color.web("#DDD6C8");
    private static final Color LIGHT_INK = Color.web("#1B2230");
    private static final Color LIGHT_SOFT_INK = Color.web("#4A5262");
    private static final Color LIGHT_ACCENT = Color.web("#1F5FAF");
    private static final Color DARK_BACKGROUND = Color.web("#10151D");
    private static final Color DARK_FLOOR = Color.web("#2B3442");
    private static final Color DARK_WALL = Color.web("#A9B1C0");
    private static final Color DARK_START = Color.web("#3A4556");
    private static final Color DARK_TRACK = Color.web("#4A5468");
    private static final Color DARK_INK = Color.web("#F6F3EC");
    private static final Color DARK_SOFT_INK = Color.web("#C4C9D4");
    private static final Color DARK_ACCENT = Color.web("#5B9BF0");

    private final IGameContext gameContext;
    private final Configuration configuration;
    private final Translator translator;
    private final Stats stats;
    /**
     * Which of the two games: the open maze ("Suivre le chemin" since 7/12/2026), or the maze ("Suivre le chemin 2").
     */
    @Getter
    private final FollowVersion version;
    /**
     * The level chosen, the first one played.
     */
    private final FollowLevel startLevel;
    /**
     * Whether the levels follow each other from the one chosen (7/12/2026, client's request).
     */
    @Getter
    private final boolean chained;
    /**
     * The level played now.
     */
    @Getter
    private FollowLevel level;
    /**
     * The seed of the session; the maze of a level is drawn from it ({@link #levelSeed()}).
     */
    @Getter
    private final long seed;
    @Getter
    private FollowMaze maze;

    @Getter
    private Screen screen = Screen.OVER;
    @Getter
    private boolean boySelected;
    @Getter
    private double boyX;
    @Getter
    private double boyY;
    /**
     * The key the boy carries, null when none.
     */
    @Getter
    private FollowKeyColor carried;
    /**
     * The keys still in the game, at their place when the boy does not carry them (a wrong key brought to the door is
     * taken out).
     */
    private final List<FollowMaze.Key> keysInGame = new ArrayList<>();
    private FollowKeyColor keyUnderBoy;
    @Getter
    private boolean doorOpen;
    /**
     * In milliseconds: what remains of the pause after a wrong key at the door, or by the ruby; nothing moves meanwhile.
     */
    private double pause;
    private boolean pauseForRuby;

    private double aimX;
    private double aimY;
    private boolean aimed;
    private boolean onBoy;
    @Getter
    private double fixation;

    private boolean dark;
    private Color ink;
    private Color softInk;
    private Color accent;
    private Color floorColor;

    private Rectangle background;
    private Group stage;
    private Group content;
    private Group boyNode;
    private Circle waitingDisc;
    private Circle selectedDisc;
    private Group carriedNode;
    private final Map<FollowKeyColor, Group> keyNodes = new EnumMap<>(FollowKeyColor.class);
    private Node doorNode;
    private Group wrongKeyMark;
    private FixationRing ring;
    private Rectangle area;
    /**
     * The touch buttons, above the area of the gaze so that they get the finger and the mouse.
     */
    private Group buttons;

    // The results of the session
    @Getter
    private SessionRecorder recorder;
    @Getter
    private SessionFolder sessionFolder;
    private String inputSource;
    private double scale;
    private boolean menuOpen;
    /**
     * In session.json: the levels played, and the plan of each maze played (filled as the levels start).
     */
    private final List<Integer> levelsPlayed = new ArrayList<>();
    private final List<Map<String, Object>> mazesPlayed = new ArrayList<>();
    // The measures of the level
    private long firstLook;
    private int boyEntries;
    private double fixationTotal;
    private long selectedAt;
    @Getter
    private int selections;
    @Getter
    private int mistakes;
    private int wrongKeys;
    private int wrongDoor;
    @Getter
    private final List<FollowKeyColor> keysPickedUp = new ArrayList<>();
    private long firstKeyAt;
    private long doorOpenAt;
    private long rubyAt;
    @Getter
    private int returns;
    @Getter
    private double distance;
    private int wallContacts;
    private boolean againstWall;
    private double wallTime;
    private boolean selectionPossible;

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
     * One level in the maze ({@link FollowVersion#MAZE}, "Suivre le chemin 2" since 7/12/2026).
     */
    FollowThePath(final IGameContext gameContext, final Stats stats, final FollowLevel level, final long seed) {
        this(gameContext, stats, FollowVersion.MAZE, level, false, seed);
    }

    /**
     * One level of a version of the game.
     */
    FollowThePath(final IGameContext gameContext, final Stats stats, final FollowVersion version,
                  final FollowLevel level, final long seed) {
        this(gameContext, stats, version, level, false, seed);
    }

    /**
     * @param level   the level chosen
     * @param chained whether the levels follow each other from it
     */
    FollowThePath(final IGameContext gameContext, final Stats stats, final FollowVersion version,
                  final FollowLevel level, final boolean chained, final long seed) {
        this.version = version;
        this.gameContext = gameContext;
        this.configuration = gameContext.getConfiguration();
        this.translator = gameContext.getTranslator();
        this.stats = stats;
        this.startLevel = level;
        this.level = level;
        this.chained = chained;
        this.seed = seed;
    }

    /**
     * @return the seed of the maze of the level played: the seed of the session for the first one, then the next numbers
     *   (the same mazes again from the same seed, for the replay)
     */
    long levelSeed() {
        return seed + level.getNumber() - startLevel.getNumber();
    }

    @Override
    public void launch() {
        dispose();
        dark = CssUtil.isDarkTheme(configuration);
        ink = dark ? DARK_INK : LIGHT_INK;
        softInk = dark ? DARK_SOFT_INK : LIGHT_SOFT_INK;
        accent = dark ? DARK_ACCENT : LIGHT_ACCENT;
        floorColor = dark ? DARK_FLOOR : LIGHT_BACKGROUND;
        level = startLevel;
        levelsPlayed.clear();
        mazesPlayed.clear();
        maze = FollowMaze.generate(level, version, levelSeed());
        stats.setGameSeed(seed);
        stats.countMistakes();

        final Dimension2D dimension = gameContext.getGamePanelDimensionProvider().getDimension2D();
        background = new Rectangle(0, 0, dimension.getWidth(), dimension.getHeight());
        background.setMouseTransparent(true);
        background.setFill(dark ? DARK_BACKGROUND : LIGHT_BACKGROUND);
        // The screen of 1280 × 720, scaled to the game area and centered in it
        scale = Math.min(dimension.getWidth() / WIDTH, dimension.getHeight() / HEIGHT);
        content = new Group();
        content.setMouseTransparent(true);
        ring = new FixationRing();
        // The whole screen receives the gaze and the mouse, in the coordinates of the screen of 1280 × 720
        area = new Rectangle(0, 0, WIDTH, HEIGHT);
        area.setFill(Color.TRANSPARENT);
        buttons = new Group();
        stage = new Group(content, ring, area, buttons);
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
     * Starts recording the session: its settings, the plan of the maze, and its folder of results.
     */
    private void startSession(final Dimension2D dimension) {
        final EyeTracker input = EyeTracker.fromConfigValue(configuration.getEyeTracker());
        // The gaze only with the eye tracker, the mouse only with the mouse (as "Entraînement")
        inputSource = input.usesGaze() ? SessionRecorder.GAZE : SessionRecorder.MOUSE;
        recorder = new SessionRecorder(version.getResultsName(), System::currentTimeMillis);
        final var context = recorder.getContext();
        context.put("nomCode", version.getNameCode());
        context.put("modeNiveaux", chained ? CHAINED_MODE : ONE_LEVEL_MODE);
        context.put("niveauDepart", startLevel.getNumber());
        context.put("niveauxJoues", levelsPlayed);
        context.put("application", MenuUtils.versionText());
        context.put("modeEntree", input.name());
        context.put("sourceEnregistree", inputSource);
        context.put("dureeFixationMs", configuration.getFixationLength());
        context.put("delaiAvantSelectionMs", configuration.getGameStartDelay());
        context.put("fixationGardeeSiRegardQuitteGarcon", configuration.isMovingFixationKept());
        context.put("rapportVitesse", configuration.getAnimationSpeedRatio());
        context.put("vitesseGarconBasePxParSeconde", SPEED);
        context.put("ecranDeReference", (int) WIDTH + "x" + (int) HEIGHT);
        context.put("largeurZoneJeu", Math.round(dimension.getWidth()));
        context.put("hauteurZoneJeu", Math.round(dimension.getHeight()));
        context.put("echelle", scale);
        context.put("theme", dark ? "sombre" : "clair");
        final LocalDateTime start = LocalDateTime.ofInstant(Instant.ofEpochMilli(recorder.getStartTime()),
            ZoneId.systemDefault());
        try {
            sessionFolder = new SessionFolder(GazePlayDirectories.getResultsFolder().toPath(), start,
                version.getFolderName() + (chained ? "_Enchainement" : "") + "_Niveau" + startLevel.getNumber());
            context.put("dossierResultats", sessionFolder.getFolder().toAbsolutePath().toString());
            log.info("Session of {} (level {}{}) started, results in {}", version.getResultsName(),
                startLevel.getNumber(), chained ? ", chained" : "", sessionFolder.getFolder());
        } catch (IOException e) {
            log.error("Cannot create the folder of the results of Suivre le chemin", e);
            sessionFolder = null;
        }
    }

    private boolean recording() {
        return recorder != null && !recorder.isFinished();
    }

    /**
     * Starts the record of a screen.
     */
    private void beginScreen(final String type) {
        beginScreen(type, level.getNumber());
    }

    /**
     * Starts the record of a screen of a given level (the page announcing the next level belongs to that level, and
     * goes to its folder).
     */
    private void beginScreen(final String type, final int levelNumber) {
        if (!recording()) {
            return;
        }
        recorder.beginScreen(type, levelNumber);
        firstLook = -1;
        boyEntries = 0;
        fixationTotal = 0;
        selectedAt = -1;
        selections = 0;
        mistakes = 0;
        wrongKeys = 0;
        wrongDoor = 0;
        keysPickedUp.clear();
        firstKeyAt = -1;
        doorOpenAt = -1;
        rubyAt = -1;
        returns = 0;
        distance = 0;
        wallContacts = 0;
        againstWall = false;
        wallTime = 0;
        selectionPossible = false;
    }

    /**
     * Ends the record of the current screen: its measures (those of the level), its heatmap, taken now, before the next
     * screen replaces it, and why it ended.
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
        if (record.getType().equals(LEVEL_TYPE)) {
            if (againstWall) {
                endWallContact();
            }
            final long start = record.getStart();
            record.measure(FIRST_LOOK, firstLook >= 0 ? firstLook - start : "");
            record.measure(BOY_ENTRIES, boyEntries);
            record.measure(FIXATION_TIME, Math.round(fixationTotal));
            record.measure(BOY_SELECTED, selectedAt >= 0 ? selectedAt - start : "");
            record.measure(SELECTIONS, selections);
            record.measure(MISTAKES, mistakes);
            record.measure(WRONG_KEYS, wrongKeys);
            record.measure(WRONG_DOOR, wrongDoor);
            record.measure(KEYS_ORDER, keysPickedUp.stream().map(FollowKeyColor::getResultsName)
                .collect(Collectors.joining(" > ")));
            record.measure(FIRST_KEY, firstKeyAt >= 0 ? firstKeyAt - start : "");
            record.measure(DOOR_OPEN, doorOpenAt >= 0 ? doorOpenAt - start : "");
            record.measure(RUBY_REACHED, rubyAt >= 0 ? rubyAt - start : "");
            record.measure(RETURNS, returns);
            record.measure(DISTANCE, Math.round(distance));
            record.measure(WALL_CONTACTS, wallContacts);
            record.measure(WALL_TIME, Math.round(wallTime));
        }
        if (sessionFolder != null && stage != null) {
            // In the folder of the level, numbered as in its files
            final long number = recorder.getScreens().stream()
                .filter(screen -> screen.getStep() == record.getStep()).count();
            sessionFolder.saveHeatmaps(LEVEL_FOLDER + record.getStep(), gameContext.getRoot().snapshot(null, null),
                samples, String.format("ecran-%02d-%s", number, record.getType()), configuration, scale,
                stage.getLayoutX(), stage.getLayoutY());
        }
        recorder.endScreen(reason);
    }

    /**
     * Ends the session and writes its results, once.
     *
     * @param completed false when the game is left before the end of the level (or of the levels chained, unless the
     *   examiner stops after a level)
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
            SessionResultsWriter.writeByStep(recorder, MEASURES, sessionFolder.getFolder(), LEVEL_FOLDER, LEVEL_TYPE);
            for (final Map<String, Object> plan : mazesPlayed) {
                final Path levelFolder = sessionFolder.getFolder().resolve(LEVEL_FOLDER + plan.get("niveau"));
                Files.createDirectories(levelFolder);
                SessionResultsWriter.writeJson(plan, levelFolder.resolve(MAZE_FILE));
            }
            log.info("Results of Suivre le chemin written in {}", sessionFolder.getFolder());
        } catch (IOException e) {
            log.error("Cannot write the results of Suivre le chemin in {}", sessionFolder.getFolder(), e);
        }
    }

    private void event(final String name, final String source, final String target, final String detail) {
        if (recording()) {
            recorder.event(name, source, target, boyX, boyY, detail);
        }
    }

    /**
     * @return what is under a position of the screen of 1280 × 720 during the level: the boy, a key, the door, the
     *   ruby, a corridor or a wall; "-" elsewhere
     */
    String targetAt(final double x, final double y) {
        if (screen != Screen.LEVEL || maze == null || maze.cellAt(x, y) == null) {
            return "-";
        }
        final double box = maze.getBox();
        if (Math.hypot(x - boyX, y - boyY) <= box * 0.43) {
            return "garcon";
        }
        for (final FollowMaze.Key key : keysInGame) {
            if (key.color() != carried && Math.hypot(x - maze.centerX(key.cell()), y - maze.centerY(key.cell()))
                <= box * 0.35) {
                return "cle_" + key.color().getResultsName();
            }
        }
        if (maze.distanceToDoor(x, y) <= box * 0.1) {
            return "porte";
        }
        if (Math.hypot(x - maze.centerX(maze.getRuby()), y - maze.centerY(maze.getRuby())) <= box * 0.35) {
            return "rubis";
        }
        return maze.isWall(x, y) ? "mur" : "couloir";
    }

    /**
     * Records a position of the gaze or of the mouse (not while the menu of the game is open), with the boy during the
     * level.
     */
    private void recordSample(final String source, final double x, final double y) {
        if (!recording() || menuOpen || !source.equals(inputSource)) {
            return;
        }
        final boolean onLevel = screen == Screen.LEVEL;
        recorder.sample(recorder.elapsed(), source, x, y, targetAt(x, y), onLevel ? boyX : null,
            onLevel ? boyY : null);
    }

    /**
     * The menu of the game (Esc): the length of the fixations, what happens when the gaze leaves the boy, the speed of
     * the boy and the ring.
     */
    @Override
    public Set<MenuSetting> menuSettings() {
        return MenuSetting.fixationWithOwnRing(MenuSetting.ANIMATION_SPEED, MenuSetting.MOVING_FIXATION);
    }

    // --- The screens ---

    /**
     * The instruction of the level, with the boy, a key, the door and the ruby, the key and the door in grey.
     */
    void showInstruction() {
        screen = Screen.INSTRUCTION;
        clearLevel();
        if (levelsPlayed.isEmpty() || levelsPlayed.getLast() != level.getNumber()) {
            levelsPlayed.add(level.getNumber());
            final Map<String, Object> plan = new LinkedHashMap<>();
            plan.put("niveau", level.getNumber());
            plan.putAll(maze.plan());
            mazesPlayed.add(plan);
        }
        beginScreen(INSTRUCTION_TYPE);
        background.setFill(dark ? DARK_BACKGROUND : LIGHT_BACKGROUND);
        final Text label = FollowDrawings.text(levelText(), 28, true, softInk);
        // The key and the door in a plain grey, never in the color of the right key: the instruction must not tell it
        // (client's request of 7/12/2026)
        final Group picture = FollowDrawings.row(22,
            FollowDrawings.boy(130, ink),
            FollowDrawings.arrow(softInk),
            FollowDrawings.key(124, INSTRUCTION_GREY, ink, floorColor),
            FollowDrawings.arrow(softInk),
            FollowDrawings.door(32, 88, INSTRUCTION_GREY, ink, floorColor),
            FollowDrawings.arrow(softInk),
            FollowDrawings.ruby(84, ink));
        // The texts of the maintainer (4/12/2026, the same for every level and both versions for now), all in one
        // style, its first sentence as the others (maintainer's request): made smaller only when the screen would go
        // below the top of the touch buttons
        final String instruction = translator.translate("FollowInstructionTitle" + level.getNumber())
            + '\n'
            + translator.translate("FollowInstructionText" + level.getNumber());
        double size = INSTRUCTION_TEXT_SIZE;
        double gap = 36;
        Text text;
        while (true) {
            text = FollowDrawings.text(instruction, size, false, ink);
            text.setWrappingWidth(INSTRUCTION_WIDTH);
            final double height = label.getBoundsInParent().getHeight() + picture.getBoundsInParent().getHeight()
                + text.getBoundsInParent().getHeight() + 2 * gap;
            if (height <= INSTRUCTION_BOTTOM - INSTRUCTION_TOP || size <= 26) {
                break;
            }
            size -= 2;
            gap = Math.max(20, gap - 4);
        }
        FollowDrawings.stack(WIDTH, HEIGHT, INSTRUCTION_TOP, INSTRUCTION_BOTTOM, gap, label, picture, text);
        content.getChildren().setAll(label, picture, text);
        showButtons(true, false);
    }

    /**
     * The level: the maze, the keys, the door, the ruby, and the boy at the start, to be selected.
     */
    void showLevel() {
        screen = Screen.LEVEL;
        clearLevel();
        beginScreen(LEVEL_TYPE);
        stats.incrementNumberOfGoalsToReach();
        background.setFill(dark ? DARK_BACKGROUND : LIGHT_BACKGROUND);
        keysInGame.clear();
        keysInGame.addAll(maze.getKeys());
        carried = null;
        keyUnderBoy = null;
        doorOpen = false;
        pause = 0;

        final double box = maze.getBox();
        final List<Node> nodes = new ArrayList<>(mazeNodes());
        keyNodes.clear();
        for (final FollowMaze.Key key : maze.getKeys()) {
            final Group node = FollowDrawings.key(box * 0.7, key.color().getColor(), ink, floorColor);
            node.setLayoutX(maze.centerX(key.cell()));
            node.setLayoutY(maze.centerY(key.cell()));
            keyNodes.put(key.color(), node);
            nodes.add(node);
        }
        doorNode = closedDoor();
        nodes.add(doorNode);
        final Group ruby = FollowDrawings.ruby(box * 0.52, ink);
        ruby.setLayoutX(maze.centerX(maze.getRuby()));
        ruby.setLayoutY(maze.centerY(maze.getRuby()));
        nodes.add(ruby);
        boyNode = boyNode(box);
        nodes.add(boyNode);
        final Text label = FollowDrawings.text(levelText(), 24, true, softInk);
        label.setTextOrigin(VPos.TOP);
        label.setLayoutX(36);
        label.setLayoutY(26);
        nodes.add(label);
        content.getChildren().setAll(nodes);
        showButtons(false, false);
        ring.setSize(box * 0.6);
        backToStart();
        // Nothing can be selected for the delay of the settings (the game area is disabled meanwhile)
        gameContext.onGameStarted();
        stats.notifyNewRoundReady();
    }

    /**
     * "Bravo, vous avez terminé le niveau x."
     */
    void showLevelEnd() {
        screen = Screen.LEVEL_END;
        clearLevel();
        beginScreen(LEVEL_END_TYPE);
        background.setFill(dark ? DARK_BACKGROUND : LIGHT_BACKGROUND);
        final Group check = FollowDrawings.check(150, accent);
        final Text bravo = FollowDrawings.text(translator.translate("FollowBravo"), 80, true, ink);
        final Text done = FollowDrawings.text(translator.translate("FollowLevelDone")
            .replace("{0}", String.valueOf(level.getNumber())), 46, false, softInk);
        FollowDrawings.stack(WIDTH, HEIGHT, 150, 40, check, bravo, done);
        content.getChildren().setAll(check, bravo, done);
        showButtons(true, hasNextLevel());
    }

    /**
     * When the levels are chained, between two levels: "Niveau x", "Pour passer au niveau supérieur, appuyez sur la
     * flèche." (client's request of 7/12/2026), then the instruction of that level.
     */
    void showNextLevelPage() {
        screen = Screen.NEXT_LEVEL;
        clearLevel();
        beginScreen(NEXT_LEVEL_TYPE, level.next().getNumber());
        background.setFill(dark ? DARK_BACKGROUND : LIGHT_BACKGROUND);
        final Text label = FollowDrawings.text(translator.translate("FollowLevelLabel")
            .replace("{0}", String.valueOf(level.next().getNumber())), 80, true, ink);
        final Text text = FollowDrawings.text(translator.translate("FollowNextLevel"), 46, false, softInk);
        text.setWrappingWidth(INSTRUCTION_WIDTH);
        FollowDrawings.stack(WIDTH, HEIGHT, 150, 40, label, text);
        content.getChildren().setAll(label, text);
        showButtons(true, false);
    }

    /**
     * @return whether another level comes after this one (the levels chained, before level 3)
     */
    boolean hasNextLevel() {
        return chained && level.next() != null;
    }

    /**
     * Shows the gear, the arrow on the screens out of the level, and the house on "Bravo" when another level comes.
     */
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
     * For the examiner only, ignored while the menu of the game is open (the keyboard then goes to the menu): Space, the
     * next screen, also during the level (it is then passed); Enter, on "Bravo" when another level comes, stops there
     * and goes back to the menu.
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
                screen == Screen.LEVEL ? "niveau passé" : "écran suivant");
        }
        next();
    }

    /**
     * The arrow at the bottom right (finger or mouse): the next screen, as Space out of the level.
     */
    void nextByButton() {
        if (Stats.isConfigMenuOpen() || screen == Screen.LEVEL || screen == Screen.OVER) {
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

    /**
     * Stops after the level done, the levels chained: the session is complete, then back to the menu.
     */
    private void stopAfterLevel() {
        closeScreen(END_STOPPED);
        endSession();
    }

    /**
     * The end: the session written, then back to the menu, without the statistics screen (client's request of
     * 7/12/2026).
     */
    private void endSession() {
        screen = Screen.OVER;
        clearLevel();
        finishSession(true);
        gameContext.backToMenu(stats, this);
    }

    /**
     * Goes to the next screen.
     */
    void next() {
        if (screen != Screen.OVER) {
            closeScreen(screen == Screen.LEVEL ? END_PASSED : END_SPACE);
        }
        switch (screen) {
            case INSTRUCTION -> showLevel();
            case LEVEL -> showLevelEnd();
            case LEVEL_END -> {
                if (hasNextLevel()) {
                    showNextLevelPage();
                } else {
                    endSession();
                }
            }
            case NEXT_LEVEL -> {
                level = level.next();
                maze = FollowMaze.generate(level, version, levelSeed());
                showInstruction();
            }
            default -> {
            }
        }
    }

    // --- The gaze and the boy ---

    private void aim(final Event event) {
        final double x;
        final double y;
        if (event instanceof GazeEvent gaze) {
            if (gaze.getEventType() == GazeEvent.GAZE_EXITED) {
                leave();
                return;
            }
            x = gaze.getX();
            y = gaze.getY();
            recordSample(SessionRecorder.GAZE, x, y);
        } else if (event instanceof MouseEvent mouse) {
            if (mouse.getEventType() == MouseEvent.MOUSE_EXITED) {
                leave();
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
     * @return in pixels of the screen of 1280 × 720: how near the boy the gaze selects him (larger than him in the
     *   small boxes of level 3)
     */
    double boyReach() {
        return Math.max(maze.getBox() * 0.5, 60);
    }

    /**
     * The place looked at (or of the mouse), in pixels of the screen of 1280 × 720.
     */
    void aimAt(final double x, final double y) {
        aimX = x;
        aimY = y;
        aimed = true;
        if (screen != Screen.LEVEL || boySelected || pause > 0) {
            return;
        }
        final boolean on = Math.hypot(x - boyX, y - boyY) <= boyReach();
        if (on && !onBoy) {
            onBoy = true;
            boyEntered(x, y);
            if (!ring.isVisible()) {
                ring.show(boyX, boyY);
                ring.setProgress(progress());
            }
        } else if (!on && onBoy) {
            leave();
        }
    }

    /**
     * The gaze leaves the boy, or the screen: his fixation stops, and starts again from zero or keeps its progress, as
     * chosen in the settings.
     */
    private void leave() {
        aimed = false;
        if (onBoy) {
            onBoy = false;
            event("sortie_garcon", inputSource, "garcon", configuration.isMovingFixationKept()
                ? "fixation gardée : " + Math.round(fixation) + " ms" : "fixation reprise de zéro");
            if (!configuration.isMovingFixationKept()) {
                fixation = 0;
                ring.stop();
            }
        }
    }

    /**
     * One image of the loop: the fixation of the boy while he is looked at, then the boy following the gaze; the pauses
     * after a wrong key at the door and by the ruby. Nothing moves while the menu of the game is open.
     */
    void tick(final double seconds) {
        watchMenu();
        if (menuOpen || screen != Screen.LEVEL || seconds <= 0) {
            return;
        }
        if (!selectionPossible && !gameContext.isSelectionBlocked()) {
            selectionPossible = true;
            event("selection_possible", SessionRecorder.SYSTEM, "", "fin du délai avant sélection");
        }
        if (pause > 0) {
            waitPause(seconds);
        } else if (boySelected) {
            move(seconds);
        } else {
            fixate(seconds);
        }
    }

    /**
     * Fills the ring of the boy while he is looked at (not during the delay of the settings before a selection).
     */
    void fixate(final double seconds) {
        if (!onBoy || gameContext.isSelectionBlocked()) {
            return;
        }
        fixation += seconds * 1000;
        fixationTotal += seconds * 1000;
        ring.setProgress(progress());
        if (fixation >= configuration.getFixationLength()) {
            boyFixed();
        }
    }

    private double progress() {
        return Math.min(1, fixation / Math.max(1, configuration.getFixationLength()));
    }

    /**
     * The ring of the boy is full: he is selected and follows the gaze.
     */
    private void boyFixed() {
        onBoy = false;
        fixation = 0;
        ring.stop();
        boySelected = true;
        selections++;
        if (recording() && selectedAt < 0) {
            selectedAt = recorder.elapsed();
        }
        event("garcon_selectionne", inputSource, "garcon", selections > 1 ? "sélection " + selections : "");
        showBoyState();
    }

    /**
     * Moves the selected boy towards the gaze, at the speed of the settings; the walls (and the closed door) stop him,
     * and he slides along them. Then the keys he goes over, the door he touches, the ruby he reaches.
     */
    void move(final double seconds) {
        if (screen != Screen.LEVEL || !boySelected || !aimed || pause > 0 || seconds <= 0) {
            return;
        }
        final double dx = aimX - boyX;
        final double dy = aimY - boyY;
        final double length = Math.hypot(dx, dy);
        if (length < 1) {
            return;
        }
        final double step = Math.min(length, SPEED * Math.max(0.1, configuration.getAnimationSpeedRatio())
            * seconds);
        final double nextX = boyX + dx / length * step;
        final double nextY = boyY + dy / length * step;
        final double beforeX = boyX;
        final double beforeY = boyY;
        final double radius = boyRadius();
        final boolean free = maze.fits(nextX, nextY, radius, !doorOpen);
        if (free) {
            boyX = nextX;
            boyY = nextY;
        } else {
            // As far as he can go, up to the wall (so that he touches the door), then along it with the rest of the step
            final double reached = furthest(nextX, nextY, radius);
            boyX += (nextX - beforeX) * reached;
            boyY += (nextY - beforeY) * reached;
            final double restX = (nextX - beforeX) * (1 - reached);
            final double restY = (nextY - beforeY) * (1 - reached);
            if (Math.abs(restX) > 1e-6 && maze.fits(boyX + restX, boyY, radius, !doorOpen)) {
                boyX += restX;
            } else if (Math.abs(restY) > 1e-6 && maze.fits(boyX, boyY + restY, radius, !doorOpen)) {
                boyY += restY;
            }
        }
        distance += Math.hypot(boyX - beforeX, boyY - beforeY);
        wallContact(!free, seconds);
        placeBoy();
        checkKeys();
        checkDoor();
        checkRuby();
    }

    /**
     * @return the part of the way from the boy to a point he can go without touching a wall, from 0 to 1 (to a tenth of
     *   a pixel)
     */
    private double furthest(final double toX, final double toY, final double radius) {
        double low = 0;
        double high = 1;
        final double length = Math.hypot(toX - boyX, toY - boyY);
        while ((high - low) * length > 0.1) {
            final double middle = (low + high) / 2;
            if (maze.fits(boyX + (toX - boyX) * middle, boyY + (toY - boyY) * middle, radius, !doorOpen)) {
                low = middle;
            } else {
                high = middle;
            }
        }
        return low;
    }

    /**
     * @return in pixels of the screen of 1280 × 720: the radius of the boy against the walls, that of his disc with its
     *   outline (smaller since 2/12/2026: he passed only just through the paths)
     */
    double boyRadius() {
        return maze.getBox() * 0.3;
    }

    /**
     * Picks up the key the boy goes over (once when he comes on it); the key he carried goes back to its place.
     */
    private void checkKeys() {
        final double reach = maze.getBox() * 0.35;
        FollowMaze.Key under = null;
        for (final FollowMaze.Key key : keysInGame) {
            if (key.color() != carried && Math.hypot(boyX - maze.centerX(key.cell()), boyY - maze.centerY(key.cell()))
                <= reach) {
                under = key;
                break;
            }
        }
        final FollowKeyColor color = under == null ? null : under.color();
        if (color == null || color == keyUnderBoy) {
            keyUnderBoy = color;
            return;
        }
        keyUnderBoy = color;
        if (carried != null) {
            event("cle_rendue", SessionRecorder.SYSTEM, "cle_" + carried.getResultsName(),
                "échangée contre la clé " + color.getResultsName());
            keyNodes.get(carried).setVisible(true);
        }
        carried = color;
        keyNodes.get(color).setVisible(false);
        keysPickedUp.add(color);
        if (recording() && firstKeyAt < 0) {
            firstKeyAt = recorder.elapsed();
        }
        final boolean right = color == maze.getRightKey();
        event("cle_ramassee", inputSource, "cle_" + color.getResultsName(), right ? "bonne clé" : "mauvaise clé");
        if (!right) {
            wrongKeys++;
            mistake("mauvaise clé ramassée : " + color.getResultsName());
        }
        showBoyState();
    }

    /**
     * At the door: with the right key, it opens; with a wrong key, a mistake, the mark on the door, then the boy goes
     * back to the start.
     */
    private void checkDoor() {
        if (doorOpen || carried == null || maze.distanceToDoor(boyX, boyY) > boyRadius() + 3) {
            return;
        }
        if (carried == maze.getRightKey()) {
            doorOpen = true;
            if (recording()) {
                doorOpenAt = recorder.elapsed();
            }
            event("porte_ouverte", inputSource, "porte", "clé " + carried.getResultsName());
            carried = null;
            final int index = content.getChildren().indexOf(doorNode);
            doorNode = openedDoor();
            content.getChildren().set(index, doorNode);
            showBoyState();
            return;
        }
        wrongDoor++;
        event("porte_mauvaise_cle", inputSource, "porte", "clé " + carried.getResultsName());
        mistake("mauvaise clé à la porte : " + carried.getResultsName());
        wrongKeyMark = FollowDrawings.wrongKeyMark(maze.getBox() * 0.4);
        wrongKeyMark.setLayoutX(maze.getDoorX());
        wrongKeyMark.setLayoutY(maze.getDoorY());
        content.getChildren().add(wrongKeyMark);
        endWallContactIfAny();
        pause = WRONG_KEY_PAUSE;
        pauseForRuby = false;
    }

    /**
     * The ruby reached: one goal, a short pause by it, then the end of the level.
     */
    private void checkRuby() {
        if (!doorOpen || Math.hypot(boyX - maze.centerX(maze.getRuby()), boyY - maze.centerY(maze.getRuby()))
            > maze.getBox() * 0.35) {
            return;
        }
        if (recording()) {
            rubyAt = recorder.elapsed();
        }
        event("rubis_atteint", inputSource, "rubis", "");
        stats.incrementNumberOfGoalsReached();
        endWallContactIfAny();
        pause = RUBY_PAUSE;
        pauseForRuby = true;
    }

    /**
     * Counts a mistake, in the statistics and in the results.
     */
    private void mistake(final String detail) {
        mistakes++;
        stats.incrementNumberOfMistakes();
        event("erreur", SessionRecorder.SYSTEM, "", detail);
    }

    /**
     * The pause after a wrong key at the door, or by the ruby; then the boy goes back to the start, or the level ends.
     */
    void waitPause(final double seconds) {
        pause -= seconds * 1000;
        if (pause > 0) {
            return;
        }
        pause = 0;
        if (pauseForRuby) {
            closeScreen(END_SUCCEEDED);
            showLevelEnd();
            return;
        }
        // The wrong key is taken out of the game
        final FollowKeyColor wrong = carried;
        keysInGame.removeIf(key -> key.color() == wrong);
        carried = null;
        event("cle_retiree", SessionRecorder.SYSTEM, "cle_" + wrong.getResultsName(), "");
        content.getChildren().remove(wrongKeyMark);
        wrongKeyMark = null;
        returns++;
        backToStart();
        event("retour_depart", SessionRecorder.SYSTEM, "", "garçon à sélectionner de nouveau");
    }

    /**
     * Puts the boy back at the start, not selected, without key.
     */
    private void backToStart() {
        boySelected = false;
        onBoy = false;
        fixation = 0;
        keyUnderBoy = null;
        ring.stop();
        boyX = maze.centerX(maze.getStart());
        boyY = maze.centerY(maze.getStart());
        placeBoy();
        showBoyState();
    }

    /**
     * The gaze enters the boy during his fixation: the first look and the entries of the level.
     */
    private void boyEntered(final double x, final double y) {
        if (!recording()) {
            return;
        }
        if (firstLook < 0) {
            firstLook = recorder.elapsed();
        }
        boyEntries++;
        recorder.event("entree_garcon", inputSource, "garcon", x, y, gameContext.isSelectionBlocked()
            ? "pendant le délai avant sélection" : "");
    }

    private void wallContact(final boolean touching, final double seconds) {
        if (touching) {
            wallTime += seconds * 1000;
            if (!againstWall) {
                againstWall = true;
                wallContacts++;
                event("debut_contact_mur", SessionRecorder.SYSTEM, "mur", "");
            }
        } else if (againstWall) {
            endWallContact();
        }
    }

    private void endWallContactIfAny() {
        if (againstWall) {
            endWallContact();
        }
    }

    private void endWallContact() {
        againstWall = false;
        event("fin_contact_mur", SessionRecorder.SYSTEM, "mur", "");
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
     * Stops the fixation and the boy of the level left.
     */
    private void clearLevel() {
        boySelected = false;
        onBoy = false;
        fixation = 0;
        pause = 0;
        if (ring != null) {
            ring.stop();
        }
    }

    @Override
    public void dispose() {
        // Left before the end (menu Esc): the screen shown and the session are written, marked as interrupted
        closeScreen("interrompu");
        finishSession(false);
        screen = Screen.OVER;
        clearLevel();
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

    // --- The drawings of the level ---

    /**
     * @return the floor of the maze, the square of the start and the walls
     */
    private List<Node> mazeNodes() {
        final double box = maze.getBox();
        final double half = maze.getWallThickness() / 2;
        final Rectangle floor = new Rectangle(maze.getLeft(), maze.getTop(), maze.getColumns() * box,
            maze.getLines() * box);
        floor.setFill(floorColor);
        final FollowMaze.Cell start = maze.getStart();
        final Rectangle startSquare = new Rectangle(maze.getLeft() + start.column() * box + half,
            maze.getTop() + start.line() * box + half, box - 2 * half, box - 2 * half);
        startSquare.setArcWidth(12);
        startSquare.setArcHeight(12);
        startSquare.setFill(dark ? DARK_START : LIGHT_START);
        final Group walls = new Group();
        final Color wallColor = dark ? DARK_WALL : LIGHT_WALL;
        for (final double[] wall : maze.getWalls()) {
            // Drawn as lines with round ends along the middle of each wall
            final boolean vertical = wall[3] > wall[2];
            final Line line = vertical
                ? new Line(wall[0] + half, wall[1] + half, wall[0] + half, wall[1] + wall[3] - half)
                : new Line(wall[0] + half, wall[1] + half, wall[0] + wall[2] - half, wall[1] + half);
            line.setStroke(wallColor);
            line.setStrokeWidth(maze.getWallThickness());
            line.setStrokeLineCap(StrokeLineCap.ROUND);
            walls.getChildren().add(line);
        }
        return List.of(floor, startSquare, walls);
    }

    private Node closedDoor() {
        final double[] door = maze.getDoor();
        final Group node = FollowDrawings.door(door[2], door[3], maze.getRightKey().getColor(), ink, floorColor);
        node.setLayoutX(door[0]);
        node.setLayoutY(door[1]);
        return node;
    }

    private Node openedDoor() {
        final double[] door = maze.getDoor();
        final Rectangle node = FollowDrawings.openDoor(door[2], door[3], maze.getRightKey().getColor());
        node.setLayoutX(door[0]);
        node.setLayoutY(door[1]);
        return node;
    }

    /**
     * @return the boy with his discs: light with the track of the ring while he waits to be selected, ringed with the
     *   accent once selected; and the key he carries, next to him
     */
    private Group boyNode(final double box) {
        final double radius = box * 0.27;
        final double width = Math.max(5, box * 0.07);
        waitingDisc = new Circle(0, 0, radius, dark ? DARK_BACKGROUND : Color.WHITE);
        waitingDisc.setStroke(dark ? DARK_TRACK : LIGHT_TRACK);
        waitingDisc.setStrokeWidth(width);
        selectedDisc = new Circle(0, 0, radius, dark ? DARK_BACKGROUND : Color.WHITE);
        selectedDisc.setStroke(accent);
        selectedDisc.setStrokeWidth(width);
        carriedNode = new Group();
        final Group figure = FollowDrawings.boy(box * 0.48, ink);
        return new Group(waitingDisc, selectedDisc, figure, carriedNode);
    }

    /**
     * Shows whether the boy is selected, and the key he carries.
     */
    private void showBoyState() {
        if (boyNode == null) {
            return;
        }
        waitingDisc.setVisible(!boySelected);
        selectedDisc.setVisible(boySelected);
        final Node figure = boyNode.getChildren().get(2);
        final double box = maze.getBox();
        figure.setLayoutX(carried == null ? 0 : -box * 0.05);
        carriedNode.getChildren().clear();
        if (carried != null) {
            final Group key = FollowDrawings.key(box * 0.28, carried.getColor(), ink, floorColor);
            key.setLayoutX(box * 0.14);
            key.setLayoutY(box * 0.1);
            carriedNode.getChildren().add(key);
        }
    }

    private void placeBoy() {
        boyNode.setLayoutX(boyX);
        boyNode.setLayoutY(boyY);
    }

    private String levelText() {
        return translator.translate("FollowLevelLabel").replace("{0}", String.valueOf(level.getNumber()));
    }

    /**
     * @return whether the game pauses, after a wrong key at the door or by the ruby
     */
    boolean isPaused() {
        return pause > 0;
    }

    /**
     * @return the keys still in the game, for the tests
     */
    List<FollowMaze.Key> getKeysInGame() {
        return List.copyOf(keysInGame);
    }
}
