package net.gazeplay.commons.ui;

import lombok.extern.slf4j.Slf4j;
import net.gazeplay.commons.configuration.ActiveConfigurationContext;
import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.utils.multilinguism.Multilinguism;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Translator reading the language of a configuration and the translations of a {@link Multilinguism}.
 */
@Slf4j
public class DefaultTranslator implements Translator {

    private final Multilinguism multilinguism;

    private Configuration config;

    /**
     * The components to tell when the language changes, held weakly: each text of a page registers itself, and a page
     * built again (the menu and the settings after each game) must let the former texts go with it. Held strongly, they
     * kept every former page in memory, until the menu ran out of memory (maintainer's report of 2/12/2026).
     */
    private final Set<LanguageChangeListener> languageChangeListeners =
        Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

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
        final List<LanguageChangeListener> listeners;
        synchronized (languageChangeListeners) {
            listeners = List.copyOf(languageChangeListeners);
        }
        for (final LanguageChangeListener l : listeners) {
            l.languageChanged();
        }
    }

}
