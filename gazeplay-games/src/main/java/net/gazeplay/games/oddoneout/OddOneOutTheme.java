package net.gazeplay.games.oddoneout;

import lombok.Getter;

import java.util.List;

/**
 * The themes of the images of "Trouvez l'intrus" (decision of the maintainer of 7/12/2026): fruits, tools, clothes,
 * objects of the house, flowers and farm animals. A series shows images of one theme, and one image of another, the odd
 * one out. Nothing that could belong to two themes (no broom, bucket or scissors).
 * <p>
 * The images are emojis of OpenMoji (CC BY-SA 4.0), made by outils/ressources/make_oddoneout_images.py in
 * data/oddoneout/images/&lt;folder&gt;/&lt;name&gt;.png; the names are written in the results, as they are.
 */
@Getter
public enum OddOneOutTheme {
    FRUITS("fruits", "fruits", List.of("pomme", "poire", "banane", "cerises", "citron", "raisin", "fraise", "orange",
        "peche", "ananas", "kiwi", "pasteque")),
    TOOLS("outils", "outils", List.of("marteau", "tournevis", "cle-plate", "scie", "boite-a-outils", "hache", "pioche",
        "boulon", "echelle", "pinceau")),
    CLOTHES("vetements", "vêtements", List.of("tee-shirt", "jean", "robe", "manteau", "echarpe", "gants",
        "chaussettes", "haut-de-forme", "casquette", "chaussure", "chemise", "chapeau")),
    HOUSE("maison", "objets de la maison", List.of("chaise", "lit", "canape", "porte", "fenetre", "toilettes",
        "baignoire", "miroir", "theiere", "pendule", "reveil", "televiseur")),
    FLOWERS("fleurs", "fleurs", List.of("rose", "tulipe", "tournesol", "hibiscus", "fleur-de-cerisier", "marguerite",
        "jacinthe", "lotus", "bouquet")),
    FARM("ferme", "animaux de la ferme", List.of("vache", "cochon", "mouton", "chevre", "cheval", "coq", "canard",
        "lapin", "ane", "dindon", "boeuf"));

    /**
     * The folder of its images, in data/oddoneout/images.
     */
    private final String folder;
    /**
     * Its name in the results.
     */
    private final String resultsName;
    /**
     * The names of its images (their files without ".png"), at least 8: level 4 shows 8 images of the theme.
     */
    private final List<String> pictures;

    OddOneOutTheme(final String folder, final String resultsName, final List<String> pictures) {
        this.folder = folder;
        this.resultsName = resultsName;
        this.pictures = pictures;
    }

    /**
     * @return the resource path of one of its images
     */
    public String path(final String picture) {
        return "data/oddoneout/images/" + folder + "/" + picture + ".png";
    }
}
