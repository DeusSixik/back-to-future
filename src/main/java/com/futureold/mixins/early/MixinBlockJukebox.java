package com.futureold.mixins.early;

import net.minecraft.block.BlockJukebox;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.item.ItemModRecord;

/**
 * A jukebox playing the mod's disc gives its song's comparator signal (26.3's JukeboxSong.comparatorOutput): 1.7.10
 * counts discs by their item ids from record_13's, which a mod's item is far from.
 */
@Mixin(BlockJukebox.class)
public abstract class MixinBlockJukebox {

    @Inject(method = "getComparatorInputOverride", at = @At("HEAD"), cancellable = true)
    private void futureold$modDisc(World world, int x, int y, int z, int side, CallbackInfoReturnable<Integer> cir) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof BlockJukebox.TileEntityJukebox) {
            ItemStack disc = ((BlockJukebox.TileEntityJukebox) te).func_145856_a();
            if (disc != null && disc.getItem() instanceof ItemModRecord) {
                cir.setReturnValue(((ItemModRecord) disc.getItem()).comparatorOutput);
            }
        }
    }
}
