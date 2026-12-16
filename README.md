# Baker's Dozen

A bakery-themed tower defense game written in Scala with a ScalaFX graphical interface. Build towers along a path to stop waves of doughnuts, croissants and ice creams from reaching the end. 

# Screenshots
![Level Selection](/Screenshots/LevelSelect.png)
![Difficulty Selection](/Screenshots/DifficultySelect.png)
![Level View](/Screenshots/LevelView.png)
![Build Menu](/Screenshots/BuildView.png)
![Upgrade Menu](/Screenshots/UpgradeView.png)
![Pause Menu](/Screenshots/PauseView.png)
![Win Menu](/Screenshots/WinView.png)
![Lose Menu](/Screenshots/LostView.png)

Solo project for a course at Aalto University, 2026 (about 100-110 hours).
All sprites drawn by me.

## Gameplay

- **Goal:** survive every wave without letting 10 enemies reach the end of the path.
- **Money:** earned by destroying enemies and spent on building and upgrading towers.
- **Levels:** three levels (Doughnut Domain, Croissant Canyon, Ice Cream Island), each playable on two difficulties: *Medium Roast* and *Burnt*.
- **Achievements:** four stars per level: normal win, hard win, win without selling any tower, and win without taking damage. Progress is saved between sessions.

### Towers

| Tower | Role |
|---|---|
| Sprinkle Gun | Fast-firing single-target damage |
| Piping Bag | Slows enemies |
| Rolling Pin | Rolls over up to six enemies in a line |
| Flour Mortar | Area damage |
| Egg Timer | Boosts nearby towers when activated (cannot be upgraded) |

All other towers can be upgraded twice, up to level 3, and sold for money.

| Level select | Difficulty | Building a tower |
|---|---|---|
| ![Level select](docs/screenshots/level-select.png) | ![Difficulty](docs/screenshots/difficulty.png) | ![Build menu](docs/screenshots/build-menu.png) |

## Running the game

Requirements: JDK [version], sbt [version].

```bash
git clone https://github.com/antonsevon/BakersDozen.git
cd BakersDozen
sbt run
```

You can also start the game from the `Main` object in your IDE. The game is controlled entirely with the mouse.

## Technology

- Scala [version] and ScalaFX for the game and graphical interface
- uPickle / uJson for reading and writing JSON
- sbt for building

## Architecture

The code is split into five packages:

| Package | Responsibility |
|---|---|
| `engine` | `GameWorld` (game state, rules and the update loop), `Renderer`, `WaveManager`, `InputHandler` |
| `entities` | `Player`, plus `Enemy`, `Tower` and `Projectile` traits that each tower, enemy and projectile type extends |
| `map` | `MapManager`, `TileGrid` and `Tile`: loading levels and maintaining the grid |
| `ui` | `BuildMenu`, `TowerMenu` and `HealthBar` |
| `utilities` | `Achievement`, `Config`, `Save` and `Sprites` |

`Main` starts the application, manages the window and connects the input handler to the game world. The game logic is updated 60 times per second, and the renderer reads the game state to draw each frame. The full UML diagram is in the [project document](docs/BakersDozen_project_document.pdf) (in Finnish).

## Technical highlights

- **Vector-based enemy movement.** Each enemy moves toward the next waypoint along a normalized direction vector, which gives smooth, pixel-level movement and natural turns. Because the paths are fixed, this is lighter than grid-based pathfinding.
- **Range-based targeting.** Towers use Euclidean distance to find enemies in range. Flour Mortar checks all enemies against the blast radius, and Egg Timer checks which towers are inside its area.
- **Trait-based design.** Shared behavior for towers, enemies and projectiles lives in traits, so each new type only adds its own logic.
- **Data-driven levels.** Levels are JSON files containing an ASCII tile layout, enemy path waypoints and wave definitions. A new level can be created by copying a file and registering it in `Main`, with no other code changes.
- **Persistent progress.** Achievements are stored in `achievements.json`, which is created on first launch.
- **Chosen data structures.** `mutable.Buffer` for entities that change constantly, `Array` for fixed animation frames, `Seq` for immutable waypoints, and a 2D grid so a mouse click maps directly to a tile.

### Level file format

```json
{
  "level": 1,
  "rows": 9,
  "cols": 16,
  "layout": [ "UUUUUUUUUUUUUUUU", "U####O---######U", "..." ],
  "path": [[1,1], [4,1], [4,7], [9,7], [9,1], [14,1], [14,8]],
  "waves": [
    { "delay": 2.7, "waveDifficulty": 38, "enemyType": ["doughnut", "croissant", "icecream"] }
  ]
}
```

Layout characters: `-` buildable grass, `#` enemy path, `O` single-tile obstacle, `B` top-left corner of a 2x2 obstacle, `U` barricade tile at the edges.

## Testing

Testing was mostly manual: the logic was checked in the Scala REPL and with print statements early on, and the game was later tested through the GUI (click handling, popup menus, wave timing, balance and upgrades on both difficulties). Corrupted JSON files and renamed image files were used to confirm that the game does not crash on bad data.

There are no automated unit tests yet.

## Known limitations and future work

- Add automated tests (ScalaTest) for the core algorithms: movement, targeting and damage.
- Separate game logic updates from rendering. The update speed is currently tied to the frame rate, so very slow machines also slow down the game.
- Add a main menu, settings and sound effects.
- Show on-screen error messages for corrupted data and out-of-bounds clicks. These are currently printed to the console.
- Obstacles are permanent. Destructible obstacles were planned but dropped in favor of balancing the towers.

## Credits and AI use

- The JSON handling follows the tutorial *Reading and Writing JSON String with uPickle on Scala3* by Luqman Abdul Mushawwir.
- AI assistance was used for the `Save` class methods and for the window listeners that keep the aspect ratio constant when resizing. These sections are marked in the code.
- Level thumbnails from Adobe Stock Photos
