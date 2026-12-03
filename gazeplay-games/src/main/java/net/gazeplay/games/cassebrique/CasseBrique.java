package net.gazeplay.games.cassebrique;

import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.geometry.Dimension2D;
import javafx.scene.Group;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import lombok.Getter;
import net.gazeplay.GameLifeCycle;
import net.gazeplay.IGameContext;
import net.gazeplay.commons.gamevariants.UserImagesVariant;
import net.gazeplay.commons.gaze.devicemanager.GazeEvent;
import net.gazeplay.commons.random.ReplayablePseudoRandom;
import net.gazeplay.commons.utils.stats.Stats;
import net.gazeplay.components.GameStyle;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * "Casse-brique" (brick breaker, reviewed on 3/11/2026, maintainer's rules): the paddle goes along the bottom where the
 * gaze or the mouse is (as the setting of the inputs allows) and sends the ball back towards a wall of bricks (the
 * drawing of the variant, more and smaller bricks from level to level, see {@link CasseBriqueLevel}). A brick hit breaks
 * (with a little flash); all the bricks broken: "Bravo", then a new wall, the same drawing and level, with all the
 * hearts again; after the last wall of the variant (1, 2 or 3, or never, 3/12/2026; one before), "Bravo" then the
 * statistics. Three lives: a fallen ball costs one, the ball comes back on the paddle; the three lost on a wall:
 * "Lost!" then the statistics. Without hearts (variant of 17/11/2026), a fallen ball just comes back on
 * the paddle and the game is never lost; each fallen ball is counted as a mistake, with or without hearts. Behind the
 * bricks, a soft background drawn by the game, or an image of the user found little by little: a new one at each wall,
 * the same ones again in the same order when all were shown.
 * <p>
 * One loop moves everything in real time, at the animation speed of the settings; nothing moves while the menu of the
 * game is open. (Before the review: a loop of 15 ms that never stopped, even after the win, which it started again
 * and again; a ball going 8 pixels at a time on every screen; no lives.)
 */
public class CasseBrique implements GameLifeCycle {

    static final int LIVES = 3;
    static final double FIRST_WAIT = 3;
    static final double WAIT_AFTER_FALL = 1.5;
    /**
     * The opacity of the veil over the image of the user at the start; none left when all the bricks are broken.
     */
    static final double VEIL_OPACITY = 0.92;

    /**
     * The soft colors of the bricks, 1 to 7 of the drawings (violet, blue, cyan, green, yellow, orange, red).
     */
    static final Color[] COLORS = {
        Color.rgb(175, 140, 225), Color.rgb(115, 165, 240), Color.rgb(110, 205, 225), Color.rgb(135, 205, 125),
        Color.rgb(250, 210, 95), Color.rgb(250, 165, 95), Color.rgb(240, 115, 125)};

    /**
     * The phases of a round of the game (PLAY, OVER): the current one decides what a gaze, a click or the end of an
     * animation does.
     */
    enum Phase { PLAY, OVER }

    private final IGameContext gameContext;
    private final Stats stats;
    @Getter
    private final CasseBriqueMap map;
    @Getter
    private final CasseBriqueLevel level;
    @Getter
    private final CasseBriqueBackground background;
    private final ReplayablePseudoRandom random;

    @Getter
    private Phase phase = Phase.OVER;
    @Getter
    private int lives;
    /**
     * Whether the user chose the hearts (variant "with hearts / without hearts", 17/11/2026); without them, no hearts
     * shown, a fallen ball comes back on the paddle and the game is never lost.
     */
    @Getter
    private boolean withLives = true;
    @Getter
    private int broken;
    /**
     * When the game ends (3/12/2026), and the walls broken so far.
     */
    private CasseBriqueEnd end = CasseBriqueEnd.WALLS_1;
    @Getter
    private int wallsDone;
    /**
     * The image of the user of the wall, its place in the list of the images: drawn at the first wall, the next one at
     * each new wall.
     */
    @Getter
    private int userImageIndex = -1;
    @Getter
    private int toBreak;

    private double width;
    private double height;
    private double top;

    private Group layer;
    private Group bricksLayer;
    private Group hud;
    private Rectangle area;
    /**
     * The light veil over the image of the user (variant "My images"), null without it.
     */
    @Getter
    private Rectangle veil;
    private Rectangle paddle;
    private Circle ball;

    @Getter
    private double paddleX;
    private double paddleWidth;
    private double paddleY;
    @Getter
    private double ballX;
    @Getter
    private double ballY;
    private double ballRadius;
    private double velocityX;
    private double velocityY;
    /**
     * Seconds before the ball leaves the paddle, 0 when it flies.
     */
    @Getter
    private double waiting;
    private double aimX;

    @Getter
    private final List<Brick> bricks = new ArrayList<>();
    private final EventHandler<Event> aimHandler = this::aim;
    private PauseTransition lostPause;

    private final AnimationTimer loop = new AnimationTimer() {
        private long last = -1;

        @Override
        public void handle(final long now) {
            final double seconds = last < 0 ? 0 : Math.min(0.05, (now - last) / 1e9);
            last = now;
            if (!Stats.isConfigMenuOpen()) {
                step(seconds);
            }
        }

        @Override
        public void stop() {
            super.stop();
            last = -1;
        }
    };
    private boolean manual;

    CasseBrique(final IGameContext gameContext, final Stats stats, final CasseBriqueMap map,
                final CasseBriqueLevel level, final CasseBriqueBackground background, final double gameSeed) {
        this.gameContext = gameContext;
        this.stats = stats;
        this.map = map;
        this.level = level;
        this.background = background;
        if (gameSeed < 0) {
            random = new ReplayablePseudoRandom();
            stats.setGameSeed(random.getSeed());
        } else {
            random = new ReplayablePseudoRandom(gameSeed);
        }
    }

    @Override
    public void launch() {
        // The game counts the mistakes: 0 until the first one (statistics, format 5)
        stats.countMistakes();
        final Dimension2D dimension = gameContext.getGamePanelDimensionProvider().getDimension2D();
        width = dimension.getWidth();
        height = dimension.getHeight();
        top = height * 0.1;
        broken = 0;
        veil = null;

        layer = new Group();
        area = new Rectangle(0, 0, width, height);
        area.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.rgb(205, 195, 245)), new Stop(1, Color.rgb(195, 230, 250))));
        layer.getChildren().add(area);
        if (background == CasseBriqueBackground.MY_IMAGES) {
            final ImageView image = userImage();
            if (image != null) {
                layer.getChildren().add(image);
                // A light veil hides the image, also around the bricks; it fades as the bricks break (maintainer's
                // request of 3/11/2026: with a sparse drawing the image was seen almost whole from the start)
                veil = new Rectangle(0, 0, width, height);
                veil.setFill(Color.rgb(245, 242, 255));
                veil.setOpacity(VEIL_OPACITY);
                veil.setMouseTransparent(true);
                layer.getChildren().add(veil);
            }
        } else {
            // A few soft round shapes on the gradient
            for (int i = 0; i < 9; i++) {
                final Circle spot = new Circle(width * (0.05 + 0.11 * i), height * (0.25 + 0.5 * random.nextDouble()),
                    height * (0.06 + 0.08 * random.nextDouble()), Color.rgb(255, 255, 255, 0.18));
                spot.setMouseTransparent(true);
                layer.getChildren().add(spot);
            }
        }
        bricksLayer = new Group();
        bricksLayer.setMouseTransparent(true);
        hud = new Group();
        hud.setMouseTransparent(true);

        paddleWidth = width * CasseBriqueLevel.PADDLE_WIDTH;
        paddleY = height * 0.92;
        paddleX = width / 2;
        aimX = paddleX;
        paddle = new Rectangle(paddleWidth, height * 0.03);
        paddle.setArcWidth(height * 0.03);
        paddle.setArcHeight(height * 0.03);
        paddle.setStyle("-fx-fill: -gp-accent; -fx-stroke: white; -fx-stroke-width: 3;");
        paddle.setMouseTransparent(true);
        ballRadius = height * 0.018;
        ball = new Circle(ballRadius, Color.WHITE);
        ball.setStroke(Color.rgb(60, 55, 90));
        ball.setStrokeWidth(Math.max(2, ballRadius * 0.25));
        ball.setMouseTransparent(true);

        layer.getChildren().addAll(bricksLayer, paddle, ball, hud);
        gameContext.getChildren().add(layer);

        buildBricks();

        // The paddle goes where the gaze or the mouse is (as the setting of the inputs allows: with the gaze only, the
        // game area stops the mouse; it used to listen to the whole scene)
        gameContext.getGazeDeviceManager().addEventFilter(area);
        area.addEventFilter(GazeEvent.ANY, aimHandler);
        layer.addEventFilter(MouseEvent.MOUSE_MOVED, aimHandler);
        layer.addEventFilter(MouseEvent.MOUSE_DRAGGED, aimHandler);

        lives = LIVES;
        waiting = FIRST_WAIT;
        gameContext.getGazeDeviceManager().addStats(stats);
        stats.notifyNewRoundReady();
        phase = Phase.PLAY;
        placePaddle();
        placeBallOnPaddle();
        showHud();
        if (!manual) {
            loop.start();
        }
    }

    /**
     * @return an image of the user, covering the screen behind the bricks; null if there is none
     */
    private ImageView userImage() {
        final List<File> images = UserImagesVariant.images(CasseBriqueBackground.USER_IMAGES_FOLDER);
        if (images.isEmpty()) {
            return null;
        }
        // Decoded at about the size of the screen, not at the size of the photo (27/11/2026, as in Bubbles, point 50: a
        // photo of 4000 x 3000 took 48 MB and time at the start); 1.5 times the largest side, so that a tall image still
        // covers a wide screen without being enlarged
        final double side = Math.max(width, height) * 1.5;
        userImageIndex = userImageIndex < 0 ? random.nextInt(images.size()) : (userImageIndex + 1) % images.size();
        final Image image = new Image(images.get(userImageIndex).toURI().toString(), side, side, true, true);
        final ImageView view = new ImageView(image);
        // Covers the screen, keeping its proportions (cut at the edges if needed)
        final double scale = Math.max(width / Math.max(1, image.getWidth()), height / Math.max(1, image.getHeight()));
        view.setFitWidth(image.getWidth() * scale);
        view.setFitHeight(image.getHeight() * scale);
        view.setLayoutX((width - view.getFitWidth()) / 2);
        view.setLayoutY((height - view.getFitHeight()) / 2);
        view.setMouseTransparent(true);
        return view;
    }

    /**
     * The bricks of the drawing for the level, in the top 55 % of the screen under the lives and the score: the width of
     * the screen shared by the columns of the level, the height of a brick 0.4 of its width (at most 10 % of the screen),
     * so that the bricks of the first levels are big.
     */
    private void buildBricks() {
        final String[] rows = map.rows(level);
        final int columns = level.getColumns();
        final double cellWidth = width / columns;
        final double cellHeight = Math.min(Math.min(height * 0.10, cellWidth * 0.4), (height * 0.55) / rows.length);
        final double gap = Math.max(2, cellHeight * 0.08);
        for (int line = 0; line < rows.length; line++) {
            for (int column = 0; column < rows[line].length(); column++) {
                final char cell = rows[line].charAt(column);
                if (cell < '1' || cell > '7') {
                    continue;
                }
                final Brick brick = new Brick(column * cellWidth + gap / 2, top + line * cellHeight + gap / 2,
                    cellWidth - gap, cellHeight - gap, COLORS[cell - '1'], 1);
                bricks.add(brick);
                bricksLayer.getChildren().add(brick.node);
            }
        }
        toBreak = bricks.size();
        for (int i = 0; i < toBreak; i++) {
            stats.incrementNumberOfGoalsToReach();
        }
    }

    /**
     * The paddle goes towards the gaze or the mouse.
     */
    private void aim(final Event event) {
        if (event instanceof GazeEvent gaze && (gaze.getEventType() == GazeEvent.GAZE_MOVED
            || gaze.getEventType() == GazeEvent.GAZE_ENTERED)) {
            aimAt(gaze.getX());
        } else if (event instanceof MouseEvent mouse) {
            aimAt(mouse.getX());
        }
    }

    /**
     * The place looked at (or of the mouse), where the paddle goes.
     */
    void aimAt(final double x) {
        aimX = x;
    }

    /**
     * Puts the paddle where it is aimed, inside the screen.
     */
    private void placePaddle() {
        paddleX = Math.max(paddleWidth / 2, Math.min(width - paddleWidth / 2, aimX));
        paddle.setX(paddleX - paddleWidth / 2);
        paddle.setY(paddleY - paddle.getHeight() / 2);
    }

    /**
     * Puts the ball on the paddle, before it is thrown.
     */
    private void placeBallOnPaddle() {
        ballX = paddleX;
        ballY = paddleY - paddle.getHeight() / 2 - ballRadius;
        placeBall();
    }

    /**
     * Puts the ball at its position.
     */
    private void placeBall() {
        ball.setCenterX(ballX);
        ball.setCenterY(ballY);
    }

    /**
     * One step of the game, of a duration in seconds.
     */
    void step(final double seconds) {
        if (phase != Phase.PLAY || seconds <= 0) {
            return;
        }
        final double ratio = Math.max(0.1, gameContext.getConfiguration().getAnimationSpeedRatio());
        final double dt = seconds * ratio;
        placePaddle();
        if (waiting > 0) {
            waiting -= dt;
            placeBallOnPaddle();
            if (waiting <= 0) {
                launchBall();
            }
            return;
        }
        // Small steps, so that the ball never goes through a brick
        final double distance = Math.hypot(velocityX, velocityY) * dt;
        final int steps = Math.max(1, (int) Math.ceil(distance / (ballRadius * 0.5)));
        for (int i = 0; i < steps && phase == Phase.PLAY && waiting <= 0; i++) {
            move(dt / steps);
        }
        placeBall();
    }

    /**
     * The ball leaves the paddle, upwards, a little to the side.
     */
    private void launchBall() {
        waiting = 0;
        final double angle = Math.toRadians(-20 + 40 * random.nextDouble());
        final double speed = CasseBriqueLevel.BALL_SPEED * height;
        velocityX = speed * Math.sin(angle);
        velocityY = -speed * Math.cos(angle);
    }

    /**
     * Moves the ball by a time: it bounces on the edges, the paddle and the bricks, which break.
     */
    private void move(final double dt) {
        ballX += velocityX * dt;
        ballY += velocityY * dt;
        // The edges
        if (ballX - ballRadius < 0 && velocityX < 0 || ballX + ballRadius > width && velocityX > 0) {
            velocityX = -velocityX;
        }
        // The top of the screen (maintainer's remark of 3/11/2026: it used to bounce under the lives and the score,
        // which are drawn over the ball)
        if (ballY - ballRadius < 0 && velocityY < 0) {
            velocityY = -velocityY;
        }
        if (ballY - ballRadius > height) {
            fall();
            return;
        }
        // The paddle: the farther from its middle, the more to the side the ball goes back
        final double halfHeight = paddle.getHeight() / 2;
        if (velocityY > 0 && ballY + ballRadius >= paddleY - halfHeight && ballY < paddleY + halfHeight
            && ballX >= paddleX - paddleWidth / 2 - ballRadius && ballX <= paddleX + paddleWidth / 2 + ballRadius) {
            final double place = Math.max(-1, Math.min(1, (ballX - paddleX) / (paddleWidth / 2)));
            final double angle = Math.toRadians(60 * place);
            final double speed = Math.hypot(velocityX, velocityY);
            velocityX = speed * Math.sin(angle);
            velocityY = -speed * Math.cos(angle);
            ballY = paddleY - halfHeight - ballRadius;
        }
        // The bricks: the first one touched, the ball bounces on its nearest side
        for (final Brick brick : bricks) {
            if (brick.touches(ballX, ballY, ballRadius)) {
                bounceOn(brick);
                hit(brick);
                break;
            }
        }
    }

    /**
     * Makes the ball bounce on a brick, on the side where it overlaps it the least.
     */
    private void bounceOn(final Brick brick) {
        final double overlapLeft = ballX + ballRadius - brick.x;
        final double overlapRight = brick.x + brick.width - (ballX - ballRadius);
        final double overlapTop = ballY + ballRadius - brick.y;
        final double overlapBottom = brick.y + brick.height - (ballY - ballRadius);
        final double horizontal = Math.min(overlapLeft, overlapRight);
        final double vertical = Math.min(overlapTop, overlapBottom);
        if (horizontal < vertical) {
            velocityX = overlapLeft < overlapRight ? -Math.abs(velocityX) : Math.abs(velocityX);
        } else {
            velocityY = overlapTop < overlapBottom ? -Math.abs(velocityY) : Math.abs(velocityY);
        }
    }

    /**
     * A brick hit: it cracks (a hard one, the first time) or breaks with a flash; all broken, "Bravo".
     */
    void hit(final Brick brick) {
        if (phase != Phase.PLAY || !bricks.contains(brick)) {
            return;
        }
        brick.hits--;
        if (brick.hits > 0) {
            brick.crack();
            return;
        }
        bricks.remove(brick);
        brick.burst();
        broken++;
        if (veil != null) {
            veil.setOpacity(VEIL_OPACITY * (1 - broken / (double) Math.max(1, toBreak)));
        }
        stats.incrementNumberOfGoalsReached();
        showHud();
        if (bricks.isEmpty()) {
            win();
        }
    }

    /**
     * The ball fallen: a mistake, one life less with the hearts; the ball comes back on the paddle, or "Lost!" after the
     * third.
     */
    void fall() {
        if (phase != Phase.PLAY) {
            return;
        }
        stats.incrementNumberOfMistakes();
        if (withLives) {
            lives--;
        }
        showHud();
        if (withLives && lives <= 0) {
            lose();
            return;
        }
        waiting = WAIT_AFTER_FALL;
        velocityX = 0;
        velocityY = 0;
        placeBallOnPaddle();
    }

    /**
     * Shows at the top the lives and the bricks broken.
     */
    private void showHud() {
        hud.getChildren().clear();
        final double fontSize = height * 0.035;
        final double margin = height * 0.025;
        final double heart = height * 0.055;
        // The lives: the hearts shared by the reviewed games (GameStyle.lives)
        if (withLives) {
            final Group hearts = GameStyle.lives(lives, LIVES, heart, width * 0.3, false);
            hearts.setLayoutX(margin);
            hearts.setLayoutY(margin * 0.6);
            hud.getChildren().add(hearts);
        }
        final Group pill = GameStyle.pill(gameContext.getTranslator().translate("CasseBriqueScore") + " " + broken
            + " / " + toBreak, fontSize);
        pill.setLayoutX(width - pill.getBoundsInLocal().getWidth() - margin);
        pill.setLayoutY(margin * 0.6);
        hud.getChildren().add(pill);
    }

    /**
     * All the bricks are broken: the win animation, then a new wall, or after the last wall the statistics screen.
     */
    private void win() {
        if (phase != Phase.PLAY) {
            return;
        }
        phase = Phase.OVER;
        loop.stop();
        wallsDone++;
        if (end.getWalls() == 0 || wallsDone < end.getWalls()) {
            gameContext.playWinTransition(500, event -> {
                dispose();
                gameContext.clear();
                launch();
            });
            return;
        }
        stats.takeScreenShot();
        gameContext.playWinTransition(500, event -> gameContext.showRoundStats(stats, this));
    }

    /**
     * @param end when the game ends (see {@link CasseBriqueEnd}), before the launch
     */
    void setEnd(final CasseBriqueEnd end) {
        this.end = end == null ? CasseBriqueEnd.WALLS_1 : end;
    }

    /**
     * No life left: "Lost" for 2 s, then the statistics screen, once.
     */
    private void lose() {
        if (phase != Phase.PLAY) {
            return;
        }
        phase = Phase.OVER;
        loop.stop();
        ball.setVisible(false);
        stats.takeScreenShot();
        final Group card = GameStyle.card(gameContext.getTranslator().translate("CasseBriqueLost"), height * 0.06,
            width * 0.6);
        card.setLayoutX(width / 2 - card.getBoundsInLocal().getWidth() / 2);
        card.setLayoutY(height / 2 - card.getBoundsInLocal().getHeight() / 2);
        hud.getChildren().add(card);
        lostPause = new PauseTransition(Duration.seconds(2));
        lostPause.setOnFinished(event -> gameContext.showRoundStats(stats, this));
        // Waits while the menu Esc is open (D8)
        gameContext.getPause().play(lostPause);
    }

    /**
     * @param withLives whether the user chose the hearts (see {@code LivesVariant}), before the launch
     */
    void setWithLives(final boolean withLives) {
        this.withLives = withLives;
    }

    /**
     * For the tests: the loop does not run, {@link #step(double)} is called instead.
     */
    void setManual() {
        manual = true;
        loop.stop();
    }

    /**
     * For the tests: the ball at a place, going a way (heights of the screen per second).
     */
    void throwBall(final double x, final double y, final double vx, final double vy) {
        waiting = 0;
        ballX = x;
        ballY = y;
        velocityX = vx * height;
        velocityY = vy * height;
        placeBall();
    }

    double getHeight() {
        return height;
    }

    double getWidth() {
        return width;
    }

    double getPaddleWidth() {
        return paddleWidth;
    }

    @Override
    public void dispose() {
        phase = Phase.OVER;
        loop.stop();
        if (lostPause != null) {
            lostPause.stop();
        }
        if (area != null) {
            gameContext.getGazeDeviceManager().removeEventFilter(area);
        }
        bricks.clear();
        if (layer != null) {
            gameContext.getChildren().remove(layer);
            layer = null;
        }
    }

    /**
     * A brick: a rounded block of a soft color, with a light top; a hard one is darker and cracks at its first hit.
     */
    final class Brick {
        @Getter
        private final double x;
        @Getter
        private final double y;
        @Getter
        private final double width;
        private final double height;
        @Getter
        private int hits;
        private final Group node;
        private final Rectangle body;
        private final Rectangle crack;

        Brick(final double x, final double y, final double width, final double height, final Color color,
              final int hits) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.hits = hits;
            final double arc = Math.min(width, height) * 0.45;
            body = new Rectangle(x, y, width, height);
            body.setArcWidth(arc);
            body.setArcHeight(arc);
            body.setFill(hits > 1 ? color.darker() : color);
            body.setStroke(Color.rgb(255, 255, 255, 0.85));
            body.setStrokeWidth(Math.max(1.5, height * 0.06));
            final Rectangle light = new Rectangle(x + width * 0.12, y + height * 0.14, width * 0.76, height * 0.22);
            light.setArcWidth(height * 0.22);
            light.setArcHeight(height * 0.22);
            light.setFill(Color.rgb(255, 255, 255, 0.35));
            crack = new Rectangle(x + width * 0.48, y + height * 0.12, Math.max(2, width * 0.04), height * 0.76);
            crack.setFill(Color.rgb(255, 255, 255, 0.85));
            crack.setRotate(18);
            crack.setVisible(false);
            node = new Group(body, light, crack);
        }

        boolean touches(final double cx, final double cy, final double radius) {
            final double nearestX = Math.max(x, Math.min(cx, x + width));
            final double nearestY = Math.max(y, Math.min(cy, y + height));
            return Math.hypot(cx - nearestX, cy - nearestY) <= radius;
        }

        void crack() {
            crack.setVisible(true);
            body.setFill(((Color) body.getFill()).brighter());
        }

        void burst() {
            final ScaleTransition pop = new ScaleTransition(Duration.millis(220), node);
            pop.setToX(1.25);
            pop.setToY(1.6);
            final FadeTransition fade = new FadeTransition(Duration.millis(260), node);
            fade.setToValue(0);
            fade.setOnFinished(event -> bricksLayer.getChildren().remove(node));
            // Paused with the menu Esc (D8)
            gameContext.getPause().play(pop);
            gameContext.getPause().play(fade);
        }
    }

    /**
     * @return the settings of the menu (Esc) acting on this game (17/11/2026): the others are greyed
     */
    @Override
    public java.util.Set<net.gazeplay.MenuSetting> menuSettings() {
        return net.gazeplay.MenuSetting.of(net.gazeplay.MenuSetting.ANIMATION_SPEED);
    }
}
