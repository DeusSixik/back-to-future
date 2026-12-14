package com.futureold.entity;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraftforge.event.entity.living.LivingFallEvent;

import com.futureold.FutureOld;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * 26.3's entity type tags the mod follows, by 1.7.10's entity names (entity_tags.json; immune_to_freezing: entity/Freezing,
 * block/BlockPowderSnow, sensitive_to_impaling: item/Tridents): fall_damage_immune takes no
 * fall damage (LivingEntity.causeFallDamage does nothing for them).
 */
public final class EntityTags {

    private static Map<String, List<String>> tags;

    public static boolean is(Entity e, String tag) {
        if (tags == null) {
            try (InputStream in = EntityTags.class.getResourceAsStream("/assets/futureold/entity_tags.json")) {
                tags = new Gson().fromJson(
                    new InputStreamReader(in, "UTF-8"),
                    new TypeToken<Map<String, List<String>>>() {}.getType());
            } catch (Exception ex) {
                FutureOld.LOGGER.error("entity_tags.json", ex);
                tags = new HashMap<>();
            }
        }
        String name = EntityList.getEntityString(e);
        return name != null && tags.getOrDefault(tag, Collections.emptyList())
            .contains(name);
    }

    /**
     * 26.3's id of a mob (its EntityType's), for what goes by entity type (the happy ghast's followable_friendly_mobs,
     * the parrot's imitations): 1.7.10's by their names and kinds (a wither skeleton, a zombie villager, the horses),
     * the mod's by theirs; null for one 26.3 has no type of.
     */
    public static String typeId(Entity e) {
        if (e instanceof EntityHorse) {
            return new String[] { "horse", "donkey", "mule", "zombie_horse", "skeleton_horse" }[Math
                .min(((EntityHorse) e).getHorseType(), 4)];
        }
        String name = EntityList.getEntityString(e);
        if (name == null) {
            return null;
        }
        if (name.startsWith(FutureOld.MOD_ID + ".")) {
            return name.substring(FutureOld.MOD_ID.length() + 1);
        }
        switch (name) {
            case "Skeleton":
                return ((EntitySkeleton) e).getSkeletonType() == 1 ? "wither_skeleton" : "skeleton";
            case "Zombie":
                return ((EntityZombie) e).isVillager() ? "zombie_villager" : "zombie";
            default:
                return VANILLA_IDS.get(name);
        }
    }

    private static final Map<String, String> VANILLA_IDS = new HashMap<>();

    static {
        String[] ids = { "Bat", "bat", "Blaze", "blaze", "CaveSpider", "cave_spider", "Chicken", "chicken", "Cow", "cow",
            "Creeper", "creeper", "EnderDragon", "ender_dragon", "Enderman", "enderman", "Ghast", "ghast", "Giant", "giant",
            "LavaSlime", "magma_cube", "MushroomCow", "mooshroom", "Ozelot", "ocelot", "Pig", "pig", "PigZombie",
            "zombified_piglin", "Sheep", "sheep", "Silverfish", "silverfish", "Slime", "slime", "SnowMan", "snow_golem",
            "Spider", "spider", "Squid", "squid", "Villager", "villager", "VillagerGolem", "iron_golem", "Witch", "witch",
            "WitherBoss", "wither", "Wolf", "wolf" };
        for (int i = 0; i < ids.length; i += 2) {
            VANILLA_IDS.put(ids[i], ids[i + 1]);
        }
    }

    @SubscribeEvent
    public void onFall(LivingFallEvent event) {
        if (is(event.entityLiving, "fall_damage_immune")) {
            event.setCanceled(true);
        }
    }
}
