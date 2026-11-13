package com.futureold.block;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/**
 * 26.3's ominous banner (Raid.getOminousBannerInstance): a white banner of eight layers (getBannerComponentPatch) with
 * its own name (item_name block.minecraft.ominous_banner), uncommon, its layers left out of the tooltip
 * (tooltip_display). 1.7.10's stacks have no components: those three are one mark, "Ominous", next to the layers; a
 * placed banner keeps it in its tile and gives it back when broken (the banner loot table copies item_name,
 * tooltip_display and rarity). Patrol captains wear it (entity/EntityModRaider).
 */
public final class OminousBanner {

    /** The mark of the ominous banner's item_name, tooltip_display and rarity. */
    public static final String TAG = "Ominous";

    /** getBannerComponentPatch's layers, the colors by BannerPatterns.COLOR_NAMES. */
    public static final List<BannerPatterns.Layer> LAYERS = Collections.unmodifiableList(
        Arrays.asList(
            new BannerPatterns.Layer("rhombus", 9),
            new BannerPatterns.Layer("stripe_bottom", 8),
            new BannerPatterns.Layer("stripe_center", 7),
            new BannerPatterns.Layer("border", 8),
            new BannerPatterns.Layer("stripe_middle", 15),
            new BannerPatterns.Layer("half_horizontal", 8),
            new BannerPatterns.Layer("circle", 8),
            new BannerPatterns.Layer("border", 15)));

    private OminousBanner() {}

    private static Item white() {
        return BlockBanner.itemsByColor()
            .get("white");
    }

    /** Raid.getOminousBannerInstance: one ominous banner (null without the white banner). */
    public static ItemStack create() {
        Item white = white();
        if (white == null) {
            return null;
        }
        return mark(BannerPatterns.with(new ItemStack(white), LAYERS));
    }

    /** The stack with the ominous banner's mark. */
    public static ItemStack mark(ItemStack banner) {
        NBTTagCompound tag = banner.hasTagCompound() ? banner.getTagCompound() : new NBTTagCompound();
        tag.setBoolean(TAG, true);
        banner.setTagCompound(tag);
        return banner;
    }

    /** Whether a stack has the ominous banner's name, rarity and hidden layers. */
    public static boolean isMarked(ItemStack s) {
        return s != null && s.hasTagCompound()
            && s.getTagCompound()
                .getBoolean(TAG);
    }

    /**
     * ItemStack.matches with the ominous banner: one white banner, its tag the very one of getOminousBannerInstance
     * (a renamed one or another's layers do not match).
     */
    public static boolean matches(ItemStack s) {
        if (s == null || s.stackSize != 1 || s.getItem() != white() || !s.hasTagCompound()) {
            return false;
        }
        ItemStack template = create();
        return template != null && template.getItemDamage() == s.getItemDamage()
            && template.getTagCompound()
                .equals(s.getTagCompound());
    }
}
