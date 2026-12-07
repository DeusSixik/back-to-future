package com.futureold.command;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.futureold.FutureOld;
import com.google.gson.Gson;

/**
 * 26.3's names /locate takes (locate.json of tools/blocks/locate.py): the structures (and their structure sets' locate
 * offsets), biomes and their tags, the tags of points of interest. Ids without the namespace.
 */
public final class LocateData {

    public Map<String, int[]> structures = Collections.emptyMap();
    public Map<String, List<String>> structure_tags = Collections.emptyMap();
    public List<String> biomes = Collections.emptyList();
    public Map<String, List<String>> biome_tags = Collections.emptyMap();
    public Map<String, List<String>> poi_tags = Collections.emptyMap();

    private static LocateData data;

    public static LocateData get() {
        if (data == null) {
            try (InputStream in = LocateData.class.getResourceAsStream("/assets/futureold/locate.json")) {
                data = new Gson().fromJson(new InputStreamReader(in, "UTF-8"), LocateData.class);
            } catch (Exception e) {
                FutureOld.LOGGER.error("locate.json", e);
                data = new LocateData();
            }
        }
        return data;
    }

    /** A biome tag's members (has_structure/village_desert...), or none. */
    public List<String> biomeTag(String tag) {
        List<String> l = biome_tags.get(tag);
        return l == null ? Collections.<String>emptyList() : l;
    }
}
