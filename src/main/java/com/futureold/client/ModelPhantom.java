package com.futureold.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import com.futureold.client.anim.ModelPart;
import com.futureold.entity.EntityPhantom;

/** 26.3's PhantomModel: a body, a head, two-part wings that flap and a two-part tail that sways with them. */
public class ModelPhantom extends ModelBase {

    private final ModelPart root;
    private final ModelPart leftWingBase;
    private final ModelPart leftWingTip;
    private final ModelPart rightWingBase;
    private final ModelPart rightWingTip;
    private final ModelPart tailBase;
    private final ModelPart tailTip;

    public ModelPhantom() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.root = new ModelPart(this);
        // PhantomModel.createBodyLayer
        ModelPart body = this.root.child(
            "body",
            new ModelPart(this).box(0, 8, -3.0F, -2.0F, -8.0F, 5, 3, 9)
                .pose(0.0F, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F));
        this.tailBase = body.child(
            "tail_base",
            new ModelPart(this).box(3, 20, -2.0F, 0.0F, 0.0F, 3, 2, 6)
                .pose(0.0F, -2.0F, 1.0F));
        this.tailTip = this.tailBase.child(
            "tail_tip",
            new ModelPart(this).box(4, 29, -1.0F, 0.0F, 0.0F, 1, 1, 6)
                .pose(0.0F, 0.5F, 6.0F));
        this.leftWingBase = body.child(
            "left_wing_base",
            new ModelPart(this).box(23, 12, 0.0F, 0.0F, 0.0F, 6, 2, 9)
                .pose(2.0F, -2.0F, -8.0F, 0.0F, 0.0F, 0.1F));
        this.leftWingTip = this.leftWingBase.child(
            "left_wing_tip",
            new ModelPart(this).box(16, 24, 0.0F, 0.0F, 0.0F, 13, 1, 9)
                .pose(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1F));
        this.rightWingBase = body.child(
            "right_wing_base",
            new ModelPart(this).boxMirrored(23, 12, -6.0F, 0.0F, 0.0F, 6, 2, 9)
                .pose(-3.0F, -2.0F, -8.0F, 0.0F, 0.0F, -0.1F));
        this.rightWingTip = this.rightWingBase.child(
            "right_wing_tip",
            new ModelPart(this).boxMirrored(16, 24, -13.0F, 0.0F, 0.0F, 13, 1, 9)
                .pose(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1F));
        body.child(
            "head",
            new ModelPart(this).box(0, 0, -4.0F, -2.0F, -5.0F, 7, 3, 5)
                .pose(0.0F, 1.0F, -7.0F, 0.2F, 0.0F, 0.0F));
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.root.resetPoseAll();
        // setupAnim: flapTime = getUniqueFlapTickOffset + ageInTicks
        float flapTime = ((EntityPhantom) entity).getUniqueFlapTickOffset() + ageInTicks;
        float rad = (float) Math.PI / 180.0F;
        float anim = flapTime * EntityPhantom.FLAP_DEGREES_PER_TICK * rad;
        this.leftWingBase.zRot = MathHelper.cos(anim) * 16.0F * rad;
        this.leftWingTip.zRot = MathHelper.cos(anim) * 16.0F * rad;
        this.rightWingBase.zRot = -this.leftWingBase.zRot;
        this.rightWingTip.zRot = -this.leftWingTip.zRot;
        this.tailBase.xRot = -(5.0F + MathHelper.cos(anim * 2.0F) * 5.0F) * rad;
        this.tailTip.xRot = -(5.0F + MathHelper.cos(anim * 2.0F) * 5.0F) * rad;
        this.root.render(scale);
    }
}
