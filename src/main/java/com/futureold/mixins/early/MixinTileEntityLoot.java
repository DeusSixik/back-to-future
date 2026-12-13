package com.futureold.mixins.early;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.tileentity.TileEntityHopper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.block.LootContainers;

/**
 * 26.3's RandomizableContainerBlockEntity over vanilla's chest (and trapped chest), dispenser (and dropper) and hopper:
 * the loot table structure generation gave it is kept with its seed in its tag ("LootTable", "LootTableSeed") and
 * rolled when its slots are first read or changed (getItem, removeItem, removeItemNoUpdate, setItem: a hopper, a
 * comparator, breaking it) or a player opens it (block/LootContainers). The slot reads are hot (hoppers): the unpack
 * goes in through the slot argument, which allocates no callback.
 */
@Mixin({ TileEntityChest.class, TileEntityDispenser.class, TileEntityHopper.class })
public abstract class MixinTileEntityLoot extends TileEntity implements LootContainers.Holder {

    @Unique
    private String futureold$lootTable;
    @Unique
    private long futureold$lootSeed;

    @Override
    public String futureold$lootTable() {
        return this.futureold$lootTable;
    }

    @Override
    public void futureold$setLootTable(String table) {
        this.futureold$lootTable = table;
    }

    @Override
    public long futureold$lootSeed() {
        return this.futureold$lootSeed;
    }

    @Override
    public void futureold$setLootSeed(long seed) {
        this.futureold$lootSeed = seed;
    }

    @Unique
    private int futureold$unpack(int slot) {
        if (this.futureold$lootTable != null) {
            LootContainers.unpack(this, null);
        }
        return slot;
    }

    @ModifyVariable(method = "getStackInSlot", at = @At("HEAD"), argsOnly = true)
    private int futureold$unpackOnGet(int slot) {
        return futureold$unpack(slot);
    }

    @ModifyVariable(method = "decrStackSize", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int futureold$unpackOnRemove(int slot) {
        return futureold$unpack(slot);
    }

    @ModifyVariable(method = "getStackInSlotOnClosing", at = @At("HEAD"), argsOnly = true)
    private int futureold$unpackOnRemoveNoUpdate(int slot) {
        return futureold$unpack(slot);
    }

    @ModifyVariable(method = "setInventorySlotContents", at = @At("HEAD"), argsOnly = true)
    private int futureold$unpackOnSet(int slot) {
        return futureold$unpack(slot);
    }

    @Inject(method = "readFromNBT", at = @At("TAIL"))
    private void futureold$readLoot(NBTTagCompound tag, CallbackInfo ci) {
        LootContainers.read(this, tag);
    }

    @Inject(method = "writeToNBT", at = @At("TAIL"))
    private void futureold$writeLoot(NBTTagCompound tag, CallbackInfo ci) {
        LootContainers.write(this, tag);
    }
}
