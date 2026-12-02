# GazePlay Learning [![CI](https://github.com/GazePlay/GazePlay/actions/workflows/ci.yml/badge.svg?branch=addClaudeCode)](https://github.com/GazePlay/GazePlay/actions/workflows/ci.yml?query=branch%3AaddClaudeCode)
GazePlay Learning est le nouveau nom de GazePlay (octobre 2026) : même logiciel, mêmes jeux et mêmes données, avec un code modernisé.
Toutes les informations sur GazePlay se trouvent sur [gazeplay.net](http://gazeplay.net/fr). Téléchargez la dernière version du jeu dans l'onglet [releases](https://github.com/GazePlay/GazePlay/releases).

## Jeux inclus
Voir [ici](docs/utilisateur/JEUX-FR.md) pour obtenir la liste des jeux inclus dans le logiciel.

## Créer à partir du code source
Vous pouvez construire le projet à partir du code source en clonant ce dépôt et en suivant les instructions de [construction](docs/developpeur/BUILD.md).

## Construire l'installeur Windows (.exe)
L'installeur Windows (programme `setup`) se construit sur un PC Windows, à partir du code source tel qu'il est sur
votre disque (modifications pas encore commitées comprises).

Ce qu'il faut, une seule fois :
- **le JDK 25** (par exemple Azul Zulu 25). Gradle est téléchargé par `gradlew`, rien d'autre à installer ;
- **Inno Setup 6**, gratuit, sur [jrsoftware.org](https://jrsoftware.org/isdl.php), installé dans son dossier par
  défaut (`C:\Program Files (x86)\Inno Setup 6`), où Gradle cherche `ISCC.exe`.

Ensuite, dans PowerShell, à la racine du dépôt (remplacer le chemin par le dossier de votre JDK 25 ; inutile si
`java -version` donne déjà 25) :

```powershell
$env:JAVA_HOME = 'C:\chemin\vers\jdk-25'; .\gradlew generateWindowsInstaller
```

La commande :
1. compile l'application et construit la distribution Windows, avec son propre environnement Java (Azul Zulu 25 avec
   JavaFX, téléchargé la première fois et vérifié par sa somme SHA-256, voir `gradle/jre.gradle`) : la personne qui
   installe GazePlay Learning n'a rien d'autre à installer ;
2. la décompresse dans `build/` et prépare le script d'Inno Setup (`gradle/innosetup/setup.iss.skel`, vers
   `build/innosetup/setup.iss`) ;
3. lance Inno Setup, qui écrit l'installeur dans
   `build/distributions/gazeplay-learning-windows-x64-<version>-installer.exe`.

Comptez quelques minutes (davantage la première fois, pour les téléchargements). L'installeur met GazePlay Learning
dans son propre dossier, avec des raccourcis qui le lancent sans fenêtre de terminal ; il peut être installé à côté
d'un ancien GazePlay.

Autres possibilités :
- sans Inno Setup, avec Docker Desktop : `.\gradlew generateWindowsInstallerInDocker` ;
- seulement l'archive `.zip`, à décompresser puis lancer par `bin\gazeplay-learning-windows.bat` : `.\gradlew windowsDistZip`.

Plus de détails sur la construction et les autres plateformes : [BUILD](docs/developpeur/BUILD.md) (en anglais).

## Contribuer
Veuillez vous référer au [Guide de contribution](CONTRIBUER.md).

## Versions
Dernière mise à jour le 02/12/2026<br>
JDK -> Java 25 (nécessaire pour construire)<br>
Environnement Java livré avec les distributions -> Azul Zulu 25.0.5.1 avec JavaFX 25.0.5, maintenu jusqu'en 2033<br>
JavaFX à la compilation -> API 21.0.13.1 (la plus ancienne prise en charge : la version sans environnement Java demande JavaFX 21 ou plus récent)<br>
Gradle -> 9.9.3 (téléchargé par `gradlew`)<br>
Toutes les versions des bibliothèques sont dans [gradle/libs.versions.toml](gradle/libs.versions.toml).<br>
Configurer le projet dans IntelliJ IDEA : [INTELLIJ.md](docs/developpeur/INTELLIJ.md)

## Maintenance
Le workflow `.github/workflows/project-check-reminder.yml` ouvre un ticket chaque 1er février et 1er août, pour
rappeler de vérifier l'état des dépendances, de Gradle, du JDK et de JavaFX.<br>
Le workflow `.github/workflows/ci.yml` vérifie chaque push : SpotBugs, tests sous JDK 25 et 26, lancement de chaque
jeu, construction et lancement réel des distributions Windows, Linux et macOS.

## Publier une version
Une version se publie à la main, dans l'onglet **Actions** du projet sur GitHub : lancer le workflow **Release
GazePlay** (`release.yml`) et choisir la partie du numéro de version à augmenter (major, minor ou patch).

## Licence
GazePlay Learning est un logiciel libre, sous [licence publique générale GNU version 3 ou toute version
ultérieure](LICENSE) (GPL-3.0-or-later). Les polices (SIL Open Font License 1.1), les icônes des menus (Apache License
2.0) et certaines images (OpenMoji, CC BY-SA 4.0) gardent leur propre licence : voir la licence affichée par
l'application ([gradle/templates/licence.txt](gradle/templates/licence.txt)) et le dossier `dependency-license` des
distributions pour les bibliothèques.
