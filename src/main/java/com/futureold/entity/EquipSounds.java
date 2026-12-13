package com.futureold.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

import com.futureold.FutureOld;
import com.futureold.item.ItemElytra;
import com.futureold.item.ItemModArmor;

/**
 * 26.3's LivingEntity.onEquipItem: an item put into the equipment slot it is made for (its Equippable) sounds its
 * equip sound at the entity, on the server, not on the entity's first tick. 1.7.10's armor (ArmorMaterials: leather,
 * chainmail, iron, gold, diamond), the mod's (copper, netherite, turtle), elytra, and the heads and the carved pumpkin
 * (the generic one). Called where 1.7.10 sees a slot change to send it to the clients (EntityLivingBase.onUpdate,
 * MixinEntityLivingBaseEquipSounds), so durability lost in place is not a change, as 26.3's setItemSlot is not called.
 */
public final class EquipSounds {

    private EquipSounds() {}

    /** A change of what is in a slot (0 held, 1 feet ... 4 head). */
    public static void changed(EntityLivingBase e, int slot, ItemStack before, ItemStack now) {
        if (now == null || before != null && before.getItem() == now.getItem()
            && ItemStack.areItemStackTagsEqual(before, now)) {
            return;
        }
        String sound = sound(e, slot, now);
        if (sound != null) {
            e.worldObj.playSoundAtEntity(e, sound, 1.0F, 1.0F);
        }
    }

    /** Equippable.equipSound of an item for a slot it is made for; null if none. */
    static String sound(EntityLivingBase e, int slot, ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof ItemElytra) {
            return slot == 3 ? FutureOld.MOD_ID + ":item.armor.equip_elytra" : null;
        }
        if (item instanceof ItemArmor armor) {
            if (slot != 4 - armor.armorType) {
                return null;
            }
            if (armor instanceof ItemModArmor mod) {
                return mod.equipSound();
            }
            switch (armor.getArmorMaterial()) {
                case CLOTH:
                    return FutureOld.MOD_ID + ":item.armor.equip_leather";
                case CHAIN:
                    return FutureOld.MOD_ID + ":item.armor.equip_chain";
                case IRON:
                    return FutureOld.MOD_ID + ":item.armor.equip_iron";
                case GOLD:
                    return FutureOld.MOD_ID + ":item.armor.equip_gold";
                case DIAMOND:
                    return FutureOld.MOD_ID + ":item.armor.equip_diamond";
                default:
                    // other mods' armor: the generic one
                    return FutureOld.MOD_ID + ":item.armor.equip_generic";
            }
        }
        // The heads and the carved pumpkin (1.7.10's pumpkin): Equippable(HEAD), the generic sound
        if (slot == 4 && (item == Items.skull || item == Item.getItemFromBlock(Blocks.pumpkin) && stack.getItemDamage() != 4
            || item.isValidArmor(stack, 0, e))) {
            return FutureOld.MOD_ID + ":item.armor.equip_generic";
        }
        return null;
    }
}
