package com.futureold.mixins.early.client;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFire;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.IIcon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.block.ModBlocks;
import com.futureold.entity.ProjectileFire;

/** A projectile set burning by soul fire burns with the soul flame (entity/ProjectileFire; not 26.3). */
@Mixin(Render.class)
public abstract class MixinRenderSoulFlame {

    @Redirect(
        method = "renderEntityOnFire",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockFire;getFireIcon(I)Lnet/minecraft/util/IIcon;"),
        require = 1)
    private IIcon futureold$soulFlame(BlockFire fire, int layer, Entity entity, double x, double y, double z,
        float partial) {
        if (ProjectileFire.soulFlame(entity)) {
            Block soul = ModBlocks.get("soul_fire");
            if (soul instanceof BlockFire) {
                return ((BlockFire) soul).getFireIcon(layer);
            }
        }
        return fire.getFireIcon(layer);
    }
}
