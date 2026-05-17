"# Cosmic Cuisine

Cosmic Cuisine is a LibGDX-based Java game: run a space restaurant and play a falling-food "inventory" mini-game.

This README summarizes how to build, run, and package the project, and where assets are located.

Quick start
-----------
Requirements
- Java 11+ (JDK)
- Gradle (optional — the system has a local wrapper if added)

Build & run
-----------
From the project root:

```bash
# build
gradle build

# run the desktop app
gradle run
```

Distribution
------------
Create an installable folder (includes `assets`):

```bash

```

Assets
------
- All assets are in the top-level `assets/` directory (images, fonts, music).
- Gradle copies `assets` into the runtime resources via `processResources` and the distribution (`installDist`).
- If running from an IDE, set the working directory to the project root so `Gdx.files.internal("assets/...")` resolves correctly.

Project layout (high level)
---------------------------
- `src/main/java` — Java source (screens, UI, managers, entities)
- `assets/` — images, fonts, and audio used by the game
- `build.gradle` — build configuration (assets are included)

Developer notes
---------------
- Menu and music are managed in `CosmicCuisineGame`.
- Screens live under `src/main/java/com/cosmicuisine/screen/`.
- UI widgets are in `src/main/java/com/cosmicuisine/ui/` (e.g., `RoundButton`, `RoundRectButton`).

Packaging notes
---------------
- The Gradle build copies `assets` into `build/resources/main/assets/` and includes them in the distribution created by `installDist`/`distZip`.
- If you see duplicate-file errors during `jar` creation, check for duplicate filenames in `assets/`.

Troubleshooting
---------------
- If images or fonts fail to load, verify the file exists under `assets/images/` or `assets/` and that your working directory is the project root when running.
- For Gradle-related issues, run with `--stacktrace` or `--info` to get more details.

Want the README expanded?
-------------------------
I can add contributor instructions, development setup, a task list, or CI instructions — tell me what you'd like.

---

Generated/updated by automation on

