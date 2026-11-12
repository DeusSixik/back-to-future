package com.futureold.recipe;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.RecipeSorter;
import net.minecraftforge.oredict.RecipeSorter.Category;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import com.futureold.FutureOld;
import com.futureold.content.Refs;
import com.futureold.content.Spec;

import cpw.mods.fml.common.registry.GameRegistry;

/**
 * The recipes of recipes.json (26.3's crafting and smelting recipes of the mod's content). Ingredients are items or
 * ore dictionary names, whose members the file lists too (26.3's tags, and Forge's names such as plankWood).
 */
public final class ModRecipes {

    private ModRecipes() {}

    /** Call in init, when all items exist. */
    public static void register() {
        Spec.RecipeSpec spec = Spec.recipes();
        for (Map.Entry<String, List<String>> e : spec.ore.entrySet()) {
            for (String ref : e.getValue()) {
                ItemStack stack = Refs.stack(ref, 1);
                if (stack != null) {
                    OreDictionary.registerOre(e.getKey(), stack);
                }
            }
        }
        int skipped = 0;
        for (Spec.Shaped r : spec.shaped) {
            ItemStack out = Refs.stack(r.result, r.count);
            List<Object> args = new ArrayList<>(r.pattern);
            boolean ok = out != null;
            for (Map.Entry<String, String> k : r.key.entrySet()) {
                Object ing = ingredient(k.getValue());
                ok &= ing != null;
                args.add(
                    k.getKey()
                        .charAt(0));
                args.add(ing);
            }
            if (ok) {
                GameRegistry.addRecipe(new ShapedOreRecipe(out, args.toArray()));
            } else {
                skipped++;
            }
        }
        for (Spec.Shapeless r : spec.shapeless) {
            ItemStack out = Refs.stack(r.result, r.count);
            if (out != null && r.effects != null) {
                com.futureold.item.ItemSuspiciousStew.setEffects(out, r.effects);
            }
            List<Object> args = new ArrayList<>();
            boolean ok = out != null;
            for (String i : r.ingredients) {
                Object ing = ingredient(i);
                ok &= ing != null;
                args.add(ing);
            }
            if (ok) {
                GameRegistry.addRecipe(new ShapelessOreRecipe(out, args.toArray()));
            } else {
                skipped++;
            }
        }
        RecipeSorter.register(
            FutureOld.MOD_ID + ":shield_decoration",
            ShieldDecorationRecipe.class,
            Category.SHAPELESS,
            "after:minecraft:shapeless");
        GameRegistry.addRecipe(new ShieldDecorationRecipe());
        RecipeSorter.register(
            FutureOld.MOD_ID + ":decorated_pot",
            DecoratedPotRecipe.class,
            Category.SHAPED,
            "after:minecraft:shaped");
        GameRegistry.addRecipe(new DecoratedPotRecipe());
        RecipeSorter.register(
            FutureOld.MOD_ID + ":tipped_arrow",
            TippedArrowRecipe.class,
            Category.SHAPED,
            "after:minecraft:shaped");
        GameRegistry.addRecipe(new TippedArrowRecipe());
        RecipeSorter.register(
            FutureOld.MOD_ID + ":transmute",
            TransmuteRecipe.class,
            Category.SHAPELESS,
            "after:minecraft:shapeless");
        for (Spec.Transmute r : spec.transmute) {
            ItemStack out = Refs.stack(r.result, 1);
            Object input = ingredient(r.input);
            Object material = ingredient(r.material);
            if (out != null && input != null && material != null) {
                GameRegistry.addRecipe(new TransmuteRecipe(input, material, out));
            } else {
                skipped++;
            }
        }
        for (Spec.Smelting r : spec.smelting) {
            ItemStack in = Refs.stack(r.input, 1);
            ItemStack out = Refs.stack(r.result, r.count);
            if (in != null && out != null) {
                GameRegistry.addSmelting(in, out, r.xp);
            } else {
                skipped++;
            }
        }
        if (skipped > 0) {
            FutureOld.LOGGER.warn("{} recipes name items the game does not have", skipped);
        }
    }

    private static Object ingredient(String ref) {
        return ref.startsWith("ore:") ? ref.substring(4) : Refs.stack(ref, 1);
    }

}
