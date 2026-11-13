package com.futureold.mixins.early;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.server.MinecraftServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.entity.Elytra;

/**
 * A player gliding on elytra is not kicked for flying (26.3 skips the check while fall flying); the inventory key on a
 * llama, a nautilus or a camel (action 7) opens its inventory, as 1.7.10's does a horse's; the jump bar let go on a
 * nautilus or a camel (action 6, its charge) is its dash.
 */
@Mixin(NetHandlerPlayServer.class)
public abstract class MixinNetHandlerPlayServer {

    @Shadow
    public EntityPlayerMP playerEntity;

    /** The player's move is checked without boats (EntityModBoat.CHECKED_PLAYER). */
    @Inject(method = "processPlayer", at = @At("HEAD"))
    private void futureold$checkStart(net.minecraft.network.play.client.C03PacketPlayer packet, CallbackInfo ci) {
        com.futureold.entity.EntityModBoat.CHECKED_PLAYER.set(this.playerEntity);
    }

    /**
     * The player's own server tick within processPlayer (gravity, then pushing what is near) does meet boats: without
     * them its copy fell through the boat it stood on and, its feet under the bottom, pushed it away.
     */
    @Redirect(
        method = "processPlayer",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayerMP;onUpdateEntity()V"))
    private void futureold$tickWithBoats(EntityPlayerMP player) {
        com.futureold.entity.EntityModBoat.CHECKED_PLAYER.remove();
        try {
            player.onUpdateEntity();
        } finally {
            com.futureold.entity.EntityModBoat.CHECKED_PLAYER.set(this.playerEntity);
        }
    }

    @Inject(method = "processPlayer", at = @At("RETURN"))
    private void futureold$checkEnd(net.minecraft.network.play.client.C03PacketPlayer packet, CallbackInfo ci) {
        com.futureold.entity.EntityModBoat.CHECKED_PLAYER.remove();
    }

    @Redirect(
        method = "processPlayer",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;isFlightAllowed()Z"))
    private boolean futureold$glideAllowed(MinecraftServer server) {
        return server.isFlightAllowed() || Elytra.isFlying(this.playerEntity);
    }

    /** The client's copy of the clicked stack, for a bundle's selection (item/Bundles.clientClicked). */
    @Inject(method = "processClickWindow", at = @At("HEAD"))
    private void futureold$clickStart(net.minecraft.network.play.client.C0EPacketClickWindow packet, CallbackInfo ci) {
        com.futureold.item.Bundles.clientClicked = packet.func_149546_g();
    }

    @Inject(method = "processClickWindow", at = @At("RETURN"))
    private void futureold$clickEnd(net.minecraft.network.play.client.C0EPacketClickWindow packet, CallbackInfo ci) {
        com.futureold.item.Bundles.clientClicked = null;
    }

    @Inject(method = "processEntityAction", at = @At("RETURN"))
    private void futureold$llamaInventory(net.minecraft.network.play.client.C0BPacketEntityAction packet,
        CallbackInfo ci) {
        if (packet.func_149513_d() == 7
            && this.playerEntity.ridingEntity instanceof com.futureold.entity.EntityLlama) {
            ((com.futureold.entity.EntityLlama) this.playerEntity.ridingEntity)
                .openCustomInventoryScreen(this.playerEntity);
        }
        if (packet.func_149513_d() == 7
            && this.playerEntity.ridingEntity instanceof com.futureold.entity.EntityModNautilus) {
            ((com.futureold.entity.EntityModNautilus) this.playerEntity.ridingEntity)
                .openCustomInventoryScreen(this.playerEntity);
        }
        // a camel's, from either of its places
        net.minecraft.entity.Entity vehicle = this.playerEntity.ridingEntity;
        if (vehicle instanceof com.futureold.entity.EntityBoatSeat) {
            vehicle = ((com.futureold.entity.EntityBoatSeat) vehicle).vehicle();
        }
        if (packet.func_149513_d() == 7 && vehicle instanceof com.futureold.entity.EntityCamel) {
            ((com.futureold.entity.EntityCamel) vehicle).openCustomInventoryScreen(this.playerEntity);
        }
        if (packet.func_149513_d() == 6 && vehicle instanceof com.futureold.entity.EntityCamel
            && ((com.futureold.entity.EntityCamel) vehicle).getControllingPassenger() == this.playerEntity) {
            ((com.futureold.entity.EntityCamel) vehicle).onRiderJump(packet.func_149512_e());
        }
        // the rider let go of the jump bar (MixinEntityPlayerSP): a nautilus's dash
        if (packet.func_149513_d() == 6
            && this.playerEntity.ridingEntity instanceof com.futureold.entity.EntityModNautilus) {
            ((com.futureold.entity.EntityModNautilus) this.playerEntity.ridingEntity)
                .onRiderJump(packet.func_149512_e());
        }
    }
}
