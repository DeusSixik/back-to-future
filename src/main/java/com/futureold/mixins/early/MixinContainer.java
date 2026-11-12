package com.futureold.mixins.early;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.item.Bundles;

/**
 * 26.3's AbstractContainerMenu.tryItemClickBehaviourOverride: a bundle in the cursor or in the clicked slot takes a
 * plain click before vanilla's (item/Bundles). The click then returns what vanilla's pickup does, the slot's stack
 * before the click: the client sends it, the server checks its own against it.
 */
@Mixin(Container.class)
public abstract class MixinContainer {

    /** The dragging state (quickcraftStatus): a click while dragging only ends the drag. */
    @Shadow
    private int field_94536_g;

    @Inject(method = "slotClick", at = @At("HEAD"), cancellable = true)
    private void futureold$bundleClick(int slotId, int button, int mode, EntityPlayer player,
        CallbackInfoReturnable<ItemStack> cir) {
        Container self = (Container) (Object) this;
        if (slotId < 0 || slotId >= self.inventorySlots.size()) {
            return;
        }
        Slot slot = self.getSlot(slotId);
        if (slot == null) {
            return;
        }
        Bundles.takeClientSelection(slot, mode, player);
        ItemStack before = slot.getStack() == null ? null
            : slot.getStack()
                .copy();
        if (Bundles.slotClick(self, slotId, button, mode, player, this.field_94536_g != 0)) {
            cir.setReturnValue(before);
        }
    }
}
