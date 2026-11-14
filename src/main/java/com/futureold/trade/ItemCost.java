package com.futureold.trade;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/**
 * 26.3's ItemCost: an item and a count a merchant wants. It takes any of the item whatever else the stack has (26.3
 * tests only the components the cost names: enchanted or renamed items are taken); 1.7.10's damage is part of the item
 * where the item has kinds by it (dyes, potions: 26.3's items or their potion component), not where it is wear.
 */
public final class ItemCost {

    private final Item item;
    private final int damage;
    private final int count;

    public ItemCost(Item item, int damage, int count) {
        this.item = item;
        this.damage = damage;
        this.count = count;
    }

    /** The cost of a stack's item and count. */
    public static ItemCost of(ItemStack s) {
        return s == null ? null : new ItemCost(s.getItem(), s.getItemDamage(), s.stackSize);
    }

    public Item item() {
        return this.item;
    }

    public int count() {
        return this.count;
    }

    /** The item stack of the cost (a new one). */
    public ItemStack itemStack() {
        return new ItemStack(this.item, this.count, this.damage);
    }

    public boolean test(ItemStack s) {
        if (s == null || s.getItem() != this.item) {
            return false;
        }
        return !this.item.getHasSubtypes() || s.getItemDamage() == this.damage;
    }

    NBTTagCompound save() {
        return itemStack().writeToNBT(new NBTTagCompound());
    }

    static ItemCost load(NBTTagCompound t) {
        ItemStack s = ItemStack.loadItemStackFromNBT(t);
        return s == null ? null : of(s);
    }
}
