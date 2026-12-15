package com.futureold.mixins.early.client;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiCreateWorld;
import net.minecraft.client.gui.GuiScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.client.WorldTypeMenu;
import com.futureold.worldgen.platform.WorldTypes26;

/**
 * The world type with 26.3's generator ({@link WorldTypes26}) chosen when the screen opens, and the world type button
 * opens a drop-down list of the types ({@link WorldTypeMenu}) in place of cycling them. Only injections: the button,
 * its Forge {@code ActionPerformedEvent} and the rest of the screen stay 1.7.10's for other mods; while the list is
 * open it takes the clicks and is drawn after the screen.
 */
@Mixin(GuiCreateWorld.class)
public abstract class MixinGuiCreateWorld extends GuiScreen {

    @Shadow
    private int field_146331_K;

    @Shadow
    public String field_146334_a;

    @Shadow
    private boolean field_146344_y;

    @Shadow
    private GuiButton field_146320_D;

    @Shadow
    private void func_146319_h() {}

    @Shadow
    private void func_146316_a(boolean moreOptions) {}

    @Unique
    private final WorldTypeMenu futureold$menu = new WorldTypeMenu();

    @Inject(method = "<init>", at = @At("RETURN"))
    private void futureold$firstType(GuiScreen parent, CallbackInfo ci) {
        if (WorldTypes26.first() != null) {
            field_146331_K = WorldTypes26.first().getWorldTypeID();
        }
    }

    @Inject(method = "initGui", at = @At("HEAD"))
    private void futureold$closeMenu(CallbackInfo ci) {
        futureold$menu.close();
    }

    @Inject(method = "actionPerformed", at = @At("HEAD"), cancellable = true)
    private void futureold$openMenu(GuiButton button, CallbackInfo ci) {
        if (button.enabled && button == field_146320_D) {
            futureold$menu.open(button, height, fontRendererObj);
            ci.cancel();
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void futureold$pick(int mx, int my, int mouseButton, CallbackInfo ci) {
        if (!futureold$menu.isOpen()) {
            return;
        }
        ci.cancel();
        if (mouseButton != 0) {
            futureold$menu.close();
            return;
        }
        int id = futureold$menu.click(mx, my);
        if (id >= 0 && id != field_146331_K) {
            // as 1.7.10's cycling does on each step
            field_146331_K = id;
            field_146334_a = "";
            func_146319_h();
            func_146316_a(field_146344_y);
        }
    }

    @Inject(method = "keyTyped", at = @At("HEAD"), cancellable = true)
    private void futureold$escape(char c, int key, CallbackInfo ci) {
        if (futureold$menu.isOpen() && key == 1) {
            futureold$menu.close();
            ci.cancel();
        }
    }

    @Inject(method = "drawScreen", at = @At("RETURN"))
    private void futureold$drawMenu(int mx, int my, float partialTicks, CallbackInfo ci) {
        if (!field_146320_D.visible) {
            futureold$menu.close();
        }
        futureold$menu.draw(mc, mx, my, field_146331_K);
    }
}
