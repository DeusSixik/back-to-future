package com.futureold.mixins.early;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.entity.Ocelots;

/**
 * 26.3's EntityCatSplitFix as entities load: 1.7.10's tamed ocelot (CatType 1 to 3) loads as the mod's cat of that coat
 * (entity/Ocelots.convertTag), so old worlds keep their cats now that the ocelot cannot be tamed.
 */
@Mixin(EntityList.class)
public abstract class MixinEntityListOcelot {

    @Inject(method = "createEntityFromNBT", at = @At("HEAD"))
    private static void futureold$catSplit(NBTTagCompound tag, World world, CallbackInfoReturnable<Entity> cir) {
        Ocelots.convertTag(tag);
    }
}
