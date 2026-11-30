package net.gazeplay.commons.ui;

import java.util.Locale;

/**
 * Translates the texts of the interface into the language of the settings. The translations are the lines of the
 * multilinguism CSV files, the keys being their first column.
 */
public interface Translator {

    /**
     * A component that changes its text when the language changes.
     */
    interface LanguageChangeListener {

        void languageChanged();

    }

    /**
     * @return the translation of a key in the current language, else in English, else "[untranslated!] " and the key
     */
    String translate(String key);

    /**
     * @return the translations of the keys, put end to end
     */
    String translate(String... keys);

    /**
     * Registers a component to tell when the language changes.
     */
    void registerLanguageChangeListener(LanguageChangeListener listener);

    /**
     * Reads the language of the active configuration again and tells it to the registered components.
     */
    void notifyLanguageChanged();

    /**
     * @return the language and country of the settings
     */
    Locale currentLocale();

    /**
     * Suffix of the key of the formal version ("vous" in French) of a text shared by the two modes, e.g.
     * "ProfileChoose@vous" next to "ProfileChoose" (maintainer's decision of 30/11/2026: the part GazePlay Games says
     * "tu", the part GazePlay Eval says "vous"; the texts of one mode only are written directly in its form).
     */
    String FORMAL_SUFFIX = "@vous";

    /**
     * Chooses the form of address of the texts shared by the two modes: formal (the choice of the mode, the evaluations)
     * or familiar (the games, by default). A translator without formal versions ignores it.
     */
    default void setFormalAddress(boolean formal) {
    }

}
