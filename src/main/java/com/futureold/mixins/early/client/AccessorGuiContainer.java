package com.futureold.mixins.early.client;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The slot under the mouse, as the screen last drew it. */
@Mixin(GuiContainer.class)
public interface AccessorGuiContainer {

    @Accessor("theSlot")
    Slot futureold$hoveredSlot();
}
