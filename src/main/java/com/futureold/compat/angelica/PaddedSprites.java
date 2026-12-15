package com.futureold.compat.angelica;

import com.gtnewhorizons.angelica.rendering.celeritas.SpriteExtension;
import com.gtnewhorizons.angelica.utils.SpritePadding;

/** Angelica's atlas has a gutter around each sprite, filled with its edge: drawn with the sprite (SmoothSprites). */
public final class PaddedSprites {

    private PaddedSprites() {}

    public static void upload(Object sprite, int[][] pixels, int width, int height, int x, int y) {
        int gutter = sprite instanceof SpriteExtension ? ((SpriteExtension) sprite).angelica$getGutterWidth() : 0;
        SpritePadding.uploadPadded(pixels, width, height, x, y, gutter, false, false);
    }
}
