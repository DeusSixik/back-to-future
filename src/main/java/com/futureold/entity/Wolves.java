package com.futureold.entity;

import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;

import com.futureold.FutureOld;
import com.futureold.advancement.Biomes26;
import com.futureold.entity.spawn.BiomeSpawns26;

/**
 * 26.3's wolf variants on 1.7.10's EntityWolf (MixinEntityWolf; drawn by client/RenderWolf26): its variant
 * (WolfVariants: the pale one and eight of their biomes) and its sound variant (WolfSoundVariants: seven sets, at
 * random), in its watcher and its save as 26.3's ("variant", "sound_variant"; a wolf saved before them is pale and
 * classic, as 26.3's DataFixer makes an old wolf). A spawning wolf takes the variant of its biome, and a pack the
 * first one's (Wolf.finalizeSpawn, WolfPackData); a bred pup one parent's or the other's, its sounds at random
 * (getBreedOffspring).
 */
public final class Wolves {

    /** WolfVariants in their bootstrap's order (the pale one first: the default). */
    public static final String[] VARIANTS = { "pale", "spotted", "snowy", "black", "ashen", "rusty", "woods", "chestnut",
        "striped" };
    /**
     * WolfVariants.bootstrap's spawn conditions, by the variant: a biome tag ("#") or a biome, at priority 1 (the pale
     * one: the fallback, at 0).
     */
    private static final String[] BIOMES = { null, "#is_savanna", "grove", "old_growth_pine_taiga", "snowy_taiga",
        "#is_jungle", "forest", "old_growth_spruce_taiga", "#is_badlands" };
    /** WolfSoundVariants.SoundSet: the variants' names. */
    public static final String[] SOUND_VARIANTS = { "classic", "puglin", "sad", "angry", "grumpy", "big", "cute" };
    /** WolfSoundVariants.SoundSet: their sound events' names (the classic set's are the wolf's own). */
    private static final String[] SOUND_SETS = { "wolf", "wolf_puglin", "wolf_sad", "wolf_angry", "wolf_grumpy",
        "wolf_big", "wolf_cute" };
    /** The wolf's watcher slots: its variant, its sound variant (vanilla's take 16 to 20, its armor 21). */
    public static final int DATA_VARIANT = 22;
    public static final int DATA_SOUND_VARIANT = 23;

    private Wolves() {}

    /** Wolf.WolfPackData: the variant the first wolf of a spawning group took, for the rest of it. */
    public static final class PackData implements IEntityLivingData {

        final int variant;

        PackData(int variant) {
            this.variant = variant;
        }
    }

    /** defineSynchedData: the pale variant, the classic sounds. */
    public static void defineData(EntityWolf w) {
        w.getDataWatcher()
            .addObject(DATA_VARIANT, (byte) 0);
        w.getDataWatcher()
            .addObject(DATA_SOUND_VARIANT, (byte) 0);
    }

    public static int variant(EntityWolf w) {
        int v = w.getDataWatcher()
            .getWatchableObjectByte(DATA_VARIANT);
        return v >= 0 && v < VARIANTS.length ? v : 0;
    }

    public static void setVariant(EntityWolf w, int variant) {
        w.getDataWatcher()
            .updateObject(DATA_VARIANT, (byte) variant);
    }

    public static int soundVariant(EntityWolf w) {
        int v = w.getDataWatcher()
            .getWatchableObjectByte(DATA_SOUND_VARIANT);
        return v >= 0 && v < SOUND_VARIANTS.length ? v : 0;
    }

    private static void setSoundVariant(EntityWolf w, int variant) {
        w.getDataWatcher()
            .updateObject(DATA_SOUND_VARIANT, (byte) variant);
    }

    /** WolfSoundVariants.pickRandomSoundVariant: any of the registry's, alike. */
    private static void pickSoundVariant(EntityWolf w) {
        setSoundVariant(
            w,
            w.getRNG()
                .nextInt(SOUND_VARIANTS.length));
    }

    /**
     * finalizeSpawn: the pack's variant, else the one of its biome (VariantUtils.selectVariantToSpawn: the highest
     * priority among those whose condition holds at its block, the pale one if none), which the rest of the pack takes;
     * its sounds at random. Returns the group's data.
     */
    public static IEntityLivingData finalizeSpawn(EntityWolf w, IEntityLivingData groupData) {
        if (groupData instanceof PackData) {
            setVariant(w, ((PackData) groupData).variant);
        } else {
            int v = variantAt(w);
            setVariant(w, v);
            groupData = new PackData(v);
        }
        pickSoundVariant(w);
        return groupData;
    }

    /** SpawnContext at blockPosition: the biome there (its 26.3 name, Biomes26) in a variant's biome or tag. */
    private static int variantAt(EntityWolf w) {
        int x = MathHelper.floor_double(w.posX);
        int y = MathHelper.floor_double(w.posY);
        int z = MathHelper.floor_double(w.posZ);
        String biome = Biomes26.name(w.worldObj, x, y, z);
        if (biome == null) {
            return 0;
        }
        for (int v = 1; v < BIOMES.length; v++) {
            String b = BIOMES[v];
            if (b.startsWith("#") ? BiomeSpawns26.tag(b.substring(1))
                .contains(biome) : b.equals(biome)) {
                return v;
            }
        }
        return 0;
    }

    /** getBreedOffspring: one parent's variant or the other's, its sounds at random. */
    public static void bred(EntityWolf parent, Object partner, EntityWolf baby) {
        int v = variant(parent);
        if (partner instanceof EntityWolf && !parent.getRNG()
            .nextBoolean()) {
            v = variant((EntityWolf) partner);
        }
        setVariant(baby, v);
        pickSoundVariant(baby);
    }

    public static void write(EntityWolf w, NBTTagCompound tag) {
        tag.setString("variant", "minecraft:" + VARIANTS[variant(w)]);
        tag.setString("sound_variant", "minecraft:" + SOUND_VARIANTS[soundVariant(w)]);
    }

    /** readAdditionalSaveData: what is not there stays (an old world's wolves are pale and classic). */
    public static void read(EntityWolf w, NBTTagCompound tag) {
        int v = indexOf(VARIANTS, tag.getString("variant"));
        if (v >= 0) {
            setVariant(w, v);
        }
        int s = indexOf(SOUND_VARIANTS, tag.getString("sound_variant"));
        if (s >= 0) {
            setSoundVariant(w, s);
        }
    }

    private static int indexOf(String[] names, String id) {
        String name = id.startsWith("minecraft:") ? id.substring("minecraft:".length()) : id;
        for (int i = 0; i < names.length; i++) {
            if (names[i].equals(name)) {
                return i;
            }
        }
        return -1;
    }

    // ------------------------------------------------------------------ the sounds

    /**
     * A sound of its set (WolfSoundVariant.WolfSoundSet): the adult's of its sound variant, a pup's the baby wolf's
     * whatever its variant.
     */
    public static String sound(EntityWolf w, String event) {
        String set = w.isChild() ? "baby_wolf" : SOUND_SETS[soundVariant(w)];
        return FutureOld.MOD_ID + ":entity." + set + "." + event;
    }

    /**
     * getAmbientSound: growling when angry; else one time in three whining (a tame wolf below half its health: 26.3's
     * 20 of its tame 40, here 10 of 1.7.10's tame 20) or panting; else its bark.
     */
    public static String ambient(EntityWolf w) {
        if (w.isAngry()) {
            return sound(w, "growl");
        }
        if (w.getRNG()
            .nextInt(3) == 0) {
            return sound(w, w.isTamed() && w.getHealth() < w.getMaxHealth() / 2.0F ? "whine" : "pant");
        }
        return sound(w, "ambient");
    }

    /** playStepSound: its set's step (every adult set's is the wolf's WOLF_STEP, a pup's its own), at 0.15. */
    public static void step(EntityWolf w) {
        w.playSound(
            FutureOld.MOD_ID + (w.isChild() ? ":entity.baby_wolf.step" : ":entity.wolf.step"),
            0.15F,
            1.0F);
    }
}
