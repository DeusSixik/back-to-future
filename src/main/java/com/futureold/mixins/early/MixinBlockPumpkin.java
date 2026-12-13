package com.futureold.mixins.early;

import java.util.Random;

import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockPumpkin;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.FutureOld;
import com.futureold.block.Vibrations;
import com.futureold.entity.EntityCopperGolem;

/**
 * CarvedPumpkinBlock.trySpawnGolem's copper golem (after the snow and iron golems, which 1.7.10 builds itself): a
 * pumpkin or jack o'lantern put next to a copper block builds one (EntityCopperGolem.trySpawnFromPumpkin). 1.7.10 turns
 * a placed pumpkin to face the player only after onBlockAdded (ItemBlock's onBlockPlacedBy), and the new copper chest
 * takes its facing: so the golem is built a tick later, by a scheduled tick, once the pumpkin faces its way.
 */
/**
 * 26.3's uncarved pumpkin is 1.7.10's pumpkin of meta 4 and up, which has no face (its item: damage 4,
 * MixinItemBlockPumpkin): it builds no golem, stays faceless when put down, drops itself, and shears carve it
 * (PumpkinBlock.useItemOn: four seeds out of the carved face, block.pumpkin.carve), the carved one then building golems
 * as CarvedPumpkinBlock.onPlace does. The jack o'lantern is always carved.
 */
@Mixin(BlockPumpkin.class)
public abstract class MixinBlockPumpkin extends BlockDirectional {

    protected MixinBlockPumpkin(Material material) {
        super(material);
    }

    /** The uncarved pumpkin: no golem (1.7.10 built them of any pumpkin). */
    @Inject(method = "onBlockAdded", at = @At("HEAD"), cancellable = true)
    private void futureold$uncarvedNoGolem(World world, int x, int y, int z, CallbackInfo ci) {
        if ((Object) this == Blocks.pumpkin && world.getBlockMetadata(x, y, z) >= 4) {
            ci.cancel();
        }
    }

    /** The uncarved pumpkin's item puts it down faceless. */
    @Inject(method = "onBlockPlacedBy", at = @At("HEAD"), cancellable = true)
    private void futureold$uncarvedPlaced(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack,
        CallbackInfo ci) {
        if ((Object) this == Blocks.pumpkin && stack != null && stack.getItemDamage() == 4) {
            world.setBlockMetadataWithNotify(x, y, z, 4, 2);
            ci.cancel();
        }
    }

    @Override
    public int damageDropped(int meta) {
        return (Object) this == Blocks.pumpkin && meta >= 4 ? 4 : 0;
    }

    /** PumpkinBlock.useItemOn: shears carve an uncarved pumpkin. */
    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        ItemStack held = player.getCurrentEquippedItem();
        if ((Object) this != Blocks.pumpkin || world.getBlockMetadata(x, y, z) < 4 || held == null
            || held.getItem() != Items.shears) {
            return false;
        }
        if (world.isRemote) {
            return true;
        }
        // The face: the clicked side, or toward the player on the top and bottom (1.7.10's metas south, west, north,
        // east)
        int facing;
        switch (side) {
            case 2:
                facing = 2;
                break;
            case 3:
                facing = 0;
                break;
            case 4:
                facing = 1;
                break;
            case 5:
                facing = 3;
                break;
            default:
                facing = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 2.5D) & 3;
                break;
        }
        int dx = facing == 1 ? -1 : facing == 3 ? 1 : 0;
        int dz = facing == 0 ? 1 : facing == 2 ? -1 : 0;
        // The loot table carve/pumpkin: four pumpkin seeds, out of the face
        EntityItem seeds = new EntityItem(
            world,
            x + 0.5D + dx * 0.65D,
            y + 0.1D,
            z + 0.5D + dz * 0.65D,
            new ItemStack(Items.pumpkin_seeds, 4));
        seeds.motionX = 0.05D * dx + world.rand.nextDouble() * 0.02D;
        seeds.motionY = 0.05D;
        seeds.motionZ = 0.05D * dz + world.rand.nextDouble() * 0.02D;
        world.spawnEntityInWorld(seeds);
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, FutureOld.MOD_ID + ":block.pumpkin.carve", 1.0F, 1.0F);
        world.setBlockMetadataWithNotify(x, y, z, facing, 3);
        held.damageItem(1, player);
        if (held.stackSize <= 0) {
            player.destroyCurrentEquippedItem();
        }
        // GameEvent.SHEAR
        Vibrations.emit(world, x + 0.5D, y + 0.5D, z + 0.5D, 6, player);
        player.addStat(StatList.objectUseStats[Item.getIdFromItem(Items.shears)], 1);
        // CarvedPumpkinBlock.onPlace: the golems (a meta change calls no onBlockAdded)
        onBlockAdded(world, x, y, z);
        return true;
    }

    @Inject(method = "onBlockAdded", at = @At("TAIL"))
    private void futureold$copperGolem(World world, int x, int y, int z, CallbackInfo ci) {
        if (!world.isRemote && world.getBlock(x, y, z) == (Object) this
            && EntityCopperGolem.findPattern(world, x, y, z) != null) {
            world.scheduleBlockUpdate(x, y, z, this, 1);
        }
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (!world.isRemote) {
            EntityCopperGolem.trySpawnFromPumpkin(world, x, y, z);
        }
    }
}
