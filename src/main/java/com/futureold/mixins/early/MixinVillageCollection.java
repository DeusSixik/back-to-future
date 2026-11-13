package com.futureold.mixins.early;

import net.minecraft.village.VillageCollection;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.entity.Monsters;

/**
 * Villages are found by the mod's wooden doors too (1.7.10's look only for the oak door; a door's facing is read from
 * its metadata, alike for every door).
 */
@Mixin(VillageCollection.class)
public abstract class MixinVillageCollection {

    @Shadow
    private World worldObj;

    @Inject(method = "isWoodenDoorAt", at = @At("HEAD"), cancellable = true)
    private void futureold$modDoors(int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (Monsters.isWoodenDoor(this.worldObj, x, y, z)) {
            cir.setReturnValue(true);
        }
    }
}
