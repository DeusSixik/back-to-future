package com.futureold.mixins.early.client.angelica;

import me.jellysquid.mods.sodium.client.gui.SodiumGameOptionPages;
import me.jellysquid.mods.sodium.client.gui.options.OptionGroup;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.futureold.compat.angelica.FadeOption;
import com.google.common.collect.ImmutableList;

/** 26.3's Chunk Fade Time on the quality page of Angelica's video settings (compat/angelica/FadeOption). */
@Pseudo
@Mixin(value = SodiumGameOptionPages.class, remap = false)
public abstract class MixinSodiumGameOptionPages {

    @ModifyArg(
        method = "quality",
        at = @At(
            value = "INVOKE",
            target = "Lme/jellysquid/mods/sodium/client/gui/options/OptionPage;<init>(Ljava/lang/String;Lcom/google/common/collect/ImmutableList;)V"),
        index = 1)
    private static ImmutableList<OptionGroup> futureold$chunkFade(ImmutableList<OptionGroup> groups) {
        return FadeOption.withFade(groups);
    }
}
