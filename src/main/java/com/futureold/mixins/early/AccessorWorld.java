package com.futureold.mixins.early;

import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** World.spawnHostileMobs: 26.3's level.isSpawningMonsters (the server's spawn-monsters, off in peaceful). */
@Mixin(World.class)
public interface AccessorWorld {

    @Accessor("spawnHostileMobs")
    boolean futureold$spawnHostileMobs();
}
