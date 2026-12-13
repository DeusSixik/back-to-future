package com.futureold.mixins.early;

import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemEnderPearl;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.FutureOld;

/**
 * 26.3's EnderpearlItem.use: thrown in creative too (not used up there), then a cooldown of 1 s (useCooldown 1.0) in
 * which none is thrown. 1.7.10 has no item cooldowns: the end of it is kept in the player's entity data, as the
 * chorus fruit's, and is not drawn on the item.
 */
@Mixin(ItemEnderPearl.class)
public abstract class MixinItemEnderPearl {

    private static final String FUTUREOLD$COOLDOWN = FutureOld.MOD_ID + ":ender_pearl_cooldown";

    @Inject(method = "onItemRightClick", at = @At("HEAD"), cancellable = true)
    private void futureold$use(ItemStack stack, World world, EntityPlayer player,
        CallbackInfoReturnable<ItemStack> cir) {
        cir.setReturnValue(stack);
        long now = world.getTotalWorldTime();
        if (now < player.getEntityData()
            .getLong(FUTUREOLD$COOLDOWN)) {
            return;
        }
        player.getEntityData()
            .setLong(FUTUREOLD$COOLDOWN, now + 20);
        world.playSoundAtEntity(player, FutureOld.MOD_ID + ":entity.ender_pearl.throw", 0.5F, 0.4F / (world.rand.nextFloat() * 0.4F + 0.8F));
        if (!world.isRemote) {
            world.spawnEntityInWorld(new EntityEnderPearl(world, player));
        }
        if (!player.capabilities.isCreativeMode) {
            stack.stackSize--;
        }
    }
}
