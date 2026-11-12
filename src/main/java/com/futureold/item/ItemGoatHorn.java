package com.futureold.item;

import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.futureold.FutureOld;
import com.futureold.block.Vibrations;
import com.futureold.entity.EntityGoat;
import com.grihail.modernposes.api.HornItem;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * 26.3's goat horn (InstrumentItem): uncommon, one to a stack, its instrument (26.3's registry instrument/: a sound, a
 * use duration of 7 s, a range of 256) its damage, in the goat_horns tag's order (Ponder, Sing, Seek, Feel; the
 * screaming goats' Admire, Call, Yearn, Dream), the first by default (Items.GOAT_HORN's ponder_goat_horn). Used, it
 * plays the instrument's sound at range / 16 (heard 256 away), makes a vibration (INSTRUMENT_PLAY, frequency 3) and
 * is held up for the use duration, no horn playing again for as long; the instrument's name is its tooltip.
 * <p>
 * 1.7.10's ways: no item cooldowns, so the end of it is kept in the player's entity data (as the wind charge's) and is
 * not drawn on the item; the sound stays where it was played (26.3's follows the player). The arm's TOOT_HORN pose is
 * Modern Poses' ({@link HornItem}); the horn in the hand, raised while played, is client/GoatHornRender.
 */
public class ItemGoatHorn extends Item implements HornItem {

    private static final String COOLDOWN = FutureOld.MOD_ID + ":goat_horn_cooldown";

    /** 26.3's Instrument of the registry (goats.json). */
    public static final class Instrument {

        /** Its id (ponder_goat_horn...), its sound event, use_duration (seconds) and range. */
        public String id;
        public String sound;
        public float use_duration;
        public float range;
    }

    public ItemGoatHorn() {
        setMaxStackSize(1);
        setHasSubtypes(true);
        setMaxDamage(0);
    }

    /** InstrumentItem.create: a goat horn of the instrument (its damage). */
    public static ItemStack create(int instrument) {
        ItemStack horn = ModItems.stack("goat_horn", 1);
        if (horn != null) {
            horn.setItemDamage(instrument);
        }
        return horn;
    }

    /** The instrument of the stack, if its damage is one. */
    public static Instrument instrument(ItemStack stack) {
        List<Instrument> all = EntityGoat.data().instruments;
        int i = stack.getItemDamage();
        return i >= 0 && i < all.size() ? all.get(i) : null;
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.uncommon;
    }

    /** ItemUseAnimation.TOOT_HORN: none of 1.7.10's (the arm is Modern Poses', {@link HornItem}). */
    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.none;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        Instrument instrument = instrument(stack);
        return instrument == null ? 0 : MathHelper.floor_float(instrument.use_duration * 20.0F);
    }

    /**
     * use: with an instrument and no horn just played, held up, played, then none for the use duration; the item
     * used stat.
     */
    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        Instrument instrument = instrument(stack);
        if (instrument == null || world.getTotalWorldTime() < player.getEntityData()
            .getLong(COOLDOWN)) {
            return stack;
        }
        player.setItemInUse(stack, getMaxItemUseDuration(stack));
        play(world, player, instrument);
        int cooldown = MathHelper.floor_float(instrument.use_duration * 20.0F);
        if (cooldown > 0) {
            player.getEntityData()
                .setLong(COOLDOWN, world.getTotalWorldTime() + cooldown);
        }
        player.addStat(StatList.objectUseStats[Item.getIdFromItem(this)], 1);
        return stack;
    }

    /**
     * play: the sound at range / 16 for all but the player from the server, for the player by its own client; the
     * vibration.
     */
    private static void play(World world, EntityPlayer player, Instrument instrument) {
        String sound = FutureOld.MOD_ID + ":" + instrument.sound;
        float volume = instrument.range / 16.0F;
        if (world.isRemote) {
            player.playSound(sound, volume, 1.0F);
        } else {
            world.playSoundToNearExcept(player, sound, volume, 1.0F);
            Vibrations.emit(world, player.posX, player.posY, player.posZ, 3, player);
        }
    }

    /** The instrument's description, gray. */
    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        Instrument instrument = instrument(stack);
        if (instrument != null) {
            lines.add(
                EnumChatFormatting.GRAY
                    + StatCollector.translateToLocal(FutureOld.MOD_ID + ".instrument." + instrument.id));
        }
    }

    /** generateInstrumentTypes: a horn of each instrument of goat_horns, in the tag's order. */
    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        int n = EntityGoat.data().instruments.size();
        for (int i = 0; i < Math.max(n, 1); i++) {
            list.add(new ItemStack(item, 1, i));
        }
    }
}
