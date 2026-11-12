package com.futureold.mixins.early;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChunkCoordinates;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.FutureOld;
import com.futureold.block.RespawnAnchors;
import com.futureold.item.ItemBundle;
import com.futureold.item.ItemHoneyBottle;

/**
 * The honey bottle sounds as 26.3's when drunk (1.7.10 plays random.drink for every drink). A bed spawn set (a bed,
 * /spawnpoint) replaces the respawn anchor's point, as 26.3 keeps one respawn point (block/RespawnAnchors). A bundle
 * being emptied stays in use when its stack is replaced by the server's copy (26.3's LivingEntity.updatingUsingItem
 * keeps using the same item; 1.7.10 stops when the stack is another object).
 */
@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer {

    @Shadow
    private ItemStack itemInUse;

    @Shadow
    public InventoryPlayer inventory;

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

    @Inject(method = "onUpdate", at = @At("HEAD"))
    private void futureold$sameBundle(CallbackInfo ci) {
        if (this.itemInUse != null && this.itemInUse.getItem() instanceof ItemBundle) {
            ItemStack held = this.inventory.getCurrentItem();
            if (held != null && held != this.itemInUse && held.getItem() == this.itemInUse.getItem()) {
                this.itemInUse = held;
            }
        }
    }

    @Inject(method = "setSpawnChunk(Lnet/minecraft/util/ChunkCoordinates;Z)V", at = @At("HEAD"))
    private void futureold$bedSpawn(ChunkCoordinates at, boolean forced, CallbackInfo ci) {
        if (at != null) {
            RespawnAnchors.forget((EntityPlayer) (Object) this);
        }
    }

    @Inject(method = "setSpawnChunk(Lnet/minecraft/util/ChunkCoordinates;ZI)V", at = @At("HEAD"), remap = false)
    private void futureold$bedSpawnIn(ChunkCoordinates at, boolean forced, int dimension, CallbackInfo ci) {
        if (at != null) {
            RespawnAnchors.forget((EntityPlayer) (Object) this);
        }
    }
}
