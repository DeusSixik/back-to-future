package com.futureold.compat.nei;

import java.util.List;

import net.minecraft.item.ItemStack;

import com.futureold.content.Refs;
import com.futureold.recipe.Workstations;

/** The stonecutter's recipes (recipe/Workstations). */
public class StonecuttingHandler extends OneToOneHandler {

    static final String ID = "futureold.stonecutting";

    @Override
    String id() {
        return ID;
    }

    @Override
    List<ItemStack[]> recipes() {
        return Workstations.stonecuttingRecipes();
    }

    @Override
    ItemStack station() {
        return Refs.stack("futureold:stonecutter:0", 1);
    }
}
