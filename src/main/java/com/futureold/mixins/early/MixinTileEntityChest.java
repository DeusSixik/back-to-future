package com.futureold.mixins.early;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.entity.EntityCopperGolem;

/**
 * 26.3's ContainerOpenersCounter counts the copper golems looking into a chest (ContainerUser.hasContainerOpen) with
 * its players: 1.7.10's chest recounts only the players with it open every 10 s, so the golems that have it open are
 * added back to that count.
 */
@Mixin(TileEntityChest.class)
public abstract class MixinTileEntityChest extends TileEntity {

    @Shadow
    private int ticksSinceSync;
    @Shadow
    public int numPlayersUsing;

    @Inject(
        method = "updateEntity",
        at = @At(value = "FIELD", target = "Lnet/minecraft/tileentity/TileEntityChest;prevLidAngle:F", opcode = Opcodes.PUTFIELD, ordinal = 0))
    private void futureold$countGolems(CallbackInfo ci) {
        if (!this.worldObj.isRemote && (this.ticksSinceSync + this.xCoord + this.yCoord + this.zCoord) % 200 == 0) {
            this.numPlayersUsing += EntityCopperGolem.openersOf(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
        }
    }
}
