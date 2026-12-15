package com.futureold.mixins.early.client;

import java.lang.reflect.Type;

import net.minecraft.client.resources.data.AnimationMetadataSection;
import net.minecraft.client.resources.data.AnimationMetadataSectionSerializer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.client.SmoothSprites;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;

/** Reads 26.4's "interpolate" of a texture's animation, which 1.7.10 skips (client/SmoothSprites). */
@Mixin(AnimationMetadataSectionSerializer.class)
public abstract class MixinAnimationMetadataSectionSerializer {

    // Gson's method, not renamed; the descriptor tells it from its bridge
    @Inject(
        method = "deserialize(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/client/resources/data/AnimationMetadataSection;",
        at = @At("RETURN"),
        remap = false)
    private void futureold$readInterpolate(JsonElement json, Type type, JsonDeserializationContext context,
        CallbackInfoReturnable<AnimationMetadataSection> cir) {
        JsonElement interpolate = json.getAsJsonObject()
            .get("interpolate");
        if (interpolate != null && interpolate.isJsonPrimitive() && interpolate.getAsBoolean()) {
            ((SmoothSprites.Section) cir.getReturnValue()).futureold$setInterpolated();
        }
    }
}
