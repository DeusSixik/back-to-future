package com.futureold.client;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import com.futureold.FutureOld;
import com.futureold.entity.EntityFrog;

/** 26.3's FrogRenderer: its variant's texture (frog_temperate, frog_warm, frog_cold), shadow 0.3. */
public class RenderFrog extends RenderLiving {

    private static final ResourceLocation[] TEXTURES = new ResourceLocation[EntityFrog.VARIANTS.length];

    static {
        for (int i = 0; i < TEXTURES.length; i++) {
            TEXTURES[i] = new ResourceLocation(
                FutureOld.MOD_ID,
                "textures/entity/frog/frog_" + EntityFrog.VARIANTS[i] + ".png");
        }
    }

    public RenderFrog() {
        super(new ModelFrog(), 0.3F);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURES[((EntityFrog) entity).getVariant()];
    }
}
