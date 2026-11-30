package net.gazeplay.commons.ui;

import javafx.scene.control.TitledPane;

/**
 * Titled pane whose title is the translation of keys, updated when the language changes.
 */
public class I18NTitledPane extends TitledPane implements Translator.LanguageChangeListener {

    private final String[] textKeys;

    private final Translator translator;

    /**
     * Creates a titled pane whose title is the translation of the keys, put end to end, updated when the language
     * changes.
     */
    public I18NTitledPane(Translator translator, String... textKeys) {
        super();
        this.textKeys = textKeys;
        this.translator = translator;
        setText(translator.translate(textKeys));
        translator.registerLanguageChangeListener(this);
    }

    @Override
    public void languageChanged() {
        setText(translator.translate(textKeys));
    }

}
