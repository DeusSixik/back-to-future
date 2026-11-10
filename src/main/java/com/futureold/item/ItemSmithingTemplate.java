package com.futureold.item;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import com.futureold.FutureOld;

/**
 * 26.3's netherite upgrade smithing template (SmithingTemplateItem.createNetheriteUpgradeTemplate): uncommon, its
 * tooltip (what it applies to and what it takes), the icons its smithing table slots show when empty
 * (client/SmithingGui). The mod does not put it in the world (26.3's bastions): the world's generator does.
 */
public class ItemSmithingTemplate extends Item {

    /** The base slot's empty icons (createNetheriteUpgradeIconList; no nautilus armor in the mod). */
    public static final String[] BASE_ICONS = { "helmet", "sword", "chestplate", "pickaxe", "leggings", "axe",
        "boots", "hoe", "shovel", "spear" };
    public static final String[] ADDITION_ICONS = { "ingot" };

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.uncommon;
    }

    @Override
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        String gray = EnumChatFormatting.GRAY.toString(), blue = EnumChatFormatting.BLUE.toString();
        lines.add(gray + text("smithing_template"));
        lines.add("");
        lines.add(gray + text("smithing_template.applies_to"));
        lines.add(" " + blue + text("smithing_template.netherite_upgrade.applies_to"));
        lines.add(gray + text("smithing_template.ingredients"));
        lines.add(" " + blue + text("smithing_template.netherite_upgrade.ingredients"));
    }

    public static String text(String key) {
        return StatCollector.translateToLocal(FutureOld.MOD_ID + "." + key);
    }
}
