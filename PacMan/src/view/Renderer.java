package view;

import core.GameEngine;
import model.*;

import javax.swing.*;
import java.awt.*;

public class Renderer extends JPanel {
    private static final int TILE_SIZE = 32;
    private static final int HUD_HEIGHT = 40;
    private final GameEngine engine;

    public Renderer(GameEngine engine) {
        this.engine = engine;
        Maze maze = engine.getMaze();
        setPreferredSize(new Dimension(
                maze.getCols() * TILE_SIZE,
                maze.getRows() * TILE_SIZE + HUD_HEIGHT
        ));
        setBackground(Color.BLACK);
        setFocusable(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawMaze(g2);
        drawPacman(g2);
        drawGhosts(g2);
        drawHUD(g2);

        if (engine.getState() != GameEngine.GameState.RUNNING) {
            drawOverlay(g2);
        }
    }

    private void drawMaze(Graphics2D g2) {
        Maze maze = engine.getMaze();
        for (int r = 0; r < maze.getRows(); r++) {
            for (int c = 0; c < maze.getCols(); c++) {
                int x = c * TILE_SIZE;
                int y = r * TILE_SIZE;
                TileType tile = maze.getTile(c, r);

                switch (tile) {
                    case WALL -> {
                        g2.setColor(new Color(33, 33, 222));
                        g2.fillRoundRect(x + 1, y + 1, TILE_SIZE - 2, TILE_SIZE - 2, 6, 6);
                    }
                    case PELLET -> {
                        g2.setColor(new Color(255, 184, 174));
                        g2.fillOval(x + TILE_SIZE / 2 - 3, y + TILE_SIZE / 2 - 3, 6, 6);
                    }
                    case POWER_PELLET -> {
                        g2.setColor(new Color(255, 184, 174));
                        g2.fillOval(x + TILE_SIZE / 2 - 7, y + TILE_SIZE / 2 - 7, 14, 14);
                    }
                    case GHOST_HOUSE_DOOR -> {
                        g2.setColor(Color.PINK);
                        g2.fillRect(x, y + TILE_SIZE / 2 - 2, TILE_SIZE, 4);
                    }
                    default -> {}
                }
            }
        }
    }

    private void drawPacman(Graphics2D g2) {
        Pacman p = engine.getPacman();
        int px = (int) (p.getX() * TILE_SIZE);
        int py = (int) (p.getY() * TILE_SIZE);

        int startAngle = switch (p.getDirection()) {
            case RIGHT, NONE -> 45;
            case UP -> 135;
            case LEFT -> 225;
            case DOWN -> 315;
        };

        g2.setColor(Color.YELLOW);
        g2.fillArc(px + 2, py + 2, TILE_SIZE - 4, TILE_SIZE - 4, startAngle, 270);
    }

    private void drawGhosts(Graphics2D g2) {
        for (Ghost ghost : engine.getGhosts()) {
            int gx = (int) (ghost.getX() * TILE_SIZE);
            int gy = (int) (ghost.getY() * TILE_SIZE);

            if (ghost.getState() == Ghost.GhostState.FRIGHTENED) {
                g2.setColor(new Color(33, 33, 255));
            } else {
                g2.setColor(switch (ghost.getName()) {
                    case "Blinky" -> Color.RED;
                    case "Pinky" -> Color.PINK;
                    case "Inky" -> Color.CYAN;
                    default -> Color.ORANGE;
                });
            }

            // Körper + Augen
            g2.fillOval(gx + 3, gy + 3, TILE_SIZE - 6, TILE_SIZE - 6);
            g2.fillRect(gx + 3, gy + TILE_SIZE / 2, TILE_SIZE - 6, TILE_SIZE / 2 - 3);

            g2.setColor(Color.WHITE);
            g2.fillOval(gx + 8, gy + 9, 6, 6);
            g2.fillOval(gx + 18, gy + 9, 6, 6);
            g2.setColor(Color.BLACK);
            g2.fillOval(gx + 10, gy + 11, 3, 3);
            g2.fillOval(gx + 20, gy + 11, 3, 3);
        }
    }

    private void drawHUD(Graphics2D g2) {
        int y = engine.getMaze().getRows() * TILE_SIZE + 26;
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.drawString("Score: " + engine.getPacman().getScore(), 12, y);
        g2.drawString("Leben: " + engine.getPacman().getLives(), getWidth() - 95, y);
    }

    private void drawOverlay(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 170));
        g2.fillRect(0, 0, getWidth(), getHeight());

        String text = engine.getState() == GameEngine.GameState.WON ? "GEWONNEN!" : "GAME OVER";
        g2.setColor(engine.getState() == GameEngine.GameState.WON ? Color.GREEN : Color.RED);
        g2.setFont(new Font("SansSerif", Font.BOLD, 36));
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(text)) / 2;
        int y = getHeight() / 2;
        g2.drawString(text, x, y);
    }
}