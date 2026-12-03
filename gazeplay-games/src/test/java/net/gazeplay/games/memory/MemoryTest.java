package net.gazeplay.games.memory;

import javafx.geometry.Dimension2D;
import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.text.Text;
import net.gazeplay.IGameContext;
import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.gamevariants.GroupedGameVariant;
import net.gazeplay.commons.gamevariants.IGameVariant;
import net.gazeplay.commons.gamevariants.UserImagesVariant;
import net.gazeplay.commons.ui.Translator;
import net.gazeplay.commons.utils.stats.LevelsReport;
import net.gazeplay.commons.utils.stats.Stats;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import org.mockito.Answers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.util.WaitForAsyncUtils;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Memory (reviewed on 30/10/2026, one card in the menu instead of six): the variants, the cards of a round, a pair
 * found or not, the dynamic difficulty, the pictures of the user.
 */
@ExtendWith(ApplicationExtension.class)
class MemoryTest {

    /** The games launched by a test, closed after it (18/11/2026). */
    @org.junit.jupiter.api.extension.RegisterExtension
    final net.gazeplay.games.LaunchedGames launchedGames = new net.gazeplay.games.LaunchedGames();

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    IGameContext gameContext;

    @Mock
    Configuration configuration;

    @Mock
    Translator translator;

    @Mock
    Stats stats;

    private final Pane gameArea = new Pane();

    /** The pause of the menu Esc (D8). */
    private final net.gazeplay.components.GamePause pause = new net.gazeplay.components.GamePause();

    private Memory launched;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
        when(gameContext.getChildren()).thenReturn(gameArea.getChildren());
        when(gameContext.getGamePanelDimensionProvider().getDimension2D()).thenReturn(new Dimension2D(1366, 768));
        when(gameContext.getConfiguration()).thenReturn(configuration);
        when(gameContext.getTranslator()).thenReturn(translator);
        when(translator.translate(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        when(configuration.getFixationLength()).thenReturn(100);
        when(stats.getLevelsReport()).thenReturn(mock(LevelsReport.class));
        when(gameContext.getPause()).thenReturn(pause);
    }

    @AfterEach
    void stopTheGame() throws Exception {
        if (launched != null) {
            WaitForAsyncUtils.asyncFx(launched::dispose).get();
        }
    }

    private Memory launchedGame(String content, String cards, String size) throws Exception {
        String folder = MemoryContent.USER_IMAGES.getKey().equals(content) ? MemoryContent.USER_IMAGES_FOLDER : null;
        launched = WaitForAsyncUtils.asyncFx(() -> {
            Memory memory = new Memory(gameContext, stats, new GroupedGameVariant(content, cards, size, folder), 1234);
            launchedGames.add(memory).launch();
            return memory;
        }).get();
        return launched;
    }

    /**
     * What the cards show at the top, the cards hidden or visible at the bottom, and for each the 5 sizes and the
     * dynamic difficulty; the variants are written and read back (command line of the game, replay).
     */
    @Test
    void shouldOfferTheSixFormerGamesAndTheUserPictures() {
        Set<IGameVariant> variants = new MemoryGameVariantGenerator().getVariants();
        // 4 contents, hidden or visible, 4 ends (3/12/2026), 5 sizes (the dynamic difficulty removed on 3/12/2026)
        assertEquals(4 * 2 * 4 * 5, variants.size());
        assertEquals(MemoryEnd.GRIDS_3, MemoryEnd.of((GroupedGameVariant) variants.iterator().next()));
        Map<String, Long> byGroup = variants.stream().map(GroupedGameVariant.class::cast)
            .collect(Collectors.groupingBy(GroupedGameVariant::getGroup, Collectors.counting()));
        assertEquals(Set.of("MemoryContentImages", "MemoryContentLetters", "MemoryContentNumbers",
            "MemoryContentUserImages"), byGroup.keySet());
        for (IGameVariant variant : variants) {
            assertEquals(variant, IGameVariant.toGameVariant(variant.toString()), variant.toString());
            GroupedGameVariant grouped = (GroupedGameVariant) variant;
            assertEquals(grouped.getGroup().equals("MemoryContentUserImages") ? "images" : null,
                UserImagesVariant.folderOf(variant));
        }
    }

    /**
     * A round of letters, face down, 2 x 3: 6 cards, 3 pairs of distinct letters drawn by the game; one goal to reach
     * per pair.
     */
    @Test
    void shouldDealTheCardsOfARound() throws Exception {
        Memory memory = launchedGame("MemoryContentLetters", MemoryGameVariantGenerator.HIDDEN, "2x3");

        assertEquals(6, memory.getCards().size());
        Map<Integer, Long> byId = memory.getCards().stream()
            .collect(Collectors.groupingBy(MemoryCard::getPairId, Collectors.counting()));
        assertEquals(Map.of(0, 2L, 1, 2L, 2, 2L), byId);
        assertTrue(memory.getCards().stream().noneMatch(MemoryCard::isFaceShown), "face down");
        verify(stats).incrementNumberOfGoalsToReach(3);
        assertEquals(1, texts().filter(text -> text.equals("MemoryPairs 0 / 3")).count());
    }

    /**
     * Tester's feedback of 20/11/2026, point 29: a picture is on a white card, whatever the theme, and the whole card
     * is chosen with the mouse, not only the drawing; a letter too, written in the dark text color of the light theme
     * (maintainer's decision of 23/11/2026: the same cards in both themes).
     */
    @Test
    void shouldPutThePicturesOnAWhiteCardChosenEverywhere() throws Exception {
        Memory pictures = launchedGame("MemoryContentImages", MemoryGameVariantGenerator.VISIBLE, "2x2");
        javafx.scene.shape.Rectangle surface = surfaceOf(pictures.getCards().get(0));
        assertTrue(surface.getStyle().contains("-fx-fill: #FFFFFF"), surface.getStyle());
        assertFalse(surface.isMouseTransparent());

        Memory letters = launchedGame("MemoryContentLetters", MemoryGameVariantGenerator.VISIBLE, "2x2");
        javafx.scene.shape.Rectangle letterSurface = surfaceOf(letters.getCards().get(0));
        assertTrue(letterSurface.getStyle().contains("-fx-fill: #FFFFFF"), letterSurface.getStyle());
        assertFalse(letterSurface.isMouseTransparent());
        javafx.scene.Group face = (javafx.scene.Group) letters.getCards().get(0).getChildren().get(0);
        javafx.scene.text.Text glyph = (javafx.scene.text.Text) face.getChildren().get(1);
        assertTrue(glyph.getStyle().contains("-fx-fill: #2B2118"), glyph.getStyle());
    }

    private static javafx.scene.shape.Rectangle surfaceOf(MemoryCard card) {
        javafx.scene.Group face = (javafx.scene.Group) card.getChildren().get(0);
        return (javafx.scene.shape.Rectangle) face.getChildren().get(0);
    }

    @Test
    void shouldShowTheCardsFaceUpInTheVisibleVersion() throws Exception {
        Memory memory = launchedGame("MemoryContentNumbers", MemoryGameVariantGenerator.VISIBLE, "2x2");

        assertTrue(memory.getCards().stream().allMatch(MemoryCard::isFaceShown));
    }

    /**
     * The ring of the fixation has the color of the rings of the settings ({@code -gp-ring}, the main color by default),
     * on a face and on the back too (24/11/2026: on the back, it used to take the color of the "?", whatever the
     * setting); the back has a color of its own, not the main color, so that the ring is seen on it without a light
     * edge (tester's feedback of 2/12/2026).
     */
    @Test
    void shouldShowTheRingOfTheFixationInAColorSeenOnTheCard() throws Exception {
        Memory hidden = launchedGame("MemoryContentNumbers", MemoryGameVariantGenerator.HIDDEN, "2x2");
        WaitForAsyncUtils.asyncFx(() -> javafx.event.Event.fireEvent(hidden.getCards().get(0),
            new net.gazeplay.commons.gaze.devicemanager.GazeEvent(
                net.gazeplay.commons.gaze.devicemanager.GazeEvent.GAZE_ENTERED, 1, 0, 0))).get();
        assertEquals("-fx-stroke: -gp-ring;", hidden.getCards().get(0).getRingStyle());
        assertEquals(net.gazeplay.components.GameStyle.CARD_BACK_STYLE, hidden.getCards().get(0).getBackStyle());
        assertEquals(-1, hidden.getCards().get(0).getRingScaleX(), "mirrored, to go clockwise");
        WaitForAsyncUtils.asyncFx(hidden::dispose).get();

        Memory visible = launchedGame("MemoryContentNumbers", MemoryGameVariantGenerator.VISIBLE, "2x2");
        WaitForAsyncUtils.asyncFx(() -> javafx.event.Event.fireEvent(visible.getCards().get(0),
            new net.gazeplay.commons.gaze.devicemanager.GazeEvent(
                net.gazeplay.commons.gaze.devicemanager.GazeEvent.GAZE_ENTERED, 1, 0, 0))).get();
        assertEquals("-fx-stroke: -gp-ring;", visible.getCards().get(0).getRingStyle());
    }

    /**
     * Menu Esc open (D8, maintainer's decision of 3/12/2026): it counts as the gaze leaving the card, which is not turned
     * over when the menu closes without being looked at again.
     */
    @Test
    void shouldLeaveTheCardWhenTheMenuOpens() throws Exception {
        Memory memory = launchedGame("MemoryContentNumbers", MemoryGameVariantGenerator.HIDDEN, "2x2");
        WaitForAsyncUtils.asyncFx(() -> {
            javafx.event.Event.fireEvent(memory.getCards().get(0),
                new net.gazeplay.commons.gaze.devicemanager.GazeEvent(
                    net.gazeplay.commons.gaze.devicemanager.GazeEvent.GAZE_ENTERED, 1, 0, 0));
            pause.setPaused(true);
            pause.setPaused(false);
        }).get();
        WaitForAsyncUtils.sleep(300, java.util.concurrent.TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.waitForFxEvents();
        assertFalse(memory.getCards().get(0).isSelected(), "not chosen without being looked at again");
    }

    /**
     * Two cards of a pair: framed in green, counted, then removed; no card can be chosen meanwhile.
     */
    @Test
    void shouldRemoveAPairFound() throws Exception {
        Memory memory = launchedGame("MemoryContentImages", MemoryGameVariantGenerator.HIDDEN, "2x2");
        List<MemoryCard> pair = memory.getCards().stream().filter(card -> card.getPairId() == 0).toList();
        MemoryCard other = memory.getCards().stream().filter(card -> card.getPairId() == 1).findFirst().orElseThrow();

        WaitForAsyncUtils.asyncFx(() -> {
            memory.cardFixated(pair.get(0));
            memory.cardFixated(pair.get(1));
        }).get();
        assertTrue(memory.isComparing());
        assertFalse(memory.canChoose(other));
        assertEquals(1, memory.getPairsFound());
        verify(stats).incrementNumberOfGoalsReached();

        WaitForAsyncUtils.sleep((long) Memory.RIGHT_PAIR_SHOWN.toMillis() + 300, java.util.concurrent.TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.waitForFxEvents();
        assertTrue(pair.get(0).isFound() && pair.get(1).isFound());
        assertTrue(memory.canChoose(other));
    }

    /**
     * Two cards of different pairs: shown 1.5 s (maintainer's choice), then turned back; nothing counted.
     */
    @Test
    void shouldTurnBackAWrongPair() throws Exception {
        Memory memory = launchedGame("MemoryContentImages", MemoryGameVariantGenerator.HIDDEN, "2x2");
        MemoryCard first = memory.getCards().stream().filter(card -> card.getPairId() == 0).findFirst().orElseThrow();
        MemoryCard second = memory.getCards().stream().filter(card -> card.getPairId() == 1).findFirst().orElseThrow();

        WaitForAsyncUtils.asyncFx(() -> {
            clearInvocations(gameContext);
            memory.cardFixated(first);
            memory.cardFixated(second);
        }).get();
        assertTrue(first.isSelected() && second.isSelected());

        WaitForAsyncUtils.sleep((long) Memory.WRONG_PAIR_SHOWN.toMillis() - 500, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertTrue(memory.isComparing(), "still shown");
        verify(gameContext, never()).onGameStarted();
        WaitForAsyncUtils.sleep(900, java.util.concurrent.TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.waitForFxEvents();
        assertFalse(first.isSelected() || second.isSelected());
        assertFalse(memory.isComparing());
        assertEquals(0, memory.getPairsFound());
        verify(stats, never()).incrementNumberOfGoalsReached();
        // Point 22 (23/11/2026): the cards turned back, maybe under the pointer, wait for the delay of the settings
        verify(gameContext).onGameStarted();
    }

    /**
     * After the last grid of the variant (3/12/2026): "Bravo", then the statistics, in place of a new grid. A variant of
     * the dynamic difficulty of before (removed on 3/12/2026) plays the smallest grid.
     */
    @Test
    void shouldEndWithBravoAfterTheLastGrid() throws Exception {
        final Memory memory = new Memory(gameContext, stats, new GroupedGameVariant("MemoryContentImages",
            MemoryGameVariantGenerator.HIDDEN, "2x2", null, MemoryEnd.GRIDS_3.getKey()), 1);
        WaitForAsyncUtils.asyncFx(memory::launch).get();
        @SuppressWarnings("unchecked") final ArgumentCaptor<EventHandler<ActionEvent>> bravo =
            ArgumentCaptor.forClass(EventHandler.class);
        for (int grid = 1; grid <= 3; grid++) {
            WaitForAsyncUtils.asyncFx(memory::roundWon).get();
            assertEquals(grid, memory.getGridsDone());
            verify(gameContext, times(grid)).playWinTransition(anyLong(), bravo.capture());
            WaitForAsyncUtils.asyncFx(() -> bravo.getValue().handle(null)).get();
            if (grid < 3) {
                verify(gameContext, never()).showRoundStats(any(), any());
            }
        }
        verify(gameContext).showRoundStats(stats, memory);
        WaitForAsyncUtils.asyncFx(memory::dispose).get();

        final Memory former = new Memory(gameContext, stats, new GroupedGameVariant("MemoryContentImages",
            MemoryGameVariantGenerator.HIDDEN, "Dynamic", null), 1);
        assertEquals(2, former.getNbLines());
        assertEquals(2, former.getNbColumns());
    }

    /**
     * "My pictures" without pictures (the menu asks for them first): a message instead of the cards.
     */
    @Test
    void shouldSayWhenThereIsNoPictureOfTheUser() throws Exception {
        File folder = UserImagesVariant.directory(MemoryContent.USER_IMAGES_FOLDER);
        File[] files = folder.listFiles();
        assumeEmpty(files);

        Memory memory = launchedGame("MemoryContentUserImages", MemoryGameVariantGenerator.HIDDEN, "2x2");

        assertTrue(memory.getCards().isEmpty());
        assertTrue(texts().anyMatch(text -> text.equals("NoUserImages")));
    }

    private static void assumeEmpty(File[] files) {
        org.junit.jupiter.api.Assumptions.assumeTrue(files == null || files.length == 0,
            "the hermetic test folder has no picture of the user for Memory");
    }

    private java.util.stream.Stream<String> texts() {
        return gameArea.getChildren().stream().filter(Group.class::isInstance)
            .flatMap(layer -> ((Group) layer).getChildren().stream()).filter(Group.class::isInstance)
            .flatMap(group -> ((Group) group).getChildren().stream()).filter(Text.class::isInstance)
            .map(node -> ((Text) node).getText());
    }
}
