package com.futureold.worldgen.platform;

import net.minecraftforge.event.world.WorldEvent;

import com.futureold.worldgen.core.BlockPos;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * A new world of {@link WorldType26} gets its spawn as in 26.3 ({@link Terrain26#initialSpawn}), not by 1.7.10's search
 * for grass (up to 1000 tries at random places, each generating chunks: long, and with no grass yet it never finds).
 */
public final class Spawn26 {

    static {
        // as 26.3's Bootstrap: the registries (with Fluids and Blocks) before anything naming a block
        com.futureold.worldgen.core.registries.BuiltInRegistries.bootstrap();
    }

    @SubscribeEvent
    public void onCreateSpawn(WorldEvent.CreateSpawnPosition event) {
        if (WorldType26.INSTANCE == null || event.world.provider.dimensionId != 0
            || event.world.getWorldInfo().getTerrainType() != WorldType26.INSTANCE) {
            return;
        }
        BlockPos spawn = new Terrain26(event.world.getSeed()).initialSpawn();
        event.world.getWorldInfo().setSpawnPosition(spawn.getX(), spawn.getY(), spawn.getZ());
        event.setCanceled(true);
    }
}
