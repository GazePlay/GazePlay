package net.gazeplay.commons.ui;

import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.utils.multilinguism.Multilinguism;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * "tu" in GazePlay Games, "vous" in GazePlay Eval (maintainer's decision of 30/11/2026): a text shared by the two modes
 * has a formal version, under its key followed by "@vous".
 */
class DefaultTranslatorTest {

    private DefaultTranslator translator;

    @BeforeEach
    void setUp() {
        Configuration config = mock(Configuration.class);
        when(config.getLanguage()).thenReturn("fra");
        Multilinguism multilinguism = mock(Multilinguism.class);
        when(multilinguism.getTranslation("ProfileChoose", "fra")).thenReturn("Choisis ton profil utilisateur");
        when(multilinguism.getTranslationIfPresent("ProfileChoose@vous", "fra"))
            .thenReturn("Choisissez un profil utilisateur");
        when(multilinguism.getTranslation("SelectGame", "fra")).thenReturn("Choisis un jeu");
        translator = new DefaultTranslator(config, multilinguism);
    }

    @Test
    void shouldSayTuByDefault() {
        assertEquals("Choisis ton profil utilisateur", translator.translate("ProfileChoose"));
    }

    @Test
    void shouldSayVousWhenFormal() {
        translator.setFormalAddress(true);

        assertEquals("Choisissez un profil utilisateur", translator.translate("ProfileChoose"));
        assertEquals("Choisis un jeu", translator.translate("SelectGame"), "a text without formal version");

        translator.setFormalAddress(false);
        assertEquals("Choisis ton profil utilisateur", translator.translate("ProfileChoose"));
    }
}
