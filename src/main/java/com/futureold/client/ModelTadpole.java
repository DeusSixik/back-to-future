package com.futureold.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import com.futureold.client.anim.ModelPart;

/** 26.3's TadpoleModel: a body and a flat tail that wags (half again as much out of water). */
public class ModelTadpole extends ModelBase {

    private final ModelPart root;
    private final ModelPart tail;

    public ModelTadpole() {
        this.textureWidth = 16;
        this.textureHeight = 16;
        this.root = new ModelPart(this);
        // TadpoleModel.createBodyLayer
        this.root.child(
            "body",
            new ModelPart(this).box(0, 0, -1.5F, -1.0F, 0.0F, 3, 2, 3)
                .pose(0.0F, 22.0F, -3.0F));
        this.tail = this.root.child(
            "tail",
            new ModelPart(this).box(0, 0, 0.0F, -1.0F, 0.0F, 0, 2, 7)
                .pose(0.0F, 22.0F, 0.0F));
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.root.resetPoseAll();
        float amplitudeMultiplier = entity.isInWater() ? 1.0F : 1.5F;
        this.tail.yRot = -amplitudeMultiplier * 0.25F * MathHelper.sin(0.3F * ageInTicks);
        this.root.render(scale);
    }
}
