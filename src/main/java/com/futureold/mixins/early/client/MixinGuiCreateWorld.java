package com.futureold.mixins.early.client;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiCreateWorld;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.world.WorldType;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.worldgen.platform.WorldType26;

/**
 * The world type with 26.3's generator ({@link WorldType26}) first: chosen when the screen opens, and the world type
 * button goes round from it, then the others in their order (each as 1.7.10 skips them: absent or not to be made).
 */
@Mixin(GuiCreateWorld.class)
public abstract class MixinGuiCreateWorld {

    @Shadow
    private int field_146331_K;

    @Shadow
    private void func_146319_h() {}

    @Inject(method = "<init>", at = @At("RETURN"))
    private void futureold$firstType(GuiScreen parent, CallbackInfo ci) {
        if (WorldType26.INSTANCE != null) {
            field_146331_K = WorldType26.INSTANCE.getWorldTypeID();
        }
    }

    @Inject(method = "actionPerformed", at = @At("HEAD"), cancellable = true)
    private void futureold$nextType(GuiButton button, CallbackInfo ci) {
        if (WorldType26.INSTANCE == null || !button.enabled || button.id != 5) {
            return;
        }
        int first = WorldType26.INSTANCE.getWorldTypeID();
        int n = WorldType.worldTypes.length;
        // the order: 26.3's type, then every other id in turn
        int pos = field_146331_K == first ? 0 : field_146331_K + (field_146331_K < first ? 1 : 0);
        for (int step = 1; step <= n; step++) {
            int p = (pos + step) % n;
            int id = p == 0 ? first : p - 1 < first ? p - 1 : p;
            WorldType type = WorldType.worldTypes[id];
            if (type != null && type.getCanBeCreated()) {
                field_146331_K = id;
                break;
            }
        }
        func_146319_h();
        ci.cancel();
    }
}
