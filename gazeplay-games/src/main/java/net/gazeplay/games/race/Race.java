package net.gazeplay.games.race;

import javafx.animation.Animation;
import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Dimension2D;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.util.Duration;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.gazeplay.GameLifeCycle;
import net.gazeplay.IGameContext;
import net.gazeplay.commons.gaze.devicemanager.GazeEvent;
import net.gazeplay.commons.random.ReplayablePseudoRandom;
import net.gazeplay.commons.utils.stats.Stats;
import net.gazeplay.components.GameStyle;
import net.gazeplay.components.RingThickness;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Game "FrogsRace" (reviewed on 30/10/2026, docs/suivi/REVUE_DES_JEUX.md): bugs (the flying Biboules) fly in the sky; each bug the
 * gaze (or the mouse) enters is caught by the frog of the bank, which shoots its tongue at it, and the frog of the
 * player hops forward on its lane (the first one, marked "You"). The three other frogs hop on their own, at the speed
 * of the variant; when a frog reaches the finish, the ranking is shown, then a new race starts, or, after the last race
 * of the variant (1, 3 or 5, or never, 3/12/2026), the statistics ("Bravo" first when the player won it).
 * <p>
 * Statistics: a goal to reach for each bug that appears, a goal reached for each bug caught.
 */
@Slf4j
public class Race extends Parent implements GameLifeCycle {

    /**
     * Bugs to catch for the frog of the player to reach the finish: one hop each.
     */
    static final int HOPS_TO_FINISH = 20;

    /**
     * Bugs flying at the same time.
     */
    static final int BUGS = 8;

    static final int LANES = 4;

    /**
     * The mouth of the catching frog, as fractions of the size of its picture (see outils/ressources/make_race_images.py).
     */
    private static final double CATCHER_MOUTH_X = 0.5;
    private static final double CATCHER_MOUTH_Y = 196.0 / 300;

    private static final String IMAGES = "data/race/images/";
    private static final String[] BUG_COLORS = {"Blue", "Green", "Yellow", "Orange", "Red"};
    private static final String[] OPPONENT_COLORS = {"blue", "orange", "violet"};

    private static final Duration HOP = Duration.millis(380);

    /**
     * Speed of a flying bug, in heights of the game area per second: drawn between these two at each new heading.
     */
    static final double BUG_MIN_SPEED = 0.10;
    static final double BUG_MAX_SPEED = 0.18;

    /**
     * Time between two headings of a bug, in seconds: drawn between these two.
     */
    static final double BUG_MIN_HEADING = 2.5;
    static final double BUG_MAX_HEADING = 5;

    /**
     * Radius of a bug for the bounces, as a fraction of its size: that of the ring of its fixation, so that two rings
     * never overlap (tester's feedback of 2/12/2026: the bugs went over each other, the gaze lost the one it followed).
     */
    static final double BUG_RADIUS = 0.62;

    private final IGameContext gameContext;
    private final Stats stats;
    private final RaceVariant variant;
    /**
     * How a bug is caught (26/11/2026): at once, the game of before, when not chosen.
     */
    @Getter
    private RaceCatch catchWay = RaceCatch.AT_ONCE;

    /**
     * When the game ends (3/12/2026), and the races run so far, over the new races.
     */
    private RaceEnd end = RaceEnd.ENDLESS;
    @Getter
    private int racesRun;
    private final ReplayablePseudoRandom random;

    private final Image catcherImage = new Image(IMAGES + "frog-catcher.png");
    private final Image flashImage = new Image(IMAGES + "Flash.png");
    private final Image[] bugImages = new Image[BUG_COLORS.length];

    /**
     * Animations of the race in progress, stopped when it ends.
     */
    private final List<Animation> animations = new ArrayList<>();

    @Getter
    private final List<Bug> bugs = new ArrayList<>();

    @Getter
    private final List<Racer> racers = new ArrayList<>();

    @Getter
    private Racer player;

    @Getter
    private int caught;

    @Getter
    private boolean raceOver;

    private Dimension2D dimension;
    /**
     * Moves the flying bugs at each frame (2/12/2026: in place of a transition for each bug, which could not bounce).
     */
    private AnimationTimer sky;
    private ImageView catcher;
    private Group scorePill;

    /**
     * The menu Esc opening counts as the gaze leaving the bugs (maintainer's decision of 3/12/2026): a fixation running
     * starts again from zero, or keeps its progress with the setting of the moving targets, and only goes on when its bug
     * is looked at again.
     */
    private final javafx.beans.value.ChangeListener<Boolean> menuListener = (observable, before, open) -> {
        if (open) {
            for (final Bug bug : bugs) {
                if (bug.fixation != null && bug.fixation.getStatus() == Animation.Status.RUNNING) {
                    leaveFixation(bug);
                }
            }
        }
    };

    /**
     * Creates the game with a new random seed.
     */
    public Race(final IGameContext gameContext, final Stats stats, final RaceVariant variant) {
        this(gameContext, stats, variant, new ReplayablePseudoRandom());
        this.stats.setGameSeed(random.getSeed());
    }

    /**
     * Creates the game with the random seed of a recorded one (replay).
     */
    public Race(final IGameContext gameContext, final Stats stats, final RaceVariant variant, final double gameSeed) {
        this(gameContext, stats, variant, new ReplayablePseudoRandom(gameSeed));
    }

    /**
     * Creates the game with its random generator (a new one, or that of a replay).
     */
    private Race(final IGameContext gameContext, final Stats stats, final RaceVariant variant,
                 final ReplayablePseudoRandom random) {
        this.gameContext = gameContext;
        this.stats = stats;
        this.variant = variant;
        this.random = random;
        for (int i = 0; i < BUG_COLORS.length; i++) {
            bugImages[i] = new Image(IMAGES + BUG_COLORS[i] + ".png");
        }
    }

    /**
     * @param catchWay how a bug is caught, before the launch
     * @return this game
     */
    public Race withCatch(final RaceCatch catchWay) {
        this.catchWay = catchWay == null ? RaceCatch.AT_ONCE : catchWay;
        return this;
    }

    /**
     * @param raceEnd when the game ends, before the launch
     * @return this game
     */
    public Race withEnd(final RaceEnd raceEnd) {
        this.end = raceEnd == null ? RaceEnd.ENDLESS : raceEnd;
        return this;
    }

    @Override
    public void launch() {
        raceOver = false;
        caught = 0;
        getChildren().clear();
        animations.clear();
        bugs.clear();
        racers.clear();
        dimension = gameContext.getGamePanelDimensionProvider().getDimension2D();

        getChildren().add(createBackground());
        createLanes();
        createCatcher();
        updateScorePill();
        for (int i = 0; i < BUGS; i++) {
            addBug();
        }

        // Already there when the game area was not cleared before a new race
        if (!gameContext.getChildren().contains(this)) {
            gameContext.getChildren().add(this);
        }
        stats.notifyNewRoundReady();
        gameContext.getGazeDeviceManager().addStats(stats);
        if (catchWay == RaceCatch.AT_ONCE) {
            gameContext.setOffFixationLengthControl();
        }

        for (final Racer racer : racers) {
            if (!racer.player) {
                scheduleHop(racer);
            }
        }
        startSky();
        gameContext.getPause().pausedProperty().removeListener(menuListener);
        gameContext.getPause().pausedProperty().addListener(menuListener);
    }

    @Override
    public void dispose() {
        gameContext.getPause().pausedProperty().removeListener(menuListener);
        if (sky != null) {
            sky.stop();
            sky = null;
        }
        animations.forEach(Animation::stop);
        animations.clear();
        for (final Bug bug : bugs) {
            bug.stopFixation();
            gameContext.getGazeDeviceManager().removeEventFilter(bug);
        }
        bugs.clear();
        getChildren().clear();
    }

    // ----------------------------------------------------------------------------------------------------------------
    // Scenery

    /**
     * @return the background picture, as bright as the background settings ask (none when it is disabled)
     */
    private ImageView createBackground() {
        final ImageView background = new ImageView(new Image(IMAGES + "background.png"));
        background.setFitWidth(dimension.getWidth());
        background.setFitHeight(dimension.getHeight());
        // Fully opaque: the former setting BACKGROUND_STYLE (50 % when "light"), shown by no page and so "dark" for
        // everyone, was removed on 24/11/2026 (maintainer's decision)
        background.setOpacity(gameContext.getConfiguration().isBackgroundEnabled() ? 1 : 0);
        background.setMouseTransparent(true);
        return background;
    }

    /**
     * @return the top of a lane of the pond
     */
    private double laneTop(final int lane) {
        return dimension.getHeight() * (0.56 + lane * 0.105);
    }

    /**
     * @return the height of a lane
     */
    private double laneHeight() {
        return dimension.getHeight() * 0.095;
    }

    /**
     * @return the horizontal position of the start of the frogs
     */
    private double startX() {
        return dimension.getWidth() * 0.11;
    }

    /**
     * @return the horizontal position of the finish line
     */
    private double finishX() {
        return dimension.getWidth() * 0.92;
    }

    /**
     * The four lanes on the pond (the first one, of the player, in the main color, with "You"), the finish line, and a
     * frog at the start of each lane.
     */
    private void createLanes() {
        for (int lane = 0; lane < LANES; lane++) {
            final boolean ofPlayer = lane == 0;
            final Rectangle strip = new Rectangle(dimension.getWidth() * 0.01, laneTop(lane),
                dimension.getWidth() * 0.98, laneHeight());
            strip.setArcWidth(laneHeight());
            strip.setArcHeight(laneHeight());
            strip.setStyle(ofPlayer
                ? "-fx-fill: rgba(255, 255, 255, 0.35); -fx-stroke: -gp-accent; -fx-stroke-width: 4;"
                : "-fx-fill: rgba(255, 255, 255, 0.18);");
            strip.setMouseTransparent(true);
            getChildren().add(strip);
        }
        getChildren().add(createFinishLine());

        final Group you = GameStyle.pill(gameContext.getTranslator().translate("RaceYou"), laneHeight() * 0.32);
        you.setLayoutX(dimension.getWidth() * 0.018);
        you.setLayoutY(laneTop(0) + (laneHeight() - you.getBoundsInLocal().getHeight()) / 2);
        you.setMouseTransparent(true);
        getChildren().add(you);

        player = new Racer("green", 0, true, laneHeight() * 1.15);
        racers.add(player);
        for (int i = 0; i < OPPONENT_COLORS.length; i++) {
            final Racer opponent = new Racer(OPPONENT_COLORS[i], i + 1, false, laneHeight() * 0.95);
            final double raceSeconds = variant.getMinRaceSeconds()
                + random.nextDouble() * (variant.getMaxRaceSeconds() - variant.getMinRaceSeconds());
            opponent.hopInterval = raceSeconds * 1000 / HOPS_TO_FINISH;
            racers.add(opponent);
        }
        for (final Racer racer : racers) {
            getChildren().add(racer.view);
        }
    }

    /**
     * @return a checkered band across the lanes, at the finish
     */
    private Group createFinishLine() {
        final Group line = new Group();
        final double top = laneTop(0) - dimension.getHeight() * 0.01;
        final double bottom = laneTop(LANES - 1) + laneHeight() + dimension.getHeight() * 0.01;
        final double square = dimension.getHeight() * 0.018;
        int row = 0;
        for (double y = top; y < bottom; y += square, row++) {
            for (int column = 0; column < 2; column++) {
                final Rectangle cell = new Rectangle(finishX() + column * square, y, square,
                    Math.min(square, bottom - y));
                cell.setFill((row + column) % 2 == 0 ? Color.WHITE : Color.rgb(34, 30, 38));
                line.getChildren().add(cell);
            }
        }
        line.setMouseTransparent(true);
        return line;
    }

    /**
     * The frog of the bank, catching the bugs.
     */
    private void createCatcher() {
        catcher = new ImageView(catcherImage);
        catcher.setPreserveRatio(true);
        catcher.setFitHeight(dimension.getHeight() * 0.17);
        final double width = catcher.getFitHeight() * catcherImage.getWidth() / catcherImage.getHeight();
        catcher.setLayoutX((dimension.getWidth() - width) / 2);
        catcher.setLayoutY(dimension.getHeight() * 0.535 - catcher.getFitHeight());
        catcher.setMouseTransparent(true);
        getChildren().add(catcher);
    }

    /**
     * @return the horizontal position of the mouth of the frog of the bank, where its tongue starts
     */
    private double mouthX() {
        final double width = catcher.getFitHeight() * catcherImage.getWidth() / catcherImage.getHeight();
        return catcher.getLayoutX() + width * CATCHER_MOUTH_X;
    }

    /**
     * @return the vertical position of the mouth of the frog of the bank
     */
    private double mouthY() {
        return catcher.getLayoutY() + catcher.getFitHeight() * CATCHER_MOUTH_Y;
    }

    /**
     * The number of bugs caught, in a label at the top left.
     */
    private void updateScorePill() {
        if (scorePill != null) {
            getChildren().remove(scorePill);
        }
        scorePill = GameStyle.pill(gameContext.getTranslator().translate("RaceCaught") + " " + caught,
            dimension.getHeight() * 0.03);
        scorePill.setLayoutX(dimension.getWidth() * 0.015);
        scorePill.setLayoutY(dimension.getHeight() * 0.02);
        scorePill.setMouseTransparent(true);
        getChildren().add(scorePill);
    }

    // ----------------------------------------------------------------------------------------------------------------
    // Bugs

    private double bugSize() {
        return dimension.getHeight() * 0.085;
    }

    /**
     * Sends a new bug in the sky, at a random place, of a random color.
     */
    private void addBug() {
        final Bug bug = new Bug(bugImages[random.nextInt(bugImages.length)], flashImage, bugSize());
        // A free place of the sky, away from the other bugs when one is found
        for (int attempt = 0; attempt < 40; attempt++) {
            bug.setLayoutX(randomBugX());
            bug.setLayoutY(randomBugY());
            if (bugs.stream().noneMatch(other -> !other.caught && touching(bug, other))) {
                break;
            }
        }
        if (catchWay == RaceCatch.AT_ONCE) {
            bug.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> catchBug(bug));
            bug.addEventHandler(GazeEvent.GAZE_ENTERED, e -> catchBug(bug));
        } else {
            // After a fixation; a bug left keeps its progress when the setting of the moving targets says so
            bug.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> startFixation(bug));
            bug.addEventHandler(GazeEvent.GAZE_ENTERED, e -> startFixation(bug));
            bug.addEventHandler(MouseEvent.MOUSE_EXITED, e -> leaveFixation(bug));
            bug.addEventHandler(GazeEvent.GAZE_EXITED, e -> leaveFixation(bug));
        }
        gameContext.getGazeDeviceManager().addEventFilter(bug);
        bugs.add(bug);
        // Behind the frog of the bank and the score
        getChildren().add(getChildren().indexOf(catcher), bug);
        stats.incrementNumberOfGoalsToReach();
        newHeading(bug);
    }

    /**
     * @return a horizontal position of the sky drawn at random, for a bug
     */
    private double randomBugX() {
        return dimension.getWidth() * 0.04 + random.nextDouble() * (dimension.getWidth() * 0.92 - bugSize());
    }

    /**
     * @return a vertical position of the sky drawn at random, for a bug
     */
    private double randomBugY() {
        return dimension.getHeight() * 0.1 + random.nextDouble() * (dimension.getHeight() * 0.36 - bugSize());
    }

    /**
     * A new direction and speed for a bug, drawn at random, kept until its next heading.
     */
    private void newHeading(final Bug bug) {
        final double angle = random.nextDouble() * 2 * Math.PI;
        final double speed = dimension.getHeight()
            * (BUG_MIN_SPEED + random.nextDouble() * (BUG_MAX_SPEED - BUG_MIN_SPEED));
        bug.vx = Math.cos(angle) * speed;
        bug.vy = Math.sin(angle) * speed;
        bug.headingLeft = BUG_MIN_HEADING + random.nextDouble() * (BUG_MAX_HEADING - BUG_MIN_HEADING);
    }

    /**
     * Starts the frames of the sky.
     */
    private void startSky() {
        sky = new AnimationTimer() {
            private long last = -1;

            @Override
            public void handle(final long now) {
                final double seconds = last < 0 ? 0 : Math.min(0.05, (now - last) / 1e9);
                last = now;
                // The bugs stay where they are while the menu is open (D8, 3/12/2026)
                if (!gameContext.getPause().isPaused()) {
                    stepSky(seconds * gameContext.getAnimationSpeedRatioSource().getSpeedRatioProperty().get());
                }
            }
        };
        sky.start();
    }

    /**
     * Moves the flying bugs for a time: each one goes straight on, takes a new heading from time to time, bounces off
     * the edges of the sky and off the other bugs (tester's feedback of 2/12/2026: they went over each other). Equal
     * bugs: at a bounce, they exchange their speeds along the line between their centers, and are moved apart.
     *
     * @param seconds the time, already multiplied by the speed of the animations of the settings
     */
    void stepSky(final double seconds) {
        final List<Bug> flying = bugs.stream().filter(bug -> !bug.caught).toList();
        final double radius = bugRadius();
        final double minX = dimension.getWidth() * 0.04 + radius;
        final double maxX = dimension.getWidth() * 0.96 - radius;
        final double minY = dimension.getHeight() * 0.1 + radius;
        final double maxY = dimension.getHeight() * 0.46 - radius;
        for (final Bug bug : flying) {
            bug.headingLeft -= seconds;
            if (bug.headingLeft <= 0) {
                newHeading(bug);
            }
            double x = centerX(bug) + bug.vx * seconds;
            double y = centerY(bug) + bug.vy * seconds;
            if (x < minX || x > maxX) {
                x = Math.max(minX, Math.min(maxX, x));
                bug.vx = x == minX ? Math.abs(bug.vx) : -Math.abs(bug.vx);
            }
            if (y < minY || y > maxY) {
                y = Math.max(minY, Math.min(maxY, y));
                bug.vy = y == minY ? Math.abs(bug.vy) : -Math.abs(bug.vy);
            }
            moveCenter(bug, x, y);
        }
        for (int i = 0; i < flying.size(); i++) {
            for (int j = i + 1; j < flying.size(); j++) {
                bounce(flying.get(i), flying.get(j), radius, minX, maxX, minY, maxY);
            }
        }
    }

    /**
     * Two bugs touching: moved apart along the line between their centers, and, when they come closer, their speeds
     * along that line exchanged.
     */
    private void bounce(final Bug a, final Bug b, final double radius, final double minX, final double maxX,
                        final double minY, final double maxY) {
        double dx = centerX(b) - centerX(a);
        double dy = centerY(b) - centerY(a);
        double distance = Math.hypot(dx, dy);
        if (distance >= 2 * radius) {
            return;
        }
        if (distance < 1e-6) {
            dx = 1;
            dy = 0;
            distance = 1;
        }
        final double nx = dx / distance;
        final double ny = dy / distance;
        final double push = (2 * radius - distance) / 2;
        moveCenter(a, clamp(centerX(a) - nx * push, minX, maxX), clamp(centerY(a) - ny * push, minY, maxY));
        moveCenter(b, clamp(centerX(b) + nx * push, minX, maxX), clamp(centerY(b) + ny * push, minY, maxY));
        final double closing = (a.vx - b.vx) * nx + (a.vy - b.vy) * ny;
        if (closing > 0) {
            a.vx -= closing * nx;
            a.vy -= closing * ny;
            b.vx += closing * nx;
            b.vy += closing * ny;
        }
    }

    private static double clamp(final double value, final double min, final double max) {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * @return the radius of a bug for the bounces, that of the ring of its fixation
     */
    double bugRadius() {
        return bugSize() * BUG_RADIUS;
    }

    /**
     * @return whether two bugs are closer than twice their radius
     */
    boolean touching(final Bug a, final Bug b) {
        return Math.hypot(centerX(a) - centerX(b), centerY(a) - centerY(b)) < 2 * bugRadius();
    }

    /**
     * @return the horizontal center of a bug, that of its ring (in the middle of its pane, 1.4 times its size wide)
     */
    double centerX(final Bug bug) {
        return bug.getLayoutX() + bug.getTranslateX() + bugSize() * 0.7;
    }

    /**
     * @return the vertical center of a bug
     */
    double centerY(final Bug bug) {
        return bug.getLayoutY() + bug.getTranslateY() + bugSize() * 0.5;
    }

    private void moveCenter(final Bug bug, final double x, final double y) {
        bug.setLayoutX(x - bug.getTranslateX() - bugSize() * 0.7);
        bug.setLayoutY(y - bug.getTranslateY() - bugSize() * 0.5);
    }

    /**
     * The gaze (or the mouse) on a bug, catching after a fixation: the ring goes round it, from where it stopped if its
     * fixation was kept.
     */
    void startFixation(final Bug bug) {
        if (bug.caught || raceOver) {
            return;
        }
        if (bug.fixation != null && bug.fixation.getStatus() == Animation.Status.PAUSED) {
            gameContext.getPause().play(bug.fixation);
            return;
        }
        bug.stopFixation();
        bug.fixation = new Timeline(new KeyFrame(Duration.ZERO, new KeyValue(bug.progress, 0)),
            new KeyFrame(Duration.millis(gameContext.getConfiguration().getFixationLength()),
                new KeyValue(bug.progress, 1)));
        bug.fixation.setOnFinished(e -> catchBug(bug));
        // Stopped with the menu (D8): a bug looked at when the menu opens is not caught meanwhile
        gameContext.getPause().playFromStart(bug.fixation);
    }

    /**
     * The gaze leaving a bug during its fixation: it starts again from zero, or keeps its progress with the setting of
     * the moving targets (menu Esc).
     */
    void leaveFixation(final Bug bug) {
        if (bug.fixation != null && gameContext.getConfiguration().isMovingFixationKept()) {
            bug.fixation.pause();
        } else {
            bug.stopFixation();
        }
    }

    /**
     * The frog of the bank shoots its tongue at the bug, which is caught: counted, then replaced by another one; the
     * frog of the player hops.
     */
    void catchBug(final Bug bug) {
        if (bug.caught || raceOver) {
            return;
        }
        bug.stopFixation();
        bug.caught = true;
        gameContext.getGazeDeviceManager().removeEventFilter(bug);
        stats.incrementNumberOfGoalsReached();
        caught++;
        updateScorePill();
        // The croak of "Sounds of Life" (data/race/CREDITS.txt), since 18/11/2026 in place of a sound of a commercial
        // collection
        gameContext.getSoundManager().add("data/race/sounds/frog.mp3");
        bug.flash.setOpacity(1);

        final double bugX = bug.getLayoutX() + bug.getTranslateX() + bugSize() / 2;
        final double bugY = bug.getLayoutY() + bug.getTranslateY() + bugSize() / 2;
        final Line tongue = new Line(mouthX(), mouthY(), mouthX(), mouthY());
        tongue.setStroke(Color.rgb(240, 120, 150));
        tongue.setStrokeWidth(dimension.getHeight() * 0.012);
        tongue.setStrokeLineCap(StrokeLineCap.ROUND);
        tongue.setMouseTransparent(true);
        getChildren().add(getChildren().indexOf(catcher), tongue);

        // The tongue reaches the bug, then brings it back to the mouth
        final double toX = mouthX() - bugSize() / 2 - bug.getLayoutX();
        final double toY = mouthY() - bugSize() / 2 - bug.getLayoutY();
        final Timeline shot = new Timeline(
            new KeyFrame(Duration.millis(140), new KeyValue(tongue.endXProperty(), bugX),
                new KeyValue(tongue.endYProperty(), bugY),
                new KeyValue(bug.translateXProperty(), bug.getTranslateX()),
                new KeyValue(bug.translateYProperty(), bug.getTranslateY())),
            new KeyFrame(Duration.millis(340), new KeyValue(tongue.endXProperty(), mouthX()),
                new KeyValue(tongue.endYProperty(), mouthY()),
                new KeyValue(bug.translateXProperty(), toX),
                new KeyValue(bug.translateYProperty(), toY),
                new KeyValue(bug.scaleXProperty(), 0.3),
                new KeyValue(bug.scaleYProperty(), 0.3)));
        shot.setOnFinished(e -> {
            animations.remove(shot);
            getChildren().removeAll(tongue, bug);
            bugs.remove(bug);
            if (!raceOver) {
                addBug();
            }
        });
        play(shot);

        hop(player);
    }

    // ----------------------------------------------------------------------------------------------------------------
    // Racers

    /**
     * The next hop of another frog, after its interval (a little shorter or longer each time).
     */
    private void scheduleHop(final Racer racer) {
        final PauseTransition wait = new PauseTransition(
            Duration.millis(racer.hopInterval * (0.75 + random.nextDouble() * 0.5)));
        wait.setOnFinished(e -> {
            animations.remove(wait);
            if (!raceOver) {
                hop(racer);
                scheduleHop(racer);
            }
        });
        play(wait);
    }

    /**
     * A frog hops one step forward (in its jumping pose, along an arc); the race ends when it reaches the finish.
     */
    void hop(final Racer racer) {
        if (raceOver || racer.hops >= HOPS_TO_FINISH) {
            return;
        }
        racer.hops++;
        final double step = (finishX() - startX() - racer.width()) / HOPS_TO_FINISH;
        final double height = laneHeight() * 0.6;
        racer.view.setImage(racer.jump);
        final Timeline jump = new Timeline(
            new KeyFrame(HOP.divide(2), new KeyValue(racer.view.translateYProperty(), -height, Interpolator.EASE_OUT)),
            new KeyFrame(HOP, new KeyValue(racer.view.translateXProperty(), racer.hops * step),
                new KeyValue(racer.view.translateYProperty(), 0, Interpolator.EASE_IN)));
        jump.setOnFinished(e -> {
            animations.remove(jump);
            racer.view.setImage(racer.sit);
        });
        play(jump);
        if (racer.hops >= HOPS_TO_FINISH) {
            endRace(racer);
        }
    }

    /**
     * Shows the ranking (the winner first, then the others by their progress), then starts a new race; "Bravo" when the
     * player wins. After the last race of the variant, the statistics come in place of a new race.
     */
    private void endRace(final Racer winner) {
        raceOver = true;
        racesRun++;
        final boolean last = end.getRaces() > 0 && racesRun >= end.getRaces();
        final Runnable next = last ? () -> gameContext.showRoundStats(stats, this) : this::restart;
        final List<Racer> ranking = new ArrayList<>(racers);
        ranking.sort(Comparator.comparingInt((Racer racer) -> racer == winner ? 1 : 0)
            .thenComparingInt(racer -> racer.hops).reversed());
        final StringBuilder text = new StringBuilder(gameContext.getTranslator()
            .translate(winner.player ? "RaceWon" : "RaceLost"));
        for (int i = 0; i < ranking.size(); i++) {
            text.append('\n').append(i + 1).append(". ")
                .append(gameContext.getTranslator().translate(ranking.get(i).nameKey));
        }
        final Group card = GameStyle.card(text.toString(), dimension.getHeight() * 0.04, dimension.getWidth() * 0.5);
        card.setLayoutX((dimension.getWidth() - card.getBoundsInLocal().getWidth()) / 2);
        card.setLayoutY((dimension.getHeight() - card.getBoundsInLocal().getHeight()) / 2);
        getChildren().add(card);

        final PauseTransition show = new PauseTransition(Duration.seconds(3.5));
        show.setOnFinished(e -> {
            if (winner.player) {
                getChildren().remove(card);
                gameContext.playWinTransition(200, event -> next.run());
            } else {
                next.run();
            }
        });
        play(show);
    }

    /**
     * Starts a new race, after the end of the previous one.
     */
    private void restart() {
        dispose();
        gameContext.clear();
        launch();
    }

    /**
     * Plays an animation, kept to be stopped with the game, and paused with the menu (D8, 3/12/2026): the frogs, the
     * tongue and the waits between the hops.
     */
    private void play(final Animation animation) {
        animations.add(animation);
        gameContext.getPause().play(animation);
    }

    /**
     * A frog of the race: its pictures (sitting, jumping), its lane, its hops.
     */
    final class Racer {
        final Image sit;
        final Image jump;
        final ImageView view;
        final boolean player;
        final String nameKey;
        int hops;
        double hopInterval;

        Racer(final String color, final int lane, final boolean player, final double height) {
            this.player = player;
            this.nameKey = player ? "RaceYou" : "RaceFrog_" + color;
            sit = new Image(IMAGES + "frog-" + color + ".png");
            jump = new Image(IMAGES + "frog-" + color + "-jump.png");
            view = new ImageView(sit);
            view.setPreserveRatio(true);
            view.setFitHeight(height);
            view.setLayoutX(startX());
            view.setLayoutY(laneTop(lane) + laneHeight() - height);
            view.setMouseTransparent(true);
        }

        double width() {
            return view.getFitHeight() * sit.getWidth() / sit.getHeight();
        }
    }

    /**
     * A flying bug: its picture, and the flash shown when it is caught.
     */
    static final class Bug extends StackPane {
        final ImageView flash;
        /**
         * Speed of the flight, in pixels per second, and the time before the next heading.
         */
        double vx;
        double vy;
        double headingLeft;
        boolean caught;
        /**
         * The fixation catching it (26/11/2026), and its ring going round the bug.
         */
        Timeline fixation;
        final DoubleProperty progress = new SimpleDoubleProperty(0);
        final Arc ring;

        Bug(final Image picture, final Image flashPicture, final double size) {
            final ImageView view = new ImageView(picture);
            view.setPreserveRatio(true);
            view.setFitHeight(size);
            flash = new ImageView(flashPicture);
            flash.setPreserveRatio(true);
            flash.setFitHeight(size * 1.3);
            flash.setOpacity(0);
            final double radius = size * 0.62;
            ring = new Arc(0, 0, radius, radius, 90, 0);
            ring.setType(ArcType.OPEN);
            ring.setFill(null);
            // Straight ends: full only when it is (tester, point 33)
            ring.setStrokeLineCap(StrokeLineCap.BUTT);
            ring.setStyle("-fx-stroke: -gp-ring;");
            RingThickness.apply(ring, Math.max(4, size * 0.07));
            ring.setMouseTransparent(true);
            progress.addListener((observable, oldValue, newValue) -> ring.setLength(-360 * newValue.doubleValue()));
            // In a group of a fixed size, so that the ring growing does not move the bug
            final Rectangle room = new Rectangle(-radius * 1.2, -radius * 1.2, radius * 2.4, radius * 2.4);
            room.setFill(null);
            final Group ringGroup = new Group(room, ring);
            ringGroup.setMouseTransparent(true);
            getChildren().addAll(flash, view, ringGroup);
            setPrefSize(size * 1.4, size);
            setMinSize(size * 1.4, size);
            setMaxSize(size * 1.4, size);
        }

        void stopFixation() {
            if (fixation != null) {
                fixation.stop();
                fixation = null;
            }
            progress.set(0);
        }
    }

    /**
     * @return the settings of the menu (Esc) acting on this game (17/11/2026): the others are greyed; after a fixation,
     * its length, its ring, and whether a fixation left keeps its progress (26/11/2026)
     */
    @Override
    public java.util.Set<net.gazeplay.MenuSetting> menuSettings() {
        return catchWay == RaceCatch.FIXATION
            ? net.gazeplay.MenuSetting.fixationWithOwnRing(net.gazeplay.MenuSetting.ANIMATION_SPEED,
                net.gazeplay.MenuSetting.MOVING_FIXATION)
            : net.gazeplay.MenuSetting.of(net.gazeplay.MenuSetting.ANIMATION_SPEED);
    }
}
