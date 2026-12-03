# MyRPG

2D RPG top-down napisane w **Java** + **libGDX**. Mapy tworzone w **Tiled**, rozgrywka oparta o questy, walkę z orkami, sklep i zapis gry.

## O grze

Gracz porusza się po wiosce i okolicach, rozmawia z NPC, zbiera przedmioty, walczy z orkami i wykonuje zadania fabularne.

Główny przebieg:

1. **Stary Miecz** — rozmowa ze starym człowiekiem, znalezienie miecza.
2. **Klucz do bramy** — odnalezienie klucza na cmentarzu i otwarcie Zakazanego Lasu.
3. **Farm orków** — walka w lesie, zbieranie złota, sklep, levelowanie.
4. **Obóz Wodzów** — strażnik, wymagany poziom, jednorazowy rajd na silniejszych orków (brutale).

## Sterowanie

| Klawisz | Akcja |
|---------|--------|
| **WASD** | Ruch |
| **Spacja** | Atak |
| **E** | Interakcja (NPC, znaki, przedmioty) / potwierdzenie |
| **I** | Ekwipunek |
| **C** | Panel postaci |
| **1–6** | Hotbar / wybór opcji dialogu |
| **Esc** | Zamknięcie UI / wyjście z trybu |

## Wymagania

- **Java 17+** (do uruchomienia z kodu lub z JAR)
- Windows / Linux / macOS (desktop LWJGL3)

## Uruchomienie z kodu

```bash
# Windows
gradlew.bat lwjgl3:run

# Linux / macOS
./gradlew lwjgl3:run
```

Albo uruchom klasę startową: `rpg.game.lwjgl3.Lwjgl3Launcher`.

## Jak dać komuś zagrac

### Gotowa paczka Windows (zalecane)

```bash
gradlew.bat lwjgl3:packageWinX64
```

Wynik znajdziesz w `lwjgl3/build/construo/` (folder z `.exe`). Spakuj do ZIP i wyślij — odbiorca **nie musi** mieć zainstalowanej Javy.

### Plik JAR (wymaga Java 17+)

```bash
gradlew.bat lwjgl3:jarWin
```

Plik: `lwjgl3/build/libs/MyRPG-1.0.0-win.jar`

```bash
java --enable-native-access=ALL-UNNAMED -jar MyRPG-1.0.0-win.jar
```

### Inne platformy

```bash
./gradlew lwjgl3:packageLinuxX64
./gradlew lwjgl3:packageMacX64
./gradlew lwjgl3:packageMacM1
```

## Struktura projektu

```
PROJEKT_JAVA_RPG/
├── assets/                 # Grafiki, mapy Tiled (.tmx), UI
├── core/                   # Logika gry (wspólna)
│   └── src/main/java/rpg/game/
│       ├── enemies/        # Orki, OrcManager, OrcBrute
│       ├── quest/          # Questy (Quest, QuestState, OrcCampQuest…)
│       ├── world/          # MapHandler, portale, kolizje
│       ├── player/         # Gracz, statystyki, walka
│       ├── npc/            # NPC i dialogi
│       ├── shop/           # Sklep
│       ├── save/           # Zapis / odczyt (save.json)
│       └── screens/        # Menu, GameScreen
└── lwjgl3/                 # Launcher desktop (LWJGL3)
```

## Ważne klasy

| Klasa | Rola |
|-------|------|
| `MapHandler` | Ładowanie mapy Tiled, render BG/FG, kolizje, obiekty |
| `PortalController` | Przejścia między mapami i blokady (quest / poziom) |
| `QuestState` | Rejestr questów |
| `OrcCampQuest` | Quest obozu wodzów |
| `OrcManager` | Spawn / respawn orków (las vs obóz) |
| `GameScreen` | Składanie rozgrywki (gracz, mapa, UI, questy) |

## Mapy (Tiled)

| Plik | Opis |
|------|------|
| `assets/maps/mainLocation.tmx` | Główna lokacja / start |
| `assets/maps/villageLocation.tmx` | Wioska + Zakazany Las (farm orków) |
| `assets/maps/orcCamp.tmx` | Obóz wodzów (jednorazowy rajd) |
| `assets/maps/interior.tmx` | Wnętrza |

Portale w warstwie **Portal** mają właściwości `cel`, `spawnX`, `spawnY`.
Dla przejść las ↔ obóz spawn liczy kod (`PortalSpawn` / `GameConfig`).

## Balans orków

- Zwykły ork (las): `core/.../enemies/Orc.java` — konstruktor (`HP`, EXP, `DMG`, prędkość)
- Brutal (obóz): `core/.../enemies/OrcBrute.java`
- Wymagany poziom na obóz: `GameConfig.ORC_CAMP_REQUIRED_LEVEL`

## Zapis gry

Postęp zapisuje się do `save.json` (pozycja, poziom, złoto, questy, ekwipunek).
Z menu: **Nowa Gra** / **Wczytaj Grę**.

## Tech stack

- Java 17
- libGDX 1.14
- Gradle (wrapper w repo)
- Tiled (mapy `.tmx`)

## Licencja / uwagi

Projekt studencki / portfolio. Assety i mapy znajdują się w katalogu `assets/`.
