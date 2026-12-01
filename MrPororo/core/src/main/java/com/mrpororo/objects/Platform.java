package com.mrpororo.objects;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

public class Platform extends GameObject {

    private final boolean oneWay;
    private final float surfaceInset;

    public Platform(float x, float y, float width, float height,
                    TextureRegion texture) {
        this(x, y, width, height, texture, false);
    }

    public Platform(float x, float y, float width, float height,
                    TextureRegion texture, boolean oneWay) {

        this(x, y, width, height, texture, oneWay, height * (oneWay ? 0.30f : 0.10f));
    }

    /** Tiled terrain already supplies the visible surface as the top of the rectangle. */
    public Platform(float x, float y, float width, float height, boolean oneWay) {
        this(x, y, width, height, null, oneWay, 0f);
    }

    private Platform(float x, float y, float width, float height,
                     TextureRegion texture, boolean oneWay, float surfaceInset) {
        super(x, y, width, height, 0f, Color.LIGHT_GRAY);
        this.surfaceInset = surfaceInset;

        setSprite(texture);
        this.oneWay = oneWay;
    }

    public boolean isOneWay() {
        return oneWay;
    }

    public float getSurfaceY() {
        return y + height - surfaceInset;
    }

    @Override
    public Rectangle getCoreHitbox() {
        return new Rectangle(x, y, width, height - surfaceInset);
    }

    @Override
    public void render(SpriteBatch batch) {
        if (sprite != null) {
            batch.draw(sprite, x, y, width, height);
        }
    }
}
