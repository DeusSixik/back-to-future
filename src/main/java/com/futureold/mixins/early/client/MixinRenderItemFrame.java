package com.futureold.mixins.early.client;

import net.minecraft.client.renderer.tileentity.RenderItemFrame;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.client.CompassNeedles;

/**
 * A compass in a frame points from the frame (26.3's ItemFrame as the needle's ItemOwner): the frame is known to
 * client/CompassNeedles while its item is drawn. 1.7.10 turns its own compass's animated sprite to the frame here; it
 * asks the compass for that sprite, which for a lodestone compass is now a still one (MixinItemCompassIcons), so it is
 * given 1.7.10's sprite as before.
 */
@Mixin(RenderItemFrame.class)
public abstract class MixinRenderItemFrame {

    @Inject(method = "func_82402_b", at = @At("HEAD"))
    private void futureold$owner(EntityItemFrame frame, CallbackInfo ci) {
        CompassNeedles.frame = frame;
    }

    @Inject(method = "func_82402_b", at = @At("RETURN"))
    private void futureold$ownerDone(EntityItemFrame frame, CallbackInfo ci) {
        CompassNeedles.frame = null;
    }

    @Redirect(
        method = "func_82402_b",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/item/Item;getIconIndex(Lnet/minecraft/item/ItemStack;)Lnet/minecraft/util/IIcon;"))
    private IIcon futureold$vanillaSprite(Item item, ItemStack stack) {
        return item.getIconFromDamage(stack.getItemDamage());
    }
}
