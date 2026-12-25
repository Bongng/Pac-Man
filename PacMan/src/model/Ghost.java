package model;

public class Ghost extends Entity {

    public enum GhostState {
        CHASE,
        SCATTER,
        FRIGHTENED,
        EATEN
    }

    private final String name;
    private GhostState state;
    private final double baseSpeed;
    private final double frightenedSpeed;

    public Ghost(String name, double startX, double startY, double baseSpeed) {
        super(startX, startY, baseSpeed);
        this.name = name;
        this.baseSpeed = baseSpeed;
        this.frightenedSpeed = baseSpeed * 0.6;
        this.state = GhostState.SCATTER;
    }

    public void setState(GhostState newState) {
        this.state = newState;

        switch (newState) {
            case FRIGHTENED -> {
                this.speed = frightenedSpeed;
                this.direction = direction.opposite();
            }
            case EATEN -> this.speed = baseSpeed * 1.5;
            case CHASE, SCATTER -> this.speed = baseSpeed;
        }
    }

    @Override
    public void resetPosition() {
        super.resetPosition();
        this.state = GhostState.SCATTER;
        this.speed = baseSpeed;
    }

    public String getName() { return name; }
    public GhostState getState() { return state; }
}