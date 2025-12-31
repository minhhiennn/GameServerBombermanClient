package org.boomer.boomergame.network.core;

import org.boomer.boomergame.objects.core.ItemType;

import java.io.Serializable;

public record ItemState(int x, int y, ItemType itemType) implements Serializable {
}
