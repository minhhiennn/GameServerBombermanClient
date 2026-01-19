package org.boomer.boomergame.initResource;

import org.boomer.boomergame.Main;
import org.boomer.boomergame.objects.core.TileType;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class MapLoader {
    public static TileType[][] load(String path) {
        List<TileType[]> rows = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(
                        Main.class.getResourceAsStream(path)))) {

            String line;
            while ((line = br.readLine()) != null) {
                if (line.isEmpty()) continue;

                String[] tokens = line.trim().split("\\s+");
                TileType[] row = new TileType[tokens.length];

                System.out.println(row.length);

                for (int i = 0; i < tokens.length; i++) {
                    int code = Integer.parseInt(tokens[i]);
                    row[i] = TileType.fromCode(code);
                }
                rows.add(row);
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to load map: " + path, e);
        }
        TileType[][] map = rows.toArray(new TileType[0][]);

        for (int r = 0; r < map.length; r++) {
            for (int c = 0; c < map[r].length; c++) {
                System.out.print(map[r][c].code + " ");
            }
            System.out.println();
        }

        return map;
    }
}
