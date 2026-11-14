package com.futureold.client;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;

import com.futureold.FutureOld;

/** 26.3's PolarBearRenderer: the adult or the baby model (shadow 0.9, halved for a baby), its texture. */
public class RenderPolarBear extends RenderLiving {

    private static final ResourceLocation BEAR = new ResourceLocation(
        FutureOld.MOD_ID,
        "textures/entity/bear/polarbear.png");
    private static final ResourceLocation BABY = new ResourceLocation(
        FutureOld.MOD_ID,
        "textures/entity/bear/polarbear_baby.png");

    private final ModelPolarBear adult = new ModelPolarBear(false);
    private final ModelPolarBear baby = new ModelPolarBear(true);

    public RenderPolarBear() {
        super(new ModelPolarBear(false), 0.9F);
    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partial) {
        ModelPolarBear model = entity.isChild() ? this.baby : this.adult;
        model.partialTicks = partial;
        this.mainModel = model;
        this.shadowSize = entity.isChild() ? 0.45F : 0.9F;
        super.doRender(entity, x, y, z, yaw, partial);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return ((EntityLiving) entity).isChild() ? BABY : BEAR;
    }
}
