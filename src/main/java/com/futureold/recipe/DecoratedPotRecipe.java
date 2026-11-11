package com.futureold.recipe;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

import com.futureold.block.Archaeology;
import com.futureold.block.BlockDecoratedPot;

/**
 * 26.3's DecoratedPotRecipe (crafting_decorated_pot): four of decorated_pot_ingredients (bricks, sherds) in a 3x3
 * grid's middle edges and nothing else make a pot whose sides they are: the top one its back, the left and right its
 * left and right, the bottom one its front.
 */
public class DecoratedPotRecipe implements IRecipe {

    /** back (1, 0), left (0, 1), right (2, 1), front (1, 2): PotDecorations' order. */
    private static final int[][] SLOTS = { { 1, 0 }, { 0, 1 }, { 2, 1 }, { 1, 2 } };

    @Override
    public boolean matches(InventoryCrafting grid, World world) {
        return sides(grid) != null;
    }

    private static ItemStack[] sides(InventoryCrafting grid) {
        if (grid.getSizeInventory() != 9) {
            return null;
        }
        int count = 0;
        for (int i = 0; i < 9; i++) {
            if (grid.getStackInSlot(i) != null) {
                count++;
            }
        }
        if (count != 4) {
            return null;
        }
        ItemStack[] out = new ItemStack[4];
        for (int i = 0; i < 4; i++) {
            ItemStack s = grid.getStackInRowAndColumn(SLOTS[i][0], SLOTS[i][1]);
            if (!Archaeology.isPotIngredient(s)) {
                return null;
            }
            out[i] = s.copy();
            out[i].stackSize = 1;
        }
        return out;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        ItemStack[] sides = sides(grid);
        return sides == null ? null : BlockDecoratedPot.item(sides);
    }

    @Override
    public int getRecipeSize() {
        return 9;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return com.futureold.content.Refs.stack(Archaeology.data().pot, 1);
    }
}
