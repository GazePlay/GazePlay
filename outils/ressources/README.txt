Default images of the games (gazeplay-core: data/common/default/images).

bear.jpg, dog.jpg, elephant.jpg, elephant2.jpg (a mammoth), fox.jpg, giraffe.jpg, hippo.jpg, lion.jpg, snake.jpg,
turtle.jpg, and since 30/10/2026 (review of Memory) chouette.png (owl), crabe.png, ecureuil.png (chipmunk),
herisson.png (hedgehog), lapin.png (rabbit), meduse.png (jellyfish), poulpe.png (octopus), penguin.png and frog.png
(they replace 9 drawings of unknown source; renard.png and tortue.png, a second fox and a second turtle, are
removed), the same animals without background in gazeplay-games (data/common/default/images/noBackGround) and the
explosion of Magic Potions (data/common/images/explosion.gif):
All emojis designed by OpenMoji (https://openmoji.org/) - the open-source emoji and icon project.
License: CC BY-SA 4.0 (https://creativecommons.org/licenses/by-sa/4.0/).
Changes: resized, put on a white background (JPEG images), and the explosion made into an animation of 8 frames.
Made in October 2026 by make_default_images.py (this folder), from the 618x618 PNG files of OpenMoji
(https://github.com/hfg-gmuend/openmoji, color/618x618). They replace images of Freepik, which were not free.
These images, and any change to them, stay under CC BY-SA 4.0 (compatible with the GPL version 3 of GazePlay Learning).

Images of "Recettes magiques", Magic Potions until 24/11/2026 (gazeplay-games: data/potions/images):
potionRed.png, potionYellow.png, potionBlue.png,
mixingPot.png, background-potions.jpg and the speech bubble of Biboule-Client.png are drawn by make_potions_images.py
(this folder), under the license of GazePlay Learning (GPL-3.0-or-later); Biboule is the one of Biboule Jump. They
replace images of Freepik (October 2026). The script keeps the sizes and the transparent areas the game expects; since
24/11/2026 the bubble is empty (no more flask): the game shows the ingredients of the recipe in it. The 12 ingredients
(images/ingredients) are emojis of OpenMoji (https://openmoji.org/), CC BY-SA 4.0, cropped and resized by
make_magicrecipes_images.py (this folder).

Images of the songs of the Piano (gazeplay-games: data/piano/images, 27/11/2026, tester's feedback points 39 and 41):
moon.png, star.png, sun.png and cake.png, on the cards of the choice of the song and swinging while the song is played
again, are emojis of OpenMoji (https://openmoji.org/), CC BY-SA 4.0, cropped and resized by make_piano_images.py (this
folder). The die of "Au hasard" and the keyboard are drawn by the game.

Images of Frogs Race (gazeplay-games: data/race/images): the racing frogs (frog-<color>.png, frog-<color>-jump.png),
the frog catching the bugs (frog-catcher.png) and the pond (background.png) are drawn by make_race_images.py (this
folder), under the license of GazePlay Learning (GPL-3.0-or-later). They replace (October 2026) a frog animation and a
landscape of unknown source; Racer.png (a clipart of a commercial site, not free) was not read by the game and is
removed. The flying Biboules (Blue.png ... Red.png, Flash.png) are drawings of the project, kept.

Images of Horses and Horses Simplified (gazeplay-games: data/horses): the boards (horsiesboard.png,
horsiesBoardSimplified.png, drawn from positions.json and positionsSimplified.json, so that the squares are where the
game puts the pawns) and the buttons of the die (rollImages/roll<TEAM>.png) are drawn by make_horses_images.py (this
folder), under the license of GazePlay Learning (GPL-3.0-or-later). They replace (October 2026) images of unknown
source; selector.png is removed (the game draws a ring). The pawns (biboules/*.png) are drawings of the project, kept.

Images and sounds of Sounds Of Life (gazeplay-games: data/soundsoflife): the 4 backgrounds are drawn by
make_soundsoflife_images.py (this folder), under the license of GazePlay Learning (GPL-3.0-or-later); the animals are
OpenMoji (CC BY-SA 4.0), resized; 15 sounds come from Wikimedia Commons (CC0, public domain, CC BY or CC BY-SA 4.0)
and 6 from Where Is The Sound. The author, licence and page of each file are in data/soundsoflife/CREDITS.txt,
shipped with the game. They replace (October 2026) images and sounds of unknown source (some from picture banks).
The thumbnail (gazeplay-core: data/common/Thumbnails/soundsOfLife.png) is a capture of the farm, 960 x 540.
The Biboule of the "Bravo" screen (gazeplay-core: data/common/images/bravo-1.png and bravo-2.png, 1782 x 1254, a wink
with the mouth open, then both eyes open, shown in turn): drawn by make_bravo_images.py (this folder) on 27/11/2026
(maintainer's request, point 88), under the license of GazePlay Learning (GPL-3.0-or-later), on the outlines of
bravo.gif (a GIF of 891 x 627, jagged edges and grainy shades), kept in biboule-originale/autres.

Since 27/11/2026 (tester's feedback, point 81; the game is named "Les cris des animaux"): the sea has its surface (the
sky, a seagull drawn by make_soundsoflife_images.py, a sailing boat of OpenMoji without its water), the savanna the
hippopotamus and the elephant instead of the giraffe and the crocodile; new sounds from Wikimedia Commons (lion,
chimpanzee, dolphin, hippopotamus, seagull: CC BY 4.0 or CC0, see the CREDITS.txt of the game), and the bell of the
boat made by make_soundsoflife_sounds.py (this folder), under the license of GazePlay Learning.

Images and sound of Spot The Differences (gazeplay-games: data/spotthedifferences): the 8 scenes (<scene>.png and,
for each level, <scene>-<level>.png) are drawn by make_spotdifferences_images.py (this folder), which also makes the
differences and writes instances.json: backgrounds under the license of GazePlay Learning (GPL-3.0-or-later), objects
of OpenMoji (CC BY-SA 4.0). The sound of a difference found (ding.wav) is made by make_spotdifferences_sound.py, under
the license of GazePlay Learning. They replace (October 2026) scenes, an arrow and a sound of unknown source. The
thumbnail (gazeplay-core: data/common/Thumbnails/spotthedifference.png) is a capture of the oasis, 960 x 540.

Images of Pet (gazeplay-games: data/pet/images): the 4 rooms (room.png, kitchen.png, bathroom.png, garden.png),
the food of bowl.png and spoon-full.png and the sad mouth of the Biboule (sad.png) are drawn by make_pet_images.py
(this folder), under the license of GazePlay Learning (GPL-3.0-or-later); the hand, the spoon, the bowl, the shower
and the ball are OpenMoji (CC BY-SA 4.0). They replace (October 2026) photos and pictures of unknown source (some
with brands). The Biboule (body.png, eye.png, eyeclosed.png, mouth.png, smile.png, wing.png) is a drawing of the
project, kept. The thumbnail (gazeplay-core: data/common/Thumbnails/pet.png) is a capture of the bathroom, 960 x 540.
Since 27/11/2026 (tester's feedback, point 80): the dishes apple.png, banana.png and cake.png are OpenMoji (CC BY-SA
4.0), the toys juggling.png and hoop.png are drawn for the project (GPL-3.0-or-later), all by
make_pet_choices_images.py; the sounds (data/pet/sounds: stroke, munch, splash, boing, gain) are made by
make_pet_sounds.py (this folder), under the license of GazePlay Learning.

Images and sounds of Flower Of Numbers (gazeplay-games: data/flowerOfNumbers): the hands (images/fingers), the dice
(images/dice) and the coins and notes (images/money) are drawn by make_flowerofnumbers_images.py (this folder), the
sounds (sounds/put.wav, sounds/petal.wav) made by make_flowerofnumbers_sounds.py, under the license of GazePlay
Learning (GPL-3.0-or-later). The coins and notes are generic drawings (their value and the euro sign only). They
replace (November 2026) pictures of unknown source and reproductions of the euro coins and notes; the flower and its
auras are now drawn by the game. The thumbnail (gazeplay-core: data/common/Thumbnails/flowerOfNumbers.png) is a
capture of the game, 960 x 540.

Images and sounds of Sprint Finish (gazeplay-games: data/sprintFinish): the cat, the dog (recolored in brown) and the
fish of the bowl are OpenMoji (CC BY-SA 4.0); the meadow and the bowl are drawn by make_sprintfinish_images.py (this
folder) and the sounds (sounds/tick.wav, door.wav, caught.wav, dish.wav) made by make_sprintfinish_sounds.py, under
the license of GazePlay Learning (GPL-3.0-or-later). They replace (November 2026) pictures of unknown source; the
hedges, fences, buttons and logs are drawn by the game. The thumbnail (gazeplay-core:
data/common/Thumbnails/sprintToTheFinish.png) is a capture of the game, 960 x 540.

Images and sounds of Bubbles (gazeplay-games: data/bubble): the three underwater scenes hidden under the bubbles
(images/reef.png, wreck.png, kelp.png) are drawn by make_bubbles_images.py (this folder) and the sounds (sounds/pop1.wav,
pop2.wav, pop3.wav, picture.wav) made by make_bubbles_sounds.py, under the license of GazePlay Learning
(GPL-3.0-or-later); the sea animals of the bubbles (images/animals) are OpenMoji (CC BY-SA 4.0). They replace
(November 2026) three pictures of unknown source and two sounds of SoundBible whose license was not known. The
bubbles and the panes are drawn by the game. The thumbnail (gazeplay-core: data/common/Thumbnails/bubblecolor.png) is
a capture of the game, 960 x 540.

Images and sounds of Egg Game (gazeplay-games: data/egg): the meadow and its nest (images/meadow.png,
nest-front.png) are drawn by make_egg_images.py (this folder) and the sounds (sounds/crack.wav, hatch.wav) made by
make_egg_sounds.py, under the license of GazePlay Learning (GPL-3.0-or-later); the animals coming out of the eggs
(images/animals) are OpenMoji (CC BY-SA 4.0). They replace (November 2026) three photos and two sounds of unknown
license; the egg and its cracks are drawn by the game. The thumbnail (gazeplay-core: data/common/Thumbnails/egg.png)
is a capture of the game, 960 x 540.

Images and sounds of the shooting game (gazeplay-games: data/shooter): the classroom and the street
(biboule/images/Background.png, robot/images/Background.png) are drawn by make_shooter_images.py (this folder) and
the sounds (biboule/sounds/shot1-3.wav, robot/sounds/shot1-3.wav) made by make_shooter_sounds.py, under the license
of GazePlay Learning (GPL-3.0-or-later). They replace (November 2026) two backgrounds and six sounds of unknown
source; the robots, the cage, the flying saucer, the flashes, the wand and the gun are drawn by the same script
(they replace drawings of 2018 whose author was not known for sure). The Biboules (biboule/images/Blue.png to
Red.png), mascot of the laboratory, are drawn by the same script since 3/11/2026: a modernized version (soft shading,
thin outline, rosy cheeks) keeping the mouth and the wings of the original drawing, kept in biboule-originale/. The music "Talking Cute (Chiptune)" is by Pro Sensory (Alex McCulloch), OpenGameArt, CC0. The
thumbnail (gazeplay-core: data/common/Thumbnails/shootTheBiboules.png) is a capture of the game, 960 x 540.

Images of Survive Against Robots (gazeplay-games: data/surviveAgainstRobots/images): the three scenes (sky.png,
garden.png, schoolyard.png, one drawn at random for each game) and the four bonuses (fire.png, shield.png, slow.png,
heart.png) are drawn by make_survive_images.py (this folder), under the license of GazePlay Learning
(GPL-3.0-or-later). They replace (3/11/2026) twelve drawings of unknown source; the Biboule and the robots of the game
are those of the shooting game (data/shooter). The thumbnail (gazeplay-core:
data/common/Thumbnails/surviveAgainstRobots.png, 960 x 540) is made of these pictures by the same script.

Images and sounds of Biboule Jump (gazeplay-games: data/biboulejump): the sky, the clouds and the springboard (sky.png,
clouds/cloud1-3.png, bouncepad.png) are drawn by make_biboulejump_images.py and the sounds (sounds/bounce.wav, boing.wav)
made by make_biboulejump_sounds.py (this folder), under the license of GazePlay Learning (GPL-3.0-or-later). They replace
(4/11/2026) pictures and sounds of unknown source; the Biboules of the game are those of the shooting game (data/shooter).
The thumbnail (gazeplay-core: data/common/Thumbnails/biboulejump.png, 960 x 540) is a capture of the game.

Images of the Labyrinth (gazeplay-games: data/labyrinth/images): the mouse, the cheese and the house (mouse.png,
cheese.png, house.png) are drawn by make_labyrinth_images.py (this folder), under the license of GazePlay Learning
(GPL-3.0-or-later); the hedges and the paths are drawn by the game. They replace (9/11/2026) 19 pictures of unknown
source, the house looking like a picture of an image bank. The animals without background of the game
(gazeplay-games: data/common/default/images/noBackGround: chouette, crabe, ecureuil, herisson, lapin, meduse, poulpe,
penguin, frog) are OpenMoji (https://openmoji.org/, color/618x618), CC BY-SA 4.0, made by the same script; they replace
pictures of unknown source (renard.png and tortue.png, a second fox and a second turtle, are removed). The thumbnail
(gazeplay-core: data/common/Thumbnails/labyrinth.png, 960 x 540) is made of these pictures by the same script.

Images of GazeRace (gazeplay-games: data/gazeRace): the car of the player, the five other cars, the barrier of works and
the crash (car-player.png, car-1.png to car-5.png, barrier.png, crash.png) are drawn by make_gazerace_images.py (this
folder), under the license of GazePlay Learning (GPL-3.0-or-later); the road is drawn by the game. They replace
(9/11/2026) four pictures of unknown source. The thumbnail (gazeplay-core: data/common/Thumbnails/gazeRace.png,
960 x 540) is made of these pictures by the same script.

Images of the sliding puzzle "Jeu de taquin" (gazeplay-games: data/sliding-puzzle): the sea, the hot-air balloons and
the meadow of the Biboules (sea.png, balloons.png, biboules.png) are drawn by make_puzzle_images.py (this folder), under
the license of GazePlay Learning (GPL-3.0-or-later), the Biboules being those of the shooting game; the numbers are
drawn by the game. joconde.jpg is the top of the Mona Lisa of Leonardo da Vinci, public domain, from Wikimedia Commons
(https://commons.wikimedia.org/wiki/File:Mona_Lisa,_by_Leonardo_da_Vinci,_from_C2RMF_retouched.jpg, "Public domain"),
cropped by the same script. They replace (9/11/2026) 36 pictures of unknown source, cut beforehand into 9 pieces. The
thumbnail (gazeplay-core: data/common/Thumbnails/slidingpuzzle.png, 960 x 540) is made of these pictures by the same
script.

Images and parkings of "Embouteillage" (Traffic Jam, name code RushHour; gazeplay-games: data/rushHour): the trucks
and the bus (truck-1.png, truck-2.png, bus.png) are drawn by make_trafficjam_images.py (this folder), under the license
of GazePlay Learning (GPL-3.0-or-later); the cars are those of "Course du regard" and the parking is drawn by the game.
They replace (9/11/2026) four pictures of unknown source. The parkings (levels.txt) are made by
make_trafficjam_levels.py, which computes the fewest moves of each, in place of 33 parkings of unknown source. The
thumbnail (gazeplay-core: data/common/Thumbnails/rushHour.png, 960 x 540) is made of these pictures by
make_trafficjam_images.py.

Circuits and sounds of "Aiguillages" (Train Switches, name code TrainSwitches; gazeplay-games: data/trainSwitches): the
trains, the stations, the rails, the switches and the tunnel are drawn by the game; the 9 circuits (circuits.txt) were
drawn by hand for the project, and the sounds (sounds/whistle.wav, click.wav, correct.wav, wrong.wav) are made by
make_trainswitches_sounds.py (this folder), all under the license of GazePlay Learning (GPL-3.0-or-later). They replace
(10/11/2026) 43 pictures and 5 sounds of unknown source. The thumbnail (gazeplay-core:
data/common/Thumbnails/trainSwitches.png, 960 x 540) is a capture of the game, reduced by half.

Sounds of "Quatre en ligne" (Four in a Row, name code Connect4; gazeplay-games: data/connect4): the grid and the tokens
are drawn by the game; the sounds (sounds/drop.wav, win.wav, lose.wav) are made by make_connect4_sounds.py (this
folder), under the license of GazePlay Learning (GPL-3.0-or-later). They replace (10/11/2026) one sound of unknown
source. The thumbnail (gazeplay-core: data/common/Thumbnails/connect4.png, 960 x 540) is a capture of the game, reduced
by half.

Sounds of the Morpion (Tic-tac-toe, name code TicTacToe; gazeplay-games: data/noughtsandcrosses): the grid, the crosses
and the noughts are drawn by the game, in place of 3 pictures of unknown source (10/11/2026); the sounds
(sounds/place.wav, win.wav, lose.wav) are made by make_tictactoe_sounds.py (this folder), under the license of
GazePlay Learning (GPL-3.0-or-later). The thumbnail (gazeplay-core: data/common/Thumbnails/ticTacToe.png, 960 x 540)
is a capture of the game, reduced by half.

Sounds of "Répète après moi" (Repeat After Me, name code Simon; gazeplay-games: data/simonGame): the device is drawn by
the game, in place of 2 pictures of unknown source (10/11/2026); the notes and sounds (sounds/note0.wav to note3.wav,
mistake.wav, success.wav) are made by make_simon_sounds.py (this folder), in place of 7 notes of unknown source, under
the license of GazePlay Learning (GPL-3.0-or-later). The thumbnail (gazeplay-core: data/common/Thumbnails/simon.png,
960 x 540) is a capture of the game, reduced by half.

Sounds of "Ordre" (Order; gazeplay-games: data/order): the targets are drawn by the game, in place of 3 pictures of
unknown source (10/11/2026); the sounds (sounds/appear.wav, right.wav, wrong.wav) are made by make_order_sounds.py
(this folder), under the license of GazePlay Learning (GPL-3.0-or-later). The thumbnail (gazeplay-core:
data/common/Thumbnails/ordre.png, 960 x 540) is a capture of the game, reduced by half.

Images and sounds of "Pierre papier ciseaux" (Rock Paper Scissors; gazeplay-games: data/rockPaperScissors): the hands
(rock.png, paper.png, scissors.png) are the emoji of OpenMoji (CC BY-SA 4.0), cropped by
make_rockpaperscissors_images.py, in place of 7 pictures of unknown source (10/11/2026); the sounds (sounds/tick.wav,
win.wav, lose.wav, draw.wav) are made by make_rockpaperscissors_sounds.py (this folder), under the license of GazePlay
Learning (GPL-3.0-or-later). The thumbnail (gazeplay-core: data/common/Thumbnails/rockPaperScissors.png, 960 x 540)
is a capture of the game, reduced by half.

Sounds of "Gobelets Pass Pass" (Cups and Balls, name code CupsBalls; gazeplay-games: data/cups): the cups, the ball and
the table are drawn by the game, in place of a picture of unknown source (10/11/2026); the sounds (sounds/slide.wav,
found.wav, missed.wav) are made by make_cups_sounds.py (this folder), under the license of GazePlay Learning
(GPL-3.0-or-later). The thumbnail (gazeplay-core: data/common/Thumbnails/passpass.png, 960 x 540) is a capture of the
game, reduced by half.

Sounds of "Recettes magiques" (Magic Potions until 24/11/2026; name code Potions; gazeplay-games: data/potions):
the sounds (sounds/pour.wav, served.wav,
boom.wav) are made by make_potions_sounds.py (this folder), under the license of GazePlay Learning (GPL-3.0-or-later),
10/11/2026. The thumbnail (gazeplay-core: data/common/Thumbnails/potions.jpg, 960 x 540) is a capture of the game,
reduced by half (made again on 25/11/2026).

Image and sounds of "Apprends les Maths" (name code Math101; gazeplay-games: data/math101): the blackboard and the
cards are drawn by the game, in place of 6 pictures (5 of unknown source, 10/11/2026); images/biboule.png is the
yellow Biboule of the shooting game, cut by make_math101_images.py, and the sounds (sounds/right.wav, wrong.wav) are
made by make_math101_sounds.py (this folder), under the license of GazePlay Learning (GPL-3.0-or-later). The
thumbnail (gazeplay-core: data/common/Thumbnails/math101.png, 960 x 540) is a capture of the game, reduced by half.

Image and sounds of the die (gazeplay-core: data/common/images/dice.png, data/common/sounds/diceRollSound.wav), shared
by "Dés" (Dice), the horses and the goose game: the texture of the six faces is drawn by make_dice_images.py and the
sound of the roll made by make_dice_sounds.py (this folder), under the license of GazePlay Learning
(GPL-3.0-or-later). They replace (12/11/2026) a texture and a sound of unknown source. The sounds of "Dés"
(gazeplay-games: data/dice/sounds/right.wav, wrong.wav) are made by the same script; the button picture roll.png
(unknown source) is removed, the buttons of "Dés" and of the goose game being drawn by the games. The thumbnail (gazeplay-core:
data/common/Thumbnails/dice.png, 960 x 540) is made of the faces by make_dice_images.py: the 3D die of the game is
not drawn by the captures without window.

Board and sounds of the goose game "Jeu de l'oie" (name code GooseGame; gazeplay-games: data/goosegame): the board
(gooseboard.png, same size as before, on the centers of the squares of positions.json) is drawn by make_goose_images.py
and the sounds (sounds/mvmt0-5.wav, goose.wav, trap.wav, win.wav) made by make_goose_sounds.py (this folder), under the
license of GazePlay Learning (GPL-3.0-or-later). They replace (12/11/2026) a board and six sounds of unknown source. The
pawns are the Biboules of the shooting game (data/shooter); the former Biboules (data/biboulejump/biboules) are kept for
the bottles game. The thumbnail (gazeplay-core: data/common/Thumbnails/goosegame.png, 960 x 540) is a capture of the
game, reduced by half. Since 27/11/2026 (tester's feedback, points 64 and 65), the board has no more arrow back to the
start (58), and gooseboard-simple.png, drawn by the same script, is the board of the simple rules (only the geese, the
start and the end).

Figures of "Point par point" (name code DotToDot; gazeplay-games: data/dottodot/figures.json): 24 named figures (8 for
each level) made by make_dottodot_figures.py (this folder), under the license of GazePlay Learning (GPL-3.0-or-later);
the dots, the lines and the fill are drawn by the game. They replace (12/11/2026) 40 figures without names; the white
background.png (unknown source, read by no code) is removed. The sounds are those of Bubbles (pops), of "Dés" (a wrong
dot) and of the goose game (the drawing finished). The thumbnail (gazeplay-core: data/common/Thumbnails/dottodot.png,
960 x 540) is a capture of the game, reduced by half.

"Gribouille" (name code Scribble; gazeplay-games: games/draw) has no image of its own: the sheet, the buttons, the
eraser and the lines are drawn by the game, the icons of the buttons are the Material Symbols of the menus
(Apache-2.0), the sound of a drawing kept is that of the goose game. The thumbnail (gazeplay-core:
data/common/Thumbnails/gribouille.png, 960 x 540, 12/11/2026) is a capture of the game, reduced by half; it replaces
a thumbnail of unknown source.

Sounds of "Cartes à gratter" (name code ScratchCard; gazeplay-games: data/scratchcard/sounds): made by
make_scratchcard_sounds.py (this folder), under the license of GazePlay Learning (GPL-3.0-or-later). The coin, the silver
coating, its stars and question marks are drawn by the game; the pictures are the default images (OpenMoji) or those
of the user. The thumbnail (gazeplay-core: data/common/Thumbnails/scratchcard.png, 960 x 540, 12/11/2026) is a
capture of the game, reduced by half; it replaces a thumbnail of unknown source.

"Cartes magiques" (name code MagicCards; gazeplay-games: data/magiccards): the cards (back, face, cross) are drawn
by the game since 12/11/2026; the card back red-card-game.png and blue-card-game.png (read by no code), of unknown
source, and the cross data/common/images/error.png (Flaticon, CC BY 3.0, read only by this game) are removed. The
sound of a card turned over (data/magiccards/sounds/flip.wav) is made by make_magiccards_sounds.py (this folder),
under the license of GazePlay Learning (GPL-3.0-or-later); the other sounds are those of the cups, of "Dés" and of
the goose game. The thumbnail (gazeplay-core: data/common/Thumbnails/magicCard.png, 960 x 540) is a capture of the
game, reduced by half; it replaces a thumbnail of unknown source.

Pictures and sounds of "Tartes à la crème" (name code Creampie; gazeplay-games: data/creampie): the pie and the
hand (images/pie.png, images/hand.png) and the two sounds (sounds/throw.wav, sounds/splat.wav) are made by
make_creampie_images.py (this folder), under the license of GazePlay Learning (GPL-3.0-or-later); the cream on the
picture is drawn by the game. They replace (12/11/2026) a hand, a pie (gateau.png) and a sound (missile.mp3) of
unknown source. The thumbnail (gazeplay-core: data/common/Thumbnails/creamPie.png, 960 x 540) is a capture of the
game, reduced by half; it replaces a thumbnail of unknown source.

"La Fabrique à gâteaux" (name code Cakes; gazeplay-games: data/cake): the cakes (layers, creams, sweets, umbrellas
and winged Biboules), the plate and the table are drawn by the game since 12/11/2026; the 24 pictures of
data/cake/images (made in Photoshop in 2018, author not proven) are removed. The sounds (data/cake/sounds: plop.wav,
cream.wav) are made by make_cakes_sounds.py (this folder), under the license of GazePlay Learning
(GPL-3.0-or-later); they replace three sounds of unknown source. A wrong choice and a cake finished take the sounds
of "Dés" and of the goose game. The thumbnail (gazeplay-core: data/common/Thumbnails/cakes.png, 960 x 540) is a
capture of the game, reduced by half; it replaces a thumbnail of unknown source.

"Mélanger les couleurs" (name code colorblend; gazeplay-games: data/colorblend): the big pot, the pots of paint, the
splash of the color to make and the table are drawn by the game since 13/11/2026; the park (park.png, the former
background of "Pierre papier ciseaux") and the glass (glass.png), of unknown source, are removed. The sound of a drop
(data/colorblend/sounds/drop.wav) is the "plop" of "La Fabrique à gâteaux", made by make_cakes_sounds.py (this
folder), under the license of GazePlay Learning (GPL-3.0-or-later). A wrong mix and a right one take the sounds of
"Dés" and of the goose game. The paints are mixed by the RYB interpolation of Gossett and Chen (2004), written for the
game. The thumbnail (gazeplay-core: data/common/Thumbnails/colorblend.png, 960 x 540) is a capture of the game,
reduced; it replaces a thumbnail of unknown source.

The Piano (name code Piano; gazeplay-games: package pianosight): the keyboard, the case and the flying notes are drawn
by the game since 13/11/2026, and the notes are played by the MIDI synthesizer of Java (no sound file). Removed: the 5
pictures of notes and the galaxy (data/pianosight/images, unknown source, the galaxy read by no code), and the 3 MIDI
files (data/pianosight/songs): RIVER.mid, very likely "River Flows in You" (Yiruma, 2001), Pirates.mid ("Yo Ho", very
likely from "Pirates of the Caribbean", 2003), both protected by copyright, and auclair_pno.mid (unknown source). The
four songs are written note by note in the code (Song.java): tunes of the public domain (Au clair de la lune, Ah ! vous
dirai-je maman, the first two phrases of the Ode to Joy by Beethoven, Happy Birthday, whose tune is in the public
domain in Europe since 2017). A song finished takes the sound of the goose game. The thumbnail (gazeplay-core:
data/common/Thumbnails/pianosight.png, 960 x 540) is a capture of the game, reduced; it replaces a thumbnail of unknown
source.

"Bouteille" (name code Bottle; gazeplay-games: data/bottle): the stall of the fair (awning, wall, shelves, counter),
the bottles with the symbols of their labels, the ball and the pieces of glass are drawn by the game since 13/11/2026;
the 5 pictures of data/bottle (supermarket.jpg, etagere.png, bottle.png, broken.png, ball.png, made in 2020, author
not proven) and the sound verre.wav (unknown source) are removed. The sounds (data/bottle/sounds: glass.wav,
throw.wav) are made by make_bottle_sounds.py (this folder), under the license of GazePlay Learning
(GPL-3.0-or-later). A wrong bottle and a series finished take the sounds of "Dés" and of the goose game. The thumbnail
(gazeplay-core: data/common/Thumbnails/bottle.jpg, 960 x 540) is a capture of the game, reduced; it replaces a
thumbnail of unknown source.

"La pièce" (name code Room; gazeplay-games: data/room): the walls, floors, shelves, tables, counters and arrows are
drawn by the game since 13/11/2026; the 32 objects (data/room/objects) are OpenMoji pictures (CC BY-SA 4.0,
https://openmoji.org), cropped and reduced by make_room_images.py (this folder). Removed: the walls and arrows of the
former room in 3D (data/room, 9 pictures of unknown source, 2018) and stars.jpg (ESA/Hubble, CC BY 4.0, read by no
code). The thumbnail (gazeplay-core: data/common/Thumbnails/home.png, 960 x 540) is a capture of the game, reduced; it
replaces a thumbnail of unknown source (a magnifying glass and a compass).

"Blocs" (name code Blocks; gazeplay-games: data/blocs): the blocks are drawn by the game since 13/11/2026, over the
default images (OpenMoji, CC BY-SA 4.0) or the images of the user. The sound of a block that vanishes
(data/blocs/sounds/pop.wav) is made by make_blocs_sounds.py (this folder), under the license of GazePlay Learning
(GPL-3.0-or-later); a picture uncovered takes the sound of the goose game. The thumbnail (gazeplay-core:
data/common/Thumbnails/block.png, 960 x 540) is a capture of the game, reduced; it replaces a thumbnail of unknown
source.

"Échelle" (name code Ladder; gazeplay-games: package ladder): the ropes, rungs and starts are drawn by the game since
13/11/2026; the pawn is the modernised Biboule of the shooting game (data/shooter/biboule/images/Blue.png, drawing of
the project), the pictures at the bottom the default images (OpenMoji, CC BY-SA 4.0) or the images of the user. Its
former copy of the Biboule (data/ladder/Biboule.png) is removed. A game won and a wrong start take the sounds of the
goose game and of "Dés". The thumbnail (gazeplay-core: data/common/Thumbnails/ladder.png, 960 x 540) is a capture of
the game, reduced; it replaces a thumbnail of unknown source.

"Suivre le chemin" (name code Follow; gazeplay-games: package follow): the map, the hedges, the coins, the keys, the
doors and the treasure chest are drawn by the game since 13/11/2026; the character is the modernised Biboule of the
shooting game (data/shooter/biboule/images/Blue.png, drawing of the project). The 13 former pictures of data/follow
(unknown source) are removed. The sounds (data/follow/sounds: coin.wav, key.wav, door.wav) are made by
make_follow_sounds.py (this folder), under the license of GazePlay Learning (GPL-3.0-or-later); a map finished takes the
sound of the goose game. The thumbnail (gazeplay-core: data/common/Thumbnails/follow.png, 960 x 540) is a capture of the
game; it replaces a thumbnail of unknown source.

"Trouvez l'intrus" of GazePlayEmmanuel (name code OddOneOut; gazeplay-games: package oddoneout, 7/12/2026): the 66
images of the 6 themes (data/oddoneout/images/<theme>/<name>.png, 400 x 400, transparent) are emojis of OpenMoji
(https://openmoji.org/, release 17.0.0), CC BY-SA 4.0, resized by make_oddoneout_images.py (this folder), which also
draws the thumbnail (gazeplay-core: data/common/Thumbnails/oddoneout.png, 960 x 540) from them: four cards, the ring of
the fixation on the odd one out. The cards, the crosses and the checks are drawn by the game.

"Chercher le drapeau" of GazePlayEmmanuel (name code SearchFlag; gazeplay-games: package searchflag, 7/12/2026): the 39
flags (data/searchflag/flags/<code>.png, 480 pixels wide) are emojis of OpenMoji (https://openmoji.org/, release
17.0.0), CC BY-SA 4.0, cropped to the flag and resized by make_searchflag_images.py (this folder), which also draws the
thumbnail (gazeplay-core: data/common/Thumbnails/searchflag.png, 960 x 540): four flags, the name "France" (Andika
Bold) and the ring of the fixation. The cards, the crosses and the checks are drawn by the game.

Images and voices of "Identifier les lettres" (name code Letters; gazeplay-games: data/literacy): the cards and the
letters are drawn by the game (12/11/2026), the hidden pictures are the default images (OpenMoji) or those of the user;
the 26 pictures of letters of data/common/letters (unknown source, read by no code) are removed. The 208 voices
(data/literacy/sounds: French and English, a woman's and a man's voice, the letter and the question), of unknown
source until then, are made again on 20/11/2026 by make_voices.py (Piper, free voices, with all the voices of the
games "Where is...?" and "Find the odd one out"; credits in gazeplay-games: data/CREDITS-VOICES.txt, issue #1741). The
thumbnail (gazeplay-core: data/common/Thumbnails/letters.png, 960 x 540) is a capture of the game, reduced by half.

Images of "Diviseur" (name code Divisor; gazeplay-games: data/divisor): the 7 rabbits (rabbit/images/1.png to 7.png)
and the meadow (images/Background.png) are drawings of the project, kept (12/11/2026): drawn in Photoshop from a new
document from January to April 2018, the other documents put in them all being Photoshop documents created from
27/1 to 24/3/2018 (their metadata), and committed by a contributor of GazePlay (kuhlkrein), as the Biboules. coeur.png and explosion.png, read by no code, are removed. The sounds are the
pops of Bubbles (data/bubble/sounds/pop1-3.wav). The thumbnail (gazeplay-core: data/common/Thumbnails/divisor.png,
960 x 540) is a capture of the game, the rabbits placed by hand, reduced by half; the thumbnail of the former game
"Rabbits" is removed with it (one game since 12/11/2026).

Images and sounds of the moles game (gazeplay-games: data/whackmole): the meadow, the hole and the mole
(images/field.png, hole.png, mole.png) are drawn by make_moles_images.py and the sounds (sounds/hit1.wav, hit2.wav) made
by make_moles_sounds.py (this folder), under the license of GazePlay Learning (GPL-3.0-or-later). They replace (4/11/2026)
three pictures and two sounds of unknown source; the Biboules are those of the shooting game (data/shooter). The thumbnail
(gazeplay-core: data/common/Thumbnails/mole.png, 960 x 540) is a capture of the game.

Images and sounds of Ninja (gazeplay-games: data/ninja): the orchard and the eight fruits (images/orchard.png,
apple.png, pear.png, orange.png, lemon.png, strawberry.png, peach.png, plum.png, kiwi.png) are drawn by
make_ninja_images.py and the sounds (sounds/slice1-3.wav) made by make_ninja_sounds.py (this folder), under the license
of GazePlay Learning (GPL-3.0-or-later). They replace (4/11/2026) a sound of unknown source and the default images. The
thumbnail (gazeplay-core: data/common/Thumbnails/ninja.png, 960 x 540) is a capture of the game.

Images of Space Game (gazeplay-games: data/space/images): the night (night.png), the rocket (ship.png), the aliens in
their saucers (Blue.png to Red.png) and the boss (boss.png) are drawn by make_space_images.py (this folder), under the
license of GazePlay Learning (GPL-3.0-or-later). They replace (3/11/2026) twelve pictures of unknown source (two
ships, the boss, five aliens, the background, two lasers, a button); the lasers and the balls are drawn by the game.
The thumbnail (gazeplay-core: data/common/Thumbnails/space.png, 960 x 540) is made of these pictures by the same script.

Photos of Where Is The Animal and Where Is The Sound (gazeplay-games: data/whereIsTheAnimal/images,
data/whereIsTheSound/images) and 11 sounds of Where Is The Sound: Wikimedia Commons, under CC0, public domain, CC BY
or CC BY-SA 4.0 (October 2026, see docs/suivi/REVUE_DES_JEUX.md). The author, licence and page of each file are in the
CREDITS.txt file of each game (data/whereIsTheAnimal/CREDITS.txt, data/whereIsTheSound/CREDITS.txt), shipped with
the game. The photos were resized to 1280 pixels at most; the sounds shortened to 8 seconds, normalized and made mono.
The triangle of Where Is The Sound (data/whereIsTheSound/images/triangle/triangle_1.jpg) is drawn by
make_triangle_image.py (this folder), under the license of GazePlay Learning (GPL-3.0-or-later).
The rhombus of Where Is The Shape (data/whereIsTheShape/images/rhombus/rhombus.jpg) is drawn by make_rhombus_image.py
(this folder), under the same license; the former one was a square on its corner (25/11/2026).

Thumbnails of the menu of the Where Is It family and of Coloring (gazeplay-core: data/common/Thumbnails: colors.png,
findTheOddOneOut.jpg,
whereIsIt.png, whereIsTheAnimal.png, whereIsTheColor.png, whereIsTheFlag.png, whereIsTheLetter.png,
whereIsTheNumber.png, whereIsTheShape.png, whereIsTheSound.png): captures of the games (October 2026), configuration
button hidden, 960 x 540. The photos they show are those of the games, credited in data/whereIsTheAnimal/CREDITS.txt
(whereIsIt.png shows 4 of them) and data/whereIsTheSound/CREDITS.txt; under their licences (CC BY-SA 4.0 for some).
colors.png shows a coloring page of OpenMoji (CC BY-SA 4.0).

Coloring pages of the game Coloring (gazeplay-games: data/colors/images/<level>/draw-*.png, 8 per level): the black outlines of OpenMoji
(https://openmoji.org/, black/618x618), CC BY-SA 4.0, put on a white background, enlarged and with thicker lines by
make_coloring_images.py (this folder); only emojis whose zones are closed are kept, put in a level folder (easy,
normal, hard) by their number of closed zones (October 2026). They replace 16
drawings of unknown source and a Hello Kitty drawing (not free). The former arrows, palette and buttons of the game
(next.png, prev.png, palette.png, error.png, add-button-inside-black-circle.png) were removed: the game uses the icons
of data/icons (Material Symbols, Apache License 2.0).

Images of Tower Defense (gazeplay-games: data/towerDefense/images): the tiles (grass, road, tower places, castle, the
arrows of the start), the towers, the enemies, the missile, its explosion and the icons are drawn by
make_towerdefense_images.py (this folder), under the license of GazePlay Learning (GPL-3.0-or-later). They replace
(3/11/2026) 23 pictures of unknown source; the snow of the blizzard (an animated picture before) is drawn by the game.
The thumbnail (gazeplay-core: data/common/Thumbnails/TowerDefense.png, 960 x 540) is made of these pictures by the
same script. The sounds (data/towerDefense/sounds: build.wav, builddouble.wav, shot.wav, canon.wav) are made by
make_towerdefense_sounds.py (this folder), under the same license; they replace (3/11/2026) three sounds of unknown
source.

Thumbnails of "Où est le son ?" and "Où est-ce ?" (gazeplay-core: data/common/Thumbnails/whereIsTheSound.png and
whereIsIt.png, 960 x 540): made on 20/11/2026 by make_whereisit_thumbnails.py (this folder), in the look of the
captures of the other games of the family (tester's feedback: both showed animals, as "Où est l'animal ?"). "Où est le
son ?": four photos of instruments of the game (piano, drum, trumpet, harp; see data/whereIsTheSound/CREDITS.txt).
"Où est-ce ?": four objects of "La pièce" (OpenMoji, CC BY-SA 4.0). The button of the sound is cut from the thumbnail of
"Où est l'animal ?".

Loudness of the sounds (20/11/2026, tester's feedback: the voice of "Où est..." much softer than the reward). Measured
with the filter ebur128 of FFmpeg: the voices went from -28 to -10 LUFS, the recordings from -27.8 to -12.9 LUFS,
several over 0 dBFS. make_voices.py now brings each voice to the same level (a gain, then a limiter: about -18 LUFS,
peaks under 0 dBFS); normalize_sounds.py (this folder) brings the recordings of "Quel est ce son ?", of "Les sons de la
vie", the frog of the race and the applause of "Bravo" to -17 LUFS (run it again on a sound replaced or added); the
honk of the goose game (make_goose_sounds.py) is softer and the boom of Magic Potions (make_potions_sounds.py) louder.
The sounds made by the other scripts were already between -15 and -22 LUFS. The music is not changed (its own volume).
