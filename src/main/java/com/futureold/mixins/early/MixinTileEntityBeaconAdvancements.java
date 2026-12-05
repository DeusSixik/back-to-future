package com.futureold.mixins.early;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.util.AxisAlignedBB;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.advancement.Triggers;

/**
 * construct_beacon (advancement/): a beacon that comes on gives its levels to the players about it (26.3's
 * BeaconBlockEntity.tick: 10 around, 5 up and down of its column's first 4 below).
 */
@Mixin(TileEntityBeacon.class)
public abstract class MixinTileEntityBeaconAdvancements {

    @Unique
    private int futureold$levelsBefore;

    @Inject(method = "func_146003_y", at = @At("HEAD"))
    private void futureold$before(CallbackInfo ci) {
        this.futureold$levelsBefore = ((TileEntityBeacon) (Object) this).getLevels();
    }

    @Inject(method = "func_146003_y", at = @At("TAIL"))
    private void futureold$after(CallbackInfo ci) {
        TileEntityBeacon self = (TileEntityBeacon) (Object) this;
        int levels = self.getLevels();
        if (self.getWorldObj().isRemote || this.futureold$levelsBefore > 0 || levels <= 0) {
            return;
        }
        AxisAlignedBB box = AxisAlignedBB
            .getBoundingBox(self.xCoord, self.yCoord - 4, self.zCoord, self.xCoord, self.yCoord, self.zCoord)
            .expand(10.0, 5.0, 10.0);
        for (Object o : self.getWorldObj()
            .getEntitiesWithinAABB(EntityPlayerMP.class, box)) {
            Triggers.constructBeacon((EntityPlayerMP) o, levels);
        }
    }
}
