# Refonte graphique des menus — état des lieux et plan

Rédigé le 27/10/2026, branche `addClaudeCode`. Travail commencé le 28/10/2026 : étapes 0 à 2 validées et commitées,
étape 3 (profils) faite, en attente du retour du mainteneur (section 8). Ce document sert de référence à chaque étape
et sera complété au fur et à mesure.

Écrans concernés : **choix du mode**, **choix de l'utilisateur** (profils), **menu principal** (jeux et évaluations),
**paramètres**.

## 1. Décisions du mainteneur (27/10/2026)

| Sujet | Décision |
|---|---|
| Direction | Quelque chose de **plus moderne, actuel**. |
| Clair / sombre | **Gardés tous les deux.** |
| Thèmes de couleur | On **peut s'en passer** si besoin. |
| Paramètres | Mise en page **au choix de Claude** ; le mainteneur fera des retours. |
| Menu des jeux | **On garde** les cartes, l'orientation, les filtres et les favoris, mais on les modernise. |
| Profils | ~~Tout au même endroit~~ : précisé plus bas, **on laisse comme aujourd'hui** (question 4). |
| Choix du mode | **Ajouter des icônes.** Boutons nommés **« GazePlay Learning Games »** et **« GazePlay Learning Eval »**. |
| Organisation | Une première passe pour s'organiser et tout documenter aujourd'hui ; on code à partir de demain. |
| Couleurs (réponse à la question 1) | **Chaleureux et un peu coloré : le public est surtout composé d'enfants.** |
| Thèmes de couleur (question 2) | **Au choix de Claude** : ils deviennent un choix de couleur d'accent (3.3). |
| Police (question 3) | **Adaptée aux enfants en priorité** (3.4). |
| Profils (question 4) | **On laisse comme aujourd'hui** : mêmes fenêtres de création, de modification et de suppression. Seule l'apparence est mise au style commun (4.2). |

Rappel : les menus restent à la souris et au clavier (regard dans les menus retiré, `docs/suivi/GazePlayEval.md` 14.3).

## 2. État actuel (faits relevés dans le code)

### 2.1 Les écrans

| Écran | Code | Taille | Constats |
|---|---|---|---|
| Choix du mode | `ui/scenes/modeselect/ModeSelectionContext` | 110 lignes | Logo animé, une question, deux gros boutons de texte (nom + description), quitter. 6 styles écrits dans le code (`setStyle`), sans icône. |
| Profils | `ui/scenes/userselect/UserProfileContext` | 737 lignes | Grille de cartes (image + nom), carte « Ajouter » ; création, modification et suppression dans **des fenêtres séparées** (`createDialog`, `createRemoveDialog`) ; boutons modifier/supprimer en petites images PNG ; rappel du mode et « Changer de mode ». |
| Menu des jeux | `ui/scenes/gamemenu/HomeMenuScreen` (535) + cartes `GameMenuFactory` (286) | 821 lignes | Barre de recherche, filtres de catégorie en **cases à cocher**, cartes (miniature, nom, description, icône de catégorie, cœur des favoris), favoris d'abord, flèches de défilement, barre du bas (réglages, musique, rejeu, plein écran), profils et quitter en haut. Orientation horizontale ou verticale (`GameButtonOrientation`). |
| Fenêtre des variantes | `GameVariantDialog` | ~430 lignes | Fenêtre séparée, boutons `gameChooserButton gameVariation`. |
| Menu des évaluations | `ui/scenes/evalmenu/EvalMenuScreen` (194) + `EvalChooserDialog` (122) | 316 lignes | Écrit le 27/10/2026, styles dans le code (8 `setStyle`). |
| Paramètres | `ui/scenes/configuration/ConfigurationContext` | 1 416 lignes | **Une seule longue grille** « libellé : champ » dans un `ScrollPane`, titres de rubrique (Langue, Jeux, Oculomètre, Graphismes, Dossiers, Évaluations, Statistiques avec sous-rubriques). Rubriques selon le mode. |

### 2.2 Les styles

- `CssUtil.setPreferredStylesheets` (module `games-commons`) met sur une scène, dans l'ordre :
  1. `base-light.css` ou `base-dark.css` (139 lignes chacun, presque identiques : couleurs de base `-fx-base`,
     `-fx-background`, titres) ;
  2. un fichier de tailles selon la largeur de l'écran, de `base-max-width-0800.css` à `2560`. Il ne règle que les
     cartes des jeux et les boutons des variantes ;
  3. le thème de couleur (`CSS_FILE`) : 6 feuilles `main-*.css` (dégradés de 2017 sur `.button`, `.choice-box`,
     `.spinner`, `.toggle-button`), plus « Système » (aucune feuille), **Argent et or** par défaut ;
  4. les `.css` du dossier `styles` de l'utilisateur.
- Style actuel : angles droits (`-fx-background-radius: 0`), cartes noires bordées de blanc avec une ombre blanche,
  dégradés, police `sans-serif` du système à 11 pt. **Aucune police n'est livrée** (le logo est une image).
- **Le fond de chaque écran est écrit dans le code Java** : noir ou `#fffaf0` selon `isDarkThemeEnabled()`, recopié
  dans au moins 6 écrans (choix du mode, profils, menu des jeux, menu des évaluations, paramètres, statistiques).
- Icônes : des PNG de styles variés dans `data/common/images` (`power-off.png`, `logout.png`, `arrow-up.png`,
  `configuration-button-alt3.png`, `heart_filled.png`…), affichés par `CustomButton` (17 appels). **Ils servent aussi
  dans les jeux** (barre de contrôle).

### 2.3 Ce qui est partagé avec les jeux (risque principal)

- **Fait** : la JVM d'une partie applique les mêmes feuilles de style (`GameContextFactory` lit aussi le thème sombre).
  Les classes `.button`, `.choice-box`, `gameChooserButton` (utilisée par `games/colors/ColorToolBox` et
  `CustomColorPicker`) ou `.root` touchent donc aussi les jeux.
- **Fait** : les réglages Couleur de fond, Fond activé et le style de fond (`BackgroundStyle`) sont lus **par les
  jeux** (Biboule Jump, Bulles, Gâteaux, Diviseur, Dés…), pas par les menus. Ils restent tels quels.
- **Recommandation** : mettre les nouveaux styles **sous une classe racine propre aux menus** (`.gp-menu`, posée sur la
  racine de chaque écran refait). Les jeux ne la portent pas : rien ne change pour eux.

## 3. Direction proposée

### 3.1 Principes

- **Plat et aéré** : surfaces unies, angles arrondis (12 à 16 px), ombres légères, marges régulières (8, 16, 24,
  32 px), pas de dégradés.
- **Chaleureux et coloré, pour des enfants** : une couleur d'accent chaude (orange corail) pour l'action principale,
  la sélection et le focus. Des couleurs vives secondaires donnent à chaque catégorie de jeux et à chaque mode sa
  couleur. Les fonds restent doux (crème en clair, brun très foncé en sombre) pour ne pas fatiguer les yeux.
- **Hiérarchie claire** : un grand titre par écran, des sous-titres, du texte secondaire plus discret.
- **Gros éléments cliquables** : le public (enfants, personnes en situation de handicap, examinateurs) et l'usage sur
  grand écran le demandent.
- **États visibles** : survol, appui, focus clavier (anneau d'accent), désactivé.
- **Mêmes composants partout** : barre du haut, cartes, boutons principaux et secondaires, champs, interrupteurs.

### 3.2 Couleurs (jetons)

JavaFX (API 21) n'a pas de variables CSS, mais il a les **couleurs nommées** (*looked-up colors*), définies une fois et
réutilisées. Proposition, à ajuster sur captures :

| Jeton | Clair | Sombre | Rôle |
|---|---|---|---|
| `-gp-bg` | `#FFF8EF` (crème) | `#1B1612` (brun très foncé) | Fond de l'écran |
| `-gp-surface` | `#FFFFFF` | `#2A221C` | Cartes, panneaux |
| `-gp-surface-hover` | `#FFF0DE` | `#362C24` | Survol |
| `-gp-border` | `#F1E2CF` | `#45382D` | Bordures fines |
| `-gp-text` | `#2B2118` | `#FFF4E8` | Texte |
| `-gp-text-muted` | `#76665A` | `#C8B8A8` | Texte secondaire |
| `-gp-accent` | `#F2643A` (orange corail) | `#FF7E57` | Action principale, sélection, focus |
| `-gp-on-accent` | `#FFFFFF` | `#1B1612` | Texte sur l'accent |
| `-gp-yellow` | `#FFC23C` | `#FFCF5C` | Couleurs secondaires : catégories, |
| `-gp-teal` | `#22B3A6` | `#3CCFC1` | modes, icônes, illustrations |
| `-gp-violet` | `#8A63D2` | `#A988EA` | |
| `-gp-sky` | `#3D9BE9` | `#63B3F5` | |
| `-gp-danger` | `#D64545` | `#FF6B6B` | Suppression |

Exemples : **GazePlay Learning Games** en orange corail, **GazePlay Learning Eval** en turquoise (l'adulte qui fait
passer l'évaluation distingue ainsi les deux modes au premier coup d'œil). Valeurs de départ, à ajuster sur
captures.

Les fichiers `base-light.css` / `base-dark.css` définissent les jetons ; une nouvelle feuille `menus.css` les utilise
sous `.gp-menu`. Les contrastes texte/fond visent au moins 4,5:1 (WCAG AA), à vérifier.

### 3.3 Thèmes de couleur

- **Décision (laissée à Claude par le mainteneur)** : les 7 thèmes deviennent un **choix de couleur d'accent**,
  libellé « Couleur principale ». Par défaut : **orange corail**. Les autres choix restent chaleureux et lisibles sur
  les deux fonds : orange, vert, bleu ciel, bleu, violet, rose. La clé `CSS_FILE` garde ses valeurs
  (`builtin:ORANGE`…) : chaque valeur donne une couleur d'accent, et un ancien fichier de réglages reste lisible.
  `builtin:SILVER_AND_GOLD`, ancien défaut, et « Système » donnent l'orange corail. Les feuilles `main-*.css` ne
  servent plus aux menus.
- **À vérifier** : `.button`, `.choice-box` et `.spinner` des feuilles `main-*.css` touchent aussi les jeux. Si on
  arrête de les charger, l'apparence de certains contrôles dans les jeux change. À regarder jeu par jeu, ou alors on
  continue de charger ces feuilles dans les jeux seulement.
- Le dossier `styles` de l'utilisateur reste chargé en dernier.

### 3.4 Police

- **Fait** : aucune police n'est livrée ; l'apparence dépend du système.
- **Décision du mainteneur** : une police **adaptée aux enfants en priorité**.
- **Recommandation** : deux polices libres (licence OFL 1.1, compatible avec GPL-3.0), chargées au démarrage
  (`Font.loadFont`) :
  - **Andika** (SIL) pour les textes. Elle est conçue pour les lecteurs débutants : les lettres sont bien
    distinctes (I, l, 1) et le « a » et le « g » ont la forme apprise à l'école ;
  - **Fredoka** pour les titres et les noms des modes : ronde et joyeuse, c'est déjà la police du mot « Learning »
    du logo.
- **À vérifier à l'intégration** : la licence et les fichiers de chaque police, les accents et les autres alphabets
  des langues de GazePlay (dont l'arabe et le chinois : la police du système prendra le relais pour ces écritures),
  et le poids des fichiers.

### 3.5 Icônes

- **Recommandation** : un **jeu d'icônes unique**, dessiné en vecteurs (`SVGPath` de JavaFX), donc net à toutes les
  tailles et coloré par le jeton de texte ou d'accent (clair et sombre sans deux jeux d'images). Candidats : **Material
  Symbols** (Apache-2.0) ou **Lucide** (ISC), deux licences compatibles avec GPL-3.0. Licence à vérifier avant
  d'intégrer, et mention dans les licences de la distribution.
- Les icônes des menus seulement : les PNG restent pour les jeux (barre de contrôle), pour ne rien changer de leur côté.
- Choix du mode : **une manette** pour « GazePlay Learning Games », **un presse-papiers avec une coche** (ou un
  graphique) pour « GazePlay Learning Eval ».

## 4. Proposition par écran

### 4.1 Choix du mode

- En haut : le logo GazePlay Learning (plus petit qu'aujourd'hui) et, à droite, quitter (icône).
- Au centre : « Choisissez un mode », puis **deux grandes cartes côte à côte** : une icône (environ 96 px), le nom
  **« GazePlay Learning Games »** ou **« GazePlay Learning Eval »**, une ligne de description. Survol, focus clavier,
  Entrée et Espace comme aujourd'hui. Sur un écran étroit, les cartes passent l'une sous l'autre.
- Les noms des modes sont des noms de produit, identiques dans toutes les langues. Les clés `ModeGames` et
  `ModeEvaluations` servent aussi au rappel du mode sur la page des profils et au titre du menu des évaluations : le
  nouveau nom y apparaîtra aussi (cohérent).
- `ModeSelectionContext` est petit : c'est **le premier écran à refaire**, pour valider le style avant les autres.

### 4.2 Profils (fonctionnement inchangé)

- **Décision du mainteneur** : on laisse le fonctionnement actuel. La grille des profils, la carte « Ajouter » et les
  fenêtres de création, de modification et de suppression restent les mêmes.
- **Seule l'apparence suit le style commun** : fond, cartes arrondies, avatars ronds, police, boutons modifier et
  supprimer en icônes, fenêtres aux couleurs des menus. En haut : le logo, le mode en cours (« GazePlay Learning
  Games » ou « Eval ») avec « Changer de mode », et quitter.
- Code : changements de style seulement. `UserProfileContextTest` ne devrait pas changer (hypothèse).

### 4.3 Menu principal des jeux

- **Barre du haut** : petit logo, **champ de recherche** (icône loupe), puis à droite le mode et le profil (puce), les
  réglages, le plein écran, les profils et quitter. Tout en icônes avec infobulles.
- **Filtres** : les cases à cocher des catégories deviennent des **puces à bascule** (*chips*), avec l'icône de la
  catégorie. Même réglage enregistré (catégories cachées).
- **Favoris** : une rangée « Favoris » en tête quand il y en a, puis « Tous les jeux ». Le cœur reste sur la carte, à
  l'angle, visible au survol (et toujours visible s'il est plein).
- **Cartes** : arrondies, grande miniature, nom en gras, description sur deux lignes au plus, icône de catégorie
  discrète, légère élévation au survol.
  - Orientation **verticale** : grille de cartes « image au-dessus ».
  - Orientation **horizontale** : cartes larges « image à gauche, texte à droite ».
- **Défilement** : la molette et la barre restent ; les flèches de défilement restent, avec un nouveau style.
- **Barre du bas** : musique (`QuickControlPanel`) et rejeu, dans le même style.
- **Fenêtre des variantes** : même style que les cartes (titre, boutons-cartes, Annuler). Elle reste une fenêtre, comme
  la fenêtre des évaluations et les fenêtres des profils.

### 4.4 Menu principal des évaluations

- Même barre du haut que le menu des jeux.
- Au centre : une **grande carte « Lancer une évaluation »** (action principale, couleur d'accent) avec le nombre
  d'évaluations importées. Dessous, deux cartes secondaires : « Importer une évaluation » et « Résultats des
  évaluations ».
- La fenêtre de choix : une liste de cartes (une par évaluation, avec son nom), Annuler.

### 4.5 Paramètres

- **Proposition** : une page en deux colonnes.
  - **À gauche, la liste des rubriques**, avec une icône chacune : Langue, Jeux, Oculomètre, Apparence, Dossiers,
    Évaluations, Statistiques. Seules celles du mode en cours sont affichées, comme aujourd'hui.
  - **À droite, la rubrique choisie**, en cartes. Une ligne par réglage : le libellé (et une courte explication au
    besoin) à gauche, le contrôle à droite.
  - Un retour au menu en haut à gauche.
- **Contrôles modernisés** : interrupteurs (*switches*, une `CheckBox` stylée) pour les oui/non, listes déroulantes
  et champs numériques arrondis, boutons « Choisir un dossier » avec le chemin affiché.
- Les réglages s'appliquent toujours dès qu'on les change (rien ne change dans `Configuration` ni dans les clés).
- **Code** : `ConfigurationContext` (1 416 lignes) sera découpé, une petite classe par rubrique. Les contrôles et leurs
  liaisons aux propriétés sont gardés tels quels. Les tests qui comptent les nœuds de la grille
  (`ConfigurationContextTest`) seront réécrits pour chercher les réglages par leur nom, pas par leur position.
- Le mainteneur fera ses retours sur cette proposition.

## 5. Organisation du travail

Chaque étape : `./gradlew build` (tests et SpotBugs), `smokeTest`, `allGamesTest` dès qu'une feuille de style
partagée change, vérification à l'œil en clair et en sombre, en 1366 et 1920 de large. Puis retour du mainteneur avant
l'étape suivante. Commit et push sur demande, sur `addClaudeCode` seulement.

| Étape | Contenu | Pourquoi dans cet ordre |
|---|---|---|
| 0 | Captures « avant » des quatre écrans, en clair et en sombre | Comparer avant/après |
| 1 | Socle : jetons clair/sombre, `menus.css` sous `.gp-menu`, police, jeu d'icônes, composants communs (barre du haut, carte, boutons), fond des écrans passé du code Java aux feuilles de style | Tout le reste s'appuie dessus |
| 2 | Choix du mode (icônes, nouveaux noms) | Petit écran : valide le style |
| 3 | Profils : apparence seulement | Indépendant des menus |
| 4 | Menu des jeux, puis fenêtre des variantes | Le plus visible |
| 5 | Menu des évaluations et sa fenêtre | Réutilise les composants de l'étape 4 |
| 6 | Paramètres (rubriques, découpage du code, tests réécrits) | Le plus gros chantier |
| 7 | Thèmes de couleur (accent ou suppression), ménage des anciennes feuilles et images inutilisées, documentation | Une fois les écrans faits |

## 6. Risques

- **Les jeux** partagent les feuilles de style et les icônes PNG : d'où la classe `.gp-menu`, des icônes vecteurs pour
  les menus seulement, et `allGamesTest` à chaque changement partagé.
- **Les tests** ne voient pas le rendu (Monocle, sans fenêtre). Seuls des essais réels valident le graphisme.
  `ConfigurationContextTest` dépend de la structure actuelle de la page des paramètres et sera à revoir.
- **Clés de réglages** : aucune clé n'est renommée ni supprimée (format persistant). `CSS_FILE` change seulement de
  sens si on passe à une couleur d'accent.
- **Traductions** : les nouveaux textes (« Choisissez un mode », « Nouveau profil », descriptions des réglages) sont à
  ajouter à `multilinguism.csv`, au moins en français et en anglais, comme aujourd'hui.
- **Taille de l'écran** : les écrans doivent rester utilisables de 800 à 2560 px de large. Les fichiers
  `base-max-width-*` règlent aujourd'hui seulement les cartes des jeux.

## 7. Questions pour le mainteneur

Les quatre questions du 27/10/2026 ont leur réponse (section 1). Il n'y a plus de question bloquante pour commencer :
les retours viendront sur les captures de chaque étape, en commençant par l'écran du choix du mode.

Consigne du mainteneur (28/10/2026) : **uniquement des ressources libres et open source, libres de droits**, comme le
projet (GPL-3.0).

## 8. Avancement

### 8.1 Étape 0 — captures « avant » (28/10/2026)

- **Outil** : `MenuScreenshots` (sources de test de `gazeplay-core`), lancé par
  `./gradlew :gazeplay-core:menuScreenshots -Plabel=<nom>`. Une JVM par thème (clair, sombre) et par taille
  (800 × 600, 1366 × 768, 1920 × 1080), sans fenêtre (Monocle, `headless.geometry`), avec un dossier GazePlay
  temporaire (`build/menu-screenshots-home`), un profil « Camille » en plus du profil par défaut, en français et en
  mode souris. Sept captures par configuration : choix du mode ; profils, menu et paramètres de chacun des deux modes.
  Résultat dans `gazeplay-core/build/menu-screenshots/<nom>/<thème>-<largeur>/` (non versionné).
- **Fait** : captures « avant » faites en 1366 et 1920 (`-Plabel=avant`, 28 images), avant toute modification. Le
  800 × 600 a été ajouté ensuite : il n'a pas de capture « avant ».
- **Limite** : le rendu de Monocle (logiciel) est proche de celui de l'écran, sans être identique ; le survol et
  l'animation ne se voient pas. Les essais réels restent nécessaires.

### 8.2 Étape 1 — socle (28/10/2026)

- **Couleurs** : les jetons `-gp-*` de 3.2 sont définis dans `.root` de `base-light.css` et `base-dark.css` (plus
  `-gp-shadow`). Écart : `-gp-teal` clair passe de `#22B3A6` à **`#15978B`**, pour qu'une icône blanche sur le
  turquoise atteigne le contraste 3:1 (formule WCAG : 2,6:1 avant, 3,6:1 après). Sur l'orange corail clair, le
  blanc fait 3,15:1 : à réserver aux icônes et aux textes en gros caractères (WCAG AA, 3:1). Les autres paires
  vérifiées passent 4,5:1 : texte sur fond 14,9 (clair) et 16,5 (sombre), texte secondaire 5,2 (clair) et 9,3
  (sombre), pastilles sombres 7,2 (orange) et 9,3 (turquoise).
- **`menus.css`** : toutes les règles sont sous `.gp-menu`. La feuille est ajoutée par `CssUtil` à toutes les scènes,
  après le thème (pour l'emporter sur lui) et avant les feuilles de l'utilisateur. Les jeux ne portent jamais
  `.gp-menu` : rien ne change pour eux (vérifié par `allGamesTest`, 8.4).
- **Polices** (`data/fonts`, `MenuFonts`) : **Andika** Regular et Bold (SIL, OFL 1.1, fichiers inchangés, environ
  670 Ko chacun) et **Fredoka SemiBold** (OFL 1.1, 50 Ko), version fixe tirée de la police variable de google/fonts avec
  fontTools (JavaFX n'utilise que l'instance par défaut d'une police variable : pas de gras). Chargées une fois, à la
  première mise en style d'un écran des menus ; familles vérifiées dans le journal : « Andika » et « Fredoka
  SemiBold ». Origine, commande et licences : `data/fonts/README.txt`.
- **Icônes** (`MenuIcon`) : **Material Symbols Rounded** (Google, Apache-2.0, licence dans `data/icons`), un seul
  tracé par icône, copié du fichier SVG 24 px (comparaison automatique avec les fichiers téléchargés : identiques).
  Dessinées en `SVGPath`, colorées par la feuille de style (`gp-icon-shape`). Pour l'instant : quitter, manette,
  presse-papiers coché, changer, modifier, supprimer, ajouter un profil. Les PNG des jeux ne changent pas.
- **Composants** : `MenuStyle` (classe racine, titre, bouton-icône rond avec infobulle), `CardButton` (carte
  cliquable : un bouton qui garde son nom pour les lecteurs d'écran). `CardButton` mesure sa hauteur à sa propre
  largeur : sinon JavaFX mesure le texte sur plusieurs lignes avec une largeur négative, un mot par ligne, et la carte
  devient plusieurs fois trop haute (constaté sur capture). Barre du haut (`gp-top-bar`), fond, défilement, focus.
- **Focus clavier** : anneau d'accent avec `:focus-visible` (JavaFX 19 et plus) : visible quand on navigue au
  clavier, pas sur le premier bouton à l'ouverture ni après un clic.
- **Pas encore fait** : le fond écrit dans le code Java des autres écrans (profils, menus, paramètres) sera retiré à
  leur étape.

### 8.3 Étape 2 — choix du mode (28/10/2026)

- `ModeSelectionContext` refait : logo statique (un dixième de la hauteur) et quitter (icône) en haut ; titre
  « Choisissez un mode » en Fredoka ; deux cartes de même taille (`TilePane`), côte à côte, ou l'une sous l'autre sur un
  écran étroit, avec défilement si besoin (vérifié en 800 × 600). Chaque carte : pastille ronde de 144 px avec
  l'icône (manette sur orange corail, presse-papiers coché sur turquoise), nom, description. Plus aucun `setStyle`.
- **Noms des modes** : `ModeGames` = « GazePlay Learning Games », `ModeEvaluations` = « GazePlay Learning Eval »
  (anglais et français ; les autres langues reprennent l'anglais). Ils apparaissent aussi sur la page des profils et
  en titre du menu des évaluations (4.1).
- Le logo animé n'est plus sur cet écran (il reste sur la page des profils pour l'instant).
- Clic, Entrée et Espace inchangés (`getGamesButton().fire()` dans `EvalMenuScreensTest`).

**Retours du mainteneur (28/10/2026) et changements :**

| Retour | Changement |
|---|---|
| Le bouton quitter est moins visible et moins marquant qu'avant | `MenuStyle.quitButton` : disque rouge plein (`-gp-danger`), icône de 40 px, ombre, grossit au survol. Nouveau jeton `-gp-on-danger` (blanc en clair, 4,4:1 ; brun foncé en sombre, 6,5:1). Servira sur tous les écrans. |
| Le logo devrait être au milieu, au-dessus de « Choisissez un mode » | Logo centré au-dessus du titre ; la barre du haut ne garde que quitter, à droite. |
| Retirer les phrases sous les noms des modes | Descriptions retirées des cartes ; clés `ModeGamesDescription` et `ModeEvaluationsDescription` retirées de `multilinguism.csv` (plus utilisées ailleurs). |

Captures `etape2b` (clair et sombre ; 800, 1366, 1920) regardées ; `./gradlew build` réussi (462 tests, 0 échec).
Écran validé par le mainteneur (« nickel »).

**Plein écran (signalé par le mainteneur le 28/10/2026)** : la barre des tâches de Windows restait visible en bas et le
haut de la fenêtre était un peu coupé.
- **Cause (lue dans le code)** : la première page affiche la fenêtre, déjà en plein écran (`goToModePage` appelle
  `show()`), puis `GazePlayFxApp.start` appelait `centerOnScreen()`. Cette méthode place la fenêtre dans la zone utile
  de l'écran (sans la barre des tâches), au tiers de la hauteur : une fenêtre de la taille de l'écran remontait de
  quelques pixels, le haut coupé et la barre des tâches visible dessous. Même chose avec le bouton plein écran des
  menus (`GazePlay.toggleFullScreen`) au retour en plein écran. Défaut antérieur à la refonte (même ordre d'appels
  avec la page des profils). Les parties, lancées par la même méthode `start`, étaient aussi concernées.
- **Correction** : la fenêtre n'est centrée que si elle n'est pas en plein écran (démarrage et bouton). La position et
  la taille de la fenêtre sont écrites dans le journal au démarrage (`Window: x = …`). Test ajouté
  (`GazePlayModeTest.shouldCenterTheWindowOnlyWhenLeavingTheFullScreen`) ; `build` réussi, **463 tests, 0 échec**.
- **Hypothèse à confirmer par un essai réel** : Monocle n'a pas de vrai plein écran, la correction n'est vérifiée que
  par le test et la lecture du code.

Étapes 0 à 2 et correction du plein écran : commit `1703ea4b5` (28/10/2026, à la demande du mainteneur).

### 8.3 bis Étape 3 — profils (28/10/2026)

Fonctionnement inchangé (décision du mainteneur) : mêmes cartes dans une grille, mêmes fenêtres de création,
modification et suppression, mêmes contrôles dans le même ordre. Seule l'apparence change.

- **Page** : plus de `setStyle` (fond, bordure blanche et ombre noire écrits dans le code). En haut à droite :
  « Changer de mode » (bouton secondaire avec icône) et quitter (disque rouge, comme le choix du mode). Au centre :
  logo statique (l'animé n'est plus utilisé ici), **puce du mode** (icône et nom, orange pour Games, turquoise pour
  Eval), titre « Choisissez un profil » (nouvelle clé `ProfileChoose`, anglais et français), puis les cartes.
- **Cartes** : surface arrondie, image ronde, nom centré sur deux lignes au plus (plus de coupure à 20 caractères),
  même largeur et même hauteur pour toutes. Sans photo, un disque coloré avec une icône : profil par défaut en
  orange avec une personne et un engrenage, autres profils en turquoise, violet ou bleu ciel selon leur nom (toujours
  la même couleur pour un même profil), « Ajouter » en cercle pointillé avec un plus. Les images
  `DefaultUser.png`, `ConfigUser.png` et `AddUser.png` ne servent plus (à retirer à l'étape 7).
- **Modifier et supprimer** : boutons ronds avec icônes (crayon ; corbeille rouge) et infobulles, à côté de la carte
  comme avant.
- **Clavier** : une carte de profil prend le focus et se choisit avec Entrée ou Espace (avant : souris seulement).
- **Fenêtres** : au style des menus (fond, police, champ de texte arrondi, boutons « pilule » : Ok en accent,
  « Oui (supprimer) » en rouge, les autres secondaires) ; Ok est le bouton par défaut (Entrée). Message « déjà
  utilisé » en rouge par la feuille de style.
- **Correction en passant** : annuler le choix d'une image (fenêtre de fichiers fermée) levait une
  `NullPointerException` ; c'est maintenant sans effet.
- **`lookupProfilePicture`** renvoie `null` sans photo (au lieu de l'image par défaut) : la carte montre alors le
  disque coloré. Rien ne change dans les réglages enregistrés.
- **Tests** (`UserProfileContextTest`) : adaptés aux nouveaux composants (avatar, boutons, barre du haut) ; ajoutés :
  retour au choix du mode, disque coloré sans photo. **Constat** : `shouldLookupProfilePicture` lisait un fichier
  absent (`src/test/resources/bear.jpg` n'existe pas dans `gazeplay-core`) et ne passait que grâce à l'image par
  défaut ; il lit maintenant une vraie image des ressources.
- **Captures** : l'outil crée un profil avec photo (« Leo ») et capture aussi les fenêtres de création et de
  suppression (`2a-profil-nouveau`, `2b-profil-supprimer`, mode Jeux). Regardées en clair 1366 et 800, sombre 1920.
- **Vérifications** : `build` réussi, `smokeTest` réussi : **468 tests, 0 échec** (465 + 3 lancements).
  `allGamesTest` non relancé : seules des règles sous `.gp-menu` ont changé.

**Retour du mainteneur (28/10/2026)** : page et contenu des fenêtres validés, mais le cadre des fenêtres (barre de
titre de Windows, style `UTILITY`, croix rouge) « fait tâche ».
- **`MenuDialog`** (nouveau composant, `ui/menus`) : fenêtre sans cadre système (`StageStyle.TRANSPARENT`), dessinée
  comme une carte arrondie avec une ombre ; en haut, le titre de la fenêtre (Fredoka) et un bouton rond de fermeture
  (icône Material « close », infobulle « Fermer », nouvelle clé `Close`). La fenêtre se déplace en tirant son titre ;
  Échap la ferme. Fermer retire aussi le flou de la page. Servira aux fenêtres des variantes et des évaluations.
- Fenêtres des profils : hauteur à leur contenu (plus de hauteur minimale d'un tiers de l'écran, qui laissait un grand
  vide dans la fenêtre de suppression) ; largeur minimale d'un tiers de la fenêtre, comme avant.
- Test ajouté : la fenêtre est sans cadre et son bouton la ferme, retire le flou et ne supprime rien. Il utilise
  `WaitForAsyncUtils.asyncFx(...).get()` : **constat**, les autres tests des fenêtres de ce fichier vérifient dans
  `Platform.runLater`, où une assertion qui échoue ne fait pas échouer le test (à corriger à part).
- `build` et `smokeTest` réussis : **469 tests, 0 échec**. Captures `etape3b` regardées (clair 1366, sombre 1920).
- **À vérifier sur la vraie machine** : fenêtre transparente sous Windows (ombre, coins), déplacement par le titre.

Étape 3 (profils et fenêtres des profils) : commit `db6d117b0` (28/10/2026, à la demande du mainteneur).

### 8.3 ter Étape 4 — menu des jeux et fenêtre des variantes (28/10/2026)

- **Icônes** : `MenuIcon` lit maintenant les fichiers SVG de Material Symbols, livrés tels quels dans `data/icons`
  (27 fichiers, Apache-2.0), au lieu de tracés recopiés à la main dans le code : plus de risque d'erreur de copie.
  Test : chaque icône a son fichier et son tracé (`MenuIconTest`).
- **Barre du haut** : petit logo (64 px), recherche arrondie avec loupe et texte d'invite « Rechercher un jeu », puis
  le profil en cours (bouton avec son nom ; un clic revient aux profils, comme l'ancien bouton « Déconnection »),
  rejouer, réglages, plein écran (icône et infobulle selon l'état) et quitter (disque rouge). La barre de menus de
  l'ancien menu (version et profil) n'y est plus : la version est en bas.
- **Filtres** : les cases à cocher deviennent des **puces à bascule** avec l'icône de la catégorie ; **une couleur par
  catégorie** (action : orange, sélection : bleu ciel, mémorisation : violet, maths et logique : turquoise,
  littératie : rouge, multimédia : or, nouveau jeton `-gp-gold`) : puce affichée = contour et icône de sa couleur,
  puce masquée = grisée. Même réglage enregistré (`HIDDEN_CATEGORIES`).
- **Cartes** (`GameMenuFactory`, réécrit) : miniature aux coins arrondis qui remplit son cadre (recadrée au centre,
  chargée au double de sa taille : nette sur un écran à 200 %), nom en Fredoka sur deux lignes au plus, description
  (seuls 6 jeux en ont une ; masquée sans), icônes des catégories en couleur, point « peut être rejoué » (turquoise)
  ou non (gris) avec infobulle, cœur dans l'angle : visible au survol, toujours visible et rouge pour un favori.
  Taille selon la largeur de l'écran (verticale : 1/6,2 de la largeur, entre 210 et 300 px ; horizontale : 1/3,4,
  entre 340 et 520 px) : les feuilles `base-max-width-*` ne servent plus à ces cartes. Une carte se choisit aussi au
  clavier (Entrée, Espace).
- **Favoris** : une rangée « Favoris » (titre et cartes, masquée sans favori) puis « Tous les jeux ». La rangée suit
  le réglage aussitôt : un clic sur un cœur ajoute ou retire la carte des favoris, et les deux cœurs d'un même jeu
  restent d'accord (écouteurs faibles : pas de fuite à la reconstruction du menu). Avant, la rangée n'était mise à
  jour qu'au rechargement du menu. Message « Aucun jeu trouvé » si la recherche ne donne rien.
- **Correction en passant** : un clic sur le cœur mettait la musique en pause (elle n'est mise en pause qu'au
  lancement d'un jeu).
- **Défilement** : flèches haut et bas gardées (défilement au survol, comme avant, et d'une page au clic), en icônes.
- **Barre du bas** : musique et volumes (mêmes contrôles `MusicControl`, partagés avec les jeux : seul leur style
  sous `.gp-menu` change ; fond clair des boutons de lecture dans les deux thèmes, leurs images étant sombres), nombre
  de jeux et de variantes (`GamesStatisticsPane`, plus de styles écrits dans le code), version cliquable qui ouvre la
  licence dans une fenêtre des menus (`MenuUtils.versionText`, `licenseText`).
- **Message « pas rejouable »** : carte au contour rouge au centre, l'écran assombri derrière, comme avant.
- **Petits écrans** : sous 1100 px de large, pas de logo dans la barre ; sous 720 px de haut, pas de flèches ni
  d'informations en bas (la musique reste). Vérifié en 800 × 600.
- **Fenêtre des variantes** : cadre `MenuDialog` (nom du jeu en titre, bouton fermer, Échap), question « Choisissez une
  variante de jeu » en Fredoka, groupes de variantes en puces **au-dessus** des variantes (avant : en bas), boutons des
  variantes arrondis, choisis aussi au clavier ; taille 60 % × 65 % de la fenêtre (avant : la moitié, une rangée
  sortait). La logique des groupes n'a pas changé.
- **Nouveaux textes** (anglais, français) : `ProfileChange`, `SearchGame`, `FavoriteGames`, `AllGames`, `FavoriteAdd`,
  `FavoriteRemove`, `ReplayAvailable`, `ReplayUnavailable`, `NoGameFound`, `License`.
- **Plus utilisé** (à retirer à l'étape 7) : `QuickControlPanel`, et dans le menu des jeux les images PNG des boutons
  (`power-off.png`, `logout.png`, `arrow-up.png`, `replay_button.png`…), du cœur et des catégories (à vérifier : elles
  peuvent servir ailleurs).
- **Captures** : deux favoris (Ninja, Simon), le menu en orientation verticale (`3b-menu-jeux-vertical`) et la fenêtre
  des variantes de Ninja (`3a-variantes-ninja`). Regardées en clair 1366 et 800, sombre 1920.
- **Vérifications** : `build` et `smokeTest` réussis, **496 tests, 0 échec** (dont 27 tests d'icônes) ;
  `allGamesTest` réussi : **les 76 jeux se lancent, 0 échec** (nouveaux jetons des feuilles de base chargés par les
  jeux).

**Retours du mainteneur (28/10/2026) et changements :**

| Retour | Changement |
|---|---|
| Les boutons à côté de quitter : ronds et en couleur, pour bien les voir | `MenuStyle.roundButton` : disques pleins de la taille de quitter ; rejouer en turquoise, réglages en bleu ciel, plein écran en violet. |
| Une zone d'information au survol de ces boutons | Infobulles des menus (`MenuStyle.tooltip`) : au bout de 0,3 s (1 s par défaut dans JavaFX), au style des menus (`.gp-menu .tooltip` : la bulle prend les styles de son contrôle, les jeux ne sont pas touchés). Utilisées partout dans les menus refaits. |
| Remettre le cœur | Le cœur est de nouveau **toujours visible** sur chaque carte (gris, rouge pour un favori), plus seulement au survol. |
| Une catégorie « Favoris » pour retrouver ses jeux préférés | Puce « Favoris » (cœur, rouge quand elle est active) en tête des filtres : n'affiche que les jeux favoris ; message « Pas encore de jeu favori : cliquez sur le cœur d'un jeu pour l'ajouter » s'il n'y en a pas. Inactive à chaque ouverture du menu (non enregistrée, contrairement aux catégories). |
| À quoi sert la pastille verte des cartes ? | Réponse donnée au mainteneur (ci-dessous) ; rien changé en attendant sa décision. |

- **La pastille** : elle dit si le jeu peut être **rejoué** avec le bouton « Rejouer » (fichier `replayData.json` d'une
  partie enregistrée, `ReplayingGameFromJson.replayIsAllowed`) : turquoise (vert avant) si oui, grise sinon.
  **Décision du mainteneur** : on la laisse comme ça.
- **Décision du mainteneur : pas de rangée « Favoris »** en plus des jeux. Les favoris ne sont montrés à part que
  par la puce « Favoris » ; sans elle, tous les jeux dans l'ordre du catalogue, sans titre de section (« Tous les
  jeux » retiré, clé `AllGames` aussi). Avec la puce, retirer un cœur fait disparaître le jeu aussitôt.
- **Cœur en haut à droite** des cartes horizontales (il était en haut à gauche, sur l'image : retour du mainteneur) ;
  le nom du jeu garde une marge à droite pour lui. Les cartes verticales l'avaient déjà en haut à droite.
- **Déconnexion** (retour du mainteneur) : le bouton du profil (nom du profil, retour aux profils) devient un bouton
  rond orange corail « Déconnexion » (icône Material « logout »), entre plein écran et quitter ; même action (retour
  à l'écran des profils). Le **profil en cours** est affiché en bas à droite, au-dessus du nombre de jeux et de
  variantes (`GamesStatisticsPane`, nouvelle clé `CurrentProfile` : « Profil »). Clé `ProfileChange` et icône
  `switch_account` retirées (plus utilisées). Orthographe corrigée : « Déconnection » → « Déconnexion » (clé
  `Logout`, français ; aussi dans le menu des évaluations).
- Nouveaux textes : `FavoriteOnly`, `NoFavoriteGame` (anglais, français).
- Captures `etape4c` (dont `3c-menu-jeux-favoris`) regardées ; `build` et `smokeTest` réussis : **496 tests,
  0 échec**.

Étape 4 (menu des jeux, fenêtre des variantes, retours du mainteneur) : commit `14b30eba3` (28/10/2026, à la demande
du mainteneur).

### 8.3 quater Étape 5 — menu des évaluations et fenêtre de choix (28/10/2026)

- **Barre du haut** : comme le menu des jeux (sans recherche ni rejouer) : petit logo, puis réglages (bleu ciel),
  plein écran (violet), déconnexion (orange corail) et quitter (rouge), ronds avec infobulles. Le bouton plein écran,
  le lien de version (licence) et le nom du profil en cours sont partagés par les deux menus (`MenuButtons`, sortis
  de `HomeMenuScreen`).
- **Centre** : titre « GazePlay Learning Eval » (Fredoka), puis une **grande carte « Lancer une évaluation »**
  (pastille turquoise, couleur du mode, avec une icône « lecture »), avec le nombre d'évaluations importées dessous ;
  dessous, deux cartes : « Importer une évaluation (.zip de GazePlay Eval) » (icône fichier) et « Résultats des
  évaluations » (icône dossier). Contour turquoise au survol. Carte de lancement grisée sans GazePlay Eval au
  catalogue (comme avant : désactivée). Défilement si la fenêtre est trop petite (vérifié en 800 × 600).
- **Bas à droite** : profil en cours et version (licence), comme le menu des jeux. Les anciens boutons du bas
  (réglages, plein écran) sont montés dans la barre du haut.
- **Fenêtre de choix** (`EvalChooserDialog`) : cadre `MenuDialog`, « Choisissez l'évaluation » en titre (la grande
  question dans la fenêtre est retirée : elle doublait le titre), une carte par évaluation (style des variantes),
  « Aucune évaluation importée » sinon, Annuler (bouton secondaire, aussi avec Échap). Taille 60 % × 60 % de la
  fenêtre.
- **Retours du mainteneur (28/10/2026)** : plus de phrase « Aucune évaluation importée » ni de nombre d'évaluations
  dans la carte de lancement (la fenêtre de choix le dit déjà) : compteur, `updateCount` et clé `EvalCount` retirés.
  Dans le menu des jeux, **réglages en premier** (à gauche des autres boutons), comme dans le menu des évaluations.
- Fonctionnement et accesseurs inchangés (`EvalMenuScreensTest` passe sans modification ; l'accesseur du compteur,
  inutilisé par les tests, est retiré).
- **GazePlay Eval Test** (demande du mainteneur, détail dans `docs/suivi/GazePlayEval.md` 16) : troisième carte « Tester une
  évaluation (rien n'est enregistré) » (icône Material « visibility », un œil), à côté d'« Importer » et
  « Résultats » ; les trois cartes passent l'une sous l'autre sur un écran étroit.
- **Profils** (retour du mainteneur) : plus d'infobulle sur les cartes des profils (le nom est écrit dessus).
- **Plus utilisé** (étape 7) : `ConfigurationButton` et `ConfigurationButtonFactory` (et son test).
- Icônes ajoutées : `play_arrow` (pleine), `upload_file`, `folder_open`.
- Captures `etape5` (dont `3a-evaluations-choix`) regardées en clair 1366 et 800, sombre 1920 ; `build` et
  `smokeTest` réussis : **499 tests, 0 échec**.

Étape 5 (menu des évaluations, GazePlay Eval Test) : commit `bb4e5154d` (28/10/2026, à la demande du mainteneur).

### 8.3 quinquies Étape 6 — paramètres (28/10/2026)

- **Mise en page** (proposition de 4.5, à valider par le mainteneur) : en haut, un bouton rond de retour au menu
  (orange corail, infobulle « Retour au menu ») et le titre « Réglages » (le mot des infobulles des menus ; avant :
  « Configuration ») ; à gauche, les **rubriques** avec leur icône : Langue, Jeux, Oculomètre, Apparence, Dossiers,
  Évaluations, Statistiques (celles du mode en cours, comme avant) ; à droite, la rubrique choisie : son titre puis
  ses réglages en **cartes** (une carte par groupe : en Statistiques, le dossier des résultats, puis cartes de
  chaleur, zones d'intérêt et autres statistiques), **une ligne par réglage** (nom à gauche, contrôle à droite, un
  trait entre les lignes).
- **Contrôles modernisés par la feuille de style** (sous `.gp-menu .gp-settings-card`) : listes déroulantes et
  boutons arrondis, champs numériques arrondis, **interrupteurs** pour les oui/non (les `CheckBox` dessinées comme un
  interrupteur : rail, rond qui glisse, orange quand activé). Les chemins de dossier longs gardent leur fin (le
  dossier) et sont entiers dans une infobulle ; un dossier vide affiche « Sélectionner » au lieu d'un bouton vide.
- **Rien ne change dans les réglages** : mêmes contrôles, mêmes liaisons aux propriétés de `Configuration`, mêmes
  clés ; un changement s'applique toujours aussitôt. Les rubriques et leurs réglages par mode sont les mêmes
  qu'avant, dans le même ordre.
- **Code** : la mise en page est sortie dans `SettingsPage` (199 lignes : rubriques, groupes, lignes) ;
  `ConfigurationContext` (1 416 → 1 084 lignes) déclare les rubriques, **une méthode par rubrique**
  (`languageSection`, `gamesSection`…), et garde les constructeurs de contrôles (déjà testés). La grille, les
  fonctions d'ajout ligne par ligne (`addToGrid`…), les styles écrits dans le code (`changeConstrutorCss`,
  `changeGridCss`) et l'alignement à droite case par case pour l'arabe sont retirés. **Écart avec le plan** : pas une
  classe par rubrique ; les constructeurs de contrôles restent dans `ConfigurationContext` (ils utilisent son état
  et sont couverts par les tests tels quels). À découper davantage si le mainteneur le souhaite.
- **Arabe** : toute la page est mise en miroir (`NodeOrientation.RIGHT_TO_LEFT`), rubriques à droite.
- **Petits écrans** : sous 1 000 px de large, les rubriques n'affichent que leur icône (nom en infobulle). Vérifié en
  800 × 600.
- **Nouveaux textes** (anglais, français) : `SettingsLanguage`, `SettingsGames`, `SettingsEyeTracker`,
  `SettingsAppearance`, `SettingsFolders`, `SettingsEvaluations`, `SettingsStatistics` (noms courts des rubriques ;
  les anciens titres « Paramètres de … » ne sont plus utilisés : à retirer à l'étape 7, avec `ConfigTitle`).
  Correction : « Répertoire du jeu « Où est-ce ? > » → « … ? » ».
- **Tests réécrits** (`ConfigurationContextTest`) : les réglages sont cherchés **par leur clé**, plus par leur
  position dans la grille (rubriques et réglages de chaque mode, réglages absents d'un mode) ; nouveaux : retour au
  menu, page non mise en miroir en français et en miroir en arabe, choix d'une rubrique. Les 6 tests des fonctions de
  grille retirés. Le test des choix de dossier attend « Sélectionner » pour un dossier vide.
- **Captures** : une par rubrique (`4-parametres-<mode>-<n>`). Regardées en clair 1366 et 800, sombre 1920.
- **Vérifications** : `build` et `smokeTest` réussis : **503 tests, 0 échec**.
- **Pas encore fait** (étape 7) : le choix « Fichier de style » (les 7 thèmes) est toujours là, tel quel ; il
  deviendra la couleur principale.

**Retours du mainteneur (28/10/2026) :**

1. **« L'orientation du menu ne change rien après un redémarrage. »** Vérifié par un test qui suit le parcours réel
   (`MenuOrientationTest` : application complète, profil par défaut, réglages, rubrique Apparence, retour au menu,
   puis redémarrage) : **le réglage est bien enregistré et appliqué au redémarrage** ; le défaut n'est pas reproduit.
   **Ce qui pouvait tromper** (faits) : (a) le menu n'était construit qu'une fois par session, le changement ne se
   voyait donc pas en revenant au menu (d'où « nécessite de relancer le jeu ») ; (b) le réglage est **propre à chaque
   profil** ; (c) les choix s'affichaient en anglais brut (« HORIZONTAL », « VERTICAL »). **Corrigé** : le menu est
   reconstruit dès qu'on y revient après un changement (`GazePlay.refreshMenu`) ; choix traduits « Image à côté du
   nom » / « Image au-dessus du nom » ; libellé « Orientation des cartes des jeux » (anglais et français ; les autres
   langues gardent leur ancien libellé, avec la mention du redémarrage, devenue inexacte). **Question** : si le
   mainteneur voit encore le défaut, dans quel profil change-t-il le réglage, et quel profil choisit-il ensuite ?
2. **« Un bouton de thème sur chaque page hors jeux, et plus de thème dans les paramètres. »** Compris comme le
   choix clair/sombre. `MenuButtons.themeButton` : bouton rond doré (nouvelle couleur `gp-round-gold`) qui montre
   **le thème actif** (demande du mainteneur, d'abord fait à l'inverse) : un **soleil** en thème clair, une **lune** en
   thème sombre ; infobulle de l'action : « Passer au thème sombre » / « Passer au thème clair ».
   Un clic enregistre le réglage `DARK_THEME_ENABLED` **du profil en cours** (même clé qu'avant) et réapplique
   aussitôt les feuilles de style de la page. Sur : choix du mode, profils, menu des jeux, menu des évaluations,
   paramètres (en haut à droite, avant déconnexion et quitter). La ligne « Thème sombre » est retirée des
   paramètres. Le choix « Fichier de style » (thèmes de couleur) reste pour l'étape 7. **À noter** : le thème étant
   propre à chaque profil, l'écran du choix du mode et la page des profils suivent le profil par défaut.
- Tests : `MenuOrientationTest` (le menu montre l'orientation choisie sans redémarrer, puis après redémarrage),
  `MenuButtonsTest` (le bouton bascule et enregistre le thème, applique la feuille sombre puis claire), test du
  réglage enregistré et relu (`ConfigurationContextTest.shouldSaveTheOrientationOfTheMenu`), tests des rubriques
  adaptés (plus de « Thème sombre »), test du bouton quitter des profils (une place plus loin). `build` et
  `smokeTest` réussis : **508 tests, 0 échec** ; `allGamesTest` : **77/77** (nouveaux jetons `-gp-knob`, `-gp-gold`
  des feuilles de base chargées par les jeux).

### 8.3 sexies Étape 7 — couleur principale, ménage, plantage de Puissance 4 (28/10/2026)

**Couleur principale** (choix du mainteneur : une couleur au choix plutôt que la suppression du réglage).

- Le réglage « Fichier de style » devient **« Couleur principale »** (rubrique Apparence) : une liste avec la pastille
  de chaque couleur, appliquée aussitôt. Sept couleurs : **corail** (par défaut), orange, vert, bleu ciel, bleu, rose,
  violet. Chacune a une teinte pour le thème clair et une pour le sombre (`BuiltInUiTheme.getAccentColor`) ; elle
  remplace `-gp-accent` (boutons principaux, survol et focus des cartes, rubrique choisie, cases cochées, choix des
  variantes, champ en cours de saisie, avatar et catégorie de cette couleur). Les pastilles suivent le thème.
- **Contraste** (calculé, formule WCAG) : texte blanc sur la teinte claire de 3,15 (corail, inchangé) à 5,66 (bleu) ;
  texte foncé sur la teinte sombre de 7,16 à 9,50. Aucune couleur n'est moins lisible que le corail d'avant.
- **Format des réglages** (persistant, rien n'est réécrit) : la clé `CSS_FILE` et ses valeurs sont gardées.
  `builtin:SILVER_AND_GOLD` (ancien défaut) est le corail ; `builtin:PINK_AND_PURPLE` est le rose ;
  `builtin:ORANGE`, `GREEN`, `LIGHT_BLUE`, `BLUE` gardent leur couleur ; **`builtin:VIOLET` est nouveau** (une
  version précédente le lit comme son thème par défaut). `builtin:SYSTEM`, un ancien thème retiré ou un fichier de
  style donnent le corail, et restent enregistrés tant qu'on ne choisit pas une autre couleur. Un ancien chemin
  `data/stylesheets/main-pink-purple.css` est lu comme le rose.
- **Les jeux** : les feuilles `main-*.css` restent chargées (elles stylent les boutons, listes et compteurs des jeux),
  chaque couleur gardant celle de son ancien thème (le violet prend celle du rose). Les menus, sous `.gp-menu`, ne
  les voient plus, sauf les **listes déroulantes** des réglages, qui gardaient les dégradés des anciens thèmes et une
  police de 25 pt sur l'élément survolé : elles ont maintenant le style des menus (`menus.css`).
- **Mécanisme** : `CssUtil` ajoute après la feuille de base une petite feuille `.root { -gp-accent: … }` sous forme de
  **data URI** (lue par JavaFX depuis la version 17) : pas de fichier par couleur et par thème.

**Ménage** (chaque élément cherché dans tout le dépôt, jeux compris, avant d'être retiré).

- Classes : `QuickControlPanel`, `ConfigurationButton`, `ConfigurationButtonFactory` (et son test),
  `MenuUtils.buildMenuBar` (et ses tests ; `versionText` et `licenseText` restent, testés), la vignette des catégories
  (`GameCategories.Category.thumbnail`).
- Feuilles de style : les 8 `base-max-width-*.css` (elles ne contenaient que des règles d'anciennes classes de cartes,
  plus utilisées nulle part) et leur choix selon la largeur de l'écran ; `CssUtil.setPreferredStylesheets` ne prend
  plus la taille de l'écran. Dans `base-light.css` et `base-dark.css`, les règles des anciennes cartes
  (`.gameChooserButtonThumbnail`, `…GameTypeIndicator`, `…Title`, `.gameChooserButton.gameVariation`) ;
  `.gameChooserButton` reste (fenêtre de choix de fichiers, erreur « Où est-ce ? »).
- Images (`data/common/images`, aucune référence dans le code) : 24 PNG (`AddUser`, `ConfigUser`, `DefaultUser`,
  `power-off`, `logout`, `heart_empty`, `heart_filled`, `arrow-up`, `arrow-down`, `configuration-button` et ses
  variantes `alt`, `alt2`, `alt3`, `license`, `eval`, `bi`, `blackCircle`, `bravo`, `bravo2`, `excelButton`,
  `redFrame`, `whiteCross`, `whiteSquare`, `youtube-logo-128`) et le dossier `categoriesThumbnails` (6 images).
  `configuration-button-alt4.png` reste (barre des jeux).
- Traductions : `LanguageSettings`, `GamesSettings`, `EyeTrackerSettings`, `GraphicsSettings`, `FoldersSettings`,
  `EvalSettings`, `StatsSettings`, `ConfigTitle`, `DarkTh`, `LayoutFile` ; dans les autres langues, la mention du
  redémarrage est retirée du libellé de l'orientation du menu (devenue inexacte).
- **Question / risque** : `data/common/images/License free.txt` est une licence **Freepik** (attribution obligatoire,
  revente et inclusion dans une archive interdites), qui ne dit pas à quelles images elle s'applique. Elle n'est pas
  « libre » au sens du projet. Gardée telle quelle ; à voir avec le mainteneur (quelles images, remplacement ?).

**Plantage de Puissance 4** (0xC0000005, vu une fois dans `allGamesTest` le 28/10/2026).

- **Reproduit** : `allGamesTest -PallGamesOnly=Connect4 -PallGamesRepeat=40` (nouvelles options, qui lancent un seul
  jeu plusieurs fois) : **3 lancements sur 40** arrêtés avec le code -1073741819, juste après l'affichage de la
  fenêtre, sans rapport de la JVM (`hs_err_pid*.log`, désormais joint au message d'un test en échec s'il existe).
- **Cause** (faits, lus dans les vidages de Windows, `%LOCALAPPDATA%\CrashDumps`, avec un petit lecteur de minidump) :
  dans les trois vidages, et dans celui du plantage d'origine, un fil de Windows (RPC, `rpcrt4.dll`) appelle
  `MMDevAPI.dll`, la bibliothèque audio de Windows, **alors qu'elle vient d'être déchargée** (elle figure dans la
  liste des modules déchargés, et l'adresse lue est dans son ancien emplacement). Puissance 4 est touché parce que sa
  variante « l'ordinateur commence » joue un son dès les premières secondes (son de JavaFX Media, DirectSound).
  **Hypothèse** : une course dans Windows ou dans le lecteur audio de JavaFX au démarrage du premier son ; tout jeu
  qui joue un son au démarrage peut être touché, aussi hors des tests.
- **Correction** : `GazePlayLauncher.keepTheWindowsAudioLibraryLoaded` charge une fois de plus `MMDevAPI.dll` au
  démarrage (Windows seulement) : elle n'est plus jamais déchargée. Sans effet ailleurs ; si la bibliothèque manque ou
  ne se charge pas, un avertissement est écrit et le son marche comme avant.
- **Vérifié** : avec la correction, **80 lancements sur 80** de Puissance 4 (correction active dans les 80 journaux,
  aucun nouveau vidage). Avec le taux d'avant (3 sur 40), 80 réussites de suite avaient environ 0,2 % de chances
  d'arriver par hasard (0,925⁸⁰) : forte indication, pas une preuve. À surveiller sur les postes du laboratoire.

**Tests et vérifications**

- Nouveaux : `CssUtilTest` (couleur appliquée en clair et en sombre, anciennes valeurs → corail, feuille de la couleur
  gardée pour les jeux), `BuiltInUiThemeTest` (7 couleurs proposées, teintes distinctes, ancien chemin du rose) ;
  adaptés : `ConfigurationContextTest` (choix de la couleur), `MenuUtilsTest`, `UserProfileContextTest`.
- `build` (SpotBugs compris) : **509 tests, 0 échec** ; `smokeTest` 3/3 ; `allGamesTest` **77/77** (correction audio
  active dans les 77 JVM).
- Captures avec une autre couleur : `menuScreenshots… -Pcolor=BLUE` (nouvelle option), regardées en clair et en
  sombre à 1366 (`build/menu-screenshots/etape7-bleu`). **Pas vu en capture** : la liste déroulante ouverte (fenêtre
  à part, non capturée), à regarder lors de l'essai réel.

### 8.4 Vérifications

- `./gradlew build` : réussi, **462 tests, 0 échec**, SpotBugs sans remarque (un `synchronized` statique de
  `MenuFonts` signalé puis retiré : la méthode n'est appelée que sur le thread JavaFX).
- Captures `etape2` (clair et sombre ; 800, 1366, 1920) : regardées.
- `smokeTest` et `allGamesTest` : réussis, **79 lancements, 0 échec** (les 76 jeux et les 3 essais de démarrage),
  avec `menus.css` et les nouveaux jetons chargés dans la JVM de chaque partie.
- **À faire par le mainteneur** : essai réel (survol, clavier, plein écran, écran du laboratoire), et retour sur le
  style avant l'étape 3.
