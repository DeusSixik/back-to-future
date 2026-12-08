package com.futureold.recipe;

import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

import com.futureold.item.ItemExplorerMap;

/**
 * 26.3's map_cloning for its explorer maps (a transmute recipe of #clonable_maps and 1 to 8 empty maps, the material's
 * count added to the result): an explorer map and empty maps make that many more of it, the same map. 1.7.10's
 * RecipesMapCloning clones filled maps only.
 */
public class ExplorerMapCloning implements IRecipe {

    @Override
    public boolean matches(InventoryCrafting grid, World world) {
        return getCraftingResult(grid) != null;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        ItemStack map = null;
        int empty = 0;
        for (int slot = 0; slot < grid.getSizeInventory(); slot++) {
            ItemStack stack = grid.getStackInSlot(slot);
            if (stack == null) {
                continue;
            }
            if (stack.getItem() instanceof ItemExplorerMap) {
                if (map != null) {
                    return null;
                }
                map = stack;
            } else if (stack.getItem() == Items.map) {
                empty++;
            } else {
                return null;
            }
        }
        if (map == null || empty < 1 || empty > 8) {
            return null;
        }
        ItemStack out = map.copy();
        out.stackSize = 1 + empty;
        return out;
    }

    @Override
    public int getRecipeSize() {
        return 9;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return null;
    }
}
