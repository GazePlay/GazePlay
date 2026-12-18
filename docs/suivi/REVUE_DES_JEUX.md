# Revue des jeux, un par un

Préparée le 28/10/2026, pour la revue qui commence le 29/10/2026 (décision du mainteneur) : passer sur chaque jeu, un
par un, pour l'améliorer **graphiquement** et en **gameplay**. Pour chaque jeu sont déjà notés les points sur ses images
(licences, voir [INVENTAIRE_IMAGES.md](INVENTAIRE_IMAGES.md) et `outils/ressources/inventaire-images.csv`). Les colonnes
« Graphisme » et « Gameplay » se remplissent pendant la revue.

## AVANCEMENT DU JEUDI 17/12/2026

Deux retours d'utilisateurs, décisions du mainteneur du 17/12/2026.

**1. Sauvegarder et importer ses réglages : codé, essayé et validé par le mainteneur le 18/12.**
- Page des réglages : boutons « Sauvegarder » et « Importer », pour le profil ouvert et le mode en cours. Deux fichiers :
  `GazePlayLearning-<profil>.properties` (jeux) et `GazePlayEval-<profil>.properties` (évaluations), à importer sur un
  autre profil ou un autre PC. Les réglages communs (langue, entrée, durée de fixation, volume des sons, couleur et thème
  des menus, cartes de chaleur, vidéo) sont dans les deux.
- Jamais sauvegardés ni importés : nom, photo et dossiers du profil. Images, jeux « Où est-ce ? » et évaluations non plus.
- Format (`SettingsFile`) : clés de `GazePlay.properties`, plus `SETTINGS_FILE_KIND` (`LEARNING` ou `EVAL`) et
  `SETTINGS_FILE_VERSION` (1). Les valeurs par défaut sont écrites aussi. Un réglage ajouté plus tard à `Configuration` est à
  ajouter à sa liste, avec ses valeurs permises.
- Import : type et version vérifiés, confirmation, une seule écriture atomique du `GazePlay.properties` du profil, valeurs
  illisibles ignorées et nommées, page et menu reconstruits sans redémarrer (`GazePlay.onSettingsImported`).
- « Valeurs par défaut » conseille de sauvegarder d'abord, avec un bouton (toujours le fichier des jeux, qui contient tout
  ce que cette remise change). `GazePlay.properties` garde son nom dans les profils.

**2. Quantité de fichiers de résultats : codé, essayé et validé par le mainteneur le 18/12.** Deux réglages séparés (jeux, évaluations), « Essentiels » ou
« Complets (recherche) » ; par défaut Essentiels pour les jeux, Complets pour les évaluations ; la vidéo garde son réglage.
- Jeux, Essentiels : `info-game.csv`, `metrics*.png`, `replayData.json` ; Complets, en plus : `heatmap*.csv`, `screenshot.png`.
- Évaluations, Essentiels : `resultats.xlsx`, images des cartes de chaleur ; Complets, en plus : `resultats.csv`,
  `session.json`, `evenements.csv`, `echantillons.csv`.

Codé : réglage « Fichiers de résultats » en haut des Statistiques de chaque mode (`GAME_FULL_RESULTS_ENABLED`,
`EVAL_FULL_RESULTS_ENABLED`), dans les réglages sauvegardés et importés.
En évaluation, Essentiels écrit `resultats.xlsx` quel que soit le format choisi sur le site ; Complets suit ce format,
comme avant. Les versions de format ne changent pas (v6, Eval 4) : moins de fichiers, même contenu. En Essentiels, les
cartes de chaleur d'un jeu se recalculent depuis `replayData.json` ; les positions d'une évaluation (`echantillons.csv`)
sont perdues. `opinions.csv` (Opinions) et les images gardées par les jeux ne changent pas.

**Vérifié pour le point 1** : tests ciblés des réglages, des menus et des traductions, et SpotBugs de commons et core, verts ;
essayé par le mainteneur dans l'application ; CI verte le 18/12.

### DÉCISIONS DU VENDREDI 18/12/2026

- **Point 20** : laissé tel quel (décision du mainteneur), rien à changer.
- **D15** (jeu sur la quantité) : en attente ; priorité à la sortie de la 2.0, prévue pour 2027.

### BILAN DU VENDREDI 18/12/2026

- **Point 1** (sauvegarder et importer les réglages) : validé par le mainteneur, commité (`339103c9b`).
- **Point 2** (fichiers de résultats Essentiels ou Complets) : codé, validé par le mainteneur, commité (`80d2ed256`).
- **Tout poussé jusqu'à `80d2ed256`, CI verte après relance** (run 50332246122) : au premier passage, `package-macos` annulé
  sans avoir démarré (aucune machine macOS libre chez GitHub) ; relancé seul, il passe.
- `shouldEraseALetterOfTheForm` passe sous JDK 26 (43 tests de la classe, 0 échec) : deuxième run vert depuis sa correction.

### REPRISE À LA RENTRÉE 2027

1. **Tour complet du projet avant le lancement de la 2.0** (décision du mainteneur du 18/12/2026).
2. Sortie de la 2.0 : notes de version, numéro et publication au feu vert du mainteneur seulement.
3. Après la 2.0 : D15 (jeu sur la quantité) et jeux exclus du rejeu.

## AVANCEMENT DU VENDREDI 11/12/2026

- **`GazeplayEvalTest.shouldEraseALetterOfTheForm` rendu stable** (test seul, rien dans l'application). Cause probable,
  lue dans le code, non reproduite : le test attendait seulement que le champ soit dans la scène. Or les touches d'un champ
  sont traitées par sa *skin*, créée à l'image suivante (*pulse*) : une touche envoyée avant est perdue. Le test attend
  maintenant la *skin* du champ, puis la fin de la demande de focus du formulaire (`Platform.runLater`). Les 43 tests
  de la classe passent en local (JDK 25). Poussé (`2bbd52dea`), **CI verte** (run 48791918943) : le test passe sous
  JDK 25 et sous JDK 26 (43 tests de la classe, 0 échec). Échec intermittent : un passage ne prouve pas la correction,
  regarder encore le job JDK 26 des prochains runs.

## AVANCEMENT DU LUNDI 7/12/2026

- **Installeur du 4/12 essayé par le mainteneur : tout est bon** (D21, cases de même taille, seule la source du mode,
  réglages après import, logo des profils).
- **D21 terminé** : site GazePlay Eval et application alignés, la dernière archive du site le confirme (`GazePlayEval.md` 25).
- Nouvel installeur Windows construit le 7/12 depuis `dc0dfe908` (même code que celui du 4/12 ; SHA-256 `940a54c0…9c3491`).

- **Poussé jusqu'à `a1c0cce51`, CI verte après relance** (run 47792692049) : au premier passage, le job des tests sous
  JDK 26 refusé par Maven Central (429, avant la compilation) ; relancé, tout passe, `shouldEraseALetterOfTheForm`
  compris (pas d'échec intermittent cette fois).
- Fin de la séance sur `addClaudeCode` (le mainteneur passe à autre chose).

**Reprise** : point 20 en réunion le 10/12 ; D15 et rejeu de côté jusqu'après la 2.0 ; surveiller
`shouldEraseALetterOfTheForm` sous JDK 26 ; notes de version, numéro et publication de la 2.0 au feu vert du mainteneur.

## AVANCEMENT DU VENDREDI 4/12/2026

**Cœurs rendus à chaque nouvelle manche : série terminée** (chaque jeu essayé par le mainteneur, puis commité) :
- Cartes magiques (`78d094cce`), Bouteille, Détruire les cibles : à chaque nouvelle série (`8a4ebee3c`), La Fabrique
  à gâteaux, Copier le modèle : à chaque nouveau modèle, pas quand le même est refait après un gâteau faux
  (`1bdd3f8aa`), Mélanger les couleurs : à chaque nouvelle couleur, pas quand la même est redemandée (`d67b40105`).
  Les cœurs reviennent avec la manche suivante, après le « Bravo ! » ; perdre les 3 dans une même manche arrête
  toujours la partie. Guides français et anglais mis à jour, un test par jeu.
- **Recettes magiques inchangé** (décision du mainteneur) : l'étagère n'a que 2 mauvais ingrédients par recette, et un
  ingrédient grisé ne se choisit plus ; avec les cœurs rendus, on n'aurait plus jamais perdu.
- `RETOURS_TESTEUSE.md`, ligne D13 : l'extension à tous les jeux notée.
- 19 commits locaux non poussés (de `5b0988a1c` à `d67b40105`), plus ces notes.

**Poussé le 4/12** jusqu'à `5dc8233ca` (CI : run 47312098220).

**Décisions du mainteneur du 4/12/2026 : priorité à la sortie de la 2.0.**
- **D15** (jeu sur la quantité) et **jeux exclus du rejeu** : mis de côté, pas avant la 2.0.
- **D21** (cadres vides en Eval) : le mainteneur termine ce qu'il faut sur le site GazePlay Eval, puis revient.
- **Point 20** : réunion le 10/12/2026.
- Notes de version, numéro et publication de la 2.0 : toujours au feu vert du mainteneur seulement.

**Après-midi du 4/12 : D21 et ses suites, tout essayé par le mainteneur, commité, non poussé** (détail : `GazePlayEval.md` 25) :
- **D21** : clé `visible` du site lue, cadres vides sans icône, tout mélangé, cases nommées `avec-image(…)`/`sans-image` +
  `avec-son(…)`/`sans-son` (`-` non affiché), colonne « Informations », Eval `formatVersion` 4.
- **Toutes les cases d'un écran de la même taille** (proposition B) : celle du plus grand cadre d'image, images centrées.
- **Évaluation importée depuis le menu absente des réglages** jusqu'au redémarrage : page des réglages reconstruite après un import.
- **Fuites de mémoire vérifiées dans tout le projet** : correction D14 bonne partout, sauf le logo de la page des profils et du choix
  du mode (retenu par la fenêtre) : corrigé, `MenuMemoryTest` complété (import, profils, mode).
- **Seule la source du mode d'entrée est enregistrée et écrite, jeux et évaluations** (souris seule, regard seul, ou les deux et
  l'image commune) ; plus d'images vides à légende cassée ; format v6 des jeux modifié avant publication (`ReplayDataFormat`).
- Nouvel installeur Windows construit à la fin de la séance (demande du mainteneur), après le nettoyage du rapport des
  licences : `build.gradle` vide `build/reports/dependency-license` avant chaque génération (les licences de POI 5.5.1
  et xmlbeans 5.3.0, versions remplacées, partaient dans les distributions).
- **Poussé jusqu'à `7239825e7`, CI verte après relance** (run 47347540857). Au premier passage : `package-linux` refusé
  par Maven Central (429, réseau), et **`GazeplayEvalTest.shouldEraseALetterOfTheForm` en échec sous JDK 26 seulement**
  (`AssertionFailedError` ligne 554 : la lettre n'est pas effacée), passé sous JDK 25 et à la relance. **Test
  intermittent**, sans lien avec les changements du jour (formulaire et touches non modifiés). Hypothèse non vérifiée : le
  focus clavier demandé par `requestFocus` n'est pas toujours donné au champ dans la CI sans fenêtre, et Retour arrière
  arrive alors avant. S'il revient : ne plus dépendre du focus (envoyer la touche au champ par son comportement, ou
  attendre `isFocused()` avant la touche).

**Reprise** : point 20 en réunion le 10/12 ; D15 et rejeu toujours de côté ; surveiller
`shouldEraseALetterOfTheForm` sous JDK 26.

## REPRISE DU VENDREDI 4/12/2026 (fin de la séance du jeudi 3/12/2026)

**Méthode inchangée** : un jeu à la fois ; je code, le mainteneur vérifie, puis commit (sur sa demande) et suite ;
tests locaux ciblés seulement, build complet et all-games en CI. **Toujours répondre en français**, bilans compris.

**Fait le 3/12/2026** (chaque point vérifié par le mainteneur, puis commité) :
- D19 (cris de J'ai un œuf) et **D8, la pause du menu Échap, dans tous les jeux** (poussé jusqu'à `9dba2900d`).
- **Rejeu** : les moments où le menu Échap était ouvert sont enregistrés (`menuPeriods` de `replayData.json`, ajouté à
  la v6 avant publication) et le rejeu s'y met en pause, `5b0988a1c`.
- **D12 et D13, Embouteillage** : variantes 2, 3, 4 et 5 coups ; en bas 1 fois, 3 fois, 5 fois ou Sans fin, `bf2e95674`.
- **Une fin et un Sans fin dans chaque jeu** (demande du mainteneur, suite de D13). Règles : la fin sur la ligne du bas,
  Sans fin à droite, la plus courte choisie à l'ouverture ; après la dernière manche, « Bravo » puis les statistiques.
  - La course des grenouilles ! : 1, 3, 5 courses (`76182dd89`, `97a593ee4`).
  - Bulles : 3, 5, 10 images ; à la dernière, la flèche, puis « Bravo », puis les statistiques (`e46287d9a`).
  - Jeu de l'œuf : 3, 5, 10 œufs (`f3ff9988e`).
  - La fleur des nombres : 3, 5, 10 nombres, cœurs rendus à chaque nombre (`2e23636d9`).
  - Memory : mode Dynamique retiré (il pouvait perturber l'enfant), 3, 5, 10 grilles (`dc7a86a14`).
  - Trouve les différences : la flèche seulement quand tout est trouvé ; 1, 3, 5 images ; dernière image comme
    Bulles (`dd1401bee`).
  - Diviseur : 1, 2, 3 manches (une manche = une grande image éclatée), temps de toute la partie à la fin
    (`b7b86ed96`).
  - Casse-brique : 1, 2, 3 murs, même dessin et même niveau, cœurs rendus à chaque mur, Mes images : une nouvelle
    image par mur, en boucle (`acafd5628`).
  - Pierre papier ciseaux (avait déjà ses fins) : à la dernière manche, le gagnant de la partie s'affiche avec la
    flèche « Fin de la partie » ; choisie : « Bravo » puis les statistiques (statistiques seules si l'ordinateur a
    gagné, comme avant) (`e6353f351`).
- **Cœurs rendus à chaque nouvelle manche** (règle du mainteneur pour les jeux où une manche permet plusieurs
  erreurs ; perdre les 3 cœurs dans une même manche arrête toujours la partie) : Point par point (`9d93efaae`),
  Échelle (`beee3848b`), Identifier les lettres (`8eb730d46`).
- **Cartes magiques : codé, NON commité, à vérifier** (cœurs rendus à chaque nouvelle manche, test et guide).
- **15 commits locaux non poussés** (de `5b0988a1c` à `8eb730d46`), plus Cartes magiques et ces notes.
- Inchangés (décision du mainteneur) : Ordre, Gobelets Pass Pass, Aiguillages, Dés, Apprends les Maths, Répète après
  moi, les jeux d'action, toute la famille Où est… (Trouve l'intrus et Où est-ce ? compris), Opinions, Jeu de l'oie,
  Petits chevaux, Sprint, les jeux libres.

**Ordre du jour du vendredi 4/12/2026 :**
1. **Cartes magiques** : le mainteneur essaie (9 cartes, Avec cœurs : une ou deux mauvaises cartes, puis la manche
   suivante repart avec 3 cœurs), puis commit.
2. **Cœurs rendus à chaque nouvelle manche**, un jeu à la fois, dans cet ordre : Recettes magiques, Bouteille
   (Détruire les cibles), La Fabrique à gâteaux (copier le modèle), Mélanger les couleurs.
3. **Pousser** les commits sur accord du mainteneur et vérifier la CI (relancer un job tombé sur un « 429 »).
4. Noter dans `RETOURS_TESTEUSE.md` (ligne D13) l'extension à tous les jeux, une fois la série finie.
5. À voir ensemble : **D15** (nouveau jeu sur la quantité) ; quels jeux exclus du rejeu pourraient le devenir (sans
   coder pour l'instant).
6. En attente : **D21** (cadres vides en Eval, après le site) ; point 20 des retours précédents.
7. Notes de version, numéro et publication de la **2.0** : seulement au feu vert du mainteneur.

## REPRISE DU JEUDI 3/12/2026 (fin de la séance du mercredi 2/12/2026)

**Méthode inchangée** : un point à la fois ; je code, le mainteneur vérifie, puis commit (sur sa demande) et suite ;
tests locaux ciblés seulement, build complet et all-games en CI. **Toujours répondre en français**, bilans compris.

**Fait le 2/12/2026 : les retours de la réunion du 2/12** (tableau D1 à D21 de `RETOURS_TESTEUSE.md`, chaque point vérifié
par le mainteneur puis commité, sauf D19) :
- D14 : plantage après plusieurs parties (fuite de mémoire du menu), `174a1b17d`.
- D10 Invasion (Biboules violettes et roses), D9 Survivre (tirs visibles sur tous les fonds), D18 dos des cartes
  graphite, D7 La course des grenouilles ! (Biboules volantes qui rebondissent entre elles).
- Gribouille : D2 éponge sur le tableau noir, D3 stylo (ou craie sur le tableau) qui suit le trait, avec ou sans,
  D4 « Annuler » en trait par fixation, D5 l'arc-en-ciel devient une couleur de la palette.
- D1 Où est le drapeau ? : Apprentissage / Entraînement / Maîtrise.
- D6 boutons − et + sur tous les curseurs (menu Échap et réglages).
- D20 menu Échap d'une évaluation : carte « Cette passation » (nom de l'évaluation, mode de passation).
- D16 Pierre papier ciseaux, « Apprendre la règle » : signes de l'ordinateur par paquets de 3 mélangés ; « Toi » et
  « Ordinateur » plus lisibles.
- **Abandonnés ou mis de côté** (décisions du mainteneur) : D11 voix de Dés (synthèse Piper instable sur les mots
  isolés, voix anglaise d'homme surtout), D17 voix de la règle de Pierre papier ciseaux (à reprendre plus tard).
- **D19 J'ai un œuf : codé, NON commité, à vérifier** : seuls les 5 animaux dont on a un cri libre restent (poussin,
  canard, serpent, oiseau, perroquet ; 9 images retirées), chacun pousse son cri (extraits de 2,5 s,
  `outils/ressources/make_egg_cries.py`, `data/egg/CREDITS.txt`, inventaires à jour) ; « Mes images » garde le son
  d'éclosion. À écouter : le poussin a la voix de la poule, le serpent celle d'un serpent à sonnette.
- Vérifié par le mainteneur : Échap sur une vidéo d'évaluation l'arrête, elle reprend à la fermeture du menu.
- **17 commits locaux non poussés** (de `f27a9145f` à `6c0689a18`), plus D19 et ces notes.

**Ordre du jour du jeudi 3/12/2026 :**
1. **D19** : le mainteneur écoute les cris dans J'ai un œuf, puis commit.
2. **Pousser** les commits sur accord du mainteneur et vérifier la CI (relancer un job tombé sur un « 429 »).
3. **D8, la pause du menu Échap** dans tous les jeux, selon le plan de `RETOURS_TESTEUSE.md` (section D8) : base
   commune, puis les boucles `AnimationTimer` (40 jeux), puis les animations JavaFX (24 jeux), essais par groupes dans
   l'ordre du menu, en commençant par La course des grenouilles !.
4. À voir ensemble : **D12 et D13** (Embouteillage : variantes, nombre de fois et Sans fin), **D15** (nouveau jeu sur la
   quantité).
5. En attente : **D21** (cadres vides en Eval, après le site) ; point 20 des retours précédents.
6. Notes de version, numéro et publication de la **2.0** : seulement au feu vert du mainteneur.

## REPRISE DU MARDI 1/12/2026 (fin de la séance du lundi 30/11/2026)

**Méthode inchangée** : un point à la fois ; je code, le mainteneur vérifie, puis commit (sur sa demande) et suite ;
tests locaux ciblés seulement, build complet et all-games en CI. **Toujours répondre en français**, bilans compris.

**Fait le 30/11/2026** (détail dans l'ordre du jour du 30/11 ci-dessous) :
- **Tour de l'application par Claude** (point 1) : constats T1-T12, M1-M4, Q1-Q6, puis décisions du mainteneur A1 à A11,
  toutes faites et validées (tutoiement en Jeux / vouvoiement en Eval, majuscules, unités « (secondes) », opacité en %
  avec un curseur, raccourcis des jeux sur le Bureau, écran de chargement A11 : image de Java puis fenêtre animée, 5 s
  au moins au démarrage, raccourcis compris, nom de l'évaluation et préparation de FFmpeg pendant son chargement…).
- **Point 5, dépendances** : toutes à jour sauf POI (Gradle 9.9.3, Zulu 25.0.5.1 FX, API JavaFX 21.0.13.1…), cache
  Gradle en CI ; poussé `1dcb19e0f`, CI verte.
- **Point 6, commentaires du code** : tous les modules (classes et méthodes publiques, méthodes privées au nom peu
  parlant) ; poussé jusqu'à `538506f50`, **CI verte** (run 46515841877, après deux relances pour des refus « 429 » de
  Maven Central sur le job JDK 25).
- **Point 7, arborescence** : `docs/` (utilisateur, developpeur, suivi, versions), `outils/` (ressources, logo,
  documentation), ancienne copie du site retirée, brouillon 1.12.0 et FAQ de 2020 supprimés, listes des jeux refaites
  par `outils/documentation/make_game_lists.py` (commits `f7187cfce`, `ac8bd2da7`, `8597bb4c5`).
- **Ménage du code** : 10 réglages inutilisés, logo animé et ses 34 images, 5 textes de traduction (commit `b97dc593e`).
- **Les 4 derniers commits ne sont pas poussés** (de `f7187cfce` à `b97dc593e`).
- **Installeur Windows construit en fin de séance depuis `b97dc593e`**, pour le test complet du mainteneur.

**Ordre du jour du mardi 1/12/2026 :**
1. **Le mainteneur teste tout avec l'installeur** (points 2 à 4 de l'ordre du jour du 30/11) : installation réelle,
   raccourcis (Bureau), écran de chargement, choix du mode, profils, menus, réglages, les 59 jeux avec leurs variantes
   (souris et Tobii Eye Tracker 5), menu Échap, statistiques et rejeu, GazePlay Eval (import, passation, Tester une
   évaluation, fichiers de résultats `formatVersion` 2), désinstallation. À regarder en priorité : ce qui a changé le
   30/11 (écran de chargement, textes tu/vous, unités, opacité, raccourcis, réglages retirés : les anciennes clés
   doivent rester dans `GazePlay.properties`).
2. **Noter chaque retour, puis le corriger un par un** (point 8 : je code, le mainteneur vérifie, commit).
3. **Pousser** les commits locaux sur accord du mainteneur, et vérifier la CI (relancer un job tombé sur un « 429 »).
4. Ensuite : **POI 6** (mise à jour à essayer à part, avec un vrai export Excel d'évaluation) ; points en attente 34,
   13, 20, 27, 28 ; 35 et 67 après la réunion.
5. Notes de version, numéro et publication de la **2.0** : seulement au feu vert du mainteneur.

**Retours du test du 1/12/2026** (test complet du mainteneur avec l'installeur, puis en local : **tout est bon**) :
- Passation Eval à la souris (« Tests sons et vidéos ») : fichiers `formatVersion` 2 vérifiés, conformes (temps sur la
  croix, événements, échantillons, cartes de chaleur).
- Réglages « Attendre la fin du son / de la vidéo avant de passer à l'écran suivant » (`EVAL_WAIT_FOR_SOUND_END`,
  `EVAL_WAIT_FOR_VIDEO_END`, désactivés par défaut ; `attendreFinSon`, `attendreFinVideo`, `attente_fin_son`,
  `attente_fin_video` dans les résultats, **Eval `formatVersion` 3**), et aide des évaluations détaillée sur les 4 modes
  de passation, avec un tableau de ce qui change d'un mode à l'autre (aide sur la durée de fixation corrigée : celle des
  réglages ne sert qu'aux boutons Recommencer/Continuer) : codés, testés et commités.
- Fait vérifié : le temps des écrans s'applique dans les 4 modes (déjà le cas dans l'ancienne branche
  `GazePlayLearning`) ; le mainteneur garde ce comportement.
- **POI 6.0.0** (à la place de 5.5.1) : code inchangé ; mêmes dépendances livrées, en versions plus récentes
  (`log4j-api` 2.26.1, alignée sur `log4j-to-slf4j`), aucune obligatoire en plus ; tests d'Eval verts ; vraie passation
  du 1/12 (10 h 48) : `resultats.xlsx` ouvert sans erreur par OpenOffice, XML valides, 3 feuilles avec autant de lignes
  que les `.csv`, accents justes, styles et types de contenu identiques à un fichier écrit par POI 5.
- Points en attente : **13, 27, 28 et 34 réglés** (décisions du mainteneur, rien à coder, voir
  `RETOURS_TESTEUSE.md`) ; **20 reste en attente** ; 35 et 67 après la réunion.

**Bilan du mardi 1/12/2026** :
- Commits du jour : `9872cea67` (attendre la fin du son ou de la vidéo, Eval `formatVersion` 3, aide des modes),
  `18e6bf6bd` (POI 6.0.0), `1a33e4501` (suivi des retours 13, 20, 27, 28, 34). Les 4 commits du 30/11 au soir aussi
  poussés. **Tout est poussé jusqu'à `1a33e4501`, aucun commit local.**
- CI : run 46619245360 (push de `9872cea67`) verte après relance de package-linux (« 429 » du serveur des plugins
  Gradle) et de package-macos (pas de machine disponible en 15 min) ; run 46652058358 (POI 6 et suivi) **verte du
  premier coup**, tous les jobs.
- Questions d'information du mainteneur, **rien de décidé ni de codé** :
  - *Installeur Linux et macOS* : possible avec `jpackage` (JDK 25), sur le runner de chaque système en CI. Linux :
    `.deb` (Ubuntu, Debian), `.rpm` ou AppImage, en gardant le `.tar.gz`. macOS : `.dmg` (un par processeur), mais sans
    compte développeur Apple ni notarisation, macOS bloque l'application téléchargée (« Ouvrir quand même » dans
    Réglages système), comme déjà le `.tar.gz`. À vérifier : la JVM de chaque partie avec la disposition de `jpackage`
    (`lib/runtime`, `lib/app`).
  - *Tobii Eye Tracker 5 sous Linux* : le jar `TobiiStreamEngineForJava-5.0` contient déjà les bibliothèques Linux x64
    (`libtobii_jni_stream_engine.so`, `libtobii_stream_engine.so`) ; le blocage est côté Tobii (hypothèse forte : pas de
    service Linux pour l'Eye Tracker 5, pas de Tobii Experience pour le calibrage). Si on veut trancher : essai sans
    code (appareil branché sur un PC Linux, mode « Tobii seul », lire `gazeplay.log`), et question au support Tobii.
- Restent : 20, puis 35 et 67 après la réunion avec la testeuse ; notes de version, numéro et publication de la 2.0 au
  feu vert du mainteneur. **Suite : le mainteneur dit ce qu'on fait ensuite.**
- **2/12/2026** : **35 et 67 réglés** (décisions du mainteneur, rien à coder : Où est… garde son délai, réglable ;
  Fleur des nombres sans nouvelle variante). Notes de compilation retirées (`BackgroundMusicManager`, `IGameVariant`),
  section « Construire l'installeur Windows » et versions à jour dans `README.md` et `README-FR.md`, installeur
  construit pour essai (musique de Tir dans le menu à vérifier). **Seul retour en attente : 20** (réunion avec Amélie).

## REPRISE DU LUNDI 30/11/2026 (fin de la séance du vendredi 27/11/2026)

**Méthode inchangée** : un point à la fois ; je code, le mainteneur vérifie, puis commit et suite ; tests locaux ciblés
seulement, build complet et all-games en CI. **Toujours répondre en français**, bilans compris.

**Fait le 27/11/2026** (chaque point validé par le mainteneur, commité et poussé jusqu'à `6572c7c7e`, **CI verte**, run
46015979848 ; détail par point dans `docs/suivi/RETOURS_TESTEUSE.md`) :
- **Piano** : 40 (pastilles des touches noires), 38 (début de la chanson ou chanson entière), 39 (la personne choisit
  la chanson, ou au hasard), 41 (l'image de la chanson se balance pendant la récompense).
- **50** (Bulles) : images décodées une seule fois ; même outil partagé pour les images de l'utilisateur dans tous les
  jeux (`UserImagesCache`, gazeplay-games-commons).
- **54** (Course du regard) : étoiles à attraper, voitures évitées récompensées, niveau Très facile.
- **Jeu de l'oie** : 65 (règles adoucies, dés aidés), 64 (gros pions, halo du tour, plateau des règles simples), 66
  (choix de la Biboule, pion plus lent, points des dés remplis) ; changements notés dans le guide ; vignette refaite.
- **69** (Morpion) : récompense à chaque partie gagnée par une personne (`Celebration`, composant commun).
- **80** (J'ai un Biboule !) : sons, 4 plats et 3 jouets au choix. **81** (devenu « Les cris des animaux ») : sons plus
  typiques, savane et mer refaites (le commit `1b38da416` était incomplet, complété par `0e0ca27a4`).
- **87** (Eval) : temps passé sur la croix de fixation des transitions, fixable ou non ; `formatVersion` 2 des résultats
  Eval (durée de chaque passage dans `evenements.csv`, total par écran `temps_croix`, pas de nouvelle colonne dans
  `resultats.csv`).
- **88** (écran « Bravo ») : la Biboule d'origine redessinée, lisse, deux fois plus grande (`bravo-1.png`, `bravo-2.png`,
  qui alternent toutes les 2 s ; `make_bravo_images.py`), corps avec le relief de l'original, nervures attachées ; le GIF
  est gardé, non livré, dans `outils/ressources/biboule-originale/autres`. **Essai écarté** : cette forme pour les Biboules
  des jeux (en couleurs, ailes redressées) ; le mainteneur préfère les Biboules d'avant dans les jeux.
- Correction de traduction (CI rouge) : pas de virgule dans « Joueur {0} : choisis ta Biboule ».
- CI : deux échecs du job JDK 25 pour un refus de Maven Central (« 429 Too Many Requests ») avant la compilation, verts
  à la relance ; un cache des dépendances Gradle en CI est possible, sur accord du mainteneur.
- Installeur Windows construit à la demande en fin de séance (non publié).

**Ordre du jour du lundi 30/11/2026 : tour complet de l'application avant le passage à la 2.0.** Tout vérifier, écran
par écran, avec le mainteneur :
1. Lancement, choix du mode (Jeux / Évaluations), profils, menus, réglages (toutes les sections, thèmes, boutons),
   menu Échap des parties, écran des statistiques (simple, avancé, zones d'intérêt, parcours du regard), rejeu.
2. Les 61 entrées du catalogue, chacune avec ses variantes (dont Mes images, Avec / Sans cœurs, Sans fin), en souris et
   avec le Tobii Eye Tracker 5.
3. GazePlay Eval : import d'une évaluation, passation complète, Tester une évaluation, fichiers de résultats
   (`formatVersion` 2), aide et pages d'explication.
4. Installeur Windows : installation réelle, raccourcis, désinstallation.
5. **Dépendances** (demande du mainteneur du 30/11) : vérifier chacune (`gradle/libs.versions.toml`, plugins Gradle,
   actions de la CI, JRE embarqué) et noter les mises à jour disponibles ; les appliquer une par une, sur accord
   (Gradle reste en 9.x, l'API JavaFX en 21 tant qu'il n'y a pas de Monocle plus récent).
6. **Commentaires du code** (demande du mainteneur du 30/11) : vérifier que les fonctions ont un commentaire
   (Javadoc des classes et méthodes publiques au moins) ; faire l'état des lieux par module, puis compléter.
   **Fait le 30/11/2026** (règle validée : toutes les classes et méthodes publiques, une ligne suffit pour un
   accesseur ; les méthodes privées seulement quand leur nom ne dit pas ce qu'elles font ; en anglais, comme le code) :
   commits de `140734f87` (gaze, commons) à `01a2c5ac1` (results), un par module et un par groupe de jeux pour
   `gazeplay-games` (230 déclarations publiques, 650 méthodes privées ou de paquet). Rien que des lignes ajoutées ;
   compilation et Javadoc sans erreur à chaque commit. Chaque texte qui décrit un comportement a été relu dans le
   code ; les accesseurs et méthodes d'un mot évident (`getRing`, `clamp`…) restent sans commentaire.
7. **Arborescence du projet** (demande du mainteneur du 30/11) : revoir que chaque fichier est au bon endroit
   (racine du dépôt, documents `.md`, scripts `gradle/`, ressources, paquets Java des modules) ; proposer les
   déplacements avant de les faire.
   **Fait le 30/11/2026** (proposition validée par le mainteneur : `docs/` retiré, noms en français, `.pyc` retiré) :
   arborescence décrite dans `CLAUDE.md` ; déplacements par `git mv` (historique gardé), puis références corrigées
   (liens Markdown recalculés depuis le nouvel emplacement de chaque document, chemins depuis la racine ailleurs :
   licence, CREDITS, inventaires, commentaires). Compilation de tous les modules et de leurs tests sans erreur.
   Ensuite (décision du mainteneur) : brouillon `GazePlay-1.12.0.md` et FAQ de 2020 supprimés ; les deux listes des
   jeux (`docs/utilisateur/JEUX-FR.md`, `GAMES-EN.md`), qui montraient des jeux retirés ou devenus des variantes, sont
   refaites par `outils/documentation/make_game_lists.py` d'après le code : catalogue (59 jeux, plus GazePlay Eval à
   part), noms traduits, paragraphe « Le principe » de l'aide de chaque jeu, miniature. À relancer après un changement
   des jeux. Plus aucun lien cassé dans la documentation.
   **Ménage du code (30/11/2026, demande du mainteneur)**, ce que le tour avait trouvé d'inutilisé :
   - 10 réglages lus par aucun code (anciennes options d'Eval `TRANSITION_TIME`, `QUESTION_TIME_ENABLED`,
     `QUESTION_TIME`, `COLUMNAR_IMAGES_ENABLED`, `SOUND_ENABLED`, `FEEDBACK` ; `WHERE_IS_IT_DIR` ; fenêtre des
     nouveautés `DISPLAY_NEWS_FORCED`, `LATEST_NEWS_POPUP_LAST_SHOWN_TIME` ; `COLORS_DEFAULT_IMAGE`) retirés de
     `Configuration` avec l'énumération `Feedback`. Leurs clés restent dans `GazePlay.properties` : l'enregistrement
     écrit tout ce qui a été lu (`applicationConfig`), vérifié par `ConfigurationTest.shouldStoreTheApplicationConfig`.
   - Logo animé de l'ancien écran d'accueil (`GazePlayAnimatedLogo`, `LogoFactory.createLogoAnimated` et
     `stopAnimation`) et ses 34 images (`GazePlayLetters/`, libres, retirées de l'inventaire) ; `make_logo.py` ne
     fabrique plus que le logo du menu.
   - 5 textes de traduction utilisés par aucun code : 3 vouvoyés (`closeWindowToContinueToGazePlay Learning`,
     `imgLoadChooserTitle`, `confirmBWText`) et les 2 autres du passage en noir et blanc (`confirmBWTitle`,
     `confirmBWHeader`).
   Tests ciblés (configuration, traductions, logo, profils, menus, Coloriage) au vert.
8. Noter chaque problème trouvé, puis les corriger un par un (même méthode).
9. En attente (inchangé) : 34, 13, 20, 27, 28 ; 35 et 67 après la réunion. Notes de version 2.0, numéro et publication
   au feu vert du mainteneur seulement.

### Tour de l'application du 30/11/2026 : constats de Claude (point 1)

Fait sur les captures de `MenuScreenshots` (`./gradlew :gazeplay-core:menuScreenshots -Plabel=tour-30-11`, dossier
`gazeplay-core/build/menu-screenshots/tour-30-11`, clair et sombre, 800, 1 366 et 1 920 px) et dans le code. Les parties
elles-mêmes ne sont pas couvertes (pas d'outil de captures des jeux). À mettre en commun avec les retours du mainteneur ;
rien n'est corrigé.

**Textes et cohérence**
- T1. Tutoiement et vouvoiement mélangés dans les menus : « Choisissez une variante », « Choisissez un profil », mais
  « Choisis un Où est-ce ? », « Clique sur une case », « Phrase (si tu veux) » (éditeur d'« Où est-ce ? ») et « ajoute
  des images pour jouer cette variante » (fenêtre Mes images). Les aides des jeux tutoient (elles s'adressent au joueur).
- T2. « Multimedia » sans accent (catégorie du menu) : « Multimédia ».
- T3. Majuscules à l'anglaise : « Utilisateur par Défaut », « Paramètres de la Carte de Chaleur », « Paramètres des Zones
  d'Intérêt (AOI) », « Plus de Paramètres de Statistiques », « Désactiver la Séquence de fixation », Ninja « Haut Gauche –
  Bas Droite ».
- T4. Ninja : « Haut Gauche – Bas Droite » (tiret demi-cadratin) et « Haut Droite - Bas Gauche » (trait d'union).
- T5. « Générer le raccourcis » : « le raccourci ». Bouton « Ok » du nouveau profil : « OK » (comme ailleurs).
- T6. Profils : la page dit « profil » (« Choisissez un profil »), les cartes et fenêtres « utilisateur » (« Ajouter un
  nouvel utilisateur », « Nouvel utilisateur », « supprimer cet utilisateur »). Placeholder « Entrer un nom » (infinitif)
  à côté de « Choisissez une image » (impératif).
- T7. Titre de l'aide de la Course des grenouilles : « La course des grenouilles! » sans espace avant « ! » (« Ninja ! »
  en a une).
- T8. Boutons en minuscule : « voir dossier » (Dossiers, Statistiques) à côté de « Réinitialiser », « Images… ».
- T9. Unités : « Durée d'affichage des questions » sans unité, « Délai … (s) », « Durée de la fixation (secondes) ».
  Opacité de la carte de chaleur affichée « 0.7 » (point, pas virgule).
- T10. Interrupteurs tantôt positifs, tantôt négatifs dans Statistiques : « Désactiver la carte de chaleur », « Désactiver
  la Séquence de fixation », mais « Activer les zones d'intérêt », « Activer l'enregistrement vidéo ».
- T11. Apostrophes droites (« l'évaluation ») et typographiques (« Pas encore d’image ») mélangées.
- T12. Coloriage est la seule carte du menu avec une description (« Coloriez des images ! »).

**Mise en page**
- M1. 800 × 600 (plus petite taille prise en charge) : le lecteur de musique couvre la liste des jeux, une seule carte
  visible.
- M2. Réglages, Langue : « Créer des raccourcis vers les jeux » n'a rien à faire dans la section Langue (Jeux ou
  Dossiers) ; menu « Sélectionner u… » coupé ; chemin du dossier des raccourcis coupé par le début.
- M3. Couleurs de la carte de chaleur : listes de couleurs coupées (« … »), boutons « + » et « - » minuscules ; à
  800 px, « Réinitialiser » devient « … ».
- M4. Menu des jeux en vertical : le cœur des favoris recouvre le coin de la vignette (texte du jeu dessous).

**Questions**
- Q1. Le petit point en bas à droite des cartes de jeux (vert ou gris) : que signifie-t-il ? Aucune légende.
- Q2. Statistiques : « Temps de jeu actif » (3 min 42 s) et « Temps effectif de jeu » (3 min 04 s) côte à côte, deux
  noms proches pour deux valeurs différentes.
- Q3. Version affichée « GazePlay Learning 1.11.10 » : à changer au passage à la 2.0 (feu vert du mainteneur).
- Q4. Le titre de la musique s'affiche avec son nom de fichier (« songidea(copycat)_0 »).
- Q5. Mode Évaluations : la fenêtre « Choisissez l'évaluation » vide et la section Évaluations des réglages disent
  « Aucune évaluation importée » sans dire comment importer (seulement la carte du menu ; `CLAUDE.md` parle aussi d'un
  import depuis les réglages, qui n'existe plus).
- Q6. Fenêtre « Nouvel utilisateur » : le bouton « Réinitialiser » (de l'image) n'est pas clair à côté de « Choisissez une
  image ».

**Décisions du mainteneur du 30/11/2026 sur ces constats** (à faire un par un, chacun vérifié puis commité) :
- A1. **Fait** (`d4a746dd9`). Opacité de la carte de chaleur : curseur en pourcentages (comme la taille et l'épaisseur) ; le fichier garde
  `HEATMAP_OPACITY=0.7`.
- A2. **Fait** (section Jeux ; sans choix de variante : le raccourci ouvre la fenêtre des variantes ; nom « GazePlay -
  jeu », icône de l'application, message sous le bouton ; vérifié par le mainteneur avec l'installeur). « Créer des
  raccourcis vers les jeux » : rangé dans la bonne section, texte non coupé, bouton « Créer le
  raccourci », Bureau par défaut (trouvé par Windows : il peut être dans OneDrive).
- A3. **Fait** (textes communs : version « @vous » choisie selon le mode, `Translator.setFormalAddress`). Tutoiement dans la partie Games, vouvoiement dans la partie Eval ; l'écran du choix du mode vouvoie ; les écrans
  communs (profils, réglages) suivent le mode choisi.
- A4. **Fait** (26 textes ; « Saut de Biboule », ex-Biboule Jump ; « Gobelets passe-passe » ; colonne anglaise inchangée). Une seule majuscule, en début de libellé, partout dans l'application.
- A5. **Fait** (plus les descriptions d'Apprends les maths : espace avant « ! »). « Multimédia » ; « Choisissez un profil utilisateur » (cartes et fenêtres gardent « utilisateur ») ; « Voir
  dossier » ; « La course des grenouilles ! ».
- A6. **Fait**. Unités de temps des réglages : « (secondes) » partout (« (s) » d'abord, puis « (secondes) », plus parlant : décision du
  mainteneur du 30/11).
- A7. **Fait** (couleur seule sans son nom, « + » et « − » plus gros, passage à la ligne sur petit écran). Couleurs de la carte de chaleur : listes non coupées.
- A8. **Fait** (fenêtre `data/help/replay-*.txt`, choix du fichier dans le dossier des parties du profil). Points des cartes du menu : vert si le jeu se rejoue, rouge sinon, avec une info-bulle ; le bouton Rejouer du menu
  ouvre d'abord une fenêtre qui explique le mode Rejouer, puis le choix du fichier.
- A9. **Fait** (anglais : « Game duration », « Time spent searching »). Écran des statistiques : « Durée de la partie » (ancien « Temps de jeu actif ») et « Temps passé à chercher »
  (ancien « Temps effectif de jeu »), aide comprise.
- A10. **Fait** (« Copycat – syncopika » pour la musique livrée, « titre – artiste » mis à jour quand le fichier est lu). Lecteur de musique : le vrai titre de la musique.
- A11. **Fait** (vérifié par le mainteneur avec l'installeur) : image fixe de Java (`splash.png`, `make_splash.py`)
  remplacée dès que JavaFX tourne par la même fenêtre animée (`SplashView`, `BibouleDots` ; l'image animée de Java
  ramait), au moins 5 s au démarrage et à l'ouverture d'un raccourci de jeu (`StartupSplash`) ; écran du menu au
  lancement d'une partie refait (`LoadingContext` : nom du jeu ou de l'évaluation, « Chargement du jeu… » ou « de
  l'évaluation… ») ; retour au menu dès la fin de la partie (plus d'attente des 6 s après Alt+F4) ; formulaire d'Eval
  affiché sans attendre FFmpeg (chargé pendant la saisie, « Préparation des vidéos… » s'il ne l'est pas encore) ;
  parties lancées depuis `gradlew run` : JavaFX transmis en module (elles s'arrêtaient sans message). Pas sur macOS
  (écran de Java et JavaFX mal assortis, non essayé). Écran de chargement au lancement (demande du mainteneur du 30/11/2026 : l'application met du temps à
  s'afficher, on croit que rien ne s'est passé) : écran de démarrage de Java (`-splash:`, affiché avant notre code,
  GIF animé possible, fermé à l'affichage du menu), à ajouter à tous les lancements (installeur, `.bat`, raccourcis
  des jeux, autres systèmes). Animation sans pourcentage recommandée (une barre qui avance doit dire vrai). **Maquette
  d'abord.** À décider : le même écran au lancement de chaque partie (« Chargement du jeu… ») ? Mesurer avant les
  temps réels dans `gazeplay.log` (démarrage de l'application, d'une partie). Même attente constatée par le mainteneur
  entre « Lancer une évaluation » et l'affichage du formulaire du participant (même cause supposée : la JVM de la
  partie démarre ; à mesurer aussi, avec la lecture de l'évaluation).
  **30/11 après-midi** : mesures sur le PC du mainteneur (application installée, Windows déjà chargé, 3 essais
  chacun, du lancement de `javaw` à la fenêtre titrée) : menu 1,74 à 1,84 s, partie de Memory 2,03 à 2,23 s
  (dont environ 1,5 s de notre code d'après `gazeplay.log`) ; démarrage à froid (après un redémarrage) non mesuré.
  **Décision du mainteneur : au moins 5 s d'écran de chargement**, obligatoires. Maquette (4 écrans : barre qui va et
  vient, Biboule qui saute, trois points, version d'une partie) : https://claude.ai/artifact/FrRyAd6LQRvt9vnqA4yorJ
  Choix du mainteneur : **E, mélange de B et C** (la Biboule saute d'un point à l'autre, chaque point s'allume quand
  elle s'y pose, « Chargement en cours… ») ; **5 s minimum au démarrage seulement**, l'ouverture d'un raccourci de jeu
  comprise ; au lancement d'une partie depuis le menu, l'écran D (nom du jeu, « Chargement du jeu… ») le temps du
  chargement seulement. Maquette E à valider avant de coder.
- Gardés tels quels : les interrupteurs (sens et libellés), la vidéo éteinte par défaut, l'import des évaluations
  depuis le menu seulement ; 800 × 600 : issue #1743 ; numéro 2.0 à la toute fin.

### Dépendances : inventaire du 30/11/2026 (point 5 de l'ordre du jour)

Versions comparées aux dernières versions stables publiées (Maven Central, portail des plugins Gradle, services.gradle.org,
API d'Azul, releases GitHub), le 30/11/2026 vers 17 h. **Mises à jour faites le 30/11 au soir** (décision du mainteneur : tout sauf POI 6, à essayer à part avec l'export Excel d'Eval) : JRE Zulu 25.0.5.1 (JavaFX 25.0.5, sommes d'Azul vérifiées au téléchargement), Gradle 9.9.3 (somme et jar du wrapper officiels), logback, Gson, Guava, Mockito, JaCoCo, JavaFX 21.0.13.1, plugins lombok, license-report et spotbugs, free-disk-space sur la v2.0.0 ; cache des dépendances Gradle dans la CI (refus « 429 » de Maven Central).

| Élément | Utilisé | Dernière | Nature |
|---|---|---|---|
| JRE livré (Zulu FX) | 25.0.4.1 | 25.0.5.1 | mise à jour trimestrielle (correctifs de sécurité) |
| Gradle | 9.8.2 | 9.9.3 | version mineure de la 9 (pas de 10 : décision du mainteneur) |
| Apache POI (XLSX d'Eval) | 5.5.1 | 6.0.0 | **version majeure** : changements possibles, à essayer à part ; **faite le 1/12/2026** (voir les retours du 1/12) |
| logback-classic | 1.6.5 | 1.6.8 | correctifs |
| Gson | 2.14.0 | 2.15.0 | mineure |
| Guava | 33.7.2-jre | 33.8.0-jre | mineure |
| Mockito (tests) | 5.24.0 | 5.25.0 | mineure |
| JaCoCo | 0.8.15 | 0.8.16 | correctifs |
| JavaFX (API de compilation, branche 21) | 21.0.13 | 21.0.13.1 | correctif |
| Plugin lombok (freefair) | 9.8.2 | 9.8.3 | correctifs |
| Plugin license-report | 3.1.4 | 3.1.5 | correctifs |
| Plugin spotbugs | 6.5.13 | 6.5.15 | correctifs |
| actions/setup-java | v6 | v6.3.0 | déjà suivie par l'étiquette v6 |
| actions checkout, upload/download-artifact | v7, v7, v8 | v7.0.1, v7.0.2, v8.0.2 | déjà suivies par leur étiquette |
| jlumbroso/free-disk-space | commit du 17/09/2026 | v2.0.0 (même jour) | épinglée sur un commit de documentation après v2.0.0 : à repointer sur v2.0.0 |

À jour : SLF4J 2.0.20, sysout-over-slf4j 1.0.2, commons-io 2.22.0, picocli 4.7.7, org.json 20260814, everit-json-schema
1.14.6, mslinks 1.0.6.2, log4j-to-slf4j 2.26.1, JAVE 4.2.0, JavaCV et JavaCPP 1.5.14, FFmpeg 8.1.2-1.5.14,
video-recorder-core 2.0, JUnit 6.1.3, TestFX 4.0.18, Monocle 21.0.2 (dernière 21), Lombok 1.18.48, SpotBugs 4.10.5,
plugins javafx 0.1.0, release 3.2.0, download 5.7.0, ncipollo/release-action v1.21.0, peter-evans/create-issue-from-file
v6.0.0. Non vérifiable par Maven Central : TobiiStreamEngineForJava 5.0 (JitPack, dépôt GazePlay, version figée).
JavaFX 27.0.1.1 existe, mais l'API reste en 21 tant qu'il n'y a pas de Monocle plus récent (décision déjà prise).

## REPRISE DU VENDREDI 27/11/2026 (fin de la séance du jeudi 26/11/2026)

**Méthode inchangée** : un point à la fois ; je code, le mainteneur vérifie, puis commit et suite ; tests locaux ciblés
seulement, build complet et all-games en CI. **Toujours répondre en français**, bilans compris.

**Fait le 26/11/2026** (chaque point validé par le mainteneur, commité et poussé jusqu'à `4862d1cb4`, **CI verte**, run
45834814443 ; détail par point dans `docs/suivi/RETOURS_TESTEUSE.md`, section « Faits le 26/11/2026 ») :
- **Changements moyens tous faits**, sauf 35 et 67 : 45 à 48 (Gribouille : corbeille avec confirmation, gomme et brosse
  sous le regard, points de la couleur choisie, trait par fixation), 36 (Où est… : exemple à droite de la consigne),
  43 (Gobelets), 49 et 51 (Bulles : 3 niveaux, flèche), 52 (Biboule Jump), 53 (Diviseur : prairie), 55 (Course des
  grenouilles : plus rapides, fixation), 59 à 61 (Dés), 63 (Embouteillage très facile), 68 (Fleur des nombres),
  71 (Pierre papier ciseaux : flèche « Manche suivante »), 74 et 75 (Coloriage : dessin gardé dans Mes dessins, boutons
  à cacher), 76 et 77 (Petits chevaux : dé aidé après 3 échecs), 83 (Cartes à gratter : la pièce glisse au lieu de se
  téléporter).
- Demandes du mainteneur : menu principal (recherche gardée après une partie, croix pour l'effacer, plus de nombre de
  variantes en bas).
- **35 et 67 : à débattre à la prochaine réunion.** Palette du Coloriage dans Gribouille : abandonnée.
- CI rouge en cours de journée : SpotBugs (corrigé, `e7e60b5c0`), puis un test de Quatre en ligne cassé par la minuterie
  du message « Dessin gardé » du Coloriage, qui survivait au jeu (corrigé avec celle d'« Où est… », `4862d1cb4`) :
  **toute minuterie d'un jeu s'arrête dans `dispose`**.
- **Piano (38 à 41) : maquette validée par le mainteneur** (page Design « Piano — maquettes (points 38 à 41) »,
  https://claude.ai/artifact/Na7MEc8gm41QuxMrVVPHzC), décisions dans `docs/suivi/RETOURS_TESTEUSE.md`. Rien n'est codé.
- Installeur Windows construit à la demande depuis `4862d1cb4` (non publié).

**Ordre du jour du vendredi 27/11/2026** :
1. **Piano, d'après la maquette, un point à la fois** (chacun essayé par le mainteneur, puis commit) :
   - 40. pastilles moitié-moitié sur les touches noires ;
   - 38. interrupteur « Début de la chanson / Chanson entière » (débuts : 11, 14, 15 et 6 notes ; récompense : la
     chanson entière rejouée) ;
   - 39. interrupteur « La personne choisit / Au hasard » et écran « Choisis ta chanson » (5 cartes, anneau au bord) ;
   - 41. image OpenMoji de la chanson qui se balance à chaque note pendant la récompense (crédits, licence, inventaire
     des images à mettre à jour) ;
   - garder les anciennes variantes lisibles n'est pas nécessaire (personne n'a la version refaite) ; minuteries
     arrêtées dans `dispose` ; tests de `PianoTest` lancés avec ceux d'un autre jeu.
2. **Gros ajouts suivants** (même méthode : regarder, proposer, maquette si besoin, puis coder) : 50 (Bulles avec de
   grosses images), 54 (Course du regard), Jeu de l'oie (64 à 66), 69 (Morpion, récompense), 80 (J'ai un Biboule !, `Pet`),
   81 (Les bruits de la vie).
3. **En dernier : 87** (Eval, croix de fixation), avec la présentation du format et de son impact avant de coder ;
   **puis 88** (demande du mainteneur du 26/11) : la Biboule de l'écran « Bravo » (`bravo.gif`, GIF à palette) est mal
   détourée et un peu pixelisée, la rendre propre.
4. En attente (inchangé) : 34, 13, 20, 27, 28 (lié au 87) ; 35 et 67 après la réunion. Notes de version 2.0 au feu
   vert du mainteneur seulement.

## REPRISE DU JEUDI 26/11/2026 (fin de la séance du mercredi 25/11/2026)

**Méthode inchangée** : un point à la fois ; je code, le mainteneur vérifie, puis commit et suite ; tests locaux ciblés
seulement, build complet et all-games en CI.

**Fait le 25/11/2026** (chaque point validé par le mainteneur, commité ; détail par point dans `docs/suivi/RETOURS_TESTEUSE.md`) :
- **Recettes magiques (82)** terminé : anneau de fixation au bord des cartes, vignette, inventaire des images
  (`465a7174c`, CI verte). Installeur Windows construit à la demande depuis ce commit (sans le groupe 2).
- **Groupe 2 terminé**, poussé jusqu'à `cf7f61e88`, CI verte (run 45640092343) :
  - 73. Coloriage, « + » : positions fixes des pastilles (le trait de l'anneau dépasse la place de sa pastille ; un
    premier correctif ne suffisait pas, son test n'avait pas les couleurs du style) ;
  - 44. Gribouille : crayon arc-en-ciel pour quitter la gomme ;
  - 42. Identifier les lettres : image entière sans ses marges, cartes carrées, vignette refaite ;
  - 37. Où est la forme : vrai losange (`make_rhombus_image.py`) ;
  - 56. Survivre contre des robots : ils arrivent à 0,7 hauteur d'écran au moins de la Biboule ;
  - 57. Tir devient « Invasion » (nom code `Shooter` gardé) ;
  - 62, 82. Apprends les Maths (`MathDeck`) et Mélanger les couleurs : tirage sans répétition ;
  - 70. Morpion : l'ordinateur moyen oublie de bloquer une fois sur deux (parties simulées : 77, 58, 30 gagnées sur 100
    par un joueur attentif en facile, moyen, difficile ; Quatre en ligne non vérifié) ;
  - 72. Coloriage : niveaux nommés d'après leurs dessins, aide corrigée.
- **Demandes du mainteneur du 25/11** (points 84 à 87) :
  - 84. « Où est l'ovale ? » (`f0ac78095`) ;
  - 85. Recettes magiques : recette visible ou cachée (`830039555`) ;
  - 86 (et 31). « Où est-ce ? » : jeux faits par l'utilisateur dans une fenêtre (`9e465f232`, maquette A choisie sur une
    page Design ; fenêtre « Mes jeux » avec slider, éditeur écran par écran, dossier `ou-est-ce\<nom>\jeu.json`) ;
  - **87 (croix de fixation dans les résultats d'Eval) : à faire en dernier** (décision du mainteneur).
- Les retours de la testeuse sont dans le Google Doc « Retours sur GAZEPLAY » (Drive, partie 1) : y relire sa phrase
  exacte avant de coder un point.

**Ordre du jour du jeudi 26/11/2026** :
1. **CI du push du 25/11 au soir** (84, 85, 86 et ces notes) à vérifier : tests JDK 25 et 26, all-games (« Où est-ce ? »
   s'y lance maintenant sans variante, aucun jeu créé), paquets.
2. **Changements moyens, à décider point par point** (proposé, à confirmer : Gribouille d'abord, ou l'ordre des numéros) :
   - Gribouille : 45 (« + » qui efface tout), 46 (blanc à la place de la gomme), 47 (points d'épaisseur de la couleur
     choisie), 48 (la fixation commence et finit le trait) ; elle propose aussi d'y reprendre la palette du Coloriage ;
   - 35 (Où est… : délai entre la consigne et les réponses), 36 (forme et couleur : consigne avec exemple), 43 (Gobelets),
     49 et 51 (Bulles), 52 (Biboule Jump), 53 (Diviseur), 55 (Grenouilles), 59 à 61 (Dés), 63 (Embouteillage), 67 et 68
     (Fleur des nombres), 71 (Pierre papier ciseaux), 74 et 75 (Coloriage), 76 et 77 (Petits chevaux), 83 (Cartes à
     gratter).
3. **Gros ajouts**, ensuite : Piano (38 à 41), 50 (Bulles avec de grosses images), 54 (Course du regard), Jeu de l'oie
   (64 à 66), 69 (Morpion, récompense), 80 (La maison du chat), 81 (Les bruits de la vie).
4. **En dernier : 87** (Eval, croix de fixation), avec la présentation du format et de son impact avant de coder.
5. En attente (inchangé) : 34, 13, 20, 27, 28 (lié au 87). Notes de version 2.0 au feu vert du mainteneur seulement.

## REPRISE DU MERCREDI 25/11/2026 (fin de la séance du mardi 24/11/2026)

**Méthode inchangée** : un point à la fois ; je code, le mainteneur vérifie, puis commit et suite ; tests locaux ciblés
seulement, build complet et all-games en CI.

**Fait le 24/11/2026, tout commité et poussé** (`718bd2606` à `62ad247de`, CI à vérifier) :
- CI du push du 23/11 : verte sauf `package-macos`, jamais lancé (aucune machine macOS arm64 libre chez GitHub) ;
  relancé par le push du 24/11.
- **Point 29 terminé** : cartes à choisir blanches dans les deux thèmes, aussi dans Identifier les lettres (fond blanc
  sous l'image, carte de la lettre ; cartes pastel de la grille gardées), Fleur des nombres (cartes des cadres et
  valeurs posées, `ValueTarget` sans paramètre de couleur) et Opinions (boutons de réponse). Exclus : La pièce,
  GazePlay Eval, objets sur un décor sans carte.
- **Thèmes refaits (décisions du mainteneur du 24/11)** :
  - 3 thèmes indépendants : celui du **menu** (`DARK_THEME_ENABLED`, bouton soleil/lune des pages du menu), celui des
    **jeux** (`GAME_DARK_THEME_ENABLED`) et celui des **évaluations** (`EVAL_DARK_THEME_ENABLED`) ; et les boutons, clairs
    ou sombres quel que soit le thème : **boutons des jeux** (`DARK_BUTTONS_ENABLED`) et **boutons des évaluations**
    (`EVAL_DARK_BUTTONS_ENABLED`). Tout est clair par défaut. `CssUtil` choisit selon la JVM (menu, jeu, évaluation :
    `CssUtil.Process`), couleurs `-gp-button` et `-gp-button-text` (`GameStyle.BUTTON_STYLE`, `BUTTON_TEXT_STYLE`).
  - Réglages, section Apparence : « Thème des jeux » et « Boutons des jeux » en mode Jeux, « Thème des évaluations » et
    « Boutons des évaluations » en mode Évaluations. **« Couleur de fond » retirée partout** (`BACKGROUND_COLOR` gardée
    dans les fichiers, plus lue) : le fond des parties et des évaluations est celui de leur thème (`-gp-bg`). Une
    évaluation passe donc d'un fond noir par défaut à un fond crème.
  - Boutons sur ces couleurs : `GazeRoundButton` (Coloriage, La maison du chat, Trouve les différences), haut-parleurs
    d'Où est… et d'Identifier les lettres, Fabrique à gâteaux, Mélanger les couleurs, Gribouille (point des épaisseurs
    en couleur de texte du bouton), départs de l'Échelle, flèches du Labyrinthe, « Recommencer » d'Embouteillage,
    « Départ » et « Reprendre » des Aiguillages, boutons de GazePlay Eval (« Commencer », « Recommencer », « Continuer »).
  - **Menu Échap d'un jeu** : lignes « Thème des jeux » (jamais grisée) puis « Boutons des jeux » (grisée sauf dans les
    12 jeux à boutons, `MenuSetting.GAME_BUTTONS`), appliquées en direct, la partie continue. **Rien de plus dans celui
    d'une évaluation** : on change le thème dans les réglages et on relance (pour ne pas perturber les résultats).
  - **Écran des statistiques** (fin d'un jeu ou d'une passation) : soleil/lune du thème des jeux ou des évaluations,
    en direct.
  - Ce qui était calculé en Java d'après le thème suit maintenant le style : cœurs des 10 jeux qui passaient le thème
    (`GameStyle.lives` sans paramètre, couleurs `-gp-life-*`), fond de la zone de jeu, écran de chargement.
  - **Réglages changés dans une partie gardés** : le menu relit `GazePlay.properties` à la fin de la JVM d'une partie
    (`Configuration.reloadFromFile`, `GazePlay.onGameProcessEnded`). Avant, il gardait ses valeurs en mémoire et
    réécrivait tout le fichier à son changement suivant, ce qui effaçait ceux du menu Échap (tous les réglages).
  - Aide « Comprendre les fichiers de résultats » : couleur du fond des cartes de chaleur par écran.
  - Pas de changement de format des résultats : aucun thème n'y est écrit ; seul l'aspect des captures derrière les
    cartes de chaleur d'Eval change.

**Aussi fait le 24/11/2026 (après-midi), tout commité et poussé** :
- Correctif SpotBugs du choix clair/sombre des réglages (`7e856cf4e`, CI verte).
- **Tâches de fin** : tour des retours de la testeuse (`docs/suivi/RETOURS_TESTEUSE.md`, écarts corrigés, `inventaire-sons.csv`
  régénéré) ; Magic Potions : délai seulement au début de chaque nouvelle potion, la première comprise (`85f1b7ec1`) ;
  dossier temporaire nettoyé (21 dossiers de sessions passées, environ 445 Mo ; FFmpeg sera à réextraire du jar JavaCV
  pour retravailler des sons).
- **Restes des thèmes** (`9c56edc45`) : volume de la musique réappliqué au menu en fin de partie ; cartes des grilles
  de GazePlay Eval blanches dans les deux thèmes ; `BACKGROUND_STYLE` retiré (image de la Course toujours opaque).
- **Menu des jeux dans l'ordre alphabétique** des noms affichés, selon la langue (`GameSummaryComparator`, `Collator` :
  accents, ligatures et majuscules ignorés ; les articles comptent) ; plus de priorité ni de regroupement par catégorie
  (les catégories restent des filtres) ; Ninja, Point par point et La tarte à la crème ne sont plus en tête.

**Aussi fait le 24/11/2026 (soir)** : nouveaux retours de la testeuse (Google Doc, sections du 23 et du 24/11, partie
GazePlay Learning) relevés dans `docs/suivi/RETOURS_TESTEUSE.md` (points 33 à 83), puis, validés par le mainteneur :
- **Commités, NON poussés** (`b2c9bf76c` à `1ad767ed0`, 5 commits) :
  - 33. Anneaux à bouts droits (`FixationRing`, `ProgressButton`) : l'anneau ne paraît plein que lorsqu'il l'est ;
  - 58. Dés : le dé 3D dans sa propre sous-scène (`DiceView`), il ne passe plus devant le menu Échap ;
  - 78. Bouteille : « Tout casser » de retour à côté de « Détruire les cibles » ; « Dès qu'on regarde » (par défaut)
    ou « Après une fixation » en « Tout casser » seulement ; la fenêtre des variantes montre la valeur choisie par
    l'utilisateur (`GameVariantDialog.valueToShow`) ;
  - 79. Cartes magiques : 1, 2 ou 3 cartes à trouver (`MagicCardsFind`, 1 par défaut, toujours moins que de cartes) ;
    anneau de la couleur des réglages aussi sur le dos des cartes (Cartes magiques et Memory) avec un fin liseré clair
    seulement quand l'anneau a la couleur principale, celle du dos (`GameStyle.ringOfTheMainColor`). Eval vérifié par
    le mainteneur : rien à changer.
- **Validé, commité le 25/11/2026** : 82. **Magic Potions devient « Recettes magiques »** (nom code `Potions` gardé) : la
  Biboule montre une recette de 2, 3 ou 4 ingrédients en images (boutons principaux, `RecipeSize`) ; l'étagère en
  montre 2 de plus ; un bon ingrédient vole dans le chaudron et est coché dans la bulle (carte vide sur l'étagère) ;
  un mauvais tremble, reste grisé, erreur et cœur perdu (pas d'explosion) ; recette complète : explosion (fusion),
  la Biboule boit la potion et saute de joie. Cœurs avec ou sans ; 3, 5, 10 recettes ou sans fin. Pas de voix.
  12 ingrédients OpenMoji (`outils/ressources/make_magicrecipes_images.py`, `data/potions/images/ingredients`), bulle
  redessinée sans flacon (`make_potions_images.py`), `PotionMix` et `PotionsLevel` supprimés, catégorie Sélection
  seulement, aides, traductions (nom en anglais et en français seulement), licence. 11 tests, SpotBugs vert.
- 34 (catégories par compétence et difficulté) : mis de côté (« à débattre »).

**Ordre du jour du mercredi 25/11/2026** :
1. **FAIT le 25/11 (validé, commité)** : **Recettes magiques, fixation** (demande du mainteneur du 24/11 au soir) : les ingrédients sont des cartes, donc
   l'anneau qui fait le tour du bord de la carte (comme Memory et Cartes magiques : `GameStyle.clockwiseRing`,
   `fillRing`, `RingThickness`, couleur `-gp-ring`) à la place de l'anneau rond (`FixationRing`). Essai du mainteneur,
   puis **commit du jeu** (tout le point 82), avec la vignette du menu refaite (`potions.jpg` montre l'ancien jeu) et
   les 12 ingrédients et la nouvelle bulle dans l'inventaire des images (`inventaire-images.csv`,
   `docs/suivi/INVENTAIRE_IMAGES.md`).
2. **Pousser** (sur accord) les commits du 24/11 au soir et Recettes magiques ; vérifier la CI (tests JDK 25 et 26,
   all-games, paquets dont macOS ; le push du 24/11 après-midi, `35f4aaee3`, à vérifier aussi).
3. **Groupe 2, corrections courtes** (`docs/suivi/RETOURS_TESTEUSE.md`) : 73 (Coloriage, couleurs du « + »), 44 (Gribouille,
   quitter la gomme arc-en-ciel), 42 (Identifier les lettres, taille des images), 37 (losange), 56 (Survivre : robots
   loin du Biboule), 57 (Tir : nom « Invasion »), 62 et 82 (tirage sans répétition : Apprends les Maths, Mélanger les
   couleurs), 70 (Morpion : niveaux inversés), 72 (Coloriage : même palette).
   **Groupe 2 TERMINÉ le 25/11** : 73, 44, 42, 37, 56, 57, 62 et 82, 70, 72, tous validés et commités.
   **Nouvelles demandes du mainteneur (25/11)** : 84 (« ovale »), 85 (Recettes magiques : recette cachée), 86 (Où est-ce ? :
   fenêtre pour faire le dossier), 87 (Eval : croix de fixation dans les résultats), voir `docs/suivi/RETOURS_TESTEUSE.md`.
   **Faits le 25/11** : 84, 85, 86 (commités). **87 : à faire en dernier** (décision du mainteneur).
4. Ensuite, à décider point par point (classement proposé, à confirmer) :
   - changements moyens : 35, 36, 43, 45 à 48, 49, 51, 52, 53, 55, 59 à 61, 63, 67, 68, 71, 74 à 77, 83 ;
   - gros ajouts : Piano (38 à 41), 50, 54, Jeu de l'oie (64 à 66), 69, 80, 81.
5. En attente (inchangé) : 34, 13 (débit de la voix), 20 (réaction aux erreurs : réunion avec Amélie), 27
   (reformulations), 28 (croix d'Eval), 31 (Où est-ce ?). Notes de version 2.0 au feu vert du mainteneur seulement.

## REPRISE DU MARDI 24/11/2026 (fin de la séance du lundi 23/11/2026)

**Méthode inchangée** : un point à la fois, dans l'ordre des numéros ; je code, le mainteneur vérifie, puis commit et
suite ; titre du point en cours dans chaque message ; tests locaux ciblés seulement, build complet et all-games en CI.

**Fait le 23/11/2026** (chaque étape validée par le mainteneur) :
- CI du push du 20/11 vérifiée, verte. Points 14 à 19 et 22 faits, **poussés** jusqu'à `976fa2aa7` (CI run
  45184197472, verte après relance d'un échec Maven 429 de SpotBugs).
- **Commités, NON poussés (10 commits, `0b7f43927` à `8903e6a9b`)** :
  - 23. Fabrique à gâteaux, bouton « Annuler » jusqu'au début du gâteau (`0b7f43927`) ;
  - 24. « Normal » devient « Moyen » / « Medium », « Plateau classique » aux Petits chevaux ; les autres mots
    (Classique, Standard) gardés (`adabe1b69`) ;
  - 25. Blocs, image réussie à 90 % des blocs (arrondi au-dessus : tous les blocs en 3 × 3, gardé), les restants
    disparaissent seuls (`8083aabcb`) ;
  - 26. 209 photos d'Où est le son ? et d'Où est l'animal ? revues : 17 remplacées (musiciens, flûte de Pan, cerfs,
    chienne qui allaite, poisson mort, vautours, chat et lézard, plaque) et 25 ajoutées (`153d11a21`) ;
  - 27. aide Eval « Comprendre les fichiers de résultats » en tableaux, avec exemples ; `HelpDialog` lit `## `,
    `| nom | sens` et `> ` (`6091c97b6`) ; reformulations toujours en attente ;
  - 29. (en cours) carte à choisir blanche dans les deux thèmes (`GameStyle.pictureCard`, `PICTURE_BACKGROUND`,
    `CARD_TEXT` = texte du thème clair `#2B2118`), choisie sur toute sa surface : Memory, images, lettres et chiffres
    (`a9ab50a15`), Cartes magiques (`e8472447c`), famille Où est… (`87fa9ba20`), Opinions (`18eadf455`), Blocs
    (`8903e6a9b`).
- Remarque du mainteneur sur le fond de l'écran en thème sombre : **rien à faire**, le réglage « Couleur de fond » des
  réglages du menu principal le règle déjà (son réglage à lui est blanc).

**Ordre du jour du mardi 24/11/2026** :
1. Demander au mainteneur s'il faut pousser les 10 commits du 23/11, puis vérifier la CI (tests JDK 25 et 26,
   all-games, paquets).
2. **Point 29, suite** :
   - **Identifier les lettres** (`literacy/Letters.java`) : fond blanc sous l'image placée sous la grille
     (`showPicture`, aujourd'hui sans fond dessous) ; cartes de lettres (`letterCard`, `-gp-surface`) et disque du
     haut (`disc`) à passer en carte blanche, texte `GameStyle.CARD_TEXT`, choisies sur toute leur surface ;
   - puis relever, jeu par jeu, **les autres cartes à lettre, chiffre ou mot à choisir** posées sur `-gp-surface` ou
     `targetCard` (piste : chercher `-gp-surface` et `targetCard` dans `gazeplay-games`, garder seulement les cartes
     qu'on choisit), montrer la liste au mainteneur avant de coder ;
   - exclus (décision du mainteneur) : La pièce, GazePlay Eval, objets posés sur un décor sans carte ; déjà blancs :
     Cartes à gratter, modèle du Taquin, Pierre papier ciseaux.
3. **Tâches de fin** (demandes du mainteneur du 23/11) :
   1. refaire le tour de tous les points des retours de la testeuse (sauf ceux en attente) : code, fichiers, crédits,
      inventaires, état noté ici ;
   2. revoir Magic Potions (point 22 : délai à chaque client, sans cas involontaire trouvé, à garder ou retirer) ;
   3. nettoyer le dossier temporaire de la session (téléchargements Commons, `candidats\`, `photos\`, `accordion\`,
      `lion\`, `violin\`, `guitar\`, `elephant\`, `scripts\`, FFmpeg extrait du jar JavaCV, copies de l'inventaire des
      sons), **fichiers nommés seulement, avec leur chemin complet** ; le dossier change avec la session : le relever
      au début de la séance.
4. Puis : liste des jeux du menu dans l'ordre alphabétique ; notes de version 2.0 au feu vert du mainteneur seulement.
5. En attente (inchangé) : 13 (débit de la voix), 20 (réaction aux erreurs : réunion avec Amélie), 27 (reformulations),
   28 (croix d'Eval), 31 (Où est-ce ?).

## REPRISE DU LUNDI 23/11/2026 (fin de la séance du vendredi 20/11/2026)

**Méthode du mainteneur (depuis le 20/11)** : un point à la fois ; je code, il vérifie, puis commit et point suivant ;
redonner à chaque message le titre du point en cours. Tests locaux ciblés seulement ; build complet et all-games en CI.

**Fait le 20/11, tout commité et poussé** (dernier commit `3a47c688c` ; **CI à vérifier lundi matin**) :
- Voix : 944 voix refaites avec Piper (siwis, tom, kristin, norman), textes corrigés, tutoiement (« Trouve l'intrus »,
  « Trouve les différences »), crédits (`data/CREDITS-VOICES.txt`, licence affichée), 1 080 sons tous libres
  (`f54312c83`) ; synthèse embarquée écartée, issue #1742.
- Formats de résultats réduits à v1 et v6 (documentation seulement, `685be448f`, `docs/suivi/MODERNIZATION.md` 2ar).
- Retours de la testeuse : section ci-dessous, puis, chacun validé par le mainteneur :
  1. un dossier par partie pour les résultats (`534e83dbe`) ;
  2. option « Si le regard quitte la cible en mouvement » (`c0145f025`) ;
  3. options du plus facile au plus difficile, le plus facile proposé par défaut, « Sans cœurs » d'abord
     (`569f3bdcf`) ;
  4. Point par point, écart minimum dans les figures Faciles (`fa4b65bdc`) ;
  5. et 6. Trouve les différences, double vérification des différences (`61835d8f0`) ;
  7. Casse-brique, 4 niveaux par la taille des briques (`6c996a5d9`) ;
  8. Aiguillages, bouton « Départ » (`3f7d10f6b`) ; 9. rythme « un train à la fois et pause » (`130566284`) ;
     10. « Reprendre » à côté de l'aiguillage (`7063243e4`) ;
  11. vignettes d'Où est le son ? et d'Où est-ce ? (`8a888d478`) ;
  12. voix et enregistrements au même volume, musiques inchangées (`3a47c688c`).

**Outils sur le PC du mainteneur (dossier `build`, non suivi)** : `build/piper` (Piper et ses voix),
`build/openmoji/618` (127 images OpenMoji des scènes de Trouve les différences), `build/icons` ; FFmpeg à réextraire du
jar JavaCV (`org.bytedeco:ffmpeg:8.1.2-1.5.14`, windows-x86_64) dans le dossier temporaire de la session ; Pillow est
installé dans le Python du système (pas dans `build/piper/venv`).

**Ordre suivi depuis le 23/11/2026 (décision du mainteneur) : l'ordre des numéros** (17, 18, 19, 22, 23, 24, 25,
26, 27, 29 ; 20, 28, 31 et les reformulations du 27 en attente). Faits le 23/11 : CI verte, 14, 15, 16, 17, 18, 19.

**À la fin des points (demande du mainteneur du 23/11/2026)** :
1. refaire le tour de tous les points des retours de la testeuse (sauf ceux en attente) pour vérifier que chacun est
   bien fait (code, fichiers, crédits, inventaires, état noté ici) ;
2. revoir Magic Potions (point 22 : délai à chaque client sans cas involontaire trouvé, à garder ou retirer) ;
3. nettoyer les fichiers temporaires : dossier temporaire de la session (téléchargements Commons, extraits à écouter,
   FFmpeg extrait du jar JavaCV, copies de l'inventaire des sons), en supprimant seulement les fichiers nommés, avec
   leur chemin complet.

**Ordre du jour du lundi 23/11/2026** (écrit le 20/11, remplacé par l'ordre des numéros) :
1. Vérifier la CI du push du 20/11 (tests JDK 25 et 26, all-games, paquets) ; corriger si besoin.
2. Reprendre les retours de la testeuse, dans l'ordre : **14** (compteur = numéro de l'écran en cours), **15** (tirage
   sans répétition), **22** (choisir seulement après avoir quitté puis retrouvé un bouton, + 0,5 s ; liste des jeux à
   montrer au mainteneur), **23** (Fabrique à gâteaux, « Annuler »), **24** (« Normal » → « Moyen » / « Medium »,
   « Plateau classique »), **25** (Blocs, réussite à 90 %), **29** (fond blanc sous les images, carte entière
   sélectionnable, tous les jeux concernés), **27** (mise en page de l'aide Eval sur les fichiers de résultats).
3. Puis la recherche de sons et de photos, avec les écoutes et les choix du mainteneur : **16** (lion), **18**
   (violon), **17**, **19**, **26** (revue de toutes les photos d'Où est le son ? et d'Où est l'animal ? : contenu
   choquant, objet peu reconnaissable, personne reconnaissable) ; relancer `normalize_sounds.py` sur les nouveaux sons
   et `make_whereisit_thumbnails.py` si une photo de la vignette change.
4. En attente : 13 (débit de la voix : écoute des nouvelles voix par la testeuse), 20 (réaction aux erreurs : réunion
   avec Amélie), 27 (reformulations : passages à demander à la testeuse), 28 (croix d'Eval : à voir avec elle), 31
   (Où est-ce ? : à voir avec elle).
5. À la fin : liste des jeux du menu dans l'ordre alphabétique ; puis, au feu vert du mainteneur seulement, les notes
   de version 2.0.

## RETOURS DE LA TESTEUSE (20/11/2026) : DÉCISIONS DU MAINTENEUR (TOUS FAITS SAUF CEUX EN ATTENTE, 24/11)

**Récapitulatif à jour, point par point (décision, fait, refusé, en attente et pourquoi) : `docs/suivi/RETOURS_TESTEUSE.md`.**
Tour de vérification fait le 24/11/2026 : commits, code, crédits, inventaires et aides ; corrigés à cette occasion :
7 aides anglaises qui gardaient l'ancien nom du réglage du délai, la phrase du délai ajoutée aux aides de Coloriage et
de la famille Où est…, le compteur des aides de la famille Où est… (numéro de l'écran en cours, point 14),
`inventaire-sons.csv` régénéré.

Source : le document de retours de la testeuse (non publié), partie GazePlay Learning seulement ; la partie sur le
site de création d'évaluations n'est pas traitée ici. Tests de la testeuse faits **avant le 20/11** : elle a entendu les anciennes voix.
Chaque point a été vérifié dans le code, puis validé un par un par le mainteneur le 20/11/2026.

**Ordre conseillé** : corrections courtes d'abord (3, 14, 15, 24, 25, 4), puis les grosses (1, 2, 7, 8 à 10, 22, 23,
29), la recherche de sons et de photos en dernier (16 à 19, 26 : écoutes et choix du mainteneur).

### À faire

1. **FAIT le 20/11/2026, validé par le mainteneur** (`Stats.getGameFolder`, noms du dossier avec les clés internes de la
   variante, fichiers sans l'heure devant, `@ToString.Exclude` sur le champ : Lombok appelait le getter, qui crée le
   dossier). **Résultats des jeux** : un **dossier par partie**, `statistics\<jeu>\<aaaa-mm-jj>\<hh-mm-ss>_<variante>\` (aujourd'hui
   tous les fichiers du jour sont mélangés dans le dossier du jour) ; le bouton « Résultats » de l'écran des statistiques
   ouvre **le dossier de la partie**. Seul le rangement change, pas le contenu (format v6 inchangé) ; le rejeu doit
   chercher dans les sous-dossiers.
2. **FAIT le 20/11/2026, validé par le mainteneur** (clé `MOVING_FIXATION_KEPT`, `MenuSetting.MOVING_FIXATION`,
   sélecteur à deux pastilles `GameMenuControls.movingFixationChoice` dans le menu Échap et les réglages ; Diviseur :
   progression gardée par cible ; Bulles : animation mise en pause). **Option générale** « **Si le regard quitte la
   cible en mouvement** : la fixation reprend de zéro / la fixation garde
   sa progression » (le mot « mouvement » est important : l'option n'agit que là), dans les réglages du menu principal
   (carte Jeu) et le menu Échap ; **par défaut : reprend de zéro** (règle de base commune à tous les jeux). Progression
   gardée par cible, perdue si la cible disparaît. N'agit que sur **Ninja**, **Bulles**, **La tarte à la crème** (cibles
   qui bougent) et **Diviseur / Lapins**, variantes « Fixation » ; grisée ailleurs (`MenuSetting`). Écartés : Tir (le
   robot regardé s'arrête), Jeu de la taupe. Pas dans GazePlay Eval. Aujourd'hui : `FIXATION_GRACE` 0,3 s puis zéro.
3. **FAIT le 20/11/2026, validé par le mainteneur** : le plus facile à gauche et proposé par défaut (premier choix
   présélectionné par la fenêtre des variantes, décision du mainteneur) ; Tarte à la crème (taille, et « Dès le regard »
   avant « Après une fixation »), Bouteille (taille), Cartes à gratter (grattoir), **cœurs : « Sans cœurs » avant « Avec
   cœurs » dans tous les jeux** (`LivesVariant.options`, `DiceMistakes`, `MathMistakes`) ; les autres jeux étaient déjà
   dans l'ordre. **La tarte à la crème** : tailles rangées **Grande, Moyenne, Petite** (aujourd'hui Petite d'abord). **Vérifier tous
   les jeux** : options rangées du plus facile au plus difficile.
4. **FAIT le 20/11/2026, validé par le mainteneur** (écart minimum 0,185 de la hauteur de la figure, `MIN_EASY_GAP`
   de `make_dottodot_figures.py` et deux tests ; sapin, bateau, poisson et drapeau corrigés). **Point par point** :
   tronc du petit sapin (`DotTree`, Facile) élargi (points 3 à 6 trop proches) ; **écart minimum**
   entre deux points pour toutes les figures Faciles.
5. et 6. **FAITS le 20/11/2026, validés par le mainteneur** (même cause, `make_spotdifferences_images.py` : une
   palette par image, recoloriage invisible sur les objets gris, coins des objets hors des cercles ; corrigé par une
   palette commune par scène, un changement de couleur gardé seulement s'il se voit, des rayons calculés sur le dessin
   et une double vérification dans le script et dans `SpotTheDifferencesTest` ; images OpenMoji retéléchargées dans
   `build/openmoji`). 5. **Trouve les différences** : scène des instruments, deux micros identiques comptés comme une différence ; corriger,
   puis vérifier toutes les scènes : aucune différence déclarée sans changement visible.
6. **Trouve les différences** : différences de couleur visibles mais non déclarées (coquillages sous l'eau, oiseaux) ;
   même couleur dans les deux images hors différences déclarées ; **double vérification pixel par pixel** (toute zone
   qui change est déclarée, toute différence déclarée change), par test ou par le script, pour toutes les scènes.
7. **FAIT le 20/11/2026, validé par le mainteneur** (`CasseBriqueLevel` : grilles 6×1, 8×4, 13×6, 15×8, raquette et
   balle communes ; `CasseBriqueMap.rows(level)` : chaque dessin redessiné par niveau ; briques à toucher deux fois
   retirées). **Casse-brique** : le niveau change **le nombre et la taille des briques** (Découverte 6, Facile environ 32, Moyen
   environ 78, Difficile environ 120), même vitesse lente de balle à tous les niveaux (réglable par « Vitesse des
   éléments »), grande raquette ; **dessins des briques refaits pour chaque niveau**.
8. **FAIT le 20/11/2026, validé par le mainteneur** (bouton rond avec un train, à la place libre la plus proche de la
   colline du tunnel, hors des rails, gares et aiguillages ; plus de compte à rebours ; icône `train_fill1` des
   Material Symbols ajoutée). **Aiguillages**, « Un train à la fois » : le train suivant **attend en gare** et part quand on fixe un bouton
   **« Départ »** à côté de la gare (aujourd'hui `READY` 1 s).
9. **FAIT le 20/11/2026, validé par le mainteneur** (`TrainSwitchesRhythm.ONE_AT_A_TIME_PAUSE`, rythmes décrits par
   « un à la fois » et « pauses » ; proposé par défaut, premier de la liste). **Aiguillages** : 4 rythmes, dans cet ordre : un train à la fois avec pause à chaque aiguillage (nouveau, le plus
   facile), un train à la fois, pause à chaque aiguillage, en continu.
10. **FAIT le 20/11/2026, validé par le mainteneur** (`placeResumeButton` : place libre la plus proche, écart d'au
    moins la taille du bouton ; bouton de 0,8 case). **Aiguillages** : le bouton « Reprendre » apparaît **à côté de l'aiguillage arrêté** (aujourd'hui à droite), sans
    recouvrir de rails, assez écarté pour ne pas être fixé par accident.
11. **FAIT le 20/11/2026, validé par le mainteneur** (`make_whereisit_thumbnails.py` : piano, tambour, trompette,
    harpe sans personne ; ballon, tasse, ours, chaise de La pièce ; les 6 autres vérifiées, inchangées). **Vignettes** :
    Où est le son ? avec des **instruments**, Où est-ce ? avec des **objets du quotidien** (aujourd'hui
    des animaux, comme Où est l'animal ?) ; vérifier les 6 autres vignettes de la famille.
12. **FAIT le 20/11/2026, validé par le mainteneur** (voix au même niveau par `make_voices.py`, gain puis limiteur ;
    enregistrements à −17 LUFS par `normalize_sounds.py` ; oie plus douce, explosion de Magic Potions plus forte ;
    musiques laissées telles quelles, décision du mainteneur). **Volume** : mesurer (LUFS) puis égaliser les voix (`loudnorm` dans `make_voices.py`) et la récompense de la famille
    Où est… (voix bien plus faible que le « biboule ») ; **puis vérifier le volume des sons de tous les jeux**.
14. **FAIT le 23/11/2026, validé par le mainteneur** (`WhereIsIt.currentScreen`, clé `WhereIsItScreen` « Écran » /
    « Screen » à la place de `WhereIsItScreens` ; le compteur garde le numéro de l'écran trouvé jusqu'au suivant, jamais
    au-delà du dernier). **Où est…** et Trouve l'intrus : le compteur affiche **le numéro de l'écran en cours** dès l'arrivée des images
    (aujourd'hui le nombre d'écrans trouvés) ; en Sans fin, « Écran 7 ».
15. **FAIT le 23/11/2026, validé par le mainteneur** (`WhereIsIt.nextWinner` : liste triée puis mélangée par le
    générateur de la partie, le rejeu d'une partie de cette version reste identique ; l'ancien échange de places
    `avoidSameWinnerAsPreviousRound` est retiré ; dans Trouve l'intrus, l'intrus vient de la liste, les autres images
    d'un dossier tiré au hasard ; Mes images comprises). **Où est…** et Trouve l'intrus : **tirage sans répétition** des bonnes réponses (liste mélangée, remélangée une fois
    épuisée, pas de répétition entre deux listes) ; Où est l'animal ? dynamique inchangé.
16. **FAIT le 23/11/2026, candidat 1 choisi et validé par le mainteneur** (*Lion raring-sound1TamilNadu178.ogg*, Wikimedia
    Commons, domaine public : lion mâle d'un zoo, 7,6 premières secondes, deux rugissements ; écartés : *Lionroar.wav*,
    CC BY 4.0, 16 kHz sourd, et *Lion sound effect.wav*, CC0 douteux, compilation de 5 min ; même fichier dans Les sons
    de la vie ; mis à −17 LUFS par `normalize_sounds.py` ; crédits des deux jeux, licence affichée (12 sons Commons) et
    les 2 lignes de `inventaire-sons.csv` ; le reste du CSV, périmé depuis la mise au niveau du 20/11 et au champ
    `trame` instable, n'a pas été régénéré). **Où est le son ?** : nouveau **rugissement de lion** (l'actuel ressemble à un cochon), libre, 2 ou 3 candidats à
    faire écouter ; aussi dans les Sons de la vie s'il y est ; crédits et inventaire.
17. **FAIT le 23/11/2026, validé par le mainteneur** (Où est le son ?, `elephant_2.jpg` : les deux jeunes
    éléphants de Diego Delso remplacés par *Male Bush Elephant Head Trunk Up Kafue*, Timothy A. Gonsalves, CC BY-SA 4.0,
    éléphant seul de face, trompe levée ; crédits, `choices.txt`, inventaire ; la revue de toutes les photos est faite
    avec le point 26). **Photo d'éléphants** à remplacer (accouplement visible) par un éléphant seul ; **revue de toutes les photos** d'Où
    est le son ? et d'Où est l'animal ? (contenu choquant), photos douteuses signalées au mainteneur.
18. **FAIT le 23/11/2026, candidat 2 choisi et validé par le mainteneur** (*Bach Partita 2 - Allemanda - 18-04-2013.ogg*,
    Queen Mary University of London, CC0, 8 premières secondes, −17 LUFS ; écartés : Preludio de Musopen, Gavotte de
    Vicond, Prélude sans interprète nommé ; crédits et inventaire. Autres instruments mesurés (part sous 120 Hz) :
    piano normal, Satie ; flûte, harpe, trompette, accordéon, tambour, triangle sans grave ; la guitare de La
    Sonothèque, que la mesure ne pouvait départager (une guitare seule a aussi beaucoup de grave), **remplacée à la
    demande du mainteneur** par *Romance Anónimo (Jeux interdits)*, Jim Greeninger, CC0, 8 premières secondes ;
    écartés : Recuerdos de la Alhambra, Jason Shaw, RyGuy ; licence affichée : 13 sons Commons). **Violon seul** (l'actuel a percussions et guitare), 2 ou 3 candidats à faire écouter ; analyser (FFmpeg) les autres
    sons d'instruments et signaler ceux à écouter.
19. **FAIT le 23/11/2026, candidat 14 choisi et validé par le mainteneur** (*Accordion Flli Alessandrini.jpg*, Pd4u, CC0 :
    accordéon à touches piano rouge sur fond blanc ; écartés : Alfred Arnold du musée de Berlin, Weltmeister sur une
    moquette ; crédits, inventaire, note dans `outils/ressources/commons/README.txt` ; la vérification « typique et
    reconnaissable » de toutes les photos est faite avec le point 26 ; les deux autres photos d'accordéon montrent des
    personnes reconnaissables, point 26). **Accordéon de musée** (`accordion_1.jpg`) remplacé par un accordéon courant ; pendant la revue des photos,
    vérifier que chaque objet ou animal est typique et reconnaissable.
22. **FAIT le 23/11/2026, validé par le mainteneur ; Magic Potions revu le 24/11 (décision du mainteneur : délai
    seulement au début de chaque nouvelle potion à faire, la première comprise, `85f1b7ec1`). Décision du mainteneur** : pas de « quitter puis revenir » (perturbant, même à la
    souris) ; à chaque apparition de nouveaux choix, rien n'est choisissable, au regard comme à la souris, pendant le
    délai des réglages (`GAME_START_DELAY`, 1 s par défaut, intitulé devenu « Délai avant de pouvoir sélectionner de
    nouveaux choix », aide de 27 jeux mise à jour) : `IGameContext.onGameStarted()`, un seul délai à la fois, relancé à
    chaque appel, et `isSelectionBlocked()` pour les jeux qui comptent la fixation dans leur propre boucle (désactiver
    la zone n'arrête pas cette boucle). Aiguillages gardé (les boutons n'apparaissent que trains arrêtés). Ensuite,
    étape à part : réglages de la partie (bloc `settings`) et périodes bloquées dans `replayData.json`, en restant en
    v6. **Fait** : socle commun, La Fabrique à gâteaux (délai à chaque étape, `CakesTest`), validé par le mainteneur
    le 23/11 (constat à l'essai : souris immobile, la fixation ne reprend qu'une fois la souris bougée, la zone
    désactivée ne recevant pas l'entrée du pointeur ; comportement accepté). Où est… et Trouve l'intrus : rien à
    changer (délai déjà lancé à chaque écran, fixation démarrée seulement à l'entrée du pointeur). Memory : délai quand
    une paire fausse se retourne (la carte qui tourne sous la souris immobile la faisait sortir puis rentrer, et se
    rechoisir), `MemoryTest`, aide. Apprends les Maths : délai à chaque nouvelle opération, la première montrée tout
    de suite (avant : tableau vide pendant le délai, puis cartes choisissables aussitôt), `Math101Test`, aide. Dés :
    délai quand les dés s'arrêtent (cartes de Compter les points ; dé qui roulait sous la souris en Lancer les dés) et
    quand le bouton « Lancer » revient après une réponse (le jeu y démarrait l'anneau exprès) ; début inchangé ;
    `DiceTest`, aide. Identifier les lettres : délai à chaque nouvelle lettre (au début, en même temps que l'attente
    du début, aussi longue), `LettersTest`, aide. Opinions : la règle « quitter la réponse puis la regarder de
    nouveau », qui existait déjà (souris et regard), remplacée par le délai à chaque image, première comprise
    (décision du mainteneur : comme partout), `OpinionsGameTest`, aide. Ordre : délai quand toutes les cibles sont
    apparues et deviennent choisissables (une cible regardée pendant l'apparition voyait son anneau démarrer aussitôt ;
    elle démarre maintenant à la fin du délai), `OrderTest`, aide. Cartes magiques : délai à la fin du mélange (les
    dernières cartes posées sous la souris immobile la faisaient entrer juste après le passage en jeu),
    `MagicCardsTest`, aide. Point par point : délai à chaque nouveau dessin (au début, en même temps que l'attente du
    début), `DotToDotTest`, aide. Pierre papier ciseaux : délai à chaque manche après la première (la carte gardée en
    mémoire comme regardée redémarrait son anneau aussitôt : le même signe se rejouait seul ; il ne repart qu'à la fin
    du délai), `RockPaperScissorsTest`, aide. Gobelets Pass Pass : délai quand les gobelets s'arrêtent (gobelet
    regardé pendant les échanges : anneau aussitôt, comme dans Ordre ; il démarre à la fin du délai),
    `CupsAndBallsTest`, aide. Magic Potions : pas de cas involontaire trouvé (potions immobiles, potion regardée
    oubliée à chaque client), délai à chaque client après le premier pour suivre la règle commune,
    `MagicPotionsTest`, aide ; **à revoir à la fin** (demande du mainteneur : garder ou non ce délai sans cas
    involontaire). Répète après moi : délai quand vient le tour du joueur (après l'écoute ; à deux, avant d'ajouter une
    note : le bouton de la dernière note s'ajoutait seul), l'anneau réaffiché quand la fixation reprend (il restait
    caché après un appui), `SimonTest`, aide. Quatre en ligne : délai à chaque tour d'un joueur après le premier (la
    colonne restée sous la souris se rejouait aussitôt ; colonne éclairée et jeton montrés pendant le délai, anneau
    ensuite), `Connect4Test`, aide. Morpion : même règle que Quatre en ligne (seul cas involontaire : la case libérée
    sous la souris au début d'une nouvelle partie d'un match), `TicTacToeTest`, aide. Jeu de l'oie : délai quand le
    bouton « Lancer » revient pour un tour humain après le premier (le jeu y redémarrait l'anneau exprès),
    `GooseGameTest`, aide. Petits chevaux : délai quand le bouton du dé revient pour un joueur (premier tour compris,
    le jeu n'avait pas d'attente au début) et quand les pions deviennent choisissables ; fixation de `ProgressButton`
    à l'entrée du pointeur, rien d'autre à protéger ; `HorsesTest`, aide. Jeu de taquin : délai à la fin du mélange de
    chaque puzzle (pièce mélangée sous la souris : anneau aussitôt ; pendant le jeu, pas de cas involontaire : pièce
    oubliée après un glissement), le délai s'ajoute maintenant au mélange, `SlidingPuzzleTest`, aide. Embouteillage :
    seul cas, « Recommencer » (les véhicules reviennent sous la souris immobile) : délai ; cases libres jamais sous le
    pointeur, nouveau parking déjà précédé du délai (`WAIT`) ; `RushHourTest`, aide. Aiguillages : délai quand
    « Départ » revient après un train (le train suivant partait seul ; pas au premier, qui suit l'attente du début) et
    quand « Reprendre » apparaît à une pause, trains toujours arrêtés à ces moments ; aiguillages oubliés après un
    changement, nouveau circuit déjà précédé du délai ; `TrainSwitchesTest`, aide. **Liste du point 22 terminée.**
    Étape des résultats codée le 23/11 : `settings` et `selectionDelays` dans `replayData.json`, v6 (`docs/suivi/MODERNIZATION.md`
    2as). Texte d'origine : **Sélection involontaire à la souris** : après un choix, un bouton n'est choisissable **qu'après avoir été quitté
    puis retrouvé**, plus un blocage de 0,5 s à l'apparition des nouveaux choix ; La Fabrique à gâteaux et **tous les
    jeux** où de nouveaux boutons apparaissent sous le pointeur (liste à montrer au mainteneur au moment de coder).
23. **FAIT le 23/11/2026, validé par le mainteneur** (`CakeFactory.undo`, historique du gâteau ; bouton rond à
    gauche de la rangée, icône `undo`, libellé « Annuler » / « Undo », montré dès qu'un choix peut s'annuler ; revient
    au choix et à l'étape d'avant, un étage ajouté s'en va ; rien n'est rendu après un gâteau faux, le gâteau refait
    repart sans historique ; aide corrigée aussi : elle décrivait encore la vérification à chaque choix, retirée le
    16/11 ; `CakesTest`). **La Fabrique à gâteaux** : bouton **« Annuler »**, sans limite (jusqu'au début du gâteau, étages terminés compris) ;
    en mode Copier, l'erreur reste comptée et le cœur perdu ne revient pas.
24. **FAIT le 23/11/2026, validé par le mainteneur ; les autres mots signalés restent tels quels (décision du
    mainteneur)** (22 textes de `multilinguism.csv`, colonnes français et anglais
    seulement, dont la clé générique `Normal` lue par plusieurs jeux et la fenêtre des variantes ; « Moyenne » pour la
    vitesse de Ninja ; Petits chevaux « Plateau classique » / « Classic board » ; 56 aides de jeux ; clés, noms d'enum,
    `levels.txt`, `circuits.txt`, `variants.json` inchangés. Autres mots qui renvoient à une norme, signalés : «
    Classique » (Répète après moi, mode ; Jeu de l'oie, « Règles classiques » ; GazePlay Eval, mode de passation ;
    images « Classique / Contrastes élevés » de la fenêtre des variantes des jeux non revus), « Standard » (réglage du
    retour visuel `Feedback`)). **« Normal » remplacé par « Moyen »** (« Medium » en anglais) **partout** dans les textes affichés (une vingtaine de
    jeux), clés internes inchangées ; « Version normale » des Petits chevaux devient « **Plateau classique** » ; signaler
    les autres mots qui renvoient à une norme.
25. **FAIT le 23/11/2026, validé par le mainteneur** (`Blocs.SUCCESS`, seuil arrondi au-dessus : 9 sur 9 en
    3 × 3, gardé par le mainteneur, 23 sur 25, 58 sur 64 ; les blocs restants disparaissent avec l'animation d'un bloc
    retiré, puis la récompense ; aide ; `BlocsTest`). **Blocs** : réussite à **90 %** des blocs retirés ; les blocs restants **disparaissent seuls**.
26. **Photos avec une personne reconnaissable** (Où est le son ? : musiciens…) : **toutes remplacées** (objet seul ou
    mains sans visage), remplaçants montrés au mainteneur ; droit à l'image non vérifié, d'où ce choix.
    **Fait le 23/11/2026** (209 photos revues, avec celles des points 17 et 19 ; choix du mainteneur) : 17 photos
    remplacées, dont 9 avec des musiciens (accordéon 2 et 3, batterie 1, guitare 1 à 3, trompette 2, violon 1 et 2),
    une flûte de Pan (flûte traversière à la place), cerf blanc et cerf aux organes visibles, chienne qui allaite (chien
    seul), poisson rouge mort, vautours sur une carcasse, chat avec un lézard, plaque d'immatriculation ; et **25
    photos ajoutées** (les autres candidats retenus : les mêmes photos reviennent moins souvent, 3 à 6 par dossier).
    Wikimedia Commons, crédits dans les `CREDITS.txt`, `inventaire-images.csv`, `outils/ressources/commons/README.txt`.
    Gardés (choix du mainteneur) : éléphant `elephant_3`, pieuvres signées, dauphin en spectacle, pigeons avec passants
    flous. Les guitares sont des guitares folk (pas de guitare classique seule de qualité sur Commons).
27. **GazePlay Eval**, aide « Comprendre les fichiers de résultats » : nouvelle mise en page (titre par fichier, à quoi
    il sert, colonnes, exemples) ; reformulations à intégrer quand la testeuse aura dit quels passages la gênent.
    **Mise en page faite le 23/11/2026** (reformulations toujours en attente) : `HelpDialog` lit trois nouveaux types de
    lignes (`## ` sous-titre, `| nom | sens` ligne d'un tableau à deux colonnes, `> ` ligne d'un exemple encadré, en
    police à chasse fixe ; `menus.css`), utilisés seulement par cette aide. Pour chaque fichier : « À quoi il sert »,
    ses colonnes en tableau, un exemple (valeurs inventées, signalé en tête), « Bon à savoir ». Une section « Avant de
    commencer » réunit le dossier, les unités, le point-virgule et les données personnelles. Corrigé en passant :
    `modePassation` vaut `Classique`, `Autonomie_Soutien_Oral`, `Autonomie_Soutien_Visuel` ou `Autonomie_Total` (l'aide
    donnait d'autres noms) ; `application` et `formatResultats` sont décrits. Test :
    `EvalMenuScreensTest.shouldGiveEachFileItsUseItsColumnsAndAnExample`.
29. **Images à fond transparent** (OpenMoji : poulpe, lapin…) : en thème sombre, le fond sombre se voit à travers (Memory,
    Cartes à gratter), et il faut viser le dessin, pas la carte. **Toujours un fond blanc sous les images**, **carte
    entière sélectionnable**, dans **tous les jeux** qui affichent ces images (liste à établir).
    **FAIT les 23 et 24/11/2026, validé par le mainteneur** (le 24/11 : Identifier les lettres, Fleur des nombres,
    Opinions ; puis, à partir de ce point, les thèmes des jeux et des évaluations et les boutons clairs ou sombres,
    voir « REPRISE DU MERCREDI 25/11/2026 »). **Décisions du mainteneur** : une carte à choisir a **le même aspect dans les deux thèmes**
    (celui du thème clair) : fond blanc, bordure du thème, image, ou lettre, chiffre, mot en `#2B2118` (texte du thème
    clair) ; elle reçoit la souris sur toute sa surface (le regard marchait déjà partout, la souris seulement sur les
    pixels du dessin). Commun : `GameStyle.pictureCard`, `PICTURE_BACKGROUND`, `CARD_TEXT`. Liste validée : Memory
    (**fait** : images, lettres et chiffres), Cartes magiques (**fait**), Où est… (**fait** : toute la famille, `PictureCard` ; carte entière déjà sélectionnable), Opinions (**fait** : l'image n'est pas choisie, elle reste transparente à la souris), Blocs (**fait** : cadre blanc sous l'image ; les blocs se choisissent un par un, rien d'autre à changer), Identifier les lettres (image et
    cartes de lettres), et les autres cartes à lettre ou à chiffre sur le fond du thème (à relever jeu par jeu). Déjà
    blancs : Cartes à gratter, modèle du Taquin, Pierre papier ciseaux. **Exclus** (choix du mainteneur) : La pièce,
    GazePlay Eval ; les objets posés sur un décor sans carte (Ninja, taupes, lapins, Tartes à la crème, Bulles, Œuf).

### À faire à la fin (demandes du mainteneur pendant les corrections)

- **Liste des jeux du menu dans l'ordre alphabétique** (demande du 20/11/2026), d'après les noms affichés dans la
  langue choisie.

### En attente

- 13. **Débit de la voix** (réglage Normal / Lent, voix lentes générées avec Piper) : attendre que la testeuse écoute
  les nouvelles voix du 20/11 (la qualité des voix, qu'elle trouvait sans intonation, attend la même écoute).
- 20. **Point par point, réaction à une erreur** (son et secousse qui peuvent pousser à refaire l'erreur exprès) :
  **réunion avec Amélie**. Pistes : A rien changer, B ne rien montrer, C option dans les variantes, D option générale
  pour tous les jeux qui réagissent aux erreurs. (La secousse a été ajoutée à la revue du 12/11 ; jamais retirée.)
- 27. Reformulations de l'aide Eval : passages à demander à la testeuse.
- 28. **Eval, croix de fixation dans `echantillons.csv`** (« - » aujourd'hui quand la croix n'est pas à fixer) : à voir
  avec la testeuse ; le mainteneur trouve bizarre de la mettre dans la colonne des zones, qui ne liste que des cibles
  sélectionnables. Piste : une colonne à part (`sur_la_croix`).
- 31. **Où est-ce ?** (images de l'utilisateur ; échec de la testeuse) : jeu et fonctionnement **gardés tels quels**
  (dossier propre `WHERE_IS_IT_DIR` : `images\<réponse>\`, textes dans `questions.csv`, sons dans `sounds\`), à revoir
  avec la testeuse. Limite notée : chaque sous-dossier peut devenir la réponse (pas d'intrus seulement).

### Laissés tels quels (décisions du mainteneur)

- 21. Point par point : pas d'option « zone de sélection plus large » (la zone fait déjà 1,45 fois le point).
- 30. Cartes à gratter : le blanc venait des images transparentes (corrigé par le point 29) ; fin à 90 % de **la carte
  entière** gardée.
- 32. Eval : la suppression d'une évaluation importée reste dans les réglages du mode Évaluations (elle existe déjà).
- Retours positifs (écran des statistiques, menus, menu Échap, Labyrinthe, Quatre en ligne, Biboule Jump, Ordre, Jeu de
  taquin, Bulles) : rien à faire.

## REPRISE DU VENDREDI 20/11/2026 (fin de la séance du mercredi 18/11/2026) : LES VOIX

Séance arrêtée avant de générer les voix (crédits de la semaine du mainteneur insuffisants pour 944 fichiers ;
reprise le vendredi 20/11, après leur remise à zéro).

**Fait et poussé le 18/11** (CI verte à chaque push, dernier : `8dd36afec`, run `44315111135`) : épaisseur de
l'anneau, vitesse de La tarte à la crème et réglages actifs, réglages des parties dans le menu principal et valeurs
par défaut, tests qui ferment leurs parties (`LaunchedGames`), objets simulés libérés dès la fin de leur classe,
inventaire des sons, **français et anglais seulement** (autres langues retirées, colonnes gardées dans
`multilinguism.csv`), carte Son commune (menu Échap, bas de l'écran des jeux, réglages), curseurs justes (vitesse,
durée de fixation), sons inutilisés retirés, **plus aucun son non libre** (musique « copycat » créditée,
applaudissements de La Sonothèque, coassement des Sons de la vie réduit à 1 s). Détail de chaque point plus bas
(ordre du jour du 18/11, point 7).

**Commité et poussé le 18/11 au soir** (essayé et validé par le mainteneur) :
- **Réglage « Voix des jeux »** : Femme (par défaut) ou Homme, sous la langue dans les réglages du menu principal
  (mode Jeux seulement), **pas dans le menu Échap** (demande du mainteneur). Clé `VOICE` (`w` ou `m`,
  `Configuration.getVoice()`, femme pour toute autre valeur) ; traductions `VoiceGender`, `VoiceFemale`, `VoiceMale`.
  Où est… (`WhereIsIt.drawVoice`) et Identifier les lettres (`Letters`) prennent cette voix au lieu d'un tirage au
  hasard ; le tirage est gardé sans servir, pour qu'une partie enregistrée se rejoue avec les mêmes images. Tests :
  `ConfigurationTest.shouldGiveTheVoiceOfTheGames`, `ConfigurationContextTest` (sous la langue, absent en mode
  Évaluations), `WhereIsItTest.shouldSayTheQuestionsWithTheVoiceOfTheSettings` ; configuration 47, core 335, jeux
  concernés 111 tests, 0 échec. Fonctionne déjà avec les anciennes voix.
- **Script `outils/ressources/make_voices.py`** : écrit et commité, **jamais lancé**. Il refait en place chaque fichier de voix
  existant (944 : Où est… et Trouve l'intrus 736, Identifier les lettres 208) avec le texte affiché par le jeu (fichier
  de traduction du jeu, clé = nom du fichier ; Identifier les lettres : « Trouve la lettre / Find the letter » + la
  lettre, et la lettre seule), et écrit `outils/ressources/voix.csv` (fichier, voix, texte). Option `--only <morceau de
  chemin>` pour ne refaire qu'une partie (échantillon). Installation et commandes dans l'en-tête du script.

**Voix choisies par le mainteneur (18/11), toutes avec Piper 1.8.0** (`piper-tts`, GPL-3.0-or-later, outil hors
ligne, jamais livré) :
- Français, femme (`w`) : **fr_FR-siwis-medium** : SIWIS (Université d'Édimbourg), CC BY 4.0, affinée depuis
  hifi_tts_92 (Hi-Fi TTS de NVIDIA, CC BY 4.0). Crédit obligatoire.
- Français, homme (`m`) : **fr_FR-tom-medium** : phrases lues par son auteur (Tom Darboux), modèle sous AGPL 3.0 ;
  **réserve** : la voix de départ n'est pas indiquée (choix du mainteneur après écoute).
- Anglais, femme (`w`) : **en_US-kristin-medium** : LibriVox, domaine public, entraînée de zéro.
- Anglais, homme (`m`) : **en_US-norman-medium** : LibriVox, domaine public, entraînée de zéro.
Écartées après lecture des fiches (`MODEL_CARD`) : toute voix affinée depuis **lessac** (licence Blizzard 2013 :
recherche seulement, sans usage commercial ni redistribution : upmc, alan, northern_english_male, libritts_r,
hfc_male), les données non commerciales (hfc_female, ryan, et gilles, kathleen, mls_1840 qui partent de ryan),
cori (refusée à l'écoute), mls (lecteurs incompréhensibles), Coqui css10 (essayée, non retenue).

**Sur le PC du mainteneur (dossier `build`, ignoré par git, rien de livré)** :
- `build/piper/venv` (Piper) et `build/piper/voices` (siwis, tom, kristin, norman, et les voix essayées : mls, cori,
  joe, ljspeech, alba, gilles) ;
- `build/coqui` (Coqui TTS et PyTorch CPU, essai de css10) : **supprimé le 18/11** à la demande du mainteneur ;
- échantillons écoutés : `build/piper/echantillon` et `build/piper/echantillon2` ;
- FFmpeg : celui de JavaCV, extrait du jar `org.bytedeco:ffmpeg:8.1.2-1.5.14` (windows-x86_64, cache Gradle) dans le
  dossier temporaire de la session (à réextraire : `unzip -j <jar> 'org/bytedeco/ffmpeg/windows-x86_64/*'`).

**Avancement du 20/11/2026 (écouté et validé par le mainteneur, `allGamesTest` vert : 61 jeux, commité et poussé)** : synthèse embarquée écartée pour la 2.0 (issue #1742 : avantages et
inconvénients des deux façons) ; échantillon fait (`build/piper/echantillon-voix`) ; textes corrigés avant la
génération (anglais plus naturel : « Where is black? », « Where is number one? », « Where is the letter A? »,
peacock, roe deer, seashell, flamingo, trapezoid, clover, diamond ; français : Bangladesh, Éthiopie ; tutoiement :
« Trouve l'intrus », aussi pour le nom du jeu, et « Trouve les différences ») ; `nonagon.w.eg.mp3` renommé en `.eng`
(le jeu ne le trouvait pas, le script s'y arrêtait) ; **944 voix générées** (8,8 Mo, `outils/ressources/voix.csv`) ;
crédits faits (`data/CREDITS-VOICES.txt` de gazeplay-games, paragraphe « Voix des jeux » de `licence.txt`,
`inventaire_sons.py` lit `voix.csv` : **1 080 sons livrés, tous libres**, `docs/suivi/INVENTAIRE_SONS.md` mis à jour) ; tests
ciblés verts (Où est…, Identifier les lettres, Trouve les différences, traductions, aide et variantes : 206 tests).
Suite : vérifier la CI, puis le point 5 (notes de version 2.0).

**Ordre du jour du vendredi 20/11/2026** :
1. Générer un **échantillon** avec le script (`--only`, par exemple une question par jeu dans les 4 voix), dans un
   dossier à part ou sur quelques fichiers seulement, et le faire écouter (vérifier en particulier les lettres
   isolées : « Où est le W ? », « Trouve la lettre Y », la lettre seule).
2. Après accord : tout générer (944 fichiers), écouter des exemples en jeu (Femme puis Homme dans les réglages).
3. Crédits : `gradle/templates/licence.txt` (paragraphe « Voix des jeux » : Piper, les 4 voix et leurs licences, le
   crédit de SIWIS CC BY 4.0) et un `CREDITS.txt` des voix ; `inventaire_sons.py` doit lire `voix.csv` pour classer
   ces fichiers ; refaire l'inventaire (`docs/suivi/INVENTAIRE_SONS.md` : plus aucune voix de source inconnue attendu).
4. Tests ciblés (Où est…, Identifier les lettres), `allGamesTest` de ces jeux, commit, push et CI.
5. **En attente du feu vert du mainteneur** (décision du 20/11 : seulement quand tout est validé et qu'il n'y a plus
   rien à ajouter ni à modifier) : les notes de version 2.0 (images à remettre, format de résultats v6, seul
   format de la 2.0 depuis le 20/11, présenté comme un seul passage de v1 à v6 (`docs/suivi/MODERNIZATION.md` 2ar),
   français et anglais seulement, voix choisies dans les réglages).

## REPRISE DU MERCREDI 18/11/2026 (fin de la séance du mardi 17/11/2026, soir)

**Fait le 17/11 après-midi et soir** :
- **Commité et poussé** : écrans Zones d'intérêt et Parcours du regard refaits (maquettes B, liste des zones de la
  maquette A dans l'ordre des numéros, Zone 1 ouverte au départ, retour aux statistiques en mode Avancé), `dcc25e21d`,
  **CI verte** (run `44097726769`).
- **NON commité (essai du mainteneur en cours)** :
  - intitulé corrigé : l'ancienne « refonte graphique du menu des jeux » était le **menu Échap des parties** ;
  - **menu Échap refait** (maquette A, `GameMenuView`) : Reprendre, Recommencer, Quitter la partie ; cartes Son, Jeu
    (durée de fixation, vitesse des éléments, taille des éléments), Anneau de progression (taille, couleur) ; couleur
    de fond et plein écran retirés du menu (réglages du menu principal seulement) ; en évaluation : volume, Reprendre,
    Quitter l'évaluation (les sons et vidéos des évaluations suivent maintenant le volume des sons) ; coins de
    l'ancien engrenage libérés (Où est…, Bulles) ;
  - **format de résultats v6** : temps passé menu ouvert hors des durées (`MenuTime`, `menuDuration` dans
    `lifeCycle`, `docs/suivi/MODERNIZATION.md` 2aq) ;
  - retour « les options n'ont pas d'incidence » : couleur de l'anneau branchée sur tous les anneaux (`-gp-ring`,
    premier choix « couleur principale », `ACCENT`, par défaut) ; taille de l'anneau sur l'anneau commun
    (`FixationRing`, `ProgressButton`), grisée ailleurs ; taille des éléments grisée sauf dans Ninja ; chaque jeu
    déclare les réglages qui agissent sur lui selon sa variante (`GameLifeCycle.menuSettings()`, `MenuSetting`).
  - Tests ciblés et SpotBugs verts ; suite complète et `allGamesTest` pas relancés (seulement Course des grenouilles).

**Points à revoir, relevés par le mainteneur le 17/11 au soir (rien n'est codé)** :
1. **La tarte à la crème** : la vitesse des éléments doit servir dans la variante « cibles qui bougent » (aujourd'hui
   le jeu ne lit pas la vitesse du tout, d'où le réglage grisé) : brancher la vitesse sur le mouvement des cibles, et
   ne la griser qu'en cibles immobiles. Relire de même les autres déclarations `menuSettings()` jeu par jeu (faites par
   lecture du code, pas en jouant).
2. **Taille de l'anneau = son épaisseur, pas son diamètre** : réduire le diamètre donne un tout petit cercle au milieu
   de l'image, c'est bizarre. Le réglage doit changer la **largeur du trait** de l'anneau, son diamètre restant celui
   choisi par le jeu. Pareil pour les jeux dont l'anneau de fixation fait la **bordure de la carte** (Memory, Cartes
   magiques, Où est…, Opinions, Fleur des nombres, Sons de la vie…) : c'est l'épaisseur de la bordure qui change. Le
   réglage pourra alors agir dans tous les jeux (plus de grisé pour la taille de l'anneau).
3. **Réglages globaux** : vérifier que **chaque option du menu Échap existe aussi dans les réglages du menu principal**
   (pour la régler une fois pour toutes) : volume de la musique et des sons, musique, durée de fixation, vitesse des
   éléments, taille des éléments, taille (épaisseur) et couleur de l'anneau, avec le nouveau choix « couleur
   principale ».
4. **GazePlay Eval** : toujours les **valeurs par défaut classiques** des réglages, sauf les valeurs présentes dans le
   JSON de l'évaluation (contrat du site) : une évaluation ne doit pas dépendre des réglages du profil (durée de
   fixation, vitesse, taille, anneau…). Le volume reste réglable pendant la passation (menu Échap).

**Ordre du jour du mercredi 18/11/2026** :
1. ~~Essai du menu Échap par le mainteneur~~ : **fait le 18/11, tout est bon** (retour du mainteneur).
2. ~~Point 2 : taille de l'anneau = épaisseur du trait~~ : **fait le 18/11, essayé sur plusieurs jeux et validé par le mainteneur, commité**.
   Nouvelle clé `RING_THICKNESS` (50 à 200 %, 100 par défaut ; l'ancienne `PROGRESS_BAR_SIZE`, un diamètre de 15 à
   100, n'est plus lue, pour ne pas prendre une ancienne valeur pour une épaisseur). `RingThickness` (games-commons)
   multiplie la largeur du trait choisie par chaque jeu, suivie tout de suite (même sur un anneau en train de se
   remplir) : anneau commun (`FixationRing`, `ProgressButton`, `GazeRoundButton`, dont le diamètre ne change plus :
   le trait s'épaissit vers l'intérieur), anneaux propres (Bulles, Tir, Jeu de l'œuf, Fleur des nombres, Sprint
   jusqu'à l'arrivée, Spot The Differences, bouton de la question d'Où est…, couleurs du Coloriage) et bordures de carte (Memory, Cartes magiques,
   Où est…, Opinions, Sons de la vie : `StrokeType.INSIDE`, le bord extérieur ne bouge pas). Les anneaux de GazePlay
   Eval ne suivent pas le réglage (point 4). Menu Échap : « Épaisseur », plus jamais grisée quand le jeu a une
   fixation (`MenuSetting.RING_THICKNESS` ; `fixationWithOwnRing` donne maintenant les mêmes réglages que
   `fixationWithSharedRing`). Tests ciblés et SpotBugs verts (test Memory resté sur `-gp-accent` corrigé).
3. ~~Point 1 : vitesse de La tarte à la crème~~ : **fait le 18/11, essayé et validé par le mainteneur, commité**.
   Les cibles qui bougent suivent la vitesse des éléments (lue à chaque image, changement vu tout de suite) ; le réglage
   n'est actif qu'en « cibles qui bougent ». Revue des déclarations `menuSettings()` (par lecture du code : ce que
   chaque jeu lit vraiment) : tous les jeux qui lisent la vitesse la déclarent, aucun ne la déclare sans la lire ;
   deux corrections : **Tir** « dès qu'on regarde » (plus de fixation ni d'anneau actifs, vitesse seulement) et
   **Sprint jusqu'à l'arrivée** seul (aucun réglage actif : pas de fixation, vitesses propres au mode ; à deux,
   fixation et anneau). Tests ciblés et SpotBugs verts.
4. ~~Point 3 : réglages du menu principal complets~~ : **fait le 18/11, validé par le mainteneur, commité**.
   Nouvelle section **Son** (mode Jeux : volume de la musique et des sons ; mode Évaluations : volume, celui des sons
   et vidéos, comme dans le menu Échap d'une évaluation). Section **Jeux** : carte « Éléments des jeux » (vitesse,
   taille) et carte « Anneau de progression » (épaisseur, couleur avec la couleur principale en premier), mode Jeux
   seulement (ces réglages n'agissent pas sur les évaluations, point 4). La durée de fixation était déjà dans
   « Oculomètre ». La lecture de la musique (précédent, lecture, suivant) reste dans le menu Échap : ce n'est pas un
   réglage. Tests ciblés et SpotBugs verts. Essayé et validé par le mainteneur le 18/11, avec deux demandes, codées
   le 18/11, NON commitées, essai attendu : bouton **« Valeurs par défaut »** en haut de la page des réglages (après
   confirmation : volumes, durée de fixation, vitesse, taille, épaisseur et couleur de l'anneau ; les autres réglages
   sont gardés ; `Configuration.resetGameSettings`) ; dans le menu Échap, **un clic sur le nom d'un réglage remet sa
   valeur par défaut** (info-bulle, pas sur un réglage grisé). Au passage : le clic sur la valeur de la taille des
   éléments la remettait à 50 au lieu de 100 (`ElementSizeControl`), corrigé. Essayé et validé ; retour : la
   fenêtre de confirmation était trop petite (il fallait faire défiler le texte) : la hauteur du message compte
   maintenant ses lignes coupées par la largeur (`MenuMessageDialog.viewportHeight`, toutes les fenêtres de message).
5. ~~Point 4 : GazePlay Eval sur les valeurs par défaut, sauf celles du JSON~~ : **examiné le 18/11, rien à changer**
   (décision du mainteneur, après vérification de l'évaluation, des réglages du menu principal et du menu Échap).
   Constat : tout ce qui règle le temps des écrans vient déjà de `evalData.json` (temps de passage, croix, bouton
   « Commencer », fixation des grilles) ; la vitesse, la taille et l'anneau des réglages ne sont pas lus ; restent lus
   dans le profil, sans équivalent dans le fichier du site : durée de fixation de l'écran « Recommencer / Continuer »,
   délai avant sélection, « le son bloque la sélection », mode de passation, couleur de fond, couleur principale,
   mode d'entrée et volume. Gardé tel quel.
6. Tests ciblés, puis commit (sur accord), push et CI (suite complète et `allGamesTest`).
7. Ensuite, tâches de fin : ~~faire fermer leurs parties à tous les tests~~ (**fait le 18/11, NON commité** :
   extension JUnit `LaunchedGames` dans les tests de `gazeplay-games`, qui ferme après chaque test les parties
   lancées, `launchedGames.add(partie).launch()` dans 47 classes, 76 lancements ; les 4 classes du 16/11 gardent leur
   fermeture ; famille Où est… : ses tests attendent déjà leurs pauses ; 747 tests, 0 échec) et libération immédiate des objets simulés ;
   **CI du push 82caf31f9 rouge** (run `44274356561`, test (25) et (26)) : `MenuOrientationTest` ouvrait la 4ᵉ section
   des réglages, décalée par la nouvelle section Son ; il cherche maintenant la section par son contenu (corrigé le
   18/11 ; `gazeplay-core` 331 tests, 0 échec). Commités et poussés : `e967daccf` (MenuOrientationTest) et
   `916dee0ba` (LaunchedGames) ; **CI verte sur les 7 jobs** (run `44277815025`).
   ~~Libération immédiate des objets simulés~~ : **faite le 18/11, commitée et poussée (`8580877a9`), CI verte sur
   les 7 jobs (run `44282770174`), aucune `DisabledMockException` dans ses journaux** : `ClearMocksAfterEachClassListener`
   libère les objets d'une classe dès sa fin (plus d'attente de 10 s), après avoir laissé le thread JavaFX finir les
   tâches en file (5 s au plus). En local : `gazeplay-commons` 197, `gazeplay-core` 331, `gazeplay-games` 747 tests,
   0 échec, aucune `DisabledMockException` dans les sorties. Mémoire non remesurée (pas de sonde).
   Installeur Windows reconstruit le 18/11 à la demande du mainteneur (`build/distributions/`, 326 Mo).
   ~~Inventaire des sons~~ : **fait le 18/11, NON commité** : `docs/suivi/INVENTAIRE_SONS.md`, `outils/ressources/inventaire-sons.csv`
   et son script `outils/ressources/inventaire_sons.py` ; 1 449 sons livrés : 133 libres, 278 voix de synthèse aux
   conditions à vérifier (Amazon Polly, ttsmp3.com), 1 non libre probable (grenouille de Course des grenouilles),
   1 037 de source inconnue (1 032 voix, 5 sons communs, dont les applaudissements de Bravo) ; 3 sons lus par aucun
   code ; questions au mainteneur en section 6. Commité (`778593553`).
   **Retrait des langues (18/11, décision du mainteneur, NON commité, essai attendu)** : français et anglais seulement,
   une variante de chaque (France, Royaume-Uni) ; les autres langues reviendront une fois ces deux-là stables.
   `Configuration.getLanguage()/getCountry()` ramènent toute autre langue à l'anglais (anciens profils, nouveau profil
   sur un système qui n'est pas en français ; le fichier n'est pas réécrit) ; `Languages` et `CustomLocale` réduits à
   deux langues ; 23 drapeaux et 366 voix chinoises retirés ; colonnes des 19 langues gardées dans
   `multilinguism.csv` (non proposées). Tests : commons 197, core 330 (test du miroir arabe retiré), games 747,
   0 échec ; SpotBugs, `smokeTest` et `allGamesTest` réussis. Point de retour : `778593553`.
   Validé et commité (`7c8a341b1`).
   **Retour du 18/11 : volume des réglages différent de celui du menu Échap** (NON commité, essai attendu) : composant
   commun `GameMenuControls` (core) pour les curseurs (style du menu Échap, valeur en gras à droite) et la musique
   (titre, précédent, lecture/pause, suivant) ; la section Son des réglages reprend la carte Son du menu Échap
   (ligne « Musique » ajoutée) ; les curseurs de vitesse, taille et épaisseur et les pastilles de couleur prennent
   aussi le style du menu Échap, et leurs valeurs s'écrivent comme dans ce menu (« × 1.00 », « 100 % »).
   Précision du mainteneur (capture) : il parlait de la **barre du bas de l'écran des jeux** (anciens panneaux
   « Musique » et « Volume » de `MusicControl`, sans valeurs) : remplacée par la carte Son du menu Échap
   (`GameMenuControls.soundCard`, utilisée aussi par le menu Échap), sans son titre et resserrée pour garder la
   place des jeux à 800 × 600 (captures `menuScreenshots`). `gazeplay-core` 330 tests, 0 échec, SpotBugs vert.
   Validé par le mainteneur (« nickel »).
   **Bug des curseurs (18/11, NON commité)** : la vitesse glissée à × 10 donnait × 9.90 : le curseur s'aimantait sur
   des graduations comptées depuis son minimum (-8,1), qui manquaient × 10 et × 1 ; et × 0.1 s'affichait × 0.11
   (troncature). Les pas sont maintenant calculés par `AnimationSpeedRatioControl.snap` (× 0.1 à × 0.9 par dixièmes,
   puis × 1 à × 10 par demis), arrondi au centième, raccourcis Ctrl + Haut / Bas par `nextValue`. Autres curseurs
   vérifiés : durée de fixation au pas de 24,75 ms (2 s affichées, 1 980 ms enregistrées, 10 s inatteignables) corrigée
   au pas de 100 ms ; taille (pas de 1), épaisseur (pas de 10) et volumes (continus) justes. Tests
   `AnimationSpeedRatioControlTest`, `SettingsSlidersTest` (échouaient avant correction pour la vitesse) ;
   `gazeplay-core` 335 tests, 0 échec, SpotBugs vert. Commité (`f8ab438be`) et poussé.
   **Sons, point 1 (18/11, NON commité)** : les 3 sons lus par aucun code retirés (`common/sounds/bip.wav`,
   `explosion.mp3`, `seeTwoImages.wav`) ; inventaire refait : 1 080 sons livrés. CI du push `f8ab438be` verte
   (run `44309948158`).
   **Sons, point 2 (18/11, NON commité, écoute du mainteneur attendue)** : musique par défaut gardée et créditée
   (« copycat », syncopika, OpenGameArt, CC BY 3.0) ; applaudissements de Bravo remplacés par ceux de « Quel est ce
   son ? » (La Sonothèque, CC0) ; grenouille de Course des grenouilles remplacée par le coassement des « Sons de la vie »
   (`race/sounds/frog.mp3`, Wikimedia Commons, CC BY-SA 4.0 ; retour du mainteneur : 4 s, un coassement par
   seconde : copie réduite à sa première seconde, un seul coassement, avec le FFmpeg de JavaCV ; l'original des Sons de
   la vie reste entier) ; crédits dans `gradle/templates/licence.txt`,
   `data/common/CREDITS.txt`, `data/race/CREDITS.txt`. Plus aucun son non libre ; restent les voix. Commité
   (`8dd36afec`), poussé, CI verte (run `44315111135`).
   **Voix (18/11, en cours)** : recherche faite (voie A, synthèse libre) ; Piper 1.8.0 (GPL-3.0-or-later) installé dans
   `build/piper/venv`, voix dans `build/piper/voices` (rien de livré) : siwis (FR femme, CC BY 4.0), mls (FR, 125
   lecteurs, CC BY 4.0, entraînée de zéro), cori (EN femme, CC BY 4.0), joe (EN homme, CC0), norman (EN homme, domaine
   public) ; écartées : toute voix partant de lessac (recherche seulement) ou de données NC. Échantillon à écouter dans
   `build/piper/echantillon` (6 lecteurs graves de mls pour la voix d'homme française). **Réglage « Voix des jeux »**
   (NON commité) : sous la langue dans les réglages du menu principal (mode Jeux), Femme par défaut ou Homme, clé
   `VOICE` ; pas dans le menu Échap ; Où est… et Identifier les lettres prennent cette voix au lieu d'un tirage au
   hasard (tirage gardé pour rejouer une partie à l'identique). Tests ciblés verts.
   Suite du chantier des sons (après validation) : retirer les 3 sons inutilisés, remplacer applaudissements, grenouille
   et musique par défaut, refaire les 944 voix françaises et anglaises. Leçon : après un changement de la page des réglages,
   lancer toute la suite de `gazeplay-core`, pas seulement le paquet `configuration`.
   inventaire des sons ; notes de version 2.0 (images à remettre, formats v5 et v6).

## REPRISE APRÈS LE MARDI 17/11/2026 (bilan de la séance du mardi 17/11/2026)

**Fait le mardi 17/11/2026**, jeux repris dans l'ordre du menu principal, chacun essayé et validé par le mainteneur,
un commit par jeu, tout poussé jusqu'à `1abb5a720` ; **CI verte sur les 7 jobs** (run `44067962060`) :
- **Règle commune** : « Sans fin » toujours le dernier choix, à droite (Ninja, Biboule Jump, Course du regard, La
  bataille de l'espace, Survivre contre des robots, Tir). Ninja : fins 10, 20, 30 à couper, puis Sans fin.
- **« Avec cœurs / Sans cœurs » dans toutes les variantes** : Magic Potions, Gobelets Pass Pass, Ordre, Biboule Jump,
  Casse-brique (sans cœurs : la balle revient sur la raquette), Course du regard (sans cœurs : perdu au premier choc),
  La bataille de l'espace et Survivre contre des robots (sans cœurs : impossible de perdre). **Aussi en Sans fin** :
  Point par point, famille Où est… et Trouvez l'intrus, Identifier les lettres, La Fabrique à gâteaux (copier),
  Échelle, Bouteille, Cartes magiques, Mélanger les couleurs. **Dés et Apprends les Maths** : « 3 vies / Chercher
  jusqu'à trouver » devenus « Avec cœurs / Sans cœurs » (fonctionnement inchangé, Avec cœurs en premier).
- **Modes retirés** : La fleur des nombres (Libre ; cœurs nouveaux : une valeur qui dépasse le nombre, ou la part de
  son pétale en Guidé, en coûte un, 3 cœurs pour toute la partie), Échelle (Libre), Bouteille (Tout casser), Cartes
  magiques (Chercher ; nouvelle règle : la moitié des cartes, arrondie à l'inférieur, a une image, toutes à trouver
  pour passer à la suite ; compteur et fins en « manches »), Mélanger les couleurs (Libre, avec « Les 5 pots » et
  « Vider le pot »).
- **Erreurs comptées** dans les jeux à cœurs qui n'en comptaient pas (Magic Potions, Gobelets, Ordre, Biboule Jump,
  Casse-brique, Course du regard, Bataille de l'espace, Survivre, Fleur des nombres).
- **Vérification des statistiques** (demande du mainteneur avant le push) : **R14 corrigé, format de résultats v5**
  (`docs/suivi/MODERNIZATION.md` 2ap) : erreurs comptées à partir de 0 (N erreurs valaient N - 1 depuis 2023), affichées pour tout
  jeu qui les compte (simple et avancé ; avant, 4 jeux seulement), comptées dans Où est…, Répète après moi et Pierre
  papier ciseaux (apprendre la règle) ; La pièce « Cherche » montre ses chiffres ; Memory ne compte pas une paire
  fausse (décision du mainteneur).

**Ordre du jour suivant** :
1. ~~Vérifier en vrai l'écran des statistiques~~ : **fait le 17/11** (partie d'Ordre essayée par le mainteneur, erreurs
   affichées en mode simple et avancé). GazePlay Eval vérifié : ni son format (le sien, version 1) ni son écran ne
   changent (il ne compte pas d'erreurs).
2. ~~Retirer le bouton « Continuer »~~ : **fait le 17/11** : plus de bouton créé par la partie (`GameContext`), l'écran
   n'a plus que « Voir le dossier » et « Menu » (style principal) ; on relance le jeu depuis le menu. L'image
   `data/common/images/continue.png` ne sert plus (gardée, inventaire des images inchangé).
3. ~~Écrans **Zones d'intérêt** et **Parcours du regard**~~ : **faits le 17/11** (maquettes B choisies par le
   mainteneur, plus la liste des zones de la maquette A ; section « Zones d'intérêt et Parcours du regard » en bas).
   Reste : **menu Échap des parties, graphisme et modernisation** (l'ancien intitulé « refonte graphique du menu des
   jeux » désignait ce menu, pas le menu principal des jeux, refait le 28/10). Décisions du mainteneur du 17/11 :
   coins gardés pour l'engrenage libérés ; **le temps passé menu ouvert n'est plus compté** dans les durées (option A
   de `docs/suivi/MODERNIZATION.md` 2an : changement de sens des durées, donc nouvelle version du format de résultats) ; en
   évaluation, seulement le volume et Quitter (décision du 13/11). Maquettes proposées le 17/11 (page Artifact « Menu
   Échap des parties ») : **maquette A choisie** (fenêtre au centre : Reprendre, Recommencer, Quitter la partie, puis
   les cartes Son, Jeu et Anneau de progression) ; libellés « Vitesse des éléments » et « Taille des éléments » (pour
   ne pas confondre avec la durée de fixation) ; **couleur de fond et plein écran retirés du menu Échap** (décision du
   mainteneur, « pour éviter tout souci ») : seulement dans les réglages du menu principal. Constat : Bulles et le Jeu
   de l'œuf posent leur propre fond plein écran, qui cache la couleur de fond commune (`gamingRoot`). **Codé le 17/11**
   (`GameMenuView`, format v6, détail dans `docs/suivi/MODERNIZATION.md` 2aq), essai du mainteneur attendu, non commité.
   Retour du 17/11 (« les options n'ont pas d'incidence ») : couleur de l'anneau branchée sur tous les anneaux
   (`-gp-ring`, appliquée tout de suite ; nouveau premier choix « couleur principale », `ACCENT`, valeur par défaut) ;
   taille de l'anneau appliquée à l'anneau commun (`FixationRing`, `ProgressButton`), grisée dans les jeux qui
   dessinent le leur ; taille des éléments grisée sauf dans Ninja (seul à la lire) ; chaque jeu déclare les réglages
   qui agissent sur lui, selon sa variante (`GameLifeCycle.menuSettings()`, `MenuSetting`), les autres sont grisés
   (ex. La tarte à la crème : ni vitesse ni taille ; « dès qu'on regarde » : ni fixation ni anneau).
4. À la fin : faire fermer leurs parties à tous les tests, puis libération immédiate des objets simulés ; inventaire
   des sons ; notes de version 2.0 (images à remettre, format v5).

## REPRISE DU MARDI 17/11/2026 (bilan de la séance du lundi 16/11/2026)

**Fait le lundi 16/11/2026** (détail dans les sections en bas), tout commité et poussé (dernier push : `b33d45d97`) :
- **Mémoire des tests** (`9d876e2a8`, `97cf6f25f`) : objets simulés de Mockito libérés 10 s après la fin de leur
  classe (`ClearMocksAfterEachClassListener`), 4 tests ferment leur partie, tests à 3 Go ; CI de nouveau verte.
- **Retrait des limiteurs** de temps et de score (`a127cc8cf`) ; la famille Où est… a reçu une fin (5, 10, 15 écrans
  ou sans fin) et un compteur.
- **Test instable de GazePlay Eval corrigé** (`e6334b379`) : la scène est parcourue sur le fil JavaFX.
- **Refonte de l'écran des statistiques** (`31396e971`) : maquette A, mode simple et mode avancé, cartes de chaleur
  sur fond blanc.
- **3 cœurs dans 9 jeux** (« Vies dans d'autres jeux »), un commit par jeu, chacun essayé et validé : famille Où est…
  (`065a087c7`), Mélanger les couleurs (`cad950d89`), La Fabrique à gâteaux (`4b1bd7457`, gâteau vérifié une fois
  fini), Aiguillages (`f178898b9`), Point par point (`909130a1d`), La bonne couleur (`f75cc81a6`), Identifier les
  lettres (`080f5b365`, carte fausse bloquée, bulle pour réécouter), Échelle (`4539e04ab`, départ essayé bloqué),
  Cartes magiques (`f78963181`, en Magique seulement). Memory : cœurs abandonnés (décision du mainteneur).
- **Option « Avec cœurs / Sans cœurs »** (`b33d45d97`, validée) : mécanisme commun `LivesVariant`, fenêtre des
  variantes qui ne montre une ligne qu'avec les valeurs possibles après les choix du dessus, appliquée aux 9 jeux
  ci-dessus, guides français et anglais mis à jour.
- **CI du push de 17 h 15** (run `43905440185`) : **verte sur les 7 jobs** (13 min).

**Ordre du jour du mardi 17/11/2026** :
1. **Option « Avec cœurs / Sans cœurs » dans les 12 jeux plus anciens**, de la même manière que `b33d45d97`, un jeu
   à la fois : choix en dernier supplément de la variante (`LivesVariant.options(...)`, seulement là où les cœurs
   existent), `setWithLives` du jeu lu par le lanceur, guides français et anglais (phrase des cœurs, phrase « Sans
   cœurs », ligne de variante), tests ciblés (nombre de variantes, « Avec » et « Sans »), `allGamesTest` du jeu ;
   essai du mainteneur, puis commit. Jeux : Biboule Jump, Casse-brique, Course du regard, La bataille de l'espace,
   Survivre contre des robots, Défendre le château, Gobelets Pass Pass, Magic Potions, Dés, Apprends les Maths,
   Ordre, Répète après moi. **À signaler avant de coder** : les jeux où la partie ne finit que par la perte des vies
   (surtout les jeux d'action) ; il faudra une autre fin en « Sans cœurs » (proposition à valider par jeu).
2. Puis pousser le groupe et vérifier la CI.
3. **Après les vies** : retirer le bouton « Continuer » de l'écran des statistiques (demande du 16/11).
4. Ensuite : écrans **Zones d'intérêt** et **Parcours du regard** dans le style du nouvel écran des statistiques ;
   menu Échap des parties, graphisme et modernisation (réduit au volume et à Quitter en évaluation).
5. À la fin : faire fermer leurs parties à tous les tests, puis libération immédiate des objets simulés ; inventaire
   des sons ; notes de version 2.0.

## REPRISE DU LUNDI 16/11/2026 (bilan de la séance du vendredi 13/11/2026)

**Fait le vendredi 13/11/2026** (détail dans les fiches en bas) — **la revue des jeux est terminée** :
- **CI du 12/11 au soir vérifiée** (run `43249868413`) : verte. Inventaire des images recompté et commité
  (`655ae66e1`).
- **Fin du groupe 9**, chaque jeu essayé et validé par le mainteneur, un commit par jeu :
  - **La Fabrique à gâteaux** (`38defb218`) : couleurs refaites d’après une planche (proposition C) ;
  - **Mélanger les couleurs** (`b4e36c7ab`) : mélange de peinture (rouge, jaune, bleu), `PaintMix` ;
  - **Piano** (`11c7ff5d1`) : une octave droite, morceaux du domaine public (`Song`), fichiers MIDI retirés (deux
    morceaux protégés), réglage des couleurs des touches retiré de la page ;
  - **Bouteille** (`ed3d5246c`) : stand dessiné, Tout casser / La bonne couleur, sons par script ;
  - (poussés le 13/11 à midi : **CI verte sur les 7 jobs**, run `43428313975`)
  - **La pièce** (`8f1c922e9`) : vue d’un mur à la fois, Cherche / Explorer, 32 objets OpenMoji ;
  - **Blocs** (`a0972f51b`) : « Disparaissent dès qu’on les regarde / après une fixation », 3 × 3 / 5 × 5 / 8 × 8 ;
  - **Échelle** (`13a12c3f1`) : Libre (d’abord « Observer », renommé à la demande du mainteneur) / Viser, 3 / 4 / 5
    cordes, barreaux horizontaux, Biboule du Tir ; animaux sans doublon (les images par défaut ont chaque animal deux
    fois, avec et sans fond) ;
  - **Suivre le chemin** (`714c355db`) : la Biboule suit le regard dans une carte tirée au hasard (labyrinthe du
    Labyrinthe, `Maze` rendu public), Pièces / Clés (portes de couleur, coffre), 3 niveaux, 1 / 3 / 5 cartes ou sans
    fin, sons par script, 13 images retirées, catégorie Action.
- **Groupe 10 (GazePlay Eval et Eval Test)** : passage court, rien modifié, conforme aux règles communes ; une
  décision notée pour plus tard (menu Échap réduit au volume et à Quitter en évaluation, voir plus bas).
- **Inventaire des images** au 13/11 : 1 034 images livrées, 708 libres, 153 libres probables, 173 de source inconnue.
- **Diapos du projet** (artefact) refaites d’après les retours reçus (résultats d’abord, captures avant/après des jeux
  et des menus, technique en annexes) ; 2 diapos d’annexe ajoutées sur le retrait de Spring Boot. Copie vers Google
  Slides : conseil donné (Partager › Exporter › Envoyer vers Google Slides), question sur une présentation existante
  restée sans réponse.
- **Push du 13/11 au soir** (`ed3d5246c..714c355db` : La pièce, Blocs, Échelle, Suivre le chemin) : **CI PAS VERTE**
  (run `43451828508`). `build` (SpotBugs), `all-games` (61 entrées) et les 3 distributions sont verts ; les **deux jobs
  de tests (Java 25 et 26) annulés à 30 min** : `OutOfMemoryError` dans les tests de `gazeplay-games` (d’abord
  `SurviveAgainstRobotsTest`, qui passait jusqu’ici), puis la JVM bloquée jusqu’à la limite. **Hypothèse (non
  vérifiée)** : le problème de mémoire des tests analysé le 4/11 (les objets simulés de Mockito gardent les parties et
  leurs images) ; les 4 nouvelles classes de tests ont fait passer la suite au-dessus des 4 Go.
- **Non commité** : ces notes (`docs/suivi/REVUE_DES_JEUX.md`), à commiter avec la suite ou seules, sur demande.

**Ordre du jour du lundi 16/11/2026** :
1. **En priorité : la mémoire des tests** (décision du mainteneur du 13/11), pour remettre la CI au vert. D’après
   l’analyse du 4/11 (section « Mémoire des tests de `gazeplay-games` » plus bas) :
   1. mesurer d’abord : relancer localement les tests de `gazeplay-games` avec la sonde de mémoire (après chaque
      classe), pour confirmer l’hypothèse et voir le poids des nouvelles classes (`RoomTest`, `BlocksTest`,
      `LadderTest`, `FollowTest`) ; **aucun chiffre sans mesure** ;
   2. fermer les parties à la fin des tests qui les laissent tourner (minuteries qui se déclenchent après la fin de
      leur classe, le 4/11 : Casse-brique `lose`, Egg Game `hatch`, Space Game `lose`, Sprint Finish
      `startCountdown` ; à revérifier, les jeux ont été revus depuis) ;
   3. libérer les objets simulés après chaque classe (`Mockito.framework().clearInlineMocks()`, le 4/11 : de 2 920 à
      502 Mo en fin de suite) ;
   4. revenir à 3 Go dans `build.gradle` si les mesures le permettent ;
   5. tests en local, puis push sur accord et **CI verte sur les 7 jobs**.
   (Solution provisoire possible si besoin, à ne prendre que sur décision : monter la limite à 5 ou 6 Go.)
   **16/11 : étapes 1 à 4 faites, tests en local verts avec 3 Go** (détail dans « Mémoire des tests de
   `gazeplay-games` » plus bas) ; premier push (`9d876e2a8`) : plus de manque de mémoire, mais 1 échec (Survive) ;
   libération différée de 10 s, tests en local verts, deuxième push (`97cf6f25f`) : **CI verte sur les 7 jobs** (run
   `43840260631`, tests 11 min 30 sous Java 25 et 26). **Point 1 terminé.**
2. Puis, dans l’ordre prévu après la revue : retrait des limiteurs (**16/11 : fait**, voir « Retrait des limiteurs »
   plus bas) ; test instable
   `GazeplayEvalTest.shouldOfferToDoAGridAgainWithTheOralSupport` (une fois sous Java 26 ; **16/11 : corrigé dans le
   test** : `find()`, `imageTargets()` et `targetOf()` parcourent la scène sur le fil JavaFX (`onFx`), et non plus
   depuis le fil du test pendant que le jeu la modifie, cause de l’`IndexOutOfBoundsException` dans `collect()` ; le
   jeu ne change pas ; `GazeplayEvalTest` 3 fois de suite en local : 32 tests, 0 échec) ; refonte graphique de
   l’écran des statistiques ; menu Échap des parties (ancien engrenage), graphisme et modernisation, avec la réduction du menu
   en évaluation au volume et à Quitter (décision du 13/11, voir plus bas).
3. Toujours à garder en tête : inventaire des sons (pas fait), notes de version 2.0 (images de l’utilisateur à
   remettre, pas de migration), fusion de `GazePlayLearning` et numéro de version après la modernisation.
4. **Plus tard (demande du mainteneur du 16/11)** : retravailler les écrans **Zones d'intérêt** et **Parcours du
   regard**, ouverts par leurs boutons depuis l'écran des statistiques (mode avancé), dans le style du nouvel écran.
   **Après les vies dans les jeux (demande du 16/11)** : **retirer le bouton « Continuer »** de l'écran des
   statistiques.
5. **À la fin des autres tâches** (recommandation du 16/11, acceptée par le mainteneur) : faire fermer leurs parties
   (`dispose()`) à tous les tests qui en lancent (une quarantaine de classes de `gazeplay-games`, comme
   `CasseBriqueTest`, `EggGameTest`, `SpaceGameTest`, `SprintFinishTest` le 16/11), puis revenir à la libération
   immédiate des objets simulés dans `ClearMocksAfterEachClassListener` (594 Mo au plus haut au lieu de 1 462 Mo, voir
   « Mémoire des tests de `gazeplay-games` »).

## REPRISE DU VENDREDI 13/11/2026 (bilan de la séance du jeudi 12/11/2026)

**Fait le jeudi 12/11/2026** (détail dans « Avancement du jeudi 12/11/2026 » plus bas, et les fiches en bas) :
- **Groupe 8 terminé**, poussé, **CI verte sur les 7 jobs** (run `43226700659` ; 1 166 tests sous Java 25, 0 échec) :
  Diviseur avec Lapins devenu un thème (`14c916d0c`), Dés (`1844aadde`), Jeu de l’oie (`4143aea76`), Identifier les
  lettres (`252114cf9` + `b7648db96` ; voix de source inconnue gardées, issue #1741), Point par point (`5117d578a`).
- **Décision du mainteneur** : en local, seulement les tests ciblés de ce qu’on vient de faire ; le build complet et
  `all-games` sur GitHub une fois poussé.
- **Groupe 9 commencé**, chaque jeu essayé et validé par le mainteneur, un commit par jeu, **poussés le 12/11 au soir**
  à la demande du mainteneur (CI run `43249868413`, **à vérifier le 13/11**) :
  - **Gribouille** (`64cb86e24`) : dessiner au regard, crayon levé hors de la feuille, 8 couleurs ou arc-en-ciel,
    gomme, 3 épaisseurs, « Garder mon dessin » dans le nouveau dossier `Documents\GazePlay_Learning\dessins`
    (réglage Dossiers « Mes dessins ») ;
  - **Cartes à gratter** (`6f790a2a7`) : un vrai jeu à part de Blocs, une **pièce** déplacée par le regard qui gratte,
    image découverte à **90 %** (retour d’essai : 60 % au début) ;
  - **Cartes magiques** (`697204b74`) : Chercher ou **Magique** (l’image montrée, les cartes mélangées sous les yeux) ;
  - **Tartes à la crème** (`ea643a12b`) : la tarte s’écrase vraiment, après une fixation ou dès qu’on regarde, cibles
    immobiles ou qui bougent.
- **La Fabrique à gâteaux** (`Cakes`) : **fait mais NON COMMITÉ** (fiche en bas) : tout dessiné par le jeu (24 images
  et 3 sons retirés), parcours guidé sans menus, Copier le modèle (Facile / Normal / Difficile) ou **Libre** ; retour
  d’essai traité : bonbons seulement sur le dernier étage, **accessoire** (ruban, perles, cœurs) autour des étages du
  dessous. Tests ciblés verts (`CakesTest` 10, `GameHelpTest` 53), SpotBugs sans alerte.
- Diapos du projet (artefact) : 18 diapos, les crochets du comité d’utilisateurs et de l’extension restent à remplir.

**Point sur La Fabrique à gâteaux (remarque du mainteneur, 12/11 au soir)** : **revoir les couleurs des gâteaux,
certaines sont assez proches**. Constat à vérifier sur une planche : gâteau rose (250, 150, 150) et nappage rose
(236, 92, 150), gâteau chocolat (130, 78, 52) et nappage chocolat (108, 66, 36), nappage rouge (220, 36, 48) et nappage
rose ; sur le modèle en petit, ces écarts se voient encore moins. Proposition à faire : une planche de toutes les
couleurs (gâteaux et nappages, en grand et à la taille du modèle), des teintes bien séparées (par exemple gâteau
vanille, chocolat, fraise, pistache ; nappages chocolat blanc, caramel, framboise, myrtille, citron), à valider avant
de changer le code (`SPONGE`, `CREAM` dans `CakeFactory`).

**Ordre du jour du vendredi 13/11/2026** :
1. **La Fabrique à gâteaux** : planche des couleurs, proposition de couleurs bien distinctes, validation du mainteneur,
   correction (code, captures, vignette), essai du mainteneur, puis **commit** (avec ces notes). **13/11 : couleurs
   faites (proposition C, fiche en bas), essayé et validé par le mainteneur, commité.** Fait aussi le 13/11 : diapos
   refondues d’après les retours reçus (captures avant/après des jeux et des menus), inventaire des images recompté
   et commité (`655ae66e1`).
2. **Suite du groupe 9, dans l’ordre** : Mélanger les couleurs (`colorblend` ; **13/11 : fait, essayé et validé par le mainteneur,
   commité**, fiche en bas), Piano (**13/11 : fait, essayé et validé par le mainteneur, commité**, fiche en bas),
   Bouteille (`Bottle` ; **13/11 : fait, essayé et validé par le mainteneur, commité**, fiche en bas), La pièce
   (`Room` ; **13/11 : fait, essayé et validé par le mainteneur, commité**, fiche en bas), Blocs (`Blocks` ; **13/11 : fait, essayé et validé par le mainteneur, commité**, fiche en bas), Échelle (`Ladder` ; **13/11 : fait, essayé et validé par le mainteneur, commité**, fiche en bas), Suivre le
   chemin (`Follow` ; **13/11 : fait, essayé et validé par le mainteneur, commité**, fiche en bas).
3. Pour chaque jeu, comme toujours : état des lieux, **demander d’abord la règle voulue**, propositions validées,
   travail, tests ciblés, essai du mainteneur, puis un commit par jeu sur demande.
0. **D’abord : vérifier la CI** du push du 12/11 au soir (run `43249868413`, `5117d578a..ea643a12b` : Gribouille,
   Cartes à gratter, Cartes magiques, Tartes à la crème ; build complet et `all-games` avec les nouvelles variantes ;
   `package-macos` pas prioritaire).
4. **Pousser** à la fin du groupe 9 ou quand le mainteneur part (il le dit) : La Fabrique à gâteaux et la suite, puis
   vérifier la CI. **13/11 : groupe 9 terminé (Suivre le chemin commité, `714c355db`), tout poussé.**
5. Ensuite : groupe 10 (GazePlay Eval et Eval Test). **13/11 : passage court fait** (demande du mainteneur, rien
   modifié ; le lecteur avait déjà été revu les 29-30/10 et les 5-6/11) : anneau commun, délai avant sélection (son
   propre réglage, « Délai avant de pouvoir sélectionner sur un écran », appliqué à chaque écran), pause du menu Échap
   (délais, sons, vidéos, cibles), entrées, `formatVersion` 1, ressources libres, aide : conformes. **Une seule
   décision, notée pour plus tard** : voir « Menu Échap pendant une évaluation » ci-dessous. Après la revue : mémoire
   des tests, retrait des limiteurs, test instable `GazeplayEvalTest.shouldOfferToDoAGridAgainWithTheOralSupport` (une
   fois sous Java 26), refonte graphique de l’écran des statistiques, menu Échap des parties (ancien engrenage) : graphisme
   et modernisation.

**Menu Échap pendant une évaluation (décision du mainteneur du 13/11/2026, à faire avec la modernisation du menu
Échap, pas avant)** : en évaluation, le menu Échap ne montrera que **le volume et Quitter**. Aujourd’hui il montre les
réglages des jeux (durée de fixation, vitesse d’animation, taille des éléments, indicateur de progression, couleur de
fond, `GameContext.createControlPanel`) ; or les durées de fixation des grilles, de la croix et du bouton
« Commencer » viennent de l’évaluation (contrat du site), et la durée du menu ne change que l’écran de choix après
une grille, à son prochain affichage : l’examinateur croirait changer la passation. Les autres réglages n’auraient pas
d’effet dans Eval (hypothèse, non vérifiée). Points relevés au même passage, sans suite pour l’instant : les deux
entrées utilisent la vignette « Où est-il ? » (probablement jamais montrée, les évaluations s’ouvrant par leur propre
menu) ; restent ouverts la question RGPD, l’essai réel des vidéos lues par FFmpeg et le menu Échap sur tablette
(issue #1738).

## REPRISE DU JEUDI 12/11/2026 (bilan de la séance du mardi 10/11/2026 ; mercredi 11/11 férié)

**Fait le mardi 10/11/2026** (détail dans « Avancement du mardi 10/11/2026 » plus bas, et les fiches en bas) :
- **CI** du push du 9/11 au soir : verte (run `42655120593`). Avertissements de GitHub (Ubuntu 26, file d'attente
  macOS) : rien à changer tant que rien ne casse (décision du mainteneur).
- **Groupe 7 (jeux de réflexion) terminé**, chaque jeu essayé et validé par le mainteneur, un commit par jeu :
  Aiguillages (`8f54e8410`), Quatre en ligne, ancien Puissance 4 (`7b8b24941`), Morpion (`257a0dc3b`), Répète après
  moi, ancien Simon, avec les **vies homogènes** `GameStyle.lives` dans tous les jeux revus (`50af51bdc`), Ordre
  (`d9e0c07f3`), Pierre papier ciseaux (`aa9700baf`), Gobelets Pass Pass (`13b5d9102`), Magic Potions (`31501cf0b`).
  Deux pushs, **CI verte sur les 7 jobs** les deux fois (runs `42811913214` et `42843394071`).
- **Groupe 8 commencé : Apprends les Maths** (`Math101`) : **une seule carte** au lieu de 5 (catalogue : **62
  entrées**), 7 sujets, niveaux jusqu'à 10 / 20 / 100 ou par tables, jamais de 0, mauvaises réponses proches, chercher
  jusqu'à trouver ou 3 vies (au choix), fin après 5 / 10 / 20 opérations ou sans fin. **Essayé et validé**, commité et
  poussé le 10/11 au soir avec ces notes.
- **Tests en local** (demande du mainteneur, PC à 16 Go avec l'IDE et Tobii Experience ouverts) : un `build` suivi
  d'`allGamesTest` a été arrêté faute de mémoire. Désormais en local : `gradlew --stop`, puis
  `gradlew --no-parallel build` (13 min), puis `gradlew --no-parallel allGamesTest -PallGamesParallel=2` (10 min 30).
  La CI garde 4 jeux à la fois (valeur par défaut).
- **Vérifications du soir** : `build` complet **1 093 tests, 0 échec** ; `allGamesTest` complet **62 entrées, 0 échec**.
- Leçons notées : jamais de virgule dans un texte de traduction (séparateur du CSV) ; `setRotate` tourne autour du
  centre des limites (utiliser une transformation `Rotate`) ; mauvaises réponses jamais symétriques autour de la bonne.

**Ordre du jour du jeudi 12/11/2026** :
1. **Vérifier la CI** du push du 10/11 au soir (7 jobs, dont `all-games` avec 62 entrées et `package-macos`).
2. **Suite du groupe 8 (calcul et lettres), dans l'ordre** : **Diviseur** (`Divisor`, 10 dessins de lapins de source à
   confirmer, partagés avec Lapins), puis Lapins (`Rabbits`), Dés (`Dice`), Jeu de l'oie (`GooseGame`), Identifier
   les lettres (`Letters`), Point par point (`DotToDot`).
3. Pour chaque jeu, comme toujours : état des lieux, **demander d'abord la règle voulue**, propositions validées,
   travail, essai du mainteneur, puis un commit par jeu sur demande.
4. Ensuite : groupe 9 (Gribouille, Cartes à gratter, Cartes magiques, Tartes à la crème, La Fabrique à gâteaux,
   Mélanger les couleurs, Piano, Bouteille, La pièce, Blocs, Échelle, Suivre le chemin), puis groupe 10 (GazePlay
   Eval et Eval Test).

**Avancement du jeudi 12/11/2026** :
- **CI** du push du 10/11 au soir (run `42856046722`) : 6 jobs verts sur 7 ; `package-macos` jamais lancé (aucune
  machine macOS trouvée par GitHub, rien dans le code). **Décision du mainteneur** : macOS n'est pas prioritaire, on
  regarde à la CI du prochain push.
- **Diviseur** (`Divisor`) : propositions validées (une seule carte, Lapins devenu un thème ; fixation ou contact ;
  3 niveaux ; « Bravo » et le temps) ; lapins gardés après vérification de leur licence (fiche en bas) ; fait,
  `build` complet **1 110 tests, 0 échec**, `allGamesTest` du jeu 5 fois sans échec ; **essayé et validé par le mainteneur**, commité.
  Catalogue : 61 entrées. Lapins (`Rabbits`) n'est plus un jeu à revoir.
- **Dés** et **Jeu de l’oie** : validés et commités (`1844aadde`, `4143aea76`) ; Diviseur, Dés et Jeu de l’oie poussés
  à la demande du mainteneur. **CI** (run `43211702081`) : 6 jobs verts ; `test (26)` en échec sur
  `GazeplayEvalTest.shouldOfferToDoAGridAgainWithTheOralSupport` (`IndexOutOfBoundsException` dans `collect()` : le test
  parcourt la scène hors du fil JavaFX pendant que le jeu la modifie ; vert sous Java 25, GazePlay Eval inchangé depuis
  le 6/11) ; **job relancé : vert**. Test instable de plus, à ranger avec les points 7 à 10.
- **Décision du mainteneur (12/11/2026)** : en local, seulement les tests ciblés de ce qu’on vient de faire ; les tests
  généraux sur GitHub une fois poussé.
- **Identifier les lettres** (`Letters`) : fait (fiche en bas), **validé par le mainteneur**, commité en deux fois
  (`252114cf9`, les suppressions seules : un `git add` arrêté par un chemin déjà supprimé ; puis `b7648db96`, le reste) ;
  voix gardées pour l’instant, issue #1741 pour les remplacer.
- **Point par point** (`DotToDot`) : fait (fiche en bas), validé par le mainteneur, commité. **Groupe 8 terminé**
  (Apprends les Maths, Diviseur avec Lapins, Dés, Jeu de l’oie, Identifier les lettres, Point par point), poussé à la
  demande du mainteneur (on pousse à la fin d’un groupe ou quand il part). **CI** (run `43226700659`) : **verte sur les
  7 jobs** ; 1 166 tests sous Java 25 (rapports de la CI : 192 + 293 + 607 + 53 + 6 + 15), 0 échec, 2 ignorés.
- **Groupe 9 commencé : Gribouille** (`Scribble`) : propositions validées par le mainteneur, fait (fiche en bas), tests
  ciblés verts (`ScribbleTest` 11, `GameHelpTest` 49, `ConfigurationContextTest` 26) ; **essayé et validé par le mainteneur**, commité
  (`64cb86e24`, non poussé).
- **Cartes à gratter** (`ScratchCard`) : propositions validées (60 % gardé, couche argentée seulement, sans variante :
  Animaux, grattoir moyen, sans fin), fait (fiche en bas), tests ciblés verts (`ScratchCardTest` 8, `GameHelpTest` 50),
  SpotBugs sans alerte. **Essai du mainteneur** : découvrir à **90 %** au lieu de 60 % (« c'est le plaisir du jeu de
  gratter »), et **gratter avec une pièce** qu'on déplace ; fait, tests ciblés verts (`ScratchCardTest` 10) ;
  **essayé et validé par le mainteneur**, commité.
- **Cartes magiques** (`MagicCards`) : propositions validées, avec le **mode Magique** demandé en plus (anciennes grilles
  lues comme 4, 6, 6 et 9 cartes, Chercher, Animaux, sans fin), fait (fiche en bas), tests ciblés verts
  (`MagicCardsTest` 8, `GameHelpTest` 51), SpotBugs sans alerte ; **essayé et validé par le mainteneur**, commité.
- **Tartes à la crème** (`Creampie`) : propositions validées, avec les deux variantes demandées en plus (dès qu’on
  regarde, cibles qui bougent ; sans variante : Animaux, cibles moyennes, après une fixation, immobiles, sans fin),
  fait (fiche en bas), tests ciblés verts (`CreamPieTest` 8, `GameHelpTest` 52), SpotBugs sans alerte ; **essayé et validé
  par le mainteneur**, commité.
- **La Fabrique à gâteaux** (`Cakes`) : propositions validées (mode Libre gardé, toutes les images remplacées ;
  anciennes variantes lues comme Copier le modèle au même niveau, sans fin), fait (fiche en bas), tests ciblés verts
  (`CakesTest` 10, `GameHelpTest` 53), SpotBugs sans alerte. **Essai du mainteneur** : bonbons
  seulement sur le dernier étage (cachés sur les autres), un accessoire autour des étages du dessous ; fait ; **à
  réessayer**.
- **Installeur Windows** fait à la demande du mainteneur, pour l'envoyer : construit depuis `cd0d45d8b` (sans
  Diviseur) dans une copie de travail à part, supprimée ensuite ;
  `build\installeur-a-envoyer\gazeplay-learning-windows-x64-1.11.10-installer.exe` (332 078 749 octets, SHA-256
  `741f8282…cf8015`).

## REPRISE DU MARDI 10/11/2026 (bilan de la séance du lundi 9/11/2026)

**Fait le lundi 9/11/2026** (fiches en bas) :
- **GazePlay Eval** : formats des médias alignés sur le site GazePlay Eval (`246cf538c`, `docs/suivi/GazePlayEval.md` 24 ; `.m4a`, `.aac`,
  `.flv` et `.fxm` refusés à l'import).
- **Course du regard (Gaze Race)** : revue, validée, commitée et poussée (`e049e3dbc`). Groupe 6 terminé.
- **Groupe 7, trois jeux revus puis essayés par le mainteneur** :
  - **Labyrinthe** (`a15cfcae7`) : vrai labyrinthe à couloirs (3 × 5, 5 × 7, 7 × 9), nouveau labyrinthe à chaque fromage, fin
    après 3, 5 ou 10 fromages ou sans fin, 3 façons de déplacer. **Essai : rien à redire.**
  - **Jeu de taquin** (`f0e496bdc`) : toujours une solution, vraie case vide, 3 × 3 / 3 × 3 / 4 × 4, modèle à côté, Joconde gardée
    (domaine public, Wikimedia Commons). **Essai : « Mes images » retirée** (une image avec des parties transparentes donnait des
    pièces impossibles à choisir) ; 24 variantes.
  - **Embouteillage** (ancien « Rush Hour », nom d'un jeu commercial) : 90 parkings faits par script et classés par nombre de coups
    minimum (Facile 3 à 8, Normal 9 à 16, Difficile 17 à 27), choisir un véhicule puis une case allumée, bouton « Recommencer ».
    **Essai : la voiture à sortir porte une étoile, et les deux cases à atteindre sont marquées en rouge avec la même étoile.**
    Les parkings forment un ensemble fixe (30 par niveau, `data/rushHour/levels.txt`), tirés au hasard, jamais deux fois de suite.
- Test instable noté (point 10 des tests instables) : `GazeplayEvalTest.shouldCenterAVideoOfTheShapeOfItsArea`, un dépassement de
  délai dans un `build` local, passé seul et au `build` suivant.
- **Vérifications du soir** : `build` complet **959 tests, 0 échec** ; `allGamesTest` complet **66 entrées, 0 échec**.
- **État git** : Labyrinthe, Jeu de taquin, retrait de « Mes images » du taquin, Embouteillage et ces notes commités et poussés
  sur `addClaudeCode` le 9/11 au soir.

**Ordre du jour du mardi 10/11/2026** :
1. **Vérifier la CI** du push du 9/11 au soir (7 jobs, dont `all-games` et `package-macos`).
2. **Suite du groupe 7 (jeux de réflexion), dans l'ordre** : **Aiguillages** (`TrainSwitches`, 43 dessins de source à confirmer),
   puis Puissance 4 (`Connect4`), Morpion (`TicTacToe`), Simon, Ordre (`Order`), Pierre papier ciseaux (`RockPaperScissors`),
   Gobelets Pass Pass (`CupsBalls`), Magic Potions (`MagicPotions`).
3. Pour chaque jeu, comme toujours : état des lieux, **demander d'abord la règle voulue**, propositions validées, travail, essai du
   mainteneur, puis un commit par jeu sur demande. Les essais peuvent être groupés par deux ou trois jeux, comme le 9/11.
4. Ensuite : groupes 8 (calcul et lettres), 9 (création et divers), 10 (GazePlay Eval).

**Avancement du mardi 10/11/2026** :
- **CI** du push du 9/11 au soir : verte sur les 7 jobs (run `42655120593`, `package-macos` compris), comme les trois autres
  pushs du 9/11. Deux avertissements de GitHub : `ubuntu-latest` passe à Ubuntu 26 depuis le 19/10/2026, et les machines
  macOS arm64 peuvent attendre longtemps. **Décision du mainteneur** : ne rien changer tant que rien ne casse ; si un paquet
  apt manque, épingler `ubuntu-24.04` ; si `package-macos` est de nouveau annulé sans étape, essayer `macos-15`.
- **Aiguillages** (`TrainSwitches`) : revu (fiche en bas), puis retour du mainteneur (vitesse selon la durée de fixation,
  aperçu du prochain train avec le temps restant) ; **validé par le mainteneur le 10/11** ; pas encore commité.
- **Quatre en ligne** (`Connect4`, ancien « Puissance 4 », nom d'un jeu commercial) : revu (fiche en bas), propositions
  validées par le mainteneur ; **essayé et validé** (souris et Tobii), noms des niveaux de l'ordinateur corrigés ;
  commité (`7b8b24941`).
- **Morpion** (`TicTacToe`) : revu (fiche en bas), propositions validées par le mainteneur (ordi difficile : choix A) ;
  **essayé et validé**, commité (`257a0dc3b`).
- **Répète après moi** (`Simon`, ancien « Simon », nom d'un jeu commercial) : revu (fiche en bas), propositions
  validées par le mainteneur ; **essayé et validé**, commité.
- **Vies homogènes dans les jeux revus (demande du mainteneur, 10/11/2026 ; à confirmer après ses essais)** : un seul
  dessin, `GameStyle.lives` : **5 vies ou moins, des cœurs** (rouges pleins pour les vies restantes, vides pour les
  vies perdues, en haut à gauche) ; **plus de 5, un cœur, « restantes / départ » et une barre verte** qui raccourcit à
  chaque vie perdue. Course du regard, Casse-brique, Survivre contre des robots, La bataille de l'espace et Biboule
  Jump avaient déjà ces cœurs, chacun avec sa copie du code : ils utilisent le dessin commun (rien ne change à
  l'écran). Répète après moi : « Vies : 3 / 3 » remplacé par les cœurs. Défendre le château : cœurs en Difficile
  (5 vies), « 12 / 15 » et la barre en Facile (15) et Normal (10), à la place de son image de cœur et de « n / total »
  (`heart.png` retiré). Test `GameStyleLivesTest` ; captures regardées. Validé par le mainteneur et commité
  (`50af51bdc`), poussé avec Aiguillages, Quatre en ligne et Morpion ; CI verte sur les 7 jobs (run `42811913214` ;
  `test (25)` en 15 min 39 à cause d'une installation des paquets Ubuntu lente, 6 min au lieu de 28 s : les tests
  eux-mêmes ont duré le même temps qu'en Java 26).
- **Ordre** (`Order`) : revu à partir de 14 h 01 (fiche en bas), propositions validées par le mainteneur ; **essayé
  et validé**, commité (`d9e0c07f3`).
- **Pierre papier ciseaux** (`RockPaperScissors`) : revu (fiche en bas), propositions validées par le mainteneur ;
  **essayé et validé**, commité (`aa9700baf`).
- **Gobelets Pass Pass** (`CupsBalls`) : revu (fiche en bas), propositions validées par le mainteneur ; **essayé et
  validé**, commité (`13b5d9102`).
- **Magic Potions** (`Potions`) : revu (fiche en bas), propositions validées par le mainteneur ; essayé (sélection
  des fioles corrigée, 3 fioles gardées) et **validé**, commité. **Le groupe 7 est terminé.**
- **CI** du push du groupe 7 (`50af51bdc..31501cf0b`) : verte sur les 7 jobs (run `42843394071`).
- **Groupe 8, Apprends les Maths** (`Math101`) : revu (fiche en bas), propositions validées par le mainteneur
  (une seule carte, choix entre chercher jusqu'à trouver et 3 vies, jamais de 0) ; `build` complet **1 093 tests,
  0 échec** ; `allGamesTest` complet **62 entrées, 0 échec** ; **essayé et validé** par le mainteneur, commité.
- **Mémoire du PC** : un premier `build` suivi d'`allGamesTest` arrêté par Claude Code (mémoire vive du PC presque
  pleine, IDE et Tobii Experience ouverts). **Demande du mainteneur** : moins de JVM en même temps en local, la CI
  inchangée. `allGamesTest` prend `-PallGamesParallel=<n>` (4 par défaut, comme en CI) ; en local :
  `gradlew --no-parallel build` (13 min 6 s) puis `gradlew --no-parallel allGamesTest -PallGamesParallel=2`
  (10 min 28 s, au lieu d'environ 7 min à 4 jeux à la fois).

**Restent pour plus tard** (inchangé) : tests instables (points 7 à 10), mémoire des tests, retrait des limiteurs, refonte du menu
des jeux et de l'écran des statistiques, inventaire des sons, notes de version 2.0 ; tablette (#1738) ; raccourcis de jeux
(#1740).

## BILAN DE LA SÉANCE DU VENDREDI 6/11/2026 (reprise du lundi 9/11/2026)

**Lundi 9/11/2026 : reprise de la revue des jeux, sur Course du regard (Gaze Race)**, décalée de vendredi à lundi par le mainteneur.
**Fait le 9/11** : formats des médias d'Eval alignés sur le site (`docs/suivi/GazePlayEval.md` 24) ; **Course du regard revue, validée,
commitée et poussée** (fiche en bas) ; groupe 6 terminé. Groupe 7 (jeux de réflexion) : **Labyrinthe revu et commité**
(`a15cfcae7`), **Jeu de taquin revu et commité** (`f0e496bdc`), **Embouteillage (Rush Hour) revu** ; rien n'est poussé.
**Suite (décision du mainteneur du 9/11/2026) : la phase d'essai de ces trois jeux par le mainteneur, avant tout autre
jeu.** Ensuite : Train Switches.
Vérifier d'abord la CI du dernier push du 6/11. Tout est poussé sur `addClaudeCode`. Dernier `build` complet : **883 tests, 0 échec**.

**Médias illisibles, validés le 6/11/2026** (deux passations et le mode test, mainteneur ; fichiers relus) : temps de passage court,
bouton grisé, image de consigne illisible, même comportement en mode test et en vraie passation. Message
lisible et centré, gris correct. Fichiers de 0 octet (`test.mp4`, `test.png`) bien signalés. Bouton fermé : 6,0 s au regard et 6,2 s à
la souris sur une consigne à image, sans déclenchement (il en faut 4 : 1 s de délai et 3 s de fixation). Sur les consignes à vidéo, le
plus long séjour réel est de 3,9 s : même code, couvert par les tests avec une souris simulée. Commité et poussé le 6/11.

**Retour d'un utilisateur, fait et essayé le 6/11/2026** : le bouton Quitter des 4 écrans de menus (choix du mode, profils, jeux,
évaluations) demande « Voulez-vous vraiment quitter GazePlay Learning ? » (`MenuButtons.confirmedQuitButton`). Décision du mainteneur :
seul le clic valide ; Entrée et Échap annulent, et le clavier n'atteint pas « Quitter » (`MenuMessageDialog.confirmByClick`). Alt+F4
reste le moyen rapide de quitter ; si la question est ouverte, il ne ferme qu'elle.

**Retour du mainteneur, fait et essayé le 6/11/2026** : plus aucun terminal avec l'installeur. Les raccourcis lancent `javaw.exe`, et les
parties aussi. Installé et validé par le mainteneur : partie lancée du menu sans terminal, jeu des bulles joué au Tobii Eye Tracker 5.
L'installeur sur le disque (6/11, 13:35) ne contient ni la correction des raccourcis de jeux, ni l'anneau ci-dessous.

**Raccourcis de jeux des réglages : reportés par le mainteneur, issue [#1740](https://github.com/GazePlay/GazePlay/issues/1740).**
Correction commitée (`GameShortcut`, `52dec18f0`) et essayée sur de vrais `.lnk` ; restent le message du bouton « Générer » et les
essais depuis ce bouton.

**Évaluation « Test formats compatibles », préparée dans un autre terminal pour les retours sur le site, 6/11/2026** : passation
réussie au Tobii. Vidéo H.264 sans piste audio jouée sans erreur, image et `.wav` corrects. Le `.aiff` a été lu jusqu'au bout hors
évaluation, mais pas entendu dans une passation (case rouge choisie, c'est la jaune qui le joue). À noter : `fin_video` arrive 5,4 s
après `debut_video` pour une vidéo de 4 s. Hypothèse : chargement de FFmpeg à la première ouverture (0,2 à 1,3 s dans les passations
du jour, puis environ 20 ms), pendant lequel la vidéo n'est pas encore affichée.

**Anneau de fixation d'une évaluation, retour du mainteneur, fait et validé le 6/11/2026** : sur « Commencer », il faisait 5 px à côté
d'une bordure de 3 px de la même couleur. Minimum de 14 px sur le bord d'une cible (boutons, cases des petites grilles), comme sur une
grille 2×2 en plein écran (`EvalTarget.ringWidth`). La croix de fixation ne change pas.

**CI** : verte sur les 7 jobs jusqu'à `52dec18f0` (run `42222833553`), `package-macos` compris. Le repli apt (`00f78624f`) vise
`archive.ubuntu.com` dès le 2ᵉ essai : à revoir la prochaine fois que le miroir sera lent. Si `package-macos` est de nouveau annulé
sans étape, essayer par exemple `macos-15` (hypothèse : pas de machine `macos-latest` attribuée).

**Reprise de la revue, sur Course du regard (Gaze Race)**, dernier jeu du groupe 6, puis groupes 7 à 10. Comme toujours : état
des lieux, **demander d'abord la règle voulue**, propositions validées, puis le travail ; un commit par jeu, sur demande. Pas de
nouveau `.exe` sans demande.

**Nouveautés à connaître pour la revue des jeux** :
- Plus d'engrenage : le menu d'une partie s'ouvre avec Échap (`GameMenuPanel`). Les coins gardés libres pour l'engrenage (Où est-ce,
  Bulles, Opinions, Fleur de nombres) sont à libérer à la refonte du menu.
- Pointeur de la souris géré par l'écran de partie (`GameCursor`) : aucun jeu n'a à s'en occuper.
- En mode Tobii + souris, le mélange des deux entrées sur une même cible n'est pas à gérer (décision du mainteneur) : dans Bulles et
  `ProgressButton`, l'anneau repart de zéro quand la seconde entrée arrive, et c'est accepté.

**Restent ouverts** :
- La tablette : issue [#1738](https://github.com/GazePlay/GazePlay/issues/1738), à faire quand un appareil sera disponible.
- Le lancement réel des vidéos par FFmpeg sur les plateformes autres que Windows.
- Les sons des évaluations restent sur JavaFX Media. Depuis le 9/11/2026, `.m4a`, `.aac`, `.flv` et `.fxm` sont refusés à l'import :
  même liste que le site, et le message `EvalUnsupportedMedia` la donne (`docs/suivi/GazePlayEval.md` section 24). Reste un écart : le site
  refuse les WAV autres que 16 bits, GazePlay Learning ne les contrôle pas.
- La cause des échecs de JavaFX Media (mise à jour Windows du 14/10/2026 : hypothèse non prouvée).

**À faire après la revue des jeux** : graphisme du menu Échap des parties et de l'écran des statistiques, mémoire des tests, retrait
des limiteurs, tests instables, inventaire des sons, notes de version 2.0 (détail dans les sections suivantes).

## AVANCEMENT DU JEUDI 5/11/2026 : retours sur GazePlay Learning Eval (commité et poussé, sauf la fin du retour 4)

**Retour 1 : l'engrenage cache des images** quand une évaluation en affiche beaucoup. Décisions du mainteneur : on retire
l'engrenage de **tous les jeux et des évaluations** ; le menu s'ouvre et se ferme avec **Échap** ; aucun message à l'écran,
le geste est expliqué dans l'aide ; plein écran changeable dans les jeux, **grisé dans les évaluations**. Pas de graphisme
aujourd'hui : le panneau garde son contenu, avec un bouton « Fermer ». **Rien pour la tablette sans appareil pour essayer :
issue [#1738](https://github.com/GazePlay/GazePlay/issues/1738)** ; d'ici là, un poste sans clavier ne peut plus ouvrir le
menu. Détail : `docs/suivi/GazePlayEval.md` section 18. **Essayé et validé par le mainteneur** (Bulles au Tobii seul : pause, menu,
fermeture à la souris, reprise au regard, statistiques et carte de chaleur corrects ; évaluations sans souci).

**Retours 2 et 3 : dossiers des passations.** Tout dans le dossier de la passation, plus rien dans `statistics` pour une
évaluation ; bouton des statistiques vers la passation ; dossiers par jour puis `<date>_<heure>_<évaluation>`. Détail :
`docs/suivi/GazePlayEval.md` section 19. Essayé par le mainteneur (passation complète, interrompue, règles `Tout` et `BonneReponse`).

**Retour 4 : médias illisibles.** Message à l'examinateur et lecture des vidéos par FFmpeg (`EvalVideoPlayer`) essayés et validés
par le mainteneur au Tobii le 5/11/2026 (passation de 14:03 : 6 vidéos, aucune `erreur_media`, image centrée et fluide, pause,
son calé, coupure nette ; message vu en mode test) ; `docs/suivi/GazePlayEval.md` sections 20 et 21. Décision du
mainteneur : on ne change rien sur le site. La relance automatique d'une vidéo n'est plus nécessaire pour l'instant. Même comportement en vraie passation et en mode test (décisions du mainteneur) :
vidéo, son ou image d'une consigne, avec un temps de passage, message puis écran suivant après 5 s même si ce temps est plus court, bouton « Commencer » désactivé et grisé avec ou sans temps ; sans temps, le message reste et donne
la touche Espace ; sur une grille, message 3 s et elle continue ; pas de message sur la carte de fin. **Cette règle n'est pas encore
commitée, et ses derniers ajouts sont à essayer** (voir la reprise ci-dessus). Sous Windows, JavaFX Media peut garder ouvert un son
illisible après `dispose()` : sans effet sur une passation, le nettoyage de `GazeplayEvalTest` réessaie donc pendant 10 s au plus.

**Retour 5 : carte de chaleur et pointeur** (`docs/suivi/GazePlayEval.md` section 22). Avec l'option de cacher les images, le fond de la
carte est pris à l'affichage de la grille. Pointeur de la souris sur l'écran des parties, jeux et évaluations (`GameCursor`) :
toujours visible en mode souris ; caché sauf quand elle bouge en mode `tobii` ; il suit la dernière entrée utilisée en mode
`tobii_and_mouse`, et une souris cachée ne joue plus. Essayés et validés par le mainteneur.

**Retour 6 : écran des statistiques** (`docs/suivi/GazePlayEval.md` section 22). Titre et « i » d'explication au-dessus de la carte de chaleur
et du graphique, même hauteur pour les deux. Essayé et validé par le mainteneur (« ça fait le travail »). Le
reste de l'écran attend sa refonte.

**Retour 7 : comprendre les fichiers de résultats.** Sixième carte du menu des évaluations, qui ouvre une fenêtre décrivant chaque
fichier, ses colonnes, ses valeurs et son usage (`docs/suivi/GazePlayEval.md` section 22). Validé par le mainteneur.

## BILAN DE LA SÉANCE DU MERCREDI 4/11/2026

**État laissé le 4/11/2026 au soir** : tout est commité et poussé sur `addClaudeCode`. Dernier `build` complet suivi de
`allGamesTest` (avant le dernier commit, qui ne touche que la documentation) : **809 tests, 0 échec ; 66 entrées, 0 échec**.

**Fait le 4/11/2026** (chaque jeu essayé et validé par le mainteneur) :

| Commit | Quoi |
|---|---|
| `0e4ec384b` | Les Dés et les Lettres suivent la durée de fixation des réglages ; clic de l'engrenage à 2 s |
| `4400fb833` | Tests : 4 Go de mémoire ; bibliothèque audio de Windows gardée chargée dans leur JVM |
| `c25317d3e` | Réglage « temps avant sélection » (1 s par défaut, regard bloqué aussi) ; tous les anneaux partent du haut, sens des aiguilles d'une montre ; anneau visible sur les cartes cachées de Memory |
| `11c1ab4ef` | Ninja : fruits à suivre et à couper en deux ; fenêtre des variantes à plusieurs rangées |
| `965487856`, `789bb0f90` | Jeu de la taupe (taupes, Biboules ou Mes images ; zone de chaque trou resserrée après l'essai à la souris) ; limiteurs rendus à Ninja |
| `eaae774c3` | Tir : musique livrée avec le jeu (elle était téléchargée à la première partie) |
| `9f32d5a24` | Biboule Jump : 3 vies, niveaux, même saut sur tout écran, plus de record |

La suite (retours du 5/11, reprise du 6/11) est dans les sections en haut de ce fichier.

**À vérifier à la reprise** : la CI des commits du 4/11 au soir. Celle de `965487856` (run 41857896054) est en échec pour
une seule raison : `package-macos` annulé après 15 min sans exécuter aucune étape (cause inconnue) ; les 6 autres jobs sont
verts. Si le job macOS est de nouveau annulé sur les commits suivants, chercher pourquoi.

**À faire après la revue des jeux** : voir la section suivante et la liste du 4/11 (mémoire des tests, retrait des
limiteurs, refonte de l'engrenage et de l'écran des statistiques, tests instables, inventaire des sons, notes de version 2.0).

## AVANCEMENT DU MERCREDI 4/11/2026 (commité et poussé)

**Travail à faire après la revue des jeux** (en plus de la liste plus bas) : la mémoire des tests (section « Mémoire des
tests de `gazeplay-games` ») ; **retirer les limiteurs de temps et de score** (décision du mainteneur du 4/11/2026 : le
laboratoire ne s'en sert plus, chaque jeu revu a ses propres fins) : les 2 lignes des réglages, `startScoreLimiter`,
`startTimeLimiter`, leurs appels dans les jeux, les clés `LIMITER_*` de `Configuration` (les anciens fichiers de réglages
restent lisibles, comme pour `QUIT_KEY`) ; aucun fichier de résultats ne change. D'ici là, ne pas les rétablir dans Bulles,
Egg Game, GazePlay Eval, Tir et La bataille de l'espace. Le blocage du regard pendant le temps avant sélection a été essayé au Tobii et validé par le
mainteneur.

CI de `28487a21b` : verte. **Ninja** revu (voir sa fiche), essayé et validé par le mainteneur. Quatrième règle (durée
de fixation) : Dés et Lettres corrigés, clic de l'engrenage à 2 s. Tests : mémoire analysée et limite à 4 Go (section
« Mémoire des tests », suite à décider) ; plantage audio de la JVM des tests (point 7) identifié et corrigé, à surveiller.
Memory : anneau visible sur les cartes cachées. Cinquième et sixième règles (temps avant sélection, sens de l'anneau) ;
le temps avant sélection ne s'applique qu'aux jeux qui avaient déjà ce blocage (décision du mainteneur). **Jeu de la
taupe** revu (voir sa fiche), essayé et validé par le mainteneur. **Biboule Jump** revu (voir sa fiche), essayé et
validé par le mainteneur. Musique du Tir livrée avec le jeu. Ensuite : Gaze Race.

## REPRISE DU MERCREDI 4/11/2026 (bilan de la séance du mardi 3/11/2026)

**État laissé le 3/11/2026 au soir** : tout est commité et poussé sur `addClaudeCode`, dernier commit `28487a21b`.
Rien en cours dans la copie de travail, à part ce bilan. Dernier `build` complet suivi de `allGamesTest` (66 entrées) :
réussis, 0 échec (avant la correction du rebond du Casse-brique, vérifiée ensuite par ses tests et son lancement
seul). CI : verte jusqu'à `8609c0f67` (run 41655428200) ; **celle de `28487a21b` (run 41668084609) était en cours :
à vérifier à la reprise**.

**Fait le 3/11/2026** (un commit par point, chacun essayé et validé par le mainteneur) :

| Commit | Quoi |
|---|---|
| `efaee9596` | Tir : Biboule modernisée (version A, bouche et ailes d'origine), dans le Tir seulement ; vignette refaite |
| `e737d5465` | Survivre contre des robots : une seule carte, 3 vies, 3 décors au hasard, modes sans fin / temps / nombre de robots |
| `ac18c2e01` | Passe sur les jeux déjà revus pour les deux nouvelles règles (aide avec valeurs concrètes, pas de choix d'entrée dans les variantes) |
| `e56673de2` | La bataille de l'espace (Space Game) : 3 vies, boss de 15 / 30 / 50 points de vie, fond de nuit, nom français |
| `faf782014` | Défendre le château (Tower Defense) : fins de partie, niveaux, vagues gardées, anneau, boutique et rôle de la tour bleue |
| `334114085` | Bouteilles : le jeu démarre de nouveau (image `restart.png` retirée avec Space Game) |
| `8609c0f67` | `ProgressButton` dessine l'anneau de fixation (plus l'ancien cercle jaune) dans tous les jeux ; l'image ne tremble plus |
| `28487a21b` | Casse-brique revu (3 vies, 3 niveaux, 4 dessins, fond dessiné ou « Mes images » sous un voile clair qui s'efface, balle qui rebondit en haut de l'écran) **et un seul dossier d'images pour tous les jeux** (`Documents\GazePlay_Learning\images`, réglage « Mes images » ; coloriages à part ; dossier `files`, `FILE_DIR` et `CustomFileChooser` retirés ; raccourcis dans `raccourcis`) |

**Leçon du 3/11** : après avoir retiré des ressources, chercher par nom de dossier **et** de fichier, et lancer
`allGamesTest` **complet** (les Bouteilles lisaient une image de Space Game).

**À faire mercredi, dans l'ordre** :

1. Vérifier la CI de `28487a21b`.
2. **Continuer la revue, groupe 6** : **Ninja**, puis Taupes (Whac-A-Mole), Biboule Jump, Gaze Race. Pour chaque
   jeu : état des lieux, **demander d'abord la règle voulue**, propositions validées, puis le travail ; appliquer les
   règles de chaque jeu (aide avec valeurs concrètes, pas de choix d'entrée dans les variantes, anneau de fixation
   partout) ; **variante « Mes images »** pour un jeu qui lit des images de l'utilisateur (Ninja lit déjà le dossier
   commun par `Portrait`, avec repli sur ses images) ; un commit par jeu, sur demande.
3. Jeux pas encore revus qui lisent le dossier commun sans variante (à leur passer une variante lors de leur revue) :
   Cartes magiques, Tarte à la crème, Échelle, Taupes, Ninja, Diviseur, Blocs, Lettres.
4. Toujours à la fin de la revue : refonte de l'engrenage des jeux **et** de l'écran des statistiques ; tests
   instables (points 7 à 10 : plantage d'une JVM de test, deux tests de GazeplayEvalTest dont celui des vidéos du
   9/11, `EggGameTest`) ; inventaire des sons ;
   notes de version 2.0 (les utilisateurs remettent leurs images dans le nouveau dossier commun).

## REPRISE DU MARDI 3/11/2026 (bilan de la séance du lundi 2/11/2026)

**État laissé le 2/11/2026 au soir** : tout est commité et poussé (demande du mainteneur), y compris le **jeu « Tir »**
(Shoot The Biboules et Shoot The Robots réunis, voir sa fiche), **pas encore essayé par le mainteneur**, et la copie de
sauvegarde de la Biboule d'origine. Dernier `build` (avec tous les nouveaux dessins du Tir) : **694
tests, 0 échec** ; `allGamesTest` complet un peu avant : **67 entrées, 0 échec** ; le Tir relancé 3 fois ensuite
avec ses nouveaux dessins : OK. CI des commits du soir : à vérifier à la reprise.

**Fait le 2/11/2026** (un commit par jeu, chacun essayé et validé par le mainteneur, CI verte) :

| Commit | Quoi |
|---|---|
| `bcb5482a4` | Sounds Of Life : un seul son à la fois (le son en cours est coupé) |
| `daa00a531` | Spot The Differences : option « Avec / Sans anneau de fixation » |
| `559b034be` | Flower Of Numbers (règle du total, 3 modes, images dessinées) |
| `e21decc27` | Bilan, clés de traduction inutilisées retirées, installeur essayé sur un autre PC (il marche, Tobii compris) |
| `d82b754e2` | Opinions (images de l'utilisateur seulement, « J'aime / Je n'aime pas », fichier `-opinions.csv`) ; fenêtre des variantes : message et « Commencer » grisé sans image de l'utilisateur |
| `31c7bb394` | Sprint Finish (une carte, seul au clavier ou au regard, à deux ; cartes au hasard ; chiens en diagonale) |
| `e71b88a5b` | Bubbles (une carte « Bulles », image à découvrir sous 36 vitres, éclatement immédiat ou après fixation) |
| `9534f5792` | Egg Game (une carte, sans fin, rester sur l'œuf suffit) ; recherche du menu sans accents ni « œ » ; nouvelle tâche de fin : refonte de l'écran des statistiques |

**Décision du mainteneur du 2/11/2026 au soir, sur la Biboule** : planche de 3 propositions
(`build/game-screenshots/propositions/biboule-propositions.png`, script `biboule_proposals.py` copié à côté) :
**le mainteneur aime la version A (« fidèle modernisée » : ombres douces, contour fin de la couleur, joues roses), mais
avec la bouche d'origine** (la petite bouche ouverte en « 3 » couché, rose, de la Biboule du laboratoire) **et les ailes
d'origine, plus détaillées** (feuilles avec leur nervure centrale et leurs nervures latérales, contour foncé). Rien n'est
appliqué : à faire demain, sur sa demande. **Copie de sauvegarde de la Biboule d'origine** (demande du mainteneur :
c'est la mascotte, pouvoir revenir en arrière) : `outils/ressources/biboule-originale/` (34 dessins de tous les jeux où
elle apparaît, rangés par jeu, avec un `LISEZMOI.txt` ; non livrés, non commités pour l'instant).

**Avancement du mardi 3/11/2026** (non commité) : CI des commits du 2/11 verte (run 41483667774). Point 1 fait : la
version A avec la bouche et les ailes d'origine, validée par le mainteneur, est dans le Tir **seulement** (décision du
mainteneur : les autres jeux gardent la Biboule d'origine pour l'instant ; voir la fiche du Tir). Point 2 en partie :
Tir regardé en vraie fenêtre avec tous les nouveaux dessins (`build/game-screenshots/essai2/shooter/`, Biboules,
souris), vignette `shootTheBiboules.png` refaite (capture du 3/11, nouvelle cage, baguette et Biboules) ;
`ShooterGameTest` et `GameHelpTest` réussis. **Essai du mainteneur le 3/11 : tout est bon** (Tir validé, avec la
nouvelle Biboule). Commité et poussé : `efaee9596`. Point 3 : **Survive Against Robots** revu (règle du mainteneur,
une seule carte, 3 vies, 3 décors au hasard ; voir sa fiche), **essayé et validé par le mainteneur le 3/11**,
commité et poussé (`e737d5465`). Puis, à la demande du mainteneur, **passe sur les 23 jeux revus** pour ses deux
nouvelles règles (section « Deux règles de plus pour chaque jeu ») : aide de Frogs Race précisée, mode « seul au
clavier » de Sprint Finish retiré ; essayé et validé par le mainteneur, commité et poussé (`ac18c2e01`). **Space Game**, maintenant « La bataille de l'espace » en français, revu (règle du mainteneur : 3 vies, boss de 15 / 30 / 50 points de vie, fond de nuit ; voir sa fiche), essayé et validé par le mainteneur, commité et poussé ; puis **Défendre le château** revu (règle du mainteneur, voir sa fiche), essayé et validé par le mainteneur (souris et Tobii), commité et poussé ; puis **le Casse-brique** revu (règle du mainteneur, voir sa fiche ; voile clair sur « Mes images », balle qui rebondit en haut de l'écran), et **un seul dossier d'images pour tous les jeux** (`images`, coloriages à part ; dossier `files` retiré, voir « Règles pour chaque jeu »), essayés et validés par le mainteneur, commités et poussés ; ensuite : Ninja.

**À faire mardi, dans l'ordre** :

1. **[Fait le 3/11, Tir seulement]** **Biboule** : refaire la version A avec la **bouche d'origine** et les **ailes d'origine** (détaillées), la montrer
   au mainteneur ; une fois validée, la
   mettre dans le jeu « Tir » (`data/shooter/biboule/images/Blue.png` à `Red.png`, dessinée par
   `outils/ressources/make_shooter_images.py`, aux mêmes proportions 500 × 400). **Demander** s'il faut aussi la mettre
   dans les autres jeux où la Biboule apparaît (Pet, Horses, Frogs Race, Biboule Jump…), pour qu'elle soit la même
   partout.
2. **Jeu « Tir »** (commité le 2/11 au soir) : vérifier la CI, regarder le jeu en vraie fenêtre avec les nouveaux
   dessins (robots, soucoupe, cage, éclairs, baguette, canon), refaire la vignette
   (`data/common/Thumbnails/shootTheBiboules.png`, encore une capture avec l'ancienne cage et l'ancienne baguette) ;
   puis **essai du mainteneur** (souris et Tobii : tir immédiat et après fixation, les 5 fins) ; corrections dans un
   nouveau commit sur sa demande.
3. **Continuer la revue, groupe 6** (jeux de tir et d'action) : **Survive Against Robots (×2)**, puis Space Game,
   Tower Defense, Casse-Brique, Ninja, Whac-A-Mole, Biboule Jump, Gaze Race. Chaque jeu : état des lieux, **demander
   la règle voulue d'abord**, propositions validées, puis le travail ; un commit par jeu sur demande.
4. Toujours à la fin de la revue : point 6 (refonte de l'engrenage **et** de l'écran des statistiques), points 7 et 8
   (plantage de la JVM des tests du 30/10 ; test GazePlay Eval en échec une fois le 2/11, revenu à la normale).

## REPRISE DU LUNDI 2/11/2026 (bilan de la séance du vendredi 30/10/2026)

**État laissé le 30/10/2026 au soir** : tout est commité et poussé sur `addClaudeCode`, dernier commit `2e1957327`
(Pet). Rien en cours dans la copie de travail, à part ce bilan (`docs/suivi/REVUE_DES_JEUX.md`, `CLAUDE.md`). `build` :
**634 tests, 0 échec** ; CI verte pour tous les commits du jour, `2e1957327` compris (run 41082263427, 7 jobs).

**Fait le 30/10/2026** (un commit par point, chacun validé par le mainteneur, CI verte) :

| Commit | Quoi |
|---|---|
| `82774206c` | Eval : liste prioritaire 1 à 5 (plus de touche pour quitter ni de `QUIT_KEY`, réglages allégés, carte d'aide, bouton « Commencer » du formulaire, souris permise sur le formulaire en « Tobii seul », carte du site GazePlay Eval) et revue du lecteur |
| `67f6b871b` | Frogs Race (grenouilles dessinées, couloirs, Facile / Normal / Difficile, classement) |
| `f72d4c334` | Horses (une carte avec Horses Simplified, adversaires ordinateur, dé équitable) et **aide des jeux** (« i » de la fenêtre des variantes ; fenêtre « Lancer le jeu » pour un jeu sans variante) |
| `1029042bb` | Memory (6 entrées en une carte, `GroupedGameVariant`) et **fenêtre des variantes des jeux revus** (boutons qui choisissent, « Commencer », boutons radio en bas, écart de 28 px) |
| `5d44c5b15` | Sounds Of Life (décors dessinés, animaux OpenMoji, zèbre et girafe, 21 sons crédités, nom de l'animal, anneau) |
| `71d75fed4` | Spot The Differences (8 scènes dessinées par script, Facile / Normal / Difficile = 3, 5, 7 différences, indice après 20 s, images enchaînées) |
| `2e1957327` | Pet (4 pièces dessinées, jauges Faim / Propreté / Jeu de 2 minutes, Biboule triste et bulle, activités claires, plantage corrigé) |

**Installeur Windows construit le 30/10/2026** pour un essai sur un autre PC (Jeux et Évaluations) :
`build/distributions/gazeplay-learning-windows-x64-1.11.10-installer.exe` (296 Mo, Java 25 et JavaFX compris,
SHA-256 `81c3bcaa…f0d2a6`, construit depuis `2e1957327` ; `gradlew generateWindowsInstaller`). Non signé
(avertissement SmartScreen attendu). **Première installation réelle par l'installeur** (jamais testée avant).

**Avancement du lundi 2/11/2026** (non commité) :
- Point 1 : **installeur essayé par le mainteneur sur un autre PC, avec l'oculomètre : il fonctionne** (noté dans
  `CLAUDE.md`).
- Point 2 : Pet au regard validé tel quel ; Spot The Differences validé, avec une **option demandée : anneau de
  fixation visible ou non** (fait, voir sa fiche) ; Sounds Of Life : deux sons pouvaient se superposer, le son en
  cours est maintenant coupé (fait, voir sa fiche).
- Point 4 : Flower Of Numbers revu (propositions validées, tout fait, voir sa fiche) ; reste l'essai du mainteneur.
  Ensuite : Opinions (revu le 2/11, essayé et validé par le mainteneur, commité `d82b754e2`) ; Sprint Finish :
  revu, validé et commité le 2/11 (`31c7bb394`) ; Bubbles : revu, essayé et validé le 2/11, commité `e71b88a5b` ;
  Egg Game : revu, essayé et validé le 2/11, commité `9534f5792` ; groupe 6 (jeux de tir et d'action) : Shoot The
  Biboules et Shoot The Robots réunis en « Tir », revus le 2/11 (règle du mainteneur, voir leur fiche), en attente
  de l'essai du mainteneur ; puis Survive Against Robots.
  Un test de GazePlay Eval en échec une seule fois : point 8 ci-dessous, à surveiller.
- Point 3 : clés `Spot all the differences` et `Differences found` retirées (décision du mainteneur), des deux
  `multilinguism.csv` (application et tests) ; aucun code ne les lisait.

**À faire lundi, dans l'ordre** :

1. **Retours de l'essai sur l'autre PC** (si le mainteneur l'a fait) : installation, premier lancement (dossier
   `Documents\GazePlay_Learning`), jeux revus (fenêtre des variantes, « Commencer », aide « i », Pet avec « Lancer le
   jeu »), son, Tobii (calibrage dans Tobii Experience), Évaluations (import de `Tests sons et
   vidéos-gazeplayEval.zip`, formulaire, passation, résultats dans `Documents\GazePlayLearning_Eval\Eval<n>_<date>`,
   « Tester une évaluation », aide, carte du site). En cas de problème : `Documents\GazePlay_Learning\gazeplay.log` et
   `%LOCALAPPDATA%\CrashDumps`. Corriger ce qui est trouvé avant de continuer la revue ; noter le résultat de
   l'installation réelle dans `CLAUDE.md` (« L'installation réelle n'a pas été testée »).
2. **Retours du mainteneur sur les jeux du jour**, à corriger s'il y en a : Sounds Of Life (les 15 sons de Commons
   ont été choisis sur leur titre, **sans écoute** : à écouter, surtout poisson, pieuvre, crabe, dauphin, girafe) ;
   Spot The Differences (difficulté du niveau Difficile, réglable dans `outils/ressources/make_spotdifferences_images.py`) ;
   Pet au regard (marge autour de la bouche pour la cuillère, 3 s de douche pour laver).
3. **Question en attente** : retirer de `multilinguism.csv` les clés `Spot all the differences` et
   `Differences found`, qui ne servent plus depuis la revue de Spot The Differences ?
4. **Continuer la revue** (groupe 5, « Jeux à images à risque ») : **Flower Of Numbers** (21 images à risque, dont
   billets et pièces en euros), puis Opinions, Sprint Finish (×2), Bubbles (×2), Egg Game (×2) ; ensuite le groupe 6
   (jeux de tir et d'action). Chaque jeu : les 8 étapes de la marche à suivre ci-dessous (état des lieux et
   propositions validées avant tout changement ; aide du jeu ; fenêtre des variantes des jeux revus ; un commit par
   jeu sur demande).
5. Toujours à la fin de la revue : points 6 (refonte de l'engrenage et de l'écran des statistiques), 7 (plantage de la JVM des tests du
   30/10 vers 11 h 19, pas revenu depuis) et 8 (test GazePlay Eval en échec une fois le 2/11) de la liste
   ci-dessous.

## Liste prioritaire du 29/10/2026 (points 1 à 5 faits et commités le 30/10/2026 ; points 6 et 7 pour la fin)

**À faire avant de commencer la famille suivante (Frogs Race).** Rien n'est codé : chaque point passe par les étapes
habituelles (vérifier, faire, tester, montrer, commit sur demande).

**État laissé le 29/10/2026** : dernier commit `475853c04` (Coloring). **Non commité** : la revue du lecteur GazePlay
Eval (fiche plus bas : graphisme, anneau de fixation, cartes), `MenuMessageDialog` (fenêtres de l'import et de la
langue), la touche Retour arrière du formulaire, le message de plein écran retiré. Le mainteneur ne les a pas encore
essayés en vrai (sauf ce qu'il a signalé). **Ne rien commiter pour l'instant** (décision du mainteneur du
29/10/2026 : d'autres changements d'Eval vont venir) ; commit seulement quand il le demandera.

1. **[Codé le 30/10/2026 ; essai du mainteneur le 30/10 : évaluation quittée par l'engrenage, `session.json` vérifié]** Retirés : les deux lignes des réglages et
   `buildQuitKeyChooser`, `GameContext.createQuitShortcut` et `isTyping` (et leurs appels dans `GameMenuController`
   et `ReplayingGameFromJson`), l'exception de `blocksGameInput` (tout le clavier est arrêté menu ouvert), la
   traduction, la clé `QUIT_KEY` de `Configuration`. Fait vérifié : `ApplicationConfig` garde les clés inconnues ; un
   ancien fichier avec `QUIT_KEY` se lit et s'enregistre, la clé y reste sans servir
   (`ConfigurationTest.shouldReadAndSaveAFileWithTheRemovedQuitKey`). Aucun jeu ne lisait la clé.
   **Retirer le réglage « Bouton pour quitter » (QuitKey) et son fonctionnement.** Raison : dans les jeux et les
   évaluations, l'engrenage bleu en bas à gauche mène déjà à la page des statistiques puis au menu principal associé.
   - Où : la ligne `QuitKey` des réglages, deux fois (`ConfigurationContext` : section Jeux vers la ligne 192, section
     Évaluations vers la ligne 293) et `buildQuitKeyChooser` ; le raccourci `GameContext.createQuitShortcut` (et
     `isTyping`, ajouté le 29/10 pour le formulaire d'Eval) ; l'exception de la touche « quitter » dans
     `GameContextFactory.blocksGameInput` (le clavier sera entièrement bloqué pendant que le menu est ouvert) ; la
     traduction `QuitKey` ; les tests qui en parlent ; la mention dans `docs/suivi/GazePlayEval.md` (« la touche quitter
     quitte aussi une évaluation »).
   - **Retirer aussi la clé `QUIT_KEY` de `Configuration`** (décision du mainteneur du 29/10/2026 : elle ne sert plus) :
     propriété, accesseurs, valeur par défaut. Vérifier avant qu'aucun jeu ne la lit pour autre chose, et qu'un fichier
     `GazePlay.properties` existant qui contient encore `QUIT_KEY` se lit sans erreur (clé inconnue ignorée ; regarder
     `ConfigurationSource`, `LegacyConfigurationKeys` et l'écriture atomique : la clé peut rester dans les fichiers déjà
     écrits ou disparaître au prochain enregistrement, les deux conviennent). Ajouter un test de lecture d'un ancien
     fichier avec `QUIT_KEY`.
   - Vérifier en vrai qu'on sort bien de chaque partie et d'une évaluation par l'engrenage (et que les résultats d'une
     évaluation quittée sont écrits, `terminee: false`).
2. **[Codé le 30/10/2026, essai réel du mainteneur à faire]** Retirés : le bouton d'import de la liste
   (`EvalSettings.refreshLibrary`), la ligne `EvalResults` et `EvalSettings.buildResultsFolderButton`. Gardés :
   `importEvaluation`, `openResultsFolder` et les traductions `EvalImportButton`, `EvalResults` (menu des
   évaluations). Test : `ConfigurationContextTest` (liste sans bouton, plus de ligne `EvalResults`).
   **Réglages des évaluations** (section « Évaluations (GazePlay Eval) ») :
   - dans « Évaluations importées », **retirer le bouton « Importer une évaluation »** (déjà sur le menu principal des
     évaluations) ; garder la liste et la suppression (`EvalSettings.buildLibrary`, bouton `importButton`) ;
   - **retirer la ligne « Résultats des évaluations »** (`EvalResults`, `EvalSettings.buildResultsFolderButton`), déjà
     sur le menu principal des évaluations.
   - Garder `EvalSettings.importEvaluation` (utilisé par `EvalMenuScreen`).
3. **[Codé le 30/10/2026, essayé par le mainteneur]** D'abord un bouton rond « i » dans la barre du haut, puis
   (retour du mainteneur du 30/10) **une carte comme celle du site** : 3 cartes (Tester, Importer, Résultats), puis 2
   centrées dessous (Créer une évaluation, Aide), toutes de 92 px de haut ; page resserrée pour tenir en 1366 × 768
   (écarts 20, pastille de « Lancer » 96 px, cartes 14 px de marge verticale). Partie « Touches de l'examinateur »
   réécrite par moment (pendant un écran ; sur l'écran Recommencer / Continuer ; quitter), choix du mainteneur.
   Fenêtre `EvalHelpDialog` (`MenuDialog`, défilante). Texte dans
   `gazeplay-core/src/main/resources/data/help/eval-help-fra.txt` et `-eng.txt` (pas dans `multilinguism.csv`, qui
   n'admet ni virgule ni retour à la ligne) : `# ` titre, `- ` point de liste, sinon paragraphe ; anglais pour les
   autres langues. Styles `gp-help-*` (`menus.css`). Tests : `EvalMenuScreensTest` (ouverture et fermeture, mêmes
   sections en français et en anglais, construction du texte). Capture `3g-evaluations-aide` de `menuScreenshots`.
   Le texte parle déjà du bouton « Commencer » du point 4.
   **Menu principal des évaluations (`EvalMenuScreen`) : ajouter un bouton d'aide** qui explique le fonctionnement
   des évaluations, au style des menus (une carte secondaire comme « Importer », qui ouvre une fenêtre `MenuDialog`) :
   les touches de l'examinateur pendant une évaluation (`Espace` écran suivant, `P` rejouer le son ou la vidéo, `R` ou
   `←` recommencer, `C` ou `→` continuer, `Entrée` confirmer la proposition du participant ; l'engrenage pour quitter),
   les modes de passation (classique, soutien oral, soutien visuel, autonomie totale), le délai avant sélection, ce
   qui est enregistré et où, la différence avec « Tester une évaluation ». Source : `docs/suivi/GazePlayEval.md` 12.3. Faire
   relire le texte au mainteneur avant de le figer ; traductions français et anglais.
4. **[Codé le 30/10/2026, essai réel du mainteneur à faire]** Bouton « Commencer » (`EvalStartButton`, pilule de la
   couleur principale) sous les champs ; retirés : `EvalFormHint` (code et traduction), le `setOnAction` des champs,
   le cas `FORM` de `onKey`. Fait : en mode « regard seul » (`tobii`), la zone de jeu bloque la souris
   (`applyInputMode`), donc le bouton ne se clique pas ; il s'atteint avec Tab puis Espace (clavier standard de JavaFX,
   pas un raccourci du jeu). Décision du mainteneur (30/10/2026) : le formulaire n'a pas à être utilisable au
   regard, c'est l'examinateur qui le remplit et lance la passation ; **en mode « Tobii seul », la souris et le clic
   passent sur le formulaire, et sur cet écran seulement**. Fait par une marque `IGameContext.MOUSE_ALLOWED_PROPERTY`
   (propriété du nœud) que le filtre de `applyInputMode` respecte, avec ses enfants ; le formulaire est retiré au
   démarrage, donc les écrans de l'évaluation restent au regard seul. Tests :
   `GameContextFactoryInputModeTest.shouldLetTheMouseThroughAMarkedScreenWithTheEyeTrackerAlone`, et dans `GazeplayEvalTest.shouldStartTheFormWithItsButtonOnly` (Entrée ne démarre plus,
   plus de message), passation interrompue démarrée par le bouton.
   **Formulaire participant (avant l'évaluation) : un bouton « Commencer »** au lieu de devoir appuyer sur une touche,
   et **retirer le message** d'aide (`EvalFormHint`, « Remplissez les champs puis appuyez sur Entrée pour
   commencer » : c'est `Entrée`, pas `Espace`, mais le mainteneur ne veut plus de touche à expliquer). Bouton au style
   des menus sous les champs, dans `GazeplayEval.showForm`. **Aucun raccourci clavier** (décision du mainteneur du
   29/10/2026) : retirer `Entrée` (le `setOnAction` des champs et le cas `FORM` de `onKey`) ; adapter les tests
   (`GazeplayEvalTest` envoie `Entrée` pour valider le formulaire : appuyer sur le bouton à la place).
5. **[Codé le 30/10/2026, essai réel du mainteneur à faire]** 4ᵉ carte « Créer une évaluation (site GazePlay Eval) »
   (`EvalWebsite`, icône globe `language` de Material Symbols Rounded, Apache-2.0, téléchargée du dépôt de Google ;
   source vérifiée : `info` téléchargé est identique au fichier livré). Adresse fixe `EvalMenuScreen.EVAL_WEBSITE`.
   `SystemFileManager.openWebPage` : `rundll32 url.dll,FileProtocolHandler` sous Windows (adresse transmise entière,
   `#` compris), `open` sous macOS, `xdg-open` sous Linux, lancé sans attendre. Si la commande ne peut pas être
   lancée : `MenuMessageDialog` avec l'adresse à recopier (`EvalWebsiteFailed`). Les 4 cartes sur une ligne en
   1366 × 768 (texte 190 px au lieu de 220, écart 16, `TilePane` : même taille pour toutes). Texte d'aide complété.
   Tests : `EvalMenuScreensTest` (adresse ouverte par un objet simulé, message sans navigateur),
   `SystemFileManagerTest`. Limite : on ne sait pas si le navigateur a vraiment affiché la page (seul l'échec du
   lancement est détecté).
   **Menu principal des évaluations (`EvalMenuScreen`) : un bouton qui ouvre le site GazePlay Eval** (demande du
   mainteneur du 30/10/2026), pour créer une évaluation. Adresse : `https://lig-gazeplay.imag.fr/#/home` (celle du
   README du dépôt du site et de `docs/suivi/GazePlayEval.md`). Ouvre le navigateur par défaut du système. Ce sera une carte
   secondaire au style des menus, à côté de « Tester », « Importer » et « Résultats » (et de l'aide du point 3).
   - À vérifier avant : comment `SystemFileManager.openFolder` ouvre un dossier, pour ouvrir une adresse de la même
     façon et sous chaque système (Windows, Linux, macOS), sans bloquer le thread JavaFX. Il n'y a encore aucune
     ouverture de page web dans le code.
   - Un message si le navigateur ne s'ouvre pas (pas de navigateur, machine sans réseau), avec l'adresse à recopier
     (`MenuMessageDialog`).
   - Icône libre (Material, Apache-2.0, comme les autres), traductions français et anglais, test du bouton (adresse
     ouverte par un objet simulé, jamais un vrai navigateur dans les tests), capture du menu.
   - **Décisions du mainteneur (30/10/2026)** : libellé « Créer une évaluation (site GazePlay Eval) » ; adresse
     **fixe dans le code** (pas de réglage).
6. **Tâche de fin, après la revue de tous les jeux et leur acceptation** : graphisme du menu Échap des parties (son
   panneau : musique, volume, durée de fixation, vitesse, taille, barre de progression, couleur de fond ;
   `GameMenuPanel`, `GameContextFactory`, `GameContext.createControlPanel`). La partie fonctionnelle (Échap à la place
   de l'engrenage) est faite depuis le 5/11/2026 ; à la refonte, libérer les coins gardés pour lui. À
   préparer comme les autres étapes (état des lieux, propositions validées). Penser à la décision encore ouverte sur
   le temps du menu compté dans les durées (`docs/suivi/MODERNIZATION.md` 2an).
   **Au même niveau (demande du mainteneur du 2/11/2026)** : **refonte graphique de l'écran des statistiques** de fin
   de partie (titre, chiffres, cartes de chaleur, courbes, boutons du bas : rejouer, dossier, menu, suivant ;
   `StatsContext`), dans le style des menus et des jeux revus. Même marche à suivre : état des lieux, propositions
   validées, sans changer les fichiers de résultats.
7. **À surveiller, puis à chercher à la toute fin s'il revient** (décision du mainteneur du 30/10/2026) : le
   30/10/2026 vers 11 h 19, pendant un `build` complet, la JVM des tests de `gazeplay-core` s'est arrêtée dès le
   début du module (« Gradle Test Run :gazeplay-core:test FAILED », `MessageIOException: Could not write
   '/127.0.0.1:…'`, « Connection reset by peer » ; aucun test en échec, pas de `hs_err`). Relancé aussitôt :
   `:gazeplay-core:test` seul puis `build` complet réussis (575 tests). Cause inconnue. Si ça revient : noter
   l'heure, le dernier test écrit dans `gazeplay-core/build/test-results/test`, chercher un `hs_err_pid*.log` et
   `%LOCALAPPDATA%\CrashDumps`. Si rien ne revient d'ici la fin de la revue des jeux, chercher quand même à la fin.
   **Revenu le 3/11/2026 à 9 h 43**, pendant un `build` complet (seuls des images et des documents avaient changé) :
   « Process 'Gradle Test Executor 2' finished with non-zero exit value -1073741819 (NTSTATUS 0xC0000005) », 48 s
   après le début ; dernier résultat écrit : `GazePlayModeTest` (4 tests réussis) ; pas de `hs_err`. **Vidages
   Windows trouvés** : `java.exe.10072.dmp` et `java.exe(1).10072.dmp` (3/11, 9 h 43) et `java.exe.3524.dmp` (30/10,
   11 h 19 : le premier plantage avait donc aussi laissé un vidage). **Hypothèse** : le même plantage audio que les
   jeux du 28/10 (`MMDevAPI.dll` déchargée, arrêt dans `rpcrt4.dll` sans `hs_err`), que
   `GazePlayLauncher.keepTheWindowsAudioLibraryLoaded` évite dans les jeux mais pas dans la JVM des tests. À vérifier
   à la fin, en ouvrant les vidages (module fautif).
   **Revenu le 4/11/2026 à 10 h 44** (`build` complet, même code de sortie, derniers résultats écrits : `AppModeTest`,
   `GazePlayModeTest`, `MenuOrientationTest` ; vidages `java.exe.8768.dmp` et `java.exe(1).8768.dmp`). **Fait, vu dans le
   journal Application de Windows (événement 1000)** : module fautif **`MMDevApi.dll`**, code 0xC0000005, processus 8768,
   `java.exe`. Le module fautif de l'hypothèse est donc confirmé pour ce plantage ; il n'a rien à voir avec la mémoire.
   **Correctif du 4/11/2026 (demande du mainteneur)** : `WindowsAudioLibrary.keepLoaded` (`gazeplay-commons`, code
   déplacé de `GazePlayLauncher`) est aussi appelé dans les JVM de test de `gazeplay-commons`, `gazeplay-core` et
   `gazeplay-games`, avant tout test, par `KeepWindowsAudioLoadedListener` (test fixtures) ; `WindowsAudioLibraryTest`
   vérifie que l'écouteur s'est exécuté. Le plantage étant rare (3 fois en 6 jours), son absence ne se juge que dans la
   durée : **à surveiller**.
8. **À surveiller, puis à chercher à la toute fin** (décision du mainteneur du 2/11/2026, comme le point 7) : le
   2/11/2026 vers 14 h 30, pendant un `build` complet, un test de GazePlay Eval a échoué une fois :
   `GazeplayEvalTest.shouldPlayAnEvaluationToItsEndAndWriteItsResults` (`gazeplay-games`), « Wanted but not
   invoked: iGameContext.showRoundStats(...) » à la ligne 164 du test. L'évaluation était bien finie (phase `END`,
   résultats écrits) ; seul l'appel à l'écran des statistiques manquait au moment de la vérification. Aucun
   changement dans `gazeplay-games` depuis le build précédent, qui passait. Relancé aussitôt : le test seul, puis le
   `build` complet réussis (665 tests). **Hypothèse** : test dépendant d'un délai (l'écran des statistiques vient
   après une pause que le test n'attend pas toujours assez), machine chargée. Si ça revient : noter l'heure et le
   message, regarder le délai attendu par le test et celui du jeu avant `showRoundStats`.
9. **À surveiller, puis à chercher à la toute fin** (comme les points 7 et 8) : le 3/11/2026 vers 14 h 40, pendant un
   `build` complet (machine chargée par des captures en vraie fenêtre juste avant), un test du Jeu de l'œuf a échoué
   une fois : `EggGameTest.shouldCrackAgainWhileStayingOnTheEgg`, « hatched without looking away ==> expected
   HATCHED but was READY » (ligne 140), en 6,8 s. Le changement en cours (`ProgressButton`) ne touche pas ce jeu.
   Relancé : le test seul 3 fois, puis le `build` complet réussis (733 tests). **Hypothèse** : test qui attend en
   temps réel, trop juste quand la machine est chargée. Si ça revient : regarder les délais attendus par le test.
10. **À chercher plus tard, avec les points 7 à 9** (demande du mainteneur du 9/11/2026) : le 9/11/2026 vers 14 h 27,
   pendant un `build` complet sur le poste du mainteneur (pas dans la CI : machine chargée par les captures en vraie
   fenêtre du Jeu de taquin), un test des vidéos d'évaluation lues par FFmpeg a échoué une fois :
   `GazeplayEvalTest.shouldCenterAVideoOfTheShapeOfItsArea` (`gazeplay-games`), `java.util.concurrent.TimeoutException`
   dans `WaitForAsyncUtils.waitFor` à la ligne 672 du test, après 15,5 s. Le changement en cours (Jeu de taquin) ne touche
   pas GazePlay Eval. Relancé : la classe seule, puis le `build` complet réussis (941 tests). **Hypothèse** : l'attente de
   la première image décodée par FFmpeg dépasse le délai du test quand la machine est chargée. Si ça revient (sur le
   poste ou dans la CI) : noter l'heure, regarder ce qu'attend la ligne 672 et le temps de décodage de la première image.

## Règles pour chaque jeu

- Ressources **libres seulement** (GPL-3.0-or-later, ou compatible : CC0, CC BY, CC BY-SA, Apache-2.0, OFL), avec la
  source et la licence notées dans `outils/ressources/README.txt` et dans la licence affichée (`gradle/templates/licence.txt`).
  Remplacer en priorité les images **non libres**, puis celles **à risque**.
- Une image remplacée garde son nom de fichier quand c'est possible (le code ne change pas). Une image retirée : vérifier
  qu'aucun code ne la lit.
- Les vignettes du menu (`gazeplay-core/.../data/common/Thumbnails`) sont des captures des jeux : à refaire si le jeu
  change d'aspect.
- Vérifier : le jeu en vrai (souris, et Tobii si possible), `allGamesTest -PallGamesOnly=<nameCode>`, et `build`.
- Ne jamais changer le format des résultats sans versionnage (`formatVersion`).
- **Images données par l'utilisateur (décision du mainteneur, 29/10/2026)** : elles sont **toujours une variante** du
  jeu, jamais un remplacement silencieux des images du jeu. Pour un jeu qui en lit (voir la liste ci-dessous) :
  1. ajouter une valeur de variante qui implémente `UserImagesVariant` (`gazeplay-games-commons`), avec pour dossier
     `UserImagesVariant.IMAGES` : le jeu lit alors **sans autre code** le dossier d'images **commun à tous les jeux et
     à tous les profils**, `Documents\GazePlay_Learning\images` (décision du mainteneur du 3/11/2026 : une image donnée
     une seule fois sert à tous les jeux ; il remplace les dossiers `files/images/<NameCode>` d'un jour), réglé dans
     les réglages (Dossiers, « Mes images »), avec la fenêtre d'erreur du menu quand la variante est choisie sans image
     (`UserImagesDialog`). Seul le Coloriage a son propre dossier, `UserImagesVariant.COLORING`
     (`Documents\GazePlay_Learning\coloriages`, réglage « Dessins à colorier ») : des contours à colorier, pas des
     photos ;
  2. dans le jeu, lire les images avec `UserImagesVariant.images(dossier)`, et afficher un message si la liste est vide
     (jeu lancé sans passer par le menu) ;
  3. ne plus lire l'ancien dossier partagé ; ne pas reprendre les images qu'il contient : **pas de migration** (passage
     à GazePlay Learning 2.0, les utilisateurs remettent leurs images ; à dire dans les notes de version) ;
  4. ajouter les tests (variante, dossier vide) et vérifier la fenêtre d'erreur en vrai.

  **Le dossier `files` et ses sous-dossiers sont retirés (3/11/2026, demande du mainteneur)** : plus de réglage
  « Répertoire des fichiers » (`FILE_DIR`, gardé tel quel dans les fichiers de réglages existants, plus lu), plus de
  fenêtre `CustomFileChooser`, plus de sous-dossiers `magiccards`, `portraits`, `blocs`, `opinions` ni par jeu. Les
  jeux pas encore revus qui lisaient ces anciens dossiers en silence (Magic Cards ; Cream Pie, Ladder, Whac-A-Mole,
  Ninja, Divisor par `Portrait`/`ProgressPortrait` ; Blocks, Letters) lisent désormais le dossier commun, toujours avec
  repli sur leurs images par défaut quand il est vide ; ils passeront à une variante « Mes images » lors de leur
  revue. Les raccourcis des jeux vont par défaut dans `Documents\GazePlay_Learning\raccourcis`. Le dossier `files` d'un
  utilisateur n'est ni supprimé ni repris (pas de migration, 2.0).

  Jeux avec la variante : Coloring (« Palette personnalisée », dossier des coloriages), Opinions, Memory, Bubbles,
  Egg Game, Casse-brique, Ninja, Jeu de la taupe (dossier commun).

## Aide des jeux (demande du mainteneur du 30/10/2026, validée le 30/10/2026)

Pour les jeux déjà revus (hors GazePlay Eval) : un « i » rond en bas à droite de la fenêtre des variantes ouvre
l'aide du jeu (le principe, comment jouer, comment gagner, les variantes). Un jeu **sans variante** qui a une aide
ouvre, au lieu de se lancer, une fenêtre avec son aide et un bouton « Lancer le jeu » (aucun des jeux revus n'est dans
ce cas pour l'instant). Textes : `gazeplay-core/src/main/resources/data/help/games/<NameCode>-fra.txt` et `-eng.txt`
(nom de code sans espaces ; `# ` titre, `- ` point, sinon paragraphe ; anglais pour les autres langues), fenêtre
`HelpDialog` (commune avec l'aide des évaluations), `GameHelp`. Tests : `GameHelpTest` (chaque jeu revu : aide en
français et en anglais, mêmes parties ; fenêtre « Lancer le jeu »), `GameVariantDialogTest`. Captures
`3h-aide-petits-chevaux`, `3i-aide-sans-variante`. `build` : **602 tests, 0 échec**. **Validé** : l'aide fait partie de l'étape 7 de chaque
jeu revu ensuite.

## Fenêtre des variantes des jeux revus (demande du mainteneur du 30/10/2026)

Pour tout jeu revu (il a une aide, `GameHelp.exists`) : les boutons des variantes **choisissent** la variante (elle est
entourée de la couleur principale ; la première est choisie à l'ouverture) sans lancer le jeu ; un bouton
**« Commencer »** tout en bas, au centre, lance le jeu avec les choix faits (Entrée aussi) ; le « i » de l'aide est à
sa droite. **Tous les boutons radio sont en bas**, sous les variantes, au-dessus de « Commencer » (les groupes juste
au-dessus des sous-groupes pour les variantes à deux niveaux, `GroupedGameVariant`). Entre deux rangées de boutons radio, un
espace net (28 px), la fenêtre agrandie d'autant. En changeant de groupe, la
variante à la même place reste choisie. Les jeux pas encore revus gardent l'ancien fonctionnement (un clic lance, les
boutons radio en haut). Tests : `GameVariantDialogTest`. Captures `3a-variantes-memory`, `3a-variantes-ou-est-l-animal`,
`3a-variantes-petits-chevaux`. Les aides disent « En bas » pour ces boutons et expliquent « Commencer ». `build` : **610 tests, 0 échec**.

## Deux règles de plus pour chaque jeu (demande du mainteneur du 3/11/2026, à la revue de Survive Against Robots)

1. **L'aide dit ce que fait chaque niveau** (Facile, Normal, Difficile ou autre) : des valeurs concrètes (combien
   d'images, de robots, de secondes…), pas seulement « plus difficile ».
2. **Pas de choix de l'entrée dans les variantes** (ni « regard », ni « souris », ni « clavier ») : le jeu suit le
   réglage des entrées (`EYE_TRACKER` : souris seule, Tobii seul, les deux). Un utilisateur en souris seule qui
   choisissait « regard » sans y faire attention restait coincé. Un jeu qui écoute le regard et la souris sur ses
   propres nœuds n'a rien à faire (la zone de jeu arrête la souris en « Tobii seul », aucun regard n'arrive en
   « souris seule », avec les deux le dernier qui bouge mène) ; un jeu qui écoute toute la scène vérifie le mode
   lui-même (`EyeTracker.acceptsMouse`). Un mode à deux joueurs (l'un au clavier, l'autre au regard) n'est pas un
   choix de l'entrée : il reste.

**Passe sur les jeux déjà revus (3/11/2026)**, les 23 qui ont une aide :
- Règle 1 : seul **Frogs Race** disait seulement « lentes, plus vite, vite » ; l'aide donne maintenant le temps des
  autres grenouilles (`RaceVariant` : 1 min 30 à 1 min 50, 1 min à 1 min 15, 40 à 50 s). Les autres disaient déjà
  leurs valeurs (Spot The Differences : 3, 5, 7 différences ; Sprint Finish : 5, 10, 15 cartes ; Où est la couleur et
  Où est la forme : 6, 11, 16 couleurs et 6, 13, 20 formes ; grilles de 2 à 9 images ; Memory et sa taille
  dynamique ; Flower Of Numbers, Egg Game, Bubbles, Horses, Coloring : leurs choix décrits) ; Shooter, Pet, Opinions,
  Sounds Of Life et Survive Against Robots (fait à sa revue) n'ont pas d'autre niveau.
- Règle 2 : seul **Sprint Finish** faisait choisir (« seul, le chat suit le regard » ou « seul, le chat au
  clavier ») : **le mode seul au clavier est retiré** ; « Seul » suit le regard ou la souris selon le réglage,
  « À deux (clavier et regard) » reste ; 6 variantes au lieu de 9 ; une ancienne variante « seul au clavier » se
  joue seule. Aide et traductions mises à jour. Les autres jeux revus n'utilisent ni le clavier ni la scène entière :
  « dès qu'on regarde / après une fixation » (Tir, Bulles) est une façon de toucher, pas un choix de l'entrée.

## Troisième règle : l'anneau de fixation (demande du mainteneur du 3/11/2026, après Défendre le château)

Toute fixation d'un jeu revu montre **l'anneau** des jeux revus (couleur principale sur un disque clair), jamais
l'ancien indicateur de progression (`ProgressIndicator` : le disque qui se remplit, de la couleur des réglages). Deux
composants communs le dessinent, dans `gazeplay-games-commons` : `FixationRing` (un anneau posé où l'on veut ; Coloriage,
Défendre le château) et `ProgressButton` (bouton rond choisi par une fixation).

**Passe sur les jeux déjà revus (3/11/2026)** : recherche de `ProgressIndicator`, `ProgressButton`, `ProgressPortrait`,
`ProgressPane`, `GazeIndicator`, `IGazeProgressIndicator` et `getProgressBarColor` dans les paquets des jeux revus et
dans les composants communs qu'ils utilisent (`GazeRoundButton`, `DiceRoller`, `GameStyle`… : aucun indicateur). Seul
**Les petits chevaux** gardait l'ancien indicateur, par `ProgressButton` (lancer du dé, choix des équipes, pions).
**Fait** (choix du mainteneur : le composant commun plutôt que ce seul jeu) : **`ProgressButton` dessine l'anneau**
(même délai de 300 ms, même durée de fixation, même taille d'indicateur des réglages ; pour un bouton dimensionné par sa
largeur et sa hauteur sans disque, comme les écuries des Petits chevaux, l'anneau prend le bouton entier : à la
première capture il n'était qu'un point) ; `assignIndicatorUpdatable` ne rend plus l'indicateur (aucun jeu ne s'en
servait). **Les 9 jeux pas encore revus qui l'utilisent passent aussi à l'anneau** : Biboule Jump, Bouteilles, Gâteaux,
Dés, Jeu de l'oie, Échelles, Potions magiques, Pierre-feuille-ciseaux, Morpion. Restent avec l'ancien indicateur,
jusqu'à leur revue, les 18 jeux qui créent le leur ou utilisent les autres composants (paquets `colorblend`,
`connect4`, `creampie`, `cups`, `dice` (en plus de ses `ProgressButton`), `dottodot`, `labyrinth`, `literacy`, `magiccards`,
`math101`, `moles`, `ninja`, `order`, `pianosight`, `rushhour`, `simon`, `slidingpuzzle`, `trainSwitches`), par
leur propre `ProgressIndicator` ou par `ProgressPortrait`, `ProgressPane`, `GazeIndicator`. Tests `ProgressButtonTest` (3) ; `allGamesTest` complet :
66 entrées, 0 échec ; capture en vraie fenêtre (souris sur une écurie) `build/game-screenshots/essai2/progressbutton/`.
**Retour du mainteneur (3/11/2026)** : l'anneau est bon, mais **l'image du dé ou du pion tremblait** pendant qu'il se
remplissait. Cause : l'anneau prenait part à la mise en page du bouton (un `StackPane`), et les limites d'un arc
changent un peu pendant qu'il se remplit (elles suivent ses courbes) ; le bouton recentrait son contenu à chaque
changement (l'anneau de `FixationRing`, posé à part, n'a pas ce problème). **Fait** : l'anneau est hors de la mise en
page, centré sur le bouton ; test `shouldKeepTheImageInItsPlaceWhileTheRingFills`.

## Mémoire des tests de `gazeplay-games` (analyse du 4/11/2026)

**Faits mesurés** (sonde temporaire : mémoire occupée après un nettoyage complet, à la fin de chaque classe de tests) :
la suite finit à **2 920 Mo** ; en libérant les objets simulés de Mockito après chaque classe
(`Mockito.framework().clearInlineMocks()`), elle finit à **502 Mo**. Dans l'histogramme de fin, les tableaux d'octets
pèsent environ 2 250 Mo. Les plus grosses marches : Flower Of Numbers 510 Mo, Survive 589 Mo, Where
Is It 437 Mo, Spot The Differences 227 Mo, Tower Defense 222 Mo. **Déduction** : les objets simulés retiennent les jeux
reçus en arguments, donc leurs images ; aucune chaîne de références n'a été suivie dans un vidage.

**Limite** : `build.gradle` donne 4 Go aux tests depuis le 4/11/2026.

**Si l'on libère les objets simulés, 5 tests échouent** (`DisabledMockException`) : une minuterie d'un jeu de la classe
précédente se déclenche après la fin de ses tests (Casse-brique `lose`, Egg Game `hatch`, Space Game `lose`, Sprint Finish
`startCountdown`) et l'erreur tombe sur le test suivant. Ces tests ne ferment pas leur partie. **Travail à faire après
la revue des jeux (décision du mainteneur du 4/11/2026)** : fermer ces parties à la fin de leurs tests, ajouter la
libération après chaque classe, revenir à 3 Go.

**Fait le 16/11/2026** (CI du 13/11 au soir rouge : `OutOfMemoryError` dans `SurviveAgainstRobotsTest`, voir la
reprise du 16/11). Sonde temporaire (même mesure que le 4/11, retirée ensuite), tests de `gazeplay-games` :
- **Mesure 1, code du 13/11, 4 Go** : l'`OutOfMemoryError` se reproduit en local, au même endroit ; 4 015 Mo occupés
  sur 4 096 après un nettoyage complet. Plus grosses marches : **Échelle +910 Mo** (un test lance 60 parties, 3 niveaux
  × 20 tirages ; chaque disque passe par `addEventFilter` d'un objet simulé), Flower Of Numbers +507, Magic Potions
  +354, Survive +270, Spot The Differences +227, Tower Defense +208, Space +148. Autres classes du 13/11 : Suivre le
  chemin +36, La pièce +23, Blocs +21. **Fait** : Échelle a fait passer la suite au-dessus des 4 Go.
- **Mesure 2, objets simulés libérés après chaque classe** : les 712 tests vont au bout, **595 Mo** au plus haut ;
  Échelle +12 Mo. 5 échecs `DisabledMockException`, les minuteries du 4/11 : Casse-brique `lose`, Egg Game (maintenant
  `newEgg`), Space Game `lose`, Sprint Finish `startCountdown` (deux fois).
- L'ordre des classes change d'une exécution à l'autre : les marches ne se comparent pas ligne à ligne.

**Corrections** :
- `CasseBriqueTest`, `EggGameTest`, `SpaceGameTest`, `SprintFinishTest` gardent les parties qu'ils lancent et les
  ferment (`dispose()`, sur le thread JavaFX) après chaque test ; le code des jeux ne change pas (leur `dispose()`
  arrêtait déjà ces minuteries).
- `ClearMocksAfterEachClassListener` (outils de test de `gazeplay-commons`, trouvé par JUnit par
  `META-INF/services`) : `Mockito.framework().clearInlineMocks()` à la fin de chaque classe, dans les tests de
  `gazeplay-commons`, `gazeplay-core` et `gazeplay-games` (`gazeplay-games-commons` ne charge pas ces outils : 14 classes
  avec Mockito, non touchées). Règles qui en découlent : fermer à la fin du test une partie qui garde une minuterie ;
  pas d'objet simulé partagé entre deux classes, pas de classe `@Nested` (aucune aujourd'hui).
- `build.gradle` : **3 Go** pour les tests (4 Go depuis le 4/11).

**Vérifications (16/11, en local, Java 25, 3 Go)** : `gazeplay-commons` 192 tests, `gazeplay-core` 305,
`gazeplay-games` 712 : **0 échec**. Avec la libération et les parties fermées, `gazeplay-games` finit à **594 Mo** au
plus haut (sonde, avant son retrait). Commité et poussé (`9d876e2a8`).

**CI du 16/11 (run `43834092412`) : pas verte.** Plus d'`OutOfMemoryError`, les 712 tests vont au bout (10-11 min), mais
**1 échec sous Java 25 et 26** : `DisabledMockException` dans `TicTacToeTest`, venu de Survive (`lose`, pause de 2 s,
`SurviveAgainstRobots.java:702`), une partie non fermée par son test. Pas vu en local (PC plus rapide). **Fait** :
une quarantaine de classes de tests lancent des parties sans toujours les fermer ; les corriger une à une à mesure que
la CI les trouve serait fragile (question de vitesse de la machine).

**Correction** : `ClearMocksAfterEachClassListener` ne libère plus tout à la fin de chaque classe. Il suit les objets
simulés créés (`MockCreationListener` de Mockito, sur le thread des tests et sur celui de JavaFX, où naissent souvent
les objets des « deep stubs ») et libère ceux d'une classe (`clearInlineMock`) à la fin d'une classe suivante, une fois
**10 s** passées depuis la fin de la leur : une pause restée en route (2 ou 3 s) se déclenche sur des objets encore
valides, comme avant le 16/11. Les 4 tests corrigés le matin gardent leurs fermetures. Un objet simulé créé sur un
autre thread n'est pas libéré.

**Vérifications (en local, 3 Go)** : `gazeplay-commons` 192, `gazeplay-core` 305, `gazeplay-games` 712 : **0 échec**.
`gazeplay-games` monte au plus à **1 462 Mo** (sonde à la fin de chaque classe, avant la libération différée des
dernières classes ; marches : Échelle +884, Flower Of Numbers +510, Survive +498, Where Is It +430, Magic Potions
+354), puis redescend : la mémoire reste bornée, avec une marge plus faible qu'avec la libération immédiate (594 Mo).

## Vies dans d'autres jeux (demandes du mainteneur du 16/11/2026, à faire jeu par jeu ensemble)

Après la liste des jeux sans cœurs, le mainteneur demande des vies (`GameStyle.lives`) dans :
1. **Famille Où est… et Quel est ce son ?** : 3 cœurs tant que la variante n'est pas sans fin ; une réponse fausse
   n'est plus sélectionnable et reste un peu visible ; après une erreur, dire qu'on peut réécouter la question.
   **16/11 : fait, non commité** (propositions validées : cœurs comme dans les autres jeux, en haut à gauche ; pas
   de cœurs en sans fin) : `WhereIsIt` (`LIVES` = 3, `hasLives`, `wrongPictureChosen`, `lose` : « Perdu ! » 2 s puis
   les statistiques, « Continuer » repart à 3 cœurs et 0 écran), la grille laisse une rangée en haut aux cœurs
   (`GameSizingComputer.LIVES_ROW`, seulement avec une fin) ; image fausse à 45 % d'opacité (avant 25 %). **Correction
   de l'état des lieux** : une image fausse n'était déjà plus sélectionnable (elle reste « choisie ») ; c'est
   maintenant écrit et testé. Après une erreur, quand la question a un son : bulle « Tu peux réécouter la question »
   (« … le son » pour Quel est ce son ?) au-dessus du haut-parleur, qui pulse ; 4 s. Traductions `WhereIsItLost`,
   `WhereIsItReplayHint`, `WhereIsItReplaySoundHint` ; 18 aides. Tests `WhereIsItEndTest` (vies, défaite, rangée des
   cœurs, bulle) et `PictureCardTest` (image fausse) ; `allGamesTest` de Quel est ce son ? et Où est l'animal ? (10
   écrans) réussis. Reste : essai du mainteneur.
2. **Memory** : ~~des cœurs~~ **abandonné (décision du mainteneur du 16/11)** : en cartes cachées, se tromper de paire fait partie du jeu (il n'a ni fin ni erreurs comptées) ; pas de cœurs.
3. **Mélanger les couleurs** : des cœurs. **16/11 : fait, non commité** (propositions validées ; pas de cœurs sans
   fin ni en Libre) : 3 cœurs en Défi avec une fin (`ColorBlend.LIVES`, `hasLives`), en haut à gauche, la pastille
   « Pots » juste après eux ; un mauvais mélange en coûte un (tout le reste inchangé : couleur montrée, pot vidé,
   même couleur, indice après 2 erreurs) ; plus de cœurs : étape `LOST`, « Perdu ! » 2 s, puis les statistiques
   (dans la boucle du jeu, pas de minuterie) ; « Continuer » repart à 3 cœurs. Traduction `ColorBlendLost`, aides.
   Tests `ColorBlendTest` (2 nouveaux) ; `allGamesTest` (Défi, 10 couleurs) réussi. Reste : essai du mainteneur.
4. **La Fabrique à gâteaux**, en copiant un modèle : laisser finir le gâteau, puis le comparer ; s'il n'est pas bon,
   un cœur perdu, le gâteau enlevé, et il recommence sans les choix faux qu'il avait pris.
   **16/11 : fait, non commité** (propositions validées) : en copiant un modèle, plus de vérification en cours de
   route ; le gâteau fini est comparé (`wrongParts`) ; faux : une erreur par partie fausse, « Pas tout à fait ! », le
   modèle réaffiché (même en Difficile) avec ses étages faux encadrés en rouge qui clignotent 2,5 s (étape `CHECK`),
   puis le gâteau enlevé et le même modèle refait, chaque choix faux retiré des boutons de son étage et de son étape
   (`removed`) ; avec une fin (1, 3 ou 5 gâteaux), 3 cœurs en haut à gauche, les onglets après eux, un gâteau faux en
   coûte un, plus de cœurs : étape `LOST`, « Perdu ! » 2 s puis les statistiques ; sans fin : même façon de jouer,
   sans cœurs. Traductions `CakesNotQuite`, `CakesLost`, aides. Tests `CakesTest` (11, dont 2 nouveaux, l'ancien test
   de la vérification étape par étape remplacé) ; `allGamesTest` réussi. Reste : essai du mainteneur.
5. **Ajoutés le 16/11 (même logique : des cœurs tant que la variante n'est pas sans fin)** : **Aiguillages** (un cœur
   perdu si le train arrive à la mauvaise gare), **Point par point** (si l'ordre n'est pas bon), **Bouteille** (si la
   bouteille touchée n'est pas celle montrée), **Identifier les lettres**, **Échelle**, **Cartes magiques** (règles à
   préciser pour ces trois-là).
   **Aiguillages, 16/11 : fait, non commité** (règle donnée par le mainteneur, même logique) : 3 cœurs avec 5, 10 ou
   20 trains (`TrainSwitches.LIVES`, `hasLives`), en haut à gauche (le circuit commence à 11 % de la hauteur) ; un
   train à une mauvaise gare en coûte un (croix rouge et erreur comptée inchangées) ; plus de cœurs : étape `LOST`,
   tout s'arrête (les autres trains aussi), « Perdu ! » 2 s puis les statistiques ; sans fin : pas de cœurs.
   Traduction `TrainSwitchesLost`, aides. Test `TrainSwitchesTest.shouldLoseALifeAtEachWrongStationThenTheGame` ;
   `allGamesTest` réussi. Essayé et validé, commité (`f178898b9`).
   **Point par point, 16/11 : fait, non commité** (règle du mainteneur) : 3 cœurs avec 3, 5 ou 10 dessins
   (`DotToDot.LIVES`, `hasLives`), en haut à gauche ; un point dans le mauvais ordre en coûte un (il tremble, erreur
   comptée, inchangés) ; plus de cœurs : étape `LOST`, « Perdu ! » 2 s puis les statistiques ; sans fin : pas de
   cœurs ; Progressif inchangé. Traduction `DotLost`, aides. Test
   `DotToDotTest.shouldLoseALifeAtEachDotOutOfOrderThenTheGame` ; `allGamesTest` réussi. Essayé et validé, commité
   (`909130a1d`).
   **Bouteille, 16/11 : fait, non commité** (règle du mainteneur) : 3 cœurs en La bonne couleur avec 1, 3 ou 5
   séries (`BottleGame.LIVES`, `hasLives`), en haut à gauche, la pastille « Bouteilles » après eux ; une bouteille de
   la mauvaise couleur en coûte un (elle tremble, erreur comptée, inchangés) ; plus de cœurs : étape `LOST`,
   « Perdu ! » 2 s puis les statistiques ; pas de cœurs en Tout casser ni sans fin. Traduction `BottleLost`, aides.
   Test `BottleGameTest.shouldLoseALifeAtEachBottleOfAnotherColorThenTheGame` ; `allGamesTest` réussi. Essayé et
   validé, commité (`f75cc81a6`).
   **Identifier les lettres, 16/11 : fait, non commité** (propositions validées) : 3 cœurs avec 3, 5 ou 10 images
   (`Letters.LIVES`, `hasLives`), à gauche du bandeau, la pastille « Images » après eux ; une carte d'une autre
   lettre en coûte un, puis reste grisée (45 %) et **n'est plus choisie jusqu'à la lettre suivante** (avant, on
   pouvait la rechoisir) ; après l'erreur, bulle « Tu peux réécouter la lettre » sous le haut-parleur, qui pulse 4 s
   (dans la boucle du jeu) ; plus de cœurs : étape `LOST`, « Perdu ! » 2 s puis les statistiques ; sans fin : pas de
   cœurs (la carte reste bloquée et la bulle s'affiche aussi). Traductions `LettersLost`, `LettersReplayHint`, aides.
   Tests `LettersTest` (l'ancien test « rechoisie » remplacé, test des cœurs) ; `allGamesTest` réussi. Essayé et
   validé, commité (`080f5b365`).
   **Échelle, 16/11 : fait, non commité** (propositions validées) : 3 cœurs en Viser avec 3, 5 ou 10 parties
   (`Ladder.LIVES`, `hasLives`), en haut à gauche, la pastille « Parties » après eux ; un mauvais départ en coûte un
   (« Pas encore ! », image qui tremble, erreur comptée, inchangés) et reste grisé (45 %), **plus choisi jusqu'à
   l'échelle suivante** (avant, on pouvait le rechoisir) ; indice inchangé (après 2 essais faux) ; plus de cœurs :
   après « Pas encore ! », étape `LOST`, « Perdu ! » 2 s puis les statistiques ; pas de cœurs en Libre ni sans fin.
   En Facile (3 cordes), on ne perd qu'au fil de plusieurs échelles (2 mauvais départs au plus par échelle).
   Traduction `LadderLost`, aides. Tests `LadderTest` (test de l'indice adapté, test des cœurs) ; `allGamesTest`
   réussi. Essayé et validé, commité (`4539e04ab`).
   **Cartes magiques, 16/11 : fait, non commité** (décision du mainteneur : Magique seulement, en Chercher la carte
   se trouve au hasard) : 3 cœurs en Magique avec 3, 5 ou 10 images (`MagicCards.LIVES`, `hasLives`), en haut à
   gauche ; une mauvaise carte en coûte un (croix, gris, erreur comptée, carte déjà non rechoisissable : inchangés) ;
   plus de cœurs : étape `LOST`, « Perdu ! » 2 s puis les statistiques ; pas de cœurs en Chercher ni sans fin.
   Traduction `MagicLost`, aides. Test `MagicCardsTest.shouldLoseALifeAtEachWrongCardInTheMagicModeThenTheGame` ;
   `allGamesTest` réussi. Essayé et validé, commité (`f78963181`).

   **Option « Avec cœurs / Sans cœurs », 16/11 (demande du mainteneur, propositions validées)** : dans tous les jeux
   à cœurs, une ligne d'interrupteurs de plus dans la fenêtre des variantes, « Avec cœurs » choisi au départ.
   « Sans cœurs » : pas de cœurs, jamais perdu, erreurs toujours comptées. Mécanisme commun : `LivesVariant`
   (`gazeplay-games-commons`, dernier supplément de `GroupedGameVariant`, `LivesWith`/`LivesWithout` ; une variante
   d'avant sans ce supplément garde ses cœurs) ; la fenêtre des variantes ne montre plus dans une ligne que les
   valeurs possibles avec **tous** les choix des lignes au-dessus (`GameVariantDialog.valuesOfRow` ; avant : avec le
   groupe seulement), si bien que la ligne des cœurs n'apparaît que là où ils existent (Cartes magiques : en Magique
   avec une fin). Aiguillages : la fin est un bouton de variante, pas une ligne ; les deux choix sont donnés avec
   chaque fin pour qu'aucun bouton ne disparaisse (sans fin : jamais de cœurs). Étapes 1 et 2 faites :
   mécanisme, famille Où est…, Mélanger les couleurs, La Fabrique à gâteaux, Aiguillages, Point par point,
   La bonne couleur, Identifier les lettres, Échelle, Cartes magiques (`setWithLives` du jeu, lu par le lanceur) ;
   aides françaises et anglaises (phrase des cœurs, phrase « Sans cœurs », ligne de variante) ; tests (nombres de
   variantes, « Avec » et « Sans » de chaque jeu, `LivesVariantTest`, `valuesOfRow`). Essayé et validé, commité ;
   suite : étape 3, les 12 jeux plus anciens, de la même manière.

Essai du mainteneur pour la famille Où est… : validé le 16/11, commité.

## Refonte de l'écran des statistiques (commencée le 16/11/2026)

**État des lieux (16/11)** : `StatsContext` (550 lignes) : grille « libellé : valeur » de chiffres techniques, carte
de chaleur et courbe à droite, boutons radio « Color Bands », « Levels Info », « Chi2 Info » (non traduits, exclusifs
par du code écrit à la main), choix de ces boutons d'après le nom du jeu (deux erreurs : `contains("DYNAMIC")` jamais
vrai pour Où est l'animal ?, parenthèse de `WhereIs || flags`), anciens boutons images sans texte, fond et thème
sombre écrits en dur. Même écran en fin de passation GazePlay Eval.

**Décisions du mainteneur (16/11)** : écran pour un **adulte** ; un **mode simple** et un **mode avancé** qui montre
les données scientifiques, « comme la calculette et la calculette scientifique » ; l'écran **s'ouvre toujours en
mode simple**. Planche de 3 maquettes (artefact « Écran des statistiques — 3 maquettes ») : **maquette A, Tableau de
bord, retenue** :
- en-tête : nom du jeu, variante en clair, profil, date et heure ; interrupteur « Simple | Avancé » en haut à droite ;
- simple : 4 grands chiffres (durée, réussites, erreurs, temps moyen), la carte de chaleur en grand (Regard / Souris /
  Les deux en mode « les deux »), boutons Dossier des résultats, Menu, Continuer (couleur principale) ;
- avancé : chiffres en petit, carte « Détail des durées » (temps des écrans, moyenne, médiane, écart-type ÷ n, plus
  rapide, plus long, buts), carte à onglets (Carte de chaleur, Durée des manches, Positions, Niveaux, Khi², seulement
  ceux qui ont des données), boutons Zones d'intérêt et Parcours du regard en plus ;
- style des menus, un « i » par vue, aucun fichier de résultats changé.

**Choix validés (16/11)** : chiffres selon le genre de jeu (tir : tirs, taux de réussite ; exploration : durée
seule ; les autres : durée, réussites, erreurs quand le jeu les compte, temps moyen) ; écrans Zones d'intérêt et
Parcours du regard refaits **après**, dans une seconde étape ; arabe : sens droite-à-gauche de JavaFX ; « bien voir
les deux thèmes ».

**Fait (16/11, non commité)** :
- `StatsContext` réécrit (en-tête, interrupteur Simple | Avancé, ouverture en simple, corps simple et avancé, boutons
  avec icône et texte) ; `StatsFigures` (chiffres, détail, vues **choisies d'après les données**, plus d'après le nom
  du jeu : les deux erreurs relevées disparaissent ; durées « 3 min 42 s », « 18,4 s » ; variante en clair) ;
  `StatsCharts` (durées en secondes, niveaux, positions dans le temps, tableau du khi² avec les 6 risques, légendes).
  Le bouton « Continuer » de l'écran clique celui que le jeu donne (déroulement inchangé). Un clic sur une vue
  l'agrandit, un autre la remet.
- `menus.css` : section « Statistics screen », seulement les couleurs du thème (`-gp-*`) ; points de contraste : le
  turquoise seulement sur les grands chiffres, ✓ du tableau en couleur du texte, lignes des positions violet et
  turquoise en tirets. Mode **étroit** sous 1 200 px (`gp-stats-narrow` : textes et marges plus petits), onglets et
  sources qui passent à la ligne, liste des durées qui défile si la hauteur manque.
- Icônes Material Symbols (Apache-2.0) ajoutées : `grid_view` (zones d'intérêt), `timeline` (parcours du regard) ;
  `MenuIcon` : `FORWARD`, `HOME`, `AREAS_OF_INTEREST`, `SCAN_PATH`.
- 34 traductions (français, anglais) ; aides : `stats-chart-*` réécrites, `stats-details-*`, `stats-positions-*`,
  `stats-levels-*`, `stats-chi2-*` nouvelles.
- Langue : GazePlay donne des codes à 3 lettres (« fra ») que Java ne connaît pas pour les nombres et les dates
  (« 18.4 », « 2026-11-16 ») : `StatsFigures.javaLocale` les convertit.
- Où est le nombre ? : son thème caché devient `WhereIsTheNumber` (il partageait `WhereIsIt`, que l'en-tête aurait
  montré comme « Où est-ce ? »).
- Captures : `MenuScreenshots` montre maintenant l'écran des statistiques d'une partie d'exemple (simple, avancé,
  positions, khi²), fichiers `5-statistiques-*.png` ; regardées en clair et en sombre à 800, 1 366 et 1 920 px.
- Tests : `StatsContextTest` réécrit (17 tests : ouverture en simple, passage d'un mode à l'autre, style des menus
  sans couleur écrite, en-tête, chiffres par genre de jeu, plus rapide et plus long, durées, langue, vues d'après les
  données, chaque onglet, Continuer, zones d'intérêt et parcours seulement en avancé, dossier, agrandissement, aides),
  `StatsContextFactoryTest` adapté. `gazeplay-core` : 312 tests, 0 échec ; SpotBugs sans alerte.
- **Retours du mainteneur (16/11)** :
  - préciser que la carte de chaleur est **globale** : titre « Carte de chaleur globale et parcours du regard (toute
    la partie) », onglet « Carte de chaleur globale », aide complétée ;
  - **fond blanc** plutôt qu'une image du jeu prise à un moment de la partie (qui faisait croire à la carte de ce
    moment) : `Stats.initGazeMetricsImage` ne dessine plus la capture, fond blanc. **Impact sur les résultats** : les
    images `metricsMouse.png`, `metricsGaze.png`, `metricsMouseAndGaze.png` (et les 3 images « passation-* » de
    GazePlay Eval) écrites désormais ont un fond blanc ; les fichiers déjà produits ne sont pas réécrits ; la capture
    du jeu reste écrite à part (`screenshot.png`) ; aucune donnée (CSV, `replayData.json`) ne change, pas de
    `formatVersion` à monter (les images ne sont relues par aucun programme). La légende (`HeatMap.getColorKey`),
    autrefois en nombres blancs sur la bande noire, a maintenant son fond clair et des nombres foncés : lisible sur
    le blanc comme sur les images écran par écran de GazePlay Eval (vérifié sur une image d'exemple). Aides
    (`stats-heatmap-*`, `eval-files-*`) mises à jour.
- Reste : essai du mainteneur sur une vraie partie (et une fin de passation GazePlay Eval), puis commit ; ensuite les
  écrans Zones d'intérêt et Parcours du regard.

## Zones d'intérêt et Parcours du regard (17/11/2026, maquettes B du mainteneur)

**Fait**, essayé et validé par le mainteneur. Six maquettes proposées (page Artifact « Zones d'intérêt et parcours ») ;
choix : B pour les deux écrans, plus la liste des zones de la maquette A, sans bulle sur les zones.
- Pièces communes (`StatsScreenParts`) : style de l'écran des statistiques (`menus.css`, thèmes clair et sombre),
  en-tête (titre, jeu, variante, profil, date), choix de la source comme « Simple | Avancé » (seulement les entrées de
  la partie), vue de l'écran du jeu réduite à la place disponible, fond blanc dans les deux thèmes (comme les cartes
  de chaleur).
- **Zones d'intérêt** (`AreaOfInterest`) : zones orange, plus foncées avec le temps passé, numérotées ; légende
  « Peu de temps → Beaucoup de temps » ; liste à droite dans l'ordre des numéros, la zone choisie (survolée ou
  cliquée, sur la vue ou dans la liste) ouverte avec première fixation, temps passé, positions enregistrées, retours
  dans la zone ; la Zone 1 ouverte au départ ; rejeu (vitesse réelle, 5 ou 10 fois plus lent ; « 8 fois » retiré)
  suivi par la liste, mené par l'horloge de l'écran (`AnimationTimer`, plus de `java.util.Timer`) ; « Sur les
  cibles : n % » pour les jeux à cibles (ancien « Score: 0.72… »). Zones fusionnées : la première fixation est celle du
  premier passage (l'ancien écran les additionnait) et les positions s'additionnent (l'ancien écran ajoutait des
  secondes) ; affichage seulement, rien n'est écrit sur disque.
- **Parcours du regard** (`ScanpathView`) : Regard / Souris / Souris et Regard ; cercles numérotés reliés dans
  l'ordre ; tout au départ, puis une par une (précédent, Lire, suivant, clic sur la frise du temps), les 3 dernières
  visibles, la fixation en cours en orange avec sa bulle ; « Tout afficher ».
- « Retour aux statistiques » rouvre l'écran des statistiques en mode **Avancé** (`newAdvancedInstance`).
- Retirés : `InfoBoxProps`, `AreaOfInterestProps`, `InitialAreaOfInterestProps` (plus utilisés). 28 textes ajoutés
  (anglais et français). Tests : `AreaOfInterestTest` refait, `ScanpathViewTest` nouveau, retour en mode avancé.

## Retrait des limiteurs (16/11/2026, décision du mainteneur du 4/11/2026)

**Fait** : les limiteurs de temps et de score des réglages (section Jeux, « Limiteur de Temps » et « Limiteur de
Score ») sont retirés.
- `IGameContext` et `GameContext` : `startScoreLimiter`, `startTimeLimiter`, `setLimiterAvailable`, `start`,
  `firstStart`, `stop` (le chronomètre de la limite de temps) et `updateScore` (2 formes) ; leurs appels dans 18 jeux
  (Bulles, Casse-brique, Egg Game, Flower Of Numbers, GazePlay Eval, Memory, Jeu de la taupe, Ninja, Opinions, Race,
  Tir, La bataille de l’espace, Spot The Differences, Sprint Finish, Survive, Défendre le château, Où est… avec
  `PictureCard`). Jeu de la taupe et Ninja : la garde « la limite de score a fini la partie » retirée avec.
- Page des réglages : les 2 lignes et leurs constructeurs ; traductions « Limiter Time » et « Limiter Score » retirées
  de `multilinguism.csv`.
- `Configuration` : propriétés, valeurs par défaut, accesseurs des clés `LIMITER_TIME_ENABLED`, `LIMITER_TIME`,
  `LIMITER_SCORE_ENABLED`, `LIMITER_SCORE`. **Anciens fichiers de réglages** : `ApplicationConfig` garde les clés
  inconnues, un fichier avec ces clés se lit et s’enregistre, elles y restent sans servir (test
  `ConfigurationTest.shouldKeepTheRemovedLimitersInTheFile`, clés ajoutées au fichier de test). Les correspondances
  des anciennes clés `LIMITERS`/`LIMITERT` (`LegacyConfigurationKeys`) restent, comme `FILE_DIR`.
- **Famille Où est…** (9 entrées) : les limiteurs étaient sa seule fin automatique. D’abord rendue sans fin, puis
  **décision du mainteneur (16/11/2026)** : « comme les autres jeux », une fin dans les variantes, **5, 10 ou 15
  écrans, ou sans fin** (`WhereIsItEnd`). Un écran compte quand sa bonne image est choisie ; au dernier, « Bravo » puis
  les statistiques ; « Continuer » recommence une partie. Variantes en `GroupedGameVariant` (`WhereIsItVariants`) :
  le thème en haut (interrupteur seulement quand le jeu en a plusieurs), la fin en dessous, les tailles en boutons ;
  les thèmes et tailles de chaque jeu sont gardés (par exemple 31 pour Où est l’animal ?, 124 variantes avec les fins).
  **Anciennes variantes** (`DimensionDifficultyGameVariant`, `DimensionGameVariant`, dans un raccourci ou une partie à
  rejouer) : toujours lues, sans fin comme avant. Les 18 aides (français, anglais) décrivent la fin. Essayé par le
  mainteneur (options, une partie de 5 écrans jusqu’aux statistiques) : validé. **Compteur** ensuite (demande du
  mainteneur, « comme les autres jeux ») : pastille « Écrans 2 / 5 » (« Écrans 2 » sans fin) dans le coin gauche du
  bandeau du bas, libre depuis le retrait de l’engrenage et déjà évité par la grille ; mise à jour dès qu’un écran est
  trouvé (« 5 / 5 » pendant le « Bravo ») ; une ligne dans les aides.
  Tests : `WhereIsItEndTest` (7, compteur compris) ; `allGamesTest -PallGamesOnly=WhereIsTheAnimal` (nouvelle variante) et `smokeTest`
  (ancienne variante de Où est la forme ?) réussis. Le code de l’ancienne fenêtre des variantes propre à ces jeux
  (`GameVariantDialog`, onglets des thèmes) ne sert plus, laissé tel quel.
- **Aucun fichier de résultats ne change** : les limiteurs ne faisaient qu’arrêter la partie (« Bravo » puis les
  statistiques).
- Tests : `MolesTest.shouldStartTheLimitersOfTheSettings` retiré ; vérifications de `updateScore` retirées
  (Flower Of Numbers, Race, Spot The Differences) ; `ConfigurationContextTest` vérifie que les 2 lignes ne sont plus là.

**Vérifications (16/11, en local)** : compilation de tous les tests ; tests ciblés : `gazeplay-games-commons` 53,
`gazeplay-commons` (configuration) 36 puis 31 après le nouveau test, `gazeplay-core` (réglages, contexte de jeu, aides,
traductions) 101, `gazeplay-games` (les 18 jeux touchés) 286 : **0 échec** ; SpotBugs sans alerte sur les 4 modules.
Essayé et validé par le mainteneur ; commité et poussé (`a127cc8cf`) : **CI verte sur les 7 jobs** (run
`43851869138`).

## Quatrième règle : la durée de fixation (demande du mainteneur du 4/11/2026, à la revue de Ninja)

Dans **tous les jeux**, la durée d'une fixation est **celle des réglages**, qui se change aussi **depuis le jeu**, par
l'engrenage bleu (`FixationLengthControl`) : pas de durée propre à un jeu, et une valeur lue **à chaque fixation**, pas
gardée depuis le début de la partie ou de la manche. Un jeu peut proposer de toucher « tout de suite » (sans fixation,
comme le Tir ou les Bulles) ; dès qu'il y a une fixation, sa durée suit cette règle.

**État au 4/11/2026** (recherche dans le code ; une durée écrite autrement a pu lui échapper) : presque tous les jeux
lisaient déjà la valeur à chaque fixation. **Deux exceptions corrigées** (décision du mainteneur : tout de suite, sans
attendre leur revue) : **Dés** (`ProgressPane`, 2 s écrites en dur) et **Lettres** (`Bloc`, valeur gardée à la création
de la manche). Test `ProgressPaneTest`. **Clic sur la valeur dans l'engrenage** : il remet maintenant 2 s, la vraie valeur
par défaut (il donnait 0,5 s ; `FixationLengthControlTest`). Champs copiés mais jamais lus, à retirer à la revue de leur
jeu : `CakeFactory`, `Cup`, `Potion`, `Labyrinth`.

**Fait vu en passant, non corrigé** : `GameContext.setOffFixationLengthControl()`, appelé par 6 jeux (Dessin, Blocs,
Diviseur, Room, Frogs Race, Follow), ne fait rien : son champ `fixPan` n'est jamais rempli. Le réglage de fixation reste
donc affiché dans leur engrenage. À voir à la refonte de l'engrenage.

## Cinquième règle : le temps avant sélection (demande du mainteneur du 4/11/2026, à l'essai de Memory)

Quand un jeu ou une manche apparaît, rien n'est sélectionnable pendant **le temps choisi dans les réglages** (Jeux,
« Délai avant de pouvoir sélectionner au lancement d'un jeu », clé `GAME_START_DELAY`, **1 s par défaut**, de 0 à 5 s) :
`IGameContext.onGameStarted()`, sans durée propre à un jeu (avant : 2 ou 3 s écrites dans 11 appels, rien dans Bouteilles
dont l'appel était vide). Les autres jeux n'appellent pas ce blocage et n'attendent pas. Une nouvelle clé de réglages,
sans effet sur les fichiers de résultats. Tests : `GameContextTest`, `ConfigurationContextTest`.
**Retour du mainteneur (4/11/2026)** : le délai ne bloquait que la souris, pas le regard (`AbstractGazeDeviceManager`
testait `isDisable()`, qui ignore le parent ; c'est maintenant `isDisabled()`). Les statistiques continuent d'enregistrer
le regard pendant le délai. Test `GazeDispatchCharacterizationTest`.

## Sixième règle : le sens de l'anneau (demande du mainteneur du 4/11/2026, à l'essai de Memory)

« Anneau » = tout indicateur de fixation, autour d'une carte comme rond (décision du mainteneur). Tous partent **du haut
et tournent dans le sens des aiguilles d'une montre**. Les contours de cartes allaient en sens inverse depuis le haut à
gauche (mesuré sur un rendu) : `GameStyle.clockwiseRing` et `fillRing`, utilisés par Memory, Où est… (`PictureCard`),
Flower Of Numbers, Opinions et GazePlay Eval. Les anneaux ronds sont des arcs de longueur négative (`FixationRing`,
Bulles, Tir…) ou un cercle tourné de -90° (Sounds Of Life, GazePlay Eval). Test : `GameStyleRingTest`.
**Memory** : sur une carte cachée, l'anneau prend la couleur du « ? » (`-gp-on-accent`), il était invisible.

## Marche à suivre pour chaque jeu

Chaque jeu passe par les mêmes 8 étapes. Les étapes 1 et 2 ne changent rien : elles finissent par une proposition que
le mainteneur valide avant tout changement.

| Étape | Quoi | Résultat |
|---|---|---|
| **1. État des lieux** | Lire le code du jeu (`gazeplay-games/.../games/<jeu>`), ses variantes et ses ressources ; le lancer en vrai (souris, Tobii si possible) ; captures « avant » | Fiche du jeu : ce qu'il fait, ses variantes, ses défauts vus (bugs, lenteurs, textes non traduits) |
| **2. Propositions** | Graphisme (style des menus : couleurs, polices, contours ; lisibilité au regard : taille des cibles, contraste, retour visuel de la fixation), gameplay (règles, difficulté, progression, récompense, fin de partie, variantes utiles ou à retirer), images à remplacer | Liste courte, classée, **validée par le mainteneur** |
| **3. Images et sons** | Remplacer les ressources non libres ou à risque (voir la colonne « Images ») ; noter source et licence | Ressources libres, créditées dans `outils/ressources/README.txt` et la licence affichée |
| **4. Graphisme** | Appliquer ce qui a été validé ; garder les noms de fichiers ou adapter le code | Jeu au nouveau style |
| **5. Gameplay** | Appliquer ce qui a été validé ; ne pas changer ce que les statistiques enregistrent sans versionner le format | Règles améliorées |
| **6. Tests** | Tests du jeu (en ajouter si le jeu n'en a pas), `build`, `allGamesTest -PallGamesOnly=<nameCode> -PallGamesRepeat=5`, essai réel du mainteneur | Tout vert, retours du mainteneur pris en compte |
| **7. Finitions** | Nouvelle vignette du menu (`common/Thumbnails`), traductions (au moins français et anglais), **aide du jeu** (`data/help/games/<NameCode>-fra.txt` et `-eng.txt` : le principe, comment jouer, comment gagner, les variantes ; ajouter le jeu à `GameHelpTest`), mise à jour de ce document (colonnes et fiche) | Jeu terminé |
| **8. Commit** | Sur demande du mainteneur, un commit par jeu (`feat(<jeu>): …`) | Historique propre, un jeu à la fois |

**Fiche à remplir pour chaque jeu** (en bas de ce document, section « Fiches ») :

```
### <Jeu> (nameCode) — <date>
- Ce qu'il fait / variantes :
- Défauts vus :
- Propositions (validées ✔ / refusées ✘) :
- Images et sons remplacés :
- Fait (graphisme, gameplay) :
- Vérifications :
- Commit :
```

## Ordre de passage

Les jeux qui partagent leur code sont traités ensemble (une amélioration profite à toute la famille). L'ordre va du plus
urgent (images non libres, jeux très joués) au plus simple ; le mainteneur peut le changer.

1. **Famille Where Is It** (un même code, `whereisit`) : Where Is The Animal, Where Is The Sound (images non libres),
   puis Color, Flag, Letter, Number, Shape, Find The Odd One Out, Where Is It.
2. **Coloring** (image non libre : Hello Kitty).
3. **Frogs Race** (image non libre probable), puis Horses et Horses Simplified (mêmes Biboules).
4. **Famille Memory** (6 entrées, images par défaut) : Memory, Memory Letters, Memory Numbers, Open Memory (×3).
5. **Jeux à images à risque** : Sounds Of Life, Spot The Differences, Pet, Flower Of Numbers, Opinions, Sprint Finish
   (×2), Bubbles (×2), Egg Game (×2).
6. **Jeux de tir et d'action** : Shoot The Biboules, Shoot The Robots, Survive Against Robots (×2), Space Game, Tower
   Defense, Casse-Brique, Ninja, Whac-A-Mole, Biboule Jump, Gaze Race.
7. **Jeux de réflexion** : Labyrinth, Puzzle, Rush Hour, Train Switches, Connect4, Tic Tac Toe, Simon, Order, Rock Paper
   Scissors, Cups and Balls, Magic Potions.
8. **Jeux de calcul et de lettres** : Math101 (×5), Divisor, Rabbits, Dice, Goose Game, Letters, Dot To Dot.
9. **Jeux de création et divers** : Scribble, Scratch Card, Magic Cards, Cream Pie, Cakes, colorblend, Piano, Bottle,
   Room, Blocks, Ladder, Follow.
10. **GazePlay Eval et GazePlay Eval Test** : en dernier (contrat avec le site GazePlay Eval, format de résultats
    versionné).

Après chaque famille : `allGamesTest` complet (67 entrées depuis le 2/11/2026), et point avec le mainteneur.

## Légende des images

- **Non libre** : à remplacer.
- **Risque** : photo ou illustration sans source : demander à l'auteur (historique git) ou remplacer.
- **À confirmer** : dessin probablement fait par l'étudiant qui a créé le jeu.
- **OK** : libre, ou sans originalité (lettres, formes, couleurs, drapeaux).
- **Remplacé le 28/10** : images refaites (OpenMoji ou dessin par script), à regarder en vrai.

## Jeux (77 entrées du catalogue au 29/10/2026, 71 depuis le 30/10 : Horses Simplified et les 5 autres Memory sont des variantes)

| Jeu (nameCode) | Images (inventaire du 28/10/2026) | Graphisme | Gameplay |
|---|---|---|---|
| **Where Is The Animal** (`WhereIsTheAnimal`) | **Remplacées le 29/10** : 144 photos Wikimedia Commons (CREDITS.txt). Le dossier `whereIsTheAnimalDynamic` (80 photos Pixabay d'avant 2019) est libre probable | ✔ 29/10 (cartes, anneau, bandeau) | ✔ 29/10 (variantes exactes, Réécouter, pas de répétition) |
| **Where Is The Sound** (`WhereIsTheSound`) | **Remplacées le 29/10** : 64 photos Commons, triangle dessiné, harpe du Met ; 11 sons remplacés, 13 de La Sonothèque (CC0) | ✔ 29/10 | ✔ 29/10 (son dans toutes les langues) |
| Where Is The Color, Flag, Letter, Number, Shape | OK (couleurs unies, drapeaux, lettres, chiffres, formes) | ✔ 29/10 | ✔ 29/10 (Voyelles, Consonnes justes) |
| Find The Odd One Out (`FindTheOddOneOut`) | Libre probable : 48 photos Pixabay d'avant 2019 | ✔ 29/10 | ✔ 29/10 (consigne dite, pas de doublon) |
| Where Is It (`WhereIsIt`, images de l'utilisateur) | Pas d'image propre | ✔ 29/10 (et fenêtre du dossier) | ✔ 29/10 |
| **Coloring** (`Coloring`) | **Remplacés le 29/10** : 24 contours OpenMoji (CC BY-SA 4.0) ; Hello Kitty et les anciens coloriages retirés | ✔ 29/10 (boîte à outils, anneau, carte) | ✔ 29/10 (3 palettes + palette personnalisée, annuler, recommencer) |
| **Sounds Of Life** (`SoundsOfLife`) | **Remplacées le 30/10** : 4 décors dessinés, 21 animaux OpenMoji ; 21 sons (15 de Commons, 6 de Where Is The Sound), crédités | ✔ 30/10 (anneau, nom de l'animal) | ✔ 30/10 (rejeu, placement sans fond, exception) |
| **Spot The Differences** (`SpotDifference`) | **Remplacées le 30/10** : 8 scènes dessinées par script (décors du projet, objets OpenMoji), son synthétisé | ✔ 30/10 (grandes images, pastille, vert, flèche dans le coin) | ✔ 30/10 (fixation des réglages, images enchaînées, indice 20 s, 3 niveaux) |
| **Pet** (`Pet`) | **Remplacées le 30/10** : 4 pièces dessinées, objets OpenMoji, bouche triste ; la Biboule du projet gardée | ✔ 30/10 (boutons ronds, jauges nommées, bulle) | ✔ 30/10 (2 min par jauge, Biboule triste, activités claires, plantage corrigé) |
| **Flower Of Numbers** (`FlowerOfNumbers`) | **Remplacées le 2/11** : mains, dés, pièces et billets génériques dessinés par script ; fleur et auras dessinées par le jeu (avant : 21 images à risque, dont des reproductions de l'euro) | ✔ 2/11 (cartes de la couleur des pétales, anneau, plateau mis à l'échelle) | ✔ 2/11 (règle du mainteneur : total de tous les pétales, chaque valeur une fois ; modes Guidé, Libre, Tous les pétales ; jusqu'à 10 à 50 ; buts comptés) |
| **Opinions** (`Opinions`) | **Retirées le 2/11** : les 9 images (photos d'aliments jamais montrées, visages brillants) ; le jeu ne joue que les images de l'utilisateur | ✔ 2/11 (image en carte au centre, boutons « J'aime » / « Je n'aime pas » à icônes, anneau) | ✔ 2/11 (règle du mainteneur : images de l'utilisateur une par une, réponses enregistrées dans `-opinions.csv`) |
| **Sprint Finish** (`SprintFinish` ; `SprintFinishMouse` retiré, devenu une variante) | **Remplacées le 2/11** : chat, chien (recoloré) et poisson OpenMoji, prairie et gamelle dessinées ; haies, barrières, boutons, rondins dessinés par le jeu | ✔ 2/11 (plateau à l'échelle de l'écran, compte à rebours, chien regardé entouré, sons) | ✔ 2/11 (règle du mainteneur : seul, à deux ; cartes au hasard ; 5 / 10 / 15 cartes) ; 3/11 : « seul au clavier » retiré (seul : regard ou souris selon le réglage) |
| **Bubbles** (`Bubbles` ; `ColoredBubbles` et `PortraitBubbles` réunis) | **Remplacées le 2/11** : 3 paysages sous la mer dessinés, animaux OpenMoji, sons refaits | ✔ 2/11 (vraies bulles, vitres dépolies, compte 12 / 36) | ✔ 2/11 (règle du mainteneur : une carte, image à découvrir puis nouvelle image, éclater dès le regard ou après fixation) |
| **Egg Game** (`EggGame` ; `PersonalizeEggGame` réuni) | **Remplacées le 2/11** : œuf dessiné par le jeu, prairie et nid dessinés, animaux OpenMoji, sons refaits | ✔ 2/11 (nid, fêlures qui grandissent, éclosion animée, anneau) | ✔ 2/11 (règle du mainteneur : une carte, sans fin, rester sur l'œuf suffit, plus de « rétrécie ») |
| **Frogs Race** (`FrogsRace`) | **Remplacées le 30/10** : grenouilles et mare dessinées pour le projet (`make_race_images.py`) ; `Racer.png` (non libre, inutilisé), le tube rouge et la cage retirés ; Biboules gardées (dessins du projet) | ✔ 30/10 (couloirs, « Toi », langue, pastille) | ✔ 30/10 (Facile/Normal/Difficile, classement, statistiques justes) |
| **Magic Potions** (`Potions`) | **Remplacé le 28/10** : fioles, chaudron, bulle, décor (dessinés par script), explosion (OpenMoji) ; **10/11** : sons faits par script (`make_potions_sounds.py`) ; vignette faite d'une capture | ✔ 10/11 (nom et recette sous la bulle, fiole qui va verser au-dessus du chaudron, chaudron de la couleur du mélange, explosion, cliente qui saute de joie, anneau, vies en cœurs, toute la fiole regardée) | ✔ 10/11 (règle du mainteneur : avec ou sans la recette, 3 vies, fin après 3 / 5 / 10 potions ou sans fin, les trois couleurs font du marron) — validé le 10/11 |
| **Labyrinthe** (`Labyrinth`) | **9/11** : les 19 dessins retirés (la maison ressemblait à une image de banque d'images) ; souris, fromage et maison dessinés par script (`make_labyrinth_images.py`), haies dessinées par le jeu ; les 9 animaux sans fond de source inconnue remplacés par OpenMoji (renard et tortue, en double, retirés ; pingouin et grenouille ajoutés) ; vignette faite par le script | ✔ 9/11 (labyrinthe de haies vu de dessus, centré, murs fins entre les cases, anneau, flèches rondes, pastille) — à essayer | ✔ 9/11 (règle du mainteneur : un vrai labyrinthe à chemin unique, nouveau à chaque fromage, fin après 3 / 5 / 10 ou sans fin, Facile 3 × 5 / Normal 5 × 7 / Difficile 7 × 9, 3 façons de déplacer, souris ou animal) — à essayer |
| **Memory** (une seule carte depuis le 30/10, avant 6) | **Remplacées le 30/10** : les 9 images par défaut à risque (OpenMoji, 8 jeux en profitent), dos de carte dessiné par le jeu ; lettres et chiffres dessinés (Fredoka) | ✔ 30/10 (cartes, anneau, retournement, cadres, pastille) | ✔ 30/10 (une carte, Mes images, Dynamique corrigé, 1,5 s) |
| **Ninja** (`Ninja`) | **4/11** : verger et 8 fruits dessinés par script (`make_ninja_images.py`), sons refaits (`make_ninja_sounds.py`), vignette refaite ; plus d'images par défaut | ✔ 4/11 (fruits, lame et moitiés, anneau, pastille) | ✔ 4/11 (règle du mainteneur : un fruit à suivre, couper dès qu'on touche ou après fixation, sans fin / 20 / 50, Lente / Normale / Rapide / Adaptative, Mes images) |
| **Cartes à gratter** (`ScratchCard`) | **12/11** : pas d’image propre ; couche argentée, étoiles et points d’interrogation dessinés par le jeu ; animaux par défaut (OpenMoji) ou Mes images ; 2 sons faits par script (`make_scratchcard_sounds.py`) ; vignette faite d’une capture | ✔ 12/11 (carte aux proportions de l’image et aux coins arrondis, couche argentée brillante à motif, pièce dorée qui suit le regard et gratte sous elle, bord doux, pastille des cartes, étoile et « Bravo ! » en bas de la carte) | | ✔ 12/11 (règle du mainteneur : un vrai jeu à part de Blocs, une pièce déplacée par le regard, lissée, qui gratte tout le long du chemin, 90 % pour découvrir (essai du mainteneur : 60 % au début), petite / moyenne / grosse pièce, Animaux ou Mes images, fin après 3 / 5 / 10 cartes ou sans fin) — validé le 12/11 |
| **Cartes magiques** (`MagicCards`) | **12/11** : le dos des cartes et `blue-card-game.png` (inutilisé), de source inconnue, et la croix `error.png` (Flaticon, lue seulement par ce jeu) retirés ; cartes dessinées par le jeu ; son du retournement fait par script (`make_magiccards_sounds.py`), sons des Gobelets, de Dés et du Jeu de l’oie ; vignette faite d’une capture | ✔ 12/11 (cartes arrondies au dos de la couleur principale, anneau autour de la carte, retournement animé, mauvaise carte grisée avec une croix, image qui grandit au milieu, étoile et « Bravo ! », pastilles de la consigne et des images) | ✔ 12/11 (règle du mainteneur : Chercher ou **Magique** (l’image montrée, les cartes retournées et mélangées deux par deux sur des arcs, puis à retrouver), 3 / 4 / 6 / 9 cartes, erreur comptée sans vies, mauvaise carte qui reste retournée, Animaux ou Mes images, fin après 3 / 5 / 10 images ou sans fin) — validé le 12/11 |
| **Tartes à la crème** (`Creampie`) | **12/11** : la main, la tarte (`gateau.png`) et le son `missile.mp3`, de source inconnue, remplacés par des dessins et 2 sons faits par script (`make_creampie_images.py`) ; crème dessinée par le jeu ; vignette faite d’une capture | ✔ 12/11 (cible ronde au cadre de la couleur principale, anneau, main en bas avec sa tarte, tarte qui vole en arc en tournant, crème avec coulures et cerise, image qui tremble, pastille des tartes) | ✔ 12/11 (règle du mainteneur : la tarte s’écrase vraiment, après une fixation ou dès qu’on regarde, cibles immobiles ou qui bougent, petites / moyennes / grandes, Animaux ou Mes images, fin après 10 / 20 / 30 tartes ou sans fin) — validé le 12/11 |
| **Blocs** (`Blocks`) | **13/11** : pas d’image propre ; blocs dessinés par le jeu sur les animaux par défaut (OpenMoji) ou Mes images ; vignette refaite (capture) | ✔ 13/11 (blocs de couleurs douces en damier, disparition animée, cadre, anneau, pastilles) | ✔ 13/11 (règle du mainteneur : au regard ou par fixation, 3 × 3 / 5 × 5 / 8 × 8, 3 / 5 / 10 images ou sans fin, blocs restants qui clignotent après 5 s) |
| **Casse-brique** (`CasseBrique`) | **3/11** : plus d'image de l'ancien dossier `opinions` en fond ; fond dessiné par le jeu ou variante « Mes images » ; vignette refaite (capture) | ✔ 3/11 (briques arrondies aux couleurs douces, éclat, cœurs, pastille, extraterrestre redessiné) | ✔ 3/11 (règle du mainteneur : 3 vies, toutes les briques pour gagner, Facile / Normal / Difficile, 4 dessins gardés) |
| **Jeu de taquin** (`Puzzle`) | **9/11** : les 36 images découpées d'avance et la vignette retirées ; mer, montgolfières et pré des Biboules dessinés par script (`make_puzzle_images.py`, Biboules du Tir) ; la Joconde reprise de Wikimedia Commons (domaine public) ; chiffres dessinés par le jeu ; vignette faite par le script | ✔ 9/11 (plateau de bois centré avec son modèle à côté, pièces arrondies, bord de couleur sur les pièces qui glissent, anneau, pastille, étoile pour la dernière pièce des chiffres) — à essayer | ✔ 9/11 (règle du mainteneur : toujours une solution, vraie case vide, Facile 3 × 3 peu mélangé / Normal 3 × 3 tout mélangé / Difficile 4 × 4, fin après 1 / 3 / 5 ou sans fin, chiffres / images / Mes images) — à essayer |
| **La pièce** (`Room`) | **13/11** : les 9 images des murs et des flèches (source inconnue) et le ciel ESA/Hubble (lu par aucun code) retirés ; murs et meubles dessinés par le jeu, 32 objets OpenMoji (CC BY-SA 4.0) ; vignette refaite (capture) | ✔ 13/11 (vue en 2D mur par mur, 4 pièces de couleur, flèches rondes, boussole, carte de la question, anneau) | ✔ 13/11 (règle du mainteneur : Cherche ou Explorer, 4 pièces ou toutes, avec l’image ou le mot seul, 5 / 10 / 20 objets ou sans fin, aide après 15 s) |
| **Défendre le château** (`TowerDefense`) | **3/11** : les 23 images retirées ; tout dessiné par script (`make_towerdefense_images.py`), neige par le jeu | ✔ 3/11 (polices des jeux, pastilles des prix, cercle de choix aux couleurs des menus, vignette) | ✔ 3/11 (règle du mainteneur : vagues à la demande ou automatiques, Facile / Normal / Difficile, sans fin / 10 / 20 vagues, « Perdu ! », carte au hasard ; 4 tours, revente et blizzard gardés) |
| **Aiguillages** (`TrainSwitches`) | **10/11** : les 43 dessins et la vignette retirés (locomotives proches de l'emoji EmojiOne, gares de banque d'images probables) ; tout dessiné par le jeu (trains, gares, rails, aiguillages, tunnel), vignette faite d'une capture ; 5 sons remplacés par 4 faits par script (`make_trainswitches_sounds.py`) | ✔ 10/11 (vu de dessus, rails à coins arrondis, aiguillage montrant ses deux chemins, symbole par couleur sur le train et sa gare, anneau, pastilles, halo et bouton « Reprendre », aperçu du prochain train sur le tunnel) | ✔ 10/11 (règle du mainteneur : 9 circuits, 3 par niveau, Facile 3 / Normal 5 / Difficile 8 gares, nouveau circuit tous les 5 trains, fin après 5 / 10 / 20 trains ou sans fin, un à la fois / pause à chaque aiguillage / en continu, plus de zone de texte ; vitesse selon la durée de fixation) — validé le 10/11 |
| **Tir** (`Shooter` ; Shoot The Biboules et Shoot The Robots réunis) | **2/11** : tout redessiné par script (décors, robots, cage, soucoupe, éclairs, baguette, canon), sons refaits ; les Biboules gardées (mascotte du laboratoire), puis modernisées le 3/11 (bouche et ailes d'origine) ; musique CC0 | ✔ 2/11 (score lisible, cibles moins grandes, décors doux) | ✔ 2/11 (règle du mainteneur : une carte, tir immédiat ou fixation, sans fin / 50 / 100 cibles / 1 / 3 min) |
| **Survive Against Robots** (`SurviveAgainstRobots` ; une seule carte depuis le 3/11, avant 2) | **3/11** : les 12 dessins retirés ; 3 décors et 4 bonus dessinés par script (`make_survive_images.py`) ; la Biboule et les robots du Tir | ✔ 3/11 (cœurs, pastilles, décor au hasard parmi 3, vignette) | ✔ 3/11 (règle du mainteneur : 3 vies, sans fin / 1 / 3 min / 20 / 50 robots, souris ou regard selon le réglage des entrées, tir automatique ou vers l'avant, 3 niveaux, 4 bonus) |
| **Space Game** (`SpaceGame`) | **3/11** : les 12 images retirées ; fond, fusée, soucoupes et boss dessinés par script (`make_space_images.py`) | ✔ 3/11 (fond de nuit douce choisi, cœurs, pastilles, jauge du boss, vignette) | ✔ 3/11 (règle du mainteneur : 3 vies, sans fin ou boss après 1 / 3 min ou 20 / 50 extraterrestres, boss de 15 / 30 / 50 points de vie, 4 / 6 / 8 extraterrestres) |
| **La Fabrique à gâteaux** (`Cakes`) | **12/11** : les 24 images (faites dans Photoshop en 2018, auteur non prouvé) et les 3 sons de source inconnue retirés ; gâteaux, plat et table dessinés par le jeu (Biboules ailées redessinées) ; 2 sons faits par script (`make_cakes_sounds.py`) ; vignette faite d’une capture | ✔ 12/11 (étages en cylindre aux 4 couleurs, 5 nappages qui coulent, 3 accessoires autour des étages du dessous (ruban, perles, cœurs), 3 sortes de bonbons sur le dernier étage, parapluies ou Biboules ailées, modèle sur une carte à droite, partie fausse encadrée de rouge qui clignote, onglets des étapes, boutons qui montrent le résultat, anneau, étoile et « Bravo ! ») — à réessayer | ✔ 12/11 (règle du mainteneur : parcours guidé sans menus, Copier le modèle Facile 1 étage / Normal 3 étages / Difficile modèle caché avec « Voir le modèle », choix faux posé quand même et compté, **mode Libre** jusqu’à 3 étages, fin après 1 / 3 / 5 gâteaux ou sans fin ; essai : bonbons seulement sur le dernier étage, accessoire sur les autres) — à réessayer |
| **Suivre le chemin** (`Follow`) | **13/11** : les 13 images retirées (source inconnue) ; carte, haies, pièces, clés, portes et coffre dessinés par le jeu, Biboule du Tir ; 3 sons faits par script ; vignette refaite (capture) | ✔ 13/11 (carte du Labyrinthe, haies arrondies, Biboule d’une case environ, pièces dorées, clés et portes de couleur, coffre, petit rond du regard) | ✔ 13/11 (règle du mainteneur : Pièces ou Clés, 3 niveaux, 1 / 3 / 5 cartes ou sans fin, nouvelle carte à chaque fois, piège retiré) |
| **Horses, Horses Simplified** | **Remplacées le 30/10** : plateaux et boutons du dé dessinés pour le projet (`make_horses_images.py`, d'après `positions*.json`) ; `selector.png` retiré ; Biboules gardées | ✔ 30/10 (fond des menus, équipe en cours, anneaux, cartes) | ✔ 30/10 (contre l'ordinateur, dé équilibré, règles corrigées) |
| **Diviseur** (`Divisor`, une seule carte depuis le 12/11, avant 2 : Lapins est un thème) | **12/11** : les 7 lapins et la prairie gardés comme dessins du projet (métadonnées Photoshop : dessinés de janvier à avril 2018, documents insérés tous créés pendant le travail sur le jeu ; commités par kuhlkrein, comme les Biboules) ; `coeur.png` et `explosion.png` (inutilisés) retirés ; sons des Bulles ; vignette faite d'une capture, celle de Lapins retirée | ✔ 12/11 (lapins entiers sans déformation, images en rond avec un bord blanc, confettis et son à l'éclatement, anneau, pastille, temps à la fin) | ✔ 12/11 (règle du mainteneur : une seule carte, Lapins / Animaux / Mes images, dès qu'on touche ou après fixation, Facile 2 / Normal 3 / Difficile 4 divisions (7 / 15 / 31 cibles, hauteur de l'écran en 5 / 3 / 2 s), plus petite cible à un dixième de la hauteur, « Bravo » et le temps) — validé le 12/11 |
| **Biboule Jump** (`BibJump`) | **4/11** : ciel, nuages, tremplin et sons faits par script (`make_biboulejump_images.py`, `make_biboulejump_sounds.py`) ; Biboules du Tir | ✔ 4/11 (Biboule non déformée, ciel, nuages et tremplin plus grand, cœurs, pastilles, vignette) | ✔ 4/11 (règle du mainteneur : 3 vies, retour sur un nouveau nuage avec les points gardés ; sans fin, 1 ou 3 min ; Facile / Normal / Difficile ; même saut sur tout écran ; plus de record) |
| **Pierre papier ciseaux** (`RockPaperScissors`) | **10/11** : les 7 dessins retirés (gants de dessin animé proches d'un personnage commercial, parc, pouces) ; mains d'OpenMoji (`make_rockpaperscissors_images.py`), sons faits par script ; vignette faite d'une capture | ✔ 10/11 (trois cartes avec la main et son nom, poings qui se balancent pendant « Pierre… papier… ciseaux ! », main gagnante qui grossit, messages sous les mains, anneau, pastille du score) | ✔ 10/11 (règle du mainteneur : contre l'ordinateur en 2 / 3 / 5 manches gagnantes ou sans fin, l'ordinateur peut gagner ; apprendre la règle en 5 / 10 bonnes réponses ou sans fin, erreur expliquée) — validé le 10/11 |
| **Piano** (`Piano`) | **13/11** : les 5 notes et la galaxie (source inconnue) et les 3 fichiers MIDI (deux morceaux protégés) retirés ; tout dessiné par le jeu, chansons du domaine public écrites dans le code ; vignette refaite (capture) | ✔ 13/11 (clavier droit d’une octave, touches de couleur nommées, touches noires, cadre et flèche, anneau, notes qui s’envolent) | ✔ 13/11 (règle du mainteneur : Chansons ou Libre, 4 chansons, fin 1 / 3 / 5 / sans fin, touche fausse sans erreur) |
| **Apprends les Maths** (`Math101`, une seule carte depuis le 10/11, avant 5) | **10/11** : les 6 images retirées (5 de source inconnue, et le tableau d'Openclipart), tableau et cartes dessinés par le jeu, Biboule jaune du Tir ; 2 sons faits par script (`make_math101_sounds.py`) ; vignette faite d'une capture | ✔ 10/11 (tableau noir à la craie, réponse écrite en jaune, Biboule qui saute de joie, 3 grandes cartes, coche ou croix, anneau, vies en cœurs) | ✔ 10/11 (règle du mainteneur : une seule carte, 7 sujets, niveaux jusqu'à 10 / 20 / 100 ou par tables, jamais de 0, mauvaises réponses proches, chercher jusqu'à trouver ou 3 vies, fin après 5 / 10 / 20 opérations ou sans fin) — validé le 10/11 |
| **Bouteille** (`Bottle`) | **13/11** : les 5 images (2020, auteur non prouvé) et le son de verre (source inconnue) retirés ; tout dessiné par le jeu, sons faits par script ; vignette refaite (capture) | ✔ 13/11 (stand de fête foraine, bouteilles de 4 couleurs à symbole, balle, éclats de verre, carte de la couleur, anneau, pastilles) | ✔ 13/11 (règle du mainteneur : Tout casser ou La bonne couleur, 4 / 8 / 12 / 16 bouteilles, 3 tailles, séries 1 / 3 / 5 ou sans fin, plusieurs balles à la fois) |
| **Course du regard** (`GazeRace`) | **9/11** : les 4 images retirées ; voitures, barrière et choc dessinés par script (`make_gazerace_images.py`), route dessinée par le jeu, vignette faite par le script | ✔ 9/11 (route aux couleurs douces, voitures vues de dessus, cœurs, pastilles, tailles à l'échelle de l'écran) | ✔ 9/11 (règle du mainteneur : 3 vies, sans fin / 1 / 3 min, Facile / Normal / Difficile, route horizontale ou verticale, 1 point toutes les 3 s ; barrière gardée ; ligne fine au milieu) |
| **Embouteillage** (`RushHour`, avant « Rush Hour ») | **9/11** : les 4 images et la vignette retirées ; camions et bus dessinés par script (`make_trafficjam_images.py`), voitures de la Course du regard, parking dessiné par le jeu ; les 33 parkings de source inconnue remplacés par 90 parkings faits par script (`make_trafficjam_levels.py`) | ✔ 9/11 (parking vu de dessus centré, véhicules de couleurs différentes, voiture rouge à sortir, ouverture et flèche, cases libres allumées, bouton « Recommencer », anneau, pastille) — à essayer | ✔ 9/11 (règle du mainteneur : nouveau nom, nos propres parkings classés Facile 3-8 / Normal 9-16 / Difficile 17-30 coups, choisir le véhicule puis la case, « Recommencer », fin après 1 / 3 / 5 ou sans fin) — à essayer |
| **Morpion** (`TicTacToe`) | **10/11** : les 3 images de source inconnue (croix, rond, case blanche) retirées, tout dessiné par le jeu ; 3 sons faits par script (`make_tictactoe_sounds.py`) ; vignette faite d'une capture | ✔ 10/11 (cases arrondies, croix rouge et rond bleu qui se dessinent, case regardée éclairée avec le symbole en attente et l'anneau, bande jaune sous les 3 symboles gagnants, pastilles du tour et du score) | ✔ 10/11 (règle du mainteneur : ordi facile / moyen / difficile (parfait mais 1 erreur sur 5 coups, choix A) ou à deux, celui qui commence change à chaque partie, match en 1 / 3 / 5 parties ou sans fin, match nul, « Bravo » seulement si le joueur gagne) — validé le 10/11 |
| **Ordre** (`Order`) | **10/11** : les 3 images de source inconnue (cible, juste, faux) retirées, cibles dessinées par le jeu ; 3 sons faits par script (`make_order_sounds.py`) ; vignette faite d'une capture | ✔ 10/11 (cibles toutes pareilles qui apparaissent avec un rebond, numéro et coche (juste) ou croix (faux), bonne réponse montrée, anneau, vies en cœurs, pastilles) | ✔ 10/11 (règle du mainteneur : mémoire de l'ordre d'apparition, 3 vies, 3 / 5 / 7 cibles ou progressif jusqu'à 10, fin après 3 / 5 / 10 manches ou sans fin, plus de cibles qui se chevauchent) — validé le 10/11 |
| **Jeu de la taupe** (`WhacAMole`) | **4/11** : les 3 images et les 2 sons retirés ; pré, trou, taupe et sons faits par script (`make_moles_images.py`, `make_moles_sounds.py`) ; Biboules du Tir | ✔ 4/11 (cible qui sort de derrière le bord du trou, sans déformation, étoile, anneau, pastilles, vignette) | ✔ 4/11 (règle du mainteneur : taupes, Biboules ou Mes images ; dès qu'on regarde ou après fixation ; 6 ou 9 trous, 1 à 3 cibles, temps dehors = fixation + 3 / 2 / 1,5 s ; sans fin, 1 ou 3 min, 20 ou 50) |
| **Mélanger les couleurs** (`colorblend`) | **13/11** : le parc (ancien fond de Pierre papier ciseaux) et le verre, de source inconnue, retirés ; tout dessiné par le jeu ; vignette refaite (capture) | ✔ 13/11 (grand pot, pots de peinture, carte de la couleur à faire, anneau, pastilles) | ✔ 13/11 (règle du mainteneur : Défi ou Libre, mélange de peintre RYB, Facile / Normal / Difficile, 5 / 10 / 20 couleurs ou sans fin) |
| **Répète après moi** (`Simon`, avant « Simon ») | **10/11** : les 2 images (juste, faux) et les 7 notes de source inconnue retirées ; appareil dessiné par le jeu ; 4 notes (do, mi, sol, do aigu), erreur et réussite faites par script (`make_simon_sounds.py`) ; vignette faite d'une capture | ✔ 10/11 (appareil rond à la taille de l'écran, 4 quarts aux couleurs douces qui s'illuminent, symbole par couleur, longueur de la mélodie et état au milieu, anneau, pastilles, vies en cœurs) | ✔ 10/11 (règle du mainteneur : nouveau nom, classique à 3 vies / à deux / libre, mélodie de 5 / 8 / 12 notes ou sans fin, erreur montrée tout de suite, 0,85 s par note au lieu de 3 s) — validé le 10/11 |
| **Dés** (`Dice`) | **12/11** : `roll.png` plus lu (bouton dessiné par le jeu ; encore lu par le Jeu de l’oie) ; texture des faces du dé et son du lancer redessinés par script (`make_dice_images.py`, `make_dice_sounds.py`, communs avec les Petits chevaux et le Jeu de l’oie), 2 sons faits par script ; vignette composée par le script | ✔ 12/11 (tapis de jeu vert, dés 3D avec une ombre, bouton rond « Lancer », total en grand, 3 grandes cartes, coche ou croix, anneau partout, vies en cœurs) | ✔ 12/11 (règle du mainteneur : deux modes, Compter les points (1 / 2 / 3 dés, mauvais totaux proches, chercher jusqu’à trouver ou 3 vies, fin après 5 / 10 / 20 ou sans fin) et Lancer les dés (1 à 6, un dé seul relancé par une fixation) ; rien ne se relance pendant un lancer) — validé le 12/11 |
| **Jeu de l’oie** (`GooseGame`) | **12/11** : plateau redessiné par script sur les mêmes centres de cases (`make_goose_images.py` : chemin en spirale, cases rondes numérotées, oies, pont, auberge, puits, prison, flèche du retour, étoile de la fin, drapeau du départ) ; 6 sons refaits et 3 ajoutés (`make_goose_sounds.py`) ; `roll.png` retiré ; Biboules du Tir sur un socle ; vignette faite d’une capture | ✔ 12/11 (bandeau du tour et des messages, une phrase à la fois, socle de la couleur du pion, bouton rond « Lancer », dés 3D sur une carte au milieu, anneau) | ✔ 12/11 (règle du mainteneur : contre 1 à 3 ordinateurs ou 2 à 4 joueurs, règles classiques ou simples (les oies seulement), tous libérés si tous attendent, « Bravo » si une personne gagne puis les statistiques) — validé le 12/11 |
| **Point par point** (`DotToDot`) | **12/11** : `background.png` (blanc, inutilisé) et les 40 figures sans nom retirés ; 24 figures nommées faites par script (`make_dottodot_figures.py`) ; vignette faite d’une capture | ✔ 12/11 (grands disques numérotés, traits de la couleur principale qui se tracent, dessin qui se colore avec son nom, point suivant qui grossit en Facile, anneau, proportions gardées) | ✔ 12/11 (règle du mainteneur : nombres ou lettres, Facile 4-7 / Normal 8-12 / Difficile 13-20 points / Progressif, erreur comptée, points reliés ignorés, dernier trait automatique, fin après 3 / 5 / 10 dessins ou sans fin) — validé le 12/11 |
| **Échelle** (`Ladder`) | **13/11** : sa copie de la Biboule retirée (celle du Tir à la place) ; échelle dessinée par le jeu, animaux par défaut (OpenMoji) ou Mes images ; vignette refaite (capture) | ✔ 13/11 (cordes de couleur, barreaux horizontaux, départs ronds, chemin tracé, image entourée, anneau) | ✔ 13/11 (règle du mainteneur : Libre (d’abord « Observer ») ou Viser, 3 / 4 / 5 cordes, 3 / 5 / 10 parties ou sans fin, bon départ entouré après 2 erreurs) |
| **Gobelets Pass Pass** (`CupsBalls`) | **10/11** : le gobelet de source inconnue retiré ; gobelets, balle et table dessinés par le jeu ; 3 sons faits par script (`make_cups_sounds.py`) ; vignette faite d'une capture | ✔ 10/11 (gobelets rouges à rayures bien plus grands, échanges en arc, gobelet soulevé sur la balle, anneau, vies en cœurs) | ✔ 10/11 (règle du mainteneur : échanges deux par deux sur une rangée, Facile 3 / Normal 4 / Difficile 5 gobelets, un essai par manche, 3 vies, fin après 3 / 5 / 10 balles ou sans fin ; zones d'intérêt de la balle gardées) — validé le 10/11 |
| **Quatre en ligne** (`Connect4`, avant « Puissance 4 ») | **10/11** : pas d'image propre ; le son de source inconnue (`tokenFalling.wav`) remplacé par 3 sons faits par script (`make_connect4_sounds.py`) ; vignette faite d'une capture. Plantage audio sous Windows corrigé le 28/10/2026 (`MMDevAPI.dll`) : à revoir en vrai | ✔ 10/11 (grille vue de face aux vrais trous, jetons à symbole, colonne éclairée et jeton en attente avec l'anneau, chute avec rebond, jetons gagnants entourés, pastilles du tour et du score) | ✔ 10/11 (règle du mainteneur : nouveau nom, ordi facile / moyen / difficile ou à deux, celui qui commence change à chaque partie, match en 1 / 3 / 5 parties ou sans fin, match nul, « Bravo » seulement si le joueur gagne) — validé le 10/11 |
| **Identifier les lettres** (`Letters`) | **12/11** : les 26 images de lettres inutilisées retirées ; cartes et lettres dessinées par le jeu ; vignette faite d’une capture ; **208 voix de source inconnue gardées en attendant** (format de services de synthèse vocale, hypothèse) | ✔ 12/11 (bandeau « Trouve la lettre » et la lettre en grand, haut-parleur pour réécouter, cartes arrondies aux couleurs douces, minuscules en Andika, anneau, carte fausse qui tremble en rouge, image découverte) | ✔ 12/11 (règle du mainteneur : un tiers des cartes de la lettre, Facile 6 / Normal 12 / Difficile 20 cartes avec les lettres qui se ressemblent, capitales / minuscules / les deux, Animaux ou Mes images, fin après 3 / 5 / 10 images ou sans fin, erreurs comptées) — validé le 12/11 ; voix : issue #1741 |
| **Gribouille** (`Scribble`) | **12/11** : pas d'image propre ; feuille, boutons, gomme et traits dessinés par le jeu (icônes « add » et « save » des menus) ; vignette faite d’une capture | ✔ 12/11 (feuille claire ou tableau noir aux coins arrondis, barre d’outils de boutons ronds à droite, bouton choisi entouré, anneau, trait lissé aux bouts ronds, message « Dessin gardé ») | ✔ 12/11 (règle du mainteneur : dessiner au regard, crayon levé hors de la feuille, 8 couleurs ou arc-en-ciel, gomme, 3 épaisseurs, « Nouvelle feuille », « Garder mon dessin » dans `dessins`, un but par feuille dessinée, sans fin) — validé le 12/11 |
| GazePlay Eval, GazePlay Eval Test | Pas d'image propre ; le dossier `gazeplayEvalTest` (4 images des anciens jeux BERA) : vérifier s'il sert encore | | |

## Hors jeux

- **Vignettes du menu** (`common/Thumbnails`, 68) : captures des jeux, à refaire avec chaque jeu modifié.
- **Icônes communes** (`common/images`, 17 de source inconnue : smiley, dossier, maison…) : **risque** ; les icônes de
  la musique (Flaticon, CC BY 3.0) sont créditées.
- **Sons et musiques** : pas encore inventoriés ; à faire avec chaque jeu.

## Fiches

Une fiche par jeu ou par famille, remplie pendant la revue (modèle plus haut).

### Famille Where Is It (9 entrées, code `whereisit`) — 29/10/2026

**Étape 1 (état des lieux) faite le 29/10/2026.** Captures « avant » : `build/game-screenshots/avant/whereisit/`
(40 images, 1366×768, mode souris, français ; 4 temps par essai : question, images, fixation sur l'image en haut à
gauche, 2 s après). Elles ont été prises avec le script `build/game-screenshots/captures.ps1` (vraie fenêtre, dossier
GazePlay isolé). Pas d'essai avec le Tobii.

- **Ce qu'il fait** : une question est écrite au centre et dite (voix d'homme ou de femme au hasard) pendant 5 s
  (`QUESTION_LENGTH`), puis descend en bas de l'écran ; les images apparaissent en grille ; une fixation
  (`FIXATION_LENGTH`) choisit une image. Si c'est la bonne : les autres disparaissent, elle grandit jusqu'à remplir
  l'écran, puis l'animation de victoire (confettis, Biboule) et une nouvelle manche. Sinon : l'image pâlit et une croix
  apparaît ; la question est redite si le réglage le demande. Code commun : `WhereIsIt` (794 lignes), `PictureCard`
  (384), `GameSizingComputer` ; une énumération `WhereIsItGameType` (28 valeurs) ; un lanceur, un générateur de
  variantes et une spec par entrée.
- **Variantes** (grilles 1×2, 2×2, 2×3, 3×2, 3×3) :
  - Where Is The Animal : Ferme, Forêt, Savane, Oiseaux, Mer, Tous (50 animaux, 150 photos), et Dynamique (1×2
    seulement : toujours « Où est le chat ? », les autres animaux par niveau 1 à 5, niveau ajusté tous les 8 points
    par un test du χ²) ;
  - Where Is The Sound : Animaux, Instruments, Tous (24 sons, 65 photos) ;
  - Color (Facile, Normal, Difficile ; 16 couleurs), Flag (Les plus connus, Afrique, Amérique, Asie, Europe, Tous ;
    44 drapeaux), Letter (Voyelles, Consonnes, Toutes ; 26), Number (10 chiffres), Shape (Facile, Normal, Difficile ;
    20 formes) ;
  - Find The Odd One Out (6 thèmes, 48 photos ; 2×2 à 3×3) ; Where Is It (dossier d'images de l'utilisateur, avec
    `questions.csv`, sons et pictogrammes facultatifs).
- **Défauts vus** :
  - **Fait (vu en capture)** : le filtre des variantes compare des **sous-chaînes du chemin entier**
    (`WhereIsIt.java:382`, `s::contains`). La variante **Voyelles** montre des consonnes : `I`, `T` et `L` sont dans
    « data/where**I**s**T**he**L**etter/… », donc tous les dossiers passent ; Consonnes laisse passer aussi toutes les
    lettres. Dans **Ferme**, `pig` laisse passer `pigeon` (vu : une tourterelle dans « Où est la poule ? ») et `horse`
    laisse passer `seahorse` (déduit du code, pas vu).
  - **Fait (code)** : hors français, anglais et chinois, **aucun son** n'est joué (`WhereIsIt.java:624`), y compris
    dans **Where Is The Sound**, dont le son ne dépend pourtant pas de la langue : ce jeu est injouable dans les
    19 autres langues. Sa consigne « listen » n'est traduite qu'en anglais et en français.
  - **Fait (code)** : dans Where Is The Sound, le son n'est rejoué qu'après une erreur, et seulement si le réglage
    « redire la question » est actif ; aucun moyen de le réentendre autrement.
  - **Fait (code)** : Find The Odd One Out ne dit jamais sa consigne, alors que `findTheOddOneOut/sound/` contient
    `odd.m.fra.mp3`, `odd.w.fra.mp3` (et l'anglais), jamais lus. Traduction chinoise fausse (« 找出奇数 » : « trouvez
    le nombre impair »).
  - **Fait (vu)** : Where Is It lancé sans dossier d'images : écran noir, le message d'erreur (`WII-error`) n'est pas
    visible. **Hypothèse** : depuis le menu, `GameWhereIsItErrorPathDialog` empêche ce cas ; à vérifier.
  - **Fait (vu)** : à la victoire, l'image agrandie n'est pas centrée (drapeau de l'Argentine collé à gauche, bande
    noire à droite) : le calcul ne tient pas compte du recadrage de l'image dans sa case.
  - **Fait (vu)** : aucun espace ni contour entre les images (les fonds blancs des formes et des lettres se touchent ;
    les cases de Color se touchent et la case **noire** se confond avec le fond noir du jeu). Le bouton des réglages
    (roue en bas à gauche) recouvre le coin de l'image en bas à gauche.
  - **Fait (vu)** : style d'origine, sans lien avec les menus refaits : fond noir, texte blanc en police système, croix
    rose (`error.png`), indicateur de progression gris à 50 % d'opacité au centre de l'image.
  - **Fait (code)** : les photos sont chargées à leur taille d'origine (`new Image(imagePath)`), jusqu'à 5760×3840
    (`accordion_1.jpg`), soit environ 88 Mo en mémoire pour une seule image. Le dossier `whereIsTheAnimal` pèse 97 Mo
    (26 photos de plus de 1 Mo). **Risque** : lenteur à l'apparition des images et mémoire, surtout en 3×3. Rien n'a été
    mesuré.
  - **Fait (code)** : dans Find The Odd One Out et Dynamique, les images d'une même manche sont tirées avec remise : la
    même photo peut apparaître deux fois.
  - **Fait (code)** : du code mort : le paramètre `fourThree` vaut toujours `false`, `whereIsTheAnimalDynamic/levels.json`
    n'est pas lu (et contient des fautes : « turtules », « pigeaons », « tires »).
  - **Fait** : tests existants : `WhereIsItTest` (2 tests), `PictureCardTest` (3), `WhereIsItValidatorTest`. Rien ne
    vérifie les variantes ni les sons.
- **Images et sons** : voir le tableau plus haut (Animal : 149 photos à risque et `beaver_1` non libre ; Sound :
  5 photos iStock/Getty non libres et 59 à risque). **Sons pas encore inventoriés** : voix des questions (Animal,
  Color, Flag, Letter, Number, Shape, Dynamique, Odd), 24 sons de Where Is The Sound sans source connue.
- **Propositions (étape 2, 29/10/2026)**, en attente de validation (✔ / ✘). Aucune ne change le format des résultats
  (fichiers, colonnes, `formatVersion`) ni ce qui est compté (points, erreurs, χ²). **Risque commun à A1, A6 et C2** :
  le rejeu d'une partie déjà enregistrée refait les tirages à partir de sa graine ; si l'ensemble des images ou la
  façon de tirer change, le rejeu d'une ancienne partie de ces jeux montre d'autres images que celles vues à
  l'époque (les fichiers enregistrés ne changent pas).
  - **A. Corrections** (sans choix de style, à faire en premier) :
    - A1. Variantes : comparer le **nom exact du dossier** au lieu d'un morceau du chemin (Voyelles, Consonnes, Ferme
      redeviennent justes). Test ajouté : chaque variante ne contient que ses dossiers.
    - A2. Where Is The Sound : jouer le son **dans toutes les langues** (il ne dépend pas de la langue), et traduire
      « listen » dans les langues du fichier.
    - A3. Find The Odd One Out : dire la consigne (`odd.m/w.fra/eng.mp3`, déjà livrés) ; corriger la traduction
      chinoise.
    - A4. Victoire : image agrandie **centrée**.
    - A5. Charger les images **à la taille de leur case** (même aspect, moins de mémoire).
    - A6. Pas deux fois la même photo dans une manche (Odd, Dynamique).
    - A7. Where Is It sans dossier : message d'erreur lisible.
    - A8. Retirer le code mort (`fourThree`, `levels.json`).
  - **B. Graphisme** (style des menus : couleur principale, polices Andika et Fredoka, coins arrondis) :
    - B1. **Cartes** : un espace entre les images, coins arrondis, fond et contour discrets (la case noire de Color
      et les fonds blancs des formes et lettres se distinguent du fond) ; suit le réglage clair / sombre.
    - B2. **Fixation** plus visible au regard : un anneau ou un contour de la couleur principale qui se remplit
      autour de la carte, et un léger grossissement, à la place de l'indicateur gris au centre de l'image.
    - B3. **Question** en Fredoka, dans un bandeau arrondi en bas, qui ne chevauche ni les images ni la roue des
      réglages ; la grille laisse libre la place de la roue.
    - B4. **Réponses** : bonne réponse entourée de vert avant l'agrandissement ; mauvaise réponse : croix dessinée
      (couleur « danger » du thème) à la place de `error.png`, image grisée.
  - **C. Gameplay** :
    - C1. Bouton **« Réécouter »** (grande cible, activée par fixation) dans le bandeau, pour les jeux qui ont un son
      (indispensable dans Where Is The Sound, utile partout).
    - C2. La bonne réponse ne revient pas **deux manches de suite**.
    - C3. Where Is The Sound : un haut-parleur animé pendant l'écoute, en plus de « Écoute le son ».
  - **D. Images et sons** :
    - D1. Remplacer tout de suite les **6 images non libres** (5 iStock/Getty de Where Is The Sound, `beaver_1`),
      en gardant les noms de fichiers.
    - D2. Source des remplacements : **photos de Wikimedia Commons** sous CC0, CC BY ou CC BY-SA, avec un crédit
      par fichier (recommandé : le jeu fait reconnaître de vrais animaux et objets), ou dessins OpenMoji comme pour les
      images par défaut (homogène, mais moins réaliste). **Hypothèse à vérifier** : les photos Pixabay publiées
      depuis 2019 (licence Pixabay, non libre au sens de la GPL) ne conviennent pas ; celles d'avant 2019 (CC0)
      conviennent.
    - D3. Les **208 photos à risque** (149 Animal, 59 Sound) : les remplacer toutes maintenant (gros travail, script
      de téléchargement et crédits), ou par lots plus tard.
    - D4. Réduire les photos livrées à 1280 px au plus (le dossier Animal pèse 97 Mo ; gain non mesuré).
    - D5. **Sons** : inventaire de la famille (voix des questions : chercher l'auteur dans l'historique git ; 24 sons
      de Where Is The Sound : remplacer par des sons CC0 ou CC BY si la source reste inconnue).
  **Validées le 29/10/2026 : toutes (A, B, C, D) ✔** ; D2 : photos de Wikimedia Commons ; D3 : tout de suite.
- **Défauts trouvés en chemin (29/10/2026)** : la variante Oiseaux et « Tous » ne montraient jamais le flamant rose
  (`"greater flamingo"` dans `variants.json`, dossier `greaterflamingo`) ; la question du serpent avait la clé
  `snakev` (jamais trouvée) ; « Où est le chat? » sans espace. Corrigés.
- **Défaut du menu signalé par le mainteneur (29/10/2026)** : après une partie lancée par la fenêtre des variantes, le
  menu revenait flou (navigable). Cause : choisir une variante fermait la fenêtre sans retirer le flou du menu (seule
  la croix le retirait), et le menu est gardé en mémoire. Ancien (avant la refonte), pour tout jeu à plusieurs
  variantes ; même oubli dans la fenêtre du dossier de Where Is It. Corrigé : le flou est retiré à la fermeture de la
  fenêtre, quoi qui la ferme (`setOnHidden`, comme `EvalChooserDialog`) ; test `GameVariantDialogTest`.
- **Fenêtre « dossier de Where Is It » (signalée par le mainteneur le 29/10/2026)** : restée à l'ancien style (cadre du
  système, texte rouge, boutons gris) ; son message principal était une clé absente des traductions
  (`WhereIsItNot Config Directory`, affichée telle quelle) et son titre « error ». Refaite au style des menus
  (`MenuDialog` : carte arrondie, titre « Où est-ce ? », boutons arrondis, couleur « danger » pour un mauvais dossier,
  Valider au clavier aussi) ; message `WhereIsItDirNotConfig` ; « Réinitialiser » avec une majuscule (aussi dans les
  réglages). Test `GameWhereIsItErrorPathDialogTest` ; capture `3d-ou-est-ce-dossier` ajoutée à `menuScreenshots`.
- **Images et sons remplacés** :
  - Photos de Where Is The Animal (150) et Where Is The Sound (71, la harpe du Met gardée) : Wikimedia Commons,
    « Quality images » d'abord, licences CC0, domaine public, CC BY (toutes versions) ou CC BY-SA 4.0 seulement (les
    CC BY-SA 2.0 à 3.0 ne sont pas compatibles avec la GPL 3) ; choisies une par une sur planches (pas d'œufs, de
    squelettes, de personnes reconnaissables pour les instruments) ; 3 par dossier, nommées `<dossier>_1..3.jpg`,
    1280 px au plus. Crédits : `data/whereIsTheAnimal/CREDITS.txt`, `data/whereIsTheSound/CREDITS.txt`, licence
    affichée.
  - Sons de Where Is The Sound : 13 de La Sonothèque (CC0, vérifié sur leur site) gardés ; 11 remplacés par des sons
    de Commons (accordéon, batterie, éléphant, flûte, harpe, piano, mouton, serpent, triangle, trompette, violon),
    raccourcis à 8 s, normalisés (ffmpeg, loudnorm), mono. Remplacés parce que sans source (8), sous licence
    propriétaire Sound Fishing (mouton, serpent) ou SoundJay (harpe). **Choisis d'après leur titre, sans écoute** :
    à écouter pendant l'essai.
  - Voix des questions (toute la famille) : ajoutées par Didier Schwab (2017) et Sakraft (2022), sans source notée ;
    probablement de la synthèse vocale (**hypothèse**). **Question** : à confirmer auprès d'eux ; gardées.
  - **Deuxième tri (29/10/2026, demande du mainteneur : des images plus faciles à comprendre pour des enfants ; les
    pictogrammes ARASAAC, sous CC BY-NC-SA 4.0, ne sont pas compatibles avec la GPL 3)** : règle stricte, l'animal
    entier et bien visible, sans gros plan de la tête, sans camouflage ni animal minuscule. 30 photos remplacées
    (girafe, aigle, chouette, paon, perroquet, pigeon, zèbre, hippopotame, dauphin, crocodile, pieuvre, hippocampe,
    vautour, loup, renard, chat, ours, raton laveur, mouton, serpent, chien, poule…), 5 retirées sans remplaçant
    (castor : 1 photo ; abeille, chouette, zèbre, vautour : 2). Where Is The Animal : 144 photos.
  - Triangle de Where Is The Sound : aucune photo libre utilisable, dessiné par `outils/ressources/make_triangle_image.py`.
    Castor, poule, applaudissements, flûte, harpe, trompette, violon : 1 ou 2 photos seulement (rien de mieux sur
    Commons) ; les animaux sont gardés (un animal nouveau n'aurait pas de voix pour sa question). Scripts et choix :
    `outils/ressources/commons/`.
- **Fait (graphisme, gameplay), 29/10/2026** :
  - A1 filtre exact (`WhereIsIt.filterFolders`) ; A2 son de Where Is The Sound dans toutes les langues, « listen »
    traduit ; A3 consigne de l'intrus dite, traduction chinoise corrigée ; A4 victoire centrée (la carte entière) ;
    A5 images chargées au plus à la taille de la zone de jeu ; A6 pas de doublon dans une manche (Odd, Dynamique) ;
    A7 message d'erreur dans un bandeau ; A8 `fourThree` et `levels.json` retirés.
  - B : `GameSizingComputer` (grille avec espaces au-dessus d'un bandeau qui laisse la roue libre), `PictureCard`
    (carte arrondie aux couleurs du thème, anneau de fixation de la couleur principale qui fait le tour de la carte,
    grossissement léger, cadre vert, croix « danger » dessinée, contour des échantillons de Color), question en
    Fredoka dans un bandeau arrondi (`GameStyle`, nouveau, dans `gazeplay-games-commons`, réutilisable par les
    autres jeux).
  - C1 bouton « Réécouter » (`ReplayQuestionButton`, fixation, icône Material Symbols `volume_up`) ; C2 pas deux fois
    la même réponse (échange de places, sans tirage en plus) ; C3 haut-parleur animé pendant l'écoute.
  - Rejeu : les tirages gardent l'ordre des versions précédentes (dossier, image, voix) ; seules les manches touchées
    par A1, A6 ou C2 se rejouent autrement.
  - **Changé sans être demandé** : le réglage « couleur de la barre de progression » ne s'applique plus à ces jeux
    (l'anneau prend la couleur principale, comme validé en B2) ; les zones d'intérêt (écran des statistiques, rien sur
    disque) sont maintenant le centre de chaque carte.
- **Vérifications (29/10/2026)** : `build` réussi, **539 tests, 0 échec** (509 avant ; nouveaux tests dans
  `WhereIsItTest` : variantes exactes, sons par langue, consigne de l'intrus, pas de doublon, pas deux fois la même
  réponse, disposition) ; `allGamesTest` complet réussi (77 entrées) ; les 9 entrées de la famille lancées 5 fois
  chacune (`-PallGamesRepeat=5`) sans échec. Captures « après » : `build/game-screenshots/apres/whereisit/` et
  `essai1/whereisit/`. **Reste** : l'essai réel du mainteneur (souris et Tobii ; écouter les 11 sons remplacés),
  puis l'étape 7 (nouvelles vignettes du menu).
- **Essai réel du mainteneur (29/10/2026)** : validé (« tout est bon »), après les corrections du flou du menu et de
  la fenêtre du dossier de Where Is It.
- **Étape 7 (finitions), 29/10/2026** : 9 vignettes du menu refaites (`common/Thumbnails`, mêmes noms) à partir de
  captures des jeux, roue des réglages masquée, 960 × 540 (format des cartes du menu) ; Where Is It montré avec un
  dossier d'exemple (4 photos de Where Is The Animal). Crédits : `outils/ressources/README.txt` (les vignettes montrent les
  photos créditées dans les `CREDITS.txt`), inventaire mis à jour. Traductions : « listen » dans les 21 langues, pas
  d'autre texte nouveau (le bouton « Réécouter » n'a pas de texte). `build` : **543 tests, 0 échec**.
- **Commit** : `c3c67bb5e` (29/10/2026), `feat(whereisit): revue de la famille Where Is It`.

### Coloring (`Coloring`, code `colors`) — 29/10/2026

**Étape 1 (état des lieux) faite le 29/10/2026.** Captures « avant » : `build/game-screenshots/avant/coloring/` (mode
souris, 1366×768). Pas d'essai avec le Tobii.

- **Ce qu'il fait** : un dessin noir et blanc à gauche, une boîte à outils à droite (palette de 5 couleurs plus une
  couleur choisie, boutons Charger, Sauvegarder, Imprimer) ; une fixation sur une zone du dessin la remplit de la couleur
  choisie (remplissage par zones, un point compté par remplissage) ; flèches « précédent » et « suivant » pour changer de
  dessin parmi 17. Pas de variante. Code : `ColorsGame` (765 lignes), `ColorToolBox` (617), `ColorBox`,
  `CustomColorPicker` ; aucun test.
- **Défauts vus** :
  - **Fait (vu, journal)** : la flèche « suivant » (et « précédent ») lève `IllegalArgumentException: duplicate children
    added` (`ColorsGame.launch`, ligne 204) : elle relance tout le jeu, qui rajoute des nœuds déjà présents. Le dessin
    change quand même (le changement est fait avant), mais le reste du lancement est interrompu à chaque fois.
  - **Fait (code)** : chaque changement de dessin ajoute un gestionnaire de coloriage et deux écouteurs de taille sans
    retirer les anciens. **Hypothèse** : après plusieurs dessins, un clic de souris colorie (et compte un point) autant
    de fois qu'il y a de gestionnaires ; à vérifier. `dispose()` est vide.
  - **Fait (vu)** : palette pauvre : rouge, bleu, vert, blanc, ocre (+ une case « couleur personnalisée » blanche au
    départ, d'où deux cases blanches) ; ni jaune, orange, rose, violet, marron, gris. Boutons du bas tronqués
    (« Char… », « Sauvegar… », « Impri… »). Style d'origine (fond doré, cases rectangulaires, flèches vertes).
  - **Fait (journal)** : traductions absentes : `imgChooserTitle`, `customColorDialogTitle`.
  - **Fait (code)** : `draw-leaf.png` fait 6000×7500 pixels, converti pixel par pixel en noir et blanc : lent et lourd
    en mémoire (non mesuré). Le remplissage n'atteint jamais la dernière colonne de pixels.
  - Pas d'annulation : un coloriage raté au regard ne peut pas être défait (seulement recouvert).
- **Images** : **non libre** : `draw-hellokitty.jpg` (Sanrio). **Source inconnue** : les 16 autres coloriages
  (ajoutés par Karine Benhaimi en 2022 et Yaniissou en 2024, style de cliparts du web), `next.png`, `prev.png`,
  `palette.png` (2018). `add-button-inside-black-circle.png` et `error.png` : Flaticon CC BY 3.0, crédités.

**Étape 2 (propositions), 29/10/2026**, en attente de validation (✔ / ✘). Aucune ne change le format des résultats ni
ce qui est compté (un point par zone remplie).

- **A. Corrections** :
  - A1. Flèches précédent / suivant : changer seulement le dessin, sans relancer le jeu (plus d'exception) ; retirer les
    anciens gestionnaires et écouteurs ; `dispose()` qui nettoie. Tests ajoutés.
  - A2. Dessins réduits au chargement (2000 px au plus) : plus de lenteur avec les grands fichiers.
  - A3. Traductions manquantes (français, anglais) ; remplissage jusqu'au bord.
- **B. Graphisme** (style des menus) :
  - B1. Boîte à outils : panneau arrondi aux couleurs du thème, grandes pastilles de couleur, la couleur choisie
    entourée de la couleur principale ; boutons Charger / Sauvegarder / Imprimer avec icônes (Material Symbols), sans
    texte tronqué.
  - B2. Flèches précédent / suivant rondes au style des menus, avec l'anneau de fixation ; « 3 / 17 » entre les deux.
  - B3. Dessin sur une carte blanche arrondie, avec une marge ; indicateur de fixation sur le dessin de la couleur
    principale.
- **C. Gameplay** :
  - C1. Palette de 12 couleurs, toutes visibles sans pages (rouge, orange, jaune, vert clair, vert, bleu clair, bleu,
    violet, rose, marron, gris, blanc pour gommer), plus la couleur personnalisée.
  - C2. Bouton « Annuler » (le dernier remplissage), activé par fixation. Le point déjà compté reste compté.
  - C3. Bouton « Recommencer » (le dessin redevient blanc).
- **D. Images** :
  - D1. Retirer Hello Kitty tout de suite.
  - D2. Remplacer les 16 coloriages de source inconnue par les contours noirs d'OpenMoji (CC BY-SA 4.0, déjà utilisé
    pour les animaux par défaut) : dessins simples, zones fermées, faciles à colorier au regard ; une vingtaine de sujets
    (pomme, poisson, papillon, gâteau, dauphin, tulipe, raisin, maison, arc-en-ciel, lapin, soleil, lune, tortue, chat,
    voiture, étoile…), à choisir sur planche. Autre choix : demander aux deux auteurs d'où viennent leurs dessins.
  - D3. Flèches et boutons : icônes Material Symbols (déjà livrées) à la place de `next.png`, `prev.png`, `palette.png`.
- **Validées le 29/10/2026 : toutes (A, B, C, D) ✔** ; D2 : contours d'OpenMoji.
- **Images remplacées** : 17 coloriages (dont Hello Kitty) → 20 contours noirs d'OpenMoji (CC BY-SA 4.0 ; pomme,
  ballon, papillon, gâteau, poussin, poisson, fleur, grenouille, cadeau, raisin, maison, glace, coccinelle, étoile,
  fraise, soleil, ourson, train, arbre, tortue), générés par `outils/ressources/make_coloring_images.py` : agrandis, traits
  épaissis ; **zones fermées vérifiées une à une** (le chat, le chien, la voiture, le lapin entier, l'éléphant,
  l'arc-en-ciel d'OpenMoji ont des traits ouverts : la couleur aurait coulé sur tout le fond, non retenus). Images des
  flèches, de la palette et des boutons retirées (icônes Material Symbols : `arrow_forward`, `undo`, `restart_alt`,
  `save`, `print` ajoutées à `data/icons`). Crédits : licence affichée, `outils/ressources/README.txt`, inventaire.
- **Fait (29/10/2026)** :
  - A1 flèches : changent seulement le dessin (`changeDrawing`) ; plus de relance du jeu ni d'exception ; nœuds et
    écouteurs créés une fois, retirés par `dispose()`. A2 dessins chargés à 1600 px au plus ; pixels traités dans un
    tableau (plus rapide que la lecture pixel par pixel). A3 traductions (français, anglais) ; remplissage jusqu'au bord.
  - B : `ColorToolBox` refaite (panneau arrondi, pastilles rondes, couleur choisie entourée de la couleur principale,
    outils et fichiers en boutons ronds à icône avec info-bulle) ; `GazeRoundButton` (nouveau, `gazeplay-games-commons`,
    fixation ou clic, réutilisable) ; flèches rondes et « n / 20 » dans un bandeau ; dessin sur une carte blanche
    arrondie ; anneau de fixation qui suit le regard (`FixationRing`, à la place de l'indicateur gris et de son
    triangle) ; fenêtre « Autres couleurs » au style des menus (15 couleurs, le coloriage en pause pendant ce temps).
  - C1 palette de 12 couleurs, toutes visibles, + couleur personnalisée ; C2 « Annuler » (10 niveaux ; le point compté
    reste compté) ; C3 « Recommencer » (lui-même annulable).
  - `CustomColorBox` et `CustomColorPicker` retirés (remplacés).
- **Vérifications** : `ColorsGameTest` (6 tests : noir et blanc, remplissage jusqu'au bord, 20 dessins, flèches sans
  relance, annuler et recommencer, niveaux d'annulation) ; `build` : **549 tests, 0 échec** ; `allGamesTest
  -PallGamesOnly=Coloring -PallGamesRepeat=5` réussi. Captures : `build/game-screenshots/essai2/coloring/`.
  **Reste** : l'essai réel du mainteneur (souris et Tobii), puis l'étape 7 (vignette).
- **Demandes du mainteneur après l'essai (29/10/2026)** :
  - Le jeu commençait à « 7 / 20 » : il démarrait sur le dessin du réglage `COLORS_DEFAULT_IMAGE` (par défaut
    `draw-flower.png`, 7e par ordre alphabétique). Il démarre maintenant sur le premier dessin de la variante ; le
    réglage ne sert plus qu'à retrouver la dernière image chargée, dans « Mes images ».
  - **4 variantes** (fenêtre des variantes avant le jeu, `ColoringVariant`) : **Facile** (1 ou 2 zones à colorier),
    **Normal** (3 à 6), **Difficile** (7 et plus), 8 dessins chacune, et **Mes images** (seulement les images chargées
    par l'utilisateur, copiées dans le dossier `colors` du profil ; message s'il n'y en a pas encore). Zones comptées par
    calcul sur la page telle que le jeu la voit (zones fermées d'au moins 0,05 % de la page). 24 dessins OpenMoji
    (ajoutés : hibou, fusée, tournesol, château, grande roue, diamant) dans `data/colors/images/easy|normal|hard`.
    Une partie enregistrée avant les variantes se rejoue en Facile.
  - Les images sont chargées au plus à 1600 px, sans être agrandies (une petite image restait floue) ; flèches grisées
    quand il n'y a qu'un dessin.
  - Vérifications : `ColorsGameTest` (10 tests), `build` réussi, `allGamesTest -PallGamesOnly=Coloring
    -PallGamesRepeat=3` réussi ; captures `build/game-screenshots/essai3/coloring/`.
- **Décision du mainteneur (29/10/2026)** : variante « Mes images » retirée (des images non adaptées seraient trop
  difficiles à colorier) ; les trois autres renommées **Petite palette** (1 ou 2 zones), **Moyenne palette** (3 à 6)
  et **Grande palette** (7 et plus). Les valeurs internes (`EASY`, `NORMAL`, `HARD`) sont gardées, car elles sont
  écrites dans les parties enregistrées. Le bouton « Charger une image » de la boîte à outils reste (il existait avant
  la revue). `build` réussi ; `allGamesTest -PallGamesOnly=Coloring -PallGamesRepeat=3` réussi.
- **Décision du mainteneur (29/10/2026) : les images de l'utilisateur sont toujours une variante.** Bouton « Charger une
  image » retiré de Coloring ; variante **Palette personnalisée** ajoutée : elle joue les images du dossier
  `files/images/Coloring` du profil (par défaut `Documents\GazePlay_Learning\files\images\Coloring`).
  - Mécanisme commun (`UserImagesVariant`, `gazeplay-games-commons`) : une valeur de variante qui l'implémente donne son
    dossier ; sans autre code, le jeu a alors un réglage (réglages, Dossiers, « Images des jeux », une ligne par jeu,
    trouvée dans le catalogue), une fenêtre d'images (`UserImagesDialog` : vignettes, suppression, « Ajouter des
    images », copiées dans le dossier) et, dans le menu, la même fenêtre en rouge quand la variante est choisie sans
    image (comme pour « Où est-ce ? ») : « Valider » lance le jeu dès qu'il y a une image.
  - Tests : `UserImagesDialogTest` (2), `ColorsGameTest` (11) ; capture `3e-images-utilisateur` de `menuScreenshots`.
  - **Reste (à décider, voir la réponse au mainteneur)** : les autres jeux qui lisent les anciens dossiers partagés de
    `files/images` (`magiccards` : Magic Cards, Memory ; `default` : Memory ; `portraits` : bulles, tartes à la crème,
    échelle, taupes, Ninja, Divisor ; `blocs` : Blocs, Egg, Letters ; `opinions` : Opinions, Casse-briques), sans
    variante (les images de l'utilisateur remplacent celles du jeu sans le dire).
- **Essai réel du mainteneur (29/10/2026)** : validé (« tout est ok »), avec la palette personnalisée.
- **Étape 7 (finitions), 29/10/2026** : vignette du menu refaite (`common/Thumbnails/colors.png`, même nom) : capture
  de la Moyenne palette, papillon à moitié colorié, roue des réglages masquée, 960 × 540. Crédits :
  `outils/ressources/README.txt`, inventaire. Traductions des textes nouveaux : français et anglais. `build` : **556
  tests, 0 échec**.
- **Commit** : `475853c04` (29/10/2026), `feat(colors): revue du jeu Coloriage, et images de l'utilisateur en variante`.

### GazePlay Eval et GazePlay Eval Test (`GazePlayEval`, `GazePlayEvalTest`, code `gazeplayEval`) — 29/10/2026

Passée avant les autres familles (demande du mainteneur, 29/10/2026 : finir GazePlay Learning Eval, pour qu'il ne
reste que les jeux).

**Étape 1 (état des lieux) faite le 29/10/2026.** Captures « avant » : `build/game-screenshots/avant/eval/`
(évaluation de référence « Tests sons et vidéos », installée dans un dossier GazePlay isolé ; une image par seconde
pour le début : `eval-video-t03..16`). Mode souris, pas d'essai avec le Tobii. Les menus des évaluations
(`EvalMenuScreen`, fenêtre de choix, réglages) ont déjà été refaits (`docs/suivi/REFONTE_GRAPHIQUE.md`) : la revue porte sur le
**lecteur** (`GazeplayEval`, 1 260 lignes ; `EvalTarget`).

- **Écrans du lecteur** : message (aucune évaluation, évaluation illisible) ; formulaire participant ; transition
  (croix de fixation) ; consigne (texte, image, vidéo, son, bouton « Commencer » à fixer) ; grille (images et sons,
  sélection par fixation) ; écran « Recommencer / Continuer » (modes de passation) ; « Fin de l'évaluation ».
- **Défauts vus** :
  - **Fait (vu)** : style d'origine partout : police du système, tailles fixes en pixels (36, 40, 22…) qui ne suivent
    pas la taille de l'écran (formulaire minuscule en 1366 × 768, champs blancs) ; boutons « Commencer »,
    « Recommencer », « Continuer » en rectangles de la couleur de la barre de progression à 30 % (kaki sur fond noir),
    flèches en caractères (« ↺ », « → », « ▶ ») ; proposition du participant en rouge vif.
  - **Fait (code)** : indicateur de fixation = cercle de progression gris au centre de la cible (comme l'ancien Where
    Is It) ; case sans image : cadre pointillé et « ♪ » ; consigne sonore : « ♪ » géant ; message d'erreur en texte
    brut.
  - **Fait (vu)** : la vidéo s'affiche bien (les premières captures, trop tôt ou trop tard, étaient noires).
  - **Fait (code)** : dossier `data/gazeplayEvalTest` (4 photos et 2 sons de l'ancien `gazeplayEvalTest` retiré le
    27/10/2026 : vélo, voiture, cerise, ours) lu par aucun code.
- **Contraintes** : le format du site est un contrat (rien ne change dans la lecture) ; les résultats (format 1) ne
  changent pas si les **zones des cibles** restent les mêmes (image + petite marge, E8) ; les cartes de chaleur
  contiennent une capture de l'écran : elles montreront le nouvel aspect (format inchangé). Pour une évaluation, ce que
  voit le participant doit rester **neutre** : aucun retour « bonne / mauvaise réponse ».

**Étape 2 (propositions), 29/10/2026**, en attente de validation (✔ / ✘) :

- **A. Corrections** :
  - A1. Tailles proportionnelles à l'écran (textes, boutons, croix), au lieu de pixels fixes.
  - A2. Retirer le dossier inutilisé `data/gazeplayEvalTest`.
- **B. Graphisme** (style des menus, sans toucher aux zones des cibles) :
  - B1. Formulaire participant : carte arrondie, titre en Fredoka, champs arrondis aux couleurs du thème, consigne
    lisible.
  - B2. Bouton « Commencer » et écran « Recommencer / Continuer » : grands boutons arrondis (couleur de surface,
    icône Material Symbols : lecture, recommencer, flèche), contour de la couleur principale ; proposition du
    participant (soutien visuel) : contour épais de la couleur principale au lieu du rouge.
  - B3. Indicateur de fixation : anneau de la couleur principale qui fait le tour de la cible (comme Where Is It et
    Coloring), à la place du cercle gris ; même durée de fixation.
  - B4. Grille : cartes arrondies **dessinées exactement sur la zone de la cible** (aucun changement des résultats) ;
    image sélectionnée et gardée : contour de la couleur principale (neutre, ni vert ni rouge). **Question** : cartes
    claires autour des images, ou garder les images seules sur le fond (plus neutre pour une évaluation) ?
  - B5. Cases et consignes sonores : icône haut-parleur (Material Symbols) au lieu de « ♪ ».
  - B6. Messages (aucune évaluation, évaluation illisible, fin de l'évaluation) dans un bandeau arrondi ; consigne
    texte en Andika, plus lisible.
  - Croix de fixation : gardée telle quelle (forme standard), seulement à l'échelle.
- **C. Fonctionnement** : aucun changement du protocole (défini par le site et les modes de passation).
- **D. Images** : aucune (les images viennent des évaluations) ; vignettes des deux jeux : pas affichées dans les
  menus (le menu des évaluations a ses cartes à icône), rien à refaire.
- **Validées le 29/10/2026 : A et B ✔** ; B4 : cartes claires autour des images (le mainteneur veut voir l'anneau de
  fixation faire le tour de l'image, comme dans Where Is It).
- **Fait (29/10/2026)** :
  - A1 tailles proportionnelles à l'écran (`unit()` : un centième du plus petit côté) ; A2 `data/gazeplayEvalTest`
    retiré (4 photos, 2 sons).
  - B1 formulaire sur une carte arrondie (titre Fredoka, champs arrondis, textes Andika) ; B2 boutons « Commencer »,
    « Recommencer », « Continuer » arrondis à icône (Material Symbols `play_arrow`, `replay`, `arrow_forward`),
    proposition du participant en contour épais de la couleur principale ; B3 anneau de fixation de la couleur
    principale sur le bord de la cible (`EvalTarget`, cercle autour de la croix), à la place du cercle gris ; B4 carte
    claire dessinée **exactement sur la zone de la cible** (image + marge, inchangée), sélection gardée entourée de la
    couleur principale ; B5 haut-parleur au lieu de « ♪ » ; B6 messages et fin dans une carte arrondie.
  - **Données** : zones des cibles, durées de fixation, événements et fichiers de résultats inchangés (format 1) ; les
    cartes de chaleur montrent le nouvel aspect des écrans. Le réglage « taille de la barre de progression » ne
    s'applique plus à Eval (l'anneau suit la taille de la cible).
  - **Changé sans être demandé** : `GameStyle` (`gazeplay-games-commons`) gagne la police Andika, une carte de texte et
    une carte de cible arrondie, réutilisables par les autres jeux.
- **Vérifications** : tests Eval existants (passations complètes, résultats, cartes de chaleur) réussis sans
  changement ; `build` : **556 tests, 0 échec** ; `allGamesTest` GazePlayEval et GazePlayEvalTest réussis ; captures
  `build/game-screenshots/essai1/eval/` (formulaire, grille, anneau `eval-ring-t15/16`, choix). **Reste** : l'essai
  réel du mainteneur (souris et Tobii), en particulier une consigne avec bouton « Commencer », une croix à fixer et
  une case sonore, absentes de l'évaluation de référence.
- **Retours du mainteneur après l'essai (29/10/2026)**, corrigés :
  - La fenêtre « évaluation importée » (et toutes les fenêtres de l'import : erreurs, remplacement, suppression d'une
    évaluation) était une alerte du système : remplacée par `MenuMessageDialog` (nouvelle, au style des menus, dans
    `net.gazeplay.ui.menus`) ; son texte renvoie maintenant à « Lancer une évaluation » du menu des évaluations (il
    parlait encore du jeu GazePlay Eval). Les deux messages du changement de langue utilisent aussi cette fenêtre.
  - Formulaire participant : la touche Retour arrière ne marchait pas (toutes les touches du champ étaient consommées
    pour que la touche « quitter » ne quitte pas le jeu). Le champ traite maintenant ses touches ; c'est le raccourci
    « quitter » (`GameContext`) qui ignore les touches tapées dans un champ de saisie. Test
    `GazeplayEvalTest.shouldEraseALetterOfTheForm`.
  - Le message de JavaFX « Appuyez sur Échap pour quitter le mode plein écran » au début : retiré pour toute
    l'application (`setFullScreenExitHint("")`, menu et parties) ; Échap quitte toujours le plein écran.
  - Tests : `MenuMessageDialogTest` (3) ; capture `3f-message` de `menuScreenshots` ; `build` réussi.

### Frogs Race (`FrogsRace`, code `race`) — 30/10/2026

- **Ce qu'il fait / variantes** (lecture du code, `Race.java`, 734 lignes ; pas de variante) : 14 insectes (les
  Biboules volantes) traversent le haut de l'écran ; chaque insecte où entre le regard ou la souris est attrapé (pas
  de durée de fixation : l'entrée suffit, `setOffFixationLengthControl`). Tous les 2 insectes, la grenouille du
  joueur avance de 5 % de la largeur ; il en faut 36 pour arriver (18 sauts). Trois autres grenouilles avancent
  seules, chacune en 15 à 30 s (tirées au hasard). Un tube rouge en bas au centre tourne vers le regard.
- **Défauts vus (faits, lecture du code)** :
  - D1. `Racer.png` (non libre probable, clipart de cutecolors.com) **n'est lu par aucun code** : la grenouille est
    `frogJump.gif`. `Cage.png` (143 octets) est presque vide.
  - D2. Le « tube rouge » (`hand.png`, `handShot.png`) vient du jeu des robots : il ne représente rien ici (ce n'est
    ni une grenouille ni une langue). Les branches `biboule` / `robot` de `updateHand` et `updateCage` sont copiées de
    ce jeu.
  - D3. La grenouille du joueur est **plus petite** que les autres (taille ÷ 15 au lieu de ÷ 10) et de même image :
    rien n'indique laquelle est la sienne, ni sa ligne.
  - D4. Si une autre grenouille arrive la première, la course **recommence sans rien dire** (`endGame` relance) :
    pas de classement, pas de « perdu ». Seule la victoire du joueur a l'animation « Bravo ».
  - D5. Hypothèse (non mesurée) : 36 insectes avant une grenouille qui met 15 à 30 s, soit 1,2 à 2,4 insectes par
    seconde : le joueur perd souvent, surtout au regard.
  - D6. Insectes petits (un trentième de l'écran, environ 36 px en 1080 p au départ) : cibles difficiles au regard.
    Seul le passage bleu → vert des couleurs est joué (jaune, orange, rouge : code mort).
  - D7. **Statistiques fausses** : `newCircle()` compte un but atteint à chaque apparition d'insecte
    (`incrementNumberOfGoalsReached`), en plus de celui de la capture ; le nombre de buts à atteindre n'est jamais
    compté. Corriger change les nombres enregistrés (pas le format des fichiers) : à expliquer dans les notes de
    version, sans `formatVersion` (les fichiers gardent leurs colonnes).
  - D8. À chaque course, `launch()` ajoute 4 écouteurs de taille sur la zone de jeu, jamais retirés (ils
    s'accumulent) ; `dispose()` n'arrête pas les animations des insectes.
  - D9. « Score: » écrit en dur (non traduit), en blanc sans fond ; la vignette du menu montre l'ancien score et
    l'ancien engrenage.
- **Images (licences, `docs/suivi/INVENTAIRE_IMAGES.md`)** : `Racer.png` non libre probable (inutilisée) ; `frogJump.gif`
  (grenouille animée de style dessin animé, 372 Ko) et `Background.jpg` (jungle vectorielle de style banque
  d'images) : source inconnue, **à risque** ; Biboules (`Blue`…`Red`, `Flash`) : dessins du projet (kuhlkrein,
  2018), à confirmer ; `frog.WAV` : source inconnue.
- **Propositions** : **toutes validées ✔ par le mainteneur (30/10/2026)** ; Biboules : dessins du projet ✔ ;
  variantes Facile / Normal / Difficile ✔.
  - Images
    - I1. Supprimer `Racer.png`, `Cage.png`, `hand.png`, `handShot.png` (inutiles ou sans rapport).
    - I2. Remplacer `frogJump.gif` par des grenouilles **dessinées pour le projet** (script, comme les potions),
      vues de côté, une couleur par ligne, avec une pose « saut ».
    - I3. Remplacer `Background.jpg` par un décor dessiné pour le projet : une mare vue de face avec quatre lignes
      de nénuphars jusqu'à une ligne d'arrivée.
    - I4. Garder les Biboules volantes (dessins du projet), à confirmer par le mainteneur.
  - Graphisme
    - G1. La grenouille du joueur plus grande que les autres, sur sa ligne marquée de la couleur principale, avec
      « Toi » à côté.
    - G2. À la place du tube rouge, une grenouille en bas au centre qui **tire la langue** vers l'insecte attrapé.
    - G3. Insectes plus gros (au moins un douzième de la hauteur), dans toutes leurs couleurs.
    - G4. Le score dans une pastille au style des menus (`GameStyle.pill`), traduit ; une ligne d'arrivée dessinée.
  - Gameplay
    - P1. Fin de course : le **classement** s'affiche (1ʳᵉ, 2ᵉ…), avec « Bravo » si le joueur gagne, puis une
      nouvelle course.
    - P2. Une course **gagnable** : la vitesse des autres grenouilles dépend d'une variante (Facile, Normal,
      Difficile), Facile par défaut.
    - P3. Corriger les statistiques (D7) : un but atteint par insecte attrapé, un but à atteindre par insecte
      apparu.
    - P4. Corriger D8 (écouteurs retirés, animations arrêtées).
- **Fait (30/10/2026)** :
  - Images : `outils/ressources/make_race_images.py` dessine 4 grenouilles de course (vert pour le joueur, bleu,
    orange, violet ; assise et en saut), la grenouille de la rive (de face, bouche ouverte) et la mare (ciel et
    arbres en haut, rive, eau). Retirés : `Racer.png`, `Cage.png`, `hand.png`, `handShot.png`, `frogJump.gif`,
    `Background.jpg`. Crédits : `outils/ressources/README.txt`, licence affichée, inventaire.
  - `Race.java` réécrit : 8 insectes (un douzième de la hauteur, couleur au hasard) qui volent dans le ciel ; à
    l'entrée du regard ou de la souris, la grenouille de la rive tire la langue, ramène l'insecte, et la grenouille
    du joueur saute (20 insectes pour arriver). 4 couloirs sur la mare, celui du joueur bordé de la couleur
    principale avec « Toi » ; ligne d'arrivée à damier ; pastille « Insectes attrapés : n ». Les autres grenouilles
    sautent seules, à un rythme tiré au hasard selon la variante (`RaceVariant` : Facile 90 à 110 s, Normal 60 à
    75 s, Difficile 40 à 50 s ; **valeurs non mesurées, à ajuster après l'essai réel**). Fin de course : carte du
    classement 3,5 s, « Bravo » si le joueur gagne, puis nouvelle course. Plus d'écouteurs de taille ni de classes
    `Target` et `Point`.
  - Statistiques : un but à atteindre par insecte apparu, un but atteint par insecte attrapé (D7). Les colonnes
    des fichiers ne changent pas ; les nombres des parties de Frogs Race d'avant le 30/10 sont faux (buts atteints
    comptés aussi à l'apparition) : à dire dans les notes de version. Une partie enregistrée avant les variantes se
    rejoue en Facile.
  - Traductions (français, anglais) : `RaceYou`, `RaceCaught`, `RaceWon`, `RaceLost`, `RaceFrog_*` ; variantes :
    `Easy`, `Normal`, `Hard` (déjà traduites). Vignette du menu refaite (photo du jeu sans fenêtre, 960 × 540).
- **Vérifications** : `RaceTest` (7 : départ, nouvelle course dans la même zone, capture unique, victoire,
  défaite, variantes, fin de partie ; chaque test arrête sa course, dont les minuteries débordaient sur les tests
  suivants) ; `build` : **575 tests, 0 échec** ;
  `allGamesTest -PallGamesOnly=FrogsRace -PallGamesRepeat=5` réussi ; photos du jeu sans fenêtre (couloirs,
  langue, classement). **Reste** : l'essai réel du mainteneur (souris et Tobii), en particulier la difficulté des
  trois variantes.
- **Commit** : `67f6b871b` (30/10/2026), `feat(race): revue de Frogs Race`.

### Horses et Horses Simplified (`Horses`, `Horses Simplified`, code `horses`) — 30/10/2026

- **Ce qu'il fait / variantes** (lecture du code, `Horses.java` 451 lignes, `Pawn`, `Square` et 4 sous-classes) :
  les petits chevaux, de 2 à 4 équipes (variante : nombre de joueurs). On choisit les équipes en fixant les grands
  ronds des écuries ; puis, à tour de rôle, on fixe le bouton du dé au centre, et l'on fixe le pion à déplacer. Un 6
  sort un pion de l'écurie et fait rejouer ; un pion qui tombe sur un pion adverse le renvoie à l'écurie ; il faut
  le chiffre exact pour chaque case de l'échelle finale ; **le premier pion arrivé gagne**. Horses : plateau de
  15 cases de côté, 4 pions par équipe, échelle de 6 ; Simplified : plateau de 9, 1 pion par équipe, échelle de 3
  (avec le même dé de 1 à 6).
- **Défauts vus (faits, lecture du code)** :
  - D1. Toutes les équipes sont jouées par la même personne (pas d'adversaire automatique) : seul devant
    l'oculomètre, le joueur joue 2 à 4 équipes contre lui-même.
  - D2. **Dé déséquilibré** (`DiceRoller`, commun à Horses, Dice et Goose Game) : la face dépend des angles
    arrondis au quart de tour ; calcul : 3 et 4 sortent 1 fois sur 4 chacun, 1, 2, 5 et 6 une fois sur 8
    (hypothèse : angles tirés uniformément ; à vérifier par un test). Un 6, nécessaire pour sortir, est donc plus
    rare que prévu.
  - D3. Un pion qui tombe sur un pion de **sa** équipe recule d'une case (`Square.pawnLands`) : le recul rappelle
    `pawnLands`, donc `endOfTurn()` est appelé **deux fois** (une équipe saute son tour) ; la case quittée oublie le
    premier pion.
  - D4. On ne peut pas sortir un pion si un pion **adverse** est sur la case de départ (la règle habituelle le
    renverrait à l'écurie).
  - D5. Messages en gros texte blanc cerné de noir (un dixième de la hauteur) qui se superposent au plateau ;
    clés en anglais traduites par `Multilinguism` ; **en biélorusse, « %s team's turn » est traduit avec `%d` :
    `String.format` plante** au premier tour dans cette langue.
  - D6. Statistiques : un but atteint par lancer de dé, aucun but à atteindre.
  - D7. Fond noir, couleurs pures (bleu, jaune, rouge, vert saturés) ; le pion à choisir n'est montré que par
    `selector.png` posé dessus ; l'équipe dont c'est le tour n'est dite que par un message de 4 s et la couleur du
    bouton du dé. Vignettes du menu anciennes (fond noir).
- **Images (licences)** : plateaux `horsiesboard.png`, `horsiesBoardSimplified.png`, `selector.png` et boutons du
  dé `rollImages/roll*.png` : ajoutés par Teo Blachere en 2019, source non dite (« à confirmer » ; les deux dés
  des boutons ressemblent à un clipart) ; Biboules : dessins du projet (gardées).
- **Propositions** (à valider ✔ / refuser ✘ par le mainteneur) :
  - Images
    - I1. Redessiner les deux plateaux par script **à partir de `positions.json`** (les cases tombent exactement
      où le jeu les attend), dans des couleurs plus douces, au style des menus.
    - I2. Remplacer les boutons du dé (`roll*.png`) par un dé dessiné (script) sur un rond de la couleur de
      l'équipe ; remplacer `selector.png` par un anneau dessiné par le jeu.
    - I3. Garder les Biboules (pions).
  - Graphisme
    - G1. Un bandeau en haut au style des menus : « Au tour de l'équipe bleue » avec sa Biboule, toujours visible ;
      les autres messages dans une carte (`GameStyle.card`), plus petits, au lieu du gros texte sur le plateau.
    - G2. Les pions jouables entourés d'un anneau de la couleur de l'équipe qui pulse ; l'écurie de l'équipe en
      cours mise en avant.
    - G3. Fond de la couleur de fond des menus (plus de noir) ; nouvelles vignettes.
  - Gameplay
    - P1. **Adversaires automatiques** : le joueur joue une équipe, l'ordinateur les autres (il lance le dé et
      choisit un pion tout seul, avec une pause pour qu'on suive) ; variantes « 1 joueur contre 1, 2 ou 3
      ordinateurs » en plus de « 2, 3 ou 4 joueurs » (à confirmer).
    - P2. Corriger D3 : un pion ne peut pas s'arrêter sur un pion de son équipe (le mouvement n'est pas proposé).
    - P3. Dé équilibré (D2), corrigé dans `DiceRoller` : profite aussi à Dice et Goose Game (à vérifier dans ces
      jeux à leur revue).
    - P4. Sortir un pion sur la case de départ occupée par un adversaire le renvoie à l'écurie (D4).
    - P5. Messages par le traducteur du jeu, `%d` biélorusse corrigé (D5).
    - P6. Statistiques : un but à atteindre par tour du joueur, atteint quand il a joué (à confirmer).
- **Décisions du mainteneur (30/10/2026)** : tout validé ✔ ; garder les deux sortes de variantes (contre
  l'ordinateur et à plusieurs) ; le premier pion arrivé gagne.
- **Fait (30/10/2026)** :
  - Images : `outils/ressources/make_horses_images.py` dessine les deux plateaux d'après `positions.json` et
    `positionsSimplified.json` (les cases tombent où le jeu pose les pions ; couleurs adoucies, numéros de
    l'échelle, flèches de départ et de sortie) et les 4 boutons du dé ; `selector.png` retiré. Crédits :
    `outils/ressources/README.txt`, licence affichée, inventaire.
  - Variantes (`HorsesVariant`, un seul générateur pour les deux jeux) : 1 joueur contre 1, 2 ou 3 ordinateurs ;
    2, 3 ou 4 joueurs. Une partie enregistrée avant (variante « nombre de joueurs ») se rejoue en « 2 joueurs ».
  - Ordinateur : il prend les équipes restantes après le choix des personnes, lance le dé et choisit un pion après
    une pause de 1,2 s (priorité : renvoyer un pion adverse à l'écurie, avancer sur l'échelle, sortir un pion, puis
    le pion le plus avancé) ; son pion choisi a l'anneau un instant.
  - Règles : un déplacement qui finirait sur un pion de son équipe n'est pas proposé (`Pawn.destination`, calcul
    sans effet qui suit exactement le déplacement réel, `Square.peekDestination`) ; plus de double fin de tour ;
    sortir un pion sur un adversaire le renvoie à l'écurie ; l'action d'un pion est donnée une fois au bouton (les
    écouteurs s'accumulaient à chaque tour).
  - **Dé équilibré** (`DiceRoller`, commun à Horses, Dice et Goose Game) : la face est tirée d'abord (1 chance sur
    6), puis les quarts de tour qui la montrent. **Impact** : le rejeu d'une partie de ces trois jeux enregistrée
    avant le 30/10 ne retrouve plus les mêmes lancers (même graine, autre tirage) ; à dire dans les notes de
    version. Les faces de Dice et Goose Game sont à regarder à leur revue.
  - Graphisme : fond des menus ; à gauche, la Biboule et le nom de l'équipe en cours (« (ordinateur) » s'il y a
    lieu), son écurie entourée ; messages dans une carte à droite ; pions jouables entourés d'un anneau de leur
    couleur qui pulse. Vignettes refaites (photos du jeu sans fenêtre).
  - Statistiques : un but à atteindre par tour d'une personne, atteint quand elle lance le dé (avant : un but
    atteint par lancer, sans but à atteindre) ; colonnes des fichiers inchangées.
  - Traductions : nouveaux messages `Horses*` (français, anglais) ; les anciens messages en anglais du jeu sont
    retirés, dont celui traduit avec `%d` en biélorusse (plantage).
- **Retour du mainteneur (30/10/2026) : une seule carte au menu**, la version dans la fenêtre des variantes.
  Fait : « Horses Simplified » n'est plus une entrée du catalogue (76 entrées) ; `HorsesVariant` a 12 valeurs
  (les 6 manières de jouer × plateau normal ou simplifié `SIMPLIFIED_…`) ; `GameVariantDialog` range les variantes
  de Horses par plateau, avec **deux boutons radio en bas** (« Version normale », « Version simplifiée ») ;
  libellés raccourcis (« Contre 1 ordinateur ») pour tenir dans les boutons. Statistiques des deux plateaux dans le
  dossier `horses` (l'ancien dossier `horsesSimplified` reste tel quel). Rejeu : un fichier enregistré sous
  « Horses Simplified » est rejoué comme Horses, plateau simplifié, 2 joueurs (`ReplayingGameFromJson`). Vignette
  `horsesSimplified.png` retirée. Test : `GameVariantDialogTest.shouldChooseTheBoardOfHorsesUnderTheVariants` ;
  capture `3a-variantes-petits-chevaux` de `menuScreenshots`.
- **Vérifications** : `build` : **586 tests, 0 échec** (avant la fusion des deux cartes), **587** après ; `HorsesTest` (9), `DiceRollerTest` (2, dont 6 000
  lancers : chaque face entre 880 et 1 120) ;
  `allGamesTest` Horses et Horses Simplified, 5 fois chacun ; photos du jeu sans fenêtre. **Reste** : l'essai réel
  du mainteneur (souris et Tobii), en particulier une partie contre l'ordinateur.
- **Commit** : avec l'aide des jeux, le 30/10/2026 (`feat(horses)`), à la demande du mainteneur.

### Famille Memory (6 entrées, code `memory`) — 30/10/2026

- **Ce qu'il fait / variantes** (lecture du code : `Memory` 394 lignes, `MemoryCard` 383, 6 lanceurs, 6 specs, un seul
  générateur de variantes) : des cartes face cachée (Memory, Memory Letters, Memory Numbers) ou face visible (Open
  Memory, Open Memory Letters, Open Memory Numbers) ; une fixation retourne (ou choisit) une carte ; deux cartes
  identiques sont retirées, sinon elles se retournent après 1 s. Quand il ne reste plus de carte : « Bravo », puis une
  nouvelle manche (pas de fin). Variantes : Normal 2×2, 2×3, 3×2, 3×4, 4×3, et Dynamique (départ 2×2 ; la taille
  change selon le nombre d'essais). Images : Memory lit les dossiers partagés `magiccards` puis `default` du profil,
  sinon les images par défaut (`data/common/default`) ; lettres et chiffres : `data/common/letters`, `numbers`.
- **Défauts vus (faits, lecture du code)** :
  - D1. **Dynamique** : la règle « 3 manches de suite » compare 3 fois le **même** nombre d'essais (celui de la
    manche qui vient de finir, `MemoryCard` lignes 173-178), au lieu des 3 dernières manches.
  - D2. Une touche **Espace** sur une carte qui a le focus retire toutes les cartes et vide l'écran
    (`gameInstance.dispose(); gameContext.clear()`), sans fin de partie ni retour au menu : écran vide.
  - D3. Statistiques : un but atteint par paire trouvée, aucun but à atteindre (le nombre de paires n'est jamais
    compté).
  - D4. Le dos de carte (`red-card-game.png`) est rechargé depuis le disque à chaque carte retournée ou remise.
  - D5. Aucun retour visible quand une paire est bonne (les cartes disparaissent) ou fausse (elles se retournent) ;
    dans les versions visibles, une paire fausse ne se voit pas du tout.
  - D6. Style d'origine : fond noir, cartes collées en hauteur, indicateur de fixation gris au centre de la carte.
    Vignettes : 6 anciennes (celle de Memory montre une infirmière, sans rapport).
  - D7. Images de l'utilisateur lues dans les anciens dossiers partagés `magiccards` et `default` (à remplacer par
    une variante, règle du 29/10/2026).
- **Images (licences)** : dos de carte `magiccards/images/red-card-game.png` : source inconnue (2017 ; aussi utilisé
  par Magic Cards) ; images par défaut : 10 animaux OpenMoji (libres) et **9 à risque** (chouette, crabe, écureuil,
  hérisson, lapin, méduse, poulpe, renard, tortue : « Free Fundation », source non dite ; aussi utilisées par Blocks,
  Casse-Brique, Ninja, Scratch Card, Magic Cards, Cream Pie, Portrait Bubbles) ; lettres et chiffres : JPG noirs sur
  blanc sans originalité (OK).
- **Propositions** (à valider ✔ / refuser ✘ par le mainteneur) :
  - Images
    - I1. Un dos de carte dessiné pour le projet (script), au style des menus, à la place de `red-card-game.png`
      dans Memory (Magic Cards le garde jusqu'à sa revue).
    - I2. Remplacer les 9 images par défaut à risque par des animaux OpenMoji (CC BY-SA 4.0, même méthode que les
      10 déjà remplacés, `make_default_images.py`), mêmes noms de fichiers : profite aux 8 jeux qui les utilisent.
    - I3. Lettres et chiffres dessinés par le jeu (police Fredoka, grande, centrée sur la carte) au lieu des JPG.
    - I4. « Mes images » : une variante `UserImagesVariant` (dossier `files/images/Memory`), au lieu des dossiers
      partagés `magiccards` et `default` (pas de migration).
  - Graphisme
    - G1. Fond des menus ; cartes arrondies avec un espace entre elles (`GameStyle.targetCard`), dos dessiné, face
      sur carte blanche.
    - G2. Anneau de fixation de la couleur principale autour de la carte (comme Where Is It), au lieu de
      l'indicateur gris.
    - G3. Retournement animé ; paire juste : contour vert, puis les deux cartes s'effacent ; paire fausse : contour
      « danger » un instant, puis elles se retournent (et dans les versions visibles, le même contour).
    - G4. Une pastille « Paires : 2 / 6 » ; nouvelles vignettes.
  - Gameplay
    - P1. **Une seule carte au menu « Memory » au lieu de 6** (comme les petits chevaux) : dans la fenêtre des
      variantes, en haut le contenu (Images, Lettres, Chiffres, Mes images), les tailles et Dynamique au milieu, en
      bas « Cartes cachées » ou « Cartes visibles ».
    - P2. Corriger D1 (les 3 dernières manches) et D2 (plus de touche Espace).
    - P3. Laisser la deuxième carte visible 1,5 s au lieu de 1 s avant qu'elle se retourne (à confirmer).
    - P4. Statistiques : un but à atteindre par paire de la manche, atteint quand elle est trouvée (colonnes
      inchangées).
- **Décisions du mainteneur (30/10/2026)** : tout validé ✔ ; une seule carte ; 1,5 s ; lettres dessinées.
- **Fait (30/10/2026)** :
  - Une seule entrée « Memory » (les 5 autres retirées du catalogue : 71 entrées) ; variantes `GroupedGameVariant`
    (nouvelle, `gazeplay-games-commons`, relue par `IGameVariant.toGameVariant`) : en haut Images, Lettres,
    Chiffres, Mes images ; les tailles 2 × 2, 2 × 3, 3 × 2, 3 × 4, 4 × 3 et Dynamique ; en bas Cartes cachées,
    Cartes visibles (48 variantes). `GameVariantDialog` range toute variante à deux groupes ainsi (boutons radio en
    haut et en bas). « Mes images » : dossier `files/images/Memory` (`UserImagesVariant.folderOf` connaît la
    nouvelle variante), ligne dans les réglages ; plus de lecture des dossiers partagés `magiccards` et `default`.
  - `Memory` et `MemoryCard` réécrits : fond des menus, cartes arrondies espacées (jusqu'au carré quand il y a de
    la place), dos dessiné par le jeu (couleur principale, cadre, « ? ») au lieu de `red-card-game.png` (gardé pour
    Magic Cards), lettres et chiffres en Fredoka, anneau de fixation de la couleur principale, retournement animé,
    cadre vert pour une paire, « danger » pour une paire fausse (aussi en cartes visibles), 1,5 s avant de se
    retourner, pastille « Paires : n / N ». Plus de touche Espace. Dynamique : les 3 dernières manches.
  - Statistiques : un but à atteindre par paire de la manche, atteint quand elle est trouvée (colonnes inchangées).
  - Images par défaut : chouette, crabe, écureuil, hérisson, lapin, méduse, poulpe redessinés d'après OpenMoji
    (mêmes noms) ; `renard.png` et `tortue.png` (un second renard, une seconde tortue) remplacés par `penguin.png`
    et `frog.png` (`make_default_images.py`). Les versions sans fond du labyrinthe ne changent pas. Crédits : licence
    affichée, `outils/ressources/README.txt`, inventaire.
  - Rejeu : les parties des 6 anciens jeux sont rejouées par Memory avec la variante correspondante
    (`ReplayingGameFromJson.formerGame`) ; l'ordre des cartes d'une ancienne partie n'est pas retrouvé (autre tirage).
  - Vignette refaite ; les 5 autres vignettes retirées. Aide du jeu (`data/help/games/Memory-*.txt`).
- **Vérifications** : `build` : **607 tests, 0 échec** ; `MemoryTest` (7), `ReplayingGameFromJsonTest`, `GameHelpTest` ;
  `allGamesTest -PallGamesOnly=Memory -PallGamesRepeat=5` réussi ; photos du jeu sans fenêtre.
  **Reste** : l'essai réel du mainteneur.
- **Commit** : le 30/10/2026, avec la nouvelle fenêtre des variantes des jeux revus (`feat(memory)`), à la demande du mainteneur.

### Sounds Of Life (`SoundsOfLife`, code `soundsoflife`) — 30/10/2026

- **Ce qu'il fait / variantes** (lecture du code, 371 lignes) : une scène (Ferme, Jungle, Savane, Mer) avec des
  animaux ou des objets ; une fixation sur l'un d'eux joue un de ses sons (à tour de rôle) et le fait se balancer.
  Rien à gagner : on explore (un but atteint par son joué). Scènes décrites par `elements.json` (image, échelle,
  position, sons).
- **Défauts vus (faits, lecture du code)** :
  - D1. **Rejeu** : `replayGame` n'utilise pas la graine enregistrée (nouveau tirage) : le premier son de chaque
    élément change au rejeu.
  - D2. **Fond désactivé dans les réglages** : les éléments sont placés d'après le fond, qui n'est alors jamais
    placé ; ils sont décalés vers le haut et la gauche (sauf si l'image tient exactement la zone de jeu).
  - D3. Une sortie du regard avant toute entrée lève une exception (`progressTimeline` nul) ; indicateur de
    fixation gris au centre de l'image.
  - D4. Pas de nom de l'animal : on entend le son sans savoir ce que c'est (pas d'aide à l'apprentissage).
  - D5. `farm/background.jpg` n'est pas utilisé (le jeu lit `background.png`) ; les sources `.svg` de la mer sont
    livrées avec les `.png`.
- **Images et sons (licences)** : **à risque** : décors et animaux de la ferme, de la jungle et de la savane (Téo
  Blachère, 2019, sans source ; style de banque d'images, le décor de la ferme porte le nom de Danilo Sanino,
  illustrateur de Shutterstock, dans ses métadonnées). Mer (Iluvrog, 2021, avec ses `.svg`) : source non dite, peut-être
  dessinée par l'auteur. **Sons non inventoriés** : 47 `.wav` sans source (la vache, le cochon, le mouton, l'éléphant, le
  lion, le serpent, le coq ou la poule ont un équivalent libre déjà vérifié dans Where Is The Sound).
- **Propositions** (à valider ✔ / refuser ✘ par le mainteneur) :
  - Images et sons
    - I1. Animaux d'OpenMoji (CC BY-SA 4.0), comme Memory : vache, poule, cheval, cochon, coq, mouton ; éléphant,
      grenouille, léopard (pour le jaguar), singe, perroquet, serpent ; crocodile, lion, et pour la hyène et
      l'autruche (pas d'émoji) : zèbre et girafe, ou d'autres animaux de la savane qui ont un son libre.
    - I2. Décors dessinés pour le projet (script, comme la mare de Frogs Race) : ferme, jungle, savane ; la mer
      aussi, ou gardée si son auteur confirme qu'il l'a dessinée.
    - I3. Sons : reprendre ceux de Where Is The Sound déjà vérifiés (vache, poule, cochon, mouton, éléphant, lion,
      serpent) ; chercher les autres sur Commons ou La Sonothèque (CC0, CC BY), crédités ; inventaire des sons du jeu.
  - Graphisme
    - G1. Anneau de fixation de la couleur principale autour de l'animal, à la place de l'indicateur gris.
    - G2. Quand le son joue, le **nom de l'animal** s'affiche dans une pastille au-dessus de lui (traduit).
  - Corrections
    - P1. D1 (graine du rejeu), D2 (placement sans fond), D3 (exception) ; retirer `farm/background.jpg` et les
      `.svg` inutiles.
- **Questions au mainteneur** : I1 (hyène et autruche : les remplacer par d'autres animaux ?) ; I2 (la mer :
  redessiner, ou garder ?) ; G2 (le nom affiché vous convient-il ?)
- **Réponses du mainteneur (30/10/2026)** : tout est validé ; zèbre et girafe ; la mer redessinée ; le nom affiché
  convient.
- **Fait (30/10/2026)** :
  - Images (I1, I2) : les 4 décors dessinés par `outils/ressources/make_soundsoflife_images.py` (ferme avec grange et
    clôture, jungle, savane avec point d'eau, fond marin), qui place aussi les animaux et écrit `elements.json` ;
    21 animaux OpenMoji (CC BY-SA 4.0). Scènes : Ferme (mouton, vache, cheval, cochon, coq, poule), Jungle (singe,
    perroquet, éléphant, léopard, serpent, grenouille), Savane (lion, zèbre, girafe, crocodile), Mer (dauphin,
    baleine, poisson, pieuvre, crabe). Tous les anciens fichiers retirés (images, `.wav`, `.svg`, `background.jpg`).
  - Sons (I3) : un son MP3 par animal (raccourci à 8 s, normalisé, mono) : 15 de Wikimedia Commons (CC0, domaine
    public, CC BY 3.0/4.0, CC BY-SA 4.0), 6 repris de Where Is The Sound (vache, cochon, mouton, éléphant, serpent,
    lion). Auteur, licence et page de chacun dans `data/soundsoflife/CREDITS.txt`, livré avec le jeu ; crédits aussi
    dans `outils/ressources/README.txt` et `gradle/templates/licence.txt`. **Les 15 sons de Commons ont été choisis
    d'après leur titre et leur description, sans écoute** : à écouter (le poisson, la pieuvre et le crabe sont des
    bruits d'eau et de bulles, le dauphin un sifflement accéléré, la girafe un bourdonnement grave).
  - G1 : anneau de la couleur principale autour de l'animal, qui se remplit pendant la fixation.
  - G2 : le nom de l'animal (traduit, 21 clés `SoundsOfLife_<animal>` en français et en anglais) s'affiche 3 s dans
    une pastille au-dessus de lui quand le son joue.
  - P1 : le rejeu reprend la graine de la partie (D1) ; les animaux sont placés au même endroit avec ou sans fond (D2) ;
    plus d'exception quand le regard sort avant d'être entré (D3).
  - Aide (`SoundsOfLife-fra.txt`, `-eng.txt`) : principe, comment jouer, rien à gagner, les 4 scènes. Vignette du
    menu : capture de la ferme (960 x 540). Inventaire : `inventaire-images.csv` et `docs/suivi/INVENTAIRE_IMAGES.md` à jour.
- **Vérifications** : `SoundsOfLifeTest` (6 tests : fichiers de chaque scène, placement sans fond, mêmes sons au
  rejeu et nom affiché) ; `GameHelpTest` avec `SoundsOfLife` ; captures sans fenêtre de la ferme et de la mer
  (anneau et pastille vus) ; `allGamesTest -PallGamesOnly=SoundsOfLife -PallGamesRepeat=5` réussi ; `build` :
  **617 tests, 0 échec**, SpotBugs sans alerte. Reste à faire par le mainteneur : jouer, et écouter les sons.
- **Retour du mainteneur (2/11/2026)** : quand on choisit un animal pendant qu'un autre son joue, les deux sons se
  superposent. Deux choix : bloquer toute sélection pendant un son, ou couper le son en cours avant le suivant.
  Fait (code) : `SoundManager.add` met le son en file, `ForegroundSoundsUtils.playSound` le joue sans arrêter le
  précédent (`stopSound` existe et arrête le dernier son joué). Recommandation : couper le son en cours (au regard,
  une sélection bloquée ne se voit pas). **Décision du mainteneur (2/11/2026) : couper le son en cours.**
- **Fait (2/11/2026)** : `SoundManager.replace` (vide la file, arrête le son en cours, met le nouveau) ; un animal
  choisi arrête l'animal entendu avant (balancement arrêté, nom caché, `SoundMakingEntity.quiet`). Tests :
  `SoundManagerTest.shouldForgetTheSoundsWaitingWhenASoundReplacesThem`, `SoundsOfLifeTest` (chaque son remplace le
  précédent, seul le nom du dernier animal reste affiché).

### Spot The Differences (`SpotDifference`, code `spotthedifferences`) — 30/10/2026

- **Ce qu'il fait / variantes** (lecture du code, 367 lignes, et capture « avant » sans fenêtre) : deux images côte à
  côte (7 paires carrées : maison, camping, concert, cuisine, oasis, mer, neige), avec 4 à 6 différences chacune,
  décrites dans `instances.json` (centre et rayon). Regarder une différence 1 s l'entoure de rouge sur les deux images,
  avec un son. Toutes trouvées : « Bravo », puis l'écran des statistiques (la partie s'arrête après une image). Un
  bouton flèche passe à l'image suivante. Pas de variante.
- **Défauts vus (faits)** :
  - D1. **Détection** : la différence n'est trouvée que sur un événement de **mouvement** après 1 s. Une souris
    immobile ne la trouve jamais ; avec le regard, depuis le format v4 une position identique n'est plus transmise,
    donc un regard parfaitement fixe peut aussi bloquer. La durée (1 s) est fixe : la durée de fixation des réglages
    n'est pas lue.
  - D2. **Mise en page** (capture) : le bouton flèche cache le score (« 0/4 ») ; les images n'occupent que les 2/3 de
    la hauteur ; trois lignes de texte blanc en grand (50 et 70 points) en bas ; police par défaut ; « trouvées: » sans
    espace avant les deux-points.
  - D3. **Toujours la même image en premier** (la maison) : la série recommence au début à chaque partie ; la partie
    s'arrête après une seule image trouvée.
  - D4. Les différences trouvées sont entourées de **rouge** (couleur de l'erreur dans les autres jeux revus).
  - D5. Aucun retour pendant la fixation : on ne sait pas si l'on regarde assez longtemps (voir la proposition G2).
  - D6. La liste des zones d'intérêt (`targetAOIList`) n'est jamais vidée entre deux images (hypothèse : les zones de
    l'image précédente restent dans les statistiques, avec des coordonnées qui ne correspondent plus) ; une
    différence sautée avec la flèche n'a pas d'heure de fin.
- **Images et sons (licences)** : **à risque**. Les 14 images (1725 x 1725, 2019) sont des scènes faites d'icônes plates
  assemblées et retouchées dans GIMP (métadonnées : GIMP 2.10, aucun auteur). Hypothèse : icônes d'une banque
  (style Flaticon/Freepik), source non dite. `next.png` (GIMP, sans source) ; `ding.wav` (son, sans source). Deux PNG
  (`camp2`, `snow2`) ont un profil de couleur abîmé (JavaFX les lit, Pillow les refuse).
- **Propositions** (à valider ✔ / refuser ✘ par le mainteneur) :
  - Images et sons
    - I1. **Scènes composées par script** (comme Sounds Of Life) : un décor dessiné et des objets OpenMoji (CC BY-SA
      4.0). Le script fait lui-même les différences (objet en moins, objet remplacé, couleur changée) et écrit
      `instances.json` : les cercles tombent toujours juste. 8 scènes : maison, camping, concert, cuisine, oasis, mer,
      neige, ferme.
    - I2. Flèche « suivant » : icône des menus (Material Symbols, Apache-2.0) dans un bouton rond de la couleur
      principale. Son de réussite : synthétisé par script (clochette), sous la licence du projet.
  - Graphisme
    - G1. Images plus grandes (environ 85 % de la hauteur), côte à côte, avec un liseré. En haut, une seule pastille :
      « Différences : 2/5 ». La flèche dans le coin en bas à droite, sans rien cacher.
    - G2. Pendant la fixation, **rien ne s'affiche sur la différence** (un anneau dirait où elle est). La différence
      trouvée est entourée de **vert** sur les deux images, avec un petit effet d'apparition.
  - Gameplay
    - P1. D1 : détection par minuterie dès l'entrée (souris ou regard), avec la **durée de fixation des réglages**.
    - P2. **Enchaîner les images** : « Bravo », puis l'image suivante. Ordre tiré au hasard (avec la graine, pour le
      rejeu) ; le jeu ne s'arrête pas tout seul, comme Memory.
    - P3. **Indice** : après 20 s sans trouver, une différence restante clignote doucement sur les deux images.
    - P4. Variantes **Facile / Normal / Difficile** : 3, 5 ou 7 différences par image, plus petites en Difficile
      (faites par le script de I1 pour chaque scène).
  - Corrections
    - P5. D6 : zones d'intérêt rangées par image. Aucun changement du format des résultats : `info-game.csv` et le
      JSON restent les mêmes.
- **Questions au mainteneur** : I1 (scènes redessinées : d'accord avec 8 scènes ?) ; P3 (indice après 20 s, ou
  autre durée, ou pas d'indice ?) ; P4 (les 3 niveaux de difficulté vous conviennent-ils ?)
- **Réponses du mainteneur (30/10/2026)** : tout est validé ; 8 scènes ; indice après 20 s ; les 3 niveaux.
- **Fait (30/10/2026)** :
  - Images (I1) : `outils/ressources/make_spotdifferences_images.py` dessine 8 décors (maison, camping, concert, cuisine,
    oasis, mer, neige, ferme) et y pose des objets OpenMoji (CC BY-SA 4.0) ; il fait lui-même les différences de
    chaque niveau (objet retiré, remplacé, ou d'une autre couleur : les plus grands objets en Facile, les plus petits
    en Difficile) et écrit `instances.json` (nouvelle forme : une première image par scène, puis pour chaque niveau la
    seconde image et ses différences). Images de 1000 x 1000 en palette : 32 images, 1,1 Mo en tout (contre 3,4 Mo
    pour les 15 anciennes). Les anciennes images et `next.png` sont retirées.
  - Son (I2) : `ding.wav` synthétisé par `outils/ressources/make_spotdifferences_sound.py` (deux notes de clochette).
    Flèche : bouton rond des jeux revus (`GazeRoundButton`, icône `arrow_forward`).
  - G1 : images de 76 % de la hauteur, encadrées, côte à côte ; pastille « Différences : 2 / 5 » en haut (clé
    `SpotDifferencesFound`) ; flèche sous l'image de droite, dans le coin, sans rien cacher.
  - G2 : rien pendant la fixation ; une différence trouvée est entourée de vert sur les deux images (apparition).
  - P1 : minuterie dès l'entrée de la souris ou du regard, durée de fixation des réglages, sans besoin de bouger.
  - P2 : « Bravo », puis l'image suivante ; ordre tiré avec la graine de la partie (le rejeu montre les mêmes images),
    chaque scène une fois avant de recommencer ; plus d'écran des statistiques après une image.
  - P3 : après 20 s sans trouver, une différence restante clignote (couleur principale) sur les deux images.
  - P4 : variantes Facile / Normal / Difficile (3, 5, 7 différences) ; une partie enregistrée avant les variantes
    se rejoue en Normal.
  - P5 : en quittant une image (flèche, fin, sortie du jeu), les zones d'intérêt des différences non trouvées
    reçoivent une heure de fin. Rien n'est écrit sur disque pour ces zones : aucun changement de format.
  - Aide (`SpotDifference-fra.txt`, `-eng.txt`), vignette (capture de l'oasis, 960 x 540), crédits
    (`outils/ressources/README.txt`, `gradle/templates/licence.txt`), inventaire à jour.
- **Vérifications** : `SpotTheDifferencesTest` (9 tests : fichiers et nombre de différences de chaque niveau,
  variantes, fixation sans bouger et sortie avant la fin, image suivante après « Bravo », indice, même ordre au rejeu,
  zones d'intérêt terminées) ; `GameHelpTest` avec `SpotDifference` ; captures sans fenêtre des 3 niveaux ;
  `allGamesTest -PallGamesOnly=SpotDifference -PallGamesRepeat=5` réussi ; `build` : **627 tests, 0 échec**,
  SpotBugs sans alerte. Reste à faire par le mainteneur : jouer (souris et Tobii), et dire si les différences de
  Difficile sont trop dures ou trop faciles.
- **Retour du mainteneur (2/11/2026)** : le jeu convient ; ajouter dans la fenêtre des variantes une option **avec ou
  sans l'indicateur de fixation visible**.
- **Fait (2/11/2026)** :
  - Variantes `GroupedGameVariant` (`SpotTheDifferencesVariantGenerator`) : un seul groupe, sous-groupe « Sans
    anneau de fixation » (en premier : le jeu tel que validé le 30/10) ou « Avec anneau de fixation » (clés
    `SpotDifferencesRingHidden`, `SpotDifferencesRingShown`), valeur Facile / Normal / Difficile. Forme enregistrée :
    `GroupedGameVariant:SpotDifference:<anneau>:<Easy|Normal|Hard>:-` au lieu de `EnumGameVariant:…`. Le jeu n'est
    pas dans la liste des jeux rejouables ; sans variante lisible, il se lance en Normal sans anneau.
  - Avec l'anneau : un arc de la couleur principale se remplit autour du cercle regardé (image de gauche ou de
    droite) pendant la durée de fixation, et disparaît quand le regard sort ou que la différence est trouvée.
  - Fenêtre des variantes : un groupe (ou un sous-groupe) seul n'a plus de ligne de boutons radio ; ici, seule la
    ligne de l'anneau s'affiche sous les niveaux. Memory n'est pas touché (deux lignes).
  - Aide du jeu (français et anglais) : une ligne sur l'option.
  - Tests : `SpotTheDifferencesTest` (anneau absent par défaut ; présent, placé sur le cercle regardé, caché à la
    sortie et une fois trouvée ; 6 variantes relues), `GameVariantDialogTest.shouldShowNoSwitchForAGroupAlone`.

### Pet (`Pet`, code `pet`) — 30/10/2026

- **Ce qu'il fait / variantes** (lecture du code, 1 243 lignes, et captures « avant » sans fenêtre des 4 écrans) :
  on s'occupe d'une Biboule volante. Trois barres de besoins (bleue, rouge, verte, sans nom ni icône) se vident avec
  le temps. Quatre boutons ronds (fixation) ouvrent une pièce : **lit** = maison (caresser la Biboule avec la main),
  **couverts** = cuisine (regarder le bol remplit la cuillère, l'amener à la bouche nourrit : barre rouge),
  **douche** = salle de bain (le pommeau suit le regard, l'eau sur la Biboule lave : barre bleue), **coureur** = parc
  (la Biboule vole, la toucher avec le gant lance une balle : barre verte). Un objet (main, cuillère, pommeau, gant)
  suit le regard ou la souris dans la pièce. Pas de fin, pas de variante.
- **Défauts vus (faits, lecture du code et captures)** :
  - D1. **Barres incompréhensibles** : aucune icône ni nom, couleurs sans lien avec les boutons ; le bouton de la
    maison est un **lit**. Rien ne se passe quand une barre est vide : la Biboule n'est jamais triste.
  - D2. **Vitesse** : la barre bleue perd une case toutes les 1,5 s environ (vide en une trentaine de secondes), la
    rouge toutes les 2,5 s, la verte toutes les 4,5 s : le bain est à refaire sans arrêt.
  - D3. **Plantage** : nourrir la Biboule quand la barre rouge (ou verte) est vide ou presque lit la case d'indice
    -1 (`refill`) : exception dans le gestionnaire (hypothèse : la barre ne se remplit plus ensuite).
  - D4. **Souris** : la position de la main est lue par AWT (`MouseInfo`), en coordonnées de l'écran moins la
    position de la fenêtre, sans tenir compte de la place de la zone de jeu (hypothèse : décalage avec la mise à
    l'échelle de Windows ou en plein écran sur un second écran).
  - D5. Le bol de la cuisine ne suit pas les mouvements du regard (seulement l'entrée) ; la fin du jeu n'arrête pas
    la douche (50 gouttes animées), le vol, le clignement ni les ailes.
  - D6. Statistiques : des buts atteints (chaque remplissage) sans buts à atteindre.
  - D7. Boutons gris de l'ancien style ; fond de la page d'une couleur différente à chaque pièce.
- **Images (licences)** : **à risque**. 4 **photos de pièces** (salon, cuisine, salle de bain, parc : style banque
  d'images), un **gant de baseball Rawlings** et des **céréales Froot Loops** (marques), une balle de baseball et un
  pommeau de douche (photos de produits), une main, 4 pictogrammes (style banque d'icônes) : tous sans source. La
  Biboule (corps, yeux, bouche, sourire, ailes) est un dessin du projet (celle de Biboule Jump) : gardée.
- **Propositions** (à valider ✔ / refuser ✘ par le mainteneur) :
  - Images
    - I1. **4 pièces dessinées par script** (salon, cuisine, salle de bain, jardin), dans le style des jeux revus.
    - I2. Objets OpenMoji (CC BY-SA 4.0) : main, cuillère et bol, pommeau de douche, ballon ; boutons avec les
      icônes des menus (Material Symbols, Apache-2.0) : maison, repas, douche, jeu.
    - I3. Une **bouche triste** pour la Biboule, dessinée dans le même style (pour G2).
  - Graphisme
    - G1. Boutons ronds des jeux revus (anneau de fixation), en colonne à gauche ; le bouton de la pièce ouverte
      entouré ; la pièce plus grande, le fond de la page aux couleurs des menus.
    - G2. **Trois jauges nommées**, chacune avec l'icône de son bouton et la même couleur : Faim, Propreté, Jeu.
      Quand une jauge passe sous le quart, elle clignote, la Biboule est **triste** et une **bulle** au-dessus d'elle
      montre l'icône de ce qu'elle veut.
  - Gameplay
    - P1. Des jauges plus lentes et au même rythme : une jauge pleine se vide en 2 minutes environ ; chaque activité
      réussie la remplit d'un quart.
    - P2. Les 4 activités gardées, rendues plus claires : cuisine (regarder le bol remplit la cuillère, l'amener à la
      bouche), salle de bain (l'eau sur la Biboule), jardin (la Biboule vole, la toucher lance le ballon), maison
      (la caresser la rend heureuse). Jeu sans fin, comme avant (on prend soin d'elle).
  - Corrections
    - P3. D3 (plantage), D4 (position de la souris lue dans l'événement, comme le regard), D5 (bol, tout arrêter à
      la fin), D6 (un but à atteindre par jauge à remplir, comptés comme Memory : rien ne change dans le format des
      fichiers).
- **Questions au mainteneur** : P1 (2 minutes pour vider une jauge vous conviennent-elles, ou une variante « Lent /
  Normal » ?) ; G2 (la Biboule triste et la bulle : d'accord ?) ; I1 (jardin plutôt que parc : d'accord ?)
- **Réponses du mainteneur (30/10/2026)** : tout est validé ; 2 minutes ; Biboule triste et bulle ; jardin.
- **Fait (30/10/2026)** :
  - Images (I1, I2, I3) : `outils/ressources/make_pet_images.py` dessine le salon, la cuisine, la salle de bain et le
    jardin (1200 x 900), la nourriture du bol et de la cuillère pleine et la bouche triste ; objets OpenMoji (main,
    cuillère, bol, douche, ballon). Les 15 anciennes images (photos, marques, pictogrammes) sont retirées ; la
    Biboule est gardée. Boutons : icônes Material Symbols ajoutées à `data/icons` (`home_fill1`, `restaurant`,
    `shower_fill1`, `sports_soccer_fill1`).
  - Code réécrit (`PetHouse`, `Mypet`) : boutons ronds des jeux revus en colonne à gauche (pièce ouverte entourée,
    nom en infobulle) ; trois jauges nommées (Faim, Propreté, Jeu : icône et couleur de chacune) ; sous un quart, la
    jauge clignote, la Biboule est triste et une bulle montre l'icône du besoin le plus bas.
  - Gameplay (P1, P2) : une jauge pleine se vide en 2 minutes, au même rythme pour les trois ; chaque activité
    remplit un quart. Salon : caresser rend heureux. Cuisine : le regard sur le bol remplit la cuillère, près de la
    bouche (avec une marge pour le regard) la Biboule mange. Salle de bain : 3 s de douche au-dessus de la Biboule la
    lavent. Jardin : la Biboule vole, le ballon qui la touche rebondit et elle joue.
  - Corrections (P3) : plus de lecture de case -1 (les jauges sont des niveaux de 0 à 1) ; la position de la souris
    et du regard est lue dans l'événement, sur la pièce seulement ; le bol réagit au regard ; tout s'arrête à la fin
    (minuteries, vol, ailes, clignement, gouttes, filtres du regard). Statistiques : chaque quart perdu est un but à
    atteindre, chaque activité réussie un but atteint (mêmes fichiers, aucun changement de format).
  - Aide (`Pet-fra.txt`, `-eng.txt`) : jeu sans variante, la fenêtre d'aide s'ouvre avec « Lancer le jeu ».
    Traductions (`PetHunger`... `PetGarden`). Vignette (salle de bain, 960 x 540). Crédits et inventaire à jour.
- **Vérifications** : `PetHouseTest` (6 tests : images, jauges qui se vident en 2 minutes avec les buts à atteindre,
  Biboule triste et bulle, cuisine, salle de bain, jardin, fin du jeu) ; `GameHelpTest` avec `Pet` ; captures sans
  fenêtre des 4 pièces ; `allGamesTest -PallGamesOnly=Pet -PallGamesRepeat=5` réussi ; `build` : **634 tests, 0
  échec**, SpotBugs sans alerte. Reste à faire par le mainteneur : jouer à la souris et au Tobii (la cuillère et la
  douche au regard : marge de la bouche, durée du lavage).

### Flower Of Numbers (`FlowerOfNumbers`, code `flowerOfNumbers`) — 2/11/2026

**Étape 1 (état des lieux) faite le 2/11/2026.** Captures « avant » : `build/game-screenshots/avant/flowerofnumbers/`
(1366 × 768, mode souris, français ; fixation sur le chiffre 1). Pas d'essai avec le Tobii.

- **Ce qu'il fait / variantes** (lecture du code, 5 classes, 870 lignes) : un nombre de 1 à 20 (tiré avec la graine
  de la partie) est écrit au centre d'une fleur à 5 pétales. Autour, les valeurs à choisir par fixation : les chiffres
  1 à 9 (en haut à droite), les mots « un » à « vingt » (2 colonnes à gauche), des mains de 1 à 5 doigts (à gauche),
  les dés de 1 à 6 (en bas à droite), 1 €, 2 €, 5 €, 10 € (à droite). Une valeur choisie glisse en 1 s dans le pétale
  de sa famille (chiffres : 4 places ; mots : 1 ; doigts, dés, argent : 4). Une fixation sur une valeur posée la
  retire. Un pétale dont la somme vaut le nombre s'entoure d'une aura jaune ; les 5 pétales justes : « Bravo », puis
  un autre nombre. Rejouable (dans la liste des jeux rejouables). Pas de variante.
- **Défauts vus** :
  - D1. **Rien n'explique la règle** : rien ne dit qu'il faut faire le nombre dans chaque pétale, ni quel pétale
    reçoit quelle famille (les couleurs des pétales ne rappellent rien autour) ; pas de somme en cours, pas de
    signal quand un pétale dépasse le nombre (il faut deviner et retirer).
  - D2. **Cibles trop petites pour le regard** (fait, calcul et capture) : les 20 mots ont environ 27 px de haut en
    1366 × 768 (largeur commune calculée sur le mot le plus long de toutes les langues) ; les mains, environ 40 px de
    large.
  - D3. **Mise en page fixe en proportions de l'écran** (fait, calcul) : la fleur est un carré de la hauteur, centré ;
    en 800 × 600 elle va de 100 à 700 px, et la colonne des mots (centre à 128 px) et les mains passent sur ses
    pétales. Hypothèse : pareil pour l'argent et les dés à droite (non vérifié par une capture).
  - D4. Style d'origine : fond noir, textes dessinés en police Java par défaut (blanc ou noir selon le thème
    seulement), indicateur de fixation gris (`ProgressButton`), traits gris parasites au-dessus à gauche de la fleur
    (hypothèse : bords semi-transparents de `flower.png`).
  - D5. Aucun son : ni à la pose, ni pour un pétale juste, ni pour la fleur.
  - D6. **Statistiques** (fait, code) : `incrementNumberOfGoalsReached` à chaque fleur, mais jamais
    `incrementNumberOfGoalsToReach`. Hypothèse : l'écran des statistiques montre plus de buts atteints que de buts à
    atteindre.
- **Images et sons (licences)** : **à risque**, 21 images de 2022 (auteur du commit : Sakraft), sans source :
  - fleur (`flower.png`) et 5 auras ;
  - 5 mains (style banque d'images vectorielles, type Freepik : hypothèse) ;
  - 6 dés (rendu 3D, source inconnue) ;
  - **4 images de l'euro** (pièces de 1 € et 2 €, billets de 5 € et 10 €) : reproductions des dessins officiels.
    Les billets sont soumis aux règles de reproduction de la BCE, et les faces des pièces ont leurs propres droits.
    Risque : on ne sait pas si ces images respectent ces règles.
  - Aucun son.
- **Propositions** (à valider ✔ / refuser ✘ par le mainteneur) :
  - Images
    - I1. **Tout dessiner par script** (comme Spot The Differences et Pet), sous la licence du projet : la fleur (5
      pétales aux couleurs franches, sans bords parasites), les dés (carré arrondi et points), les mains (main
      stylisée, 1 à 5 doigts levés), les auras (halo dessiné par le jeu autour du pétale).
    - I2. **Argent** : pièces et billets **dessinés, génériques** (pièces dorée « 1 € » et bicolore « 2 € », billets
      colorés « 5 € » et « 10 € », sans aucun motif officiel) ; on garde l'euro comme unité. Plus aucune
      reproduction de l'euro.
  - Graphisme
    - G1. Fond et style des jeux revus (`-gp-bg`, police Fredoka, couleurs du thème) ; chaque famille de valeurs dans
      une **carte arrondie bordée de la couleur de son pétale**, placée à côté de lui : on voit tout de suite quel
      pétale reçoit quoi.
    - G2. **Cibles plus grandes** : environ 60 px au moins pour toutes les valeurs. Les mots en pastilles, sur 4
      colonnes de 5 (au lieu de 2 de 10) ; les mains et l'argent agrandis.
    - G3. Anneau de fixation de la couleur principale (comme les autres jeux revus), à la place de l'indicateur gris.
    - G4. Mise en page calculée d'après la taille de l'écran, sans chevauchement de 800 × 600 à 1920 × 1080.
  - Gameplay
    - P1. **Somme affichée sur chaque pétale** (« 6 / 14 ») ; un pétale qui dépasse le nombre devient rouge et tremble
      un peu (on retire une valeur pour corriger). Un pétale juste : aura, son de réussite. Fleur complète :
      « Bravo », puis un autre nombre (comme aujourd'hui).
    - P2. **Variantes** : « Jusqu'à 10 » (plus facile, mots de un à dix seulement) et « Jusqu'à 20 » (le jeu
      actuel) ; et, en bas, « Somme affichée » ou « Somme cachée » (pour qui veut compter seul).
    - P3. Sons (synthétisés par script, comme `ding.wav`) : pose d'une valeur, pétale juste ; fleur complète :
      l'animation de victoire habituelle.
  - Corrections
    - P4. D6 : un but à atteindre par fleur (`incrementNumberOfGoalsToReach`), comme les autres jeux. Même format de
      fichiers.
    - P5. **Rejeu** : les positions des valeurs changent (G1, G2, G4). Risque : une partie enregistrée avant la revue
      se rejouerait avec le regard enregistré sur l'ancienne disposition, donc à côté des nouvelles cibles. Comme
      pour les autres jeux revus, on n'y touche pas (pas de conversion des anciennes parties).
  - Aide du jeu (`FlowerOfNumbers-fra.txt`, `-eng.txt`), vignette, traductions, crédits, inventaire.
- **Questions au mainteneur** : I2 (pièces et billets dessinés génériques, en gardant l'euro, ou un autre support,
  comme des jetons de 1, 2, 5, 10 ?) ; P1 (somme affichée par défaut ?) ; P2 (les deux variantes vous
  conviennent-elles ?) ; G2 (mots sur 4 colonnes : d'accord ?)
- **Réponses du mainteneur (2/11/2026)** : tout est validé ; l'euro gardé, dessiné ; somme affichée par défaut ; les
  2 variantes ; les mots sur 4 colonnes.
- **Fait (2/11/2026, première version ; ses règles de jeu P1 et P2 sont remplacées plus bas)** :
  - Images (I1, I2) : `outils/ressources/make_flowerofnumbers_images.py` dessine les 5 mains (main stylisée, 1 à 5 doigts
    levés), les 6 dés, les pièces de 1 € et 2 € (deux métaux, valeur et €) et les billets de 5 € et 10 € (rectangle
    coloré, valeur, € et « EURO », aucun motif officiel). Mêmes noms de fichiers. `flower.png` et les 5 auras sont
    retirées : la fleur (tige, 5 pétales, cœur jaune) et l'aura (contour vert lumineux) sont dessinées par le jeu.
  - Sons (P3) : `make_flowerofnumbers_sounds.py` fait `sounds/put.wav` (valeur posée) et `sounds/petal.wav` (pétale
    juste, trois notes de clochette).
  - Graphisme (G1 à G4) : code réécrit (`FlowerOfNumbersGame`, nouvelle `ValueTarget`, l'ancien `ProgressButton`
    n'est plus utilisé). Tout est placé sur un plateau de 1366 x 768, mis à l'échelle de l'écran et centré : plus de
    chevauchement à aucune taille. Fond, cartes et police des jeux revus ; chaque famille dans une carte bordée de la
    couleur de son pétale (à gauche : mots en 4 colonnes de 5, dans l'ordre des colonnes, puis les mains en 3 + 2 ; à
    droite : chiffres, argent, dés), loin de l'engrenage. Cibles de 54 à 150 px de large (mots 72 x 60, mains
    90 x 108) ; les mots trop longs d'une langue sont écrits plus petits. Anneau de la couleur principale autour de
    la carte regardée ; il faut quitter une valeur et revenir pour la choisir une nouvelle fois.
  - Gameplay (P1, P2) : somme « 6 / 14 » au bout de chaque pétale ; pétale qui dépasse : contour rouge (`-gp-danger`)
    et petit tremblement ; pétale juste : contour vert lumineux et son. Fleur complète : « Bravo », puis un autre
    nombre. Variantes (`GroupedGameVariant`, un seul groupe) : « Jusqu'à 10 » (mots de un à dix, 2 colonnes) ou
    « Jusqu'à 20 », et en bas « Somme affichée » (par défaut) ou « Somme cachée » (le rouge et le vert restent).
  - Corrections (P4) : un but à atteindre par fleur (`incrementNumberOfGoalsToReach` au lancement), un but atteint
    par fleur complète ; mêmes fichiers. Une partie enregistrée sans variante se rejoue « Jusqu'à 20 » (même tirage
    des nombres qu'avant), avec les sommes ; le regard enregistré tombe sur l'ancienne disposition (P5, accepté).
  - Aide (`FlowerOfNumbers-fra.txt`, `-eng.txt`), traductions (`FlowerUpTo10`, `FlowerUpTo20`, `FlowerSumShown`,
    `FlowerSumHidden`), vignette (capture, 960 x 540), crédits (`outils/ressources/README.txt`,
    `gradle/templates/licence.txt`), inventaire (`inventaire-images.csv`, `docs/suivi/INVENTAIRE_IMAGES.md`).
- **Vérifications** : `FlowerOfNumbersGameTest` (7 tests : valeurs de chaque variante, valeur posée puis retirée
  avec sa somme et son son, pétale plein et qui dépasse, victoire avec les 5 pétales justes, sommes cachées,
  disposition sans chevauchement en 800 x 600, variantes relues) ; `FlowerTest` gardé ; `GameHelpTest` avec
  `FlowerOfNumbers` ; captures en vraie fenêtre `build/game-screenshots/essai1/` et `essai2/flowerofnumbers/`.
  Reste à faire par le mainteneur : jouer à la souris et au Tobii.
- **Retour du mainteneur (2/11/2026, essai souris et Tobii)** : tout fonctionne, mais **la règle n'est pas la bonne**.
  La vraie règle : le nombre du centre est le **total à faire avec l'ensemble des pétales** (pas un nombre par
  pétale), et **chaque valeur ne sert qu'une fois** (pas trois fois le dé 1). Modes décidés (réponses aux
  questions du 2/11) : **Guidé** (le jeu indique la valeur de chaque pétale, tirée au hasard), **Libre** (seul le
  total compte, pétales vides permis), **Tous les pétales** (le total, chaque pétale doit servir) ; nombres
  **jusqu'à 10, 20, 30, 40 et 50** ; les modes remplacent « Somme affichée / cachée ».
- **Fait (2/11/2026, nouvelles règles)** :
  - `FlowerMode` (Guidé, Libre, Tous les pétales) ; variantes : 5 boutons (« Jusqu'à 10 » à « Jusqu'à 50 ») et
    les 3 modes en bas (Guidé en premier), soit 15 variantes. Clés `FlowerUpTo30/40/50`, `FlowerGuided`,
    `FlowerFree`, `FlowerAllPetals`, `FlowerTotal` ; `FlowerSumShown` et `FlowerSumHidden` retirées.
  - Nombre du cœur : de 5 (Guidé, Tous les pétales : au moins 1 par pétale) ou de 1 (Libre) jusqu'au plus grand
    de la variante, jamais deux fois de suite le même. Mots de un à vingt (jusqu'à dix pour « Jusqu'à 10 »).
  - Guidé : le nombre est partagé au hasard (graine de la partie) entre les 5 pétales, au moins 1 chacun, chaque
    part étant une somme que le pétale peut faire avec des valeurs différentes, 4 au plus (l'argent ne peut pas
    faire 4, 9 ni 14 : 1, 2, 5, 10 une fois chacun). Au bout du pétale : « 1 / 4 » ; rouge s'il dépasse sa part,
    vert avec un son quand il la fait.
  - Libre et Tous les pétales : au bout du pétale, sa somme seule ; en Tous les pétales, un pétale vide est pâle
    (couleur éclaircie). Fleur gagnée : tous les pétales verts, son.
  - Partout : chaque valeur une seule fois (pâle dans sa carte tant qu'elle est posée, de nouveau choisissable
    une fois retirée) ; « Total : 12 / 17 » en bas, sous la fleur, rouge (et qui tremble) au-dessus du nombre,
    vert une fois gagné.
  - Une partie enregistrée sans variante se rejoue en Guidé, jusqu'à 20 (ses règles étaient autres).
  - Aide réécrite (français et anglais).
- **Vérifications (nouvelles règles)** : `FlowerOfNumbersGameTest` (15 tests : valeurs et nombre de chaque
  variante ; parts du mode guidé pour 15 graines et chaque variante, sommes possibles ; chaque valeur une fois puis
  retirée ; pétale plein et total rouge ; victoire en Guidé, en Libre avec le total seul, en Tous les pétales
  seulement sans pétale vide ; disposition sans chevauchement en 800 x 600 avec le total ; 15 variantes relues) ;
  captures `build/game-screenshots/essai3/flowerofnumbers/` (Guidé jusqu'à 20, Tous les pétales jusqu'à 50).

### Opinions (`Opinions`, code `opinions`) — 2/11/2026

**Étape 1 (état des lieux) faite le 2/11/2026.** Captures « avant » : `build/game-screenshots/avant/opinions/`
(1366 × 768, mode souris, français ; variantes Opinions et Oui/Non haut-bas). Pas d'essai avec le Tobii.

- **Ce qu'il fait / variantes** (lecture du code, 6 classes, 352 lignes, et captures) : une image est montrée en grand ;
  le joueur répond par une fixation sur un bouton, puis l'image suivante s'affiche. Après 10 réponses : animation de
  victoire, puis l'écran des statistiques (la partie s'arrête). 5 variantes : **Opinions** (3 boutons : visage
  content à gauche, visage qui lève les yeux en haut, visage rouge triste à droite) et **Oui/Non** dans 4
  dispositions (haut-bas, bas-haut, gauche-droite, droite-gauche ; coche verte et croix rouge). Rejouable (graine).
- **Défauts vus** :
  - D1. **La réponse n'est enregistrée nulle part** (fait, code) : les boutons font tous la même chose (image
    suivante, un « but atteint »). Ni le jeu ni les statistiques ne savent ce que le joueur a répondu.
  - D2. **Les images du jeu ne sont jamais montrées** (fait, code et captures) : le jeu lit le dossier de
    l'utilisateur `files/images/opinions` et, s'il est vide, les **images par défaut** (`data/common/default/images` :
    animaux OpenMoji). Les 4 photos d'aliments de `data/opinions/images` (bretzel, haricots verts, orange, pommes)
    ne sont lues par aucun code. Les images de l'utilisateur remplacent celles du jeu sans le dire (ancien dossier
    partagé `opinions`, aussi lu par Casse-Brique pour son fond).
  - D3. **Compte faux** (fait, code) : quand le tirage redonne l'image qui vient d'être montrée, la boucle du tirage
    compte une réponse de plus à chaque nouveau tirage ; une partie peut finir avant 10 réponses. Les mêmes images
    reviennent dans une partie (pas de tirage sans remise).
  - D4. **Boutons sur l'image** (captures) : en Opinions, le visage du haut cache le haut de l'image ; en Oui/Non
    haut-bas, la coche et la croix sont posées sur l'image (oreilles et menton de l'ours). Positions fixes en
    proportions de l'écran ; boutons de 140 px, ronds gris.
  - D5. Rien ne dit ce que veut dire chaque bouton (pas de texte « J'aime », « Oui »...) ; libellés des variantes
    mal écrits en anglais (« rigth ») et absents de la plupart des langues.
  - D6. Ancien style : fond noir, image étirée sur toute la hauteur, indicateur de fixation gris.
  - D7. `dispose` vide : les filtres du regard des boutons ne sont jamais retirés. `OpinionsGameStats` a une
    méthode `incrementNumberOfGoalsReached(int)` qui remplace le compte au lieu de l'augmenter (inutilisée) ; aucun
    but à atteindre n'est compté.
- **Images (licences)** : **à risque**. Les 4 photos d'aliments (2020, sans source ; `brezelle.jpg` porte l'auteur
  « Couleur » dans ses métadonnées, signature d'un photographe de banque d'images gratuite : hypothèse) ne servent
  pas. Les 5 boutons sont des visages brillants et des icônes de banque d'images (style Apple ou Emojipedia pour le
  visage content, hypothèse), sans source. Vignette du menu sans source.
- **Propositions** (à valider ✔ / refuser ✘ par le mainteneur ; elles dépendent des questions plus bas) :
  - Images
    - I1. **Séries d'images OpenMoji** (CC BY-SA 4.0), choisies par variante : par exemple Aliments, Animaux,
      Activités et jouets (une douzaine chacune). Les 4 photos d'aliments retirées.
    - I2. **Variante « Mes images »** (règle du 29/10 : `UserImagesVariant`, dossier `files/images/Opinions`, ligne
      dans les réglages, fenêtre d'erreur sans image) : photos de la famille, des activités de la semaine, etc. Le
      jeu ne lit plus l'ancien dossier `opinions`, qui reste lu par Casse-Brique jusqu'à sa revue.
    - I3. Boutons : visages OpenMoji (content, neutre, pas content) et coche / croix dessinées, chacun avec son mot
      (« J'aime », « Bof », « Je n'aime pas » ; « Oui », « Non »).
  - Graphisme
    - G1. L'image dans une carte au centre, entière, jamais cachée ; les boutons en grandes cartes autour, sans
      toucher l'image ; anneau de fixation de la couleur principale ; fond et police des jeux revus.
    - G2. Retour après la réponse : le bouton choisi s'entoure, petit son, puis l'image suivante glisse.
  - Gameplay
    - P1. Partie de 10 images **sans remise** (D3 corrigé) ; à la fin, **un récapitulatif** : les images de la
      partie avec la réponse donnée pour chacune (avant l'écran des statistiques).
    - P2. Variantes regroupées : les boutons = la série d'images (Aliments, Animaux, Activités, Mes images) ; en bas
      = la sorte de réponse (« J'aime / Bof / Je n'aime pas », « Oui / Non »).
  - Corrections
    - P3. D3 (compte), D7 (`dispose`, un but à atteindre par image).
- **Questions au mainteneur** (la règle d'abord, comme pour Flower Of Numbers) :
  1. **À quoi sert le jeu** ? Donner son avis (dire ce qu'on aime, pour la communication) ; s'entraîner à répondre
     oui / non ; ou les deux ? Pour « Oui / Non », quelle est la question (« Tu aimes ? », « C'est un animal ? »...) ?
  2. **Faut-il garder les réponses** ? Dans un fichier des résultats (nouveau fichier, par exemple `reponses.csv`,
     avec l'image, la réponse et son heure : un **ajout au format des résultats**, versionné, sans toucher aux
     fichiers existants), ou seulement dans le récapitulatif de fin (P1), ou pas du tout ?
  3. **Les 4 dispositions du oui / non** (haut-bas, bas-haut, gauche-droite, droite-gauche) servent-elles (par
     exemple à tester le regard dans chaque direction) ? Sinon : une seule disposition, oui à gauche et non à droite.
  4. **Séries d'images** : Aliments, Animaux, Activités et jouets, plus « Mes images » : d'accord, ou d'autres ?
  5. **Fin de partie** : 10 images puis récapitulatif et statistiques, ou sans fin (comme Memory), ou un nombre
     d'images au choix ?
- **Réponse du mainteneur (2/11/2026) : la règle du jeu.** Le jeu ne se lance qu'avec des **images données par
  l'utilisateur** ; elles sont montrées au centre **une par une**, et la personne choisit si elle **aime ou pas**
  l'image. Les réponses sont enregistrées : **un fichier de plus dans les statistiques**, avec le nom de l'image et le
  choix. (Les questions 3 à 5 tombent : plus de oui / non ni de séries d'images du jeu.)
- **Fait (2/11/2026)** :
  - Variante unique **Mes images** (`OpinionsGameVariant.MY_IMAGES`, `UserImagesVariant`, dossier
    `files/images/Opinions`) : ligne « Opinions » dans les réglages (Dossiers, « Images des jeux ») et fenêtre
    d'images du menu quand le dossier est vide, sans code de plus. Les anciennes valeurs (Opinions, 4 Oui/Non) restent
    dans l'énumération pour relire les parties enregistrées, mais ne sont plus proposées. Le jeu ne lit plus l'ancien
    dossier partagé `opinions` (encore lu par Casse-Brique pour son fond ; la fenêtre `CustomFileChooser` garde ses
    boutons « thumbs » qui ne servaient déjà à rien, à retirer avec ce dossier).
  - Déroulement : les images dans l'ordre de leurs noms, au centre dans une carte (entière, jamais cachée), le
    numéro au-dessus (« 3 / 12 ») ; à gauche « J'aime » (pouce levé vert), à droite « Je n'aime pas » (pouce baissé
    rouge), grandes cartes à icône (Material Symbols `thumb_up_fill1`, `thumb_down_fill1`, Apache-2.0, ajoutées à
    `data/icons`) avec l'anneau de fixation. La réponse s'entoure de sa couleur 0,7 s, puis l'image suivante ; une
    seule réponse par image. Après la dernière : « Bravo », puis les statistiques. Sans image : le message commun
    `NoUserImages`. Un but à atteindre par image, un but atteint par réponse.
  - **Nouveau fichier de résultats** `<heure>-opinions.csv` (`OpinionsAnswers`, format 1), à côté des autres fichiers
    de la partie et avec le même horodatage : UTF-8 avec BOM, « ; » (comme les résultats d'Eval), en-tête
    `image;choix`, une ligne par image répondue dans l'ordre (`aime` ou `n'aime pas`, en français quelle que soit la
    langue : format stable). **Impact** : un ajout ; aucun fichier existant n'est changé ; les parties d'avant n'ont
    pas ce fichier. Il est aussi écrit quand on quitte avant la fin (réponses données jusque-là).
  - Retirés : les 4 photos d'aliments (jamais montrées) et les 5 icônes de boutons de `data/opinions`. Traductions
    `OpinionsMyImages`, `OpinionsLike`, `OpinionsDislike`. Aide (`Opinions-fra.txt`, `-eng.txt`, avec une section
    « Les réponses »). Vignette (capture, 960 x 540, même nom `opinions.jpg`). Inventaire à jour.
- **Vérifications** : `OpinionsGameTest` (6 tests : images dans l'ordre des noms et réponses enregistrées dans
  l'ordre, fin après la dernière ; une réponse par image ; fichier des réponses, guillemets compris ; disposition sans
  recouvrir l'image ni l'engrenage ; sans image ; variante unique et anciennes valeurs relues) ; `GameHelpTest` avec
  `Opinions` ; **partie réelle** en vraie fenêtre (souris, 4 images de test, 4 réponses) : `...-opinions.csv` écrit
  avec les 4 choix, à côté des autres fichiers (`build/game-screenshots/essai1/opinions/`). Reste à faire par le
  mainteneur : jouer à la souris et au Tobii avec ses images.
- **Retour du mainteneur (2/11/2026)** : le message « il faut des images » doit être dans la **fenêtre des
  variantes**, et le jeu ne doit pas pouvoir se lancer sans image. **Fait** (pour tous les jeux revus à images de
  l'utilisateur : Opinions, Coloring, Memory) : quand la variante choisie joue les images de l'utilisateur et que son
  dossier est vide, `GameVariantDialog` montre au-dessus de « Commencer » le message `NoUserImages` (en rouge) et un
  bouton « Ajouter des images », qui ouvre la fenêtre des images par-dessus ; « Commencer » (et Entrée) reste grisé
  tant qu'il n'y a pas d'image, et se réactive à la fermeture de cette fenêtre s'il y en a. Les jeux pas encore
  revus (une variante lance le jeu tout de suite) gardent la fenêtre d'images d'avant. Test :
  `GameVariantDialogTest.shouldAskForImagesBeforeStartingAVariantPlayingWithThem`.
  - **Second retour (2/11/2026)** : le jeu se lançait encore sans image. Cause (fait) : avec **une seule variante**
    et une aide, le menu sautait la fenêtre des variantes et ouvrait l'aide, dont le bouton lançait le jeu sans
    rien vérifier. Corrigé : une variante unique qui joue les images de l'utilisateur ouvre aussi la fenêtre des
    variantes (`GameMenuController.showsTheVariants`, test
    `GameMenuControllerTest.shouldShowTheVariantsOfASingleVariantPlayingWithTheImagesOfTheUser`).

### Sprint Finish (`SprintFinish`, `SprintFinishMouse`, code `sprintFinish`) — 2/11/2026

**Étape 1 (état des lieux) faite le 2/11/2026.** Captures « avant » : `build/game-screenshots/avant/sprintfinish/`
(1366 × 768, mode souris, français ; niveaux 1, 6, 13 et 17 de « (Regard) », 4 et 11 de l'autre ; déroulé seconde
par seconde du niveau 1 dans les deux modes : `timeline/*-planche.png`). Pas d'essai avec le Tobii ni à deux.

- **Ce qu'il fait** (lecture du code : 10 classes, 2 053 lignes, écrites en 2023 ; et captures) : un chat doit
  atteindre sa gamelle sans se faire attraper par des chiens qui le poursuivent. Obstacles : murs noirs, portes
  marron ouvertes par un bouton rouge (fixation, avec un indicateur de progression ; les chiens ralentissent pendant
  la fixation), murs rouges qui vont et viennent (le toucher fait perdre). 17 niveaux de difficulté croissante.
  Attrapé : le niveau recommence aussitôt. Gamelle atteinte : « Bravo », niveau suivant ; l'écran des statistiques
  vient quand le numéro du niveau atteint un multiple de 6 (après les niveaux 5, 11 et 17). 3 s d'attente au début
  de chaque niveau, sans rien d'affiché.
- **Deux entrées au catalogue, deux façons de jouer** (c'est un **jeu à deux**, d'après le code) :
  - **« Sprint jusqu'à l'arrivée »** (`SprintFinish`) : **un joueur déplace le chat au clavier** (flèches) ;
    **l'autre aide avec le regard** : regarder un chien l'arrête, regarder un mur mobile l'arrête (il devient bleu),
    fixer un bouton ouvre ou referme ses portes.
  - **« Sprint jusqu'à l'arrivée (Regard) »** (`SprintFinishMouse`) : **le chat suit le regard** (ou la souris) ;
    **l'aide joue au clavier** : A arrête le chien le plus proche du chat, Z appuie sur le bouton le plus proche, E
    arrête le mur mobile le plus proche (tant que la touche est tenue).
  - Rien ne l'explique à l'écran (pas d'aide, pas de consigne, touches A / Z / E à deviner). Le nom de code
    « Mouse » désigne en fait le mode où le chat suit le **regard**.
- **Défauts vus** :
  - D1. **Niveaux faits pour un grand écran** (fait ; 1920 × 1080 probable, hypothèse) : positions en pixels écrites en dur
    (chien à x = 1100, bouton à « hauteur − 900 »...). En 1366 × 768, le **niveau 6 est impossible** : le bouton qui
    ouvre la cage de la gamelle est hors de l'écran (y = −132). Tailles fixes (chat et chiens 125 px).
  - D2. **Des chiens fantômes** (hypothèse forte, code et captures) : quand le chat est attrapé, le niveau est
    reconstruit aussitôt, mais les minuteries de l'ancien chat et des anciens chiens ne s'arrêtent pas (elles ne
    s'arrêtent qu'en voyant la fin du niveau, déjà remise à zéro). Les anciens chiens, invisibles, continuent de
    courir et peuvent « attraper » le nouveau chat : en mode Regard, le chat revient au départ alors qu'aucun chien
    visible ne le touche (déroulé du niveau 1). Leur nombre augmente à chaque échec : le jeu devient de plus en plus
    dur, puis injouable. Même chose pour les murs mobiles (animations jamais arrêtées) et pour les écouteurs du
    clavier et de la souris ajoutés sur la scène à chaque niveau, jamais retirés.
  - D3. **Échec sans retour** : le niveau recommence en un instant, sans dire pourquoi (ni son, ni image). En mode
    Regard, le chat repart vers le coin haut gauche tant que le regard (la souris) n'a pas bougé.
  - D4. Compte des statistiques : un but atteint par niveau réussi, **aucun but à atteindre** ; écran des
    statistiques à des moments sans lien avec le niveau choisi (niveau 4 choisi : statistiques après le niveau 5).
  - D5. Fenêtre des variantes : 17 boutons « 1 » à « 17 » et trois boutons ronds « Niveau 1-5 / 6-11 / 12-17 »
    (traduction française fausse : « Niveau 6-5 ») ; deux cartes au menu avec la même vignette.
  - D6. Graphisme ancien : murs et portes en rectangles unis (noir, marron, rouge / bleu), bouton rouge brillant,
    indicateur de progression gris de JavaFX, chat et chien en images détourées sur une prairie.
  - D7. Code : vitesse liée au nombre d'images par seconde (60 supposées), 3 s comptées en images ; ralentissement
    des chiens multiplié à chaque entrée du regard (regard et souris ensemble : deux fois).
- **Images (licences)** : **à risque**. Les 6 images (`background.png` prairie, `chat.png`, `chien.png`,
  `gamelle.png`, `pushButtonOff/On.png`) et la vignette sont de source inconnue (ajoutées en 2023 par l'auteur du
  jeu, sans source) ; le chat et le chien ressemblent à des illustrations de banques d'images (hypothèse). Aucun
  son.
- **Propositions** (à valider ✔ / refuser ✘ ; elles dépendent des questions plus bas) :
  - Images
    - I1. Chat, chien, gamelle, os ou croquettes : **OpenMoji** (CC BY-SA 4.0) ; prairie, murs (haies), portes
      (barrières en bois) et boutons **dessinés par script** (`outils/ressources/make_sprintfinish_images.py`) ; nouvelle
      vignette (capture).
  - Graphisme
    - G1. Plateau dessiné à l'échelle de l'écran (niveaux décrits sur une grille, pas en pixels) ; murs en haies,
      portes en barrières reliées à leur bouton par la même couleur ; mur mobile qui change d'aspect quand il est
      arrêté ; chien arrêté qui s'assoit (ou un « stop » au-dessus) ; anneau de fixation des jeux revus sur les
      boutons ; « Niveau 4 » affiché en haut ; compte à rebours 3-2-1 au début.
    - G2. Échec visible : le chien attrape le chat (petite animation, son), puis le niveau recommence.
  - Gameplay
    - P1. **Une seule carte** « Sprint Finish » au menu, la façon de jouer choisie en bas de la fenêtre des
      variantes (« Le chat suit le regard » / « Le chat au clavier ») ; les niveaux en boutons (groupes 1-5, 6-11,
      12-17 gardés ou non).
    - P2. Partie = le niveau choisi puis les suivants ; statistiques à la fin d'une série (par exemple 5 niveaux)
      ou quand on quitte ; un but à atteindre par niveau.
    - P3. Les touches de l'aide au clavier écrites à l'écran (A, Z, E, ou des touches plus simples : flèches pour le
      chat, barre d'espace...) et dans l'aide du jeu.
  - Corrections
    - P4. D2 (tout arrêter à la fin d'un niveau : minuteries, animations, écouteurs), D1 (niveaux à l'échelle,
      niveau 6 jouable), D4, D5 (traduction), D7 (vitesse en temps réel).
- **Questions au mainteneur** (la règle d'abord) :
  1. **À quoi sert le jeu, et à qui ?** Est-ce bien un jeu **à deux** (un au regard, un au clavier), par exemple un
     enfant et un adulte, ou un frère ou une sœur ? Faut-il aussi pouvoir y jouer **seul** au regard (chat au regard,
     chiens qui s'arrêtent tout seuls de temps en temps, ou sans aide) ?
  2. **Les deux façons de jouer** sont-elles à garder toutes les deux (chat au clavier + aide au regard ; chat au
     regard + aide au clavier) ? Une seule carte avec le choix en bas (P1) ?
  3. **Les touches de l'aide** : A / Z / E à garder, ou d'autres (une seule touche « stop » pour tout ce qui est
     proche, par exemple) ?
  4. **Les 17 niveaux** : à garder tels quels (refaits à l'échelle de l'écran), à réduire, ou à refaire ?
  5. **Fin de partie** : statistiques après combien de niveaux (5 ? le dernier niveau ? jamais, on quitte par
     l'engrenage) ?
- **Réponse du mainteneur (2/11/2026) : la règle.**
  - **À deux** : le joueur au regard arrête les chiens en les regardant (l'autre déplace le chat).
  - **Variante à un joueur** : le chat se déplace **au clavier ou au regard** ; les chiens sont **beaucoup plus
    lents** (s'amuser sans perdre trop souvent) ; les boutons s'activent quand **le chat passe dessus**.
  - **Touches** : Z / Q / S / D (clavier AZERTY) ou W / A / S / D (QWERTY), avec une option dans les réglages pour
    choisir son clavier.
  - **Niveaux** : garder les 17, ou les générer au hasard (avis demandé).
  - **Fin de partie** : variantes Facile / Normal / Difficile = gagner après 5 / 10 / 15 cartes.
- **Avis donné et validé (2/11/2026, « ok pour tout, fais comme tu proposes »)** : à deux, seulement « chat au clavier
  + aide au regard » (l'ancien mode « chat au regard + aide au clavier A / Z / E » disparaît) ; les flèches, Z Q S D
  et W A S D marchent toutes, **sans réglage** (elles ne se gênent pas) ; cartes **tirées au hasard à partir de
  modèles** ; une seule carte au menu.
- **Fait (2/11/2026)** :
  - **Une seule entrée** `SprintFinish` (`SprintFinishMouse` retiré du catalogue : 70 entrées). Variantes
    `GroupedGameVariant` : Facile (5 cartes), Normal (10), Difficile (15) en boutons ; en bas, « Seul : le chat suit
    le regard », « Seul : le chat au clavier », « À deux » (`SprintMode`, `SprintDifficulty`). Une ancienne variante
    (numéro de niveau) se joue seul au regard, en Normal. Le jeu n'est pas dans la liste du rejeu : pas de
    correspondance à garder pour les anciennes parties.
  - **Cartes au hasard** (`SprintMapGenerator`, `SprintMap`) : grille de 16 × 9 cases à l'échelle de l'écran (plus de
    pixels écrits en dur : D1 corrigé). Modèles dans l'ordre de la partie, repris des 17 niveaux : prairie avec des
    buissons, haie avec un passage, haie avec une barrière ouverte par un bouton (les chiens attendent derrière),
    gamelle dans un enclos fermé par une barrière (avec une haie à passage en plus une fois sur deux), rondins qui
    montent et descendent (1 ou 2). Chiens : 1 puis 2 dans la seconde moitié, 3 dans le dernier tiers du Difficile ;
    jamais près du chat (7 pas au moins), de la gamelle ni sous le compteur. Chaque carte est vérifiée jouable
    (boutons atteignables barrières fermées, gamelle atteignable une fois ouvertes) ; tirage rejouable (graine).
  - **Une seule boucle de jeu**, en temps réel (cases par seconde), arrêtée à chaque fin de carte ; écouteurs du
    clavier et du regard retirés à chaque carte et à la fin : **plus de chiens fantômes** (D2), vérifié par un test.
    Rien ne bouge pendant que le menu de l'engrenage est ouvert.
  - Chiens : ils prennent le plus court chemin autour des haies et des barrières fermées (ils attendent derrière une
    barrière), s'arrêtent devant un rondin ; seuls, beaucoup plus lents (0,7 case/s contre 1,6 à deux). À deux, un
    chien regardé s'arrête (cercle rouge, grisé) ; un rondin regardé s'arrête (gris) ; un bouton s'ouvre par une
    fixation (anneau de la couleur principale). Seul, le bouton s'ouvre quand le chat passe dessus. Une barrière
    ouverte le reste.
  - Chat au regard : il va vers le point regardé (il attend le premier regard, au lieu de partir dans le coin) et
    glisse le long d'une haie. Chat au clavier : vitesse constante, 3,2 cases/s.
  - Retours : compte à rebours 3-2-1 (son), « Carte 3 / 10 » en haut ; attrapé : le chat tremble (son), la même carte
    recommence ; gamelle : le chat saute (son), carte suivante ; après la dernière : « Bravo », puis les statistiques.
    Un but à atteindre par carte, un but atteint par carte gagnée (D4).
  - Images (`make_sprintfinish_images.py`) et sons (`make_sprintfinish_sounds.py`) ; les 6 anciennes images
    retirées ; classes `Cat`, `Interrupteur`, `MovingWall`, `SprintFinishMouse*` retirées. Branches propres à Sprint
    Finish retirées de `GameVariantDialog` ; traduction « Niveau 6-5 » corrigée (« Niveau 6-11 », encore utilisée par
    Rush Hour). Aide (`SprintFinish-fra.txt`, `-eng.txt`), vignette (capture d'une carte avec enclos, 960 × 540),
    crédits (`outils/ressources/README.txt`, licence affichée), inventaire.
- **Vérifications** : `SprintFinishTest` (8 tests : cartes jouables sur 150 tirages pour chaque difficulté, modèles et
  nombre de chiens ; chat aux flèches, Z Q S D et W A S D, clavier écouté puis plus à la fin ; chat au regard ; même
  carte après avoir été attrapé, sans les chiens d'avant ; les 5 cartes du Facile puis la fin ; bouton ouvert par le
  chat seul et pas à deux ; chien regardé arrêté ; variantes) ; `GameHelpTest` avec `SprintFinish` ; captures en vraie
  fenêtre des deux modes (`build/game-screenshots/essai1/sprintfinish/`) et de chaque modèle de carte. Pas d'essai au
  Tobii ni à deux : à faire par le mainteneur.
- **Retour du mainteneur (2/11/2026)** : « c'est nickel », mais les chiens sont un peu raides : qu'ils puissent aller
  **en diagonale**. **Fait** : un chien court tout droit vers le chat quand rien ne le gêne ; sinon il suit le plus
  court chemin, diagonales comprises (jamais à travers le coin d'une haie), en filant vers la case la plus lointaine
  qu'il voit encore : il contourne les haies en souplesse. Test
  `SprintFinishTest.shouldRunDiagonallyToTheCat` ; vérifié en vraie fenêtre (`build/game-screenshots/essai2/`).

### Bubbles (`ColoredBubbles`, `PortraitBubbles`, code `bubbles`) — 2/11/2026

**Étape 1 (état des lieux) faite le 2/11/2026.** Captures « avant » : `build/game-screenshots/avant/bubbles/`
(1366 × 768, mode souris, français ; Bulles colorées vers le haut et vers la gauche sans fond, Bulles portraits
fixes ; déroulé seconde par seconde, pointeur au centre ; planches `*-planche.png`). Pas d'essai avec le Tobii.

- **Ce qu'il fait** (lecture du code : 10 classes, 682 lignes ; et captures) : 10 bulles traversent l'écran dans le
  sens de la variante, ou restent immobiles ; une bulle **éclate dès que le regard (ou la souris) entre dedans** (pas
  de fixation), en petits morceaux avec un « plop », et repart d'un bord. Avec le fond activé dans les réglages,
  une image sous-marine (tirée parmi 3) est cachée sous 36 pavés noirs (6 × 6) : chaque bulle éclatée en enlève un.
  **Le jeu ne finit jamais** (on quitte par l'engrenage) ; rien ne se passe quand l'image est toute découverte.
- **Deux entrées au catalogue** : **Bulles colorées** (`ColoredBubbles` : couleurs tirées au hasard) et **Bulles
  portraits** (`PortraitBubbles` : les images du dossier partagé `portraits` de l'utilisateur, sinon les 19 animaux
  par défaut). Mêmes 5 variantes : du bas vers le haut, du haut vers le bas, de gauche à droite, de droite à gauche,
  « fixe » (immobiles : une bulle regardée grossit pendant la durée de fixation puis éclate ; toutes changent de
  place toutes les 15 s).
- **Défauts vus** :
  - D1. **Couleurs au hasard, souvent sombres** (fait, captures) : sur le fond noir, des bulles presque noires ou
    vert sombre ne se voient pas.
  - D2. **Aucun but ni fin** : un seul but à atteindre compté pour toute la partie, un but atteint par bulle ;
    l'image découverte n'apporte rien (pas de « Bravo »).
  - D3. **Bulles portraits incohérentes** (captures) : les images à fond transparent (OpenMoji) flottent sans bulle,
    les autres sont sur un disque blanc ; rien ne montre que ce sont des bulles. Elles lisent l'ancien dossier
    partagé `portraits` (règle du 29/10 : à remplacer par une variante « Mes images » propre au jeu).
  - D4. **Rejeu** (fait, code) : le constructeur d'une partie rejouée ne crée pas la liste des pavés : avec le fond
    activé, le rejeu planterait (hypothèse forte, non essayée ; le jeu n'est pas dans la liste du rejeu).
  - D5. Variante « fixe » : la bulle ne grossit qu'avec la souris (le regard passe par l'indicateur de JavaFX), et
    écrit « fixe » en minuscule ; 15 s fixes divisées par la vitesse d'animation.
  - D6. Fin de partie mal rangée : `dispose` vide l'écran mais laisse tourner les animations (attente des bulles
    fixes relancée sans fin) ; chaque bulle relance les limiteurs et `gameContext.start()` (10 fois).
  - D7. Graphisme ancien : disques plats, fond noir, pavés noirs ; en thème clair, l'image n'est qu'à 10 %
    d'opacité.
- **Images et sons (licences)** : **à risque**. Les 3 fonds sous-marins sont de source inconnue (l'un porte
  l'autrice « Koshkina L », illustratrice de banques d'images) ; les 2 vignettes du menu aussi. Les 2 sons viennent
  de SoundBible (`Blop-Mark_DiAngelo`, `Large-Bubble`) : licence non notée (sur SoundBible, selon le son :
  domaine public, CC BY 3.0 ou droits réservés ; hypothèse à vérifier, plus simple de les refaire).
- **Propositions** (à valider ✔ / refuser ✘ ; elles dépendent des questions plus bas) :
  - Images et sons
    - I1. **Fonds sous-marins dessinés par script** (3 : récif, épave, algues), libres ; vignettes refaites
      (captures).
    - I2. **Vraies bulles** dessinées par le jeu : bulle de savon translucide avec un reflet, couleurs vives tirées
      dans une palette (plus de couleurs sombres) ; dans les bulles à images, l'image ronde dans la bulle.
    - I3. « Plop » refait par script (2 ou 3 sons proches, tirés au hasard).
  - Graphisme
    - G1. L'image cachée sous des pavés en verre dépoli (on devine l'image) plutôt que noirs, avec un compte
      « 12 / 36 » en haut ; éclatement en gouttes de la couleur de la bulle.
  - Gameplay
    - P1. **Une seule carte « Bulles »** : en bas de la fenêtre des variantes, le contenu (Couleurs, Animaux
      OpenMoji, **Mes images** : dossier `files/images/Bubbles`, ligne dans les réglages, comme Opinions) ; en
      boutons, le sens (monte, descend, vers la droite, vers la gauche, immobiles).
    - P2. **Une fin** : l'image toute découverte (36 bulles éclatées), « Bravo », puis une nouvelle image ; ou les
      statistiques (au choix du mainteneur).
    - P3. Option « Éclater dès qu'on regarde » / « Éclater après une fixation » (anneau), pour le niveau de la
      personne.
  - Corrections
    - P4. D4 (rejeu), D5 (le regard fait grossir la bulle fixe comme la souris), D6 (tout arrêter à la fin), un but
      à atteindre par bulle à éclater.
- **Questions au mainteneur** (la règle d'abord) :
  1. **À quoi sert le jeu ?** Découverte libre (cause-effet : je regarde, ça éclate) sans fin, ou avec un but
     (découvrir l'image cachée, puis « Bravo ») ?
  2. **Une seule carte** avec le contenu en variante (couleurs, animaux, mes images), ou garder deux cartes ?
  3. **Éclater** : dès que le regard entre dans la bulle (comme maintenant), après une fixation, ou les deux au
     choix ?
  4. **L'image cachée** : la garder ? Toujours visible derrière (sans pavés), ou découverte morceau par morceau ? Et
     une fois découverte : nouvelle image, ou statistiques ?
  5. **Nombre et vitesse des bulles** : 10, à la vitesse d'animation des réglages, ou des variantes (lent, normal,
     rapide ; peu ou beaucoup de bulles) ?
- **Réponse du mainteneur (2/11/2026)** : **une seule carte** ; **découvrir l'image, puis une nouvelle image** ;
  éclater **dès le regard ou après une fixation, au choix**. (Question 5 sans réponse : 10 bulles gardées, à la vitesse
  d'animation des réglages.)
- **Fait (2/11/2026)** :
  - **Une seule entrée** `Bubbles` (« Bulles ») : `ColoredBubbles` et `PortraitBubbles` retirés du catalogue (69
    entrées). Variantes `GroupedGameVariant` : le sens en boutons (monte, descend, vers la droite, vers la gauche,
    immobiles) ; en bas, la façon d'éclater (`BubblesBurst` : dès qu'on les regarde, après une fixation avec
    l'anneau) et le contenu (`BubblesContent` : Couleurs, Animaux marins, **Mes images** : dossier
    `files/images/Bubbles`, ligne dans les réglages et message dans la fenêtre des variantes sans image). Une
    ancienne variante (un sens seulement) se joue en couleurs, éclatement immédiat. Le jeu ne lit plus le dossier
    partagé `portraits`.
  - **L'image à découvrir** : toujours là (plus besoin du fond des réglages), sous 36 vitres dépolies jointives (on
    la devine) ; chaque bulle éclatée en enlève une au hasard (fondu), « 12 / 36 » en haut. Les 36 enlevées :
    carillon, « Bravo », puis une nouvelle image (paysages dessinés, ou les images de l'utilisateur, dans un ordre
    tiré au hasard) ; pendant « Bravo », une bulle éclate sans compter. Un but à atteindre par vitre, un but atteint
    par bulle éclatée.
  - **Vraies bulles** : film de savon translucide, reflet, couleurs vives d'une palette (plus de couleurs sombres) ;
    animal entier ou photo de l'utilisateur ronde à l'intérieur. Éclatement : gouttes de la couleur de la bulle,
    3 « plop » tirés au hasard. Une seule boucle de jeu en temps réel ; les bulles ondulent un peu ; immobiles, elles
    flottent, changent de place toutes les 15 s, jamais l'une sur l'autre, ni sous l'engrenage ni sous le compte.
    Pause pendant le menu de l'engrenage ; tout est arrêté à la fin (D6). Le regard et la souris font la même chose
    (D5) ; plus de plantage au rejeu (D4 : plus de liste de pavés à part).
  - Images (`make_bubbles_images.py`) et sons (`make_bubbles_sounds.py`) ; les 3 anciens fonds, les 2 sons
    SoundBible et la vignette `bubble.png` retirés ; une vignette refaite (`bubblecolor.png`, capture, 960 × 540).
    Traductions (nom « Bulles », contenus, façons d'éclater ; « fixe » devient « immobiles ») ; aide
    (`Bubbles-fra.txt`, `-eng.txt`) ; crédits ; inventaire. Les clés `ColoredBubbles` et `PortraitBubbles` sont
    retirées (les autres langues n'ont plus le nom traduit : seulement français et anglais).
- **Vérifications** : `BubblesGameTest` (5 tests : chaque bulle enlève une vitre, l'image trouvée puis une nouvelle,
  rien compté pendant « Bravo » ; éclatement immédiat ou après fixation ; sens des bulles et retour ; « Mes images »
  cachées, sinon les paysages ; variantes et ancienne variante) ; `GameHelpTest` avec `Bubbles` ; captures en vraie
  fenêtre (`build/game-screenshots/essai1/bubbles/`). Pas d'essai au Tobii : à faire par le mainteneur.

### Egg Game (`EggGame`, `PersonalizeEggGame`, code `egg`) — 2/11/2026

**Étape 1 (état des lieux) faite le 2/11/2026.** Captures « avant » : `build/game-screenshots/avant/egg/` (1366 × 768,
mode souris, français ; Jeu de l'œuf en 3 étapes, Jeu de l'œuf personnalisé en 4 étapes « Image rétrécie » ; le
pointeur entre dans l'œuf, y reste 2,7 s, sort, revient ; planches `*-planche.png`). Pas d'essai avec le Tobii.

- **Ce qu'il fait** (lecture du code : 8 classes, 521 lignes ; et captures) : **un seul œuf** au milieu ; chaque
  fixation sur lui (durée des réglages, indicateur de JavaFX jaune qui finit par une coche « Terminé ») le fêle un peu
  plus (« crac »), en 2 à 5 étapes selon la variante ; à la dernière, il s'ouvre et montre l'image cachée (son), puis
  « Bravo » et **l'écran des statistiques : la partie s'arrête après un seul œuf**. Il faut sortir de l'œuf et y
  revenir pour chaque étape. Variante « Image rétrécie » : l'œuf rapetisse à chaque étape.
- **Deux entrées au catalogue** : **Jeu de l'œuf** (un poussin sort, photo) et **Jeu de l'œuf personnalisé** (une
  image du dossier partagé `blocs` de l'utilisateur, sinon un des animaux par défaut). Fenêtre des variantes : 8
  boutons « 2 » à « 5 » et deux boutons ronds « Classique » / « Image rétrécie ». Les deux jeux sont dans la liste du
  rejeu.
- **Défauts vus** :
  - D1. **Une seule image par partie, puis les statistiques** : très court (moins de 15 s).
  - D2. **Photos sur fond blanc** dans un écran noir : l'œuf est un rectangle blanc ; l'image personnalisée aussi
    (un crabe OpenMoji sur un carré blanc).
  - D3. Indicateur de fixation de JavaFX (camembert jaune, coche, mot « Terminé » minuscule) posé sur l'œuf.
  - D4. Le jeu personnalisé lit l'ancien dossier partagé `blocs` (règle du 29/10 : à remplacer par une variante « Mes
    images ») ; le tirage de l'image n'est pas rejouable (graine ignorée).
  - D5. Taille liée à la scène entière (moitié de sa hauteur), pas à la zone de jeu ; « Image rétrécie » : l'œuf finit
    petit (0,9 par étape).
  - D6. Le texte de la fenêtre (« Choose number of steps... ») n'est traduit qu'en anglais, biélorusse et chinois.
- **Images et sons (licences)** : **à risque**. Les 3 photos (œuf, œuf fêlé, poussin) portent l'autrice « FRIEDMANN
  Chloe » dans leurs métadonnées, sans licence ; les 2 sons (`1.mp3`, `2.mp3`) sont de source inconnue ; vignette
  sans source.
- **Propositions** (à valider ✔ / refuser ✘ ; elles dépendent des questions plus bas) :
  - Images et sons
    - I1. **Œuf dessiné** par le jeu ou par script, avec des fêlures qui s'agrandissent à chaque étape, puis la
      coquille qui s'ouvre en deux ; sur un fond doux (nid de paille, prairie), plus de rectangle blanc.
    - I2. **Ce qui sort de l'œuf** : des animaux qui naissent vraiment d'un œuf, en OpenMoji (poussin, caneton,
      tortue, crocodile, serpent, dinosaure, manchot...), ou les images de l'utilisateur (« Mes images », dossier
      `files/images/EggGame`).
    - I3. Sons faits par script : fêlure (« crac ») à chaque étape, éclosion joyeuse à la fin.
  - Graphisme
    - G1. Anneau de fixation de la couleur principale autour de l'œuf (comme les jeux revus) ; l'œuf qui tremble un
      peu à chaque fêlure ; l'animal qui sort avec un petit saut.
  - Gameplay
    - P1. **Une seule carte « Jeu de l'œuf »** : le nombre d'étapes en boutons (2 à 5), en bas ce qui sort (animaux
      ou mes images) et peut-être le mode « rétrécit ».
    - P2. **Une série d'œufs** (par exemple 5, un animal différent chacun), puis « Bravo » et les statistiques ; ou
      sans fin.
    - P3. Option : rester sur l'œuf le fêle étape après étape (pas besoin de sortir et revenir), plus facile.
  - Corrections
    - P4. D4 (rejeu de l'image), D5 (taille de la zone de jeu), D6 (traductions).
- **Questions au mainteneur** (la règle d'abord) :
  1. **Combien d'œufs par partie ?** Un seul puis les statistiques (comme maintenant), une série (combien ?), ou
     sans fin (un nouvel œuf après chaque éclosion, on quitte par l'engrenage) ?
  2. **Une seule carte** avec « Animaux » / « Mes images » en variante ?
  3. **Fêler l'œuf** : il faut sortir et revenir à chaque étape (comme maintenant), ou rester dessus suffit (une
     fêlure à chaque durée de fixation) ?
  4. **Le mode « Image rétrécie »** sert-il (quel but) ? Le garder ?
  5. **Ce qui sort** : des animaux qui naissent d'un œuf (poussin, tortue, crocodile...) vous conviennent-ils ?
- **Réponse du mainteneur (2/11/2026)** : **une seule carte** ; **sans fin** ; **rester sur l'œuf suffit** ; le mode
  « Image rétrécie » n'est **pas gardé** ; d'accord pour les animaux qui naissent d'un œuf.
- **Fait (2/11/2026)** :
  - **Une seule entrée** `EggGame` (« Jeu de l'œuf ») : `PersonalizeEggGame` retiré du catalogue (68 entrées).
    Variantes `GroupedGameVariant` : 2, 3, 4 ou 5 étapes en boutons ; en bas, « Animaux » ou **« Mes images »**
    (dossier `files/images/EggGame`, ligne dans les réglages, message dans la fenêtre des variantes sans image). Une
    ancienne variante (étapes et « Classique » ou « Image rétrécie ») garde son nombre d'étapes, avec les animaux.
    **Rejeu** : une partie enregistrée du jeu personnalisé est rejouée avec « Mes images » et son nombre d'étapes
    (`ReplayingGameFromJson.formerGame`) ; le jeu ne lit plus le dossier partagé `blocs`.
  - **Déroulement** : l'œuf dessiné par le jeu (forme d'œuf, dégradé crème, taches) dans un nid de paille, le bord
    avant du nid devant lui. Regarder l'œuf : l'anneau de la couleur principale en fait le tour ; à la fin, une
    fêlure de plus (la ligne en zigzag grandit depuis le milieu, avec de petites branches), « crac », l'œuf tremble ;
    **rester dessus relance la fixation** sans regarder ailleurs ; quitter l'œuf arrête l'anneau. À la dernière
    étape : l'œuf se coupe le long de sa fêlure, le haut s'envole en tournant, l'animal (ou l'image de
    l'utilisateur, dans un cadre rond) monte et sautille, son d'éclosion ; « Éclos : 3 » en haut ; 3,2 s après, un
    nouvel œuf, **sans fin** (plus d'écran des statistiques après un œuf). Ce qui sort vient dans un ordre tiré au
    hasard, rejouable. Un but à atteindre par étape, un but atteint par fixation réussie.
  - Taille liée à la zone de jeu (D5) ; traductions des variantes ; les clés `PersonalizeEggGame`, `ImageShrink`
    et « Choose number of steps » retirées ; branches propres à l'œuf retirées de `GameVariantDialog`.
  - Images (`make_egg_images.py` : prairie avec nid, bord avant du nid, 14 animaux OpenMoji : poussin, canard,
    tortue, crocodile, serpent, deux dinosaures, manchot, lézard, oiseau, chouette, perroquet, cygne, flamant) et sons
    (`make_egg_sounds.py` : fêlure, éclosion) ; les 3 photos et les 2 sons retirés ; vignette refaite (capture,
    960 × 540) ; aide (`EggGame-fra.txt`, `-eng.txt`) ; crédits ; inventaire.
- **Vérifications** : `EggGameTest` (4 tests : éclosion après le nombre d'étapes puis nouvel œuf, sans statistiques ;
  rester sur l'œuf le fait éclore, le quitter tout de suite ne le fêle pas ; « Mes images », sinon les animaux ;
  variantes et ancienne variante) ; `ReplayingGameFromJsonTest` (ancien jeu personnalisé) ; `GameHelpTest` avec
  `EggGame` ; captures en vraie fenêtre (`build/game-screenshots/essai1/egg/`, `essai2/egg/`). Pas d'essai au Tobii :
  à faire par le mainteneur.
- **Retour du mainteneur (2/11/2026)** : le jeu marche bien ; seul point, il fallait écrire « œuf » dans la barre
  de recherche du menu pour le trouver (« oeuf » ne le trouvait pas). **Fait** pour tous les jeux : la recherche ne
  tient plus compte des majuscules, des accents, de « œ » / « æ » (écrits « oe » / « ae ») ni de l'apostrophe
  courbe (`HomeMenuScreen.searchable`, test `HomeMenuSearchTest`).

### Shoot The Biboules et Shoot The Robots (`ShootTheBiboules`, `ShootTheRobots`, code `shooter`) — 2/11/2026

**Étape 1 (état des lieux) faite le 2/11/2026.** Captures « avant » : `build/game-screenshots/avant/shooter/`
(1366 × 768, mode souris, français ; déroulé seconde par seconde, pointeur fixe à droite du centre ; planches
`biboules-planche.png`, `robots-planche.png`). Pas d'essai avec le Tobii.

- **Ce qu'ils font** (lecture du code : 7 classes, 893 lignes, un seul jeu `ShooterGame` pour les deux ; et
  captures) : une cage (Biboules) ou une soucoupe (robots) se promène en haut de l'écran ; des cibles en sortent une
  à une (5 à la fois), changent de couleur (bleu, vert, jaune, orange, rouge) et grossissent jusqu'à 10 fois en
  4 à 7 s en filant vers un bord. Une cible **est touchée dès que le regard (ou la souris) entre dedans** (pas de
  fixation) : éclair, bruit, la baguette (Biboules, dans une salle de classe) ou le canon (robots, dans une rue)
  tourne vers elle, +1 au score. **Pas de fin, pas de variante** (le jeu démarre directement depuis le menu).
- **Défauts vus** :
  - D1. **Score faux de 1** (fait, code) : le texte affiche la valeur d'avant le tir (`score++`) : le premier tir
    laisse « Score:0 ».
  - D2. **Score illisible pour les robots** (captures) : seul « Score: » se lit sur le panneau jaune ; le nombre,
    blanc, ne se voit pas. Pour les Biboules, la **date du jour** est écrite au tableau au-dessus du score (sans
    raison) ; police « AR BLANCA » (absente sous Windows et Linux).
  - D3. **Cibles énormes** : une cible grossit jusqu'à 10 fois sa taille ; près des bords, des Biboules géantes
    coupées cachent une partie de l'écran (captures).
  - D4. Positions bricolées (fractions comme 8,9/29,7 de la largeur) ; la cage passe parfois sous le tableau ou la
    soucoupe sort de l'écran en haut.
  - D5. Le déplacement de la cage utilise un `java.util.Timer` (règle du projet : `PauseTransition`) ; le rejeu ne
    relance pas les limiteurs (deux constructeurs différents) ; écouteurs de redimensionnement jamais retirés.
  - D6. Pas de durée de fixation ni de vitesse (la vitesse d'animation des réglages joue sur les cibles, mais pas
    sur la cage).
- **Images et sons (licences)** : 20 dessins de 2018 (salle de classe, rue, cage, soucoupe, Biboules de 5 couleurs,
  robots de 5 couleurs, éclair, bras et baguette, canon), ajoutés par l'auteur du jeu sans source : **probablement
  faits pour le jeu** (la Biboule est la mascotte du projet) ; 6 sons de tir (`hand_sound1-3.mp3`, deux jeux) de
  source inconnue ; deux musiques d'OpenGameArt (« Talking Cute Chiptune », « DST Tower Defense Theme »), licence à
  vérifier (hypothèse : CC BY ou CC0).
- **Propositions** (à valider ✔ / refuser ✘ ; elles dépendent des questions plus bas) :
  - Images et sons
    - I1. Garder les Biboules et les robots (dessins du projet, à faire confirmer) ; redessiner les deux décors en
      plus simple et plus doux (classe, rue) ou les remplacer par des décors dessinés par script ; sons de tir
      refaits par script.
  - Graphisme
    - G1. Score dans une étiquette (pastille) en haut, lisible, sans date ; taille des cibles limitée (3 fois au
      plus) ; anneau de fixation si un mode avec fixation est choisi.
  - Gameplay
    - P1. **Une seule carte « Tir »** avec le décor en variante (Biboules dans la classe, robots dans la rue), ou
      garder deux cartes.
    - P2. **Variantes** : vitesse (lent, normal, rapide) et nombre de cibles à la fois ; tir dès qu'on regarde ou
      après une fixation (comme Bubbles).
    - P3. **Une fin** (par exemple 20 cibles touchées : « Bravo » puis les statistiques) ou sans fin.
  - Corrections
    - P4. D1 (score), D4 (positions), D5 (`PauseTransition`, rejeu), D6.
- **Questions au mainteneur** (la règle d'abord) :
  1. **Une seule carte** avec le décor en variante, ou garder Biboules et robots séparés ?
  2. **Fin de partie** : sans fin (comme maintenant), ou un nombre de cibles à toucher (combien ?), ou une durée ?
  3. **Tirer** : dès que le regard entre dans la cible (comme maintenant), après une fixation, ou les deux au choix ?
  4. **Vitesse et nombre de cibles** : des variantes (lent / normal / rapide) ?
  5. **Les dessins** (Biboules, robots, décors) : les garder tels quels, les retoucher, ou les refaire ?
- **Réponse du mainteneur (2/11/2026)** : **une seule carte** ; tirer **dès le regard ou après une fixation, au
  choix** ; **fin de partie au choix** : sans fin, 50 ou 100 cibles, 1 ou 3 minutes. **Dessins** : avis demandé ;
  avis donné et validé (« fais comme tu proposes ») : garder les Biboules et les robots (dessins versés au projet en
  2018 par un contributeur, sous la licence du projet ; hypothèse : faits par lui, à faire confirmer par l'auteur si
  possible), refaire les deux décors par script (plus détaillés, plus à risque) et les sons ; garder la musique si sa
  licence est libre. (Vitesse : sans réponse, celle des réglages.)
- **Fait (2/11/2026)** :
  - **Une seule entrée** `Shooter` (« Tir ») : `ShootTheBiboules` et `ShootTheRobots` retirés du catalogue (67
    entrées). Variantes `GroupedGameVariant` : la fin en boutons (`ShooterEnd` : sans fin, 50 cibles, 100 cibles,
    1 minute, 3 minutes) ; en bas, la façon de tirer (`ShooterShot`) et le décor (`ShooterTheme` : les Biboules dans
    la classe, les robots au-dessus de la rue). Statistiques gardées sous leurs noms d'avant (`biboule`, `robot`).
    Les deux jeux n'étaient pas dans la liste du rejeu.
  - **Déroulement** : une seule boucle en temps réel (plus de `java.util.Timer`), à la vitesse d'animation des
    réglages, arrêtée pendant le menu de l'engrenage (le temps aussi). La cage (ou la soucoupe) va et vient en haut
    en ondulant ; 5 cibles en sortent tour à tour vers un point de l'écran (ni sous le score, ni sous la baguette),
    changent de couleur et grossissent **2,6 fois au plus** (10 fois avant, D3) ; non touchée, une cible s'efface et
    ressort. Touchée : éclair, petit saut, son, +1 ; la baguette (ou le canon) se tourne vers elle. En mode fixation,
    l'anneau de la couleur principale fait le tour de la cible et **la cible s'arrête pendant la fixation** (sinon
    impossible à fixer : 0 point en 24 s à l'essai). **Score juste** (D1) dans une pastille en haut à droite
    (« Score : 12 / 50 »), **temps restant** en haut à gauche (variantes en minutes) ; plus de date (D2). Fin :
    « Bravo » puis les statistiques. Un but à atteindre par cible sortie, un but atteint par cible touchée.
  - Décors (`make_shooter_images.py` : salle de classe, rue) et sons (`make_shooter_sounds.py` : baguette magique,
    laser) refaits ; les 2 anciens décors, les 6 sons et la vignette des robots retirés ; vignette refaite (capture,
    960 × 540). **Musiques** : « Talking Cute (Chiptune) » (Pro Sensory, Alex McCulloch) et « Tower Defense Theme »
    (DST) sont sous **CC0** (vérifié sur leurs pages OpenGameArt) ; une seule carte, donc une seule musique : la
    première, créditée dans la licence affichée. Traductions, aide (`Shooter-fra.txt`, `-eng.txt`), crédits,
    inventaire (les 18 dessins gardés notés « libre probable, auteur à confirmer »).
- **Vérifications** : `ShooterGameTest` (6 tests : fin à 50 cibles et pas avant ; sans fin après 120 ; fin après
  1 minute, le temps comptant avec le jeu ; tir immédiat ou après fixation, la cible arrêtée pendant la fixation ;
  cibles qui sortent et grossissent, tout retiré à la fin ; variantes) ; `GameHelpTest` avec `Shooter` ; captures
  en vraie fenêtre (`build/game-screenshots/essai1/shooter/`). Pas d'essai au Tobii : à faire par le mainteneur.
- **Second avis du mainteneur (2/11/2026)** : pour être tout à fait sûr, **refaire nous-mêmes les dessins**, comme pour
  les autres jeux ; mais **la Biboule est un dessin du laboratoire, sa mascotte** : gardée. **Fait** : robots (5
  couleurs : tête, antenne, yeux et bouche de la couleur), soucoupe volante, cage dorée, éclairs (pâle pour les
  Biboules, rouge pour les robots), bras et baguette magique (étincelle au tir), canon (flamme au tir), dessinés par
  `make_shooter_images.py` aux mêmes proportions que les anciens ; les 5 Biboules gardées. Inventaire : tout « libre ».
- **Biboule modernisée (3/11/2026, choix du mainteneur)** : version A de la planche du 2/11 (ombres douces, contour
  fin de la couleur du corps, joues roses), avec **la bouche d'origine** (deux petits sourires qui se rejoignent en
  pointe, sur une lèvre ronde de la couleur d'origine : verte sur la bleue, saumon sur la verte, rose sur la jaune,
  rose-violet sur l'orange, violette sur la rouge) et **les ailes d'origine** (feuille ovale, contour bleu foncé,
  nervure centrale et nervures latérales). Dessinée par `make_shooter_images.py` (`biboule`), en 500 × 400 au lieu de
  335 × 250 : le jeu garde les proportions dans un cadre de 1,25 × la taille, le rapport exact du nouveau format.
  **Dans le Tir seulement** pour l'instant (décision du mainteneur) ; les autres jeux gardent la Biboule d'origine.
  Planche : `build/game-screenshots/propositions/biboule-A2.png`. Originales : `outils/ressources/biboule-originale/`.

### Survive Against Robots (`SurviveAgainstRobots`, `SurviveAgainstRobotsMouse`, code `surviveAgainstRobots`) — 3/11/2026

- **État des lieux (3/11/2026)** : deux entrées (clavier ; regard ou souris), 6 variantes chacune (Facile, Normal,
  Difficile ; tir « auto » ou non). Le joueur, une Biboule sans ailes, se déplace parmi des robots (1 au départ, un de
  plus tous les 40 points, 3 au plus) ; au clavier il tirait dans le sens de la marche, seulement en bougeant ; au
  regard, vers le point regardé ; en « auto », vers le robot le plus proche. **Une seule vie**. Score : 1 point toutes
  les 3 s et 6 par robot (la boucle comptait 6 au lieu de 5). Bonus 1 fois sur 6 : tir rapide, bouclier, ralenti
  (pas pour les robots arrivés ensuite). Défauts : temps compté en images (60 par seconde), jeu pas arrêté par
  l'engrenage, départ toujours en (500, 500), placement des robots par appel récursif sans fin possible, touches tenues
  ensemble mal gérées (← et → : lâcher → arrêtait le joueur), `setOnKeyReleased` de la scène remplacé, score en Arial
  gris, pas d'aide. Images : 12 dessins de source inconnue (2023).
- **Règle du mainteneur (3/11/2026)** : **une seule carte** ; **3 vies** ; fins **sans fin, 1 ou 3 minutes, 20 ou 50
  robots** ; joueur : **la nouvelle Biboule du Tir** ; robots : **ceux du Tir** (uniformité) ; décor retravaillé
  comme les autres jeux : des 3 propositions (planche `build/game-screenshots/propositions/survive-decors.png` : ciel,
  jardin, cour de l'école), **les 3 gardées, une tirée au hasard à chaque partie**. Propositions validées : regard ou
  clavier × tir automatique ou vers le regard (ou vers l'avant), Facile / Normal / Difficile (2, 3, 4 robots au plus ;
  aucun, 1 sur 5, 1 sur 3 qui tirent : les rouges), un robot de plus tous les 5 détruits, score = robots détruits,
  bonus gardés et redessinés, **cœur** ajouté (une vie de plus).
- **Fait** :
  - **Une seule entrée** `SurviveAgainstRobots` (catalogue : 66 entrées) : `SurviveAgainstRobotsMouse` et les deux
    anciennes énumérations retirées ; les anciennes variantes enregistrées (classe retirée) se lisent comme aucune
    variante : niveau Normal, regard, tir automatique, sans fin. Statistiques sous le même nom (`SurviveAgainstRobots`).
    Les cas particuliers de `GameVariantDialog` retirés ; fenêtre des variantes des jeux revus (boutons : la fin ; en
    bas : le niveau, puis la façon de jouer), 60 variantes (`SurviveLevel`, `SurviveControl`, `SurviveEnd`).
  - **Le jeu réécrit** (`SurviveAgainstRobots`, classes internes `Robot`, `Shot`, `Bonus`) : une seule boucle en temps
    réel, à la vitesse d'animation des réglages, arrêtée pendant le menu de l'engrenage (le temps aussi) ; tailles et
    vitesses en hauteur d'écran ; départ au centre ; place d'un robot : la plus éloignée de 20 essais (plus de boucle
    sans fin) ; un robot arrive en 0,6 s (inoffensif et pas visé pendant ce temps). Clavier : flèches, ZQSD, WASD,
    touches tenues ensemble gérées (filtres ajoutés à la scène, retirés à la fin). Regard (ou souris) : la Biboule va
    vers le point regardé ; en « tir vers le regard », **une fois arrivée elle tire vers l'avant** (sinon, le regard
    sur elle, elle ne tirait plus : trouvé à l'essai en vraie fenêtre, 0 robot en 16 s).
  - **3 vies** (cœurs en haut à gauche) : touchée par un robot ou une boule rouge, un cœur de moins et 2 s de
    clignotement sans rien qui touche ; les 3 perdues : éclair, « Perdu ! » (carte des jeux), 2 s, les statistiques.
    Fin atteinte : « Bravo » puis les statistiques. Pastilles : « Robots : 12 / 20 » en haut à droite, le temps au
    milieu ; bonus en cours sous les cœurs, avec leurs secondes.
  - **Bonus** (1 fois sur 6 par robot détruit, 8 s au sol, clignotant les 3 dernières) : éclair (tirs 2 fois plus
    rapides), bouclier (bulle de la couleur principale), escargot (robots et leurs boules ralentis, y compris ceux qui
    arrivent), 8 s ; cœur (une vie, proposé seulement si une vie manque).
  - Images : `make_survive_images.py` (ciel, jardin, cour ; 4 bonus) ; Biboule, robots, éclairs et sons du Tir
    (`data/shooter`) ; les 12 anciens dessins retirés ; vignette composée par le même script (ciel, Biboule, robots,
    tirs, éclair, bonus). Traductions (anciennes clés retirées), aide (`SurviveAgainstRobots-fra.txt`, `-eng.txt`),
    crédits, inventaire.
- **Vérifications** : `SurviveAgainstRobotsTest` (12 tests : 3 vies et clignotement ; contact d'un robot ; tir
  automatique compté ; fin à 20 robots ; fin à 1 minute et pas sans fin après 120 s ; robots selon le niveau, aucun
  tireur en Facile ; boules d'un robot rouge ; bonus cœur, bouclier, bonus qui s'en va ; clavier et regard, tir une
  fois arrivée ; décor au hasard parmi 3 ; variantes ; tout retiré à la fin) ; `GameHelpTest` avec le jeu. Captures en
  vraie fenêtre (souris) : `build/game-screenshots/essai1/survive/` et `essai2/survive/` (jardin et cour tirés ; le ciel
  pas sorti en 9 parties, tirage vérifié à part : chaque décor un tiers du temps sur 100 000 graines comme celles de
  l'horloge). `build` complet : 707 tests, 0 échec ; `allGamesTest -PallGamesOnly=SurviveAgainstRobots -PallGamesRepeat=3` réussi. Pas d'essai au clavier en vraie fenêtre ni au Tobii : à faire par le mainteneur.
- **Remarques du mainteneur sur la fenêtre des variantes (3/11/2026, avant son essai)** : dans l'aide, dire ce que
  fait chaque niveau ; **retirer le choix regard / clavier**, ne garder que **tir automatique** et **tir vers
  l'avant** ; le jeu s'adapte au réglage des entrées (souris, Tobii, les deux), car un utilisateur en souris seule qui
  choisissait le regard sans y faire attention était coincé. **Fait** : `SurviveControl` remplacé par `SurviveShot`
  (automatique, vers l'avant : dans le sens où va la Biboule, ou est allée en dernier), 30 variantes ; **le clavier
  retiré** ; la Biboule suit la souris et le regard sans rien lire du réglage : avec la souris seule aucun regard
  n'arrive, avec le Tobii seul la zone de jeu arrête la souris (`GameContextFactory.applyInputMode`), avec les deux
  elle suit le dernier qui a bougé. Aide : une ligne par niveau (robots à la fois, robots qui tirent) et par tir, et
  le rôle du réglage des entrées. Tests mis à jour (souris par un vrai `MouseEvent`, tir vers l'avant dans le sens
  du dernier déplacement).
- **Essai du mainteneur (3/11/2026)** : tout est bon ; commité et poussé.

### Space Game (`SpaceGame`, code `space`) — 3/11/2026

- **État des lieux (3/11/2026)** : une carte, Facile / Normal / Difficile, qui ne changeaient que la vitesse des
  lasers du joueur (0,5 s, 2 s, 4 s pour traverser l'écran). Fusée en bas qui suit le regard ou la souris (règle 2
  déjà suivie), tir tout seul ; 10 extraterrestres qui vont et viennent et tirent au hasard (1 chance sur 1 500 par
  image) ; un boss de 125 points de vie au 24ᵉ extraterrestre ; score 1 par extraterrestre, 125 par boss ; **une
  seule vie**, puis score, meilleur score (`space-game/highscore.dat`) et bouton pour rejouer, jamais l'écran des
  statistiques. Défauts : revisionnage cassé (extraterrestres lus dans `space/biboule`, qui n'existe pas) ; à chaque
  image, de nouveaux écouteurs de collision pour chaque paire laser–extraterrestre, jamais retirés (risque de
  ralentissement, non mesuré) ; tirs comptés en images ; pas de pause à l'engrenage ; pas d'aide. Images : 12 de
  source inconnue (les lasers portent les noms de fichiers de Kenney, CC0 : hypothèse non vérifiée), vignette qui
  ressemble à une photo du commerce.
- **Règle du mainteneur (3/11/2026)** : comme Survivre contre des robots : **3 vies**, fins sans fin, 1 ou 3 minutes,
  20 ou 50 extraterrestres ; **le boss arrive à la fin du temps ou au nombre d'extraterrestres, et le battre fait
  gagner** ; sans fin, pas de boss ; **boss de 15, 30 ou 50 points de vie** selon le niveau ; tout redessiner ;
  d'accord pour retirer les niveaux par la vitesse des lasers. Planche `build/game-screenshots/propositions/
  space-propositions.png` : **fond A (nuit douce) choisi** (pas le pastel) ; dessins, niveaux (4, 6, 8
  extraterrestres ; un tir toutes les 6, 4, 2,5 s environ) et retrait du meilleur score validés.
- **Fait** : le jeu réécrit (`SpaceGame`, classes internes `Alien`, `Boss`, `Shot` ; `Alien`, `Boss` et
  `SpaceGameVariant` retirés) : une seule boucle en temps réel, vitesse d'animation des réglages, arrêtée pendant le
  menu de l'engrenage ; collisions calculées à chaque pas (plus d'écouteurs) ; revisionnage réparé (même graine). La
  fusée va en bas vers le regard ou la souris ; lasers toutes les 0,45 s, même vitesse à tous les niveaux. Un
  extraterrestre arrive en 0,6 s (ni touché ni tireur pendant ce temps). Le boss : les autres extraterrestres
  s'effacent, il descend en 1,5 s (ni touché pendant ce temps), va et vient, lâche 3 boules toutes les 1,3 s, jauge
  de vie au-dessus de lui ; battu : éclair, « Bravo », statistiques. 3 cœurs, 2 s de clignotement ; « Perdu ! ».
  Pastilles « Extraterrestres : 12 / 20 », le temps au milieu, puis « Le boss ! ». Statistiques : un but à atteindre
  par extraterrestre venu et pour le boss, un but atteint par extraterrestre détruit et pour le boss (le nom
  `space-game` gardé ; avant, les buts atteints valaient le score). **Le meilleur score n'est plus lu ni écrit** :
  les fichiers `highscore.dat` déjà écrits restent sur le disque, sans servir. Variantes : `GroupedGameVariant`
  (`SpaceLevel`, `SpaceEnd`), 15 ; une ancienne variante se joue en Normal, sans fin. Images : `make_space_images.py`
  (nuit, fusée, 5 soucoupes, boss ; vignette composée) ; éclair et sons du Tir ; les 12 anciennes retirées.
  Traductions, aide (une ligne par niveau : extraterrestres à la fois, tirs, vie du boss), crédits, inventaire.
- **Vérifications** : `SpaceGameTest` (8 tests : 3 vies et clignotement ; laser qui détruit ; boss après 20
  extraterrestres à chaque niveau, de 15, 30, 50 points de vie, pas touché en arrivant, battu : « Bravo » ; boss
  après 1 minute, aucun sans fin ; extraterrestres du niveau ; souris, fusée en bas ; variantes ; tout retiré à la
  fin) ; `GameHelpTest` avec le jeu ; capture en vraie fenêtre (souris) `build/game-screenshots/essai1/space/` ; `build` : 716 tests, 0 échec ; `allGamesTest -PallGamesOnly=SpaceGame -PallGamesRepeat=3` réussi.
- **Essai du mainteneur (3/11/2026)** : tout est bon. **Nom français** demandé : « La bataille de l'espace » (colonne `fra` de `SpaceGame` ; les autres langues gardent leur nom).

### Défendre le château (`TowerDefense`, code `TowerDefense`) — 3/11/2026

- **État des lieux (3/11/2026)** : une carte, 2 variantes (Carte 1, Carte 2), pas de niveau. Les ennemis suivent la
  route jusqu'au château, 10 vies ; vagues envoyées par une fixation sur un bouton (5 puis 10 ennemis, +25 % de vie
  toutes les 2 vagues, gros ennemis toutes les 5, rapides toutes les 10) ; 4 tours (simple, double, missiles, canon :
  25 ou 50 pièces, 50 au départ), revente ; blizzard (5 s, toutes les 30 s). Défauts : **la partie perdue montrait
  l'animation de victoire**, pas d'autre fin ni d'écran des statistiques, aucun but compté ; revisionnage impossible
  (statistiques enregistrées absentes) ; textes en dur en français (« Pas assez d'argent », « Dégâts », « Portée »,
  « Vitesse ») ; prix affichés écrits à part ; argent « 20.0 » ; police « Agency FB » (Windows) ; déplacements
  comptés en images, blizzard à l'horloge ; pas de pause à l'engrenage ; un missile qui explosait sans toucher
  restait ; traduction du bouton inversée (« Send next wave » en français) ; « château » sans accent dans le nom.
  Règle 2 déjà suivie. Images : 23 de source inconnue (tours et ennemis proches du pack de Kenney, CC0 : hypothèse ;
  icônes proches de Flaticon : risque). La tour canon a les mêmes valeurs que la tour simple (seule l'image change).
- **Règle du mainteneur (3/11/2026)** : fin « Perdu ! » à la dernière vie, victoire au choix sans fin, 10 ou 20 vagues
  (« Bravo ») ; **les vagues restent à la demande** (que l'utilisateur ne soit pas submergé et joue à sa façon), avec
  **une variante « vagues automatiques »** ; niveaux Facile / Normal / Difficile ; **le contenu gardé** (4 tours,
  revente, blizzard : le cœur du jeu) ; tout redessiner. La carte est tirée au hasard (les variantes n'ont que trois
  réglages, pris par la fin, le niveau et les vagues).
- **Fait** : variantes `GroupedGameVariant` (`TowerDefenseWaves`, `TowerDefenseLevel`, `TowerDefenseEnd`), 18 ; une
  ancienne variante (carte) se joue à la demande, en Normal, sans fin. Niveaux : 100 pièces et 15 vies, +15 % de vie
  toutes les 2 vagues ; 50 et 10, +25 % ; 40 et 5, +40 %. Vagues automatiques : 10 s après la fin de la précédente,
  « Prochaine vague dans 7 s » en haut, le bouton l'envoie plus tôt. Le jeu tourne par pas de 1/60 s de temps de jeu
  (les valeurs d'avant gardées), à la vitesse d'animation des réglages, arrêté pendant l'engrenage, blizzard compris
  (sa neige dessinée par le jeu, son délai en temps de jeu). « Perdu ! » puis statistiques ; victoire : « Bravo » puis
  statistiques ; un but à atteindre par ennemi envoyé, un but atteint par ennemi détruit ; revisionnage réparé
  (statistiques enregistrées, graine). Textes traduits, prix lus dans les tours (pastilles), argent en entier, polices
  des jeux, cercle de choix aux couleurs des menus, missiles retirés après leur explosion. Traductions : bouton
  remis à l'endroit, « château » accentué, clés `Map1`, `Map2` retirées. Images : `make_towerdefense_images.py`
  (22 ; vignette `TowerDefense.png` composée) ; les 23 anciennes retirées ; les 3 sons de source inconnue remplacés (voir plus bas ; sons
  non inventoriés). Aide (une ligne par niveau et par façon d'envoyer les vagues ; les tours verte et bleue décrites
  comme identiques).
- **Vérifications** : `TowerDefenseTest` (8 tests : perdu sans « Bravo » ; gagné après 10 vagues ; vagues à la demande
  jamais seules, automatiques après 10 s et après la fin de la précédente, bouton plus tôt ; argent et vies du niveau ;
  construire, manquer d'argent, revendre ; blizzard qui fige 5 s et attend son délai ; les deux cartes au hasard ;
  variantes et statistiques du revisionnage) ; `GameHelpTest` avec le jeu ; capture en vraie fenêtre (souris, vagues
  automatiques) `build/game-screenshots/essai1/towerdefense/` : compte à rebours trop petit, corrigé. SpotBugs : division entière signalée (vie des vagues), écrite de façon explicite. `build` : 725 tests, 0 échec ; `allGamesTest -PallGamesOnly=TowerDefense -PallGamesRepeat=3` réussi.
- **Retours du mainteneur (3/11/2026, avant son essai)** : donner un rôle à part à la tour bleue ; question sur les
  sons de source inconnue (réponse : pas grave tout de suite, mais un risque d'atteinte au droit d'auteur si un son
  n'est pas libre, comme pour les images ; la GPL ne couvre que ce que le projet a le droit de distribuer). **Fait** :
  **la tour bleue est un canon** (`CanonTower` : un tir toutes les 1,5 s au lieu de 0,67 s, 18 dégâts au lieu de 5,
  portée 4 au lieu de 3, boulet gros, foncé et plus lent, 35 pièces) ; **les 3 sons remplacés** par 4 sons faits par
  script (`outils/ressources/make_towerdefense_sounds.py` : construction, construction de la tour double, tir, coup de
  canon) ; aide mise à jour (le rôle et le prix de chaque tour) ; test `shouldGiveTheCannonARoleOfItsOwn`.
  **À faire plus tard** (recommandation) : un inventaire des sons de tous les jeux, comme celui des images.
- **Retours du mainteneur (3/11/2026, à l'essai)** : l'indicateur de progression était l'ancien (le cercle jaune qui se
  remplit), il préfère **l'anneau** des jeux revus ; sur les emplacements tout à droite, **le magasin et le texte
  d'information sortaient de l'écran** ; en jeu, **on ne savait pas ce que font les tours**. **Fait** : l'anneau de
  Coloriage devient un composant commun (`net.gazeplay.components.FixationRing`, dans `gazeplay-games-commons` ;
  Coloriage l'utilise, sans changement) ; dans Défendre le château, toutes les fixations passent par lui (bouton des
  vagues, flocon, emplacements, tours du magasin, revente : `fixate`), plus aucun `ProgressIndicator`. Le magasin est
  décalé pour rester entier dans l'écran (son centre gardé à 2,5 cases des bords), sa zone de sortie aussi. **Une fiche
  à côté du magasin** (à droite, ou à gauche près du bord droit, toujours dans l'écran) dit ce que fait la tour
  regardée : son nom, son rôle, ses dégâts, sa portée, un tir toutes les combien de secondes, son prix ; sur une tour
  construite, la même fiche et ce que rend la revente. Les messages (« Pas assez d'argent ») restent dans l'écran.
  Aide mise à jour. Test `shouldKeepTheShopAndItsCardInsideTheScreenAndSayWhatTheTowersDo` (il a trouvé la zone de
  sortie qui dépassait d'une demi-case) ; capture en vraie fenêtre (souris, emplacement le plus à droite)
  `build/game-screenshots/essai2/towerdefense/` : anneau, magasin entier, fiche, construction, revente.
- **Retour du mainteneur (3/11/2026, à l'essai, souris)** : le magasin s'ouvrait, mais **se refermait dès que la souris
  bougeait dedans** : impossible de choisir une tour. Cause : le magasin se fermait quand la souris « sortait » de sa
  zone invisible, et JavaFX compte comme une sortie le passage sur une tour posée par-dessus (le regard, lui, teste
  la forme de chaque nœud à part : pas touché). Mes tests et ma première capture avaient la souris immobile.
  **Fait** : le magasin ne se ferme que si la souris est vraiment hors de sa zone (y compris en sortant par une tour) ;
  test `shouldKeepTheShopOpenWhileTheMouseMovesOverItsTowers` ; capture en vraie fenêtre avec une souris qui bouge
  (`build/game-screenshots/essai3/towerdefense/`, `m2-p00` à `p04`) : magasin ouvert pendant le passage d'une tour à
  l'autre, fiche qui suit, tour construite. `build` : 728 tests, 0 échec.
- **Retour du mainteneur (3/11/2026, à l'essai, Tobii)** : choix des emplacements parfait, mais **la fixation d'une tour
  du magasin s'arrêtait en moins d'une seconde** ; et **l'icône de revente ne correspondait pas à l'action**. Cause du
  premier : la zone de fixation de l'emplacement (2 cases autour de lui) reste sous le magasin et recouvre le bas des
  icônes ; le regard est testé sur chaque nœud à part, et la sortie du regard de cette zone (il bouge un peu) arrêtait
  l'anneau, celui de la tour compris (la souris, elle, ne voit pas cette zone, cachée par le magasin). **Fait** : seul
  le nœud dont la fixation tourne arrête l'anneau (`ringOwner`) ; test
  `shouldKeepTheFixationOfATowerWhenTheGazeLeavesThePlaceUnderTheShop`. Icône de revente redessinée : une tour, une
  flèche, des pièces (la tour devient des pièces).
- **Retour du mainteneur (3/11/2026)** : Tobii parfait maintenant ; nouvelle icône de revente bien mieux, mais **elle
  doit montrer la tour vendue** (pas toujours la verte), pour ne pas perdre l'utilisateur. **Fait** : une icône par
  tour (`sellBasic.png`, `sellDouble.png`, `sellMissile.png`, `sellCanon.png`, dessinées par le même script ;
  `sellTower.png` retiré), le magasin montre celle de la tour de l'emplacement ; test
  `shouldShowTheTowerSoldOnItsSellPicture`.
  Puis (remarque du mainteneur) : les pièces paraissaient plus bas que la tour et la flèche ; le corps de la tour, la flèche et le milieu de la pile de pièces alignés sur une même ligne.
- **Essai du mainteneur (3/11/2026)** : tout est bon (souris et Tobii) ; commité et poussé.
- **Régression trouvée par la CI (3/11/2026, run 41638608554, job `all-games`)** : **le jeu des Bouteilles (`Bottle`)
  ne démarrait plus** depuis `e56673de2` (La bataille de l'espace) : il chargeait le bouton « rejouer » dans
  `data/space/menu/restart.png`, retiré avec les images de ce jeu (« Invalid URL or resource not found » dans
  `BottleGame`). Mes `allGamesTest` du jour ne lançaient que le jeu revu ; la recherche des usages ne cherchait que
  le chemin complet, que Bottle construit en deux morceaux. **Fait** : Bottle prend la même image (même empreinte
  SHA-256) dans `data/biboulejump/menu/restart.png` ; recherche refaite sur les noms de dossiers et de fichiers de
  toutes les ressources retirées le 3/11 : aucun autre usage ; `allGamesTest` complet : 66 entrées, 0 échec.
  **Leçon** : après avoir retiré des ressources, lancer `allGamesTest` en entier, pas seulement le jeu revu.

### Biboule Jump (`BibJump`, code `biboulejump`) — 4/11/2026

- **État des lieux (lecture du code)** : la Biboule rebondit de nuage en nuage et suit le regard de côté ; une chute finit
  la partie (score, record, bouton pour rejouer) ; 2 variantes, avec ou sans nuages mobiles. Défauts : physique en pixels
  fixes (un saut monte 53 % d'un écran 1080p, 27 % d'un écran 4K, pour des nuages jusqu'à 45 % l'un de l'autre, donc
  inaccessibles en 4K) ; le jeu continue derrière l'engrenage ; score arrondi à chaque image ; « Nouveau record ! » à
  égalité, même à 0 ; Biboule déformée, nuage à moitié hors de l'écran à droite, tremplin minuscule ; nuages mobiles jamais
  arrêtés ; durée comptée deux fois ; ni aide ni test ; images et sons de source inconnue.
- **Règle du mainteneur (4/11/2026, recommandations validées)** : 3 vies ; après une chute, elle repart sur un nouveau
  nuage et garde ses points ; sans fin, 1 ou 3 minutes ; Facile / Normal / Difficile (nuages de 1/5, 1/7, 1/9 de la largeur ;
  écart maximal 30, 40, 45 % de la hauteur ; 0, 1 sur 4, 1 sur 2 nuages mobiles) ; la Biboule modernisée du Tir ; **record
  retiré** ; pas de « Mes images » (le jeu n'en lisait pas).
- **Fait** : le jeu réécrit (`BibouleJump`, classe interne `Cloud` ; `Platform`, `MovingPlatform`, `BibouleJumpVariant`
  et `HighScores`, plus utilisé, retirés), une boucle en temps réel, tout en parts de l'écran, vitesse d'animation des
  réglages, arrêt pendant l'engrenage, aucune animation qui survit au jeu. Attente de 3 s avant le premier saut, de 1,5 s après
  une chute (temps arrêté). Après une chute tous les nuages sont refaits, pour qu'un chemin existe toujours. 1 point par
  centième de hauteur gagné. Pas de fixation dans ce jeu, donc pas d'anneau : le bouton pour rejouer a laissé la place à
  l'écran des statistiques. Les fichiers `highscores.dat` déjà écrits restent sur le disque, sans servir. Clés
  `Highscore`, `New highscore!`, `With moving platforms` et `Without moving platforms` retirées. Les 5 anciennes Biboules du
  dossier et `restart.png` restent pour le Jeu de l'oie et les Bouteilles, qui les lisent.
- **Vérifications** : `BibouleJumpTest` (21 tests, dont un joueur simulé qui monte sans tomber à tous les niveaux, en
  1366 × 768, 1080p et 4K) ; captures sans fenêtre ; `build` complet : **809 tests, 0 échec** ; `allGamesTest` complet : 66
  entrées, 0 échec (après la livraison de la musique du Tir, voir ci-dessous). **Essayé et validé par le mainteneur le
  4/11/2026.**
- **Trouvé pendant `allGamesTest` (4/11/2026)** : le Tir télécharge sa musique sur opengameart.org
  (`ShooterGameSpecSource`, `backgroundMusicUrl`), avec une attente de 10 s. Le serveur n'a pas répondu à temps (`Read timed out`, cause exacte inconnue), ce qui est journalisé
  en erreur par `BackgroundMusicManager`, et le test a échoué ; le jeu, lui, n'a pas été arrêté. Une fois la musique en cache,
  plus de téléchargement. **Décision du mainteneur (4/11/2026)** : musique livrée avec le jeu
  (`data/shooter/music/TalkingCuteChiptune.mp3`, CC0 d'après sa page OpenGameArt), plus aucun accès au réseau.

### Jeu de la taupe (`WhacAMole`, code `moles`) — 4/11/2026

- **État des lieux (lecture du code)** : 10 trous ; une Biboule ou une image sort, une fixation la tape. Ni fin, ni
  niveaux, ni pénalité, pas de taupe. Défauts : cible dehors 2 à 4,5 s pour une fixation de 2 s par défaut (impossible à
  partir de 4,5 s) ; une cible de plus toutes les 0,5 s, jusqu'à 10 à la fois ; rien d'arrêté pendant l'engrenage (buts
  comptés quand même) ; minuterie `java.util.Timer` jamais arrêtée à la fin ; images déformées ; fixation qui survit à
  la cible ; regard ignoré pendant la sortie ; vitesse d'animation partielle ; « Score: » non traduit ; ancien
  indicateur ; repli silencieux sur les images par défaut ; ni aide ni test ; images et sons de source inconnue.
- **Règle du mainteneur (4/11/2026, recommandations validées)** : voir le tableau ci-dessus. Pas de vies ni de pénalité.
- **Fait** : le jeu réécrit (`Moles`, classe interne `Hole` ; `MolesChar` et `MolesGameVariant` retirés), une boucle en
  temps réel, vitesse d'animation des réglages, arrêtée pendant l'engrenage. La zone qui reçoit le regard et la souris
  ne bouge pas : elle couvre le trou et la place de la cible, un regard déjà là compte dès que la cible apparaît. Fixation
  lue à chaque pas, sortie de moins de 0,3 s tolérée comme dans Ninja ; une fixation en cours n'est pas coupée par la fin du
  temps dehors. Le dernier trou utilisé est exclu du tirage suivant. `info-game.csv` et les zones d'intérêt
  (`TargetAOI`) gardés. Clé `UserP` retirée (seul ce jeu la lisait), `Biboule` gardée (Puzzle).
- **Retour du mainteneur (souris)** : zone trop grande, depuis un trou du haut on sélectionnait celui du bas. **Fait** :
  la zone suit ce qui est dessiné (largeur et hauteur de la cible, arrêt au bord avant du trou) et les rangées sont
  légèrement décalées ; un test vérifie que les zones de deux trous ne se touchent jamais, pour les taupes, les Biboules et
  « Mes images ».
- **Vérifications** : `MolesTest` (17 tests) ; captures sans fenêtre (taupes, Biboules) ; `build` complet : **789 tests,
  0 échec** ; `allGamesTest` complet réussi. **Essayé et validé par le mainteneur le 4/11/2026.**

### Ninja (`Ninja`, code `ninja`) — 4/11/2026

- **État des lieux (4/11/2026, lecture du code)** : une cible ronde avec une image bouge ; une fixation la coupe en 10
  petites boules ; elle revient environ 2,1 s plus tard. Ni fin, ni score, ni pénalité. 10 variantes : 5 trajectoires ×
  Statique ou Dynamique. Défauts : **« Dynamique » ne pouvait pas accélérer avec la fixation par défaut de 2 s** (il fallait
  toucher en 1 s, chaque touche comptait comme lente, la cible ralentissait jusqu'à 12 s par trajet) ; Horizontal
  Dynamique prenait X pour la hauteur (cible hors de l'écran) ; Hasard Dynamique changeait de vitesse à chaque point de
  passage, et par paliers ; moitié de la cible hors de l'écran à droite et en bas ; fixation perdue si elle commençait
  pendant la disparition ; animation de coupe non arrêtée à la fin. Images de l'utilisateur en silence, ancien
  indicateur, pas d'aide, pas de test ; son de 2017 de source inconnue, vignette montrant une lame absente du jeu.
- **Règle du mainteneur (4/11/2026, recommandations validées)** : un seul fruit à suivre des yeux, coupé en deux ; pas
  de vies ni de pénalité ; couper dès qu'on touche ou après une fixation ; sans fin, 20 ou 50 ; trajectoire et vitesse
  séparées ; **thème des fruits** ; variante « Mes images » ; **la durée de fixation est celle des réglages**, changée
  aussi par l'engrenage (quatrième règle, pour tous les jeux).
- **Fait** : le jeu réécrit (`Ninja`, `Target` retiré) : une boucle en temps réel, vitesse d'animation des réglages,
  arrêtée pendant l'engrenage. Fruit (ou image en rond) gardé dans l'écran. Vitesses (`NinjaSpeed`) : hauteur d'écran en
  5, 3 ou 2 s, à vitesse constante. Adaptative : part de 3 s, tous les 3 fruits plus rapide s'ils sont coupés en moins de
  1 s, plus lente s'ils prennent plus de 3 s, **sans compter la fixation**, entre 8 et 1,5 s ; un niveau par fruit dans la
  courbe des statistiques. Fixation comptée par le jeu, durée lue à chaque pas ; **une sortie de moins de 0,3 s n'arrête
  que l'anneau** (ajout à essayer au Tobii : le fruit bouge et l'oculomètre tremble) ; un regard déjà là quand le fruit
  apparaît compte. Après la coupe : lame claire, deux moitiés qui s'écartent et tombent, nouveau fruit 0,6 s plus tard.
  `FixationRing` gagne `show` et `setProgress`. **`GroupedGameVariant` accepte d'autres rangées de boutons radio**
  (`extras`, forme écrite inchangée pour les autres jeux), la fenêtre des variantes les affiche et reste plus petite que
  l'écran. Traductions (les 5 clés « Dynamic » retirées, les trajectoires gardent les leurs), aide, vignette (capture),
  inventaire, crédits. `info-game.csv` inchangé. **Pas de ressemblance voulue avec Fruit Ninja** : pas de lancers, de
  bombes, de combos, de fond en bois ni d'éclaboussures.
- **Vérifications** : `NinjaTest` (16 tests) ; `GameHelpTest`, `GameVariantDialogTest` (rangées supplémentaires) ;
  captures du jeu sans fenêtre (fruit, anneau, coupe), vues et bonnes ; `build` complet : **771 tests, 0 échec** ;
  `allGamesTest` : **66 entrées, 0 échec** (4/11/2026). **Essayé et validé par le mainteneur le 4/11/2026.**

### Casse-brique (`CasseBrique`, code `cassebrique`) — 3/11/2026

- **État des lieux (3/11/2026)** : une carte, 4 variantes (Bloc, « Space Invader », Arc-en-ciel, Sourire : le dessin
  des briques). La raquette (40 % de la largeur) suit le regard ou la souris en bas ; la balle part après 5 s ; une
  brique touchée disparaît ; tout cassé : « Bravo ». Balle tombée : revient sur la raquette, **sans vie ni défaite**.
  Fond : une image au hasard de l'ancien dossier partagé `opinions` (noir sans image). Défauts : **la boucle de 15 ms
  ne s'arrêtait jamais, même après la victoire, qu'elle relançait toutes les 15 ms** (« Bravo » et statistiques
  répétés) ; balle de 8 pixels par pas sur tous les écrans ; pas de pause à l'engrenage ; raquette qui sortait de
  l'écran ; collisions approximatives (traversées, plusieurs briques d'un coup) ; briques grises incassables prévues
  mais jamais utilisées ; aucun but à atteindre compté ; écouteurs sur toute la scène jamais retirés ; pas d'aide ;
  couleurs pures et criardes. Règle 2 déjà suivie ; règle 3 sans objet (pas de fixation). **Risque** : la variante
  « Space Invader » reprenait le nom et le personnage d'un jeu existant (marque déposée).
- **Règle du mainteneur (3/11/2026)** : **3 vies** ; gagné quand toutes les briques sont cassées ; Facile / Normal /
  Difficile (raquette, vitesse, briques à toucher deux fois) ; **les 4 dessins gardés** (« Space Invader » renommé et
  redessiné) ; **fond doux dessiné, et une variante « Mes images »** où l'image de l'utilisateur se découvre derrière
  les briques ; briques arrondies aux couleurs douces, éclat quand elles cassent.
- **Fait** : le jeu réécrit (`CasseBrique`, classe interne `Brick`) : une boucle en temps réel, vitesse d'animation
  des réglages, arrêtée pendant l'engrenage **et à la fin** ; vitesses et tailles en hauteur d'écran ; petits pas
  (la balle ne traverse plus une brique, une seule brique par pas) ; rebond sur le côté le plus proche de la brique ;
  sur la raquette, l'angle dépend de l'endroit touché (60° au bord) ; raquette gardée dans l'écran ; balle sur la
  raquette 3 s au départ, 1,5 s après une chute. Niveaux (`CasseBriqueLevel`) : raquette 30 %, 22 %, 16 % de la
  largeur ; balle 0,55, 0,75, 0,95 hauteur d'écran par seconde ; en Difficile une brique sur trois, plus foncée, se
  fend au premier coup. Dessins (`CasseBriqueMap`, lignes de chiffres) : Bloc, **Extraterrestre** (une tête ronde à
  antenne, deux yeux, un sourire ; une première version ressemblait encore au personnage de Space Invaders, vue en
  vraie fenêtre, redessinée), Arc-en-ciel, Sourire. Fond (`CasseBriqueBackground`) : dégradé lilas et ciel avec des
  ronds doux, ou une image de l'utilisateur (`files/images/CasseBrique`, variante à part : ligne des réglages et
  fenêtre sans image comme les autres) qui couvre l'écran derrière les briques. 3 cœurs, pastille « Briques : 4 /
  73 » ; « Perdu ! » puis statistiques. Statistiques : un but à atteindre par brique cassable, un but atteint par
  brique cassée. La raquette suit le regard (zone de jeu) et la souris (couche du jeu), plus la scène entière.
  Variantes `GroupedGameVariant` (fond, niveau, dessin), 24 ; une ancienne variante se joue en Bloc, Normal, fond
  dessiné. **L'ancien dossier `opinions` retiré** (plus aucun jeu ne le lit) : section de `CustomFileChooser` (les
  sections suivent la liste des dossiers), ses boutons « J'aime / Je n'aime pas / Peu importe », leurs traductions
  et l'icône `opinions.png`. Traductions (les clés `Bloc`, `Space`, `Arc`, `Smiley` remplacées), aide, vignette
  (capture de l'Arc-en-ciel), inventaire.
- **Vérifications** : `CasseBriqueTest` (8 tests : 3 vies ; rebond sur la raquette ; victoire une seule fois, buts
  comptés ; briques à toucher deux fois en Difficile seulement ; brique cassée par la balle ; raquette qui suit la
  souris et reste dans l'écran ; variantes, « Mes images », lignes des dessins ; tout retiré à la fin) ; `GameHelpTest`
  avec le jeu ; captures en vraie fenêtre (souris) `build/game-screenshots/essai1/cassebrique/` et
  `essai2/cassebrique/` (Bloc, Extraterrestre, Arc-en-ciel, « Mes images » avec une image de test).

### GazeRace (`GazeRace`, code `gazeRace`) — 9/11/2026

- **État des lieux (lecture du code)** : une voiture bleue suit le regard ou la souris sur une route qui défile ; d'un
  côté les voitures la doublent, de l'autre elles viennent en face ; toutes les 12 s une barrière à cônes sur la ligne du
  milieu. 3 vies (une voiture touchée explose, le joueur tourne, invincible 4 s, la route revient à sa vitesse de départ) ;
  1 point toutes les 3 s ; fin à la dernière vie. 2 variantes : horizontale, verticale. Règles 2 et 3 déjà suivies (mode
  des entrées vérifié ; pas de fixation). Défauts : **vies jamais affichées** ; « Score : » écrit en dur (gris, Arial,
  non traduit) ; vitesses en pixels par image et secondes comptées en 60 images (**hypothèse** : plus rapide ou plus lent
  sur un écran qui ne tourne pas à 60 images par seconde) ; **animations jamais arrêtées à la fin** (voitures, route,
  joueur) ; écouteurs du joueur sur toute la scène jamais retirés (après « Rejouer », l'ancien joueur suivait encore le
  regard) ; tailles en pixels fixes ; placement des voitures relancé par récursion sans limite ; ancien style (fond noir,
  couleurs vives) ; ni aide ni test ; 4 images et la vignette de source inconnue.
- **Règle du mainteneur (9/11/2026, recommandations validées)** : 3 vies ; sans fin, 1 ou 3 minutes (« Bravo » si le temps
  finit avant les 3 vies) ; Facile / Normal / Difficile ; une voiture touchée coûte une vie et ramène la route à sa vitesse
  de départ ; 1 point toutes les 3 s (ce que les statistiques comptaient déjà) ; route horizontale et verticale gardées ;
  **barrière à cônes gardée pour l'essai** : le mainteneur dira après ses essais s'il la retire.
- **Fait** : le jeu réécrit (`GazeRace`, classe interne `Mobile` ; `Car` et `Player` retirés), une boucle en temps réel,
  tout en parts de l'écran (voitures de 0,115 × 0,065 du plus petit côté ; route en longueurs de route par seconde),
  vitesse d'animation des réglages, arrêtée pendant le menu (Échap), rien ne bouge pendant le délai des réglages au départ
  (cinquième règle), aucune animation qui survit au jeu. Le jeu est calculé le long de la route et en travers, puis
  montré de gauche à droite ou de bas en haut. Niveaux (`GazeRaceLevel`) : 1-2, 2-3, 3-4 voitures par seconde ; route
  traversée en 8 / 6,4 / 4,5 s au départ et 4 / 2,1 / 1,6 s au plus vite, atteint après 50 s sans choc (Normal = le jeu
  d'avant, sur un écran de 1920 pixels de large). Une voiture qui ne trouve pas de place après 8 essais n'est pas
  ajoutée. Zone qui fait mal : 85 % de la voiture (coins arrondis et ombre des dessins). Le regard est reçu par une zone
  de jeu et la souris par la couche du jeu, comme dans Biboule Jump : plus d'écouteur sur toute la scène. Variantes
  `GroupedGameVariant` (route, niveau, fin), 18 ; une ancienne variante se joue sur sa route, en Normal, sans fin. Les
  limiteurs (`setLimiterAvailable`, `updateScore`) ne sont plus appelés, comme dans les autres jeux d'action revus.
  Cœurs, pastilles des points et du temps, « Perdu ! » puis statistiques. Dessins (`make_gazerace_images.py`) : voiture
  du joueur bleu foncé à deux rayures blanches, 5 voitures aux couleurs douces, barrière rayée entre deux cônes, choc
  jaune doux ; route dessinée par le jeu (herbe, asphalte gris, lignes blanches, pointillés) ; vignette faite par le
  script. Traductions (`Play horizontally` et `Play vertically` remplacées), aide, inventaire, crédits. Pas de son
  ajouté (le jeu n'en avait pas, et ce n'était pas dans les propositions).
- **Vérifications** : `GazeRaceTest` (19 tests : même vitesse en parts de route sur 4 écrans ; délai des réglages ; 1 point
  toutes les 3 s, à 30 comme à 144 images par seconde ; vie perdue, voiture retirée, vitesse de départ, invincibilité ;
  barrière qui reste ; « Perdu ! » après 3 vies ; « Bravo » à la fin du temps ; sans fin ; vitesse la plus grande ;
  vitesse d'animation ; voiture du joueur qui va vers le regard et reste sur la route ; voitures de chaque côté, jamais
  l'une sur l'autre ; route verticale ; tout retiré à la fin ; même partie rejouée ; variantes, anciennes variantes,
  niveaux) ; `GameHelpTest` avec le jeu ; captures en vraie fenêtre (souris) `build/game-screenshots/apres/gazerace/`
  (horizontale 1 min, verticale sans fin) ; `build` complet : **904 tests, 0 échec** ; `allGamesTest` complet : **66
  entrées, 0 échec** ; GazeRace lancé 5 fois de suite (`-PallGamesRepeat=5`) sans échec.
- **Retours du mainteneur (9/11/2026, premier essai)** :
  1. **Une seule des deux voies semblait avoir des voitures qui bougent.** Cause : les voitures d'en face reculaient à la
     vitesse de la route, elles restaient donc immobiles sur l'asphalte (même défaut dans le jeu d'avant). **Fait** : elles
     reculent deux fois plus vite que la route (sur l'asphalte, elles viennent vers le joueur à la vitesse de la route ;
     celles qui doublent avancent à deux fois la vitesse de la route). Trois fois, pour l'égalité, ferait traverser
     l'écran en 0,7 s à la vitesse la plus grande du niveau Normal. Test `shouldMoveTheCarsOfBothSidesOnTheRoad`.
  2. **Sur la bande blanche du milieu, rien ne pouvait arriver** (sauf la barrière) : aucune voiture n'y roulait (même
     défaut avant). **Choix du mainteneur : une ligne fine**, les voitures roulent jusqu'à elle, on change toujours de
     côté. **Fait** : ligne de 1,2 % de la largeur de la route (au lieu d'une bande de 4,6 %). Mesure sur 4 000 voitures :
     si elles ne font que toucher la ligne, un joueur posé dessus est touché par 4,4 % des voitures, contre 15,7 % au
     milieu d'une voie (3,6 fois plus sûr) ; **elles peuvent donc couvrir la ligne d'un quart de leur largeur**
     (`LINE_COVER`) : 10 % contre 14,9 %, autant des deux côtés. Test `shouldLeaveNoSafePlaceOnTheLineInTheMiddle`. Aide
     (« ligne blanche », « les voitures des deux côtés peuvent te toucher ») et vignette mises à jour. Captures
     `build/game-screenshots/essai2/gazerace/` (souris sur la ligne).
  `build` complet : **906 tests, 0 échec** ; GazeRace lancé 5 fois de suite sans échec.
- **Essai du mainteneur (9/11/2026)** : « nickel ». Demande : le nom affiché, « GazeRace » en français comme en anglais,
  devient **« Course du regard »** en français et **« Gaze Race »** en anglais (`multilinguism.csv`, licence affichée).
  Le nom de code `GazeRace` (fichiers de statistiques, catalogue, aide) ne change pas. **La barrière est gardée**
  (décision du mainteneur). Validé, commité et poussé le 9/11/2026.

### Labyrinthe (`Labyrinth`, code `labyrinth`) — 9/11/2026

- **État des lieux (lecture du code)** : une souris va au fromage dans un labyrinthe de 4 × 6 cases, toujours la même
  taille, décalé vers la droite (25 % du bord gauche) ; cases libres creusées au hasard en taches, pas de couloirs ; chaque
  fromage compte un point et se replace ailleurs ; **pas de fin**. 16 variantes : 4 façons de déplacer (regarder la case
  voisine par des flèches invisibles, flèches autour de la souris, flèches autour du labyrinthe, choisir la souris puis
  la guider) × « Anime » (creusement visible, 20 ms par case) × « Autre » (un animal au hasard vers une maison).
  Défauts : ancien indicateur de fixation (troisième règle) ; pas de délai au départ (cinquième règle) ; fromage plus grand
  qu'une case (1/7 de l'écran pour des cases de 1/10) et décalé ; flèches autour du labyrinthe d'un quart de la hauteur de
  l'écran ; `dispose()` vide (écouteurs et animations jamais retirés) ; `MouseV0` jamais utilisée, champ `fixationlength`
  lu sans servir ; limiteurs lancés ; « Anime » reconnu par son libellé anglais ; ancien style ; ni aide ni test ; 19
  images, la vignette et 9 animaux de source inconnue, la maison ressemblant à une image de banque d'images.
- **Règle du mainteneur (9/11/2026, recommandations validées)** : un nouveau labyrinthe à chaque fromage ; fin après 3, 5
  ou 10 fromages, ou sans fin ; un vrai labyrinthe à couloirs, Facile 3 × 5, Normal 5 × 7, Difficile 7 × 9, centré, un
  chemin toujours possible ; 3 façons de déplacer (les flèches invisibles rejoignent les flèches autour du personnage) ;
  le creusement n'est plus une variante (environ 1,5 s à chaque labyrinthe, pendant le délai de départ) ; souris et
  fromage, ou animal et maison, tout redessiné ; pas de « Mes images ».
- **Propositions validées** : murs fins entre les cases (les plus grandes cases pour le regard) ; départ dans un coin,
  fromage au moins à la moitié du plus long chemin ; flèches vers une haie grisées et sans effet ; « choisir puis
  guider » : fixation sur le personnage, puis une case voisine regardée suffit (comme avant) ; un but par fromage dans
  les statistiques ; labyrinthe de haies vu de dessus ; anneau des jeux revus ; pastille « Fromages : 2 / 5 ».
- **Fait** : le jeu réécrit (`Labyrinth`, classe interne `Arrow`, `Maze` pour le tirage ; `Mouse`, `MouseArrows`,
  `MouseArrowsV2`, `MouseArrowsV3`, `MouseTransparentArrows`, `MouseV0`, `MouseV4`, `Cheese`, `GameBox` retirés), une
  boucle en temps réel ; fixations comptées par le jeu, durée des réglages lue à chaque pas (quatrième règle), anneau
  `FixationRing` ; rien ne se choisit pendant le creusement ni avant le délai des réglages (le plus long des deux) ;
  arrêt pendant le menu (Échap) ; tout retiré à la fin. Labyrinthe parfait tiré par exploration au hasard avec retour en
  arrière (`Maze`, tous les murs ouverts gardés dans l'ordre pour l'animation). Flèches autour du personnage : dans les
  cases voisines (62 % d'une case), cachées hors du labyrinthe, grises vers une haie, à regarder de nouveau après chaque
  pas ; flèches autour du labyrinthe : 12 % du plus petit côté de l'écran, on avance encore tant qu'on regarde ; choisir
  puis guider : le personnage brille une fois choisi, une case voisine sans haie le fait avancer, une case plus loin le
  lâche. Après un fromage : 1 s de joie (le but pulse), puis un nouveau labyrinthe ou « Bravo ». La souris se tourne dans
  le sens de sa marche ; l'animal est tiré au hasard parmi 18 à chaque labyrinthe. Variantes `GroupedGameVariant`
  (personnage, niveau, fin, façon de déplacer en rangée supplémentaire), 72 ; une ancienne variante garde sa façon de
  déplacer et son personnage, en Normal, sans fin (l'enum `LabyrinthGameVariant` est gardé pour les lire). Les
  limiteurs ne sont plus appelés. Statistiques inchangées (`LabyrinthStats`, un but par fromage ; une manche par
  labyrinthe). Traductions (les 16 anciens libellés remplacés), aide, crédits, inventaire, vignette.
- **Vérifications** : `LabyrinthTest` (17 tests : labyrinthe parfait à tous les niveaux sur 20 tirages, murs ouverts dans
  les deux sens, départ dans un coin et fromage loin, creusement et délai, fixation de la durée des réglages lue à chaque
  pas, pas de passage par une haie, fixation reprise après un regard ailleurs, fromage compté et nouveau labyrinthe,
  « Bravo » après le dernier, sans fin, flèches autour du labyrinthe qui continuent, flèches dans l'écran et hors du
  labyrinthe sur 4 écrans et 3 niveaux, choisir puis guider, pas de guidage à travers une haie, tout retiré à la fin,
  même labyrinthe rejoué, variantes, anciennes variantes) ; `GameHelpTest` avec le jeu ; captures en vraie fenêtre
  (souris) `build/game-screenshots/apres/labyrinth/` (les 3 façons, les 3 niveaux, souris et pingouin, creusement) ;
  `build` complet : **924 tests, 0 échec** ; `allGamesTest` complet : **66 entrées, 0 échec**. **Essai du
  mainteneur (9/11/2026) : rien à redire.**

### Jeu de taquin (`Puzzle`, code `slidingpuzzle`) — 9/11/2026

- **État des lieux (code et captures en vraie fenêtre, `build/game-screenshots/avant/puzzle/`)** : un taquin 3 × 3 ; les
  8 pièces posées au hasard, sans vérifier que le mélange a une solution : **une partie sur deux ne peut pas être
  gagnée** (capture : 3 6 5 / 4 8 □ / 7 2 1, 17 paires dans le désordre, impair, donc sans solution) ; la case vide est
  une pièce avec une Biboule ; images découpées d'avance en 9 fichiers (ni autre taille, ni « Mes images ») ; plateau
  décalé (343 px à gauche, 448 à droite, décalage de 60 px codé en dur) ; ancien indicateur de fixation ; pas de délai
  au départ ; pas de modèle ; pas de fin ; 4 variantes (Chiffres, Joconde, Poisson, Biboule) ; ni aide ni test ; 37
  images de source inconnue (la Joconde est dans le domaine public, mais pas ce fichier, de source inconnue).
- **Règle du mainteneur (9/11/2026, recommandations validées)** : toujours une solution (mélange par des coups permis) ;
  vraie case vide, la dernière pièce revient à la fin ; pièces découpées par le jeu, d'où « Mes images » ; Facile 3 × 3
  (environ 8 coups), Normal 3 × 3 (tout mélangé), Difficile 4 × 4 (environ 40 coups) ; fin après 1, 3 ou 5 taquins, ou
  sans fin ; modèle à côté du plateau ; anneau, durée de fixation lue à chaque pas, délai de départ, Échap, plateau
  centré ; chiffres et images dessinés, la Biboule gardée, **la Joconde gardée si elle entre dans la licence** : elle y
  entre (domaine public, compatible avec la GPL 3), reprise de Wikimedia Commons.
- **Fait** : le jeu réécrit (`SlidingPuzzle`, classe interne `Piece` ; `SlidingPuzzleCard` retiré), une boucle en temps
  réel ; fixations comptées par le jeu, durée des réglages lue à chaque pas, anneau `FixationRing` ; l'image se montre
  entière 1,5 s, puis les pièces glissent à leur place mélangée (0,6 s) ; rien ne se choisit avant la fin du mélange ni
  avant le délai des réglages (le plus long des deux) ; arrêt pendant le menu (Échap) ; tout retiré à la fin. Mélange :
  coups de la case vide depuis l'image en ordre, sans défaire le précédent (Facile 8, Difficile 40), ou ordre au hasard
  rendu soluble en échangeant deux pièces (Normal) ; jamais déjà résolu. Une pièce voisine de la case vide a un bord de
  couleur ; après son glissement, il faut regarder la suivante. Image résolue : la dernière pièce revient (étoile pour les
  chiffres), 1,5 s, puis un nouveau taquin (une autre image du jeu à chaque fois) ou « Bravo ». Variantes
  `GroupedGameVariant` (contenu, niveau, fin), 24 depuis l'essai (voir plus bas) ; une ancienne variante joue les chiffres ou les images du jeu, en Normal, sans fin
  (l'enum `PuzzleGameVariant` est gardé, à sa place, pour les lire). Statistiques inchangées (`SlidingPuzzleStats`, nom
  « Sliding Puzzle », un but par taquin réussi ; une manche par taquin). Traductions (Numbers, Mona Lisa, Fish
  remplacés), aide, crédits, inventaire, vignette.
- **Vérifications** : `SlidingPuzzleTest` (16 tests : taquins solubles ou non, dont celui de la capture d'avant ; 300
  mélanges par niveau tous solubles et jamais résolus ; mélange Facile résolu en 8 coups au plus ; image entière, mélange
  et délai ; fixation de la durée des réglages lue à chaque pas ; pas de glissement d'une pièce loin de la case vide ni
  de fixation reprise après un regard ailleurs ; taquin compté, dernière pièce et nouveau taquin ; « Bravo » après le
  dernier ; sans fin ; 4 × 4 ; plateau et modèle centrés dans 4 écrans ; même mélange rejoué ; tout retiré à la fin ;
  variantes ; anciennes variantes ; images trouvées) ; `GameHelpTest` avec le jeu ; captures en vraie fenêtre (souris)
  `build/game-screenshots/apres/puzzle/` (chiffres en Facile, images en Normal et Difficile) ; SpotBugs (4 remarques
  sur le nouveau code corrigées) ; `build` complet : **941 tests, 0 échec** (au deuxième essai, un test vidéo de
  GazePlay Eval, `shouldCenterAVideoOfTheShapeOfItsArea`, a dépassé son délai une fois, puis il est passé seul et au
  troisième `build`) ; `allGamesTest` complet : **66 entrées, 0 échec**. **Reste l'essai du mainteneur** (souris et
  Tobii, avec celui du Labyrinthe).
- **Essai du mainteneur (9/11/2026)** : avec « Mes images », une image avec des parties transparentes (la pomme) donne
  des pièces qu'on ne peut pas choisir (le regard passe à travers les parties transparentes) ; des images mal choisies
  pourraient casser le jeu. **Décision : « Mes images » retirée du Jeu de taquin** (24 variantes au lieu de 36 ; une
  variante « Mes images » déjà enregistrée joue les images du jeu). Les 4 images du jeu sont entièrement opaques.

### Embouteillage (`RushHour`, code `rushhour`, avant « Rush Hour ») — 9/11/2026

- **État des lieux (code, résolution des 33 parkings par calcul, captures `build/game-screenshots/avant/rushhour/`)** :
  33 parkings de 6 × 6 écrits à la main (2 565 lignes), tous solubles (8 à 49 déplacements d'une case avant la sortie)
  mais pas rangés par difficulté (le 3 en demande 19, le 4 en demande 7) ; la variante choisit le premier, puis le jeu
  enchaîne sans fin. Un véhicule choisi par fixation avançait d'**une case à chaque sortie du regard** du côté voulu
  (environ 40 allers-retours du regard dans un parking difficile ; code mêlant coordonnées de l'écran et de la scène).
  Une seule image pour toutes les voitures, teintée en brun et semi-transparente, étirée pour les véhicules de 3 cases ;
  la voiture à sortir était un taxi ; murs blancs d'une case, bandes noires, sortie en carré gris ; ancien indicateur ;
  pas de délai ; limiteurs ; `dispose` vidant toute la scène ; ni fin, ni aide, ni test ; 4 images et la vignette de
  source inconnue. **Risque** : « Rush Hour » est le nom (marque) d'un jeu de société commercial, et les 33 grilles
  pouvaient venir de ses cartes (non vérifiable).
- **Règle du mainteneur (9/11/2026, recommandations validées)** : nouveau nom (« Embouteillage », « Traffic Jam » ; nom
  de code `RushHour` gardé) ; nos propres parkings faits par script et classés Facile 3 à 8 coups, Normal 9 à 16,
  Difficile 17 à 30 (un coup : un véhicule glissé d'autant de cases qu'on veut) ; choisir le véhicule par fixation, puis
  une case libre allumée de sa ligne ; bouton « Recommencer » ; la voiture rouge sort, un point, nouveau parking ; fin
  après 1, 3 ou 5 parkings ou sans fin ; parking dessiné par le jeu, vraie voiture rouge, voitures de la Course du
  regard, camions et bus dessinés ; anneau, durée de fixation lue à chaque pas, délai, Échap, plus de limiteurs.
- **Fait** : le jeu réécrit (`RushHour`, classes internes `Car` et `Mark`, `Parking` pour les règles ; l'ancienne classe
  `Car` retirée), une boucle en temps réel ; fixations comptées par le jeu ; rien ne se choisit avant le délai ; arrêt
  pendant le menu ; tout retiré à la fin. Parkings : `make_trafficjam_levels.py` tire des parkings au hasard puis les
  modifie peu à peu (un véhicule retiré, ajouté ou déplacé) en gardant ceux qui deviennent au moins aussi difficiles,
  explore toutes les positions atteignables et le nombre de coups minimum de chacune ; 30 parkings par niveau, tous
  différents, au plus 2 d'un niveau par recherche, étalés sur la fourchette (Facile 5 de chaque nombre de 3 à 8 ;
  Normal 3 ou 4 de chaque de 9 à 16 ; Difficile de 17 à 27) ; graine fixe (`data/rushHour/levels.txt`). Un véhicule
  choisi brille, les cases libres de sa ligne s'allument (la dernière case qu'il couvrirait), il reste choisi après son
  glissement ; regarder un autre véhicule le choisit à sa place. Bouton rond « Recommencer » en bas à gauche du parking.
  La voiture rouge arrivée à l'ouverture sort (1 s), puis 0,8 s, puis un nouveau parking (un autre que le précédent)
  ou « Bravo ». Variantes `GroupedGameVariant` (un seul groupe, niveau, fin), 12 ; une ancienne variante (niveau 1 à 33)
  joue Facile pour 1 à 11, Normal pour 12 à 22, Difficile pour 23 à 33, sans fin. Statistiques inchangées
  (`RushHourStats`, un but par parking ; une manche par parking). Nom affiché changé en français et en anglais (les
  autres langues gardent leur traduction de « Rush Hour »), traductions, aide, crédits, inventaire, vignette.
- **Vérifications** : `RushHourTest` (16 tests : 30 parkings par niveau, tous différents et dans leur fourchette ; nombre
  de coups minimum de chacun des 90 retrouvé par une autre recherche, en Java ; glissement d'autant de cases libres
  qu'on veut, jamais à travers un véhicule ; délai des réglages ; choix d'un véhicule après une fixation de la durée des
  réglages lue à chaque pas ; cases allumées et glissement ; fixation reprise après un regard ailleurs ;
  « Recommencer » ; sortie de la voiture rouge, parking compté et nouveau ; « Bravo » après le dernier ; sans fin ;
  parking centré et bouton dans l'écran sur 4 écrans ; même parking rejoué ; tout retiré à la fin ; variantes ;
  anciennes variantes) ; `GameHelpTest` avec le jeu ; captures en vraie fenêtre (souris)
  `build/game-screenshots/apres/rushhour/` (Facile et Difficile) ; SpotBugs (un flux non fermé corrigé) ; `build`
  complet : **958 tests, 0 échec** ; `allGamesTest` complet : **66 entrées, 0 échec**. **Reste l'essai du mainteneur**
  (souris et Tobii, avec le Labyrinthe et le Jeu de taquin).
- **Essai du mainteneur (9/11/2026)** : il faut voir quelle voiture sortir et quelles cases atteindre. **Fait** : une
  étoile rouge dans un disque blanc sur le toit de la voiture rouge ; les deux cases à atteindre, devant l'ouverture, en
  rouge transparent bordé de tirets rouges, avec la même étoile (dessinées sous les véhicules). Aide (« le principe »)
  complétée ; test `shouldMarkTheRedCarAndTheBoxesToReach` (17 tests) ; captures
  `build/game-screenshots/apres/rushhour-marques/`.

### Aiguillages (`TrainSwitches`, code `trainSwitches`) — 10/11/2026

- **État des lieux (code, images)** : des trains de couleur sortent d'un tunnel, le joueur change les aiguillages par
  fixation pour envoyer chacun à la gare de sa couleur. 3 circuits écrits dans le code (3 gares et 2 aiguillages, 8 et
  7, 13 et 12) ; 4 modes (Classique, Pause, Infini, Un seul train) ; un nombre de trains tapé dans une zone de texte
  ajoutée exprès dans la fenêtre des variantes (`GameVariantDialog` : une saisie non numérique empêchait la partie de
  se lancer, 0 ou moins donnait une partie sans train et sans fin). `java.util.Timer` hors du fil de JavaFX ; ancien
  indicateur de progression ; le jeu changeait la vitesse des réglages (0,75) ; un aiguillage ne montrait que le
  chemin choisi ; voie vert foncé sur fond vert ; locomotives couchées ou à l'envers dans les virages ; cible d'un
  aiguillage d'environ 54 px de rayon en 1080p ; trains repérés à 50 px quelle que soit la taille de l'écran ;
  « Score: » en anglais en dur ; police par défaut ; chronomètre ; ni aide ni test. 43 images et la vignette de source
  inconnue (**Hypothèse** : les locomotives ressemblent à l'emoji EmojiOne, les gares à une image de banque d'images, avec
  « STATION » et « PLATFORM » en anglais) ; 5 sons de source inconnue.
- **Règle du mainteneur (10/11/2026, propositions validées)** : même principe ; une mauvaise gare est une erreur, sans
  vies ; fin après 5, 10 ou 20 trains ou sans fin, en variantes (plus de zone de texte) ; trois rythmes : un train à la
  fois, pause à chaque aiguillage, trains en continu (le mode Infini est retiré : « sans fin » le remplace) ; niveaux
  Facile 3 gares, Normal 5 (nouveau palier), Difficile 8 (le circuit à 13 gares est retiré) ; plusieurs circuits par
  niveau tirés au hasard ; chronomètre retiré de l'écran (la durée reste dans les statistiques) ; pastilles ; tout
  redessiné, vu de dessus ; un aiguillage montre ses deux chemins ; un symbole par couleur, sur le train et sa gare.
- **Fait** : le jeu réécrit (`TrainSwitches`, classes internes `Train`, `SwitchView`, `Mark` ; `Circuit` lit les
  circuits, `Route` donne les rails à coins arrondis ; `TrainColor`, `TrainSwitchesLevel`, `TrainSwitchesEnd`,
  `TrainSwitchesRhythm` ; les classes `Section`, `Station`, `Switch`, `Train` et `TrainColors` retirées), une boucle en
  temps réel ; fixations comptées par le jeu (durée lue à chaque pas) ; rien ne se choisit avant le délai ; arrêt
  pendant le menu ; vitesse des réglages appliquée aux trains et au rythme, jamais modifiée ; tout retiré à la fin.
  **Circuits** : 9 dessinés à la main, 3 par niveau (grilles 5 × 3, 6 × 4, 7 × 5 ; l'ancien circuit à 8 gares repris),
  dans `data/trainSwitches/circuits.txt` (format décrit en tête du fichier). **Un nouveau circuit tous les 5 trains**
  (un autre que le précédent, une manche par circuit), pour que le tirage au hasard serve dans une même partie. Couleurs
  des gares tirées parmi 8 (rouge étoile, bleu rond, jaune carré, vert triangle, violet cœur, orange losange, rose croix,
  noir hexagone) ; un train prend la couleur d'une gare, jamais deux fois de suite la même. **Dessin** : pré, rails
  (ballast, traverses, deux rails) à coins arrondis, gares (quai, toit de la couleur, symbole), tunnel (colline de
  rochers, entrée sombre tournée vers le circuit), trains vus de dessus (locomotive et wagon, symbole sur chacun) qui
  suivent les virages ; aiguillage = disque montrant ses deux chemins (pris : foncé, souligné de jaune, avec une flèche ;
  l'autre gris), zone du regard d'une case de diamètre ; anneau commun ; coche verte ou croix rouge sur la gare à
  l'arrivée ; pastilles « Bonnes gares : n / arrivés » et « Trains : arrivés / total ». Rythmes : premier train 1 s après
  le début du circuit ; un à la fois, le suivant 1 s après l'arrivée du précédent ; en continu, un train toutes les 4 s ;
  avec pauses, même rythme, mais tout s'arrête quand un train arrive près d'un aiguillage (halo jaune autour de
  l'aiguillage, bouton rond « Reprendre » à droite du circuit), une fois par aiguillage. Sons faits par script
  (`make_trainswitches_sounds.py` : départ avec sifflet, clic, juste, faux ; le roulement continu de l'ancien jeu n'est
  pas repris). Variantes `GroupedGameVariant` (un seul groupe, niveau, fin, rythme), 36 ; une ancienne variante joue
  3 gares en Facile, 8 en Normal, 13 en Difficile, « Pause » avec pauses, « Unique » un à la fois, les autres en continu
  (« Infinite » sans fin), le nombre de trains donnant la fin la plus proche (10 pour 0). Statistiques inchangées
  (`TrainSwitchesStats`, un but par train à la bonne gare, une erreur à une mauvaise ; ajout du constructeur des
  statistiques enregistrées, qui manquait). Code propre au jeu retiré de `GameVariantDialog` ; traductions (7 clés
  retirées, 12 ajoutées), aide, crédits, inventaire, vignette (capture du jeu réduite de moitié).
- **Vérifications** : `TrainSwitchesTest` (20 tests : 3 circuits par niveau, nombre de gares et d'aiguillages, chaque
  gare atteinte, rails droits dans la grille, jamais deux fois entre deux cases, sans croisement ; circuit mal écrit
  refusé ; coins arrondis ; délai des réglages ; premier train caché dans le tunnel puis dehors ; bonne et mauvaise
  gare ; aiguillage changé après une fixation de la durée des réglages lue à chaque pas ; fixation reprise après un
  regard ailleurs ; chaque gare atteinte en suivant les aiguillages, 3 niveaux × 6 tirages ; un à la fois ; en continu
  et vitesse ; pauses et « Reprendre » ; nouveau circuit tous les 5 trains ; « Bravo » ; couleurs ; circuit et bouton
  dans l'écran sur 4 écrans ; même circuit rejoué ; tout retiré à la fin ; variantes ; anciennes variantes) ;
  `GameHelpTest` avec le jeu ; captures sans fenêtre (Monocle) des trois niveaux et des pauses, regardées (la locomotive
  arrêtée mordait sur le disque de l'aiguillage : arrêt reculé à 0,85 case ; chemin gris foncé) ; SpotBugs (un
  `instanceof` toujours vrai corrigé) ; `build` complet : **980 tests, 0 échec** ; `allGamesTest` complet : **66
  entrées, 0 échec**. **Reste l'essai du mainteneur** (souris et Tobii), puis le commit sur demande.
- **Retour du mainteneur (10/11/2026, avant l'essai)** : la vitesse des trains doit tenir compte de la durée de fixation
  (elle n'est pas forcément celle par défaut, 2 s, et peut changer en cours de partie par le menu Échap), et il faut voir
  quel train va sortir, avec le temps restant, pour s'adapter. **Fait** : un train avance au plus d'une case pendant une
  fixation et 0,5 s de réaction, sans dépasser 0,9 case/s (0,4 case/s avec 2 s de fixation) ; en continu et avec pauses,
  l'écart entre deux trains est compté en cases (3,6) et non plus en secondes ; avant chaque départ (premier train d'un
  circuit, ou train suivant un à la fois), deux fixations et 1 s pour se préparer (5 s avec 2 s de fixation). Le prochain
  train est montré sur la colline du tunnel : disque blanc avec le symbole de sa couleur, anneau de sa couleur qui se
  vide jusqu'au départ, pastille des secondes restantes ; pâle et sans secondes tant que le train en route n'est pas
  arrivé (un à la fois) ; caché après le dernier train du circuit. La durée de fixation est lue à chaque pas : un
  changement dans le menu compte tout de suite. Place réservée au-dessus ou au-dessous du circuit pour un tunnel en
  haut ou en bas. **Corrigé au passage** (vu sur les captures) : la colline d'un tunnel tourné vers la gauche ou vers
  le haut était dessinée sur les rails, devant l'entrée (`setRotate` tourne autour du milieu du dessin ; rotation
  autour de la case du tunnel), et la vignette refaite. Tests : 24 (vitesse et temps de préparation selon la fixation,
  fixation changée en cours de partie, aperçu et secondes, écart en cases à toute vitesse, colline derrière l'entrée et
  aperçu dans l'écran pour les 9 circuits ; ce dernier test échoue bien sans la correction). Aide mise à jour.
  `build` complet : **983 tests, 0 échec** ; `allGamesTest` complet : **66 entrées, 0 échec**. **Validé par le
  mainteneur le 10/11/2026.**

### Quatre en ligne (`Connect4`, code `connect4`, avant « Puissance 4 ») — 10/11/2026

- **État des lieux (code, vignette)** : grille de 7 × 6 ; le joueur choisissait une colonne en fixant une bande verte
  au-dessus de la grille ; l'ordinateur jouait **une colonne au hasard** 1 s plus tard ; 2 variantes (le joueur ou
  l'ordinateur commence). Grille pleine sans gagnant : exception (`nextInt(0)`) au tour de l'ordinateur, partie
  bloquée au tour du joueur ; « Bravo » même quand l'ordinateur gagnait, puis une nouvelle partie sans fin, toujours
  avec le joueur en premier ; ni score ni but compté ; jetons encore jouables pendant l'animation de victoire ; jetons
  gagnants non montrés ; ancien indicateur ; pas de délai ; durée de fixation lue une fois ; `dispose` vidant toute la
  scène et laissant des écouteurs sur la taille de la fenêtre ; bleu pur, bandes vertes, fond noir, police par
  défaut ; ni aide ni test ; un son et la vignette de source inconnue. **Risque** : « Puissance 4 » et « Connect 4 »
  sont des noms de jeux commerciaux (marques), comme « Rush Hour ».
- **Règle du mainteneur (10/11/2026, recommandations validées)** : nouveau nom (« Quatre en ligne », « Four in a Row » ;
  nom de code `Connect4` gardé) ; grille classique de 7 × 6 seulement ; ordinateur facile, normal ou difficile, ou à
  deux ; celui qui commence change à chaque partie ; match en 1, 3 ou 5 parties ou sans fin, avec un score ; match nul ;
  jetons gagnants mis en valeur ; « Bravo » seulement si le joueur gagne le match ; toute la colonne comme cible, jeton
  en attente au-dessus, anneau commun.
- **Fait** : le jeu réécrit (`Connect4` ; `Connect4Board` pour les règles, lignes comptées depuis le bas ;
  `Connect4Computer` ; `Connect4Opponent`, `Connect4End`), une boucle en temps réel ; fixations comptées par le jeu
  (durée lue à chaque pas) ; rien ne se choisit avant le délai ; arrêt pendant le menu ; tout retiré à la fin.
  **Ordinateur** : facile, il gagne s'il le peut, sinon au hasard ; normal, il gagne s'il le peut, bloque un
  alignement de 4, ne donne pas la case au-dessus de son jeton quand il peut l'éviter, et préfère le centre (tirage
  pondéré 4 au centre à 1 sur les bords) ; difficile, recherche à 6 coups (negamax, alpha-bêta, colonnes du centre
  d'abord, score des lignes de 4 encore ouvertes et de la colonne du milieu) ; choix égaux tirés avec le générateur
  du jeu (même partie au rejeu). **Écran** : grille bleue vue de face, percée de vrais trous (`Shape.subtract`, ombre
  intérieure), jetons derrière elle ; jetons rouge à étoile blanche et jaune à rond blanc ; colonne regardée éclairée en
  jaune pâle dans ses trous, jeton en attente au-dessus avec l'anneau ; chute avec un petit rebond et un son ; au tour
  de l'ordinateur, son jeton passe sur deux colonnes tirées au hasard puis sur la sienne (1 s), rien ne se choisit ;
  pastilles du tour (« À toi ! », « L'ordinateur joue », « À jouer : » et le jeton à deux) et du score ; fin d'une
  partie : les 4 jetons entourés de blanc et clignotants, message au-dessus de la grille (« Tu as gagné ! »,
  « L'ordinateur a gagné », « Match nul », « Rouge a gagné ! », « Jaune a gagné ! »), 2,5 s, puis grille vide. Fin du
  match : « Bravo » puis statistiques si le joueur a gagné plus de parties que l'ordinateur (toujours à deux), sinon
  statistiques tout de suite. Variantes `GroupedGameVariant` (un seul groupe, adversaire, fin), 16 ; une ancienne
  variante (`Connect4GameVariant`, gardée pour la lecture) joue contre l'ordinateur facile, sans fin. Statistiques :
  une partie terminée compte un but à atteindre, une partie gagnée par le joueur un but atteint (à deux, chaque partie
  terminée) ; une manche par partie ; constructeur des statistiques enregistrées corrigé (il ignorait leurs données).
  Sons faits par script (`make_connect4_sounds.py` : chute, victoire, défaite). Nom affiché changé en français et en
  anglais ; traductions (3 clés retirées, 20 ajoutées), aide, crédits, inventaire, vignette (capture réduite).
- **Vérifications** : `Connect4Test` (18 tests : alignements dans les 4 directions ; grille pleine sans gagnant, colonne
  pleine refusée ; victoire immédiate prise aux 3 niveaux ; alignement de 4 toujours bloqué aux niveaux normal et
  difficile sur 60 grilles tirées au hasard ; l'ordinateur normal ne donne pas la case au-dessus de son jeton ; matchs
  entre ordinateurs : le difficile gagne au moins 9 parties sur 10 contre le facile et plus de parties qu'il n'en perd
  contre le normal, le normal gagne nettement plus que le facile sur 30 parties ; délai ; jeton lâché après une
  fixation de la durée des réglages lue à chaque pas, puis tour de l'ordinateur ; colonne pleine et tour de
  l'ordinateur sans effet ; jetons entourés, partie comptée, celui qui commence change ; « Bravo » pour un match
  gagné ; statistiques tout de suite pour un match perdu ; match nul ; à deux par fixations ; grille dans l'écran sur
  4 écrans ; même ordinateur au rejeu ; tout retiré à la fin ; variantes et anciennes variantes) ; `GameHelpTest` avec
  le jeu ; captures sans fenêtre regardées (colonne éclairée trop pâle : jaune pâle ; message déplacé au-dessus de la
  grille pour ne pas cacher les jetons gagnants) ; `build` complet : **1 002 tests, 0 échec** ; `allGamesTest` complet :
  **66 entrées, 0 échec**. **Reste l'essai du mainteneur** (souris et Tobii, dont le son de chute : plantage audio du
  28/10), puis le commit sur demande.
- **Essai du mainteneur (10/11/2026)** : le jeu est bon à la souris et au Tobii ; mais la fenêtre des variantes montrait
  « Computer » trois fois, puis « À deux ». **Cause** : les textes anglais « Computer, easy » contenaient une virgule, le
  séparateur du fichier des traductions : la ligne était décalée d'une colonne et le texte français tombait dans une
  colonne vide. Le test `TranslationFilesTest` ne le voyait pas (`split(",")` enlève les cellules vides de la fin) : il
  compte maintenant toutes les cellules et a trouvé exactement ces 3 lignes. **Fait** : noms demandés par le mainteneur,
  « Ordi facile », « Ordi moyen », « Ordi difficile » (« Easy computer », « Medium computer », « Hard computer ») ;
  aide alignée. Les autres langues affichent l'anglais (pas de traduction pour ces clés).

### Morpion (`TicTacToe`, code `noughtsandcrosses`) — 10/11/2026

- **État des lieux (code)** : grille de 3 × 3, croix posées par fixation (`ProgressButton`), à deux ou contre
  l'ordinateur ; 715 lignes, dont le code d'une case écrit 9 fois. **Le jeu se figeait à un match nul contre
  l'ordinateur** : quand le joueur posait le 9ᵉ symbole, l'ordinateur était quand même appelé et cherchait une case
  libre au hasard dans une grille pleine, sans fin, sur le fil de JavaFX (lecture du code ; à chaque match nul où le
  joueur avait commencé, et il commençait toujours). Ordinateur au hasard ; ses victoires non montrées (grille vidée,
  on rejouait jusqu'à une victoire du joueur) ; « Bravo » à la première victoire, même à deux ; aucun but compté ;
  graine non enregistrée ; grille rouge sur fond blanc, prévue pour un écran plus large que haut ; pas de délai ; rien
  ne s'arrêtait avec Échap ; 3 images et la vignette de source inconnue ; ni aide ni test. Le nom « Morpion » /
  « Tic-tac-toe » est générique.
- **Règle du mainteneur (10/11/2026, propositions validées, modèle de Quatre en ligne)** : ordi facile, moyen ou
  difficile, ou à deux ; l'ordi difficile joue parfaitement mais se trompe environ une fois sur cinq coups (choix A ;
  le choix B, imbattable, écarté) ; celui qui commence change à chaque partie ; match en 1, 3 ou 5 parties ou sans fin ;
  match nul ; « Bravo » seulement si le joueur gagne le match ; tout dessiné par le jeu.
- **Fait** : le jeu réécrit (`TicTacToe` ; `TicTacToeBoard`, cases numérotées de 0 à 8 ; `TicTacToeComputer` ;
  `TicTacToeOpponent`, `TicTacToeEnd`), même boucle et mêmes règles communes que Quatre en ligne (durée de fixation lue à
  chaque pas, délai, Échap, tout retiré à la fin). **Ordinateur** : facile, il gagne s'il le peut, sinon au hasard ;
  moyen, il gagne, sinon il bloque, sinon le centre, sinon un coin ; difficile, recherche complète (negamax), une
  erreur (un coup qui n'est pas parmi les meilleurs, s'il y en a) avec une chance sur cinq. **Mesure** : contre un
  joueur parfait, l'ordi difficile perd 419 parties sur 1 000 et fait match nul dans les autres (sans erreur, il ne
  perd jamais : vérifié sur toutes les parties possibles). **Écran** : 9 cases blanches arrondies sur le fond doux,
  grille carrée centrée sur tout écran ; croix rouge et rond bleu qui se dessinent (0,35 s) ; case regardée éclairée en
  jaune pâle, symbole en attente et anneau ; au tour de l'ordinateur, son rond passe sur deux cases libres puis sur la
  sienne (1 s) ; fin d'une partie : bande jaune sous les 3 symboles gagnants (une ligne grise sur les croix se voyait
  mal, vu sur les captures), message au-dessus de la grille ; pastilles du tour et du score. Variantes
  `GroupedGameVariant` (16) ; une ancienne variante joue à deux (P2) ou contre l'ordi facile (IA), en 1 partie.
  Statistiques au format inchangé (`TicTacToeStats`) : une partie terminée compte un but à atteindre, une partie
  gagnée par le joueur un but atteint (à deux, chaque partie terminée) ; graine enregistrée. Sons faits par script
  (`make_tictactoe_sounds.py` : symbole posé, victoire, défaite). Traductions (2 clés retirées, 20 ajoutées, sans
  virgule), aide, crédits, inventaire, vignette (capture réduite).
- **Vérifications** : `TicTacToeTest` (15 tests : lignes de 3 ; l'ordi difficile sans erreur ne perd jamais, qui que
  soit le premier et quoi que fasse le joueur ; victoire immédiate aux 3 niveaux, blocage aux niveaux moyen et
  difficile, centre puis coin au niveau moyen ; contre un joueur parfait, l'ordi difficile ne gagne jamais et perd
  entre 10 et 120 parties sur 200 ; délai ; symbole posé après une fixation de la durée des réglages lue à chaque pas,
  puis tour de l'ordinateur ; case prise et tour de l'ordinateur sans effet ; **match nul contre l'ordinateur quand le
  joueur pose le 9ᵉ symbole** (l'ancien blocage) ; bande, partie comptée et « Bravo » ; match perdu ; à deux par
  fixations ; grille carrée dans l'écran sur 4 écrans ; même ordinateur au rejeu ; tout retiré à la fin ; variantes et
  anciennes variantes) ; `GameHelpTest` avec le jeu ; captures sans fenêtre regardées ; SpotBugs (deux divisions
  entières voulues, le numéro de ligne d'une case, mises dans une variable entière) ; `build` complet : **1 018 tests,
  0 échec** ; `allGamesTest` complet : **66 entrées, 0 échec** (lancé juste avant la correction pour SpotBugs, qui ne
  change pas le calcul). **Validé par le mainteneur le 10/11/2026.**

### Répète après moi (`Simon`, code `simonGame`, avant « Simon ») — 10/11/2026

- **État des lieux (code)** : appareil rond de 4 boutons de couleur qui joue une mélodie, que le joueur répète par
  fixations ; 5 variantes (Facile, Normal, Difficile : fin à 10, 22 ou 33 notes ; « Simon te copie » ; Multijoueur).
  **3 secondes par note** (2 s allumée, 1 s de silence) ; **une erreur vue seulement à la fin de la mélodie**, puis la
  même mélodie sans fin (en Difficile, 33 notes : une partie sans fin en pratique) ; 4 notes tirées au hasard parmi 7
  (des enchaînements faux, la note d'une couleur changeant d'une partie à l'autre) ; une boucle de 16 ms qui créait une
  minuterie à chaque passage et n'était jamais arrêtée ; appareil de 400 px quelle que soit la taille de l'écran ;
  aucun but compté, et **les statistiques enregistrées dans le dossier « Piano »**, avec celles du jeu Piano ; textes
  anglais en dur (« Player 1 turn », noms des modes dans la fenêtre des variantes) ; clés de traduction entourées
  d'espaces ; ancien indicateur ; pas de délai ; 7 notes, 2 images et la vignette de source inconnue ; ni aide ni
  test. **Risque** : « Simon » est le nom d'un jeu commercial (marque).
- **Règle du mainteneur (10/11/2026, recommandations validées)** : nouveau nom (« Répète après moi », « Repeat After
  Me » ; nom de code `Simon` gardé) ; une note fixe par couleur (do, mi, sol, do aigu) ; environ 0,6 s par note et
  0,25 s de silence, à la vitesse des réglages ; erreur montrée tout de suite (son grave, le bon bouton clignote), puis
  la même mélodie ; modes classique (3 vies ; à la 3ᵉ erreur, fin et plus longue mélodie), à deux (chacun son tour
  répète toute la mélodie puis ajoute une note de son choix ; une erreur et l'autre gagne) et libre (« il te
  copie », aucune erreur possible) ; fin à 5, 8 ou 12 notes ou sans fin ; « Bravo » si la mélodie visée est réussie.
- **Fait** : le jeu réécrit (`Simon` ; `SimonMode`, `SimonEnd` ; `Borne` et `Bouton` retirés ; `SimonGameVariant`
  gardé pour lire les anciennes variantes), une boucle en temps réel (durée de fixation lue à chaque pas, délai,
  Échap, tout retiré à la fin). **Écran** : appareil rond à la taille de l'écran (rayon : moitié de la place sous les
  pastilles), 4 quarts séparés par des fentes, aux couleurs douces, qui s'illuminent (plus vifs, halo) ; symbole
  blanc par couleur (triangle vert, étoile rouge, carré jaune, rond bleu) ; au milieu, le nombre de notes et l'état
  (« Écoute », « À toi », « Ajoute une note ») ; anneau commun sur le quart regardé ; rien ne se choisit pendant que
  l'appareil joue ; pastilles des vies (classique), du joueur (à deux) et des notes ; fin : message au milieu (« Mélodie
  réussie ! », « Plus longue mélodie : n », « Le joueur 1 a gagné ! »), 2,5 s, puis « Bravo » (mélodie réussie, et
  toujours à deux) ou les statistiques. Variantes `GroupedGameVariant` (12) ; une ancienne variante : Facile en
  classique à 8 notes, Normal à 12, Difficile sans fin, « Simon te copie » en libre à 12 notes, Multijoueur à deux sans
  fin. **Statistiques** : même classe de base et mêmes fichiers (`ShooterGamesStats`) ; une mélodie à répéter compte
  un but à atteindre, une mélodie répétée sans erreur un but atteint (en libre, chaque note ajoutée) ; **enregistrées
  désormais dans le dossier « simon »** : les résultats déjà enregistrés de Simon restent dans le dossier « Piano »,
  mêlés à ceux du Piano, sans être déplacés ni réécrits (aucun changement de format). Code propre au jeu retiré de
  `GameVariantDialog`. Sons faits par script (`make_simon_sounds.py`). Nom affiché changé en français et en anglais ;
  traductions (4 clés retirées, 18 ajoutées, la clé du nom réécrite sans les espaces), aide, crédits, inventaire,
  vignette (capture réduite).
- **Vérifications** : `SimonTest` (15 tests : délai ; mélodie jouée dans l'ordre puis répétée, une note de plus ;
  durée d'une mélodie de 3 notes (0,8 s puis 0,85 s par note) et deux fois plus courte à la vitesse 2 ; bouton choisi
  après une fixation de la durée des réglages lue à chaque pas ; rien pendant que l'appareil joue ; erreur : son, vie
  perdue, le bon bouton clignote, la même mélodie ; fin après 3 erreurs sans « Bravo » ; « Bravo » à 5 notes ; à deux :
  ajout, répétition, l'autre joueur gagne à une erreur ; libre jusqu'à 5 notes ; appareil dans l'écran sur 5 écrans ;
  même mélodie au rejeu ; tout retiré à la fin ; variantes et anciennes variantes ; dossier des statistiques) ;
  `GameHelpTest` avec le jeu ; captures sans fenêtre regardées (boutons éteints un peu éclaircis) ; `build` complet :
  **1 034 tests, 0 échec** ; `allGamesTest` complet : **66 entrées, 0 échec**. **Validé par le mainteneur le
  10/11/2026**, avec les vies en cœurs (voir l'avancement du 10/11 en haut).

### Ordre (`Order`, code `order`) — 10/11/2026

- **État des lieux (code)** : 3, 5 ou 7 cibles toutes pareilles apparaissent une par seconde et restent ; le joueur
  les fixe dans l'ordre d'apparition (mémoire des positions). **Des cibles pouvaient se chevaucher** (écart minimal de
  1,5 rayon pour une largeur de 2 rayons) ; pas de fin (une manche réussie relançait « Bravo » puis une autre manche,
  sans écran des statistiques) ; une erreur relançait une manche sans montrer la bonne réponse ; ni vies ni score ;
  limiteur de temps ; ancien indicateur ; durée de fixation lue une fois ; pas de délai ; titre de la fenêtre des
  variantes en anglais en dur ; 3 images et la vignette de source inconnue ; ni aide ni test.
- **Règle du mainteneur (10/11/2026, propositions validées)** : même principe (cibles toutes pareilles, à retenir dans
  l'ordre d'apparition) ; bonne cible : numéro et coche ; erreur : croix, puis toutes les cibles montrent leur numéro
  2 s, une vie perdue, une nouvelle manche ; 3 vies en cœurs ; 3, 5 ou 7 cibles, ou progressif (une de plus après
  chaque manche réussie) ; fin après 3, 5 ou 10 manches réussies, ou sans fin.
- **Fait** : le jeu réécrit (`Order`, classe interne `Target` ; `OrderLevel`, `OrderEnd` ; l'ancienne classe `Target`
  retirée), une boucle en temps réel (durée de fixation lue à chaque pas, délai, Échap, plus de limiteur, tout retiré à
  la fin). Cibles à anneaux de la couleur principale (rayon 6,5 % du petit côté de l'écran), au moins 2,6 rayons
  d'écart, dans l'écran sous la bande des cœurs ; apparition toutes les secondes (à la vitesse des réglages) avec un
  petit rebond et un son ; rien ne se choisit pendant l'apparition ; anneau commun ; bonne cible verte avec son numéro
  et une coche ; mauvaise cible rouge avec son numéro et une croix (le numéro gardé après les captures : sinon la bonne
  réponse était incomplète), les autres cibles grises avec leur numéro pendant 2 s ; nouvelle manche à d'autres places ;
  progressif de 3 à 10 cibles, la même après une erreur ; « Perdu ! » à la 3ᵉ erreur, puis les statistiques ;
  « Bravo » après les manches visées. Vies en cœurs (`GameStyle.lives`), pastilles des manches réussies et du nombre
  de cibles. Variantes `GroupedGameVariant` (16) ; une ancienne variante (3, 5 ou 7) joue ce niveau sans fin.
  Statistiques au format inchangé (`OrderStats`) : une manche compte un but à atteindre (avant : un par cible), une
  manche réussie un but atteint. Sons faits par script (`make_order_sounds.py`). Traductions (1 clé retirée,
  11 ajoutées), aide, crédits, inventaire, vignette (capture réduite).
- **Vérifications** : `OrderTest` (12 tests : apparition une par une à la vitesse des réglages, rien pendant
  l'apparition ; jamais deux cibles l'une sur l'autre ni hors de l'écran (10 cibles, 30 tirages, 4 écrans) ; cible
  choisie après une fixation de la durée des réglages lue à chaque pas ; manche gagnée et comptée ; erreur : son, vie
  perdue, bonne réponse complète, nouvelle manche à d'autres places ; « Perdu ! » après 3 erreurs sans « Bravo » ;
  « Bravo » après 3 manches ; progressif ; délai ; mêmes places au rejeu ; tout retiré à la fin ; variantes et
  anciennes variantes) ; `GameHelpTest` avec le jeu ; captures sans fenêtre regardées ; `build` complet : **1 050 tests,
  0 échec** ; `allGamesTest` complet : **66 entrées, 0 échec**. **Validé par le mainteneur le 10/11/2026.**

### Pierre papier ciseaux (`RockPaperScissors`, code `rockPaperScissors`) — 10/11/2026

- **État des lieux (code, images)** : mode « caché » (contre l'ordinateur au hasard, « BO3 » à « BO9 ») et mode
  « visible » (le signe de l'ordinateur montré, choisir celui qui le bat ; un mauvais choix grisait le bouton) ;
  3 boutons `ProgressButton` en bas. **En mode caché, l'ordinateur ne pouvait pas gagner le match** (rien quand il
  atteignait le nombre de manches gagnantes : on continuait jusqu'à une victoire du joueur, puis « Bravo ») ; un but
  atteint compté à chaque manche jouée, même perdue ; « Bravo » après chaque manche du mode visible ; égalité peu
  visible ; « BO3 »… ; « Scores » et « Opponent » lus directement dans le fichier des traductions ; code propre au jeu
  dans `GameVariantDialog` ; ni aide ni test. 7 images et la vignette de source inconnue. **Risque** : les mains
  étaient des gants blancs de dessin animé à 4 doigts, très proches du style d'un personnage commercial.
- **Règle du mainteneur (10/11/2026, propositions validées)** : deux modes, « Contre l'ordinateur » (premier à 2, 3 ou
  5 manches gagnées, ou sans fin ; l'ordinateur peut gagner) et « Apprendre la règle » (5 ou 10 bonnes réponses ou
  sans fin, pas de vies, erreur expliquée) ; mains d'OpenMoji avec leur nom ; compte à rebours ; main gagnante qui
  grossit.
- **Fait** : le jeu réécrit (`RockPaperScissorsGame` ; `HandSign` simplifié (règle, signe battu, signe gagnant,
  explication) ; `RockPaperScissorsMode`, `RockPaperScissorsEnd` ; `RockPaperScissorsGameVariant` gardé pour lire les
  anciennes variantes), une boucle en temps réel (durée de fixation lue à chaque pas, délai, Échap, tout retiré à la
  fin). Trois cartes blanches en bas (main OpenMoji et nom), éclairées en jaune pâle quand on les regarde, grisées
  quand elles sont écartées ; anneau commun ; en haut, « Toi » et « Ordinateur » avec un point d'interrogation ou leur
  main. Contre l'ordinateur : « Pierre… », « Papier… », « Ciseaux ! » (0,5 s chacun, à la vitesse des réglages) avec un
  son, les deux poings qui se balancent ; puis l'ordinateur tire son signe, la main gagnante à 125 %, la perdante à
  80 %, « Gagné ! », « Perdu » ou « Égalité » (1,8 s) ; fin du match : « Tu gagnes la partie ! » puis « Bravo », ou
  « L'ordinateur gagne la partie » puis les statistiques. Apprendre la règle : signe de l'ordinateur montré, « Quel
  signe gagne ? » ; bonne réponse : l'explication (« Le papier enveloppe la pierre »), puis une autre ; mauvaise : sa
  carte grisée et l'explication de pourquoi elle perd, ou « Le même signe : égalité ». Messages sous les mains (placés
  là après les captures : les explications passaient sur les mains). Variantes `GroupedGameVariant` (7 : 4 contre
  l'ordinateur, 3 pour apprendre) ; ancienne variante : « BO3 » à 2 manches gagnantes, « BO5 » à 3, « BO7 » et « BO9 »
  à 5 ; visible en 3 ou 5 manches à 5 bonnes réponses, en 10 à 10. Statistiques au format inchangé : une manche compte
  un but à atteindre ; une manche gagnée, ou une bonne réponse du premier coup, un but atteint. Code propre au jeu
  retiré de `GameVariantDialog`. Sons faits par script (`make_rockpaperscissors_sounds.py`). Traductions (6 clés
  retirées, 27 ajoutées), aide, crédits, inventaire, vignette (capture réduite).
- **Vérifications** : `RockPaperScissorsTest` (10 tests : la règle ; signe choisi après une fixation de la durée des
  réglages lue à chaque pas ; compte, signes montrés, manche comptée ; l'ordinateur peut gagner le match, sans
  « Bravo » ; « Bravo » quand le joueur gagne ; apprendre : carte grisée et expliquée, but atteint seulement du premier
  coup ; « Bravo » après 5 bonnes réponses ; cartes côte à côte dans l'écran ; tout retiré à la fin ; variantes de
  chaque mode et anciennes variantes) ; `GameHelpTest` avec le jeu ; captures sans fenêtre regardées ; `build` complet :
  **1 061 tests, 0 échec** ; `allGamesTest` complet : **66 entrées, 0 échec**. **Validé par le mainteneur le
  10/11/2026.**

### Gobelets Pass Pass (`CupsBalls`, code `cups`) — 10/11/2026

- **État des lieux (code)** : une balle rouge montrée sous l'un des 3 ou 5 gobelets, puis un gobelet à la fois glisse
  vers une case libre d'une grille invisible (le lanceur demandait 3 déplacements ; le code en prévoyait sinon 9 ou
  25) ; le joueur fixe le gobelet de la balle. **On ne pouvait pas perdre** (un mauvais gobelet se soulevait à vide,
  et on pouvait en choisir un autre jusqu'à la balle), « Bravo » à chaque manche, sans fin ; aucun but à atteindre
  compté ; limiteurs de score et de temps ; petits gobelets dispersés ; ancien indicateur, sa taille divisée par 100 ;
  durée de fixation lue une fois ; pas de délai ; titre de la fenêtre des variantes en anglais en dur ; une image et
  la vignette de source inconnue ; ni aide ni test. **À garder** : les statistiques reçoivent les places de la balle
  comme zones d'intérêt (`TargetAOI`), pour voir si le regard a suivi le bon gobelet.
- **Règle du mainteneur (10/11/2026, propositions validées)** : gobelets en rangée, échangés deux par deux en arc ;
  Facile 3 gobelets et 5 échanges lents, Normal 4 et 8, Difficile 5 et 12 rapides ; un seul essai par manche (un mauvais
  gobelet se soulève vide, puis le bon montre la balle) ; 3 vies en cœurs ; fin après 3, 5 ou 10 balles trouvées, ou
  sans fin ; zones d'intérêt gardées.
- **Fait** : le jeu réécrit (`CupsAndBalls`, classe interne `Cup` ; `CupsLevel`, `CupsEnd` ; `Ball`, l'ancienne `Cup`,
  `Action`, `PositionCup` et `Strategy` retirés), une boucle en temps réel (durée de fixation lue à chaque pas, délai,
  Échap, plus de limiteurs, tout retiré à la fin). Table en bas ; gobelets rouges à deux rayures blanches, posés à
  l'envers en rangée (largeur jusqu'à 26 % de la hauteur de l'écran) ; balle jaune sous le gobelet, vue quand il se
  soulève ; balle montrée (0,45 s de montée, 0,9 s en haut, 0,45 s de descente) ; échanges de deux gobelets tirés au
  hasard (0,9 / 0,7 / 0,5 s, à la vitesse des réglages), l'un passant devant (plus bas, un peu plus grand), l'autre
  derrière (plus haut), départ et arrivée en douceur, avec un son ; rien ne se choisit pendant les échanges ; anneau
  commun sur le gobelet regardé ; « Perdu ! » à la 3ᵉ erreur, puis les statistiques ; « Bravo » après les balles
  visées. Zones d'intérêt : une à chaque place de la balle (montrée, puis après chaque échange de son gobelet), fermée à
  la suivante, données aux statistiques à la fin comme avant. Variantes `GroupedGameVariant` (12) ; une ancienne
  variante (3 ou 5 gobelets) joue Facile ou Difficile, sans fin. Statistiques au format inchangé (`CupsAndBallsStats`) :
  une manche compte un but à atteindre, une balle trouvée un but atteint. Sons faits par script
  (`make_cups_sounds.py`). Traductions (1 clé retirée, 9 ajoutées), aide, crédits, inventaire, vignette (capture
  réduite).
- **Vérifications** : `CupsAndBallsTest` (9 tests : balle montrée puis échanges à la vitesse des réglages, rien pendant
  les échanges, un gobelet par place ; la balle suit son gobelet, zones d'intérêt données aux statistiques ; gobelet
  choisi après une fixation de la durée des réglages lue à chaque pas ; mauvais gobelet : vie perdue, le bon montre la
  balle, nouvelle manche ; « Perdu ! » après 3 erreurs ; « Bravo » après 3 balles ; rangée dans l'écran aux 3 niveaux ;
  mêmes échanges au rejeu ; variantes et anciennes variantes) ; `GameHelpTest` avec le jeu ; captures sans fenêtre
  regardées ; `build` complet : **1 071 tests, 0 échec** ; `allGamesTest` complet : **66 entrées, 0 échec**. **Validé
  par le mainteneur le 10/11/2026.**

### Magic Potions (`Potions`, code `potions`) — 10/11/2026

- **État des lieux (code)** : une Biboule cliente demande une couleur (un rond de couleur dans sa bulle) ; on verse
  les potions rouge, jaune et bleue dans le chaudron (orange, vert, violet à deux ; noir aux trois) ; une potion hors
  recette fait exploser le chaudron. **Le temps de l'animation était compté en images d'écran, comme s'il y en avait
  toujours 60 par seconde** : sur un écran à 120 ou 144 Hz, le résultat tombait avant la fin de l'animation. Pas de
  fin (« Bravo » puis une autre cliente), ni vies ni score ; limiteurs ; aucune variante ; la demande n'était qu'un
  rond de couleur ; un but à atteindre ajouté à chaque bonne potion d'un mélange ; durée de fixation lue une fois ; pas
  de délai ; ni aide ni test. Images déjà remplacées le 28/10 (fioles, chaudron, décor, bulle par script ; explosion
  OpenMoji ; la Biboule du laboratoire).
- **Règle du mainteneur (10/11/2026, propositions validées)** : même principe ; la bulle avec la couleur et son nom ;
  avec la recette (les potions à verser montrées) ou sans ; 3 vies en cœurs ; fin après 3, 5 ou 10 potions servies ou
  sans fin ; les trois couleurs font du **marron** (comme les peintures), plus du noir.
- **Fait** : le jeu réécrit (`MagicPotions` ; `PotionMix` avec ses recettes ; `PotionsLevel`, `PotionsEnd`,
  `PotionsGameVariantGenerator` ; `Client`, `Explosion` et `Potion` retirés), une boucle en temps réel (durée de
  fixation lue à chaque pas, délai, Échap, plus de limiteurs, tout retiré à la fin). Mêmes images : décor (ou fond uni
  si le décor est désactivé), Biboule et sa bulle en haut à droite (la couleur demandée dessinée derrière le flacon
  transparent, entièrement cachée par la bulle), sous la bulle le nom de la couleur et, avec la recette, les petites
  fioles à verser séparées de « + » ; chaudron en bas à gauche, trois fioles en bas à droite. Une fixation sur une fiole
  (anneau commun) : elle va au-dessus du chaudron, se penche et verse (à mi-chemin, le chaudron prend la couleur du
  mélange, avec un son), puis revient, grisée pour cette cliente ; rien ne se choisit pendant ce temps. Recette
  complète : la cliente saute de joie, une potion servie ; fiole hors recette : le chaudron devient gris, explosion
  (l'animation commune, proportions gardées), une vie perdue ; puis une autre cliente, jamais la même couleur deux fois
  de suite. Variantes `GroupedGameVariant` (8) ; une partie d'avant (sans variante) se joue avec la recette, sans fin.
  Statistiques au format inchangé (`MagicPotionsStats`) : une cliente compte un but à atteindre, une potion servie un
  but atteint. Sons faits par script (`make_potions_sounds.py` : versement, potion servie, explosion). Traductions
  (15 ajoutées), aide, crédits, inventaire, vignette (capture réduite, en `.jpg` comme le menu l'attend).
- **Vérifications** : `MagicPotionsTest` (11 tests : mélanges ; fiole versée après une fixation de la durée des
  réglages lue à chaque pas, à la vitesse des réglages ; cliente servie dans n'importe quel ordre ; couleur du chaudron
  (rouge, violet, marron) ; explosion et vie perdue ; pas deux fois la même fiole ni pendant un versement ; « Perdu ! »
  après 3 explosions ; « Bravo » après 3 potions ; recette montrée seulement avec la recette ; tout retiré à la fin ;
  variantes) ; `GameHelpTest` avec le jeu ; captures sans fenêtre regardées (couleur demandée qui dépassait sous la
  bulle et couleur du chaudron qui dépassait du bord, corrigées ; l'explosion, une image animée, ne s'anime pas dans une
  capture de test) ; `build` complet : **1 083 tests, 0 échec** ; `allGamesTest` complet : **66 entrées, 0 échec**.
  Essayé par le mainteneur (voir ci-dessous).
- **Essai du mainteneur (10/11/2026)** : seule la partie ronde d'une fiole réagissait au regard, pas son col (l'image
  est choisie par ses pixels dessinés). **Fait** : une zone invisible devant chaque fiole, toute la fiole et un peu plus
  large, les zones voisines sans se toucher ; test `shouldLookAtTheWholeFlaskItsNeckToo`. Couleurs : rouge, vert, bleu
  (lumière) ou une 4ᵉ fiole verte ont été discutés ; avec 3 fioles, rouge-jaune-bleu et rouge-vert-bleu donnent le même
  nombre de couleurs (7), et une 4ᵉ fiole verte ne donnerait que 9 couleurs, le vert et le marron se faisant de
  plusieurs façons. **Décision du mainteneur : on garde les 3 fioles rouge, jaune, bleu.** `build` complet : **1 084 tests, 0 échec**. **Validé par le mainteneur le 10/11/2026.**

### Apprends les Maths (`Math101`, une seule carte) — 10/11/2026

- **État des lieux (code)** : 5 cartes du menu (additions, soustractions, multiplications, divisions, toutes les
  opérations ; deux types « + et − » et « × et ÷ » écrits mais jamais proposés). Une opération au tableau, une
  Biboule, 3 cartes dont une juste ; bonne carte : animation de victoire puis une autre opération ; mauvaise carte :
  une erreur, la carte s'efface. **Nombres tirés à partir de 0** (« 0 × 7 », « 0 ÷ 5 ») ; la variante « 3 » des
  multiplications voulait dire « facteurs jusqu'à 3 », pas « table de 3 » ; **mauvaises réponses tirées jusqu'à deux
  fois le plus grand nombre**, souvent trop loin pour s'y tromper ; **une erreur comptée dès le début de la partie** ;
  zones d'intérêt des cartes mal placées (hauteur calculée avec la largeur) ; police du Mac seulement ; pas de fin, ni
  vies ni score ; limiteurs ; ancien indicateur ; pas de délai ; Échap n'arrêtait rien ; 6 images (dont 2 jamais
  utilisées) et la vignette, de source inconnue sauf le tableau (Openclipart) ; ni son, ni aide, ni test.
- **Règle du mainteneur (10/11/2026, propositions validées)** : **une seule carte** « Apprends les Maths » ; une
  mauvaise réponse au choix : la carte grisée et on cherche encore (pas de vies), ou 3 vies (bonne réponse montrée) ;
  **jamais de 0** ; niveaux : additions et soustractions jusqu'à 10, 20 ou 100, multiplications par table (de 2 à 10,
  de 2 à 5, toutes), divisions inverses des tables (toujours justes), mélanges + et −, × et ÷, tout (facile, moyen,
  difficile) ; mauvaises réponses proches ; fin après 5, 10 ou 20 opérations ou sans fin.
- **Fait** : le jeu réécrit (`Math101`, classe interne `Card` ; `MathQuestion`, `MathTopic`, `MathLevel`, `MathEnd`,
  `MathMistakes`, `Math101GameSpecSource`, `Math101GameVariantGenerator` ; retirés : `Card`, `Formula`,
  `RoundDetails`, `MathGameType` et les 5 paires de cartes et de générateurs de variantes). Catalogue : **62 entrées**
  (avant 66). Une boucle en temps réel (durée de fixation lue à chaque pas, délai, Échap, plus de limiteurs, tout
  retiré à la fin). Tableau noir dessiné (cadre en bois, traces de craie, auget avec deux craies), opération écrite à
  la craie avec les signes de l'école (−, ×, ÷) et un « ? » jaune, remplacé par la réponse ; Biboule jaune du Tir à
  côté, qui saute de joie à une bonne réponse ; 3 grandes cartes blanches (éclairées quand on les regarde, anneau
  commun) ; bonne carte verte avec une coche, les autres pâlies ; mauvaise carte : une croix, puis grisée et qui tremble
  (chercher encore) ou rouge, la bonne montrée en vert et une vie perdue (3 vies). Fond de la couleur des anciens jeux
  (bleu pour + et −, vert pour × et ÷, rose pour tout). Jamais deux fois la même opération de suite ; **mauvaises
  réponses proches** (+ et − : 1 à 3 de plus ou de moins, 10 à partir de 15 ; × : les produits voisins dans les
  tables, ou 1 de plus ou de moins ; ÷ : 1 ou 2 de plus ou de moins, ou le diviseur), jamais une de plus et une de
  moins d'autant (après les captures : 75 / 85 / 95 laissait deviner la réponse du milieu). Variantes
  `GroupedGameVariant` (360 : 45 niveaux des 7 sujets, 4 fins, 2 choix pour une erreur) : les niveaux en boutons, puis en bas le sujet, la fin et ce que fait une erreur ; une
  autre variante joue les additions jusqu'à 10, sans fin, en cherchant encore. Statistiques au format inchangé
  (`MathGamesStats`, dossier « Math 101 ») : une opération compte un but à atteindre, une opération réussie un but
  atteint, une mauvaise carte une erreur (plus d'erreur au début) ; une zone d'intérêt par opération, sur la bonne
  carte (avant : le tableau et les cartes, mal placées). Sons faits par script (`make_math101_sounds.py`). Traductions
  (32 ajoutées, dont le nom « Apprends les Maths »), aide, crédits, inventaire, vignette (capture réduite). Les
  raccourcis et la dernière variante gardés pour les 5 anciennes cartes ne servent plus (comme pour Memory).
- **Vérifications** : `Math101Test` (8 tests : opérations de chaque sujet et de chaque niveau, 400 tirages chacun,
  jamais de 0, sommes et tables dans le niveau, divisions justes, mauvaises réponses proches, différentes et jamais
  de part et d'autre de la bonne ; choix après une fixation de la durée des réglages lue à chaque pas, après le délai ;
  jamais deux fois la même opération ; mauvaise carte grisée qu'on ne peut plus choisir, sans vie perdue ; 3 vies,
  bonne réponse montrée, « Perdu ! » sans « Bravo » ; « Bravo » après 5 opérations ; sans fin ; tout retiré à la fin
  et zones d'intérêt fermées ; variantes, niveau d'un autre sujet et ancienne variante) ; `GameHelpTest` avec le jeu ;
  captures sans fenêtre regardées (1920 × 1080 et 1024 × 768 ; « Perdu ! » qui cachait la carte du milieu, mis sur le
  tableau) ; `build` complet : **1 093 tests, 0 échec** ; `allGamesTest` complet : **62 entrées, 0 échec**. **Validé
  par le mainteneur le 10/11/2026.**

### Diviseur (`Divisor`, une seule carte avec Lapins) — 12/11/2026

- **État des lieux (code)** : 2 cartes du menu, Diviseur et Lapins, un seul jeu (`Divisor`, `isRabbit`). Une grande
  image ronde rebondit ; touchée par le regard ou la souris, elle éclate en deux plus petites, 3 fois (15 cibles) ;
  tout éclaté : « Score : 12s », puis les statistiques. Ni variante, ni aide, ni fixation, ni vies. Diviseur montrait
  « Mes images » et en silence les animaux par défaut sans image ; Lapins, 7 dessins sur une prairie (si le fond était
  activé). **Vitesses en pixels** (4 à 6 pixels toutes les 10 ms : deux fois plus vite, en part de l'écran, sur un
  écran 1080p que sur un 4K) ; **les deux nouvelles cibles nées l'une sur l'autre** ; images étirées dans le cercle ;
  **rien d'arrêté** : animations des cibles éclatées jusqu'à la fin, un écouteur de la vitesse d'animation ajouté par
  cible et jamais retiré (un changement de vitesse relançait les cibles disparues), rien d'arrêté par l'engrenage ;
  « Score » écrit en dur ; temps compté avec les attentes ; explosion de 30 points de 2 pixels ; correction de position
  sans effet dans `createChildren` ; `coeur.png` et `explosion.png` lus par aucun code ; vignettes anciennes.
- **Règle du mainteneur (12/11/2026, propositions validées)** : **une seule carte** « Diviseur », Lapins devient un
  thème (Lapins, Animaux, Mes images) ; éclater dès qu'on touche ou après une fixation ; Facile 2 divisions (7 cibles,
  hauteur de l'écran en 5 s), Normal 3 (15, 3 s), Difficile 4 (31, 2 s), la plus petite cible à au moins un dixième de
  la hauteur de l'écran ; « Bravo » et le temps à la fin, pas de vies ni de pénalité ; **lapins gardés s'ils respectent
  la licence** (voir Images).
- **Images (licence)** : les métadonnées Photoshop des 7 lapins et de la prairie disent qu'ils ont été dessinés à partir
  d'un document neuf (créé le 25/01/2018, la prairie le 27/01/2018) jusqu'en avril 2018, et que les autres documents
  insérés sont tous des documents Photoshop créés entre le 27/01 et le 24/03/2018, pendant le travail sur le jeu (les
  lapins sont commités le 24/03/2018 à 21 h 55 par kuhlkrein, contributeur de GazePlay). **Fait** : aucun document
  d'un autre logiciel ni d'une autre période. **Hypothèse** : dessins faits pour le projet, comme les Biboules du même
  auteur, gardées le 30/10 ; une image recopiée à la main ou collée depuis un navigateur ne laisserait pas de trace.
  **Risque** : faible, le même que pour les Biboules. Crédités comme dessins du projet (`outils/ressources/README.txt`,
  licence affichée, inventaire).
- **Fait** : le jeu réécrit (`Divisor`, classe interne `Target` ; `DivisorTheme`, `DivisorTouch`, `DivisorLevel`,
  `DivisorGameVariantGenerator` ; retirés : `Target`, `RabbitsGameSpecSource`, `RabbitsGameLauncher`, `coeur.png`,
  `explosion.png`, la vignette `rabbits.png`). Catalogue : **61 entrées** (avant 62). Une boucle en temps réel (vitesse
  en part de la hauteur de l'écran, vitesse d'animation des réglages, arrêt pendant l'engrenage, délai des réglages au
  début, durée de fixation lue à chaque pas, sortie de moins de 0,3 s tolérée comme dans Ninja, tout retiré à la fin).
  Rebonds bornés à l'écran. Une cible qui vient de naître ne peut pas éclater pendant 0,6 s (le regard est encore là
  où était la grande). Les deux moitiés partent en sens opposés, en travers du chemin de la grande, écartées dès leur
  naissance. Tailles : rayon 1/6 de la hauteur, × 0,7 à chaque division, jamais sous 1/20 (un dixième de la hauteur
  de diamètre). Lapins dessinés entiers (proportions gardées, un peu agrandis : les dessins ont des marges
  transparentes) ; animaux et Mes images en rond avec un bord blanc, sans déformation ; prairie pour tous les thèmes,
  sans le réglage du fond. Éclatement : l'image grossit et s'efface, 14 confettis, un « pop » des Bulles. Pastille
  « Éclatées : n / total » en haut à droite ; à la fin, « Temps : n s » (temps de jeu, sans le délai ni l'engrenage),
  « Bravo » puis les statistiques. Plus de limiteurs. Variantes `GroupedGameVariant` (18 : les niveaux en boutons, puis
  en bas le thème et la façon d'éclater) ; sans variante (anciens raccourcis) : Lapins, dès qu'on touche, Normal.
  Statistiques au format inchangé (`DivisorStats`, dossier « divisor », comme avant pour les deux cartes) : un but à
  atteindre par cible, un but atteint par cible éclatée. Traductions (7 ajoutées), aide, crédits, inventaire, vignette
  (capture, lapins placés à la main). Les raccourcis et la dernière variante gardés pour la carte Lapins ne servent plus
  (comme pour Memory et Apprends les Maths).
- **Vérifications** : `DivisorTest` (21 tests : cibles de chaque niveau, tailles jamais trop petites, vitesse en part
  de l'écran quelle que soit sa taille, cibles toujours dans l'écran, moitiés écartées en sens opposés, éclatement dès
  qu'on touche, attente de 0,6 s d'une nouvelle cible, délai des réglages, fixation des réglages lue à chaque pas,
  courte sortie tolérée, fin avec « Bravo » et le temps, lapins non déformés, animaux en rond, Mes images vide ou non,
  tout retiré à la fin, variantes) ; `GameHelpTest` avec le jeu ; captures sans fenêtre regardées
  (`build/game-screenshots/apres/divisor`).
  `build` complet : **1 110 tests, 0 échec** ; `allGamesTest -PallGamesOnly=Divisor -PallGamesRepeat=5` : **5 lancements,
  0 échec** (12/11/2026). **Essayé et validé par le mainteneur le 12/11/2026.**

### Dés (`Dice`) — 12/11/2026

- **État des lieux (code)** : un outil de lancer, 1 à 6 dés 3D (`DiceRoller`, commun avec les Petits chevaux et le Jeu
  de l’oie) ; une fixation sur le bouton lance tous les dés, une fixation sur un dé ne relance que lui ; le total en
  grand. Ni but, ni fin, ni aide, ni test. **Un dé pouvait être relancé pendant que tous roulaient** (total affiché
  deux fois, bouton réactivé trop tôt) ; un but atteint par lancer mais aucun à atteindre ; ancien indicateur sur les
  dés (`ProgressPane`), anneau sur le bouton ; total dans la police du système ; rien d’arrêté par le menu, pas de
  délai ; deux copies du jeu (nouvelle partie et rejeu) ; `dispose()` vide ; variante « Choose number of dices » en
  anglais. `roll.png`, la vignette, la texture des faces et le son du lancer de source inconnue (2019).
- **Règle du mainteneur (12/11/2026, propositions validées)** : deux modes sur une carte, **Compter les points** (un
  vrai jeu : les dés roulent, 3 cartes, le bon total ; comme Apprends les Maths : mauvais totaux proches, chercher
  jusqu’à trouver ou 3 vies, fin après 5 / 10 / 20 ou sans fin ; Facile 1 dé, Normal 2, Difficile 3) et **Lancer les
  dés** (l’outil, 1 à 6 dés, un dé seul relancé en mode Lancer seulement) ; rien ne se relance pendant un lancer ;
  anneau partout ; arrêt pendant le menu, délai ; dés 3D gardés sur un tapis dessiné ; total en grande carte ; bouton
  dessiné ; ressources refaites, **texture des faces comprise** (commune avec les Petits chevaux et le Jeu de l’oie,
  même disposition des faces).
- **Fait** : le jeu réécrit (`Dice`, classes internes `Spot` et `Card` ; `DiceMode`, `DiceLevel`, `DiceEnd`,
  `DiceMistakes` ; `DiceGameVariantGenerator` et `DiceGameLauncher` refaits). Une boucle en temps réel (fixation lue à
  chaque pas, délai, Échap, durée du lancer comptée par le jeu : 1,6 s). Tapis vert dessiné (plus clair au milieu,
  surpiqûre), ombre sous chaque dé, bouton rond orange avec un dé et « Lancer » dessous ; en mode Lancer, « Total : n »
  en grand en haut ; en mode Compter, « Combien de points ? » puis 3 grandes cartes (éclairées quand on les regarde,
  coche verte, croix et carte grisée qui tremble, ou rouge et une vie perdue avec le bon total montré), « Trouvés : n /
  total », cœurs ; « Perdu ! » puis les statistiques, « Bravo » à la fin. Mauvais totaux à 1 à 4 du bon, dans les
  totaux possibles, jamais de part et d’autre de lui d’autant. Statistiques (« dice », format inchangé) : en mode
  Compter, un but à atteindre par lancer, un but atteint par total trouvé, une erreur par mauvaise carte ; en mode
  Lancer, un but à atteindre et atteint par lancer. Variantes `GroupedGameVariant` (24 pour compter, 6 pour lancer) ;
  une ancienne variante « IntGameVariant:n » lance n dés. **Fenêtre des variantes** (`GameVariantDialog`, commune) :
  elle n’affiche que les rangées du mode choisi qui ont au moins deux valeurs (en mode Lancer, ni fin ni erreurs), et
  la variante lancée garde la valeur unique des rangées cachées ; aucun changement pour les autres jeux (même
  disposition, tests existants verts). Texture des faces (`common/images/dice.png`) et son du lancer redessinés par
  script, 2 sons du jeu ; `roll.png` plus lu par Dés (le Jeu de l’oie le lisait encore : retiré à sa revue, le même jour) ; clé « Choose number of dices » retirée ; 22 traductions, aide, crédits,
  inventaire. Vignette composée par `make_dice_images.py` : **les captures sans fenêtre (Monocle) ne dessinent pas
  les dés 3D** (fait constaté ; ils s’affichent dans une vraie fenêtre, comme aux Petits chevaux).
- **Vérifications** : `DiceTest` (14 tests : mauvais totaux proches pour 1 à 3 dés, lancer après la fixation des
  réglages et 3 cartes avec le bon total, délai, carte grisée et chercher encore, 3 vies puis « Perdu ! » sans
  « Bravo », « Bravo » après 5 totaux, chaque face d’un dé sortie en 60 lancers, rien ne se relance pendant un lancer,
  un dé seul en mode Lancer et pas en mode Compter, fixation lue à chaque pas, tout retiré à la fin, variantes et
  ancienne variante) ; `GameVariantDialogTest.shouldShowOnlyTheRowsOfTheChosenGroup` ; `GameHelpTest` avec le jeu ;
  captures sans fenêtre regardées (tapis, bouton, anneau, cartes, total ; sans les dés 3D). **Essayé et validé par le
  mainteneur le 12/11/2026.**

### Jeu de l’oie (`GooseGame`) — 12/11/2026

- **État des lieux (code)** : plateau en spirale de 63 cases, 2 à 5 personnes à tour de rôle (pas d’ordinateur), 2 dés
  3D lancés par une fixation, pions Biboules (les anciennes de Biboule Jump) ; oies (rejouer le même nombre), pont
  7 → 32, auberge 19 (2 tours), puits 31 et prison 52 (jusqu’au passage d’un autre pion), tête de mort 58 (départ),
  63 exactement. **La partie se bloquait après une victoire** (`winner` → `dispose()`, ni statistiques ni tour suivant) ;
  **tous les pions bloqués : `launch()` rappelé, tout ajouté une deuxième fois** ; la somme des dés ajoutée aux buts
  atteints, aucun but à atteindre ; messages « Joueur 2 » empilés (4,3 s chacun) dans la police du système, 3 s
  d’animation à chaque tour ; rien d’arrêté par le menu, pas de délai ; décalage des pions en pixels fixes ; deux copies
  du jeu ; `dispose()` retirait « le dernier élément » ; « Choose number of players » en anglais. Plateau, vignette,
  6 sons et `roll.png` de source inconnue (2019).
- **Règle du mainteneur (12/11/2026, propositions validées)** : contre 1 à 3 ordinateurs ou 2 à 4 joueurs, comme aux
  Petits chevaux ; règles classiques (les cases spéciales actuelles, tous libérés si tous attendent) ou simples (les oies
  et la fin exacte) ; « Bravo » si une personne gagne, puis les statistiques ; un message à la fois, avec la couleur du
  pion ; plateau redessiné par script sur les mêmes positions, flèche du retour à la place de la tête de mort ; Biboules
  du Tir ; bouton dessiné ; sons refaits ; arrêt pendant le menu, délai, anneau.
- **Fait** : le jeu réécrit (`GooseGame`, classe interne `Pawn` ; `GooseBoard` (les cases et le chemin, avec le recul
  après 63), `GooseRules`, `GoosePlayers` ; retirés : `Square` et ses 6 sous-classes, `Pawn`, `GooseGameStats`). Une boucle
  en temps réel : tours, sauts de case en case (0,28 s, en arc, à la vitesse d’animation des réglages), saut du pont et
  du retour, ordinateur qui lance après 1 s, durée du lancer comptée par le jeu, pause pendant le menu. Le pion qui arrive
  sur le puits ou la prison, ou qui y passe, libère celui qui attendait (règle classique). Bandeau en haut : la Biboule du
  tour et son nom (« Toi » contre l’ordinateur), et une seule phrase (« À toi : lance les dés ! », « Une oie ! Bleu avance
  encore de 4 »…). Pions sur un socle blanc cerclé de leur couleur, plus petits et autour du centre quand ils partagent
  une case. Fin : « Tu as gagné ! », « L’ordinateur a gagné » ou « Bleu a gagné ! » 2,4 s, puis « Bravo » (une personne)
  et les statistiques. Statistiques (« goosegame », format inchangé) : un but à atteindre par tour d’une personne, un but
  atteint par son lancer (avant : la somme des dés). Variantes `GroupedGameVariant` (12 : qui joue en boutons, les règles
  en bas) ; une ancienne variante « IntGameVariant:n » donne n personnes (4 au plus), règles classiques. `roll.png`
  retiré ; 12 anciennes clés de traduction retirées, 31 ajoutées ; aide, crédits, inventaire, vignette (capture). Les
  anciennes Biboules (`data/biboulejump/biboules`) restent pour les Bouteilles.
- **Vérifications** : `GooseGameTest` (13 tests : chemin et recul après 63, cases des deux règles, lancer après la
  fixation des réglages puis tour suivant, oies en chaîne (1 + 4 → 17), pont et retour au départ, auberge (2 tours
  passés), puits libéré au passage d’un autre pion, tous libérés quand tous attendent, pièges ignorés en règles simples,
  63 exactement puis « Bravo », l’ordinateur lance seul et gagne sans « Bravo », tout retiré à la fin, variantes et
  ancienne variante) ; `GameHelpTest` avec le jeu ; captures sans fenêtre regardées (plateau, pions sur leur socle,
  bandeau, bouton et anneau ; sans les dés 3D). `build` complet local arrêté faute de mémoire (12/11) : d’abord un
  `OutOfMemoryError` des tests de `gazeplay-games` (4 Go), d’où **une seule texture de dé pour tous les dés**
  (`DiceRoller` la chargeait deux fois par dé, environ 13 Mo chaque fois) et le plateau du Jeu de l’oie chargé une
  fois ; puis le PC lui-même à court de mémoire. **Décision du mainteneur (12/11/2026)** : en local, seulement les tests
  ciblés de ce qu’on vient de faire ; les tests généraux sur GitHub une fois poussé. Tests ciblés verts (Jeu de l’oie,
  Dés, Petits chevaux, `DiceRollerTest`, `gazeplay-games-commons`) ; `allGamesTest` du Jeu de l’oie, des Petits chevaux
  et de Dés : 3 lancements chacun, 0 échec.
- **Essai du mainteneur (12/11/2026)** : le nouveau dé (texture, son) va bien dans les Petits chevaux et le Jeu de
  l’oie ; **la Biboule n’était pas centrée sur son socle**. Cause : le corps d’une Biboule est à 56 % de la hauteur de
  son image (les ailes au-dessus ; mesuré sur les 4 images), le calcul le mettait plus haut. **Fait** : le centre du corps
  sur le centre du socle ; test `shouldCenterTheBodyOfTheBibouleOnItsBase` (14 tests) ; vignette refaite. **Validé par
  le mainteneur le 12/11/2026.**

### Identifier les lettres (`Letters`) — 12/11/2026

- **État des lieux (code)** : une lettre demandée (écrite, puis dite par une voix d’homme ou de femme), une grille de
  2 × 2, 2 × 3 ou 3 × 3 blocs de couleur sur une image ; un bloc de la lettre disparaît après une fixation ; tout trouvé,
  l’image puis une nouvelle manche, sans fin. **Un bloc se décalait d’une demi-taille chaque fois que le regard le
  quittait** (animation de sortie fausse) ; environ 60 % des blocs de la lettre demandée ; rien pour un mauvais bloc
  (ni retour, ni erreur) ; aucun but à atteindre ; statistiques dans le dossier « blocs », celui du jeu Blocs ; police
  du Mac seulement, lettres de 250 pixels, couleurs tirées hors du rejeu, consigne placée de travers puis effacée,
  « Choisissez la Lettre » ; ancien indicateur ; rien d’arrêté par le menu ; deux copies du jeu ; `dispose()` ne retirait
  rien ; « Mes images » en silence ; ni aide ni test. 208 voix, la vignette et 26 images inutilisées de source inconnue.
- **Règle du mainteneur (12/11/2026, propositions validées)** : la lettre en grand dans un bandeau, dite, avec un bouton
  pour réécouter ; une bonne carte se retourne et découvre un morceau de l’image ; une mauvaise tremble en rouge, dit sa
  lettre et compte une erreur ; toutes trouvées : toute l’image, « Bravo » à la fin ; fin après 3, 5 ou 10 images ou
  sans fin ; Facile 6 cartes et une lettre qui ne ressemble pas, Normal 12 cartes et 3 lettres, Difficile 20 cartes avec
  les lettres qui se ressemblent ; capitales, minuscules (Andika) ou les deux ; Animaux ou Mes images ; dossier des
  résultats « letters » ; **voix gardées si leur licence le permet** (voir ci-dessous).
- **Voix (licence)** : **Fait** : les 208 fichiers sont en 22 050 Hz, mono, 48 kbit/s, encodés par LAME 3.99, ajoutés
  par une contributrice en 2019 (« Literacy Game (with sounds) ») sans source ni licence. **Hypothèse** : c’est le format
  de sortie de certains services de synthèse vocale (par exemple Amazon Polly, directement ou par un site tiers) ;
  rien ne le prouve. **Risque** : les conditions d’un tel service ne permettent pas forcément de les redistribuer sous
  GPL. La licence n’a donc pas pu être confirmée. **Décision du mainteneur (12/11/2026)** : on les garde pour
  l’instant ; **issue #1741** pour les remplacer plus tard en restant dans la licence (enregistrement au laboratoire
  sous CC0 ou CC BY, synthèse libre hors ligne par un script, eSpeak NG ou une voix Piper de licence vérifiée,
  prononciations de Lingua Libre ; et une seule phrase « Trouve la lettre… » suivie de la lettre, pour 108 fichiers au
  lieu de 208).
- **Fait** : le jeu réécrit (`Letters`, classes internes `Spot` et `Card` ; `LettersLevel`, `LettersCase`,
  `LettersPictures`, `LettersEnd` ; `Bloc` retiré). Une boucle en temps réel (fixation lue à chaque pas, délai, Échap).
  Image coupée pour remplir la grille, sans déformation, sous des cartes arrondies aux couleurs douces (tirées dans le
  rejeu) ; lettres en Fredoka (capitales) ou Andika (minuscules, « a » et « g » comme à l’école) ; une carte fausse ne
  se rechoisit qu’après avoir été quittée. Lettres qui se ressemblent : une table pour les minuscules (b d p q, m n, u v
  w…) et une pour les capitales (C G O Q, E F, P R B, M N W…), selon l’écriture choisie (les deux pour « capitales et
  minuscules ») ; **à la première capture, un « G » était proposé avec des « O » en Facile** (la table ne connaissait
  que les minuscules), corrigé et testé. Une lettre jamais deux fois de suite. Statistiques (format inchangé,
  `LettersGamesStats`) : dossier « letters » (avant « blocs », les anciens résultats y restent), un but à atteindre et
  atteint par image, une erreur par mauvaise carte. Variantes `GroupedGameVariant` (72 : les niveaux en boutons, puis en
  bas les images, l’écriture et la fin) ; une ancienne variante « DimensionGameVariant » donne un niveau (2 × 2 facile,
  2 × 3 normal, 3 × 3 difficile). Clé « Choose the Letter » retirée, 11 ajoutées ; aide, crédits, inventaire, vignette.
  Le son de la fin est celui du Jeu de l’oie (`data/goosegame/sounds/win.wav`).
- **Vérifications** : `LettersTest` (12 tests : cartes et lettres de chaque niveau, lettres qui se ressemblent selon
  l’écriture, écriture des cartes, question dite et redite, carte trouvée après la fixation des réglages, erreur puis
  carte rechoisie seulement après l’avoir quittée, image découverte puis nouvelle lettre, « Bravo » après 3 images,
  délai, Mes images vide, tout retiré à la fin, variantes et anciennes variantes) ; `GameHelpTest` avec le jeu ; captures
  sans fenêtre regardées (Normal en minuscules, Difficile en capitales et minuscules, vignette). **Essayé et validé par
  le mainteneur le 12/11/2026.**

### Point par point (`DotToDot`) — 12/11/2026

- **État des lieux (code)** : des points numérotés à relier dans l’ordre par des fixations, en revenant au 1 ; 40
  figures de 3 à 11 points en 8 niveaux, sans fin ; 4 variantes : nombres, ordre et leur version dynamique (niveau qui
  monte avec peu d’erreurs). **« Nombres » et « ordre » étaient le même jeu** (aucune différence dans le code) ;
  **regarder un point déjà relié comptait une erreur**, une vraie erreur ne montrait rien ; on pouvait commencer au
  point 2 ; figures déformées hors 16:9 (largeur et hauteur mises à l’échelle séparément), points et nombres de taille
  fixe sur les traits ; aucune récompense ; deux buts à atteindre par figure ; rejeu avec une autre graine ; le
  dynamique ne redescendait jamais au niveau 0 ; ancien indicateur ; rien d’arrêté par le menu ; ni aide ni test.
  Figures pauvres (triangles, carrés, trois poissons presque identiques), sans nom ; `background.png` tout blanc et
  inutilisé ; vignette de source inconnue.
- **Règle du mainteneur (12/11/2026, propositions validées)** : un bon point trace le trait, un mauvais tremble et
  compte une erreur (pas de vies), les points reliés sont ignorés, le dernier trait se trace seul ; le dessin se colore
  et son nom s’affiche ; nombres ou lettres ; Facile 4 à 7 points (le suivant aide), Normal 8 à 12, Difficile 13 à 20 ;
  **un niveau progressif** (Facile, puis le niveau suivant après 3 dessins de suite sans erreur) ; fin après 3, 5 ou 10
  dessins ou sans fin ; liste des figures validée.
- **Fait** : le jeu réécrit (`DotToDot`, classe interne `Dot` ; `DotFigure` (lecture de `figures.json`), `DotLevel`,
  `DotLabels`, `DotEnd` ; `DotEntity` retiré ; `DotToDotGameVariant` gardé seulement pour lire les anciennes variantes).
  24 figures nommées faites par script (8 par niveau : cerf-volant, maison, diamant, glace, bateau, sapin, poisson,
  drapeau ; étoile, cœur, champignon, fusée, camionnette, chat, feuille, chalet ; grand sapin, voiture, château,
  papillon, étoile magique, avion, fleur, bonhomme de neige ; le bonhomme de neige refait après la première planche, il
  ressemblait à une bouteille). Une boucle en temps réel (fixation lue à chaque pas, délai, Échap). Figure dans une
  boîte qui garde ses proportions, entre le bandeau du score et le nom du dessin (après les captures : le nom couvrait le
  bas du cœur, des points sortaient de l’écran) ; disques aussi grands que possible sans se toucher ; traits qui se
  tracent (0,25 s) ; dessin qui se colore en 0,6 s et « C’est un poisson ! ». Statistiques (« dotToDot », format
  inchangé) : un but à atteindre et atteint par dessin, une erreur par mauvais point. Variantes `GroupedGameVariant`
  (32 : les niveaux en boutons, puis en bas nombres ou lettres et la fin) ; anciennes variantes : normal, ou progressif
  pour les « dynamiques ». 4 anciennes clés retirées, 33 ajoutées ; aide, crédits, inventaire, vignette (capture d’un
  dessin fini). Sons repris des Bulles (point relié), de Dés (mauvais point) et du Jeu de l’oie (dessin fini).
- **Vérifications** : `DotToDotTest` (11 tests : 24 figures nommées, 8 par niveau, points dans leur boîte, premier point
  après la fixation des réglages puis trait, mauvais point compté et point relié ignoré, dessin fini et nommé puis un
  autre, aide en Facile seulement, progressif qui monte après 3 dessins sans erreur, proportions gardées en 4:3, délai,
  « Bravo » après 3 dessins, tout retiré à la fin, variantes et anciennes variantes) ; `GameHelpTest` avec le jeu ;
  captures sans fenêtre regardées. **Essayé et validé par le mainteneur le 12/11/2026. Le groupe 8 est terminé.**

### Gribouille (`Scribble`) — 12/11/2026

- **État des lieux (code)** : un cadre noir des deux tiers de la fenêtre (dimensionné sur toute la fenêtre, pas sur la
  zone de jeu), dans lequel le regard ou la souris trace des segments : **un point de regard sur cinq**, sans lissage,
  d’où un trait en ligne brisée ; la couleur changeait à chaque entrée dans le cadre (arc-en-ciel), et **chaque entrée
  comptait un but** ; rien d’autre à faire : ni couleur à choisir, ni gomme, ni épaisseur, ni nouvelle feuille, ni moyen
  de garder le dessin ; pas de délai, rien d’arrêté par le menu ; ni variante, ni aide, ni test ; vignette de source
  inconnue. Classes `DrawApplication`, `DrawBuilder` et 3 « pickers » de couleur (dont un aléatoire jamais utilisé).
- **Règle du mainteneur (12/11/2026, propositions validées)** : une feuille claire qui remplit la zone de jeu ; une
  barre d’outils de boutons ronds choisis par fixation (8 couleurs, gomme, 3 épaisseurs, « Nouvelle feuille », « Garder
  mon dessin ») ; le crayon se lève quand le regard quitte la feuille ; trait lissé avec tous les points du regard ;
  variantes Palette ou Arc-en-ciel, feuille blanche ou tableau noir ; un but par feuille finie ; dessins gardés dans un
  dossier `dessins` du dossier GazePlay, avec un réglage ; les règles habituelles (Échap, délai, anneau, aide, tests,
  vignette).
- **Fait** : le jeu réécrit (`Scribble`, classes internes `Pen` et `Tool` ; `ScribbleMode`, `ScribbleBackground`,
  `ScribbleGameVariantGenerator` ; `DrawApplication`, `DrawBuilder`, `ColorPicker`, `RainbowColorPicker` et
  `RandomColorPicker` retirés). Un `Canvas` aux dimensions entières (l’image gardée a la taille de la feuille), coins
  arrondis ; barre d’outils de 2 colonnes à droite, centrée en hauteur (7 rangées en Palette, 3 en Arc-en-ciel). Lissage
  par moyenne mobile exponentielle, à part pour le regard (0,35) et la souris (0,8) ; nouveau trait après 0,35 s sans
  point (un clignement) ou à la sortie de la feuille ; la gomme peint la couleur du papier, deux fois plus large ; en
  Arc-en-ciel, la teinte avance avec la distance tracée. Une boucle en temps réel (fixation lue à chaque pas, délai des
  réglages, Échap). « Garder mon dessin » : PNG `gribouille_aaaa-mm-jj_hh-mm-ss.png` (suffixe `-2`, `-3`… si le nom
  existe) dans `Documents\GazePlay_Learning\dessins` (`GazePlayDirectories.getDrawingsDirectory`), écrit par ImageIO
  sans `javafx.swing` ; son de victoire du Jeu de l’oie et message 2,5 s. Réglages, Dossiers : ligne « Mes dessins
  (Gribouille) » avec un bouton « voir dossier » (mode Jeux seulement). Statistiques (« Scribble », format inchangé) :
  un but à atteindre par feuille, atteint une fois si elle a été dessinée (nouvelle feuille ou dessin gardé).
  Variantes `GroupedGameVariant` (4 : la feuille en boutons, en bas le dessin) ; sans variante (ancien raccourci) :
  Palette sur feuille blanche. 8 clés ajoutées ; aide, inventaire, vignette (capture d’une maison au soleil).
- **Vérifications** : `ScribbleTest` (11 tests : délai, trait lissé de la couleur de l’encre, crayon levé après un
  silence, regard et souris séparés, outil choisi après la fixation et pas si le regard part, gomme sur tableau noir,
  couleur qui change en Arc-en-ciel, une feuille dessinée comptée une fois, dessin gardé dans `dessins` (nom, taille,
  couleurs, message) puis effacé, tout retiré à la fin, variantes) ; `GameHelpTest` avec le jeu ;
  `ConfigurationContextTest` (ligne « Mes dessins » en mode Jeux, absente en mode Évaluations) ; captures sans fenêtre
  regardées (barre d’outils centrée en Arc-en-ciel après la première capture) ; SpotBugs sans alerte (2 corrigées : division
  entière et test d’imparité). **Essayé et validé par le mainteneur le 12/11/2026**, commité.

### Cartes à gratter (`ScratchCard`) — 12/11/2026

- **État des lieux (code)** : pas de jeu à lui : `ScratchCardGameLauncher` lançait **Blocs** avec d’autres réglages,
  une grille de **100 × 100 rectangles** (10 000 nœuds) de la couleur du thème (blanc ou noir) sur tout l’écran ; le
  regard ou la souris retirait un disque d’environ 10 cases autour de la case où il **entrait** : disque **écrasé en
  ovale** (cases de 19 × 11 px en 1920 × 1080), rien de gratté entre deux points éloignés ; cases retirées seulement
  poussées hors de l’écran (les 10 000 nœuds restaient, chacun avec son filtre de regard ; lourd, hypothèse non
  mesurée) ; à 60 % la transition de victoire et une autre image, sans fin ; **aucun but à atteindre compté** (« Nb Goals »
  à 0 dans `info-game.csv`) ; ni délai, ni pause, `dispose()` vide, limiteurs non démarrés au rejeu ; images du dossier
  commun avec repli sur les animaux, sans variante ; ni son, ni aide, ni test ; vignette de source inconnue.
- **Règle du mainteneur (12/11/2026, propositions validées)** : un vrai jeu à part (Blocs reste tel quel jusqu’à sa
  revue) ; une carte à gratter au centre, couche argentée seulement ; un grattoir rond qui suit le regard, lissé, et
  gratte tout le long du chemin ; **60 %** gardé ; le reste fond, étoile et « Bravo ! », carte suivante ; un but par
  carte ; variantes Animaux ou Mes images, petit / moyen / gros grattoir, fin après 3 / 5 / 10 cartes ou sans fin ; sans
  variante (ancien raccourci) : Animaux, grattoir moyen, sans fin ; les règles habituelles.
- **Fait** : le jeu écrit (`ScratchCard`, classe interne `Pen` ; `ScratchCardPictures`, `ScratchCardBrush`,
  `ScratchCardEnd`, `ScratchCardGameVariantGenerator` ; `ScratchcardGamesStats` gardé, Blocs inchangé). Carte aux
  proportions de l’image (entre 0,6 et 2,2, sinon recadrée), coins arrondis, sous la pastille « Cartes : n / total ».
  La couche est peinte une fois (dégradé argenté, grain fin, étoiles et « ? ») puis gardée en image : **le grattoir rend
  ses pixels transparents**, avec un bord doux d’un pixel et demi (première version par `clearRect` dans une découpe :
  rien n’était effacé avec le rendu des tests). Lissage comme dans Gribouille (regard 0,35, souris 0,8), un disque tous
  les 0,3 rayon le long du chemin, grattoir levé après 0,35 s sans point ou à la sortie de la carte ; rayon de 4,5 %,
  7 % ou 10 % de la hauteur de l’écran. Part grattée comptée sur une grille de 64 colonnes (centres des cases
  découverts). Son de grattage au plus toutes les 0,2 s pendant qu’on gratte, son de découverte ; la couche fond en
  0,5 s, puis étoile et « Bravo ! » en bas de la carte pendant 2 s (après les captures : au milieu, ils cachaient
  l’image découverte). Une boucle en temps réel (délai des réglages, Échap). Statistiques (« Scratchcard », **format
  inchangé**) : un but à atteindre par carte (« Nb Goals » et les colonnes « shot » sont maintenant remplis), un but
  atteint par carte découverte ; les fichiers déjà produits ne changent pas. Variantes `GroupedGameVariant` (24 : les
  images en haut, la taille du grattoir en boutons, la fin en bas). 11 clés ajoutées ; aide, crédits, inventaire,
  vignette (capture d’une carte à moitié grattée).
- **Vérifications** : `ScratchCardTest` (8 tests : délai, grattage lissé tout le long du chemin et grattoir rond, levé
  après un silence, carte découverte à 60 % (pas toute la carte grattée), fonte, récompense puis nouvelle carte couverte,
  son de grattage espacé, « Bravo » après 3 cartes, tout retiré à la fin, variantes et ancien raccourci) ; `GameHelpTest`
  avec le jeu ; SpotBugs sans alerte ; captures sans fenêtre regardées.
- **Essai du mainteneur (12/11/2026)** : la carte se découvrait trop tôt (« c'est le plaisir du jeu de gratter ») et il
  voulait contrôler une pièce pour gratter. **Fait** : `TO_UNCOVER` à **90 %** ; une **pièce dorée** dessinée par le jeu
  (dégradé, bord cranté, étoile frappée, reflet, ombre douce, un peu penchée), du rayon du grattoir, qui attend au milieu
  de chaque nouvelle carte puis suit le grattoir (position lissée) et gratte exactement sous elle ; cachée pendant la
  découverte. Variantes renommées « Petite / Moyenne / Grosse pièce » (mêmes clés), aide mise à jour, vignette refaite
  avec la pièce. `ScratchCardTest` : 10 tests (dont la carte encore couverte à 60 % et la pièce qui suit le grattoir) ;
  SpotBugs sans alerte. **Essayé et validé par le mainteneur le 12/11/2026.**

### Cartes magiques (`MagicCards`) — 12/11/2026

- **État des lieux (code)** : des cartes face cachée (2 × 2, 2 × 3, 3 × 2, 3 × 3), une seule cachant une image (dossier
  commun, repli sur les animaux, sans variante) ; une fixation retourne une carte : une mauvaise montre une croix rouge
  (`error.png`, Flaticon CC BY 3.0, attribution absente de la licence) puis s’efface en 2 s ; la bonne fait disparaître
  les autres, grossit au centre, transition de victoire, nouvelle manche, sans fin. Dos des cartes `red-card-game.png`
  de source inconnue (`blue-card-game.png` lu par aucun code). Cartes de 90 % de la hauteur plus 30 px par rangée :
  **en 3 rangées la grille dépassait** sous 900 px de haut ; **lignes et colonnes des variantes inversées** (la
  largeur passée comme nombre de lignes) ; zoom instantané de 10 % au survol, ancien `ProgressIndicator` ; aucun but à
  atteindre, aucune erreur comptée ; animations non arrêtées par le menu, filtres de regard jamais retirés ; ni aide ni
  test ; vignette de source inconnue.
- **Règle du mainteneur (12/11/2026, propositions validées)** : le style de Memory ; une mauvaise carte montre une face
  vide avec une croix, compte une erreur (pas de vies) et reste retournée, grisée ; la bonne : les autres s’effacent,
  l’image grandit au milieu, étoile et « Bravo ! », manche suivante ; **un mode Magique en plus** (l’image montrée sur
  sa carte, les cartes retournées puis mélangées sous les yeux, à retrouver) ; 3 (nouveau, sur une rangée), 4, 6 ou 9
  cartes ; Animaux ou Mes images ; fin après 3, 5 ou 10 images ou sans fin ; anciennes grilles lues comme 4, 6, 6 et 9
  cartes, Chercher, Animaux, sans fin.
- **Fait** : le jeu réécrit (`MagicCards`, classe interne `Card` ; `MagicCardsMode`, `MagicCardsPictures`,
  `MagicCardsCount`, `MagicCardsEnd` ; `Card.java` retiré). Cartes de 3 de large pour 4 de haut, aussi grandes que
  possible sous le bandeau (au plus 70 % de sa hauteur, pour la place des arcs), dessinées autour de leur centre ; dos
  de Memory (couleur principale, cadre, « ? »), face claire avec l’image ou une croix ; anneau autour de la carte (de la
  couleur du « ? » sur le dos) ; retournement en 0,35 s (la carte s’amincit, change de côté, s’élargit). Une boucle en
  temps réel (fixation lue à chaque pas, délai, Échap) ; rien ne se choisit pendant que l’image est montrée, que les
  cartes bougent ni pendant la récompense. Magique : l’image montrée 2 s (et pendant le délai du début), la carte se
  retourne, puis 4, 5, 6 ou 7 échanges (selon 3, 4, 6 ou 9 cartes) de 0,55 s, deux cartes sur des arcs opposés, la
  carte de l’image dans 60 % des échanges ; bandeau « Regarde bien la carte de l’image ! » puis « Où est l’image ? ».
  Image trouvée : les autres s’effacent et l’image grandit au milieu en 0,6 s, étoile et « Bravo ! » dessous pendant
  2 s. Sons : retournement (script), glissement des Gobelets, erreur de Dés, victoire du Jeu de l’oie. Statistiques
  (« MagicCards », **format inchangé**) : un but à atteindre par manche, atteint quand l’image est trouvée, une erreur
  par mauvaise carte ; les fichiers déjà produits ne changent pas. Variantes `GroupedGameVariant` (64 : le mode en
  haut, le nombre de cartes en boutons, en bas les images et la fin). 17 clés ajoutées ; aide, crédits, licence,
  inventaire, vignette (capture d’une partie en cours).
- **Vérifications** : `MagicCardsTest` (8 tests : chaque grille dans l’écran sans chevauchement, retournement après la
  fixation seulement et pas pendant le délai, mauvaise carte comptée qui reste retournée et ne se choisit plus, image
  trouvée puis nouvelle manche face cachée, Magique (montrée, retournée, mélangée, rien de choisi pendant ce temps,
  chaque carte à sa place à la fin), « Bravo » après 3 images, tout retiré à la fin, variantes et anciennes grilles) ;
  `GameHelpTest` avec le jeu ; SpotBugs sans alerte ; captures sans fenêtre regardées (après la première : arcs du
  mélange abaissés, ils passaient sous le bandeau, et la carte qui bouge passe devant les autres). **Essayé et validé
  par le mainteneur le 12/11/2026.**

### Tartes à la crème (`Creampie`) — 12/11/2026

- **État des lieux (code)** : une cible ronde avec une image (dossier commun, repli sur les animaux, sans variante)
  apparaît au hasard dans les 80 % du haut ; après la fixation (ancien indicateur de `ProgressPortrait`), une main en
  bas lance une tarte qui vole 2 s ; **pendant ces 2 s la cible grossit, fait 3 tours et disparaît** : la tarte arrive
  quand la cible n’est plus là, on ne la voit jamais s’écraser ; puis une autre cible, sans fin. Main (`hand.png`),
  tarte (`gateau.png`) et son (`missile.mp3`) de source inconnue ; tailles en pixels (main 100 px, tarte 40 à 200 px) ;
  cible à la taille du réglage « taille des éléments » ; zone d’intérêt de la première cible jamais enregistrée ;
  `removeEventHandler` sans effet, écouteurs de la taille de la fenêtre jamais retirés, `dispose()` qui ne retirait
  rien ; animations non arrêtées par le menu ; ni variante, ni fin, ni aide, ni test ; vignette de source inconnue.
- **Règle du mainteneur (12/11/2026, propositions validées)** : la tarte s’écrase vraiment sur l’image (crème,
  coulures, l’image tremble), la cible reste couverte un moment, s’efface, une autre apparaît ailleurs ; dessins et sons
  faits par script ; Animaux ou Mes images ; petites, moyennes ou grandes cibles ; fin après 10, 20 ou 30 tartes ou sans
  fin ; **en plus** : lancer dès qu’on regarde (pour les plus petits) et cibles qui bougent ; sans variante (ancien
  raccourci) : Animaux, cibles moyennes, après une fixation, immobiles, sans fin.
- **Fait** : le jeu réécrit (`CreamPie` ; `CreamPiePictures`, `CreamPieSize`, `CreamPieThrow`, `CreamPieMotion`,
  `CreamPieEnd`, `CreamPieGameVariantGenerator` ; `Hand` et `Target` retirés ; `RandomPositionGenerator.
  newRandomBoundedPositionCreamPie` n’est plus appelée). Tarte vue de dessus (pâte dorée cannelée, crème, cerise) et
  main ouverte faites par script (`make_creampie_images.py`, contours d’abord puis la peau, pour qu’aucun trait ne coupe
  la main) ; sons du lancer et de l’écrasement par le même script. Cible de rayon 9 %, 13 % ou 18 % de la hauteur de
  l’écran, image recadrée en carré dans un disque, cadre de la couleur principale ; elle apparaît en 0,25 s, sous la
  pastille « Tartes : n / total » et au-dessus de la main, à plus de 2,5 rayons de la précédente. Cibles qui bougent :
  12 % de la hauteur par seconde, rebond sur les bords de leur espace, arrêt au lancer. Anneau de fixation qui suit la
  cible ; « dès qu’on regarde » : lancer immédiat (aussi si le regard est déjà sur la cible quand elle devient
  visable). Tarte en arc (courbe de Bézier) en 0,6 s, en tournant et en grandissant jusqu’à la taille de la cible ; la
  main pousse vers le haut. Écrasement : crème (taches ombrées, 4 coulures, gouttes autour, cerise), l’image tremble
  0,35 s, reste 1,1 s, s’efface en 0,35 s. Une boucle en temps réel (délai, Échap). Statistiques (« creampie », **format
  inchangé**) : un but à atteindre par cible, atteint à l’écrasement ; zones d’intérêt gardées (`setTargetAOIList`), y
  compris la première cible (position à l’apparition). Variantes `GroupedGameVariant` (96 : les images en haut, la
  taille en boutons, en bas le lancer, le mouvement et la fin). 14 clés ajoutées ; aide, crédits, licence, inventaire,
  vignette (capture de la tarte en vol).
- **Vérifications** : `CreamPieTest` (8 tests : délai, lancer après la fixation seulement, tarte en arc qui grandit puis
  crème sur l’image, but compté, zone d’intérêt fermée, cible suivante ailleurs, cibles qui bougent toujours dans leur
  espace (sous le bandeau, au-dessus de la main), arrêt au lancer, « Bravo » après 10 tartes, tout retiré à la fin avec
  les zones d’intérêt, variantes et ancien raccourci) ; `GameHelpTest` avec le jeu ; SpotBugs sans alerte ; captures
  sans fenêtre regardées (après la première : crème moins couvrante et ombre plus foncée, vignette sur la tarte en vol).
  **Essayé et validé par le mainteneur le 12/11/2026.**

### La Fabrique à gâteaux (`Cakes`) — 12/11/2026

- **État des lieux (code)** : un gâteau à construire pour reproduire un modèle tiré au hasard, affiché à droite, dans
  les trois variantes (Facile 1 étage, Normal 3 étages, Difficile 3 étages avec un modèle qui s’efface après 5 s) ;
  un menu principal de 4 boutons (gâteau, nappage, bonbons, décoration) ouvrant chacun une page de choix avec un bouton
  « retour », la couleur du fond changeant à chaque page ; un nouvel étage apporté par une pince **seulement si l’étage
  en cours était juste** ; nappage projeté par deux aérographes (3 s), pince 2,5 s ; tout juste : le modèle réapparaît,
  victoire, nouveau modèle, sans fin. **24 images et 3 sons de source inconnue** (images faites dans Photoshop en 2018,
  commitées par l’auteur du jeu ; ses dessins, hypothèse non prouvée ; `menu4.png` et `validate.png` lus par aucun
  code). **En Difficile, le modèle ne réapparaissait qu’au survol de la souris**, jamais au regard. Aucun but à
  atteindre ; à la sortie, un but compté par élément identique au modèle sur 3 étages, même en Facile. Boutons de
  largeur / 8, champ `fixationLength` copié jamais lu, rien d’arrêté par le menu, ni aide ni test, vignette de source
  inconnue.
- **Règle du mainteneur (12/11/2026, propositions validées)** : tout dessiné par le jeu ; un parcours guidé à la place
  des menus (Gâteau, Nappage, Bonbons, puis Décoration sur le dernier étage), une rangée de boutons ronds et des onglets ;
  en copiant le modèle, un choix différent est posé quand même, la partie du modèle clignote en rouge, l’erreur compte
  (pas de vies), on choisit à nouveau ; Facile, Normal, Difficile (modèle caché après 5 s, bouton « Voir le modèle »
  3 s) ; **mode Libre** gardé (jusqu’à 3 étages, « Encore un étage » ou « Décorer ») ; fin après 1, 3 ou 5 gâteaux ou
  sans fin ; anciennes variantes lues comme Copier le modèle au même niveau, sans fin.
- **Fait** : le jeu réécrit (`CakeFactory`, classes internes `Layer` et `Choice` ; `CakesMode`, `CakesLevel`,
  `CakesEnd`, `CakesGameVariantGenerator` ; `ScreenCake` retiré ; `CakeGameVariant` gardé pour lire les anciennes
  variantes). Dessins du jeu : étage en cylindre (dégradé, dessus clair), 4 couleurs de gâteau, 5 nappages avec 7
  coulures, 3 sortes de bonbons (perles, vermicelles, petits cookies) posés au hasard d’une graine fixe, deux
  décorations (deux parapluies à cocktail, trois Biboules ailées redessinées) ; étages de plus en plus étroits (−18 %),
  sur un plat, devant une table douce ; étage pas encore choisi en pointillés. Les boutons montrent l’étage tel qu’il
  serait avec ce choix. Onglets : l’étage (« Étage 2 / 3 ») et les étapes, l’étape en cours de la couleur principale.
  Modèle sur une carte à droite ; une erreur encadre en rouge l’étage concerné du modèle, qui clignote 1 s (et se montre
  en Difficile). Nouvel étage qui descend en 0,5 s (rien ne se choisit pendant ce temps). Gâteau fini : il pulse, étoile
  et « Bravo ! » 2,2 s, le modèle se montre. Une boucle en temps réel (fixation lue à chaque pas, délai, Échap). Sons :
  pose (« plop ») et nappage (script), erreur de Dés, victoire du Jeu de l’oie. Statistiques (« Cakes », **format
  inchangé**) : un but à atteindre par gâteau, atteint quand il est fini, une erreur par choix différent du modèle ; les
  fichiers déjà produits ne changent pas. Variantes `GroupedGameVariant` (16 : le mode en haut, le niveau en boutons, la
  fin en bas). 22 clés ajoutées ; aide, crédits, licence, inventaire, vignette (capture d’une copie en cours).
- **Vérifications** : `CakesTest` (10 tests : délai et fixation, choix de chaque étape, choix différent du modèle compté
  puis l’étape à nouveau, les 3 étages du modèle (rien de choisi pendant l’arrivée d’un étage, décoration sur le
  dernier seulement) puis un autre gâteau, modèle caché et son bouton (et montré par une erreur), mode Libre de 3 étages
  sans erreur comptée, Libre décoré après un étage, « Bravo » après 3 gâteaux, tout retiré à la fin, variantes et
  anciennes variantes) ; `GameHelpTest` avec le jeu ; SpotBugs sans alerte ; captures sans fenêtre regardées (après la
  première : coulures plus fines et plus longues, plus d’écart entre les deux boutons du mode Libre). **Premier essai du
  mainteneur.**
- **Essai du mainteneur (12/11/2026)** : sur un modèle à 3 étages, les bonbons de chaque dessus d’étage étaient cachés
  par l’étage suivant ; les bonbons seulement sur le dernier étage, et un accessoire à la place. **Fait** : les étages
  du dessous ont une étape **Accessoire** (3 choix, autour du côté de l’étage, bien visibles : un ruban avec un nœud,
  une guirlande de perles, une rangée de cœurs), le dernier étage les Bonbons puis la Décoration ; en Libre, « Et
  ensuite ? » arrive après le nappage (« Encore un étage » : l’accessoire puis un nouvel étage ; « Décorer » : les
  bonbons puis la décoration). Une clé ajoutée (`CakesStepAccessory`), aide mise à jour, vignette refaite.
  `CakesTest` (10 tests, adaptés : bonbons seulement sur le dernier étage du modèle, accessoire sur les autres, parcours
  du mode Libre) ; SpotBugs sans alerte ; captures regardées. **À réessayer par le mainteneur.**
- **Couleurs des gâteaux (remarque du mainteneur du 12/11, faite le 13/11/2026)** : certaines couleurs se
  confondaient (gâteau et nappage chocolat : écart CIEDE2000 de 6 ; gâteau et nappage rose ; nappages rouge et rose).
  Planche des 20 combinaisons gâteau + nappage, en vision normale et en deutéranopie simulée (Machado 2009), avec
  l’écart le plus petit de chaque groupe ; recherche parmi des teintes de pâtisserie
  (`build/game-screenshots/apres/cakes-couleurs/planche-gateaux.png`). **Proposition C retenue par le mainteneur** :
  gâteaux vanille (240, 214, 150), chocolat (150, 95, 60), fraise (245, 165, 185), myrtille (120, 160, 235) ; nappages
  chocolat blanc (250, 246, 236), chocolat noir (70, 40, 25), caramel (235, 140, 40), cassis (120, 45, 150), menthe
  (60, 150, 140), adoucie pour que son dessus éclairci ne soit pas fluo. Écart le plus petit : 17 (12 en deutéranopie),
  au lieu de 6 (5). Plus de nappage rouge. `SPONGE` et `CREAM` de `CakeFactory` changés (même nombre de couleurs :
  variantes, statistiques et tests inchangés) ; captures sans fenêtre refaites (`apres/cakes-couleurs/`, avec la
  feuille de style claire des jeux), vignette refaite ; `CakesTest` vert. **Remarque** : le ruban de l’accessoire
  (bleu, 90, 170, 230) est proche du gâteau myrtille (déjà le cas avec l’ancien gâteau bleu), et les cœurs roses
  proches du gâteau fraise : à voir à l’essai. **Essayé et validé par le mainteneur le 13/11/2026, commité.**

### Mélanger les couleurs (`colorblend`) — 13/11/2026

- **État des lieux (code et captures sans fenêtre, `build/game-screenshots/avant/colorblend/`)** : 10 rectangles de
  couleur dans le coin en haut à gauche, devant un parc ; une couleur fixée (ou cliquée) remplit un grand rond, la
  suivante se mélange. **Mélange faux** : moyenne du rouge, du vert et du bleu de l’écran (jaune + bleu = kaki, rouge +
  vert = marron terne), chaque couleur ajoutée compte pour moitié. Tailles prises sur l’écran entier, rond posé sur la
  racine de la fenêtre, un seul indicateur de fixation pour les 10 couleurs (placé à droite du verre), un clic choisit
  tout de suite (mode « regard seul » contourné), contour blanc jamais enlevé, durée de fixation lue une fois, pas de
  délai, `dispose()` vide ; ni but, ni fin, ni variante, ni aide, ni test ; parc (ancien fond de Pierre papier ciseaux),
  verre (clipart de 3100 × 5508 px) et vignette (le parc seul) de source inconnue.
- **Règle du mainteneur (13/11/2026)** : les deux modes (Défi et Libre), un **mélange de peintre**, les niveaux
  proposés ; noms et couleurs de la planche validés (`build/game-screenshots/propositions/planche-melanges.png`), ordre
  des pots libre en Défi.
- **Fait** : le jeu réécrit (`ColorBlend`, `PaintMix`, `ColorBlendMode`, `ColorBlendLevel`, `ColorBlendEnd`,
  `ColorBlendVariantGenerator`). **Mélange** (`PaintMix`) : modèle RYB, interpolation trilinéaire de Gossett et Chen
  (2004), coins adoucis ; le blanc éclaircit et le noir fonce selon leur part ; le même calcul pour les deux modes.
  **Défi** : une carte à gauche (« Fais cette couleur », une tache de la couleur et son nom) ; les pots de la recette
  versés un à un, dans n’importe quel ordre (2 en Facile et Normal, 3 en Difficile), mélange regardé après le dernier ;
  juste : étoile et « Bravo ! », une autre couleur (jamais deux fois de suite la même) ; faux : le grand pot montre la
  couleur obtenue et son nom s’il en a un, « Pas encore ! », une erreur comptée (pas de vies), le pot vidé après 2 s,
  la même couleur ; après 2 erreurs, les pots de la recette entourés. Facile : rouge, jaune, bleu → orange, vert,
  violet ; Normal : + blanc, noir → rose, bleu ciel, jaune pâle, gris, bordeaux, bleu nuit ; Difficile : marron, vert
  clair, mauve, pêche, vert sapin, aubergine. Fin après 5, 10 ou 20 couleurs, ou sans fin. **Libre** : les 5 pots,
  autant qu’on veut (20 au plus), le nom quand c’est une couleur connue, « Vider le pot » ; sans fin. Dessins du jeu :
  grand pot en céramique sur une table, pots de peinture dans des boutons ronds (chiffre du nombre de fois dans le
  mélange), goutte qui tombe (0,35 s) puis peinture qui tourne (0,45 s), rien ne se choisit pendant ce temps ; anneau
  commun, une boucle en temps réel (fixation lue à chaque pas, délai, Échap) ; plus de choix au clic. Statistiques
  (« ColorBlend », **format inchangé**) : un but par couleur à faire, une erreur par mauvais mélange ; les fichiers déjà
  produits ne changent pas. 13 variantes (12 de Défi, 1 de Libre) ; sans variante (le jeu n’en avait pas), le mode
  Libre. 36 clés ajoutées (16 du jeu, 20 noms de couleurs ; nom anglais changé en « Mix the colors ») ; aide en français et en anglais ; son de goutte (le
  « plop » de La Fabrique à gâteaux), sons d’erreur et de victoire de Dés et du Jeu de l’oie ; crédits, licence,
  inventaire (1 037 images, 213 de source inconnue), vignette (capture du Défi Normal).
- **Vérifications** : `ColorBlendTest` (9 tests : mélange de peintre (vert, orange, violet, ordre, blanc, noir, gris,
  couleurs à faire toutes différentes et nommées), délai et fixation (rien pendant le versement), couleur faite dans
  l’autre ordre puis une autre, mauvais mélange compté puis la même couleur et l’indice après 2, mauvais mélange nommé,
  mode Libre (noms, chiffres, vider), « Bravo » après 5 couleurs, tout retiré à la fin, variantes et lancement sans
  variante) ; `GameHelpTest` (54) et `TranslationFilesTest` (22) ; SpotBugs sans alerte ;
  `allGamesTest -PallGamesOnly=colorblend -PallGamesRepeat=3` réussi ; captures sans fenêtre regardées
  (`build/game-screenshots/apres/colorblend/` ; après la première : le nom posé sur la bande du grand pot au lieu de
  dessous, contour de l’étiquette des pots pour voir le pot blanc). **Essayé et validé par le mainteneur le 13/11/2026, commité.**

### Piano (`Piano`, paquet `pianosight`) — 13/11/2026

- **État des lieux (code et captures sans fenêtre, `build/game-screenshots/avant/piano/`)** : clavier rond (7 touches
  blanches en couronne, 5 noires dedans) ; « Jouer en suivant les instructions » (les notes d’un fichier MIDI s’allument
  en orange, une fixation joue la note) et « Jeu libre ». **Le morceau joué, `RIVER.mid`, très probablement « River
  Flows in You » (Yiruma, 2001), est protégé** ; `Pirates.mid` (« Yo Ho », Pirates des Caraïbes, 2003, protégé) et
  `auclair_pno.mid` lus par aucun code. Première touche allumée fausse (la première note pas convertie comme les
  suivantes), choix de la piste MIDI faux (variable jamais mise à jour, « TODO problem here »), notes du jeu libre hors
  de toute gamme (`index*85/13+30`), bouton « Open » d’un fichier MIDI à la souris seulement (anglais, presque
  transparent, fenêtre de fichiers), un nouvel indicateur de fixation à chaque regard jamais retiré, pas de délai,
  `dispose()` vide, pas de fin ; 5 notes de musique et vignette de source inconnue, `Background.jpg` (galaxie) lu par
  aucun code ; réglage « Couleur tuile piano » (`TILE_COLORS`) pour ce seul jeu.
- **Règle du mainteneur (13/11/2026)** : deux modes, clavier droit avec touches noires, plus aucun fichier MIDI ; puis
  propositions validées : 4 chansons du domaine public, une touche fausse joue sa note sans erreur, réglage de couleur
  retiré.
- **Fait** : le jeu réécrit (`Piano`, `Song`, `PianoMode`, `PianoEnd`, `NotePlayer`, `Instru` tolérant et fermé à la
  fin ; `Jukebox`, `MidiReader`, `Tile` retirés ; `PianoGameVariant` gardé pour lire les anciennes variantes : « Jeu
  libre » = Libre, « Jouer en suivant les instructions » = Chansons sans fin). **Clavier** : une octave droite, du do
  au do, 8 touches blanches de couleur (do rouge, ré orange, mi jaune, fa vert, sol bleu ciel, la bleu, si violet, do
  rouge) avec le nom de la note (« Do Ré Mi… », « C D E… » en anglais), 5 touches noires ; la forme des touches
  blanches contourne les noires (un regard est sur une seule touche) ; dans un boîtier de bois. Une touche jouée
  s’enfonce et une note dessinée s’envole. **Chansons** : la touche à jouer entourée (le contour de la touche) avec une
  flèche ; la jouer allume la suivante ; une autre touche joue sa note sans erreur ; en haut le titre et « Notes : 3 /
  44 » ; chanson finie : étoile et « Bravo ! », la mélodie rejouée en rythme avec ses touches (rien ne se joue pendant
  ce temps), puis une autre chanson (jamais deux fois de suite) ; fin après 1, 3 ou 5 chansons, ou sans fin. Chansons
  (`Song`, notes et durées) : Au clair de la lune (en sol, avec un fa dièse : en do, la 3ᵉ phrase descend sous le do),
  Ah ! vous dirai-je maman, l’Ode à la joie (2 phrases), Joyeux anniversaire (en fa, avec un si bémol). **Libre** :
  chaque touche joue sa note. Son : synthétiseur MIDI de Java (aucun fichier), sans synthétiseur le jeu continue sans
  son. Anneau commun autour du nom de la note (sous les touches noires, la touche est trop étroite), boucle en temps
  réel. Statistiques (« Piano », **format inchangé**) : un but par note et un par chanson finie. 5 variantes. Réglage
  « Couleur tuile piano » retiré de la page des réglages (la clé `TILE_COLORS` reste lue, sans effet) ; clés
  `Freeplay`, `PlayWithInstructions`, `PianoTileColors` retirées, 22 ajoutées ; aide en français et en anglais ;
  crédits, licence, inventaire (1 031 images, 206 de source inconnue), vignette. Les tests du cœur qui prenaient le
  Piano comme jeu non revu (`GameHelpTest`, `GameVariantDialogTest`) prennent un nom fictif (`NotReviewedGame`).
- **Vérifications** : `PianoTest` (7 tests : 13 touches et chansons dans l’octave, délai et fixation, chanson suivie
  (touche fausse sans erreur) puis rejouée en rythme et une autre, mode Libre, « Bravo » après 3 chansons, synthétiseur
  fermé et tout retiré à la fin, variantes et anciennes variantes) ; `GameHelpTest` (55), `GameVariantDialogTest` (11),
  `ConfigurationContextTest` (26), `TranslationFilesTest` (22) ; SpotBugs sans alerte ;
  `allGamesTest -PallGamesOnly=Piano -PallGamesRepeat=3` réussi ; captures sans fenêtre regardées
  (`build/game-screenshots/apres/piano/` ; après la première : le cadre suit la forme de la touche au lieu d’un
  rectangle qui débordait sur les touches noires, anneau autour du nom de la note ; un test a trouvé la flèche absente
  sur la chanson suivante, corrigé). **Essayé et validé par le mainteneur le 13/11/2026, commité.**

### Bouteille (`Bottle`) — 13/11/2026

- **État des lieux (code et captures sans fenêtre, `build/game-screenshots/avant/bottle/`)** : un stand de fête foraine
  (auvent rayé), des bouteilles vertes sur deux étagères ; une fixation lance une balle du bas de l’écran au centre, qui
  casse la bouteille ; fin quand toutes sont cassées. 24 variantes (4, 8, 12, 16 bouteilles × minuscules, petites,
  normales, hautes, grosses, « à l’infini »). Bouteilles déformées avec l’écran (largeur et hauteur prises séparément),
  une balle à la fois (une bouteille fixée pendant le vol ignorée), pas de but à atteindre, partie finie après une
  seule série, pas de délai, bouton « rejouer » jamais montré (image empruntée à Biboule Jump), deux constructeurs
  recopiés (graine oubliée au rejeu), filtres de regard jamais retirés, `dispose()` vide, score en chiffre blanc de
  50 px ; cas particulier de Bouteille dans la fenêtre des variantes ; 5 images (2020, auteur non prouvé), son de verre
  et vignette de source inconnue.
- **Règle du mainteneur (13/11/2026)** : les deux modes, 3 tailles, des séries (1, 3, 5 ou sans fin), tout dessiné ;
  propositions validées (couleurs à symbole, balle sous la bouteille, plusieurs balles, anciennes variantes lues).
- **Fait** : le jeu réécrit (`BottleGame`, `BottleMode`, `BottleCount`, `BottleSize`, `BottleEnd`, `BottleColor`,
  `BottleGameVariantGenerator` ; statistiques « BottleGame », **format inchangé**). Stand dessiné (mur, auvent rayé à
  festons, deux étagères en bois, comptoir rayé) ; bouteilles en verre (dégradé, reflet) rouges, bleues, vertes ou
  jaunes, chacune avec son symbole sur l’étiquette (rond, étoile, cœur, triangle), toujours dans leurs proportions,
  leur taille suivant l’écart des étagères (petites, moyennes, grosses ; plus étroites si la place manque). Une
  fixation lance une balle du bas de l’écran, sous la bouteille ; plusieurs balles à la fois ; la bouteille éclate en
  morceaux de verre qui tombent. **Tout casser** : série finie quand tout est cassé. **La bonne couleur** : une carte
  « Casse les bouteilles rouges » avec une grande bouteille ; un quart des bouteilles de cette couleur, les autres des
  autres couleurs ; une mauvaise bouteille tremble sans casser, une erreur (pas de vies) ; la série suivante demande
  une autre couleur. Série finie : étoile et « Bravo ! », de nouvelles bouteilles ; fin après 1, 3 ou 5 séries, ou sans
  fin. En haut « Bouteilles : 3 / 8 » et « Séries : 1 / 3 ». Anneau commun, boucle en temps réel (fixation lue à chaque
  pas, délai, Échap). 96 variantes (`GroupedGameVariant` : le mode en haut, le nombre en boutons, la fin et la taille
  en bas) ; anciennes variantes lues (Tout casser, même nombre ; minuscules et petites → petites, normales et hautes →
  moyennes, grosses → grosses ; « à l’infini » → sans fin). Cas particulier de Bouteille retiré de
  `GameVariantDialog` et ses 12 clés (`*SizeCategory`, `InfinityCategory`, `*Bottles`) ; 20 clés ajoutées. Sons
  `glass.wav` et `throw.wav` faits par `make_bottle_sounds.py` ; erreur et victoire : sons de Dés et du Jeu de l’oie.
  Aide en français et en anglais, crédits, licence, inventaire (1 026 images, 200 de source inconnue), vignette.
- **Vérifications** : `BottleGameTest` (8 tests : bouteilles sur deux étagères pour chaque nombre, délai et fixation,
  plusieurs balles à la fois et bouteilles cassées, nouvelle série, la bonne couleur (une mauvaise bouteille tremble,
  une erreur, puis une autre couleur), « Bravo » après 3 séries, tout retiré à la fin, variantes et anciennes
  variantes) ; `GameHelpTest` (56), `GameVariantDialogTest` (11), `TranslationFilesTest` (22) ; SpotBugs sans alerte ;
  `allGamesTest -PallGamesOnly=Bottle -PallGamesRepeat=3` réussi ; captures sans fenêtre regardées
  (`build/game-screenshots/apres/bottle/` ; après la première : les rayures du comptoir dépassaient sous la zone de
  jeu). **Essayé et validé par le mainteneur le 13/11/2026, commité.**

### La pièce (`Room`) — 13/11/2026

- **État des lieux (code et images ; pas de capture : sans fenêtre, la 3D ne s’affiche pas)** : un salon en 3D (murs
  verts : fenêtre et porte, bibliothèque et cheminée, canapé et lampe, armoire et tableau) ; 4 flèches aux bords font
  tourner la vue (gauche, droite, et ±15° en haut et en bas). La vue ne tournait que pendant que la souris bougeait
  (0,25° par mouvement) ou à chaque point de regard (0,1°) : immobile sur une flèche, rien ; au regard, la vitesse
  dépendait du nombre de points de l’oculomètre. La 3D dépend de la carte graphique ; pièce de 1 600 × 500 quelle que
  soit la taille de l’écran ; ni but, ni fin, ni variante, ni aide ; contrôle de la fixation coupé, `dispose()` vide ;
  9 images (murs, flèches) de source inconnue, `stars.jpg` (ESA/Hubble) lu par aucun code, vignette `home.png` avec
  une loupe et une boussole d’allure banque d’images.
- **Règle du mainteneur (13/11/2026)** : les deux modes, vue en 2D, rotation par fixation, plusieurs pièces, tout
  redessiné ; propositions validées (objets OpenMoji téléchargés du dépôt officiel, 8 par pièce, aide après 15 s).
- **Fait** : le jeu réécrit (`Room`, `RoomObject`, `RoomPlace`, `RoomMode`, `RoomEnd`, `RoomLevel`,
  `RoomGameVariantGenerator` ; `Wall` et `MoveDirection` retirés ; statistiques « room », **format inchangé**). Un mur
  à la fois en plein écran, dessiné par le jeu (mur d’une couleur par pièce, sol en parquet ou carrelé en
  perspective, plinthe, faïence, plan de travail, étagères, petites tables, fil du plafond) ; deux grandes flèches
  rondes : une fixation fait glisser la vue au mur voisin en 0,5 s (après le 4ᵉ, le 1ᵉʳ) ; boussole de 4 points en haut
  à droite. 4 pièces de 8 objets OpenMoji (2 par mur) : salon (fenêtre, canapé, télévision, plante, horloge, livres,
  porte, chaise), cuisine (poêle, théière, tasse, bol, pomme, pain, verre de lait, cuillère), chambre (lit, ours en
  peluche, réveil, tee-shirt, chaussettes, livre, ballon, ampoule), salle de bain (baignoire, douche, toilettes, papier
  toilette, miroir, savon, brosse à dents, éponge). **Cherche** : carte « Où est le lit ? » (avec l’image ou le mot
  seul) ; l’objet trouvé saute, étoile et « Bravo ! le lit », une autre question (jamais deux fois de suite le même) ;
  un autre objet tremble, montre son nom, une erreur (pas de vies) ; après 15 s sans le trouver, la flèche qui y mène
  le plus vite clignote ; « toutes les pièces » : chaque question dans une pièce tirée au hasard, atteinte en fondu ;
  fin après 5, 10 ou 20 objets, ou sans fin. **Explorer** : chaque objet fixé saute et montre son nom, sans fin. Anneau
  commun, boucle en temps réel (fixation lue à chaque pas, délai, Échap ; rien pendant que la vue glisse). 44
  variantes (Cherche : 4 fins × 2 niveaux × 5 pièces ; Explorer : 4 pièces) ; sans variante (le jeu n’en avait pas),
  Explorer dans le salon. 79 clés ajoutées (pour chaque objet son nom et sa question) ; objets préparés par
  `make_room_images.py` ; aide en français et en anglais ; crédits, licence, inventaire (1 048 images, 190 de source
  inconnue), vignette `home.png` refaite.
- **Vérifications** : `RoomTest` (10 tests : 4 pièces de 8 objets, 2 par mur, délai et fixation, tourner mur par mur et
  revenir au premier (rien pendant que la vue glisse), objet trouvé ou autre objet compté, aide après 15 s vers le bon
  côté, toutes les pièces, nom des objets en Explorer, « Bravo » après 5 objets, tout retiré à la fin, variantes et
  lancement sans variante) ; `GameHelpTest` (57), `TranslationFilesTest` (22) ; SpotBugs sans alerte ;
  `allGamesTest -PallGamesOnly=Room -PallGamesRepeat=3` réussi ; captures sans fenêtre des 16 murs regardées
  (`build/game-screenshots/apres/room/` ; après la première : dans la cuisine, étagères remontées au-dessus du plan de
  travail, boussole qui débordait à droite). **Essayé et validé par le mainteneur le 13/11/2026, commité.**

### Blocs (`Blocks`) — 13/11/2026

- **État des lieux (code)** : une image (Mes images, sinon les animaux par défaut) cachée sous une grille de blocs aux
  couleurs tirées au hasard en RVB (souvent criardes), de 2 × 2 à 9 × 9 (8 variantes) ; un bloc disparaît dès que le
  regard entre (sans fixation) ; tous les blocs enlevés : victoire, une autre image, sans fin. Les derniers petits blocs
  difficiles à trouver, aucune aide ; un bloc disparaît d’un coup, sans son ; code jamais utilisé (blocs blancs ou
  noirs, pourcentage à découvrir, « traînée » qui enlève les voisins : le lanceur fixait toujours couleurs, 100 %, sans
  traînée) ; limiteurs lancés par un seul des deux constructeurs, graine oubliée au rejeu, `dispose()` vide ; Mes
  images sans variante ; vignette `block.png` de source inconnue. Jeu proche de Bulles et de Cartes à gratter, mais le
  plus simple : un jeu d’initiation (le regard agit).
- **Règle du mainteneur (13/11/2026)** : le garder et le refaire ; les deux façons de faire disparaître un bloc au
  choix ; 3 niveaux ; fin après 3, 5 ou 10 images, ou sans fin ; propositions validées (blocs restants qui clignotent,
  sans « Gros pinceau »).
- **Fait** : le jeu réécrit (`Blocs`, `BlocsMode`, `BlocsLevel`, `BlocsEnd`, `BlocsPictures`,
  `BlocsGameVariantGenerator` ; statistiques « Blocks », **format inchangé** ; plus de limiteurs, comme les jeux revus
  depuis le 12/11). Image dans un cadre, à ses proportions, sous le score ; grille de 3 × 3, 5 × 5 ou 8 × 8 blocs en
  damier de deux nuances d’une couleur douce (5 couleurs, jamais la même deux fois de suite), en léger relief ; **Au
  regard** : un bloc disparaît dès que le regard entre ; **Par fixation** : anneau commun puis le bloc disparaît ; il
  rétrécit en tournant et s’efface, avec un « pop » (script). Après 5 s sans enlever un bloc, ceux qui restent
  clignotent doucement. Image découverte : étoile et « Bravo ! », l’image entière 2 s, une autre (jamais la même deux
  fois de suite) ; fin après 3, 5 ou 10 images, ou sans fin. En haut « Blocs : 12 / 25 » et « Images : 1 / 5 ».
  Animaux par défaut ou Mes images en variante (message si le dossier est vide). Boucle en temps réel (fixation lue à
  chaque pas, délai, Échap). 48 variantes (le mode en haut, le niveau en boutons, la fin et les images en bas) ;
  anciennes variantes (2 × 2 à 9 × 9) lues au niveau le plus proche, au regard, sans fin. 14 clés ajoutées ; aide en
  français et en anglais ; son `pop.wav` par `make_blocs_sounds.py` ; crédits, licence, inventaire (1 048 images, 189
  de source inconnue), vignette.
- **Vérifications** : `BlocsTest` (8 tests : grille de chaque niveau, bloc enlevé au regard après le délai seulement,
  par fixation seulement en mode fixation, blocs qui clignotent après 5 s, image découverte puis une autre, « Bravo »
  après 3 images, tout retiré à la fin, variantes et anciennes variantes) ; `GameHelpTest` (58), `TranslationFilesTest`
  (22) ; SpotBugs sans alerte ; `allGamesTest -PallGamesOnly=Blocks -PallGamesRepeat=3` réussi ; captures sans fenêtre
  regardées (`build/game-screenshots/apres/blocs/`). Retour du mainteneur (13/11) : les deux modes nommés comme dans
  Bulles, « Disparaissent dès qu’on les regarde » et « Disparaissent après une fixation » (avant : « Au regard », « Par
  fixation »), aide adaptée. **Essayé et validé par le mainteneur le 13/11/2026, commité.**

### Échelle (`Ladder`) — 13/11/2026

- **État des lieux (code et vignette)** : une échelle japonaise (amidakuji) de 5 lignes noires sur fond blanc,
  reliées par des barreaux tirés au hasard, souvent en biais (3 par paire de lignes) ; 5 gros boutons ronds rouges en
  haut, 5 images en bas (Mes images, sinon les images par défaut, répétitions possibles) ; une fixation sur un bouton
  fait descendre une Biboule, son chemin en rouge. **Aucun but** : rien n’est demandé, la partie s’arrête à la première
  descente (écran des statistiques), quelle que soit l’image ; vitesse prise du réglage des animations ; bouton recopié
  5 fois (ancien indicateur de fixation) ; ni délai, ni variante, ni aide, graine oubliée au rejeu, filtres jamais
  retirés ; vignette de source inconnue, copie de la Biboule (mascotte du laboratoire).
- **Règle du mainteneur (13/11/2026)** : propositions acceptées : les deux modes (Libre, Viser ; « Observer » renommé « Libre » le 13/11 à la demande du mainteneur), barreaux
  horizontaux, 3 niveaux, animaux tous différents ou Mes images, 3 / 5 / 10 parties ou sans fin, tout dessiné, la
  Biboule modernisée du Tir.
- **Fait** : le jeu réécrit (`Ladder`, `LadderMode`, `LadderLevel`, `LadderEnd`, `LadderPictures`,
  `LadderGameVariantGenerator` ; `Step` retiré ; statistiques « Ladder », **format inchangé**). Cordes de couleur et
  barreaux horizontaux en bois, jamais deux barreaux au même point d’une corde (chaque départ mène à sa propre
  image) ; départs ronds avec une flèche de la couleur de leur corde ; images dans des cartes ; la Biboule descend à
  vitesse fixe, son chemin tracé derrière elle. **Libre** : où qu’elle arrive, l’image saute, étoile et « Bravo ! »,
  une autre échelle. **Viser** : une image entourée et « Amène la Biboule jusqu’à l’image entourée » ; le bon départ :
  « Bravo ! » et une autre échelle ; un autre : le chemin montre où elle est allée, l’image tremble, « Pas encore ! »,
  une erreur (pas de vies), la même échelle ; après 2 erreurs, le bon départ entouré. Facile 3 cordes (2 barreaux par
  paire), Normal 4 (3), Difficile 5 (4). Fin après 3, 5 ou 10 parties, ou sans fin. Animaux tous différents (les images
  par défaut ont chaque animal deux fois, avec et sans fond, et deux éléphants : un par animal) ou Mes images (message
  si le dossier est vide). Anneau commun, boucle en temps réel (fixation lue à chaque pas, délai, Échap ; rien pendant
  la descente). 48 variantes ; sans variante (le jeu n’en avait pas), Libre, Normal, animaux, 3 parties. 15 clés
  ajoutées ; aide en français et en anglais ; crédits, inventaire (1 047 images, 187 de source inconnue), vignette.
- **Vérifications** : `LadderTest` (7 tests : chaque départ mène à sa propre image et animaux tous différents, sur 20
  échelles par niveau, délai et fixation, descente puis une autre échelle en Libre (rien pendant la descente),
  mauvais départ compté puis bon départ entouré après 2 erreurs en Viser, « Bravo » après 3 parties, tout retiré à la
  fin, variantes et lancement sans variante) ; `GameHelpTest` (59), `TranslationFilesTest` (22) ; SpotBugs sans alerte
  ; `allGamesTest -PallGamesOnly=Ladder -PallGamesRepeat=3` réussi ; captures sans fenêtre regardées
  (`build/game-screenshots/apres/ladder/` ; après la première : deux lapins identiques en bas, corrigé). **À essayer
  par le mainteneur.**

### Suivre le chemin (`Follow`) — 13/11/2026

- **État des lieux (code et captures `build/game-screenshots/avant/follow/`)** : la Biboule suit le regard (ou la
  souris) en continu et les murs l’arrêtent ; 3 cartes fixes de 32 × 18 cases : « KeyEasy » (une clé ouvre une grille
  devant le rubis), « Key » (clés rouge et verte, portes, et un **piège invisible** qui ferme une grille derrière soi),
  « Coin » (**312 pièces**, toutes atteignables, vérifié). Biboule petite (1/50 de la largeur), clés minuscules,
  pointeur du regard en rubis de 9 px ; vitesse de 4 px à chaque image (dépend de l’écran), boucle jamais arrêtée
  par `dispose` ; un filtre sur le regard au centre ne filtrait rien (seuil de 0,15 px²) ; ni son, ni compteur, ni fin
  autre que la victoire ; rangé en « Logique et maths » ; 13 images de source inconnue (dont une copie de la Biboule).
- **Règle du mainteneur (13/11/2026)** : propositions acceptées : garder le principe (la Biboule suit le regard, les
  haies l’arrêtent), deux jeux (Pièces, Clés : chaque clé ouvre la porte de sa couleur, jusqu’au trésor), piège
  retiré ; Facile / Normal / Difficile, vitesse fixe indépendante de l’écran, fin après 1 / 3 / 5 cartes ou sans fin ;
  tout dessiné (haies du Labyrinthe, Biboule du Tir d’environ une case, pièces, clés, portes, coffre), un petit rond
  discret à l’endroit regardé, des sons, catégorie « Action / réflexes ».
- **Fait** : le jeu réécrit (`Follow`, `FollowMode`, `FollowLevel`, `FollowEnd`, `FollowGameVariantGenerator` ;
  `EventItem` et `FollowGameVariant` retirés ; statistiques `FollowGamesStats` gardées, **format inchangé** :
  `info-game.csv` compte maintenant les cartes, une par but). Une nouvelle carte à chaque fois : un labyrinthe du
  Labyrinthe (`Maze`, rendu public, avec `openMore` pour les boucles ; le Labyrinthe n’en change pas), avec des
  boucles en Pièces (Facile 50 % des murs rouverts, Normal 25 %, Difficile 10 %), sans boucle en Clés (une porte ne
  doit pas se contourner). Facile 3 × 5 cases (6 pièces ou 1 porte), Normal 4 × 7 (10 ou 2), Difficile 5 × 9 (14 ou
  3). La Biboule part d’un coin ; en Clés, le coffre est loin (au moins la moitié du plus long chemin), les portes
  (rouge, bleue, violette) coupent le seul chemin vers lui, et chaque clé est placée avant sa porte mais après les
  portes précédentes, hors du chemin si possible. Vitesse : 0,35 du petit côté de l’écran par seconde, à la vitesse
  d’animation des réglages ; contre une haie, la Biboule glisse le long ; au bout d’une haie, elle est poussée autour.
  Pièce : son ; clé : son, sa porte rétrécit et disparaît ; toutes les pièces ou le coffre : étoile, « Bravo ! » et
  son de victoire (Jeu de l’oie), puis une autre carte ou la fin (« Bravo », statistiques). Pastilles « Cartes : n /
  total » et, en Pièces, « Pièces : n / total » ; petit rond au regard (caché à la souris, qui a son pointeur).
  Délai des réglages à chaque carte, rien pendant le menu (Échap) ; graine gardée pour le rejeu. 24 variantes ; sans
  variante (les anciennes), Pièces, Normal, 1 carte. 12 clés ajoutées, 3 retirées (`KeyEasy`, `Key`, `Coin`) ; aide
  en français et en anglais ; sons faits par `make_follow_sounds.py` ; crédits, inventaire (1 034 images, 173 de
  source inconnue), vignette. Le jeu n’appelle plus `setOffFixationLengthControl` (sans fixation).
- **Vérifications** : `FollowTest` (9 tests : variantes et lancement sans variante ; sur 5 cartes par niveau, la
  Biboule menée de case en case ramasse toutes les pièces, puis prend chaque clé dans l’ordre (sa porte s’ouvre) et
  atteint le coffre, sans jamais entrer dans une haie ni rester bloquée ; une porte fermée l’arrête ; une haie
  l’arrête ; même vitesse sur tout écran ; délai des réglages ; fin après 1 carte et nouvelle carte sans fin ;
  boucles en Pièces seulement) ; `LabyrinthTest` (17) ; `GameHelpTest` (60), `TranslationFilesTest` (22) ; SpotBugs
  sans alerte ; `allGamesTest -PallGamesOnly=Follow -PallGamesRepeat=3` réussi (3 sur 3, aucune erreur dans les
  journaux) ; captures sans fenêtre regardées (`build/game-screenshots/apres/follow/`). **Essayé et validé par le mainteneur le 13/11/2026.**
