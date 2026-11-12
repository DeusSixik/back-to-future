package com.futureold.compat.nei;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;

import com.futureold.item.ModItems;

import codechicken.nei.NEIServerUtils;
import codechicken.nei.recipe.BrewingRecipeHandler;

/**
 * The brewing of lingering potions (mixins/early/MixinTileEntityBrewingStand): dragon's breath turns a splash potion
 * into the lingering potion of the same damage, and the other ingredients brew lingering potions as splash ones (the
 * stand takes them as vanilla potions). The recipes join NEI's brewing list, which its brewing tab shows; this handler
 * answers what NEI's skips: lookups of the mod's lingering potions and of dragon's breath.
 */
public class LingeringBrewingHandler extends BrewingRecipeHandler {

    private static Item lingering;
    private static ItemStack breath;

    /** Call once NEI has found vanilla's brewing (before plugins load). */
    static void addRecipes() {
        ItemStack l = ModItems.stack("lingering_potion", 1);
        breath = ModItems.stack("dragon_breath", 1);
        if (l == null || breath == null) {
            return;
        }
        lingering = l.getItem();
        List<BrewingRecipe> vanilla = new ArrayList<>(apotions);
        TreeSet<Integer> splash = new TreeSet<>();
        for (BrewingRecipe r : vanilla) {
            int pre = r.precursorPotion.item.getItemDamage(), out = r.result.item.getItemDamage();
            if (r.result.item.getItem() != Items.potionitem || !ItemPotion.isSplash(out)) {
                continue;
            }
            splash.add(out);
            if (r.precursorPotion.item.getItem() == Items.potionitem && ItemPotion.isSplash(pre)) {
                apotions.add(
                    new BrewingRecipe(
                        r.ingredient.item.copy(),
                        new ItemStack(lingering, 1, pre),
                        new ItemStack(lingering, 1, out)));
            }
        }
        for (int d : splash) {
            apotions
                .add(new BrewingRecipe(breath.copy(), new ItemStack(Items.potionitem, 1, d), new ItemStack(lingering, 1, d)));
        }
    }

    private static boolean ours(ItemStack s) {
        return lingering != null && s != null
            && (s.getItem() == lingering || NEIServerUtils.areStacksSameType(s, breath));
    }

    @Override
    public void loadCraftingRecipes(ItemStack result) {
        if (!ours(result)) {
            return;
        }
        for (BrewingRecipe r : new ArrayList<>(apotions)) {
            if (NEIServerUtils.areStacksSameType(r.result.item, result)) {
                this.arecipes.add(new CachedBrewingRecipe(r));
            }
        }
    }

    @Override
    public void loadUsageRecipes(ItemStack ingredient) {
        if (!ours(ingredient)) {
            return;
        }
        for (BrewingRecipe r : new ArrayList<>(apotions)) {
            if (NEIServerUtils.areStacksSameType(r.ingredient.item, ingredient)
                || NEIServerUtils.areStacksSameType(r.precursorPotion.item, ingredient)) {
                this.arecipes.add(new CachedBrewingRecipe(r));
            }
        }
    }
}
