package net.gazeplay.ui.scenes.ingame;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Labeled;
import net.gazeplay.commons.configuration.ActiveConfigurationContext;
import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.ui.Translator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The menu of a game screen (Esc, maquette A of 17/11/2026).
 */
@ExtendWith(ApplicationExtension.class)
class GameMenuViewTest {

    private final Translator translator = mock(Translator.class);

    private Configuration config;

    @BeforeEach
    void setUp() {
        // The keys stand for their texts
        when(translator.translate(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        ActiveConfigurationContext.switchToDefaultUser();
        config = ActiveConfigurationContext.getInstance();
    }

    @AfterEach
    void tearDown() {
        ActiveConfigurationContext.switchToDefaultUser();
    }

    private static List<String> texts(final Node node) {
        final List<String> texts = new ArrayList<>();
        if (node instanceof Labeled labeled && labeled.getText() != null) {
            texts.add(labeled.getText());
        }
        if (node instanceof Parent parent) {
            parent.getChildrenUnmodifiable().forEach(child -> texts.addAll(texts(child)));
        }
        return texts;
    }

    /**
     * A game: Resume, Restart, Quit, the sound, the settings of the games with their new names, the progress ring; no
     * background color nor full screen any more (decision of the maintainer of 17/11/2026).
     */
    @Test
    void shouldOfferEverythingButTheDisplayToAGame() {
        final AtomicBoolean resumed = new AtomicBoolean();
        final GameMenuView view = new GameMenuView(translator, Locale.FRENCH, config, null, GameMenuView.Kind.GAME,
            () -> resumed.set(true));

        final List<String> texts = texts(view.getCard());
        assertTrue(texts.containsAll(List.of("GameMenuTitle", "GameMenuTimeNote", "GameMenuResume", "GameMenuRestart",
            "GameMenuQuit", "GameMenuSound", "GameMenuMusicVolume", "GameMenuEffectsVolume", "GameMenuFixation",
            "GameMenuSpeed", "GameMenuSize", "GameMenuRing", "GameMenuRingColor", "GameMenuEscHint")), texts.toString());
        assertFalse(texts.contains("BackgroundColor"));
        assertNotNull(view.getFixationRow());

        view.getResumeButton().fire();
        assertTrue(resumed.get());
    }

    /**
     * An evaluation: only the volume, Resume and Quit (decision of the maintainer of 13/11/2026).
     */
    @Test
    void shouldOfferOnlyTheVolumeResumeAndQuitToAnEvaluation() {
        // In the JVM of an evaluation: nothing more, neither its theme nor its buttons (maintainer's decision of
        // 24/11/2026: they are changed in the settings of the main menu, so as not to disturb the results)
        net.gazeplay.components.CssUtil.useTheThemeOfTheEvaluations();
        final GameMenuView view;
        try {
            view = new GameMenuView(translator, Locale.FRENCH, config, null, GameMenuView.Kind.EVALUATION, () -> { });
        } finally {
            net.gazeplay.components.CssUtil.useTheThemeOfTheMenus();
        }

        final List<String> texts = texts(view.getCard());
        for (final String themeOrButtons : List.of("GameTheme", "GameButtons", "EvalTheme", "EvalButtons")) {
            assertFalse(texts.contains(themeOrButtons), themeOrButtons);
        }
        assertNull(view.getGameThemeRow());
        assertTrue(texts.containsAll(List.of("EvalMenuTitle", "GameMenuResume", "EvalMenuQuit", "GameMenuVolume",
            "EvalMenuEscHint")), texts.toString());
        assertFalse(texts.contains("GameMenuRestart"));
        assertFalse(texts.contains("GameMenuFixation"));
        assertFalse(texts.contains("GameMenuRing"));
        assertFalse(texts.contains("GameMenuMusicVolume"));
        assertNull(view.getFixationRow());
    }

    /**
     * Tester's feedback of 2/12/2026 (D20): the menu of an evaluation shows its name and the way it is taken, as
     * labels, above the sound, nothing to change them.
     */
    @Test
    void shouldShowTheNameAndTheWayOfTakingTheEvaluation() {
        final java.util.SequencedMap<String, String> information = new java.util.LinkedHashMap<>();
        information.put("EvalMenuEvaluation", "Tests sons et vidéos");
        information.put("EvalOptions", "Autonomie soutien oral");
        final GameMenuView view = new GameMenuView(translator, Locale.FRENCH, config, null,
            GameMenuView.Kind.EVALUATION, java.util.EnumSet.allOf(net.gazeplay.MenuSetting.class), information,
            () -> { });

        final List<String> texts = texts(view.getCard());
        assertTrue(texts.containsAll(List.of("EvalMenuInformation", "EvalMenuEvaluation", "Tests sons et vidéos",
            "EvalOptions", "Autonomie soutien oral", "GameMenuVolume")), texts.toString());
        assertTrue(texts.indexOf("Tests sons et vidéos") < texts.indexOf("GameMenuVolume"), "above the sound");
        final List<Node> controls = new ArrayList<>();
        collectControls(view.getCard(), controls);
        assertTrue(controls.stream().noneMatch(node -> node instanceof javafx.scene.control.ChoiceBox<?>
            || node instanceof javafx.scene.control.ComboBox<?> || node instanceof javafx.scene.control.TextField),
            "nothing to change them");
    }

    private static void collectControls(final Node node, final List<Node> into) {
        into.add(node);
        if (node instanceof Parent parent) {
            parent.getChildrenUnmodifiable().forEach(child -> collectControls(child, into));
        }
    }

    @Test
    void shouldOfferTheSoundAndQuitToTheReplayOfAFile() {
        final GameMenuView view = new GameMenuView(translator, Locale.FRENCH, config, null, GameMenuView.Kind.REPLAY,
            () -> { });

        final List<String> texts = texts(view.getCard());
        assertTrue(texts.containsAll(List.of("GameMenuQuit", "GameMenuSound")), texts.toString());
        assertFalse(texts.contains("GameMenuRestart"));
        assertFalse(texts.contains("GameMenuFixation"));
    }

    /**
     * A setting that does not act on the game is greyed (17/11/2026), e.g. the speed and the size of the elements in
     * Cream pie.
     */
    @Test
    void shouldGreyTheSettingsThatDoNotActOnTheGame() {
        final GameMenuView view = new GameMenuView(translator, Locale.FRENCH, config, null, GameMenuView.Kind.GAME,
            net.gazeplay.MenuSetting.fixationWithSharedRing(), () -> { });

        assertFalse(view.getFixationRow().isDisabled());
        final javafx.scene.layout.VBox game = (javafx.scene.layout.VBox) view.getFixationRow().getParent();
        assertTrue(game.getChildren().get(2).isDisabled(), "speed");
        assertTrue(game.getChildren().get(3).isDisabled(), "size");
    }

    /**
     * The sliders change the settings, as the former side panel.
     */
    @Test
    void shouldChangeTheSettings() {
        final GameMenuView view = new GameMenuView(translator, Locale.FRENCH, config, null, GameMenuView.Kind.GAME,
            () -> { });
        final javafx.scene.control.Slider fixation = (javafx.scene.control.Slider)
            ((javafx.scene.layout.HBox) view.getFixationRow()).getChildren().get(2);

        fixation.setValue(1500);

        assertEquals(1500, config.getFixationLength());
    }

    /**
     * The theme of the games (24/11/2026): a row "Theme of the games" above the buttons of the games, never greyed, in a
     * game only (not in the menus, an evaluation or a replay); a choice changes it at once.
     */
    @Test
    void shouldChangeTheThemeOfTheGamesFromTheMenu() {
        final boolean before = Boolean.TRUE.equals(config.isGameDarkThemeEnabled());
        try {
            assertNull(new GameMenuView(translator, Locale.FRENCH, config, null, GameMenuView.Kind.GAME, () -> { })
                .getGameThemeRow(), "not in the JVM of a game");
            net.gazeplay.components.CssUtil.useTheThemeOfTheGames();
            assertNull(new GameMenuView(translator, Locale.FRENCH, config, null, GameMenuView.Kind.EVALUATION,
                () -> { }).getGameThemeRow());
            assertNull(new GameMenuView(translator, Locale.FRENCH, config, null, GameMenuView.Kind.REPLAY,
                () -> { }).getGameThemeRow());
            final GameMenuView view = new GameMenuView(translator, Locale.FRENCH, config, null,
                GameMenuView.Kind.GAME, net.gazeplay.MenuSetting.fixationWithSharedRing(), () -> { });
            final javafx.scene.layout.HBox row = view.getGameThemeRow();
            assertNotNull(row);
            assertFalse(row.isDisabled(), "acts on every game");
            final javafx.scene.layout.VBox game = (javafx.scene.layout.VBox) row.getParent();
            assertEquals(game.getChildren().size() - 2, game.getChildren().indexOf(row), "above the buttons");
            assertTrue(texts(row).contains("GameTheme"));
            final javafx.scene.layout.HBox choice = (javafx.scene.layout.HBox) row.getChildren().get(1);

            ((javafx.scene.control.ToggleButton) choice.getChildren().get(before ? 0 : 1)).fire();

            assertEquals(!before, config.isGameDarkThemeEnabled());
        } finally {
            net.gazeplay.components.CssUtil.useTheThemeOfTheMenus();
            config.getGameDarkThemeEnabledProperty().set(before);
        }
    }

    /**
     * The buttons of the games (24/11/2026): greyed in a game without buttons, changed at once in a game with buttons.
     */
    @Test
    void shouldChangeTheButtonsOfTheGames() {
        final boolean before = Boolean.TRUE.equals(config.isDarkButtonsEnabled());
        try {
            final GameMenuView without = new GameMenuView(translator, Locale.FRENCH, config, null,
                GameMenuView.Kind.GAME, net.gazeplay.MenuSetting.fixationWithSharedRing(), () -> { });
            final javafx.scene.layout.VBox game = (javafx.scene.layout.VBox) without.getFixationRow().getParent();
            assertTrue(game.getChildren().getLast().isDisabled(), "no buttons in this game");
            assertTrue(texts(game.getChildren().getLast()).contains("GameButtons"));

            final GameMenuView with = new GameMenuView(translator, Locale.FRENCH, config, null,
                GameMenuView.Kind.GAME,
                net.gazeplay.MenuSetting.fixationWithSharedRing(net.gazeplay.MenuSetting.GAME_BUTTONS), () -> { });
            final javafx.scene.layout.HBox row = (javafx.scene.layout.HBox)
                ((javafx.scene.layout.VBox) with.getFixationRow().getParent()).getChildren().getLast();
            assertFalse(row.isDisabled());
            final javafx.scene.layout.HBox choice = (javafx.scene.layout.HBox) row.getChildren().get(1);

            ((javafx.scene.control.ToggleButton) choice.getChildren().get(before ? 0 : 1)).fire();

            assertEquals(!before, config.isDarkButtonsEnabled());
        } finally {
            config.getDarkButtonsEnabledProperty().set(before);
        }
    }

    private static void click(final Node node) {
        javafx.event.Event.fireEvent(node, new javafx.scene.input.MouseEvent(
            javafx.scene.input.MouseEvent.MOUSE_CLICKED, 0, 0, 0, 0, javafx.scene.input.MouseButton.PRIMARY, 1,
            false, false, false, false, true, false, false, false, false, false, null));
    }

    /**
     * Maintainer's request of 18/11/2026: a click on the name of a setting puts back its default value.
     */
    @Test
    void shouldPutBackTheDefaultValueWhenTheNameIsClicked() {
        try {
            final GameMenuView view = new GameMenuView(translator, Locale.FRENCH, config, null, GameMenuView.Kind.GAME,
                () -> { });
            final javafx.scene.layout.HBox fixationRow = (javafx.scene.layout.HBox) view.getFixationRow();
            final javafx.scene.layout.HBox speedRow = (javafx.scene.layout.HBox)
                ((javafx.scene.layout.VBox) fixationRow.getParent()).getChildren().get(2);
            ((javafx.scene.control.Slider) fixationRow.getChildren().get(2)).setValue(1500);
            ((javafx.scene.control.Slider) speedRow.getChildren().get(2)).setValue(3);
            assertEquals(4, config.getAnimationSpeedRatio(), 1e-9);

            click(fixationRow.getChildren().get(0));
            click(speedRow.getChildren().get(0));

            assertEquals(Configuration.DEFAULT_VALUE_FIXATION_LENGTH, config.getFixationLength());
            assertEquals(Configuration.DEFAULT_VALUE_ANIMATION_SPEED_RATIO, config.getAnimationSpeedRatio(), 1e-9);
        } finally {
            config.resetGameSettings();
        }
    }
}
