package com.futureold.mixins.early;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.advancement.Triggers;

/** fishing_rod_hooked (advancement/): the rod reeled in, what the hook pulled and what it caught. */
@Mixin(EntityFishHook.class)
public abstract class MixinEntityFishHookAdvancements {

    @Unique
    private final List<ItemStack> futureold$caught = new ArrayList<>();

    @Unique
    private ItemStack futureold$rod;

    @Inject(method = "func_146034_e", at = @At("HEAD"))
    private void futureold$before(CallbackInfoReturnable<Integer> cir) {
        EntityFishHook self = (EntityFishHook) (Object) this;
        this.futureold$caught.clear();
        ItemStack rod = self.field_146042_b == null ? null : self.field_146042_b.getCurrentEquippedItem();
        this.futureold$rod = rod == null ? null : rod.copy();
    }

    @Redirect(
        method = "func_146034_e",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z"))
    private boolean futureold$spawn(World world, Entity e) {
        if (e instanceof EntityItem) {
            this.futureold$caught.add(((EntityItem) e).getEntityItem());
        }
        return world.spawnEntityInWorld(e);
    }

    @Inject(method = "func_146034_e", at = @At("RETURN"))
    private void futureold$after(CallbackInfoReturnable<Integer> cir) {
        EntityFishHook self = (EntityFishHook) (Object) this;
        if (self.field_146042_b != null && !self.worldObj.isRemote
            && (self.field_146043_c != null || !this.futureold$caught.isEmpty())) {
            Triggers.fishingRodHooked(self.field_146042_b, this.futureold$rod, self.field_146043_c, this.futureold$caught);
        }
        this.futureold$caught.clear();
    }
}
