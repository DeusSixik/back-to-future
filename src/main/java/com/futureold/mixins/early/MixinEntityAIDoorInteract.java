package com.futureold.mixins.early;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIDoorInteract;
import net.minecraft.entity.ai.EntityAIOpenDoor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.entity.Monsters;

/**
 * Vanilla's door goals (1.7.10's know only the oak door) with the mod's doors: villagers open those mobs open (26.3's
 * InteractWithDoor: mob_interactable_doors, wooden and copper - Monsters.isMobDoor), zombies break wooden ones
 * (DoorInteractGoal: DoorBlock.isWoodenDoor).
 */
@Mixin(EntityAIDoorInteract.class)
public abstract class MixinEntityAIDoorInteract {

    @Shadow
    protected EntityLiving theEntity;

    @Inject(method = "func_151503_a", at = @At("HEAD"), cancellable = true)
    private void futureold$modDoors(int x, int y, int z, CallbackInfoReturnable<BlockDoor> cir) {
        Block b = this.theEntity.worldObj.getBlock(x, y, z);
        boolean opens = (Object) this instanceof EntityAIOpenDoor;
        if (opens ? Monsters.isMobDoor(this.theEntity.worldObj, x, y, z)
            : Monsters.isWoodenDoor(this.theEntity.worldObj, x, y, z)) {
            cir.setReturnValue((BlockDoor) b);
        }
    }
}
