package com.futureold.mixins.early;

import net.minecraft.entity.EntityList;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 26.3's BaseSpawner: a new spawner (a placed one, a spawner minecart) spawns nothing until its entity is set (a spawn
 * egg on it: block/TrialSpawners.Eggs), not 1.7.10's pig; one with no entity it knows shows none, and so no flames,
 * smoke or spin (clientTick: displayEntity null). What the world's generation sets is its own.
 */
@Mixin(MobSpawnerBaseLogic.class)
public abstract class MixinMobSpawnerBaseLogic {

    @Shadow
    public abstract String getEntityNameToSpawn();

    @Shadow
    public abstract World getSpawnerWorld();

    @ModifyConstant(method = "<init>", constant = @Constant(stringValue = "Pig"))
    private String futureold$empty(String pig) {
        return "";
    }

    @Inject(method = "updateSpawner", at = @At("HEAD"), cancellable = true)
    private void futureold$nothingShown(CallbackInfo ci) {
        World world = getSpawnerWorld();
        if (world != null && world.isRemote && !EntityList.stringToClassMapping.containsKey(getEntityNameToSpawn())) {
            ci.cancel();
        }
    }
}
