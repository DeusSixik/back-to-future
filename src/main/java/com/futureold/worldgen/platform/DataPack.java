package com.futureold.worldgen.platform;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

import com.futureold.worldgen.annotations.Nullable;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

/**
 * 26.3's data files the mod carries (its {@code data/<namespace>/} folders, copied by tools/worldgen/data.py into
 * {@code assets/futureold/worldgen/data}): read as JSON trees.
 */
public final class DataPack {

    private static final String ROOT = "/assets/futureold/worldgen/data/";

    private DataPack() {}

    /** data/{namespace}/{path} or null when the mod has no such file. */
    public static @Nullable JsonElement read(String namespace, String path) {
        try (InputStream in = DataPack.class.getResourceAsStream(ROOT + namespace + "/" + path)) {
            if (in == null) {
                return null;
            }
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                return new JsonParser().parse(reader);
            }
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Cannot read data/" + namespace + "/" + path, e);
        }
    }
}
