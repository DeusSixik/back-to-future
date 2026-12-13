package com.futureold.item;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentDamage;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;

/**
 * 26.3's data of the enchantments 1.7.10 already has (data/minecraft/enchantment), where 1.7.10's code differs:
 * <ul>
 * <li>max_cost ({@link #maxCost}): 1.7.10 takes 50 over Enchantment's own 1 + 10 a level instead of over the
 * enchantment's min_cost (Efficiency, Silk Touch, Unbreaking, Fortune, Looting, Knockback, Fire Aspect, Thorns, Luck of
 * the Sea, Lure), and the protections' ranges are narrower in 26.3; min_cost and weights are the same;</li>
 * <li>Fire Protection's burning_time ({@link #burningTicks}) and Blast Protection's explosion_knockback_resistance
 * ({@link #explosionKnockback}): 0.15 a level of each piece worn, added (1.7.10: of the best piece, and the knockback
 * floored to nothing);</li>
 * <li>Thorns ({@link #thorns}): each piece by itself, 15% a level, 1 to 5 damage and 2 durability to that piece
 * (1.7.10: 1 to 4 to a random piece with it, 3 durability, and 1 when it misses);</li>
 * <li>supported_items ({@link #canApply}) and primary_items, those the enchanting table offers ({@link #atTable}):
 * Efficiency, Fortune and Silk Touch go on hoes (enchantable/mining, mining_loot: item/Hoes), Silk Touch not on shears,
 * Sweeping Edge (Modern Poses') only on swords, not on spears; at the table Sharpness, Smite and Bane of Arthropods
 * not on axes (melee_weapon) and Thorns on chestplates only (chest_armor).</li>
 * </ul>
 * Protection's points, Sharpness, Bane of Arthropods' slowness are Modern Poses' (its combat.armor,
 * combat.enchantments); Punch is 26.3's in entity/Arrows.
 */
public final class VanillaEnchantments {

    /** 26.3's max_cost: base and per level above the first. */
    private static final Map<Enchantment, int[]> MAX_COST = new HashMap<>();

    static {
        MAX_COST.put(Enchantment.protection, new int[] { 12, 11 });
        MAX_COST.put(Enchantment.fireProtection, new int[] { 18, 8 });
        MAX_COST.put(Enchantment.featherFalling, new int[] { 11, 6 });
        MAX_COST.put(Enchantment.blastProtection, new int[] { 13, 8 });
        MAX_COST.put(Enchantment.projectileProtection, new int[] { 9, 6 });
        MAX_COST.put(Enchantment.thorns, new int[] { 60, 20 });
        MAX_COST.put(Enchantment.knockback, new int[] { 55, 20 });
        MAX_COST.put(Enchantment.fireAspect, new int[] { 60, 20 });
        MAX_COST.put(Enchantment.looting, new int[] { 65, 9 });
        MAX_COST.put(Enchantment.efficiency, new int[] { 51, 10 });
        MAX_COST.put(Enchantment.silkTouch, new int[] { 65, 0 });
        MAX_COST.put(Enchantment.unbreaking, new int[] { 55, 8 });
        MAX_COST.put(Enchantment.fortune, new int[] { 65, 9 });
        MAX_COST.put(Enchantment.field_151370_z, new int[] { 65, 9 });
        MAX_COST.put(Enchantment.field_151369_A, new int[] { 65, 9 });
    }

    private VanillaEnchantments() {}

    /** Enchantment.getMaxCost: 26.3's for 1.7.10's enchantments, the enchantment's own for the others. */
    public static int maxCost(Enchantment e, int level) {
        int[] c = MAX_COST.get(e);
        return c == null ? e.getMaxEnchantability(level) : c[0] + c[1] * (level - 1);
    }

    // ------------------------------------------------------------------ armor

    /** The levels of an enchantment of each armor piece worn, added (an attribute's modifiers from each slot). */
    public static int armorLevels(EntityLivingBase e, Enchantment ench) {
        int sum = 0;
        for (int slot = 1; slot <= 4; slot++) {
            sum += ModEnchantments.level(ench, e.getEquipmentInSlot(slot));
        }
        return sum;
    }

    /** LivingEntity.igniteForTicks: burning_time, 1 less 0.15 a level of Fire Protection (0 at least). */
    public static int burningTicks(Entity e, int ticks) {
        if (!(e instanceof EntityLivingBase)) {
            return ticks;
        }
        double factor = Math.max(0.0D, 1.0D - 0.15D * armorLevels((EntityLivingBase) e, Enchantment.fireProtection));
        return MathHelper.ceiling_double_int(ticks * factor);
    }

    /** explosion_knockback_resistance: 0.15 a level of Blast Protection, 1 at most. */
    public static double explosionKnockbackResistance(EntityLivingBase e) {
        return Math.min(1.0D, 0.15D * armorLevels(e, Enchantment.blastProtection));
    }

    /** ServerExplosion: the knockback times 1 - explosion_knockback_resistance (a living thing's). */
    public static double explosionKnockback(Entity e, double knockback) {
        return e instanceof EntityLivingBase ? knockback * (1.0D - explosionKnockbackResistance((EntityLivingBase) e))
            : knockback;
    }

    /**
     * Thorns' post_attack, its victim enchanted (EnchantmentHelper.doPostAttackEffects): each piece it has on (slots
     * any: a mob's equipment, a player's armor, as 1.7.10's getLastActiveItems) by itself, 0.15 a level of chance to hurt the attacker by 1 to 5 (damage_entity of thorns) and take 2 of
     * the piece's durability (change_item_damage).
     */
    public static void thorns(EntityLivingBase victim, Entity attacker) {
        if (attacker == null || victim.worldObj.isRemote) {
            return;
        }
        ItemStack[] items = victim.getLastActiveItems();
        for (int i = 0; i < items.length; i++) {
            ItemStack s = items[i];
            int level = ModEnchantments.level(Enchantment.thorns, s);
            if (level <= 0 || victim.getRNG()
                .nextFloat() >= 0.15F * level) {
                continue;
            }
            float damage = 1.0F + (attacker instanceof EntityLivingBase ? ((EntityLivingBase) attacker).getRNG()
                : victim.getRNG()).nextFloat() * 4.0F;
            // LivingEntity.playSecondaryHurtSound: enchant.thorns.hit at the attacker when it took the damage
            if (attacker.attackEntityFrom(DamageSource.causeThornsDamage(victim), damage)) {
                attacker.worldObj.playSoundEffect(
                    attacker.posX,
                    attacker.posY,
                    attacker.posZ,
                    com.futureold.FutureOld.MOD_ID + ":enchant.thorns.hit",
                    1.0F,
                    1.0F);
            }
            s.damageItem(2, victim);
            if (s.stackSize <= 0) {
                // a player's armor inventory or a mob's equipment, as the array itself
                items[i] = null;
            }
        }
    }

    // ------------------------------------------------------------------ the items

    private static boolean isSweeping(Enchantment e) {
        return "enchantment.modernposes.sweeping".equals(e.getName());
    }

    /** supported_items where 1.7.10's differ, or null for 1.7.10's answer. */
    public static Boolean canApply(Enchantment e, ItemStack s) {
        if (s == null) {
            return null;
        }
        if (s.getItem() instanceof ItemHoe
            && (e == Enchantment.efficiency || e == Enchantment.fortune || e == Enchantment.silkTouch)) {
            return true;
        }
        if (e == Enchantment.silkTouch && s.getItem() == Items.shears) {
            return false;
        }
        if (isSweeping(e) && s.getItem() instanceof ItemSpear) {
            return false;
        }
        if (crossbowBowEnchantment(e, s)) {
            return true;
        }
        return null;
    }

    /** Power and Flame go on the crossbow too (not 26.3's: its crossbow takes neither), as on the bow. */
    private static boolean crossbowBowEnchantment(Enchantment e, ItemStack s) {
        return s.getItem() instanceof ItemCrossbow && (e == Enchantment.power || e == Enchantment.flame);
    }

    /** primary_items where 1.7.10's (with Forge: what the enchantment goes on) differ, or null. */
    public static Boolean atTable(Enchantment e, ItemStack s) {
        if (s == null) {
            return null;
        }
        if (e instanceof EnchantmentDamage && s.getItem() instanceof ItemAxe) {
            return false;
        }
        if (e == Enchantment.thorns && s.getItem() instanceof ItemArmor && ((ItemArmor) s.getItem()).armorType != 1) {
            return false;
        }
        if (crossbowBowEnchantment(e, s)) {
            return true;
        }
        return null;
    }
}
