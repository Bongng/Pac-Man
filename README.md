# Pac-Man

Eine klassische **Pac-Man**-Implementierung in Java mit Swing, Anti-Aliasing-Grafik und skalierbarem Spielfeld.

## Features

- **Dynamisch skalierbares Spielfeld:** Die Kachelgröße passt sich automatisch der Fenstergröße an (`Renderer`), inklusive zentrierter Darstellung.
- **Reaktionsschnelle Steuerung:** Gepufferte Richtungseingaben (`nextDirection`) sorgen dafür, dass Kurven flüssig genommen werden, sobald Pac-Man zentriert auf einer Kachel steht.
- **Geister-KI & Zustände:** Vier Geister (`Blinky`, `Pinky`, `Inky` und `Clyde`) mit verschiedenen Zuständen (`CHASE`, `SCATTER`, `FRIGHTENED`, `EATEN`).
- **Power-Pellets:** Schalten die Geister für **7 Sekunden** in den `FRIGHTENED`-Modus (verlangsamt, blau gefärbt und fressbar für Bonuspunkte).
- **Tunnel-Wrap:** Verlassen Pac-Man oder ein Geist das Spielfeld seitlich, erscheinen sie auf der gegenüberliegenden Seite wieder.
- **HUD & Overlays:** Anzeige von Punktestand und Leben, Endbildschirmen für `GEWONNEN!` und `GAME OVER` sowie einem „Nochmal spielen“-Button nach dem Sieg.

## Steuerung

| Taste | Aktion |
| --- | --- |
| `↑` / `W` | Nach oben |
| `↓` / `S` | Nach unten |
| `←` / `A` | Nach links |
| `→` / `D` | Nach rechts |

## Punkte & Regeln

- **Pellet (`.`):** +10 Punkte
- **Power-Pellet (`o`):** +50 Punkte (Geister werden für 7 s verwundbar)
- **Geist fressen (im `FRIGHTENED`-Modus):** +200 Punkte
- **Leben:** Start mit 3 Leben; bei Kollision mit einem normalen Geist geht ein Leben verloren und alle Figuren werden zurückgesetzt.
- **Sieg:** Alle Pellets und Power-Pellets wurden eingesammelt.
- **Niederlage:** Alle Leben sind aufgebraucht.

## Projektstruktur

```text
src/
├── core/
│   ├── Main.java           # Einstiegspunkt (startet GameEngine & GameWindow auf dem EDT)
│   ├── GameEngine.java     # Spielzustand, Update-Schleife, Kollisionen & Bewegungslogik
│   └── InputHandler.java   # Tastatureingaben (Pfeiltasten & WASD)
├── model/
│   ├── Direction.java      # Richtungs-Enum inkl. dx/dy und opposite()
│   ├── Entity.java         # Abstrakte Basisklasse für bewegliche Figuren
│   ├── Ghost.java          # Geist-Logik inkl. GhostState und Geschwindigkeitsanpassung
│   ├── Maze.java           # Labyrinth-Layout, Kachelzugriff und Pellet-Zähler
│   ├── Pacman.java         # Spieler-Modell (Score, Leben, gepufferte Richtung)
│   └── TileType.java       # Kacheltypen (WALL, EMPTY, PELLET, POWER_PELLET, GHOST_HOUSE_DOOR)
└── view/
    ├── GameWindow.java     # JFrame-Fenster & 60-FPS-Game-Loop (Swing Timer)
    └── Renderer.java       # JPanel für das Zeichnen von Labyrinth, Figuren, HUD & Overlays
```

## Voraussetzungen

- **Java JDK 14+** (verwendet Switch-Expressions mit Pfeilsyntax `->` und `yield`)

## Kompilieren & Starten

Navigiere in den Ordner, in dem sich die Packages `core`, `model` und `view` befinden (z. B. `src/`), und führe folgende Befehle aus:

```bash
# Kompilieren in einen Ausgabepfad (z. B. ../out)
javac -d out core/*.java model/*.java view/*.java

# Spiel starten
java -cp out core.Main
```

## Eigenes Labyrinth erstellen

In `model/Maze.java` kann ein eigenes Layout als `String[]` an den Konstruktor `new Maze(String[] layout)` übergeben werden. Verwendete Zeichen:

- `#` – Wand (`WALL`)
- `.` – Normales Pellet (`PELLET`)
- `o` – Power-Pellet (`POWER_PELLET`)
- `-` – Tür des Geisterhauses (`GHOST_HOUSE_DOOR`)
- ` ` – Leeres Feld (`EMPTY`)