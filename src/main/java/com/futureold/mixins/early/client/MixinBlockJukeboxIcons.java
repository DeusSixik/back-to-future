package com.futureold.mixins.early.client;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockJukebox;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.FutureOld;

/** The jukebox's bottom as 26.4's (jukebox_bottom; 1.7.10 gives its bottom the side). */
@Mixin(BlockJukebox.class)
public abstract class MixinBlockJukeboxIcons extends BlockContainer {

    @Unique
    private IIcon futureold$bottom;

    protected MixinBlockJukeboxIcons(Material material) {
        super(material);
    }

    @Inject(method = "registerBlockIcons", at = @At("RETURN"))
    private void futureold$registerBottom(IIconRegister register, CallbackInfo ci) {
        this.futureold$bottom = register.registerIcon(FutureOld.MOD_ID + ":jukebox_bottom");
    }

    @Inject(method = "getIcon", at = @At("HEAD"), cancellable = true)
    private void futureold$bottom(int side, int meta, CallbackInfoReturnable<IIcon> cir) {
        if (side == 0) {
            cir.setReturnValue(this.futureold$bottom);
        }
    }
}
