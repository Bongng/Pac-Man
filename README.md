# Pac-Man (Java Swing)

Eine objektorientierte Umsetzung des Klassikers **Pac-Man** in Java mit Swing. Das Projekt trennt strikt zwischen Spiellogik (`core`), Datenmodell (`model`) und grafischer Darstellung (`view`).

## Features

- **Labyrinth-Engine:** Gitterbasiertes 2D-Labyrinth (`String[]`-Layout) mit Wänden, Pellets, Power-Pellets, Geisterhaus-Tür und Tunnel-Wrapping an den Seitenrändern.
- **Flüssige Steuerung:** Eingabe-Puffer (`nextDirection`), sodass Richtungswechsel schon kurz vor einer Kreuzung vorgemerkt werden.
- **Geister-Zustände:** Unterstützung für `CHASE`, `SCATTER`, `FRIGHTENED` (verwundbar nach einem Power-Pellet) und `EATEN`.
- **Game Loop & HUD:** 60-FPS-Loop über einen Swing-`Timer` mit Live-Anzeige für Score und verbleibende Leben sowie Game-Over-/Gewonnen-Overlay.

## Projektstruktur

```text
src/
 ├── core/
 │    ├── Main.java          # Einstiegspunkt der Anwendung
 │    ├── GameEngine.java    # Game Loop, Kollisionen, Score & Spielzustand
 │    └── InputHandler.java  # Tastatursteuerung (Pfeiltasten & WASD)
 ├── model/
 │    ├── Direction.java     # Enum für Bewegungsrichtungen & Gegenrichtungen
 │    ├── Entity.java        # Abstrakte Basisklasse für Spielfiguren
 │    ├── Pacman.java        # Spieler-Klasse (Eingabe-Puffer, Leben, Score)
 │    ├── Ghost.java         # Geister-Klasse mit Zustandsautomat
 │    ├── TileType.java      # Enum für Feldtypen im Labyrinth
 │    └── Maze.java          # 2D-Array-Labyrinth & Level-Parser
 └── view/
      ├── GameWindow.java    # Hauptfenster & Timer-Steuerung
      └── Renderer.java      # Zeichnet Labyrinth, Figuren, HUD & Overlays
```

## Voraussetzungen

- **Java JDK 17 oder höher** (wegen Switch-Expressions und `yield`).
- Keine externen Bibliotheken oder Frameworks erforderlich (nutzt ausschließlich Standard-JDK und Swing).

## Kompilieren & Ausführen

Im Projektverzeichnis ausführen:

```bash
# Alle Java-Dateien in den Ordner 'out' kompilieren
javac -d out src/core/*.java src/model/*.java src/view/*.java

# Spiel starten
java -cp out core.Main
```

*(Alternativ kannst du den Ordner `src` in deiner IDE wie IntelliJ IDEA oder VS Code als Sources Root öffnen und `core.Main` direkt starten.)*

## Steuerung

| Taste | Aktion |
| :--- | :--- |
| `↑` / `W` | Nach oben bewegen |
| `↓` / `S` | Nach unten bewegen |
| `←` / `A` | Nach links bewegen |
| `→` / `D` | Nach rechts bewegen |

## Punktesystem

- **Pellet (`.`):** +10 Punkte
- **Power-Pellet (`o`):** +50 Punkte (Geister werden für 7 Sekunden blau und verwundbar)
- **Geist fressen (im `FRIGHTENED`-Modus):** +200 Punkte

## Mögliche Erweiterungen

- Individuelles Zielverhalten für Blinky, Pinky, Inky und Clyde (z. B. über das Strategy-Pattern)
- Mund-Animation für Pac-Man während der Bewegung
- Neustart-Taste (`R` oder `Leertaste`) nach *Game Over* / *Gewonnen*
- Soundeffekte über `javax.sound.sampled`
- Laden mehrerer Level aus externen `.txt`-Dateien