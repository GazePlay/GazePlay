package net.gazeplay.games.gazeplayEval;

import javafx.application.Platform;
import javafx.geometry.Dimension2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import net.gazeplay.GamePanelDimensionProvider;
import net.gazeplay.IGameContext;
import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.configuration.EvalOptions;
import net.gazeplay.commons.eval.EvalLibrary;
import net.gazeplay.commons.gamevariants.GazeplayEvalGameVariant;
import net.gazeplay.commons.gaze.devicemanager.GazeDeviceManager;
import net.gazeplay.commons.ui.Translator;
import net.gazeplay.commons.utils.games.GazePlayDirectories;
import net.gazeplay.commons.utils.stats.Stats;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.util.WaitForAsyncUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Sessions of GazePlay Eval without window: an evaluation in the format of the website is played to its end (the
 * mouse selects an image), and its results are written. The evaluations folder is the one of the hermetic test folder
 * (build/test-home).
 */
@ExtendWith(ApplicationExtension.class)
class GazeplayEvalTest {

    /** The games launched by a test, closed after it (18/11/2026). */
    @org.junit.jupiter.api.extension.RegisterExtension
    final net.gazeplay.games.LaunchedGames launchedGames = new net.gazeplay.games.LaunchedGames();

    /** One screen, which ends by itself. */
    private static final String QUICK_EVALUATION = """
        [{"Type": "transition", "Mettre un temps avant passage à l'écran suivant": true, "Combien de temps": 0.1,
          "Mettre une croix de fixation": true, "Mettre un temps de fixation": false,
          "Combien de temps de fixation": 0}]
        """;

    /** One screen, which ends by itself, with an image that cannot be read. */
    private static final String UNREADABLE_IMAGE_EVALUATION = """
        [{"Type": "instruction", "Mettre un temps avant passage à l'écran suivant": true, "Combien de temps": 0.5,
          "Ajouter un media": true, "Type de media": "Image", "Nom du fichier": "illisible.png",
          "Mettre un temps de fixation": false, "Combien de temps de fixation": 0}]
        """;

    private Pane gameArea;
    private Scene scene;
    private IGameContext gameContext;
    private Configuration config;
    private Stats stats;
    private String evaluationName;
    /** The sessions in the results folder before the test: the folder is shared by the tests of the class. */
    private List<Path> sessionsBefore;

    @Start
    void start(Stage stage) {
        gameArea = new Pane();
        scene = new Scene(new Pane(gameArea), 800, 600);
        stage.setScene(scene);
        stage.show();
    }

    @BeforeEach
    void setUp() throws IOException {
        evaluationName = "Test passation " + UUID.randomUUID();
        sessionsBefore = sessions();
        config = mock(Configuration.class);
        when(config.getDelayBeforeSelectionTime()).thenReturn(0);
        when(config.getEvalOptions()).thenReturn(EvalOptions.Classique);
        when(config.isEvalSoundBlocksSelection()).thenReturn(true);
        when(config.isEvalFullResultsEnabled()).thenReturn(true);
        when(config.getProgressBarSize()).thenReturn(50);
        when(config.getProgressBarColor()).thenReturn("#00FF00");
        when(config.getEyeTracker()).thenReturn("mouse_control");
        when(config.getFixationLength()).thenReturn(100);
        when(config.getUserName()).thenReturn("");
        when(config.getHeatMapOpacity()).thenReturn(0.7);
        when(config.getHeatMapColors()).thenReturn(List.of(Color.BLUE, Color.YELLOW, Color.RED));

        Translator translator = mock(Translator.class);
        when(translator.translate(anyString())).thenAnswer(invocation -> invocation.getArgument(0));

        GamePanelDimensionProvider dimension = mock(GamePanelDimensionProvider.class);
        when(dimension.getDimension2D()).thenReturn(new Dimension2D(800, 600));

        stats = mock(Stats.class);
        gameContext = mock(IGameContext.class);
        when(gameContext.getConfiguration()).thenReturn(config);
        when(gameContext.getTranslator()).thenReturn(translator);
        when(gameContext.getGamePanelDimensionProvider()).thenReturn(dimension);
        when(gameContext.getGazeDeviceManager()).thenReturn(mock(GazeDeviceManager.class));
        when(gameContext.getChildren()).thenAnswer(invocation -> gameArea.getChildren());
        when(gameContext.getRoot()).thenReturn(gameArea);
        when(gameContext.getPrimaryScene()).thenReturn(scene);
        org.mockito.Mockito.doAnswer(invocation -> {
            gameArea.getChildren().clear();
            return null;
        }).when(gameContext).clear();
    }

    @AfterEach
    void tearDown() throws IOException {
        deleteRecursively(EvalLibrary.evaluationFolder(evaluationName));
        for (Path session : newSessions()) {
            deleteRecursively(session);
        }
    }

    /**
     * Decision of the maintainer of 13/11/2026: during an evaluation, and during the test of an evaluation, the menu
     * (Esc) has only the volume, Resume and Quit, not the settings of the games (the full screen, greyed there since
     * 5/11/2026, is no longer in the menu since 17/11/2026).
     */
    @Test
    void shouldOfferOnlyTheVolumeAndQuitInTheMenu() throws Exception {
        createEvaluation("[]", "[]");
        GazeplayEvalGameVariant variant = new GazeplayEvalGameVariant(evaluationName);

        assertFalse(new GazeplayEval(gameContext, variant, stats).offersGameSettings());
        assertFalse(GazeplayEval.test(gameContext, variant, stats).offersGameSettings());
    }

    /**
     * Tester's feedback of 2/12/2026 (D20): the menu (Esc) shows the name of the evaluation and the way it is taken,
     * translated; during its test too.
     */
    @Test
    void shouldGiveTheMenuTheNameAndTheWayOfTaking() throws Exception {
        createEvaluation("[]", QUICK_EVALUATION);
        GazeplayEvalGameVariant variant = new GazeplayEvalGameVariant(evaluationName);
        when(config.getEvalOptions()).thenReturn(EvalOptions.Autonomie_Soutien_Visuel);
        when(gameContext.getTranslator().translate("EvalOptions_Autonomie_Soutien_Visuel"))
            .thenReturn("Autonomie soutien visuel");

        for (GazeplayEval eval : List.of(new GazeplayEval(gameContext, variant, stats),
            GazeplayEval.test(gameContext, variant, stats))) {
            java.util.SequencedMap<String, String> information = eval.menuInformation();
            assertEquals(List.of("EvalMenuEvaluation", "EvalOptions"), List.copyOf(information.keySet()));
            assertFalse(information.get("EvalMenuEvaluation").isBlank());
            assertEquals("Autonomie soutien visuel", information.get("EvalOptions"));
        }
    }

    @Test
    void shouldPlayAnEvaluationToItsEndAndWriteItsResults() throws Exception {
        createEvaluation("[]", """
            [{"Type": "transition", "Mettre un temps avant passage à l'écran suivant": true, "Combien de temps": 0.2,
              "Mettre une croix de fixation": true, "Mettre un temps de fixation": false,
              "Combien de temps de fixation": 0},
             {"Type": "stimuli", "Nombre de lignes": 1, "Nombre de colonnes": 2,
              "Mettre un temps avant passage à l'écran suivant": false, "Combien de temps": 10,
              "Combien de temps de fixation": 0.2, "Choix de sélection": "Tout", "Combien à sélectionner": 1,
              "Position stimuli aléatoire": false, "Caché stimuli après selection": false, "Mettre un son": false,
              "Nom du fichier": "",
              "Liste des stimuli": {"0": {"imageName": "rouge.png", "soundName": "", "goodAnswer": false},
                                    "1": {"imageName": "bleu.png", "soundName": "", "goodAnswer": true}}}]
            """);
        GazeplayEval eval = new GazeplayEval(gameContext, new GazeplayEvalGameVariant(evaluationName), stats);

        Platform.runLater(eval::launch);

        // The grid appears after the transition: two images, each with its target
        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS, () -> imageTargets().size() == 2);
        Rectangle blue = imageTargets().get(1);
        double x = blue.getBoundsInParent().getCenterX();
        double y = blue.getBoundsInParent().getCenterY();
        Platform.runLater(() -> {
            // The mouse moves over the blue image (recorded, for the heatmap), then enters it
            scene.getRoot().fireEvent(new MouseEvent(MouseEvent.MOUSE_MOVED, x, y, x, y, MouseButton.NONE, 0, false,
                false, false, false, false, false, false, false, false, false, null));
            blue.fireEvent(mouse(MouseEvent.MOUSE_ENTERED));
        });

        verify(gameContext, timeout(10_000)).showRoundStats(stats, eval);
        Path session = singleSession();
        String day = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        assertEquals(day, session.getParent().getFileName().toString());
        assertTrue(session.getFileName().toString().matches(day + "_\\d{2}-\\d{2}-\\d{2}_Test passation .*"),
            session.toString());
        List<String> results = Files.readAllLines(session.resolve("resultats.csv"), StandardCharsets.UTF_8);
        assertEquals(3, results.size(), results.toString());
        assertTrue(results.get(1).startsWith("1;1;transition;"), results.get(1));
        assertTrue(results.get(1).contains(";délai écoulé;"), results.get(1));
        assertTrue(results.get(2).startsWith("2;1;stimuli;"), results.get(2));
        // The cells named by what they hold (format 4), the column Informations last, empty
        String blue2 = "L1C2:avec-image(bleu.png)+sans-son";
        assertTrue(results.get(2).contains(";validé;1;2;Tout;1;L1C1:avec-image(rouge.png)+sans-son | " + blue2 + ";"
            + blue2 + ";" + blue2 + ";souris;"), results.get(2));
        assertTrue(results.get(2).endsWith(";"), results.get(2));
        assertTrue(results.get(0).endsWith(";Informations"), results.get(0));
        List<String> events = Files.readAllLines(session.resolve("evenements.csv"), StandardCharsets.UTF_8);
        assertTrue(events.stream().anyMatch(line -> line.contains(";entree;souris;" + blue2 + ";")), events.toString());
        assertTrue(events.stream().anyMatch(line -> line.contains(";selection;souris;" + blue2 + ";")),
            events.toString());
        assertTrue(Files.exists(session.resolve("resultats.xlsx")));
        // A heatmap for each screen: of the mouse on the grid, the image alone on the transition (no position)
        assertTrue(Files.exists(session.resolve("heatmaps").resolve("ecran-02-stimuli-essai-1-souris.png")));
        assertTrue(Files.exists(session.resolve("heatmaps").resolve("ecran-01-transition-essai-1.png")));
        assertFalse(Files.exists(session.resolve("heatmaps").resolve("ecran-02-stimuli-essai-1-regard.png")));
        List<String> samples = Files.readAllLines(session.resolve("echantillons.csv"), StandardCharsets.UTF_8);
        assertTrue(samples.stream().anyMatch(line -> line.endsWith(";souris;" + Math.round(x) + ";" + Math.round(y)
            + ";" + blue2)), samples.toString());
        assertTrue(Files.readString(session.resolve("session.json")).contains("\"terminee\": true"));

        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * D21 (website of 4/12/2026, format 4): an empty frame shown is a target, a correct answer here; a place not shown
     * is no target, its image not shown; an image that cannot be read leaves an empty frame, without any icon, and is
     * written in the column Informations.
     */
    @Test
    void shouldShowAnEmptyFrameAndNoPlaceNotShown() throws Exception {
        createEvaluation("[]", """
            [{"Type": "stimuli", "Nombre de lignes": 1, "Nombre de colonnes": 3,
              "Mettre un temps avant passage à l'écran suivant": false, "Combien de temps": 10,
              "Combien de temps de fixation": 0.1, "Choix de sélection": "BonneReponse", "Combien à sélectionner": 1,
              "Position stimuli aléatoire": false, "Caché stimuli après selection": false, "Mettre un son": false,
              "Nom du fichier": "",
              "Liste des stimuli": {
                "0": {"imageName": "", "soundName": "", "goodAnswer": true, "visible": true},
                "1": {"imageName": "rouge.png", "soundName": "", "goodAnswer": false, "visible": false},
                "2": {"imageName": "illisible.png", "soundName": "", "goodAnswer": false, "visible": true}}}]
            """);
        Files.writeString(EvalLibrary.evaluationFolder(evaluationName).resolve("images").resolve("illisible.png"),
            "not an image");
        GazeplayEval eval = new GazeplayEval(gameContext, new GazeplayEvalGameVariant(evaluationName), stats);

        Platform.runLater(eval::launch);

        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS, () -> imageTargets().size() == 2);
        assertTrue(find(ImageView.class).isEmpty(), "neither the image not shown nor the one not read");
        assertTrue(find(javafx.scene.shape.SVGPath.class).isEmpty(), "no icon in the empty frames");
        Rectangle empty = imageTargets().get(0);
        Platform.runLater(() -> empty.fireEvent(mouse(MouseEvent.MOUSE_ENTERED)));

        verify(gameContext, timeout(10_000)).showRoundStats(stats, eval);
        List<String> results = Files.readAllLines(singleSession().resolve("resultats.csv"), StandardCharsets.UTF_8);
        String row = results.get(1);
        assertTrue(row.contains(";L1C1:sans-image+sans-son | L1C2:- | L1C3:avec-image(illisible.png)+sans-son;"
            + "L1C1:sans-image+sans-son;L1C1:sans-image+sans-son;souris;"), row);
        assertTrue(row.contains(";1;0;oui;"), row);
        assertTrue(row.endsWith(";L1C3:image non lue (illisible.png)"), row);
        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * Maintainer's feedback of 4/12/2026: the empty frames were larger than the cards of the images. Every card of a
     * screen takes the size of the largest one (the width of the widest image, the height of the highest), each image
     * centred in its card; the target is the card.
     */
    @Test
    void shouldGiveAllTheCardsOfAScreenTheSameSize() throws Exception {
        createEvaluation("[]", """
            [{"Type": "stimuli", "Nombre de lignes": 1, "Nombre de colonnes": 3,
              "Mettre un temps avant passage à l'écran suivant": false, "Combien de temps": 10,
              "Combien de temps de fixation": 0.1, "Choix de sélection": "Tout", "Combien à sélectionner": 1,
              "Position stimuli aléatoire": false, "Caché stimuli après selection": false, "Mettre un son": false,
              "Nom du fichier": "",
              "Liste des stimuli": {
                "0": {"imageName": "rouge.png", "soundName": "", "goodAnswer": true, "visible": true},
                "1": {"imageName": "", "soundName": "", "goodAnswer": false, "visible": true},
                "2": {"imageName": "haute.png", "soundName": "", "goodAnswer": false, "visible": true}}}]
            """);
        image(EvalLibrary.evaluationFolder(evaluationName).resolve("images").resolve("haute.png"),
            java.awt.Color.GREEN, 40, 60);
        GazeplayEval eval = new GazeplayEval(gameContext, new GazeplayEvalGameVariant(evaluationName), stats);

        Platform.runLater(eval::launch);

        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS, () -> imageTargets().size() == 3);
        List<Rectangle> targets = imageTargets();
        // A game of 800 x 600: three cells of 266 x 600, the images as wide as a cell, less high
        double cellHeight = 600;
        for (Rectangle target : targets) {
            assertEquals(targets.get(0).getWidth(), target.getWidth(), 0.01);
            assertEquals(targets.get(0).getHeight(), target.getHeight(), 0.01);
        }
        // Not the whole place of the cell: the size of the cards of the images
        assertTrue(targets.get(1).getHeight() < cellHeight * 0.85, "the empty frame takes the whole cell");
        // Wider than the tall image, higher than the wide one: the largest of each
        ImageView red = onFx(() -> find(ImageView.class).stream()
            .filter(view -> view.getImage().getUrl().endsWith("rouge.png")).findFirst().orElseThrow());
        ImageView tall = onFx(() -> find(ImageView.class).stream()
            .filter(view -> view.getImage().getUrl().endsWith("haute.png")).findFirst().orElseThrow());
        assertTrue(targets.get(0).getHeight() > red.getImage().getHeight() + 1, "the height of the tall image");
        assertTrue(targets.get(0).getWidth() > tall.getImage().getWidth() + 1, "the width of the wide image");
        // Each image centred in its card
        for (int i : new int[]{0, 2}) {
            ImageView view = i == 0 ? red : tall;
            Rectangle target = targets.get(i);
            assertEquals(target.getX() + target.getWidth() / 2, view.getLayoutX() + view.getImage().getWidth() / 2,
                0.01);
            assertEquals(target.getY() + target.getHeight() / 2, view.getLayoutY() + view.getImage().getHeight() / 2,
                0.01);
        }
        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * Tester's feedback, point 87 (format 2): the zone of a cross not to be fixated is followed too; each exit gives
     * the length of the visit, a visit not over ends with the screen, and "temps_croix" gives the total of each source;
     * the samples on the cross have it as target.
     */
    @Test
    void shouldFollowTheGazeOnACrossNotToBeFixated() throws Exception {
        createEvaluation("[]", """
            [{"Type": "transition", "Mettre un temps avant passage à l'écran suivant": true, "Combien de temps": 1.2,
              "Mettre une croix de fixation": true, "Mettre un temps de fixation": false,
              "Combien de temps de fixation": 0}]
            """);
        GazeplayEval eval = new GazeplayEval(gameContext, new GazeplayEvalGameVariant(evaluationName), stats);

        Platform.runLater(eval::launch);
        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS, () -> imageTargets().size() == 1);
        Rectangle cross = imageTargets().get(0);
        double x = cross.getBoundsInParent().getCenterX();
        double y = cross.getBoundsInParent().getCenterY();
        Platform.runLater(() -> {
            scene.getRoot().fireEvent(new MouseEvent(MouseEvent.MOUSE_MOVED, x, y, x, y, MouseButton.NONE, 0, false,
                false, false, false, false, false, false, false, false, false, null));
            cross.fireEvent(mouse(MouseEvent.MOUSE_ENTERED));
        });
        WaitForAsyncUtils.sleep(200, TimeUnit.MILLISECONDS);
        Platform.runLater(() -> cross.fireEvent(mouse(MouseEvent.MOUSE_EXITED)));
        WaitForAsyncUtils.sleep(100, TimeUnit.MILLISECONDS);
        // Back on the cross until the end of the screen
        Platform.runLater(() -> cross.fireEvent(mouse(MouseEvent.MOUSE_ENTERED)));

        verify(gameContext, timeout(10_000)).showRoundStats(stats, eval);
        Path session = singleSession();
        List<String> events = Files.readAllLines(session.resolve("evenements.csv"), StandardCharsets.UTF_8);
        List<String> exits = events.stream().filter(line -> line.contains(";sortie;souris;croix;")).toList();
        assertEquals(2, exits.size(), events.toString());
        long first = Long.parseLong(exits.get(0).replaceAll(".*;(\\d+) ms$", "$1"));
        long second = Long.parseLong(exits.get(1).replaceAll(".*;(\\d+) ms$", "$1"));
        assertTrue(first >= 150 && first < 1000, exits.get(0));
        assertTrue(second > 0, exits.get(1));
        assertEquals(2, events.stream().filter(line -> line.contains(";entree;souris;croix;")).count());
        String mouseTime = events.stream().filter(line -> line.contains(";temps_croix;souris;croix;")).findFirst()
            .orElseThrow();
        assertTrue(mouseTime.endsWith(";" + (first + second) + " ms en 2 passages"), mouseTime);
        // The mouse alone (mouse_control): no line of the gaze, not even 0 ms (decision of the maintainer, 4/12/2026)
        assertTrue(events.stream().noneMatch(line -> line.contains(";regard;")), events.toString());
        // In order: the last exit, the times, then the end of the screen
        int lastExit = events.indexOf(exits.get(1));
        int end = events.indexOf(events.stream().filter(line -> line.contains(";fin_ecran;")).findFirst().orElseThrow());
        assertTrue(lastExit < events.indexOf(mouseTime) && events.indexOf(mouseTime) < end, events.toString());
        List<String> samples = Files.readAllLines(session.resolve("echantillons.csv"), StandardCharsets.UTF_8);
        assertTrue(samples.stream().anyMatch(line -> line.endsWith(";souris;" + Math.round(x) + ";" + Math.round(y)
            + ";croix")), samples.toString());
        assertTrue(Files.readString(session.resolve("session.json")).contains("\"formatVersion\": 4"));
        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * Point 87: a cross to be fixated, its fixation validated: the visit ends with the screen, after the validation.
     */
    @Test
    void shouldEndTheVisitOfACrossFixated() throws Exception {
        createEvaluation("[]", """
            [{"Type": "transition", "Mettre un temps avant passage à l'écran suivant": false, "Combien de temps": 0,
              "Mettre une croix de fixation": true, "Mettre un temps de fixation": true,
              "Combien de temps de fixation": 0.2}]
            """);
        GazeplayEval eval = new GazeplayEval(gameContext, new GazeplayEvalGameVariant(evaluationName), stats);

        Platform.runLater(eval::launch);
        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS, () -> imageTargets().size() == 1);
        Rectangle cross = imageTargets().get(0);
        Platform.runLater(() -> cross.fireEvent(mouse(MouseEvent.MOUSE_ENTERED)));

        verify(gameContext, timeout(10_000)).showRoundStats(stats, eval);
        List<String> events = Files.readAllLines(singleSession().resolve("evenements.csv"), StandardCharsets.UTF_8);
        int validated = indexOf(events, ";fixation_validee;souris;croix;");
        int exit = indexOf(events, ";sortie;souris;croix;");
        int time = indexOf(events, ";temps_croix;souris;croix;");
        assertTrue(validated >= 0 && validated < exit && exit < time, events.toString());
        assertTrue(events.get(time).endsWith(" ms en 1 passage"), events.get(time));
        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();
    }

    private static int indexOf(List<String> lines, String part) {
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).contains(part)) {
                return i;
            }
        }
        return -1;
    }

    @Test
    void shouldAskTheParticipantAndWriteAnInterruptedSession() throws Exception {
        createEvaluation("[\"Prénom\"]", """
            [{"Type": "instruction", "Mettre un temps avant passage à l'écran suivant": false, "Combien de temps": 0,
              "Ajouter un media": true, "Type de media": "Texte", "Nom du fichier": "Regarde bien",
              "Mettre un temps de fixation": true, "Combien de temps de fixation": 5},
             {"Type": "transition", "Mettre un temps avant passage à l'écran suivant": false, "Combien de temps": 0,
              "Mettre une croix de fixation": true, "Mettre un temps de fixation": true,
              "Combien de temps de fixation": 5}]
            """);
        GazeplayEval eval = new GazeplayEval(gameContext, new GazeplayEvalGameVariant(evaluationName), stats);

        Platform.runLater(eval::launch);
        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS, () -> !find(TextField.class).isEmpty());
        Platform.runLater(() -> {
            find(TextField.class).get(0).setText("Léa");
            startButton().fire();
        });
        // The instruction: its text and its start button
        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS,
            () -> find(Text.class).stream().anyMatch(text -> text.getText().equals("Regarde bien")));
        // The examiner goes to the next screen, then the game is left
        Platform.runLater(() -> key(KeyCode.SPACE));
        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS,
            () -> find(Text.class).stream().noneMatch(text -> text.getText().equals("Regarde bien")));
        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();

        Path session = singleSession();
        List<String> results = Files.readAllLines(session.resolve("resultats.csv"), StandardCharsets.UTF_8);
        assertTrue(results.get(1).contains(";passé par l'examinateur;"), results.get(1));
        assertTrue(results.get(2).startsWith("2;1;transition;"), results.get(2));
        assertTrue(results.get(2).contains(";interrompu;"), results.get(2));
        String json = Files.readString(session.resolve("session.json"));
        assertTrue(json.contains("\"Prénom\": \"Léa\""), json);
        assertTrue(json.contains("\"terminee\": false"), json);
    }

    /**
     * The participant form starts with its "Start" button only (maintainer's decision of 29/10/2026): Enter, in a field
     * or on the scene, no longer starts, and the hint about the key is gone.
     */
    @Test
    void shouldStartTheFormWithItsButtonOnly() throws Exception {
        createEvaluation("[\"Prénom\"]", """
            [{"Type": "instruction", "Mettre un temps avant passage à l'écran suivant": false, "Combien de temps": 0,
              "Ajouter un media": true, "Type de media": "Texte", "Nom du fichier": "Regarde bien",
              "Mettre un temps de fixation": false, "Combien de temps de fixation": 0}]
            """);
        GazeplayEval eval = new GazeplayEval(gameContext, new GazeplayEvalGameVariant(evaluationName), stats);

        Platform.runLater(eval::launch);
        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS, () -> !find(TextField.class).isEmpty());
        WaitForAsyncUtils.asyncFx(() -> {
            TextField field = find(TextField.class).get(0);
            field.setText("Léa");
            field.requestFocus();
            KeyEvent.fireEvent(field, new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ENTER, false, false,
                false, false));
            key(KeyCode.ENTER);
        }).get();
        WaitForAsyncUtils.waitForFxEvents();

        assertFalse(find(TextField.class).isEmpty(), "Enter does not start the session");
        // The form gets the mouse of the examiner even with the eye tracker alone; the screens of the evaluation do not
        assertEquals(Boolean.TRUE, gameArea.getChildren().get(0).getProperties()
            .get(net.gazeplay.IGameContext.MOUSE_ALLOWED_PROPERTY));
        assertEquals("EvalStartButton", startButton().getText());
        assertTrue(find(Text.class).stream().noneMatch(text -> text.getText().equals("EvalFormHint")));

        Platform.runLater(() -> startButton().fire());
        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS,
            () -> find(Text.class).stream().anyMatch(text -> text.getText().equals("Regarde bien")));
        assertTrue(gameArea.getChildren().stream()
            .noneMatch(node -> node.getProperties().containsKey(net.gazeplay.IGameContext.MOUSE_ALLOWED_PROPERTY)));
        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();
    }

    private Button startButton() {
        return find(Button.class).get(0);
    }

    /**
     * The fields of the participant form handle their keys: Backspace used to be consumed with the other keys (so that
     * the quit key, removed since, did not leave the game), and could not erase a letter.
     */
    @Test
    void shouldEraseALetterOfTheForm() throws Exception {
        createEvaluation("[\"Prénom\"]", """
            [{"Type": "transition", "Mettre un temps avant passage à l'écran suivant": false, "Combien de temps": 0,
              "Mettre une croix de fixation": true, "Mettre un temps de fixation": false,
              "Combien de temps de fixation": 0}]
            """);
        GazeplayEval eval = new GazeplayEval(gameContext, new GazeplayEvalGameVariant(evaluationName), stats);

        Platform.runLater(eval::launch);
        // The keys of a field are handled by its skin, created at the first pulse after the form is shown: a key sent
        // before it was lost, and the letter not erased (intermittent failure under JDK 26 in the CI, 4/12/2026).
        // The form also asks the focus for its first field in a Platform.runLater: let it run first
        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS,
            () -> find(TextField.class).stream().findFirst().map(f -> f.getSkin() != null).orElse(false));
        WaitForAsyncUtils.waitForFxEvents();
        TextField field = WaitForAsyncUtils.asyncFx(() -> {
            TextField first = find(TextField.class).get(0);
            first.setText("Léaa");
            first.requestFocus();
            first.end();
            KeyEvent.fireEvent(first, new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.BACK_SPACE, false, false,
                false, false));
            return first;
        }).get();
        assertEquals("Léa", field.getText());
        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();
    }

    @Test
    void shouldOfferToDoAGridAgainWithTheOralSupport() throws Exception {
        when(config.getEvalOptions()).thenReturn(EvalOptions.Autonomie_Soutien_Oral);
        createEvaluation("[]", """
            [{"Type": "stimuli", "Nombre de lignes": 1, "Nombre de colonnes": 2,
              "Mettre un temps avant passage à l'écran suivant": false, "Combien de temps": 10,
              "Combien de temps de fixation": 0.1, "Choix de sélection": "BonneReponse", "Combien à sélectionner": 1,
              "Position stimuli aléatoire": true, "Caché stimuli après selection": true, "Mettre un son": false,
              "Nom du fichier": "",
              "Liste des stimuli": {"0": {"imageName": "rouge.png", "soundName": "", "goodAnswer": false},
                                    "1": {"imageName": "bleu.png", "soundName": "", "goodAnswer": true}}}]
            """);
        GazeplayEval eval = new GazeplayEval(gameContext, new GazeplayEvalGameVariant(evaluationName), stats);
        Platform.runLater(eval::launch);

        for (int attempt = 1; attempt <= 2; attempt++) {
            // A wrong answer does not count ("BonneReponse") and is hidden; the correct one ends the grid
            WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS, () -> imageTargets().size() == 2);
            for (String image : List.of("rouge.png", "bleu.png")) {
                Rectangle target = targetOf(image);
                Platform.runLater(() -> target.fireEvent(mouse(MouseEvent.MOUSE_ENTERED)));
                WaitForAsyncUtils.sleep(400, TimeUnit.MILLISECONDS);
            }
            // The choice screen: R does the grid again, then C continues
            WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS,
                () -> find(Text.class).stream().anyMatch(text -> text.getText().contains("EvalRestart")));
            KeyCode code = attempt == 1 ? KeyCode.R : KeyCode.C;
            Platform.runLater(() -> key(code));
        }

        verify(gameContext, timeout(10_000)).showRoundStats(stats, eval);
        Path session = singleSession();
        List<String> results = Files.readAllLines(session.resolve("resultats.csv"), StandardCharsets.UTF_8);
        assertEquals(3, results.size(), results.toString());
        assertTrue(results.get(1).startsWith("1;1;stimuli;"), results.get(1));
        assertTrue(results.get(2).startsWith("1;2;stimuli;"), results.get(2));
        // Same positions for the second attempt
        assertEquals(results.get(1).split(";")[11], results.get(2).split(";")[11]);
        for (String row : results.subList(1, 3)) {
            assertTrue(row.contains(";validé;"), row);
            // Two answers given, one correct
            assertTrue(row.contains(";1;1;oui;"), row);
        }
        List<String> events = Files.readAllLines(session.resolve("evenements.csv"), StandardCharsets.UTF_8);
        assertTrue(events.stream().anyMatch(line -> line.contains(";choix_option;clavier;recommencer;")), events.toString());
        assertTrue(events.stream().anyMatch(line -> line.contains(";choix_option;clavier;continuer;")), events.toString());

        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * GazePlay Eval Test: the same evaluation, with a participant field, is played to its end without the form, and
     * nothing is written (no session folder).
     */
    @Test
    void shouldPlayATestWithoutFormNorResults() throws Exception {
        createEvaluation("[\"Prénom\"]", """
            [{"Type": "stimuli", "Nombre de lignes": 1, "Nombre de colonnes": 2,
              "Mettre un temps avant passage à l'écran suivant": false, "Combien de temps": 10,
              "Combien de temps de fixation": 0.2, "Choix de sélection": "Tout", "Combien à sélectionner": 1,
              "Position stimuli aléatoire": false, "Caché stimuli après selection": false, "Mettre un son": false,
              "Nom du fichier": "",
              "Liste des stimuli": {"0": {"imageName": "rouge.png", "soundName": "", "goodAnswer": false},
                                    "1": {"imageName": "bleu.png", "soundName": "", "goodAnswer": true}}}]
            """);
        GazeplayEval eval = GazeplayEval.test(gameContext, new GazeplayEvalGameVariant(evaluationName), stats);

        Platform.runLater(eval::launch);

        // The grid at once: no participant form
        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS, () -> imageTargets().size() == 2);
        assertTrue(find(TextField.class).isEmpty());
        Rectangle blue = imageTargets().get(1);
        Platform.runLater(() -> blue.fireEvent(mouse(MouseEvent.MOUSE_ENTERED)));

        verify(gameContext, timeout(10_000)).showRoundStats(stats, eval);
        assertTrue(find(Text.class).stream().anyMatch(text -> text.getText().equals("EvalTestFinished")));
        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals(List.of(), newSessions());
    }

    @Test
    void shouldSayHowToImportWhenThereIsNoEvaluation() throws Exception {
        GazeplayEval eval = new GazeplayEval(gameContext, null, stats);

        Platform.runLater(eval::launch);
        WaitForAsyncUtils.waitForFxEvents();

        assertTrue(find(Text.class).stream().anyMatch(text -> text.getText().startsWith("EvalNoEvaluation")));
        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals(List.of(), newSessions());
    }

    /**
     * Decision of the maintainer of 5/11/2026: a folder per day, then a folder per session, sorted by date.
     */
    @Test
    void shouldNameTheFoldersOfTheSessionsByDate(@TempDir Path results) throws IOException {
        LocalDateTime start = LocalDateTime.of(2026, 11, 5, 9, 8, 7);

        Path day = results.resolve("2026-11-05");
        assertEquals(day.resolve("2026-11-05_09-08-07_Mon test"),
            GazeplayEval.createSessionFolder(results, start, "Mon test"));
        // In the same second: another folder
        assertEquals(day.resolve("2026-11-05_09-08-07_Mon test_2"),
            GazeplayEval.createSessionFolder(results, start, "Mon test"));
        assertEquals(results.resolve("2026-11-06").resolve("2026-11-06_09-08-07_Mon test"),
            GazeplayEval.createSessionFolder(results, start.plusDays(1), "Mon test"));
        // Without a name; the results folder is created when it does not exist
        Path absent = results.resolve("GazePlayLearning_Eval");
        assertEquals(absent.resolve("2026-11-05").resolve("2026-11-05_09-08-07"),
            GazeplayEval.createSessionFolder(absent, start, null));
    }

    @Test
    void shouldKeepTheNameOfTheEvaluationUsableInAFolderName() {
        assertEquals("Été_ test_1_2", GazeplayEval.safeFolderName("Été: test/1?2"));
        assertEquals("fin", GazeplayEval.safeFolderName(" fin. . "));
        assertEquals(40, GazeplayEval.safeFolderName("x".repeat(100)).length());
        assertEquals("", GazeplayEval.safeFolderName("..."));
    }

    /**
     * Each play of an evaluation has its folder: a replay does not write in the folder of the previous session.
     */
    @Test
    void shouldCreateANewFolderForEachPlay() throws Exception {
        createEvaluation("[]", QUICK_EVALUATION);
        GazeplayEval eval = new GazeplayEval(gameContext, new GazeplayEvalGameVariant(evaluationName), stats);

        Platform.runLater(eval::launch);
        verify(gameContext, timeout(10_000).times(1)).showRoundStats(stats, eval);
        Path first = singleSession();

        Platform.runLater(eval::launch);
        verify(gameContext, timeout(10_000).times(2)).showRoundStats(stats, eval);

        List<Path> created = newSessions();
        assertEquals(2, created.size(), created.toString());
        assertTrue(created.contains(first));
        for (Path session : created) {
            assertTrue(Files.exists(session.resolve("session.json")), session.toString());
        }
        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * A replay left on its participant form leaves the files of the previous session as they are.
     */
    @Test
    void shouldNotTouchThePreviousSessionWhenAReplayIsLeftOnTheForm() throws Exception {
        createEvaluation("[\"Prénom\"]", QUICK_EVALUATION);
        GazeplayEval eval = new GazeplayEval(gameContext, new GazeplayEvalGameVariant(evaluationName), stats);

        Platform.runLater(eval::launch);
        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS, () -> !find(TextField.class).isEmpty());
        Platform.runLater(() -> {
            find(TextField.class).get(0).setText("Léa");
            startButton().fire();
        });
        verify(gameContext, timeout(10_000)).showRoundStats(stats, eval);
        Path session = singleSession();
        String samplesBefore = Files.readString(session.resolve("echantillons.csv"));
        String jsonBefore = Files.readString(session.resolve("session.json"));
        assertTrue(jsonBefore.contains("\"terminee\": true"));
        // The form of the previous session is gone from the screen before the replay
        Platform.runLater(() -> gameArea.getChildren().clear());
        WaitForAsyncUtils.waitForFxEvents();

        Platform.runLater(eval::launch);
        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS, () -> !find(TextField.class).isEmpty());
        Platform.runLater(() -> scene.getRoot().fireEvent(new MouseEvent(MouseEvent.MOUSE_MOVED, 321, 123, 321, 123,
            MouseButton.NONE, 0, false, false, false, false, false, false, false, false, false, false, null)));
        WaitForAsyncUtils.waitForFxEvents();
        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();

        assertEquals(List.of(session), newSessions());
        assertEquals(samplesBefore, Files.readString(session.resolve("echantillons.csv")));
        assertEquals(jsonBefore, Files.readString(session.resolve("session.json")));
    }

    /**
     * All the files of a session are in its folder (decision of the maintainer of 5/11/2026): only the images of the
     * whole session come from the statistics, nothing goes to the statistics folder of the games. Without session,
     * nothing is saved, and there is no statistics screen.
     */
    @Test
    void shouldWriteTheStatisticsInTheFolderOfTheSession() throws Exception {
        File statisticsOfTheGame = new File(GazePlayDirectories.getUserStatsFolder(""), "GazePlayEval");
        String[] filesBefore = statisticsOfTheGame.list();
        GazeplayEvalGameStats evalStats = sessionWithStatistics("mouse_control", false, false);

        Path session = singleSession();
        assertEquals(session.toFile(), evalStats.getGameFolder());
        Path heatmaps = session.resolve("heatmaps");
        // The mouse alone, even without any position (4/12/2026)
        assertEquals(heatmaps.resolve("passation-souris.png").toFile(),
            evalStats.getSavedStatsInfo().getGazeMetricsFileMouse());
        assertTrue(Files.exists(heatmaps.resolve("passation-souris.png")));
        assertFalse(Files.exists(heatmaps.resolve("passation-regard.png")));
        assertFalse(Files.exists(heatmaps.resolve("passation-regard-et-souris.png")));
        // No file of the games: neither in the session, nor in their statistics
        try (Stream<Path> files = Files.list(session)) {
            assertEquals(List.of(), files.map(file -> file.getFileName().toString())
                .filter(name -> name.endsWith(".json") && !name.equals("session.json") || name.contains("info-game"))
                .toList());
        }
        assertArrayEquals(filesBefore, statisticsOfTheGame.list());
    }

    /**
     * Maintainer's session of 4/12/2026 with the mouse alone: passation-regard.png was written empty, its legend
     * broken, and passation-regard-et-souris.png was the image of the mouse. Decision of the maintainer: the images of
     * the inputs only, whatever moved (the mouse moved by the examiner while the gaze is evaluated is not recorded).
     */
    @Test
    void shouldWriteTheImageOfTheMouseAloneWithTheMouseAlone() throws Exception {
        GazeplayEvalGameStats mouseOnly = sessionWithStatistics("mouse_control", true, true);
        Path heatmaps = singleSession().resolve("heatmaps");
        assertTrue(Files.exists(heatmaps.resolve("passation-souris.png")));
        assertFalse(Files.exists(heatmaps.resolve("passation-regard.png")));
        assertFalse(Files.exists(heatmaps.resolve("passation-regard-et-souris.png")));
        assertNull(mouseOnly.getSavedStatsInfo().getGazeMetricsFileGaze());
        assertNull(mouseOnly.getSavedStatsInfo().getGazeMetricsFileMouseAndGaze());
    }

    @Test
    void shouldWriteTheImageOfTheGazeAloneWithTobiiAlone() throws Exception {
        GazeplayEvalGameStats gazeOnly = sessionWithStatistics("tobii", true, true);
        Path heatmaps = singleSession().resolve("heatmaps");
        assertFalse(Files.exists(heatmaps.resolve("passation-souris.png")));
        assertTrue(Files.exists(heatmaps.resolve("passation-regard.png")));
        assertFalse(Files.exists(heatmaps.resolve("passation-regard-et-souris.png")));
        assertNull(gazeOnly.getSavedStatsInfo().getGazeMetricsFileMouse());
        assertNull(gazeOnly.getSavedStatsInfo().getGazeMetricsFileMouseAndGaze());
    }

    @Test
    void shouldWriteTheThreeImagesOfTheSessionWithTheGazeAndTheMouse() throws Exception {
        // The mouse alone moved: the three images all the same
        GazeplayEvalGameStats both = sessionWithStatistics("tobii_and_mouse", true, false);
        Path heatmaps = singleSession().resolve("heatmaps");
        assertTrue(Files.exists(heatmaps.resolve("passation-souris.png")));
        assertTrue(Files.exists(heatmaps.resolve("passation-regard.png")));
        assertTrue(Files.exists(heatmaps.resolve("passation-regard-et-souris.png")));
        assertEquals(heatmaps.resolve("passation-regard-et-souris.png").toFile(),
            both.getSavedStatsInfo().getGazeMetricsFileMouseAndGaze());
    }

    /**
     * Plays a short evaluation with its statistics in the inputs given (EYE_TRACKER), moves the mouse and the gaze if
     * asked, then saves the statistics.
     */
    private GazeplayEvalGameStats sessionWithStatistics(String inputs, boolean mouse, boolean gaze) throws Exception {
        // The statistics read the settings of the profile, the game its mock
        Configuration settings = net.gazeplay.commons.configuration.ActiveConfigurationContext.getInstance();
        String inputsBefore = settings.getEyeTracker();
        settings.setEyeTracker(inputs);
        when(config.getEyeTracker()).thenReturn(inputs);
        try {
            return playSessionWithStatistics(mouse, gaze);
        } finally {
            settings.setEyeTracker(inputsBefore);
        }
    }

    private GazeplayEvalGameStats playSessionWithStatistics(boolean mouse, boolean gaze) throws Exception {
        createEvaluation("[]", QUICK_EVALUATION);
        GazeplayEvalGameStats evalStats = new GazeplayEvalGameStats(scene);
        assertTrue(evalStats.isSavingDisabled());
        assertFalse(evalStats.startsTheVideoWithTheGame());
        GazeplayEval eval = new GazeplayEval(gameContext, new GazeplayEvalGameVariant(evaluationName), evalStats);

        Platform.runLater(() -> {
            evalStats.start();
            launchedGames.add(eval).launch();
        });
        verify(gameContext, timeout(10_000)).showRoundStats(evalStats, eval);
        assertFalse(evalStats.isSavingDisabled());

        WaitForAsyncUtils.waitForAsyncFx(10_000, () -> {
            for (int i = 1; i <= 5; i++) {
                double x = 100 + 20 * i;
                if (mouse) {
                    scene.getRoot().fireEvent(new MouseEvent(MouseEvent.MOUSE_MOVED, x, 200, x, 200, MouseButton.NONE,
                        0, false, false, false, false, false, false, false, false, false, false, null));
                }
                if (gaze) {
                    javafx.event.Event.fireEvent(scene.getRoot(), new net.gazeplay.commons.gaze.devicemanager.GazeEvent(
                        net.gazeplay.commons.gaze.devicemanager.GazeEvent.GAZE_MOVED, System.currentTimeMillis(), x, 300));
                }
            }
            evalStats.stop();
            try {
                evalStats.saveStats();
            } catch (IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
        });
        return evalStats;
    }

    /**
     * A test of the evaluation says at once that a media cannot be read (decision of the maintainer of 5/11/2026).
     */
    @Test
    void shouldTellAtOnceInATestThatAMediaCannotBeRead() throws Exception {
        createEvaluationWithAnUnreadableImage();
        Translator translator = gameContext.getTranslator();
        when(translator.translate("EvalImageNotPlayable")).thenReturn("Illisible : {0}");
        GazeplayEval eval = GazeplayEval.test(gameContext, new GazeplayEvalGameVariant(evaluationName), stats);

        Platform.runLater(eval::launch);

        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS,
            () -> find(Text.class).stream().anyMatch(text -> text.getText().startsWith("Illisible : illisible.png")));
        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * The same message in a session as in a test, and the error in the results (decision of the maintainer of 5/11/2026).
     */
    @Test
    void shouldTellInASessionThatAnImageCannotBeRead() throws Exception {
        createEvaluationWithAnUnreadableImage();
        when(gameContext.getTranslator().translate("EvalImageNotPlayable")).thenReturn("Illisible : {0}");
        GazeplayEval eval = new GazeplayEval(gameContext, new GazeplayEvalGameVariant(evaluationName), stats);

        Platform.runLater(eval::launch);

        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS,
            () -> find(Text.class).stream().anyMatch(text -> text.getText().startsWith("Illisible : illisible.png")));
        verify(gameContext, timeout(10_000)).showRoundStats(stats, eval);
        Path session = singleSession();
        assertTrue(Files.readString(session.resolve("evenements.csv"), StandardCharsets.UTF_8).contains(";erreur_media;"));
        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * With "hide after selection", the heatmap shows the whole grid: its background is taken when the grid appears, not at
     * its end, when the images selected are gone (decision of the maintainer of 5/11/2026).
     */
    @Test
    void shouldKeepTheHiddenImagesInTheHeatmap() throws Exception {
        createEvaluation("[]", """
            [{"Type": "stimuli", "Nombre de lignes": 1, "Nombre de colonnes": 2,
              "Mettre un temps avant passage à l'écran suivant": false, "Combien de temps": 10,
              "Combien de temps de fixation": 0.2, "Choix de sélection": "Tout", "Combien à sélectionner": 1,
              "Position stimuli aléatoire": false, "Caché stimuli après selection": true, "Mettre un son": false,
              "Nom du fichier": "",
              "Liste des stimuli": {"0": {"imageName": "rouge.png", "soundName": "", "goodAnswer": false},
                                    "1": {"imageName": "bleu.png", "soundName": "", "goodAnswer": true}}}]
            """);
        GazeplayEval eval = new GazeplayEval(gameContext, new GazeplayEvalGameVariant(evaluationName), stats);

        Platform.runLater(eval::launch);
        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS, () -> imageTargets().size() == 2);
        Rectangle blue = imageTargets().get(1);
        double x = blue.getBoundsInParent().getCenterX();
        double y = blue.getBoundsInParent().getCenterY();
        // A corner of the blue image itself, not of its target, whose margin is on the white card of the cell (24/11/2026)
        javafx.geometry.Bounds image = onFx(() -> find(ImageView.class).stream()
            .filter(view -> view.getImage() != null && view.getImage().getUrl().endsWith("bleu.png"))
            .findFirst().orElseThrow().getBoundsInParent());
        int cornerX = (int) image.getMinX() + 12;
        int cornerY = (int) image.getMinY() + 12;
        Platform.runLater(() -> {
            scene.getRoot().fireEvent(new MouseEvent(MouseEvent.MOUSE_MOVED, x, y, x, y, MouseButton.NONE, 0, false,
                false, false, false, false, false, false, false, false, false, null));
            blue.fireEvent(mouse(MouseEvent.MOUSE_ENTERED));
        });

        verify(gameContext, timeout(10_000)).showRoundStats(stats, eval);
        BufferedImage heatmap = ImageIO.read(singleSession().resolve("heatmaps")
            .resolve("ecran-01-stimuli-essai-1-souris.png").toFile());
        java.awt.Color pixel = new java.awt.Color(heatmap.getRGB(cornerX, cornerY));
        assertTrue(pixel.getBlue() > 100 && pixel.getRed() < 50, "The blue image is not in the heatmap: " + pixel);
        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * A video of the shape of its area does not change the size of its view when its image comes, and stayed in the top
     * left corner (seen by the maintainer on 5/11/2026). The area of an 800 x 600 game is 680 x 510, at 45 from the top.
     */
    @Test
    void shouldCenterAVideoOfTheShapeOfItsArea() throws Exception {
        createEvaluation("[]", """
            [{"Type": "instruction", "Mettre un temps avant passage à l'écran suivant": true, "Combien de temps": 3,
              "Ajouter un media": true, "Type de media": "Video", "Nom du fichier": "video.mp4",
              "Mettre un temps de fixation": false, "Combien de temps de fixation": 0}]
            """);
        Path videos = EvalLibrary.evaluationFolder(evaluationName).resolve("videos");
        Files.createDirectories(videos);
        EvalVideoPlayerTest.writeVideo(videos.resolve("video.mp4").toFile(), 320, 240);
        GazeplayEval eval = GazeplayEval.test(gameContext, new GazeplayEvalGameVariant(evaluationName), stats);

        Platform.runLater(eval::launch);

        WaitForAsyncUtils.waitFor(15, TimeUnit.SECONDS,
            () -> find(ImageView.class).stream().anyMatch(view -> view.getImage() != null));
        ImageView view = find(ImageView.class).get(0);
        assertEquals(60, view.getLayoutX(), 1);
        assertEquals(45, view.getLayoutY(), 1);
        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * In a real session, a video that cannot be read shows the same message as in a test, long enough to be read, then goes
     * to the next screen (maintainer's request of 5/11/2026), far before the 60 s of its screen.
     */
    @Test
    void shouldTellThenSkipAVideoThatCannotBeReadInASession() throws Exception {
        createEvaluationWithAnUnreadableVideo();
        when(gameContext.getTranslator().translate("EvalVideoNotPlayable")).thenReturn("Illisible : {0}");
        GazeplayEval eval = new GazeplayEval(gameContext, new GazeplayEvalGameVariant(evaluationName), stats);

        Platform.runLater(eval::launch);

        WaitForAsyncUtils.waitFor(15, TimeUnit.SECONDS,
            () -> find(Text.class).stream().anyMatch(text -> text.getText().startsWith("Illisible : illisible.mp4")));
        verify(gameContext, timeout(30_000)).showRoundStats(stats, eval);
        Path session = singleSession();
        List<String> results = Files.readAllLines(session.resolve("resultats.csv"), StandardCharsets.UTF_8);
        assertTrue(results.get(1).contains(";média illisible;"), results.get(1));
        // Time to read the message, and far from the 60 s of the screen
        long length = Long.parseLong(results.get(1).split(";")[5]);
        assertTrue(length >= 4900 && length < 30_000, results.get(1));
        assertTrue(Files.readString(session.resolve("evenements.csv"), StandardCharsets.UTF_8).contains(";erreur_media;"));
        assertTrue(Files.readString(session.resolve("session.json")).contains("\"terminee\": true"));
        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * A test of the evaluation does the same as a session: the message, then the next screen.
     */
    @Test
    void shouldTellThenSkipAVideoThatCannotBeReadInATest() throws Exception {
        createEvaluationWithAnUnreadableVideo();
        when(gameContext.getTranslator().translate("EvalVideoNotPlayable")).thenReturn("Illisible : {0}");
        GazeplayEval eval = GazeplayEval.test(gameContext, new GazeplayEvalGameVariant(evaluationName), stats);

        Platform.runLater(eval::launch);

        WaitForAsyncUtils.waitFor(15, TimeUnit.SECONDS,
            () -> find(Text.class).stream().anyMatch(text -> text.getText().startsWith("Illisible : illisible.mp4")));
        verify(gameContext, timeout(30_000)).showRoundStats(stats, eval);
        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * The sound of an instruction without delay: nothing forces the next screen, the message gives the key to go on. The same
     * in both modes (decision of the maintainer of 5/11/2026).
     */
    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldGiveTheKeyWhenASoundCannotBeReadWithoutDelay(boolean test) throws Exception {
        createEvaluationWithAnUnreadableSound(false);
        when(gameContext.getTranslator().translate("EvalSoundNotPlayable")).thenReturn("Illisible : {0}");
        GazeplayEvalGameVariant variant = new GazeplayEvalGameVariant(evaluationName);
        GazeplayEval eval = test ? GazeplayEval.test(gameContext, variant, stats)
            : new GazeplayEval(gameContext, variant, stats);

        Platform.runLater(eval::launch);

        WaitForAsyncUtils.waitFor(15, TimeUnit.SECONDS, () -> find(Text.class).stream()
            .anyMatch(text -> text.getText().equals("Illisible : illisible.mp3 EvalMediaPressSpace")));
        verify(gameContext, after(4000).never()).showRoundStats(stats, eval);
        assertTrue(find(Text.class).stream().anyMatch(text -> text.getText().contains("EvalMediaPressSpace")),
            "the message stays");

        Platform.runLater(() -> key(KeyCode.SPACE));
        verify(gameContext, timeout(10_000)).showRoundStats(stats, eval);
        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * With a delay: the message says that the evaluation goes on, and the next screen comes after it has been read.
     */
    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldGoOnWhenASoundCannotBeReadWithADelay(boolean test) throws Exception {
        createEvaluationWithAnUnreadableSound(true);
        when(gameContext.getTranslator().translate("EvalSoundNotPlayable")).thenReturn("Illisible : {0}");
        GazeplayEvalGameVariant variant = new GazeplayEvalGameVariant(evaluationName);
        GazeplayEval eval = test ? GazeplayEval.test(gameContext, variant, stats)
            : new GazeplayEval(gameContext, variant, stats);

        Platform.runLater(eval::launch);

        WaitForAsyncUtils.waitFor(15, TimeUnit.SECONDS, () -> find(Text.class).stream()
            .anyMatch(text -> text.getText().equals("Illisible : illisible.mp3 EvalMediaContinuesAuto")));
        verify(gameContext, timeout(30_000)).showRoundStats(stats, eval);
        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * A delay shorter than the message does not cut it, and the start button cannot skip it (decision of the maintainer of
     * 5/11/2026): the screen ends by the message, 5 s after it, even with the button looked at.
     */
    @ParameterizedTest
    @CsvSource({"Video, videos, illisible.mp4, EvalVideoNotPlayable", "Image, images, illisible.png, EvalImageNotPlayable"})
    void shouldKeepTheMessageOfAnUnreadableMediaForItsWholeLength(String type, String folder, String file, String message)
        throws Exception {
        createEvaluationWithAStartButton("true", type, folder, file);
        when(gameContext.getTranslator().translate(message)).thenReturn("Illisible : {0}");
        GazeplayEval eval = new GazeplayEval(gameContext, new GazeplayEvalGameVariant(evaluationName), stats);

        Platform.runLater(eval::launch);

        WaitForAsyncUtils.waitFor(15, TimeUnit.SECONDS,
            () -> find(Text.class).stream().anyMatch(text -> text.getText().startsWith("Illisible : " + file)));
        WaitForAsyncUtils.waitForFxEvents();
        lookAtTheRectangles();
        verify(gameContext, timeout(30_000)).showRoundStats(stats, eval);
        List<String> results = Files.readAllLines(singleSession().resolve("resultats.csv"), StandardCharsets.UTF_8);
        assertTrue(results.get(1).contains(";média illisible;"), results.get(1));
        long length = Long.parseLong(results.get(1).split(";")[5]);
        assertTrue(length >= 4900, results.get(1));
        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * Without delay, the start button does not work either, in both modes: only the key given by the message goes on.
     */
    @ParameterizedTest
    @CsvSource({
        "true, Video, videos, illisible.mp4, EvalVideoNotPlayable",
        "false, Video, videos, illisible.mp4, EvalVideoNotPlayable",
        "true, Image, images, illisible.png, EvalImageNotPlayable",
        "false, Image, images, illisible.png, EvalImageNotPlayable"
    })
    void shouldCloseTheStartButtonWhenTheMediaCannotBeRead(boolean test, String type, String folder, String file, String message)
        throws Exception {
        createEvaluationWithAStartButton("false", type, folder, file);
        when(gameContext.getTranslator().translate(message)).thenReturn("Illisible : {0}");
        GazeplayEvalGameVariant variant = new GazeplayEvalGameVariant(evaluationName);
        GazeplayEval eval = test ? GazeplayEval.test(gameContext, variant, stats)
            : new GazeplayEval(gameContext, variant, stats);

        Platform.runLater(eval::launch);

        WaitForAsyncUtils.waitFor(15, TimeUnit.SECONDS, () -> find(Text.class).stream()
            .anyMatch(text -> text.getText().equals("Illisible : " + file + " EvalMediaPressSpace")));
        WaitForAsyncUtils.waitForFxEvents();
        lookAtTheRectangles();
        verify(gameContext, after(3000).never()).showRoundStats(stats, eval);

        Platform.runLater(() -> key(KeyCode.SPACE));
        verify(gameContext, timeout(10_000)).showRoundStats(stats, eval);
        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * Without any error, the start button works. It also shows that looking at the rectangles does select the button, in the
     * tests above.
     */
    @Test
    void shouldLeaveTheStartButtonWorkingWithoutAnyError() throws Exception {
        createEvaluation("[]", """
            [{"Type": "instruction", "Mettre un temps avant passage à l'écran suivant": false, "Combien de temps": 1,
              "Ajouter un media": false,
              "Mettre un temps de fixation": true, "Combien de temps de fixation": 0.2}]
            """);
        GazeplayEval eval = GazeplayEval.test(gameContext, new GazeplayEvalGameVariant(evaluationName), stats);

        Platform.runLater(eval::launch);

        WaitForAsyncUtils.waitFor(15, TimeUnit.SECONDS, () -> !find(Rectangle.class).isEmpty());
        WaitForAsyncUtils.waitForFxEvents();
        lookAtTheRectangles();
        verify(gameContext, timeout(10_000)).showRoundStats(stats, eval);
        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * Setting "Wait for the end of the sound" (maintainer's request of 1/12/2026): the time limit of the screen is
     * reached while its sound plays; the screen ends at the end of the sound, and the wait is in the events.
     */
    @Test
    void shouldWaitForTheEndOfTheSoundAtTheTimeLimitWhenAsked() throws Exception {
        when(config.isEvalWaitForSoundEnd()).thenReturn(true);
        List<String> events = playAnInstructionWithASoundLongerThanItsTime();

        int wait = indexOf(events, ";attente_fin_son;systeme;silence.wav;");
        int soundEnd = indexOf(events, ";fin_son;systeme;silence.wav;");
        int screenEnd = indexOf(events, ";fin_ecran;");
        assertTrue(indexOf(events, ";debut_son;") < wait && wait < soundEnd && soundEnd < screenEnd, events.toString());
        // The limit at 0.3 s, the end of the screen after the sound of 1.2 s
        assertTrue(time(events.get(wait)) < 1000, events.get(wait));
        assertTrue(time(events.get(screenEnd)) >= 1000, events.get(screenEnd));
        assertTrue(events.get(screenEnd).endsWith(";délai écoulé"), events.get(screenEnd));
        assertTrue(Files.readString(singleSession().resolve("session.json")).contains("\"attendreFinSon\": true"));
    }

    /**
     * Without the setting, as before: the time limit of the screen cuts its sound.
     */
    @Test
    void shouldCutTheSoundAtTheTimeLimitByDefault() throws Exception {
        List<String> events = playAnInstructionWithASoundLongerThanItsTime();

        assertTrue(events.stream().noneMatch(line -> line.contains(";attente_fin_son;")), events.toString());
        assertTrue(events.stream().noneMatch(line -> line.contains(";fin_son;")), events.toString());
        assertTrue(time(events.get(indexOf(events, ";fin_ecran;"))) < 1000, events.toString());
        assertTrue(Files.readString(singleSession().resolve("session.json")).contains("\"attendreFinSon\": false"));
    }

    /**
     * Setting "Wait for the end of the video" (maintainer's request of 1/12/2026): the time limit of the screen is
     * reached while its video plays; the screen ends at the end of the video (format 3).
     */
    @Test
    void shouldWaitForTheEndOfTheVideoAtTheTimeLimitWhenAsked() throws Exception {
        when(config.isEvalWaitForVideoEnd()).thenReturn(true);
        createEvaluation("[]", """
            [{"Type": "instruction", "Mettre un temps avant passage à l'écran suivant": true, "Combien de temps": 0.1,
              "Ajouter un media": true, "Type de media": "Video", "Nom du fichier": "gris.mp4",
              "Mettre un temps de fixation": false, "Combien de temps de fixation": 0}]
            """);
        Path videos = EvalLibrary.evaluationFolder(evaluationName).resolve("videos");
        Files.createDirectories(videos);
        EvalVideoPlayerTest.writeVideo(videos.resolve("gris.mp4").toFile(), 64, 48);
        GazeplayEval eval = new GazeplayEval(gameContext, new GazeplayEvalGameVariant(evaluationName), stats);

        Platform.runLater(eval::launch);

        verify(gameContext, timeout(30_000)).showRoundStats(stats, eval);
        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();
        Path session = singleSession();
        List<String> events = Files.readAllLines(session.resolve("evenements.csv"), StandardCharsets.UTF_8);
        int wait = indexOf(events, ";attente_fin_video;systeme;gris.mp4;");
        int videoEnd = indexOf(events, ";fin_video;systeme;gris.mp4;");
        int screenEnd = indexOf(events, ";fin_ecran;");
        assertTrue(indexOf(events, ";debut_video;") < wait && wait < videoEnd && videoEnd < screenEnd, events.toString());
        assertTrue(events.stream().noneMatch(line -> line.contains(";attente_fin_son;")), events.toString());
        String json = Files.readString(session.resolve("session.json"));
        assertTrue(json.contains("\"attendreFinVideo\": true") && json.contains("\"attendreFinSon\": false"), json);
        assertTrue(json.contains("\"formatVersion\": 4"), json);
    }

    /**
     * Plays an instruction of 0.3 s with a sound of 1.2 s to its end.
     *
     * @return the lines of evenements.csv
     */
    private List<String> playAnInstructionWithASoundLongerThanItsTime() throws Exception {
        createEvaluation("[]", """
            [{"Type": "instruction", "Mettre un temps avant passage à l'écran suivant": true, "Combien de temps": 0.3,
              "Ajouter un media": true, "Type de media": "Son", "Nom du fichier": "silence.wav",
              "Mettre un temps de fixation": false, "Combien de temps de fixation": 0}]
            """);
        Path audio = EvalLibrary.evaluationFolder(evaluationName).resolve("audio");
        Files.createDirectories(audio);
        silence(audio.resolve("silence.wav"), 1.2);
        GazeplayEval eval = new GazeplayEval(gameContext, new GazeplayEvalGameVariant(evaluationName), stats);

        Platform.runLater(eval::launch);

        verify(gameContext, timeout(15_000)).showRoundStats(stats, eval);
        Platform.runLater(eval::dispose);
        WaitForAsyncUtils.waitForFxEvents();
        return Files.readAllLines(singleSession().resolve("evenements.csv"), StandardCharsets.UTF_8);
    }

    /**
     * Writes a silent WAV sound (16 bits, mono, 44.1 kHz).
     */
    private static void silence(Path file, double seconds) throws IOException {
        javax.sound.sampled.AudioFormat format = new javax.sound.sampled.AudioFormat(44_100, 16, 1, true, false);
        int frames = (int) (44_100 * seconds);
        try (javax.sound.sampled.AudioInputStream stream = new javax.sound.sampled.AudioInputStream(
            new java.io.ByteArrayInputStream(new byte[frames * 2]), format, frames)) {
            javax.sound.sampled.AudioSystem.write(stream, javax.sound.sampled.AudioFileFormat.Type.WAVE, file.toFile());
        }
    }

    /**
     * @return the time (ms) of a line of evenements.csv
     */
    private static long time(String line) {
        return Long.parseLong(line.substring(0, line.indexOf(';')));
    }

    private void lookAtTheRectangles() {
        Platform.runLater(() -> find(Rectangle.class).forEach(rectangle -> rectangle.fireEvent(mouse(MouseEvent.MOUSE_ENTERED))));
    }

    /**
     * An instruction with a start button of 0.2 s, and a media that cannot be read.
     *
     * @param withDelay "true": a delay of 1 s, shorter than the message
     */
    private void createEvaluationWithAStartButton(String withDelay, String mediaType, String folder, String file)
        throws IOException {
        createEvaluation("[]", """
            [{"Type": "instruction", "Mettre un temps avant passage à l'écran suivant": %s, "Combien de temps": 1,
              "Ajouter un media": true, "Type de media": "%s", "Nom du fichier": "%s",
              "Mettre un temps de fixation": true, "Combien de temps de fixation": 0.2}]
            """.formatted(withDelay, mediaType, file));
        Path media = EvalLibrary.evaluationFolder(evaluationName).resolve(folder);
        Files.createDirectories(media);
        Files.writeString(media.resolve(file), "not readable");
    }

    private void createEvaluationWithAnUnreadableSound(boolean withDelay) throws IOException {
        createEvaluation("[]", """
            [{"Type": "instruction", "Mettre un temps avant passage à l'écran suivant": %s, "Combien de temps": 60,
              "Ajouter un media": true, "Type de media": "Son", "Nom du fichier": "illisible.mp3",
              "Mettre un temps de fixation": false, "Combien de temps de fixation": 0}]
            """.formatted(withDelay));
        Path audio = EvalLibrary.evaluationFolder(evaluationName).resolve("audio");
        Files.createDirectories(audio);
        Files.writeString(audio.resolve("illisible.mp3"), "not a sound");
    }

    private void createEvaluationWithAnUnreadableVideo() throws IOException {
        createEvaluation("[]", """
            [{"Type": "instruction", "Mettre un temps avant passage à l'écran suivant": true, "Combien de temps": 60,
              "Ajouter un media": true, "Type de media": "Video", "Nom du fichier": "illisible.mp4",
              "Mettre un temps de fixation": false, "Combien de temps de fixation": 0}]
            """);
        Path videos = EvalLibrary.evaluationFolder(evaluationName).resolve("videos");
        Files.createDirectories(videos);
        Files.writeString(videos.resolve("illisible.mp4"), "not a video");
    }

    /**
     * On the participant form, no session yet: leaving it saves nothing and shows no statistics.
     */
    @Test
    void shouldSaveNothingBeforeTheStartOfTheSession() throws Exception {
        createEvaluation("[\"Prénom\"]", QUICK_EVALUATION);
        GazeplayEvalGameStats evalStats = new GazeplayEvalGameStats(scene);
        GazeplayEval eval = new GazeplayEval(gameContext, new GazeplayEvalGameVariant(evaluationName), evalStats);

        Platform.runLater(() -> {
            evalStats.start();
            launchedGames.add(eval).launch();
        });
        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS, () -> !find(TextField.class).isEmpty());

        assertTrue(evalStats.isSavingDisabled());
        assertEquals(null, evalStats.saveStats());
        Platform.runLater(() -> {
            evalStats.stop();
            eval.dispose();
        });
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals(List.of(), newSessions());
    }

    @Test
    void shouldWriteTheResultsInGazePlayLearningEvalOfDocuments() {
        // In the tests, the Documents folder is replaced (gazeplay.documents) and does not exist: the home folder
        Path results = GazePlayDirectories.getEvaluationResultsFolder().toPath();
        assertEquals("GazePlayLearning_Eval", results.getFileName().toString());
        assertTrue(results.startsWith(Path.of(System.getProperty("user.home"))), "Not in the test folder: " + results);
    }

    private void createEvaluationWithAnUnreadableImage() throws IOException {
        createEvaluation("[]", UNREADABLE_IMAGE_EVALUATION);
        Path images = EvalLibrary.evaluationFolder(evaluationName).resolve("images");
        Files.createDirectories(images);
        Files.writeString(images.resolve("illisible.png"), "not an image");
    }

    private void createEvaluation(String participantFields, String evalData) throws IOException {
        Path folder = EvalLibrary.evaluationFolder(evaluationName);
        Files.createDirectories(folder.resolve("images"));
        Files.writeString(folder.resolve("evalData.json"), evalData, StandardCharsets.UTF_8);
        Files.writeString(folder.resolve("evalInfo.json"), "{\"Nom de l'évaluation\": \"" + evaluationName
            + "\", \"Format choisi\": \"Csv&Xlsx\", \"Informations participant\": " + participantFields + "}",
            StandardCharsets.UTF_8);
        image(folder.resolve("images").resolve("rouge.png"), java.awt.Color.RED);
        image(folder.resolve("images").resolve("bleu.png"), java.awt.Color.BLUE);
    }

    private static void image(Path file, java.awt.Color color) throws IOException {
        image(file, color, 60, 40);
    }

    private static void image(Path file, java.awt.Color color, int width, int height) throws IOException {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D graphics = image.createGraphics();
        graphics.setColor(color);
        graphics.fillRect(0, 0, width, height);
        graphics.dispose();
        ImageIO.write(image, "png", file.toFile());
    }

    /**
     * @return the folders of the sessions: in the results folder, in the folder of their day
     */
    private static List<Path> sessions() throws IOException {
        Path results = GazePlayDirectories.getEvaluationResultsFolder().toPath();
        if (!Files.isDirectory(results)) {
            return List.of();
        }
        try (Stream<Path> sessions = Files.find(results, 2, (path, attributes) -> attributes.isDirectory()
            && path.getNameCount() == results.getNameCount() + 2)) {
            return sessions.toList();
        }
    }

    /**
     * @return the sessions created by the test
     */
    private List<Path> newSessions() throws IOException {
        return sessions().stream().filter(session -> !sessionsBefore.contains(session)).toList();
    }

    private Path singleSession() throws IOException {
        List<Path> created = newSessions();
        assertEquals(1, created.size(), created.toString());
        return created.get(0);
    }

    /**
     * @return the targets of the images of a grid: transparent shapes without border
     */
    private List<Rectangle> imageTargets() {
        return onFx(() -> find(Rectangle.class).stream()
            .filter(rectangle -> Color.TRANSPARENT.equals(rectangle.getFill()) && rectangle.getStroke() == null)
            .sorted((a, b) -> Double.compare(a.getX(), b.getX()))
            .toList());
    }

    /**
     * @return the target of the image of a file
     */
    private Rectangle targetOf(String imageFile) {
        return onFx(() -> {
            ImageView view = find(ImageView.class).stream()
                .filter(image -> image.getImage().getUrl().endsWith(imageFile))
                .findFirst().orElseThrow();
            double centerX = view.getBoundsInParent().getCenterX();
            double centerY = view.getBoundsInParent().getCenterY();
            return imageTargets().stream()
                .filter(target -> target.getBoundsInParent().contains(centerX, centerY))
                .findFirst().orElseThrow();
        });
    }

    /**
     * @return the nodes of a type in the game area, looked for on the JavaFX thread: walked from the thread of the test
     *   while the game changed the scene, the children could change under the walk (IndexOutOfBoundsException in
     *   collect, once on the CI under Java 26, 12/11/2026)
     */
    private <T> List<T> find(Class<T> type) {
        return onFx(() -> {
            List<T> found = new ArrayList<>();
            collect(gameArea, type, found);
            return found;
        });
    }

    /**
     * @return the result of an action run on the JavaFX thread (at once when already on it)
     */
    private static <T> T onFx(java.util.concurrent.Callable<T> action) {
        try {
            return Platform.isFxApplicationThread() ? action.call() : WaitForAsyncUtils.asyncFx(action).get();
        } catch (java.util.concurrent.ExecutionException e) {
            throw e.getCause() instanceof RuntimeException runtime ? runtime : new IllegalStateException(e.getCause());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        } catch (Exception e) {
            throw e instanceof RuntimeException runtime ? runtime : new IllegalStateException(e);
        }
    }

    private static <T> void collect(Node node, Class<T> type, List<T> found) {
        if (type.isInstance(node)) {
            found.add(type.cast(node));
        }
        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) {
                collect(child, type, found);
            }
        }
    }

    private void key(KeyCode code) {
        KeyEvent.fireEvent(scene, new KeyEvent(KeyEvent.KEY_PRESSED, "", "", code, false, false, false, false));
    }

    private static MouseEvent mouse(javafx.event.EventType<MouseEvent> type) {
        return new MouseEvent(type, 5, 5, 5, 5, MouseButton.NONE, 0, false, false, false, false, false, false,
            false, false, false, false, null);
    }

    private static void deleteRecursively(Path folder) throws IOException {
        if (!Files.exists(folder)) {
            return;
        }
        try (Stream<Path> paths = Files.walk(folder)) {
            for (Path path : paths.sorted(java.util.Comparator.reverseOrder()).toList()) {
                deleteWhenFree(path);
            }
        }
    }

    /**
     * Under Windows, JavaFX Media can keep a file it failed to read open for a while, even after the dispose of its player.
     * It does not matter in a session (its JVM ends with it), only here, where the file is deleted at once.
     */
    private static void deleteWhenFree(Path path) throws IOException {
        long deadline = System.currentTimeMillis() + 10_000;
        while (true) {
            try {
                Files.delete(path);
                return;
            } catch (java.nio.file.FileSystemException e) {
                if (System.currentTimeMillis() > deadline) {
                    throw e;
                }
                System.gc();
                WaitForAsyncUtils.sleep(200, TimeUnit.MILLISECONDS);
            }
        }
    }
}
