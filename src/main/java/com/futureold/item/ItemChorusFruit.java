package com.futureold.item;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.futureold.FutureOld;
import com.futureold.compat.Height;

/**
 * The chorus fruit, as 26.3's: food (4, 0.3) eaten even when full, that then teleports the eater
 * (TeleportRandomlyConsumeEffect: up to 16 tries within 8 blocks each way, LivingEntity.randomTeleport: down to the
 * first block that stops movement, where it fits out of liquids), with its sound and particles, and is cooled down
 * for a second (useCooldown). 1.7.10 has no cooldowns: the time is kept in the player's data, both sides (the client
 * so as not to start eating), and not drawn over the item.
 */
public class ItemChorusFruit extends ItemFood {

    private static final String COOLDOWN = FutureOld.MOD_ID + ":chorus_fruit_cooldown";
    private static final float DIAMETER = 16.0F;

    public ItemChorusFruit() {
        super(4, 0.3F, false);
        setAlwaysEdible();
    }

    private static boolean coolingDown(EntityPlayer player) {
        return player.worldObj.getTotalWorldTime() < player.getEntityData()
            .getLong(COOLDOWN);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        return coolingDown(player) ? stack : super.onItemRightClick(stack, world, player);
    }

    @Override
    public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
        ItemStack out = super.onEaten(stack, world, player);
        player.getEntityData()
            .setLong(COOLDOWN, world.getTotalWorldTime() + 20);
        return out;
    }

    @Override
    protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) {
            return;
        }
        for (int attempt = 0; attempt < 16; attempt++) {
            double x = player.posX + (player.getRNG()
                .nextDouble() - 0.5D) * DIAMETER;
            double y = MathHelper.clamp_double(
                player.posY + (player.getRNG()
                    .nextDouble() - 0.5D) * DIAMETER,
                Height.minY(world),
                world.getActualHeight() - 1);
            double z = player.posZ + (player.getRNG()
                .nextDouble() - 0.5D) * DIAMETER;
            if (player.ridingEntity != null) {
                player.mountEntity(null);
            }
            int fx = MathHelper.floor_double(player.posX);
            int fy = MathHelper.floor_double(player.posY);
            int fz = MathHelper.floor_double(player.posZ);
            if (player instanceof EntityPlayerMP && randomTeleport(player, x, y, z)) {
                world.playSoundEffect(
                    player.posX,
                    player.posY,
                    player.posZ,
                    FutureOld.MOD_ID + ":item.chorus_fruit.teleport",
                    1.0F,
                    1.0F);
                // Its directional particles from the old place to the new (26.3's level event 2017)
                world.playAuxSFX(
                    com.futureold.entity.Potions.TELEPORT,
                    fx,
                    fy,
                    fz,
                    pack(
                        MathHelper.floor_double(player.posX) - fx,
                        MathHelper.floor_double(player.posY) - fy,
                        MathHelper.floor_double(player.posZ) - fz));
                player.fallDistance = 0.0F;
                return;
            }
        }
    }

    /** BlockUtil.clampedPackDifferenceInPosition (127 each way). */
    private static int pack(int dx, int dy, int dz) {
        dx = MathHelper.clamp_int(dx, -127, 127) + 127;
        dy = MathHelper.clamp_int(dy, -127, 127) + 127;
        dz = MathHelper.clamp_int(dz, -127, 127) + 127;
        return dx << 16 | dy << 8 | dz;
    }

    /** LivingEntity.randomTeleport: down to a block that stops movement, there if it fits out of liquids. */
    @SuppressWarnings("rawtypes")
    static boolean randomTeleport(EntityPlayer player, double x, double yy, double z) {
        World world = player.worldObj;
        double y = yy;
        int bx = MathHelper.floor_double(x);
        int by = MathHelper.floor_double(y);
        int bz = MathHelper.floor_double(z);
        if (!world.blockExists(bx, by, bz)) {
            return false;
        }
        while (by > Height.minY(world)) {
            by--;
            if (world.getBlock(bx, by, bz)
                .getMaterial()
                .blocksMovement()) {
                // makeBoundingBox with the feet there
                double hw = player.width / 2.0D;
                AxisAlignedBB box = AxisAlignedBB.getBoundingBox(x - hw, y, z - hw, x + hw, y + player.height, z + hw);
                List cols = world.getCollidingBoundingBoxes(player, box);
                if (!cols.isEmpty() || world.isAnyLiquid(box)) {
                    return false;
                }
                ((EntityPlayerMP) player).playerNetServerHandler
                    .setPlayerLocation(x, y, z, player.rotationYaw, player.rotationPitch);
                return true;
            }
            y--;
        }
        return false;
    }

}
