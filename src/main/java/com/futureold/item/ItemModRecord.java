package com.futureold.item;

import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import com.futureold.FutureOld;

/**
 * A music disc of 26.3 (its JukeboxSong): played by 1.7.10's jukebox as a record named {@code records.<name>}, its
 * sound the mod's {@code music_disc.<name>} (streamed), its song's name item.record.<name>.desc; uncommon, one to a
 * stack. Its comparator signal is the song's (MixinBlockJukebox; 1.7.10 counts records by their item ids).
 */
public class ItemModRecord extends ItemRecord {

    /** JukeboxSong.comparatorOutput. */
    public final int comparatorOutput;

    public ItemModRecord(String name, int comparatorOutput) {
        super(name);
        this.comparatorOutput = comparatorOutput;
    }

    @Override
    public ResourceLocation getRecordResource(String name) {
        return new ResourceLocation(FutureOld.MOD_ID, "music_disc." + this.recordName);
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.uncommon;
    }
}
