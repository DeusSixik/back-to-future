package com.futureold.mixins.early.client;

import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** RendererLivingEntity.shouldRenderPass (protected), called as the renderer's own (its subclass's). */
@Mixin(RendererLivingEntity.class)
public interface AccessorRendererLivingEntity {

    @Invoker("shouldRenderPass")
    int futureold$shouldRenderPass(EntityLivingBase e, int pass, float partial);
}
