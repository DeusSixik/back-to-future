package com.futureold.worldgen.world.level.block.entity.vault;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.block.VaultBlock;
import com.futureold.worldgen.world.level.block.entity.BlockEntity;
import com.futureold.worldgen.world.level.block.state.BlockState;

/**
 * Shim of 26.3's {@code VaultBlockEntity} at generation: a template's data ({@link #data}: its config, the key item and
 * the loot table), read by the game's (block/Vault), and whether it is ominous: a property of 26.3's block state, the
 * game's tile keeps it.
 */
public class VaultBlockEntity extends BlockEntity {

    public VaultBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(pos, blockState);
    }

    public boolean ominous() {
        return this.blockState.hasProperty(VaultBlock.OMINOUS) && this.blockState.getValue(VaultBlock.OMINOUS);
    }
}
