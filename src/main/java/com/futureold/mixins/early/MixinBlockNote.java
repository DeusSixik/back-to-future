package com.futureold.mixins.early;

import net.minecraft.block.BlockNote;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.block.NoteBlocks;

/**
 * 26.3's note block (block/NoteBlocks): the note's sound of 26.3's instruments (triggerEvent), and a head held to its
 * top is put there instead of tuning it (useItemOn's noteblock_top_instruments).
 */
@Mixin(BlockNote.class)
public abstract class MixinBlockNote {

    @Inject(method = "onBlockEventReceived", at = @At("HEAD"), cancellable = true)
    private void futureold$triggerEvent(World world, int x, int y, int z, int instrument, int note,
        CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(NoteBlocks.triggerEvent(world, x, y, z, instrument, note));
    }

    @Inject(method = "onBlockActivated", at = @At("HEAD"), cancellable = true)
    private void futureold$headOnTop(World world, int x, int y, int z, EntityPlayer player, int side, float hx,
        float hy, float hz, CallbackInfoReturnable<Boolean> cir) {
        if (NoteBlocks.placesOnTop(player.getCurrentEquippedItem(), side)) {
            cir.setReturnValue(false);
        }
    }
}
