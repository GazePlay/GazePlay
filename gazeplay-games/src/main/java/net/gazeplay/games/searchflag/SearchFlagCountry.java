package net.gazeplay.games.searchflag;

import lombok.Getter;

/**
 * The countries of "Chercher le drapeau" (list validated by the maintainer on 7/12/2026): known countries whose flags
 * are easy to tell apart (no Ireland, Luxembourg, Tunisia or New Zealand, too close to Italy, the Netherlands, Turkey and
 * Australia). Their flags are emojis of OpenMoji (CC BY-SA 4.0), made by outils/ressources/make_searchflag_images.py in
 * data/searchflag/flags/&lt;code&gt;.png.
 */
@Getter
public enum SearchFlagCountry {
    FRANCE("fr", "France", SearchFlagContinent.EUROPE),
    GERMANY("de", "Allemagne", SearchFlagContinent.EUROPE),
    ITALY("it", "Italie", SearchFlagContinent.EUROPE),
    SPAIN("es", "Espagne", SearchFlagContinent.EUROPE),
    UNITED_KINGDOM("gb", "Royaume-Uni", SearchFlagContinent.EUROPE),
    PORTUGAL("pt", "Portugal", SearchFlagContinent.EUROPE),
    BELGIUM("be", "Belgique", SearchFlagContinent.EUROPE),
    SWITZERLAND("ch", "Suisse", SearchFlagContinent.EUROPE),
    GREECE("gr", "Grèce", SearchFlagContinent.EUROPE),
    SWEDEN("se", "Suède", SearchFlagContinent.EUROPE),
    NORWAY("no", "Norvège", SearchFlagContinent.EUROPE),
    DENMARK("dk", "Danemark", SearchFlagContinent.EUROPE),
    NETHERLANDS("nl", "Pays-Bas", SearchFlagContinent.EUROPE),
    POLAND("pl", "Pologne", SearchFlagContinent.EUROPE),
    AUSTRIA("at", "Autriche", SearchFlagContinent.EUROPE),
    UNITED_STATES("us", "États-Unis", SearchFlagContinent.AMERICA),
    CANADA("ca", "Canada", SearchFlagContinent.AMERICA),
    MEXICO("mx", "Mexique", SearchFlagContinent.AMERICA),
    BRAZIL("br", "Brésil", SearchFlagContinent.AMERICA),
    ARGENTINA("ar", "Argentine", SearchFlagContinent.AMERICA),
    CHILE("cl", "Chili", SearchFlagContinent.AMERICA),
    COLOMBIA("co", "Colombie", SearchFlagContinent.AMERICA),
    PERU("pe", "Pérou", SearchFlagContinent.AMERICA),
    CUBA("cu", "Cuba", SearchFlagContinent.AMERICA),
    JAMAICA("jm", "Jamaïque", SearchFlagContinent.AMERICA),
    CHINA("cn", "Chine", SearchFlagContinent.ASIA),
    JAPAN("jp", "Japon", SearchFlagContinent.ASIA),
    INDIA("in", "Inde", SearchFlagContinent.ASIA),
    SOUTH_KOREA("kr", "Corée du Sud", SearchFlagContinent.ASIA),
    VIETNAM("vn", "Vietnam", SearchFlagContinent.ASIA),
    THAILAND("th", "Thaïlande", SearchFlagContinent.ASIA),
    TURKEY("tr", "Turquie", SearchFlagContinent.ASIA),
    SAUDI_ARABIA("sa", "Arabie saoudite", SearchFlagContinent.ASIA),
    AUSTRALIA("au", "Australie", SearchFlagContinent.OCEANIA),
    MOROCCO("ma", "Maroc", SearchFlagContinent.AFRICA),
    ALGERIA("dz", "Algérie", SearchFlagContinent.AFRICA),
    EGYPT("eg", "Égypte", SearchFlagContinent.AFRICA),
    SENEGAL("sn", "Sénégal", SearchFlagContinent.AFRICA),
    SOUTH_AFRICA("za", "Afrique du Sud", SearchFlagContinent.AFRICA);

    /**
     * Its code (ISO 3166, in lower case): the name of its flag.
     */
    private final String code;
    /**
     * Its name in the results, in French whatever the language.
     */
    private final String resultsName;
    private final SearchFlagContinent continent;

    SearchFlagCountry(final String code, final String resultsName, final SearchFlagContinent continent) {
        this.code = code;
        this.resultsName = resultsName;
        this.continent = continent;
    }

    /**
     * @return the resource path of its flag
     */
    public String flagPath() {
        return "data/searchflag/flags/" + code + ".png";
    }

    /**
     * @return the translation key of its name, shown in the game
     */
    public String getNameKey() {
        return "SearchFlagCountry_" + code;
    }
}
