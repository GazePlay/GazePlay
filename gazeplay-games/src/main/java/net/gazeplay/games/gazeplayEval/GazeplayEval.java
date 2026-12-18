package net.gazeplay.games.gazeplayEval;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.event.EventHandler;
import javafx.geometry.Bounds;
import javafx.geometry.Dimension2D;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeType;
import javafx.scene.text.Font;

import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;
import lombok.extern.slf4j.Slf4j;
import net.gazeplay.GameLifeCycle;
import net.gazeplay.IGameContext;
import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.configuration.EvalOptions;
import net.gazeplay.commons.eval.EvalDefinition;
import net.gazeplay.commons.eval.EvalDefinition.MediaFolder;
import net.gazeplay.commons.eval.EvalImporter;
import net.gazeplay.commons.eval.EvalLibrary;
import net.gazeplay.commons.eval.EvalProblem;
import net.gazeplay.commons.eval.EvalReader;
import net.gazeplay.commons.eval.EvalScreen;
import net.gazeplay.commons.eval.EvalScreen.Cell;
import net.gazeplay.commons.gamevariants.GazeplayEvalGameVariant;
import net.gazeplay.commons.gaze.devicemanager.GazeEvent;
import net.gazeplay.commons.random.ReplayablePseudoRandom;
import net.gazeplay.components.GameStyle;
import net.gazeplay.commons.utils.games.GazePlayDirectories;
import net.gazeplay.commons.utils.HeatMap;
import net.gazeplay.commons.utils.stats.HeatMapGrid;
import net.gazeplay.commons.utils.stats.Stats;
import net.gazeplay.games.gazeplayEval.EvalSessionRecorder.EndReason;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;

/**
 * GazePlay Eval: plays an evaluation created with the GazePlay Eval website and imported in the settings (one variant
 * per imported evaluation), and writes its results (see {@link EvalResultsWriter}).
 * <p>
 * A session: the participant form (fields of the evaluation, filled by the examiner), then the screens in their order:
 * <ul>
 *     <li>transition: a pause, possibly with a fixation cross, which may have to be fixated;</li>
 *     <li>instruction: a text, an image, a video or a sound, possibly with a start button to fixate;</li>
 *     <li>stimuli: a grid of images and/or sounds, selected by fixating them.</li>
 * </ul>
 * In the modes of EVAL_OPTIONS other than the classic one, a screen after each grid offers to do it again or to
 * continue. Keys of the examiner: space (next screen), P (play the sound again), R or left arrow (do the grid again),
 * C or right arrow (continue), enter (confirm the choice proposed by the participant, else continue). The form starts
 * with its "Start" button, without any key.
 * <p>
 * Each screen has a number; a screen ends in one place only ({@link #endScreen}), which ignores the timers and
 * callbacks of the screens already ended. The timers, the media and the selection are paused while the configuration
 * menu of the game screen is open.
 */
@Slf4j
public class GazeplayEval implements GameLifeCycle {

    /** Folder of the heatmaps of the screens, in the folder of the session. */
    static final String HEATMAPS_FOLDER = "heatmaps";

    private static final DateTimeFormatter SESSION_FOLDER_TIME =
        DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss", Locale.ROOT);

    private static final int MAX_NAME_IN_SESSION_FOLDER = 40;

    /** How long the message about a media that cannot be read stays, when its screen goes on. */
    private static final int UNREADABLE_MEDIA_MESSAGE_MILLIS = 3000;

    /** How long the message stays before the next screen, when the screen had a delay and its content cannot be read. */
    private static final int UNREADABLE_MEDIA_NEXT_SCREEN_MILLIS = 5000;

    /** The start button of an instruction whose media cannot be read: it does nothing any more. */
    private static final double DISABLED_BUTTON_OPACITY = 0.35;

    /** The kind, in the events, of the sound of an instruction: the content of its screen. */
    private static final String INSTRUCTION_SOUND = "son";
    /**
     * The name of the zone of the fixation cross in the results.
     */
    static final String CROSS = "croix";

    /** Columns of the heatmaps, as those of GazePlay (Stats.HEAT_MAP_COLUMNS, format version 6). */
    private static final int HEAT_MAP_COLUMNS = 400;

    /** Pause after the last selection of a grid without sound, so that the selection is seen. */
    private static final double VALIDATION_PAUSE_MILLIS = 500;

    /**
     * The phases of a round of the game (MESSAGE, FORM, SCREEN, OPTIONS, END): the current one decides what a gaze, a
     * click or the end of an animation does.
     */
    private enum Phase { MESSAGE, FORM, SCREEN, OPTIONS, END }

    /**
     * The choices offered when the evaluation is left before its end: start it again, or go on.
     */
    private enum Choice { RESTART, CONTINUE }

    private final IGameContext gameContext;
    private final Stats stats;
    private final ReplayablePseudoRandom random;
    private final EvalDefinition definition;
    private final List<EvalProblem> loadProblems;
    private final boolean noEvaluation;

    /**
     * GazePlay Eval Test ({@link #test}): no form, nothing written.
     */
    private final boolean test;

    private Phase phase = Phase.MESSAGE;
    private EvalSessionRecorder recorder;
    /** Tells the current launch from one left while it was waiting for FFmpeg. */
    private int launches;
    /** Where the next message about a media goes on the screen; 0 for the first one. */
    private double mediaErrorBannerTop;
    private Path sessionFolder;
    private ExecutorService screenshotWriter;
    private boolean resultsWritten;

    private int screenIndex;
    private int screenToken;
    private final Map<Integer, Integer> attempts = new HashMap<>();
    private final Map<Integer, List<Cell>> layouts = new HashMap<>();

    // Content of the current screen
    private final List<EvalTarget> targets = new ArrayList<>();
    /**
     * The fixation cross of a transition, to be fixated or not (tester's feedback, point 87, 27/11/2026): its zone is
     * always followed; the time each source (gaze, mouse) entered it, and for each source the time spent on it and the
     * visits, written in the events (the length of each visit in the "sortie", the total of the screen in
     * "temps_croix").
     */
    private EvalTarget crossTarget;
    private final Map<String, Long> crossEntered = new HashMap<>();
    private final Map<String, long[]> crossTime = new LinkedHashMap<>();
    private final Map<EvalTarget, GridCell> gridCells = new HashMap<>();
    private final List<Animation> timers = new ArrayList<>();
    private final List<MediaPlayer> players = new ArrayList<>();
    private final List<EvalVideoPlayer> videos = new ArrayList<>();

    /** Gives the volume of the effects to the videos playing (kept here: the property only holds it weakly). */
    private final javafx.beans.value.ChangeListener<Number> videoVolumeListener =
        (observable, before, now) -> videos.forEach(video -> video.setVolume(now.doubleValue()));

    private boolean videoVolumeFollowed;
    private Pane indicatorLayer;
    private Runnable replaySound;
    /** The image under the heatmap of a grid whose selected images are hidden; null: the screen at its end. */
    private WritableImage heatmapBackground;
    private boolean soundBlocksSelection;
    private boolean gridDone;
    /** The sounds of the current screen started and not yet ended (paused by the menu Esc included), with their file. */
    private final Map<MediaPlayer, String> playingSounds = new LinkedHashMap<>();
    /** The files of the videos of the current screen started (or restarted) and not yet ended, paused included. */
    private final Set<String> playingVideos = new LinkedHashSet<>();
    /**
     * The time limit of the screen was reached while a sound or a video played, with the setting of waiting for its end
     * (1/12/2026): the reason of the end of the screen, which comes at the end of the last media waited for; null
     * otherwise.
     */
    private EndReason endAfterMedia;
    /** What the screen waits for once its time limit is reached: its sounds, its videos (see {@link #endAfterMedia}). */
    private boolean waitingForSounds;
    private boolean waitingForVideos;

    // Choice screen
    private final Map<EvalTarget, Choice> choiceTargets = new HashMap<>();
    private Choice proposedChoice;
    private final Map<Choice, Rectangle> choiceButtons = new HashMap<>();

    // Configuration menu
    private Timeline menuWatcher;
    private boolean menuOpen;
    private final List<Animation> pausedTimers = new ArrayList<>();
    private final List<MediaPlayer> pausedPlayers = new ArrayList<>();
    private final List<EvalTarget> deactivatedTargets = new ArrayList<>();

    /** The visible parts of the start button of the current instruction. */
    private final List<Node> instructionButtonNodes = new ArrayList<>();

    /** The video, the sound or the image of the current instruction cannot be read: its message decides of the end of the screen. */
    private boolean instructionContentUnreadable;

    // Recording of the gaze and the mouse, and keys of the examiner
    private Parent sceneRoot;
    private EventHandler<GazeEvent> gazeRecorder;
    private EventHandler<MouseEvent> mouseRecorder;
    private EventHandler<KeyEvent> keyHandler;

    private final List<TextField> participantFields = new ArrayList<>();

    /**
     * The button of the participant form starting the session; null before the form.
     */
    private Button startButton;

    /**
     * A cell of the grid on screen.
     */
    private record GridCell(Cell cell, String position, List<Node> visuals) {
    }

    /**
     * Creates the session of an evaluation, with a new random seed.
     */
    public GazeplayEval(final IGameContext gameContext, final GazeplayEvalGameVariant gameVariant, final Stats stats) {
        this(gameContext, gameVariant, stats, new ReplayablePseudoRandom(), false);
    }

    /**
     * Creates the session of an evaluation with the random seed of a recorded one (replay).
     */
    public GazeplayEval(final IGameContext gameContext, final GazeplayEvalGameVariant gameVariant, final Stats stats,
                        final double gameSeed) {
        this(gameContext, gameVariant, stats, new ReplayablePseudoRandom(gameSeed), false);
    }

    /**
     * @return GazePlay Eval Test: the evaluation is played as in GazePlay Eval, without the participant form and
     * without writing anything (no session folder, no heatmaps, no results; the statistics of GazePlay are not saved
     * either, see {@link Stats#disableSaving()}). Used to check the calibration of the eye tracker.
     */
    public static GazeplayEval test(final IGameContext gameContext, final GazeplayEvalGameVariant gameVariant,
                                    final Stats stats) {
        return new GazeplayEval(gameContext, gameVariant, stats, new ReplayablePseudoRandom(), true);
    }

    /**
     * Reads the evaluation of the variant (none when no evaluation is imported); a test records nothing.
     */
    private GazeplayEval(final IGameContext gameContext, final GazeplayEvalGameVariant gameVariant, final Stats stats,
                         final ReplayablePseudoRandom random, final boolean test) {
        this.gameContext = gameContext;
        this.stats = stats;
        this.random = random;
        this.test = test;
        this.stats.setGameSeed(random.getSeed());
        if (gameVariant == null) {
            noEvaluation = true;
            definition = null;
            loadProblems = List.of();
        } else {
            noEvaluation = false;
            EvalImporter.cleanLeftovers(EvalLibrary.folder());
            EvalReader.Result result = EvalReader.read(EvalLibrary.evaluationFolder(gameVariant.getNameGame()));
            definition = result.definition();
            loadProblems = result.problems();
            if (definition == null) {
                log.warn("Evaluation {} cannot be played: {}", gameVariant.getNameGame(), result.errors());
            }
        }
    }

    @Override
    public boolean offersGameSettings() {
        // The durations of the screens come from the evaluation (contract of the site): only the volume and Quit
        return false;
    }

    /**
     * @return the name of the evaluation and the way it is taken (the EVAL_OPTIONS setting), shown in the menu (Esc)
     *   without letting them be changed (tester's feedback of 2/12/2026); nothing without an evaluation
     */
    @Override
    public java.util.SequencedMap<String, String> menuInformation() {
        final java.util.SequencedMap<String, String> information = new java.util.LinkedHashMap<>();
        if (definition != null) {
            information.put("EvalMenuEvaluation", definition.name());
            final String mode = gameContext.getConfiguration().getEvalOptions().translationKey();
            final String translated = gameContext.getTranslator().translate(mode);
            information.put("EvalOptions", translated == null ? mode : translated);
        }
        return information;
    }

    @Override
    public void launch() {
        cleanUp();
        // A replay is a new session: leaving it before its start must not write again in the folder of the previous one
        recorder = null;
        sessionFolder = null;
        if (stats instanceof GazeplayEvalGameStats evalStats) {
            evalStats.endSession();
        }
        stats.notifyNewRoundReady();
        gameContext.getGazeDeviceManager().addStats(stats);

        if (definition == null) {
            showMessage();
            return;
        }
        resultsWritten = false;
        attempts.clear();
        layouts.clear();
        installHandlers();
        // FFmpeg gets ready while the examiner fills the form: it delayed the form by several seconds (review of
        // 30/11/2026); only the first screen waits for it, if it is not ready yet (startWhenVideosReady)
        if (hasVideos()) {
            EvalVideoPlayer.preload();
        }
        begin();
    }

    /**
     * @return whether a screen of the evaluation shows a video
     */
    private boolean hasVideos() {
        return definition.screens().stream().anyMatch(screen -> screen instanceof EvalScreen.Instruction instruction
            && instruction.mediaType() == EvalScreen.MediaType.VIDEO);
    }

    /**
     * Shows the participant form, or starts at once in a test or when the evaluation asks for no field.
     */
    private void begin() {
        if (test || definition.participantFields().isEmpty()) {
            startWhenVideosReady(new LinkedHashMap<>());
        } else {
            showForm();
        }
    }

    /**
     * Starts the session at once, or once FFmpeg is loaded when the evaluation has videos: the time of the first screen
     * must not run while a video gets ready (nor a message about it). Meanwhile "Preparing the videos…" is shown.
     */
    private void startWhenVideosReady(Map<String, String> participant) {
        if (!hasVideos() || EvalVideoPlayer.preload().isDone()) {
            startSession(participant);
            return;
        }
        phase = Phase.MESSAGE;
        gameContext.getChildren().add(centeredCard(translate("EvalPreparingVideos"), unit() * 3.6));
        int thisLaunch = ++launches;
        EvalVideoPlayer.preload().whenComplete((result, error) -> Platform.runLater(() -> {
            if (thisLaunch == launches) {
                gameContext.clear();
                startSession(participant);
            }
        }));
    }

    // ----------------------------------------------------------------------------------------------------------------
    // Message, form, session

    /**
     * Shows why nothing can be played: no evaluation imported, or the errors of the evaluation (at most 10).
     */
    private void showMessage() {
        phase = Phase.MESSAGE;
        StringBuilder message = new StringBuilder(translate(noEvaluation ? "EvalNoEvaluation" : "EvalCannotBePlayed"));
        loadProblems.stream().filter(EvalProblem::error).limit(10)
            .forEach(problem -> message.append("\n• ").append(problem.format(gameContext.getTranslator())));
        gameContext.getChildren().add(centeredCard(message.toString(), unit() * 3.6));
    }

    /**
     * Shows the participant form, filled by the examiner with the mouse, and its "Start" button.
     */
    private void showForm() {
        phase = Phase.FORM;
        Dimension2D dimension = gameContext.getGamePanelDimensionProvider().getDimension2D();

        double fontSize = unit() * 3.2;
        // A rounded card in the middle of the game area (look of the menus)
        VBox card = new VBox(fontSize);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(fontSize * 1.5));
        card.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        card.setStyle("-fx-background-color: -gp-surface; -fx-background-radius: 28; -fx-border-color: -gp-border;"
            + " -fx-border-width: 2; -fx-border-radius: 28;");
        StackPane form = new StackPane(card);
        form.setPrefSize(dimension.getWidth(), dimension.getHeight());
        // Filled by the examiner, not by the participant: the mouse works on the form even with the eye tracker alone,
        // on this screen only (maintainer's request of 30/10/2026)
        form.getProperties().put(IGameContext.MOUSE_ALLOWED_PROPERTY, true);

        Text title = new Text(definition.name());
        title.setFont(GameStyle.titleFont(fontSize * 1.6));
        title.setStyle(GameStyle.titleFontStyle(fontSize * 1.6) + " -fx-fill: -gp-text;");

        GridPane fields = new GridPane();
        fields.setHgap(fontSize);
        fields.setVgap(fontSize * 0.7);
        fields.setAlignment(Pos.CENTER);
        participantFields.clear();
        int row = 0;
        for (String label : definition.participantFields()) {
            Label fieldLabel = new Label(label);
            fieldLabel.setStyle(GameStyle.textFontStyle(fontSize) + " -fx-text-fill: -gp-text;");
            TextField field = new TextField();
            field.setPrefColumnCount(22);
            field.setStyle(GameStyle.textFontStyle(fontSize) + " -fx-text-fill: -gp-text;"
                + " -fx-background-color: -gp-bg; -fx-background-radius: 999; -fx-border-color: -gp-border;"
                + " -fx-border-width: 2; -fx-border-radius: 999; -fx-padding: 0.35em 1em 0.35em 1em;");
            // The field handles its keys (Backspace, arrows...): they used to be all consumed so that Q did not leave
            // the game, Backspace included (the quit key was removed on 30/10/2026). Enter no longer starts: the
            // "Start" button does, without any keyboard shortcut (maintainer's decision of 29/10/2026)
            fieldLabel.setLabelFor(field);
            fields.add(fieldLabel, 0, row);
            fields.add(field, 1, row);
            participantFields.add(field);
            row++;
        }

        // Look of the primary buttons of the menus: a pill in the main color. Clicked by the examiner (or Tab then
        // Space)
        startButton = new Button(translate("EvalStartButton"));
        startButton.setStyle(GameStyle.titleFontStyle(fontSize) + " -fx-text-fill: -gp-on-accent;"
            + " -fx-background-color: -gp-accent; -fx-background-radius: 999; -fx-cursor: hand;"
            + " -fx-padding: 0.4em 1.6em 0.4em 1.6em;");
        startButton.setOnAction(e -> submitForm());

        card.getChildren().addAll(title, fields, startButton);
        gameContext.getChildren().add(form);
        if (!participantFields.isEmpty()) {
            Platform.runLater(() -> participantFields.get(0).requestFocus());
        }
    }

    /**
     * Keeps the answers of the form and starts the session.
     */
    private void submitForm() {
        if (phase != Phase.FORM) {
            return;
        }
        Map<String, String> participant = new LinkedHashMap<>();
        for (int i = 0; i < participantFields.size(); i++) {
            participant.put(definition.participantFields().get(i), participantFields.get(i).getText().trim());
        }
        gameContext.clear();
        startWhenVideosReady(participant);
    }

    /**
     * Starts the recording of the session, with its context (settings, game area, seed), creates its results folder
     * (none in a test) and shows the first screen.
     */
    private void startSession(Map<String, String> participant) {
        Configuration config = gameContext.getConfiguration();
        recorder = new EvalSessionRecorder(definition.name(), System::currentTimeMillis);
        // Only the sources of the inputs chosen (4/12/2026): the gaze with Tobii alone, the mouse with the mouse alone
        net.gazeplay.commons.gaze.EyeTracker inputs =
            net.gazeplay.commons.gaze.EyeTracker.fromConfigValue(config.getEyeTracker());
        recorder.recordOnly(inputs.usesGaze(), inputs.acceptsMouse());
        recorder.getParticipant().putAll(participant);
        Dimension2D dimension = gameContext.getGamePanelDimensionProvider().getDimension2D();
        Map<String, Object> context = recorder.getContext();
        context.put("application", "GazePlay Learning");
        context.put("dossierEvaluation", definition.folder().toAbsolutePath().toString());
        context.put("nombreEcransEvaluation", definition.screens().size());
        context.put("formatResultats", definition.resultFormat().name());
        context.put("modePassation", config.getEvalOptions().name());
        context.put("modeEntree", config.getEyeTracker());
        context.put("delaiAvantSelectionMs", config.getDelayBeforeSelectionTime());
        context.put("sonBloqueSelection", config.isEvalSoundBlocksSelection());
        context.put("attendreFinSon", config.isEvalWaitForSoundEnd());
        context.put("attendreFinVideo", config.isEvalWaitForVideoEnd());
        context.put("dureeFixationChoixMs", config.getFixationLength());
        context.put("graine", random.getSeed());
        context.put("largeurZoneJeu", Math.round(dimension.getWidth()));
        context.put("hauteurZoneJeu", Math.round(dimension.getHeight()));

        screenIndex = 0;
        if (test) {
            // The recorder stays in memory only (it keeps the screens and the samples the game needs): no session folder,
            // so no heatmaps (saveHeatmaps), and no results (finishSession)
            log.info("Test of the evaluation {} started: nothing is recorded", definition.name());
            showScreen();
            return;
        }
        Path resultsFolder = GazePlayDirectories.getEvaluationResultsFolder().toPath();
        LocalDateTime start = LocalDateTime.ofInstant(Instant.ofEpochMilli(recorder.getStartTime()), ZoneId.systemDefault());
        try {
            sessionFolder = createSessionFolder(resultsFolder, start, definition.name());
        } catch (IOException e) {
            // The results are tried again at the end, in the same place
            log.error("Cannot create the folder of the results of the evaluation", e);
            sessionFolder = sessionFolderPath(resultsFolder, start, definition.name());
        }
        if (stats instanceof GazeplayEvalGameStats evalStats) {
            evalStats.startSession(sessionFolder.toFile());
        }
        context.put("dossierResultats", sessionFolder.toAbsolutePath().toString());
        screenshotWriter = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "GazePlayEval-screenshots");
            thread.setDaemon(true);
            return thread;
        });
        log.info("Session of the evaluation {} started, results in {}", definition.name(), sessionFolder);

        showScreen();
    }

    /**
     * @return the folder of a session in the results folder: a folder per day, and in it a folder named after the start
     *   of the session and its evaluation, e.g. 2026-11-05\2026-11-05_10-38-02_Mon evaluation (decision of the
     *   maintainer, 5/11/2026: the names "Eval1_2026-10-27" did not sort by date, and stay as they are). The day is that
     *   of the start of the session, also when it ends after midnight
     */
    static Path sessionFolderPath(Path resultsFolder, LocalDateTime start, String evaluationName) {
        String name = safeFolderName(evaluationName);
        return resultsFolder.resolve(start.format(DateTimeFormatter.ISO_LOCAL_DATE))
            .resolve(start.format(SESSION_FOLDER_TIME) + (name.isEmpty() ? "" : "_" + name));
    }

    /**
     * Creates the folder of a session (see {@link #sessionFolderPath}), and its parents if needed.
     */
    static Path createSessionFolder(Path resultsFolder, LocalDateTime start, String evaluationName) throws IOException {
        Path first = sessionFolderPath(resultsFolder, start, evaluationName);
        Files.createDirectories(first.getParent());
        Path folder = first;
        for (int number = 2; ; number++) {
            try {
                // Atomic: two sessions started in the same second get two different folders
                return Files.createDirectory(folder);
            } catch (FileAlreadyExistsException e) {
                folder = first.resolveSibling(first.getFileName() + "_" + number);
            }
        }
    }

    /**
     * @return the name of an evaluation usable in a folder name on every system, shortened
     */
    static String safeFolderName(String name) {
        if (name == null) {
            return "";
        }
        String safe = name.replaceAll("[<>:\"/\\\\|?*\\p{Cntrl}]", "_").strip();
        if (safe.codePointCount(0, safe.length()) > MAX_NAME_IN_SESSION_FOLDER) {
            safe = safe.substring(0, safe.offsetByCodePoints(0, MAX_NAME_IN_SESSION_FOLDER));
        }
        // Windows does not allow a folder name ending with a point or a space
        return safe.replaceAll("[. ]+$", "");
    }

    /**
     * Ends the session and writes its results, once (nothing in a test); a screen left before its end gets its heatmaps
     * and its time on the cross.
     */
    private void finishSession(boolean completed) {
        if (recorder == null || resultsWritten || test) {
            return;
        }
        if (phase == Phase.SCREEN && recorder.getCurrentScreen() != null && recorder.getCurrentScreen().getEnd() < 0) {
            // Game left during a screen: its heatmap too, and the time on its cross
            saveHeatmaps();
            closeCross();
        }
        recorder.finish(completed);
        writeResults();
    }

    /**
     * Waits for the screenshots still being written (20 s at most), then writes the result files in the session folder.
     */
    private void writeResults() {
        resultsWritten = true;
        if (screenshotWriter != null) {
            screenshotWriter.shutdown();
            try {
                if (!screenshotWriter.awaitTermination(20, TimeUnit.SECONDS)) {
                    log.warn("Screenshots of the evaluation still being written");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        try {
            EvalResultsWriter.write(recorder, definition.resultFormat(),
                gameContext.getConfiguration().isEvalFullResultsEnabled(), sessionFolder);
            log.info("Results of the evaluation {} written in {}", definition.name(), sessionFolder);
        } catch (IOException e) {
            log.error("Cannot write the results of the evaluation in {}", sessionFolder, e);
        }
    }

    /**
     * Ends the session, shows "Finished" for 2 s, then the statistics screen (none in a test).
     */
    private void showEnd() {
        phase = Phase.END;
        finishSession(true);
        // In a test, the game then ends without statistics screen (nothing saved: GameContext.showRoundStats)
        gameContext.getChildren().add(centeredCard(translate(test ? "EvalTestFinished" : "EvalFinished"), unit() * 5));
        PauseTransition pause = new PauseTransition(Duration.seconds(2));
        pause.setOnFinished(e -> gameContext.showRoundStats(stats, this));
        pause.play();
    }

    // ----------------------------------------------------------------------------------------------------------------
    // Screens

    /**
     * Shows the current screen (the end after the last one): its content, its time limit if any, and its targets,
     * active after the delay before selection.
     */
    private void showScreen() {
        clearScreen();
        if (screenIndex >= definition.screens().size()) {
            showEnd();
            return;
        }
        phase = Phase.SCREEN;
        int token = ++screenToken;
        EvalScreen screen = definition.screens().get(screenIndex);
        int attempt = attempts.merge(screenIndex, 1, Integer::sum);
        recorder.beginScreen(screenIndex + 1, attempt, screen.typeName());
        switch (screen) {
            case EvalScreen.Transition transition -> showTransition(transition, token);
            case EvalScreen.Instruction instruction -> showInstruction(instruction, token);
            case EvalScreen.Stimuli stimuli -> showStimuli(stimuli, token);
        }
        if (screen.autoAdvanceSeconds() != null) {
            EndReason reason = screen instanceof EvalScreen.Stimuli ? EndReason.TIME_ELAPSED : EndReason.DELAY_ELAPSED;
            schedule(screen.autoAdvanceSeconds() * 1000, token, () -> {
                if (instructionContentUnreadable) {
                    return;
                }
                Configuration config = gameContext.getConfiguration();
                waitingForSounds = config.isEvalWaitForSoundEnd() && !playingSounds.isEmpty();
                waitingForVideos = config.isEvalWaitForVideoEnd() && !playingVideos.isEmpty();
                if (waitingForSounds || waitingForVideos) {
                    waitForMediaEnd(reason);
                } else {
                    endScreen(reason, token);
                }
            });
        }
        activateAfterDelay(token);
    }

    /**
     * The time limit of the screen is reached while a sound or a video plays, with the setting "Wait for the end of the
     * sound" or "Wait for the end of the video" (1/12/2026): the media is not cut, nothing can be selected any more, and
     * the screen ends at the end of the last media waited for ({@link #mediaEnded}). The events "attente_fin_son" and
     * "attente_fin_video" give the moment of the time limit and the files waited for.
     */
    private void waitForMediaEnd(EndReason reason) {
        endAfterMedia = reason;
        setTargetsActive(false);
        if (waitingForSounds) {
            recorder.event("attente_fin_son", EvalSessionRecorder.SYSTEM, String.join(" | ", playingSounds.values()),
                null, null, "");
        }
        if (waitingForVideos) {
            recorder.event("attente_fin_video", EvalSessionRecorder.SYSTEM, String.join(" | ", playingVideos), null,
                null, "");
        }
    }

    /**
     * A sound or a video of the screen of the token has ended (or could not be read): the screen ends if it was only
     * waiting for the end of its media ({@link #waitForMediaEnd}). Called after the action of the end of the media,
     * which may have ended the screen already (the last selection of a grid, for example).
     */
    private void mediaEnded(int token) {
        if (token != screenToken || endAfterMedia == null) {
            return;
        }
        if ((!waitingForSounds || playingSounds.isEmpty()) && (!waitingForVideos || playingVideos.isEmpty())) {
            endScreen(endAfterMedia, token);
        }
    }

    /**
     * Ends the current screen, once: the later calls with the same token, and those of the screens already ended, are
     * ignored.
     */
    private void endScreen(EndReason reason, int token) {
        if (phase != Phase.SCREEN || token != screenToken) {
            return;
        }
        screenToken++;
        EvalScreen screen = definition.screens().get(screenIndex);
        saveHeatmaps();
        closeCross();
        recorder.endScreen(reason);
        clearScreen();
        if (screen instanceof EvalScreen.Stimuli && gameContext.getConfiguration().getEvalOptions() != EvalOptions.Classique) {
            showChoice();
        } else {
            screenIndex++;
            showScreen();
        }
    }

    /**
     * Shows a transition: its fixation cross, if any, whose zone is followed; a cross to fixate ends the screen when
     * fixated.
     */
    private void showTransition(EvalScreen.Transition transition, int token) {
        if (!transition.fixationCross()) {
            return;
        }
        Dimension2D dimension = gameContext.getGamePanelDimensionProvider().getDimension2D();
        double size = Math.min(dimension.getWidth(), dimension.getHeight()) / 10;
        double centerX = dimension.getWidth() / 2;
        double centerY = dimension.getHeight() / 2;
        Rectangle horizontal = new Rectangle(centerX - size / 2, centerY - size / 14, size, size / 7);
        Rectangle vertical = new Rectangle(centerX - size / 14, centerY - size / 2, size / 7, size);
        horizontal.setStyle(FOREGROUND_STYLE);
        vertical.setStyle(FOREGROUND_STYLE);
        horizontal.setMouseTransparent(true);
        vertical.setMouseTransparent(true);
        gameContext.getChildren().addAll(horizontal, vertical);
        // The zone of the cross, followed whether the cross is to be fixated or not (point 87): a cross not to be
        // fixated is never selected and shows no ring (a negative fixation time)
        Rectangle area = transparentArea(centerX - size, centerY - size, 2 * size, 2 * size);
        gameContext.getChildren().add(area);
        crossEntered.clear();
        crossTime.clear();
        crossTime.put(EvalSessionRecorder.GAZE, new long[2]);
        crossTime.put(EvalSessionRecorder.MOUSE, new long[2]);
        if (transition.crossFixationSeconds() != null) {
            crossTarget = addTarget(area, CROSS, transition.crossFixationSeconds() * 1000, true,
                (target, source) -> {
                    recorder.event("fixation_validee", source, target.getName(), null, null, "");
                    endScreen(EndReason.FIXATION, token);
                });
        } else {
            crossTarget = addTarget(area, CROSS, -1, true, (target, source) -> {
            });
        }
    }

    /**
     * An entry in or an exit from the cross: the time of the entry kept; at the exit, the length of the visit added to
     * the time of the source.
     *
     * @return the detail of the event: the length of the visit for an exit ("1240 ms"), else nothing
     */
    private String crossCrossing(String event, String source, long time) {
        if ("entree".equals(event)) {
            crossEntered.putIfAbsent(source, time);
            return "";
        }
        Long entered = crossEntered.remove(source);
        if (entered == null) {
            return "";
        }
        long length = Math.max(0, time - entered);
        long[] spent = crossTime.computeIfAbsent(source, key -> new long[2]);
        spent[0] += length;
        spent[1]++;
        return length + " ms";
    }

    /**
     * The end of a screen with a cross: the visits not over end now ("sortie"), then the time on the cross of each
     * source ("temps_croix", even 0 ms, so that a cross not looked at shows).
     */
    private void closeCross() {
        if (crossTarget == null || recorder == null) {
            return;
        }
        long now = recorder.elapsed();
        for (String source : List.of(EvalSessionRecorder.GAZE, EvalSessionRecorder.MOUSE)) {
            if (crossEntered.containsKey(source)) {
                recorder.eventAt(now, "sortie", source, CROSS, null, null, crossCrossing("sortie", source, now));
            }
        }
        for (String source : List.of(EvalSessionRecorder.GAZE, EvalSessionRecorder.MOUSE)) {
            long[] spent = crossTime.getOrDefault(source, new long[2]);
            recorder.eventAt(now, "temps_croix", source, CROSS, null, null,
                spent[0] + " ms en " + spent[1] + (spent[1] > 1 ? " passages" : " passage"));
        }
        crossTarget = null;
        crossEntered.clear();
        crossTime.clear();
    }

    /**
     * Shows an instruction: its text, image, sound or video, and its start button when it has a fixation time.
     */
    private void showInstruction(EvalScreen.Instruction instruction, int token) {
        Dimension2D dimension = gameContext.getGamePanelDimensionProvider().getDimension2D();
        boolean withButton = instruction.startButtonFixationSeconds() != null;
        // Room left at the bottom for the start button
        double mediaHeight = dimension.getHeight() * (withButton ? 0.7 : 0.85);
        double mediaWidth = dimension.getWidth() * 0.85;
        double mediaTop = dimension.getHeight() * (withButton ? 0.05 : 0.075);

        if (instruction.mediaType() != null) {
            switch (instruction.mediaType()) {
                case TEXT -> {
                    Text text = new Text(instruction.content());
                    double textSize = unit() * 5.5;
                    text.setFont(Font.font(GameStyle.TEXT_FONT_FAMILY, textSize));
                    text.setStyle(GameStyle.textFontStyle(textSize) + " " + FOREGROUND_STYLE);
                    text.setTextAlignment(TextAlignment.CENTER);
                    text.setWrappingWidth(mediaWidth);
                    Bounds bounds = text.getLayoutBounds();
                    text.setLayoutX((dimension.getWidth() - mediaWidth) / 2 - bounds.getMinX());
                    text.setLayoutY(mediaTop + (mediaHeight - bounds.getHeight()) / 2 - bounds.getMinY());
                    gameContext.getChildren().add(text);
                }
                case IMAGE -> {
                    ImageView view = imageView(MediaFolder.IMAGES, instruction.content(), mediaWidth, mediaHeight, true);
                    if (view != null) {
                        view.setLayoutX((dimension.getWidth() - view.getImage().getWidth()) / 2);
                        view.setLayoutY(mediaTop + (mediaHeight - view.getImage().getHeight()) / 2);
                        gameContext.getChildren().add(view);
                    }
                }
                case VIDEO -> {
                    EvalVideoPlayer video = playVideo(instruction.content(), mediaWidth, mediaHeight, token);
                    ImageView view = video.getView();
                    view.setPreserveRatio(true);
                    view.setFitWidth(mediaWidth);
                    view.setFitHeight(mediaHeight);
                    view.setMouseTransparent(true);
                    // Centred now, and again when the image changes the size: a video of the shape of the area does not
                    Runnable center = () -> {
                        Bounds bounds = view.getLayoutBounds();
                        view.setLayoutX((dimension.getWidth() - bounds.getWidth()) / 2);
                        view.setLayoutY(mediaTop + (mediaHeight - bounds.getHeight()) / 2);
                    };
                    view.layoutBoundsProperty().addListener((observable, before, bounds) -> center.run());
                    center.run();
                    gameContext.getChildren().add(view);
                    replaySound = () -> {
                        // Played again: a video to wait for again
                        playingVideos.add(instruction.content());
                        video.restart();
                    };
                }
                case SOUND -> {
                    double iconSize = Math.min(mediaWidth, mediaHeight) * 0.35;
                    Group speaker = speakerIcon(iconSize);
                    speaker.setLayoutX((dimension.getWidth() - iconSize) / 2);
                    speaker.setLayoutY(mediaTop + (mediaHeight - iconSize) / 2);
                    gameContext.getChildren().add(speaker);
                    replaySound = () -> play(MediaFolder.AUDIO, instruction.content(), INSTRUCTION_SOUND, token, null);
                    replaySound.run();
                }
            }
        }

        if (withButton) {
            double width = Math.min(dimension.getWidth() * 0.3, 420);
            double height = Math.min(dimension.getHeight() * 0.16, 160);
            double x = (dimension.getWidth() - width) / 2;
            double y = dimension.getHeight() * 0.8 - height / 2 + dimension.getHeight() * 0.05;
            Rectangle button = roundedButton(x, y, width, height);
            Group label = buttonLabel("play_arrow_fill1", translate("EvalStartButton"), x, y, width, height);
            gameContext.getChildren().addAll(button, label);
            instructionButtonNodes.add(button);
            instructionButtonNodes.add(label);
            addTarget(button, "bouton", instruction.startButtonFixationSeconds() * 1000,
                (target, source) -> {
                    recorder.event("fixation_validee", source, target.getName(), null, null, "");
                    endScreen(EndReason.FIXATION, token);
                });
        }
    }

    /**
     * Shows a grid: each cell as a target on a card of the same size for the whole screen, its image centred in it or
     * the card empty, and the sound of the screen.
     */
    private void showStimuli(EvalScreen.Stimuli stimuli, int token) {
        List<Cell> layout = layouts.computeIfAbsent(screenIndex, index -> arrange(stimuli));
        Dimension2D dimension = gameContext.getGamePanelDimensionProvider().getDimension2D();
        double cellWidth = dimension.getWidth() / stimuli.columns();
        double cellHeight = dimension.getHeight() / stimuli.rows();
        double margin = Math.min(cellWidth, cellHeight) * 0.06;
        double width = cellWidth - 2 * margin;
        double height = cellHeight - 2 * margin;
        double pad = margin / 2;

        // The images of the screen read first: every card of the screen takes the size of the largest one (images,
        // empty frames alike, maintainer's decision of 4/12/2026), the whole place of a cell when there is no image
        Map<Integer, ImageView> views = new HashMap<>();
        double cardWidth = 0;
        double cardHeight = 0;
        for (int index = 0; index < layout.size(); index++) {
            Cell cell = layout.get(index);
            if (cell.emptySlot() || cell.image() == null) {
                continue;
            }
            ImageView view = imageView(MediaFolder.IMAGES, cell.image(), width, height, false);
            if (view != null) {
                views.put(index, view);
                cardWidth = Math.max(cardWidth, view.getImage().getWidth() + 2 * pad);
                cardHeight = Math.max(cardHeight, view.getImage().getHeight() + 2 * pad);
            }
        }
        if (views.isEmpty()) {
            cardWidth = width;
            cardHeight = height;
        }

        List<String> labels = new ArrayList<>();
        List<String> expected = new ArrayList<>();
        for (int index = 0; index < layout.size(); index++) {
            Cell cell = layout.get(index);
            int row = index / stimuli.columns();
            int column = index % stimuli.columns();
            String position = "L" + (row + 1) + "C" + (column + 1);
            labels.add(position + ":" + cell.label());
            if (cell.emptySlot()) {
                continue;
            }
            if (cell.correct()) {
                expected.add(position + ":" + cell.label());
            }
            // The card, centred in the place of the cell; the target is the card, so that the fixation ring goes round
            // it
            double cardX = column * cellWidth + margin + (width - cardWidth) / 2;
            double cardY = row * cellHeight + margin + (height - cardHeight) / 2;

            List<Node> visuals = new ArrayList<>();
            visuals.add(gridCard(cardX, cardY, cardWidth, cardHeight));
            Rectangle area = transparentArea(cardX, cardY, cardWidth, cardHeight);
            ImageView view = views.get(index);
            if (cell.image() != null && view == null) {
                recorder.note(position + ":image non lue (" + cell.image() + ")");
            }
            if (view != null) {
                // The image centred in its card
                view.setLayoutX(cardX + (cardWidth - view.getImage().getWidth()) / 2);
                view.setLayoutY(cardY + (cardHeight - view.getImage().getHeight()) / 2);
                view.setMouseTransparent(true);
                visuals.add(view);
            }
            // Without a picture (an empty cell, a sound alone, a picture that cannot be read): the card empty,
            // nothing in it (maintainer's decision of 4/12/2026, D21: an icon could disturb the evaluation)
            gameContext.getChildren().addAll(visuals);
            gameContext.getChildren().add(area);
            visuals.add(area);
            EvalTarget target = addTarget(area, position + ":" + cell.label(), stimuli.fixationSeconds() * 1000,
                (selected, source) -> onCellSelected(stimuli, selected, source, token));
            gridCells.put(target, new GridCell(cell, position, visuals));
        }
        recorder.describeGrid(stimuli.rows(), stimuli.columns(), stimuli.rule().siteValue(), stimuli.toSelect(),
            labels, expected);
        stats.incrementNumberOfGoalsToReach(stimuli.toSelect());
        // The images selected will be hidden: its heatmap shows the whole grid (decision of the maintainer, 5/11/2026)
        heatmapBackground = stimuli.hideAfterSelection() && sessionFolder != null
            ? gameContext.getRoot().snapshot(null, null) : null;

        if (stimuli.screenSound() != null) {
            replaySound = () -> play(MediaFolder.AUDIO, stimuli.screenSound(), "son_ecran", token, null);
            replaySound.run();
        }
    }

    /**
     * @return the cells in the order shown: all mixed when the positions are random, the empty slots too (rule of the
     * website, D21, 4/12/2026; they stayed in place before). Kept for the attempts after the first one.
     */
    private List<Cell> arrange(EvalScreen.Stimuli stimuli) {
        List<Cell> cells = new ArrayList<>(stimuli.cells());
        if (!stimuli.randomPositions()) {
            return cells;
        }
        for (int i = cells.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Cell swapped = cells.get(i);
            cells.set(i, cells.get(j));
            cells.set(j, swapped);
        }
        return cells;
    }

    /**
     * A cell selected: recorded, hidden or framed, its sound played; the screen ends once the number of selections
     * asked is reached.
     */
    private void onCellSelected(EvalScreen.Stimuli stimuli, EvalTarget target, String source, int token) {
        if (token != screenToken || gridDone) {
            return;
        }
        GridCell gridCell = gridCells.get(target);
        target.close();
        Cell cell = gridCell.cell();
        boolean counted = stimuli.rule() == EvalScreen.SelectionRule.ALL || cell.correct();
        Bounds bounds = target.getArea().getBoundsInParent();
        recorder.select(gridCell.position(), cell.label(), cell.correct(), source, counted, bounds.getCenterX(),
            bounds.getCenterY());
        stats.incrementNumberOfGoalsReached();

        if (stimuli.hideAfterSelection()) {
            gridCell.visuals().forEach(node -> node.setVisible(false));
        } else {
            // A selection kept on screen: framed in the main color (neutral: neither right nor wrong)
            Rectangle frame = GameStyle.targetCard(bounds.getMinX(), bounds.getMinY(), bounds.getWidth(),
                bounds.getHeight());
            frame.setStyle("-fx-fill: transparent; -fx-stroke: -gp-accent; -fx-stroke-width: "
                + Math.max(5, Math.min(bounds.getWidth(), bounds.getHeight()) * 0.03) + ";");
            gameContext.getChildren().add(frame);
        }

        gridDone = recorder.getCurrentScreen().getCountedSelections() >= stimuli.toSelect();
        if (gridDone) {
            setTargetsActive(false);
        }
        if (cell.sound() != null) {
            boolean block = gameContext.getConfiguration().isEvalSoundBlocksSelection();
            if (block && !gridDone) {
                soundBlocksSelection = true;
                setTargetsActive(false);
            }
            play(MediaFolder.AUDIO, cell.sound(), "son_case", token, () -> {
                if (gridDone) {
                    endScreen(EndReason.VALIDATED, token);
                } else if (soundBlocksSelection) {
                    soundBlocksSelection = false;
                    setTargetsActive(true);
                }
            }, () -> recorder.note(gridCell.position() + ":son non lu (" + cell.sound() + ")"));
        } else if (gridDone) {
            schedule(VALIDATION_PAUSE_MILLIS, token, () -> endScreen(EndReason.VALIDATED, token));
        }
    }

    // ----------------------------------------------------------------------------------------------------------------
    // Choice after a grid (EVAL_OPTIONS)

    /**
     * Shows the choice after a grid (modes other than classic): restart the grid or continue.
     */
    private void showChoice() {
        phase = Phase.OPTIONS;
        int token = ++screenToken;
        EvalOptions mode = gameContext.getConfiguration().getEvalOptions();
        proposedChoice = null;
        recorder.event("ecran_choix", EvalSessionRecorder.SYSTEM, "", null, null, mode.name());

        Dimension2D dimension = gameContext.getGamePanelDimensionProvider().getDimension2D();
        double width = dimension.getWidth() * 0.3;
        double height = dimension.getHeight() * 0.4;
        double y = (dimension.getHeight() - height) / 2;
        double fixation = gameContext.getConfiguration().getFixationLength();
        addChoiceButton(Choice.RESTART, "replay", translate("EvalRestart"), dimension.getWidth() * 0.12, y, width,
            height, mode, fixation, token);
        addChoiceButton(Choice.CONTINUE, "arrow_forward", translate("EvalContinue"),
            dimension.getWidth() * 0.88 - width, y, width, height, mode, fixation, token);
        activateAfterDelay(token);
    }

    /**
     * Adds a button of the choice: chosen by the examiner with the mouse; a fixation chooses in total autonomy,
     * proposes with the visual support, is only recorded with the oral support.
     */
    private void addChoiceButton(Choice choice, String icon, String text, double x, double y, double width,
                                 double height, EvalOptions mode, double fixationMillis, int token) {
        Rectangle button = roundedButton(x, y, width, height);
        Group label = buttonLabel(icon, text, x, y, width, height);
        gameContext.getChildren().addAll(button, label);
        choiceButtons.put(choice, button);

        // The examiner chooses with the mouse (when the input mode accepts it) or the keyboard
        button.addEventHandler(MouseEvent.MOUSE_CLICKED, e -> choose(choice, EvalSessionRecorder.MOUSE, token));

        String name = choice == Choice.RESTART ? "recommencer" : "continuer";
        // With the oral support, the gaze on the buttons is only recorded: the examiner chooses
        double fixation = mode == EvalOptions.Autonomie_Soutien_Oral ? -1 : fixationMillis;
        EvalTarget target = addTarget(button, name, fixation, (selected, source) -> {
            if (mode == EvalOptions.Autonomie_Total) {
                choose(choice, source, token);
            } else if (mode == EvalOptions.Autonomie_Soutien_Visuel) {
                propose(choice, source);
            }
        });
        choiceTargets.put(target, choice);
    }

    /**
     * Marks the choice proposed by the gaze of the participant (visual support), for the examiner to confirm.
     */
    private void propose(Choice choice, String source) {
        proposedChoice = choice;
        recorder.event("proposition", source, choice == Choice.RESTART ? "recommencer" : "continuer", null, null, "");
        // The proposed button: a thick border of the main color
        choiceButtons.forEach((buttonChoice, button) -> button.setStyle(buttonChoice == choice
            ? "-fx-fill: -gp-button; -fx-stroke: -gp-accent; -fx-stroke-width: " + unit() * 1.4 + ";"
            : ROUNDED_BUTTON_STYLE));
    }

    /**
     * Applies the choice, once: the same grid again, or the next screen.
     */
    private void choose(Choice choice, String source, int token) {
        if (phase != Phase.OPTIONS || token != screenToken) {
            return;
        }
        screenToken++;
        recorder.event("choix_option", source, choice == Choice.RESTART ? "recommencer" : "continuer", null, null, "");
        clearScreen();
        if (choice == Choice.CONTINUE) {
            screenIndex++;
        }
        showScreen();
    }

    // ----------------------------------------------------------------------------------------------------------------
    // Targets, timers, media

    /**
     * Adds a target on a shape of the game area; it becomes active after the delay before selection.
     */
    private EvalTarget addTarget(Rectangle area, String name, double fixationMillis,
                                 BiConsumer<EvalTarget, String> onSelected) {
        return addTarget(area, name, fixationMillis, false, onSelected);
    }

    /**
     * @param circleRing a circle ring around the target (the fixation cross) instead of a ring on its edge
     */
    private EvalTarget addTarget(Rectangle area, String name, double fixationMillis, boolean circleRing,
                                 BiConsumer<EvalTarget, String> onSelected) {
        Pane indicators = indicatorLayer();
        EvalTarget target = new EvalTarget(gameContext, area, name, fixationMillis, indicators, circleRing,
            new EvalTarget.Listener() {
            @Override
            public void onCrossing(EvalTarget crossed, String event, String source, double x, double y, long sampleTime) {
                if (recorder != null) {
                    long time = recorder.elapsedAt(sampleTime);
                    // The length of a visit on the cross in its exit (point 87)
                    String detail = crossed == crossTarget ? crossCrossing(event, source, time) : "";
                    recorder.eventAt(time, event, source, crossed.getName(), x, y, detail);
                }
            }

            @Override
            public void onSelected(EvalTarget selected, String source) {
                onSelected.accept(selected, source);
            }
        });
        targets.add(target);
        return target;
    }

    /**
     * @return the layer of the progress indicators, above everything of the screen
     */
    private Pane indicatorLayer() {
        if (indicatorLayer == null || !gameContext.getChildren().contains(indicatorLayer)) {
            indicatorLayer = new Pane();
            indicatorLayer.setMouseTransparent(true);
            indicatorLayer.setPickOnBounds(false);
            gameContext.getChildren().add(indicatorLayer);
        }
        indicatorLayer.toFront();
        return indicatorLayer;
    }

    /**
     * Activates the targets of the screen after the delay before selection of the settings.
     */
    private void activateAfterDelay(int token) {
        int delay = gameContext.getConfiguration().getDelayBeforeSelectionTime();
        Runnable activate = () -> {
            if (token == screenToken) {
                setTargetsActive(true);
            }
        };
        if (delay > 0) {
            schedule(delay, token, activate);
        } else {
            activate.run();
        }
    }

    /**
     * Activates or deactivates the targets; never active once the grid is done, while a sound blocks the selection or
     * once the time limit is reached (waiting for the end of a sound); while the menu Esc is open, kept for its closing.
     */
    private void setTargetsActive(boolean active) {
        if (active && (gridDone || soundBlocksSelection || endAfterMedia != null)) {
            return;
        }
        if (menuOpen) {
            // Restored when the menu closes
            deactivatedTargets.clear();
            if (active) {
                targets.stream().filter(target -> !target.isClosed()).forEach(deactivatedTargets::add);
            }
            return;
        }
        for (EvalTarget target : targets) {
            target.setActive(active);
        }
    }

    /**
     * Runs an action after a time, if the screen of the token is still shown; the time stops while the menu Esc is
     * open.
     */
    private void schedule(double millis, int token, Runnable action) {
        PauseTransition pause = new PauseTransition(Duration.millis(Math.max(1, millis)));
        pause.setOnFinished(e -> {
            timers.remove(pause);
            if (token == screenToken) {
                action.run();
            }
        });
        timers.add(pause);
        if (menuOpen) {
            pausedTimers.add(pause);
        } else {
            pause.play();
        }
    }

    /**
     * Plays a sound or a video of the evaluation.
     *
     * @param kind  name of the media in the events ("son", "video", "son_case"...)
     * @param onEnd called at the end of the media, or at once when it cannot be played
     * @return the player, null when the media cannot be played
     */
    private MediaPlayer play(MediaFolder folder, String fileName, String kind, int token, Runnable onEnd) {
        return play(folder, fileName, kind, token, onEnd, null);
    }

    /**
     * Same as {@link #play(MediaFolder, String, String, int, Runnable)}.
     *
     * @param onUnreadable called when the media cannot be read, before onEnd (null: nothing)
     */
    private MediaPlayer play(MediaFolder folder, String fileName, String kind, int token, Runnable onEnd,
                             Runnable onUnreadable) {
        Runnable unreadable = () -> {
            if (token == screenToken && onUnreadable != null) {
                onUnreadable.run();
            }
        };
        Runnable ended = () -> {
            if (token == screenToken && onEnd != null) {
                onEnd.run();
            }
        };
        try {
            Media media = new Media(definition.media(folder, fileName).toUri().toString());
            MediaPlayer player = new MediaPlayer(media);
            // The volume of the effects, changed in the menu (Esc) during the evaluation (17/11/2026)
            javafx.beans.property.DoubleProperty soundVolume = gameContext.getConfiguration().getEffectsVolumeProperty();
            if (soundVolume != null) {
                player.volumeProperty().bind(soundVolume);
            }
            players.add(player);
            playingSounds.put(player, fileName);
            player.setOnEndOfMedia(() -> {
                recorder.event("fin_" + kind, EvalSessionRecorder.SYSTEM, fileName, null, null, "");
                ended.run();
                soundEnded(player, token);
            });
            player.setOnError(() -> {
                recorder.event("erreur_media", EvalSessionRecorder.SYSTEM, fileName, null, null,
                    String.valueOf(player.getError()));
                reportUnreadableMedia(folder, fileName, token, INSTRUCTION_SOUND.equals(kind));
                unreadable.run();
                ended.run();
                soundEnded(player, token);
            });
            recorder.event("debut_" + kind, EvalSessionRecorder.SYSTEM, fileName, null, null, "");
            if (menuOpen) {
                pausedPlayers.add(player);
            } else {
                player.play();
            }
            return player;
        } catch (RuntimeException e) {
            log.warn("Cannot play {}", fileName, e);
            recorder.event("erreur_media", EvalSessionRecorder.SYSTEM, fileName, null, null, e.toString());
            reportUnreadableMedia(folder, fileName, token, INSTRUCTION_SOUND.equals(kind));
            unreadable.run();
            Platform.runLater(ended);
            return null;
        }
    }

    /**
     * A sound of the screen of the token has ended, or could not be read.
     */
    private void soundEnded(MediaPlayer player, int token) {
        if (token == screenToken) {
            playingSounds.remove(player);
            mediaEnded(token);
        }
    }

    /**
     * A video of the screen of the token has ended, or could not be read.
     */
    private void videoEnded(String fileName, int token) {
        if (token == screenToken) {
            playingVideos.remove(fileName);
            mediaEnded(token);
        }
    }

    /**
     * Starts a video of an instruction, with its own player (see {@link EvalVideoPlayer}), and its events.
     */
    private EvalVideoPlayer playVideo(String fileName, double width, double height, int token) {
        EvalVideoPlayer video = new EvalVideoPlayer(definition.media(MediaFolder.VIDEOS, fileName).toFile(), width, height,
            () -> {
                recorder.event("fin_video", EvalSessionRecorder.SYSTEM, fileName, null, null, "");
                videoEnded(fileName, token);
            },
            error -> {
                recorder.event("erreur_media", EvalSessionRecorder.SYSTEM, fileName, null, null, error);
                reportUnreadableMedia(MediaFolder.VIDEOS, fileName, token, true);
                videoEnded(fileName, token);
            });
        videos.add(video);
        playingVideos.add(fileName);
        // The volume of the effects, followed while the video plays (menu Esc, 17/11/2026)
        javafx.beans.property.DoubleProperty effectsVolume = gameContext.getConfiguration().getEffectsVolumeProperty();
        if (effectsVolume != null) {
            video.setVolume(effectsVolume.get());
        }
        if (effectsVolume != null && !videoVolumeFollowed) {
            videoVolumeFollowed = true;
            effectsVolume.addListener(new javafx.beans.value.WeakChangeListener<>(videoVolumeListener));
        }
        recorder.event("debut_video", EvalSessionRecorder.SYSTEM, fileName, null, null, "");
        if (menuOpen) {
            video.pause();
        }
        video.start();
        return video;
    }

    /**
     * Says that a media cannot be read, in the same way in a test and in a session (decisions of the maintainer, 5/11/2026).
     * The event is in the results too, when there are results.
     * <ul>
     * <li>The video, the sound or the image of an instruction with a delay: the message says that the evaluation goes on, and the next
     * screen comes after it has been read, whatever the delay: an empty screen would look like a bug;</li>
     * <li>the same without delay: nothing forces the next screen, and the message, which stays, gives the key to go on;</li>
     * <li>in both cases, the start button of the instruction is closed and greyed, so that the message is read;</li>
     * <li>a sound or an image of a grid: the message for a few seconds, and the screen goes on.</li>
     * </ul>
     *
     * @param contentOfTheScreen whether the media is the video, the sound or the image of an instruction
     */
    private void reportUnreadableMedia(MediaFolder folder, String fileName, int token, boolean contentOfTheScreen) {
        String media = switch (folder) {
            case VIDEOS -> translate("EvalVideoNotPlayable");
            case AUDIO -> translate("EvalSoundNotPlayable");
            default -> translate("EvalImageNotPlayable");
        };
        boolean withDelay = definition.screens().get(screenIndex) instanceof EvalScreen.Instruction instruction
            && instruction.autoAdvanceSeconds() != null;
        String next = !contentOfTheScreen ? translate("EvalMediaScreenContinues")
            : withDelay ? translate("EvalMediaContinuesAuto") : translate("EvalMediaPressSpace");
        String message = media.replace("{0}", fileName) + " " + next;
        // Later: the nodes of the screen, being built, must not cover the message
        Platform.runLater(() -> {
            if (token != screenToken) {
                return;
            }
            Group banner = showMediaErrorBanner(message);
            if (!contentOfTheScreen) {
                schedule(UNREADABLE_MEDIA_MESSAGE_MILLIS, token, () -> gameContext.getChildren().remove(banner));
                return;
            }
            instructionContentUnreadable = true;
            targets.forEach(EvalTarget::close);
            instructionButtonNodes.forEach(node -> node.setOpacity(DISABLED_BUTTON_OPACITY));
            if (withDelay) {
                schedule(UNREADABLE_MEDIA_NEXT_SCREEN_MILLIS, token, () -> endScreen(EndReason.UNREADABLE_MEDIA, token));
            }
        });
    }

    /**
     * Shows a message in the middle of the screen, under the previous ones of the screen. It takes neither the mouse nor the
     * gaze.
     *
     * @return the message, to be taken away
     */
    private Group showMediaErrorBanner(String message) {
        Dimension2D dimension = gameContext.getGamePanelDimensionProvider().getDimension2D();
        Group banner = GameStyle.card(message, unit() * 3, dimension.getWidth() * 0.8);
        Bounds bounds = banner.getLayoutBounds();
        if (mediaErrorBannerTop == 0) {
            mediaErrorBannerTop = (dimension.getHeight() - bounds.getHeight()) / 2;
        }
        banner.setLayoutX((dimension.getWidth() - bounds.getWidth()) / 2);
        banner.setLayoutY(mediaErrorBannerTop);
        banner.setMouseTransparent(true);
        mediaErrorBannerTop += bounds.getHeight() + unit();
        gameContext.getChildren().add(banner);
        return banner;
    }


    /**
     * @return the image of the evaluation reduced to fit in the size, null when it cannot be read
     */
    private ImageView imageView(MediaFolder folder, String fileName, double maxWidth, double maxHeight,
                                boolean contentOfTheScreen) {
        Image image = new Image(definition.media(folder, fileName).toUri().toString(), maxWidth, maxHeight, true,
            true, false);
        if (image.isError()) {
            log.warn("Cannot read the image {}", fileName, image.getException());
            recorder.event("erreur_media", EvalSessionRecorder.SYSTEM, fileName, null, null,
                String.valueOf(image.getException()));
            reportUnreadableMedia(folder, fileName, screenToken, contentOfTheScreen);
            return null;
        }
        return new ImageView(image);
    }

    /**
     * @return an invisible rectangle, the area of a target
     */
    private Rectangle transparentArea(double x, double y, double width, double height) {
        Rectangle area = new Rectangle(x, y, width, height);
        area.setFill(Color.TRANSPARENT);
        return area;
    }

    /**
     * Style of the buttons of the screens (start, restart, continue): a rounded card, light or dark as the setting
     * "Buttons of the evaluations" (24/11/2026), with a border of the main color.
     */
    private static final String ROUNDED_BUTTON_STYLE = "-fx-fill: -gp-button; -fx-stroke: -gp-accent;"
        + " -fx-stroke-width: 3;";

    /**
     * @return a hundredth of the smaller side of the game area: the sizes of the texts and buttons follow the screen
     */
    private double unit() {
        Dimension2D dimension = gameContext.getGamePanelDimensionProvider().getDimension2D();
        return Math.min(dimension.getWidth(), dimension.getHeight()) / 100;
    }

    /**
     * @return the card of a cell of a grid: white in both themes, as the cards to choose of the games (maintainer's
     * decision of 24/11/2026, point 29 of the tester's feedback: a picture with a transparent background no longer
     * shows the dark background through it); the target is the transparent area over it, so the card ignores the mouse
     */
    private static Rectangle gridCard(double x, double y, double width, double height) {
        Rectangle card = GameStyle.pictureCard(x, y, width, height);
        card.setMouseTransparent(true);
        return card;
    }

    /**
     * @return a message on a rounded card in the middle of the game area
     */
    private Group centeredCard(String content, double fontSize) {
        Dimension2D dimension = gameContext.getGamePanelDimensionProvider().getDimension2D();
        Group card = GameStyle.card(content, fontSize, dimension.getWidth() * 0.8);
        Bounds bounds = card.getLayoutBounds();
        card.setLayoutX((dimension.getWidth() - bounds.getWidth()) / 2);
        card.setLayoutY((dimension.getHeight() - bounds.getHeight()) / 2);
        return card;
    }

    /**
     * @return a button of the screens: a rounded card (its zone is the zone of the target)
     */
    private Rectangle roundedButton(double x, double y, double width, double height) {
        Rectangle button = new Rectangle(x, y, width, height);
        double arc = Math.min(width, height) * 0.4;
        button.setArcWidth(arc);
        button.setArcHeight(arc);
        button.setStrokeType(StrokeType.INSIDE);
        button.setStyle(ROUNDED_BUTTON_STYLE);
        return button;
    }

    /**
     * @return an icon (data/icons) and a text in the title font, centered in a button
     */
    private Group buttonLabel(String icon, String text, double x, double y, double width, double height) {
        double fontSize = Math.min(unit() * 4.5, height * 0.3);
        Text label = new Text(text);
        label.setFont(GameStyle.titleFont(fontSize));
        // The text of the buttons, seen on a light or a dark button
        label.setStyle(GameStyle.titleFontStyle(fontSize) + " " + GameStyle.BUTTON_TEXT_STYLE);
        double iconSize = fontSize * 1.3;
        SVGPath shape = GameStyle.icon(icon, iconSize);
        shape.setStyle("-fx-fill: -gp-accent;");
        Group iconGroup = new Group(shape);
        double gap = fontSize * 0.4;
        Bounds bounds = label.getLayoutBounds();
        double total = iconSize + gap + bounds.getWidth();
        double left = x + (width - total) / 2;
        iconGroup.setLayoutX(left);
        iconGroup.setLayoutY(y + (height - iconSize) / 2);
        label.setX(left + iconSize + gap - bounds.getMinX());
        label.setY(y + (height - bounds.getHeight()) / 2 - bounds.getMinY());
        Group group = new Group(iconGroup, label);
        group.setMouseTransparent(true);
        return group;
    }

    /**
     * @return a loudspeaker of the main color, its top left corner at (0, 0)
     */
    private static Group speakerIcon(double size) {
        SVGPath shape = GameStyle.icon("volume_up_fill1", size);
        shape.setStyle("-fx-fill: -gp-accent;");
        Group icon = new Group(shape);
        icon.setMouseTransparent(true);
        return icon;
    }

    /**
     * The color of the texts and of the fixation cross on the background (24/11/2026): the text of the theme of the
     * evaluations (it used to be black or white after the setting "Background color", removed).
     */
    private static final String FOREGROUND_STYLE = "-fx-fill: -gp-text;";

    private String translate(String key) {
        return gameContext.getTranslator().translate(key);
    }

    /**
     * Removes the content of the screen: targets, timers, media, nodes.
     */
    private void clearScreen() {
        targets.forEach(EvalTarget::close);
        targets.clear();
        gridCells.clear();
        choiceTargets.clear();
        choiceButtons.clear();
        timers.forEach(Animation::stop);
        timers.clear();
        pausedTimers.clear();
        players.forEach(player -> {
            player.stop();
            player.dispose();
        });
        players.clear();
        playingSounds.clear();
        playingVideos.clear();
        endAfterMedia = null;
        waitingForSounds = false;
        waitingForVideos = false;
        pausedPlayers.clear();
        videos.forEach(EvalVideoPlayer::dispose);
        videos.clear();
        deactivatedTargets.clear();
        instructionButtonNodes.clear();
        instructionContentUnreadable = false;
        replaySound = null;
        heatmapBackground = null;
        mediaErrorBannerTop = 0;
        indicatorLayer = null;
        gridDone = false;
        soundBlocksSelection = false;
        gameContext.clear();
    }

    // ----------------------------------------------------------------------------------------------------------------
    // Recording, keys, configuration menu

    private void installHandlers() {
        sceneRoot = gameContext.getPrimaryScene().getRoot();
        gazeRecorder = e -> {
            // One event per sample, fired on the root (see Stats)
            if (e.getSource() == sceneRoot && e.getTarget() == sceneRoot && isRecording()) {
                Point2D scene = sceneRoot.localToScene(e.getX(), e.getY());
                recordSample(EvalSessionRecorder.GAZE, scene, recorder.elapsedAt(e.getSampleTime()));
            }
        };
        mouseRecorder = e -> {
            if ((e.getEventType() == MouseEvent.MOUSE_MOVED || e.getEventType() == MouseEvent.MOUSE_DRAGGED)
                && isRecording() && !menuOpen) {
                recordSample(EvalSessionRecorder.MOUSE, new Point2D(e.getSceneX(), e.getSceneY()), recorder.elapsed());
            }
        };
        sceneRoot.addEventFilter(GazeEvent.ANY, gazeRecorder);
        sceneRoot.addEventFilter(MouseEvent.ANY, mouseRecorder);

        keyHandler = this::onKey;
        gameContext.getPrimaryScene().addEventHandler(KeyEvent.KEY_PRESSED, keyHandler);

        menuWatcher = new Timeline(new KeyFrame(Duration.millis(150), e -> watchMenu()));
        menuWatcher.setCycleCount(Animation.INDEFINITE);
        menuWatcher.play();
    }

    /**
     * @return whether the positions are recorded: during a screen or the choice after a grid
     */
    private boolean isRecording() {
        return recorder != null && (phase == Phase.SCREEN || phase == Phase.OPTIONS);
    }

    /**
     * Records a position of the gaze or of the mouse, in the game area, with the name of the target under it ("-" when
     * none).
     */
    private void recordSample(String source, Point2D scenePosition, long time) {
        Point2D position = gameContext.getRoot().sceneToLocal(scenePosition);
        if (position == null) {
            return;
        }
        String under = "-";
        for (EvalTarget target : targets) {
            if (target.getArea().isVisible() && target.getArea().getBoundsInParent().contains(position)) {
                under = target.getName();
                break;
            }
        }
        recorder.sample(time, source, position.getX(), position.getY(), under);
    }

    /**
     * The keys of the examiner: Space for the next screen, P to play the sound again; on the choice, R or Left to
     * restart, C or Right to continue, Enter for the choice proposed (else continue).
     */
    private void onKey(KeyEvent event) {
        KeyCode code = event.getCode();
        switch (phase) {
            case SCREEN -> {
                if (code == KeyCode.SPACE) {
                    event.consume();
                    recorder.event("touche", EvalSessionRecorder.KEYBOARD, "espace", null, null, "écran suivant");
                    endScreen(EndReason.EXAMINER, screenToken);
                } else if (code == KeyCode.P && replaySound != null && endAfterMedia == null) {
                    // Not once the time limit is reached while waiting for the end of a media: it would go on and on
                    recorder.event("touche", EvalSessionRecorder.KEYBOARD, "P", null, null, "son rejoué");
                    replaySound.run();
                }
            }
            case OPTIONS -> {
                if (code == KeyCode.R || code == KeyCode.LEFT) {
                    choose(Choice.RESTART, EvalSessionRecorder.KEYBOARD, screenToken);
                } else if (code == KeyCode.C || code == KeyCode.RIGHT) {
                    choose(Choice.CONTINUE, EvalSessionRecorder.KEYBOARD, screenToken);
                } else if (code == KeyCode.ENTER) {
                    choose(proposedChoice == null ? Choice.CONTINUE : proposedChoice, EvalSessionRecorder.KEYBOARD,
                        screenToken);
                }
            }
            default -> {
                // nothing
            }
        }
    }

    /**
     * Pauses the screen while the configuration menu is open, and resumes it when it closes.
     */
    private void watchMenu() {
        boolean open = Stats.isConfigMenuOpen();
        if (open == menuOpen || recorder == null) {
            return;
        }
        if (open) {
            recorder.event("menu_ouvert", EvalSessionRecorder.SYSTEM, "", null, null, "");
            pausedTimers.clear();
            for (Animation timer : timers) {
                if (timer.getStatus() == Animation.Status.RUNNING) {
                    timer.pause();
                    pausedTimers.add(timer);
                }
            }
            pausedPlayers.clear();
            for (MediaPlayer player : players) {
                if (player.getStatus() == MediaPlayer.Status.PLAYING) {
                    player.pause();
                    pausedPlayers.add(player);
                }
            }
            videos.forEach(EvalVideoPlayer::pause);
            deactivatedTargets.clear();
            for (EvalTarget target : targets) {
                if (target.isActive()) {
                    target.setActive(false);
                    deactivatedTargets.add(target);
                }
            }
            menuOpen = true;
        } else {
            menuOpen = false;
            recorder.event("menu_ferme", EvalSessionRecorder.SYSTEM, "", null, null, "");
            pausedTimers.forEach(Animation::play);
            pausedTimers.clear();
            pausedPlayers.forEach(MediaPlayer::play);
            pausedPlayers.clear();
            videos.forEach(EvalVideoPlayer::resume);
            deactivatedTargets.stream().filter(target -> !target.isClosed()).forEach(target -> target.setActive(true));
            deactivatedTargets.clear();
        }
    }

    /**
     * Saves the heatmaps of the current screen in the heatmaps folder of the session: its image with the heatmap of the
     * gaze, and the one of the mouse, drawn as those of GazePlay (grid of {@link #HEAT_MAP_COLUMNS} columns, colors and
     * opacity of the settings, legend on the right). One image per source of the inputs (4/12/2026: the mouse alone,
     * the gaze alone, or both), the image of the screen alone, without legend, for a source without position on it; a
     * screen without any position gets its image alone, without suffix. The images are taken here, written in the
     * background.
     */
    private void saveHeatmaps() {
        if (sessionFolder == null || screenshotWriter == null || screenshotWriter.isShutdown()) {
            return;
        }
        try {
            EvalSessionRecorder.ScreenRecord screen = recorder.getCurrentScreen();
            if (screen == null) {
                return;
            }
            Configuration config = gameContext.getConfiguration();
            BufferedImage screenshot = SwingFXUtils.fromFXImage(
                heatmapBackground != null ? heatmapBackground : gameContext.getRoot().snapshot(null, null), null);
            List<EvalSessionRecorder.Sample> samples = recorder.samplesOf(screen.getScreen(), screen.getAttempt());
            Path folder = sessionFolder.resolve(HEATMAPS_FOLDER);
            String prefix = String.format("ecran-%02d-%s-essai-%d", screen.getScreen(), screen.getType(),
                screen.getAttempt());
            if (samples.isEmpty()) {
                screenshotWriter.execute(() -> writeImage(screenshot, folder.resolve(prefix + ".png")));
                return;
            }
            for (String source : List.of(EvalSessionRecorder.GAZE, EvalSessionRecorder.MOUSE)) {
                if (!recorder.records(source)) {
                    continue;
                }
                List<EvalSessionRecorder.Sample> ofSource = samples.stream()
                    .filter(sample -> sample.source().equals(source)).toList();
                Path file = folder.resolve(prefix + "-" + source + ".png");
                if (ofSource.isEmpty()) {
                    screenshotWriter.execute(() -> writeImage(screenshot, file));
                    continue;
                }
                HeatMapGrid grid = new HeatMapGrid(screenshot.getWidth(), screenshot.getHeight(),
                    screenshot.getWidth() / (double) HEAT_MAP_COLUMNS);
                ofSource.forEach(sample -> grid.add((int) sample.x(), (int) sample.y()));
                HeatMap heatMap = new HeatMap(grid.counts(), heatMapOpacity(config), heatMapColors(config));
                BufferedImage heat = SwingFXUtils.fromFXImage(heatMap.getImage(), null);
                BufferedImage key = SwingFXUtils.fromFXImage(
                    heatMap.getColorKey(Math.max(20, screenshot.getWidth() / 20), Math.max(40, screenshot.getHeight() / 2)),
                    null);
                screenshotWriter.execute(() -> writeImage(withHeatMap(screenshot, heat, key), file));
            }
        } catch (RuntimeException e) {
            log.warn("Cannot save the heatmaps of the screen", e);
        }
    }

    /**
     * @return the image of the screen with the heatmap, smoothed, over it and its legend on the right (as
     * {@code Stats.addHeatMapToMetrics})
     */
    private static BufferedImage withHeatMap(BufferedImage screenshot, BufferedImage heat, BufferedImage key) {
        BufferedImage result = new BufferedImage(screenshot.getWidth(), screenshot.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = result.createGraphics();
        graphics.drawImage(screenshot, 0, 0, null);
        Kernel kernel = new Kernel(3, 3,
            new float[]{1 / 16f, 1 / 8f, 1 / 16f, 1 / 8f, 1 / 4f, 1 / 8f, 1 / 16f, 1 / 8f, 1 / 16f});
        BufferedImage smoothed = new ConvolveOp(kernel).filter(heat, null);
        graphics.drawImage(smoothed, 0, 0, screenshot.getWidth(), screenshot.getHeight(), null);
        graphics.drawImage(key, result.getWidth() - key.getWidth(), (result.getHeight() - key.getHeight()) / 2, null);
        graphics.dispose();
        return result;
    }

    private static void writeImage(BufferedImage image, Path file) {
        try {
            Files.createDirectories(file.getParent());
            ImageIO.write(image, "png", file.toFile());
        } catch (IOException e) {
            log.warn("Cannot write {}", file, e);
        }
    }

    /**
     * @return the opacity of the heatmaps of the settings, 0.7 by default
     */
    private static double heatMapOpacity(Configuration config) {
        Double opacity = config.getHeatMapOpacity();
        return opacity == null ? 0.7 : opacity;
    }

    /**
     * @return the colors of the heatmaps of the settings (from the coldest), default ones when fewer than two
     */
    private static List<Color> heatMapColors(Configuration config) {
        List<Color> colors = config.getHeatMapColors();
        if (colors == null || colors.size() < 2) {
            return List.of(Color.BLUE, Color.CYAN, Color.LIME, Color.YELLOW, Color.RED);
        }
        return colors;
    }

    /**
     * Clears the screen and removes the listeners of the gaze, the mouse, the keyboard and the menu Esc.
     */
    private void cleanUp() {
        clearScreen();
        if (menuWatcher != null) {
            menuWatcher.stop();
            menuWatcher = null;
        }
        if (sceneRoot != null) {
            sceneRoot.removeEventFilter(GazeEvent.ANY, gazeRecorder);
            sceneRoot.removeEventFilter(MouseEvent.ANY, mouseRecorder);
            sceneRoot = null;
        }
        if (keyHandler != null) {
            gameContext.getPrimaryScene().removeEventHandler(KeyEvent.KEY_PRESSED, keyHandler);
            keyHandler = null;
        }
        menuOpen = false;
    }

    /**
     * Ends the session when the game is left before its end (its results are written, marked as interrupted), and
     * frees the screen.
     */
    @Override
    public void dispose() {
        // Left while FFmpeg was getting ready: the first screen must not come after that
        launches++;
        if (phase != Phase.END && phase != Phase.MESSAGE) {
            finishSession(false);
        }
        cleanUp();
    }
}
