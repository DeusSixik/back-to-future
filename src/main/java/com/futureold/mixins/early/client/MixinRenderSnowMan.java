package com.futureold.mixins.early.client;

import net.minecraft.client.renderer.entity.RenderSnowMan;
import net.minecraft.entity.monster.EntitySnowman;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.entity.SnowGolems;

/** SnowGolemHeadLayer: a shorn snow golem's head is bare (entity/SnowGolems). */
@Mixin(RenderSnowMan.class)
public abstract class MixinRenderSnowMan {

    @Inject(
        method = "renderEquippedItems(Lnet/minecraft/entity/monster/EntitySnowman;F)V",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glPushMatrix()V", ordinal = 0, remap = false),
        cancellable = true)
    private void futureold$bare(EntitySnowman e, float partialTicks, CallbackInfo ci) {
        if (!SnowGolems.hasPumpkin(e)) {
            ci.cancel();
        }
    }
}
