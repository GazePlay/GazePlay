package net.gazeplay.commons.app;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Dimension2D;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import net.gazeplay.GazePlay;
import net.gazeplay.commons.utils.screen.ScreenDimensionSupplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testfx.framework.junit5.ApplicationExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(ApplicationExtension.class)
class LogoFactoryTest {

    @Mock
    private GazePlay gazePlay;

    @Mock
    private Stage stage;

    @Mock
    private ScreenDimensionSupplier screenDimensionSupplier;

    @BeforeEach
    void setup() {
        MockitoAnnotations.initMocks(this);
        when(gazePlay.getCurrentScreenDimensionSupplier()).thenReturn(screenDimensionSupplier);
        when(screenDimensionSupplier.get()).thenReturn(new Dimension2D(1024, 768));
    }

    @Test
    void shouldCreateStaticLogo() {
        ReadOnlyDoubleProperty mockHeightProperty = new SimpleDoubleProperty(100d);
        ReadOnlyDoubleProperty mockWidthProperty = new SimpleDoubleProperty(100d);

        when(stage.heightProperty()).thenReturn(mockHeightProperty);
        when(stage.widthProperty()).thenReturn(mockWidthProperty);

        LogoFactory logoFactory = LogoFactory.getInstance();
        ImageView result = (ImageView) logoFactory.createLogoStatic(stage);

        assertTrue(result.getImage().getUrl().contains(LogoFactory.staticLogoImagePath));
    }

    /**
     * The logo follows the height and, since 4/12/2026, also the width of the window (it followed the width only when
     * the height changed).
     */
    @Test
    void shouldResizeStaticLogo() {
        DoubleProperty mockHeightProperty = new SimpleDoubleProperty(100d);
        DoubleProperty mockWidthProperty = new SimpleDoubleProperty(100d);

        when(stage.heightProperty()).thenReturn(mockHeightProperty);
        when(stage.widthProperty()).thenReturn(mockWidthProperty);

        LogoFactory logoFactory = LogoFactory.getInstance();
        ImageView result = (ImageView) logoFactory.createLogoStatic(stage);

        assertEquals(10d, result.getFitHeight());
        assertEquals(50d, result.getFitWidth());

        mockHeightProperty.set(50d);

        assertEquals(5d, result.getFitHeight());
        assertEquals(50d, result.getFitWidth());

        mockWidthProperty.set(200d);

        assertEquals(100d, result.getFitWidth());
    }
}
