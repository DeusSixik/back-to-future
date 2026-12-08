package com.futureold.item;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.storage.MapData;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * An explorer map of 26.3 (buried_trial_chambers_map, plains_village_map...: a MapItem of its own item and sprite): a
 * 1.7.10 map, its damage its map's id as filled_map's, so that 1.7.10 ticks, fills and sends it as one; made by
 * item/ExplorerMaps with its structure's mark, drawn by client/ExplorerMapRender (in a hand and, as a map,
 * in a frame: MixinRenderItemFrame). Clonable with empty maps (recipe/ExplorerMapCloning), not extendable
 * (26.3's tags clonable_maps and extendable_maps). No creative tab, as 26.3.
 */
public class ItemExplorerMap extends ItemMap {

    public ItemExplorerMap() {
        super();
    }

    /** MapId.addToTooltip: its id (unless named), and its scale when advanced; an unknown one when not sent yet. */
    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> lines, boolean advanced) {
        MapData data = getMapData(stack, player.worldObj);
        if (data == null) {
            lines.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal("futureold.filled_map.unknown"));
            return;
        }
        if (!stack.hasDisplayName()) {
            lines.add(
                EnumChatFormatting.GRAY
                    + StatCollector.translateToLocalFormatted("futureold.filled_map.id", stack.getItemDamage()));
        }
        if (advanced) {
            int scale = Math.min(data.scale, 4);
            lines.add(
                EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted("futureold.filled_map.scale", 1 << scale));
            lines.add(EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted("futureold.filled_map.level", scale, 4));
        }
    }
}
