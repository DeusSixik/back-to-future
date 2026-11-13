package com.futureold.item;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import com.google.common.collect.Multimap;
import com.grihail.modernposes.api.WeaponItem;

/**
 * 26.3's MaceItem: epic, one to a stack, 500 uses, enchantability 15, repaired with breeze rods; attack damage 5 more
 * (6 with the player's 1) at an attack speed of 0.6 (-3.4: Modern Poses' attack charge); a hit costs a use (Weapon 1),
 * a block with any hardness 2 (Tool: damagePerBlock 2, mining speed 1), and in creative it breaks no blocks
 * (canDestroyBlocksInCreative false: the client by MixinPlayerControllerMP, the server by Riptide's BreakEvent).
 * Its smash and enchantments: item/Maces; players' attacks reach it through Modern Poses (WeaponItem), mobs' through
 * MixinEntityMob. Weapon enchantments of 26.3 it takes besides its own: Smite and Bane of Arthropods, Fire Aspect (at
 * the anvil only, primary_items melee_weapon) and Unbreaking (MixinEnchantment).
 */
public class ItemMace extends Item implements WeaponItem {

    public ItemMace() {
        setMaxStackSize(1);
        setMaxDamage(500);
        setFull3D();
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.epic;
    }

    @Override
    public int getItemEnchantability() {
        return 15;
    }

    @Override
    public boolean getIsRepairable(ItemStack stack, ItemStack material) {
        return ModItems.is(material, "breeze_rod");
    }

    @Override
    public double attackSpeedModifier() {
        return -3.4D;
    }

    /** createAttributes: attack damage +5 in the main hand (the speed's: Modern Poses). */
    @Override
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public Multimap getItemAttributeModifiers() {
        Multimap map = super.getItemAttributeModifiers();
        map.put(
            SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName(),
            new AttributeModifier(field_111210_e, "Weapon modifier", 5.0D, 0));
        return map;
    }

    @Override
    public DamageSource attackDamageSource(ItemStack stack, EntityLivingBase attacker) {
        return Maces.attackSource(attacker);
    }

    @Override
    public float attackDamageBonus(ItemStack stack, EntityLivingBase attacker, Entity target, float damage,
        DamageSource source) {
        return Maces.attackDamageBonus(stack, attacker);
    }

    @Override
    public void hurtEnemy(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        Maces.hurtEnemy(target, attacker);
    }

    /** postHurtEnemy: the smash's fall ends, and the hit costs a use (Weapon 1). */
    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        Maces.postHurtEnemy(attacker);
        stack.damageItem(1, attacker);
        return true;
    }

    /** Tool(damagePerBlock 2): a block that is not broken at once costs two uses. */
    @Override
    public boolean onBlockDestroyed(ItemStack stack, World world, Block block, int x, int y, int z,
        EntityLivingBase miner) {
        if (block.getBlockHardness(world, x, y, z) != 0.0F) {
            stack.damageItem(2, miner);
        }
        return true;
    }
}
