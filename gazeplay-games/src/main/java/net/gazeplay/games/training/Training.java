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
 * avez terminé tout l'entraînement", then the statistics screen. Only the examiner goes from a screen to the next, with
 * Space, also to pass a step; nothing on the screen tells it to the participant (maintainer's request of 1/12/2026).
 * When the gaze leaves the key during its fixation, the ring starts again from zero or keeps its progress, as chosen in
 * the settings ("Si le regard quitte la cible", MOVING_FIXATION_KEPT). No mistake, no time limit, no voice. Everything is drawn on a screen of 1280 × 720 pixels,
 * scaled to the game area; the instructions are placeholders until the texts of the maintainer.
 */
public class Training implements GameLifeCycle {

    /**
     * The screens of the game, in their order for each step: the instruction, the step itself, its end; then, after the
     * end of step 3, the end of the whole training.
     */
    enum Screen { INSTRUCTION, STEP, STEP_END, FINAL, OVER }

    static final double WIDTH = 1280;
    static final double HEIGHT = 720;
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
        final double scale = Math.min(dimension.getWidth() / WIDTH, dimension.getHeight() / HEIGHT);
        content = new Group();
        content.setMouseTransparent(true);
        ring = new FixationRing();
        // The whole screen receives the gaze and the mouse, in the coordinates of the screen of 1280 × 720
        area = new Rectangle(0, 0, WIDTH, HEIGHT);
        area.setFill(Color.TRANSPARENT);
        stage = new Group(content, ring, area);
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

        step = 1;
        showInstruction();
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
     * The instruction of the current step (a placeholder until the texts of the maintainer).
     */
    void showInstruction() {
        screen = Screen.INSTRUCTION;
        clearStep();
        background.setFill(dark ? DARK_BACKGROUND : LIGHT_BACKGROUND);
        final Group progress = progress(step, true);
        final Group picture = instructionPicture();
        final Text title = text(translator.translate("TrainingInstructionTitle" + step), 64, true, ink);
        final Text body = text(translator.translate("TrainingInstructionText" + step), 38, false, softInk);
        body.setWrappingWidth(980);
        title.setWrappingWidth(980);
        stack(130, 36, progress, picture, title, body);
        content.getChildren().setAll(progress, picture, title, body);
    }

    /**
     * The step itself: the key in the middle (step 1), or the corridor with the key and the lock (steps 2 and 3).
     */
    void showStep() {
        screen = Screen.STEP;
        clearStep();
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
        if (!loopRunning) {
            loopRunning = true;
            loop.start();
        }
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
        background.setFill(dark ? DARK_BACKGROUND : LIGHT_BACKGROUND);
        final Group check = check(150);
        final Text bravo = text(translator.translate("TrainingBravo"), 80, true, ink);
        final Text done = text(translator.translate("TrainingStepDone").replace("{0}", String.valueOf(step)), 46,
            false, softInk);
        final Group progress = progress(step, false);
        stack(150, 40, check, bravo, done, progress);
        content.getChildren().setAll(check, bravo, done, progress);
    }

    /**
     * "Bravo, vous avez terminé tout l'entraînement."
     */
    void showFinal() {
        screen = Screen.FINAL;
        clearStep();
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
        next();
    }

    /**
     * Goes to the next screen.
     */
    void next() {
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
                gameContext.showRoundStats(stats, this);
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
        if (Stats.isConfigMenuOpen() || screen != Screen.STEP || seconds <= 0) {
            return;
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
        if (map.fits(nextX, nextY, KEY_RADIUS)) {
            keyX = nextX;
            keyY = nextY;
        } else if (map.fits(nextX, keyY, KEY_RADIUS)) {
            keyX = nextX;
        } else if (map.fits(keyX, nextY, KEY_RADIUS)) {
            keyY = nextY;
        }
        placeKey();
        if (Math.hypot(keyX - map.getLockX(), keyY - map.getLockY()) <= LOCK_REACH) {
            stepDone();
        }
    }

    /**
     * The step is done: one goal reached, then its end.
     */
    private void stepDone() {
        stats.incrementNumberOfGoalsReached();
        showStepEnd();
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
        if (loopRunning) {
            loop.stop();
            loopRunning = false;
        }
    }

    private void placeKey() {
        keyNode.setLayoutX(keyX);
        keyNode.setLayoutY(keyY);
    }

    @Override
    public void dispose() {
        screen = Screen.OVER;
        clearStep();
        if (area != null) {
            gameContext.getGazeDeviceManager().removeEventFilter(area);
            area = null;
        }
        gameContext.getPrimaryScene().removeEventHandler(KeyEvent.KEY_PRESSED, keyHandler);
        if (stage != null) {
            gameContext.getChildren().removeAll(background, stage);
            stage = null;
            background = null;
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
        double totalHeight = -gap;
        for (final Node node : nodes) {
            totalHeight += node.getLayoutBounds().getHeight() + gap;
        }
        double y = Math.max(top, (HEIGHT - totalHeight) / 2);
        for (final Node node : nodes) {
            final javafx.geometry.Bounds bounds = node.getBoundsInParent();
            node.setLayoutX(node.getLayoutX() + WIDTH / 2 - (bounds.getMinX() + bounds.getWidth() / 2));
            node.setLayoutY(node.getLayoutY() + y - bounds.getMinY());
            y += node.getLayoutBounds().getHeight() + gap;
        }
    }
}
