package com.futureold.mixins.early.client;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The creative list scrolls over its rows rounded up ((size + 8) / 9, as later versions): 1.7.10's size / 9 + 1 left
 * an empty row at the end when the size is a multiple of 9.
 */
@Mixin(targets = "net.minecraft.client.gui.inventory.GuiContainerCreative$ContainerCreative")
public abstract class MixinContainerCreative {

    @Redirect(
        method = "scrollTo",
        at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", ordinal = 0, remap = false))
    private int futureold$rowsRoundedUp(List<?> list) {
        // size / 9 + 1 is then the rows, (size + 8) / 9
        return Math.max(0, list.size() - 1);
    }
}
