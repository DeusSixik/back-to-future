package com.futureold.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.futureold.content.Spec;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * 26.3's heavy core (HeavyCoreBlock): an 8 pixel cube on the floor in the middle of its place (Block.column(8, 0, 8)),
 * strength 10, its own sound type, drawn from its model; mobs never path through it (isPathfindable false); its item
 * is epic (Items.HEAVY_CORE). It holds water through the Waterlogging mod (compat/Waterlog). It comes only from
 * ominous vaults, which 1.7.10 and the mod have not (docs/reverworld-integration.md); the note block's snare over it
 * is 1.7.10's instrument of its material.
 */
public class BlockHeavyCore extends Block implements BakedModels.Holder {

    private static final float LO = 4.0F / 16, HI = 12.0F / 16, TOP = 8.0F / 16;

    private final String name;

    BlockHeavyCore(Spec.BlockSpec spec, Material material) {
        super(material);
        this.name = spec.name;
        setBlockBounds(LO, 0.0F, LO, HI, TOP, HI);
    }

    @Override
    public String modelName() {
        return this.name;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        BakedModels.registerIcons(register);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return BakedModels.particle(this.name, meta);
    }

    @Override
    public int getRenderType() {
        return BakedModels.renderType;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        setBlockBounds(LO, 0.0F, LO, HI, TOP, HI);
    }

    @Override
    public void setBlockBoundsForItemRender() {
        setBlockBounds(LO, 0.0F, LO, HI, TOP, HI);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return AxisAlignedBB.getBoundingBox(x + LO, y, z + LO, x + HI, y + TOP, z + HI);
    }

    /** isPathfindable: never. */
    @Override
    public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z) {
        return false;
    }

    /** The heavy core's item: epic (Items.HEAVY_CORE). */
    public static class ItemHeavyCore extends ItemBlock {

        public ItemHeavyCore(Block block) {
            super(block);
        }

        @Override
        public EnumRarity getRarity(ItemStack stack) {
            return EnumRarity.epic;
        }
    }
}
