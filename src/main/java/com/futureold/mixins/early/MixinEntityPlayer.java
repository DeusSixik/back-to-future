package com.futureold.mixins.early;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.FutureOld;
import com.futureold.item.ItemHoneyBottle;

/** The honey bottle sounds as 26.3's when drunk (1.7.10 plays random.drink for every drink). */
@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer {

    @Redirect(
        method = "updateItemUse",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/EntityPlayer;playSound(Ljava/lang/String;FF)V"))
    private void futureold$drinkSound(EntityPlayer self, String sound, float volume, float pitch) {
        ItemStack using = self.getItemInUse();
        if (using != null && using.getItem() instanceof ItemHoneyBottle) {
            sound = FutureOld.MOD_ID + ":item.honey_bottle.drink";
        }
        self.playSound(sound, volume, pitch);
    }
}
