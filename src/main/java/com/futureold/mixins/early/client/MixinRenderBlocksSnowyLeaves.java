package com.futureold.mixins.early.client;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.client.SnowyLeaves;

/**
 * Bedrock's snowy leaves (client/SnowyLeaves): a standard block's tint (leaves are drawn as one) blended toward
 * Bedrock's white by its frost, which is kept for the block being drawn — under Angelica its blended foliage takes the
 * place of the tint, vertex by vertex, and asks for it (MixinCeleritasSnowyLeaves); frosted, its faces take the
 * frosted twin of their sprite (getBlockIcon with the world: not getBlockIcon(Block), by which the ambient occlusion
 * path decides whether to tint, nor an override texture, which would turn the tint off). Here and not in the leaves'
 * colorMultiplier: Angelica's mixin replaces that method's body.
 */
@Mixin(RenderBlocks.class)
public abstract class MixinRenderBlocksSnowyLeaves {

    @Redirect(
        method = "renderStandardBlock",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/Block;colorMultiplier(Lnet/minecraft/world/IBlockAccess;III)I"))
    private int futureold$snowyLeaves(Block block, IBlockAccess world, int x, int y, int z) {
        int color = block.colorMultiplier(world, x, y, z);
        int frost = SnowyLeaves.frost(world, block, x, y, z);
        boolean bright = frost > 0 && SnowyLeaves.frosted(block.getIcon(world, x, y, z, 1)) != null;
        SnowyLeaves.rendering(x, y, z, frost, bright);
        if (frost <= 0 || (color & 0xFFFFFF) == 0xFFFFFF) {
            // white: Angelica's blending defers the tint to the vertices (MixinCeleritasSnowyLeaves)
            return color;
        }
        return bright ? SnowyLeaves.blendBright(color, frost) : SnowyLeaves.blend(color, frost);
    }

    @Inject(method = "renderStandardBlock", at = @At("RETURN"))
    private void futureold$snowyLeavesDone(Block block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        SnowyLeaves.renderingDone();
    }

    @Inject(
        method = "getBlockIcon(Lnet/minecraft/block/Block;Lnet/minecraft/world/IBlockAccess;IIII)Lnet/minecraft/util/IIcon;",
        at = @At("RETURN"),
        cancellable = true)
    private void futureold$frostedIcon(Block block, IBlockAccess world, int x, int y, int z, int side,
        CallbackInfoReturnable<IIcon> cir) {
        if (SnowyLeaves.renderingBright(x, y, z)) {
            IIcon frosted = SnowyLeaves.frosted(cir.getReturnValue());
            if (frosted != null) {
                cir.setReturnValue(frosted);
            }
        }
    }
}
