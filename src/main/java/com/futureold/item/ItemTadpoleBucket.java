package com.futureold.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Facing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import com.futureold.FutureOld;
import com.futureold.block.Vibrations;
import com.futureold.entity.EntityTadpole;

/**
 * 26.3's tadpole bucket (MobBucketItem of water): aimed at a block (through fluids) it pours its water by it, as a
 * water bucket, and lets out the tadpole kept in it (its name, health and age; from a bucket); an empty bucket is
 * left (not in creative).
 */
public class ItemTadpoleBucket extends Item {

    public ItemTadpoleBucket() {
        setMaxStackSize(1);
        setContainerItem(Items.bucket);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        // MobBucketItem.getFluidContext: NONE
        MovingObjectPosition hit = getMovingObjectPositionFromPlayer(world, player, false);
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
            return stack;
        }
        int x = hit.blockX + Facing.offsetsXForSide[hit.sideHit];
        int y = hit.blockY + Facing.offsetsYForSide[hit.sideHit];
        int z = hit.blockZ + Facing.offsetsZForSide[hit.sideHit];
        if (!world.canMineBlock(player, hit.blockX, hit.blockY, hit.blockZ)
            || !player.canPlayerEdit(x, y, z, hit.sideHit, stack)) {
            return stack;
        }
        boolean evaporates = world.provider.isHellWorld;
        if (!((ItemBucket) Items.water_bucket).tryPlaceContainedLiquid(world, x, y, z)) {
            return stack;
        }
        if (!evaporates) {
            world.playSoundEffect(
                x + 0.5D,
                y + 0.5D,
                z + 0.5D,
                FutureOld.MOD_ID + ":item.bucket.empty_tadpole",
                1.0F,
                1.0F);
        }
        if (!world.isRemote) {
            EntityTadpole tadpole = new EntityTadpole(world);
            tadpole.setLocationAndAngles(x + 0.5D, y, z + 0.5D, world.rand.nextFloat() * 360.0F, 0.0F);
            if (stack.hasDisplayName()) {
                tadpole.setCustomNameTag(stack.getDisplayName());
            }
            tadpole.onSpawnWithEgg(null);
            if (stack.hasTagCompound()) {
                tadpole.loadFromBucketTag(
                    stack.getTagCompound()
                        .getCompoundTag("BucketEntityData"));
            }
            world.spawnEntityInWorld(tadpole);
            Vibrations.emit(world, x + 0.5D, y + 0.5D, z + 0.5D, 14, player);
        }
        return player.capabilities.isCreativeMode ? stack : new ItemStack(Items.bucket);
    }
}
