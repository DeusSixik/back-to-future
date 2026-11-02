package com.futureold.mixins.early;

import net.minecraft.init.Items;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityBrewingStand;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.item.ModItems;

/**
 * 26.3's brewing of dragon's breath (its recipe/brewing/*_dragon_breath): a splash potion becomes the lingering potion
 * of its potion; the breath's bottle (craftRemainder) is left in the stand, or dropped when more breath is left. The
 * lingering potion is a vanilla potion to the stand, so the other ingredients brew it as vanilla's.
 */
@Mixin(TileEntityBrewingStand.class)
public abstract class MixinTileEntityBrewingStand {

    @Shadow
    private ItemStack[] brewingItemStacks;

    private boolean futureold$breath() {
        return ModItems.is(this.brewingItemStacks[3], "dragon_breath");
    }

    /** A splash potion (vanilla's) in a slot. */
    private boolean futureold$splash(int slot) {
        ItemStack s = this.brewingItemStacks[slot];
        return s != null && s.getItem() == Items.potionitem && ItemPotion.isSplash(s.getItemDamage());
    }

    @Inject(method = "canBrew", at = @At("RETURN"), cancellable = true)
    private void futureold$canBrew(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && futureold$breath()) {
            for (int i = 0; i < 3; i++) {
                if (futureold$splash(i)) {
                    cir.setReturnValue(true);
                    return;
                }
            }
        }
    }

    @Inject(method = "brewPotions", at = @At("HEAD"), cancellable = true)
    private void futureold$brew(CallbackInfo ci) {
        if (!futureold$breath()) {
            return;
        }
        ci.cancel();
        if (net.minecraftforge.event.ForgeEventFactory.onPotionAttemptBreaw(this.brewingItemStacks)) {
            return;
        }
        boolean any = false;
        for (int i = 0; i < 3; i++) {
            if (futureold$splash(i)) {
                ItemStack lingering = ModItems.stack("lingering_potion", 1);
                lingering.setItemDamage(this.brewingItemStacks[i].getItemDamage());
                if (this.brewingItemStacks[i].hasTagCompound()) {
                    lingering.setTagCompound(
                        (net.minecraft.nbt.NBTTagCompound) this.brewingItemStacks[i].getTagCompound()
                            .copy());
                }
                this.brewingItemStacks[i] = lingering;
                any = true;
            }
        }
        if (!any) {
            return;
        }
        TileEntityBrewingStand self = (TileEntityBrewingStand) (Object) this;
        ItemStack bottle = new ItemStack(Items.glass_bottle);
        if (--this.brewingItemStacks[3].stackSize <= 0) {
            this.brewingItemStacks[3] = bottle;
        } else if (self.getWorldObj() != null) {
            net.minecraft.entity.item.EntityItem drop = new net.minecraft.entity.item.EntityItem(
                self.getWorldObj(),
                self.xCoord + 0.5D,
                self.yCoord + 0.5D,
                self.zCoord + 0.5D,
                bottle);
            self.getWorldObj()
                .spawnEntityInWorld(drop);
        }
        net.minecraftforge.event.ForgeEventFactory.onPotionBrewed(this.brewingItemStacks);
    }
}
