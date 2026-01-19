package org.boomer.boomergame.network.core;

import org.boomer.boomergame.objects.core.TileType;

import java.io.Serializable;

// Map change event for synchronizing client with server
public record MapChange(int x, int y, TileType newType) implements Serializable {
}
