package com.futureold.worldgen.world.entity.decoration;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.nbt.CompoundTag;
import com.futureold.worldgen.world.entity.Entity;
import com.futureold.worldgen.world.entity.EntityType;
import com.futureold.worldgen.world.level.ServerLevelAccessor;

/**
 * Shim of 26.3's {@code ItemFrame} in generation: the elytra's frame on an End city's ship (its data marker "Elytra"),
 * kept as 26.3's saved tag ("block_pos": the frame's own block, "Facing": the side it faces, "Item"); the game makes
 * 1.7.10's frame of it on the block behind (platform/Entities26). The item is named by its 26.3 id (items are the
 * game's).
 */
public class ItemFrame extends Entity {

    public static final EntityType<ItemFrame> TYPE = EntityType.of("minecraft:item_frame");

    private final BlockPos pos;
    private final Direction direction;
    private String item;

    public ItemFrame(final ServerLevelAccessor.Level level, final BlockPos pos, final Direction direction) {
        super(TYPE, new CompoundTag());
        this.pos = pos;
        this.direction = direction;
        this.setPos(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    }

    /** 26.3's setItem(stack, false), by the item's id. */
    public void setItem(final String item) {
        this.item = item;
    }

    @Override
    public CompoundTag save() {
        CompoundTag out = super.save();
        out.putIntArray("block_pos", new int[] { this.pos.getX(), this.pos.getY(), this.pos.getZ() });
        out.putByte("Facing", (byte) this.direction.get3DDataValue());
        if (this.item != null) {
            CompoundTag stack = new CompoundTag();
            stack.putString("id", this.item);
            stack.putInt("count", 1);
            out.put("Item", stack);
        }
        return out;
    }
}
