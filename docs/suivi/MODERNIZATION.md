# Modernisation de GazePlay — suivi

Document de suivi vivant : à mettre à jour à chaque étape. Le diagnostic complet (architecture, anomalies R1–R13) est dans `CLAUDE.md`. Ce document ne le répète pas : il trace ce qui a été **fait**, **vérifié** et **reste à décider**.

Convention : **Fait** (constaté dans le code ou par exécution) / **Hypothèse** / **Risque** / **Décision** / **Question**.

---

## 1. État de référence (20/10/2026)

- Branche `addClaudeCode` @ `4a035dd4f` (= `developMain` + `CLAUDE.md`). Seul fichier non suivi au départ : `CLAUDE.md`. Les 4 stashes ne sont pas touchés.
- Environnement : Windows 11, Zulu 17.0.11, Gradle 8.14 (wrapper). Pas de Docker ni de WSL : **aucune exécution Linux ou macOS possible ici**.
- Commandes :
  - compilation : `./gradlew compileJava compileTestJava` → OK (avertissements de dépréciation et d'opérations non vérifiées, non traités) ;
  - tests : `./gradlew :gazeplay-commons:test :gazeplay-games-commons:test :gazeplay-core:test :gazeplay-games:test` ;
  - analyse : `./gradlew spotbugsMain` (seule étape de la CI au départ).
- `--offline` est impossible : l'agent JaCoCo 0.8.3 n'est pas dans le cache local.

### Tests au départ (mesuré, avec `user.home` redirigé vers un répertoire temporaire)

| Module | Tests | Échecs |
|---|---|---|
| gazeplay-commons | 134 | 12 |
| gazeplay-games-commons | 18 | 5 |
| gazeplay-core | 106 | 34 |
| gazeplay-games | 47 | 11 |
| **Total** | **305** | **62** |

Causes des 62 échecs, après tri :
- **Fait : tests non hermétiques.** Ils lisent et écrivent le vrai `~/GazePlay`. Sous Windows, `GazePlayArgs` lit aussi `C:\Users\<user>\Documents\Gazeplay\argsGazeplay.txt` ; sur ce poste, ce fichier contient `bera`. Les tests du cœur tournaient donc en édition BERA et dépendaient de la machine (14 échecs uniquement pour cette raison).
- **Fait : tests périmés** (ils ne reflètent plus le code actuel) :
  - fixture de configuration avec les clés d'avant le commit `bddc3f1e8` (2022) ;
  - mocks qui stubent `getXxxProperty()` alors que le code appelle désormais `setXxx()` ou `isXxx()` ;
  - classe de jeu supprimée (`VideoGridGameSpecSource`) ;
  - choix de la touche Quitter réduit à Q et E ;
  - musique qui ne redémarre plus quand on change de dossier (voulu, commit `850e26f9a`) ;
  - champ `@NonNull` absent des builders de test ;
  - clé `normal` au lieu de `Normal` ;
  - tentative de mock d'un enum ;
  - disposition de l'écran de configuration modifiée.
- **Fait : 2 vrais bugs produit** (voir §3) : le plantage de « Où est la forme ? » et un `NullPointerException` dans `StatsContext`.

---

## 2. Étape 1 — Filet de tests hermétique et vert, et corrections sûres (TERMINÉE)

**Objectif.** Disposer d'une suite de tests fiable, déterministe, qui ne touche pas aux données réelles et qui s'exécute en CI. C'est un préalable à tout refactoring. Y ajouter les corrections à faible risque révélées en route.

**Critères de réussite et résultats :**

| Critère | Résultat |
|---|---|
| Suite verte | **331 tests, 0 échec** (3 exécutions successives identiques : voir §5) |
| Aucune écriture dans le vrai `~/GazePlay` ni dans `Documents\Gazeplay` | Vérifié (`find -newer` après chaque exécution) |
| Aucun format persistant modifié | Oui (voir §4) |
| Aucun test désactivé ni exclu | Oui : chaque test en échec a été corrigé, aucun `@Disabled` |
| Tests exécutés en CI | Job ajouté, **non exécuté** (pas de Linux ici) |

### Changements de build et de CI
- `build.gradle` : toutes les tâches `Test` reçoivent `user.home=build/test-home/<tâche>` (recréé à chaque exécution) et `gazeplay.argsFile` qui pointe vers un fichier d'édition `gazeplay` généré.
- `.github/workflows/ci.yml` : nouveau job `test` (Ubuntu, Zulu 17, `xvfb-run`, rapports publiés en artefact).

### Changements de code de production (minimes et justifiés)
| Fichier | Changement | Comportement en production |
|---|---|---|
| `GazePlayArgs` | Chemin du fichier d'édition centralisé dans `getArgsFile()`, surchargeable par `-Dgazeplay.argsFile` | Identique si la propriété est absente |
| `GazePlayLauncher.saveArgs` | Utilise `getArgsFile()` au lieu de dupliquer la logique par OS | Identique (y compris la création du dossier sous Windows) |
| `StatsContext.addAllToGrid` | `"X".equals(stats.variantType)` au lieu de `stats.variantType.equals("X")` | Identique quand `variantType` n'est pas nul (valeur par défaut `""`) ; plus de `NullPointerException` sinon |
| `I18N.loadFromFile` | Une ligne qui a plus de colonnes que l'en-tête est journalisée (`ERROR`), et les colonnes en trop sont ignorées | Avant : `RuntimeException` et le jeu entier plantait |
| `whereIsTheShape.csv` | Réparation de la régression introduite par `a86cf7fe7` (voir §3) | « Où est la forme ? » fonctionne à nouveau |
| `DateUtils.timeNow` | `HH:MM:ss` → `HH:mm:ss` (**R3**) | Colonne `Time` des `info-game.csv` : minutes correctes (voir §4) |
| `Configuration.saveConfig` | Écriture dans un fichier temporaire du même dossier, puis remplacement atomique (`ATOMIC_MOVE`, avec repli sur un déplacement simple si le système de fichiers ne le permet pas). **Si le remplacement est impossible** (fichier ouvert ailleurs sans partage de suppression, cas vérifié sous Windows), réécriture en place comme avant, avec un `WARN`. Permissions POSIX conservées. Méthode `synchronized` | Contenu et format du fichier inchangés ; jamais pire qu'avant |

### Tests ajoutés
- `DateUtilsTest.shouldPrintMinutesNotMonthInTime` : régression R3.
- `I18NTest.shouldIgnoreExtraColumnsOfAMalformedLine` : robustesse d'`I18N`.
- `ConfigurationTest.shouldSaveWithoutLeavingTemporaryFiles` et `shouldKeepThePreviousFileWhenSavingFails` : sauvegarde atomique. Le second simule une panne au milieu de l'écriture ; le fichier précédent doit rester intact octet pour octet.
- `ConfigurationTest.shouldStillSaveWhenTheFileCannotBeReplaced` (Windows seulement) : le fichier est tenu ouvert par un `FileInputStream`. Le journal du test montre que le remplacement atomique échoue réellement dans ce cas et que le repli sauvegarde quand même le réglage.
- `TranslationFilesTest` (module games) : contrôle les 11 CSV de traduction des modules games et core. Il vérifie qu'aucune ligne ne dépasse le nombre de colonnes de l'en-tête et que chaque clé a une traduction anglaise. Cela empêche qu'un tableur décale de nouveau les colonnes sans que personne le voie.

### Tests corrigés (périmés ; sens d'origine conservé)
- `ConfigurationTest` : clés actuelles dans la fixture, et copie dans `@TempDir` au lieu de `src/test/resources`.
- `MultilinguismTest` : clé présente dans la fixture.
- `SourceSetTest` : clé `Normal` dans la fixture.
- `GameSummaryComparatorTest` : `gameThumbnail` ajouté.
- `ConfigurationContextTest` :
  - les mocks reproduisent les setters (`writeInto`) ;
  - choix de la touche Quitter réduit à Q et E ;
  - tests musique alignés sur `850e26f9a`, avec suppression d'un doublon ;
  - disposition de la grille relevée sur le code actuel et commentée.
- `StatsContextTest` et `StatsContextFactoryTest` : stub de `isAreaOfInterestDisabled()`.
- `GameSpecSourceInstantiatorTest` : jeu existant.
- `DivisorTest` : vrai `BackgroundStyle.DARK`, car un enum ne se mocke pas.
- `PictureCardTest` : type de jeu stubé.

---

## 2b. Étape 2 — Outillage de test (TERMINÉE)

Branche `addClaudeCode`, décision du mainteneur du 20/10/2026 : pas de report vers d'autres branches, pas de commit sans demande.

| Avant | Après | Raison |
|---|---|---|
| JUnit Jupiter 5.6.0 + JUnit 4.12/4.13.2 (pour des `@RunWith` sans effet) | JUnit 6.1.3 (BOM) + `junit-platform-launcher` ; JUnit 4 supprimé | JUnit 4 ne servait qu'à des annotations ignorées par JUnit 5 ; le launcher sera exigé par Gradle 9 |
| Mockito `3.12.+` (version **dynamique**, build non reproductible) + fichier `mock-maker-inline` | Mockito 5.24.0 (fabrique « inline » par défaut) | Reproductibilité ; `mockStatic` natif |
| TestFX 4.0.16-alpha, Monocle jdk-11+26 (non configuré) | TestFX 4.0.18, Monocle 17.0.10, **mode sans affichage par défaut** (`-Pgui` pour voir les fenêtres) | Les tests n'ouvrent plus de fenêtres. Monocle 21.0.2 exige Java 21 (classes en version 65) : à reprendre lors du passage à JDK 21 |
| JMockit 1.49 (abandonné depuis 2020, `-javaagent` dans 3 modules) | **Supprimé** : 12 classes de test migrées vers Mockito ou vers de vrais répertoires dans le `user.home` temporaire | JMockit bloquait JaCoCo en 0.8.3 et la montée de version de Java |
| JaCoCo 0.8.3 (ne gère pas Java 17) | JaCoCo 0.8.15 | Couverture enfin mesurable : `commons` = 48 % des instructions (premier chiffre fiable) |
| Tests de `commons` dépendants des classes de test de `core` (cycle) | Fixtures partagées `gazeplay-commons/src/testFixtures` (`TestingUtils`, `bear.jpg`, `licence.txt`, `logback.xml`) via `java-test-fixtures` | Suppression du cycle entre modules |

Code de production touché : `ActiveConfigurationContext.setInstance` et `BackgroundMusicManager.setInstance`, deux points d'injection explicites qui remplacent la réécriture de bytecode par JMockit. Rien ne change en production.

Tests rendus plus justes à l'occasion :
- `BackgroundMusicManagerTest` ne télécharge plus un MP3 depuis opengameart.org (il utilise une URL `file:` locale).
- `StatsTest.shouldSaveStats` vérifie maintenant la création réelle des 6 fichiers de résultats, au lieu d'une assertion toujours vraie (« `build/` n'est pas vide »), et ne masque plus les exceptions levées sur le thread JavaFX.
- `MenuUtilsTest` : le test de profil nommé, jusque-là commenté, est réactivé.
- `BravoTest` : suppression d'un `System.exit(0)` qui pouvait tuer la JVM de test, et du plein écran.
- JMockit cachait deux `MockUp` sans effet : l'un visait une méthode inexistante (`VersionInfo.findVersionInfo(String, boolean)`), l'autre une annotation `@Mock` absente.

Résultat : **332 tests, 0 échec**, en mode sans affichage comme avec `-Pgui`.

Reste à traiter :
- `junit5-system-exit` 1.1.2 repose sur le `SecurityManager`, qui fonctionne sous Java 17 mais exige un drapeau à partir de Java 18. Sa version 2.x passe par un agent. À traiter avec JDK 21, ou en supprimant les `System.exit` directs de l'interface.
- Les tests vidéo (`java.awt.Robot`) ont toujours besoin d'un affichage : `xvfb` reste nécessaire en CI.

---

## 2c. Étape 3 — Résultats, GazePlay Eval et configuration (TERMINÉE)

### Caractérisation du pipeline de résultats
`StatsRecordingCharacterizationTest` (commons) injecte des `GazeEvent` et des `MouseEvent` sur la racine d'une vraie scène JavaFX, avec une horloge contrôlée : `Stats.clock`, un `LongSupplier` dont la valeur par défaut est `System::currentTimeMillis`, donc sans effet en production. **Toutes les anomalies ci-dessous sont désormais confirmées par exécution** (elles ne l'étaient jusqu'ici que par lecture du code).

| # | Comportement établi par test | Décision |
|---|---|---|
| R1 | Souris et regard s'additionnent dans **la même** matrice de heatmap. `MouseEvent.ANY` enregistre aussi les appuis, relâchements et clics (4 échantillons pour un déplacement suivi d'un clic) | **Non corrigé** : une heatmap par source impose de nouveaux fichiers, donc une décision de format (v2) |
| — (nouveau) | Règles de validité différentes : un échantillon de regard exige x > 0 **et** y > 0, un échantillon souris x > 0 **ou** y > 0 | Non corrigé (même raison) |
| R2 | Fixations. Le 2ᵉ point n'est jamais fusionné. La durée fusionnée vaut 2 × (t − début du groupe). Un nouveau point reçoit le temps écoulé depuis le début du groupe **précédent** | **Non corrigé** : la définition correcte d'une durée de fixation est une décision scientifique (options au §7) |
| R4 | Les filtres étaient retirés de la scène alors qu'ils avaient été ajoutés à sa racine. Conséquences : enregistrement **après `stop()`**, et chaque échantillon compté k fois après k−1 `reset()` (Rejouer, « Continuer », Simon, GazeRace) | **CORRIGÉ** : filtres retirés du nœud où ils ont été ajoutés, et réinscription idempotente dans `start()`. 3 tests de non-régression |
| R5 | Les échantillons bruts s'accumulent d'une manche à l'autre et `time` repart de 0 à chaque manche, alors que la heatmap est recréée à chaque manche | **Non corrigé** : vider les échantillons change le contenu de chaque `replayData.json` ; les manches restent séparables par les ruptures de `time` |
| R11 | `FixationPoint.x` contient Y et `y` contient X. `FixationSequence` compense à l'affichage, mais le JSON garde l'inversion | **Non corrigé** : changer la sémantique d'un champ persistant exige un `formatVersion` |

**Impact de la correction R4 sur les données.** Les nouvelles parties n'ont plus d'échantillons en double après Rejouer ou « Continuer » (ni de heatmap amplifiée k fois), et plus d'échantillons enregistrés entre la fin d'une partie et la suivante. Les fichiers historiques ne sont pas modifiés ; ils restent dédoublonnables hors ligne, puisque les doublons sont des entrées identiques et consécutives. Le format est inchangé.

### GazePlay Eval
- La mise en forme des exports est extraite dans `EvalReport` (record sans JavaFX). `EvalReportTest` contient les fichiers de référence CSV et Excel, en modes anonyme et nominatif.
- **R10 corrigé** : l'export XLSX d'une évaluation **nominative** plantait (`ArrayIndexOutOfBounds`, tableau trop petit de 8 lignes) et aucun fichier n'était produit. Les lignes sont désormais construites dans une liste. La disposition anonyme est strictement identique à l'ancienne ; un test relit un vrai `.xlsx` avec POI.
- **R8 corrigé** : « Temps de l'évaluation » valait millisecondes ÷ 100, présenté comme des secondes. Il vaut maintenant millisecondes ÷ 1000, dans le CSV, l'XLSX et l'écran BERA. **Les fichiers exportés avant cette correction doivent être divisés par 10.** Le libellé et le format restent les mêmes.
- Chemins : `répertoire + "\\" + nom` est remplacé par `new File(répertoire, nom)`. Rien ne change sous Windows ; sous Linux et macOS, le fichier n'atterrit plus dans le dossier parent avec un nom contenant un `\`.
- Écran BERA : « ScoreRightTargetItems » affichait le score **gauche** en Morphosyntaxe et en Phonologie. C'est corrigé (affichage seulement, rien n'est persisté).
- Le contenu du CSV est inchangé à l'octet près, à la durée près (vérifié par le fichier de référence ; encodage toujours UTF-16).

### Anciennes clés de configuration (question 3)
- **Fait** : les 17 clés renommées dans la version 1.11.1 (`bddc3f1e8`) ont toutes un équivalent direct, de même type et de même sens. Les cas ambigus ont été vérifiés dans le code d'avant : `LIMITERS`/`LIMITERT`, `SCREENSHOT` (devenu `isMultipleScreenshotsEnabled`), `BACKGROUND_DARK_THEME`.
- **Fait — migration réalisée** (`LegacyConfigurationKeys`, appelée au chargement) :
  - l'ancienne clé n'est lue qu'en l'absence de la nouvelle, et la nouvelle l'emporte toujours ;
  - un avertissement est journalisé ;
  - l'ancienne clé est **conservée** dans le fichier, si bien qu'un retour à une ancienne version retrouve ses réglages.
  
  Rien n'est supprimé ni réécrit à part ; c'est entièrement réversible. 4 tests, dont un sur un fichier complet d'avant 1.11.1.

### Question 4 — R3 et les CSV
- **Avant** : la colonne `Time` des `*-info-game.csv` affichait `HH:<mois>:ss`. **Après** : `HH:mm:ss`. Même format texte, même position.
- Fichiers existants : non modifiés. Leurs minutes se retrouvent dans le préfixe `yyyy-MM-dd-HH-mm-ss` du nom du fichier.
- Lecteurs automatiques : aucun dans le code de GazePlay. Un script externe qui aurait « corrigé » les minutes à partir du nom de fichier continue de fonctionner.
- **Recommandation (non publiée)** : une ligne dans les notes de la prochaine version, du type « Correction : la colonne Time des fichiers info-game.csv affichait le mois à la place des minutes ; les fichiers produits avant cette version peuvent être corrigés à partir de l'horodatage de leur nom ». La même note doit mentionner R8 (durée Eval ÷ 10) et R4 (fin des doublons après Rejouer ou Continuer).

Résultat (à la fin de l’étape 3) : **351 tests, 0 échec** ; SpotBugs passe. Les deux `setInstance` sont exclus de SpotBugs, avec la justification dans `gazeplay-commons/spotbugs-exclude.xml`.

---

## 2d. Étape 4 — Dépendances (TERMINÉE)

Méthode : pour chaque bibliothèque, recherche des usages dans le code (imports **et** noms qualifiés), la configuration, les ressources, les scripts et le packaging, puis suppression, test et vérification de la distribution.

### Supprimées (usage nul vérifié)
- `com.mageddo.tobby-transactional-outbox` (déclaré dans 8 modules, il apportait Kafka et Spring 5).
- `javax.media:jmf`.
- `javax.servlet-api`.
- RXTX, sauf dans `side-projects`.
- `screen-recorder` 0.0.3 (agomezmoron, servi par `raw.github`).
- JAVE dans `commons`, `games-commons` et `games` (seul `core` l'utilise).
- `mslinks`, `org.json` et `classgraph` dans `commons`.
- `commons-io` et `gson` là où ils n'étaient pas utilisés.
- `EyeTribeJavaFx.jar` hors de `commons` et `side-projects`.
- `spring-boot-autoconfigure` 2.2.5 (voir l'étape 5).

### Constat corrigé de l'audit initial
`video-recorder-core` n'est **pas** mort : son jar embarque les classes de Monte Screen Recorder (`org.monte.*`), qui servent à l'enregistrement vidéo de `Stats`. Il est conservé, mais en `transitive = false` : l'analyse du bytecode montre que `org.monte` ne référence aucune de ses dépendances. Cela retire 8 jars, dont `owner-java8` 1.0.10 (classes en double avec `owner` 1.0.12), `awaitility`, `hamcrest` et `log4j` 1.2.17, vulnérable.

### Classes mortes supprimées (aucune référence statique, par réflexion ni dans les catalogues)
`HeatChart` (copie de jheatchart), `ClasspathScanningGamesLocator`, `TobiiDllUtils`, `LatestNewsPopup` (son test était entièrement commenté) et `HelloCommand`. Le module JavaFX `javafx.web` (WebKit) ne servait qu'à `LatestNewsPopup` ; il est retiré.

### Journalisation
- Avant : chaque module déclarait logback et slf4j, en versions divergentes (1.2.1 ou 1.2.11 ; 1.7.25 ou 1.7.36), à côté de `log4j` 1.2.17 et `commons-logging`, qui entraient en conflit de classes avec les ponts.
- Après :
  - `slf4j-api` 2.0.20 est déclaré une fois pour tous les modules ;
  - logback 1.5.38 et les ponts (`jcl-over-slf4j`, `log4j-over-slf4j`, `log4j-to-slf4j` pour POI 5) ne sont déclarés que dans l'application ;
  - `commons-logging` est exclu.
- Correction : les journaux tournants `gazeplay.log.N` étaient écrits dans le **répertoire courant** (le `bin/` de l'installation) ; ils vont maintenant dans `~/GazePlay`. Le niveau racine `ON`, qui n'est pas un niveau valide (logback retombait sur DEBUG), est écrit explicitement `DEBUG`, sans changement de comportement.

### Mises à niveau
| Bibliothèque | Avant | Après | Raison |
|---|---|---|---|
| org.json | 20220320 (résolu en 20250107) | 20260814 | CVE-2022-45688, CVE-2023-5072 |
| Apache POI | 4.0.0 | 5.5.1 (`poi-ooxml-lite`), 6.0.0 depuis le 1/12/2026 | CVE-2019-12415, version de 2018. Vérifié par l'aller-retour XLSX de `EvalReportTest` ; la 6.0.0 aussi avec un vrai export d'évaluation (`docs/suivi/REVUE_DES_JEUX.md`, retours du 1/12/2026) |
| everit-json-schema | 1.12.1 (JitPack) | 1.14.6 (Maven Central, `com.github.erosb`) | Sortie de JitPack |
| Guava | 31.1 | 33.7.2 | — |
| Gson | 2.10.1 | 2.14.0 | — |
| commons-io | 2.11.0 | 2.22.0 | — |
| picocli | 4.6.3 (via starter Spring) | 4.7.7 | — |

### Dépôts
`mavenLocal()` en premier (non reproductible), `jcenter()` (fermé depuis 2021) et `raw.github.com` sont supprimés. JitPack est restreint au groupe `com.github.GazePlay` (wrapper Tobii). Les téléchargements de JRE et de pilotes gardent le même dossier (`~/.m2/repository`), sans déclarer `mavenLocal()` comme dépôt.

### Conservées, en attente
- ~~`owner` 1.0.12~~ : remplacé à l'étape 8.
- ~~`reflections` 0.10.2~~ : supprimé à l'étape 8.
- ~~JAVE 2.5.0~~ : passé en 3.5.0 à l'étape 8, avec un binaire par distribution.
- `sysout-over-slf4j` 1.0.2 (2013) : il fonctionne avec SLF4J 2.
- Le wrapper Tobii 5.0 et `EyeTribeJavaFx.jar` : spécifiques au matériel.

---

## 2e. Étape 5 — Retrait de Spring Boot (TERMINÉE)

- **Fait** : Spring Boot 3.4.5 (fin du support OSS le 31/12/2025) ne servait qu'à localiser une dizaine de composants : 8 appels `getBean(...)` et 7 fabriques. Il tirait aussi un Spring Boot 2.x par `picocli-spring-boot-starter`, et le plugin `io.spring.dependency-management` **rétrogradait silencieusement** des versions (JAVE 3.3.1 → 2.5.0).
- **Remplacement** : `CompositionRoot` (environ 90 lignes) construit et relie explicitement les composants. Les scènes sont créées à chaque affichage, comme les anciens beans prototype, à travers l'interface `GazePlay.Screens`. `GameContextFactoryBean` devient `GameContextFactory implements Supplier<GameContext>`. `GazePlayLauncher` utilise directement picocli (`new CommandLine(new MainCommand(root)).execute(args)`).
- **Supprimé** :
  - `SpringApplication` (classe de configuration) et `GazePlayCommandLineRunner` ;
  - 5 `FactoryBean` ;
  - `HelloCommand` (jamais enregistrée) ;
  - les sous-commandes `game=<code>`. Elles n'étaient référencées nulle part et auraient lancé un jeu avant la création de la fenêtre. Le lancement d'un jeu par la JVM enfant passe toujours par `--game`, `--variant`, `--user`, `--width` et `--height`.
- **Effet de bord favorable** : Spring Boot forçait `java.awt.headless=true` par défaut, ce que `Stats` devait contourner.
- **Vérifié** :
  - 351 tests ;
  - **lancement réel** sous Monocle avec un `user.home` temporaire : menu d'accueil avec 75 jeux, puis lancement direct de « Où est la forme ? » comme le fait la JVM enfant. Aucune exception, hormis l'absence normale de `GazePlay.properties` au premier lancement et l'erreur Tobii `-2` (pas d'appareil branché).
- Limite : l'interface n'a pas été testée sur un vrai écran (limite connue de Monocle : plein écran avant affichage). À vérifier manuellement : passage en plein écran, choix du profil, menu, lancement d'un jeu, retour au menu.

---

## 2f. Étape 6 — Gradle 9 (TERMINÉE)

| Élément | Avant | Après |
|---|---|---|
| Gradle | 8.14 | **9.8.2**, somme SHA-256 de la distribution épinglée dans `gradle-wrapper.properties` |
| Versions | Éparpillées (chaînes en dur, `ext`) | **Catalogue `gradle/libs.versions.toml`** |
| Lombok | Plugin 6.4.3 → Lombok 1.18.24 (pas de support JDK 21) | Plugin 9.8.2, Lombok **1.18.48** (JDK 21 et 25) |
| SpotBugs (plugin) | 6.1.11 | 6.5.13 |
| Rapport de licences | `hierynomus.license-report` 0.16.1 (incompatible Gradle 9) | `jk1.dependency-license-report` 3.1.4, tâche `generateLicenseReport`, sortie dans `build/reports/dependency-license` |
| `release` / `download` | 2.6.0 / 4.0.4 | 3.2.0 / 5.7.0 |
| `com.gradle.enterprise` 3.1.1 (settings) | Présent, inutilisé | Supprimé |
| Cible Java | `sourceCompatibility` (convention supprimée en Gradle 9) | `options.release = 17` |
| `mainClassName` | Convention dépréciée | `application { mainClass = ... }` |
| `runtimeOnly.canBeResolved(true)` | Erreur en Gradle 9 | Supprimé |
| Source set `integrationTest` | Aucun fichier dans aucun module | Supprimé |
| Manifestes `Class-Path` | Résolus à la configuration (échec d'évaluation quand une dépendance manquait) | Évaluation paresseuse |
| `fileMode`/`dirMode`, `XmlSlurper` (Groovy 4) | — | `filePermissions`/`dirPermissions`, `groovy.xml.XmlSlurper` |

Vérifications : compilation et tests sous Gradle 9.8.2, `--dry-run` de `packageApp`, `downloadAndExtractJREs` et `generateWindowsInstallerInDocker`, construction réelle de `noJREDistZip`.

Avertissements restants, bloquants seulement en Gradle 10 ou 11 : des API dépréciées utilisées par les plugins `release` (`StartParameter.newInstance`) et `javafxplugin` (`Configuration.setVisible`). L'avertissement `Task.project` est réglé à l'étape 8 (tâches de catalogue réécrites).

### CI/CD
- `ci.yml` : job `test` (xvfb), voir l'étape 1.
- `cd.yml` :
  - actions `checkout`, `setup-java`, `upload-artifact` et `download-artifact` passées de v1/v2 à v4 (les artefacts v1 à v3 ne fonctionnent plus sur GitHub depuis 2024) ;
  - `jakejarvis/s3-sync-action@master` (**archivé**, non épinglé, il recevait les secrets AWS) remplacé par `aws s3 sync`, la CLI du runner ;
  - le déclencheur (push sur `master`) n'est pas modifié.
- `release.yml` : `free-disk-space@main` épinglé sur un SHA.
- **Aucun workflow n'a été exécuté.**

---

## 2g. Étape 7 — Java, JavaFX, runtime distribué et lancement (TERMINÉE)

### Faits établis
- **Compilation et tests** : JDK 17 (local Zulu 17.0.11, CI Zulu 17), bytecode 17.
- **Runtime livré avant** : Zulu **17.0.2** avec JavaFX (janvier 2022, environ 4 ans et demi de correctifs de sécurité manquants), pour Windows x64 et x86, Linux x64 et macOS x64. **ARM** : Temurin 17.0.3 arm32 avec le SDK OpenJFX 17.0.2 arm32.
- **Décalage** : le code était compilé contre JavaFX **21.0.1**, mais s'exécutait avec le JavaFX **17** de la JRE embarquée, dont les modules prennent le pas sur les jars du classpath.
- **Disponibilité des runtimes Azul avec JavaFX** (vérifiée sur `api.azul.com`, octobre 2026) :

| | Win x64 | Win **x86** | Linux x64 | Linux aarch64 | Linux **arm32** | macOS x64/aarch64 |
|---|---|---|---|---|---|---|
| Zulu 17 FX (17.0.20.1) | oui | **oui** | oui | oui | non | oui |
| Zulu 21 FX (21.0.12.1) | oui | **non** | oui | oui | non | oui |
| Zulu 25 FX (25.0.4.1) | oui | **non** | oui | oui | non | oui |

- **Compatibilité Java 21 mesurée** : 351 tests verts sur JDK Zulu 21.0.12, avec `--add-exports` pour Monocle quand JavaFX est chargé en modules nommés, et après suppression de `junit5-system-exit` (voir ci-dessous). Le test de lancement réel passe aussi sur JDK 21.

### Décisions appliquées (prudentes et réversibles)
1. **Runtimes mis à jour dans la même version majeure** : Zulu 17.0.2 → **17.0.20.1** FX sur les 4 plateformes Azul ; ARM : Temurin 17.0.3 → **17.0.20.1** arm32. Le SDK OpenJFX arm32 reste en 17.0.2, car Gluon ne publie pas de version plus récente (réponse 403).
2. **JavaFX de compilation aligné sur le runtime** : 21.0.1 → **17.0.20**. La compilation passe : le code n'utilisait aucune API postérieure à JavaFX 17.
   - **Correction (étape 9)** : l'alignement était supposé, pas vérifié, et il est **faux**. Zulu 17.0.20.1 FX embarque **JavaFX 22.0.10** sur Windows x64, Linux x64 et Linux aarch64 (`lib/javafx.properties`, lu dans les archives). Les anciennes JRE 17.0.2 embarquaient bien JavaFX 17.0.2.
   - La compilation contre JavaFX 17.0.20 reste valable : c'est l'API la plus ancienne prise en charge, ce qui couvre aussi la distribution sans JRE.
   - **Risque** : les tests tournent avec JavaFX 17.0.20, alors que les utilisateurs ont JavaFX 22.0.10. Le lancement de `windowsDistZip` avec son runtime (étape 7) a toutefois été fait avec ce runtime.
   - **Corrigé** : la distribution Linux x64 remplaçait les greffons multimédia `libavplugin-*.so` du runtime (construits pour JavaFX 22.0.10) par ceux du SDK OpenJFX 17.0.20. Cela mélangeait deux versions de JavaFX dans le moteur multimédia (sons, vidéos). Ce téléchargement est supprimé ; le runtime Zulu fournit déjà ses greffons (ffmpeg 54 à 62). **Non testé sous Linux.**
3. **Bytecode 17 conservé** (`options.release = 17`). Le même code peut donc tourner sur un runtime 17 ou 21.
4. **Téléchargements sécurisés** : SHA-256 vérifiée après chaque téléchargement (sommes publiées par Azul, Adoptium et Gluon ; pour les pilotes Tobii, somme épinglée au premier téléchargement). Les archives sont mises en cache **sous leur nom versionné** : avant, un changement de version réutilisait silencieusement `jre/windows-x64.zip`. Vérifié de bout en bout : téléchargement, contrôle, extraction et `java -version` de la JRE Windows x64, puis **lancement de GazePlay sur cette JRE**.
5. **CI** : matrice de tests **JDK 17 et 21**.

### Recommandation (décision métier requise)
Passer les distributions **64 bits** à **Zulu 21 FX** (support jusqu'en 2031), en gardant Zulu 17 FX pour Windows x86 tant que cette distribution existe. C'est techniquement possible dès maintenant : le bytecode reste en 17 et la seule variable à changer par plateforme est dans `gradle/jre.gradle`. Java 25 imposerait d'abandonner Windows x86, et ARM 32 bits reste à part dans tous les cas. **Questions** :
- faut-il garder Windows x86 ?
- ARM 32 bits ou aarch64 (Raspberry Pi OS 64 bits) ?

### Lancement et tests
- **`smokeTest`** (nouvelle tâche, ajoutée à la CI) : lance la vraie application dans une JVM enfant sans affichage, avec un `user.home` temporaire, pour le menu puis pour « Où est la forme ? ». Elle vérifie que le processus tourne encore au bout de 25 s, que le catalogue des jeux est chargé et qu'aucune exception imprévue n'est journalisée. Elle passe sur JDK 17 et 21.
- **`GazePlay.quit()`** : les boutons « Quitter » du menu et de la sélection de profil appelaient `System.exit(0)` directement. Le test vérifie désormais l'appel (mock), ce qui supprime `junit5-system-exit`, dont la version 1.x repose sur le `SecurityManager`, inutilisable sous Java 21 sans drapeau.
- **Tests JavaFX sérialisés** (`BuildService`, `maxParallelUsages = 1`) : plusieurs JVM de test JavaFX simultanées faisaient planter le toolkit de temps en temps (plantage natif une fois sous JDK 17, cascade de `PulseReceiver` une fois sous JDK 21). La suite dure environ 3 min au lieu d'environ 2 ; la compilation reste parallèle.

### Scripts de lancement (bugs corrigés)
| Bug | Effet | Correction |
|---|---|---|
| Distribution ARM : scripts nommés `*-amr.sh`, alors que le build copie `*-arm.sh` | **Distribution ARM livrée sans aucun script de lancement** (Gradle ignore un `from()` absent) | Renommage |
| Linux : `set -e` avec `VAR=$(dpkg -s … \| grep …)` | **Le script s'arrête sans lancer GazePlay** si les pilotes Tobii ou `dpkg` sont absents (vérifié : code de sortie 1) | Vérification optionnelle, question posée seulement depuis un terminal |
| `JAVA_CMD="java -cp \"$CP\" …"` puis `${JAVA_CMD}` | Guillemets littéraux : **le premier jar du classpath n'est pas chargé** (vérifié), et un chemin avec espace casse le lancement | Appel direct de `java` avec `"$CLASSPATH"` |
| `chmod -R 777 lib/` à chaque lancement | Jars et JRE modifiables par tout utilisateur local ; échec, donc arrêt (`set -e`), si l'installation appartient à root | `chmod u+x` sur `jre/bin` seulement si nécessaire (les zip ne conservent pas le bit d'exécution) |
| Chemins relatifs au répertoire courant (scripts macOS et `.bat` Windows) | Échec si le lancement ne se fait pas depuis `bin/` | Chemins résolus depuis le script (`$0`, `%~dp0`) |

Les arguments supplémentaires sont transmis (`"$@"`, comme `%*` sous Windows). La recherche des jars reste récursive : la distribution ARM place les jars JavaFX arm32 dans `lib/jre/lib`. Le nouveau script a été testé dans une arborescence simulée (bit d'exécution, espace dans un chemin, autre répertoire courant, pas de `dpkg`, pas de terminal). **Non testé sur une vraie distribution Linux, macOS ou ARM.**

---

## 2h. Étape 8 — Suivi du regard (EN COURS, mise en pause le 20/10/2026)

### Fait
- **R9 confirmé par l'expérience** (réponse à la question 8). Un programme de sonde appelant `tobii.Tobii.gazePosition()` sous Windows x64 **sans oculomètre** obtient `Init code error -2`, puis **(0,5 ; 0,5) à chaque appel**. Avec la configuration par défaut (`EYE_TRACKER=tobii`) et sans appareil, GazePlay recevait donc un regard fixe au centre de l'écran toutes les 10 ms : sélection possible par fixation, et échantillons « gaze » fantômes dans les résultats.
- **Correction** : `PositionPollerRunnable` ignore la paire exacte (0,5f ; 0,5f), avec un avertissement unique dans le journal. La source de positions est injectable (`Supplier<float[]>`). Le wrapper n'expose pas le code d'initialisation : sans réécrire le JNI, c'est la seule détection possible. `PositionPollerRunnableTest` couvre la conversion en coordonnées écran (avec décalage d'un second écran) et la non-régression R9. **Impact sur les données** : les nouvelles parties jouées en mode `tobii` sans appareil ne contiennent plus de faux échantillons au centre. Les fichiers historiques sont repérables : échantillons « gaze » exactement à X = 0,5 et Y = 0,5.
- **PetHouse** : sur `GAZE_MOVED`, le jeu relisait le wrapper Tobii au lieu des coordonnées de l'événement, si bien que la main restait au centre avec un EyeTribe ou sans appareil, et le décalage d'un second écran était ignoré. Il utilise maintenant les coordonnées de l'événement, converties dans le repère de la main. **Non testé automatiquement ni à la main.**
- SpotBugs : deux exclusions justifiées, `GazePlay.quit()` (`DM_EXIT`) et la comparaison sentinelle de R9 (`FE_FLOATING_POINT_EQUALITY`).

- **Fichier d'édition** (`GazePlayArgs`, fait après la reprise) : `argsGazeplay.txt` est désormais dans `~/GazePlay`, comme les autres données. Avant, il était :
  - dans le **répertoire courant** sous Linux et macOS : l'édition BERA ou AFSR était perdue lors d'un lancement depuis un raccourci de bureau, et l'écriture était impossible quand l'installation appartient à root ;
  - sous un chemin `C:\Users\<user.name>\Documents\Gazeplay` codé en dur sous Windows.

  L'ancien emplacement reste **lu en repli** si le nouveau fichier n'existe pas, car une JVM lancée avec des arguments (un raccourci `--user`, par exemple) ne réécrit pas ce fichier. Un fichier absent ou illisible donne l'édition par défaut, comme avant, mais avec un avertissement journalisé au lieu d'une pile d'exception. Pas de cache : relire le fichier n'a pas de coût mesurable. `GazePlayArgsTest` couvre le nouvel emplacement, la priorité au fichier actuel, le repli sur l'ancien, l'absence de fichier et la surcharge par `-Dgazeplay.argsFile`.
- Vérification : **359 tests, 0 échec** ; `smokeTest` (menu et jeu) et `spotbugsMain` passent (JDK 17).
- **Caractérisation de la diffusion du regard** (`GazeDispatchCharacterizationTest`, sur une vraie fenêtre Monocle ; positions en coordonnées écran, comme celles des oculomètres). Faits établis par test :
  - **aucun** événement n'est émis tant que `addStats()` n'a pas été appelé, même au-dessus d'un nœud enregistré ;
  - la séquence est `GAZE_ENTERED`, `GAZE_MOVED`, `GAZE_EXITED`, avec des coordonnées locales au nœud ;
  - `GAZE_MOVED` transporte l'heure d'**entrée** dans le nœud, et non celle de l'échantillon : c'est elle que les jeux utilisent pour mesurer la fixation ; `GAZE_EXITED` transporte `-1` ;
  - le regard et la souris ont des états d'entrée et de sortie **séparés** ;
  - un nœud désactivé ne reçoit rien.

  Aucun code de production n'est modifié par cette caractérisation.
- **`reflections` 0.10.2 supprimé** (non maintenu ; il apportait `javassist`). Son seul usage, la recherche d'images sur le classpath (`ResourceFileManager`), utilise désormais l'API standard (`ClassLoader.getResources`, puis un parcours de répertoire ou de jar), en une quarantaine de lignes.
  - Sémantique conservée : images situées sous le dossier, récursivement, sur toutes les racines du classpath, en chemins séparés par `/`.
  - Seule différence voulue : le préfixe de Reflections était un préfixe de chaîne, si bien que `data/biboule` englobait aussi `data/biboulejump` ; c'est maintenant un dossier.
  - Tests : les nombres attendus par les tests existants sont identiques (1, 2, 35, 38) ; ajout d'un test sur un **vrai jar** (cas des distributions, absent jusqu'ici) et d'un test de référence.
  - Vérifié **dans la distribution Windows construite** : `data/common/default/images` donne 37 images, toutes chargeables. Ce sont les chemins distincts des deux jars qui contiennent ce dossier : les 19 images de `core` existent à l'identique dans `games`, un doublon à nettoyer plus tard. `whereIsTheShape/images` donne 34 images, soit le nombre de fichiers source.
  - Le jeu Divisor, qui utilise ces images par défaut, démarre depuis la distribution extraite.
- Vérification complète : **365 tests, 0 échec** ; `smokeTest`, `spotbugsMain` et `windowsDistZip` passent.
- **Bug corrigé : la vidéo des zones d'intérêt ne pouvait jamais s'afficher.**
  - Avec l'enregistrement vidéo activé, `Stats` reconstruisait le nom du fichier vidéo avec l'heure au format `HH-mm-ss`. Or Monte Screen Recorder nomme lui-même le fichier `ScreenRecording yyyy-MM-dd 'at' HH.mm.ss.avi`, avec des points (vérifié dans son bytecode). `AreaOfInterest` cherchait donc un fichier inexistant ; l'exception était seulement imprimée et aucune vidéo n'apparaissait.
  - Il y avait aussi une course : l'arrêt de l'enregistrement est asynchrone, et le fichier pouvait être lu avant d'être complet.
  - Corrections :
    - `Stats.getVideoFile()` renvoie le fichier réellement créé (`getCreatedMovieFiles()` de Monte) ;
    - `Stats.awaitVideoRecordingEnd(…)` permet d'attendre la fin de l'écriture ; `AreaOfInterest` attend au plus 10 s ;
    - la conversion AVI → MP4 est extraite dans `VideoConverter` ;
    - `getDirectoryOfVideo()` est conservé mais déprécié.
  - Nouveau test `VideoConverterTest` : vrai enregistrement d'écran d'environ 1,5 s, puis conversion en MP4 dans le `user.home` temporaire. **Il passe** (il exige un affichage, comme les autres tests vidéo ; `xvfb` en CI).
  - **Non vérifié** dans l'interface réelle avec un oculomètre.
- **Première extraction du calcul des résultats : `HeatMapGrid`** (commons, sans JavaFX). Elle porte la grille de la heatmap, l'incrément en disque et l'écriture de `heatmap.csv`, que `Stats` lui délègue désormais.
  - **Équivalence démontrée avant la bascule** : 2 000 échantillons pseudo-aléatoires (graine 42, dont certains hors de l'écran) envoyés à l'ancien code de `Stats` et à `HeatMapGrid` donnent des matrices identiques. Ce test de comparaison a été retiré avec l'ancien code.
  - Le CSV est écrit par les mêmes instructions ; son format est figé par `HeatMapGridTest`, fin de ligne système comprise.
  - Les tests de caractérisation (R1, R4, R5), qui passent par `Stats`, restent verts.
- **`FixationSequenceRecorder`** (commons, sans JavaFX ni horloge, le temps est passé en paramètre) : la construction de la séquence de fixations est déplacée **à l'identique** hors de `Stats`, y compris les anomalies R2 et R11, conservées volontairement et documentées dans la classe. Les tests de caractérisation R2 et R11 passent par `Stats` et restent verts. Commons : 168 tests ; games : 74 ; SpotBugs vert.
- **Nouvelle anomalie R13 (caractérisée, non corrigée) : échantillons des zones d'intérêt.** Quand les zones d'intérêt sont activées, le regard conserve chaque changement de position. Pour la souris, la condition `x != previousX || y != previousY && counter == 2` (où `&&` est prioritaire sur `||`) conserve toujours un déplacement horizontal, mais un déplacement vertical seulement un événement sur trois. Le test le confirme : 3 positions conservées sur 5. De plus, la souris utilise les variables nommées « Gaze » et le regard celles nommées « Mouse ». La correction modifierait les zones d'intérêt calculées : c'est une **décision scientifique**. Test : `StatsRecordingCharacterizationTest.shouldKeepTheMouseAndGazeSamplesOfTheAreasOfInterestDifferently`.
- **Doublon supprimé : géométrie des zones d'intérêt.** `calculateRectangle`, `calculateConvexHull` et `orientation` existaient **à l'identique** dans `Stats` (commons) et dans `AreaOfInterest` (core) ; c'est vérifié par une comparaison des corps de méthode, hors commentaires et espaces. Elles sont regroupées dans `AoiGeometry`, dans commons, car elles utilisent `javafx.geometry.Point2D` et ne peuvent donc pas aller dans `gazeplay-results`. Les tests existants (`AreaOfInterestTest`) l'appellent désormais. Vérification : 375 tests verts, `smokeTest` et SpotBugs. Autres doublons structurels relevés dans les jeux, petits et non traités faute de tests : deux `GameSizingComputer` (whereisit et gazeplayEval), et des générateurs de variantes et classes de statistiques identiques deux à deux.
- **Nouveau module `gazeplay-results`**, sans JavaFX : première étape de l'architecture cible. Il contient `HeatMapGrid`, `FixationSequenceRecorder`, `ReplayDataWriter` et `FixationPoint`, déplacés de `commons` avec leurs tests.
  - Le plugin JavaFX n'est pas appliqué à ce module : une classe `javafx.*` n'y compile pas (classpath de compilation sans OpenJFX, vérifié).
  - Les paquets sont conservés (`net.gazeplay.commons.utils…`) : aucun import n'a changé dans les 136 fichiers qui utilisent `FixationPoint`, et la visibilité « paquet » fonctionne sur le classpath.
  - `commons`, `games-commons`, `core` et `games` en dépendent ; le jar est livré dans les distributions (vérifié dans `noJREDistZip`).
  - Le module est ajouté aux commandes de test de la CI et de `docs/developpeur/BUILD.md`.
  - Vérification : **375 tests, 0 échec** (results 5, commons 166, games-commons 18, core 112, games 74) ; `smokeTest` et SpotBugs verts.
- **Bug corrigé : sauvegarde des résultats impossible quand la séquence de fixations est désactivée.**
  - Avec le réglage « désactiver la séquence de fixations », `saveStats` levait `IllegalStateException: Not a JSON Array: null`, constat obtenu par un test reproduisant ce cas. `replayData.json` était créé **vide**, puisqu'il était ouvert avant l'erreur, et `heatmap.csv` comme les images `metrics*.png` n'étaient pas écrits.
  - Désormais, la séquence est écrite sous la forme `[[],[]]` : deux listes vides, souris puis regard, la forme attendue par le rejeu, comme pour une manche sans échantillon.
  - Aucune donnée historique valide n'existait dans ce cas, donc aucune compatibilité n'est en jeu.
  - Tests : `StatsTest.shouldSaveStatsWithTheFixationSequenceDisabled` (fichiers réellement produits) et `ReplayDataWriterTest`.
- **Écriture de `replayData.json` extraite** dans `ReplayDataWriter` (commons, sans JavaFX). Les clés, leur ordre et leurs valeurs sont repris à l'identique. Le **texte JSON exact** est figé par `ReplayDataWriterTest`, en plus du test de structure sur un vrai fichier. Vérification : **375 tests, 0 échec** ; `smokeTest` et SpotBugs verts.
- **Format de `replayData.json` figé par test** (`StatsTest.shouldSaveStats`, sur un vrai fichier écrit par `saveStats`) :
  - les 14 clés de premier niveau ;
  - `lifeCycle` avec `startTime` et `stopTime` : `stopTime` est écrit même s'il vaut `null` ;
  - `roundsDurationReport` ;
  - `fixationSequence` : deux listes, souris puis regard, de points `{timeGaze, gazeDuration, x, y}`.

  **Constat** : le fichier est écrit dans l'encodage par défaut de la plateforme (`Charset.defaultCharset()`, Windows-1252 sur la plupart des Windows, UTF-8 ailleurs). Un nom de variante non ASCII n'est donc pas encodé de la même façon d'une plateforme à l'autre. Ce n'est pas modifié, car c'est une question de format (v2).
- **JAVE 2.5.0 (2018) → 3.5.0.**
  - Pourquoi 3.5.0 : c'est la dernière version qui fournit encore un binaire **Windows 32 bits** (la 4.x l'a retiré) ; elle apporte aussi des binaires **ARM 32 bits** (`linux-arm32`) et Apple Silicon (`osxm1`).
  - Les binaires sont déclarés un par un (win64, win32, linux64, osx64, osxm1, linux-arm32) au lieu de `jave-all-deps`. linux32 n'est plus livré, faute de distribution correspondante.
  - Chaque distribution ne garde que le sien. **La distribution ARM a désormais un ffmpeg** (elle n'en avait aucun) ; macOS garde `osx64`, puisque son runtime est x64.
  - API : `EncodingAttributes` et `VideoAttributes` sont passés dans `ws.schild.jave.encode`, et `setFormat` devient `setOutputFormat`.
  - Vérifié par `VideoConverterTest`, qui fait un vrai enregistrement puis une vraie conversion, avec le binaire win64. **Non vérifié** sur ARM ni macOS.
- **Documentation développeur** :
  - `docs/developpeur/BUILD.md` est réécrit avec les commandes réellement valides : tests isolés et sans fenêtre, `-Pgui`, `smokeTest`, JaCoCo, SpotBugs et PMD, `./gradlew run`, distributions avec JRE vérifiées, mise à jour d'un runtime, release. L'ancienne version mentionnait une option `-PSpotBugs` inexistante.
  - Nouveau `docs/developpeur/ARCHITECTURE.md` : modules, démarrage et racine de composition, catalogue des jeux, diffusion du regard, fichiers de résultats, configuration.
- **`./gradlew run` réparé** : il échouait sur `--add-modules requires modules to be specified`, car le plugin JavaFX était appliqué au projet racine sans liste de modules. Vérifié avec `./gradlew run --args="--help"`. Cet essai a utilisé le vrai `user.home` et a seulement ajouté des lignes à `~/GazePlay/gazeplay.log`.
- **CI : nouveau job `package-linux`**.
  - Il construit la vraie distribution Linux avec `linuxDistTar` (JRE et pilotes Tobii téléchargés, sommes SHA-256 vérifiées), l'extrait, puis lance `bin/gazeplay-linux.sh --default-user` sous `xvfb`, depuis un autre répertoire, sans terminal, avec un `HOME` neuf en mode souris.
  - Le job échoue si GazePlay s'arrête avant 40 s, si le catalogue des jeux n'est pas chargé, ou si une exception imprévue apparaît dans `~/GazePlay/gazeplay.log` : le script coupe la sortie console.
  - **Pas encore exécuté** (pas de Linux ici) : surveiller le premier passage sur GitHub, en particulier les dépendances GTK de JavaFX sur le runner et le vidage du journal asynchrone quand `timeout` arrête le processus.
- **`owner` 1.0.12 supprimé** (inactif depuis 2020).
  - Constat : seules `getProperty`, `setProperty` et `store` étaient utilisées, sur l'interface `ApplicationConfig`.
  - Remplacement : `ApplicationConfig` devient une classe d'une trentaine de lignes, adossée à `java.util.Properties`. Son comportement est identique à celui d'`owner`, **vérifié dans son bytecode** : il délègue à `Properties.store` et `Properties.getProperty`, et une valeur nulle supprime la clé.
  - Le **format de `GazePlay.properties` est inchangé** : `ApplicationConfigTest` compare octet pour octet avec `Properties.store`, échappements et caractères accentués compris, hors ligne de date.
  - Les tests de configuration, de migration des anciennes clés et de sauvegarde atomique passent.
  - Vérification : **368 tests, 0 échec** ; `smokeTest` et `spotbugsMain` verts.
- **Tâches de catalogue réécrites** (`generateGamesCatalog`, `generateEvalsCatalog`, dans `core`) :
  - elles accédaient au projet `gazeplay-games` pendant l'exécution (`Task.project`, qui sera une erreur en Gradle 10) ;
  - elles partageaient le même répertoire de sortie et ne déclaraient aucune entrée.

  Désormais, tout est résolu à la configuration, les entrées sont déclarées (régénération seulement si une source change, tâche à jour au second passage) et les listes sont triées (build reproductible). **Contenu identique** à l'ancien, à l'ordre près (comparé : 75 jeux, 2 évaluations) ; catalogues présents dans le jar ; `smokeTest` trouve 75 jeux.
- **Ressources en double** : 58 fichiers de `data/common` (lettres, chiffres, images par défaut, sons) étaient présents à l'identique dans `core` et dans `games` (même chemin, même SHA-256, aucun conflit de contenu ; environ 2,7 Mo). Les copies de `games` sont supprimées ; `data/common` reste dans `core`, déjà présent à l'exécution de tous les jeux. Tous les accès passent par le classpath (vérifié). Les fichiers supprimés sont suivis par git, donc récupérables. Tests et `smokeTest` verts après suppression.

---

## 2i. Étape 9 — Décisions du mainteneur appliquées (20/10/2026)

Décisions données le 20/10/2026 :
1. **Pas de versions 32 bits** (Windows x86, ARM 32 bits).
2. **Formats de résultats** : à choisir au mieux. Choix retenu : format v2 versionné (`formatVersion`), fichiers v1 jamais réécrits, lecture du v1 conservée.
3. **melordi et picto-pick** : à retirer s'ils ne servent pas aux jeux de `gazeplay-games`.
4. **Notes de version** : oui. Elles sont rédigées dans le dépôt ; leur publication sur GitHub demande un commit, un push et une release, qui restent soumis à l'accord explicite du mainteneur.

### melordi et picto-pick — RETIRÉS
- **Vérifié avant retrait** :
  - aucune référence depuis les autres modules (code, scripts, configuration), hors `settings.gradle` et la liste des dépendances du projet racine ;
  - aucun fichier de leurs ressources (`melordi/images`, `pictogrammes/images|sounds`) n'est lu ailleurs ;
  - leurs répertoires ne contenaient que des fichiers suivis par git, qui restent récupérables (`git checkout -- gazeplay-melordi gazeplay-picto-pick`).
- Modules supprimés, ainsi que leurs entrées dans `settings.gradle` et `build.gradle`. Gain : environ 11 Mo par distribution (le jar de picto-pick). La compilation passe.

### Versions 32 bits — RETIRÉES ; ARM passe en 64 bits (aarch64)
- **Supprimé** :
  - distributions `windowsx32`, `windowsAfsrx32`, `windowsBerax32` et toutes leurs dépendances de tâches (`build.gradle`, `gradle/package.gradle`) ;
  - installeurs 32 bits (`gradle/installer.gradle`, `afterReleaseBuild`, les 3 fichiers `gradle/innosetup/setup*x32.iss.skel`) ;
  - runtime Zulu `win_i686` (`gradle/jre/windows-32.gradle`, sa somme et sa dépendance dans `downloadAndExtractJREs`) ;
  - binaire ffmpeg `jave-nativebin-win32` ;
  - lignes x32 de `release.yml` (renommage et liste des fichiers publiés).
- **ARM** : la distribution `gazeplay-arm` embarquait Temurin 17 **arm32** et le SDK OpenJFX arm32 17.0.2 (le dernier publié par Gluon). Elle embarque maintenant **Zulu 17.0.20.1 FX `linux_aarch64`**, le même produit que sur les autres plateformes. Le ffmpeg passe de `linux-arm32` à `linux-arm64` (JAVE 3.5.0), et la dépendance inutile aux pilotes Tobii x64 est retirée.
  - **Fait** : la somme SHA-256 est celle de l'API Azul ; l'archive a été téléchargée, vérifiée et extraite. On obtient `bin`, `lib` et les bibliothèques natives JavaFX (`libglass*.so`, `libjfxmedia.so`…). `jave-nativebin-linux-arm64:3.5.0` se résout.
  - **Non testé** sur une vraie machine ARM 64 bits (par exemple Raspberry Pi OS 64 bits).
  - **Choix** : le nom de l'archive reste `gazeplay-arm`, pour ne pas casser les liens de téléchargement existants. Les notes de version précisent qu'elle est désormais en 64 bits.
  - **Conséquence** : un Raspberry Pi sous système 32 bits ne peut plus lancer la distribution ARM.
- Vérifié : le `--dry-run` de `packageApp`, des 3 installeurs, de `downloadAndExtractJREs` et d'`armDistTar` donne un graphe cohérent, sans tâche x32.
- **Hypothèse, piste de taille** : les distributions avec runtime contiennent aussi les jars JavaFX de la plateforme de build. Ils sont masqués par les modules JavaFX du runtime (comportement préexistant, inchangé). Les exclure ferait gagner de la place, mais demande un test de lancement sur chaque plateforme.
- **Ce que cela débloque** : toutes les plateformes restantes (Windows x64, Linux x64, Linux aarch64, macOS x64) ont Zulu 21 FX et Zulu 25 FX. Le passage à Java 21 n'est plus bloqué par le 32 bits.

### Format de résultats v2 — APPLIQUÉ
**Principes retenus**
- Les fichiers existants ne sont **jamais réécrits** ; aucune migration.
- `replayData.json` porte `"formatVersion": 2`, placé en tête. Son absence signifie v1.
- Toutes les clés de la v1 sont conservées, dans le même ordre, avec le même type.
- Le rejeu lit les deux versions (`ReplayDataFormat.fromFile`). Gson ignore les clés inconnues, si bien qu'une ancienne version de GazePlay lit aussi un fichier v2, en inversant toutefois les x/y des fixations (sans effet sur le tracé des échantillons bruts).
- Les CSV n'ont pas d'en-tête, et en ajouter un casserait les lecteurs existants. Leur version est celle du `replayData.json` de la même manche, reconnaissable au même préfixe horaire dans le nom de fichier.

| # | v1 (fichiers historiques) | v2 | Où |
|---|---|---|---|
| R1 | Une seule matrice souris + regard pour `heatmap.csv` et les 3 PNG `metrics*` ; clics, appuis et relâchements enregistrés comme échantillons souris | `heatmap.csv` et `metricsMouseAndGaze.png` gardent la matrice mixte. **Nouveaux** fichiers `-heatmapGaze.csv` et `-heatmapMouse.csv`. `metricsGaze.png` et `metricsMouse.png` utilisent leur propre source. Seuls `MOUSE_MOVED` et `MOUSE_DRAGGED` sont des échantillons | `Stats` |
| R2 | 2ᵉ échantillon jamais fusionné ; durée fusionnée = 2 × le temps écoulé ; un nouveau point reçoit la durée du précédent | Fusion dès le 2ᵉ échantillon (même seuil de 50 px par axe). Durée = du 1ᵉʳ échantillon du point au 1ᵉʳ du point suivant, ou à son dernier échantillon pour le dernier point | `FixationSequenceRecorder` |
| R5 | `coordinatesAndTimeStamp` de la manche N contient les manches 1 à N | Seulement la manche | `Stats.start` |
| R11 | `fixationSequence` : `x` = Y et `y` = X | `x` = X et `y` = Y (pixels, non normalisés, comme en v1). En mémoire, la convention v1 est gardée, car le code de dessin en dépend : l'inversion se fait à l'écriture et à la lecture | `ReplayDataFormat` |
| — | `vertexReduction` ignorait le dernier point (images de scanpath, écran de statistiques) | Dernier point traité. Rien n'est écrit dans un fichier | `FixationSequence` |

**Effets visibles**
- Les cercles du scanpath n'ont plus la même taille relative. Le seuil d'affichage (durée > 100 ms) porte désormais sur une durée réelle : en v1, une fixation de 50 ms environ suffisait à atteindre 100.
- `heatmap.csv` contient moins d'occurrences souris (plus de clics).
- **Non changé, documenté** :
  - échantillonnage à environ 100 Hz (R6) ;
  - taille de cellule dépendant de la mémoire (R7) ;
  - échantillonnage des zones d'intérêt (R13, qui n'est pas écrit sur disque) ;
  - règles de validité différentes entre souris et regard (`x > 0 && y > 0` contre `x > 0 || y > 0`).

**Tests** : `ReplayDataWriterTest` (texte exact v2), `ReplayDataFormatTest` (lecture v1, aller-retour v2), `StatsRecordingCharacterizationTest` (R1, R2, R5, R11, chacun avec la valeur v1 en commentaire), `StatsTest` (`formatVersion`, fichiers par source), `FixationSequenceTest`. Ce dernier test ne vérifiait rien : ses assertions tournaient dans `Platform.runLater`, où un échec n'est pas remonté.

**Données historiques (v1)** : récupération possible hors ligne, depuis `coordinatesAndTimeStamp`.
- R5 : découper aux baisses de `time` et garder le dernier segment.
- R1 : filtrer par `event`. Les clics ne se distinguent pas d'un mouvement à la même position.
- R2 : recalculer depuis les échantillons, avec la règle v2.
- R11 : inverser x/y.
- Aucun outil de retraitement n'est encore écrit (à faire si le laboratoire le demande).

---

## 2j. Étape 10 — Runtime Java 21 et édition du produit (21/10/2026)

### Runtimes Zulu 21 FX — FAIT
- `gradle/jre.gradle` : Zulu **21.52.203 / 21.0.12.1** FX pour Windows x64, Linux x64, Linux aarch64 et macOS x64, avec les 4 sommes SHA-256 publiées par Azul. Les sommes de Zulu 17 sont retirées.
- **Inchangé** : `options.release = 17` et l'API JavaFX 17.0.20 à la compilation. La distribution sans JRE fonctionne donc toujours avec Java 17 ou plus.
- **Fait** : les 4 runtimes ont été téléchargés et leur somme vérifiée par `downloadAndExtractJREs`. Après extraction : `JAVA_VERSION="21.0.12.1"` et **JavaFX 23.0.8** (`lib/javafx.properties`).
- **Bug corrigé, macOS** : l'archive Zulu 21 place le runtime dans `<archive>/Contents/Home`, et non plus dans `<archive>/zulu-21.jre/Contents/Home`. `downloadAndExtractMacosJRE` copiait un dossier inexistant, sans erreur, et la distribution macOS se retrouvait **sans runtime**. La tâche cherche maintenant les deux dispositions et échoue si `bin/java` est introuvable (`gradle/jre/macos.gradle`). On ne sait pas si l'archive Zulu 17.0.20.1 était déjà concernée : elle n'était plus en cache pour vérifier.
- **Vérifié sous Windows x64** :
  - `windowsDistZip` construite, extraite, puis lancée avec sa JRE 21.0.12.1 (`-Duser.home` et `-Dgazeplay.argsFile` temporaires, `--default-user --game WhereIsTheShape`) ;
  - le jeu a tourné 40 s jusqu'au `timeout`, 75 jeux trouvés, aucune erreur ni exception dans le journal, hormis l'absence de `GazePlay.properties`, normale au premier lancement ;
  - `smokeTest` 2/2 sous JDK 21.0.7.
- **Non vérifié** : lancement réel sous Linux, macOS et ARM ; installeurs Inno Setup (Docker).

### Édition du produit au lancement — BUG CORRIGÉ
- **Fait, constaté pendant le test ci-dessus** : `GazePlayLauncher.main` n'écrivait le fichier d'édition que si le premier argument contenait `afsr` ou `bera`, ou en l'absence totale d'argument (via l'exception `ArrayIndexOutOfBounds`).
  - Un lancement avec d'autres arguments (raccourci `--user Bob`, `--default-user`) gardait donc l'édition du lancement précédent.
  - Après une séance BERA, GazePlay n'affichait que les 2 jeux d'évaluation ; un lancement direct d'un jeu échouait (`IllegalArgumentException: WhereIsTheShape`).
  - Ce comportement est préexistant : l'ancien code lisait directement l'ancien emplacement du fichier.
- **Correction** (`GazePlayArgs.editionToSave`, appelée par `GazePlayLauncher.main`) :
  - `afsr` ou `bera` en premier argument (scripts AFSR et BERA) : édition écrite, comme avant ;
  - présence de `--game` ou `--game=` (JVM d'un jeu lancée par le menu ou le rejeu, raccourci direct vers un jeu) : rien n'est écrit et l'édition du lancement parent est héritée, comme avant ;
  - tout autre lancement : `gazeplay`.
- Tests : 3 tests ajoutés dans `GazePlayArgsTest` (9 tests, 0 échec).
- **Risque résiduel** : un raccourci direct vers un jeu (`--game`) sur une machine où le dernier lancement était BERA hérite encore de BERA. C'est voulu pour les JVM enfants ; pour un raccourci, il faut ajouter `--bera` ou `--afsrgazeplay`, ou lancer d'abord GazePlay normalement.

---

### Autres changements de l'étape 10
- **JAVE 3.5.0 → 4.2.0**, possible maintenant que le binaire Windows 32 bits n'est plus nécessaire (la 4.x l'a retiré). JAVE 4.2.0 vise Java 8. Les 5 binaires (`win64`, `linux64`, `linux-arm64`, `osx64`, `osxm1`) se résolvent ; l'API utilisée par `VideoConverter` n'a pas changé. Vérifié par `VideoConverterTest`, avec un vrai enregistrement et une vraie conversion via le binaire win64. **Non vérifié** sur Linux, macOS ni ARM.
- **Premier lancement** : l'absence de `GazePlay.properties` (premier lancement, nouveau profil) n'est plus journalisée en `ERROR` avec une pile d'appels, mais en `INFO`. Comportement inchangé : réglages par défaut. Couvert par `ConfigurationSourceTest`.
- **Gradle** : une seule dépréciation à la configuration, `StartParameter.newInstance()`, qui sera supprimée dans Gradle 10. Elle vient du plugin `net.researchgate.release` 3.2.0, déjà à sa dernière version (09/2026). `javafxplugin` 0.1.0 est lui aussi à sa dernière version et ne produit pas d'avertissement. **Recommandation** : surveiller une version 3.3 du plugin `release`. À défaut, remplacer `./gradlew release` par une tâche locale (modifier `gradle.properties`, tag) avant Gradle 10. Cela touche le processus de publication (`release.yml`), donc à décider avec le mainteneur.
- **Ressources mortes — SUPPRIMÉES le 21/10/2026, avec l'accord du mainteneur** (le garde-fou local avait d'abord refusé la commande). Après suppression : tests de `core` (115) et des jeux (75) verts, `smokeTest` 2/2 ; le jar `gazeplay-core` passe de 77,6 à 34,6 Mo. Fichiers :
  - `gazeplay-core/src/main/resources/data/common/images/back.gif` (40 Mo, idée de fond de menu de 2018, jamais référencée) ;
  - `data/birds/` (images de 2017 d'un jeu jamais réalisé) ;
  - `data/common/old-default-images/` (14 images).
  - Au total : 21 fichiers suivis par git, 44 Mo dans **chaque** distribution (environ 7 % de l'archive Windows).
  - Vérifié : aucune référence littérale dans le code ni dans les fichiers de données ; les bibliothèques d'images dynamiques ne visent que `data/common/default/images` et des dossiers propres aux jeux.
  - Récupérables par git (`git checkout -- <chemin>`) tant que la suppression n'est pas commitée.
- **Nouvelle distribution macOS Apple Silicon** (`gazeplay-macos-aarch64`) :
  - runtime Zulu 21 FX `macosx_aarch64` (somme Azul vérifiée au téléchargement), ffmpeg `osxm1`, mêmes scripts de lancement que macOS x64 ;
  - la distribution x64 (`gazeplay-macos`) garde son nom ; sur Apple Silicon, elle tournait sous Rosetta 2 ;
  - `gradle/jre/macos.gradle` génère les tâches des deux architectures (noms x64 inchangés) ;
  - `build.gradle`, `gradle/package.gradle`, `gradle/jre.gradle` et `release.yml` sont mis à jour. Dans `release.yml`, l'archive aarch64 est renommée d'abord, car `gazeplay-macos*` la capturait aussi.
  - **Vérifié** : `macosDistTar` et `macosAarch64DistTar` construites ; chaque archive contient `lib/jre/bin/java` (`OS_ARCH` x86_64 et aarch64), son seul jar ffmpeg et `bin/gazeplay-macos.sh`.
  - **Non testé** sur un Mac.
- **Zones d'intérêt : calcul extrait de `Stats` vers `gazeplay-results`** (architecture cible) :
  - caractérisation d'abord, dans `StatsRecordingCharacterizationTest.shouldComputeTheAreasOfInterestFromTheGazeSamples`, des groupes, des indices de début et de fin et des rectangles produits pendant une partie ; le test passait sur l'ancien code avant l'extraction ;
  - nouveau `AreaOfInterestGrouper` (sans JavaFX) : règles inchangées, à savoir 150 px, plus de 10 ms, plus de 2 échantillons, saut de plus de 700 px et marge de 15 px. Tests : `AreaOfInterestGrouperTest` (5 tests) ;
  - `CoordinatesTracker` passe dans `gazeplay-results`, avec le même paquet ;
  - `AoiGeometry.calculateRectangle` délègue au même calcul (une seule implémentation au lieu de deux) ;
  - `Stats.generateAOIList` ne garde que la conversion en `Polygon` JavaFX et la couleur. Les listes lues par l'écran `AreaOfInterest` sont inchangées ;
  - **non corrigé** : R13 (échantillonnage de la souris, décidé dans `Stats`). Il est décrit et figé par le test existant, et sa correction change les zones calculées (décision métier).
- **Avertissements de compilation** : recensés avec `-Xlint:deprecation,unchecked` via un script d'initialisation temporaire, sans changer le build. **102 avertissements** : 23 de dépréciation et 79 `unchecked` (types bruts, surtout `Target` de *bubbles* et *order*, `GazeIndicator`, `Strategy` de *cups*, `ColorToolBox`).
  - **Corrigé** : l'API Gson dépréciée `new JsonParser().parse(reader)` est remplacée par `JsonParser.parseReader(reader)`, vers laquelle l'ancienne méthode délègue, dans 5 jeux (*Dot to Dot*, *Goose Game* ×2, *Horses*, *Sounds of Life*, *Spot the Differences*). Ces jeux n'avaient aucun test : `JsonResourcesTest` lit maintenant les 55 fichiers JSON de données des jeux avec cette API (tous valides).
  - **Laissé volontairement** :
    - `GazeplayEval` (même API) : toute évolution d'Eval part de `GazePlayLearning` ;
    - `java.util.Observable` dans `SavedStatsInfo` : API publique utilisée par l'écran de statistiques ;
    - `getDurationRatio()` : valeur ponctuelle, pas une liaison ;
    - ~~les 79 `unchecked`~~ : **ramenés à 15** le 21/10/2026, par des corrections de typage que le compilateur valide entièrement, sans changer le comportement :
      - `EventHandler`, `ChangeListener` et `ArrayList` bruts typés dans *GazeIndicator*, *bubbles*/*order* `Target`, *ColorToolBox*, *ColorsGame*, *Difference*, *Strategy*, *BibouleJump*, *SpaceGame*, *Horses*, *ScreenCake*/*CakeFactory* ;
      - contrôles de vitesse, de taille et de fixation, et favoris du menu, dans `core` ;
      - suite complète verte ensuite (393 tests, `smokeTest`, SpotBugs).
    - **Les 15 restants sont structurels** :
      - tableaux génériques en varargs (`StatDisplayUtils`) ;
      - réflexion (`GameSpecSourceInstantiator`, `IGameVariant`) ;
      - type brut `IGameLauncher` du contrat des jeux (`GameMenuController`, `ReplayingGameFromJson`) : le typer change le contrat ;
      - conversions JavaFX (`GazeEvent.getEventType`, `PropertiesStringSetProperty`) ;
      - `side-projects`.
- **Cache de configuration Gradle** : essai fait.
  - Seul blocage dans le build : le manifeste des jars (`Class-Path`) lisait `configurations` depuis une closure exécutée à l'écriture du jar. Corrigé dans les 4 modules (`commons`, `games-commons`, `core`, `games`) en capturant la collection de fichiers avant `jar {}` ; **manifestes vérifiés identiques** au caractère près.
  - `compileJava`, `jar` et les tâches de test fonctionnent avec `--configuration-cache` : stockage puis réutilisation vérifiés.
  - Reste incompatible : `generateLicenseReport` (plugin `com.github.jk1.dependency-license-report` 3.1.4, déjà à sa dernière version), utilisé par le packaging.
  - **Décision** : le cache n'est pas activé par défaut dans `gradle.properties`, que le plugin `release` réécrit et dont dépend le packaging. On peut l'activer à la demande pour le développement (`./gradlew --configuration-cache ...`), comme indiqué dans `docs/developpeur/BUILD.md`.
- **Préparation de `GazeSource` : `clear()` pendant la diffusion, caractérisé.**
  - **Fait** : `AbstractGazeDeviceManager` envoie les événements par `Platform.runLater` pendant le parcours ; les gestionnaires s'exécutent donc après le parcours, une fois le verrou relâché. Un gestionnaire qui appelle `clear()` sur `GAZE_ENTERED` ne provoque pas d'exception : tous les nœuds touchés par l'échantillon reçoivent leur événement, puis plus rien n'est envoyé.
  - Figé par `GazeDispatchCharacterizationTest.shouldLetAHandlerClearTheManagerDuringTheDispatch` (stable sur 3 exécutions).
  - **Risque pour la refonte** : une diffusion synchrone (un seul passage sur le thread JavaFX) ferait tourner les gestionnaires pendant le parcours. Avec le verrou réentrant, `clear()` viderait alors la map en cours de parcours (`ConcurrentModificationException`). La refonte doit parcourir une copie de la liste des nœuds. Ce test est le garde-fou qui permet maintenant de l'entreprendre.
- **Refonte `GazeSource` — FAITE** (21/10/2026), sous `GazeDispatchCharacterizationTest`, dont les 5 tests existants passent sans modification.
  - `GazeSample(time, screenPosition, source)` remplace le couple `Point2D` + chaîne `"gaze"`/`"mouse"`. `Source.eventName()` donne les valeurs `event` de `replayData.json`, qui sont inchangées. `time` est l'heure d'acquisition, prise sur le thread de la source.
  - **Un seul saut vers le thread JavaFX par échantillon** (`AbstractGazeDeviceManager.onGazeSample`), contre un `Platform.runLater` par nœud et par échantillon auparavant, soit environ 100 Hz × nombre de nœuds. Les événements sont envoyés directement, en parcourant une **copie** des nœuds, et un gestionnaire peut vider ou modifier la liste pendant la diffusion (cas caractérisé).
  - `GazeSource` (interface) : `TobiiGazeSource`, qui garde le poller de 10 ms, `EyeTribeGazeSource` et `GazeSource.NONE` pour le mode souris. Un seul gestionnaire, `GazeSourceDeviceManager`, remplace `TobiiGazeDeviceManager`, `EyeTribeGazeDeviceManager` et la classe anonyme du mode souris. Les deux fichiers ont été renommés puis réécrits. `PositionPollerRunnable` livre ses échantillons à un `Consumer<GazeSample>` et ne dépend plus du gestionnaire.
  - **Bug corrigé, EyeTribe** : les positions étaient diffusées sur le thread du SDK EyeTribe, et `screenToLocal` et `contains` des nœuds JavaFX s'exécutaient hors du thread JavaFX. Elles passent désormais par le thread JavaFX. Couvert par le test `shouldDispatchOnTheJavaFxThreadASampleGivenByAnotherThread`.
  - **Effet de bord favorable** : le temps porté par `GAZE_ENTERED` et `GAZE_MOVED` est lu au moment de l'échantillon. Avant, il était lu à l'exécution différée de la lambda, et un `GAZE_ENTERED` traité après un `GAZE_EXITED` pouvait porter `-1`.
  - **Changement de comportement possible, documenté** : les gestionnaires s'exécutent maintenant pendant le parcours, et non plus après lui. Si le gestionnaire d'un nœud désactive un autre nœud touché par le même échantillon, ce dernier ne reçoit plus l'événement de cet échantillon : avant, il le recevait, parce que `isDisable()` était lu avant tout gestionnaire. Aucun test ni jeu identifié ne repose sur ce cas.
  - Tests ajoutés : 2 dans `GazeDispatchCharacterizationTest` (thread JavaFX, noms des sources) et 1 dans `PositionPollerRunnableTest` (échantillon livré au consommateur). Les 7 tests de diffusion ont donné le même résultat sur 3 exécutions. Suite complète : 397 tests, 0 échec.
  - **Non testé** : avec un vrai Tobii ou EyeTribe (pas de matériel). Le `smokeTest` démarre sans appareil (aucun échantillon, R9).
- **Module `gazeplay-gaze` — CRÉÉ** (architecture cible de CLAUDE.md) :
  - **contenu**, l'acquisition du regard : `GazeSample`, `GazeEvent`, `GazeMotionListener`, `EyeTracker`, `GazeSource`, `TobiiGazeSource`, `EyeTribeGazeSource`, `PositionPollerRunnable` et son test, avec les dépendances natives (`TobiiStreamEngineForJava` 5.0 et `EyeTribeJavaFx.jar`), retirées de `commons` ;
  - **reste dans `commons`**, la diffusion : `AbstractGazeDeviceManager`, `GazeSourceDeviceManager`, `GazeDeviceManager`, la fabrique, `GazeInfos`, `IdentityKey`, `SecondScreen`, `Lighting`. Ces classes dépendent de `Stats` (`addStats`) et de la configuration ; les sortir créerait un cycle (`Stats` utilise `GazeEvent`) ou changerait le contrat des jeux (`GazeDeviceManager.addStats(Stats)`) ;
  - **paquets inchangés**, comme pour `gazeplay-results` : aucun import ne change dans les jeux. Les modules `commons`, `games-commons`, `core`, `games` et `side-projects` déclarent `gazeplay-gaze` ;
  - **dépendance morte retirée** : `TobiiStreamEngineForJava` dans `gazeplay-games`, vestige de l'appel direct de `PetHouse`, déjà corrigé ; plus aucun `import tobii` dans les jeux ;
  - l'exclusion SpotBugs de `PositionPollerRunnable` (sentinelle R9) migre avec la classe ;
  - la CI (`ci.yml`) et `docs/developpeur/BUILD.md` lancent `:gazeplay-gaze:test` ;
  - **vérifié** : le classpath d'exécution de la distribution contient `gazeplay-gaze`, Tobii et EyeTribe ; la suite complète donne 397 tests, 0 échec (gaze 3), avec `smokeTest` (vraie JVM enfant) et SpotBugs, y compris sur `gazeplay-gaze`.
- **Mesure** : dans la distribution Windows, la JRE pèse 258 Mo, `gazeplay-games` 265 Mo, `gazeplay-core` 78 Mo (dont 40 Mo pour `back.gif`), le ffmpeg win64 26 Mo et les jars JavaFX inutilisés 10 Mo. Les exclure ne ferait gagner qu'environ 1,5 % : ce n'est pas prioritaire.

---

## 2k. Étape 11 — Retrait des éditions AFSR et BERA et des restes « emmanuel » : seul GazePlay normal reste (21/10/2026)

**Décision du mainteneur** (21/10/2026) : retirer les modes de lancement AFSR et « emmanuel », et garder les autres.

- **emmanuel** : aucune trace dans le code ni le build (le module `gazeplay-emmanuel` avait déjà disparu). Il restait :
  - la mention dans `docs/developpeur/INTELLIJ.md`, retirée ;
  - des fichiers **locaux** d'IntelliJ (`.idea/`, ignorés par git) : la configuration Spring Boot `EmmanuelLauncher` (option `--emmanuel`, rejetée par picocli avec `Unknown option`) et le dossier `.idea/modules/gazeplay-emmanuel`. Ils ne sont pas modifiés ici, car ce sont des réglages locaux de l'IDE, que l'utilisateur supprime dans IntelliJ (voir `docs/developpeur/INTELLIJ.md`).
- **AFSR retiré** :
  - l'option `--afsrgazeplay` (`VariantSelectionOptions`) et l'écriture de l'édition `afsrGazeplay` (`GazePlayArgs.editionToSave`) ;
  - les écrans AFSR : accueil (`HomeMenuScreen.afsrGazeplayHomeMenuScreen`), chargement (`LoadingContext.afsrGazePlayLoadindContext`), profils (`UserProfileContext.afsrGazeplayUserProfileContext`), ainsi que le logo `Logo-AFSR.png` ;
  - les scripts `gazeplay-afsr-{windows.bat,linux.sh,macos.sh,arm.sh}` et leur inclusion dans les distributions Linux, macOS et ARM ;
  - la distribution `windowsAfsr` (`gazeplay-afsr-windows-x64`), son installeur (`installer.gradle`, `setupAfsr.iss.skel`, `afterReleaseBuild`), son entrée dans `package.gradle` et dans `release.yml` ;
  - la configuration IntelliJ `.run/GazePlay AFSR.run.xml`.
- **Conservé** : GazePlay normal, BERA (Eval) et toutes les autres options (`--user`, `--default-user`, `--game`, `--variant`, `--random-game`, `--width`/`--height`, `--replayJsonFile`, `--help`).
- **Conservé volontairement — question au mainteneur** : les thèmes de couleurs « AFSR-Green » et « AFSR-Purple » (`BuiltInUiTheme`). Ils sont proposés à tous les utilisateurs dans les réglages, et une valeur enregistrée dans `GazePlay.properties` peut les désigner : les retirer modifierait silencieusement des réglages existants. À retirer seulement sur décision explicite, avec un repli documenté vers le thème par défaut.
- **Compatibilité** :
  - une valeur `afsrGazeplay` laissée dans `argsGazeplay.txt` par une ancienne version donne GazePlay normal ;
  - un raccourci existant qui passe `--afsrgazeplay` échoue avec `Unknown option`. Les installations AFSR existantes gardent leurs propres scripts et ne sont pas touchées.
- **Défaut corrigé au passage** : `CatalogBasedGamesLocator` gardait le nom du catalogue dans un champ **statique**, passé au catalogue Eval dès que l'édition contenait `bera` et jamais remis. Dans une même JVM, tout chargement suivant restait sur le catalogue Eval. C'était sans effet en production, où chaque lancement est une JVM neuve, mais cela rendait les tests dépendants de leur ordre. Le catalogue est maintenant choisi à chaque appel.
- **Tests** :
  - `CatalogBasedGamesLocatorTest` (nouveau) : gazeplay → catalogue des jeux, bera → 2 évaluations, afsrGazeplay → catalogue des jeux ;
  - `GazePlayArgsTest` adapté (9 tests).
- **Vérifié** : compilation ; `--dry-run` de `packageApp` et des installeurs, sans aucune tâche AFSR ; suite complète **398 tests, 0 échec** (results 14, gaze 3, commons 172, games-commons 18, core 116, games 75), `smokeTest` 2/2 et SpotBugs OK.

---

### Suite : retrait de BERA et des thèmes AFSR (21/10/2026)

**Décision du mainteneur** (21/10/2026) : « tout enlever sauf GazePlay normal ; BERA et AFSR ne sont plus utilisés ». À la question posée, la réponse a été : **retirer le mode BERA, garder le code Eval**.

- **Thèmes AFSR retirés** : `AFSRGREEN`, `AFSRPURPLE` (`BuiltInUiTheme`), ainsi que `afsr-green.css` et `afsr-purple.css`.
  - **Impact sur les réglages existants** : une valeur enregistrée `builtin:AFSRGREEN` ou `builtin:AFSRPURPLE` n'est plus reconnue. `CssUtil` et l'écran de réglages appliquent alors le thème par défaut (Silver and Gold). La valeur enregistrée n'est pas réécrite tant que l'utilisateur ne choisit pas un autre thème.
  - Test : `BuiltInUiThemeTest`.
- **Mode BERA retiré** :
  - l'option `--bera` ;
  - l'écriture de l'édition `bera` ;
  - les scripts `gazeplay-bera-{windows.bat,linux.sh,macos.sh,arm.sh}` et leur inclusion dans les archives ;
  - la distribution `windowsBera` (`gazeplay-bera-windows-x64`) et son installeur (`installer.gradle`, `setupBera.iss.skel`) ;
  - les entrées de `package.gradle` et de `release.yml` ;
  - `.run/GazePlay BERA (Eval).run.xml`.
- **Lecture de l'édition neutralisée** : `GazePlayArgs.returnArgs()` ne renvoie plus que les éditions encore prises en charge (`gazeplay`). Une valeur `bera` ou `afsrGazeplay` laissée par une version précédente, y compris dans l'ancien emplacement `Documents\Gazeplay`, est lue comme `gazeplay`. Le code BERA ne peut donc plus être atteint, même par un ancien fichier d'édition.
- **Code Eval conservé, dormant**, pour une éventuelle fusion de `GazePlayLearning` :
  - les jeux `gazeplayEval` et `gazeplayEvalTest`, `EvalReport` et ses tests ;
  - le catalogue `evals-catalog.txt`, toujours généré ;
  - les branches `bera` de `core` (`ConfigurationContext.beraConfigGridPane`, `StatsContext`, `GameMenuController`, `CatalogBasedGamesLocator`) ;
  - les clés de configuration « Bera settings » de `GazePlay.properties`, qui sont un format persistant.

  **À décider plus tard** : supprimer ce code dormant, ou le réactiver lors de la fusion de `GazePlayLearning`.
- **Tests** :
  - `GazePlayArgsTest` : les éditions retirées sont lues comme `gazeplay` ;
  - `CatalogBasedGamesLocatorTest` : catalogue des jeux quel que soit le fichier d'édition ;
  - `BuiltInUiThemeTest`.
- **Vérifié** : compilation ; `--dry-run` de `packageApp`, de l'installeur et de `downloadAndExtractJREs`, sans aucune tâche BERA ni AFSR ; suite complète **401 tests, 0 échec** (results 14, gaze 3, commons 174, games-commons 18, core 117, games 75), `smokeTest` 2/2 et SpotBugs OK.

---

## 2l. Étape 12 — Journalisation des erreurs (21/10/2026)

- **Fait** : le code de production contenait 23 `e.printStackTrace()` et 17 `System.out.println`. Ils passaient par `sysout-over-slf4j`, qui redirige `System.out` et `System.err` vers le journal, mais sans message, sans niveau ni contexte.
- **Remplacés** par des appels SLF4J avec un message propre à chaque cas, en conservant l'exception :
  - `log.error` quand une fonction échoue (enregistrement vidéo, rejeu, lancement d'un jeu, lecture MIDI…) ;
  - `log.warn` pour les échecs non bloquants (ouverture d'un dossier, raccourci, image de profil, meilleurs scores, attente interrompue) ;
  - `log.debug` pour les anciennes traces de débogage (*Simon*, *Gaze Race*, *Ladder*, *Train Switches*, dialogue des variantes, import).
- `@Slf4j` est ajouté aux 5 classes qui n'avaient pas de logger. Le commentaire « TODO Auto-generated catch block » de *Piano* est retiré.
- **Laissé volontairement** : `GazeplayEval`, selon la règle d'Eval.
- **Comportement inchangé** : les traitements d'erreur restent les mêmes (aucune exception relancée en plus, aucun flux modifié). Seul le contenu du journal change : un message et un niveau au lieu d'une pile brute.
- `sysout-over-slf4j` est conservé : il capture les sorties des bibliothèques tierces (enregistreur Monte, SDK).
- **Vérifié** : compilation ; suite complète 401 tests, 0 échec ; `smokeTest` et SpotBugs OK.

### Versions et nouveaux détecteurs SpotBugs (21/10/2026)
- **Audit des versions** (Maven Central, 21/10/2026) : toutes les bibliothèques sont à leur dernière version stable, sauf deux, mises à jour :
  - **logback 1.5.38 → 1.6.5**. Il demande Java 11 et SLF4J 2.0.19, ce que le projet satisfait (Java 17, SLF4J 2.0.20). Vérifié : le journal du `smokeTest` est écrit normalement.
  - **outil SpotBugs 4.9.3 → 4.10.5** (plugin Gradle 6.5.13 inchangé). Ses nouveaux détecteurs ont signalé 7 points, tous corrigés (aucune exclusion ajoutée) :
    - **bug réel, *Biboule Jump* et *Space Game*** : le fichier des meilleurs scores (`statistics/<profil>/biboule-jump/highscores.dat`, `.../space-game/highscore.dat`) était créé dans un dossier qui n'existait qu'une fois des statistiques enregistrées pour le jeu. Avant cela, le score n'était pas enregistré (`createNewFile` échouait). Le fichier restait aussi ouvert après sa lecture. Le code, dupliqué dans les deux jeux, est extrait dans `net.gazeplay.games.HighScores`, qui crée le dossier et ferme le fichier ; **format et emplacement inchangés** (`120:340:560:`). Test : `HighScoresTest` ;
    - `ResourceFileManager` : appel de `getFileName()` sécurisé ;
    - `ForegroundSoundsUtils` : `static synchronized` remplacé par un verrou privé ;
    - `AbstractGazeDeviceManager` : la map utilisée comme verrou de la diffusion n'est plus exposée (les `@Getter`, inutilisés, sont retirés), et le champ public `gameScene` devient privé (inutilisé hors de la classe).
- **Vérifié** : suite complète **403 tests, 0 échec** (results 14, gaze 3, commons 174, games-commons 18, core 117, games 77) ; `smokeTest` 2/2 ; SpotBugs 4.10.5 vert sur tous les modules.

---

## 2m. Première exécution de la CI sur GitHub (21/10/2026)

Branche poussée sur `origin/addClaudeCode` à la demande du mainteneur. Seul `ci.yml` se déclenche sur un push : `cd.yml` ne réagit qu'à `master` et `release.yml` se lance à la main. Run 39586962314 :
- **SpotBugs** : vert.
- **Tests (JDK 17 et 21, Linux)** : **tous les tests unitaires passent**. Seul `smokeTest`, dans son cas « menu », échoue sur `MediaException: Could not create player!` pour la musique de fond.
  - **Cause** : sous Linux, JavaFX lit l'audio avec le ffmpeg du système, absent de la machine GitHub.
  - De plus, le JavaFX 17.0.20 des tests ne gère que ffmpeg 4 et 5 (`libavplugin-ffmpeg-56` à `59`, vérifié dans le jar), alors qu'`ubuntu-latest` (24.04) fournit ffmpeg 6.1.
  - **Correctif** : job de tests sur `ubuntu-22.04` (ffmpeg 4.4), avec installation de `ffmpeg`. Le test reste strict ; l'erreur n'est pas ajoutée aux erreurs tolérées.
- **package-linux** : la distribution a été construite et lancée.
  - **Erreur de ma part** : la vérification isolait le dossier utilisateur avec `HOME=...`, or Java sous Linux prend `user.home` dans la base des comptes, pas dans `$HOME`. GazePlay a donc écrit son journal dans `/home/runner/GazePlay`, le `tail` du journal attendu a échoué et `set -e` a arrêté le script. Le réglage du mode souris n'avait pas été lu non plus.
  - **Correctif** : `JAVA_TOOL_OPTIONS=-Duser.home=/tmp/gazeplay-home`, `ffmpeg` installé (le runtime livré, avec JavaFX 23, gère ffmpeg 6), et `tail` tolérant pour que le diagnostic s'affiche toujours.
- **Deuxième run (39588142673)** : `package-linux` lit désormais le bon dossier utilisateur (journal dans `/tmp/gazeplay-home`). L'application démarre, charge le catalogue et tourne 40 s, mais la musique échoue encore, comme dans `smokeTest`, alors que ffmpeg est installé. **L'hypothèse ffmpeg seule était donc incomplète.** Hypothèse retenue : la machine GitHub n'a **aucune sortie audio**, et le moteur multimédia de JavaFX sous Linux (GStreamer, sortie ALSA) ne peut pas créer de lecteur sans carte son.
  - **Correctif proposé** : sortie audio virtuelle. PulseAudio démarre avec un périphérique de sortie « null » et ALSA est routé vers PulseAudio (`libasound2-plugins`, `/etc/asound.conf`).
  - `HOME=` est retiré du lancement de la distribution (`user.home` passe par `JAVA_TOOL_OPTIONS`), afin que le client PulseAudio retrouve sa configuration.
  - Les tests restent stricts.
- **Troisième run (39589291873) : entièrement vert.** SpotBugs, tests JDK 17 et 21 sous Linux (avec `smokeTest`), construction et lancement réel de la distribution Linux sans aucune erreur dans le journal. L'hypothèse de la sortie audio est **confirmée**.
- **Constat pour les utilisateurs** : sous Linux, la musique et les sons de GazePlay demandent les bibliothèques ffmpeg du système. La distribution Linux (JavaFX 23) gère ffmpeg 4 à 7 environ (`libavplugin-ffmpeg-56` à `62`). La version sans JRE, avec le JavaFX 17 de Maven, ne gère que ffmpeg 4 et 5 : sons muets sur Ubuntu 24.04 (comportement préexistant). **Recommandation** : l'indiquer dans la documentation d'installation Linux (`sudo apt install ffmpeg`).

---

## 2n. Étape 13 — Actions GitHub et guides d'installation (21/10/2026)

- **Actions GitHub** : le run vert signalait que les actions v4 tournaient sur Node.js 20, déprécié, et que `setup-java` v4 n'est plus maintenu. Passage aux dernières versions majeures, sans changement incompatible pour notre usage (notes de version lues) :
  - `actions/checkout` v7, `actions/setup-java` v6, `actions/upload-artifact` v7, `actions/download-artifact` v8. Depuis v8, le contrôle d'empreinte des téléchargements est obligatoire, ce qui ne concerne que `cd.yml`, entre ses deux jobs ;
  - actions tierces **épinglées par SHA**, comme `free-disk-space`, car elles disposent d'un jeton d'écriture : `ncipollo/release-action` v1.21.0, `peter-evans/create-issue-from-file` v6.0.0 ;
  - `release.yml` : l'étape `setup-node` (Node.js 16, en fin de vie depuis 2023) est retirée, car rien n'utilisait Node.js.
- **Machines de CI** : `package-linux` est épinglé sur `ubuntu-24.04`, où la sortie audio virtuelle a été validée. `ubuntu-latest` passe à Ubuntu 26 à partir du 19/10/2026. Les tests restent sur `ubuntu-22.04` (ffmpeg 4.4 pour JavaFX 17).
- **Guides d'installation pour les développeurs** (`docs/utilisateur/INSTALLATION-EN.md`, `docs/utilisateur/INSTALLATION-FR.md`) : ils imposaient IntelliJ **Ultimate**, à cause de Spring, et s'appuyaient sur la configuration de lancement créée automatiquement par Spring. Désormais :
  - IntelliJ Community suffit ;
  - Gradle est utilisé pour le build et les tests ;
  - le lancement passe par la configuration partagée **GazePlay** (`.run/`), avec un lien vers `docs/developpeur/INTELLIJ.md` ;
  - la mention « azul-11 » est corrigée en « azul-17 ».
- **Pages d'installation du site** (`docs/_pages/installation.md`, version française) : note sur ffmpeg, nécessaire au son sous Linux. **Non fait, à signaler** : ces pages pointent encore vers l'installeur 1.7.2.
- **Vérifié** : la CI s'exécutera au prochain push.

---

## 2o. Étape 14 — Bilan complet : code mort et versions (21/10/2026)

Demande du mainteneur : vérifier que tout l'inutilisé est retiré et que toutes les dépendances sont à leur dernière version. Le code Eval est laissé de côté (« j'y reviendrai plus tard »).

### Versions (Maven Central, Gradle Plugin Portal, Azul ; vérifiées le 21/10/2026)
- **À jour** : toutes les bibliothèques du catalogue, les 6 plugins, Gradle 9.8.2, Zulu 21.0.12.1 FX, Lombok, JaCoCo, SpotBugs 4.10.5.
- **Mis à jour** :
  - **JavaFX 17.0.20 → 17.0.21** (API de compilation et des tests). Le commentaire du catalogue, devenu faux (« Same JavaFX as the bundled runtimes »), est corrigé ;
  - **PMD 7.24.0 → 7.28.0**. La version n'était pas déclarée : c'était celle par défaut de Gradle. Elle est maintenant fixée (`pmd` dans le catalogue, `gradle/pmd.gradle`).
- **Exceptions justifiées** :
  - Monocle reste en 17.0.10, car la 21.0.2 exige Java 21 pour exécuter les tests ;
  - JavaFX reste en 17.x à la compilation (version la plus ancienne prise en charge, voir 2g) ;
  - les dépendances transitives anciennes (`joda-time` 2.10.2 et `commons-collections` 3.2.2, apportées par `everit-json-schema`) ne sont pas forcées.

### Dépendances inutilisées
- Chaque dépendance déclarée a été vérifiée module par module (imports et noms complets). Le catalogue n'a plus aucune entrée inutilisée (contrôle automatique).
- **Retirées** : `rxtx` et le module qui l'utilisait (voir ci-dessous).
- **Justifiées** : `commons-io` dans `core` (utilisé par son nom complet). Les ponts `log4j-over-slf4j` (Log4j 1.2 appelé par `video-recorder-core`) et `jcl-over-slf4j` (Commons Logging appelé par `commons-validator` et `commons-digester`, via `everit-json-schema`) ont été vérifiés dans le bytecode des jars livrés.

### Code mort retiré (vérifié : aucune référence, ni par réflexion, ni dans les données, ni dans `side-projects` pour les 8 premières)
- 8 classes jamais référencées :
  - `ColorBands`, `DllUtils`, `EagerImageLibrary`, `ConvexHullProps` (commons) ;
  - `IntStringListVariantGenerator`, `StackPaneButton` (games-commons) ;
  - `ProgressiveColorPicker`, `MouseArrowsV1` (games).
- `ImageDirectoryLocator` et son test : la classe ne servait qu'à ce test.
- **Module `gazeplay-side-projects` (décision du mainteneur)** : expériences non livrées (Arduino « windmill », simulateur d'éclairs, TestGaze). Avec lui disparaissent :
  - `SecondScreen`, `SecondScreenFactory` et `Lighting` de `commons.gaze` (écran secondaire « éclairé » par le regard) et leurs tests ;
  - la dépendance RXTX ;
  - l'exclusion PMD.

  La fonction « double écran » de GazePlay (`CurrentScreenSupplier`) n'est pas concernée.
- Dossiers et fichiers morts :
  - `gazeplay-api/` (un `MavenWrapperDownloader.java` orphelin) ;
  - `old-website/` (24 Mo, aucune référence, dernière modification en 2019 ; le site est dans `docs/`) ;
  - `lib/RXTXcomm.jar` ;
  - `GazePlay.properties` (2019, chemin `/Users/admin`) et `argsGazeplay.txt` à la racine, fichiers d'exécution commités par erreur. Le `.gitignore` les exclut désormais, avec `gazeplay.log`.
- Ressources : `data/gazeMediaPlayer` (icônes d'un jeu retiré) et 4 vignettes orphelines (`gazeMedia.png`, `gazePlay.jpg`, `videogrid.png`, `youtube.png`). Environ 1,4 Mo. Le site charge ses vignettes depuis `master` : il n'est pas affecté.
- PMD : les exclusions de modules supprimés (`melordi`, `picto-pick`, `side-projects`, `org/tc33`) sont retirées du jeu de règles.

### Contrôles sans résultat (rien à retirer)
- PMD 7.28.0 sur tous les modules : **aucun** membre privé, variable ou import inutilisé (`Unused*`, `UnnecessaryImport`).
- Tous les dossiers de `data/` et sous-dossiers de `data/common` sont référencés. Le `data/common/default` de `games` (images sans fond du labyrinthe) n'est pas un doublon de celui de `core`.
- Toutes les ressources de test sont utilisées. Tous les scripts de `gradle/` sont appliqués.

### Non vérifié, signalé
- **Méthodes publiques inutilisées** : non recherchées (pas d'outil fiable sans analyse globale ; JavaFX et Lombok créent des appels implicites).
- **Clés de traduction inutilisées** (`multilinguism.csv`, fichiers des jeux) : non retirées. Une partie des clés est construite dynamiquement (noms de jeux, catégories, variantes), donc un contrôle par recherche textuelle donnerait des faux positifs.
- **Site** (`docs/_pages/games.md`) : il présente 3 jeux qui n'existent plus dans le code (*VideoPlayer with Feedback*, *Media Player*, *Video Grid*) et pointe vers l'installeur 1.7.2.
- Code Eval : laissé de côté, à la demande du mainteneur.

### Vérifié
Suite complète **395 tests, 0 échec** (8 tests de moins : ceux des classes supprimées) ; `smokeTest` 2/2 ; SpotBugs vert ; `--dry-run` de `packageApp` et de l'installeur OK ; JavaFX 17.0.21 et PMD 7.28.0 effectivement résolus. **Action côté IntelliJ** : recharger le projet Gradle (module `side-projects` retiré).

---

## 2p. Étape 15 — Tester ce qui est livré, sur Windows, macOS et Linux (21/10/2026)

**Constat** : les tests compilent et tournent avec JavaFX 17.0.21, alors que les utilisateurs reçoivent JavaFX 23.0.8 (embarqué dans Zulu 21). Seule la distribution Linux était lancée en CI, et seulement jusqu'au menu.
- La suite unitaire ne peut pas tourner telle quelle sur JavaFX 23 : Monocle 17, qui l'affiche sans fenêtre, dépend des classes internes de JavaFX 17.
- La vérification fidèle consiste donc à **lancer les vraies distributions avec leur runtime embarqué**.

**Fait** :
- `.github/scripts/launch-distribution.sh` (Linux, macOS) et `.github/scripts/launch-distribution.ps1` (Windows) démarrent une distribution comme le ferait un utilisateur :
  - avec son script de lancement, depuis un autre dossier, sans terminal ;
  - avec un dossier utilisateur isolé (`JAVA_TOOL_OPTIONS=-Duser.home=...`) et en mode souris.
  
  Au bout de 40 s, ils vérifient que la JVM tourne encore, que le catalogue des jeux est chargé et qu'aucune exception ni erreur n'a été journalisée (seules les absences de fichiers attendues au premier lancement sont tolérées).
- `ci.yml` :
  - `package-linux` utilise le script et lance **le menu puis un jeu** (`--game WhereIsTheShape`) ;
  - **nouveau `package-windows`** (`windows-latest`) : construit `windowsDistZip` (Zulu 21 FX win_x64), l'extrait, lance le menu puis un jeu ;
  - **nouveau `package-macos`** (`macos-latest`, Apple Silicon) : construit `macosAarch64DistTar` et fait les mêmes deux lancements.
- **Vérifié en local sous Windows 11** (vraie archive `windowsDistZip`, runtime embarqué) :
  - menu : en marche après 30 s, sans erreur ;
  - jeu direct : idem, code 0, aucune JVM restante ;
  - **contrôle négatif** : un jeu inexistant (`--game JeuInexistant`) fait bien échouer le contrôle (« GazePlay stopped », code 1).
  - Piège corrigé au passage : le script se termine explicitement par `exit 0`, sinon `$LASTEXITCODE` resterait vide et le workflow verrait un échec.
- **CI (run 39611734902, commit `09ed215af`) : entièrement verte dès le premier essai.** Les 6 lancements sont confirmés dans les journaux (« GazePlay was running without error after 40 s ») : menu et jeu sur **Windows x64, Linux x64 et macOS Apple Silicon**, avec le runtime embarqué. Les machines Windows et macOS n'ont demandé aucune configuration d'affichage ni d'audio.
- **Non vérifié** : la distribution macOS Intel (pas de machine x64 dans la CI) et ARM Linux (pas de machine ARM Linux).

---

## 2q. Étape 16 — Java 21 et JavaFX 21 à la compilation (21/10/2026)

**Décision du mainteneur** (21/10/2026) : passer en Java 21.
- **Pourquoi Java 17 restait** : uniquement `options.release = 17`, pour que la distribution sans JRE tourne sur un Java 17 installé. Toutes les distributions embarquent déjà Java 21 depuis l'étape 10. Avec lui restaient JavaFX 17 (version la plus ancienne prise en charge), Monocle 17 (Monocle 21 exige Java 21) et JDK 17 dans la CI.
- **Pourquoi maintenant** :
  - le support public gratuit de JavaFX 17 par Gluon se termine en octobre 2026 ;
  - l'écart entre les tests (JavaFX 17) et ce qui est livré (JavaFX 23) diminue ;
  - le langage Java 21 devient disponible.

**Fait** :
- `options.release = 21`. Avec un JDK plus ancien, le build s'arrête aussitôt sur un message explicite (« GazePlay needs a JDK 21 or newer to build... ») au lieu de `invalid target release: 21`. Vérifié avec le JDK 17 local.
- **JavaFX 17.0.21 → 21.0.13** (dernière 21.x) et **Monocle 17.0.10 → 21.0.2**.
- **CI** :
  - JDK 21 dans tous les jobs (`ci.yml`, `cd.yml`, `release.yml`) ;
  - matrice de tests **21 et 25**, pour anticiper la LTS suivante ;
  - le job de tests revient sur **Ubuntu 24.04**, car JavaFX 21.0.13 gère ffmpeg 6 (`libavplugin-ffmpeg-60`, vérifié dans le jar). Il est épinglé comme `package-linux`.
- **Documentation** : `docs/developpeur/BUILD.md`, `docs/developpeur/INTELLIJ.md`, `docs/utilisateur/INSTALLATION-EN.md` et `docs/utilisateur/INSTALLATION-FR.md` (azul-21), notes de version, `gradle/jre.gradle`.
- **Impact pour les utilisateurs** : la distribution sans JRE exige désormais **Java 21 et JavaFX 21 ou plus récents**. Les distributions avec runtime ne changent pas (Java 21 embarqué).
- **Impact pour les développeurs** : IntelliJ doit utiliser un JDK 21, à la fois comme SDK du projet et comme Gradle JVM (`azul-21.0.7` est déjà installé sur le poste du mainteneur).
- **Vérifié en local** (JDK Zulu 21.0.7) : compilation sans erreur ; suite complète **395 tests, 0 échec** ; `smokeTest` 2/2 ; SpotBugs vert.
- **CI (run 39613700879)** : entièrement verte, y compris les tests sous **JDK 25** (avec un bytecode 21) et les 6 lancements de distributions.

---

## 2r. Étape 17 — Java 25 : runtimes livrés, bytecode et CI (21/10/2026)

**Décision du mainteneur** (21/10/2026) : passer à Java/JDK 25, et rester sur Gradle 9.8.2, la dernière version publiée (Gradle 10 n'est pas sorti).

**Fait** :
- **Runtimes livrés** : Zulu **25.0.4.1** FX (LTS, support jusqu'en 2033) pour Windows x64, Linux x64, Linux aarch64, macOS x64 et macOS aarch64. Les 5 sommes SHA-256 viennent d'Azul (`gradle/jre.gradle`). Ils embarquent **JavaFX 25.0.4**.
  - **Vérifié** : les 5 archives ont été téléchargées et vérifiées par `downloadAndExtractJREs` ; `JAVA_VERSION="25.0.4.1"` et `javafx.version=25.0.4` dans chacune. La disposition macOS (`Contents/Home`) est prise en charge par la correction de l'étape 10.
- **Bytecode** : `options.release = 25` (class version 69, vérifiée). Le message explicite demande un JDK 25 si Gradle tourne sur un JDK plus ancien.
- **API JavaFX de compilation et des tests : reste en 21.0.13.** Il n'existe pas de Monocle 25 (la 21.0.2 est la plus récente), et les tests sans fenêtre en dépendent. JavaFX 21 tourne sous Java 25 : c'est vérifié par la suite complète. Les utilisateurs reçoivent JavaFX 25.0.4.
- **CI** : JDK 25 dans tous les jobs ; matrice de tests **25 et 26** (Java 26 est la dernière version publiée, pour voir venir les changements).
- **Bugs révélés par Java 25 et corrigés.** Depuis JDK 25, `new File("")` désigne le dossier courant et `exists()` renvoie vrai :
  - **écran des profils** : un profil sans image (valeur vide) faisait échouer l'écran, avec `AccessDeniedException` en ouvrant le dossier courant comme une image, sous Windows. 10 tests de `UserProfileContextTest` échouaient. Correction : valeur vide ignorée, `isFile()` ;
  - **musique** : un dossier de musique vide (par exemple un ancien réglage `MUSIC_FOLDER=`) aurait fait **parcourir récursivement tout le dossier courant**. Correction : valeur vide ignorée ;
  - **feuille de style personnalisée** (`CssUtil`) : une valeur vide aurait été prise pour un fichier existant. Correction : valeur vide ignorée, `isFile()` ;
  - tests de non-régression : `UserProfileContextTest.shouldGetDefaultProfilePictureForAnEmptyValueOrAFolder` et `BackgroundMusicManagerTest.shouldIgnoreAnEmptyAudioFolder`.
  - **Leçon** : sous Linux, ouvrir un dossier en lecture ne lève pas d'exception. Le bug n'apparaissait que sous Windows, d'où l'intérêt des tests locaux sous Windows en plus de la CI Linux.
- **Vérifié en local** (JDK Zulu 25.0.4.1, Windows 11) :
  - suite complète **397 tests, 0 échec** ; `smokeTest` 2/2 ; SpotBugs 4.10.5 vert sur le bytecode 25 ;
  - `windowsDistZip` avec le runtime Zulu 25 FX : lancement réel du menu puis d'un jeu avec le script de la CI, sans erreur.
- **Impact** :
  - utilisateurs : la version sans JRE exige **Java 25** (et JavaFX 21 ou plus) ;
  - développeurs : IntelliJ doit utiliser un **JDK 25**, à la fois comme SDK et comme Gradle JVM.
- **Non vérifié avant le push** : les tests sous JDK 26, et les distributions Linux et macOS avec Java 25. La CI le dira.

---

## 2s. Étape 18 — État statique modifiable : étapes 1 à 5 (21/10/2026)

Recommandation validée par le mainteneur : avancer par petites étapes. Étapes 1 à 3 faites ici ; `ActiveConfigurationContext` (étape 4) et les sons (étape 5) restent à faire.

**Inventaire** : 11 champs statiques modifiables, plus les singletons `ActiveConfigurationContext` (37 fichiers), `BackgroundMusicManager` (7) et `ForegroundSoundsUtils`.

**Étape 1 — valeurs changées pendant une partie : champs d'instance**
- `Memory.minHeight` : statique, passé à 10 par une partie de plus de 2 lignes et **conservé pour les parties suivantes** de la même JVM. C'est maintenant un champ d'instance, recalculé par partie.
- `TrainSwitches.DELAY_BETWEEN_TRAINS` : écrit comme une constante, mais **modifié** par le réglage de vitesse. Il devient le champ d'instance `delayBetweenTrains`.
- En production, une JVM par partie limitait l'effet de ces deux champs. Il apparaissait surtout dans les tests ou en rejouant.

**Code mort retiré**
- `IntStringGameVariant.positions` et `contrastStyles` : tableaux **publics et modifiables**, jamais utilisés (réserves « pour plus tard »).
- `GazePlayLauncher.doStartBootstrapThread` : public, jamais lu.

**Étape 2 — crochets de test sans utilisateur**
- `GameContext.runAsynchronousStatsPersist` : rien ne le modifiait, il valait donc toujours `false`. Les 3 copies du bloc d'enregistrement des résultats, avec leur branche asynchrone jamais exécutée, sont remplacées par une méthode privée `saveStats(Stats)` qui fait exactement ce qui s'exécutait (enregistrement direct avant l'écran de statistiques). **Comportement inchangé.**

**Étape 3 — statiques imposés, documentés**
- `GazePlayFxApp.compositionRoot` / `applicationOptions` : JavaFX crée lui-même l'`Application` (`Application.launch`), qui ne peut donc recevoir ses composants par un constructeur. C'est commenté dans le code.
- `Stats.configMenuOpen` : **conservé statique, avec un commentaire**. Le menu de réglages appartient à l'écran de jeu, construit avant que les jeux créent leurs `Stats`. En faire un champ d'instance obligerait à modifier le contrat des 73 launchers. Avec une partie par JVM, c'est l'état de l'écran de jeu du processus : pas de risque réel.

**Vérifié** (JDK 25) : compilation ; suite complète **397 tests, 0 échec** ; `smokeTest` 2/2 ; SpotBugs vert.

### Étapes 4 et 5 (21/10/2026, faites à la demande du mainteneur)

**Constat de conception, qui a changé le plan.** `ActiveConfigurationContext` change d'objet à chaque changement de profil (`switchToUser`). Transmettre un objet `Configuration` par les constructeurs des écrans, comme je l'avais proposé, serait **une erreur** : un écran créé avant le changement de profil lirait l'ancien profil. Le bon point d'accès est celui qui relit la configuration à chaque appel : `IGameContext.getConfiguration()`. Les jeux l'utilisaient déjà à 226 endroits.

**Étape 4 — fait** :
- **Plus aucun jeu (hors Eval) n'appelle le singleton de configuration.** `Piano` et `Simon`, les deux derniers, passent par `gameContext.getConfiguration()`.
- `GameContext` utilise sa propre méthode `getConfiguration()` au lieu du singleton (raccourci « quitter », panneau de contrôle). La méthode est documentée : elle relit le profil actif à chaque appel.
- Code Eval (`GazeplayEval`, `IGameVariant.toGameVariant` pour les variantes Eval) : non touché, à la demande du mainteneur.

**Étape 5 — fait** :
- Nouvelle méthode du contrat des jeux, `IGameContext.pauseBackgroundMusic()`, implémentée par `GameContext`. *Sounds of Life* et *Where is it* l'utilisent au lieu d'appeler directement `BackgroundMusicManager`. **Plus aucun jeu (hors Eval) n'utilise les singletons de musique ni de configuration.**
- C'est un ajout au contrat, sans effet sur les jeux existants. Test : `GameContextTest.shouldPauseTheBackgroundMusicForTheGames`.

**Décision du mainteneur (21/10/2026) : le chantier des singletons s'arrête ici.** Raisons :
- Les singletons restants (`ActiveConfigurationContext` dans `core` et `commons`, `BackgroundMusicManager`, `ForegroundSoundsUtils`) sont de **vrais services propres au processus** : le profil actif de la session, une seule musique de fond et une seule sortie de sons ponctuels par JVM, avec une partie par JVM.
- Ils ont déjà un point d'injection pour les tests (`setInstance`), utilisé par les tests existants.
- Les supprimer demanderait de faire passer un fournisseur de configuration (`Supplier<Configuration>`) par une trentaine de classes et leurs tests, ainsi que par le contrat de `Stats`, que les 73 jeux construisent eux-mêmes. Le gain réel serait faible au regard du risque.
- **Ce qui a été obtenu** : les jeux ne dépendent plus que de leur contexte (`IGameContext`). C'était l'objectif utile, car c'est le contrat que les nouveaux jeux suivent.

**Vérifié** (JDK 25) : compilation ; suite complète **398 tests, 0 échec** ; `smokeTest` 2/2 ; SpotBugs vert.

## 2t. Vérification matérielle : Tobii Eye Tracker 5 (21/10/2026)

Le laboratoire utilise désormais l'**Eye Tracker 5** (et plus le 4C). Essai sous Windows 11 x64, avec Tobii Experience 4.153.0.22216 installé. Le programme de test est hors dépôt (`%TEMP%\gptobii\probe\TobiiProbe.java` et `TobiiRange.java`). Il appelle `Tobii.gazePosition()` toutes les 10 ms sous JDK 25, avec le wrapper livré `TobiiStreamEngineForJava:5.0` (Stream Engine 2.0.2 embarqué).

- **Fait** : Windows détecte l'appareil (USB VID_2104 & PID_0313).
- **Fait** : avant le calibrage dans Tobii Experience, l'initialisation réussit (code 0) mais aucune position n'est reçue.
- **Fait** : une fois l'appareil calibré (la bulle de Tobii Experience suit les yeux), **2 789 positions réelles sur 2 791 appels en 30 s**.
- **Fait** : un second essai de 15 s donne 1 359 positions dans l'écran, 18 valeurs à `-1` et 2 au centre (0,5 ; 0,5).
- **Fait** : remplacer la DLL par le Stream Engine 4.25 de Tobii fait échouer l'initialisation (code -2, interface binaire incompatible). **Il faut garder la DLL embarquée.**
- **Hypothèse** : les valeurs `-1` (environ 1,3 % des appels) sont des positions invalides (clignement, regard perdu), transmises sans test de validité par le JNI.
- **Risque** : ces points `-1` hors écran peuvent entrer dans les statistiques (heatmap, fixations). C'est à vérifier.
- **Non testé** : une partie complète de GazePlay en mode Tobii, les résultats enregistrés avec l'Eye Tracker 5, et Linux.

**À reprendre** (proposé au mainteneur, aucune décision prise) :
1. Lancer GazePlay en mode Tobii avec un `user.home` isolé. Le mainteneur joue une partie et confirme le suivi, puis on contrôle les résultats.
2. Tracer le chemin des `-1` jusqu'à `Stats` et proposer de les filtrer, avec un test et l'impact sur le format.
3. Remplacer « 4C » par « Eye Tracker 5 » dans `CLAUDE.md` et les guides d'installation.

État Git à la pause : dernier commit poussé `52983f0ee` (CI verte, 6 jobs). **Ce paragraphe n'est pas commité.**

**22/10/2026** : le mainteneur a joué une partie avec l'Eye Tracker 5 depuis IntelliJ, et le regard est suivi sans souci. Les résultats ont été contrôlés (section 2v). Le point 2 est sans objet, car `Stats` n'enregistre jamais les `-1`. Le point 3 est fait dans `CLAUDE.md` et les notes de version.

## 2u. Étape 19 — JDK 25 côté développeur et avertissements de Java 25 au lancement (22/10/2026)

**JDK 25 de développement.** Zulu 25.0.4.1, installé dans `~/.jdks/azul-25.0.4` après vérification de sa somme SHA-256. Le mainteneur a réglé Gradle JVM, le SDK et le niveau de langage 25. Compilation complète et suite au vert. `docs/developpeur/INTELLIJ.md` décrit maintenant l'installation du JDK (depuis IntelliJ, ou manuellement avec la somme de contrôle), la différence entre Gradle JVM et SDK, le piège de `JAVA_HOME` en ligne de commande, et les vérifications à faire. `README`, `README(FR)`, `CONTRIBUTING` et `CONTRIBUER` annonçaient Java 17, Java 11 et Gradle 8 : ils sont corrigés.

**Avertissements au lancement depuis IntelliJ (signalés par le mainteneur), et leurs causes :**

| Message | Cause | Correction |
|---|---|---|
| `A restricted method in java.lang.System has been called` (`NativeLibLoader`) | Java 25 signale le chargement de bibliothèques natives (JavaFX, Tobii) sans autorisation, et le refusera dans une version future | Option `--enable-native-access`, voir ci-dessous |
| `sun.misc.Unsafe::objectFieldOffset … AbstractFuture` (`lib/EyeTribeJavaFx.jar`) | **Fait** : ce jar est le « fat jar » de la démo EyeTribe. Il embarque **Guava 19.0 (2015) non relocalisé**, ControlsFX et des annotations. Ce Guava masquait sur le classpath le Guava 33.7.2 de GazePlay (55 imports) : un risque d'erreurs `NoSuchMethodError`, pas seulement un avertissement | Seul le SDK client (`com/theeyetribe/clientsdk`, 3 imports dans GazePlay, sans Guava, avec Gson) est extrait au build (`gazeplay-gaze/build.gradle`, tâche `eyeTribeClientSdkJar`). Le jar d'origine n'est pas modifié |
| `sun.misc.Unsafe::allocateMemory … com.sun.marlin.OffHeapArray` | Apparu une fois Guava 19 retiré, car Java ne signale que le premier appel. Il vient du moteur de rendu de **JavaFX 21**, utilisé depuis les sources ; les distributions livrent JavaFX 25, qui ne s'en sert plus | `--sun-misc-unsafe-memory-access=allow` |
| `Unsupported JavaFX configuration: classes were loaded from 'unnamed module'` | JavaFX est chargé depuis le classpath : cela n'arrive qu'en développement | Aucune : sans conséquence, documenté dans `docs/developpeur/INTELLIJ.md` |

**Constat associé, corrigé** : la JVM de chaque jeu (`GameMenuController.createBuilder`) ne recevait **aucune** des options des scripts, y compris `--add-exports=javafx.base/com.sun.javafx.collections`. Cette option ne servait qu'à `PropertiesStringSetProperty` (jeux favoris, catégories masquées), qui utilisait la classe interne `ObservableSetWrapper`. Elle utilise maintenant l'API publique équivalente, `FXCollections.observableSet`. L'option `--add-exports` est donc retirée partout.

**Options de la JVM, au même endroit** : `GazePlayLauncher.jvmOptions()`, données à la JVM de chaque jeu. Le module JavaFX n'est nommé que s'il fait partie du runtime : nommer un module absent provoque lui-même un avertissement (`Unknown module`).
- Scripts des 4 distributions : `--enable-native-access=javafx.graphics,javafx.media,ALL-UNNAMED --sun-misc-unsafe-memory-access=allow`.
- Configurations IntelliJ (`.run/`), `./gradlew run`, tests et `smokeTest` : `--enable-native-access=ALL-UNNAMED --sun-misc-unsafe-memory-access=allow`.
- **Risque** : la distribution sans JRE, lancée avec un Java sans JavaFX intégré, affichera `Unknown module: javafx.graphics` (sans conséquence).

**Formats** : aucun changement. Le test `ApplicationConfigBackedStringSetPropertyTest` caractérise le format persistant des favoris et des catégories masquées : éléments séparés par des virgules, dans l'ordre d'ajout.

**Vérifié** (Windows 11, JDK 25) :
- suite complète : **403 tests, 0 échec**, dont 5 nouveaux ;
- `smokeTest` 2/2, sans aucun avertissement de la JVM dans ses journaux, sauf « Unsupported JavaFX configuration » ;
- SpotBugs vert. Le message « missing IGazeListener » existait déjà avec l'ancien jar (vérifié) ;
- **vraie distribution Windows** (`windowsDistZip`, runtime Zulu 25 FX, `user.home` isolé), menu et jeu direct : **aucun avertissement**, 75 jeux trouvés, Tobii initialisé (code 0, Eye Tracker 5 branché) ;
- `jvmOptions()` donne les modules JavaFX dans le runtime de la distribution, et `ALL-UNNAMED` seul dans le JDK sans JavaFX.

**Non vérifié** : Linux, macOS et ARM, en dehors de ce que fera la CI ; un jeu lancé depuis le menu de la distribution par un clic réel.

**Constat annexe** : les distributions livrent aussi les jars JavaFX 21 (`lib/javafx-*-21.0.13-win.jar`). Ils sont inutilisés, puisque les modules JavaFX 25 du runtime ont la priorité. **Retirés à l'étape 21 (section 2x).**

## 2v. Étape 20 — Contrôle d'une partie avec l'Eye Tracker 5, puis format de résultats v3 : instant de lecture du regard (22/10/2026)

### Contrôle des résultats d'une vraie partie

Partie *Creampie* jouée par le mainteneur avec l'Eye Tracker 5, depuis IntelliJ, le 22/10/2026 à 10 h 52. Les fichiers de `~/GazePlay/statistics/creampie/2026-10-22/` ont été lus sans être modifiés, avec un script hors dépôt.

| Contrôle | Résultat (**fait**) |
|---|---|
| Fichiers | Format v2 complet : `replayData.json`, `heatmap.csv`, `heatmapGaze.csv`, `heatmapMouse.csv`, 3 `metrics*.png`, capture d'écran, `info-game.csv` |
| Points de regard | 1 636 points en 17,1 s, soit 95,6 par seconde (interrogation toutes les 10 ms) ; 140 points de souris |
| Positions | Toutes dans l'écran (X 0,07–0,92, Y 0,08–0,90) ; aucune à (0,5 ; 0,5), donc pas de regard fantôme (R9) |
| Temps | Jamais décroissant : R5 est bien corrigé |
| Heatmaps | Regard (498 980) + souris (42 700) = mixte (541 680) : R1 est bien corrigé |
| Fixations | 16 pour la souris, 113 pour le regard ; `x` et `y` dans le bon ordre (R11) |
| `metricsGaze.png` | Regard concentré sur la cible (hibou), puis parcours vers la main et la roue des réglages : cohérent avec la capture d'écran |
| `info-game.csv` | Heure 10:52:46 (R3 corrigé) ; durée totale 17 694 ms = `stopTime` − `startTime` ; les 3 tirs (2 205 + 3 625 + 2 169) font 7 999 ms |

- **Fait (lecture du code)** : les positions `-1` de l'Eye Tracker 5 (regard perdu) ne sont jamais enregistrées. Le filtre de `Stats` ignore tout point de regard dont une coordonnée n'est pas strictement positive (`getX > 0 && getY > 0`). Le filtrage proposé en 2t est donc inutile pour les résultats.
- **Fait** : 1 146 points sur 1 636 répètent la position précédente, soit environ 490 positions différentes, à peu près 29 par seconde. **Hypothèse** : l'Eye Tracker 5 fournit environ 30 positions par seconde, que l'interrogation à 100 Hz répète (R6, déjà connu). La heatmap pèse donc le temps passé à chaque endroit, pas le nombre de mesures de l'appareil.
- **Fait** : « Nb Goals » vaut 4 alors que 3 cibles sont atteintes. Pour les jeux de tir, la colonne donne le nombre de cibles à atteindre (`ShootGamesStats`). Ce comportement est ancien, sans lien avec le Tobii, et n'est pas modifié, car ce serait un changement de format de `info-game.csv`.
- **Fait, corrigé ci-dessous** : 74 points de regard ont le même `time` que le précédent, dont 59 avec la même position, et le plus grand écart atteint 250 ms.

### Cause et correction : format v3

**Cause (fait, lecture du code)** :
- L'instant de lecture de chaque point est pris sur le thread d'interrogation (`GazeSample.time`), mais il ne parvenait pas à `Stats`.
- `Stats` datait chaque point au moment de son traitement sur le thread JavaFX (`clock`).
- Quand ce thread était occupé, les points en attente étaient traités ensemble : même `time`, et un `time` plus tardif que leur vraie lecture.

**Correction** (décision du mainteneur : « fais-le si tu penses que c'est mieux, et si besoin modifie le format ») :
- `GazeEvent` reçoit un nouveau champ `sampleTime`, l'instant de lecture du point, transmis par `AbstractGazeDeviceManager`. Le champ `time`, instant d'entrée sur un nœud utilisé par les jeux pour la durée de fixation, **ne change pas**.
- `Stats` date les points de regard à `sampleTime`, aussi bien dans `coordinatesAndTimeStamp` que dans le `timeGaze` de la séquence de fixations du regard, donc dans ses durées. Sans `sampleTime`, par exemple pour un événement créé par un test, l'ancienne horloge sert toujours.
- Un point lu avant le début de la manche, et encore en attente à ce moment, n'est pas enregistré dans la nouvelle manche.
- Les points de souris ne changent pas : JavaFX ne donne pas l'instant des mouvements de souris.
- `ReplayDataFormat.CURRENT_VERSION = 3`, et la différence est documentée dans la classe.

**Impact sur les données** :
- Les fichiers v1 et v2 déjà produits ne sont **ni réécrits ni modifiés**, et ils se relisent comme avant. La structure du JSON est identique en v3 ; seul le sens du temps des points de regard change.
- Pour une même source, `time` reste croissant. En revanche, dans le tableau, un point souris peut précéder de quelques millisecondes un point de regard un peu plus ancien. **Les scripts d'analyse doivent trier ou séparer par `event`** avant de calculer des écarts de temps. Le rejeu calcule déjà ses délais séparément pour chaque source.
- Les fichiers v2 ne permettent pas de retrouver l'instant de lecture, puisqu'il n'y était pas enregistré. Leurs points de même `time` restent interprétables comme des lectures successives espacées d'environ 10 ms.
- Les heatmaps, le nombre de points et les positions ne changent pas.

**Tests ajoutés** :
- `StatsRecordingCharacterizationTest.shouldRecordTheGazeSamplesAtTheirAcquisitionTime` ;
- `StatsRecordingCharacterizationTest.shouldIgnoreTheGazeSamplesAcquiredBeforeTheRound` ;
- `GazeDispatchCharacterizationTest.shouldGiveTheAcquisitionTimeOfTheSampleToTheEvents` ;
- `ReplayDataFormatTest.shouldReadTheCoordinatesOfVersions2And3TheSameWay` ;
- `ReplayDataWriterTest` et `StatsTest` attendent maintenant `formatVersion` 3.

**Vérifié** (Windows 11, JDK 25 ; tests lancés avec `JAVA_HOME` sur le JDK 25, car le `java` du PATH du terminal est un Zulu 17) :
- suite complète : **407 tests, 0 échec, 0 erreur, 0 test ignoré** ;
- `smokeTest` 2/2 ;
- SpotBugs vert. Les classes manquantes EyeTribe et monte étaient déjà signalées avant.

**Vérifié ensuite sur une vraie partie (22/10/2026, 14 h 23, Tarte à la crème, Eye Tracker 5, lancée depuis IntelliJ)** :
- `formatVersion` 3 ;
- 1 462 points de regard sur 16,1 s, soit 90,8 Hz ; **aucun point au même `time` que le précédent** (74 sur la partie précédente en v2) ; écarts de 10 à 12 ms pour 1 453 des 1 461 intervalles, au plus 137 ms ;
- `time` jamais décroissant, ni pour le regard ni pour la souris (136 points) ; aucun point hors de l'écran ni au centre ;
- séquences de fixations : 91 pour le regard (de 8 à 16 092 ms, exactement l'étendue des points de regard) et 15 pour la souris, sans chevauchement ni retour en arrière ;
- heatmaps : `heatmap.csv` = `heatmapGaze.csv` + `heatmapMouse.csv`, avec le même poids par point pour les deux sources ; `metricsGaze.png` cohérent ;
- 1 030 points de regard répètent la position précédente : c'est R6, qui reste attendu.

---

## 2w. Avertissements CSS au retour au menu : interface modifiée hors du thread JavaFX (22/10/2026)

**Constat (fait)** : pendant la partie ci-dessus, la console a affiché deux avertissements de JavaFX :
- `ClassCastException: String cannot be cast to Color` pour `-fx-background-color` de `.menu-bar` ;
- `Could not resolve '-fx-text-base-color'` pour `.menu-button`.

Les deux venaient de la feuille `modena` de JavaFX.

**Cause (fait, lecture du code ; heure concordante)** :
- `GameMenuController.runProcessDisplayLoadAndWaitForNewJVMDisplayed` attend 6 s dans un thread ordinaire après le lancement du jeu.
- Ce thread arrête ensuite l'animation de chargement, change le curseur et appelle `onReturnToMenu()`, qui reconstruit le menu (barre de menu, boutons de menu) et le place dans la scène. Tout cela se fait **hors du thread JavaFX**, en concurrence avec le calcul du CSS par JavaFX.
- L'avertissement est daté de 14:23:22, pendant la partie (commencée à 14:23:18 d'après `gameStartedTime`). C'est environ 6 s après le clic sur le jeu, compte tenu des quelques secondes de démarrage de sa JVM : cela correspond à ce retour au menu (hypothèse forte : l'heure exacte du clic n'est pas enregistrée).
- Le défaut est ancien (l'audit le notait : « le menu attend 6 s dans un thread hors FX ») et ne touche ni le jeu ni ses résultats, puisque le jeu tourne dans sa propre JVM.

**Correction** : ces trois appels passent par `Platform.runLater`. Le délai de 6 s et le reste du comportement ne changent pas.

**Vérifié** :
- tests de `gazeplay-core` verts (JDK 25) ;
- dans l'application réelle (22/10/2026, Windows 11, lancée depuis IntelliJ, par le mainteneur) : Tarte à la crème relancée depuis le menu, **plus aucun avertissement CSS**. Une condition de concurrence ne se manifeste pas à chaque lancement : ce constat porte sur un seul essai.

---

## 2x. Étape 21 — Distributions : plus de seconde copie de JavaFX (22/10/2026)

**Constat (fait)** : les 5 distributions avec runtime livraient, en plus des modules JavaFX 25.0.4 du runtime Zulu FX, les 5 jars JavaFX 21.0.13 de la compilation (`base`, `controls`, `graphics`, `media`, `swing`), soit 10,4 Mo dans la distribution Windows. Les modules du runtime ont la priorité sur le classpath : ces jars ne servaient jamais.

**Fait** :
- `build.gradle` : les distributions Windows, Linux, ARM, macOS et macOS Apple Silicon excluent `**/javafx-*-<version de compilation>-*.jar` (`compileTimeJavaFxJars`). Le motif porte la version, pour garder le `lib/jre/lib/javafx-swt.jar` du runtime.
- **La distribution sans JRE garde ses jars JavaFX**, puisqu'elle peut tourner sur un Java sans JavaFX.
- Les scripts de lancement ne changent pas : ils mettent `lib/*` sur le classpath, sans nommer les jars. Les `Class-Path` des manifestes citent encore ces jars ; la JVM ignore les entrées absentes. L'installeur Windows part de la distribution filtrée.
- `docs/developpeur/BUILD.md` et les notes de version (`docs/versions/GazePlay-1.12.0.md`) le mentionnent.

**Vérifié** (Windows 11, JDK 25) :
- contenu de `windowsDistZip` : plus aucun `lib/javafx-*.jar`, runtime intact (`lib/jre/lib/modules`, `javafx-swt.jar`, `javafx.properties`) ; `noJREDistZip` contient toujours les 5 jars ;
- **vraie distribution Windows** lancée avec le script de la CI (`launch-distribution.ps1`, `user.home` isolé, mode souris) : menu (`--default-user`) puis jeu direct (`--game WhereIsTheShape`), **sans erreur après 40 s**, 75 jeux trouvés. Sans jar JavaFX sur le classpath, les classes JavaFX ne peuvent venir que du runtime, donc de JavaFX 25.0.4.

**Non vérifié en local** : Linux, ARM et macOS. La CI lance les distributions Linux x64 et macOS Apple Silicon ; ARM Linux et macOS Intel ne sont lancés nulle part.

---

## 2y. Étape 22 — Build : dépréciations, installeur Windows, PMD et alertes Dependabot (22/10/2026)

### Dépréciations Gradle (point 1 de la liste de reprise du 22/10/2026)
Liste complète, obtenue avec `--warning-mode all` en exécutant réellement les tâches (`--rerun-tasks`) : **deux, toutes deux dans des plugins tiers**, aucune dans les scripts de GazePlay.
- `StartParameter.newInstance()` (supprimée dans Gradle 10) : plugin `net.researchgate.release` 3.2.0, utilisé par `release.yml` (`./gradlew release`).
- `Configuration.setVisible(boolean)` (supprimée dans Gradle 11) : plugin `org.openjfx.javafxplugin` 0.1.0.
- Les deux plugins sont à leur dernière version (vérifié le 21/10/2026). **Sans effet en Gradle 9.8.2**, qui reste la version du projet (décision du mainteneur). À revoir seulement avant un passage à Gradle 10.

### Défauts réels trouvés en exécutant toutes les tâches, corrigés
- **Les distributions copiaient tout `build/reports`** (`from("build/reports")`) au lieu du seul rapport de licences :
  - elles livraient le rapport interne de Gradle `problems/problems-report.html` (130 Ko) ;
  - construites dans la même commande que les tests, Gradle 9 les refusait (dépendance implicite sur les rapports de tests).
  - Correction (`build.gradle`, `licenseReportContents`) : seule la sortie de `generateLicenseReport` est copiée, dans `dependency-license/` comme avant (81 fichiers, vérifié).
- **`./gradlew build` (la tâche par défaut) échouait** : `unzipDistribution` décompressait la distribution Windows directement dans `build/`, dont tout le contenu devenait sa sortie. Correction : décompression dans `build/innosetup-input/` ; le chemin donné à Inno Setup suit (`gradle/installer.gradle`).
- **L'installeur Windows ne se construisait plus du tout**, pour deux raisons :
  - `generateWindowsInstaller` et `generateWindowsInstallerInDocker` appelaient `exec {}` dans une action de tâche, ce qui n'existe plus depuis Gradle 9 (étape 6) : ce sont maintenant des tâches `Exec` ;
  - `setup.iss.skel` copiait un dossier `license` qu'aucune distribution actuelle ne contient : il copie `dependency-license`, installé au même endroit (`{app}\license`).
- **Relancer la préparation d'un runtime macOS échouait** (`No Java runtime ... found`) : le script déplace le runtime extrait puis supprime le dossier d'origine, et Gradle, jugeant l'extraction à jour, ne la refaisait pas. L'étape reconnaît désormais un runtime déjà en place (`gradle/jre/macos.gradle`).

### PMD retiré (décision du mainteneur : « on enlève PMD, vu que l'on a déjà SpotBugs »)
- Retirés : le plugin, `gradle/pmd.gradle` (avec la tâche `checkPMDReport`), `pmd-ruleset.xml`, la version du catalogue, la tâche par défaut `checkPMDReport` et les 3 `@SuppressWarnings("PMD...")` du code. `docs/developpeur/BUILD.md` est mis à jour.
- Effet : `./gradlew build` n'exécute plus PMD, qui échouait déjà à la référence sur d'anciennes violations. SpotBugs reste dans la CI et dans `build`.

### Alertes Dependabot (point 2 de la liste de reprise du 22/10/2026)
- **Fait** : les 35 alertes ouvertes (1 critique, 7 hautes, 14 moyennes, 13 basses) portent **toutes sur `docs/Gemfile.lock`**, les gems Ruby du site Jekyll (nokogiri, activesupport, commonmarker, rubyzip…, verrouillées en 2019 avec github-pages 203). **Aucune ne concerne le code Java de GazePlay.**
- **Fait** : le site public (gazeplay.github.io) est publié depuis la branche **`gh-pages`** (dernière modification le 17/06/2025), pas depuis `docs/`. Ce dossier est une ancienne copie, peu modifiée depuis 2022 ; son fichier de verrouillage ne sert à aucune publication.
- **Fait sur `addClaudeCode` seulement** (décision du mainteneur) : `docs/Gemfile.lock` est retiré et ignoré (`docs/.gitignore`). Le contenu du site n'est pas touché, ni `gh-pages`.
- **Limite** : Dependabot n'analyse que la branche par défaut (`developMain`). Les alertes ne se fermeront qu'à la fusion de ce changement.
- **Non vérifié** : les dépendances Java ne sont pas analysées par Dependabot (pas de graphe de dépendances Gradle soumis). Leurs versions ont été mises à jour à l'étape 14.

### Vérifié (Windows 11, JDK 25)
- `./gradlew build smokeTest` : **réussi**, 407 tests, 0 échec, SpotBugs vert ;
- tests et distributions construits ensemble, avec `--rerun-tasks` : réussi ;
- **installeur Windows construit avec Inno Setup 6.2.1** (`generateWindowsInstaller`) : `gazeplay-windows-x64-1.11.10-installer.exe`, 442 Mo ;
- toutes les distributions (Windows, Linux, ARM, macOS x64 et Apple Silicon, sans JRE) construites, et relancées une seconde fois sans erreur.

**Non vérifié** : l'installation réelle par cet installeur ; `generateWindowsInstallerInDocker` (pas de Docker ici) ; `./gradlew release`.

---

## 2z. Étape 23 — Boutons « voir le dossier » réparés, API dépréciées (22/10/2026)

### Boutons qui ouvrent les résultats (bugs, corrigés)
- **Fait** : le bouton « Voir le dossier » des réglages et le bouton qui montre le fichier de résultats, sur l'écran des statistiques, exécutaient `cmd xdg-open,<chemin>` hors de Windows. Cette commande n'existe pas : **les deux boutons ne faisaient rien sous Linux et macOS**.
- **Fait** : sous Windows, le bouton des réglages ouvrait `C:\Users\<user.name>\GazePlay\statistics`, codé en dur. C'est faux quand `user.home` est ailleurs, par exemple pour un profil Windows renommé.
- **Correction** : nouvelle classe `SystemFileManager` (`gazeplay-core`), testée par `SystemFileManagerTest`.
  - Elle ouvre le dossier où `Stats` écrit réellement (`GazePlayDirectories.getUserStatsFolder(profil)`), créé s'il n'existe pas encore.
  - Commandes : `explorer.exe` (avec `/select,` pour montrer un fichier, comme avant) ; `open` et `open -R` sous macOS ; `xdg-open` sous Linux, sur le dossier du fichier, car `xdg-open` ne sait pas sélectionner un fichier.
  - `ProcessBuilder` remplace `Runtime.exec(String)`, déprécié, qui découpait le chemin aux espaces.
- **Non vérifié** : un clic réel sur ces boutons, sous Windows comme sous Linux et macOS.

### API dépréciées : 43 → 6 usages dans le code de production
Liste obtenue en compilant avec `-Xlint:deprecation,removal`, par un script d'initialisation Gradle hors dépôt.
- `new Locale(...)` (30) → `Locale.of(...)` (Java 19+, même résultat).
- `CacheBuilder.expireAfterWrite(long, TimeUnit)` → surcharge `java.time.Duration` de Guava (équivalente).
- **`SavedStatsInfo extends java.util.Observable` : mécanisme mort, retiré.** `notifyFilesReady()` appelait `notifyObservers()` sans `setChanged()`, et `Observable` ne notifie rien dans ce cas : l'observateur de `StatDisplayUtils.buildGazeMetrics`, qui rechargeait l'image, ne s'est donc jamais déclenché. Il était de toute façon inutile, puisque les résultats sont enregistrés avant l'affichage de l'écran des statistiques (étape 18). Comportement inchangé.
- **Code mort retiré** : `GazePlayLauncher.fixDefaultCharset()`, jamais appelée. Elle modifiait par réflexion un champ privé de `Charset`, ce qui lèverait sous Java 25 une exception non rattrapée.
- **Restent, volontairement** :
  - `new URL(String)` dans `BackgroundMusicManager` : son remplaçant, `URI.create(...).toURL()`, refuse les espaces non encodés que `new URL` acceptait, un risque pour les musiques de l'utilisateur sans bénéfice ;
  - `new JsonParser()` et `parse(Reader)` : code Eval, laissé de côté (décision du mainteneur) ;
  - `getDurationRatio()` : dépréciation interne à GazePlay, encore utilisée par 3 jeux.

### Gardé, avec sa raison
`sysout-over-slf4j` (2013) : il redirige `System.out` et `System.err`, y compris ceux des bibliothèques tierces, vers le journal. Il évite la boucle infinie que créerait une redirection naïve, puisque la console de logback écrit elle-même dans `System.out`. Un remplacement maison devrait refaire ce travail délicat, sans gain.

### Constats de l'audit vérifiés, déjà réglés
`CLAUDE.md` les cite encore comme ouverts, mais le code actuel les règle : journaux tournants écrits dans `~/GazePlay` (`logback.xml`), `PetHouse` qui lit la position dans l'événement de regard au lieu d'appeler Tobii, fichier d'édition de `GazePlayArgs` dans `~/GazePlay`.

### Vérifié (Windows 11, JDK 25)
Suite complète **409 tests, 0 échec** (2 nouveaux) ; `smokeTest` ; SpotBugs vert.

---

## 2aa. Étape 24 — Conversions de types non vérifiées, durée maximale des jobs de la CI (22/10/2026)

### Avertissements « unchecked » du compilateur : 14 → 3
Le mainteneur a vu les notes « uses unchecked or unsafe operations » en lançant GazePlay depuis IntelliJ. Ce ne sont ni des erreurs ni des bugs, mais elles masquaient les avertissements nouveaux. Liste obtenue avec `-Xlint:unchecked`, par un script d'initialisation hors dépôt.
- **Corrigés par un typage exact** :
  - `Stats.allAOIListTemp` et `AreaOfInterest` : `List<List>` devient `List<List<CoordinatesTracker>>`, le seul contenu possible ;
  - `StatDisplayUtils` (3) : `addAll(List.of(...))` remplace les tableaux génériques créés par les paramètres variables ;
  - `GameSpecSourceInstantiator` : `asSubclass(GameSpecSource.class)` remplace l'appel sur une `Class` brute. Une classe qui n'est pas un `GameSpecSource` échoue comme avant, par une `ClassCastException` rattrapée.
- **Annotés `@SuppressWarnings("unchecked")`, avec la raison en commentaire** :
  - `GazeEvent.getEventType` : les constructeurs n'acceptent que des types d'événement de regard ;
  - `PropertiesStringSetProperty` : l'ensemble observé est celui auquel l'écouteur est ajouté ;
  - `GameMenuController` et `ReplayingGameFromJson` : le lanceur, la variante et les `Stats` viennent du même `GameSpec`. Typer ces appels demanderait de modifier le contrat des 73 jeux.
- **Restent, volontairement** : 3 avertissements dans `IGameVariant.toGameVariant`, qui concerne les variantes Eval (code laissé de côté).
- **Vérifié** : l'inversion apparente dans `StatDisplayUtils.buildAreaChart` (série X ← `getY()`) est **correcte**. En mémoire, les points de fixation gardent Y dans `x` et X dans `y` (`FixationSequenceRecorder`) ; un commentaire le rappelle désormais.

### CI : un job bloqué deux heures
- **Fait** : le job « test (25) » du run 39782794382 (commit `39cc99fd7`) est resté bloqué de 12 h 59 à 14 h 49 (UTC) sur `apt-get update`, un miroir Ubuntu d'Azure ne répondant plus. Les tests de GazePlay n'ont jamais démarré. Il a été annulé ; l'état testé était déjà couvert par la CI suivante, verte.
- **Correction** (`ci.yml`) : durée maximale par job (`timeout-minutes` : 20 pour `build`, 30 pour les autres, contre 6 h par défaut ; les jobs durent de 2 à 13 min) ; 10 min au plus et 3 nouvelles tentatives pour les étapes `apt-get`. Deux commentaires périmés corrigés : le runtime livré est Zulu 25 avec JavaFX 25.

### Vérifié (Windows 11, JDK 25)
Suite complète **409 tests, 0 échec** ; `smokeTest` ; SpotBugs vert ; `ci.yml` relu par un analyseur YAML. CI du push (run 39800266936) : 6 jobs verts.

### `CLAUDE.md` mis à jour (22/10/2026)
Il décrivait encore l'état de l'audit d'origine : Java 17, Spring, PMD, Eye Tracker 4C, journaux dans le dossier courant, `PetHouse` et `GazePlayArgs` non corrigés, `jakejarvis/s3-sync-action`, références `fichier:ligne` d'un ancien commit. Il décrit maintenant l'état actuel, avec l'état de chaque anomalie R1–R13 et les questions encore ouvertes. Chaque fait a été revérifié dans le code avant d'être écrit.

---

## 2ab. Étape 25 — Enregistrement vidéo sans enregistreur, code déprécié interne, options des tests (22/10/2026)

### Bug corrigé : enregistrement vidéo quand l'enregistreur ne peut pas être créé
- **Fait** (lecture du code) : dans `Stats.startVideoRecording`, `screenRecorder.setAudioMixer(null)` était appelé après le `try` qui crée l'enregistreur. Si sa création échouait (`IOException` ou `AWTException`, déjà journalisées), la ligne levait une `NullPointerException`. Ensuite, `endVideoRecording` appelait `stop()` sur un enregistreur nul, dans un thread à part.
- **Correction** : ces deux appels vérifient que l'enregistreur existe ; sans enregistreur, la fin d'enregistrement se termine aussitôt. Quand l'enregistreur existe, l'ordre des appels ne change pas.
- **Test** : `StatsTest.shouldEndAVideoRecordingThatNeverStarted`. Le cas « création impossible » n'est pas reproduit par un test : il faudrait faire échouer AWT.
- Concerne seulement l'enregistrement vidéo des parties, une option. Aucun fichier de résultats n'est touché.

### Code déprécié interne
- Retirées, inutilisées (ni code ni test, vérifié) : `Stats.getDirectoryOfVideo()`, avec son champ `nameOfVideo`, qui n'était qu'écrit ; `ImageUtils.loadAllImages()`.
- `AnimationSpeedRatioSource.getDurationRatio()` **n'est plus marquée dépréciée**. La dépréciation conseillait de lier les animations à la propriété de vitesse, ce qui ne s'applique pas aux jeux qui calculent leurs mouvements dans leur propre boucle (Biboule Jump, Space Game) : ils doivent lire la valeur courante. La Javadoc l'explique maintenant.
- `Configuration.saveConfigIgnoringExceptions()` reste dépréciée : seule `Configuration` l'utilise.
- Usages d'API dépréciées restants : 3 (URL de musique, code Eval).

### Options JavaFX des tests
- **Fait** : les tests passaient `--add-exports` et `--add-opens` sur `javafx.graphics` et `javafx.base`, et chaque JVM de test affichait `WARNING: Unknown module` (5 lignes), car JavaFX y est chargé depuis le classpath et non comme module.
- **Correction** (`build.gradle`) : ces options ne sont passées que si le JDK qui exécute Gradle, et donc les tests (pas de toolchain), contient JavaFX comme module, comme un JDK « FX ». C'est la même logique que `GazePlayLauncher.jvmOptions()`.

### Vérifié (Windows 11, JDK 25)
Suite complète, entièrement relancée : **410 tests, 0 échec** (1 nouveau), plus aucun avertissement `Unknown module` ; `smokeTest` ; SpotBugs vert.

---

## 2ac. Étape 26 — Revue des exclusions SpotBugs, deux jeux modifiaient la scène hors du thread JavaFX (22/10/2026)

### Ce que cachaient les exclusions SpotBugs
Chaque module exclut des familles entières d'alertes (`RV`, `NP` dans les jeux, `FE`, `FS`, `CT`, `AT`, `SS`…). SpotBugs a été relancé une fois sans ces exclusions, par un script d'initialisation hors dépôt (seules les alertes d'exposition de références et de clauses `throws` restaient exclues).
- **95 alertes**, surtout de style : constructeurs qui peuvent lever une exception (25), champs publics (19), écritures non synchronisées vues par SpotBugs (24), constantes non statiques (16). Les familles redoutées (valeur de retour ignorée, déréférencement de `null`) ne révèlent presque rien.
- Alertes de correction examinées une par une :
  - `NP_UNWRITTEN_FIELD` (2) : code Eval, laissé de côté ;
  - `FL_FLOATS_AS_LOOP_COUNTERS` (`ConfigurationContext`, choix de l'opacité) : valeurs entières exactes, **pas de bug** ;
  - `FE_FLOATING_POINT_EQUALITY` (`Robot`, `Player` de Survive Against Robots) : `compteur == 60 * fréquence`. Vérifié avec `jshell` : pour les fréquences utilisées (1,2 ; 0,25 ; 0,5), le produit est un entier exact, donc **pas de bug aujourd'hui**. Le code est fragile : une fréquence comme 1,3 arrêterait les tirs. Non modifié ;
  - `AT_NONATOMIC_OPERATIONS_ON_SHARED_VARIABLE` (`Moles.nbMolesWhacked`) : modifié seulement sur le thread JavaFX, **faux positif**. En le vérifiant, le vrai problème ci-dessous est apparu ;
  - `DCN_NULLPOINTER_EXCEPTION` (rattraper une `NullPointerException`) : corrigé dans `ConfigurationContext` (voir plus bas). `SourceSet` est laissé : son flux est bien fermé.
- **Les fichiers d'exclusion ne changent pas** : sans ces règles larges, la CI échouerait sur 95 alertes de style. Une revue de ce type peut être refaite avec le même script.

### Bug corrigé : Whac-a-Mole et Shooter modifiaient la scène depuis un minuteur
- **Fait** (lecture du code) : dans **Whac-a-Mole** (`Moles`), un `java.util.Timer` fait sortir une taupe toutes les 500 ms. Son thread modifiait directement la scène (opacité, `TranslateTransition` lancée), la liste des cibles et les statistiques. Dans **Shoot the Robots / Shoot the Biboules** (`ShooterGame`), le minuteur arrêtait et créait toutes les 8 s les animations de la boîte depuis son thread. JavaFX exige que la scène affichée ne soit modifiée que sur son thread : c'est le même défaut que celui du menu (2w). `TrainSwitches` faisait déjà correctement.
- **Correction** : le corps des deux minuteurs passe par `Platform.runLater`. Le rythme est inchangé, puisque le minuteur continue de battre la mesure.
- **Vérifié** sur la vraie distribution Windows (script de la CI, mode souris, 40 s, sans erreur), avec le jeu lancé directement et sa variante (`--variant EnumGameVariant:net.gazeplay.games.moles.MolesGameVariant:BIBOULE`) pour qu'il joue réellement. Le journal montre 42 sorties de taupes en 40 s, toutes sur `JavaFX Application Thread`. Shoot the Robots : idem, sans erreur.
- Piège trouvé et corrigé : `--game` seul, pour un jeu à variantes, s'arrête sur la fenêtre de choix de variante, et le jeu ne tourne pas. **C'était le cas des trois lancements « jeu » de la CI** (`--game WhereIsTheShape`), qui ne vérifiaient donc que l'affichage de cette fenêtre. `ci.yml` passe maintenant la variante, comme le `smokeTest` (`--variant DimensionDifficultyGameVariant:2:2:Easy`). Vérifié en local sur la distribution Windows : une manche de « Où est la forme ? » se crée (4 images), sans fenêtre de variante ni erreur.

### Petit défaut corrigé
`ConfigurationContext` (copie de la musique par défaut) rattrapait une `NullPointerException` au lieu de vérifier la ressource, et ne fermait jamais le flux ouvert. Il utilise maintenant un `try` avec ressource et vérifie que la ressource existe.

### Vérifié (Windows 11, JDK 25)
Suite complète **410 tests, 0 échec** ; `smokeTest` ; SpotBugs vert ; deux jeux lancés réellement depuis la distribution.

---

## 2ad. Étape 27 — Audit des threads, lancement automatique de tous les jeux, installation des paquets de la CI (23/10/2026)

### Audit des threads (point 3 de la liste de reprise du 22/10/2026)
Recherche dans tout le code de production (`gazeplay-*/src/main`) de tout ce qui tourne hors du thread JavaFX : `java.util.Timer`, `Thread`, exécuteurs, `CompletableFuture`, `Thread.sleep`. Chaque endroit a été lu.
- **Défauts réels, corrigés** :
  - **`GazeIndicator`** (indicateur de progression de la fixation, utilisé par de nombreux jeux) : 1 s après la fin d'une fixation, un `java.util.Timer` le cachait depuis son propre thread (`setVisible`, `setProgress`, arrêt de l'animation sur la scène affichée). Remplacé par une `PauseTransition`, qui s'exécute sur le thread JavaFX ; même délai, même annulation par `stop()`. Le verrou, devenu inutile, est retiré. Test de non-régression : `GazeIndicatorTest` (il échoue avec l'ancien code).
  - **Logo animé** (`LogoFactory`, écrans de profil et de chargement) : un thread attendait 2 s puis créait et lançait l'animation hors du thread JavaFX. Remplacé par une `PauseTransition`. `stopAnimation()` ne lève plus de `NullPointerException` si elle est appelée avant le début de l'animation.
  - **Musique de fond des jeux** (`BackgroundMusicManager.playMusicAlone`, Shoot the Robots et Shoot the Biboules) : tout le traitement tournait dans un exécuteur, y compris la liste de lecture et les propriétés observées par les contrôles de musique (`MusicControl` : boutons lecture/pause, titre), donc des changements de la scène hors du thread JavaFX à chaque lancement de ces jeux. Seul le téléchargement reste en arrière-plan ; la suite passe par `Platform.runLater`.
- **Vérifiés, corrects** : `Moles`, `ShooterGame` (corrigés à l'étape 26), `TrainSwitches`, `Bravo`, `GameMenuController` (2w), `ReplayingGameFromJson`, `SoundPlayerRunnable`, `PositionPollerRunnable` (regard → un seul `runLater`), capture d'écran de `Stats` (prise sur le thread JavaFX, seule l'écriture du fichier est dans un thread).
- **Constats, non modifiés** :
  - `AreaOfInterest` (rejeu des zones d'intérêt) crée un `java.util.Timer`, donc un thread, pour chaque point rejoué ; les changements de scène passent bien par `runLater`. Correct mais coûteux ; sans objet tant que R13 reste ouvert.
  - `playMusicAlone` télécharge la musique dans le cache, puis la lit depuis l'adresse Internet et non depuis le fichier téléchargé (`localResourceName` n'est utilisé que dans un message). Le fichier en cache n'a pas d'extension : le lire demanderait de vérifier que JavaFX Media l'accepte. Non modifié.
- Retiré : un `import` inutilisé dans `GameMenuController`.

### Lancement automatique de tous les jeux (point 4 de la liste de reprise du 22/10/2026)
- **Nouveau test `AllGamesLaunchTest`**, tâche Gradle **`allGamesTest`** (module `gazeplay-core`, exclue de `test` et de `smokeTest`). Pour chaque jeu de `games-catalog.txt`, il lance GazePlay dans une JVM à part, comme le menu (`--game` et `--variant`, première variante par ordre alphabétique), sans fenêtre (Monocle), en mode souris, avec un `user.home` à lui. Il vérifie : que la variante se relit à l'identique depuis son texte (c'est ainsi que le menu la transmet à la JVM du jeu), que le jeu est lancé, qu'il tourne encore après 20 s, et qu'il n'a journalisé aucune erreur inattendue. Quatre jeux tournent en même temps.
- Pour savoir que le jeu a bien démarré (et non attendu sur la fenêtre de variante), `GameMenuController` journalise désormais `Game launched : <jeu>, variant <variante>`.
- Le code commun avec `LaunchSmokeTest` (commande, lecture de la sortie, erreurs attendues) est réuni dans `GazePlayProcess` ; `LaunchSmokeTest` vérifie exactement la même chose qu'avant (sans réglage, donc avec le pilote Tobii sans appareil).
- **Constat fait en le mettant au point** : le premier essai, sans réglage, a échoué pour la plupart des jeux sur `AccessDeniedException` : au démarrage, le wrapper Tobii copie `tobii_stream_engine.dll` dans `%LOCALAPPDATA%\.tobiiStreamEngineForJava`, un dossier partagé par tous les processus et **hors de `user.home`**, et plusieurs JVM lancées au même moment s'y gênent. Sans effet pour un utilisateur, qui ne lance qu'une partie à la fois ; à noter : les tests de lancement ne sont donc pas entièrement hermétiques avec Tobii. Le test des jeux configure le mode souris, comme le script de lancement de la CI.
- **Second constat** : un premier essai interrompu avait laissé 4 processus GazePlay tourner (l'attente interrompue ne tuait pas le processus). Tant qu'ils tenaient la DLL Tobii chargée, le `smokeTest`, lancé seul, échouait sur la même `AccessDeniedException`. Corrigé dans `GazePlayProcess` : le processus est tué dans tous les cas. **Hypothèse à vérifier (risque)** : tout GazePlay qui a chargé la DLL Tobii empêcherait un autre GazePlay de démarrer Tobii sur le même compte Windows. Les parties réelles avec l'Eye Tracker 5 fonctionnent depuis le menu, ce qui laisse penser que la JVM du menu ne charge pas la DLL ; non vérifié dans le code du wrapper.
- **Résultat** (Windows 11, JDK 25) : **75 jeux sur 75 lancés sans erreur**, en 6 min 22 s.
- **CI** : nouveau job `all-games` (Ubuntu 24.04, mêmes sortie audio virtuelle et paquets que le job `test`, limite de 30 min), rapport des tests publié.

### CI : installation des paquets Ubuntu (point 5 de la liste de reprise du 22/10/2026)
- **Fait** : le 22/10/2026, `apt-get update` a bloqué deux fois sur le miroir d'Azure. Les options `Acquire::Retries` réessaient sur le même miroir, et la seconde installation (`pulseaudio`) n'avait ni limite ni nouvelle tentative.
- **Correction** : script `.github/scripts/install-apt-packages.sh`, utilisé par les jobs `test` et `package-linux`. Une seule installation pour tous les paquets ; chaque essai est limité (3 min pour `update`, 5 min pour `install`) ; en cas d'échec, les essais suivants (3 au plus) passent par le miroir principal d'Ubuntu (`archive.ubuntu.com`). Durée maximale de l'étape : 15 min.

### Survive Against Robots : cadence de tir (point 6 de la liste de reprise du 22/10/2026)
`Robot` et `Player` comparent maintenant le compteur d'images à `Math.round(60 * fréquence)`, un entier, au lieu du `double` `60 * fréquence`. Pour les fréquences utilisées (1,2 ; 0,25 ; 0,5), le résultat est identique (72, 15, 30 images) ; une fréquence comme 1,3 ne bloquerait plus les tirs.

### Vérifié (Windows 11, JDK 25)
`./gradlew build smokeTest :gazeplay-core:allGamesTest` réussi : suite complète **411 tests, 0 échec** (1 nouveau : `GazeIndicatorTest`) ; `smokeTest` 2/2 ; SpotBugs vert ; **75 jeux sur 75** lancés sans erreur ; aucun processus GazePlay restant après les tests. Syntaxe du script d'installation vérifiée (`bash -n`). **Non vérifié** : la CI elle-même (nouveau job `all-games`, script `apt-get`), qui ne tournera qu'au prochain push ; les essais du mainteneur dans l'application (point 2 de la liste de reprise du 22/10/2026) restent à faire.

---

## 2ae. Étape 28 — Écran des statistiques et dossier GazePlay dans Documents (23/10/2026, demandes du mainteneur)

### Écran des statistiques
- **Fait** : le bouton qui montrait le fichier de résultats et celui qui ouvrait le fichier Excel n'existaient que dans l'édition BERA (`StatsContext`, trois branches `if bera`), retirée le 21/10/2026 : ils étaient inaccessibles. La vérification demandée au point 2 de la liste de reprise du 22/10/2026 était donc sans objet pour ce bouton.
- **Retiré** (décision du mainteneur) : les trois branches BERA de `StatsContext` (écran des scores Eval, grille des scores, boutons), et les méthodes devenues inutiles (`openFile`, `seeFile`, `addToGridCenter*`). L'écran normal est inchangé (vérifié par un `diff` sans les espaces).
- **Ajouté** : sur l'écran des statistiques normal, un bouton (icône `seeFolder.png`, info-bulle « voir dossier ») qui ouvre l'explorateur dans le dossier des résultats du jeu joué (`statistics/<jeu>`, un sous-dossier par jour), par `SystemFileManager`. Placé avant le bouton de retour au menu. Test : `StatsContextTest.shouldOpenTheResultsFolderOfTheGamePlayed`.
- **Gardé** : le bouton « voir dossier » des réglages (rubrique « Voir résultat »).
- `SystemFileManager.showFile` n'est plus appelé (gardé, testé, pour un usage d'Eval à la fusion).

### Dossier GazePlay dans `Documents\GazePlay_Learning`
Décision du mainteneur : le dossier de données ne doit plus être cherché dans `C:\Users\<nom>\GazePlay`, mais dans « Mes documents », sous le nom **`GazePlay_Learning`** ; l'ancien dossier est déplacé s'il existe.
- **Emplacement** : `GazePlayDirectories.getGazePlayFolder()`, seul point du code qui donne le dossier. Sous Windows, « Mes documents » est celui que connaît Windows (`FileSystemView`, vérifié : `C:\Users\arrig\Documents` sur le poste du mainteneur ; suit une redirection par OneDrive). Ailleurs : `~/Documents`. Sans dossier Documents : l'ancien emplacement reste utilisé.
- **Déplacement** (`GazePlayFolderMigration`, au premier appel) :
  - pas d'ancien dossier : `Documents\GazePlay_Learning` est créé ;
  - ancien dossier seul : il est déplacé d'un bloc (renommage) ;
  - les deux existent : le contenu de l'ancien est déplacé dans le nouveau. Seuls un fichier d'édition ou des journaux peuvent exister des deux côtés : ceux du nouveau sont mis de côté (`.before-move`). Si un dossier de données (profils, statistiques…) existe des deux côtés, **rien n'est déplacé** et l'ancien dossier reste utilisé (fusion à faire à la main) ;
  - rien n'est supprimé, sauf l'ancien dossier une fois vide ; rien n'est écrasé ; en cas d'échec en cours de route, ce qui a été déplacé est remis en place, l'ancien dossier est utilisé et le déplacement est retenté au lancement suivant.
- **Avant tout journal** : le journal est dans ce dossier. `GazePlayLauncher.main` trouve le dossier en premier (`initGazePlayFolder`), puis le donne à logback par la propriété `gazeplay.folder` (`logback.xml`). Le logger de `GazePlayLauncher` est créé tard exprès : créé au chargement de la classe, il aurait ouvert `gazeplay.log` dans l'ancien dossier avant le déplacement. Les messages du déplacement sont journalisés ensuite.
- **JVM des jeux** : le menu et le rejeu leur passent `-Dgazeplay.folder` : elles utilisent le même dossier, sans le rechercher ni le déplacer.
- **Réglages** : les chemins enregistrés dans les `GazePlay.properties` qui pointaient dans l'ancien dossier (dossiers des fichiers, des vidéos, des raccourcis, de la musique…) sont réécrits à la lecture vers le nouveau (`relocateMovedPaths`), puis enregistrés tels quels à la sauvegarde suivante.
- **Choix du nom** : `Documents\Gazeplay` existe déjà sur le poste du mainteneur (anciennes versions : fichier d'édition, dossier `Emmanuel`). Windows ne distingue pas `Gazeplay` de `GazePlay` : avec le nom `GazePlay_Learning`, ce dossier n'est pas touché.
- **Tests et CI** : `build.gradle`, `GazePlayProcess` et les scripts de lancement de la CI donnent `gazeplay.folder` : sous Windows, « Mes documents » ne dépend pas de `user.home`, et les tests auraient sinon écrit dans le vrai dossier. `gazeplay.documents` remplace le dossier Documents dans les tests du déplacement seulement. Tests : `GazePlayFolderMigrationTest` (8 cas), `LaunchSmokeTest.shouldMoveTheFormerGazePlayFolderToDocuments` (vraie application : dossier déplacé, résultats et réglages présents, journal écrit dans le nouveau dossier seulement).
- **Impact sur les données** : aucun format de fichier ne change ; les fichiers sont déplacés tels quels. **Les scripts ou habitudes du laboratoire qui lisent `C:\Users\<nom>\GazePlay\statistics` doivent lire `Documents\GazePlay_Learning\statistics`.**
- **Risques** :
  - si « Documents » est synchronisé par OneDrive, résultats, vidéos et journaux le seront aussi (place, fichiers verrouillés pendant la synchronisation) ;
  - sous macOS, l'accès à `~/Documents` peut déclencher une demande d'autorisation du système ; refusée, GazePlay ne peut pas créer le dossier et garde l'ancien ;
  - un fichier ouvert par un autre programme dans l'ancien dossier empêche le déplacement (retenté à chaque lancement).
- **Non vérifié** : le déplacement des vraies données du poste du mainteneur (il aura lieu au premier lancement de cette version) ; Linux et macOS.

### Vérifié (Windows 11, JDK 25)
`./gradlew build smokeTest :gazeplay-core:allGamesTest` réussi : **420 tests, 0 échec** ; `smokeTest` 3/3 (dont le déplacement du dossier) ; SpotBugs vert ; 75 jeux sur 75. Après les tests, le vrai `Documents\GazePlay_Learning` n'existe pas : les tests n'ont pas touché aux dossiers de l'utilisateur.

---

## 2af. Étape 29 — Retours du mainteneur sur l'étape 28 (23/10/2026)

Essais du mainteneur : Whac-a-Mole et Shoot the Robots sans problème ; bouton de l'écran des statistiques fonctionnel. Trois défauts signalés.

### Le dossier n'a pas été déplacé dans Documents
- **Fait** (journal `C:\Users\arrig\GazePlay\gazeplay.log`, lancement de 11:55) : `Cannot move C:\Users\arrig\GazePlay to C:\Users\arrig\Documents\GazePlay_Learning (java.nio.file.AccessDeniedException …)`. GazePlay a gardé l'ancien dossier, comme prévu en cas d'échec.
- **Fait** : un déplacement de dossier vers Documents fonctionne sur ce poste (essai sur des dossiers jetables). C'est le dossier `files\evals` lui-même qui est tenu ouvert par un autre programme. Tous ses sous-dossiers, et `statistics`, `profiles`, `music` et `cache`, peuvent être renommés. Le verrou persistait à 13 h, sans aucun `java` en cours.
- **Hypothèse** : une fenêtre de l'Explorateur, l'indexation de Windows, un antivirus, IntelliJ ou l'application Claude de bureau. Windows ne donne pas le programme qui tient un dossier : le gestionnaire de redémarrage ne répond que pour les fichiers.
- **Correction** : si Windows refuse le déplacement d'un bloc, `GazePlayFolderMigration` **copie** le dossier. La copie est faite sous le nom `GazePlay_Learning.copying`, puis renommée une fois complète, pour qu'une copie interrompue ne soit jamais utilisée. Une copie partielle laissée par un lancement interrompu est refaite. L'ancien dossier est laissé tel quel, avec un fichier `DONNEES-COPIEES-DANS-DOCUMENTS.txt` qui dit où sont les données ; GazePlay l'ignore ensuite. En cas d'échec de la copie, la note et la copie partielle sont retirées, l'ancien dossier reste utilisé et le déplacement est retenté au lancement suivant.
- **Impact** : les données existent en double (133 Mo sur le poste du mainteneur) jusqu'à ce que l'ancien dossier soit supprimé à la main. Rien n'est supprimé automatiquement.
- Tests : `GazePlayFolderMigrationTest` (3 cas de plus, déplacement refusé simulé).

### Bouton « voir dossier » absent des réglages
- **Fait** : la rubrique « Voir résultat » n'existait que dans la page de réglages de l'édition BERA (`beraConfigGridPane`), retirée le 21/10/2026 : l'étape 23 avait réparé un bouton inaccessible.
- **Correction** : ligne « Dossier des résultats » (même bouton) en tête de la rubrique « Statistiques » de la page normale ; faute de frappe corrigée (« Dossier des résultat »). `ConfigurationContextTest.shouldBuildConfigGridPane` mis à jour.

### Bouton de l'écran des statistiques : dossier de la partie
- Demande : ouvrir le dossier qui contient les heatmaps, pas `statistics/<jeu>`.
- **Correction** : le bouton ouvre le dossier où ont été écrits les fichiers de la partie (`statistics/<jeu>/<jour>`, lu dans `SavedStatsInfo`, ce qui reste juste pour une partie finie après minuit) ; le dossier du jour sinon. Tests : `StatsContextTest` (2 cas).

### Vérifié (Windows 11, JDK 25)
`./gradlew build smokeTest` réussi : **424 tests, 0 échec** ; `smokeTest` 3/3 ; SpotBugs vert.

**Vérifié par le mainteneur** (23/10/2026, 14:07) : au lancement suivant, le verrou avait disparu et `C:\Users\arrig\GazePlay` a été **déplacé** d'un bloc dans `Documents\GazePlay_Learning` (journal : `GazePlay folder moved from …`). L'ancien dossier n'existe plus, rien n'est en double. La copie de secours n'a donc pas servi sur ce poste : elle n'est vérifiée que par les tests. Les deux boutons « voir dossier » (réglages, écran des statistiques) ouvrent le bon dossier.

---

## 2ag. Étape 30 — Derniers restes des éditions AFSR et BERA (23/10/2026, demande du mainteneur)

Demande : « enlever ce qu'il reste d'AFSR et BERA sans que ça fasse bugger GazePlay classique ». Le code Eval des jeux (`gazeplayEval`, `gazeplayEvalTest`) reste en place, comme décidé : la version active d'Eval est sur `GazePlayLearning`.

### Retiré
- **Le mécanisme d'édition entier** : `GazePlayArgs`, l'écriture de `argsGazeplay.txt` au lancement (`GazePlayLauncher.saveArgs`), la propriété `gazeplay.argsFile` des tests. Depuis le 21/10/2026, la seule édition lue était `gazeplay` : ce fichier ne servait plus qu'à mener aux branches BERA mortes.
- **Les trois branches BERA** encore présentes : page de réglages BERA (`beraConfigGridPane`, avec le bouton d'import des évaluations et le choix du retour visuel), choix du catalogue des évaluations (`CatalogBasedGamesLocator` lit toujours `games-catalog.txt`), message « aucune évaluation » du menu (`GameMenuController`).
- **Classes devenues inutilisées** : `ImportGame` (import d'un zip d'évaluation, joignable seulement depuis la page BERA) et `ErrorVariantDialog`.
- **Traductions sans usage** : `BeraSettings`, les 7 réglages BERA, `SeeResult`, et les 20 libellés de l'ancien écran des scores BERA. Gardées : `nothing`, `standard`, `framed` (retour visuel, lues par le code Eval).
- Commentaires `Bera settings` de `Configuration` renommés (réglages des évaluations).
- **Option cachée « captures d'écran multiples »** (`MULTIPLE_SCREENSHOTS_ENABLED`) : elle ne se réglait que dans la page BERA, mais `Stats` la lisait encore. Activée, elle enregistrait une capture d'écran toutes les 500 ms de jeu dans le dossier des résultats. Retirée de `Configuration` et de `Stats`, avec sa traduction. Une valeur présente dans un `GazePlay.properties` n'a plus d'effet (aucun profil du mainteneur ne l'avait). L'ancienne clé `SCREENSHOT` reste dans `LegacyConfigurationKeys` (format persistant, sans effet).
- Vérifié : la page de réglages normale ne contient plus aucune option propre à AFSR ou BERA. Chaque réglage affiché est lu par au moins un jeu ou par l'écran des statistiques, sauf « Dossier des vidéos », retiré ensuite (2ai).

### Gardé exprès
- Les **clés de configuration** des évaluations (`TRANSITION_TIME`, `QUESTION_TIME`, `FEEDBACK`, `SOUND_ENABLED`…) : format persistant, lues par le code Eval. `SOUND_ENABLED` est aussi lue par Simon ; elle n'est plus modifiable dans l'interface (elle ne l'était que dans la page BERA) et vaut `true` par défaut, comme avant pour l'édition normale.
- Le nom `argsGazeplay.txt` dans `GazePlayFolderMigration` : ce fichier existe dans les dossiers des anciennes versions.
- La génération de `evals-catalog.txt` au build : elle va avec le code Eval.

### Impact sur les données
`argsGazeplay.txt` n'est plus lu ni écrit ; un fichier existant est laissé tel quel, sans effet. Aucun autre fichier ne change.

### Vérifié (Windows 11, JDK 25)
`./gradlew build smokeTest` : **414 tests, 0 échec** (les tests de `GazePlayArgsTest` sont retirés avec la classe ; `CatalogBasedGamesLocatorTest` réécrit : le catalogue des jeux, sans évaluation) ; `smokeTest` 3/3 ; SpotBugs vert.

---

## 2ah. Étape 31 — Nouveau nom visible : GazePlay Learning (23/10/2026, décision du mainteneur)

Décisions du mainteneur : renommer le **nom visible** seulement ; l'installeur installe GazePlay Learning **à côté** d'un ancien GazePlay.

### Renommé
- Titre de la fenêtre, et première ligne du journal : « GazePlay Learning ».
- Archives livrées : `gazeplay-learning-<plateforme>-<version>` (propriété `distributionName` de `build.gradle`).
- Scripts de lancement : `gazeplay-learning-windows.bat` (avec le titre de la console), `gazeplay-learning-linux.sh`, `gazeplay-learning-macos.sh`, `gazeplay-learning-arm.sh`. Les raccourcis créés depuis les réglages visent le nouveau script Windows.
- Installeur Windows : `AppId=GazePlayLearning`, dossier `C:\Program Files\GazePlay Learning`, menu Démarrer, bureau, désinstallation et message de mise à jour au nouveau nom. Un GazePlay déjà installé (`AppId=GazePlay`) n'est ni détecté ni désinstallé.
- CI (`ci.yml`, script de lancement Windows) et publication (`release.yml` : noms des fichiers publiés).
- Texte traduit `closeWindowToContinueToGazePlay` (toutes les langues ; finnois accordé), titres de `README.md` et `README-FR.md`, notes de version (`docs/versions/GazePlay-1.12.0.md`, nouvelle section).

### Inchangé exprès
Paquets Java `net.gazeplay`, modules et jars Gradle, `GazePlay.properties`, `gazeplay.log`, propriété `gazeplay.folder`, dépôt GitHub, site `gazeplay.net`.

### Non fait, à décider
- **Le logo du menu** est fait d'images des lettres G-A-Z-E-P-L-A-Y (`data/common/images/GazePlayLetters`, `logos/gazeplay-top-logo.png`) : il faut de nouveaux visuels.
- `updates-popup/offline-page-*.html` cite GazePlay, mais n'est utilisé nulle part (code mort, laissé tel quel).

### Défaut corrigé en chemin
`scriptsForRelease` copiait les scripts dans `build/bin` sans retirer les anciens : l'archive sans JRE livrait les scripts de GazePlay à côté de ceux de GazePlay Learning. La tâche synchronise maintenant le dossier. Sans effet sur la CI, qui part d'un dossier vide.

### Vérifié (Windows 11, JDK 25)
- `./gradlew build smokeTest packageAllDists generateWindowsInstaller` réussi ; 414 tests, 0 échec ; `smokeTest` 3/3.
- Les archives et l'installeur portent le nouveau nom ; chaque archive ne contient que ses scripts `gazeplay-learning-*` ; le `setup.iss` généré contient les nouvelles valeurs.
- **Lancement réel de la distribution Windows** par le script de la CI : menu, puis une partie de « Où est la forme ? », sans erreur.
- **Non vérifié** : l'installation réelle par l'installeur (prévue à la fin, décision du mainteneur), les distributions Linux et macOS (la CI les lance), `allGamesTest` en local (job `all-games` de la CI).

---

## 2ai. Étape 32 — R13 corrigé, réglages morts retirés, logo GazePlay Learning (23/10/2026, décisions du mainteneur)

### R13 : zones d'intérêt séparées par source (option 3 choisie par le mainteneur)
- **Avant** (fait, figé par test) : la souris gardait un déplacement vertical une fois sur trois (`x != previousX || y != previousY && counter == 2`), et le regard et la souris alimentaient une seule liste, avec un seul compteur de temps : les zones mélangeaient les deux sources.
- **Correction** : nouvelle classe `AreaOfInterestRecording` (`gazeplay-commons`), une instance par source dans `Stats` (`getGazeAreasOfInterest()`, `getMouseAreasOfInterest()`). Chaque source garde chaque changement de position, avec son propre temps écoulé, et forme ses propres zones (`AreaOfInterestGrouper`, inchangé).
- **Écran des zones** : il montre une source à la fois, le regard s'il y a des points de regard, sinon la souris ; deux boutons « Regard » et « Souris » passent de l'une à l'autre. Une source sans aucun point (la souris en jouant avec l'Eye Tracker) faisait échouer l'écran sur son premier point : elle s'affiche maintenant vide.
- **Impact sur les données** : aucun ; les zones ne sont écrites dans aucun fichier.
- Tests : `StatsRecordingCharacterizationTest` (comportement corrigé : 5 positions de souris sur 5, regard séparé), `AreaOfInterestTest` (source vide, source par défaut).

### Réglages morts retirés
- « Dossier des vidéos » (`VIDEO_DIR`) : plus rien ne le lisait depuis le retrait des jeux vidéo (`9781fe90e`, 2022). Retiré de la page, de `Configuration` et du sélecteur de dossiers, avec sa traduction.
- `DATA_COLLECT_AUTHORIZED` : jamais lu ni affiché ; retiré de `Configuration`.
- Une valeur présente dans un `GazePlay.properties` reste dans le fichier, sans effet. L'ancienne clé `VIDEO_FOLDER` reste dans `LegacyConfigurationKeys` (format persistant).

### Logo
- Les lettres GAZE PLAY sont dessinées à la main : une police ne permet pas d'écrire LEARNING dans le même style. Décision : garder les lettres et la mascotte, et écrire « Learning » dessous, avec la police **Fredoka** (Google Fonts, **SIL Open Font License 1.1**, vérifiée), en gras, aux couleurs des lettres, avec contour blanc et ombre.
- Seules des **images** sont livrées (`logos/gazeplay-learning-top-logo.png` pour le menu, `GazePlayLetters/learning.png` sous les lettres animées des écrans des profils et de chargement) : la police elle-même n'est pas dans le projet. Le générateur et la licence de la police sont dans `outils/logo/` (`make_logo.py`, `Fredoka-OFL.txt`).
- **Défaut corrigé en chemin** : l'image d'espacement entre GAZE et PLAY gardait sa hauteur d'origine (262 px), ce qui rendait la rangée des lettres animées bien plus haute que les lettres. Elle prend maintenant la hauteur des lettres, à largeur inchangée ; une marge haute remplace l'espace qu'elle laissait.
- Bandeau du menu : « GazePlay Learning <version> » (oublié à l'étape 31).

### Vérifié (Windows 11, JDK 25)
- `./gradlew build smokeTest` : **414 tests, 0 échec** ; `smokeTest` 3/3 ; SpotBugs vert.
- **Captures d'écran de la vraie application** (distribution Windows reconstruite, dossier jetable) : écran des profils (lettres animées et « Learning » dessous) et menu (nouveau logo, bandeau « GazePlay Learning »).
- **Vérifié par le mainteneur** (23/10/2026) : « tout marche » (logo, réglages, menu, raccourci, écran des zones d'intérêt). Commit `14cf103b2` (étapes 30 à 32).
- **Non vérifié** : le thème sombre.

---

## 2aj. Étape 33 — R6 et R7 (points répétés, résolution des heatmaps : format v4) et ménage (23/10/2026, décisions du mainteneur)

### R7 : heatmaps toujours en 400 colonnes, format v4
- **Fait** : la taille des cellules était largeur ÷ 200 si la JVM avait moins de 1 Gio de mémoire, largeur ÷ 400 sinon (`Stats.computeHeatMapPixelSize`). Les scripts de lancement donnent `-Xmx1g` au menu, mais une partie lancée depuis le menu est une autre JVM, sans `-Xmx` : elle reçoit la valeur par défaut de Java, un quart de la mémoire physique. Sur le poste du mainteneur : 4 Go, 400 colonnes (vérifié dans les fichiers du jour : 400 colonnes, 225 lignes).
- **Hypothèse (non mesurée)** : sur un poste de moins de 4 Go de mémoire, les heatmaps avaient 200 colonnes ; leur résolution dépendait donc de la machine.
- **Correction** : toujours 400 colonnes (`Stats.HEAT_MAP_COLUMNS`). Mémoire utilisée : 3 grilles de 400 × 225 nombres, environ 2 Mo pour un écran 1920 × 1080.
- **Format v4** (`ReplayDataFormat.CURRENT_VERSION`) : `replayData.json` ne change pas de structure ; la version indique que les heatmaps de la partie ont la résolution fixe. Les fichiers v1 à v3 ne sont pas réécrits ; une heatmap de 200 colonnes se reconnaît à son nombre de colonnes.
- Test : `StatsRecordingCharacterizationTest.shouldAlwaysDivideTheHeatMapIntoFourHundredColumns` ; versions attendues passées à 4 dans `StatsTest` et `ReplayDataWriterTest`.

### R6 : les positions répétées ne sont plus transmises (format v4)
- **Fait** : le wrapper Tobii renvoie la dernière position reçue, sans son instant ni l'indication qu'elle est nouvelle. Interrogé toutes les 10 ms, il répétait chaque position de l'appareil : environ 70 % des points enregistrés avec l'Eye Tracker 5 (contrôle d'une vraie partie, 2v).
- **Hypothèse** : 70 % de répétitions à 100 interrogations par seconde donnent environ 30 mesures nouvelles par seconde, cohérent avec la fréquence annoncée de l'Eye Tracker 5 (environ 33 Hz). Non mesuré.
- **Correction** (choix du mainteneur, dans la v4 qui n'était pas encore poussée) : `PositionPollerRunnable` ne transmet plus une position strictement identique à la précédente. Une vraie mesure n'est pratiquement jamais identique à la précédente, même pour un œil immobile. Les valeurs sont copiées avant comparaison, le wrapper remplissant un tableau partagé. Le code natif n'est pas modifié.
- **Effets** : environ 3 fois moins de points de regard dans `replayData.json` et dans les heatmaps du regard (valeurs plus basses dans la même proportion, même répartition) ; durées de fixation inchangées (calculées sur les instants des points) ; les jeux reçoivent le regard à chaque vraie mesure (en mode souris, ils ne reçoivent déjà rien quand la souris ne bouge pas). EyeTribe n'est pas concerné.
- Test : `PositionPollerRunnableTest.shouldDropTheRepeatedPositions`.
- **Vérifié sur une vraie partie** (mainteneur, Tarte à la crème, Eye Tracker 5, 23/10/2026, fichier `2026-10-23-16-49-06`, `formatVersion` 4) : **32,3 points de regard par seconde**, intervalle médian 32 ms (environ 70 % de répétitions à environ 10 ms d'écart avant la correction). Il reste 14 % de points consécutifs identiques, mais espacés d'au moins 21 ms (médiane 32 ms) : ce sont de vraies mesures successives tombées sur le même pixel pendant une fixation (le fichier garde le pixel entier), pas des répétitions.

### Ménage
- **Traductions en double** : `Farm` et `Savanna` fusionnés (la ligne qui s'appliquait n'avait pas 15 des langues de l'autre : elles sont maintenant traduites) ; `Score` : la ligne appliquée, déjà la plus complète, est gardée ; `SprintFinish` et `SprintFinishMouse` : la première ligne, qui ne s'appliquait pas et avait l'anglais et le français inversés, est retirée. Plus aucune clé en double.
- **Fichiers morts retirés** : `logos/gazeplayClassicLogo.png` (inutilisé ; les tests ont leurs propres copies), `updates-popup/offline-page-*.html` (référencés nulle part). L'ancien logo `gazeplay-top-logo.png`, source du nouveau, est déplacé dans `outils/logo/` : il n'est plus livré. Le générateur reproduit à l'identique les images livrées (vérifié octet par octet).
- **Dossier `files/evals`** : il n'est plus créé à chaque lancement (évaluations de l'édition BERA, retirée). Un dossier existant n'est pas touché.

### Vérifié (Windows 11, JDK 25)
`./gradlew build smokeTest` : **416 tests, 0 échec** ; `smokeTest` 3/3 ; SpotBugs vert. Mode sombre vérifié par le mainteneur (logo et écrans).

---

## 2ak. Étape 34 — Retrait d'EyeTribe et des pilotes Linux du Tobii 4C (23/10/2026, décision du mainteneur)

Décision du mainteneur : « seul le Tobii 5 est utilisé ».

### Retiré
- **EyeTribe** : `EyeTribeGazeSource`, la valeur `eyetribe` de `EyeTracker` (le choix disparaît des réglages), `lib/EyeTribeJavaFx.jar` (fat jar de 2015 avec Guava 19) et l'extraction de son SDK au build.
- **Pilotes Linux du Tobii 4C** : leur téléchargement et leur somme de contrôle (`gradle/drivers.gradle`, `jre.gradle`), le dossier `tobiiDrivers` de la distribution Linux et la question « installer les pilotes Tobii 4C ? » du script de lancement Linux.

### Gardé exprès
- Le wrapper Tobii `TobiiStreamEngineForJava` (il sert à l'Eye Tracker 5), y compris sa bibliothèque Linux x64, incluse dans le même jar.
- La conversion de l'ancienne valeur `tobii_eyeX_4C` en `tobii` (fichiers de réglages anciens).
- `--sun-misc-unsafe-memory-access=allow` : également nécessaire au moteur de rendu de JavaFX (2u).

### Données et réglages
Aucun format de résultats ne change. Un réglage `EYE_TRACKER=eyetribe` est lu comme la souris (`Configuration`), au lieu d'une erreur à la création de l'appareil ; test `ConfigurationTest.shouldReadTheRemovedEyeTribeAsTheMouse`.

### Vérifié (Windows 11, JDK 25)
`./gradlew build smokeTest linuxDistTar` : **417 tests, 0 échec** ; `smokeTest` 3/3 ; SpotBugs vert ; l'archive Linux ne contient plus `tobiiDrivers` ni EyeTribe, et contient toujours le wrapper Tobii.

---

## 2al. Étape 35 — Souris seule, Tobii seul, ou les deux (23/10/2026, demande du mainteneur)

Constat du mainteneur : en mode `tobii`, la souris remplissait encore les indicateurs de progression. Demande : `mouse_control` = la souris seule, `tobii` = le Tobii seul, et une troisième option pour les deux.

### Fait
- **`EyeTracker`** : `mouse_control`, `tobii`, `tobii_and_mouse`, avec `usesGaze()`, `acceptsMouse()` et `fromConfigValue()` (une valeur inconnue, par exemple `eyetribe`, donne la souris).
- **Écran de jeu** : en mode `tobii`, un filtre posé sur la zone du jeu (`gamingRoot`) arrête tous les événements de la souris (`GameContextFactory.applyInputMode`). Les jeux écoutent la souris dans environ 70 fichiers, presque toujours sur leurs propres éléments, tous placés dans cette zone : un seul filtre suffit pour eux. Le bouton et le panneau de configuration, à côté de la zone du jeu, restent utilisables à la souris, comme les menus hors jeu.
- **Trois jeux** écoutent la souris sur toute la scène, avant ce filtre : Casse-briques, Follow et Gaze Race. Ils ne branchent plus leur écoute de la souris en mode `tobii`.
- **Réglages** : les trois choix s'affichent traduits (« Souris seule », « Tobii seul (regard) », « Tobii et souris »), au lieu des noms internes.
- **Valeur par défaut** : `tobii_and_mouse`, qui garde le comportement d'une nouvelle installation (l'ancien `tobii` acceptait les deux). Un réglage `tobii` déjà enregistré signifie maintenant « Tobii seul » : c'est la demande du mainteneur.
- **Statistiques** : elles écoutent la racine de la scène, au-dessus de la zone du jeu, et enregistrent donc toujours la souris, même en mode `tobii`. Aucun format ne change.
- **Écran des statistiques** (retour du mainteneur, après essai des trois modes : « tout marche ») : il ne propose que les images des entrées qui ont joué. Souris seule : l'image de la souris ; Tobii seul : celle du regard, affichées d'emblée ; Tobii et souris : les trois boutons (souris, regard, souris et regard), comme avant (`StatsContext.metricsShown`). Les trois images restent écrites dans le dossier des résultats.

### Vérifié (Windows 11, JDK 25)
`./gradlew build smokeTest` : **422 tests, 0 échec** ; `smokeTest` 3/3 ; SpotBugs vert. Tests : `EyeTrackerTest`, `GameContextFactoryInputModeTest` (souris arrêtée en mode `tobii`, transmise sinon), `ConfigurationContextTest.shouldBuildEyeTrackerChooser`, `StatsContextTest.shouldOfferOnlyTheImagesOfTheInputsUsed`.

**Vérifié par le mainteneur** avec l'Eye Tracker 5 : les trois modes et l'écran des statistiques selon le mode fonctionnent.

---

## 2am. Étape 36 — Code mort, commentaires et plateformes (26/10/2026, demande du mainteneur)

Demande du mainteneur (pendant son test de l'installeur) : retirer ce qui n'est pas utilisé (code et commentaires), commenter les fonctions qui n'en ont pas ou qui en ont besoin, vérifier que l'application fonctionne sous Windows, Linux et macOS, et dire si l'eye tracker fonctionne sur ces trois systèmes.

### Code mort retiré (vérifié : aucune référence, ni dans les tests, ni par réflexion, ni par Lombok)
- **Classes** : `GazeMotionListener` (interface jamais branchée : aucun écouteur n'était jamais prévenu) et son câblage dans `GazeDeviceManager` / `AbstractGazeDeviceManager` ; `I18NToggleButton` ; `RobotSupplier` et `ImmutableCachingSupplier` (seulement pour un champ inutilisé du gestionnaire du regard) ; la classe interne `Bloc` des cibles des bulles.
- **Méthodes et champs** jamais appelés : une quarantaine, dont les setters inutilisés de `Configuration`, `Stats.computeRoundsDurationVariance`, `GazePlayDirectories.getTempFolder`, `ConfigurationContext.resetPane` et trois méthodes privées de la page des réglages jamais appelées, `IGameContext.resetBordersToFront` (vide, appelée par 6 jeux), l'état « favori » inutilisé du menu, et des méthodes de jeux (labyrinthe, points à relier, espace, piano, course, taquin, Math101).
- **Réglage mort** : `FIRST_OPENING` (jamais lu). Une valeur déjà présente dans un `GazePlay.properties` reste dans le fichier, sans effet (même règle qu'à l'étape 32).
- **Code laissé en commentaire** : environ 150 lignes dans une quarantaine de fichiers (anciens essais, traces de débogage, blocs `/* … */`, matrice du labyrinthe, en-têtes de modèle NetBeans, `//` vides).
- **Imports inutilisés** : 87.
- Une trace de débogage oubliée (`log.info("peut etre par la")`) ; un avertissement émis à chaque changement d'écran (« Nodes not removed: 0 ») passe en niveau `debug`.
- **Gardé exprès** : `ChiData` (lu par réflexion par le tableau du khi-deux), `SystemFileManager.showFile` (pour Eval), tout le code Eval (`gazeplayEval`, `gazeplayEvalTest`, champs Eval de `Stats`) : il sera fusionné depuis `GazePlayLearning`, et le modifier ici créerait des conflits.
- **Limite** : la recherche des méthodes inutilisées repose sur leur nom (un nom présent une seule fois dans le dépôt). Une méthode inutilisée qui porte le même nom qu'une méthode utilisée ailleurs n'est pas détectée.

### Commentaires
- **1 802 commentaires Javadoc ajoutés** (640 fichiers Java modifiés) : chaque classe, interface et énumération de tous les modules a maintenant un commentaire qui dit son rôle (hors code Eval, voir ci-dessus), et les méthodes non évidentes ont le leur (les accesseurs simples et les redéfinitions n'en ont pas besoin). Les commentaires sont en anglais, comme le code existant. Les mentions d'auteur des anciens en-têtes (« Created by … », `@author`) sont gardées.
- Chaque commentaire a été écrit d'après le code ; les affirmations non évidentes (règles d'un jeu, plages de valeurs, raccourcis clavier) ont été vérifiées dans le code.
- **Commentaires faux corrigés** : `GazeEvent` (copié d'un exemple, il parlait de « LightningEvent » et « PLASMA_STRIKE »), `HeatMapGrid` (disait regard et souris dans une même grille, faux depuis la v2), `ReplayablePseudoRandom` (« entre 0 et 1 » pour une borne quelconque), `DateUtils`, `DiceRoller` (« 2 à 3 tours » : toujours 2), une trace « Try to play » à l'ouverture d'une ressource.
- **Javadoc** : `./gradlew javadoc` ne signale plus aucune erreur (liens vers des classes d'un autre module, HTML mal formé, balise `@artists` inconnue, tous antérieurs).

### Constats relevés pendant la lecture, puis corrigés (26/10/2026, demande du mainteneur)
- **Plantage possible de « Où est… ? » avec niveaux** (`WhereIsIt.chi2decision`) — *fait* : dès la 5ᵉ répétition d'un niveau, l'indice du seuil du khi-deux (`lvlReplays - 1`) sortait de la liste des 4 seuils. Un joueur restant au niveau 1 avec des réponses jugées aléatoires aurait vu le jeu planter après 40 bonnes réponses (`IndexOutOfBoundsException`, déduit du code, non reproduit). **Correction** : l'indice reste sur le dernier seuil (0,45, risque 50 %), celui qu'utilisaient déjà les 4 premières répétitions ; aucune décision qui fonctionnait ne change. Test : `WhereIsItTest.shouldKeepTheChiSquaredThresholdForManyReplays`.
- **Rejeu, options Java** — *fait* : la JVM lancée pour rejouer un fichier reçoit maintenant les mêmes options qu'une partie lancée du menu (`-Djdk.gtk.version=2` et `GazePlayLauncher.jvmOptions()`), sans quoi Java 25 avertissait de l'accès natif de JavaFX et de Tobii.
- **Rejeu, rythme** — *fait* : chaque point est rejoué à son instant enregistré depuis le début de la manche. Avant, le fil attendait après chaque point l'intervalle depuis le point précédent de la même source : avec regard et souris, les attentes s'additionnaient et le rejeu durait plus longtemps que la partie. Test : `ReplayingGameFromJsonTest`.
- **Rejeu, couleur de la traînée** — *fait* : le vert et le bleu étaient inversés (`Color.rgb(rouge, bleu, vert)`).
- **Hasard non rejouable** — *fait* pour les jeux qui ont un rejeu : Tarte à la crème (positions, `RandomPositionGenerator.createPositionCreamPie`), Bulles (le générateur passé à chaque bulle était ignoré ; le bloc du fond découvert était tiré par `Collections.shuffle`), Puissance 4 (coups de l'ordinateur ; la graine n'était pas non plus enregistrée) et Labyrinthe (personnage) utilisent maintenant le générateur rejouable de la partie. GazeRace et Simon gardent `java.util.Random` : leur lanceur ne prend pas de graine, ils n'ont pas de rejeu (la liste des jeux rejouables ne les propose pas). **Impact** : les parties de ces quatre jeux tirent leurs valeurs autrement (même loi uniforme) ; aucun format ne change ; un fichier enregistré avant ne se rejoue pas plus fidèlement qu'avant.
- **Musique d'un jeu** (`BackgroundMusicManager.playMusicAlone`) — *fait* : la musique téléchargée dans `cache/music` est maintenant lue depuis le cache (elle était téléchargée, puis relue depuis Internet). Le fichier du cache garde l'extension de l'adresse (JavaFX reconnaît le format à l'extension ; c'est probablement pour cela que le cache n'était pas lu) et son nom est en Base64 « URL-safe » (le Base64 standard peut contenir `/`, qui créait des sous-dossiers). Les fichiers déjà en cache sous l'ancien nom ne sont plus utilisés : ces musiques sont retéléchargées une fois. Tests : `BackgroundMusicManagerTest` (noms du cache, extension).
- **Réglage « Use convex hulls for AOI »** — *retiré* : il était affiché grisé et lu par rien (les enveloppes convexes ne sont pas implémentées). Retiré de la page, de `Configuration` et de la traduction ; une valeur `CONVEX_HULL_DISABLED` déjà présente dans un `GazePlay.properties` y reste, sans effet (même règle qu'à l'étape 32).
- **`ProgressPane`** (dés du jeu Dice lancés un par un) — *fait* : il réagit maintenant à la souris comme au regard ; avant, à la souris seule, ces dés ne pouvaient pas être lancés un par un. En mode « Tobii seul », la souris reste arrêtée par le filtre de la zone de jeu.
- **Mise en page de 42 commentaires** — *fait* : la suite d'un `@return` sur plusieurs lignes était coupée de travers par l'outil d'insertion ; remise en forme. Trois commentaires orphelins de `AreaOfInterest` (méthodes déplacées dans `AoiGeometry` autrefois) sont retirés.

### Plateformes (Windows, Linux, macOS)
- **Fait** : la CI du dernier commit poussé (`87692bd97`, run 39976195535) est verte sur ses 7 jobs : tests (JDK 25 et 26, Linux), lancement des 75 jeux (Linux), et **construction puis lancement réel des distributions Windows x64, Linux x64 et macOS Apple Silicon** (menu puis un jeu, runtime embarqué).
- **Fait** : les changements de cette étape sont vérifiés sous Windows 11 (voir « Vérifié »). Ils ne touchent aucun code propre à un système ; pour les voir passer sous Linux et macOS, il faut pousser la branche (la CI les lance) : **à faire après accord du mainteneur**.
- **Non vérifié, faute de machine** : Linux ARM (aarch64) et macOS Intel.

### L'eye tracker sur les trois systèmes
- **Windows x64 : oui** — vérifié par le mainteneur avec l'Eye Tracker 5 (21-23/10/2026).
- **macOS : non** — le wrapper `TobiiStreamEngineForJava` 5.0 ne contient aucune bibliothèque macOS (vérifié dans le jar : seulement `.dll` Windows et `.so` Linux), et Tobii ne fournit pas de Stream Engine macOS pour l'Eye Tracker 5. GazePlay y fonctionne à la souris.
- **Linux x64 : très probablement non** — le jar contient bien une bibliothèque Linux x64, mais jamais testée avec un appareil ; Tobii ne prend pas officiellement en charge l'Eye Tracker 5 sous Linux (pas de service Tobii ni de Tobii Experience pour le calibrage, nécessaire même sous Windows) ; les pilotes Linux du 4C ont été retirés (étape 34). Hypothèse appuyée par des recherches (aucun support officiel trouvé, témoignages d'échec), non testée faute de matériel Linux. Sans données, GazePlay continue à la souris, sans regard fantôme (R9).
- **Linux ARM : non** — aucune bibliothèque ARM dans le wrapper.

### Pistes pour faire fonctionner l'Eye Tracker 5 sous Linux et macOS (26/10/2026, pour plus tard)
Question du mainteneur : peut-on faire fonctionner l'Eye Tracker 5 sous Linux et macOS ? **Pas avec le seul code de GazePlay** : ce qui manque, ce sont les pilotes de Tobii.
- **Pourquoi (fait)** : sous macOS, Tobii ne fournit ni pilote ni logiciel pour l'Eye Tracker 5, et le wrapper ne contient aucune bibliothèque macOS. Sous Linux, le wrapper contient une bibliothèque, mais l'appareil dépend du service Tobii et de Tobii Experience (calibrage), qui n'existent que sous Windows ; Tobii ne le prend pas en charge sous Linux (témoignages d'échec). Rien n'a pu être testé : pas de Linux ni d'appareil disponibles pour un essai.

Pistes, de la moins coûteuse à la plus large :
1. **Essai sous Linux, sans changer le code** : brancher l'Eye Tracker 5 sur un PC Linux x64, lancer GazePlay en « Tobii seul » (réglage `tobii`). Si des positions arrivent, ça marche ; sinon GazePlay reste à la souris (aucun regard fantôme, R9). Coût : une demi-heure avec le matériel. **Hypothèse** : échec très probable.
2. **Passer par Talon** (logiciel tiers, propriétaire) : sa documentation annonce la prise en charge de l'Eye Tracker 5 (et du 4C) et des versions macOS et Linux, avec son propre calibrage. Côté GazePlay : une nouvelle source de regard (`GazeSource`, comme `TobiiGazeSource`) qui reçoit les positions envoyées par un script Talon (par exemple par une connexion locale), sans toucher au reste. **Non vérifié** : le fonctionnement réel de l'Eye Tracker 5 avec Talon sous macOS et Linux, sa licence et son coût ; une source non officielle (Stork.ai, mai 2026) signale que Talon pourrait abandonner Linux X11. Seule piste réaliste pour macOS, mais dépendante d'un logiciel tiers.
3. **Un autre appareil** (décision du mainteneur, car c'est un choix de matériel) : les eye trackers Tobii Pro (recherche, chers), dont le SDK fonctionne sous macOS et Linux ; ou une solution par webcam comme Beam Eye Tracker (annoncé sur Linux et macOS en 2026, bien moins précis). Il faudrait une nouvelle `GazeSource` ; l'architecture le permet (une source = une classe, voir `GazeSourceDeviceManager`).

Ordre proposé si le sujet est repris : piste 1, puis vérification de Talon (piste 2) sur une machine avec l'appareil, avant d'écrire du code.

Sources consultées : [documentation Talon](https://talonvoice.com/docs/), [Stork.ai : Talon Voice](https://www.stork.ai/fr/talon-voice), [forum SCS : Tobii 4C et 5 sous Linux](https://forum.scssoft.com/viewtopic.php?p=2061139), [configuration Talon de la communauté](https://gh.nn.ci/fidgetingbits/fidgetingbits-talon), [GamingOnLinux : Beam Eye Tracker sur Linux et macOS](https://gamingonlinux.com/2026/09/beam-eye-tracker-gets-linux-and-macos-support), [wrapper TobiiStreamEngineForJava](https://github.com/GazePlay/TobiiStreamEngineForJava).

### Vérifié (Windows 11, JDK 25)
`./gradlew build smokeTest allGamesTest` : **422 tests, 0 échec** ; `smokeTest` 3/3 ; **`allGamesTest` 75/75** (chaque jeu lancé) ; SpotBugs vert ; `javadoc` sans erreur. Relecture du diff : hors commentaires, seules des suppressions voulues et une réindentation.

Après la correction des constats (même jour) : **425 tests, 0 échec** (3 nouveaux : seuil du khi-deux, rythme du rejeu, nom du cache de musique ; `ConfigurationContextTest` suit la ligne de réglage retirée) ; `smokeTest` 3/3 ; `allGamesTest` 75/75 ; SpotBugs vert ; `javadoc` sans erreur.


---

## 2an. Étape 37 — Le menu de l'engrenage met le jeu de côté (26/10/2026, demande du mainteneur)

Constat du mainteneur (après son test réussi de l'installeur) : dans un jeu, quand le menu de l'engrenage bleu (en bas à gauche) est ouvert pour changer un réglage ou quitter le jeu, le regard et la souris continuent d'être enregistrés et d'agir sur le jeu. Demande : ne plus rien enregistrer et bloquer toute interaction avec le jeu tant que le menu est ouvert, **pour tous les jeux**.

### Avant (fait)
- Seule la souris cessait d'être enregistrée (`Stats.setConfigMenuOpen`) ; le regard continuait d'être enregistré et d'atteindre le jeu (une fixation pouvait se terminer pendant le réglage).
- Rien n'empêchait la souris ou le clavier d'atteindre le jeu : trois jeux (GazeRace, SprintFinish, SurviveAgainstRobots) écoutent même la souris et le clavier sur toute la scène.
- Bug annexe : chaque ouverture du menu ajoutait un écouteur de fermeture de plus, qui s'exécutait même menu fermé.

### Correction (dans l'écran de jeu commun : tous les jeux sont couverts, aucun jeu n'est modifié)
- **Regard** : le gestionnaire du regard se met en pause (`GazeDeviceManager.setPaused`). À l'ouverture, les nœuds sous le regard reçoivent aussitôt `GAZE_EXITED` (une fixation en cours ne se termine pas pendant le réglage) ; ensuite plus aucun événement n'est envoyé, ni au jeu ni aux statistiques, jusqu'à la fermeture du menu.
- **Souris et clavier** : à l'entrée de la scène (`GameContextFactory.blocksGameInput`, répartiteur d'événements de la scène), les événements de la souris hors du menu et ceux du clavier sont arrêtés tant que le menu est ouvert. Le menu lui-même (réglages, bouton de retour au menu) reste utilisable, ainsi que la touche « quitter » (QUIT_KEY ; touche retirée le 30/10/2026, voir `docs/suivi/REVUE_DES_JEUX.md` : depuis, tout le clavier est arrêté). Seul l'écran de jeu est concerné, pas l'écran des statistiques affiché ensuite sur la même scène.
- **Statistiques** : aucun point de regard ni de souris n'est enregistré pendant que le menu est ouvert.
- L'écouteur de fermeture du menu n'est plus ajouté qu'une fois.
- **Non changé** : le jeu n'est pas mis en pause (ses animations et le minuteur de la limite de temps continuent) : la demande portait sur les interactions et l'enregistrement.

### Ce que cela change pour les résultats
- **Plus précis** (fait) : ce que la personne regarde ou pointe pendant qu'elle règle la partie (le menu, les curseurs) n'entre plus dans les points de regard et de souris de `replayData.json`, ni dans les heatmaps, les séquences de fixation et les zones d'intérêt. Une fixation commencée sur une cible juste avant l'ouverture du menu ne peut plus se terminer pendant le réglage et compter comme une réponse.

### Limite connue : les durées comptent encore le temps passé dans le menu (non changé, à décider)
Le jeu n'étant pas mis en pause, **le temps passé dans le menu reste compté** dans :
- la **durée totale** de la partie (`lifeCycle` : `startTime`/`stopTime` de `replayData.json`, « Total Time » des `info-game.csv`) ;
- la **durée des manches**, c'est-à-dire le temps pour atteindre chaque objectif (`roundsDurationReport` : `durationBetweenGoals`, `totalAdditiveDuration` ; colonnes « Length », « Average Length », « Standard Deviation » et « shot n » des `info-game.csv` ; graphique des durées de l'écran des statistiques) ;
- la **limite de temps** des réglages (LIMITER_TIME), si elle est activée : le menu consomme du temps de jeu ;
- le **temps des points** enregistrés ensuite (`time` des points de `coordinatesAndTimeStamp`, `timeGaze` des fixations) : il reste mesuré depuis le début de la manche, avec un trou pendant l'ouverture du menu (aucun point), sans décalage.

Exemple : une personne qui passe une minute dans les réglages pendant une manche fait paraître cette manche une minute plus longue.

**Si l'on veut changer cela plus tard** (décision du mainteneur, car le sens des mesures change) :
- **Option A** — retirer le temps du menu des durées : mémoriser l'instant d'ouverture et ajouter le temps passé dans le menu à un cumul, soustrait par `LifeCycle.computeTotalElapsedDuration`, par `Stats.incrementNumberOfGoalsReached`/`notifyNextRound` (durée de la manche en cours) et par le minuteur de la limite de temps (`GameContext.updateScore`). Changement de sens des durées, donc **nouvelle version du format** (`formatVersion` 5) à documenter dans `ReplayDataFormat`. Le temps des points pourrait être laissé tel quel (le trou montre la pause) ou décalé (à trancher).
- **Option B** — mettre vraiment le jeu en pause (animations, minuteurs) pendant le menu : bien plus large, chaque jeu ayant ses propres animations et minuteurs ; à faire jeu par jeu.
- **Option C** — garder les durées telles quelles et enregistrer les ouvertures du menu (instants d'ouverture et de fermeture) dans `replayData.json`, pour que les chercheurs les retirent eux-mêmes : changement de format plus léger (un champ ajouté, `formatVersion` 5), sans changer le sens des durées existantes.

Les points de code concernés : `GameContextFactory.setMenuOpen` (ouverture et fermeture du menu), `Stats` (durées des manches et enregistrement), `LifeCycle` (durée totale), `GameContext.updateScore` (limite de temps).

### Données
Aucun format ne change. Les fichiers de résultats n'ont simplement plus de points pendant l'ouverture du menu (ils avaient ceux du regard avant).

### Tests
`GazeDispatchCharacterizationTest.shouldReleaseTheNodesAndFireNothingWhilePaused`, `GameContextFactoryMenuTest` (souris hors du menu et clavier arrêtés, touche « quitter » et menu laissés passer, rien d'arrêté menu fermé).

### Vérifié (Windows 11, JDK 25)
`./gradlew build smokeTest allGamesTest` : **429 tests, 0 échec** (4 nouveaux) ; `smokeTest` 3/3 ; `allGamesTest` 75/75 ; SpotBugs vert. **Vérifié par le mainteneur** (26/10/2026, installeur de 17:26, SHA-256 `FEAE294B…4326`, Eye Tracker 5) : menu ouvert, le jeu ne réagit plus au regard, à la souris ni au clavier ; menu refermé, tout reprend ; « tout fonctionne ».

**Fin de la modernisation** : avec cette validation, les étapes 1 à 37 sont terminées. La suite (fusion de `GazePlayLearning`, refonte graphique du menu principal, puis GazePlay 2.0) et les décisions encore ouvertes sont listées en section 9.

## 2ao. Correction après la fin : plantage aléatoire de SpaceGame (26/10/2026)

- **Fait** : la CI de `0234f6cf9` (job `all-games`, run 40358905052) a signalé SpaceGame (variante EASY) : `IndexOutOfBoundsException: Index 1 out of bounds for length 1` dans l'écouteur de collision d'un tir du vaisseau (`SpaceGame.computeBulletPlayer`). Le jeu continuait, mais l'erreur était journalisée. Bogue ancien (logique d'origine, `e886ac934`), sans lien avec l'étape 37 ; il dépend du hasard de la partie, d'où `allGamesTest` vert en local.
- **Cause (vérifiée dans le code compilé de JavaFX 21, `Parent.onProposedChange`)** : avant d'enlever un nœud de la liste, JavaFX le détache de son parent, ce qui relance les autres écouteurs de collision du même tir. Un tir qui touche deux aliens à la fois était alors retiré une seconde fois au milieu du premier retrait.
- **Correction** : le tir est retiré de l'écran juste après les vérifications de collision (`removeBulletLater`, `Platform.runLater`), pour les aliens comme pour le boss. Règles du jeu inchangées : le tir disparaît au plus une image plus tard. Aucun effet sur les résultats.
- **Vérifié** : compilation, tests et SpotBugs du module `gazeplay-games`. Pas de test qui reproduise le cas (il faut un tir sur deux aliens au même instant).
- **Risque restant** : les écouteurs de collision sont recréés à chaque image pour chaque paire tir-ennemi (code d'origine, non modifié) ; ils ne disparaissent que lorsque le ramasse-miettes les libère (l'ancien code appelait `System.gc()` en commentaire « pour enlever les ralentissements des tirs »). **Hypothèse** : un même contact peut donc être compté plusieurs fois par le boss. À revoir si SpaceGame est repris.

## 2ap. Erreurs des statistiques : format de résultats v5 (17/11/2026, vérification demandée par le mainteneur)

Vérification, demandée avant le push du 17/11/2026, de ce que les jeux comptent et de ce que l'écran des statistiques en montre (mode simple et mode avancé).

- **Fait (R14)** : `Stats.nbMistakes` commence à -1 (« le jeu ne compte pas les erreurs ») et chaque erreur l'augmente de 1. Depuis le commit `09b294c1f` (09/02/2023, #1471), un jeu devait compter une première erreur à son lancement pour partir de 0 ; seul l'ancien « Apprends les Maths » le faisait, et il ne le fait plus depuis sa revue du 10/11/2026. Résultat : **N erreurs valaient N - 1** (0 après une erreur, -1 sans erreur), à l'écran et dans `replayData.json` (`statsNbMistakes`).
- **Fait** : l'écran ne montrait les erreurs que pour les statistiques de type `SelectionGamesStats` (4 des jeux qui en comptent : Magic Potions, Apprends les Maths, Course du regard, Survivre contre des robots). Les erreurs de tous les autres (cartes, tirs, objets cachés, `Stats` simple) n'étaient jamais affichées.
- **Fait** : la famille Où est… (Trouvez l'intrus compris), Répète après moi et Pierre papier ciseaux (mode « Apprendre la règle ») ne comptaient aucune erreur, alors que leurs guides le disent ou qu'ils en ont une notion (son d'erreur, cœur perdu). La pièce (statistiques « exploration ») comptait réussites et erreurs en mode « Cherche », mais l'écran n'en montrait que le temps.
- **Correction** :
  - `Stats.countMistakes()` : un jeu qui compte les erreurs le dit à son lancement (0 jusqu'à la première) ; `incrementNumberOfMistakes()` part de 0 même sans cet appel. 23 jeux l'appellent, dans le mode où les erreurs existent (Dés : compter ; Fabrique à gâteaux : copier ; La pièce : chercher ; Pierre papier ciseaux : apprendre la règle).
  - erreurs comptées dans les 11 jeux qui n'en comptaient pas (9 Où est…, Répète après moi, Pierre papier ciseaux) ; Memory ne compte pas une paire fausse (décision du mainteneur : cela fait partie du jeu de mémoire).
  - écran (`StatsFigures`) : les erreurs pour tout jeu qui les compte, quel que soit le type de ses statistiques, en mode simple et dans les détails du mode avancé ; un jeu d'exploration avec des objectifs (La pièce, « Cherche ») montre ses chiffres et ses durées.
- **Format v5** (`ReplayDataFormat.CURRENT_VERSION = 5`) : seul le sens de `statsNbMistakes` change. Version 5 : le nombre d'erreurs (0 sans erreur pour un jeu qui les compte, -1 pour un jeu qui ne les compte pas). Versions 1 à 4 : ajouter 1 aux valeurs de 0 ou plus, sauf pour l'ancien Apprends les Maths qui comptait bien ; -1 veut dire « aucune erreur » ou « jeu qui ne compte pas ». Les fichiers existants ne sont pas réécrits. Le rejeu ne lit pas ce champ.
- **Vérifié** : tests de `Stats`, du format, de l'écran (types de jeux, simple et avancé) et des 23 jeux modifiés (370 tests, 0 échec) ; SpotBugs vert sur les modules `commons`, `results`, `core` et `games`.

## 2aq. Menu Échap refait et temps du menu hors des durées : format de résultats v6 (17/11/2026, décisions du mainteneur)

Décisions du mainteneur du 17/11/2026 : le temps passé menu ouvert n'est plus compté dans les durées (option A de 2an), passage au format v6 ; menu Échap refait d'après la maquette A (`docs/suivi/REVUE_DES_JEUX.md`, « menu Échap des parties ») ; couleur de fond et plein écran retirés du menu ; coins de l'ancien engrenage libérés.

- **Fait (durées)** : `MenuTime` (module `commons`) suit les ouvertures du menu (`Stats.setConfigMenuOpen`). Les manches sont chronométrées sur une horloge qui s'arrête menu ouvert (`MenuTime.gameClock()` dans `Stats` : `notifyNewRoundReady`, `notifyNextRound`, `incrementNumberOfGoalsToReach`, `incrementNumberOfGoalsReached`, `addRoundDuration`, début de partie). `LifeCycle` garde le temps passé dans le menu entre son début et sa fin (`menuDuration`) et le retire de `computeTotalElapsedDuration` (écran des statistiques, « Total Time » des `info-game.csv`).
- **Format v6** (`ReplayDataFormat.CURRENT_VERSION = 6`) : `lifeCycle` reçoit `menuDuration` (ms). `startTime` et `stopTime` restent les heures de l'horloge : durée de la partie = `stopTime` - `startTime` - `menuDuration`. `roundsDurationReport` (`totalAdditiveDuration`, `durationBetweenGoals`) ne compte plus le temps du menu. Les `time` des points et les `timeGaze` des fixations ne changent pas (heures de l'horloge) : rien n'étant enregistré menu ouvert, ils gardent un trou. **Impact sur les données existantes** : les fichiers des versions 1 à 5 ne sont pas réécrits ; leurs durées comprennent le temps du menu, qui ne peut pas être retrouvé (aucune trace de l'ouverture du menu dans ces fichiers). Lus par le rejeu sans `menuDuration` : leur durée est la durée entière, comme avant. GazePlay Eval (son propre format, version 1) ne change pas : il mettait déjà ses écrans en pause menu ouvert et enregistre `menu_ouvert` et `menu_ferme`.
- **Fait (menu)** : `GameMenuView` (fenêtre au centre du jeu assombri, style des menus, thèmes clair et sombre) remplace le panneau du bas (`GameContext.createControlPanel`) : Reprendre, Recommencer, Quitter la partie ; cartes Son (musique, volume de la musique, volume des sons), Jeu (durée de fixation, vitesse des éléments, taille des éléments) et Anneau de progression (taille, couleur). Mêmes réglages et mêmes raccourcis clavier qu'avant (les curseurs des anciennes commandes sont réutilisés). Rejeu d'un fichier : son et Quitter. Évaluation (`GameLifeCycle.offersGameSettings()`, qui remplace `allowsFullScreenChange()`) : volume, Reprendre, Quitter l'évaluation ; les sons et vidéos des évaluations suivent maintenant le volume des sons (ils n'en suivaient aucun). Le démarrage de la musique d'une partie, fait autrefois par le panneau de la musique, passe par `MusicControl.startTheMusicOnce()`. Trois icônes dessinées pour le projet (pause, morceau précédent, morceau suivant).
- **Coins libérés** : Où est… (bande de la question à 17 % de la hauteur, au lieu de jusqu'à 25 %, compteur des écrans à gauche), Bulles (bulles immobiles aussi dans le coin bas gauche), Opinions (commentaire seulement). Rien de réservé trouvé dans la Fleur des nombres.
- **Vérifié** : tests ciblés (`MenuTimeTest`, `StatsTest`, format, écran de jeu, `GameMenuViewTest`, Où est…, Bulles, Opinions, Course, GazePlay Eval, traductions), SpotBugs vert (`commons`, `results`, `core`, `games`), lancement réel de Course des grenouilles (`allGamesTest`). Essai du mainteneur à faire.

## 2ar. Formats de résultats réduits à v1 et v6 (20/11/2026, décision du mainteneur)

Décision du mainteneur du 20/11/2026 : la version refaite n'est utilisée qu'en bêta-test, pas en production, et rien de ce qui a été enregistré avec elle n'est gardé avant la publication de la 2.0. On ne garde donc que **deux formats** : **v1**, écrit par les versions publiées jusqu'à 1.11 (sans `formatVersion`), et **v6**, écrit par GazePlay Learning 2.0.

- **Fait** : le code ne distinguait déjà que « v1 » et « pas v1 » (inversion des coordonnées des fixations, R11, dans `ReplayDataFormat.fromFile`) ; il écrit `formatVersion` 6. Aucun changement de comportement.
- **Documentation** : la javadoc de `ReplayDataFormat` décrit les différences de la v6 par rapport à la v1 (R1, R2, R5, R6, R7, R11, R14, temps du menu), les commentaires du code et des tests parlent de la version 6 au lieu des versions 2 à 5, `CLAUDE.md` dit « corrigé en v6 » ; `ReplayDataFormatTest` vérifie la lecture d'un fichier v6 au lieu des versions 2 et 3.
- **Gardé** : le numéro 6 (revenir à 2 ferait porter le même numéro à des fichiers de bêta v2 de contenu différent). Les sections 2i, 2v, 2aj, 2ap et 2aq restent le journal des étapes ; les numéros 2 à 5 qui y figurent sont des étapes de la bêta.
- **Impact sur les données** : aucun fichier n'est réécrit. Les fichiers de bêta des versions 2 à 5 ne sont pas gardés (décision du mainteneur) ; le rejeu les lit toujours comme des fichiers v6 pour les coordonnées.

## 2as. Réglages de la partie et délais avant sélection dans `replayData.json` (23/11/2026, décision du mainteneur)

Avec le point 22 des retours de la testeuse (délai des réglages à chaque apparition de nouveaux choix, `docs/suivi/REVUE_DES_JEUX.md`), le mainteneur a demandé que les résultats disent la durée de ce délai, puisque le regard et la souris sont enregistrés pendant qu'il court. Constat : `replayData.json` n'enregistrait aucun réglage.

- **Ajouté à la v6, sans changer de numéro** (décision du mainteneur : la v6 n'est pas encore publiée, et seuls v1 et v6 existent, 2ar) :
  - `settings` : les réglages au début de la partie, `fixationLength` et `selectionDelay` en ms, `inputMode` (`mouse_control`, `tobii`, `tobii_and_mouse`), `movingFixationKept`, `animationSpeedRatio` (`GameSettings`, module `gazeplay-results`). Un réglage changé pendant la partie dans le menu Échap n'y est pas suivi ;
  - `selectionDelays` : chaque délai de la partie, `start` et `end` en ms depuis `gameStartedTime`, comme le `time` des points de `coordinatesAndTimeStamp` (`SelectionDelays`, module `gazeplay-commons`, alimenté par `GameContext.onGameStarted`, garde l'heure de l'horloge, convertie par `Stats`) ; un délai relancé pendant qu'il court reste une seule période ; un délai encore en cours à l'arrêt finit à l'arrêt.
  - **Essai du mainteneur (23/11/2026)**, La Fabrique à gâteaux, délai réglé à 2 s : `settings` juste, 4 délais de 2,0 s (un par rangée de boutons) ; 663 des 842 points de souris de la partie tombent dans les délais : l'enregistrement continue bien pendant le blocage. La première version écrivait les délais en heure de l'horloge alors que le `time` des points compte depuis `gameStartedTime` : corrigé après cet essai. Corrigé aussi dans la javadoc de `ReplayDataFormat` : elle disait le `time` des points « à l'heure de l'horloge » (seul `timeGaze` des fixations l'est).
- **Placement** : après `roundsDurationReport`, avant `fixationSequence` ; documenté dans la javadoc de `ReplayDataFormat`.
- **Impact sur les données** : des clés en plus seulement ; aucun fichier n'est réécrit ; le rejeu lit le fichier avec Gson, qui ignore les clés inconnues (`ReplayingGameFromJsonTest` passe). Les fichiers v1 n'ont aucune de ces clés.
- **GazePlay Eval** : rien à changer, `session.json` enregistre déjà les réglages de la passation, et Eval n'utilise pas le délai.
- **Tests** : `ReplayDataWriterTest.shouldWriteTheSettingsAndTheDelaysBeforeASelection`, `SelectionDelaysTest`, liste des clés de `StatsTest.shouldSaveStats`.

---

## 9. État à la fin de la modernisation (26/10/2026)

### Modernisation terminée
- Étapes 1 à 37 faites ; la dernière (menu de l'engrenage, 2an) est **vérifiée par le mainteneur** avec l'installeur Windows du 26/10/2026, 17:26 (SHA-256 `FEAE294B…4326`). L'installation réelle par l'installeur est validée (premier essai le 23/10/2026, corrections, nouveaux essais réussis le 26/10/2026 : licence lisible, français, désinstallation proposée de l'ancien GazePlay, données gardées).
- Branche **`addClaudeCode`**, dernier commit de code poussé **`0234f6cf9`**. Suite locale : 429 tests, 0 échec ; `smokeTest` 3/3 ; `allGamesTest` 75/75 ; SpotBugs vert. Les 4 stashes sont intacts.
- Plateformes : CI verte sur Windows x64, Linux x64 et macOS Apple Silicon (distributions lancées). Eye tracker : Windows x64 seulement (voir 2am).
- Poste du mainteneur : JDK 25 dans `C:\Users\arrig\.jdks\azul-25.0.4` (préfixer Gradle par `$env:JAVA_HOME = 'C:\Users\arrig\.jdks\azul-25.0.4';`). La configuration « GazePlay » d'IntelliJ utilise les jars des modules construits par Gradle : lancer un build Gradle après une modification. Inno Setup 6 est installé.

### Suite (décision du mainteneur du 26/10/2026)
1. **Fusion de `GazePlayLearning`** (Eval ; anomalie R12) : **faite le 27/10/2026, non commitée**, suivie dans [GazePlayEval.md](GazePlayEval.md) (section 12). Reste l'essai réel avec le Tobii Eye Tracker 5.
2. **Refonte graphique du menu principal.**
3. **Sortie de GazePlay 2.0** : pas de 1.12.0 ; le brouillon de notes `GazePlay-1.12.0.md` a été supprimé le 30/11/2026 (décision du mainteneur : périmé), les notes de la 2.0 seront écrites à neuf ; `CLAUDE.md` à mettre à jour à ce moment.

### Décisions encore ouvertes (documentées, à trancher par le mainteneur)
- Temps passé dans le menu de l'engrenage compté dans les durées : options A, B et C (2an).
- Eval : données personnelles et RGPD (anonymisation), règle d'arrêt (abandonnée de fait : le site ne la connaît pas). Le format des exports est maintenant celui de `docs/suivi/GazePlayEval.md` 12.4 (version 1).
- Eye Tracker 5 sous Linux et macOS : impossible avec le seul code de GazePlay (pilotes Tobii absents) ; trois pistes documentées en 2am, « Pistes pour faire fonctionner l'Eye Tracker 5 sous Linux et macOS ».

### Décisions du mainteneur en vigueur
64 bits seulement ; formats de résultats versionnés (v4) ; pas de retraitement des fichiers v1 ; une JVM par partie ; Gradle 9.8.2 ; SpotBugs seul ; licence Tobii réglée ; pas de pull request ; dossier `Documents\GazePlay_Learning` ; nom visible « GazePlay Learning », installeur à côté de GazePlay ; R13 corrigé (option 3, zones séparées par source) ; logo : lettres GAZE PLAY gardées, « Learning » en Fredoka dessous.

### Toujours ouvert, sans action prévue
R12 (dépend de la fusion), plateformes non testées faute de matériel (Linux ARM, macOS Intel).

### Précautions
- Ne jamais enchaîner `git add ; git commit ; git push` dans une seule commande PowerShell.
- Suivre les jobs de la CI, pas seulement le run (`gh api .../runs/<id>/jobs`). Un échec de `apt-get` (miroirs Ubuntu) n'est pas un échec des tests : relancer le job (`gh run rerun <id> --failed`).
- Lancer un jeu à variantes en ligne de commande demande `--variant` ; les lancements de test passent `-Dgazeplay.folder` et arrêtent les JVM des jeux.
- Un programme qui tient un sous-dossier ouvert empêche Windows de déplacer un dossier (`AccessDeniedException`, étape 29).

---

## Annexe A — Bugs produit de l'étape 1

### B1 — « Où est la forme ? » plante dans toutes les langues (corrigé)
- **Fait.** Le commit `a86cf7fe7` (26/04/2024, « changed a few translations ») a été édité avec un tableur qui a pris le point d'interrogation grec `;` pour un séparateur. Résultat dans `whereIsTheShape.csv` : une colonne vide après `ell` sur les 20 lignes, toutes les langues suivantes décalées d'une colonne, et une 23ᵉ colonne qui provoquait un `ArrayIndexOutOfBoundsException` dans `I18N`, donc l'échec du chargement du jeu.
- **Correction.** `,,` → `;,` à cet endroit. Les seules différences restantes avec la version précédant la régression sont les deux retouches anglaises voulues de ce commit (`moon`, `circle`).
- **Fait.** Les versions publiées 1.11.8 à 1.11.11 ne sont **pas** touchées. `developMain` l'est. `GazePlayLearning` ne contient pas ce commit.

### B2 — `NullPointerException` dans `StatsContext` si `variantType` est nul (corrigé)
Ne se produit qu'avec des `Stats` simulés en test (la valeur par défaut est `""`). Correction défensive, sans effet en production.

---

## Annexe B — Impact sur les données et les formats (bilan)

- **R3 (`Time` dans `*-info-game.csv`)** : valeur corrigée pour les nouvelles parties, format inchangé. Les fichiers historiques gardent le mois à la place des minutes ; les minutes se retrouvent dans le nom du fichier.
- **`GazePlay.properties`** : contenu identique, écriture atomique. Anciennes clés d'avant 1.11.1 migrées à la lecture (étape 3). Risque résiduel : un lien symbolique serait remplacé par un fichier ordinaire.
- **Format de résultats v6** (2ar, 20/11/2026 : seuls v1 et v6 existent ; v6 réunit les étapes de bêta 2i, 2v, 2aj, 2ap et 2aq : heatmaps par source et en 400 colonnes, fixations corrigées, points datés à leur lecture et sans répétition, `statsNbMistakes` compté à partir de 0, temps du menu Échap hors des durées avec `menuDuration`) : `formatVersion` dans `replayData.json` ; les fichiers v1 ne sont jamais réécrits et restent lus par le rejeu.
- **Dossier de données** (2ae, 2af) : `Documents\GazePlay_Learning`, ancien dossier déplacé (ou copié si Windows refuse) ; fichiers inchangés.
- **`argsGazeplay.txt`** (2ag) : plus lu ni écrit.
- **Nom visible** (2ah) : aucun fichier de données ne change de nom.

---

## Annexe C — Constats annexes encore ouverts

- **`multilinguism.csv`** : « Petit Ours Brun » n'a pas de traduction anglaise (exception documentée dans `TranslationFilesTest`).
- ~~**Durées et menu de l'engrenage**~~ : réglé le 17/11/2026 (format v6, 2aq) : le temps du menu n'est plus compté.
- Réglés depuis l'étape 1, pour mémoire : anciennes clés de configuration (migrées, étape 3), affichage des scores BERA (retiré avec BERA), emplacement Windows de `GazePlayArgs` (classe retirée, 2ag), tests JavaFX sans fenêtre (Monocle, étape 2), « Dossier des vidéos » et `DATA_COLLECT_AUTHORIZED` (retirés, 2ai), clés de traduction en double (2aj).
