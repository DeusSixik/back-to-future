package com.futureold.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.ForgeHooksClient;

import org.lwjgl.opengl.GL11;

import com.futureold.FutureOld;
import com.futureold.entity.EntityArmorStand;

/**
 * The armor stand: 26.3's ArmorStandModel (head, body, legs, the sticks and the base plate; no arms, as by default),
 * the armor on it as on a player (its head one pixel lower, as 26.3's ArmorStandArmorModel), the held item, and the
 * shake when hit.
 */
final class RenderArmorStand extends RendererLivingEntity {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        FutureOld.MOD_ID,
        "textures/entity/armorstand.png");

    /** 26.3's ArmorStandModel, from its createBodyLayer (64 x 64). */
    static final class Model extends ModelBase {

        final ModelRenderer head;
        final ModelRenderer body;
        final ModelRenderer rightLeg;
        final ModelRenderer leftLeg;
        final ModelRenderer rightStick;
        final ModelRenderer leftStick;
        final ModelRenderer shoulderStick;
        final ModelRenderer basePlate;

        Model() {
            this.textureWidth = 64;
            this.textureHeight = 64;
            this.head = part(0, 0, -1, -7, -1, 2, 7, 2, 0, 1, 0);
            this.body = part(0, 26, -6, 0, -1.5F, 12, 3, 3, 0, 0, 0);
            this.rightLeg = part(8, 0, -1, 0, -1, 2, 11, 2, -1.9F, 12, 0);
            this.leftLeg = part(40, 16, -1, 0, -1, 2, 11, 2, 1.9F, 12, 0);
            this.leftLeg.mirror = true;
            this.rightStick = part(16, 0, -3, 3, -1, 2, 7, 2, 0, 0, 0);
            this.leftStick = part(48, 16, 1, 3, -1, 2, 7, 2, 0, 0, 0);
            this.shoulderStick = part(0, 48, -4, 10, -1, 8, 2, 2, 0, 0, 0);
            this.basePlate = part(0, 32, -6, 11, -6, 12, 1, 12, 0, 12, 0);
        }

        private ModelRenderer part(int u, int v, float x, float y, float z, int w, int h, int d, float px, float py,
            float pz) {
            ModelRenderer r = new ModelRenderer(this, u, v);
            r.addBox(x, y, z, w, h, d);
            r.setRotationPoint(px, py, pz);
            return r;
        }

        @Override
        public void render(Entity e, float f0, float f1, float f2, float f3, float f4, float scale) {
            // 26.3's defaults: legs a degree apart
            this.leftLeg.rotateAngleX = -1.0F * (float) Math.PI / 180;
            this.leftLeg.rotateAngleZ = -1.0F * (float) Math.PI / 180;
            this.rightLeg.rotateAngleX = 1.0F * (float) Math.PI / 180;
            this.rightLeg.rotateAngleZ = 1.0F * (float) Math.PI / 180;
            // 26.3: the base plate keeps its own turn, against the stand's
            if (e instanceof EntityLivingBase) {
                this.basePlate.rotateAngleY = -((EntityLivingBase) e).renderYawOffset * (float) Math.PI / 180;
            }
            for (ModelRenderer r : new ModelRenderer[] { this.head, this.body, this.rightLeg, this.leftLeg,
                this.rightStick, this.leftStick, this.shoulderStick, this.basePlate }) {
                r.render(scale);
            }
        }
    }

    /** Armor on the stand: a still biped, its head a pixel lower. */
    private static final class Armor extends ModelBiped {

        Armor(float grow) {
            super(grow);
        }

        @Override
        public void setRotationAngles(float f0, float f1, float f2, float f3, float f4, float scale, Entity e) {
            for (ModelRenderer r : new ModelRenderer[] { this.bipedHead, this.bipedHeadwear, this.bipedBody,
                this.bipedRightArm, this.bipedLeftArm, this.bipedRightLeg, this.bipedLeftLeg }) {
                r.rotateAngleX = 0;
                r.rotateAngleY = 0;
                r.rotateAngleZ = 0;
            }
            this.bipedHead.rotationPointY = 1.0F;
            this.bipedHeadwear.rotationPointY = 1.0F;
            this.bipedLeftLeg.rotateAngleX = this.bipedLeftLeg.rotateAngleZ = -1.0F * (float) Math.PI / 180;
            this.bipedRightLeg.rotateAngleX = this.bipedRightLeg.rotateAngleZ = 1.0F * (float) Math.PI / 180;
        }
    }

    private final Armor chest = new Armor(1.0F);
    private final Armor legs = new Armor(0.5F);

    RenderArmorStand() {
        super(new Model(), 0.0F);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity e) {
        return TEXTURE;
    }

    @Override
    protected void rotateCorpse(EntityLivingBase e, float age, float yaw, float partial) {
        GL11.glRotatef(180.0F - yaw, 0.0F, 1.0F, 0.0F);
        // 26.3's shake after a hit
        float t = e.worldObj.getTotalWorldTime() - ((EntityArmorStand) e).lastHit + partial;
        if (t < 5.0F) {
            GL11.glRotatef(MathHelper.sin(t / 1.5F * (float) Math.PI) * 3.0F, 0.0F, 1.0F, 0.0F);
        }
    }

    @Override
    protected boolean func_110813_b(EntityLivingBase e) {
        return false;
    }

    /** The armor passes, as RenderBiped's. */
    @Override
    protected int shouldRenderPass(EntityLivingBase e, int pass, float partial) {
        ItemStack stack = e.getEquipmentInSlot(4 - pass);
        if (stack == null || !(stack.getItem() instanceof ItemArmor)) {
            return -1;
        }
        ItemArmor armor = (ItemArmor) stack.getItem();
        bindTexture(RenderBiped.getArmorResource(e, stack, pass, null));
        ModelBiped model = pass == 2 ? this.legs : this.chest;
        model.bipedHead.showModel = pass == 0;
        model.bipedHeadwear.showModel = pass == 0;
        model.bipedBody.showModel = pass == 1 || pass == 2;
        model.bipedRightArm.showModel = pass == 1;
        model.bipedLeftArm.showModel = pass == 1;
        model.bipedRightLeg.showModel = pass == 2 || pass == 3;
        model.bipedLeftLeg.showModel = pass == 2 || pass == 3;
        model = ForgeHooksClient.getArmorModel(e, stack, pass, model);
        setRenderPassModel(model);
        model.onGround = this.mainModel.onGround;
        model.isRiding = this.mainModel.isRiding;
        model.isChild = this.mainModel.isChild;
        int color = armor.getColor(stack);
        if (color != -1) {
            GL11.glColor3f((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F);
            return stack.isItemEnchanted() ? 31 : 16;
        }
        GL11.glColor3f(1.0F, 1.0F, 1.0F);
        return stack.isItemEnchanted() ? 15 : 1;
    }

    @Override
    protected void func_82408_c(EntityLivingBase e, int pass, float partial) {
        ItemStack stack = e.getEquipmentInSlot(4 - pass);
        if (stack != null && stack.getItem() instanceof ItemArmor) {
            bindTexture(RenderBiped.getArmorResource(e, stack, pass, "overlay"));
            GL11.glColor3f(1.0F, 1.0F, 1.0F);
        }
    }

    /** The held item, at the right shoulder. */
    @Override
    protected void renderEquippedItems(EntityLivingBase e, float partial) {
        ItemStack held = e.getHeldItem();
        if (held == null) {
            return;
        }
        GL11.glPushMatrix();
        GL11.glTranslatef(-5.0F / 16, 2.0F / 16, 0.0F);
        GL11.glTranslatef(-0.0625F, 0.4375F, 0.0625F);
        GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
        float s = 0.375F;
        GL11.glScalef(s, s, s);
        GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
        GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
        this.renderManager.itemRenderer.renderItem(e, held, 0);
        GL11.glPopMatrix();
    }

}
