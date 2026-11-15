package com.futureold.mixins.early;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockMobSpawner;
import net.minecraft.block.material.Material;

import org.spongepowered.asm.mixin.Mixin;

import com.futureold.block.TrialSpawners;

/**
 * Vanilla's spawner drawn as 26.3's (cube_all_inner_faces): its cage's far side seen through the near one
 * (client/BlockRenderers.Cage; vanilla's cube where it is not set, as on a server).
 */
@Mixin(BlockMobSpawner.class)
public abstract class MixinBlockMobSpawner extends BlockContainer {

    protected MixinBlockMobSpawner(Material material) {
        super(material);
    }

    @Override
    public int getRenderType() {
        return TrialSpawners.spawnerRenderType;
    }
}
