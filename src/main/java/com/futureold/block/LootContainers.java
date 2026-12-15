package com.futureold.block;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryLargeChest;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.futureold.advancement.Triggers;
import com.futureold.mixins.early.AccessorInventoryLargeChest;

/**
 * 26.3's RandomizableContainer and ContainerEntity's loot: a container that structure generation gave a loot table
 * keeps it with its seed (26.3's {@code LootTable}, {@code LootTableSeed} in its tag) until it is first used, and only
 * then rolls it into its slots (unpackLootTable: LootTable.fill with the seed, at the container's place, so an entry's
 * location_check and an exploration map are made there). Used is: opened by a player (who gets
 * player_generates_container_loot: {@link #opened}, EntityPlayerMP's GUIs, MixinEntityPlayerMPLoot), or any read or
 * change of its slots (a hopper, a comparator, a copper golem, breaking it: getStackInSlot and the rest, with no
 * player). A spectator opens no container (spectator/), so no one opens it without unpacking it.
 * <p>
 * The containers: vanilla's chest, trapped chest, dispenser, dropper and hopper (MixinTileEntityLoot), chest and
 * hopper minecarts (MixinEntityMinecartContainerLoot), the mod's barrel, copper chests and shulker box
 * ({@link TileInventory}). A decorated pot's loot is rolled when it is generated (worldgen BlockEntities26): no player
 * opens it.
 */
public final class LootContainers {

    /** 26.3's keys (RandomizableContainer.LOOT_TABLE_TAG, LOOT_TABLE_SEED_TAG). */
    public static final String TABLE = "LootTable", SEED = "LootTableSeed";

    private LootContainers() {}

    /** A container that can keep a loot table until it is used (the mixins' and TileInventory's). */
    public interface Holder {

        /** The loot table (26.3's id, "minecraft:chests/..."), or null when rolled or none. */
        String futureold$lootTable();

        void futureold$setLootTable(String table);

        long futureold$lootSeed();

        void futureold$setLootSeed(long seed);
    }

    /** Whether a container has a loot table not yet rolled. */
    public static boolean pending(Object container) {
        return container instanceof Holder h && h.futureold$lootTable() != null;
    }

    /** trySaveLootTable: the table and its seed (0 not written) into the container's tag. */
    public static void write(Holder h, NBTTagCompound tag) {
        if (h.futureold$lootTable() != null) {
            tag.setString(TABLE, h.futureold$lootTable());
            if (h.futureold$lootSeed() != 0L) {
                tag.setLong(SEED, h.futureold$lootSeed());
            }
        }
    }

    /** tryLoadLootTable: the table and seed from the container's tag (none: none). */
    public static void read(Holder h, NBTTagCompound tag) {
        h.futureold$setLootTable(tag.hasKey(TABLE, 8) ? tag.getString(TABLE) : null);
        h.futureold$setLootSeed(tag.getLong(SEED));
    }

    /**
     * A player opens the container (createMenu: unpackLootTable with the player); a double chest's halves both, as
     * 26.3's ChestBlock does.
     */
    public static void opened(IInventory container, EntityPlayer player) {
        if (container instanceof InventoryLargeChest large) {
            AccessorInventoryLargeChest halves = (AccessorInventoryLargeChest) large;
            unpack(halves.futureold$upper(), player);
            unpack(halves.futureold$lower(), player);
        } else {
            unpack(container, player);
        }
    }

    /**
     * unpackLootTable / unpackChestVehicleLootTable: the table rolled into the container, on the server, at its place
     * (a tile entity's block center, an entity's position); {@code player} (or null) gets
     * player_generates_container_loot. Nothing for a container without a table: cheap, called from every read of a
     * slot.
     */
    public static void unpack(Object container, EntityPlayer player) {
        if (!(container instanceof Holder h) || h.futureold$lootTable() == null || !(container instanceof IInventory inventory)) {
            return;
        }
        World world;
        double x, y, z;
        if (container instanceof TileEntity te) {
            world = te.getWorldObj();
            x = te.xCoord + 0.5D;
            y = te.yCoord + 0.5D;
            z = te.zCoord + 0.5D;
        } else if (container instanceof Entity e) {
            world = e.worldObj;
            x = e.posX;
            y = e.posY;
            z = e.posZ;
        } else {
            return;
        }
        // not in a world yet (a chunk being assembled), or the client's copy: kept
        if (!(world instanceof WorldServer server)) {
            return;
        }
        String table = h.futureold$lootTable();
        if (player instanceof EntityPlayerMP) {
            Triggers.containerLoot(player, table);
        }
        // cleared first, as 26.3's: filling the slots reads them again
        h.futureold$setLootTable(null);
        long seed = h.futureold$lootSeed();
        h.futureold$setLootSeed(0L);
        int bx = MathHelper.floor_double(x), by = MathHelper.floor_double(y), bz = MathHelper.floor_double(z);
        // the biome where the container is, for its entries' location_check (TrialSpawners.roll); no seed: the
        // world's random (withOptionalRandomSeed)
        ItemStack[] slots = com.futureold.worldgen.platform.BlockEntities26.loot(table, seed == 0L ? world.rand.nextLong() : seed,
            inventory.getSizeInventory(), com.futureold.advancement.Biomes26.name(world, bx, by, bz));
        for (int slot = 0; slot < slots.length; slot++) {
            ItemStack stack = slots[slot];
            if (stack == null) {
                continue;
            }
            if (TrialSpawners.toExplore(stack)) {
                // ExplorationMapFunction where the container is (the search of structures reads the world)
                stack = TrialSpawners.explore(server, stack, x, y, z);
                if (stack == null) {
                    continue;
                }
            }
            inventory.setInventorySlotContents(slot, stack);
        }
        inventory.markDirty();
    }
}
