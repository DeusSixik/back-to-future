package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.logging.LogUtils;
import com.futureold.worldgen.logging.Logger;
import com.futureold.worldgen.nbt.CompoundTag;
import com.futureold.worldgen.nbt.NbtIo;
import com.futureold.worldgen.resources.Identifier;

/**
 * Shim of 26.3's {@code StructureTemplateManager}: the structure templates of 26.3's jar (its {@code data/<namespace>/
 * structure/*.nbt}, copied by tools/worldgen/data.py into the mod's resources). The same for every world; a template
 * is read once. Members are 26.3's (getOrCreate, get, readStructure).
 */
public final class StructureTemplateManager {

    /** The mod's templates (26.3 has one manager per server, over its resource packs and the world's folder). */
    public static final StructureTemplateManager INSTANCE = new StructureTemplateManager();
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String ROOT = "/assets/futureold/worldgen/data/";

    private final Map<Identifier, Optional<StructureTemplate>> structureRepository = new ConcurrentHashMap<>();

    private StructureTemplateManager() {}

    public StructureTemplate getOrCreate(final Identifier id) {
        Optional<StructureTemplate> cachedTemplate = this.get(id);
        if (cachedTemplate.isPresent()) {
            return cachedTemplate.get();
        }

        StructureTemplate template = new StructureTemplate();
        this.structureRepository.put(id, Optional.of(template));
        return template;
    }

    public Optional<StructureTemplate> get(final Identifier id) {
        return this.structureRepository.computeIfAbsent(id, this::tryLoad);
    }

    // ResourceManagerTemplateSource.load: data/<namespace>/structure/<path>.nbt
    private Optional<StructureTemplate> tryLoad(final Identifier id) {
        String path = ROOT + id.getNamespace() + "/structure/" + id.getPath() + ".nbt";
        try (InputStream in = StructureTemplateManager.class.getResourceAsStream(path)) {
            if (in == null) {
                LOGGER.warn("No structure template {} in the mod (tools/worldgen/data.py)", id);
                return Optional.empty();
            }
            return Optional.of(this.readStructure(NbtIo.readCompressed(in)));
        } catch (Exception e) {
            LOGGER.error("Couldn't load structure {}", id, e);
            return Optional.empty();
        }
    }

    // 26.3 updates an older template's data first (DataFixTypes.STRUCTURE); the jar's are of 26.3's version
    public StructureTemplate readStructure(final CompoundTag tag) {
        StructureTemplate structureTemplate = new StructureTemplate();
        structureTemplate.load(BuiltInRegistries.BLOCK, tag);
        return structureTemplate;
    }
}
