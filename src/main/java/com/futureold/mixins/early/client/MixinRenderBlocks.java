package com.futureold.mixins.early.client;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockWall;
import net.minecraft.client.renderer.RenderBlocks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.block.Fences;
import com.futureold.client.ConnectedRender;

/**
 * Fences tell {@link Fences} which one is drawn; walls, panes and bars are drawn as in 26.3 ({@link ConnectedRender}).
 */
@Mixin(RenderBlocks.class)
public abstract class MixinRenderBlocks {

    @Inject(method = "renderBlockFence", at = @At("HEAD"))
    private void futureold$fenceStart(BlockFence fence, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        Fences.at(x, y, z);
    }

    @Inject(method = "renderBlockFence", at = @At("RETURN"))
    private void futureold$fenceEnd(BlockFence fence, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        Fences.done();
    }

    @Shadow
    public net.minecraft.world.IBlockAccess blockAccess;

    /** Water in a cauldron in the biome's water color, as 26.3's (its texture is grey now: WaterLook). */
    @org.spongepowered.asm.mixin.injection.Redirect(
        method = "renderBlockCauldron",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/BlockLiquid;getLiquidIcon(Ljava/lang/String;)Lnet/minecraft/util/IIcon;"))
    private net.minecraft.util.IIcon futureold$cauldronWater(String name, net.minecraft.block.BlockCauldron cauldron,
        int x, int y, int z) {
        int c = net.minecraft.init.Blocks.water.colorMultiplier(this.blockAccess, x, y, z);
        net.minecraft.client.renderer.Tessellator.instance
            .setColorOpaque_F((c >> 16 & 255) / 255.0F, (c >> 8 & 255) / 255.0F, (c & 255) / 255.0F);
        return net.minecraft.block.BlockLiquid.getLiquidIcon(name);
    }

    @Inject(method = "renderBlockWall", at = @At("HEAD"), cancellable = true)
    private void futureold$wall(BlockWall wall, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(ConnectedRender.wall((RenderBlocks) (Object) this, wall, x, y, z));
    }

    @Inject(method = "renderBlockPane", at = @At("HEAD"), cancellable = true)
    private void futureold$pane(BlockPane pane, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(ConnectedRender.pane((RenderBlocks) (Object) this, pane, x, y, z));
    }

    @Inject(method = "renderBlockStainedGlassPane", at = @At("HEAD"), cancellable = true)
    private void futureold$stainedPane(Block pane, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(ConnectedRender.pane((RenderBlocks) (Object) this, (BlockPane) pane, x, y, z));
    }
}
