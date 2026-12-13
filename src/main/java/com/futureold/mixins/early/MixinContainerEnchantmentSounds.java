package com.futureold.mixins.early;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ContainerEnchantment;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.FutureOld;

/** EnchantmentMenu.clickMenuButton: the table's sound once an item is enchanted (1.7.10 has none). */
@Mixin(ContainerEnchantment.class)
public abstract class MixinContainerEnchantmentSounds {

    @Shadow
    private World worldPointer;
    @Shadow
    private int posX;
    @Shadow
    private int posY;
    @Shadow
    private int posZ;

    @Inject(
        method = "enchantItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/inventory/ContainerEnchantment;onCraftMatrixChanged(Lnet/minecraft/inventory/IInventory;)V"))
    private void futureold$enchanted(EntityPlayer player, int id, CallbackInfoReturnable<Boolean> cir) {
        this.worldPointer.playSoundEffect(
            this.posX + 0.5D,
            this.posY + 0.5D,
            this.posZ + 0.5D,
            FutureOld.MOD_ID + ":block.enchantment_table.use",
            1.0F,
            this.worldPointer.rand.nextFloat() * 0.1F + 0.9F);
    }
}
