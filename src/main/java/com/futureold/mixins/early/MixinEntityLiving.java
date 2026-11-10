package com.futureold.mixins.early;

import java.util.Random;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.item.ModItems;

/**
 * Wolf.canBeLeashed: not an angry wolf.
 * <p>
 * Mob.populateDefaultEquipmentSlots: 26.3's armor of six tiers (leather, copper, gold, chain, iron, diamond; first
 * nextInt(3), then three 0.1087 chances of one more) instead of 1.7.10's five (nextInt(2), 0.095). The rest is as
 * vanilla's: the 0.15 chance by the local difficulty, head to feet, each next slot stopping at 0.1 (hard) or 0.25.
 */
@Mixin(EntityLiving.class)
public abstract class MixinEntityLiving {

    @Inject(method = "allowLeashing", at = @At("HEAD"), cancellable = true)
    private void futureold$angryWolf(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof EntityWolf && ((EntityWolf) (Object) this).isAngry()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "addRandomArmor", at = @At("HEAD"), cancellable = true)
    private void futureold$armorTiers(CallbackInfo ci) {
        EntityLiving mob = (EntityLiving) (Object) this;
        World world = mob.worldObj;
        Random random = mob.getRNG();
        ci.cancel();
        if (random.nextFloat() >= 0.15F * world.func_147462_b(mob.posX, mob.posY, mob.posZ)) {
            return;
        }
        int tier = random.nextInt(3);
        for (int i = 1; i <= 3; i++) {
            if (random.nextFloat() < 0.1087F) {
                tier++;
            }
        }
        float partial = world.difficultySetting == EnumDifficulty.HARD ? 0.1F : 0.25F;
        // Head (slot 4) to feet (slot 1)
        for (int slot = 4; slot >= 1; slot--) {
            if (slot < 4 && random.nextFloat() < partial) {
                break;
            }
            if (mob.getEquipmentInSlot(slot) == null) {
                ItemStack armor = armor(slot, tier);
                if (armor != null) {
                    mob.setCurrentItemOrArmor(slot, armor);
                }
            }
        }
    }

    /** Mob.getEquipmentForSlot: copper is tier 1, vanilla's tiers come after it. */
    private static ItemStack armor(int slot, int tier) {
        if (tier == 1) {
            return ModItems.stack("copper_" + new String[] { "boots", "leggings", "chestplate", "helmet" }[slot - 1], 1);
        }
        Item item = EntityLiving.getArmorItemForSlot(slot, tier == 0 ? 0 : tier - 1);
        return item == null ? null : new ItemStack(item);
    }
}
