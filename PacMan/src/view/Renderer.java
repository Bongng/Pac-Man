package view;

import core.GameEngine;
import model.*;

import javax.swing.*;
import java.awt.*;

public class Renderer extends JPanel {
    private static final int DEFAULT_TILE_SIZE = 28;
    private static final int HUD_HEIGHT = 40;
    private final GameEngine engine;

    private int tileSize = DEFAULT_TILE_SIZE;
    private int offsetX = 0;
    private int offsetY = 0;

    public Renderer(GameEngine engine) {
        this.engine = engine;
        Maze maze = engine.getMaze();
        setPreferredSize(new Dimension(
                maze.getCols() * DEFAULT_TILE_SIZE,
                maze.getRows() * DEFAULT_TILE_SIZE + HUD_HEIGHT
        ));
        setBackground(Color.BLACK);
        setFocusable(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Maze maze = engine.getMaze();
        int availableWidth = getWidth();
        int availableHeight = Math.max(1, getHeight() - HUD_HEIGHT);

        tileSize = Math.max(8, Math.min(availableWidth / maze.getCols(), availableHeight / maze.getRows()));
        int mazePixelWidth = maze.getCols() * tileSize;
        int mazePixelHeight = maze.getRows() * tileSize;

        offsetX = (availableWidth - mazePixelWidth) / 2;
        offsetY = (availableHeight - mazePixelHeight) / 2;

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
                int x = offsetX + c * tileSize;
                int y = offsetY + r * tileSize;
                TileType tile = maze.getTile(c, r);

                switch (tile) {
                    case WALL -> {
                        g2.setColor(new Color(33, 33, 222));
                        g2.fillRoundRect(x + 1, y + 1, tileSize - 2, tileSize - 2, Math.max(2, tileSize / 5), Math.max(2, tileSize / 5));
                    }
                    case PELLET -> {
                        g2.setColor(new Color(255, 184, 174));
                        int size = Math.max(3, tileSize / 5);
                        g2.fillOval(x + (tileSize - size) / 2, y + (tileSize - size) / 2, size, size);
                    }
                    case POWER_PELLET -> {
                        g2.setColor(new Color(255, 184, 174));
                        int size = Math.max(6, tileSize / 2);
                        g2.fillOval(x + (tileSize - size) / 2, y + (tileSize - size) / 2, size, size);
                    }
                    case GHOST_HOUSE_DOOR -> {
                        g2.setColor(Color.PINK);
                        int h = Math.max(2, tileSize / 8);
                        g2.fillRect(x, y + (tileSize - h) / 2, tileSize, h);
                    }
                    default -> {}
                }
            }
        }
    }

    private void drawPacman(Graphics2D g2) {
        Pacman p = engine.getPacman();
        int px = offsetX + (int) Math.round(p.getX() * tileSize);
        int py = offsetY + (int) Math.round(p.getY() * tileSize);

        int startAngle = switch (p.getFacingDirection()) {
            case RIGHT, NONE -> 45;
            case UP -> 135;
            case LEFT -> 225;
            case DOWN -> 315;
        };

        g2.setColor(Color.YELLOW);
        g2.fillArc(px + 2, py + 2, tileSize - 4, tileSize - 4, startAngle, 270);
    }

    private void drawGhosts(Graphics2D g2) {
        for (Ghost ghost : engine.getGhosts()) {
            int gx = offsetX + (int) Math.round(ghost.getX() * tileSize);
            int gy = offsetY + (int) Math.round(ghost.getY() * tileSize);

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

            int pad = Math.max(1, tileSize / 10);
            g2.fillOval(gx + pad, gy + pad, tileSize - 2 * pad, tileSize - 2 * pad);
            g2.fillRect(gx + pad, gy + tileSize / 2, tileSize - 2 * pad, tileSize / 2 - pad);

            int eyeSize = Math.max(3, tileSize / 5);
            int pupilSize = Math.max(1, eyeSize / 2);
            int eyeY = gy + tileSize / 4;
            int leftEyeX = gx + tileSize / 4;
            int rightEyeX = gx + tileSize - tileSize / 4 - eyeSize;

            g2.setColor(Color.WHITE);
            g2.fillOval(leftEyeX, eyeY, eyeSize, eyeSize);
            g2.fillOval(rightEyeX, eyeY, eyeSize, eyeSize);
            g2.setColor(Color.BLACK);
            g2.fillOval(leftEyeX + pupilSize / 2, eyeY + pupilSize / 2, pupilSize, pupilSize);
            g2.fillOval(rightEyeX + pupilSize / 2, eyeY + pupilSize / 2, pupilSize, pupilSize);
        }
    }

    private void drawHUD(Graphics2D g2) {
        int y = getHeight() - 14;
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.drawString("Score: " + engine.getPacman().getScore(), offsetX + 10, y);
        String livesText = "Leben: " + engine.getPacman().getLives();
        int livesWidth = g2.getFontMetrics().stringWidth(livesText);
        g2.drawString(livesText, offsetX + engine.getMaze().getCols() * tileSize - livesWidth - 10, y);
    }

    private void drawOverlay(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 170));
        g2.fillRect(0, 0, getWidth(), getHeight());

        String text = engine.getState() == GameEngine.GameState.WON ? "GEWONNEN!" : "GAME OVER";
        g2.setColor(engine.getState() == GameEngine.GameState.WON ? Color.GREEN : Color.RED);
        g2.setFont(new Font("SansSerif", Font.BOLD, Math.max(20, tileSize)));
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(text)) / 2;
        int y = getHeight() / 2;
        g2.drawString(text, x, y);
    }
}