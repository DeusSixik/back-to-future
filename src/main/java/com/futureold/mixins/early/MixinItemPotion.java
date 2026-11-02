package com.futureold.mixins.early;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.FutureOld;
import com.futureold.entity.Potions;

/** SplashPotionItem.use: its throw sound, thrown as 26.3 throws it (Potions.shoot). */
@Mixin(ItemPotion.class)
public abstract class MixinItemPotion {

    @Inject(method = "onItemRightClick", at = @At("HEAD"), cancellable = true)
    private void futureold$throw(ItemStack stack, World world, EntityPlayer player,
        CallbackInfoReturnable<ItemStack> cir) {
        if ((Object) this != net.minecraft.init.Items.potionitem || !ItemPotion.isSplash(stack.getItemDamage())) {
            return;
        }
        world.playSoundAtEntity(
            player,
            FutureOld.MOD_ID + ":entity.splash_potion.throw",
            0.5F,
            0.4F / (world.rand.nextFloat() * 0.4F + 0.8F));
        if (!world.isRemote) {
            EntityPotion potion = new EntityPotion(world, player, stack.copy());
            Potions.shoot(potion, player);
            world.spawnEntityInWorld(potion);
        }
        if (!player.capabilities.isCreativeMode) {
            stack.stackSize--;
        }
        cir.setReturnValue(stack);
    }
}
