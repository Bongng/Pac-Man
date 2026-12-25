package model;

public class Ghost extends Entity {

    public enum GhostState {
        CHASE,      // Jagt Pac-Man
        SCATTER,    // Läuft in seine eigene Ecke
        FRIGHTENED, // Blau & verwundbar (nach Power-Pellet)
        EATEN       // Nur noch Augen, rennt zurück zum Spawn
    }

    private final String name;
    private GhostState state;
    private final double baseSpeed;
    private final double frightenedSpeed;

    public Ghost(String name, double startX, double startY, double baseSpeed) {
        super(startX, startY, baseSpeed);
        this.name = name;
        this.baseSpeed = baseSpeed;
        this.frightenedSpeed = baseSpeed * 0.6; // Etwas langsamer, wenn verwundbar
        this.state = GhostState.SCATTER;
    }

    public void setState(GhostState newState) {
        this.state = newState;

        // Geschwindigkeit und ggf. Richtungswechsel automatisch anpassen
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

    // Getter
    public String getName() { return name; }
    public GhostState getState() { return state; }
}