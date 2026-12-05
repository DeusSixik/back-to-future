package com.futureold.mixins.early;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.advancement.Triggers;

/** filled_bucket (advancement/): a bucket of water or lava filled. */
@Mixin(ItemBucket.class)
public abstract class MixinItemBucketAdvancements {

    @Inject(method = "func_150910_a", at = @At("HEAD"))
    private void futureold$filled(ItemStack empty, EntityPlayer player, Item filled,
        CallbackInfoReturnable<ItemStack> cir) {
        if (!player.worldObj.isRemote) {
            Triggers.filledBucket(player, new ItemStack(filled));
        }
    }
}
