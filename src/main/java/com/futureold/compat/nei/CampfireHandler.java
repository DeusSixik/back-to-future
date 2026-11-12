package com.futureold.compat.nei;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;

import com.futureold.block.BlockCampfire;
import com.futureold.content.Refs;

/** What a campfire cooks (BlockCampfire.cooked: the furnace's recipes that make food). */
public class CampfireHandler extends OneToOneHandler {

    static final String ID = "futureold.campfire";

    private static List<ItemStack[]> recipes;

    @Override
    String id() {
        return ID;
    }

    /** Read once, when NEI first asks (in game, so after every mod's furnace recipes). */
    @Override
    List<ItemStack[]> recipes() {
        synchronized (CampfireHandler.class) {
            if (recipes == null) {
                List<ItemStack[]> list = new ArrayList<>();
                @SuppressWarnings("unchecked")
                Map<ItemStack, ItemStack> smelting = FurnaceRecipes.smelting()
                    .getSmeltingList();
                for (Map.Entry<ItemStack, ItemStack> e : smelting.entrySet()) {
                    ItemStack out = BlockCampfire.cooked(e.getKey());
                    if (out != null) {
                        list.add(new ItemStack[] { e.getKey(), out });
                    }
                }
                recipes = Collections.unmodifiableList(list);
            }
            return recipes;
        }
    }

    @Override
    ItemStack station() {
        return Refs.stack("futureold:campfire:0", 1);
    }
}
