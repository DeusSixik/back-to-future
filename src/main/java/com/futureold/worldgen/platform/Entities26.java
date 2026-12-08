package com.futureold.worldgen.platform;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagByteArray;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import com.futureold.FutureOld;
import com.futureold.block.TrialSpawners;
import com.futureold.entity.Villagers;
import com.futureold.item.ModItems;
import com.futureold.worldgen.nbt.ByteArrayTag;
import com.futureold.worldgen.nbt.CompoundTag;
import com.futureold.worldgen.nbt.IntArrayTag;
import com.futureold.worldgen.nbt.ListTag;
import com.futureold.worldgen.nbt.NumericTag;
import com.futureold.worldgen.nbt.Tag;
import com.futureold.worldgen.world.entity.Mob;

/**
 * The mobs of a chunk of the world "Default (26.3)" that generation placed (a village's villagers, cats, animals, its
 * iron golem; ChunkAccess.addEntity, as 26.3's ProtoChunk keeps them as saved tags). 26.3 makes them when the chunk
 * becomes full; here when it is in the world (ChunkEvent.Load, {@link ChunkProvider26.Wake}): their finalizeSpawn reads
 * the world around them, which before would make the chunk again.
 * <p>
 * A mob is made by its 26.3 id as a trial spawner's (block/TrialSpawners.create: the mod's egg, else 1.7.10's name;
 * an armor stand the mod's), its tag over its own; the one placed with finalizeSpawn (StructureTemplate's
 * finalizeEntities: Mob.FINALIZE_TAG) gets 1.7.10's onSpawnWithEgg, a villager only 26.3's finalizeVillagerType (the
 * mod's egg spawning makes it unemployed: a template's nitwit stays one).
 */
final class Entities26 {

    private static final org.apache.logging.log4j.Logger LOG = org.apache.logging.log4j.LogManager.getLogger("futureold-worldgen");

    private Entities26() {}

    /** The saved tags of the mobs generation placed in a finished chunk (worker thread), or null. */
    static List<CompoundTag> of(com.futureold.worldgen.world.level.chunk.ChunkAccess chunk) {
        List<CompoundTag> entities = chunk.getEntities();
        synchronized (entities) {
            return entities.isEmpty() ? null : new ArrayList<>(entities);
        }
    }

    /** Puts the mobs into the world, the chunk in it (server thread). */
    static void spawn(World world, Chunk chunk, List<CompoundTag> tags) {
        for (CompoundTag tag : tags) {
            try {
                NBTTagCompound nbt = toNbt(tag);
                Entity e = create(world, nbt);
                if (e == null) {
                    LOG.warn("26.3 world: no entity for {} in chunk {}, {}", tag.getStringOr("id", "?"),
                        chunk.xPosition, chunk.zPosition);
                    continue;
                }
                ListTag pos = tag.getListOrEmpty("Pos");
                ListTag rot = tag.getListOrEmpty("Rotation");
                e.setLocationAndAngles(pos.getDoubleOr(0, 0), pos.getDoubleOr(1, 0), pos.getDoubleOr(2, 0),
                    rot.getFloatOr(0, 0), rot.getFloatOr(1, 0));
                if (tag.contains(Mob.FINALIZE_TAG)) {
                    finalizeSpawn(e, nbt);
                }
                // as Chunk.onChunkLoad adds its saved entities (no lookup of the chunk, which is being loaded)
                chunk.addEntity(e);
                world.addLoadedEntities(java.util.Collections.singletonList(e));
            } catch (RuntimeException ex) {
                LOG.warn("26.3 world: the entity {} in chunk {}, {} failed", tag.getStringOr("id", "?"),
                    chunk.xPosition, chunk.zPosition, ex);
            }
        }
    }

    private static Entity create(World world, NBTTagCompound tag) {
        if ("minecraft:armor_stand".equals(tag.getString("id"))) {
            Entity e = EntityList.createEntityByName(FutureOld.MOD_ID + ".armor_stand", world);
            if (e != null) {
                NBTTagCompound own = new NBTTagCompound();
                e.writeToNBT(own);
                for (String k : new String[] { "Invisible", "NoBasePlate", "ShowArms", "Small", "Invulnerable" }) {
                    if (tag.hasKey(k)) {
                        own.setTag(k, tag.getTag(k).copy());
                    }
                }
                e.readFromNBT(own);
            }
            equip(e, tag);
            return e;
        }
        Entity e = TrialSpawners.create(world, tag);
        equip(e, tag);
        return e;
    }

    /** 26.3's equipment (mainhand, feet, legs, chest, head) as 1.7.10's slots. */
    private static void equip(Entity e, NBTTagCompound tag) {
        if (!(e instanceof EntityLivingBase living) || !tag.hasKey("equipment", 10)) {
            return;
        }
        NBTTagCompound equipment = tag.getCompoundTag("equipment");
        String[] slots = { "mainhand", "feet", "legs", "chest", "head" };
        for (int i = 0; i < slots.length; i++) {
            if (equipment.hasKey(slots[i], 10)) {
                NBTTagCompound item = equipment.getCompoundTag(slots[i]);
                ItemStack stack = stack(item.getString("id"), Math.max(1, item.getInteger("count")));
                if (stack != null) {
                    living.setCurrentItemOrArmor(i, stack);
                }
            }
        }
    }

    private static ItemStack stack(String id, int count) {
        String path = id.startsWith("minecraft:") ? id.substring("minecraft:".length()) : id;
        ItemStack mod = ModItems.stack(path, count);
        if (mod != null) {
            return mod;
        }
        Object item = Item.itemRegistry.getObject(id);
        return item instanceof Item i ? new ItemStack(i, count) : null;
    }

    /** Mob.finalizeSpawn with EntitySpawnReason.STRUCTURE. */
    private static void finalizeSpawn(Entity e, NBTTagCompound tag) {
        if (e instanceof EntityVillager v) {
            // Villager.finalizeSpawn: finalizeVillagerType (the template's tag has no VillagerDataFinalized)
            Villagers.setFinalized(v, tag.getBoolean("VillagerDataFinalized"));
            Villagers.finalizeType(v);
        } else if (e instanceof EntityLiving living) {
            living.onSpawnWithEgg(null);
            TrialSpawners.finishSpawn(e, tag);
        }
    }

    // ---- the worldgen's tag as 1.7.10's ----

    static NBTTagCompound toNbt(CompoundTag tag) {
        NBTTagCompound out = new NBTTagCompound();
        for (Map.Entry<String, Tag> e : tag.entrySet()) {
            NBTBase v = toNbt(e.getValue());
            if (v != null) {
                out.setTag(e.getKey(), v);
            }
        }
        return out;
    }

    private static NBTBase toNbt(Tag tag) {
        switch (tag.getId()) {
            case Tag.TAG_BYTE:
                return new NBTTagByte(((NumericTag) tag).byteValue());
            case Tag.TAG_SHORT:
                return new NBTTagShort(((NumericTag) tag).shortValue());
            case Tag.TAG_INT:
                return new NBTTagInt(((NumericTag) tag).intValue());
            case Tag.TAG_LONG:
                return new NBTTagLong(((NumericTag) tag).longValue());
            case Tag.TAG_FLOAT:
                return new NBTTagFloat(((NumericTag) tag).floatValue());
            case Tag.TAG_DOUBLE:
                return new NBTTagDouble(((NumericTag) tag).doubleValue());
            case Tag.TAG_BYTE_ARRAY:
                return new NBTTagByteArray(((ByteArrayTag) tag).getAsByteArray().clone());
            case Tag.TAG_STRING:
                return new NBTTagString(tag.asString().orElse(""));
            case Tag.TAG_INT_ARRAY:
                return new NBTTagIntArray(((IntArrayTag) tag).getAsIntArray().clone());
            case Tag.TAG_COMPOUND:
                return toNbt((CompoundTag) tag);
            case Tag.TAG_LIST: {
                NBTTagList list = new NBTTagList();
                for (Tag t : (ListTag) tag) {
                    NBTBase v = toNbt(t);
                    // 1.7.10's list holds one type; 26.3's mixed list (an empty compound among others) the same
                    if (v != null && (list.tagCount() == 0 || list.func_150303_d() == v.getId())) {
                        list.appendTag(v);
                    }
                }
                return list;
            }
            default:
                // a long array: 1.7.10 has none
                return null;
        }
    }
}
