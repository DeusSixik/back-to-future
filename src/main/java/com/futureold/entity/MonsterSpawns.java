package com.futureold.entity;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Map;

import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

import com.futureold.FutureOld;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.EntityRegistry;

/**
 * The monster spawns of 26.3's biomes for the mod's desert monsters (natural_mob_spawns, monster_spawns.json from the
 * generator: by 1.7.10's biome id, [weight, least, most] of each mob by its 1.7.10 name): the husk and the parched are
 * added where 26.3 spawns them, and vanilla's zombie and skeleton take 26.3's weights there (the desert's 19 and 50:
 * 26.3 gives most of their place to the husk and the parched; 1.7.10's zombies count 26.3's zombie villagers, 1 in
 * 20 of them being one).
 */
public final class MonsterSpawns {

    private MonsterSpawns() {}

    @SuppressWarnings("unchecked")
    public static void addSpawns() {
        Map<String, Map<String, int[]>> spawns;
        try (InputStream in = MonsterSpawns.class.getResourceAsStream("/assets/futureold/monster_spawns.json")) {
            spawns = new Gson().fromJson(
                new InputStreamReader(in, "UTF-8"),
                new TypeToken<Map<String, Map<String, int[]>>>() {}.getType());
        } catch (java.io.IOException | NullPointerException e) {
            FutureOld.LOGGER.error("Cannot read monster_spawns.json", e);
            return;
        }
        BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
        for (Map.Entry<String, Map<String, int[]>> mob : spawns.entrySet()) {
            Class<?> c = (Class<?>) EntityList.stringToClassMapping.get(mob.getKey());
            if (c == null || !EntityLiving.class.isAssignableFrom(c)) {
                continue;
            }
            Class<? extends EntityLiving> type = (Class<? extends EntityLiving>) c;
            for (Map.Entry<String, int[]> e : mob.getValue()
                .entrySet()) {
                int id = Integer.parseInt(e.getKey());
                BiomeGenBase biome = id >= 0 && id < biomes.length ? biomes[id] : null;
                if (biome == null) {
                    continue;
                }
                int[] s = e.getValue();
                EntityRegistry.removeSpawn(type, EnumCreatureType.monster, biome);
                EntityRegistry.addSpawn(type, s[0], s[1], s[2], EnumCreatureType.monster, biome);
            }
        }
    }

    /** VillagerHostilesSensor: villagers flee husks and drowned within 8 (as 1.7.10's villagers flee zombies). */
    public static final class VillagerFear {

        @SubscribeEvent
        public void onJoin(EntityJoinWorldEvent event) {
            if (event.entity instanceof EntityVillager && !event.world.isRemote) {
                EntityVillager v = (EntityVillager) event.entity;
                v.tasks.addTask(1, new EntityAIAvoidEntity(v, EntityHusk.class, 8.0F, 0.6D, 0.6D));
                v.tasks.addTask(1, new EntityAIAvoidEntity(v, EntityDrowned.class, 8.0F, 0.6D, 0.6D));
            }
        }
    }
}
