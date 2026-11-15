package com.futureold.mixins.late;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** NEI's spawner item renderer (codechicken.nei.SpawnerRenderer): the plain spawner (damage 0) is the cage alone. */
@Mixin(targets = "codechicken.nei.SpawnerRenderer")
public abstract class MixinNEISpawnerRenderer {

    @Inject(method = "renderInventoryItem", at = @At("HEAD"), cancellable = true, remap = false)
    private void futureold$empty(RenderBlocks render, ItemStack stack, CallbackInfo ci) {
        if (stack.getItemDamage() == 0) {
            Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(TextureMap.locationBlocksTexture);
            render.renderBlockAsItem(Blocks.mob_spawner, 0, 1.0F);
            ci.cancel();
        }
    }
}
