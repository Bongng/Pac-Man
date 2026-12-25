package view;

import core.GameEngine;
import core.InputHandler;

import javax.swing.*;

public class GameWindow extends JFrame {
    private static final int FPS = 60;
    private static final int DELAY_MS = 1000 / FPS;

    private final GameEngine engine;
    private final Renderer renderer;

    public GameWindow(GameEngine engine) {
        this.engine = engine;
        this.renderer = new Renderer(engine);
        this.renderer.addKeyListener(new InputHandler(engine.getPacman()));

        setTitle("Pac-Man");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        add(renderer);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        renderer.requestFocusInWindow();
        startGameLoop();
    }

    private void startGameLoop() {
        double deltaSeconds = DELAY_MS / 1000.0;
        Timer timer = new Timer(DELAY_MS, e -> {
            engine.update(deltaSeconds);
            renderer.repaint();
        });
        timer.start();
    }
}