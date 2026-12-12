package com.futureold.mixins.early.client;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFire;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.util.IIcon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.block.ModBlocks;
import com.futureold.entity.ProjectileFire;

/** The own player burning with the soul flame sees it in first person too (entity/ProjectileFire; not 26.3). */
@Mixin(ItemRenderer.class)
public abstract class MixinItemRendererSoulFlame {

    @Redirect(
        method = "renderFireInFirstPerson",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockFire;getFireIcon(I)Lnet/minecraft/util/IIcon;"),
        require = 1)
    private IIcon futureold$soulFlame(BlockFire fire, int layer) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null && ProjectileFire.soulFlame(mc.thePlayer)) {
            Block soul = ModBlocks.get("soul_fire");
            if (soul instanceof BlockFire) {
                return ((BlockFire) soul).getFireIcon(layer);
            }
        }
        return fire.getFireIcon(layer);
    }
}
