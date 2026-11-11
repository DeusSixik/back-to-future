package com.futureold.mixins.early.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderWolf;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityWolf;

import org.spongepowered.asm.mixin.Mixin;

import com.futureold.client.WolfArmorRender;

/** The wolf's armor drawn over it, posed as it was just drawn (client/WolfArmorRender). */
@Mixin(RenderWolf.class)
public abstract class MixinRenderWolf extends RenderLiving {

    private MixinRenderWolf(ModelBase model, float shadow) {
        super(model, shadow);
    }

    @Override
    protected void renderModel(EntityLivingBase e, float a, float b, float c, float d, float f, float g) {
        super.renderModel(e, a, b, c, d, f, g);
        if (e instanceof EntityWolf) {
            WolfArmorRender.render((EntityWolf) e, this.mainModel, g);
        }
    }
}
