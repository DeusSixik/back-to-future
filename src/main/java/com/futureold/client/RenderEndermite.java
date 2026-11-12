package com.futureold.client;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import com.futureold.FutureOld;

/** 26.3's EndermiteRenderer: its texture, shadow 0.3, a dead one rolls over by 180 degrees. */
public class RenderEndermite extends RenderLiving {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        FutureOld.MOD_ID,
        "textures/entity/endermite/endermite.png");

    public RenderEndermite() {
        super(new ModelEndermite(), 0.3F);
    }

    /** getFlipDegrees. */
    @Override
    protected float getDeathMaxRotation(EntityLivingBase entity) {
        return 180.0F;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }
}
