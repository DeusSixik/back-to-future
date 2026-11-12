package com.futureold.client;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import com.futureold.FutureOld;
import com.futureold.entity.EntityHoglin;

/**
 * 26.3's AbstractHoglinRenderer with HoglinRenderer and ZoglinRenderer: the adult or the baby model (shadow 0.7,
 * halved for a baby), the hoglin's or the zoglin's texture (textures/entity/hoglin); a hoglin turning into a zoglin
 * shakes (LivingEntityRenderer.setupRotations' isShaking: its body turned by cos(age * 3.25) * 0.4 pi, degrees as 26.3
 * adds them).
 */
public class RenderHoglin extends RenderLiving {

    private final ResourceLocation adultTexture;
    private final ResourceLocation babyTexture;
    private final ModelHoglin adult = new ModelHoglin(false);
    private final ModelHoglin baby = new ModelHoglin(true);

    public RenderHoglin(String name) {
        super(new ModelHoglin(false), 0.7F);
        this.adultTexture = new ResourceLocation(FutureOld.MOD_ID, "textures/entity/hoglin/" + name + ".png");
        this.babyTexture = new ResourceLocation(FutureOld.MOD_ID, "textures/entity/hoglin/" + name + "_baby.png");
    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partial) {
        this.mainModel = entity.isChild() ? this.baby : this.adult;
        this.shadowSize = entity.isChild() ? 0.35F : 0.7F;
        super.doRender(entity, x, y, z, yaw, partial);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return ((EntityLivingBase) entity).isChild() ? this.babyTexture : this.adultTexture;
    }

    @Override
    protected void rotateCorpse(EntityLivingBase entity, float ageInTicks, float bodyYaw, float partial) {
        if (entity instanceof EntityHoglin && ((EntityHoglin) entity).isConverting()) {
            bodyYaw += (float) (Math.cos(MathHelper.floor_float(ageInTicks) * 3.25F) * Math.PI * 0.4F);
        }
        super.rotateCorpse(entity, ageInTicks, bodyYaw, partial);
    }
}
