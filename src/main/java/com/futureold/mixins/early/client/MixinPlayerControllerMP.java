package com.futureold.mixins.early.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerControllerMP;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.entity.EntityLlama;

/**
 * A creative player holding a trident or a mace breaks no blocks (Tool.canDestroyBlocksInCreative false; 1.7.10 asks
 * it of swords only; the server's side: entity/Riptide).
 * <p>
 * The inventory key on a llama, a nautilus or a camel (from either place) opens its inventory (26.3: a vehicle with a custom inventory screen): 1.7.10 asks the
 * server for it (action 7, MixinNetHandlerPlayServer) only on a horse.
 * <p>
 * Mining a block plays its type's hit sound (26.3's SoundType.getHitSound; 1.7.10 played the step: block/ModSounds).
 */
@Mixin(PlayerControllerMP.class)
public abstract class MixinPlayerControllerMP {

    @Shadow
    @Final
    private Minecraft mc;

    @Inject(method = "onPlayerDestroyBlock", at = @At("HEAD"), cancellable = true)
    private void futureold$tridentInCreative(int x, int y, int z, int side, CallbackInfoReturnable<Boolean> cir) {
        if (this.mc.thePlayer != null && this.mc.thePlayer.capabilities.isCreativeMode
            && this.mc.thePlayer.getHeldItem() != null
            && (this.mc.thePlayer.getHeldItem()
                .getItem() instanceof com.futureold.item.ItemTrident
                || this.mc.thePlayer.getHeldItem()
                    .getItem() instanceof com.futureold.item.ItemMace)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "func_110738_j", at = @At("HEAD"), cancellable = true)
    private void futureold$llamaInventory(CallbackInfoReturnable<Boolean> cir) {
        if (this.mc.thePlayer == null) {
            return;
        }
        net.minecraft.entity.Entity vehicle = this.mc.thePlayer.ridingEntity;
        if (vehicle instanceof com.futureold.entity.EntityBoatSeat) {
            vehicle = ((com.futureold.entity.EntityBoatSeat) vehicle).vehicle();
        }
        if (vehicle instanceof EntityLlama || vehicle instanceof com.futureold.entity.EntityModNautilus
            || vehicle instanceof com.futureold.entity.EntityCamel) {
            cir.setReturnValue(true);
        }
    }

    @Redirect(
        method = "onPlayerDamageBlock",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block$SoundType;getStepResourcePath()Ljava/lang/String;"))
    private String futureold$hitSound(net.minecraft.block.Block.SoundType type) {
        return com.futureold.block.ModSounds.hit(type);
    }
}
