package com.futureold.mixins.early.client;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelWolf;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** ModelWolf's mane and tail (package-private), for the armor's pose (client/WolfArmorRender). */
@Mixin(ModelWolf.class)
public interface AccessorModelWolf {

    @Accessor("wolfMane")
    ModelRenderer futureold$mane();

    @Accessor("wolfTail")
    ModelRenderer futureold$tail();
}
