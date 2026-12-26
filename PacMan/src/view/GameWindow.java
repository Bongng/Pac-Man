package view;

import core.GameEngine;
import core.InputHandler;

import javax.swing.*;
import java.awt.*;

public class GameWindow extends JFrame {
    private static final int FPS = 60;
    private static final int DELAY_MS = 1000 / FPS;

    private final GameEngine engine;
    private final Renderer renderer;
    private final JButton restartButton;

    public GameWindow(GameEngine engine) {
        this.engine = engine;
        this.renderer = new Renderer(engine);
        this.renderer.setLayout(null);

        InputHandler inputHandler = new InputHandler(engine.getPacman());
        this.renderer.addKeyListener(inputHandler);

        this.restartButton = new JButton("Nochmal spielen");
        this.restartButton.setFont(new Font("Arial", Font.BOLD, 16));
        this.restartButton.setFocusable(false);
        this.restartButton.setVisible(false);

        this.restartButton.addActionListener(e -> {
            engine.reset();
            renderer.removeKeyListener(renderer.getKeyListeners()[0]);
            renderer.addKeyListener(new InputHandler(engine.getPacman()));
            restartButton.setVisible(false);
            renderer.requestFocusInWindow();
        });

        renderer.add(restartButton);

        setTitle("Pac-Man");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);
        add(renderer);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        int btnW = 180;
        int btnH = 40;
        restartButton.setBounds(
                (renderer.getWidth() - btnW) / 2,
                (renderer.getHeight() - btnH) / 2 + 40,
                btnW,
                btnH
        );

        renderer.requestFocusInWindow();
        startGameLoop();
    }

    private void startGameLoop() {
        double deltaSeconds = DELAY_MS / 1000.0;
        Timer timer = new Timer(DELAY_MS, e -> {
            engine.update(deltaSeconds);

            boolean finished = engine.getState() == GameEngine.GameState.WON
                    || engine.getState() == GameEngine.GameState.GAME_OVER;
            if (finished && !restartButton.isVisible()) {
                restartButton.setVisible(true);
            }

            renderer.repaint();
        });
        timer.start();
    }
}