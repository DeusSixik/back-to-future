package com.futureold.block;

import java.util.ArrayList;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderBlockOverlayEvent;
import net.minecraftforge.common.util.ForgeDirection;

import com.futureold.content.Spec;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * 26.3's barrier (BarrierBlock, Blocks.BARRIER): an invisible full block (RenderShape.INVISIBLE) that lets the light
 * through (propagatesSkylightDown), unbreakable (strength -1, resistance 3600000.8), dropping nothing (noLootTable),
 * immovable (PushReaction.IMMOVEABLE), no mob spawns on it (isValidSpawn never), no terrain particles of it, not
 * broken by the dragon or the wither (dragon_immune, wither_immune), nor letting a wind charge's burst through
 * (blocks_wind_charge_explosions: entity/WindCharges). As 26.3's full collision block it holds torches and the like
 * on its faces, takes redstone power and suffocates (isSuffocating, isRedstoneConductor), but no fence, wall or pane
 * joins it (isExceptionForConnection: {@link Fences}), snow lies not on it (cannot_support_snow_layer: 1.7.10's snow
 * wants an opaque block) and water drips not through it (impermeable: MixinBlockLiquid); seen from inside, it does not
 * cover the view (getViewBlockingState skips the invisible). A creative player holding it sees a marker where each
 * barrier is (ClientLevel.getMarkerParticleTarget: client/BlockMarkers). Its item is epic and in no tab (26.3's
 * operators' tab, which 1.7.10 has not). Water in it is the Waterlogging mod's: any player's bucket fills and empties it
 * (26.3: a creative player's only; the mod's event does not say whose bucket).
 */
public class BlockBarrier extends BlockCube {

    BlockBarrier(Spec.BlockSpec spec, Material material) {
        super(spec, material);
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    /** isSuffocating, isRedstoneConductor: a full collision block. */
    @Override
    public boolean isNormalCube() {
        return true;
    }

    /** Block.isFaceSturdy: its full collision shape. */
    @Override
    public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
        return true;
    }

    @Override
    public int getMobilityFlag() {
        return 2;
    }

    @Override
    public boolean canCreatureSpawn(EnumCreatureType type, IBlockAccess world, int x, int y, int z) {
        return false;
    }

    @Override
    public boolean canEntityDestroy(IBlockAccess world, int x, int y, int z, Entity entity) {
        return !(entity instanceof EntityDragon || entity instanceof EntityWither);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        return new ArrayList<>();
    }

    @Override
    public boolean canSilkHarvest(World world, net.minecraft.entity.player.EntityPlayer player, int x, int y, int z,
        int meta) {
        return false;
    }

    /** noTerrainParticles. */
    @Override
    @SideOnly(Side.CLIENT)
    public boolean addHitEffects(World world, net.minecraft.util.MovingObjectPosition target,
        EffectRenderer effectRenderer) {
        return true;
    }

    /** noTerrainParticles. */
    @Override
    @SideOnly(Side.CLIENT)
    public boolean addDestroyEffects(World world, int x, int y, int z, int meta, EffectRenderer effectRenderer) {
        return true;
    }

    /** Whether a particle is the terrain particle of a block without them (noTerrainParticles): blockcrack_<id>_<meta>. */
    public static boolean noTerrainParticles(String particle) {
        if (!particle.startsWith("blockcrack_")) {
            return false;
        }
        String[] parts = particle.split("_");
        try {
            return Block.getBlockById(Integer.parseInt(parts[1])) instanceof BlockBarrier;
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** The barrier's item: epic (Items.BARRIER). */
    public static class ItemBarrier extends ItemBlock {

        public ItemBarrier(Block block) {
            super(block);
        }

        @Override
        public EnumRarity getRarity(ItemStack stack) {
            return EnumRarity.epic;
        }
    }

    /** ScreenEffectRenderer.getViewBlockingState: an invisible block does not cover the view of who is in it. */
    @SideOnly(Side.CLIENT)
    public static final class Overlay {

        @SubscribeEvent
        public void onOverlay(RenderBlockOverlayEvent event) {
            if (event.overlayType == RenderBlockOverlayEvent.OverlayType.BLOCK
                && event.blockForOverlay instanceof BlockBarrier) {
                event.setCanceled(true);
            }
        }
    }
}
