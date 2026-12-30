# Space Adventure 3398

A Java desktop arcade shooter built with Swing. The game includes a player ship, alien waves, a menu, settings, and a scoreboard.

## Requirements

- Java 21 JDK

The Gradle wrapper is included, so a separate Gradle installation is not required.

## Run

From the repository root:

```sh
./gradlew run
```

On Windows, use `gradlew.bat run`.

## Build and test

```sh
./gradlew build
./gradlew test
```

## Download a release

Download the installer for your operating system from the project's GitHub Releases page:

- Windows: `.msi`
- macOS: `.dmg`
- Debian/Ubuntu Linux: `.deb`

Installers include a Java runtime. macOS builds are currently unsigned, so Gatekeeper may
require opening the app with Control-click and choosing **Open**.

The application entry point is `SpaceAdventure3398.GameRunner`.
High scores are stored in `.space-adventure-3398/topScores.txt` under your home directory,
independent of the directory used to launch the game. Existing `topScores.txt` files in
the launch directory are copied there the first time, without changing the original file.

## Controls

- Escape exits fullscreen mode to a window.
- Left and right arrow keys move the ship.
- Hold Space to fire.
- P pauses and resumes the game.
