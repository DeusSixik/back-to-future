package com.futureold.client;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;

import com.futureold.FutureOld;
import com.futureold.entity.EntityRavager;

/** 26.3's RavagerRenderer: ModelRavager with its state of the frame, a shadow of 1.1. */
public class RenderRavager extends RenderLiving {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        FutureOld.MOD_ID,
        "textures/entity/illager/ravager.png");

    private final ModelRavager model;

    public RenderRavager() {
        super(new ModelRavager(), 1.1F);
        this.model = (ModelRavager) this.mainModel;
    }

    @Override
    public void doRender(EntityLiving e, double x, double y, double z, float yaw, float partial) {
        if (e instanceof EntityRavager) {
            this.model.setState((EntityRavager) e, partial);
        }
        super.doRender(e, x, y, z, yaw, partial);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity e) {
        return TEXTURE;
    }
}
