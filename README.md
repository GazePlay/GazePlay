# GazePlay Learning [![CI](https://github.com/GazePlay/GazePlay/actions/workflows/ci.yml/badge.svg?branch=addClaudeCode)](https://github.com/GazePlay/GazePlay/actions/workflows/ci.yml?query=branch%3AaddClaudeCode)
GazePlay Learning is the new name of GazePlay (October 2026): same software, games and data, with a modernized code base.
All information about GazePlay can be found at [gazeplay.net](http://gazeplay.net). Download the latest version of the
game in the [releases](https://github.com/GazePlay/GazePlay/releases) tab.

## Included Games
See [here](docs/utilisateur/GAMES-EN.md) for a list of games included in the software.

## Build from Source
You can build the project from source code by cloning this repository and following the [BUILD](docs/developpeur/BUILD.md) instructions.

## Build the Windows installer (.exe)
The Windows installer (`setup` program) is made on a Windows PC, from the source code as it is on your disk
(changes not yet committed included).

What you need, once:
- **JDK 25** (for example Azul Zulu 25). Gradle itself is downloaded by `gradlew`, nothing else to install.
- **Inno Setup 6**, free, from [jrsoftware.org](https://jrsoftware.org/isdl.php), installed in its default folder
  (`C:\Program Files (x86)\Inno Setup 6`), where Gradle looks for `ISCC.exe`.

Then, in PowerShell, at the root of the repository (replace the path by the folder of your JDK 25; not needed if
`java -version` already gives 25):

```powershell
$env:JAVA_HOME = 'C:\path\to\jdk-25'; .\gradlew generateWindowsInstaller
```

The command:
1. compiles the application and builds the Windows distribution, with its own Java runtime (Azul Zulu 25 with
   JavaFX, downloaded the first time and checked by its SHA-256 sum, see `gradle/jre.gradle`): the person who installs
   GazePlay Learning has nothing else to install;
2. unzips it into `build/` and prepares the Inno Setup script (`gradle/innosetup/setup.iss.skel`, into
   `build/innosetup/setup.iss`);
3. runs Inno Setup, which writes the installer to
   `build/distributions/gazeplay-learning-windows-x64-<version>-installer.exe`.

It takes a few minutes (more the first time, for the downloads). The installer puts GazePlay Learning in its own
folder, with shortcuts that start it without a terminal window; it can be installed next to a former GazePlay.

Other ways:
- without Inno Setup, with Docker Desktop: `.\gradlew generateWindowsInstallerInDocker`;
- only the `.zip` archive, to unzip and start with `bin\gazeplay-learning-windows.bat`: `.\gradlew windowsDistZip`.

More details on the build and the other platforms: [BUILD](docs/developpeur/BUILD.md).

## Contribute
Please refer to the [Contribution Guidelines](CONTRIBUTING.md).

## Versions
Last updated on 12/02/2026<br>
JDK -> Java 25 (needed to build)<br>
Java runtime bundled with the distributions -> Azul Zulu 25.0.5.1 with JavaFX 25.0.5, supported until 2033<br>
JavaFX at compile time -> API 21.0.13.1 (the oldest supported one: the version without runtime needs JavaFX 21 or newer)<br>
Gradle -> 9.9.3 (`gradlew` downloads it)<br>
All library versions are in [gradle/libs.versions.toml](gradle/libs.versions.toml).<br>
Setting up the project in IntelliJ IDEA (in French): [INTELLIJ.md](docs/developpeur/INTELLIJ.md)

## Maintenance
The workflow `.github/workflows/project-check-reminder.yml` opens an issue every February 1 and August 1, as a
reminder to check the state of the dependencies, Gradle, the JDK and JavaFX.<br>
The workflow `.github/workflows/ci.yml` checks each push: SpotBugs, tests under JDK 25 and 26, launch of every game,
build and real launch of the Windows, Linux and macOS distributions.

## Release
A release is made by hand, in the **Actions** tab of the project on GitHub: run the workflow **Release GazePlay**
(`release.yml`) and choose the part of the version number to increase (major, minor or patch).

## License
GazePlay Learning is free software, under the [GNU General Public License version 3 or any later version](LICENSE)
(GPL-3.0-or-later). The fonts (SIL Open Font License 1.1), the icons of the menus (Apache License 2.0) and some images
(OpenMoji, CC BY-SA 4.0) keep their own license: see the licence shown by the application
([gradle/templates/licence.txt](gradle/templates/licence.txt)) and the `dependency-license` folder of the
distributions for the libraries.
