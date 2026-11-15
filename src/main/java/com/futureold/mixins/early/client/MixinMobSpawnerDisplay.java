package com.futureold.mixins.early.client;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * BaseSpawner.getOrCreateDisplayEntity: the spinning mob is made in the spawner's world, not in none (the mod's mobs,
 * which a spawn egg may now put in a spawner, need one to be made), and then left out of it, so that vanilla does not
 * spawn it there (the renderer gives it the world to draw it in).
 */
@Mixin(MobSpawnerBaseLogic.class)
public abstract class MixinMobSpawnerDisplay {

    @Shadow
    public abstract World getSpawnerWorld();

    @Redirect(
        method = "func_98281_h",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/EntityList;createEntityByName(Ljava/lang/String;Lnet/minecraft/world/World;)Lnet/minecraft/entity/Entity;"))
    private Entity futureold$inWorld(String name, World none) {
        Entity e = EntityList.createEntityByName(name, getSpawnerWorld());
        if (e != null) {
            e.worldObj = null;
        }
        return e;
    }
}
