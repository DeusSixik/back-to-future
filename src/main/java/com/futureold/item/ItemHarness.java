package com.futureold.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * 26.3's harness (Items.HARNESS, Equippable.harness): one of the 16 colors, one to a stack, worn in the body slot of
 * an adult happy ghast (can_equip_harness), put on by a click on it or by a dispenser, its sound
 * entity.happy_ghast.equip; shears take it off (entity.happy_ghast.unequip). Its look on the ghast is 26.3's equipment
 * texture (entity/equipment/happy_ghast_body/&lt;color&gt;_harness), its curtain of the color. The wearing is the
 * ghast's (entity/EntityHappyGhast).
 */
public class ItemHarness extends Item {

    /** DyeColor's order. */
    public static final String[] COLORS = { "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink",
        "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black" };

    public final int color;

    public ItemHarness(int color) {
        this.color = color;
        setMaxStackSize(1);
    }

    /** By its 26.3 id (white_harness, ...), or null. */
    public static ItemHarness of(String id) {
        if (!id.endsWith("_harness")) {
            return null;
        }
        int i = java.util.Arrays.asList(COLORS)
            .indexOf(id.substring(0, id.length() - "_harness".length()));
        return i < 0 ? null : new ItemHarness(i);
    }

    /** ItemTags.HARNESSES. */
    public static boolean is(ItemStack s) {
        return s != null && s.getItem() instanceof ItemHarness;
    }

    public String colorName() {
        return COLORS[this.color];
    }
}
