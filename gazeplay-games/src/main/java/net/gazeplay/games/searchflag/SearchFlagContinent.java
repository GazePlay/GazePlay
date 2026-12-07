package net.gazeplay.games.searchflag;

import lombok.Getter;

/**
 * The continents of the countries of "Chercher le drapeau", with their names in the results.
 */
@Getter
public enum SearchFlagContinent {
    EUROPE("Europe"),
    AMERICA("Amérique"),
    ASIA("Asie"),
    AFRICA("Afrique"),
    OCEANIA("Océanie");

    private final String resultsName;

    SearchFlagContinent(final String resultsName) {
        this.resultsName = resultsName;
    }
}
