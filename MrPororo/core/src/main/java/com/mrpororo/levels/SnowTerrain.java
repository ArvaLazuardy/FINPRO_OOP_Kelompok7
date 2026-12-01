package com.mrpororo.levels;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.mrpororo.objects.Platform;
import com.mrpororo.systems.AssetManager;
import com.mrpororo.systems.EntityFactory;

import java.util.ArrayList;
import java.util.List;

/** The layout uses tile columns horizontally and walkable surface heights vertically. */
final class SnowTerrain {
    static final int TILE = 32;
    private static final float PIXEL = TILE / 90f;
    private record Tile(TextureRegion region, float x, float y) {}

    private final List<Platform> platforms;
    private final List<Tile> tiles = new ArrayList<>();
    private int columns;

    SnowTerrain(List<Platform> platforms) {
        this.platforms = platforms;
    }

    Platform ground(int length, int surfaceY) {
        Platform p = EntityFactory.createTerrainPlatform(columns * TILE, 0, length * TILE, surfaceY, false);
        platforms.add(p);
        columns += length;
        return p;
    }

    void gap(int length) {
        columns += length;
    }

    Platform ledge(int startColumn, int length, int surfaceY) {
        Platform p = EntityFactory.createTerrainPlatform(startColumn * TILE, surfaceY - 40, length * TILE, 40, true);
        platforms.add(p);
        return p;
    }

    float width() {
        return columns * TILE;
    }

    // Only solid ground supports floor hazards. NaN marks open air.
    float groundAt(float x) {
        for (Platform p : platforms) {
            if (!p.isOneWay() && x >= p.getX() && x < p.getX() + p.getWidth()) return p.getSurfaceY();
        }
        return Float.NaN;
    }

    void prepareTiles() {
        tiles.clear();
        for (Platform p : platforms) {
            for (int offset = 0; offset < p.getWidth(); offset += TILE) {
                float x = p.getX() + offset;
                float top = p.getSurfaceY();
                boolean first = offset == 0;
                boolean last = offset + TILE == p.getWidth();
                float left = p.isOneWay() ? (first ? 0 : top) : neighborHeight(x - 1);
                float right = p.isOneWay() ? (last ? 0 : top) : neighborHeight(x + TILE);
                int variation = ((int) x / TILE) % 3 + 2;
                addColumn(x, top, left, right, variation, p.isOneWay());
            }
        }
    }

    private float neighborHeight(float x) {
        float ground = groundAt(x);
        return Float.isNaN(ground) ? 0 : ground;
    }

    private void addColumn(float x, float top, float left, float right, int variation, boolean ledge) {
        boolean leftEnd = left < top;
        boolean rightEnd = right < top;
        int edge = leftEnd ? 1 : rightEnd ? 5 : variation;
        boolean stair = (leftEnd && left > 0) || (rightEnd && right > 0);
        String cap = "block/r1_c" + edge + ".png";
        if (stair) {
            cap = leftEnd ? "steps/r1_c2.png" : "steps/r1_c3.png";
            if (leftEnd && right > top) cap = "steps/r2_c1.png";
            if (rightEnd && left > top) cap = "steps/r2_c4.png";
        }
        // The block caps have two transparent source rows above the snow.
        float capY = top - TILE + (stair ? 0 : 2 * PIXEL);
        if (ledge) {
            add("block/r4_c" + edge + ".png", x, top - 40);
        } else {
            // Back the transparent side of a partial-height riser where it meets the lower tread.
            float joinedTop = Math.max(leftEnd ? left : 0, rightEnd ? right : 0);
            if (joinedTop > capY) add("block/r2_c" + variation + ".png", x, joinedTop - TILE);
            for (float ceiling = capY; ceiling > 0; ceiling -= TILE) {
                String rock = "block/r2_c" + variation + ".png";
                if (left == 0) rock = "block/r2_c1.png";
                else if (right == 0) rock = "block/r2_c5.png";
                else if (ceiling > left) rock = "steps/r2_c2.png";
                else if (ceiling > right) rock = "steps/r2_c3.png";
                add(rock, x, ceiling - TILE);
            }
        }
        add(cap, x, capY);
    }

    private void add(String key, float x, float y) {
        tiles.add(new Tile(AssetManager.getInstance().getRegion(key), x, y));
    }

    void render(SpriteBatch batch) {
        for (Tile tile : tiles) {
            if (tile.region != null) batch.draw(tile.region, tile.x, tile.y, TILE, TILE);
        }
    }
}

