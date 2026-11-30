package net.gazeplay.commons.ui;

import lombok.extern.slf4j.Slf4j;
import net.gazeplay.commons.configuration.ActiveConfigurationContext;
import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.utils.multilinguism.Multilinguism;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Translator reading the language of a configuration and the translations of a {@link Multilinguism}.
 */
@Slf4j
public class DefaultTranslator implements Translator {

    private final Multilinguism multilinguism;

    private Configuration config;

    private final List<LanguageChangeListener> languageChangeListeners = new CopyOnWriteArrayList<>();

    /**
     * @param config the settings giving the language, {@code multilinguism} the translations
     */
    public DefaultTranslator(final Configuration config, final Multilinguism multilinguism) {
        this.config = config;
        this.multilinguism = multilinguism;
    }

    /**
     * Whether the texts shared by the two modes are given in their formal version, when they have one.
     */
    private volatile boolean formalAddress;

    @Override
    public String translate(final String key) {
        if (formalAddress) {
            final String formal = multilinguism.getTranslationIfPresent(key + FORMAL_SUFFIX, config.getLanguage());
            if (formal != null) {
                return formal;
            }
        }
        return multilinguism.getTranslation(key, config.getLanguage());
    }

    @Override
    public void setFormalAddress(final boolean formal) {
        this.formalAddress = formal;
    }

    @Override
    public String translate(final String... keys) {
        final StringBuilder textBuilder = new StringBuilder();
        for (final String key : keys) {
            textBuilder.append(translate(key));
        }
        return textBuilder.toString();
    }

    @Override
    public void registerLanguageChangeListener(final LanguageChangeListener listener) {
        languageChangeListeners.add(listener);
    }

    @Override
    public void notifyLanguageChanged() {
        config = ActiveConfigurationContext.getInstance();
        this.notifyAllListeners();
    }

    @Override
    public Locale currentLocale() {
        return Locale.of(config.getLanguage(), config.getCountry());
    }

    private void notifyAllListeners() {
        for (final LanguageChangeListener l : languageChangeListeners) {
            l.languageChanged();
        }
    }

}
