package org.boomer.boomergame.objects.core;

public class Item {

    private int x;
    private int y;
    private ItemType type;

    public Item(int x, int y, ItemType type) {
        this.x = x;
        this.y = y;
        this.type = type;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public ItemType getType() { return type; }
}
