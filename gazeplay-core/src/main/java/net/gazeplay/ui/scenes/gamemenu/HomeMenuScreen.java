package net.gazeplay.ui.scenes.gamemenu;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.BoxBlur;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.gazeplay.GameSpec;
import net.gazeplay.GameSummary;
import net.gazeplay.GazePlay;
import net.gazeplay.ReplayingGameFromJson;
import net.gazeplay.commons.app.LogoFactory;
import net.gazeplay.commons.configuration.ActiveConfigurationContext;
import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.soundsmanager.SoundManager;
import net.gazeplay.commons.ui.Translator;
import net.gazeplay.commons.utils.games.BackgroundMusicManager;
import net.gazeplay.commons.utils.ThumbnailImage;
import net.gazeplay.commons.utils.games.GazePlayDirectories;
import net.gazeplay.gameslocator.GamesLocator;
import net.gazeplay.ui.GameMenuControls;
import net.gazeplay.ui.GraphicalContext;
import net.gazeplay.ui.SystemFileManager;
import net.gazeplay.ui.menus.CardButton;
import net.gazeplay.ui.menus.HelpDialog;
import net.gazeplay.ui.menus.MenuButtons;
import net.gazeplay.ui.menus.MenuIcon;
import net.gazeplay.ui.menus.MenuStyle;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * The menu of GazePlayEmmanuel (proposition B of the mockups, chosen by the maintainer on 2/12/2026; look of the
 * menus, menus.css):
 * <ul>
 *     <li>a top bar: the title "GazePlay Emmanuel" (no image, see {@link LogoFactory}), then settings, replay, full
 *     screen, theme and quit;</li>
 *     <li>on the left, "Les jeux": a row per game, with its thumbnail, its name, a sentence telling what it is, a
 *     "Jouer" button (its levels first when it has several) and a "Guide" button (its guide, {@link GameHelp}, with a
 *     button starting it);</li>
 *     <li>on the right, "Les résultats": open the folder of the results, and a window explaining their files;</li>
 *     <li>a bottom bar: the music controls and the version (opening the licence).</li>
 * </ul>
 * No search, no categories, no favorites: a few games only (decision of the maintainer of 2/12/2026).
 */
@Slf4j
public class HomeMenuScreen extends GraphicalContext<BorderPane> {

    private static final double LOGO_HEIGHT = 64;

    private static final double THUMBNAIL_WIDTH = 224;
    private static final double THUMBNAIL_HEIGHT = THUMBNAIL_WIDTH * 9 / 16;

    /**
     * The files of the window explaining the files of the results, before the language.
     */
    public static final String RESULT_FILES_HELP = "data/help/results-files-";

    /**
     * Folder of the files of the window explaining the replay, before the language.
     */
    public static final String REPLAY_HELP = "data/help/replay-";

    private final GameMenuFactory gameMenuFactory;

    private final ThumbnailImage thumbnailImage = new ThumbnailImage();

    /**
     * The "Jouer" and "Guide" buttons of each game, in the order of the catalog.
     */
    @Getter
    private final List<Button> playButtons = new ArrayList<>();
    @Getter
    private final List<Button> guideButtons = new ArrayList<>();

    @Getter
    private Button resultsButton;
    @Getter
    private Button resultFilesButton;

    /**
     * Opens a folder; replaced in the tests, which never open the file manager.
     */
    Consumer<File> folderOpener = SystemFileManager::openFolder;

    private ScrollPane gamesScroller;
    @Getter
    private Label errorMessageLabel;
    @Getter
    private StackPane errorMessage;
    @Getter
    private HBox centerPanel;

    /**
     * @param soundManager    plays the sounds of the menu (kept for the composition of the application)
     * @param gameMenuFactory gives the controller starting the games
     * @param gamesLocator    gives the games of the catalog
     */
    public HomeMenuScreen(final GazePlay gazePlay, final SoundManager soundManager,
                          final GameMenuFactory gameMenuFactory, final GamesLocator gamesLocator) {
        super(gazePlay, new BorderPane());
        this.gameMenuFactory = gameMenuFactory;
        MenuStyle.applyTo(root);
        final Translator translator = gazePlay.getTranslator();
        final Configuration config = ActiveConfigurationContext.getInstance();
        final List<GameSpec> games = gamesLocator.listGames(translator);

        centerPanel = new HBox(32, createGamesSection(games, translator), createResultsSection(translator));
        centerPanel.setPadding(new Insets(8, 40, 16, 40));
        HBox.setHgrow(centerPanel.getChildren().get(0), Priority.ALWAYS);

        root.setTop(createTopBar(gazePlay, translator, games));
        root.setCenter(new StackPane(centerPanel, createErrorMessage()));
        root.setBottom(createBottomBar(gazePlay, translator, config));
    }

    @Override
    public ObservableList<Node> getChildren() {
        return root.getChildren();
    }

    /**
     * @return the top bar: the title, then settings, replay, full screen, theme, quit
     */
    private HBox createTopBar(final GazePlay gazePlay, final Translator translator, final List<GameSpec> games) {
        final Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        final Button settingsButton = MenuStyle.roundButton(MenuIcon.SETTINGS, "sky", translator.translate("Options"),
            gazePlay::onDisplayConfigurationManagement);
        final Button replayButton = MenuStyle.roundButton(MenuIcon.REPLAY, "teal", translator.translate("Replay"),
            () -> replayGame(gazePlay, games));
        final HBox topBar = new HBox(LogoFactory.getInstance().createLogoStatic(LOGO_HEIGHT), spacer, settingsButton,
            replayButton, MenuButtons.fullScreenButton(gazePlay, translator), MenuButtons.themeButton(gazePlay, translator),
            MenuButtons.confirmedQuitButton(gazePlay, translator));
        topBar.getStyleClass().add("gp-top-bar");
        return topBar;
    }

    /**
     * @return "Les jeux" and a row per game, scrolling when the window is too low
     */
    private VBox createGamesSection(final List<GameSpec> games, final Translator translator) {
        final VBox rows = new VBox(16);
        for (final GameSpec game : games) {
            rows.getChildren().add(createGameRow(game, translator));
        }
        rows.setPadding(new Insets(4, 8, 12, 4));
        gamesScroller = new ScrollPane(rows);
        gamesScroller.setFitToWidth(true);
        gamesScroller.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(gamesScroller, Priority.ALWAYS);
        return new VBox(14, sectionTitle(translator.translate("GamesTitle")), gamesScroller);
    }

    /**
     * @return the row of a game: its thumbnail, its name and sentence, its "Jouer" and "Guide" buttons
     */
    private HBox createGameRow(final GameSpec game, final Translator translator) {
        final GameSummary summary = game.getGameSummary();
        final String nameCode = summary.getNameCode();
        final String name = translator.translate(nameCode);

        final Label title = new Label(name);
        title.getStyleClass().add("gp-game-row-name");
        title.setWrapText(true);
        final Label description = new Label(summary.getDescription() == null ? ""
            : translator.translate(summary.getDescription()));
        description.getStyleClass().add("gp-game-row-description");
        description.setWrapText(true);
        final VBox texts = new VBox(6, title, description);
        texts.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(texts, Priority.ALWAYS);

        final Button play = new Button(translator.translate("PlayGame"), MenuIcon.PLAY.create(22));
        play.getStyleClass().addAll("gp-button", "gp-button-primary", "gp-game-row-button");
        play.setOnAction(e -> startGame(game, name));
        final Button guide = new Button(translator.translate("GameGuide"), MenuIcon.GUIDE.create(22));
        guide.getStyleClass().addAll("gp-button", "gp-button-secondary", "gp-game-row-button");
        guide.setOnAction(e -> openGuide(game, name, translator));
        // A game without a guide yet: the button stays, greyed
        guide.setDisable(!GameHelp.exists(nameCode));
        for (final Button button : List.of(play, guide)) {
            button.setMaxWidth(Double.MAX_VALUE);
            button.setAccessibleText(button.getText() + " : " + name);
        }
        final VBox buttons = new VBox(10, play, guide);
        buttons.setAlignment(Pos.CENTER);
        buttons.setMinWidth(Region.USE_PREF_SIZE);
        playButtons.add(play);
        guideButtons.add(guide);

        final HBox row = new HBox(22, GameMenuFactory.createThumbnail(summary, thumbnailImage, THUMBNAIL_WIDTH,
            THUMBNAIL_HEIGHT), texts, buttons);
        row.getStyleClass().add("gp-game-row");
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /**
     * @return "Les résultats": open their folder, understand their files, and where they are
     */
    private VBox createResultsSection(final Translator translator) {
        resultsButton = toolCard(MenuIcon.FOLDER, "gp-tool-badge-teal", translator.translate("OpenResultsFolder"));
        resultsButton.setOnAction(e -> openResultsFolder());
        resultFilesButton = toolCard(MenuIcon.STATISTICS, "gp-tool-badge-violet",
            translator.translate("ResultFilesHelp"));
        resultFilesButton.setOnAction(e -> openResultFilesHelp(translator));
        final Label note = new Label(translator.translate("ResultsFolderNote"));
        note.getStyleClass().add("gp-subtitle");
        note.setWrapText(true);
        note.setPadding(new Insets(4, 4, 0, 4));
        final VBox section = new VBox(16, sectionTitle(translator.translate("ResultsTitle")), resultsButton,
            resultFilesButton, note);
        section.setPrefWidth(360);
        section.setMinWidth(300);
        section.setMaxWidth(360);
        return section;
    }

    private static Label sectionTitle(final String text) {
        final Label title = new Label(text);
        title.getStyleClass().add("gp-section-title");
        return title;
    }

    /**
     * @return a card of the results: a round colored badge with an icon, then its text
     */
    private static Button toolCard(final MenuIcon icon, final String badgeClass, final String text) {
        final Label label = new Label(text);
        label.setWrapText(true);
        label.setPrefWidth(220);
        label.setMinHeight(Region.USE_PREF_SIZE);
        final StackPane badge = new StackPane(icon.create(30));
        badge.getStyleClass().addAll("gp-eval-badge", "gp-eval-small-badge", badgeClass);
        final HBox content = new HBox(16, badge, label);
        content.setAlignment(Pos.CENTER_LEFT);
        final Button card = new CardButton(text, content);
        card.getStyleClass().add("gp-eval-card");
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    /**
     * Starts a game (or shows its levels), pausing the music of the menu.
     */
    private void startGame(final GameSpec game, final String name) {
        gameMenuFactory.getGameMenuController().onGameSelection(getGazePlay(), root, game, name);
        BackgroundMusicManager.getInstance().pause();
    }

    /**
     * Shows the guide of a game over the blurred menu, with a button starting the game.
     */
    private void openGuide(final GameSpec game, final String name, final Translator translator) {
        final String title = translator.translate("GameGuideTitle").replace("{0}", name);
        final HelpDialog dialog = GameHelp.dialog(getGazePlay().getPrimaryStage(), translator,
            game.getGameSummary().getNameCode(), title, () -> startGame(game, name));
        showOverTheMenu(dialog);
    }

    /**
     * Opens the folder of the results, created first when no session has been recorded yet.
     */
    void openResultsFolder() {
        final File folder = GazePlayDirectories.getResultsFolder();
        if (!folder.isDirectory() && !folder.mkdirs()) {
            log.warn("Cannot create the folder of the results {}", folder);
        }
        folderOpener.accept(folder);
    }

    /**
     * Shows the window explaining the files of the results.
     */
    private void openResultFilesHelp(final Translator translator) {
        final List<String> lines = HelpDialog.read(RESULT_FILES_HELP, HelpDialog.language(translator.currentLocale()));
        if (lines == null) {
            log.warn("No help on the files of the results");
            return;
        }
        showOverTheMenu(new HelpDialog(getGazePlay().getPrimaryStage(), translator,
            translator.translate("ResultFilesHelp"), lines, null, null));
    }

    /**
     * Shows a window over the menu, blurred and disabled until the window closes, whatever closes it.
     */
    private void showOverTheMenu(final HelpDialog dialog) {
        root.setEffect(new BoxBlur());
        root.setDisable(true);
        dialog.setOnHidden(e -> {
            root.setEffect(null);
            root.setDisable(false);
        });
        dialog.show();
        dialog.toFront();
    }

    /**
     * @return the bottom bar: music and volumes on the left, the version on the right
     */
    private HBox createBottomBar(final GazePlay gazePlay, final Translator translator, final Configuration config) {
        final Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        // The card of the sound of the menu Esc of a game, the same (GameMenuControls)
        final VBox sound = GameMenuControls.soundCard(translator, config, true, false, false);
        sound.setStyle("-fx-padding: 8 18 8 18;");
        sound.setPrefWidth(600);
        sound.setMaxWidth(Region.USE_PREF_SIZE);
        final VBox info = new VBox(MenuButtons.versionButton(gazePlay, translator));
        info.setAlignment(Pos.BOTTOM_RIGHT);
        final HBox bottomBar = new HBox(16, sound, spacer, info);
        bottomBar.getStyleClass().add("gp-bottom-bar");
        return bottomBar;
    }

    /**
     * What the user set in the menu without it being a setting: how far the games are scrolled.
     */
    public record State(double scroll) {
    }

    /**
     * @return what the user set in this menu, to give to the menu built again after a game
     */
    public State state() {
        return new State(gamesScroller.getVvalue());
    }

    /**
     * Puts back what the user set in the menu before it was built again.
     */
    public void restore(final State state) {
        gamesScroller.setVvalue(state.scroll());
    }

    /**
     * @return the message shown over the menu when a replay is not possible; a click hides it
     */
    private StackPane createErrorMessage() {
        errorMessageLabel = new Label();
        errorMessageLabel.setWrapText(true);
        errorMessageLabel.setTextAlignment(TextAlignment.CENTER);
        final StackPane card = new StackPane(errorMessageLabel);
        card.getStyleClass().add("gp-error-card");
        card.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        errorMessage = new StackPane(card);
        errorMessage.setOnMouseClicked(event -> {
            final Timeline opacityTimeline = new Timeline(new KeyFrame(Duration.seconds(0.5),
                new KeyValue(errorMessage.opacityProperty(), 0, Interpolator.EASE_OUT)));
            opacityTimeline.setOnFinished(e -> errorMessage.setMouseTransparent(true));
            centerPanel.setEffect(null);
            opacityTimeline.play();
        });
        errorMessage.setOpacity(0);
        errorMessage.setMouseTransparent(true);
        return errorMessage;
    }

    /**
     * Explains the replay first (what it is, where the files are), then its button asks for the file of the game to
     * replay.
     */
    private void replayGame(final GazePlay gazePlay, final List<GameSpec> games) {
        final Translator translator = gazePlay.getTranslator();
        final List<String> lines = HelpDialog.read(REPLAY_HELP, HelpDialog.language(translator.currentLocale()));
        if (lines == null) {
            chooseAndReplayGame(gazePlay, games);
            return;
        }
        final HelpDialog dialog = new HelpDialog(gazePlay.getPrimaryStage(), translator,
            translator.translate("ReplayTitle"), lines, translator.translate("ReplayChoose"),
            () -> chooseAndReplayGame(gazePlay, games));
        dialog.show();
    }

    /**
     * Asks for a replayData.json file and replays its game, if replayable (see {@code ReplayingGameFromJson});
     * otherwise shows a message over the menu.
     */
    private void chooseAndReplayGame(final GazePlay gazePlay, final List<GameSpec> games) {
        try {
            final ReplayingGameFromJson replayingGame = new ReplayingGameFromJson(gazePlay,
                gameMenuFactory.getGameMenuController().getGameContextFactory(), games);
            replayingGame.pickJSONFile(replayingGame.getFileName());
            if (ReplayingGameFromJson.replayIsAllowed(replayingGame.getCurrentGameNameCode())) {
                replayingGame.replayGame();
            } else if (replayingGame.getCurrentGameNameCode() != null) {
                final Translator translator = gazePlay.getTranslator();
                errorMessageLabel.setText(translator.translate("SorryButReplayInvalid")
                    .replace("{}", translator.translate(replayingGame.getCurrentGameNameCode()))
                    .replace("\\n", "\n"));
                final ColorAdjust colorAdjust = new ColorAdjust();
                colorAdjust.setBrightness(-0.6);
                centerPanel.setEffect(colorAdjust);
                errorMessage.setOpacity(1);
                errorMessage.setMouseTransparent(false);
            }
        } catch (IOException ex) {
            log.warn("Cannot open the folder", ex);
        }
    }
}
