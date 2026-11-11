package com.futureold.mixins.early;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockJukebox;
import net.minecraft.block.material.Material;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.block.Jukebox;
import com.futureold.item.ItemModRecord;

/**
 * 26.3's jukebox block (block/Jukebox): a signal of 15 while its song plays (ownSignal), the comparator's the song's
 * (JukeboxSong.comparatorOutput, 1.7.10 counting records by their item ids from record_13's), a disc put in starts
 * its song.
 */
@Mixin(BlockJukebox.class)
public abstract class MixinBlockJukebox extends BlockContainer {

    private MixinBlockJukebox(Material material) {
        super(material);
    }

    @Inject(method = "getComparatorInputOverride", at = @At("HEAD"), cancellable = true)
    private void futureold$songSignal(World world, int x, int y, int z, int side, CallbackInfoReturnable<Integer> cir) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof BlockJukebox.TileEntityJukebox) {
            ItemStack disc = ((BlockJukebox.TileEntityJukebox) te).func_145856_a();
            ItemModRecord.Song song = disc != null && disc.getItem() instanceof ItemRecord
                ? ItemModRecord.song(((ItemRecord) disc.getItem()).recordName)
                : null;
            cir.setReturnValue(song == null ? 0 : song.comparator);
        }
    }

    /** func_149926_b (the disc put in, server): the song starts. */
    @Inject(method = "func_149926_b", at = @At("RETURN"))
    private void futureold$play(World world, int x, int y, int z, ItemStack disc, CallbackInfo ci) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (!world.isRemote && te instanceof Jukebox.State) {
            Jukebox.play(world, x, y, z, (Jukebox.State) te);
        }
    }

    @Override
    public boolean canProvidePower() {
        return true;
    }

    @Override
    public int isProvidingWeakPower(IBlockAccess world, int x, int y, int z, int side) {
        TileEntity te = world.getTileEntity(x, y, z);
        return te instanceof Jukebox.State && Jukebox.isPlaying((Jukebox.State) te) ? 15 : 0;
    }
}
