package com.futureold.mixins.early.client;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.client.BundleClient;

/** A bundle's fullness bar in its color (1.7.10's durability bar goes green to red), client/BundleClient. */
@Mixin(RenderItem.class)
public abstract class MixinRenderItem {

    @Inject(
        method = "renderItemOverlayIntoGUI(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/item/ItemStack;IILjava/lang/String;)V",
        at = @At("TAIL"))
    private void futureold$bundleBar(FontRenderer font, TextureManager textures, ItemStack stack, int x, int y,
        String text, CallbackInfo ci) {
        BundleClient.drawBar(stack, x, y);
    }
}
