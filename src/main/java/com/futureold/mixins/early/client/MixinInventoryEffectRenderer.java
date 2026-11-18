package com.futureold.mixins.early.client;

import net.minecraft.client.renderer.InventoryEffectRenderer;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The effect cards beside an inventory are drawn before the slots and the carried item (MixinGuiContainer, right
 * after the screen's background), not last: drawn last they covered the carried item, and drew in the state the item
 * left - alpha test and blending off (RenderItem.renderItemIntoGUI), so a card texture with see-through parts was
 * black, and the depth the item wrote cut the cards where it was. They are drawn alpha tested and blended, as 26.3's
 * sprites; blending is put back as it was.
 */
@Mixin(InventoryEffectRenderer.class)
public abstract class MixinInventoryEffectRenderer {

    @Unique
    private boolean futureold$blend;

    @Redirect(
        method = "drawScreen",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/InventoryEffectRenderer;func_147044_g()V"))
    private void futureold$notLast(InventoryEffectRenderer screen) {}

    @Inject(method = "func_147044_g", at = @At("HEAD"))
    private void futureold$cardsState(CallbackInfo ci) {
        this.futureold$blend = GL11.glIsEnabled(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
    }

    @Inject(method = "func_147044_g", at = @At("RETURN"))
    private void futureold$cardsStateBack(CallbackInfo ci) {
        if (!this.futureold$blend) {
            GL11.glDisable(GL11.GL_BLEND);
        }
    }
}
