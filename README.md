# Pac-Man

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
 │    ├── Main.java          
 │    ├── GameEngine.java    
 │    └── InputHandler.java  
 ├── model/
 │    ├── Direction.java     
 │    ├── Entity.java        
 │    ├── Pacman.java        
 │    ├── Ghost.java         
 │    ├── TileType.java      
 │    └── Maze.java          
 └── view/
      ├── GameWindow.java    
      └── Renderer.java      
```

## Voraussetzungen

- **Java JDK 17 oder höher** (wegen Switch-Expressions und `yield`).
- Keine externen Bibliotheken oder Frameworks erforderlich (nutzt ausschließlich Standard-JDK und Swing).

## Steuerung

| Taste | Aktion |
| :--- | :--- |
| `↑` / `W` | Nach oben bewegen |
| `↓` / `S` | Nach unten bewegen |
| `←` / `A` | Nach links bewegen |
| `→` / `D` | Nach rechts bewegen |
