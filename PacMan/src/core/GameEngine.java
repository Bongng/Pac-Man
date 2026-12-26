package core;

import model.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameEngine {

    public enum GameState {
        RUNNING, GAME_OVER, WON
    }

    private Maze maze;
    private Pacman pacman;
    private final List<Ghost> ghosts;
    private GameState state;
    private double frightenedTimer;
    private final Random random = new Random();

    public GameEngine() {
        this.ghosts = new ArrayList<>();
        reset();
    }

    public void reset() {
        this.maze = new Maze();
        this.pacman = new Pacman(9, 15, 0.1);
        this.ghosts.clear();
        this.ghosts.add(new Ghost("Blinky", 9, 7, 0.08));  // vor dem Haus
        this.ghosts.add(new Ghost("Pinky",  9, 9, 0.08));  // im Haus (Mitte)
        this.ghosts.add(new Ghost("Inky",   8, 9, 0.08));  // im Haus (links)
        this.ghosts.add(new Ghost("Clyde", 10, 9, 0.08));  // im Haus (rechts)
        this.state = GameState.RUNNING;
        this.frightenedTimer = 0;
    }

    public void update(double deltaSeconds) {
        if (state != GameState.RUNNING) return;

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
        Direction next = pacman.getNextDirection();
        Direction current = pacman.getDirection();

        if (next != Direction.NONE && next == current.opposite()) {
            pacman.setDirection(next);
            current = next;
        }

        if (next != Direction.NONE && next != current && isCentered(pacman) && canMove(pacman, next)) {
            snapToGrid(pacman);
            pacman.setDirection(next);
            current = next;
        }

        if (current != Direction.NONE) {
            if (canMove(pacman, current)) {
                pacman.move();
                handleTunnelWrap(pacman);
            } else {
                snapToGrid(pacman);
                pacman.setDirection(Direction.NONE);
            }
        }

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
            boolean centered = isCentered(ghost);
            boolean blocked = !canMove(ghost, ghost.getDirection());

            if (centered || blocked) {
                if (blocked) {
                    snapToGrid(ghost);
                }
                List<Direction> options = getValidDirections(ghost);
                if (!options.isEmpty()) {
                    Direction opposite = ghost.getDirection().opposite();
                    if (options.size() > 1) {
                        options.remove(opposite);
                    }
                    Direction chosen = options.get(random.nextInt(options.size()));
                    if (chosen != ghost.getDirection()) {
                        snapToGrid(ghost);
                        ghost.setDirection(chosen);
                    }
                }
            }

            if (canMove(ghost, ghost.getDirection())) {
                ghost.move();
                handleTunnelWrap(ghost);
            } else {
                snapToGrid(ghost);
            }
        }
    }

    private void snapToGrid(Entity e) {
        e.setX(Math.round(e.getX()));
        e.setY(Math.round(e.getY()));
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
        frightenedTimer = 7.0;
        for (Ghost g : ghosts) {
            g.setState(Ghost.GhostState.FRIGHTENED);
        }
    }

    private boolean isCentered(Entity e) {
        return Math.abs(e.getX() - Math.round(e.getX())) <= e.getSpeed() * 0.6
                && Math.abs(e.getY() - Math.round(e.getY())) <= e.getSpeed() * 0.6;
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

    public Maze getMaze() {
        return maze;
    }

    public Pacman getPacman() {
        return pacman;
    }

    public List<Ghost> getGhosts() {
        return ghosts;
    }

    public GameState getState() {
        return state;
    }
}