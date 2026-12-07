package net.gazeplay.games.searchflag;

import lombok.Getter;
import net.gazeplay.commons.gamevariants.LabelledEnum;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * The three levels of "Chercher le drapeau" (decision of the maintainer of 7/12/2026): level 1, 2 × 2 flags of Europe;
 * level 2, 3 lines of 2 flags of Europe and America; level 3, 3 × 3 flags of all the continents. The menu shows "Niveau
 * 1" to "Niveau 3" only.
 */
@Getter
public enum SearchFlagLevel implements LabelledEnum {
    LEVEL_1(1, 2, 2, List.of(EnumSet.of(SearchFlagContinent.EUROPE))),
    LEVEL_2(2, 3, 2, List.of(EnumSet.of(SearchFlagContinent.EUROPE), EnumSet.of(SearchFlagContinent.AMERICA))),
    LEVEL_3(3, 3, 3, List.of(EnumSet.of(SearchFlagContinent.EUROPE), EnumSet.of(SearchFlagContinent.AMERICA),
        EnumSet.of(SearchFlagContinent.ASIA, SearchFlagContinent.AFRICA, SearchFlagContinent.OCEANIA)));

    private final int number;
    private final int lines;
    private final int columns;
    /**
     * The groups of continents of the level: every series shows at least one flag of each group (level 2: Europe and
     * America mixed; level 3: Europe, America and the other continents).
     */
    private final List<Set<SearchFlagContinent>> groups;

    SearchFlagLevel(final int number, final int lines, final int columns,
                    final List<Set<SearchFlagContinent>> groups) {
        this.number = number;
        this.lines = lines;
        this.columns = columns;
        this.groups = groups;
    }

    /**
     * @return how many flags a series of this level shows
     */
    public int getFlags() {
        return lines * columns;
    }

    /**
     * @return whether a country belongs to the continents of the level
     */
    public boolean contains(final SearchFlagCountry country) {
        return groups.stream().anyMatch(group -> group.contains(country.getContinent()));
    }

    @Override
    public String getLabelCode() {
        return "SearchFlagLevel" + number;
    }

    /**
     * @return the level after this one, null after the last one
     */
    public SearchFlagLevel next() {
        final SearchFlagLevel[] levels = values();
        return ordinal() + 1 < levels.length ? levels[ordinal() + 1] : null;
    }

    /**
     * @return the level of a label code ("SearchFlagLevel2"), the first one when unknown
     */
    public static SearchFlagLevel ofLabelCode(final String code) {
        for (final SearchFlagLevel level : values()) {
            if (level.getLabelCode().equals(code)) {
                return level;
            }
        }
        return LEVEL_1;
    }
}
