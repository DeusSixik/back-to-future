package com.futureold.mixins.early.client;

import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.ItemRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The hand's sway in first person: the arm's lagging turn against the player's turn this frame (26.3's
 * ItemInHandRenderer: getViewYRot(partialTicks)). 1.7.10 took the player's turn of the tick, which a turning boat
 * moves once a tick, so the hand jerked while the boat turned.
 */
@Mixin(ItemRenderer.class)
public abstract class MixinItemRenderer {

    @Redirect(
        method = "renderItemInFirstPerson",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;rotationYaw:F",
            ordinal = 1))
    private float futureold$viewYaw(EntityClientPlayerMP player, float partial) {
        return player.prevRotationYaw + (player.rotationYaw - player.prevRotationYaw) * partial;
    }
}
