package org.boomer.boomergame.objects.core;

public class Explosion {
    private int x;
    private int y;
    private int lifeTime = 30; // frame tồn tại

    public Explosion(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void update() {
        lifeTime--;
    }

    public boolean isFinished() {
        return lifeTime <= 0;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}
