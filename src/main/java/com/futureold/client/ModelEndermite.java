package com.futureold.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import com.futureold.client.anim.ModelPart;

/** 26.3's EndermiteModel: four segments, head to tail, that sway side to side and turn a little. */
public class ModelEndermite extends ModelBase {

    private static final int[][] BODY_SIZES = { { 4, 3, 2 }, { 6, 4, 5 }, { 3, 3, 1 }, { 1, 2, 1 } };
    private static final int[][] BODY_TEXS = { { 0, 0 }, { 0, 5 }, { 0, 14 }, { 0, 18 } };

    private final ModelPart root;
    private final ModelPart[] bodyParts = new ModelPart[4];

    public ModelEndermite() {
        this.textureWidth = 64;
        this.textureHeight = 32;
        this.root = new ModelPart(this);
        // EndermiteModel.createBodyLayer
        float placement = -3.5F;
        for (int i = 0; i < 4; i++) {
            this.bodyParts[i] = this.root.child(
                "segment" + i,
                new ModelPart(this)
                    .box(
                        BODY_TEXS[i][0],
                        BODY_TEXS[i][1],
                        BODY_SIZES[i][0] * -0.5F,
                        0.0F,
                        BODY_SIZES[i][2] * -0.5F,
                        BODY_SIZES[i][0],
                        BODY_SIZES[i][1],
                        BODY_SIZES[i][2])
                    .pose(0.0F, 24 - BODY_SIZES[i][1], placement));
            if (i < 3) {
                placement += (BODY_SIZES[i][2] + BODY_SIZES[i + 1][2]) * 0.5F;
            }
        }
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.root.resetPoseAll();
        // setupAnim
        for (int i = 0; i < this.bodyParts.length; i++) {
            this.bodyParts[i].yRot = MathHelper.cos(ageInTicks * 0.9F + i * 0.15F * (float) Math.PI) * (float) Math.PI
                * 0.01F
                * (1 + Math.abs(i - 2));
            this.bodyParts[i].x = MathHelper.sin(ageInTicks * 0.9F + i * 0.15F * (float) Math.PI) * (float) Math.PI
                * 0.1F
                * Math.abs(i - 2);
        }
        this.root.render(scale);
    }
}
