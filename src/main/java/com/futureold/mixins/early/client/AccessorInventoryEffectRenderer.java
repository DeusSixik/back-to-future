package com.futureold.mixins.early.client;

import net.minecraft.client.renderer.InventoryEffectRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Whether the screen shows the effect cards, and their drawing (MixinGuiContainer draws them earlier). */
@Mixin(InventoryEffectRenderer.class)
public interface AccessorInventoryEffectRenderer {

    @Accessor("field_147045_u")
    boolean futureold$showsEffects();

    @Invoker("func_147044_g")
    void futureold$drawEffects();
}
