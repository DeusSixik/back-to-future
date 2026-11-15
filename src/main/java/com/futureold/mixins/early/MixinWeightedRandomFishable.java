package com.futureold.mixins.early;

import java.util.Random;

import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomFishable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.item.ModEnchantments;

/**
 * gameplay/fishing/treasure: the bow, the fishing rod and the book are enchanted with 30 levels of on_random_loot (its
 * treasures too: Mending, Frost Walker, the curses), not as at the enchanting table (item/ModEnchantments).
 */
@Mixin(WeightedRandomFishable.class)
public abstract class MixinWeightedRandomFishable {

    @Redirect(
        method = "func_150708_a",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/enchantment/EnchantmentHelper;addRandomEnchantment(Ljava/util/Random;Lnet/minecraft/item/ItemStack;I)Lnet/minecraft/item/ItemStack;"))
    private ItemStack futureold$randomLoot(Random random, ItemStack stack, int levels) {
        return ModEnchantments.enchantRandomLoot(random, stack, levels);
    }
}
