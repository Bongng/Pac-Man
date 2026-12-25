package model;

public abstract class Entity {
    protected double x;
    protected double y;
    protected final double startX;
    protected final double startY;
    protected double speed;
    protected Direction direction;

    public Entity(double startX, double startY, double speed) {
        this.startX = startX;
        this.startY = startY;
        this.x = startX;
        this.y = startY;
        this.speed = speed;
        this.direction = Direction.NONE;
    }

    // Bewegt die Figur in ihre aktuelle Richtung
    public void move() {
        this.x += direction.dx * speed;
        this.y += direction.dy * speed;
    }

    // Setzt die Figur auf ihren Startpunkt zurück
    public void resetPosition() {
        this.x = startX;
        this.y = startY;
        this.direction = Direction.NONE;
    }

    // Getter & Setter
    public double getX() { return x; }
    public double getY() { return y; }
    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }

    public double getSpeed() { return speed; }
    public void setSpeed(double speed) { this.speed = speed; }

    public Direction getDirection() { return direction; }
    public void setDirection(Direction direction) { this.direction = direction; }
}