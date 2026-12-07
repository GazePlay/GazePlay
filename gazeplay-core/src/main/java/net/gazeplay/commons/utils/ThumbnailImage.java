package net.gazeplay.commons.utils;

import java.util.AbstractMap;
import java.util.Map;

/**
 * Resource paths of the thumbnails of the games, by short name.
 */
public class ThumbnailImage {

    Map<String, String> thumbnailsPath = Map.ofEntries(
        new AbstractMap.SimpleEntry<>("biboulejump", "data/common/Thumbnails/biboulejump.png"),
        new AbstractMap.SimpleEntry<>("block", "data/common/Thumbnails/block.png"),
        new AbstractMap.SimpleEntry<>("bottle", "data/common/Thumbnails/bottle.jpg"),
        new AbstractMap.SimpleEntry<>("bubblecolor", "data/common/Thumbnails/bubblecolor.png"),
        new AbstractMap.SimpleEntry<>("cakes", "data/common/Thumbnails/cakes.png"),
        new AbstractMap.SimpleEntry<>("cassebrique", "data/common/Thumbnails/cassebrique.png"),
        new AbstractMap.SimpleEntry<>("colors", "data/common/Thumbnails/colors.png"),
        new AbstractMap.SimpleEntry<>("connect4", "data/common/Thumbnails/connect4.png"),
        new AbstractMap.SimpleEntry<>("creamPie", "data/common/Thumbnails/creamPie.png"),
        new AbstractMap.SimpleEntry<>("passpass", "data/common/Thumbnails/passpass.png"),
        new AbstractMap.SimpleEntry<>("dice", "data/common/Thumbnails/dice.png"),
        new AbstractMap.SimpleEntry<>("divisor", "data/common/Thumbnails/divisor.png"),
        new AbstractMap.SimpleEntry<>("dottodot", "data/common/Thumbnails/dottodot.png"),
        new AbstractMap.SimpleEntry<>("gribouille", "data/common/Thumbnails/gribouille.png"),
        new AbstractMap.SimpleEntry<>("egg", "data/common/Thumbnails/egg.png"),
        new AbstractMap.SimpleEntry<>("flowerOfNumbers", "data/common/Thumbnails/flowerOfNumbers.png"),
        new AbstractMap.SimpleEntry<>("follow", "data/common/Thumbnails/follow.png"),
        // GazePlayEmmanuel, "Suivre le chemin 2" (2/12/2026), made by outils/ressources/make_follow_thumbnail.py
        new AbstractMap.SimpleEntry<>("follow2", "data/common/Thumbnails/follow2.png"),
        new AbstractMap.SimpleEntry<>("gazeRace", "data/common/Thumbnails/gazeRace.png"),
        // GazePlayEmmanuel, "Trouvez l'intrus" (7/12/2026), made by outils/ressources/make_oddoneout_images.py
        new AbstractMap.SimpleEntry<>("oddoneout", "data/common/Thumbnails/oddoneout.png"),
        // GazePlayEmmanuel, "Chercher le drapeau" (7/12/2026), made by outils/ressources/make_searchflag_images.py
        new AbstractMap.SimpleEntry<>("searchflag", "data/common/Thumbnails/searchflag.png"),
        new AbstractMap.SimpleEntry<>("goosegame", "data/common/Thumbnails/goosegame.png"),
        new AbstractMap.SimpleEntry<>("horses", "data/common/Thumbnails/horses.png"),
        new AbstractMap.SimpleEntry<>("labyrinth", "data/common/Thumbnails/labyrinth.png"),
        new AbstractMap.SimpleEntry<>("ladder", "data/common/Thumbnails/ladder.png"),
        new AbstractMap.SimpleEntry<>("letters", "data/common/Thumbnails/letters.png"),
        new AbstractMap.SimpleEntry<>("magicCard", "data/common/Thumbnails/magicCard.png"),
        new AbstractMap.SimpleEntry<>("potions", "data/common/Thumbnails/potions.jpg"),
        new AbstractMap.SimpleEntry<>("math101", "data/common/Thumbnails/math101.png"),
        new AbstractMap.SimpleEntry<>("memory", "data/common/Thumbnails/memory.png"),
        new AbstractMap.SimpleEntry<>("mole", "data/common/Thumbnails/mole.png"),
        new AbstractMap.SimpleEntry<>("ninja", "data/common/Thumbnails/ninja.png"),
        new AbstractMap.SimpleEntry<>("opinions", "data/common/Thumbnails/opinions.jpg"),
        new AbstractMap.SimpleEntry<>("ordre", "data/common/Thumbnails/ordre.png"),
        new AbstractMap.SimpleEntry<>("pet", "data/common/Thumbnails/pet.png"),
        new AbstractMap.SimpleEntry<>("pianosight", "data/common/Thumbnails/pianosight.png"),
        new AbstractMap.SimpleEntry<>("frogsrace", "data/common/Thumbnails/frogsrace.png"),
        new AbstractMap.SimpleEntry<>("rockPaperScissors", "data/common/Thumbnails/rockPaperScissors.png"),
        new AbstractMap.SimpleEntry<>("home", "data/common/Thumbnails/home.png"),
        new AbstractMap.SimpleEntry<>("rushHour", "data/common/Thumbnails/rushHour.png"),
        new AbstractMap.SimpleEntry<>("scratchcard", "data/common/Thumbnails/scratchcard.png"),
        new AbstractMap.SimpleEntry<>("shootTheBiboules", "data/common/Thumbnails/shootTheBiboules.png"),
        new AbstractMap.SimpleEntry<>("simon", "data/common/Thumbnails/simon.png"),
        new AbstractMap.SimpleEntry<>("slidingpuzzle", "data/common/Thumbnails/slidingpuzzle.png"),
        new AbstractMap.SimpleEntry<>("soundsOfLife", "data/common/Thumbnails/soundsOfLife.png"),
        new AbstractMap.SimpleEntry<>("space", "data/common/Thumbnails/space.png"),
        new AbstractMap.SimpleEntry<>("spotthedifference", "data/common/Thumbnails/spotthedifference.png"),
        new AbstractMap.SimpleEntry<>("SprintToTheFinish", "data/common/Thumbnails/sprintToTheFinish.png"),
        new AbstractMap.SimpleEntry<>("surviveAgainstRobots", "data/common/Thumbnails/surviveAgainstRobots.png"),
        new AbstractMap.SimpleEntry<>("ticTacToe", "data/common/Thumbnails/ticTacToe.png"),
        new AbstractMap.SimpleEntry<>("towerDefense", "data/common/Thumbnails/TowerDefense.png"),
        // GazePlayEmmanuel (1/12/2026), made by outils/ressources/make_training_thumbnail.py
        new AbstractMap.SimpleEntry<>("training", "data/common/Thumbnails/training.png"),
        new AbstractMap.SimpleEntry<>("trainSwitches", "data/common/Thumbnails/trainSwitches.png"),
        new AbstractMap.SimpleEntry<>("findTheOddOneOut", "data/common/Thumbnails/findTheOddOneOut.jpg"),
        new AbstractMap.SimpleEntry<>("whereIsIt", "data/common/Thumbnails/whereIsIt.png"),
        new AbstractMap.SimpleEntry<>("whereIsTheAnimal", "data/common/Thumbnails/whereIsTheAnimal.png"),
        new AbstractMap.SimpleEntry<>("whereIsTheColor", "data/common/Thumbnails/whereIsTheColor.png"),
        new AbstractMap.SimpleEntry<>("whereIsTheFlag", "data/common/Thumbnails/whereIsTheFlag.png"),
        new AbstractMap.SimpleEntry<>("whereIsTheLetter", "data/common/Thumbnails/whereIsTheLetter.png"),
        new AbstractMap.SimpleEntry<>("whereIsTheNumber", "data/common/Thumbnails/whereIsTheNumber.png"),
        new AbstractMap.SimpleEntry<>("whereIsTheShape", "data/common/Thumbnails/whereIsTheShape.png"),
        new AbstractMap.SimpleEntry<>("whereIsTheSound", "data/common/Thumbnails/whereIsTheSound.png"),
        new AbstractMap.SimpleEntry<>("colorblend","data/common/Thumbnails/colorblend.png")
    );

    /**
     * Creates the provider of the thumbnails of the games.
     */
    public ThumbnailImage(){
    }

    /**
     * @return the resource path of a thumbnail, null for an unknown name
     */
    public String getPathThumbnailImg(String nameImg){
        return this.thumbnailsPath.get(nameImg);
    }
}
