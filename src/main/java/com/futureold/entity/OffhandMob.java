package com.futureold.entity;

import net.minecraft.item.ItemStack;

/** A mob of the mod with 26.3's off hand of its own (1.7.10's mobs have none): the piglins, the drowned. */
public interface OffhandMob {

    /** The off hand's item, or null. */
    ItemStack getOffhand();

    void setOffhand(ItemStack stack);
}
