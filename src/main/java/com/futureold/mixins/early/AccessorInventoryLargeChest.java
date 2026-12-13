package com.futureold.mixins.early;

import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryLargeChest;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** A double chest's halves: both unpack their loot for the player who opens it (block/LootContainers.opened). */
@Mixin(InventoryLargeChest.class)
public interface AccessorInventoryLargeChest {

    @Accessor("upperChest")
    IInventory futureold$upper();

    @Accessor("lowerChest")
    IInventory futureold$lower();
}
