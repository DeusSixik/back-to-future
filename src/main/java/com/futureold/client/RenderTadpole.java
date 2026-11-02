package com.futureold.client;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import com.futureold.FutureOld;

/** 26.3's TadpoleRenderer: its texture, shadow 0.14. */
public class RenderTadpole extends RenderLiving {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        FutureOld.MOD_ID,
        "textures/entity/tadpole/tadpole.png");

    public RenderTadpole() {
        super(new ModelTadpole(), 0.14F);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }
}
