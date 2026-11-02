package com.futureold.recipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.futureold.content.Refs;
import com.futureold.content.Spec;

/**
 * The workstations' recipes from 26.3 (recipes.json): what the stonecutter makes of an item (its results in order),
 * and what the blast furnace and the smoker cook (with their experience).
 */
public final class Workstations {

    private static Map<String, List<ItemStack>> stonecutting;
    private static Map<String, Spec.Smelting> blasting;
    private static Map<String, Spec.Smelting> smoking;

    private Workstations() {}

    private static String key(ItemStack s) {
        return Item.getIdFromItem(s.getItem()) + ":" + s.getItemDamage();
    }

    private static synchronized void load() {
        if (stonecutting != null) {
            return;
        }
        Spec.RecipeSpec spec = Spec.recipes();
        stonecutting = new HashMap<>();
        for (Spec.Smelting r : spec.stonecutting) {
            ItemStack in = Refs.stack(r.input, 1);
            ItemStack out = Refs.stack(r.result, r.count);
            if (in != null && out != null) {
                stonecutting.computeIfAbsent(key(in), k -> new ArrayList<>())
                    .add(out);
            }
        }
        blasting = byInput(spec.blasting);
        smoking = byInput(spec.smoking);
    }

    private static Map<String, Spec.Smelting> byInput(List<Spec.Smelting> list) {
        Map<String, Spec.Smelting> out = new HashMap<>();
        for (Spec.Smelting r : list) {
            ItemStack in = Refs.stack(r.input, 1);
            if (in != null && Refs.stack(r.result, 1) != null) {
                out.put(key(in), r);
            }
        }
        return out;
    }

    /** What the stonecutter makes of an item, or none. */
    public static List<ItemStack> stonecutting(ItemStack in) {
        load();
        List<ItemStack> l = in == null ? null : stonecutting.get(key(in));
        return l == null ? Collections.<ItemStack>emptyList() : l;
    }

    /** What a blast furnace (blast) or a smoker cooks an item into, or null. */
    public static ItemStack cooked(ItemStack in, boolean blast) {
        load();
        Spec.Smelting r = in == null ? null : (blast ? blasting : smoking).get(key(in));
        return r == null ? null : Refs.stack(r.result, r.count);
    }

}
