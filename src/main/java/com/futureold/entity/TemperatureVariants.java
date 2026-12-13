package com.futureold.entity;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import com.futureold.advancement.Biomes26;
import com.futureold.entity.spawn.BiomeSpawns26;
import com.futureold.worldgen.platform.LegacyBiome;

/**
 * 26.3's TemperatureVariants spawn conditions (frogs, farm animals): a warm variant in its biome tag, a cold one in its
 * tag, else the temperate fallback, by the biome at the mob's block (SpawnContext.create: a world "Default (26.3)"'s
 * caves are biomes of their own). The biome by its 26.3 name (Biomes26): 1.7.10's, 26.3's of that world and another
 * mod's named as one of 26.3; another mod's of a name 26.3 has not in either tag, by its type: jungles, savannas, the
 * Nether, mesas, hot sandy ones warm; snowy ones and the End cold.
 */
public final class TemperatureVariants {

    public static final int TEMPERATE = 0;
    public static final int WARM = 1;
    public static final int COLD = 2;

    private TemperatureVariants() {}

    /** The variant at the mob's block by the 26.3 tags of the warm and the cold variant (without the namespace). */
    public static int at(Entity e, String warmTag, String coldTag) {
        int x = MathHelper.floor_double(e.posX);
        int y = MathHelper.floor_double(e.posY);
        int z = MathHelper.floor_double(e.posZ);
        BiomeGenBase biome = com.futureold.compat.Height.biome(e.worldObj, x, y, z);
        if (biome == null) {
            return TEMPERATE;
        }
        String name = Biomes26.name(biome);
        if (name != null) {
            if (BiomeSpawns26.tag(warmTag)
                .contains(name)) {
                return WARM;
            }
            if (BiomeSpawns26.tag(coldTag)
                .contains(name)) {
                return COLD;
            }
            if (biome instanceof LegacyBiome || vanilla(biome)) {
                return TEMPERATE;
            }
        }
        if (BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.JUNGLE)
            || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.SAVANNA)
            || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.NETHER)
            || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.MESA)
            || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.HOT)
                && BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.SANDY)) {
            return WARM;
        }
        if (BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.SNOWY)
            || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.END)) {
            return COLD;
        }
        return TEMPERATE;
    }

    /** The farm animals' (chicken, pig, cow): spawns_warm/cold_variant_farm_animals. */
    public static int farmAnimalAt(Entity e) {
        return at(e, "spawns_warm_variant_farm_animals", "spawns_cold_variant_farm_animals");
    }

    static boolean vanilla(BiomeGenBase biome) {
        return biome != null && biome.getClass()
            .getName()
            .startsWith("net.minecraft.");
    }
}
