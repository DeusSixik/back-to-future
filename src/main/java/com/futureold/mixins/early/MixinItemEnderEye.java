package com.futureold.mixins.early;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemEnderEye;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 26.3's EnderEyeItem.useOn: an eye put in a frame is heard and smokes for those near (level event 1503; 1.7.10 made
 * its smoke on the server only, where no one sees it), and a portal made is heard by everyone (global event 1038, a
 * sound from their way to it); what stood in the portal's place is broken first (destroyBlock, dropping).
 */
@Mixin(ItemEnderEye.class)
public abstract class MixinItemEnderEye {

    @Unique
    private static final int FUTUREOLD$FRAME_FILL = 1503;
    @Unique
    private static final int FUTUREOLD$PORTAL_SPAWN = 1038;

    /** The portal blocks put by this use: the smallest and largest x and z, and y (server only). */
    @Unique
    private int futureold$minX, futureold$minZ, futureold$maxX, futureold$maxZ, futureold$y;
    @Unique
    private boolean futureold$portal;

    @Inject(
        method = "onItemUse",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;func_147453_f(IIILnet/minecraft/block/Block;)V"))
    private void futureold$fill(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
        world.playAuxSFX(FUTUREOLD$FRAME_FILL, x, y, z, 0);
        this.futureold$portal = false;
    }

    @Redirect(
        method = "onItemUse",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlock(IIILnet/minecraft/block/Block;II)Z"))
    private boolean futureold$portalBlock(World world, int x, int y, int z, Block block, int meta, int flags) {
        if (!world.isAirBlock(x, y, z)) {
            world.func_147480_a(x, y, z, true);
        }
        if (!this.futureold$portal) {
            this.futureold$portal = true;
            this.futureold$minX = this.futureold$maxX = x;
            this.futureold$minZ = this.futureold$maxZ = z;
            this.futureold$y = y;
        } else {
            this.futureold$minX = Math.min(this.futureold$minX, x);
            this.futureold$maxX = Math.max(this.futureold$maxX, x);
            this.futureold$minZ = Math.min(this.futureold$minZ, z);
            this.futureold$maxZ = Math.max(this.futureold$maxZ, z);
        }
        return world.setBlock(x, y, z, block, meta, flags);
    }

    @Inject(method = "onItemUse", at = @At("RETURN"))
    private void futureold$portalSpawn(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
        if (this.futureold$portal && !world.isRemote) {
            this.futureold$portal = false;
            world.playBroadcastSound(
                FUTUREOLD$PORTAL_SPAWN,
                (this.futureold$minX + this.futureold$maxX) / 2,
                this.futureold$y,
                (this.futureold$minZ + this.futureold$maxZ) / 2,
                0);
        }
    }
}
