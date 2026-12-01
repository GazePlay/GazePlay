# Projet Emmanuel (GazePlayEmmanuel)

Suivi du projet annexe GazePlayEmmanuel, sur la branche **`projetEmmanuel`**, créée le 1/12/2026 depuis `addClaudeCode`
(commit `284bd0982`).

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
  - **Textes** dans `multilinguism.csv` (`Training*`), en français au vouvoiement et en anglais. Les consignes sont des
    placeholders entre crochets, en attendant les textes du mainteneur.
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

## 3. Fichiers de sortie d'Entraînement (1/12/2026, `formatVersion` 1)

Ils reprennent la structure de GazePlay Eval (décision du mainteneur), sans formulaire du participant. Les classes sont
communes aux jeux du projet (`net.gazeplay.games.session` : `SessionRecorder`, `SessionResultsWriter`,
`SessionFolder`) et serviront aussi à Suivre le chemin. Une session est écrite à la fin de l'entraînement, ou quand on
quitte par le menu Échap (marquée « interrompue »).

**Dossier :** `Documents\GazePlay_Emmanuelesultats\<aaaa-mm-jj>\<aaaa-mm-jj>_<hh-mm-ss>_Entrainement\`, nouveau à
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
  (`ecran-05-etape-2-regard.png`), avec les couleurs et l'opacité des réglages ; l'image seule s'il n'y a eu aucune
  position.

Les CSV sont en UTF-8 avec BOM et séparés par « ; », pour un tableur français. Le client dira ensuite ce qu'il garde ;
tout changement de colonnes augmentera `formatVersion` (`SessionRecorder.FORMAT_VERSION`).

**Tests :**
- `SessionResultsWriterTest` (5) : enregistreur, fichiers, xlsx, CSV, dossiers.
- `SessionFolderTest` (1) : carte de chaleur placée au bon endroit.
- `TrainingTest`, 2 de plus : session complète écrite ; session quittée écrite comme interrompue.

## 4. Suite prévue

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
4. **Suivre le chemin.**
