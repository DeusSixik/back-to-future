package com.futureold.client;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

import com.futureold.FutureOld;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

/** 26.3's sprites of vanilla's spawn eggs, by 1.7.10's entity name (spawn_eggs.json). */
public final class SpawnEggs {

    private static final Map<String, IIcon> ICONS = new HashMap<>();

    private SpawnEggs() {}

    public static void register(IIconRegister register) {
        ICONS.clear();
        try (InputStream in = SpawnEggs.class.getResourceAsStream("/assets/futureold/spawn_eggs.json")) {
            Map<String, String> names = new Gson()
                .fromJson(new InputStreamReader(in, "UTF-8"), new TypeToken<Map<String, String>>() {}.getType());
            for (Map.Entry<String, String> e : names.entrySet()) {
                ICONS.put(e.getKey(), register.registerIcon(FutureOld.MOD_ID + ":" + e.getValue() + "_spawn_egg"));
            }
        } catch (Exception e) {
            FutureOld.LOGGER.error("spawn_eggs.json", e);
        }
    }

    /** The sprite of an entity's egg, or null for an entity 26.3's eggs do not cover. */
    public static IIcon icon(String entity) {
        return entity == null ? null : ICONS.get(entity);
    }

}
