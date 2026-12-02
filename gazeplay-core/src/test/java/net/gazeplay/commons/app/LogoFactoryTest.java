package net.gazeplay.commons.app;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The title of the menu (2/12/2026): "GazePlay Emmanuel" written, no image.
 */
@ExtendWith(ApplicationExtension.class)
class LogoFactoryTest {

    @Test
    void shouldWriteTheNameOfTheApplication() {
        final HBox logo = LogoFactory.getInstance().createLogoStatic(64);
        assertEquals(2, logo.getChildren().size());
        assertEquals("GazePlay", ((Label) logo.getChildren().get(0)).getText());
        assertEquals("Emmanuel", ((Label) logo.getChildren().get(1)).getText());
        assertTrue(((Label) logo.getChildren().get(1)).getStyle().contains("35px"));
    }
}
