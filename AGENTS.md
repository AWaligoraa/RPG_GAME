# AGENTS.md

## Cursor Cloud specific instructions

This is a Java 17 / libGDX 2D RPG game built with Gradle. There are no external services, databases, or APIs.

### Project structure

- `core/` — shared game logic (entities, screens, UI, controllers)
- `lwjgl3/` — desktop launcher (LWJGL3 backend)
- `assets/` — sprites, tile maps, UI images

### Key commands

See `README.md` for the full list. The most-used ones:

| Command | Purpose |
|---------|---------|
| `./gradlew build` | Compile all modules and produce JARs |
| `./gradlew lwjgl3:run` | Run the game (requires a display) |
| `./gradlew test` | Run unit tests (currently no test sources) |

### Running the game in a headless/cloud VM

The game requires an X display with OpenGL. In cloud agent VMs where DISPLAY=:1 is already set:

```sh
LIBGL_ALWAYS_SOFTWARE=1 ./gradlew lwjgl3:run
```

- `LIBGL_ALWAYS_SOFTWARE=1` forces Mesa software rendering, which is required since there is no GPU.
- ALSA audio errors (e.g. "Unknown PCM default") are expected and harmless — there is no sound card in the VM.
- The `gradlew` wrapper may need `chmod +x ./gradlew` on a fresh clone.

### Lint / static analysis

No dedicated linter is configured. The Gradle `build` task includes `compileJava` with incremental compilation, which catches compilation errors.

### Notes

- `gradle.properties` sets `org.gradle.logging.level=quiet` — use `--info` flag for verbose output.
- `org.gradle.daemon=false` — the daemon is intentionally disabled; each build starts a fresh JVM.
- The game UI is in Polish (e.g. "Nowa Gra" = New Game, "Wczytaj Gre" = Load Game, "Wyjscie" = Exit).
