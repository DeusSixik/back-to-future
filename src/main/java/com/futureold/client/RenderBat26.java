package com.futureold.client;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import com.futureold.FutureOld;

/**
 * 26.3's BatRenderer for 1.7.10's bat: BatModel (client/ModelBat26) at its own size, its texture (entity/bat/bat),
 * shadow 0.25; no scaling, bobbing or hanging offset of 1.7.10's RenderBat (the resting pose is the model's).
 */
public class RenderBat26 extends RenderLiving {

    private static final ResourceLocation TEXTURE = new ResourceLocation(FutureOld.MOD_ID,
        "textures/entity/bat/bat.png");

    public RenderBat26() {
        super(new ModelBat26(), 0.25F);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }
}
