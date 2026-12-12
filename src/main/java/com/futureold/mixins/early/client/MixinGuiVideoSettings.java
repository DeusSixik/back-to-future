package com.futureold.mixins.early.client;

import java.util.Arrays;

import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraft.client.settings.GameSettings;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.futureold.client.ChunkFade;
import com.futureold.client.SnowyLeaves;

/**
 * 26.3's Chunk Fade Time last in the video settings (VideoSettingsScreen: its preferences end with it), then the switch
 * of Bedrock's snowy leaves (client/SnowyLeaves).
 */
@Mixin(GuiVideoSettings.class)
public abstract class MixinGuiVideoSettings {

    @ModifyArg(
        method = "initGui",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiOptionsRowList;<init>(Lnet/minecraft/client/Minecraft;IIIII[Lnet/minecraft/client/settings/GameSettings$Options;)V"),
        index = 6)
    private GameSettings.Options[] futureold$chunkFade(GameSettings.Options[] options) {
        GameSettings.Options[] out = Arrays.copyOf(options, options.length + 2);
        out[options.length] = ChunkFade.Option.OPTION;
        out[options.length + 1] = SnowyLeaves.Option.OPTION;
        return out;
    }
}
