package model;

public class Pacman extends Entity {
    private Direction nextDirection;
    private Direction facingDirection;
    private int lives;
    private int score;

    public Pacman(double startX, double startY, double speed) {
        super(startX, startY, speed);
        this.nextDirection = Direction.NONE;
        this.facingDirection = Direction.RIGHT;
        this.lives = 3;
        this.score = 0;
    }

    @Override
    public void setDirection(Direction direction) {
        super.setDirection(direction);
        if (direction != Direction.NONE) {
            this.facingDirection = direction;
        }
    }

    public Direction getFacingDirection() {
        return facingDirection;
    }

    public void addScore(int points) {
        this.score += points;
    }

    public void loseLife() {
        this.lives--;
    }

    @Override
    public void resetPosition() {
        super.resetPosition();
        this.nextDirection = Direction.NONE;
        this.facingDirection = Direction.RIGHT;
    }

    public Direction getNextDirection() {
        return nextDirection;
    }

    public void setNextDirection(Direction nextDirection) {
        this.nextDirection = nextDirection;
    }

    public int getLives() {
        return lives;
    }

    public void setLives(int lives) {
        this.lives = lives;
    }

    public int getScore() {
        return score;
    }
}