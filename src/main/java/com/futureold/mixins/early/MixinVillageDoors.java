package com.futureold.mixins.early;

import net.minecraft.village.Village;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.entity.Monsters;

/** A village keeps the mod's wooden doors as its own (1.7.10's knows only the oak door). */
@Mixin(Village.class)
public abstract class MixinVillageDoors {

    @Shadow
    private World worldObj;

    @Inject(method = "isBlockDoor", at = @At("HEAD"), cancellable = true)
    private void futureold$modDoors(int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (Monsters.isWoodenDoor(this.worldObj, x, y, z)) {
            cir.setReturnValue(true);
        }
    }
}
