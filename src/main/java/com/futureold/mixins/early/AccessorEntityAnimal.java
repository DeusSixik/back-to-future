package com.futureold.mixins.early;

import net.minecraft.entity.passive.EntityAnimal;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** EntityAnimal.inLove: 26.3's Animal.setInLoveTime, without the hearts and the player of func_146082_f. */
@Mixin(EntityAnimal.class)
public interface AccessorEntityAnimal {

    @Accessor("inLove")
    void futureold$setInLove(int ticks);
}
