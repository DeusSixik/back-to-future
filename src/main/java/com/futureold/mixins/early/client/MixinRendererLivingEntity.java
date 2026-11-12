package com.futureold.mixins.early.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.client.TrimRender;

/**
 * A vanilla zombie or skeleton converting (into a drowned, a stray: entity/VanillaConversions) shakes
 * (LivingEntityRenderer.setupRotations: isShaking).
 * <p>
 * An armor's trim drawn over it (26.3's EquipmentLayerRenderer: the trim after the armor's layers): in the armor
 * passes of every body that wears armor (players, mobs, the armor stand), after the pass, or after leather's overlay.
 */
@Mixin(RendererLivingEntity.class)
public abstract class MixinRendererLivingEntity {

    @Unique
    private int futureold$pass, futureold$result;

    @org.spongepowered.asm.mixin.injection.ModifyVariable(
        method = "rotateCorpse",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 1)
    private float futureold$shake(float yaw, EntityLivingBase e, float age) {
        return com.futureold.entity.VanillaConversions.isConverting(e)
            ? yaw + (float) (Math.cos(net.minecraft.util.MathHelper.floor_float(age) * 3.25F) * Math.PI * 0.4F)
            : yaw;
    }
    @Unique
    private EntityLivingBase futureold$entity;

    @Redirect(
        method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/RendererLivingEntity;shouldRenderPass(Lnet/minecraft/entity/EntityLivingBase;IF)I"))
    private int futureold$pass(RendererLivingEntity self, EntityLivingBase e, int pass, float partial) {
        int j = ((AccessorRendererLivingEntity) self).futureold$shouldRenderPass(e, pass, partial);
        this.futureold$entity = e;
        this.futureold$pass = pass;
        this.futureold$result = j;
        return j;
    }

    @Redirect(
        method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/model/ModelBase;render(Lnet/minecraft/entity/Entity;FFFFFF)V",
            ordinal = 0))
    private void futureold$armor(ModelBase model, Entity e, float a, float b, float c, float d, float f, float g) {
        model.render(e, a, b, c, d, f, g);
        if ((this.futureold$result & 240) != 16) {
            TrimRender.trim(this.futureold$entity, this.futureold$pass, this.futureold$result, model, a, b, c, d, f, g);
        }
    }

    @Redirect(
        method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/model/ModelBase;render(Lnet/minecraft/entity/Entity;FFFFFF)V",
            ordinal = 1))
    private void futureold$overlay(ModelBase model, Entity e, float a, float b, float c, float d, float f, float g) {
        model.render(e, a, b, c, d, f, g);
        TrimRender.trim(this.futureold$entity, this.futureold$pass, this.futureold$result, model, a, b, c, d, f, g);
    }
}
