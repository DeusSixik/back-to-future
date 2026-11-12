package com.futureold.entity;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraftforge.event.entity.living.LivingFallEvent;

import com.futureold.FutureOld;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * 26.3's entity type tags the mod follows, by 1.7.10's entity names (entity_tags.json; freeze_immune_entity_types: block/
 * BlockPowderSnow, sensitive_to_impaling: item/Tridents): fall_damage_immune takes no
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

    @SubscribeEvent
    public void onFall(LivingFallEvent event) {
        if (is(event.entityLiving, "fall_damage_immune")) {
            event.setCanceled(true);
        }
    }
}
