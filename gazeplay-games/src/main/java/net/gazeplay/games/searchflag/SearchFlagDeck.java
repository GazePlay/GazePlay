package net.gazeplay.games.searchflag;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Draws the series of a game of "Chercher le drapeau": the country asked, never twice in a level (every country of the
 * level once before one comes again), then the other flags of the level at random, with at least one flag of each group
 * of continents of the level, all at places at random. The same seed gives the same series (replay).
 */
public final class SearchFlagDeck {

    /**
     * A series: the flags in the order of the grid (line by line), and the place of the flag asked among them.
     */
    public record Series(SearchFlagCountry asked, List<SearchFlagCountry> flags, int place) {
    }

    private final Random random;
    private SearchFlagLevel level;
    private final List<SearchFlagCountry> bag = new ArrayList<>();

    public SearchFlagDeck(final long seed) {
        this.random = new Random(seed);
    }

    /**
     * @return the next series of a level
     */
    public Series next(final SearchFlagLevel of) {
        if (of != level) {
            level = of;
            bag.clear();
        }
        final List<SearchFlagCountry> pool = Arrays.stream(SearchFlagCountry.values()).filter(level::contains).toList();
        if (bag.isEmpty()) {
            bag.addAll(pool);
            Collections.shuffle(bag, random);
        }
        final SearchFlagCountry asked = bag.removeFirst();
        final List<SearchFlagCountry> shown = new ArrayList<>(List.of(asked));
        // One flag of each group of continents the flag asked does not stand for
        for (final var group : level.getGroups()) {
            if (shown.stream().noneMatch(country -> group.contains(country.getContinent()))) {
                final List<SearchFlagCountry> ofGroup = pool.stream()
                    .filter(country -> group.contains(country.getContinent()) && !shown.contains(country)).toList();
                shown.add(ofGroup.get(random.nextInt(ofGroup.size())));
            }
        }
        final List<SearchFlagCountry> others = new ArrayList<>(pool);
        others.removeAll(shown);
        Collections.shuffle(others, random);
        shown.addAll(others.subList(0, level.getFlags() - shown.size()));
        Collections.shuffle(shown, random);
        return new Series(asked, List.copyOf(shown), shown.indexOf(asked));
    }
}
