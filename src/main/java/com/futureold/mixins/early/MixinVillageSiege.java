package com.futureold.mixins.early;

import net.minecraft.village.VillageSiege;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.entity.spawn.CustomSpawners26;

/** 1.7.10's siege of a village by its doors does nothing where 26.3's VillageSiege runs (entity/spawn/CustomSpawners26). */
@Mixin(VillageSiege.class)
public abstract class MixinVillageSiege {

    @Shadow
    private World worldObj;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void futureold$siege26(CallbackInfo ci) {
        if (CustomSpawners26.runsIn(this.worldObj)) {
            ci.cancel();
        }
    }
}
