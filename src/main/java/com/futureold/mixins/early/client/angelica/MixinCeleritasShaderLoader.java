package com.futureold.mixins.early.client.angelica;

import org.embeddedt.embeddium.impl.render.shader.ShaderLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.compat.angelica.CeleritasShaders;

/** Angelica's terrain shader with 26.3's fog and chunk fade (compat/angelica/CeleritasShaders). */
@Pseudo
@Mixin(value = ShaderLoader.class, remap = false)
public abstract class MixinCeleritasShaderLoader {

    @Inject(method = "getShaderSource", at = @At("RETURN"), cancellable = true)
    private static void futureold$patch(String name, CallbackInfoReturnable<String> cir) {
        String src = cir.getReturnValue();
        String out = CeleritasShaders.patch(name, src);
        if (out != src) {
            cir.setReturnValue(out);
        }
    }
}
