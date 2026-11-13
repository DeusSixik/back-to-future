package com.futureold.mixins.early.client;

import net.minecraft.client.gui.inventory.GuiContainerCreative;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.client.BundleClient;

/** The wheel a bundle took (its selection, client/BundleClient) does not scroll the creative list. */
@Mixin(GuiContainerCreative.class)
public abstract class MixinGuiContainerCreative {

    @Redirect(
        method = "handleMouseInput",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/input/Mouse;getEventDWheel()I", remap = false))
    private int futureold$bundleWheel() {
        return BundleClient.wheelUsed ? 0 : org.lwjgl.input.Mouse.getEventDWheel();
    }
}
