package net.gazeplay.games.training;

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
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.transform.Scale;
import lombok.Getter;
import net.gazeplay.GameLifeCycle;
import net.gazeplay.IGameContext;
import net.gazeplay.MenuSetting;
import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.gaze.devicemanager.GazeEvent;
import net.gazeplay.commons.ui.Translator;
import net.gazeplay.commons.utils.stats.Stats;
import net.gazeplay.components.CssUtil;
import net.gazeplay.components.FixationRing;
import net.gazeplay.components.GameStyle;

import lombok.extern.slf4j.Slf4j;
import net.gazeplay.commons.gaze.EyeTracker;
import net.gazeplay.commons.utils.games.GazePlayDirectories;
import net.gazeplay.commons.utils.games.MenuUtils;
import net.gazeplay.games.session.SessionFolder;
import net.gazeplay.games.session.SessionRecorder;
import net.gazeplay.games.session.SessionResultsWriter;
import net.gazeplay.games.session.TouchButtons;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;

/**
 * "Entraînement" (name code Training), the first game of GazePlayEmmanuel (decisions of the maintainer of 1/12/2026,
 * mockups validated the same day): it teaches elderly people to use the eye tracker, in three steps.
 * <ol>
 * <li>Look at the key in the middle of the screen until its ring is full.</li>
 * <li>Select the key at the start of a straight corridor (the same fixation), then bring it with the gaze to the lock
 * at the other end.</li>
 * <li>The same, in a corridor cut by a wall: the key goes round it by a passage below.</li>
 * </ol>
 * Each step comes after its instruction and ends with "Bravo, vous avez terminé l'étape x"; after step 3, "Bravo, vous
 * avez terminé tout l'entraînement", then back to the menu (no statistics screen since 7/12/2026, client's request).
 * Only the examiner goes from a screen to the next, with Space or the arrow at the bottom right of every screen but the
 * steps, also to pass a step (Space only); the gear at the bottom left of every screen opens the menu of the game, as
 * Esc ({@link TouchButtons}, 7/12/2026, for a tablet without keyboard; they replace "Appuyez sur [Espace] pour
 * continuer" of 4/12/2026).
 * When the gaze leaves the key during its fixation, the ring starts again from zero or keeps its progress, as chosen in
 * the settings ("Si le regard quitte la cible", MOVING_FIXATION_KEPT). No mistake, no time limit, no voice. Everything is drawn on a screen of 1280 × 720 pixels,
 * scaled to the game area; the instructions are those of the client (7/12/2026).
 * <p>
 * Each session writes its results as GazePlay Eval did (decision of the maintainer of 1/12/2026, see
 * {@link SessionResultsWriter}), in Documents\GazePlay_Emmanuel\resultats\&lt;day&gt;\&lt;day&gt;_&lt;time&gt;_Entrainement\: one
 * row per screen with the measures of the steps ({@link #MEASURES}), every event, every position of the gaze (or of the
 * mouse, with the mouse alone) with the position of the key, and the heatmap of each screen. A session left before its
 * end is written too, marked as interrupted.
 */
@Slf4j
public class Training implements GameLifeCycle {

    /**
     * The screens of the game, in their order for each step: the instruction, the step itself, its end; then, after the
     * end of step 3, the end of the whole training.
     */
    enum Screen { INSTRUCTION, STEP, STEP_END, FINAL, OVER }

    static final double WIDTH = 1280;
    static final double HEIGHT = 720;

    /**
     * The room of an instruction: from its top to above the touch buttons (at 644), and its width.
     */
    static final double INSTRUCTION_TOP = 40;
    static final double INSTRUCTION_BOTTOM = 630;
    static final double INSTRUCTION_WIDTH = 1120;
    /**
     * The size of the text of an instruction, before it is made smaller to fit (as in Suivre le chemin).
     */
    static final double INSTRUCTION_TEXT_SIZE = 40;
    static final int STEPS = 3;

    /**
     * In pixels of the screen of 1280 × 720 per second, at the speed ratio 1 of the settings: the speed of the key that
     * follows the gaze.
     */
    static final double SPEED = 300;
    /**
     * In pixels of the screen of 1280 × 720: the radius of the key against the walls once selected (its white disc is 60),
     * how near the lock it must come, and where the gaze selects it.
     */
    static final double KEY_RADIUS = 50;
    static final double LOCK_REACH = 60;
    static final double KEY_REACH_STEP_1 = 150;
    static final double KEY_REACH = 75;

    /**
     * The name of the game in the results, and in the name of the folder of a session.
     */
    static final String RESULTS_NAME = "Entraînement";
    static final String FOLDER_NAME = "Entrainement";

    /**
     * The types of the screens in the results.
     */
    static final String INSTRUCTION_TYPE = "consigne";
    static final String STEP_TYPE = "etape";
    static final String STEP_END_TYPE = "fin_etape";
    static final String FINAL_TYPE = "fin";

    /**
     * Why a screen ended, in the results.
     */
    static final String END_SUCCEEDED = "réussie";
    static final String END_SPACE = "espace";
    static final String END_PASSED = "passée par l'examinateur";
    static final String END_BUTTON = "bouton";

    /**
     * The measures of the screens, columns of resultats.csv after the common ones; the times in milliseconds from the
     * start of the screen, the distance in pixels of the screen of 1280 × 720.
     */
    static final String SAMPLES = "Échantillons";
    static final String FIRST_LOOK = "Premier regard sur la clé (ms)";
    static final String KEY_ENTRIES = "Entrées sur la clé";
    static final String FIXATION_TIME = "Temps de fixation de la clé (ms)";
    static final String KEY_SELECTED = "Clé sélectionnée (ms)";
    static final String KEY_AT_LOCK = "Clé à la serrure (ms)";
    static final String MOVE_TIME = "Durée du déplacement (ms)";
    static final String DISTANCE = "Distance parcourue par la clé (px)";
    static final String WALL_CONTACTS = "Contacts avec les murs";
    static final String WALL_TIME = "Temps contre les murs (ms)";
    static final List<String> MEASURES = List.of(SAMPLES, FIRST_LOOK, KEY_ENTRIES, FIXATION_TIME, KEY_SELECTED,
        KEY_AT_LOCK, MOVE_TIME, DISTANCE, WALL_CONTACTS, WALL_TIME);

    /**
     * The colors of the mockups, in the light and the dark themes of the games: the background of the text screens and
     * of the walls, the floor, the ink, the key (amber in both) and the lock (the blue of the accent).
     */
    private static final Color LIGHT_BACKGROUND = Color.web("#F6F3EC");
    private static final Color LIGHT_WALL = Color.web("#3A4656");
    private static final Color LIGHT_FLOOR = Color.web("#F6F3EC");
    private static final Color LIGHT_INK = Color.web("#1B2230");
    private static final Color LIGHT_SOFT_INK = Color.web("#4A5262");
    private static final Color LIGHT_ACCENT = Color.web("#1F5FAF");
    private static final Color LIGHT_DOT = Color.web("#C9C3B6");
    private static final Color DARK_BACKGROUND = Color.web("#10151D");
    private static final Color DARK_WALL = Color.web("#10151D");
    private static final Color DARK_FLOOR = Color.web("#2B3442");
    private static final Color DARK_INK = Color.web("#F6F3EC");
    private static final Color DARK_SOFT_INK = Color.web("#C4C9D4");
    private static final Color DARK_ACCENT = Color.web("#5B9BF0");
    private static final Color DARK_DOT = Color.web("#4A5468");
    private static final Color KEY_COLOR = Color.web("#F2B233");

    private final IGameContext gameContext;
    private final Configuration configuration;
    private final Translator translator;
    private final Stats stats;

    @Getter
    private Screen screen = Screen.OVER;
    /**
     * The current step, from 1 to 3.
     */
    @Getter
    private int step;
    /**
     * Steps 2 and 3: whether the key is selected and follows the gaze.
     */
    @Getter
    private boolean keySelected;
    @Getter
    private double keyX;
    @Getter
    private double keyY;
    private double aimX;
    private double aimY;
    private boolean aimed;
    private boolean onKey;
    /**
     * In milliseconds: how long the key has been looked at, for its fixation.
     */
    @Getter
    private double fixation;
    @Getter
    private TrainingMap map;

    private boolean dark;
    private Color ink;
    private Color softInk;
    private Color accent;
    private Color dot;

    private Rectangle background;
    private Group stage;
    private Group content;
    private Group keyNode;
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
    // The measures of the current step
    private long firstLook;
    private int keyEntries;
    private double fixationTotal;
    private long selectedAt;
    private long lockAt;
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

    Training(final IGameContext gameContext, final Stats stats) {
        this.gameContext = gameContext;
        this.configuration = gameContext.getConfiguration();
        this.translator = gameContext.getTranslator();
        this.stats = stats;
    }

    @Override
    public void launch() {
        dispose();
        dark = CssUtil.isDarkTheme(configuration);
        ink = dark ? DARK_INK : LIGHT_INK;
        softInk = dark ? DARK_SOFT_INK : LIGHT_SOFT_INK;
        accent = dark ? DARK_ACCENT : LIGHT_ACCENT;
        dot = dark ? DARK_DOT : LIGHT_DOT;

        final Dimension2D dimension = gameContext.getGamePanelDimensionProvider().getDimension2D();
        background = new Rectangle(0, 0, dimension.getWidth(), dimension.getHeight());
        background.setMouseTransparent(true);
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
        // Scaled from its top left corner (setScaleX scales around the middle of what the group holds)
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
        step = 1;
        showInstruction();
    }

    /**
     * Starts recording the session: its settings, and its folder of results.
     */
    private void startSession(final Dimension2D dimension) {
        final EyeTracker input = EyeTracker.fromConfigValue(configuration.getEyeTracker());
        // The gaze only with the eye tracker, the mouse only with the mouse (maintainer's decision of 1/12/2026)
        inputSource = input.usesGaze() ? SessionRecorder.GAZE : SessionRecorder.MOUSE;
        recorder = new SessionRecorder(RESULTS_NAME, System::currentTimeMillis);
        final var context = recorder.getContext();
        context.put("nomCode", "Training");
        context.put("application", MenuUtils.versionText());
        context.put("modeEntree", input.name());
        context.put("sourceEnregistree", inputSource);
        context.put("dureeFixationMs", configuration.getFixationLength());
        context.put("delaiAvantSelectionMs", configuration.getGameStartDelay());
        context.put("fixationGardeeSiRegardQuitteCle", configuration.isMovingFixationKept());
        context.put("rapportVitesse", configuration.getAnimationSpeedRatio());
        context.put("vitesseCleBasePxParSeconde", SPEED);
        context.put("ecranDeReference", (int) WIDTH + "x" + (int) HEIGHT);
        context.put("largeurZoneJeu", Math.round(dimension.getWidth()));
        context.put("hauteurZoneJeu", Math.round(dimension.getHeight()));
        context.put("echelle", scale);
        context.put("theme", dark ? "sombre" : "clair");
        final LocalDateTime start = LocalDateTime.ofInstant(Instant.ofEpochMilli(recorder.getStartTime()),
            ZoneId.systemDefault());
        try {
            sessionFolder = new SessionFolder(GazePlayDirectories.getResultsFolder().toPath(), start, FOLDER_NAME);
            context.put("dossierResultats", sessionFolder.getFolder().toAbsolutePath().toString());
            log.info("Session of Entraînement started, results in {}", sessionFolder.getFolder());
        } catch (IOException e) {
            log.error("Cannot create the folder of the results of Entraînement", e);
            sessionFolder = null;
        }
    }

    /**
     * Starts the record of a screen.
     */
    private void beginScreen(final String type) {
        if (recorder == null || recorder.isFinished()) {
            return;
        }
        recorder.beginScreen(type, type.equals(FINAL_TYPE) ? 0 : step);
        firstLook = -1;
        keyEntries = 0;
        fixationTotal = 0;
        selectedAt = -1;
        lockAt = -1;
        distance = 0;
        wallContacts = 0;
        againstWall = false;
        wallTime = 0;
        selectionPossible = false;
    }

    /**
     * Ends the record of the current screen: its measures (those of the key for a step), its heatmap, taken now, before
     * the next screen replaces it, and why it ended.
     */
    private void closeScreen(final String reason) {
        if (recorder == null || recorder.isFinished()) {
            return;
        }
        final SessionRecorder.ScreenRecord record = recorder.getCurrentScreen();
        if (record == null || record.getEnd() >= 0) {
            return;
        }
        final List<SessionRecorder.Sample> samples = recorder.samplesOf(record.getScreen());
        record.measure(SAMPLES, samples.size());
        if (record.getType().equals(STEP_TYPE)) {
            if (againstWall) {
                endWallContact();
            }
            record.measure(FIRST_LOOK, firstLook >= 0 ? firstLook - record.getStart() : "");
            record.measure(KEY_ENTRIES, keyEntries);
            record.measure(FIXATION_TIME, Math.round(fixationTotal));
            record.measure(KEY_SELECTED, selectedAt >= 0 ? selectedAt - record.getStart() : "");
            if (step > 1) {
                record.measure(KEY_AT_LOCK, lockAt >= 0 ? lockAt - record.getStart() : "");
                record.measure(MOVE_TIME, lockAt >= 0 && selectedAt >= 0 ? lockAt - selectedAt : "");
                record.measure(DISTANCE, Math.round(distance));
                record.measure(WALL_CONTACTS, wallContacts);
                record.measure(WALL_TIME, Math.round(wallTime));
            }
        }
        if (sessionFolder != null && stage != null) {
            sessionFolder.saveHeatmaps(gameContext.getRoot().snapshot(null, null), samples,
                String.format("ecran-%02d-%s%s", record.getScreen(), record.getType(),
                    record.getStep() > 0 ? "-" + record.getStep() : ""),
                configuration, scale, stage.getLayoutX(), stage.getLayoutY());
        }
        recorder.endScreen(reason);
    }

    /**
     * Ends the session and writes its results, once.
     *
     * @param completed false when the game is left before the end of the training
     */
    private void finishSession(final boolean completed) {
        if (recorder == null || recorder.isFinished()) {
            return;
        }
        recorder.finish(completed);
        if (sessionFolder == null) {
            return;
        }
        sessionFolder.close();
        try {
            SessionResultsWriter.write(recorder, MEASURES, sessionFolder.getFolder());
            log.info("Results of Entraînement written in {}", sessionFolder.getFolder());
        } catch (IOException e) {
            log.error("Cannot write the results of Entraînement in {}", sessionFolder.getFolder(), e);
        }
    }

    /**
     * @return what is under a position of the screen of 1280 × 720: the key, the lock, the corridor or a wall during a
     *   step; "-" elsewhere
     */
    private String targetAt(final double x, final double y) {
        if (screen != Screen.STEP) {
            return "-";
        }
        if (Math.hypot(x - keyX, y - keyY) <= (step == 1 ? KEY_REACH_STEP_1 : KEY_REACH)) {
            return "cle";
        }
        if (map == null) {
            return "-";
        }
        if (Math.hypot(x - map.getLockX(), y - map.getLockY()) <= LOCK_REACH) {
            return "serrure";
        }
        return map.isFloor((int) Math.floor(y / TrainingMap.BOX), (int) Math.floor(x / TrainingMap.BOX))
            ? "couloir" : "mur";
    }

    /**
     * Records a position of the gaze or of the mouse (not while the menu of the game is open), with the key during a
     * step.
     */
    private void recordSample(final String source, final double x, final double y) {
        if (recorder == null || recorder.isFinished() || menuOpen || !source.equals(inputSource)) {
            return;
        }
        final boolean onStep = screen == Screen.STEP;
        recorder.sample(recorder.elapsed(), source, x, y, targetAt(x, y), onStep ? keyX : null, onStep ? keyY : null);
    }

    /**
     * The menu of the game (Esc): the length of the fixations, what happens when the gaze leaves the key, the speed of
     * the key and the ring.
     */
    @Override
    public Set<MenuSetting> menuSettings() {
        return MenuSetting.fixationWithOwnRing(MenuSetting.ANIMATION_SPEED, MenuSetting.MOVING_FIXATION);
    }

    // --- The screens ---

    /**
     * The instruction of the current step (the texts of the client of 7/12/2026).
     */
    void showInstruction() {
        screen = Screen.INSTRUCTION;
        clearStep();
        beginScreen(INSTRUCTION_TYPE);
        background.setFill(dark ? DARK_BACKGROUND : LIGHT_BACKGROUND);
        final Group progress = progress(step, true);
        final Group picture = instructionPicture();
        // The texts of the client (7/12/2026), all in one style, the first sentence as the others (maintainer's
        // request, as in Suivre le chemin): made smaller only when the screen would go below the top of
        // the touch buttons
        final String instruction = translator.translate("TrainingInstructionTitle" + step)
            + '\n' + translator.translate("TrainingInstructionText" + step);
        double size = INSTRUCTION_TEXT_SIZE;
        double gap = 36;
        Text text;
        while (true) {
            text = text(instruction, size, false, ink);
            text.setWrappingWidth(INSTRUCTION_WIDTH);
            final double height = progress.getLayoutBounds().getHeight() + picture.getLayoutBounds().getHeight()
                + text.getLayoutBounds().getHeight() + 2 * gap;
            if (height <= INSTRUCTION_BOTTOM - INSTRUCTION_TOP || size <= 26) {
                break;
            }
            size -= 2;
            gap = Math.max(20, gap - 4);
        }
        stack(INSTRUCTION_TOP, INSTRUCTION_BOTTOM, gap, progress, picture, text);
        content.getChildren().setAll(progress, picture, text);
        showButtons(true);
    }

    /**
     * The step itself: the key in the middle (step 1), or the corridor with the key and the lock (steps 2 and 3).
     */
    void showStep() {
        screen = Screen.STEP;
        clearStep();
        beginScreen(STEP_TYPE);
        stats.incrementNumberOfGoalsToReach();
        if (step == 1) {
            map = null;
            background.setFill(dark ? DARK_BACKGROUND : LIGHT_BACKGROUND);
            keyX = WIDTH / 2;
            keyY = HEIGHT / 2;
            keyNode = key(2, dark);
            ring.setSize(KEY_REACH_STEP_1 * 2);
            content.getChildren().setAll(keyNode);
        } else {
            map = step == 2 ? TrainingMap.straight() : TrainingMap.detour();
            background.setFill(dark ? DARK_WALL : LIGHT_WALL);
            keyX = map.getStartX();
            keyY = map.getStartY();
            keyNode = key(1, dark);
            ring.setSize(KEY_REACH * 2);
            content.getChildren().setAll(floor(map), lock(map.getLockX(), map.getLockY()), keyNode);
        }
        placeKey();
        content.getChildren().add(stepLabel());
        showButtons(false);
        // Nothing can be selected for the delay of the settings (the game area is disabled meanwhile)
        gameContext.onGameStarted();
        stats.notifyNewRoundReady();
    }

    /**
     * "Bravo, vous avez terminé l'étape x."
     */
    void showStepEnd() {
        screen = Screen.STEP_END;
        clearStep();
        beginScreen(STEP_END_TYPE);
        background.setFill(dark ? DARK_BACKGROUND : LIGHT_BACKGROUND);
        final Group check = check(150);
        final Text bravo = text(translator.translate("TrainingBravo"), 80, true, ink);
        final Text done = text(translator.translate("TrainingStepDone").replace("{0}", String.valueOf(step)), 46,
            false, softInk);
        final Group progress = progress(step, false);
        stack(150, 40, check, bravo, done, progress);
        content.getChildren().setAll(check, bravo, done, progress);
        showButtons(true);
    }

    /**
     * "Bravo, vous avez terminé tout l'entraînement."
     */
    void showFinal() {
        screen = Screen.FINAL;
        clearStep();
        beginScreen(FINAL_TYPE);
        background.setFill(dark ? DARK_BACKGROUND : LIGHT_BACKGROUND);
        final Group checks = new Group();
        for (int i = 0; i < STEPS; i++) {
            final Group check = check(96);
            check.setLayoutX(i * 118);
            checks.getChildren().add(check);
        }
        final Text bravo = text(translator.translate("TrainingBravo"), 80, true, ink);
        final Text done = text(translator.translate("TrainingAllDone"), 46, false, softInk);
        stack(170, 40, checks, bravo, done);
        content.getChildren().setAll(checks, bravo, done);
        showButtons(true);
    }

    /**
     * Space, for the examiner only: the next screen, also during a step (it is then passed). Ignored while the menu of
     * the game is open (the keyboard then goes to the menu).
     */
    private void onKey(final KeyEvent event) {
        if (event.getCode() != KeyCode.SPACE || Stats.isConfigMenuOpen()) {
            return;
        }
        event.consume();
        if (recorder != null && !recorder.isFinished() && screen != Screen.OVER) {
            recorder.event("touche", SessionRecorder.KEYBOARD, "espace", null, null,
                screen == Screen.STEP ? "étape passée" : "écran suivant");
        }
        next();
    }

    /**
     * The arrow at the bottom right (finger or mouse): the next screen, as Space out of the steps.
     */
    void nextByButton() {
        if (Stats.isConfigMenuOpen() || screen == Screen.STEP || screen == Screen.OVER) {
            return;
        }
        if (recorder != null && !recorder.isFinished()) {
            recorder.event("bouton", SessionRecorder.BUTTON, "fleche", null, null, "écran suivant");
        }
        closeScreen(END_BUTTON);
        next();
    }

    /**
     * The gear at the bottom left (finger or mouse): opens the menu of the game, as Esc.
     */
    void openMenuByButton() {
        if (recorder != null && !recorder.isFinished()) {
            recorder.event("bouton", SessionRecorder.BUTTON, "engrenage", null, null, "menu de la partie");
        }
        gameContext.openGameMenu();
    }

    /**
     * Shows the gear, and the arrow on the screens out of the steps.
     */
    private void showButtons(final boolean withNext) {
        buttons.getChildren().setAll(TouchButtons.gear(accent, this::openMenuByButton));
        if (withNext) {
            buttons.getChildren().add(TouchButtons.next(accent, this::nextByButton));
        }
    }

    /**
     * Goes to the next screen.
     */
    void next() {
        if (screen != Screen.OVER) {
            closeScreen(screen == Screen.STEP ? END_PASSED : END_SPACE);
        }
        switch (screen) {
            case INSTRUCTION -> showStep();
            case STEP -> showStepEnd();
            case STEP_END -> {
                if (step < STEPS) {
                    step++;
                    showInstruction();
                } else {
                    showFinal();
                }
            }
            case FINAL -> {
                screen = Screen.OVER;
                clearStep();
                finishSession(true);
                // Back to the menu, without the statistics screen (client's request of 7/12/2026)
                gameContext.backToMenu(stats, this);
            }
            default -> {
            }
        }
    }

    // --- The gaze and the key ---

    /**
     * Where the gaze (or the mouse) is: on the key, its fixation starts (and stops when it leaves); once the key is
     * selected, it goes there.
     */
    private void aim(final Event event) {
        double x;
        double y;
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
     * The place looked at (or of the mouse), in pixels of the screen of 1280 × 720.
     */
    void aimAt(final double x, final double y) {
        aimX = x;
        aimY = y;
        aimed = true;
        if (screen != Screen.STEP || keySelected) {
            return;
        }
        final double reach = step == 1 ? KEY_REACH_STEP_1 : KEY_REACH;
        final boolean on = Math.hypot(x - keyX, y - keyY) <= reach;
        if (on && !onKey) {
            onKey = true;
            keyEntered(x, y);
            if (!ring.isVisible()) {
                ring.show(keyX, keyY);
                ring.setProgress(progress());
            }
        } else if (!on && onKey) {
            leave();
        }
    }

    /**
     * The gaze leaves the key, or the screen: its fixation stops, and starts again from zero or keeps its progress, as
     * chosen in the settings.
     */
    private void leave() {
        aimed = false;
        if (onKey) {
            onKey = false;
            if (recorder != null && !recorder.isFinished()) {
                recorder.event("sortie_cle", inputSource, "cle", null, null,
                    configuration.isMovingFixationKept() ? "fixation gardée : " + Math.round(fixation) + " ms"
                        : "fixation reprise de zéro");
            }
            if (!configuration.isMovingFixationKept()) {
                fixation = 0;
                ring.stop();
            }
        }
    }

    /**
     * One image of the loop: the fixation of the key while it is looked at, then the key following the gaze. Nothing
     * moves while the menu of the game is open.
     */
    void tick(final double seconds) {
        watchMenu();
        if (menuOpen || screen != Screen.STEP || seconds <= 0) {
            return;
        }
        if (!selectionPossible && !gameContext.isSelectionBlocked()) {
            selectionPossible = true;
            if (recorder != null && !recorder.isFinished()) {
                recorder.event("selection_possible", SessionRecorder.SYSTEM, "", null, null,
                    "fin du délai avant sélection");
            }
        }
        if (keySelected) {
            move(seconds);
        } else {
            fixate(seconds);
        }
    }

    /**
     * Fills the ring of the key while it is looked at (not during the delay of the settings before a selection).
     */
    void fixate(final double seconds) {
        if (!onKey || gameContext.isSelectionBlocked()) {
            return;
        }
        fixation += seconds * 1000;
        fixationTotal += seconds * 1000;
        ring.setProgress(progress());
        if (fixation >= configuration.getFixationLength()) {
            keyFixed();
        }
    }

    /**
     * @return how much of the fixation is done, from 0 to 1
     */
    private double progress() {
        return Math.min(1, fixation / Math.max(1, configuration.getFixationLength()));
    }

    /**
     * The ring of the key is full: the end of step 1; at steps 2 and 3, the key is selected and follows the gaze.
     */
    private void keyFixed() {
        onKey = false;
        fixation = 0;
        ring.stop();
        if (screen != Screen.STEP) {
            return;
        }
        if (recorder != null && !recorder.isFinished()) {
            selectedAt = recorder.elapsed();
            recorder.event("cle_selectionnee", inputSource, "cle", keyX, keyY, "");
        }
        if (step == 1) {
            stepDone();
            return;
        }
        keySelected = true;
        final int index = content.getChildren().indexOf(keyNode);
        keyNode = selectedKey(dark);
        content.getChildren().set(index, keyNode);
        placeKey();
    }

    /**
     * Moves the selected key towards the gaze, at the speed of the settings; the walls stop it, and it slides along them.
     */
    void move(final double seconds) {
        if (screen != Screen.STEP || !keySelected || !aimed || map == null || seconds <= 0) {
            return;
        }
        final double dx = aimX - keyX;
        final double dy = aimY - keyY;
        final double distance = Math.hypot(dx, dy);
        if (distance < 1) {
            return;
        }
        final double length = Math.min(distance, SPEED * Math.max(0.1, configuration.getAnimationSpeedRatio())
            * seconds);
        final double nextX = keyX + dx / distance * length;
        final double nextY = keyY + dy / distance * length;
        final double beforeX = keyX;
        final double beforeY = keyY;
        final boolean free = map.fits(nextX, nextY, KEY_RADIUS);
        if (free) {
            keyX = nextX;
            keyY = nextY;
        } else if (map.fits(nextX, keyY, KEY_RADIUS)) {
            keyX = nextX;
        } else if (map.fits(keyX, nextY, KEY_RADIUS)) {
            keyY = nextY;
        }
        this.distance += Math.hypot(keyX - beforeX, keyY - beforeY);
        wallContact(!free, seconds);
        placeKey();
        if (Math.hypot(keyX - map.getLockX(), keyY - map.getLockY()) <= LOCK_REACH) {
            if (recorder != null && !recorder.isFinished()) {
                lockAt = recorder.elapsed();
                recorder.event("cle_serrure", inputSource, "serrure", keyX, keyY, "");
            }
            stepDone();
        }
    }

    /**
     * The step is done: one goal reached, then its end.
     */
    private void stepDone() {
        stats.incrementNumberOfGoalsReached();
        closeScreen(END_SUCCEEDED);
        showStepEnd();
    }

    /**
     * The gaze enters the key during its fixation: the first look and the entries of the step.
     */
    private void keyEntered(final double x, final double y) {
        if (recorder == null || recorder.isFinished()) {
            return;
        }
        if (firstLook < 0) {
            firstLook = recorder.elapsed();
        }
        keyEntries++;
        recorder.event("entree_cle", inputSource, "cle", x, y, gameContext.isSelectionBlocked()
            ? "pendant le délai avant sélection" : "");
    }

    /**
     * Follows the contacts of the key with the walls: their number, their time, and an event at the start and at the end
     * of each.
     */
    private void wallContact(final boolean touching, final double seconds) {
        if (touching) {
            wallTime += seconds * 1000;
            if (!againstWall) {
                againstWall = true;
                wallContacts++;
                if (recorder != null && !recorder.isFinished()) {
                    recorder.event("debut_contact_mur", SessionRecorder.SYSTEM, "mur", keyX, keyY, "");
                }
            }
        } else if (againstWall) {
            endWallContact();
        }
    }

    private void endWallContact() {
        againstWall = false;
        if (recorder != null && !recorder.isFinished()) {
            recorder.event("fin_contact_mur", SessionRecorder.SYSTEM, "mur", keyX, keyY, "");
        }
    }

    /**
     * Records the opening and the closing of the menu of the game (the positions are not recorded meanwhile).
     */
    private void watchMenu() {
        final boolean open = Stats.isConfigMenuOpen();
        if (open == menuOpen) {
            return;
        }
        menuOpen = open;
        if (recorder != null && !recorder.isFinished()) {
            recorder.event(open ? "menu_ouvert" : "menu_ferme", SessionRecorder.SYSTEM, "", null, null, "");
        }
    }

    /**
     * Stops the fixation and the key of the step left.
     */
    private void clearStep() {
        keySelected = false;
        onKey = false;
        fixation = 0;
        if (ring != null) {
            ring.stop();
        }
    }

    private void placeKey() {
        keyNode.setLayoutX(keyX);
        keyNode.setLayoutY(keyY);
    }

    @Override
    public void dispose() {
        // Left before the end (menu Esc): the screen shown and the session are written, marked as interrupted
        closeScreen("interrompu");
        finishSession(false);
        screen = Screen.OVER;
        clearStep();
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

    // --- The drawings (mockups of 1/12/2026) ---

    /**
     * @return the key, centered on its origin: 120 × 60 pixels times the scale given
     */
    static Group key(final double scale, final boolean dark) {
        final Color outline = dark ? DARK_INK : LIGHT_INK;
        final Color hole = dark ? DARK_FLOOR : Color.WHITE;
        final Circle bow = new Circle(-38, 0, 16, KEY_COLOR);
        final Circle eye = new Circle(-38, 0, 6, hole);
        final Rectangle shaft = new Rectangle(-24, -5, 74, 10);
        shaft.setArcWidth(6);
        shaft.setArcHeight(6);
        final Rectangle tooth1 = new Rectangle(28, 3, 8, 14);
        final Rectangle tooth2 = new Rectangle(42, 3, 8, 10);
        for (final javafx.scene.shape.Shape shape : new javafx.scene.shape.Shape[]{bow, shaft, tooth1, tooth2}) {
            shape.setFill(KEY_COLOR);
            shape.setStroke(outline);
            shape.setStrokeWidth(4);
        }
        eye.setStroke(outline);
        eye.setStrokeWidth(3);
        final Group key = new Group(tooth1, tooth2, shaft, bow, eye);
        key.setScaleX(scale);
        key.setScaleY(scale);
        return key;
    }

    /**
     * @return the selected key: in a white disc ringed with the accent (the dark one in the dark theme)
     */
    private Group selectedKey(final boolean darkTheme) {
        final Circle disc = new Circle(0, 0, 57, darkTheme ? DARK_BACKGROUND : Color.WHITE);
        disc.setStroke(accent);
        disc.setStrokeWidth(6);
        final Group key = key(0.8, darkTheme);
        return new Group(disc, key);
    }

    /**
     * @return the lock, centered on a point: a disc of the accent with a keyhole
     */
    private Group lock(final double x, final double y) {
        final Circle disc = new Circle(0, 0, 62, accent);
        disc.setStroke(ink);
        disc.setStrokeWidth(4);
        final Color hole = dark ? DARK_BACKGROUND : Color.WHITE;
        final Circle top = new Circle(0, -12, 16, hole);
        final Polygon bottom = new Polygon(-10, -6, 10, -6, 16, 30, -16, 30);
        bottom.setFill(hole);
        final Group lock = new Group(disc, top, bottom);
        lock.setLayoutX(x);
        lock.setLayoutY(y);
        return lock;
    }

    /**
     * @return the floor of a corridor, one rectangle per piece (slightly larger: no line where two pieces meet)
     */
    private Group floor(final TrainingMap corridor) {
        final Group floor = new Group();
        final Color color = dark ? DARK_FLOOR : LIGHT_FLOOR;
        for (final double[] area : corridor.getAreas()) {
            final Rectangle piece = new Rectangle(area[0] - 0.5, area[1] - 0.5, area[2] + 1, area[3] + 1);
            piece.setFill(color);
            floor.getChildren().add(piece);
        }
        return floor;
    }

    /**
     * @return a disc of the accent with a white check mark, of the given diameter, its top left corner at its origin
     */
    private Group check(final double size) {
        final Circle disc = new Circle(size / 2, size / 2, size * 0.453, accent);
        final Polyline mark = new Polyline(size * 0.293, size * 0.52, size * 0.44, size * 0.667, size * 0.72,
            size * 0.36);
        mark.setStroke(Color.WHITE);
        mark.setStrokeWidth(size * 0.093);
        mark.setStrokeLineCap(StrokeLineCap.ROUND);
        mark.setStrokeLineJoin(StrokeLineJoin.ROUND);
        mark.setFill(null);
        return new Group(disc, mark);
    }

    /**
     * @return the three dots of the steps, those done (and the current one on an instruction) in the accent; with "Étape
     *   x sur 3" after them on an instruction
     */
    private Group progress(final int current, final boolean withLabel) {
        final Group progress = new Group();
        for (int i = 1; i <= STEPS; i++) {
            final Circle circle = new Circle(9 + (i - 1) * 32, 9, 9, i <= current ? accent : dot);
            progress.getChildren().add(circle);
        }
        if (withLabel) {
            final Text label = text(stepText(current), 28, true, softInk);
            label.setTextOrigin(VPos.CENTER);
            label.setX(3 * 32 + 10);
            label.setY(9);
            progress.getChildren().add(label);
        }
        return progress;
    }

    /**
     * @return "Étape x sur 3" at the top left of a step
     */
    private Text stepLabel() {
        final Text label = text(stepText(step), 24, true, step == 1 ? softInk : (dark ? DARK_INK : LIGHT_BACKGROUND));
        label.setTextOrigin(VPos.TOP);
        label.setX(36);
        label.setY(28);
        return label;
    }

    private String stepText(final int number) {
        return translator.translate("TrainingStepOf").replace("{0}", String.valueOf(number))
            .replace("{1}", String.valueOf(STEPS));
    }

    /**
     * @return the picture of an instruction: the key alone (step 1), the key, an arrow and the lock (step 2), the key,
     *   an arrow going round and the lock (step 3)
     */
    private Group instructionPicture() {
        final Group keyPicture = key(step == 1 ? 1.8 : 1.3, dark);
        if (step == 1) {
            return new Group(keyPicture);
        }
        final Polyline arrow = step == 2
            ? new Polyline(-40, 0, 40, 0, 26, -12, 40, 0, 26, 12)
            : new Polyline(-50, -20, -30, -20, -30, 20, 30, 20, 30, -20, 46, -20, 34, -30, 46, -20, 34, -10);
        arrow.setStroke(softInk);
        arrow.setStrokeWidth(6);
        arrow.setStrokeLineCap(StrokeLineCap.ROUND);
        arrow.setStrokeLineJoin(StrokeLineJoin.ROUND);
        arrow.setFill(null);
        arrow.setLayoutX(170);
        final Group lockPicture = lock(320, 0);
        lockPicture.setScaleX(0.75);
        lockPicture.setScaleY(0.75);
        return new Group(keyPicture, arrow, lockPicture);
    }

    /**
     * @return a centered text of the fonts of the games (Andika, made to be read easily)
     */
    private static Text text(final String content, final double size, final boolean bold, final Color color) {
        final Text text = new Text(content);
        text.setFont(Font.font(GameStyle.TEXT_FONT_FAMILY, bold ? FontWeight.BOLD : FontWeight.NORMAL, size));
        text.setFill(color);
        text.setTextAlignment(TextAlignment.CENTER);
        text.setTextOrigin(VPos.TOP);
        return text;
    }

    /**
     * Lays nodes out one under the other, centered on the screen of 1280 × 720, from the top given.
     */
    private static void stack(final double top, final double gap, final Node... nodes) {
        stack(top, HEIGHT, gap, nodes);
    }

    /**
     * Lays nodes out one under the other, centered on the screen of 1280 × 720 if they can, else between the top and
     * the bottom given (above the touch buttons).
     */
    private static void stack(final double top, final double bottom, final double gap, final Node... nodes) {
        double totalHeight = -gap;
        for (final Node node : nodes) {
            totalHeight += node.getLayoutBounds().getHeight() + gap;
        }
        double y = Math.max(top, Math.min((HEIGHT - totalHeight) / 2, bottom - totalHeight));
        for (final Node node : nodes) {
            final javafx.geometry.Bounds bounds = node.getBoundsInParent();
            node.setLayoutX(node.getLayoutX() + WIDTH / 2 - (bounds.getMinX() + bounds.getWidth() / 2));
            node.setLayoutY(node.getLayoutY() + y - bounds.getMinY());
            y += node.getLayoutBounds().getHeight() + gap;
        }
    }
}
