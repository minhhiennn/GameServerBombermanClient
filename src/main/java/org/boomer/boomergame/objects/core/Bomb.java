package org.boomer.boomergame.objects.core;

public class Bomb {
    private int bombId;
    private int x, y;
    private int power;
    private long placedAt;
    private long fuseTime = 8000;
    private boolean exploded = false;
    private Player owner;

    public Bomb(int x, int y, int power, Player owner) {
        this.x = x;
        this.y = y;
        this.power = power;
        this.owner = owner;
        this.placedAt = System.currentTimeMillis();
    }

    public void update() {
        if (!exploded && System.currentTimeMillis() - placedAt >= fuseTime) {
            exploded = true;
        }
    }

    public boolean isExploded() {
        return exploded;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getPower() {
        return power; // phạm vi nổ của bom, hardcode tạm thời
    }

    public void triggerExplode() {
        this.exploded = true;
    }

    public Player getOwner() {
        return owner;
    }

    public void setBombId(int bombId) {
        this.bombId = bombId;
    }
}
