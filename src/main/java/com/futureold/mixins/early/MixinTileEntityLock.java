package com.futureold.mixins.early;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.block.ContainerLocks;

/**
 * 26.3's BaseContainerBlockEntity lock: the "lock" item predicate kept in the tag of any block entity (only containers
 * use it, block/ContainerLocks).
 */
@Mixin(TileEntity.class)
public abstract class MixinTileEntityLock implements ContainerLocks.Holder {

    @Unique
    private NBTTagCompound futureold$lock;

    @Override
    public NBTTagCompound futureold$lock() {
        return this.futureold$lock;
    }

    @Override
    public void futureold$setLock(NBTTagCompound lock) {
        this.futureold$lock = lock;
    }

    @Inject(method = "readFromNBT", at = @At("TAIL"))
    private void futureold$readLock(NBTTagCompound tag, CallbackInfo ci) {
        this.futureold$lock = tag.hasKey("lock", 10) ? (NBTTagCompound) tag.getCompoundTag("lock")
            .copy() : null;
    }

    @Inject(method = "writeToNBT", at = @At("TAIL"))
    private void futureold$writeLock(NBTTagCompound tag, CallbackInfo ci) {
        if (this.futureold$lock != null) {
            tag.setTag("lock", this.futureold$lock.copy());
        }
    }
}
