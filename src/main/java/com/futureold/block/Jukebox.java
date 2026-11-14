package com.futureold.block;

import net.minecraft.block.BlockJukebox;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.futureold.item.ItemModRecord;

/**
 * 26.3's jukebox (JukeboxBlockEntity, JukeboxSongPlayer), for every disc: a song lasts its length (discs.json, 26.4's
 * JukeboxSongs) and a second more; while it plays the jukebox gives a redstone signal of 15, puts out a note of a
 * random color over itself each second and is heard by sculk then (JUKEBOX_PLAY; allays within 10 dance); when it
 * ends the signal stops (JUKEBOX_STOP_PLAY), the disc stays. Hoppers put a disc into an empty jukebox and take it out. The state lives in
 * the tile (MixinTileEntityJukebox).
 */
public final class Jukebox {

    /** Level event: a note over a playing jukebox (its color 0 to 3). */
    public static final int NOTE = 3103;
    /** Level event: the song stopped (26.3's JUKEBOX_STOP_PLAY; its end, or the disc out). */
    public static final int STOP_PLAY = 3106;
    /** VibrationSystem's frequencies of JUKEBOX_PLAY and JUKEBOX_STOP_PLAY. */
    private static final int PLAY = 10, STOP = 11;

    private Jukebox() {}

    /** What a jukebox's tile keeps of its song (MixinTileEntityJukebox). */
    public interface State {

        /** Ticks since the song started, or -1 if none plays. */
        long futureold$ticks();

        void futureold$setTicks(long ticks);
    }

    /** JukeboxSong.lengthInTicks of a disc (0 if unknown). */
    static int lengthInTicks(ItemStack disc) {
        if (disc == null || !(disc.getItem() instanceof ItemRecord)) {
            return 0;
        }
        ItemModRecord.Song song = ItemModRecord.song(((ItemRecord) disc.getItem()).recordName);
        return song == null ? 0 : (int) Math.ceil(song.length * 20.0F);
    }

    /** JukeboxSongPlayer.play: from the start (the sound is 1.7.10's level event 1005). */
    public static void play(World world, int x, int y, int z, State state) {
        state.futureold$setTicks(0L);
        changed(world, x, y, z);
    }

    /** JukeboxSongPlayer.stop. */
    public static void stop(World world, int x, int y, int z, State state) {
        if (state.futureold$ticks() >= 0L) {
            state.futureold$setTicks(-1L);
            Vibrations.emit(world, x + 0.5D, y + 0.5D, z + 0.5D, STOP, null);
            // JUKEBOX_STOP_PLAY: the clients' parrots stop dancing (its start is 1.7.10's record event 1005)
            world.playAuxSFX(STOP_PLAY, x, y, z, 0);
            com.futureold.entity.EntityAllay.jukebox(world, x, y, z, false);
            changed(world, x, y, z);
        }
    }

    /** JukeboxSongPlayer.tick (server): the song's end, the note and the vibration each second. */
    public static void tick(World world, int x, int y, int z, State state, ItemStack disc) {
        long t = state.futureold$ticks();
        if (t < 0L || world.isRemote) {
            return;
        }
        if (disc == null || t >= lengthInTicks(disc) + 20) {
            stop(world, x, y, z, state);
            return;
        }
        if (t % 20L == 0L) {
            Vibrations.emit(world, x + 0.5D, y + 0.5D, z + 0.5D, PLAY, null);
            com.futureold.entity.EntityAllay.jukebox(world, x, y, z, true);
            world.playAuxSFX(NOTE, x, y, z, world.rand.nextInt(4));
        }
        state.futureold$setTicks(t + 1L);
    }

    public static boolean isPlaying(State state) {
        return state.futureold$ticks() >= 0L;
    }

    /** The jukebox's signal changed (ownSignal: 15 while playing). */
    private static void changed(World world, int x, int y, int z) {
        world.notifyBlocksOfNeighborChange(x, y, z, Blocks.jukebox);
    }

    /** setTheItem with a disc (a hopper's): in, playing, the sound to the clients. */
    public static void insert(World world, int x, int y, int z, ItemStack disc) {
        ((BlockJukebox) Blocks.jukebox).func_149926_b(world, x, y, z, disc);
        world.playAuxSFXAtEntity(null, 1005, x, y, z, Item.getIdFromItem(disc.getItem()));
    }
}
