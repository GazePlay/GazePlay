package net.gazeplay.ui;

import javafx.beans.InvalidationListener;
import javafx.beans.WeakInvalidationListener;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.media.MediaPlayer;
import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.ui.Translator;
import net.gazeplay.commons.utils.games.BackgroundMusicManager;
import net.gazeplay.ui.menus.MenuIcon;
import net.gazeplay.ui.menus.MenuStyle;

import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;

/**
 * The controls of the menu of a game screen (Esc) shared with the settings of the main menu, so that both look and
 * work the same (maintainer's request of 18/11/2026: the volumes of the settings were different from those of the menu
 * Esc): the sliders in the look of the menus with their value on the right, and the music with its buttons.
 */
public final class GameMenuControls {

    private GameMenuControls() {
    }

    /**
     * Key, in the properties of a slider, of its step for its buttons - and + (a Double), when it is not its block
     * increment.
     */
    static final String STEP = "gp-step";

    /**
     * Key, in the properties of a slider, of how its buttons - and + move it (a {@link DoubleBinaryOperator}: the value
     * now and the direction, -1 or 1, give the next value), for a slider whose steps are not even (the speed).
     */
    static final String STEPPER = "gp-stepper";

    /**
     * @return the slider, whose buttons - and + move it by this step (tester's feedback of 2/12/2026)
     */
    public static Slider withStep(final Slider slider, final double step) {
        slider.getProperties().put(STEP, step);
        return slider;
    }

    /**
     * @return the slider, whose buttons - and + move it as {@code stepper} says
     */
    public static Slider withStepper(final Slider slider, final DoubleBinaryOperator stepper) {
        slider.getProperties().put(STEPPER, stepper);
        return slider;
    }

    /**
     * @return the value of a slider after a step in a direction (-1 or 1): by its stepper, or by its step (its block
     *   increment by default), on the grid of its steps from its minimum, within its bounds
     */
    static double next(final Slider slider, final int direction) {
        final double value;
        if (slider.getProperties().get(STEPPER) instanceof DoubleBinaryOperator stepper) {
            value = stepper.applyAsDouble(slider.getValue(), direction);
        } else {
            final double step = slider.getProperties().get(STEP) instanceof Double given ? given
                : slider.getBlockIncrement();
            final double steps = (slider.getValue() - slider.getMin()) / step;
            // On the grid: from a value between two steps, the first step in the direction
            final double target = direction > 0 ? Math.floor(steps + 1e-9) + 1 : Math.ceil(steps - 1e-9) - 1;
            value = Math.round((slider.getMin() + target * step) * 1e6) / 1e6;
        }
        return Math.max(slider.getMin(), Math.min(slider.getMax(), value));
    }

    /**
     * Puts the buttons - and + on each side of the slider in its row (tester's feedback of 2/12/2026: a slider alone
     * was hard to set to a precise value); a button is greyed at its end of the slider.
     *
     * @return the row
     */
    public static HBox withStepButtons(final HBox row, final Slider slider) {
        final int index = row.getChildren().indexOf(slider);
        row.getChildren().add(index + 1, stepButton(slider, 1));
        row.getChildren().add(index, stepButton(slider, -1));
        return row;
    }

    /**
     * @return the button - (direction -1) or + (direction 1) of a slider
     */
    static Button stepButton(final Slider slider, final int direction) {
        final Button button = new Button(direction > 0 ? "+" : "\u2212");
        button.getStyleClass().add("gp-game-menu-step");
        button.setFocusTraversable(false);
        button.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        button.setOnAction(event -> slider.setValue(next(slider, direction)));
        button.disableProperty().bind(direction > 0
            ? slider.valueProperty().greaterThanOrEqualTo(slider.maxProperty())
            : slider.valueProperty().lessThanOrEqualTo(slider.minProperty()));
        return button;
    }

    /**
     * Gives a slider the look of the menu Esc: a thin track, a round thumb of the main color, no tick marks.
     */
    public static Slider styled(final Slider slider) {
        slider.setMinWidth(120);
        slider.setPrefWidth(200);
        slider.setMaxWidth(Double.MAX_VALUE);
        slider.setShowTickMarks(false);
        if (!slider.getStyleClass().contains("gp-game-menu-slider")) {
            slider.getStyleClass().add("gp-game-menu-slider");
        }
        HBox.setHgrow(slider, Priority.ALWAYS);
        return slider;
    }

    /**
     * @return the value of a slider as the menu Esc shows it, on its right, written with {@code format} and followed
     */
    public static Label value(final Slider slider, final DoubleFunction<String> format) {
        final Label value = new Label(format.apply(slider.getValue()));
        value.getStyleClass().add("gp-game-menu-value");
        value.setMinWidth(64);
        value.setAlignment(Pos.CENTER_RIGHT);
        // The value of the slider itself, read at each change: a slider putting itself on a step (the speed) changes its
        // value again during the change
        slider.valueProperty().addListener(observable -> value.setText(format.apply(slider.getValue())));
        return value;
    }

    /**
     * @return a slider in the look of the menu Esc and its value on its right
     */
    public static HBox sliderWithValue(final Slider slider, final DoubleFunction<String> format) {
        final HBox row = withStepButtons(new HBox(12, styled(slider), value(slider, format)), slider);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPrefWidth(300);
        return row;
    }

    /**
     * @return a volume as the menu Esc shows it, in percent
     */
    public static String percent(final double ratio) {
        return Math.round(ratio * 100) + " %";
    }

    /**
     * @return a slider of a volume, from 0 to 1, calling {@code onChange} with each new value
     */
    public static Slider volumeSlider(final double initial, final DoubleConsumer onChange) {
        final Slider slider = new Slider(0, 1, initial);
        slider.setBlockIncrement(0.05);
        slider.valueProperty().addListener((observable, before, now) -> onChange.accept(now.doubleValue()));
        return slider;
    }

    /**
     * @return the slider of the volume of the music, saved and heard at once
     */
    public static Slider musicVolumeSlider(final Configuration config) {
        return volumeSlider(config.getMusicVolume(), value -> {
            config.getMusicVolumeProperty().set(value);
            BackgroundMusicManager.getInstance().setVolume(value);
        });
    }

    /**
     * @return the slider of the volume of the sounds (and of the sounds and videos of the evaluations), saved at once
     */
    public static Slider effectsVolumeSlider(final Configuration config) {
        return volumeSlider(config.getEffectsVolume(), value -> config.getEffectsVolumeProperty().set(value));
    }

    /**
     * @return the title of the music playing and its buttons previous, play or pause, next
     */
    public static HBox musicPlayer(final Translator translator) {
        final BackgroundMusicManager music = BackgroundMusicManager.getInstance();
        final Label title = new Label(musicTitle(music));
        title.getStyleClass().add("gp-game-menu-note");
        title.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(title, Priority.ALWAYS);
        // (The properties may be missing on a manager replaced by a mock in the tests)
        // The music manager lives as long as the application, the menu of the games is built again after each game:
        // its listeners are held weakly by the manager and strongly by the row, so they go with the former menu
        // (maintainer's report of 2/12/2026: every former menu was kept, until the menu ran out of memory)
        final ChangeListener<Boolean> musicChanged = (observable, before, changing) -> {
            if (!changing) {
                title.setText(musicTitle(music));
            }
        };
        if (music.getIsMusicChanging() != null) {
            music.getIsMusicChanging().addListener(new WeakChangeListener<>(musicChanged));
        }
        final Button previous = MenuStyle.iconButton(MenuIcon.SKIP_PREVIOUS, text(translator, "GameMenuPrevious"),
            music::previous);
        final Button playPause = MenuStyle.iconButton(music.isPlaying() ? MenuIcon.PAUSE : MenuIcon.PLAY,
            text(translator, music.isPlaying() ? "GameMenuPause" : "GameMenuPlay"), () -> {
                if (music.isPlaying()) {
                    music.pause();
                } else {
                    music.play();
                }
            });
        final InvalidationListener playingChanged = (observable) -> {
            playPause.setGraphic((music.isPlaying() ? MenuIcon.PAUSE : MenuIcon.PLAY).create(32));
            playPause.getTooltip().setText(text(translator, music.isPlaying() ? "GameMenuPause" : "GameMenuPlay"));
            playPause.setAccessibleText(playPause.getTooltip().getText());
        };
        if (music.getIsPlayingProperty() != null) {
            music.getIsPlayingProperty().addListener(new WeakInvalidationListener(playingChanged));
        }
        final Button next = MenuStyle.iconButton(MenuIcon.SKIP_NEXT, text(translator, "GameMenuNext"), music::next);
        final HBox row = new HBox(8, title, previous, playPause, next);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getProperties().put(ChangeListener.class, musicChanged);
        row.getProperties().put(InvalidationListener.class, playingChanged);
        return row;
    }

    /**
     * @return the card "Sound" of the menu Esc: the music with its buttons (when {@code withMusic}), then the volume of
     * the music and the volume of the sounds; during an evaluation, the volume of its sounds and videos only. Shown the
     * same in the menu Esc and at the bottom of the menu of the games (maintainer's request of 18/11/2026).
     */
    public static VBox soundCard(final Translator translator, final Configuration config, final boolean withMusic,
                                 final boolean evaluation) {
        return soundCard(translator, config, withMusic, evaluation, true);
    }

    /**
     * @param withTitle whether the card shows its title "Sound": not at the bottom of the menu of the games, where the
     *                  card must stay low (the games above it, on a window of 600 pixels high)
     */
    public static VBox soundCard(final Translator translator, final Configuration config, final boolean withMusic,
                                 final boolean evaluation, final boolean withTitle) {
        final VBox card = new VBox(withTitle ? 10 : 4);
        if (withTitle) {
            final Label title = new Label(text(translator, "GameMenuSound"));
            title.getStyleClass().add("gp-game-menu-card-title");
            card.getChildren().add(title);
        }
        card.getStyleClass().add("gp-game-menu-card");
        card.setMaxWidth(Double.MAX_VALUE);
        if (evaluation) {
            card.getChildren().add(sliderRow(translator, "GameMenuVolume", effectsVolumeSlider(config),
                Configuration.DEFAULT_VALUE_EFFECTS_VOLUME));
            return card;
        }
        if (withMusic) {
            final HBox player = musicPlayer(translator);
            HBox.setHgrow(player, Priority.ALWAYS);
            final HBox music = new HBox(8, name(translator, "GameMenuMusic", null), player);
            music.setAlignment(Pos.CENTER_LEFT);
            card.getChildren().add(music);
        }
        card.getChildren().add(sliderRow(translator, "GameMenuMusicVolume", musicVolumeSlider(config),
            Configuration.DEFAULT_VALUE_MUSIC_VOLUME));
        card.getChildren().add(sliderRow(translator, "GameMenuEffectsVolume", effectsVolumeSlider(config),
            Configuration.DEFAULT_VALUE_EFFECTS_VOLUME));
        return card;
    }

    /**
     * @return a row of the menu Esc: the name of a volume (a click puts back its default value), its slider, its value
     */
    private static HBox sliderRow(final Translator translator, final String key, final Slider slider,
                                  final double defaultValue) {
        final Label name = name(translator, key, () -> slider.setValue(defaultValue));
        final HBox row = withStepButtons(new HBox(12, name, styled(slider), value(slider, GameMenuControls::percent)),
            slider);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /**
     * @return the choice "If the gaze leaves the moving target", two rounded segments in the look of the menu Esc (the
     *   chosen one filled with the main color): the fixation starts again from zero (by default) or keeps its progress,
     *   bound to the MOVING_FIXATION_KEPT setting (20/11/2026); the same in the menu Esc and in the settings of the main
     *   menu. {@link #selectMovingFixation} changes it.
     */
    public static HBox movingFixationChoice(final Translator translator, final Configuration config) {
        final javafx.scene.control.ToggleGroup group = new javafx.scene.control.ToggleGroup();
        final javafx.scene.control.ToggleButton restart = segment(text(translator, "MovingFixationRestart"), group);
        final javafx.scene.control.ToggleButton keep = segment(text(translator, "MovingFixationKeep"), group);
        (config.isMovingFixationKept() ? keep : restart).setSelected(true);
        group.selectedToggleProperty().addListener((observable, before, now) -> {
            if (now == null) {
                // A click on the chosen segment: it stays chosen
                before.setSelected(true);
                return;
            }
            config.getMovingFixationKeptProperty().set(now == keep);
        });
        final HBox choice = new HBox(2, restart, keep);
        choice.getStyleClass().add("gp-game-menu-segmented");
        choice.setAlignment(Pos.CENTER_LEFT);
        choice.setMaxWidth(Region.USE_PREF_SIZE);
        choice.setUserData(group);
        return choice;
    }

    /**
     * @param dark    the setting, true for dark
     * @param changed run after a change (e.g. the stylesheets applied again), may be null
     * @return a choice "light | dark" in the look of {@link #movingFixationChoice} (24/11/2026: the buttons of the
     * games in the menu Esc); {@link #selectMovingFixation} chooses in it too (false: light)
     */
    public static HBox lightOrDarkChoice(final Translator translator, final javafx.beans.property.BooleanProperty dark,
                                         final String lightKey, final String darkKey, final Runnable changed) {
        final javafx.scene.control.ToggleGroup group = new javafx.scene.control.ToggleGroup();
        final javafx.scene.control.ToggleButton light = segment(text(translator, lightKey), group);
        final javafx.scene.control.ToggleButton darkSegment = segment(text(translator, darkKey), group);
        (dark.get() ? darkSegment : light).setSelected(true);
        group.selectedToggleProperty().addListener((observable, before, now) -> {
            if (now == null) {
                // A click on the chosen segment: it stays chosen
                before.setSelected(true);
                return;
            }
            dark.set(now == darkSegment);
            if (changed != null) {
                changed.run();
            }
        });
        final HBox choice = new HBox(2, light, darkSegment);
        choice.getStyleClass().add("gp-game-menu-segmented");
        choice.setAlignment(Pos.CENTER_LEFT);
        choice.setMaxWidth(Region.USE_PREF_SIZE);
        choice.setUserData(group);
        return choice;
    }

    /**
     * Chooses a value in a choice made by {@link #movingFixationChoice}.
     */
    public static void selectMovingFixation(final HBox choice, final boolean kept) {
        final javafx.scene.control.ToggleGroup group = (javafx.scene.control.ToggleGroup) choice.getUserData();
        group.selectToggle(group.getToggles().get(kept ? 1 : 0));
    }

    /**
     * @return a part of a segmented choice of the menu Esc, in a group where one part is chosen
     */
    private static javafx.scene.control.ToggleButton segment(final String text,
                                                             final javafx.scene.control.ToggleGroup group) {
        final javafx.scene.control.ToggleButton segment = new javafx.scene.control.ToggleButton(text);
        segment.getStyleClass().add("gp-game-menu-segment");
        segment.setToggleGroup(group);
        segment.setMinWidth(Region.USE_PREF_SIZE);
        return segment;
    }

    /**
     * @return the name of a row of the menu Esc; a click on it runs {@code reset} (put back the default value), when
     * there is one
     */
    public static Label name(final Translator translator, final String key, final Runnable reset) {
        final Label name = new Label(text(translator, key));
        name.getStyleClass().add("gp-game-menu-label");
        name.setPrefWidth(170);
        name.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        if (reset != null) {
            name.setCursor(javafx.scene.Cursor.HAND);
            name.setTooltip(MenuStyle.tooltip(text(translator, "GameMenuResetHint")));
            name.setOnMouseClicked(event -> {
                reset.run();
                event.consume();
            });
        }
        return name;
    }

    private static String musicTitle(final BackgroundMusicManager music) {
        final MediaPlayer current = music.getCurrentMusic();
        final String title = BackgroundMusicManager.getMusicTitle(current);
        return title == null ? "" : title;
    }

    private static String text(final Translator translator, final String key) {
        final String translated = translator.translate(key);
        return translated == null ? key : translated;
    }
}
