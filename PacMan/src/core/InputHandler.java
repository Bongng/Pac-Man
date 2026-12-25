package core;

import model.Direction;
import model.Pacman;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class InputHandler extends KeyAdapter {
    private final Pacman pacman;

    public InputHandler(Pacman pacman) {
        this.pacman = pacman;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP, KeyEvent.VK_W -> pacman.setNextDirection(Direction.UP);
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> pacman.setNextDirection(Direction.DOWN);
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> pacman.setNextDirection(Direction.LEFT);
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> pacman.setNextDirection(Direction.RIGHT);
        }
    }
}