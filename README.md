# GazePlay Learning [![build status](https://secure.travis-ci.org/GazePlay/GazePlay.png)](http://travis-ci.org/GazePlay/GazePlay)<!-- [![codecov](https://codecov.io/gh/schwabdidier/GazePlay/branch/master/graph/badge.svg)](https://codecov.io/gh/schwabdidier/GazePlay)-->
GazePlay Learning is the new name of GazePlay (October 2026): same software, games and data, with a modernized code base.
All information about GazePlay can be found at [gazeplay.net](http://gazeplay.net). Download the latest version of the
game in the [releases](https://github.com/GazePlay/GazePlay/releases) tab.

## Included Games
See [here](docs/utilisateur/GAMES-EN.md) for a list of games included in the software.

## Build from Source
You can build the project from source code by cloning this repository and following the [BUILD](docs/developpeur/BUILD.md) instructions.

## Contribute
Please refer to the [Contribution Guidelines](CONTRIBUTING.md).

## Update
Last updated on 10/22/2026<br>
JDK and bundled JRE -> Java 25 (Azul Zulu 25.0.4.1), supported until 2033<br>
JavaFx -> 25 in the bundled runtime, 21 API at compile time<br>
Gradle -> 9.8.2<br>
Setting up the project in IntelliJ IDEA (in French): [INTELLIJ.md](docs/developpeur/INTELLIJ.md)

## Maintenance
Check the workflow "project-check-reminder.yml", it is a workflow which allows us to recall all February 1 and August 1 of each year by creating an outcome to check the state of our dependencies, Gradle, JDK and Javafx.<br>
You can find the file in .github/workflow/project-check-reminder.yml

## Release
To make a release, this happens manually in the Actions tab on the Restity Github of the project.<br>
Just throw it and choose the number to modify for the release (major, minor or patch)

## License
GazePlay Learning is free software, under the [GNU General Public License version 3 or any later version](LICENSE)
(GPL-3.0-or-later). The fonts (SIL Open Font License 1.1), the icons of the menus (Apache License 2.0) and some images
(OpenMoji, CC BY-SA 4.0) keep their own license: see the licence shown by the application
([gradle/templates/licence.txt](gradle/templates/licence.txt)) and the `dependency-license` folder of the
distributions for the libraries.
