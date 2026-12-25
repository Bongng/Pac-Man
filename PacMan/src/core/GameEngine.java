package core;

import model.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameEngine {

    public enum GameState {
        RUNNING, GAME_OVER, WON
    }

    private final Maze maze;
    private final Pacman pacman;
    private final List<Ghost> ghosts;
    private GameState state;
    private double frightenedTimer; // Restzeit für Power-Pellet in Sekunden
    private final Random random = new Random();

    public GameEngine() {
        this.maze = new Maze();
        // Startpositionen passend zum DEFAULT_LAYOUT (Spalte, Zeile, Geschwindigkeit)
        this.pacman = new Pacman(9, 15, 0.1);
        this.ghosts = new ArrayList<>();
        this.ghosts.add(new Ghost("Blinky", 9, 7, 0.08));
        this.ghosts.add(new Ghost("Pinky", 9, 9, 0.08));
        this.state = GameState.RUNNING;
        this.frightenedTimer = 0;
    }

    // Wird einmal pro Frame von deiner Game Loop aufgerufen (z.B. 60x pro Sekunde)
    public void update(double deltaSeconds) {
        if (state != GameState.RUNNING) return;

        // Timer für Power-Pellet herunterzählen
        if (frightenedTimer > 0) {
            frightenedTimer -= deltaSeconds;
            if (frightenedTimer <= 0) {
                for (Ghost g : ghosts) {
                    if (g.getState() == Ghost.GhostState.FRIGHTENED) {
                        g.setState(Ghost.GhostState.CHASE);
                    }
                }
            }
        }

        updatePacman();
        updateGhosts();
        checkGhostCollisions();

        if (maze.getPelletsRemaining() == 0) {
            state = GameState.WON;
        }
    }

    private void updatePacman() {
        // 1. Prüfen, ob Pac-Man in die gewünschte (gepufferte) Richtung abbiegen kann
        Direction next = pacman.getNextDirection();
        if (next != Direction.NONE && isCentered(pacman) && canMove(pacman, next)) {
            pacman.setDirection(next);
        }

        // 2. Bewegen, falls der Weg in die aktuelle Richtung frei ist
        if (canMove(pacman, pacman.getDirection())) {
            pacman.move();
            handleTunnelWrap(pacman);
        } else if (isCentered(pacman)) {
            pacman.setDirection(Direction.NONE);
        }

        // 3. Punkte einsammeln
        int col = (int) Math.round(pacman.getX());
        int row = (int) Math.round(pacman.getY());
        TileType tile = maze.getTile(col, row);

        if (tile == TileType.PELLET) {
            maze.clearTile(col, row);
            pacman.addScore(10);
        } else if (tile == TileType.POWER_PELLET) {
            maze.clearTile(col, row);
            pacman.addScore(50);
            activatePowerPellet();
        }
    }

    private void updateGhosts() {
        for (Ghost ghost : ghosts) {
            // Einfache KI: An Gitter-Zentren eine neue freie Richtung wählen (nicht sofort umdrehen)
            if (isCentered(ghost) || !canMove(ghost, ghost.getDirection())) {
                List<Direction> options = getValidDirections(ghost);
                if (!options.isEmpty()) {
                    // Vermeide es, sofort umzudrehen, außer es ist eine Sackgasse
                    Direction opposite = ghost.getDirection().opposite();
                    if (options.size() > 1) {
                        options.remove(opposite);
                    }
                    ghost.setDirection(options.get(random.nextInt(options.size())));
                }
            }

            if (canMove(ghost, ghost.getDirection())) {
                ghost.move();
                handleTunnelWrap(ghost);
            }
        }
    }

    private void checkGhostCollisions() {
        for (Ghost ghost : ghosts) {
            double dist = Math.hypot(pacman.getX() - ghost.getX(), pacman.getY() - ghost.getY());
            if (dist < 0.6) {
                if (ghost.getState() == Ghost.GhostState.FRIGHTENED) {
                    pacman.addScore(200);
                    ghost.resetPosition();
                } else {
                    pacman.loseLife();
                    if (pacman.getLives() <= 0) {
                        state = GameState.GAME_OVER;
                    } else {
                        pacman.resetPosition();
                        ghosts.forEach(Ghost::resetPosition);
                    }
                    break;
                }
            }
        }
    }

    private void activatePowerPellet() {
        frightenedTimer = 7.0; // 7 Sekunden lang blau
        for (Ghost g : ghosts) {
            g.setState(Ghost.GhostState.FRIGHTENED);
        }
    }

    private boolean isCentered(Entity e) {
        return Math.abs(e.getX() - Math.round(e.getX())) < 0.12
                && Math.abs(e.getY() - Math.round(e.getY())) < 0.12;
    }

    private boolean canMove(Entity e, Direction dir) {
        if (dir == Direction.NONE) return false;
        int nextCol = (int) Math.round(e.getX()) + dir.dx;
        int nextRow = (int) Math.round(e.getY()) + dir.dy;
        return !maze.isWall(nextCol, nextRow);
    }

    private List<Direction> getValidDirections(Entity e) {
        List<Direction> valid = new ArrayList<>();
        for (Direction d : new Direction[]{Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT}) {
            if (canMove(e, d)) valid.add(d);
        }
        return valid;
    }

    private void handleTunnelWrap(Entity e) {
        if (e.getX() < -0.5) e.setX(maze.getCols() - 0.5);
        else if (e.getX() > maze.getCols() - 0.5) e.setX(-0.5);
    }

    // Getter für die View / den Renderer
    public Maze getMaze() { return maze; }
    public Pacman getPacman() { return pacman; }
    public List<Ghost> getGhosts() { return ghosts; }
    public GameState getState() { return state; }
}