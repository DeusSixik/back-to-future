package com.futureold.mixins.early.client;

import net.minecraft.client.gui.inventory.GuiContainerCreative;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.client.BundleClient;

/**
 * The wheel a bundle took (its selection, client/BundleClient) does not scroll the creative list; the wheel's step
 * counts the list's rows rounded up, as MixinContainerCreative (1.7.10's size / 9 had a row too many when the size is a
 * multiple of 9).
 */
@Mixin(GuiContainerCreative.class)
public abstract class MixinGuiContainerCreative {

    @Redirect(
        method = "handleMouseInput",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/input/Mouse;getEventDWheel()I", remap = false))
    private int futureold$bundleWheel() {
        return BundleClient.wheelUsed ? 0 : org.lwjgl.input.Mouse.getEventDWheel();
    }

    @Redirect(
        method = "handleMouseInput",
        at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", ordinal = 0, remap = false))
    private int futureold$rowsRoundedUp(java.util.List<?> list) {
        // size / 9 + 1 is then the rows, (size + 8) / 9
        return Math.max(0, list.size() - 1);
    }
}
