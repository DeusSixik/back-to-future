package com.futureold.mixins.early;

import net.minecraft.init.Items;
import net.minecraft.item.ItemEgg;
import net.minecraft.item.ItemExpBottle;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemSnowball;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.futureold.FutureOld;

/**
 * 26.3's throwing sounds of EggItem, SnowballItem, ExperienceBottleItem and FishingRodItem's cast (1.7.10 plays the bow
 * for each), at the same volume and pitch. The ender pearl's — MixinItemEnderPearl, the eye's — MixinItemEnderEye.
 */
@Mixin({ ItemEgg.class, ItemSnowball.class, ItemExpBottle.class, ItemFishingRod.class })
public abstract class MixinItemThrowSounds {

    @ModifyArg(
        method = "onItemRightClick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;playSoundAtEntity(Lnet/minecraft/entity/Entity;Ljava/lang/String;FF)V"),
        index = 1)
    private String futureold$throwSound(String name) {
        Object self = this;
        String event = self == Items.egg ? "entity.egg.throw"
            : self == Items.snowball ? "entity.snowball.throw"
                : self == Items.experience_bottle ? "entity.experience_bottle.throw"
                    : self == Items.fishing_rod ? "entity.fishing_bobber.throw" : null;
        return event == null ? name : FutureOld.MOD_ID + ":" + event;
    }
}
