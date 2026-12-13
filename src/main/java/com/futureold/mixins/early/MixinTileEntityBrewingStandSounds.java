package com.futureold.mixins.early;

import net.minecraft.tileentity.TileEntityBrewingStand;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.FutureOld;

/** BrewingStandBlockEntity.doBrew: the stand bubbles when a brew is done (level event 1035; 1.7.10 is silent). */
@Mixin(TileEntityBrewingStand.class)
public abstract class MixinTileEntityBrewingStandSounds {

    @Inject(
        method = "updateEntity",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/tileentity/TileEntityBrewingStand;brewPotions()V"))
    private void futureold$brewed(CallbackInfo ci) {
        TileEntityBrewingStand self = (TileEntityBrewingStand) (Object) this;
        if (!self.getWorldObj().isRemote) {
            self.getWorldObj()
                .playSoundEffect(
                    self.xCoord + 0.5D,
                    self.yCoord + 0.5D,
                    self.zCoord + 0.5D,
                    FutureOld.MOD_ID + ":block.brewing_stand.brew",
                    1.0F,
                    1.0F);
        }
    }
}
