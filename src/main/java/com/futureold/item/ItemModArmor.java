package com.futureold.item;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.oredict.OreDictionary;

import com.futureold.FutureOld;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * 26.3's copper armor (Items.COPPER_HELMET ... COPPER_BOOTS, ArmorMaterials.COPPER): durability 11 times the slot's
 * (121, 176, 165, 143: 26.3's ArmorType factors are 1.7.10's), defense 2, 4, 3, 1, no toughness, enchantability 8,
 * mended with the copper ingot (tag repairs_copper_armor). On the body: 26.3's entity/equipment/humanoid[_leggings]
 * copper texture. Right-click swaps it with what is worn there (26.3's equippable swap; vanilla's armor only goes on
 * an empty slot), and it sounds item.armor.equip_copper whenever it comes into its slot ({@link Sounds}; 1.7.10's
 * armor has no equip sounds).
 */
public class ItemModArmor extends ItemArmor {

    /** The kinds by 1.7.10's armor type (0 helmet ... 3 boots). */
    private static final String[] KINDS = { "helmet", "chestplate", "leggings", "boots" };
    public static final ArmorMaterial COPPER = EnumHelper
        .addArmorMaterial("FUTUREOLD_COPPER", 11, new int[] { 2, 4, 3, 1 }, 8);

    private final String material;

    private ItemModArmor(String material, ArmorMaterial armor, int type) {
        super(armor, 0, type);
        this.material = material;
    }

    /** The armor of a 26.3 name (copper_helmet ...), or null. */
    public static Item of(String name) {
        for (int i = 0; i < KINDS.length; i++) {
            if (name.equals("copper_" + KINDS[i])) {
                return new ItemModArmor("copper", COPPER, i);
            }
        }
        return null;
    }

    public String equipSound() {
        return FutureOld.MOD_ID + ":item.armor.equip_" + this.material;
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
        return FutureOld.MOD_ID + ":textures/entity/equipment/humanoid" + (slot == 2 ? "_leggings" : "")
            + "/"
            + this.material
            + ".png";
    }

    @Override
    public boolean getIsRepairable(ItemStack stack, ItemStack material) {
        int wanted = OreDictionary.getOreID("ingot" + Character.toUpperCase(this.material.charAt(0))
            + this.material.substring(1));
        for (int id : OreDictionary.getOreIDs(material)) {
            if (id == wanted) {
                return true;
            }
        }
        return false;
    }

    /** Equippable.swapWithEquipmentSlot: on, and what was there back in the hand. */
    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        int slot = 4 - this.armorType;
        ItemStack worn = player.getCurrentArmor(slot - 1);
        player.setCurrentItemOrArmor(slot, stack.copy());
        if (worn != null) {
            return worn;
        }
        stack.stackSize = 0;
        return stack;
    }

    /**
     * LivingEntity.onEquipItem for players: the armor's equip sound when it comes into its slot (not on the player's
     * first tick, as 26.3 does not sound what a player joins wearing).
     */
    public static final class Sounds {

        private static final Map<EntityPlayer, Item[]> WORN = new WeakHashMap<>();

        @SubscribeEvent
        public void onPlayerTick(TickEvent.PlayerTickEvent event) {
            EntityPlayer p = event.player;
            if (event.phase != TickEvent.Phase.START || p.worldObj.isRemote) {
                return;
            }
            Item[] before = WORN.get(p);
            Item[] now = new Item[4];
            for (int i = 0; i < 4; i++) {
                ItemStack s = p.getCurrentArmor(i);
                now[i] = s == null ? null : s.getItem();
                if (before != null && now[i] != before[i] && now[i] instanceof ItemModArmor) {
                    p.worldObj.playSoundAtEntity(p, ((ItemModArmor) now[i]).equipSound(), 1.0F, 1.0F);
                }
            }
            WORN.put(p, now);
        }
    }
}
