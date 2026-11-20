package com.futureold.client;

import net.minecraft.client.renderer.InventoryEffectRenderer;

import com.futureold.mixins.early.client.AccessorInventoryEffectRenderer;

/**
 * The effect cards beside an inventory, drawn once, after the screen's background and before its slots
 * (MixinGuiContainer). Every other call of InventoryEffectRenderer's drawing (vanilla's, last in drawScreen, and
 * Hodgepodge's, whose drawScreen is an overwrite nothing can be injected into) draws nothing
 * (MixinInventoryEffectRenderer).
 */
public final class EffectCards {

    /** On only while {@link #draw} draws. */
    public static boolean drawing;

    private EffectCards() {}

    public static void draw(InventoryEffectRenderer screen) {
        drawing = true;
        try {
            ((AccessorInventoryEffectRenderer) screen).futureold$drawEffects();
        } finally {
            drawing = false;
        }
    }
}
