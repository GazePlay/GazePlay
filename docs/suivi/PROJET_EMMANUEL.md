# Projet Emmanuel (GazePlayEmmanuel)

Suivi du projet annexe GazePlayEmmanuel, sur la branche **`projetEmmanuel`**, créée le 1/12/2026 depuis `addClaudeCode`
(commit `284bd0982`).

## REPRISE DE LA PROCHAINE SÉANCE (fin de la séance du lundi 7/12/2026 au soir)

**Fait le 1/12/2026** (poussé, CI verte, run 46675242586) :
- branche créée depuis `addClaudeCode`, et grand ménage (section 1) ;
- maquette d'Entraînement validée, puis le jeu Entraînement (section 2) ;
- retours du mainteneur traités : plantage en quittant, fixation gardée ou reprise, plus de rappel « Espace » à l'écran
  (revenu le 4/12/2026, voir plus bas) ;
- fichiers de sortie d'Entraînement au format de GazePlay Eval, `formatVersion` 1 (section 3).

**Fait le 2/12/2026**, essayé par le mainteneur, commité en 4 commits et poussé (`3cb4a7e4e` à `caa6fc823`) :
- cartes de chaleur aussi sur fond blanc, pour tous les jeux (section 3, `3cb4a7e4e`) ;
- **Suivre le chemin** d'après sa maquette validée (planche Design `SnngiV8jfakDFCBtfAVQRn`), avec ses fichiers de
  sortie et les retours du mainteneur : trace en pointillés retirée, garçon plus réaliste (version A) et plus petit,
  « Niveau 1/2/3 » sans parenthèses (section 4, `91ae73c8f`) ;
- **Suivre le chemin 2**, le même jeu dans un labyrinthe très ouvert ; le client choisira l'un des deux (section 4 bis,
  `00782bb65`) ;
- **le menu refait** (proposition B de la planche « Menu » `6N4nEQresX5nG8bPqbtAvB`) : titre écrit « GazePlay
  Emmanuel » à la place du logo, une ligne par jeu avec « Jouer » et « Guide », colonne « Les résultats », guides des
  jeux et aide sur les fichiers de résultats ; la Biboule des écrans de chargement est gardée (section 4 ter,
  `caa6fc823`) ;
- installeur Windows construit après la CI verte, envoyé au client par le mainteneur.

**Fait le 4/12/2026**, chaque point vérifié par le mainteneur, commité et poussé (`f185bf48a` à `77a9d95e7`, CI verte,
run 47363759614), installeur Windows construit après la CI :
- **5 reprises de GazePlay Learning** (exception à l'isolation accordée par le mainteneur, section 4 quater) : fuite de
  mémoire du menu, seule la source du mode enregistrée par `Stats`, rapport des licences vidé avant chaque génération,
  boutons − et + sur tous les curseurs, notes de compilation. La **pause commune du menu Échap** (`GamePause`,
  `98d0c5d45` d'`addClaudeCode`) est gardée pour le premier jeu d'Emmanuel qui aura des sons, des voix ou des
  animations (décision du mainteneur).
- **« Appuyez sur [Espace] pour continuer »** (demande du client, `632d0c675`) : en bas à droite de tous les écrans hors
  jeu (consignes, « Bravo », fin de l'entraînement) d'Entraînement et des deux Suivre le chemin, la touche dessinée comme
  une barre d'espace, encre douce du thème (`net.gazeplay.games.session.SpaceHint`). Rien pendant le jeu. Guides mis à
  jour.
- **Les consignes du mainteneur** (`604405645`, `4f804dc77`, `77a9d95e7`) :
  - Entraînement : une consigne par étape ; « toute seule » corrigé ;
  - Suivre le chemin : la même consigne pour les 3 niveaux et les deux versions, en attendant le choix du client
    (« Victor doit récupérer la bonne clé… ») ; « récupérer » corrigé. Les clés restent une par niveau
    (`FollowInstructionTitleN` pour la première phrase, `FollowInstructionTextN` pour la suite), pour pouvoir les
    différencier plus tard ;
  - **tout le texte dans un même style** (demande du mainteneur) : pas de titre, pas de gras, 40 px, encre du thème,
    réduit seulement s'il descendrait sous le rappel « Appuyez sur Espace » (`TrainingInstructionLayoutTest`,
    `FollowInstructionLayoutTest`, avec Andika, en français et en anglais) ; textes traduits en anglais ;
  - dans `multilinguism.csv`, `\n` est un retour à la ligne et `\,` une virgule du texte (lecture de `I18N`, le fichier
    étant coupé aux virgules ; « SorryButReplayInvalid » va désormais à la ligne).
- **Guides** : Entraînement (enchaînement des écrans après l'étape 3) ; Suivre le chemin et Suivre le chemin 2 (Victor,
  la pierre précieuse, enchaînement des écrans, réglage « Si le regard quitte la cible », menu Échap). L'aide des
  fichiers de résultats dit encore « le garçon » : c'est la valeur écrite dans `echantillons.csv`, gardée (format).

**Fait le lundi 7/12/2026**, commité (`1501b1383`), **essayé et validé par le mainteneur** le soir même, puis poussé :
les retours du client, section 4 quinquies : nouvelles consignes d'Entraînement et anneau toujours orange, Suivre le chemin et Suivre le
chemin 2 échangés, plus d'écran des statistiques, variantes « Niveau uniquement » et « Enchaîner les niveaux », boutons
ronds pour une tablette (engrenage, flèche, maison, croix du menu Échap), rappel « Espace » retiré ; résultats de Suivre
le chemin rangés dans un dossier par niveau. Tests ciblés verts.

**Fait le lundi 7/12/2026 après-midi**, essayé et validé par le mainteneur, commité et poussé (section 4 sexies) :
fixation « garde sa progression » par défaut, consigne de Suivre le chemin sans la couleur de la bonne clé, clés
rouge, bleue, verte, noire et jaune, fenêtre des variantes corrigée (« Enchaîner les niveaux »).

**Fait le lundi 7/12/2026 soir**, essayé et validé par le mainteneur, commité et poussé : le jeu **Trouvez
l'intrus** (section 4 septies), avancement de la série en réglage, vignette. La consigne parle d'un « cadre orange » autour de
l'image (demande du mainteneur, à la place du « disque »).

**Fait le lundi 7/12/2026 soir**, essayé et validé par le mainteneur, commité et poussé : le jeu **Chercher le
drapeau** (section 4 octies) et l'ordre du menu.

**Bilan de la journée du lundi 7/12/2026** (tout poussé sur `projetEmmanuel`, CI verte, run 47862362200) :
- `1501b1383`, `df1f78e0f` : retours du client (section 4 quinquies), le client garde les deux Suivre le chemin ;
- `1fa99d231` : retours, suite (section 4 sexies) ;
- `03c832491` : Trouvez l'intrus (section 4 septies) ;
- `4b2ed0b67` : Chercher le drapeau et l'ordre fixe du menu (section 4 octies) ;
- `60fb198de` : la première CI était rouge (job `build`, SpotBugs ICAST : division entière `place / columns` dans un
  calcul à virgule, dans les deux jeux) ; ligne et colonne passées par des `int`, CI verte ensuite. **À retenir** :
  lancer `spotbugsMain` du module en local avant de pousser un nouveau jeu ;
- installeur Windows construit le soir depuis `60fb198de`
  (`build\distributions\gazeplay-emmanuel-windows-x64-1.11.10-installer.exe`, 143 Mo, les deux nouveaux jeux
  vérifiés dans `gazeplay-games-1.11.10.jar`), pas encore installé ni envoyé au client ;
- ce bilan a été commité et poussé le 9/12/2026, sans CI (documentation seule, `[skip ci]`).

**Ordre du jour : en attente du client**
1. **Les colonnes de résultats** que le client veut garder (`resultats`, `evenements`, `echantillons`).
2. ~~Le choix du client entre Suivre le chemin et Suivre le chemin 2~~ : **le client garde les deux** (confirmé par le
   mainteneur le 7/12/2026) ; aucun n'est retiré. Reste : des consignes différentes par niveau si le client le
   souhaite.
3. **Essai avec l'oculomètre**, en particulier la taille des cases du niveau 3 de Suivre le chemin.
4. Relecture par le mainteneur des textes des guides (`data/help/games/`) et de l'aide des fichiers
   (`data/help/results-files-*.txt`).
5. Retours du client sur Trouvez l'intrus et Chercher le drapeau (installeur du 7/12 au soir).
6. Les prochains jeux (à ajouter dans `GameSummaryComparator.MENU_ORDER`, et `spotbugsMain` avant le push) : reprendre alors la pause commune du menu Échap (`GamePause`) s'ils ont des sons ou des
   animations.

**Suivre le chemin : décisions du mainteneur (1/12/2026)**
- **3 variantes**, une par niveau, choisies dans le menu (1 le plus simple, 3 le plus dur). Chaque niveau a sa
  consigne au début et « Bravo, vous avez terminé le niveau x » à la fin. Ensuite, Espace ouvre l'écran des
  statistiques. Espace sert seulement à l'examinateur ; depuis le 4/12/2026 (demande du client), les écrans hors jeu
  le rappellent en bas à droite.
- **Le labyrinthe** : le garçon part du centre ; le rubis est protégé par **une seule porte**. Le labyrinthe est plus
  difficile à chaque niveau.
- **Les clés** : 1 au niveau 1, 3 au niveau 2, 5 au niveau 3. La porte a la couleur de la bonne clé.
- **Tiré au hasard à chaque partie** : le labyrinthe, la place des clés et la **bonne clé**. Le plan joué (graine,
  murs, départ, clés, bonne clé, porte, rubis) est écrit dans `session.json`, pour l'analyse et le rejeu (proposition
  acceptée).
- **Le garçon** : on le sélectionne d'abord par fixation, comme la clé d'Entraînement ; il suit ensuite le regard et les
  murs l'arrêtent. Il faut le **resélectionner après chaque retour au départ**. Il est dessiné simplement, en aplat,
  sans rien d'enfantin.
- **Ramasser une clé** : il suffit de passer dessus. Le garçon ne porte qu'une clé, affichée à côté de lui. S'il passe
  sur une autre clé, il **échange** : l'ancienne retourne à sa place (proposition acceptée).
- **Les erreurs** :
  - ramasser une mauvaise clé compte **1 erreur** ;
  - aller à la porte avec cette clé compte **1 erreur de plus** : un signe visuel bref, puis le garçon **retourne au
    départ** et **cette clé est retirée du jeu**.
- **Ni vie, ni limite de temps, ni voix.**
- **Les couleurs des clés** se distinguent aussi par la clarté (bleu, orange, violet, jaune, noir…), pas seulement rouge
  et vert.
- **Les mesures par niveau**, dans les mêmes fichiers qu'Entraînement :
  - les erreurs ;
  - les clés ramassées et leur ordre ;
  - le temps avant la première clé, jusqu'à la porte et jusqu'au rubis ;
  - les retours au départ ;
  - la distance parcourue et les contacts avec les murs.
- **Maquette validée le 2/12/2026** (planche Design `SnngiV8jfakDFCBtfAVQRn`, « GazePlayEmmanuel — Maquettes Suivre
  le chemin », 10 écrans). Réponses du mainteneur aux questions de la planche :
  - « Niveau x » reste affiché en haut à gauche pendant le jeu ;
  - une clé ramassée ne laisse aucune trace à sa place ;
  - l'erreur à la porte se montre par un rond rouge avec une croix ;
  - la taille des cases du niveau 3 (68 pixels sur l'écran de 1280 × 720) sera jugée à l'essai.
- **Ce que faisait l'ancien jeu** (branche `emmanuel`, `FollowEmmanuel*`) : un départ dans un carré au centre, le rubis
  dans un coin tiré au hasard derrière une porte, et les clés autour du centre.

## Règles du projet (décisions du mainteneur du 1/12/2026)

- **Projet annexe, isolé.** Tout ce qui le concerne reste sur `projetEmmanuel`. Rien n'est reporté sur
  `addClaudeCode`, qui porte la vraie version de GazePlay (GazePlay Learning 2.0) : pas de fusion, pas de
  cherry-pick, dans un sens comme dans l'autre.
- **But.** Refaire le projet de la branche `emmanuel` (15 commits de 2024, voir plus bas) sur la version modernisée de
  GazePlay.
- **Public.** Des personnes âgées : rien d'enfantin (pas de Biboule), et des textes au vouvoiement.
- **Méthode.** Celle de GazePlay Learning :
  - un point à la fois ;
  - le mainteneur vérifie ;
  - commit et push seulement sur sa demande ;
  - en local, seulement les tests ciblés ; le build complet est fait par la CI.

## Ce que faisait la branche `emmanuel` (2024)

- **Une édition `--emmanuel` de GazePlay.** Le script `gazeplay-emmanuel-windows.bat` l'activait, et GazePlay
  l'enregistrait dans `argsGazeplay.txt`. Le catalogue `emmanuel-catalog.txt` était fait à part, et il y avait un
  installeur à part (`setupEmmanuel.iss.skel`).
- **Un module `gazeplay-emmanuel`.** Il contenait des copies modifiées de jeux : Suivre le chemin (`FollowEmmanuel`,
  niveaux 1 à 3), Où est le drapeau ?, Entraînement (`TrainingEmmanuel`), Trouvez l'intrus et Embouteillage (retiré du
  catalogue en juillet 2024).
- **Des règles en image.** Une image PNG plein écran, puis la touche Entrée pour commencer ; le regard n'était pris en
  compte qu'au bout de 3 s.
- **Les résultats.** `SaveData` écrivait un `.xlsx` par partie dans `C:\Users\<nom>\Documents\Gazeplay\Emmanuel\<jeu>\`.
  Il contenait la durée, le nombre de tableaux, les erreurs, et les « mouvements » à la souris et à l'oculomètre. Ces
  mouvements étaient en fait le nombre de points de fixation de `Stats`.
- **Entraînement.**
  - Étape 1 : fixer une clé au centre jusqu'à ce que l'anneau soit plein.
  - Étape 2 : la clé suit le regard dans un couloir droit, jusqu'au rubis.
  - Étape 3 : pareil, avec un détour en U autour d'un mur.

## 1. Le grand ménage (1/12/2026)

**Retiré :**

- **Tous les jeux** de `gazeplay-games`, avec leurs images, leurs sons (les voix Piper comprises), leurs tests et leurs
  aides. Le module reste, vide : les jeux du projet y seront écrits. Ses tests ne doivent pas échouer faute de tests
  (`failOnNoDiscoveredTests = false`, en attendant).
- **GazePlay Eval.** Le lecteur, l'import, les menus des évaluations, les réglages `EVAL_*` et
  `DELAY_BEFORE_SELECTION_TIME` (gardés dans les fichiers, plus lus), le thème et les boutons des évaluations, les aides
  `eval-*`, et JavaCV/FFmpeg (qui ne servaient qu'aux vidéos d'Eval).
- **Ce qui ne servait qu'aux jeux.** « Où est-ce ? » (fenêtres et dossier `ou-est-ce`), les images de l'utilisateur
  (`images`, `coloriages`, `dessins`, `UserImagesVariant`, `UserImagesDialog`), les dés, les portraits, et les réglages
  du Coloriage.
- **L'écran « Jeux / Évaluations »** (`AppMode`, `ModeSelectionContext`) et **la page des profils** (`UserProfileContext`).
  Il n'y a plus que le profil par défaut ; `--user` et `--default-user` sont toujours acceptés et donnent tous les deux
  ce profil. Le bouton « Déconnexion » du menu est retiré.
- **Les distributions Linux x64, ARM, macOS (Intel et Apple Silicon) et sans JRE.** Leurs scripts, le téléchargement de
  leurs runtimes, les binaires FFmpeg de JAVE pour macOS et ARM, et les jobs `package-linux` et `package-macos` de la
  CI.

**Changé :**

- **Le nom visible : GazePlayEmmanuel.** Il apparaît dans le titre de la fenêtre, la version du menu, l'archive
  `gazeplay-emmanuel-windows-x64-*.zip`, le script `gazeplay-emmanuel-windows.bat` et l'installeur.
- **L'installeur a son propre `AppId=GazePlayEmmanuel`** et s'installe dans `Program Files\GazePlayEmmanuel`. Il ne
  propose de désinstaller qu'une ancienne version de GazePlayEmmanuel : GazePlay Learning et l'ancien GazePlay ne sont
  jamais touchés.
- **Le dossier des données : `Documents\GazePlay_Emmanuel`.** Il contient les réglages, les journaux et les statistiques.
  Rien n'y est jamais déplacé : l'ancien `~/GazePlay` reste à GazePlay et à GazePlay Learning, et le déplacement fait
  par GazePlay Learning (`GazePlayFolderMigration`) est retiré.
- **Le démarrage.** Après l'écran de chargement, le menu des jeux s'ouvre directement (`GazePlay.goToMenu`), au
  vouvoiement.
- **Deux modes d'entrée seulement : la souris ou l'oculomètre, jamais les deux.**
  - L'oculomètre est le mode par défaut.
  - L'ancienne valeur `tobii_and_mouse` est lue comme l'oculomètre.
  - Avec l'oculomètre, le pointeur de la souris reste toujours caché sur l'écran de jeu, même quand la souris bouge. Il
    redevient visible dans le menu Échap, l'écran des statistiques et les menus (`GameCursor`).
- **La CI.** La compilation, SpotBugs et les tests restent sous Linux : ils ne dépendent pas du système. La distribution
  Windows est construite et lancée (le menu seulement, tant qu'il n'y a pas de jeu). Le job `all-games` est ignoré tant
  que le catalogue est vide.

**Gardé :** tous les réglages qui ont encore un sens, notamment :

- le délai avant de pouvoir sélectionner (`GAME_START_DELAY`) et la durée de fixation ;
- les thèmes du menu et des jeux, et les boutons clairs ou sombres ;
- les volumes, l'anneau (épaisseur et couleur), la vitesse et la taille des éléments ;
- les cartes de chaleur, les zones d'intérêt, la vidéo ;
- le menu Échap des parties, l'écran des statistiques et le rejeu.

**Vérifié en local :**

- la compilation et SpotBugs ;
- les tests ciblés de ce qui a changé, dans les modules gaze, commons, games-commons, games et core (179 tests dans core,
  tous verts après correction) ;
- le `smokeTest` : lancement réel, menu sans erreur, dossier `GazePlay_Emmanuel`, ancien `~/GazePlay` laissé tel quel.

**Restes à revoir plus tard** (rien de visible ou de cassé pour l'instant) :

- **Ce qui est enfantin ou à refaire, à reprendre avec la maquette graphique** : la Biboule de l'écran de chargement
  (`SplashView`, `LoadingContext`, image `splash.png`) et le logo « GazePlay Learning » (`gazeplay-learning-top-logo.png`,
  icône).
- **Le code propre aux anciens jeux qui reste dans le code commun** : les cas particuliers de `GameVariantDialog`
  (Horses, Memory, Dés…), la liste des jeux rejouables de `ReplayingGameFromJson`, les scores d'Eval de `Stats`, et des
  textes de `multilinguism.csv` qui ne sont plus utilisés.
- **Le reste de la documentation** : README, `docs/utilisateur` (listes des jeux de GazePlay Learning) et `release.yml`
  (publication manuelle, encore aux noms de GazePlay Learning).

## 2. Maquette et Entraînement (1/12/2026)

- **Maquette validée par le mainteneur** (planche Design « GazePlayEmmanuel — Maquettes Entraînement »). Pour chaque
  étape : sa consigne, le jeu, sa fin ; puis la fin de tout l'entraînement. Le fond est clair et chaud, avec un seul bleu
  d'accent ; la clé est en ambre et la serrure en bleu (elle remplace le rubis) ; les murs sont unis. Il y a des points
  de progression et un « Étape x sur 3 » (le rappel « Espace — examinateur » de la maquette est retiré, voir plus bas).
- **Le jeu `Training`** (`gazeplay-games`, paquet `net.gazeplay.games.training`) :
  - Il n'a pas de variante : un clic sur sa carte le lance sur la consigne de l'étape 1.
  - **Étape 1** : fixer la clé au milieu jusqu'à ce que l'anneau soit plein (durée de fixation des réglages).
  - **Étapes 2 et 3** : sélectionner d'abord la clé de la même façon. Elle suit ensuite le regard, à
    300 px/s × la vitesse des réglages, sur un écran de 1280 × 720 mis à l'échelle. Les murs l'arrêtent et elle glisse
    le long. L'étape finit quand la clé touche la serrure. À l'étape 3, un mur coupe le couloir et il faut passer par
    le dessous (`TrainingMap`, grille de 32 × 18 cases de 40 px, mêmes tracés qu'en 2024).
  - **Espace (examinateur seulement)** passe à l'écran suivant, y compris pendant une étape (l'étape est alors passée).
    Après la fin de tout l'entraînement, Espace ouvre l'écran des statistiques.
  - **Délai avant sélection** des réglages à chaque étape (`onGameStarted`). Pas d'erreur, pas de limite de temps, pas
    de voix.
  - **Statistiques** : un but par étape.
  - **Thème** : clair ou sombre, selon le thème des jeux.
  - **Menu Échap** : durée de fixation, vitesse, épaisseur et couleur de l'anneau.
  - **Textes** dans `multilinguism.csv` (`Training*`), en français au vouvoiement et en anglais. Les consignes sont
    celles du mainteneur depuis le 4/12/2026.
  - **Police** : Andika, déjà livrée et faite pour être lue facilement (Atkinson Hyperlegible de la maquette n'est pas
    livrée).
  - **Vignette** : `data/common/Thumbnails/training.png`, dessinée par `outils/ressources/make_training_thumbnail.py`.
- **La JVM d'une partie dit aussi « vous »** (`GazePlayFxApp`), y compris dans le menu Échap.
- **Tests** : `TrainingTest`, 8 tests (ordre des écrans, fixation et délai, sélection puis déplacement, détour de
  l'étape 3, couloirs, buts, traductions). `smokeTest` et la CI (`package-windows`) relancent un jeu
  (`--game Training`). `all-games` le lance aussi. Le module `gazeplay-games` a de nouveau des tests.

**Retours du mainteneur après son essai (1/12/2026)**, tous traités :
- **Plantage en quittant par le menu Échap** depuis la consigne de l'étape 1. La capture de l'écran de jeu n'était prise
  qu'au début d'un tour, et `Stats.saveStats` plantait sans elle (NullPointerException, la JVM de la partie restait
  bloquée). La scène est maintenant capturée à ce moment-là. Le correctif vaut pour tout jeu quitté avant son premier
  tour ; test `StatsTest.shouldSaveStatsOfAGameLeftBeforeItsFirstRound`.
- **Garder ou non la progression de la fixation sur les clés.** Le réglage existant « Si le regard quitte la cible :
  reprend de zéro / garde sa progression » (`MOVING_FIXATION_KEPT`) sert aussi aux clés. Son texte ne dit plus « la
  cible en mouvement ». Il est dans le menu Échap d'Entraînement et dans les réglages (section Jeux). Le jeu compte
  lui-même la fixation, dans sa boucle, et elle ne progresse pas pendant le délai avant sélection.
- **Le rappel « Espace — examinateur » est retiré de tous les écrans.** Le participant ne doit pas le voir ; la touche
  Espace fonctionne toujours. Il reste visible sur la maquette, qui n'a pas été modifiée.
  **4/12/2026 : le client le redemande**, avec une autre phrase : « Appuyez sur [touche Espace] pour continuer », la
  touche dessinée comme une barre d'espace (cadre arrondi, bord du bas plus épais, « Espace » au milieu), en bas à
  droite de **tous les écrans hors jeu** : consignes, « Bravo » et fin de l'entraînement (Entraînement et les deux
  Suivre le chemin). 22 px, encre douce du thème (`net.gazeplay.games.session.SpaceHint`, clés `SpacePress`,
  `SpaceKey`, `SpaceToContinue`). Vouvoiement (« Appuyez »). Guides mis à jour ; tests
  `shouldShowTheKeyToGoOnOnEveryScreenButTheSteps` et `…ButTheLevel`.

## 3. Fichiers de sortie d'Entraînement (1/12/2026, `formatVersion` 1)

Ils reprennent la structure de GazePlay Eval (décision du mainteneur), sans formulaire du participant. Les classes sont
communes aux jeux du projet (`net.gazeplay.games.session` : `SessionRecorder`, `SessionResultsWriter`,
`SessionFolder`) et serviront aussi à Suivre le chemin. Une session est écrite à la fin de l'entraînement, ou quand on
quitte par le menu Échap (marquée « interrompue »).

**Dossier :** `Documents\GazePlay_Emmanuel\resultats\<aaaa-mm-jj>\<aaaa-mm-jj>_<hh-mm-ss>_Entrainement\`, nouveau à
chaque session (`_2`, `_3`… si deux sessions commencent dans la même seconde). Les statistiques habituelles de GazePlay
(`statistics\Training\…`, pour l'écran des statistiques et le rejeu) restent écrites à côté.

**Les fichiers :**
- **`session.json`** : `formatVersion`, `jeu`, début, fin, `dureeMs`, `terminee`, puis les réglages et l'écran :
  - `modeEntree` et `sourceEnregistree` (regard ou souris) ;
  - `dureeFixationMs`, `delaiAvantSelectionMs`, `fixationGardeeSiRegardQuitteCle`, `rapportVitesse`,
    `vitesseCleBasePxParSeconde` ;
  - `ecranDeReference` (1280x720), la taille de la zone de jeu, `echelle`, `theme` ;
  - la version de l'application, le dossier, et le nombre d'écrans affichés.
- **`resultats.csv` et `resultats.xlsx`** : une ligne par écran (consigne, étape, fin d'étape, fin), avec :
  - les colonnes communes : écran, type, étape, début, fin, durée, fin de l'écran (`réussie`, `espace`,
    `passée par l'examinateur`, `interrompu`) ;
  - le nombre d'échantillons de l'écran ;
  - pour une étape : premier regard sur la clé, entrées sur la clé, temps de fixation de la clé, clé sélectionnée ;
  - aux étapes 2 et 3, en plus : clé à la serrure, durée du déplacement, distance parcourue par la clé (px de
    l'écran de 1280 × 720), contacts avec les murs, temps contre les murs.
  
  Les temps sont en ms depuis le début de l'écran. Le fichier Excel contient aussi les feuilles Session et Événements.
- **`evenements.csv`** : `debut_session` / `fin_session`, `debut_ecran` / `fin_ecran`, `touche` (Espace),
  `selection_possible` (fin du délai avant sélection), `entree_cle` / `sortie_cle` (avec la fixation gardée ou reprise),
  `cle_selectionnee`, `debut_contact_mur` / `fin_contact_mur`, `cle_serrure`, `menu_ouvert` / `menu_ferme`.
- **`echantillons.csv`** : chaque position du regard (de la souris en mode souris), hors menu Échap ouvert. Pour chacune :
  le temps, l'écran, l'étape, la source, X et Y (écran de 1280 × 720), la cible (`cle`, `serrure`, `couloir`, `mur`,
  `-`), et la position de la clé pendant une étape.
- **`heatmaps\`** : pour chaque écran, son image avec la carte de chaleur de la source enregistrée
  (`ecran-05-etape-2-regard.png`), et la même carte sur fond blanc (`ecran-05-etape-2-regard-fond-blanc.png`, demande du
  mainteneur du 2/12/2026, pour tous les jeux : `SessionFolder`), avec les couleurs et l'opacité des réglages ; l'image
  seule s'il n'y a eu aucune position.

Les CSV sont en UTF-8 avec BOM et séparés par « ; », pour un tableur français. Le client dira ensuite ce qu'il garde ;
tout changement de colonnes augmentera `formatVersion` (`SessionRecorder.FORMAT_VERSION`).

**Tests :**
- `SessionResultsWriterTest` (5) : enregistreur, fichiers, xlsx, CSV, dossiers.
- `SessionFolderTest` (1) : carte de chaleur placée au bon endroit.
- `TrainingTest`, 2 de plus : session complète écrite ; session quittée écrite comme interrompue.

## 4. Suivre le chemin (2/12/2026)

D'après les décisions du 1/12/2026 et la maquette validée le 2/12/2026 (en tête de ce document). Paquet
`net.gazeplay.games.follow`, nom de code `Follow` (nom « Suivre le chemin » déjà traduit), vignette `follow.png`
redessinée (`outils/ressources/make_follow_thumbnail.py` ; l'ancienne montrait Biboule). Les clés de traduction de
l'ancien jeu (`FollowCoins`, `FollowEasy`, `FollowEnd1`…) sont retirées.

**Le jeu :**
- **3 variantes** (`FollowLevel`) : « Niveau 1 », « Niveau 2 », « Niveau 3 » (sans parenthèses, 2/12/2026), aussi sur l'écran des statistiques
  (`LabelledEnum` : le libellé relu depuis le texte de la variante y était « [untranslated!] LEVEL_1 »).
  Elles diffèrent ainsi :
  - le niveau 1 a 9 × 5 cases de 118 px, 6 boucles (plusieurs chemins) et 1 clé ;
  - le niveau 2 a 13 × 7 cases de 88 px, 3 boucles et 3 clés ;
  - le niveau 3 a 17 × 9 cases de 68 px, sans boucle (un seul chemin), et 5 clés.
- **Labyrinthe tiré d'une graine** (`FollowMaze`). C'est un labyrinthe parfait, creusé depuis la case du centre (le
  départ, dans un carré plus foncé). Le rubis est dans un coin en cul-de-sac, derrière la porte, seul passage vers lui.
  Les boucles ne touchent jamais au rubis. Les clés sont :
  - à un tiers au moins du plus long chemin, jamais à côté du départ ;
  - au bout d'impasses quand il y en a assez ;
  - aussi écartées que possible.

  Les couleurs (jaune, orange, bleue, violette, noire, de clartés différentes) et la bonne clé sont tirées aussi. La
  graine est gardée dans `replayData.json` (`setGameSeed`) : le rejeu retrouve le même labyrinthe.
- **Le garçon** :
  - on le sélectionne par fixation, avec l'anneau des réglages. Le regard le prend à 60 px au moins de son centre,
    plus près dans les grandes cases ;
  - il suit ensuite le regard à 300 px/s (rapport de vitesse des réglages), et les murs l'arrêtent : il avance
    jusqu'au contact, puis glisse le long du mur ;
  - il porte une clé à côté de lui. En passant sur une autre clé, il les échange, et la première retourne à sa place ;
  - pas de trace derrière lui (la trace en pointillés de la maquette est retirée, demande du mainteneur du
    2/12/2026) ;
  - son dessin, plus réaliste (demande du 2/12/2026), est la version A de la planche (écran 11), choisie par le
    mainteneur : proportions naturelles, pull vert et jean. Il fait 0,48 case de haut, dans un disque de 0,54 case ; contre les murs, son rayon est 0,3 case (réduit le
    2/12/2026 : il passait de justesse dans les chemins). Aucune image libre réaliste
    n'a été trouvée (freesvg, Openverse) : il est dessiné pour le projet, avec les mêmes tracés dans le jeu
    (`FollowDrawings.boy`), sur la planche et dans la vignette.
- **La porte** : avec la bonne clé, elle s'ouvre (contour en pointillés) et la clé reste dedans. Sans clé, c'est un
  mur.
- **Les erreurs** :
  - ramasser une mauvaise clé compte 1 erreur ;
  - toucher la porte avec une mauvaise clé compte 1 erreur de plus. Un rond rouge avec une croix reste 1 s sur la
    porte, puis le garçon retourne au départ, sans clé et à sélectionner de nouveau. Cette clé est retirée du jeu ;
  - les erreurs sont aussi comptées dans les statistiques de GazePlay (`incrementNumberOfMistakes`).
- **La fin du niveau** : le rubis atteint compte un but. Le garçon reste 1 s près du rubis, puis vient « Bravo !
  Vous avez terminé le niveau x. », et Espace mène aux statistiques. Espace passe aussi le niveau. Rien ne l'indique
  à l'écran.
- Thème sombre des jeux pris en charge (murs clairs sur sol foncé). Le menu Échap a les mêmes réglages qu'Entraînement.

**Fichiers de sortie** (mêmes classes et même `formatVersion` 1 qu'Entraînement, section 3) :
- **Dossier** : `Documents\GazePlay_Emmanuel\resultats\<date>\<date_heure>_SuivreLeChemin_Niveau<n>\`.
- **`session.json`** : en plus des réglages, `niveau` et **`labyrinthe`**, le plan joué :
  - `graine`, `colonnes`, `lignes`, `tailleCasePx`, `gauchePx`, `hautPx` ;
  - `depart`, `rubis`, `devantLaPorte` ;
  - `bonneCle`, et `cles` (couleur, case, bonne ou non) ;
  - `passages` : chaque passage entre deux cases `[colonne, ligne, colonne, ligne]`, numérotées depuis 0 en haut à
    gauche.
- **`resultats.csv`/`.xlsx`** : 3 lignes (consigne, niveau, fin du niveau). La colonne « Étape » porte le numéro du
  niveau. Mesures du niveau, temps en ms depuis le début du niveau :
  - premier regard sur le garçon, entrées sur le garçon, temps de fixation du garçon ;
  - garçon sélectionné (première fois), sélections du garçon ;
  - erreurs, mauvaises clés ramassées, mauvaise clé à la porte ;
  - clés ramassées dans l'ordre (« violette > orange ») ;
  - première clé, porte ouverte, rubis atteint ;
  - retours au départ, distance parcourue (px de l'écran de 1280 × 720) ;
  - contacts avec les murs, temps contre les murs.

  Le niveau finit par `réussi`, `passé par l'examinateur` ou `interrompu`.
- **`evenements.csv`** : avec la position du garçon :
  - `entree_garcon` / `sortie_garcon`, `garcon_selectionne` ;
  - `cle_ramassee` (bonne ou mauvaise), `cle_rendue` (échange), `erreur` ;
  - `porte_ouverte`, `porte_mauvaise_cle`, `cle_retiree`, `retour_depart`, `rubis_atteint` ;
  - les contacts avec les murs, Espace, le menu et le délai, comme Entraînement.
- **`echantillons.csv`** : la cible sous le regard (`garcon`, `cle_<couleur>`, `porte`, `rubis`, `couloir`, `mur`,
  `-`), et la position du garçon dans « Objet X/Y ».

**Tests** :
- `FollowMazeTest` (4) : même graine, même labyrinthe ; 40 labyrinthes par niveau, tous jouables (toutes les cases
  atteintes, rubis derrière la seule porte, clés bien placées, garçon bloqué par la porte fermée) ; un seul chemin au
  niveau 3 ; murs et couloirs.
- `FollowThePathTest` (11) : ordre des écrans, pas de sélection pendant le délai, niveau joué avec la bonne clé, porte
  fermée sans clé, mauvaise clé (2 erreurs, retour, clé retirée), échange des clés, rien sur Espace à l'écran,
  résultats complets et interrompus, graine, traductions.
- `allGamesTest -PallGamesOnly=Follow` : le jeu se lance dans sa JVM avec la variante du niveau 1.

## 4 bis. Suivre le chemin 2 (2/12/2026)

**Demande du mainteneur** : Suivre le chemin « fait trop labyrinthe » ; il faut que la personne puisse se promener.
Deux propositions ont été dessinées (planche, écrans 12 à 17) :
- A, le labyrinthe dont on retire plus de la moitié des murs ;
- B, un espace libre avec des blocs à contourner.

Le mainteneur préfère A. Comme A change beaucoup le jeu, il en fait **un jeu à part, « Suivre le chemin 2 »**, et
demandera au client lequel il garde.

**Ce qui change** (`FollowVersion.OPEN`, nom de code `Follow2`) : seulement le labyrinthe. On tire le même
labyrinthe parfait, puis on retire une part des murs restants (`FollowLevel.openShare`) :
- 65 % au niveau 1 ;
- 55 % au niveau 2 ;
- 45 % au niveau 3.

Les murs du rubis ne sont jamais retirés : on y entre toujours par la seule porte.

**Ce qui ne change pas** : les niveaux, les clés, la porte, le rubis, les erreurs, les consignes et les mesures. Tout le
code est commun (`FollowThePath`, `FollowMaze`).

**Ce qui distingue les deux jeux** :
- leur nom dans le menu (`Follow2`, « Suivre le chemin 2 ») et leur vignette (`follow2.png`, même script, déclarée
  dans `ThumbnailImage` : sans elle, le menu ne démarrait plus, NullPointerException du 2/12/2026 ; désormais une
  vignette inconnue laisse la carte sans image, et `CatalogBasedGamesLocatorTest` vérifie la vignette de chaque jeu) ;
- leurs statistiques (dossier `Follow2`) ;
- leur dossier de résultats (`<date_heure>_SuivreLeChemin2_Niveau<n>`) ;
- dans `session.json` : `nomCode`, le nom du jeu, et `labyrinthe.version` (`labyrinthe` ou `ouvert`, écrit
  aussi pour Suivre le chemin).

Le format des fichiers est le même (`formatVersion` 1).

**Tests** :
- `FollowMazeTest` : les 40 labyrinthes par niveau sont vérifiés dans les deux versions, et un test de plus pour la
  part des murs retirés.
- `FollowThePathTest` : une partie de Suivre le chemin 2 (son dossier, son nom, sa version).
- `allGamesTest -PallGamesOnly=Follow2` : le jeu se lance dans sa JVM.

## 4 ter. Le menu, proposition B (2/12/2026)

Maquettes sur la planche Design « Menu » (`6N4nEQresX5nG8bPqbtAvB`) : le mainteneur a choisi la **proposition B**
(« la version B, oui remplace le logo, retire la recherche, catégorie et favoris, oui pour les guide, pour l'instant
gardons la musique »).

- **`HomeMenuScreen` refait.**
  - En haut : le titre écrit « GazePlay Emmanuel », puis Réglages, Rejouer, Plein écran, Thème, Quitter.
  - À gauche, « Les jeux » : une ligne par jeu, avec sa vignette, son nom, une phrase qui le décrit (clés
    `TrainingDescription`, `FollowDescription`, `Follow2Description`), un bouton « Jouer » et un bouton « Guide ».
  - À droite, « Les résultats » : « Ouvrir le dossier des résultats » (créé s'il n'existe pas encore),
    « Comprendre les fichiers de résultats », et une note sur le dossier.
  - En bas : la musique et les volumes (gardés), et la version.
  - **Retirés** : la recherche, les catégories, les favoris, les flèches de défilement et la carte des statistiques des
    parties. `HomeMenuSearchTest` est supprimé. `HomeMenuScreen.State` ne garde plus que le défilement.
- **« Jouer »** lance le jeu (s'il avait plusieurs variantes, leur fenêtre s'ouvrirait d'abord). Le guide ne s'affiche
  plus avant la partie (`GameMenuController.onGameSelection`).
- **« Guide »** ouvre `GameHelp`, titre « Guide : <jeu> », avec « Fermer » et « Lancer le jeu », sur le menu flouté ;
  le bouton est grisé pour un jeu sans guide. Textes : `data/help/games/Training-, Follow-, Follow2-<fra|eng>.txt`,
  écrits d'après les règles des jeux, **à relire par le mainteneur**.
- **« Comprendre les fichiers de résultats »** : `data/help/results-files-<fra|eng>.txt`, d'après ce qu'écrivent les jeux
  (section 3) ; à tenir à jour avec le format.
- **Logo.** L'image GAZE PLAY Learning (avec la Biboule) est remplacée partout par le titre écrit « GazePlay »
  « Emmanuel » (Fredoka, « Emmanuel » dans la couleur principale) : menu (`LogoFactory`, style `gp-logo` de
  `menus.css`), écran de chargement d'une partie (`LoadingContext`), écran de démarrage (`SplashView` et `splash.png`,
  refait par `outils/ressources/make_splash.py`). L'image `gazeplay-learning-top-logo.png` n'est plus lue.
- **La Biboule** qui saute sur les points des écrans de démarrage et de chargement est gardée (décision du mainteneur
  du 2/12/2026 : « pas besoin » de la remplacer).
- Vérifié : tests ciblés (logo, menu, catalogue, aides, chargement) et lancement réel (`gradlew run`) : menu, guide
  d'Entraînement et aide des fichiers ouverts.

## 4 quater. Reprises de GazePlay Learning (vendredi 4/12/2026)

Exception à l'isolation, accordée par le mainteneur pour ces points seulement : le tour des 98 commits d'`addClaudeCode`
faits depuis `284bd0982` a retenu 5 points du code commun. Ils ont été refaits ici à la main, sans fusion ni cherry-pick.
- **Fuite de mémoire du menu** (`174a1b17d`) : sur GazePlay Learning, après environ 28 parties lancées du même menu,
  `OutOfMemoryError` et plus aucun jeu. Les anciens menus restaient retenus par le traducteur, la musique et le bouton
  plein écran ; ces écouteurs sont désormais tenus faiblement. `MenuMemoryTest` est réduit au menu des jeux (pas de
  choix du mode ici). La partie « logo » de `667d37e8f` est sans objet : le titre écrit n'a pas d'écouteur.
- **Seule la source du mode est enregistrée** (`8335c76d8`, partie `Stats` et `StatsContext` ; rien d'Eval) : en mode
  oculomètre, la souris de l'examinateur n'est plus enregistrée dans `replayData.json`, ni dans les cartes de chaleur
  et les images `metrics` ; l'écran des statistiques ne propose que les images écrites. Changement de la v6 avant toute
  publication, documenté dans `ReplayDataFormat`. Les tests qui enregistraient les deux sources ont été adaptés aux deux
  modes d'Emmanuel.
- **Rapport des licences vidé avant chaque génération** (`7239825e7`) : plus de licences d'anciennes versions (POI,
  xmlbeans) dans l'installeur.
- **Boutons − et + sur tous les curseurs** des réglages et du menu Échap (`9ed5b502a`, `SliderStepButtonsTest`).
- **Notes de compilation** (`f27a9145f`) : `URI.create(...).toURL()` dans `BackgroundMusicManager`, conversion
  non vérifiée limitée dans `IGameVariant`.

Gardé pour plus tard (décision du mainteneur) : la **pause commune du menu Échap** (`98d0c5d45`, `GamePause`), à
reprendre au premier jeu d'Emmanuel qui aura des sons, des voix ou des animations. Non repris : les jeux, GazePlay Eval,
le rejeu des moments du menu (`5b0988a1c`), le README.

Vérifié : tests ciblés verts (`Stats`, `StatsRecordingCharacterization`, `StatsContext`, `MenuMemory`,
`SliderStepButtons`, `ConfigurationContext`, `GameMenuView`, traducteur, musique, variantes, Entraînement, Suivre le
chemin, dossiers de session).

## 4 quinquies. Retours du client (lundi 7/12/2026)

Retours du client transmis par le mainteneur, décisions prises avec lui point par point.
- **Consignes d'Entraînement** : les 3 consignes du client, fautes corrigées (« Vous devez attraper la clé avec votre
  regard. », « Fixez-la et elle s'entourera progressivement d'un disque orange. »…), en français et en anglais.
- **Anneau toujours orange** : le choix de sa couleur est retiré partout (réglage `RING_COLOR`, ligne du menu Échap et
  des réglages, `ProgressBarControl`, `GameStyle.ringOfTheMainColor`). Couleur `-gp-ring` des feuilles de style :
  `#F2643A` en thème clair, `#FF7E57` en sombre. L'épaisseur reste réglable.
- **Suivre le chemin et Suivre le chemin 2 échangés**, sans reprise de données (bêta) : Suivre le chemin (`Follow`) est
  désormais le labyrinthe ouvert, le plus simple, et Suivre le chemin 2 (`Follow2`) le vrai labyrinthe
  (`FollowVersion`, vignettes échangées par `git mv`, `make_follow_thumbnail.py`, descriptions, guides). Dossiers :
  `SuivreLeChemin` et `SuivreLeChemin2`.
- **Plus d'écran des statistiques** : la fin de la partie, et « Quitter » du menu Échap, enregistrent les résultats et
  ramènent directement au menu (`IGameContext.backToMenu`).
- **Deux variantes** (`GroupedGameVariant`) : « Niveau uniquement » (niveau 1, 2 ou 3) et « Enchaîner les niveaux »
  (depuis le niveau 1 ou 2). En enchaîné : « Bravo ! Vous avez terminé le niveau x. », puis une page « Niveau x+1 /
  Pour passer au niveau supérieur, appuyez sur la flèche. », puis la consigne du niveau suivant et son labyrinthe. Sur
  « Bravo », la touche Entrée ou le bouton maison arrête la partie à ce niveau (fin d'écran « arrêt demandé ») ; après
  le niveau 3, la flèche ramène au menu.
- **Boutons ronds pour une tablette sans clavier** (`net.gazeplay.games.session.TouchButtons`), au doigt ou à la souris,
  jamais au regard (non donnés au regard, `MOUSE_ALLOWED_PROPERTY` pour passer le blocage de la souris du mode
  oculomètre) :
  - engrenage bleu en bas à gauche, sur tous les écrans, jeu compris : ouvre le menu Échap (`IGameContext.openGameMenu`) ;
  - croix en haut à droite du menu Échap pour le fermer ;
  - flèche en bas à droite des écrans hors jeu : écran suivant, comme Espace ;
  - maison à côté de la flèche, sur « Bravo » en mode enchaîné.
  Le rappel « Appuyez sur Espace » (`SpaceHint`) est retiré. Le labyrinthe laisse une bande libre en bas pour
  l'engrenage (`FollowMaze.HEIGHT_AVAILABLE`, `TouchButtons.BAND_TOP`) : les cases passent à 112, 80 et 62 px (118, 88
  et 68 avant). Dans Entraînement, l'engrenage est posé sur le mur du bas des couloirs.
- **Format des fichiers de session : `formatVersion` 2** (`SessionRecorder`) : écran `niveau_suivant`, fins d'écran
  `bouton` et `arrêt demandé`, événements des boutons (source « bouton ») ; pour Suivre le chemin, `modeNiveaux`,
  `niveauDepart`, `niveauxJoues` et `labyrinthes` (un plan par niveau, avec son niveau) à la place de `niveau` et
  `labyrinthe` ; dossier `<jeu>_Enchainement_Niveau<x>` en enchaîné. Aucun fichier de la v1 n'est gardé (bêta).
- **Un dossier par niveau** (demande du mainteneur, même jour) pour Suivre le chemin et Suivre le chemin 2, dans les
  deux modes : en haut, `session.json` (avec `niveaux` : dossier, début et fin de chaque niveau depuis le début de la
  partie) et un `resultats.csv` récapitulatif, une ligne par niveau (dossier, début, fin, durée, fin de l'écran du
  niveau, mesures du niveau) ; puis `Niveau1`, `Niveau2`… avec `resultats.csv` et `.xlsx`, `evenements.csv`,
  `echantillons.csv`, `labyrinthe.json` (le plan, qui n'est plus dans `session.json`) et `heatmaps`. Dans un dossier de
  niveau, les temps partent du début du niveau (décision du mainteneur) et les écrans sont numérotés à partir de 1 ; la
  page « Pour passer au niveau supérieur » va dans le dossier du niveau qu'elle annonce ; l'événement `debut_session`
  n'est que dans `session.json`. Pas de dossier par étape pour Entraînement (décision du mainteneur).
  `SessionResultsWriter.writeByStep`, `SessionFolder.saveHeatmaps` avec sous-dossier ; reste dans le format 2.
- Guides des 3 jeux et aide des fichiers de résultats mis à jour (français et anglais).

Vérifié : tests ciblés verts (`FollowThePathTest` dont les variantes, l'enchaînement et l'arrêt, `TrainingTest`,
`FollowMazeTest` avec la bande du bas, les deux tests de mise en page au-dessus des boutons, `GameMenuViewTest` avec
la croix, `GameMenuPanelTest` avec l'engrenage, `ConfigurationContextTest`, `GameContextFactory*`, variantes) ;
captures des écrans regardées (consigne, labyrinthe du niveau 3, « Bravo » enchaîné, page du niveau suivant).
À essayer par le mainteneur, puis par le client sur une tablette : le toucher de Windows arrive comme la souris.

## 4 sexies. Retours du client, suite (lundi 7/12/2026 après-midi)

Essayés et validés par le mainteneur, commités et poussés le même jour.
- **Fixation : « Garde sa progression » par défaut** (`Configuration.DEFAULT_VALUE_MOVING_FIXATION_KEPT = true`) :
  Entraînement et les deux Suivre le chemin. Un fichier de réglages qui a déjà la clé `MOVING_FIXATION_KEPT` garde sa
  valeur ; les valeurs par défaut des jeux la remettent à « garde ». Guides : « (par défaut) ».
- **La consigne ne dit plus la couleur de la bonne clé** : la clé et la porte de son dessin sont grises
  (`FollowThePath.INSTRUCTION_GREY`, `#9A9FA8`) ; dans le labyrinthe, la porte garde la couleur de la bonne clé.
- **Clés rouge, bleue, verte, noire et jaune** (`FollowKeyColor`, à la place de jaune, orange, bleue, violette, noire),
  plus visibles ; noms écrits dans les résultats : `rouge`, `bleue`, `verte`, `noire`, `jaune` (format inchangé,
  bêta). Vignettes `follow.png` et `follow2.png` refaites (`make_follow_thumbnail.py` : clé et porte bleues, anneau
  orange). Guides : la liste des couleurs, la consigne grise.
- **Fenêtre des variantes** : choisir « Enchaîner les niveaux » collait les interrupteurs aux boutons des niveaux. Les
  `FlowPane` des variantes mesuraient leur hauteur à 400 px de large (valeur par défaut) : les 3 niveaux comptaient deux
  rangées, les 2 niveaux d'« Enchaîner » une seule. Leur largeur de calcul suit désormais celle de la fenêtre, et un
  écart fixe (`GameVariantDialog.GROUP_SWITCHES_GAP`, 48 px) sépare les interrupteurs des variantes.
  `MenuScreenshots` capture aussi cette fenêtre (`4-variantes`, `4-variantes-enchainer`).

Vérifié : tests ciblés verts (`ConfigurationTest`, tests de `net.gazeplay.games.follow`, `TrainingTest`,
`GameVariantDialogTest`, `GameHelpTest`), captures de la fenêtre des variantes, de la consigne et des niveaux 2 et 3.

## 4 septies. Trouvez l'intrus (lundi 7/12/2026 soir)

Un nouveau jeu, refait pour GazePlayEmmanuel (nom de code `OddOneOut`, paquet `net.gazeplay.games.oddoneout`), rien
repris du jeu de GazePlay Learning. Maquette : planche Design `aecd2231-8181-41fa-9e74-a4a03d095f56`. **Essayé et
validé par le mainteneur, commité et poussé.**

**Décisions du mainteneur (7/12/2026)**
- **4 niveaux**, affichés « Niveau 1 » à « Niveau 4 » seulement : 2 × 2, 2 lignes de 3, 3 lignes de 2 (images plus
  petites), 3 × 3 (`OddOneOutLevel`). Dessous, « Niveau uniquement » ou « Enchaîner les niveaux » comme Suivre le
  chemin (pas d'enchaînement depuis le niveau 4). « Niveau 1 · Série 2 sur 5 » en haut à gauche, ou seulement
  « Niveau 1 » : c'est un **réglage**, pas une variante (décision du mainteneur, d'abord codé en variante) :
  « Afficher l'avancement de la série », section Jeux des paramètres, carte « Trouvez l'intrus », coché par défaut
  (clé `ODD_ONE_OUT_PROGRESS_SHOWN`, lu à chaque série).
- **Vignette** : `oddoneout.png`, déclarée dans `ThumbnailImage` (oubliée au premier essai : le menu n'affichait
  rien).
- **5 séries par niveau**. Une série : des images d'un thème et une d'un autre thème, l'intrus.
- **6 thèmes** (`OddOneOutTheme`) : fruits, outils, vêtements, objets de la maison, fleurs, animaux de la ferme ; 66
  images OpenMoji (CC BY-SA 4.0, `make_oddoneout_images.py`), sans ce qui irait dans deux thèmes (balai, seau, ciseaux).
  Thème tiré au hasard : tous passent une fois avant qu'un revienne, jamais deux fois de suite, sur toute la partie
  (`OddOneOutDeck`, graine gardée pour le rejeu).
- **Choix par fixation** : l'anneau orange fait le **tour de la carte** (comme dans l'ancien GazePlay, demande du
  mainteneur), épaisseur des réglages. Regard qui sort : avancée gardée ou reprise de zéro (« Si le regard quitte la
  cible ») ; une autre image commence son propre anneau.
- **Mauvaise image** : 1 erreur, croix rouge dans le coin haut droit, image pâle, plus sélectionnable. Pas de limite,
  pas de cœurs.
- **Intrus** : V vert dans le coin, bord vert, 2,5 s, puis la série suivante toute seule. Après la 5ᵉ : « Bravo ! Vous
  avez terminé le niveau x. ». Croix et V dans le coin (et non au centre comme sur la maquette) pour que l'image reste
  visible.
- **Consigne** du mainteneur, la même aux 4 niveaux, une clé par niveau (`OddOneOutInstruction1` à `4`). Elle parle
  d'un « cadre orange » qui se dessine autour de l'image (changé à la demande du mainteneur : le « disque » datait
  d'avant l'anneau autour de la carte).
- Comme les autres jeux d'Emmanuel : engrenage, flèche, maison, Espace (passe aussi une série), Entrée sur « Bravo »,
  pas d'écran des statistiques, pas de voix.

**Résultats** (comme Suivre le chemin) : `resultats\<date>\<date_heure>_TrouvezLIntrus[_Enchainement]_Niveau<n>\`,
`session.json` et un récapitulatif (une ligne par niveau), puis un dossier par niveau : une ligne par écran
(`consigne`, `serie` × 5, `fin_niveau`, `niveau_suivant`) avec, pour chaque série, le thème, le thème de l'intrus,
l'intrus et sa place, les images, le premier regard sur l'intrus et le temps passé dessus, les images regardées et
choisies dans l'ordre, le temps de fixation, les erreurs et le moment où l'intrus est trouvé ; la ligne de fin de niveau
donne les séries jouées, les intrus trouvés, les erreurs et le temps des séries ; `series.json` donne les séries
tirées. Aide des fichiers et guides (`OddOneOut-fra/eng.txt`) écrits, crédits dans `licence.txt` et
`outils/ressources/README.txt`.

Vérifié : `OddOneOutTest` (9 tests : tirage des thèmes, images présentes, grilles, croix puis intrus et série suivante,
anneau gardé ou non, avancement affiché ou non, variantes, résultats, enchaînement jusqu'au niveau 4), lancement réel
(`allGamesTest -PallGamesOnly=OddOneOut`), captures des 4 niveaux, de la consigne et de « Bravo ».

## 4 octies. Chercher le drapeau (lundi 7/12/2026 soir)

Un nouveau jeu sur le principe de celui de l'ancien GazePlay, refait à la main (nom de code `SearchFlag`, paquet
`net.gazeplay.games.searchflag`), sur le modèle de Trouvez l'intrus, sans maquette (décision du mainteneur). **Essayé et
validé par le mainteneur, commité et poussé.**

**Décisions du mainteneur (7/12/2026)**
- **3 niveaux** : 1 = 2 × 2 drapeaux d'Europe ; 2 = 3 lignes de 2, Europe et Amérique mélangées (au moins un drapeau
  de chaque) ; 3 = 3 × 3, tous les continents (au moins un d'Europe, un d'Amérique, un d'ailleurs). « Niveau
  uniquement » ou « Enchaîner les niveaux » (depuis 1 ou 2).
- **Une série** : le nom du pays seul, en grand, au milieu (2 s), puis il glisse en bas (1 s), où il reste, et les
  drapeaux apparaissent au-dessus. 5 séries par niveau, 5 pays différents.
- **Comme Trouvez l'intrus** : cadre orange autour de la carte, croix rouge et drapeau pâle non sélectionnable, V vert
  2,5 s puis le pays suivant ; « Bravo ! » après la 5ᵉ série ; écran de consigne (texte du mainteneur, une clé par
  niveau) ; avancement de la série en **réglage propre** (« Chercher le drapeau », section Jeux, clé
  `SEARCH_FLAG_PROGRESS_SHOWN`, coché par défaut).
- **39 pays connus aux drapeaux distincts** (liste validée) : 15 d'Europe, 10 d'Amérique, 14 d'Asie, d'Afrique et
  d'Océanie ; sans Irlande, Luxembourg, Tunisie ni Nouvelle-Zélande (trop proches d'Italie, Pays-Bas, Turquie,
  Australie). Drapeaux OpenMoji (CC BY-SA 4.0), `make_searchflag_images.py`.

**Résultats** (comme Trouvez l'intrus) : `resultats\<date>\<date_heure>_ChercherLeDrapeau[_Enchainement]_Niveau<n>\`,
une ligne par série (pays demandé, continent, place du bon drapeau, drapeaux, moment d'apparition des drapeaux, puis
depuis cette apparition : premier regard sur le bon drapeau, temps passé dessus, drapeaux regardés et choisis, erreurs,
moment où il est trouvé), ligne de fin de niveau, `series.json`. Guides, aide des fichiers et crédits écrits.

**Ordre du menu** (demande du mainteneur) : Entraînement, Suivre le chemin, Suivre le chemin 2, Trouvez l'intrus,
Chercher le drapeau (`GameSummaryComparator.MENU_ORDER`) ; un jeu absent de cette liste vient après, par ordre
alphabétique (avant : tout le menu par ordre alphabétique).

Vérifié : `SearchFlagTest` (9 tests : tirage, drapeaux présents, nom au milieu puis en bas avant les drapeaux, grilles,
croix puis bon drapeau et pays suivant, réglage d'avancement, variantes, résultats, enchaînement), captures des 3
niveaux, `allGamesTest -PallGamesOnly=SearchFlag`, CI verte (run 47862362200) après la correction SpotBugs
(`60fb198de`).

## 5. Suite prévue (voir aussi la reprise en tête de ce document)

1. ~~La maquette graphique d'Entraînement~~ (validée) et ~~Entraînement~~ (fait, à essayer par le mainteneur ; les
   textes des consignes restent à donner). Rappel de ce qui avait été décidé : les mêmes 3 étapes qu'avant, la clé
   sélectionnée par fixation aux étapes 2 et 3 comme à l'étape 1.
   - Le jeu se lance directement sur la consigne de l'étape 1. C'est un texte, comme les consignes de GazePlay Eval
     (placeholder en attendant les textes du mainteneur).
   - Chaque étape finit sur « Bravo, vous avez terminé l'étape x ».
   - On passe chaque écran avec **Espace**, et seulement par l'examinateur.
   - À la fin : « Bravo, vous avez terminé tout l'entraînement », puis l'écran des statistiques.
   - Il n'y a pas d'erreur dans Entraînement (les autres jeux en compteront), pas de limite de temps, pas de voix.
3. ~~Les fichiers de sortie~~ (faits, section 3, à essayer par le mainteneur) ; ce qui avait été décidé :
   - un dossier par passation, `Documents\GazePlay_Emmanuel\resultats\<date>\<date_heure>_Entrainement\` ;
   - `session.json`, `resultats.csv` et `.xlsx`, `evenements.csv`, `echantillons.csv`, `heatmaps` et la vidéo si elle est
     activée ;
   - `formatVersion` 1. En passation, seul le regard compte ; en mode souris, les fichiers sont écrits avec la souris
     comme source.
   - Le client dira ensuite ce qu'il garde.
4. ~~Suivre le chemin~~ (fait le 2/12/2026, section 4, à essayer par le mainteneur).
