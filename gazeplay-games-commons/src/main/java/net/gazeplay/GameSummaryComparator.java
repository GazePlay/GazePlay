package net.gazeplay;

import net.gazeplay.commons.ui.Translator;

import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Order of the games in the menu: the alphabetical order of their names shown in the language chosen (maintainer's
 * request of 20/11/2026, done on 24/11/2026), with the rules of that language (an accent or a ligature does not move a
 * name: « Échelle » with the E, « Œuf » as « Oeuf »; no difference between capitals and small letters). It used to be
 * an absolute priority, then the categories, then a priority, then the name; the categories are filters of the menu,
 * not sections, so they no longer order it.
 * <p>
 * GazePlayEmmanuel (maintainer's request of 7/12/2026): its games first, in the order of {@link #MENU_ORDER}; a game
 * not in that list comes after them, in the alphabetical order.
 */
public class GameSummaryComparator implements Comparator<GameSummary> {

    /**
     * The name codes of the games of GazePlayEmmanuel, in their order in the menu: Entraînement, Suivre le chemin,
     * Suivre le chemin 2, Trouvez l'intrus, Chercher le drapeau.
     */
    public static final List<String> MENU_ORDER = List.of("Training", "Follow", "Follow2", "OddOneOut",
        "SearchFlag");

    private final Translator translator;

    private final Collator collator;

    /**
     * @param translator gives the names of the games, compared in the language of the interface
     */
    public GameSummaryComparator(final Translator translator) {
        this.translator = translator;
        final Locale locale = translator.currentLocale();
        this.collator = Collator.getInstance(locale == null ? Locale.getDefault() : locale);
        // Accents count only between names otherwise equal; capitals never
        this.collator.setStrength(Collator.SECONDARY);
    }

    @Override
    public int compare(final GameSummary o1, final GameSummary o2) {
        final int byOrder = Integer.compare(rank(o1), rank(o2));
        if (byOrder != 0) {
            return byOrder;
        }
        final int byName = collator.compare(name(o1), name(o2));
        // Two equal names (never in the catalog): an order that does not change from one start to another
        return byName != 0 ? byName : String.valueOf(o1.getNameCode()).compareTo(String.valueOf(o2.getNameCode()));
    }

    /**
     * @return the place of a game in {@link #MENU_ORDER}, after all of them when it is not there
     */
    private static int rank(final GameSummary summary) {
        final int index = MENU_ORDER.indexOf(summary.getNameCode());
        return index < 0 ? MENU_ORDER.size() : index;
    }

    /**
     * @return the name of a game in the language of the interface, its name code when it has no translation, empty for
     *   none
     */
    private String name(final GameSummary summary) {
        final String code = summary.getNameCode();
        if (code == null) {
            return "";
        }
        final String translated = translator.translate(code);
        return translated == null ? code : translated;
    }
}
