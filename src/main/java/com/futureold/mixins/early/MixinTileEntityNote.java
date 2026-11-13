package com.futureold.mixins.early;

import net.minecraft.tileentity.TileEntityNote;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.block.NoteBlocks;

/** 26.3's NoteBlock.playNote (block/NoteBlocks): its instrument by the blocks under and over it, a head over it plays. */
@Mixin(TileEntityNote.class)
public abstract class MixinTileEntityNote {

    @Inject(method = "triggerNote", at = @At("HEAD"), cancellable = true)
    private void futureold$playNote(World world, int x, int y, int z, CallbackInfo ci) {
        NoteBlocks.playNote(world, x, y, z, (TileEntityNote) (Object) this);
        ci.cancel();
    }
}
