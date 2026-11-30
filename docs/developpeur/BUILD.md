# Build instructions

Commands are given for the Unix shell (`./gradlew`); on Windows use `gradlew` instead.

## Prerequisites

- A JDK 25 or newer (the CI uses Azul Zulu 25 and 26). The code is compiled for Java 25 (`options.release = 25`)
  whatever the JDK; with an older JDK the build stops at once with an explicit message.
- Nothing else: the Gradle wrapper (Gradle 9.8.2, checksum pinned in `gradle/wrapper/gradle-wrapper.properties`)
  downloads Gradle. All versions of libraries and plugins are in [gradle/libs.versions.toml](../../gradle/libs.versions.toml).

## Compile and test

```
./gradlew compileJava compileTestJava
./gradlew :gazeplay-results:test :gazeplay-gaze:test :gazeplay-commons:test :gazeplay-games-commons:test :gazeplay-core:test :gazeplay-games:test
```

- The tests are **hermetic**: Gradle points `user.home` and the GazePlay folder (`-Dgazeplay.folder`) to
  `build/test-home`, recreated at each run. Do not run them from an IDE without these
  properties: they would read and write your real GazePlay folder (`Documents/GazePlay_Learning`), and could move it.
- JavaFX runs **without any window** (Monocle). Add `-Pgui` to see the windows while debugging.
- The test JVMs of the modules run one at a time (concurrent JavaFX test JVMs made the toolkit crash now and then).
- The video recording tests use `java.awt.Robot` and need a display: on a Linux machine without screen, use
  `xvfb-run ./gradlew ...`.

Launch smoke test: starts the real application in a child JVM (menu, then a game) and checks that it keeps running
without error:

```
./gradlew :gazeplay-core:smokeTest
```

Every game of the catalog, each in its own JVM, with its first variant (about 7 minutes, 4 games at a time). For an
occasional failure, one game can be launched several times; a crash report of the JVM (`hs_err_pid*.log`) is shown in
the message of a failed launch:

```
./gradlew :gazeplay-core:allGamesTest
./gradlew :gazeplay-core:allGamesTest -PallGamesOnly=Connect4 -PallGamesRepeat=40
```

Faster repeated builds while developing: add `--configuration-cache` (supported by compilation and tests; not by the
packaging tasks, because of the license report plugin).

Coverage report (JaCoCo): `./gradlew :gazeplay-commons:jacocoTestReport`, then open
`gazeplay-commons/build/reports/jacoco/test/html/index.html`.

## Static analysis

```
./gradlew spotbugsMain
```

SpotBugs runs on every module and fails the build on any finding; intended exceptions are listed, with their reason, in
the `spotbugs-exclude.xml` file of each module. PMD was removed in October 2026: it failed on many old violations, was
not part of the CI and overlapped with SpotBugs.

## Run GazePlay from the sources

```
./gradlew run
./gradlew run --args="--default-user --game WhereIsTheShape --variant DimensionDifficultyGameVariant:2:2:Easy"
./gradlew run --args="--help"
```

or run `net.gazeplay.GazePlayLauncher` from the IDE (IntelliJ: see [INTELLIJ.md](INTELLIJ.md), with ready-made run configurations in `.run/`) (the runtime classpath of `gazeplay-core` includes the games).
This uses your real GazePlay folder, `Documents/GazePlay_Learning` (profiles, settings, results); a former
`~/GazePlay` folder is moved there at the first start. Options: `--default-user`, `--user <name>`,
`--game <nameCode>`, `--variant <variant>`, `--width <w> --height <h>`, `--random-game`, `--replayJsonFile <file>` (the AFSR and BERA editions were removed in October 2026).

## Distributions

The distributions bundle a Java runtime: Azul Zulu 25 with JavaFX, 64 bits only (Windows x64, Linux x64, Linux ARM
aarch64, macOS x64 and Apple Silicon; the 32 bits builds were dropped in October 2026). Download and extract them once:

```
./gradlew downloadAndExtractJREs
```

- The archives are cached in `~/.m2/repository/jre` under their own versioned name, and their **SHA-256 is checked**
  after each download ([gradle/jre.gradle](../../gradle/jre.gradle)). To change the runtime version, update in the same
  change the version and all the checksums in `gradle/jre.gradle`.
- JavaFX: the code is compiled and tested against JavaFX 21 (`javafx` in `gradle/libs.versions.toml`), the oldest
  version it supports, so that it also runs with the JavaFX of the system (no-JRE distribution: Java 25 and JavaFX 21
  or newer). There is no Monocle 25 for the window-less tests, hence JavaFX 21 and not 25. The bundled Zulu
  runtimes ship a newer JavaFX (25.0.4 in Zulu 25.0.4.1, see `lib/javafx.properties` of the runtime), with their own
  media plugins: launch a distribution with its runtime after a runtime update. The distributions with a runtime
  therefore leave out the JavaFX 21 jars (`compileTimeJavaFxJars` in `build.gradle`); only the no-JRE distribution
  ships them.
- Build one distribution, e.g. `./gradlew windowsDistZip`, `./gradlew linuxDistTar`, `./gradlew noJREDistZip`, or all
  of them with `./gradlew packageApp`. They are written to `build/distributions`, named `gazeplay-learning-<platform>-<version>`
  (`distributionName` in `build.gradle`; the Gradle projects keep their `gazeplay` names).
- Each distribution only ships the ffmpeg binary (JAVE, used for the AOI videos) of its own platform.
- The launch scripts are in `gazeplay-dist/src/main/bin`; the licenses of the shipped libraries are generated by
  `./gradlew generateLicenseReport` into `build/reports/dependency-license` (included in the distributions).

The Windows installer is built with Inno Setup 6 (`./gradlew generateWindowsInstaller`) or in Docker
(`./gradlew generateWindowsInstallerInDocker`). It installs GazePlay Learning in its own folder
(`AppId=GazePlayLearning`), next to a former GazePlay.

The logo images (`logos/gazeplay-learning-top-logo.png`, `GazePlayLetters/learning.png`) are built by
`outils/logo/make_logo.py`, with the Fredoka font (SIL Open Font License 1.1, see `outils/logo/Fredoka-OFL.txt`).

The menus ship two fonts, Andika and Fredoka (SIL Open Font License 1.1), and draw Material Symbols icons (Apache
License 2.0). Their licenses and origin are in `gazeplay-core/src/main/resources/data/fonts` (`README.txt`) and
`data/icons`, inside the jar of the distributions.

Captures of the menus without window, in light and dark, at 800, 1366 and 1920 pixels wide, to compare their look
before and after a change: `./gradlew :gazeplay-core:menuScreenshots -Plabel=<name>` (into
`gazeplay-core/build/menu-screenshots/<name>`).

## Release

```
./gradlew clean
./gradlew release
```

Follow the on-screen instructions. The release fails if changes are not committed or pushed. The GitHub workflow
`release.yml` does the same on demand, including the download of the runtimes.
