package org.boomer.boomergame.initResource;

import javafx.scene.SnapshotParameters;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import org.boomer.boomergame.Main;
import org.boomer.boomergame.objects.core.TileType;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class AssetManager {

    /* =======================
       ENUMS
     ======================= */

    public enum Direction {
        UP, DOWN, LEFT, RIGHT
    }

    public enum AnimFrame {
        F1, F2, F3
    }

    /* =======================
       STORAGE
     ======================= */

    private static final Map<TileType, Image> TILE_IMAGES =
            new EnumMap<>(TileType.class);

    // playerId -> direction -> frame -> image
    private static final Map<Integer,
            Map<Direction,
                    Map<AnimFrame, Image>>> PLAYER_IMAGES = new HashMap<>();

    private static boolean loaded = false;

    private AssetManager() {
    }

    /* =======================
       PUBLIC API
     ======================= */

    public static void load() {
        if (loaded) return;

        try {
            loadTiles();
            loadPlayers();
            loaded = true;
        } catch (IOException e) {
            throw new RuntimeException("Failed to load assets", e);
        }
    }

    public static Image getTile(TileType type) {
        return TILE_IMAGES.get(type);
    }

    public static Image getPlayer(
            int playerId,
            Direction direction,
            AnimFrame frame
    ) {
        return PLAYER_IMAGES
                .get(playerId)
                .get(direction)
                .get(frame);
    }

    /* =======================
       LOAD TILE IMAGES
     ======================= */

    private static void loadTiles() throws IOException {
        // Load walls from character3.jpg (keep background)
        BufferedImage sheet =
                ImageIO.read(Objects.requireNonNull(
                        Main.class.getResource("images/character3.jpg")
                ));

        TILE_IMAGES.put(
                TileType.HARD_WALL,
                toFx(scaleNearest(sheet.getSubimage(57, 205, 16, 16), 32, 32))
        );

        TILE_IMAGES.put(
                TileType.SOFT_WALL,
                toFx(scaleNearest(sheet.getSubimage(78, 205, 16, 16), 32, 32))
        );

//        TILE_IMAGES.put(
//                TileType.EXPLORE,
//                toFx(scaleNearest(sheet.getSubimage(159, 476, 16, 16), 32, 32))
//        );

        // Load bomb from character3-removebg.png (no background)
        BufferedImage sheetNoBg =
                ImageIO.read(Objects.requireNonNull(
                        Main.class.getResource("images/character3-removebg.png")
                ));

        TILE_IMAGES.put(
                TileType.BOMB,
                toFx(scaleNearest(sheetNoBg.getSubimage(188, 204, 16, 16), 32, 32))
        );


        TILE_IMAGES.put(
                TileType.EXPLORE,
                toFx(scaleNearest(sheetNoBg.getSubimage(159, 476, 16, 16), 32, 32))
        );
    }

    /* =======================
       LOAD PLAYER IMAGES
     ======================= */

    private static void loadPlayers() throws IOException {
        BufferedImage sheet =
                ImageIO.read(Objects.requireNonNull(
                        Main.class.getResource("images/character3-removebg.png")
                ));

        // Player 1
        loadPlayer(sheet, 1,
                21, 166,   // DOWN
                21, 140,   // LEFT
                21, 113    // UP
        );

        // Player 2
        loadPlayer(sheet, 2,
                97, 167,
                97, 138,
                97, 110
        );

        // Player 3
        loadPlayer(sheet, 3,
                171, 168,
                171, 138,
                174, 109
        );
    }

    private static void loadPlayer(
            BufferedImage sheet,
            int playerId,
            int downX, int downY,
            int leftX, int leftY,
            int upX, int upY
    ) {
        Map<Direction, Map<AnimFrame, Image>> dirMap =
                new EnumMap<>(Direction.class);

        dirMap.put(Direction.DOWN, load3Frames(sheet, downX, downY));
        dirMap.put(Direction.LEFT, load3Frames(sheet, leftX, leftY));
        dirMap.put(Direction.RIGHT, flipFrames(load3Frames(sheet, leftX, leftY)));
        dirMap.put(Direction.UP, load3Frames(sheet, upX, upY));

        PLAYER_IMAGES.put(playerId, dirMap);
    }

    private static Map<AnimFrame, Image> load3Frames(
            BufferedImage sheet,
            int x, int y
    ) {
        Map<AnimFrame, Image> frames =
                new EnumMap<>(AnimFrame.class);

        frames.put(
                AnimFrame.F1,
                toFx(scaleNearest(sheet.getSubimage(x, y, 17, 21), 24, 30))
        );
        frames.put(
                AnimFrame.F2,
                toFx(scaleNearest(sheet.getSubimage(x + 22, y, 17, 21), 24, 30))
        );
        frames.put(
                AnimFrame.F3,
                toFx(scaleNearest(sheet.getSubimage(x + 44, y, 17, 21), 24, 30))
        );


        return frames;
    }

    private static Map<AnimFrame, Image> flipFrames(
            Map<AnimFrame, Image> src
    ) {
        Map<AnimFrame, Image> flipped =
                new EnumMap<>(AnimFrame.class);

        for (AnimFrame f : src.keySet()) {
            flipped.put(f, flipHorizontal(src.get(f)));
        }
        return flipped;
    }

    /* =======================
       IMAGE UTIL (GIỮ NGUYÊN LOGIC CŨ)
     ======================= */

    private static Image toFx(BufferedImage image) {
        WritableImage wr = new WritableImage(
                image.getWidth(),
                image.getHeight()
        );
        PixelWriter pw = wr.getPixelWriter();

        for (int x = 0; x < image.getWidth(); x++) {
            for (int y = 0; y < image.getHeight(); y++) {
                pw.setArgb(x, y, image.getRGB(x, y));
            }
        }
        return new ImageView(wr).getImage();
    }

    private static BufferedImage fromFx(Image image) {
        BufferedImage b =
                new BufferedImage(
                        (int) image.getWidth(),
                        (int) image.getHeight(),
                        BufferedImage.TYPE_INT_ARGB
                );
        return b;
    }

    private static BufferedImage scaleNearest(
            BufferedImage src,
            int targetW,
            int targetH
    ) {
        BufferedImage out =
                new BufferedImage(
                        targetW,
                        targetH,
                        BufferedImage.TYPE_INT_ARGB
                );

        Graphics2D g = out.createGraphics();
        g.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
        );
        g.drawImage(src, 0, 0, targetW, targetH, null);
        g.dispose();

        return out;
    }

    private static Image flipHorizontal(Image src) {
        ImageView iv = new ImageView(src);
        iv.setScaleX(-1); // flip ngang

        SnapshotParameters params = new SnapshotParameters();
        params.setFill(javafx.scene.paint.Color.TRANSPARENT);

        return iv.snapshot(params, null);
    }

    private static BufferedImage flipHorizontal(BufferedImage src) {
        int w = src.getWidth();
        int h = src.getHeight();

        BufferedImage flipped =
                new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

        Graphics2D g = flipped.createGraphics();
        g.drawImage(src, 0, 0, w, h, w, 0, 0, h, null);
        g.dispose();

        return flipped;
    }
}
