package com.futureold.mixins.early;

import net.minecraft.block.Block;
import net.minecraft.item.ItemDoor;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A door put down sounds as its block, as 26.3's (1.7.10's makes no sound); the mod's doors are put by it too. */
@Mixin(ItemDoor.class)
public abstract class MixinItemDoor {

    @Inject(method = "placeDoorBlock", at = @At("TAIL"))
    private static void futureold$sound(World world, int x, int y, int z, int facing, Block door, CallbackInfo ci) {
        world.playSoundEffect(
            x + 0.5D,
            y + 0.5D,
            z + 0.5D,
            door.stepSound.func_150496_b(),
            (door.stepSound.getVolume() + 1.0F) / 2.0F,
            door.stepSound.getPitch() * 0.8F);
    }
}
