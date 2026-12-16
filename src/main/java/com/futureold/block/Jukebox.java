package com.futureold.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockJukebox;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;

import com.futureold.FutureOld;
import com.futureold.item.ItemModRecord;

/**
 * 26.3's jukebox (JukeboxBlockEntity, JukeboxSongPlayer), for every disc: a song lasts its length (discs.json, 26.4's
 * JukeboxSongs) and a second more; while it plays the jukebox gives a redstone signal of 15, puts out a note of a
 * random color over itself each second and is heard by sculk then (JUKEBOX_PLAY; allays within 10 dance); when it
 * ends the signal stops (JUKEBOX_STOP_PLAY), the disc stays. Hoppers put a disc into an empty jukebox and take it out. The state lives in
 * the tile (MixinTileEntityJukebox).
 * <p>
 * 26.4's playlist: under a single chest, trapped chest or copper chest (jukebox_containers) the jukebox takes the
 * chest's discs in the order of its slots, round and round (playlist_position): a song over, its disc is swapped with
 * the next one; with none in the chest the disc plays again; an empty jukebox takes the next; its notes rise a block
 * higher and its disc pops out over the chest. The chest's screen (JukeboxMenu, JukeboxScreen) tells the disc that plays
 * next in its tooltip: {@link Menu}, MixinContainerChest, client/JukeboxTooltip.
 */
public final class Jukebox {

    /** Level event: a note over a playing jukebox (its color 0 to 3). */
    public static final int NOTE = 3103;
    /** Level event: the song stopped (26.3's JUKEBOX_STOP_PLAY; its end, or the disc out). */
    public static final int STOP_PLAY = 3106;
    /** VibrationSystem's frequencies of JUKEBOX_PLAY and JUKEBOX_STOP_PLAY. */
    private static final int PLAY = 10, STOP = 11;
    /** JukeboxSong.SONG_END_PADDING_TICKS. */
    private static final int SONG_END_PADDING_TICKS = 20;
    /** JukeboxMenu's data slot of the playlist's position: the chest window's property (S31PacketWindowProperty). */
    public static final int DATA_PLAYLIST_POS = 264;
    /** The playlist position an open chest tells with no jukebox under it. */
    public static final int NO_JUKEBOX = -2;

    private Jukebox() {}

    /** What a jukebox's tile keeps of its song (MixinTileEntityJukebox). */
    public interface State {

        /** Ticks since the song started, or -1 if none plays. */
        long futureold$ticks();

        void futureold$setTicks(long ticks);

        /** JukeboxBlockEntity.playlistPosition: the chest's slot last taken, or -1. */
        int futureold$playlistPos();

        void futureold$setPlaylistPos(int pos);
    }

    /** JukeboxMenu (26.4): the open chest over a jukebox (MixinContainerChest). */
    public interface Menu {

        /** getPlayingNextPos, on the client: the chest's slot whose disc plays next, or -1. */
        int futureold$playingNextPos();
    }

    /**
     * ChestBlockEntity.createMenu (26.4): the jukebox right under the single chest whose inventory this is, or null
     * (on the client always: its inventory is a plain copy).
     */
    public static State under(IInventory chest) {
        if (!(chest instanceof TileEntity)) {
            return null;
        }
        TileEntity te = (TileEntity) chest;
        World world = te.getWorldObj();
        if (world == null || world.isRemote || !isInPlaylistMode(world, te.xCoord, te.yCoord - 1, te.zCoord)) {
            return null;
        }
        TileEntity below = world.getTileEntity(te.xCoord, te.yCoord - 1, te.zCoord);
        return below instanceof State ? (State) below : null;
    }

    /** JukeboxSong.lengthInTicks of a disc (0 of no disc). */
    static int lengthInTicks(ItemStack disc) {
        if (disc == null || !(disc.getItem() instanceof ItemRecord)) {
            return 0;
        }
        return (int) Math.ceil(ItemModRecord.length(disc) * 20.0F);
    }

    /** JukeboxSongPlayer.play: from the start (the sound is 1.7.10's level event 1005). */
    public static void play(World world, int x, int y, int z, State state) {
        state.futureold$setTicks(0L);
        changed(world, x, y, z);
    }

    /** JukeboxSongPlayer.stop. */
    public static void stop(World world, int x, int y, int z, State state) {
        if (state.futureold$ticks() >= 0L) {
            end(world, x, y, z, state);
            changed(world, x, y, z);
        }
    }

    /** stop without its onSongChanged: the neighbors are not told. */
    private static void end(World world, int x, int y, int z, State state) {
        state.futureold$setTicks(-1L);
        Vibrations.emit(world, x + 0.5D, y + 0.5D, z + 0.5D, STOP, null);
        // JUKEBOX_STOP_PLAY: the clients' parrots stop dancing (its start is 1.7.10's record event 1005)
        world.playAuxSFX(STOP_PLAY, x, y, z, 0);
        com.futureold.entity.EntityAllay.jukebox(world, x, y, z, false);
    }

    /**
     * JukeboxSongPlayer.tick (server): the song's end, the note and the vibration each second; JukeboxBlockEntity's
     * tickWithRecord and tickWithoutRecord (26.4): under a chest, the next disc when none plays.
     */
    public static void tick(World world, int x, int y, int z, State state, ItemStack disc) {
        long t = state.futureold$ticks();
        if (world.isRemote) {
            return;
        }
        if (t < 0L) {
            if (disc == null ? isInPlaylistMode(world, x, y, z) : shouldLoop(world, x, y, z, disc)) {
                tryToAdvancePlaylist(world, x, y, z, state, disc, disc != null);
            }
            return;
        }
        if (disc == null || t >= lengthInTicks(disc) + SONG_END_PADDING_TICKS) {
            end(world, x, y, z, state);
            // onSongChanged (26.4): the song over, the chest's next disc, or this one again; the neighbors are told
            // after it, so the signal stays 15 from disc to disc
            if (shouldLoop(world, x, y, z, disc)) {
                tryToAdvancePlaylist(world, x, y, z, state, disc, true);
            }
            changed(world, x, y, z);
            return;
        }
        if (t % 20L == 0L) {
            Vibrations.emit(world, x + 0.5D, y + 0.5D, z + 0.5D, PLAY, null);
            com.futureold.entity.EntityAllay.jukebox(world, x, y, z, true);
            // 4: shouldEmitParticlesHigher (26.4), a block higher over the chest
            world.playAuxSFX(NOTE, x, y, z, world.rand.nextInt(4) | (shouldLoop(world, x, y, z, disc) ? 4 : 0));
        }
        state.futureold$setTicks(t + 1L);
    }

    /** JukeboxBlockEntity.shouldLoop (26.4): a disc in, under a chest. */
    private static boolean shouldLoop(World world, int x, int y, int z, ItemStack disc) {
        return disc != null && disc.getItem() instanceof ItemRecord && isInPlaylistMode(world, x, y, z);
    }

    /**
     * JukeboxBlockEntity.isInPlaylistMode (26.4): right above, a block of jukebox_containers (chest, trapped chest,
     * copper chests) with an inventory, a chest only single.
     */
    public static boolean isInPlaylistMode(World world, int x, int y, int z) {
        Block above = world.getBlock(x, y + 1, z);
        if (!(world.getTileEntity(x, y + 1, z) instanceof IInventory)) {
            return false;
        }
        if (above == Blocks.chest || above == Blocks.trapped_chest) {
            return world.getBlock(x - 1, y + 1, z) != above && world.getBlock(x + 1, y + 1, z) != above
                && world.getBlock(x, y + 1, z - 1) != above && world.getBlock(x, y + 1, z + 1) != above;
        }
        return above instanceof BlockCopperChest && BlockCopperChest.partnerPos(world, x, y + 1, z) == null;
    }

    /** JukeboxBlockEntity.findNextPlaylistPosition (26.4): the next slot with a disc after start, round, or -1. */
    public static int findNextPlaylistPosition(IInventory container, int start) {
        int size = container.getSizeInventory();
        int startIndex = Math.max(-1, Math.min(start, size));
        for (int offset = 1; offset <= size; offset++) {
            int slot = (startIndex + offset) % size;
            ItemStack stack = container.getStackInSlot(slot);
            if (stack != null && stack.getItem() instanceof ItemRecord) {
                return slot;
            }
        }
        return -1;
    }

    /**
     * JukeboxBlockEntity.tryToAdvancePlaylist (26.4): the chest's next disc swapped with the jukebox's (or none) and
     * played; with none in the chest, the jukebox's disc again if replayOtherwise.
     */
    private static void tryToAdvancePlaylist(World world, int x, int y, int z, State state, ItemStack disc,
        boolean replayOtherwise) {
        TileEntity te = world.getTileEntity(x, y + 1, z);
        if (!(te instanceof IInventory)) {
            return;
        }
        IInventory container = (IInventory) te;
        int pos = findNextPlaylistPosition(container, state.futureold$playlistPos());
        if (pos != state.futureold$playlistPos()) {
            // (an empty jukebox under a chest looks for a disc each tick)
            state.futureold$setPlaylistPos(pos);
        }
        if (pos >= 0) {
            ItemStack record = container.getStackInSlot(pos);
            container.setInventorySlotContents(pos, disc);
            container.markDirty();
            insert(world, x, y, z, record);
        } else if (replayOtherwise && disc != null) {
            insert(world, x, y, z, disc);
        }
    }

    public static boolean isPlaying(State state) {
        return state.futureold$ticks() >= 0L;
    }

    /** The jukebox's signal changed (ownSignal: 15 while playing). */
    private static void changed(World world, int x, int y, int z) {
        world.notifyBlocksOfNeighborChange(x, y, z, Blocks.jukebox);
    }

    /** setTheItem with a disc (a hopper's, the playlist's): in, playing, the sound to the clients. */
    public static void insert(World world, int x, int y, int z, ItemStack disc) {
        if (disc.getItem()
            .getClass() != ItemRecord.class && !(disc.getItem() instanceof ItemModRecord)
            && insertByItself(world, x, y, z, disc)) {
            return;
        }
        ((BlockJukebox) Blocks.jukebox).func_149926_b(world, x, y, z, disc);
        world.playAuxSFXAtEntity(null, 1005, x, y, z, Item.getIdFromItem(disc.getItem()));
    }

    /**
     * Another mod's disc, put in as by a player's hand (Item.onItemUse on an empty jukebox): its own code may start
     * its song otherwise than 1.7.10's records do. False if it did not go in.
     */
    private static boolean insertByItself(World world, int x, int y, int z, ItemStack disc) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (!(world instanceof WorldServer) || !(te instanceof BlockJukebox.TileEntityJukebox)) {
            return false;
        }
        // "empty" is the meta 0: set silently, the disc in it (the one over) is replaced
        world.setBlockMetadataWithNotify(x, y, z, 0, 4);
        FakePlayer hand = FakePlayerFactory.getMinecraft((WorldServer) world);
        ItemStack held = disc.copy();
        hand.setCurrentItemOrArmor(0, held);
        try {
            held.getItem()
                .onItemUse(held, hand, world, x, y, z, 1, 0.5F, 1.0F, 0.5F);
        } catch (RuntimeException e) {
            FutureOld.LOGGER.warn("The music disc " + disc + " does not go into a jukebox by itself", e);
        } finally {
            hand.setCurrentItemOrArmor(0, null);
        }
        ItemStack in = ((BlockJukebox.TileEntityJukebox) te).func_145856_a();
        if (world.getBlockMetadata(x, y, z) == 0 || in == null || in.getItem() != disc.getItem()) {
            return false;
        }
        if (!isPlaying((State) te)) {
            // put into the tile past BlockJukebox's method
            play(world, x, y, z, (State) te);
        }
        return true;
    }
}
