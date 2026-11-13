package com.futureold.client;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import com.futureold.FutureOld;
import com.futureold.entity.EntityArmadillo;

/**
 * 26.3's ArmadilloRenderer: the adult or the baby model (AgeableMobRenderer), armadillo.png or armadillo_baby.png;
 * shadow 0.4, times the baby's age scale of 0.6 (MobRenderer.getShadowRadius).
 */
public class RenderArmadillo extends RenderLiving {

    private static final ResourceLocation ARMADILLO_LOCATION = new ResourceLocation(
        FutureOld.MOD_ID,
        "textures/entity/armadillo/armadillo.png");
    private static final ResourceLocation ARMADILLO_BABY_LOCATION = new ResourceLocation(
        FutureOld.MOD_ID,
        "textures/entity/armadillo/armadillo_baby.png");

    private final ModelArmadillo adult = new ModelArmadillo(false);
    private final ModelArmadillo baby = new ModelArmadillo(true);

    public RenderArmadillo() {
        super(new ModelArmadillo(false), 0.4F);
    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partial) {
        this.mainModel = entity.isChild() ? this.baby : this.adult;
        this.shadowSize = entity.isChild() ? 0.4F * EntityArmadillo.BABY_SCALE : 0.4F;
        super.doRender(entity, x, y, z, yaw, partial);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return ((EntityLivingBase) entity).isChild() ? ARMADILLO_BABY_LOCATION : ARMADILLO_LOCATION;
    }
}
