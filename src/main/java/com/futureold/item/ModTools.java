package com.futureold.item;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraftforge.oredict.OreDictionary;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;

/**
 * 26.3's copper tools (Items.COPPER_SWORD ... COPPER_HOE): 1.7.10's sword, shovel, pickaxe, axe and hoe of
 * ToolMaterial.COPPER (ItemSpear.COPPER: mines what stone does, 190 uses, speed 5, enchantability 13), mended with
 * the copper ingot (tag copper_tool_materials). Their attack damage is 26.3's: the item's damage plus the material's
 * bonus 1, on the player's 1 (sword 3, shovel 1.5, pickaxe 1, axe 7, hoe -1), not 1.7.10's (4, 1, 2, 3 and none on
 * the material's). 1.7.10 has no attack speed, so 26.3's (-2.4, -3, -2.8, -3.2, -2) is not there.
 */
public final class ModTools {

    private static final String REPAIR = "ingotCopper";

    private ModTools() {}

    /** The copper tool of a 26.3 name, or null. */
    public static Item of(String name) {
        switch (name) {
            case "copper_sword":
                return new Sword(3.0F);
            case "copper_shovel":
                return new Shovel(1.5F);
            case "copper_pickaxe":
                return new Pickaxe(1.0F);
            case "copper_axe":
                return new Axe(7.0F);
            case "copper_hoe":
                return new Hoe();
            default:
                return null;
        }
    }

    /** Item.Properties.tool: the item's damage plus the material's bonus, an addition on the player's 1. */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static Multimap damage(java.util.UUID id, float damage) {
        Multimap map = HashMultimap.create();
        map.put(
            SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName(),
            new AttributeModifier(id, "Tool modifier", damage + ItemSpear.COPPER.getDamageVsEntity(), 0));
        return map;
    }

    /** Repairable with the copper ingot (by its ore name, as the copper spear). */
    private static boolean copper(ItemStack material) {
        int wanted = OreDictionary.getOreID(REPAIR);
        for (int id : OreDictionary.getOreIDs(material)) {
            if (id == wanted) {
                return true;
            }
        }
        return false;
    }

    static final class Sword extends ItemSword {

        private final float damage;

        Sword(float damage) {
            super(ItemSpear.COPPER);
            this.damage = damage;
        }

        @Override
        public Multimap getItemAttributeModifiers() {
            return ModTools.damage(field_111210_e, this.damage);
        }

        /** What mobs weigh a weapon by. */
        @Override
        public float func_150931_i() {
            return this.damage + ItemSpear.COPPER.getDamageVsEntity();
        }

        @Override
        public boolean getIsRepairable(ItemStack stack, ItemStack material) {
            return copper(material);
        }
    }

    static final class Shovel extends ItemSpade {

        private final float damage;

        Shovel(float damage) {
            super(ItemSpear.COPPER);
            this.damage = damage;
        }

        @Override
        public Multimap getItemAttributeModifiers() {
            return ModTools.damage(field_111210_e, this.damage);
        }

        @Override
        public boolean getIsRepairable(ItemStack stack, ItemStack material) {
            return copper(material);
        }
    }

    static final class Pickaxe extends ItemPickaxe {

        private final float damage;

        Pickaxe(float damage) {
            super(ItemSpear.COPPER);
            this.damage = damage;
        }

        @Override
        public Multimap getItemAttributeModifiers() {
            return ModTools.damage(field_111210_e, this.damage);
        }

        @Override
        public boolean getIsRepairable(ItemStack stack, ItemStack material) {
            return copper(material);
        }
    }

    /** An axe to 1.7.10 too: it strips, scrapes copper and disables shields (ItemAxe, as the mod checks). */
    static final class Axe extends ItemAxe {

        private final float damage;

        Axe(float damage) {
            super(ItemSpear.COPPER);
            this.damage = damage;
        }

        @Override
        public Multimap getItemAttributeModifiers() {
            return ModTools.damage(field_111210_e, this.damage);
        }

        @Override
        public boolean getIsRepairable(ItemStack stack, ItemStack material) {
            return copper(material);
        }
    }

    /** The hoe's damage is -1 + 1: nothing on the player's 1, as 1.7.10's hoes. */
    static final class Hoe extends ItemHoe {

        Hoe() {
            super(ItemSpear.COPPER);
        }

        @Override
        public boolean getIsRepairable(ItemStack stack, ItemStack material) {
            return copper(material);
        }
    }
}
