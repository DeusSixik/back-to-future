package com.futureold.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

/**
 * 26.3's SulfurCubeModel and SmallSulfurCubeModel: one cube each, of the outer layer (an adult's 18 pixels a side on a
 * 128 texture, a small one's 10 on a 64 one) and of the inner one (16 at 0, 36; 8 at 0, 20). The renderer draws
 * both (client/RenderSulfurCube).
 */
public class ModelSulfurCube extends ModelBase {

    private final ModelRenderer outer;
    private final ModelRenderer inner;
    private final ModelRenderer outerSmall;
    private final ModelRenderer innerSmall;

    public ModelSulfurCube() {
        this.outer = new ModelRenderer(this, 0, 0).setTextureSize(128, 128);
        this.outer.addBox(-9.0F, -9.0F, -9.0F, 18, 18, 18);
        this.inner = new ModelRenderer(this, 0, 36).setTextureSize(128, 128);
        this.inner.addBox(-8.0F, -8.0F, -8.0F, 16, 16, 16);
        this.outerSmall = new ModelRenderer(this, 0, 0).setTextureSize(64, 64);
        this.outerSmall.addBox(-5.0F, -5.0F, -5.0F, 10, 10, 10);
        this.innerSmall = new ModelRenderer(this, 0, 20).setTextureSize(64, 64);
        this.innerSmall.addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8);
    }

    /**
     * Nothing: the renderer draws the layers itself (client/RenderSulfurCube), its red overlay too; 1.7.10 calls this
     * only for its own red pass, untextured, which would leave spots on the see-through cube.
     */
    @Override
    public void render(Entity entity, float limbSwing, float limbAmount, float age, float headYaw, float headPitch,
        float scale) {}

    public void renderOuter(boolean baby, float scale) {
        (baby ? this.outerSmall : this.outer).render(scale);
    }

    public void renderInner(boolean baby, float scale) {
        (baby ? this.innerSmall : this.inner).render(scale);
    }
}
