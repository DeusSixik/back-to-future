package com.futureold.mixins.early;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.block.BlockMilk;

/** Air runs out under milk as under water: only the air check of onEntityUpdate (not the water overlay or fog). */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase {

    @Redirect(
        method = "onEntityUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/EntityLivingBase;isInsideOfMaterial(Lnet/minecraft/block/material/Material;)Z"))
    private boolean futureold$underMilk(EntityLivingBase self, Material material) {
        return self.isInsideOfMaterial(material) || material == Material.water && BlockMilk.eyesIn(self);
    }
}
