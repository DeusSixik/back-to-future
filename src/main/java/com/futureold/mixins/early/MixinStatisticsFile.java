package com.futureold.mixins.early;

import net.minecraft.server.MinecraftServer;
import net.minecraft.stats.StatisticsFile;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** 26.3's advancements in place of 1.7.10's achievements: no chat message for an achievement (advancement/). */
@Mixin(StatisticsFile.class)
public abstract class MixinStatisticsFile {

    @Redirect(
        method = "func_150873_a",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;func_147136_ar()Z"))
    private boolean futureold$noAchievementChat(MinecraftServer server) {
        return false;
    }
}
