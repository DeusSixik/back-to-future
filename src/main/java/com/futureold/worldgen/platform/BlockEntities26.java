package com.futureold.worldgen.platform;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import com.futureold.block.TrialSpawners;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.block.entity.BlockEntity;
import com.futureold.worldgen.world.level.block.entity.RandomizableContainerBlockEntity;
import com.futureold.worldgen.world.level.block.entity.SpawnerBlockEntity;
import com.futureold.worldgen.world.level.chunk.ChunkAccess;

/**
 * The tile entities of a chunk of the world "Default (26.3)". Its sections are written directly (ChunkProvider26), so
 * 1.7.10 makes no tile entity for them: every block that has one (a sculk sensor, a shrieker, a chest, a spawner) gets
 * it when the chunk is assembled, before it is in the world, with what 26.3's generation wrote into its block entity
 * ({@link BlockEntity}: the loot table of a container, a spawner's mob).
 * <p>
 * A container's loot is rolled then, as 26.3 rolls it when the container is first opened (LootTable.fill with the
 * table's seed: shuffled into random slots, stacks split), from the generator's tables (block/TrialSpawners.roll,
 * trial_spawners.json: the tables the ported generation names). The items go in by NBT: the tile entity's own setters
 * would mark the chunk dirty through the world, which has not the chunk yet (and would make it again).
 */
final class BlockEntities26 {

    private BlockEntities26() {}

    /** What generation wrote into a block entity, by the position's key ({@link #key}). */
    static final class Gen {

        final String lootTable;
        final long lootSeed;
        final String entity;

        Gen(String lootTable, long lootSeed, String entity) {
            this.lootTable = lootTable;
            this.lootSeed = lootSeed;
            this.entity = entity;
        }
    }

    /** A position in a chunk: y << 8 | z << 4 | x (y absolute). */
    static int key(int x, int y, int z) {
        return y << 8 | (z & 15) << 4 | x & 15;
    }

    /** The data of the chunk's block entities that generation filled (worker thread, the chunk finished), or null. */
    static Map<Integer, Gen> of(ChunkAccess chunk) {
        Map<BlockPos, BlockEntity> entities = chunk.blockEntities();
        if (entities.isEmpty()) {
            return null;
        }
        Map<Integer, Gen> out = new HashMap<>();
        for (BlockEntity e : entities.values()) {
            BlockPos p = e.getBlockPos();
            if (e instanceof RandomizableContainerBlockEntity c && c.getLootTable() != null) {
                out.put(key(p.getX(), p.getY(), p.getZ()), new Gen(c.getLootTable().identifier().toString(), c.getLootTableSeed(), null));
            } else if (e instanceof SpawnerBlockEntity s && s.getEntityType() != null) {
                out.put(key(p.getX(), p.getY(), p.getZ()), new Gen(null, 0, s.getEntityType().id()));
            }
        }
        return out.isEmpty() ? null : out;
    }

    /**
     * Makes the tile entities of the blocks at these positions ({@link #key}) in the chunk not yet in the world (server
     * thread), with the generation's data.
     */
    static void place(World world, Chunk chunk, int[] positions, Map<Integer, Gen> gens) {
        for (int k : positions) {
            int x = k & 15, z = k >> 4 & 15, y = k >> 8;
            Block block = chunk.getBlock(x, y, z);
            int meta = chunk.getBlockMetadata(x, y, z);
            if (!block.hasTileEntity(meta)) {
                continue;
            }
            TileEntity te = block.createTileEntity(world, meta);
            if (te == null) {
                continue;
            }
            // Chunk.setTileEntity, not World's: the chunk is not the world's yet
            chunk.func_150812_a(x, y, z, te);
            if (te instanceof net.minecraft.tileentity.TileEntityFlowerPot pot) {
                // a potted plant: LegacyStates.special
                ItemStack plant = LegacyStates.pottedPlant(meta);
                if (plant != null) {
                    pot.func_145964_a(plant.getItem(), plant.getItemDamage());
                }
            }
            Gen gen = gens == null ? null : gens.get(k);
            if (gen != null) {
                apply(te, gen);
            }
        }
    }

    private static void apply(TileEntity te, Gen gen) {
        if (gen.entity != null && te instanceof TileEntityMobSpawner spawner) {
            String name = TrialSpawners.entityName(gen.entity);
            if (name != null) {
                spawner.func_145881_a().setEntityName(name);
            }
        }
        if (gen.lootTable != null && te instanceof IInventory inventory) {
            fill(te, inventory.getSizeInventory(), TrialSpawners.roll(gen.lootTable, new Random(gen.lootSeed)), new Random(gen.lootSeed));
        }
    }

    // LootTable.fill over an empty container of the size: the items written as the tile entity's "Items"
    private static void fill(TileEntity te, int size, List<ItemStack> itemStacks, Random random) {
        List<Integer> availableSlots = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            availableSlots.add(i);
        }
        shuffle(availableSlots, random);
        shuffleAndSplitItems(itemStacks, availableSlots.size(), random);
        NBTTagList items = new NBTTagList();
        for (ItemStack itemStack : itemStacks) {
            if (availableSlots.isEmpty()) {
                break;
            }
            int slot = availableSlots.remove(availableSlots.size() - 1);
            if (itemStack != null && itemStack.stackSize > 0) {
                NBTTagCompound tag = new NBTTagCompound();
                tag.setByte("Slot", (byte) slot);
                itemStack.writeToNBT(tag);
                items.appendTag(tag);
            }
        }
        NBTTagCompound nbt = new NBTTagCompound();
        te.writeToNBT(nbt);
        nbt.setTag("Items", items);
        te.readFromNBT(nbt);
    }

    private static void shuffleAndSplitItems(List<ItemStack> result, int availableSlots, Random random) {
        List<ItemStack> splittableItems = new ArrayList<>();
        Iterator<ItemStack> iterator = result.iterator();
        while (iterator.hasNext()) {
            ItemStack itemStack = iterator.next();
            if (itemStack == null || itemStack.stackSize <= 0) {
                iterator.remove();
            } else if (itemStack.stackSize > 1) {
                splittableItems.add(itemStack);
                iterator.remove();
            }
        }
        while (availableSlots - result.size() - splittableItems.size() > 0 && !splittableItems.isEmpty()) {
            ItemStack itemStack = splittableItems.remove(nextInt(random, 0, splittableItems.size() - 1));
            int remove = nextInt(random, 1, itemStack.stackSize / 2);
            ItemStack copy = itemStack.splitStack(remove);
            if (itemStack.stackSize > 1 && random.nextBoolean()) {
                splittableItems.add(itemStack);
            } else {
                result.add(itemStack);
            }
            if (copy.stackSize > 1 && random.nextBoolean()) {
                splittableItems.add(copy);
            } else {
                result.add(copy);
            }
        }
        result.addAll(splittableItems);
        shuffle(result, random);
    }

    // Mth.nextInt
    private static int nextInt(Random random, int min, int max) {
        return min >= max ? min : random.nextInt(max - min + 1) + min;
    }

    // Util.shuffle
    private static <T> void shuffle(List<T> list, Random random) {
        for (int i = list.size(); i > 1; i--) {
            int swapTo = random.nextInt(i);
            list.set(i - 1, list.set(swapTo, list.get(i - 1)));
        }
    }
}
