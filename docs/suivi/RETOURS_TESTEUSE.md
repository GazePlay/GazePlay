# Retours de la testeuse : récapitulatif

Tour fait le 24/11/2026. Source : le document de retours de la testeuse (non publié), reçu le 20/11/2026, partie
GazePlay Learning seulement (la partie sur le site de création d'évaluations n'est pas traitée ici). Chaque point a été
vérifié dans le code puis décidé par le mainteneur le 20/11/2026 ; le détail de chaque point (fichiers, choix,
candidats écartés) est dans `docs/suivi/REVUE_DES_JEUX.md`, section « RETOURS DE LA TESTEUSE (20/11/2026) ».

Les tests de la testeuse ont été faits **avant le 20/11** : elle a entendu les anciennes voix.

**Tour de vérification du 24/11/2026** : commits, code, crédits des sons et des photos, inventaires, licence affichée et
aides vérifiés point par point. Corrigé à cette occasion : 7 aides anglaises qui gardaient l'ancien nom du réglage du
délai (point 22) ; la phrase du délai ajoutée aux aides de Coloriage et des 9 jeux de la famille Où est… ; dans ces 9
aides, le compteur décrit comme le numéro de l'écran en cours (point 14) ; `outils/ressources/inventaire-sons.csv`
régénéré (1 080 sons, tous libres et de source connue ; deux générations de suite identiques).

## En résumé

| État | Points |
|---|---|
| **Fait** (commité et poussé, validé par le mainteneur) | 1 à 12, 14 à 19, 22 à 26, 27 (mise en page), 29 |
| **En attente** | 13, 20, 27 (reformulations), 28, 31 |
| **Refusé / laissé tel quel** | 21, 30, 32, retours positifs |
| **Fait aussi** (demande du mainteneur en cours de route) | liste des jeux du menu dans l'ordre alphabétique (24/11) |
| **Nouveaux retours du 23 et 24/11** (à décider) | 33 à 83, voir la dernière partie ; 6 déjà réglés entre-temps, 2 en partie |

## Faits

| N° | Retour de la testeuse | Décision | Ce qui a été fait | Commits |
|---|---|---|---|---|
| 1 | Résultats des jeux mélangés dans le dossier du jour | Un dossier par partie ; le bouton « Résultats » ouvre celui de la partie | `statistics\<jeu>\<aaaa-mm-jj>\<hh-mm-ss>_<variante>\`, fichiers sans l'heure devant ; le rejeu lit aussi les anciens fichiers ; format v6 inchangé | `534e83dbe` |
| 2 | La fixation repart de zéro quand le regard quitte une cible qui bouge | Option générale, « reprend de zéro » par défaut | Option « Si le regard quitte la cible en mouvement » (réglages et menu Échap), active seulement dans Ninja, Bulles, La tarte à la crème et Diviseur / Lapins (Fixation), grisée ailleurs | `c0145f025` |
| 3 | Options pas rangées dans l'ordre de difficulté | Du plus facile au plus difficile, le plus facile proposé par défaut | Tous les jeux vérifiés ; « Sans cœurs » avant « Avec cœurs » partout ; Tarte à la crème, Bouteille, Cartes à gratter remis dans l'ordre | `569f3bdcf` |
| 4 | Point par point : points trop proches (tronc du petit sapin) | Écart minimum dans toutes les figures Faciles | Écart minimum 0,185 de la hauteur ; sapin, bateau, poisson, drapeau corrigés ; tests | `fa4b65bdc` |
| 5 | Trouve les différences : deux micros identiques comptés comme une différence | Corriger et vérifier toutes les scènes | Même cause que le 6 : palette commune par scène, changements gardés seulement s'ils se voient | `61835d8f0` |
| 6 | Trouve les différences : différences de couleur visibles mais non déclarées | Double vérification pixel par pixel | Vérification dans le script et dans `SpotTheDifferencesTest` pour toutes les scènes | `61835d8f0` |
| 7 | Casse-brique trop difficile | Le niveau change le nombre et la taille des briques | 4 niveaux (6, ~32, ~78, ~120 briques), balle lente à tous les niveaux, grande raquette, dessins refaits par niveau | `6c996a5d9` |
| 8 | Aiguillages : le train suivant part tout seul | Il attend un bouton « Départ » | Bouton rond avec un train, à la place libre la plus proche du tunnel | `3f7d10f6b` |
| 9 | Aiguillages : pas de rythme assez facile | Nouveau rythme le plus facile | « Un train à la fois et pause à chaque aiguillage », proposé par défaut | `130566284` |
| 10 | Aiguillages : « Reprendre » loin de l'aiguillage | À côté de l'aiguillage arrêté | Place libre la plus proche, sans recouvrir les rails | `7063243e4` |
| 11 | Vignettes d'Où est le son ? et d'Où est-ce ? avec des animaux | Instruments et objets du quotidien | Vignettes refaites ; les 6 autres vérifiées | `8a888d478` |
| 12 | Volumes différents (voix plus faible que la récompense) | Égaliser voix et enregistrements, musiques inchangées | Voix au même niveau, enregistrements à −17 LUFS | `3a47c688c` |
| 14 | Où est… : le compteur montre les écrans trouvés | Numéro de l'écran en cours | « Écran 7 », dès l'arrivée des images | `8a13ef0e8` |
| 15 | Où est… : la même bonne réponse revient souvent | Tirage sans répétition | Liste mélangée, remélangée une fois épuisée ; aussi Trouve l'intrus | `dd3028f39` |
| 16 | Où est le son ? : le lion ressemble à un cochon | Nouveau rugissement libre | Candidat 1 choisi (domaine public), aussi dans Les sons de la vie ; crédits et inventaire | `cecb8f470` |
| 17 | Photo d'éléphants inadaptée | Éléphant seul ; revue de toutes les photos | Remplacée (CC BY-SA 4.0) ; revue complète faite avec le point 26 | `9baac32eb` |
| 18 | Violon accompagné de percussions et de guitare | Violon seul ; analyser les autres instruments | Violon seul (CC0) ; guitare seule aussi remplacée à la demande du mainteneur | `96789966b` |
| 19 | Accordéon de musée peu reconnaissable | Accordéon courant | Accordéon à touches piano (CC0) | `61e94bbc1` |
| 22 | Choix involontaires à la souris quand de nouveaux boutons apparaissent | Pas de « quitter puis revenir » : rien n'est choisissable pendant le délai des réglages à chaque nouveau choix | Délai commun (`IGameContext.onGameStarted`) dans une vingtaine de jeux ; réglages de la partie et délais écrits dans `replayData.json` (v6). Magic Potions (décision du 24/11) : délai seulement au début de chaque nouvelle potion à faire, la première comprise | `ad8b1dbf3` à `fbcc4aa42`, `976fa2aa7` |
| 23 | La Fabrique à gâteaux : impossible de corriger une erreur | Bouton « Annuler » sans limite | Annule jusqu'au début du gâteau ; en mode Copier, l'erreur reste comptée | `0b7f43927` |
| 24 | Le mot « Normal » renvoie à une norme | « Moyen » / « Medium » partout ; « Plateau classique » aux Petits chevaux | 22 textes et 56 aides ; les autres mots signalés (Classique, Standard) gardés par le mainteneur | `adabe1b69` |
| 25 | Blocs : trop long de retirer tous les blocs | Réussite à 90 % | Les blocs restants disparaissent seuls ; 9 sur 9 gardé en 3 × 3 | `8083aabcb` |
| 26 | Photos avec des personnes reconnaissables | Toutes remplacées (droit à l'image) | 209 photos revues : 17 remplacées (musiciens, contenus choquants…), 25 ajoutées ; crédits et inventaire | `153d11a21` |
| 27 | Aide Eval « Comprendre les fichiers de résultats » difficile à lire | Nouvelle mise en page | Tableaux, exemples, « À quoi il sert », « Bon à savoir » (les reformulations sont en attente, voir plus bas) | `6091c97b6` |
| 29 | Images à fond transparent : fond sombre visible, il faut viser le dessin | Cartes à choisir blanches dans les deux thèmes, choisies sur toute leur surface | Memory, Cartes magiques, Où est…, Opinions, Blocs, Identifier les lettres, Fleur des nombres. Exclus : La pièce, GazePlay Eval, objets posés sur un décor. Suite (24/11) : thèmes des jeux et des évaluations séparés, boutons clairs ou sombres au choix | `a9ab50a15`, `e8472447c`, `87fa9ba20`, `18eadf455`, `8903e6a9b`, `718bd2606`, `86adf41c0`, `24cb766f0`, puis `62ad247de` |

## En attente

| N° | Retour de la testeuse | Pourquoi c'est en attente | Ce qu'il faut pour avancer |
|---|---|---|---|
| 20 | Point par point : le son et la secousse d'une erreur peuvent pousser à la refaire exprès | Question pédagogique | Réunion avec Amélie. Pistes : A rien changer, B ne rien montrer, C option dans les variantes, D option générale pour tous les jeux qui réagissent aux erreurs |

**Réglés le 1/12/2026** (décisions du mainteneur, rien à coder de plus) :

| N° | Retour de la testeuse | Fin |
|---|---|---|
| 13 | Voix trop rapides, sans intonation | Les voix refaites le 20/11 conviennent : pas de réglage Normal / Lent |
| 27 | Passages de l'aide Eval difficiles à comprendre | La nouvelle mise en page (`6091c97b6`) suffit : pas de reformulation |
| 28 | Eval : la croix de fixation n'apparaît pas dans `echantillons.csv` (« - ») | Réglé par le point 87 (27/11) : la croix est une zone suivie, `croix` dans la colonne Cible |
| 34 | Page des jeux : catégories par compétence, jeux rangés par difficulté | Clos : la page des jeux reste telle quelle |

**Réglés le 2/12/2026** (décisions du mainteneur, rien à coder) :

| N° | Retour de la testeuse | Fin |
|---|---|---|
| 35 | Où est… : délai trop long entre la consigne et les réponses | Comportement actuel validé ; délai réglable par « Durée d'affichage des questions » |
| 67 | Fleur des nombres : variante « même nombre dans chaque pétale » | Pas de nouvelle variante, le jeu reste tel quel |

## Refusés ou laissés tels quels (décisions du mainteneur)

| N° | Retour de la testeuse | Raison |
|---|---|---|
| 21 | Point par point : zone de sélection plus large | La zone fait déjà 1,45 fois le point |
| 30 | Cartes à gratter : du blanc sur la carte, et la fin de la carte | Le blanc venait des images transparentes (corrigé par le point 29) ; la fin à 90 % de la carte entière est gardée |
| 32 | Eval : supprimer une évaluation importée | Existe déjà, dans les réglages du mode Évaluations |
| — | Retours positifs (écran des statistiques, menus, menu Échap, Labyrinthe, Quatre en ligne, Biboule Jump, Ordre, Jeu de taquin, Bulles) | Rien à faire |

## Demande du mainteneur en cours de route

- **Liste des jeux du menu dans l'ordre alphabétique** (demande du 20/11) : **faite le 24/11/2026**, d'après les noms
  affichés dans la langue choisie (accents, ligatures et majuscules ignorés).

# Nouveaux retours du 23 et du 24/11/2026

Relevés le 24/11/2026 dans le même document de la testeuse (sections « Retours du 23-11-26 » et « Retours sur GPL
24-11-26 »), partie GazePlay Learning seulement. Ordre de travail décidé : d'abord les deux défauts (58 et 33), puis le groupe 1
(34, 78, 79, 82), le soir du 24/11. Les autres points attendent la décision du mainteneur.

## Déjà réglés par les changements faits entre-temps

| Retour | État |
|---|---|
| Identifier les lettres : la lettre du haut peu lisible en thème sombre | Réglé le 24/11 : carte blanche, lettre foncée dans les deux thèmes (point 29) |
| Changer de thème depuis le menu Échap | Fait le 24/11 : ligne « Thème des jeux », appliquée en direct |
| Trouve l'intrus : consigne dite en anglais | Probablement réglé : la voix française dit « Trouve l'intrus » depuis le 20/11 (voix refaites) ; à lui faire revérifier avec la version actuelle |
| Cartes à gratter : la grosse pièce en premier | Fait le 20/11 (point 3) |
| Bouteille : les grosses bouteilles en premier | Fait le 20/11 (point 3) |
| Les bruits de la vie : le lion | Fait le 23/11 (point 16, même son que dans Où est le son ?) |
| Cartes magiques : contraste entre la carte et le fond | En partie : face des cartes blanche (point 29) ; un cadre plus marqué reste à décider (point 79) |
| Fleur des nombres : contraste des cases | En partie : cartes des valeurs blanches le 24/11 ; les cadres restent à décider (point 68) |

## Faits le 24/11/2026 au soir (validés par le mainteneur)

| N° | Jeu | Retour | Ce qui a été fait |
|---|---|---|---|
| 33 | Tous | Anneau qui paraît plein avant de l'être | Bouts droits (`StrokeLineCap.BUTT`) dans l'anneau commun et `ProgressButton` (`800b00856`) |
| 58 | Dés | Un dé passe devant le menu Échap | Le dé 3D dans sa propre sous-scène (`DiceView`, `e499ec1ba`) |
| 78 | Bouteille | Casser librement, avec ou sans fixation | Modes « Tout casser » (de retour) et « Détruire les cibles » ; « Dès qu'on regarde » (par défaut) ou « Après une fixation » en « Tout casser » seulement ; « Détruire les cibles » toujours avec une fixation (`1d6793c13`) |
| 79 | Cartes magiques | Une seule carte à retrouver | Choix 1, 2 ou 3 cartes à trouver (1 par défaut) ; anneau de la couleur des réglages aussi sur le dos des cartes, Memory compris, liseré clair seulement avec la couleur principale (`1ad767ed0`) |
| 82 | Mélanger les couleurs / Magic Potions | Deux fois le même jeu | Magic Potions devient **Recettes magiques** : recette de 2, 3 ou 4 ingrédients en images (OpenMoji) à trouver sur l'étagère ; cœurs ; 3, 5, 10 recettes ou sans fin ; explosion seulement à la recette complète, puis la Biboule boit la potion ; pas de voix ; anneau de fixation au bord des cartes (25/11). Validé et commité le 25/11. Le tirage sans répétition de Mélanger les couleurs : fait le 25/11 |

## Faits le 25/11/2026, groupe 2 (validés par le mainteneur)

| N° | Jeu | Retour | Ce qui a été fait |
|---|---|---|---|
| 73 | Coloriage | Couleurs du « + » : fixation qui reprend à zéro, points qui bougent | Le trait de l'anneau dépassait la place de sa pastille et la grille les replaçait toutes : positions fixes, 5 par rangée ; la fenêtre fermée ne suit plus le regard |
| 44 | Gribouille | Impossible de quitter la gomme en arc-en-ciel | Bouton « crayon arc-en-ciel » à côté de la gomme, entouré au départ ; aides |
| 42 | Identifier les lettres | Images pas à la bonne taille par rapport aux lettres (2 × 3) | Image entière (elle était coupée, jusqu'à 44 %), sans ses marges blanches ou transparentes, sous des cartes carrées, aux 3 niveaux ; vignette refaite |
| 37 | Où est la forme | Le losange ressemble à un carré | C'était un carré sur sa pointe : redessiné plus haut que large (340 × 580), vignette et inventaire |
| 56 | Survivre contre des robots | Nouveaux robots loin du Biboule | À 0,7 hauteur d'écran au moins de la Biboule (0,45 avant) et 0,45 de l'endroit où elle va |
| 57 | Tir | Nom « Invasion » | Renommé en français et en anglais (nom code `Shooter` gardé), licence |
| 62, 82 | Apprends les Maths, Mélanger les couleurs | Répétitions | Rien ne revient avant que tout le niveau soit passé ; maths : 3 + 4 et 4 + 3 comptent pour un, et les calculs autour des mêmes nombres sont séparés (`MathDeck`) |
| 70 | Morpion | Niveaux moyen et difficile inversés | L'ordinateur moyen oublie de bloquer une fois sur deux : un joueur attentif gagne 77, 58 et 30 parties sur 100 (facile, moyen, difficile ; 77, 9 et 30 avant) |
| 72 | Coloriage | Même palette à tous les niveaux | La palette (« nickel » pour elle) est gardée, les niveaux sont renommés d'après leurs dessins : Facile : 1 ou 2 zones, Moyen : 3 à 6, Difficile : 7 ou plus, Mes dessins ; aide corrigée |
| 84 | Où est la forme (demande du mainteneur) | « ovale » avec un « e » | Texte français et `voix.csv` ; enregistrements gardés (même prononciation) |
| 85 | Recettes magiques (demande du mainteneur) | Recette visible ou cachée | Choix en haut des variantes ; cachée : montrée 3, 4 ou 5 s, puis des « ? » ; un ingrédient trouvé réapparaît coché ; rappel en fondu à chaque erreur ; rien à choisir pendant qu'elle est montrée |
| 86, 31 | Où est-ce ? (demande du mainteneur ; la testeuse n'avait pas réussi avec le dossier) | Faire soi-même son jeu dans une fenêtre | Maquette A : « Mes jeux » (slider, au moins 2 visibles, « Créer mon Où est-ce ? » toujours à droite, rond rouge pour supprimer), éditeur écran par écran (grille, images, phrase, son, bonne réponse) ; dossier fait par GazePlay (`ou-est-ce\<nom>\jeu.json`, copies des images et des sons) ; chaque écran une fois, mélangés ; cœurs ; ancien dossier `images\<réponse>`, `questions.csv` et ligne des réglages retirés |

## Faits le 26/11/2026 (validés par le mainteneur)

| N° | Jeu | Retour | Ce qui a été fait |
|---|---|---|---|
| 45 | Gribouille | Bouton « + » qui efface tout : trop dangereux | « Nouvelle feuille » devient une corbeille, seule en bas de la barre, sous un espace ; sa fixation n'efface rien : « Effacer le dessin ? » avec ✔ et ✖ à sa place, de part et d'autre (pas sous le regard) ; ✖, un autre bouton ou 5 s sans réponse : le dessin reste ; le temps s'arrête pendant qu'on regarde ✔ ou ✖ ; boutons de la barre environ 18 % plus petits (8,5 rangées) ; aides |
| — | Gribouille | Reprendre la palette du Coloriage (remarque du 24/11) | **Abandonné** (mainteneur, 26/11) |
| 83 | Cartes à gratter | La pièce suit le regard qui sort de la zone | La zone du regard dépasse la carte d'une marge (1,5 rayon de pièce, au moins 8 % de la hauteur) : la pièce suit le regard le long du bord et gratte le bord ; plus loin, elle se lève ; levée, elle glisse jusqu'au regard sans gratter au lieu de sauter (demande du mainteneur) ; grosse pièce déjà en premier ; aides |
| 76 | Petits chevaux | Dés aidés après plusieurs échecs | Après des lancers de suite sans pouvoir bouger, le dé donne la face qu'il faut (faire arriver un pion, sinon un 6 pour sortir, sinon la plus petite qui fait bouger) : 2 lancers pour une personne, 3 pour l'ordinateur (choix du mainteneur ; elle proposait 3, et 5 pour le 6 de l'ordinateur) ; tirage gardé pour le rejeu ; aides |
| 77 | Petits chevaux | L'ordinateur fait avancer tous ses pions | Ses pions sortis avancent chacun à son tour (celui qui a bougé il y a le plus longtemps), après ses priorités (prendre, monter l'échelle, sortir) ; aides |
| 74 | Coloriage | Bouton « Imprimer » à pouvoir masquer | Réglage « Coloriage : bouton Imprimer » (Jeux, coché par défaut, choix du mainteneur ; clé `COLORING_PRINT_ENABLED`) |
| 75 | Coloriage | Enregistrement dans un dossier défini, à pouvoir interdire | Comme Gribouille : plus de fenêtre Windows, dessin gardé dans `dessins` (`coloriage_date.png`) avec un message ; réglage « Coloriage : bouton Garder mon dessin » (coché par défaut ; `COLORING_SAVE_ENABLED`) ; ligne des réglages « Mes dessins (Gribouille et Coloriage) » ; aides |
| 71 | Pierre papier ciseaux | Erreur plus visible pour qui n'entend pas | Croix rouge sur la main perdante (la main du joueur tremble), cercle et coche verts sur la gagnante, « = » jaune à l'égalité, dans les deux modes ; demandes du mainteneur : le résultat reste jusqu'à la flèche « Manche suivante » (étiquette dessous, plus de temps fixe), « Pierre… papier… ciseaux ! » et « Gagné / Perdu / Égalité » entre les deux mains ; aides |
| 68 | Fleur des nombres | Cadres de la couleur des pétales, plus épais ou remplis | Sa possibilité 1 (choix du mainteneur) : fond de chaque cadre de la couleur de son pétale, éclaircie, bordure de 10 px (5 avant), marge de 16 px ; cadres à leur place ; même rendu dans les deux thèmes (captures regardées) |
| 63 | Embouteillage | Niveau facile trop difficile | Niveau « Très facile » en premier (proposé par défaut) : 30 parkings 6 × 6, un seul véhicule à déplacer (2 coups) parmi 3 à 6 ; faits par `make_trafficjam_levels.py --very-easy` (tirage à part, les 90 autres parkings inchangés) ; aides |
| 59 | Dés | Icône « Lancer » ; dé à lancer surligné | Choix du mainteneur après essai : le bouton « Lancer » gardé dans les deux modes, avec un halo jaune qui pulse tant qu'on peut lancer (les dés à fixer en « compter » essayés puis écartés) ; aides |
| 60 | Dés | Inverser les deux modes | « Lancer les dés » en premier (proposé à l'ouverture), puis « Compter les points », qui s'ouvre sur 5 totaux (fin cachée propre à « lancer ») |
| 61 | Dés | Total plus visible (dit à voix haute, calcul décomposé) | Calcul écrit pas à pas en haut (« 3 + 5 = 8 », un élément toutes les 0,6 s, plus grand à la fin), chaque dé grossit quand son nombre s'écrit ; un seul dé : son nombre ; « Total » retiré ; **sans voix** (il faudrait générer les nombres 1 à 36, « plus », « égale ») |
| 55 | La course de grenouilles | Niveaux trop simples | Adverses plus rapides : Facile 60 à 75 s, Moyen 35 à 45 s, Difficile 20 à 26 s (90-110, 60-75, 40-50 avant ; estimation à ajuster à l'essai) ; demande du mainteneur : interrupteur « Attrapés dès qu'on les regarde / après une fixation » (anneau autour de l'insecte, réglage des cibles en mouvement dans le menu Échap) ; couleurs des grenouilles non touchées ; aides |
| 53 | Diviseur | Choix du fond | Selon le thème (choix du mainteneur) : Lapins garde la prairie aux œufs de Pâques ; Animaux et Mes images ont la même prairie sans œufs, dessinée par le jeu (touffes d'herbe) ; un disque blanc sous l'image de chaque cible (les images à fond transparent montraient l'herbe) ; aides |
| 52 | Biboule Jump | Saut et chute plus lents | Selon le niveau (choix du mainteneur) : Facile 1,6 fois plus lents, Moyen 1,25 fois, Difficile comme avant ; même hauteur de saut, gauche-droite aussi rapide ; aides |
| — | Menu (demande du mainteneur) | Nombre de variantes inutile | Ligne retirée du bas du menu, le nombre de jeux reste (`c93b94c58`) |
| 49 | Bulles | Mode plus facile (moins de bulles, plus grosses) | Interrupteur Facile / Moyen / Difficile (Facile par défaut) : 9, 16 ou 36 vitres, bulles 1,5 ou 1,2 fois plus grosses en Facile et Moyen ; Difficile = le jeu d'avant ; aides |
| 51 | Bulles | Image gardée, avec un bouton « suite » | L'image découverte reste affichée sans les bulles, sans limite de temps (choix du mainteneur), jusqu'à la flèche ronde à droite (fixation ou clic de l'adulte) ; seulement dans les Bulles pour l'instant ; aides |
| 43 | Gobelets Pass Pass | Transition entre deux tours trompeuse (la balle d'avant semble encore là) | En fin de manche, les gobelets soulevés redescendent doucement (0,45 s, ils retombaient d'un coup) ; au début de chaque manche, tous les gobelets se soulèvent ensemble : une seule balle, sous l'un d'eux ; aides |
| 36 | Où est la forme, la couleur | Modes de consigne avec exemple | Interrupteur Apprentissage / Entraînement / Maîtrise (ses noms, Apprentissage par défaut, avant les cœurs) pour la forme, la couleur et le chiffre (pas la lettre : la question la montre déjà) ; carte blanche de l'image de la bonne réponse à droite de la phrase, qui descend avec elle dans la bande ; Apprentissage : elle reste pendant le choix ; Entraînement : elle s'efface une fois les images affichées ; Maîtrise : sans exemple ; aides. Les réponses déjà affichées à la consigne : avec le point 35 (débat) |
| 46 | Gribouille | Couleur blanche à la place de la gomme | Choix du mainteneur : la gomme reste, mais se voit : une gomme dessinée suit le regard sur la feuille (comme la pièce de Cartes à gratter), une brosse à tableau sur le tableau noir (aussi dans le bouton) ; largeur effacée 2,5 %, 4,5 % ou 7 % de la hauteur de l'écran selon l'épaisseur (avant : deux fois le trait) ; aides |
| 47 | Gribouille | Points d'épaisseur de la couleur choisie | Points des 3 épaisseurs de la couleur choisie (en dégradé en Arc-en-ciel ; avec la gomme, la couleur qu'on retrouvera), contour de la couleur du texte des boutons ; aides |
| 48 | Gribouille | Mode « la fixation commence et finit le trait » | Interrupteur « Trait libre / Trait par fixation » (8 variantes, libre sans variante) ; par fixation : crayon levé, un cercle vide de la couleur suit le regard ; une fixation (3,5 % de la hauteur, temps des réglages, anneau) pose le crayon sous le cercle, une autre le lève, bouger avant la suivante ; sortir de la feuille ou perdre le regard plus de 0,35 s le lève ; souris immobile = fixation ; aides |
| — | Menu (demande du mainteneur) | Recherche vidée au retour d'une partie | Recherche, filtre « Favoris » et défilement gardés quand le menu est reconstruit (fin de partie, orientation des cartes), pas au changement de profil ; croix ronde pour vider la recherche, grisée quand elle est vide (`0500c0ada`) |

## À décider

| N° | Jeu | Retour | Remarque |
|---|---|---|---|
| 35 | Où est… | Délai trop long entre la consigne et les réponses | **Réglé le 2/12/2026** (décision du mainteneur) : le comportement actuel est validé, rien à changer ; le délai se règle par « Durée d'affichage des questions » (Jeux, 5 s par défaut, de 0,5 à 20 s) |
| 38 | Piano | Version courte (début de la chanson, puis la chanson en récompense) | **Décidé le 26/11** (maquette validée) : interrupteur « Début de la chanson / Chanson entière », début en premier ; débuts : Au clair de la lune 11 notes, Ah ! vous dirai-je maman 14, L'Ode à la joie 15, Joyeux anniversaire 6 ; récompense : la chanson entière rejouée en rythme ; statistiques inchangées. **Codé le 27/11** (`PianoLength`, interrupteur sous « Chansons / Libre » ; « La chanson entière : n notes » sous l’image pendant la récompense), à essayer |
| 39 | Piano | Choisir la chanson | **Décidé le 26/11** (maquette validée) : interrupteur « La personne choisit / Au hasard », choisir en premier ; écran « Choisis ta chanson » au début et après chaque chanson : 5 cartes par fixation (anneau au bord des cartes) au-dessus du clavier grisé, 4 chansons avec leur image et « Au hasard » (dé) ; la fin (1, 3, 5, sans fin) compte les chansons jouées. **Codé le 27/11** (`PianoChoice` ; cartes choisies après le délai des réglages, puis ce délai encore avant de jouer ; le clavier des chansons plus bas et plus petit, comme sur la maquette, celui du mode Libre inchangé), à essayer |
| 40 | Piano | Pastilles sur les touches noires (couleurs des deux touches blanches voisines) | **Décidé le 26/11** (maquette validée) : pastille ronde moitié-moitié, cerclée de blanc, dans le bas de chaque touche noire, là où se remplit l'anneau. **Codé le 27/11**, à essayer |
| 41 | Piano | Animation de fin | **Décidé le 26/11** (maquette validée) : pendant la chanson rejouée, une grande image de la chanson au-dessus du clavier se balance et rebondit à chaque note ; images OpenMoji (CC BY-SA 4.0) : lune, étoile, soleil souriant (Ode à la joie), gâteau ; les mêmes sur les cartes du choix. **Codé le 27/11** (`data/piano/images`, `make_piano_images.py`, licence, crédits et inventaire des images à jour ; dé d’« Au hasard » dessiné par le jeu), à essayer |
| 50 | Bulles | Jeu lent avec de grosses images (Mes images) | **Fait le 27/11**, validé par le mainteneur ; phrase exacte « le jeu rame […] réduire le poids des images par le logiciel ? ». Cause : chaque bulle qui réapparaissait décodait de nouveau tout le fichier sur le fil d'affichage. Chaque image des bulles est maintenant décodée une seule fois, à la taille de la plus grosse bulle, en arrière-plan pour Mes images (une bulle dont l'image n'est pas encore prête est de couleur) ; l'image à découvrir suivante est décodée en arrière-plan pendant qu'on découvre l'actuelle. Aucun fichier de l'utilisateur n'est modifié. **Étendu le 27/11 aux 13 autres jeux de « Mes images », puis aux Bulles** (demande du mainteneur, validé) : outil commun `UserImagesCache` (une image décodée une fois et redonnée, les suivantes en arrière-plan dans un budget de 200 Mo, 24 au plus ; une image pas prête est décodée tout de suite, le tirage au hasard et le rejeu sont inchangés) dans Ninja, Jeu de la taupe, Tartes à la crème, Diviseur (une image par cible), Memory, Échelle (toutes les images d'une manche), Cartes à gratter, Identifier les lettres, Blocs, Cartes magiques, Opinions, Jeu de l'œuf (une par manche) ; Casse-brique : fond décodé à la taille de l'écran et non plus de la photo |
| 54 | Course du regard | Adaptation au regard ; récompense à mesure qu'on évite les voitures | **Fait le 27/11**, validé (choix du mainteneur parmi 4 propositions ; choc inchangé) : étoiles à attraper sur la route, en y conduisant (son, « +1 ») ; « +1 » pour chaque voiture qui passe sans toucher, « Super ! » et gerbe d'étoiles toutes les 10 ; les points sont les étoiles et les voitures évitées (plus de point toutes les 3 s) ; niveau « Très facile » en premier (une voiture toutes les 2,5 s, toutes dans le même sens, lentes, pas de barrière). Étoile d'OpenMoji et sons du projet déjà livrés, rien de nouveau à l'inventaire |
| 64 | Jeu de l'oie | Visuel : contraste et taille des pions, pion actif et dé surlignés, plateau sans cases inutiles en version simple | **Fait le 27/11**, validé (maquette validée, page Design https://claude.ai/artifact/2FPr8PYRM6g4oC9C1mkGzf) : pions de 1,8 case (1,3 avant), socle cerclé et ombre ; halo jaune qui pulse sur le pion dont c'est le tour et sur « Lancer » ; plateau des règles simples (`gooseboard-simple.png`) |
| 65 | Jeu de l'oie | Règles adoucies : dés aidés, pas de retour au départ, prison réduite, arrivée aidée | **Fait le 27/11**, validé (choix du mainteneur : toujours, aussi entre personnes) : case 58 ordinaire (plateau redessiné), auberge, puits et prison : un tour ; au 3e lancer d'une personne qui peut atteindre 63 pile, le chiffre juste ; contre l'ordinateur, s'il est devant : 63 si possible, sinon une oie ou le pont, sinon 12 ou 11 hors piège. L'aide liste les différences avec le jeu classique (demande du mainteneur) |
| 66 | Jeu de l'oie | Compréhension : pion plus lent, points du dé remplis case par case, couleur du pion choisie | **Fait le 27/11**, validé : 0,5 s par case (0,28 avant) ; dés à plat en bas à droite, un point rempli de la couleur du pion à chaque case, « n cases sur N » ; écran « Choisis ta Biboule » (chaque personne à son tour, couleurs prises grisées, l'ordinateur prend les autres) |
| 67 | Fleur des nombres | Variante « même nombre dans chaque pétale » | **Réglé le 2/12/2026** (décision du mainteneur) : pas de nouvelle variante, le jeu reste tel quel |
| 69 | Morpion | Écran de récompense | **Fait le 27/11**, validé : à chaque partie gagnée par une personne (pas par l'ordinateur, pas en cas de nul), confettis sur tout l'écran et deux Biboules de la couleur du gagnant (rouge pour les croix, bleue pour les ronds) qui sautent à côté de la grille, pendant les 2,5 s de la fin de partie ; composant commun `Celebration` (gazeplay-games-commons), réutilisable par d'autres jeux. Le match gagné finit toujours par l'écran « Bravo » (sa Biboule : point 88) |
| 80 | J'ai un Biboule ! (`Pet`) | Sons sur les actions ; plus de choix (jeux, plats) | **Fait le 27/11**, validé (choix du mainteneur) : sons faits par script (`make_pet_sounds.py` : caresse, bouchée, douche, jouet, jauge qui monte) ; cuisine : 4 plats au choix sur la table (bol de purée, pomme, banane, gâteau), regarder un plat le prend ; jardin : 3 jouets en bas à droite (ballon, balles de jonglage, cerceau) pris par fixation, chacun son jeu ; images OpenMoji et dessinées (`make_pet_choices_images.py`), inventaires et crédits à jour |
| 81 | Les bruits de la vie | Sons du singe et du dauphin ; scène de la mer avec une surface | **Fait le 27/11**, validé (choix du mainteneur : tout) : le jeu devient « Les cris des animaux » ; sons plus typiques du lion (rugissements), du singe (chimpanzé) et du dauphin ; savane : hippopotame et éléphant (venu de la jungle) à la place de la girafe et du crocodile ; mer avec la surface (ciel, mouette dessinée, voilier avec sa cloche faite par script, dauphin qui saute), le reste sous l'eau. Sons de Wikimedia Commons (CC BY 4.0 ou CC0), les 8 s les plus fortes |

## Demandes du mainteneur du 25/11/2026 (à faire)

Notées telles que demandées ; rien n'est codé.

| N° | Jeu | Demande | Remarque |
|---|---|---|---|
| 87 | Eval | **À faire en dernier (mainteneur, 25/11).** Écrans avec une **croix de fixation** : noter quand la personne entre dessus, en sort, combien de temps elle y reste, etc., **que la croix soit fixable ou non** | Répond au point 28 (croix absente d'`echantillons.csv`). Touche les fichiers de résultats d'Eval : expliquer l'impact et versionner (`formatVersion`) avant de coder, et mettre à jour l'aide « Comprendre les fichiers de résultats » **Fait le 27/11**, validé (choix du mainteneur : même zone que la croix à fixer, durée par passage et total par écran, regard et souris séparés, aucune nouvelle colonne) : `croix` dans la Cible d'`echantillons.csv` aussi pour une croix non fixable ; `entree`/`sortie` dans `evenements.csv`, la durée du passage dans le Détail de la `sortie` ; `temps_croix` par source à la fin de l'écran (« 3210 ms en 2 passages », même à 0) ; passage pas fini fermé à la fin de l'écran (après `fixation_validee`) ; `formatVersion` 2 ; aide des fichiers à jour |
| 88 | Tous les jeux (écran « Bravo ») | **À faire à la fin (mainteneur, 26/11).** La Biboule de l'écran de victoire est mal détourée et un peu pixelisée : la rendre propre | Image `data/common/images/bravo.gif` (`Bravo`), 891 × 627, GIF à palette (2 images) : sa transparence est tout ou rien, d'où le bord en escalier. Piste : la redessiner (comme la Biboule des jeux revus) ou en faire un PNG à transparence douce, à plus grande taille ; **Fait le 27/11**, validé (choix du mainteneur : la Biboule d'origine, redessinée à l'identique) : deux images PNG lisses, deux fois plus grandes (`bravo-1.png` clin d'œil et bouche ouverte, `bravo-2.png` yeux ouverts), sur les contours du GIF, qui alternent toutes les 2 s (`Bravo`, minuterie arrêtée à la fin et au retrait) ; `make_bravo_images.py` ; GIF gardé non livré dans `biboule-originale/autres` ; inventaire, crédits, licence |

## Rien à faire

Labyrinthe, Quatre en ligne, Ordre, Jeu de taquin, Défendre le château, La bataille de l'espace, Sprint jusqu'à
l'arrivée, Suivre le chemin, Échelle, J'ai un œuf : « nickel » selon la testeuse.

## Retours de la réunion du 2/12/2026

Liste reçue du mainteneur le 2/12/2026, numérotée D1 à D21 (D pour décembre, pour ne pas mêler ces numéros à ceux de
la première liste). Décisions du mainteneur du même jour. Méthode inchangée : un point codé, vérifié par le mainteneur,
commité, puis le suivant.

| N° | Jeu | Retour | Décision, état |
|---|---|---|---|
| D1 | Où est le drapeau ? | Mode « Apprentissage » | Les 3 choix Apprentissage / Entraînement / Maîtrise, comme Où est la forme, la couleur, le chiffre. **Codé le 2/12**, à vérifier : interrupteur de l'exemple dans toutes les variantes des drapeaux (`WhereIsItVariants.withEndsAndExamples`, `WhereIsTheFlagGameLauncher`), le drapeau de la bonne réponse à droite de la question ; aide du jeu mise à jour |
| D2 | Gribouille (Tableau noir) | Une éponge à la place de la brosse | **Codé le 2/12**, à vérifier : éponge jaune avec ses trous (`Scribble.boardSponge`), sous le regard et sur le bouton de la gomme ; la gomme rose reste sur la feuille blanche |
| D3 | Gribouille | Option avec ou sans le stylo qui suit le regard | Dans toutes les variantes. **Codé le 2/12**, à vérifier : interrupteur « Avec le stylo / Sans le stylo » (`ScribblePenShown`, `ScribblePenHidden`, « Avec » proposé en premier) ; crayon dessiné sur la feuille, bâton de craie sur le tableau noir (choix du mainteneur), de l'encre choisie (arc-en-ciel en mode Arc-en-ciel), pointe sur le trait, au milieu de la feuille au départ puis là où le trait s'est arrêté ; la gomme ou l'éponge à sa place quand on efface |
| D4 | Gribouille | Retour en arrière | Tracé par fixation seulement : chaque trait entre deux levers du stylo est noté, le retour en arrière retire le dernier. Pas en tracé libre. **Codé le 2/12**, à vérifier : bouton « Annuler » (icône flèche) à côté de la gomme, en trait par fixation seulement, grisé quand il n'y a rien à annuler ; chaque trait garde la partie de la feuille qu'il couvre telle qu'elle était avant lui (50 traits au plus) ; les coups de gomme sont des traits comme les autres ; une nouvelle feuille vide la liste |
| D5 | Gribouille | Retirer le mode Arc-en-ciel | L'arc-en-ciel devient une couleur de la palette des autres variantes. **Codé le 2/12**, à vérifier : `ScribbleMode` retiré, bouton arc-en-ciel après les 8 couleurs ; variantes : le trait en haut, le stylo en bas, la feuille en boutons (8 variantes) ; barre d'outils de 8 rangées en trait par fixation (avec « Annuler »), 7 en trait libre ; aide du jeu mise à jour (D2 à D5) |
| D6 | Menu Échap | Curseurs par crans avec − et + | Boutons − et + sur tous les curseurs, cran adapté : 0,10 s pour les durées, 5 % pour le volume et l'opacité, 1 pour l'épaisseur de l'anneau. **Codé le 2/12**, à vérifier : boutons ronds − et + de part et d'autre de chaque curseur du menu Échap et des réglages (`GameMenuControls.withStepButtons`), grisés au bout du curseur ; fixation 0,10 s, volumes et opacité 5 %, épaisseur 1 %, taille 5 %, vitesse par ses crans (× 0,5 au-dessus de × 1, × 0,1 en dessous) ; d'une valeur entre deux crans, le cran suivant |
| D7 | La course des grenouilles ! | Les Biboules volantes se chevauchent | Elles rebondissent entre elles, pour ne pas perdre la fixation. **Codé le 2/12**, à vérifier : vol continu (`Race.stepSky`, une minuterie à la place d'un trajet par Biboule), nouveau cap toutes les 2,5 à 5 s, rebonds sur les bords du ciel et entre Biboules (cercle de l'anneau : deux anneaux ne se chevauchent plus), vitesse réglée par la vitesse des animations |
| D8 | La course des grenouilles !, et tous les jeux | Le menu Échap ne met pas le jeu en pause | **Fait le 3/12** dans tous les jeux, chacun validé par le mainteneur puis commité (voir ci-dessous) |
| D9 | Survivre contre des robots | La balle se voit mal sur certains fonds (nuages) | **Codé le 2/12**, à vérifier : étincelles jaune or et tirs rouge vif, un peu plus grands, contour sombre épais et liseré blanc (visibles sur le ciel, l'herbe et la cour) ; taille des collisions inchangée |
| D10 | Invasion | Biboule jaune sur fond jaune | **Codé le 2/12**, à vérifier : les cibles passent par 5 couleurs sur leur trajet, toutes par le jaune ; pour les Biboules, violet et rose à la place du jaune et de l'orange (choix du mainteneur, `ShooterGame.BIBOULE_COLORS`, `Violet.png` et `Pink.png` dessinées par `make_shooter_images.py` ; `Yellow.png` et `Orange.png` gardées, sources des images d'Apprends les Maths et du Jeu de taquin) ; les robots gardent leurs couleurs |
| D11 | Dés | Voix pour compter les points | Seulement dans la variante où l'on lance les dés et compte : la voix dit tout (« 1 + 1 = 2 ») ; la variante « trouver le résultat » reste telle quelle. **Abandonné le 2/12** (décision du mainteneur) : la synthèse Piper des mots isolés (nombres de 1 à 36, « plus », « égale ») est instable, surtout la voix anglaise d'homme (jusqu'à 3 s de babillage après « nine »), et les mots ne tiennent pas dans les 0,6 s entre deux éléments de la somme |
| D12 | Embouteillage | Variantes 1, 2, 3, 5 coups et guide | **Fait le 3/12** (décision du mainteneur : 2, 3, 4 et 5 coups, le coup de la voiture rouge compté) : boutons principaux = nombre de coups au moins (`RushHourLevel`, indication de difficulté seulement, le joueur fait autant de coups qu'il veut) ; niveaux Très facile à Difficile retirés, parkings de plus de 5 coups supprimés ; 30 parkings de 2 coups (ancien Très facile) et 15 de 3, 4 et 5 coups (`make_trafficjam_levels.py`, fichier `<coups> <cases>`) ; guide mis à jour |
| D13 | Embouteillage, ou tous les jeux ? | Variantes : nombre de fois + Sans fin | **Fait le 3/12 dans Embouteillage** : 1 fois, 3 fois, 5 fois, Sans fin passés en bas de la fenêtre, à la place des niveaux (1 fois choisi à l'ouverture). **Étendu à tous les jeux les 3 et 4/12** (demande du mainteneur) : une fin en bas et un Sans fin à droite dans chaque jeu qui n'en avait pas, la plus courte choisie à l'ouverture, « Bravo » puis les statistiques après la dernière manche ; et, avec cœurs, les 3 cœurs rendus à chaque nouvelle manche dans les jeux où une manche permet plusieurs erreurs (Fleur des nombres, Point par point, Échelle, Identifier les lettres, Cartes magiques, Bouteille, Fabrique à gâteaux, Mélanger les couleurs ; pas Recettes magiques : 2 mauvais ingrédients par recette, on n'aurait plus jamais perdu). Détail : `REVUE_DES_JEUX.md`, sections du 4/12 |
| D14 | Application | Plantage après plusieurs parties, plus de jeu lancé | **Fait le 2/12** (`174a1b17d`) : fuite de mémoire du menu (anciens menus retenus par le traducteur, la musique et la fenêtre), `MenuMemoryTest` |
| D15 | Nouveau jeu | Un jeu sur la quantité | À imaginer ensemble |
| D16 | Pierre papier ciseaux, « Apprendre la règle » | Revoir l'aléatoire | Pour chaque choix de l'enfant, l'ordinateur joue ses 3 réponses dans un ordre mélangé (les 9 situations) ; « Contre l'ordinateur » garde le hasard. Aussi : « Toi » et « Ordinateur » plus lisibles. **Codé le 2/12**, à vérifier : en « Apprendre la règle », l'ordinateur montre ses 3 signes par paquets mélangés (chacun une fois tous les 3 tours, jamais deux fois de suite, `nextLearningSign`) ; « Contre l'ordinateur » inchangé ; « Toi » et « Ordinateur » sur des étiquettes arrondies, plus grandes ; aide mise à jour |
| D17 | Pierre papier ciseaux | Voix qui disent la règle (« Les ciseaux coupent le papier »…) | **Laissé de côté le 2/12** (décision du mainteneur), à reprendre plus tard |
| D18 | Cartes magiques, et jeux semblables | Le dos des cartes a la couleur de l'anneau de fixation | Choix B. **Codé le 2/12**, à vérifier : dos graphite (`-gp-card-back`, #262A33 en clair, #2F3440 en sombre) dans Memory et Cartes magiques, anneau visible dans ses 14 couleurs (contraste ≥ 2,5) ; liseré blanc sous l'anneau retiré. Opinions, Où est… et Blocs : cartes blanches depuis le point 29, rien à changer |
| D19 | J'ai un œuf (Jeu de l'œuf) | Toujours le même cri à l'éclosion | Le cri de l'animal qui sort. **Codé le 2/12**, à vérifier : seuls les 5 animaux dont on a un cri libre restent (poussin, canard, serpent, oiseau, perroquet ; décision du mainteneur), les 9 autres images retirées ; chacun pousse son cri en sortant (extraits de 2,5 s des sons de « Quel est ce son ? » et des Sons de la vie, `make_egg_cries.py`, `data/egg/CREDITS.txt`) ; « Mes images » garde le son d'éclosion ; aide mise à jour |
| D20 | Menu Échap d'une évaluation | Nom de l'évaluation et mode de passation | Affichés sans pouvoir les changer. **Codé le 2/12**, à vérifier : carte « Cette passation » en haut du menu Échap d'une évaluation (et de son test), le nom de l'évaluation et le mode de passation, en texte seulement (`GameLifeCycle.menuInformation`, `GazeplayEval`) |
| D21 | GazePlay Eval | Cadres vides choisis visibles et sélectionnables | **Fait le 4/12**, essayé par le mainteneur : clé `visible` du site lue, cadres vides sans icône, tout mélangé, cases nommées par leur contenu, colonne Informations, `formatVersion` 4, toutes les cases d'un écran de la même taille (`GazePlayEval.md` 25) ; **le 7/12**, site et application alignés, confirmé par la dernière archive du site |

### D8 : la pause du menu Échap (faite le 3/12/2026)

Constat (2/12/2026) : à l'ouverture du menu Échap, seuls le regard, la souris et le clavier sont coupés
(`GameContextFactory.setMenuOpen`) ; les boucles et les animations des jeux continuent.

Écarté : figer l'horloge commune de JavaFX (`Toolkit.getPrimaryTimer().pause()`, avec `--add-exports`). Codé puis
retiré le 2/12 : la méthode existe dans JavaFX 21 (tests) mais plus dans JavaFX 25 (distributions), vérifié avec le
JRE Zulu FX (`NoSuchMethodException`) ; aucun autre moyen public, et passer par les détails internes de JavaFX est trop
fragile.

Plan retenu, jeu par jeu (même principe que GazePlay Eval, confirmé par le mainteneur le 3/12) :
1. **Base commune, faite le 3/12** : `GamePause` (`gazeplay-games-commons`, `IGameContext.getPause()`), mise en pause
   par `GameContextFactory` à l'ouverture du menu. Les animations JavaFX déclarées (`declare`, ou lancées par `play`,
   `playFromStart`) qui tournent s'arrêtent et reprennent là où elles étaient ; une animation lancée pendant la pause
   part à sa fin ; une animation arrêtée par le jeu pendant la pause reste arrêtée. Déjà dans la base : le délai avant
   sélection (`onGameStarted`) et le « Bravo » avec ses confettis. Une partie quittée ou recommencée pendant la pause
   ne repart pas, ses sons sont coupés.
2. **Les sons (décision du mainteneur du 3/12)** : un son du jeu en cours (la poule de Sons de la vie, par exemple) se
   met en pause et reprend là où il était ; un son demandé pendant la pause attend sa fin (`ForegroundSoundsUtils`,
   `SoundManager`). **La musique ne s'arrête jamais.**
3. Les boucles `AnimationTimer` : **constat du 3/12, 40 des 41 boucles sautent déjà leurs images menu ouvert**
   (`Stats.isConfigMenuOpen()`) ; seule La course des grenouilles ! ne le fait pas.
4. Les animations JavaFX des jeux (41 fichiers, plus `gazeplay-games-commons`) déclarées à l'outil, en commençant par
   La course des grenouilles !, essai par groupes de jeux dans l'ordre du menu, validé par le mainteneur.
5. **Règle des fixations (décision du mainteneur du 3/12, après l'essai de La course des grenouilles !)** : ouvrir le
   menu Échap compte comme quitter la cible. Une fixation en cours repart de zéro, ou garde sa progression avec le
   réglage des cibles mobiles, et ne reprend que si l'on regarde de nouveau la cible (avant : elle continuait seule à
   la fermeture du menu). `GamePause` prévient le jeu (`pausedProperty`) avant de mettre en pause ses animations.
6. **Fait le 3/12 dans tous les jeux du menu**, dans l'ordre du menu, un commit par jeu (`retour D8`), chacun essayé et
   validé par le mainteneur. Chaque jeu écoute `pausedProperty` et quitte sa cible ; ses animations passent par
   `GamePause.play` ou `playFromStart`. Les composants s'en chargent eux-mêmes, par un écouteur faible : `GazeRoundButton`,
   `ProgressButton` (Jeu des petits chevaux), et les cartes ou cibles de La fleur des nombres, Les cris des animaux,
   Memory, Opinions, Où est… (avec « Où est-ce ? », Quel est ce son ? et Trouve l'intrus, même jeu), Trouve les
   différences et les couleurs du Coloriage. Le dé (`DiceRoller.setPause`) roule par la pause dans Dés, Jeu de l'oie et
   Jeu des petits chevaux. L'anneau à durée du Coloriage (`FixationRing.start`) est arrêté par le jeu. Un test par jeu
   vérifie qu'une fixation n'aboutit pas après le menu sans nouveau regard. Limite : au Piano, une note MIDI déjà jouée
   ne se met pas en pause. Défendre le château garde sa boutique ouverte.
7. **Rejeu (3/12, décision du mainteneur, après la vérification de D8)** : les ouvertures du menu sont enregistrées
   (`menuPeriods` de `replayData.json`, clé ajoutée à la v6 avant sa publication, comme `selectionDelays` ; `start` et
   `end` en ms depuis `gameStartedTime`, comme les points ; `MenuTime.between`). Le rejeu met le jeu en pause aux mêmes
   moments (`ReplayingGameFromJson.setMenuOpenInReplay` : boucles, animations, sons, cible quittée), sans montrer le
   menu. Un fichier sans la clé (v1, ou v6 écrit avant) est rejoué sans pause, comme avant ; aucun fichier n'est réécrit.

GazePlay Eval garde sa propre pause : il met déjà en pause ses écrans, sons et vidéos (`GazeplayEval.watchMenu`) ;
vérifié par le mainteneur le 2/12 au soir, dans une vraie évaluation : Échap sur une vidéo l'arrête, elle reprend à la
fermeture du menu. Il ne déclare rien à `GamePause`.
