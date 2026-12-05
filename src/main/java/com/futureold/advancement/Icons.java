package com.futureold.advancement;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

import com.futureold.block.Archaeology;
import com.futureold.block.BlockDecoratedPot;
import com.futureold.block.OminousBanner;
import com.futureold.content.Refs;
import com.google.gson.JsonObject;

/** An advancement's icon (26.3's ItemStackTemplate): the mod's item, the ominous banner, a pot with its sherds. */
final class Icons {

    private Icons() {}

    static ItemStack make(JsonObject o) {
        if (o.has("ominous_banner")) {
            return OminousBanner.create();
        }
        ItemStack s = Refs.stack(
            o.get("item")
                .getAsString(),
            1);
        if (s == null) {
            return new ItemStack(Blocks.stone);
        }
        if (o.has("pot")) {
            JsonObject pot = o.getAsJsonObject("pot");
            ItemStack[] sides = new ItemStack[4];
            String[] names = { "back", "left", "right", "front" };
            for (int i = 0; i < 4; i++) {
                // A side the template has not is a brick (PotDecorations)
                sides[i] = pot.has(names[i]) ? Refs.stack(
                    pot.get(names[i])
                        .getAsString(),
                    1) : Archaeology.brick();
            }
            ItemStack p = BlockDecoratedPot.item(sides);
            if (p != null) {
                return p;
            }
        }
        return s;
    }
}
