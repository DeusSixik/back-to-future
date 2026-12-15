package com.futureold.mixins.early.spectator;

import java.util.List;

import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.spectator.Spectators;

/**
 * The searches of 26.3's EntityGetter leave spectators out (NO_SPECTATORS by default): no mob or arrow finds one, it
 * presses no plate, is pushed by nothing, does not stand in a block's way and wakes no spawner.
 */
@Mixin(World.class)
public abstract class MixinWorld {

    @Inject(
        method = "getEntitiesWithinAABBExcludingEntity(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/AxisAlignedBB;Lnet/minecraft/command/IEntitySelector;)Ljava/util/List;",
        at = @At("RETURN"))
    private void futureold$noSpectators(Entity except, AxisAlignedBB box, IEntitySelector selector,
        CallbackInfoReturnable<List<?>> cir) {
        Spectators.removeFrom((World) (Object) this, cir.getReturnValue());
    }

    @Inject(method = "selectEntitiesWithinAABB", at = @At("RETURN"))
    private void futureold$noSpectatorsOf(Class<?> type, AxisAlignedBB box, IEntitySelector selector,
        CallbackInfoReturnable<List<?>> cir) {
        if (type.isAssignableFrom(EntityPlayer.class) || EntityPlayer.class.isAssignableFrom(type)) {
            Spectators.removeFrom((World) (Object) this, cir.getReturnValue());
        }
    }

    @Inject(method = "getClosestPlayer", at = @At("HEAD"), cancellable = true)
    private void futureold$closestNoSpectator(double x, double y, double z, double distance,
        CallbackInfoReturnable<EntityPlayer> cir) {
        World world = (World) (Object) this;
        if (Spectators.anyIn(world)) {
            cir.setReturnValue(Spectators.closestPlayer(world, x, y, z, distance));
        }
    }
}
