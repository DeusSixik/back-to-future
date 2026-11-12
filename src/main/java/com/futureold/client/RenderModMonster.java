package com.futureold.client;

import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.futureold.FutureOld;
import com.futureold.entity.EntityModMonster;
import com.futureold.entity.EntityModZombie;
import com.futureold.item.ItemModArmor;
import com.futureold.item.ItemSpear;

/**
 * 26.3's renderers of the mod's zombies and skeletons (HuskRenderer, ParchedRenderer over AbstractZombieRenderer,
 * AbstractSkeletonRenderer, HumanoidMobRenderer) on 1.7.10's RenderBiped: the adult model (scaled, the husk's 1.0625)
 * or the baby's with its texture, adult armor on 1.7.10's armor layers (trims too), a baby's armor on 26.3's baby
 * armor model and textures (humanoid_baby: its material's, leather dyed under its overlay; no trims), a zombie shaking
 * while it converts, the held item where 1.7.10 puts it (a spear as 26.3's ItemInHandLayer with SpearAnimations), a
 * skeleton's hand a pixel outward (SkeletonModel.translateToHand).
 */
public class RenderModMonster extends RenderBiped {

    private final ModelHumanoid26 adult;
    private final ModelHumanoid26 baby;
    private final ModelHumanoid26 outer;
    private final ModelHumanoid26 inner;
    private final ModelHumanoid26[] babyArmor = new ModelHumanoid26[4];
    private final ResourceLocation texture;
    private final ResourceLocation babyTexture;
    private final float adultScale;
    private final boolean skeleton;

    /** A renderer of an adult model (and a baby one, or null) with their textures (paths in the mod's assets). */
    public RenderModMonster(ModelHumanoid26 adult, ModelHumanoid26 baby, ModelHumanoid26.Kind kind, String texture,
        String babyTexture, float adultScale) {
        super(adult, 0.5F);
        this.adult = adult;
        this.baby = baby;
        this.skeleton = kind == ModelHumanoid26.Kind.SKELETON;
        this.outer = new ModelHumanoid26(kind, 1.0F, 32);
        this.inner = new ModelHumanoid26(kind, 0.5F, 32);
        this.field_82423_g = this.outer;
        this.field_82425_h = this.inner;
        for (int i = 0; i < 4; i++) {
            this.babyArmor[i] = ModelHumanoid26.babyArmor(i);
        }
        this.texture = new ResourceLocation(FutureOld.MOD_ID, texture);
        this.babyTexture = babyTexture == null ? null : new ResourceLocation(FutureOld.MOD_ID, babyTexture);
        this.adultScale = adultScale;
    }

    private static boolean isBaby(Entity e) {
        return e instanceof EntityModZombie && ((EntityModZombie) e).isBaby();
    }

    @Override
    public void doRender(EntityLiving e, double x, double y, double z, float yaw, float partial) {
        boolean baby = isBaby(e) && this.baby != null;
        ModelHumanoid26 main = baby ? this.baby : this.adult;
        this.mainModel = main;
        this.modelBipedMain = main;
        if (e instanceof EntityModMonster) {
            EntityModMonster m = (EntityModMonster) e;
            main.setState(m, partial);
            this.outer.setState(m, partial);
            this.inner.setState(m, partial);
            for (ModelHumanoid26 a : this.babyArmor) {
                a.setState(m, partial);
            }
        }
        super.doRender(e, x, y, z, yaw, partial);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityLiving e) {
        return isBaby(e) && this.babyTexture != null ? this.babyTexture : this.texture;
    }

    /** The adult layer's scale (the husk's MeshTransformer.scaling(1.0625)). */
    @Override
    protected void preRenderCallback(EntityLivingBase e, float partial) {
        if (!isBaby(e) && this.adultScale != 1.0F) {
            GL11.glScalef(this.adultScale, this.adultScale, this.adultScale);
        }
    }

    /** LivingEntityRenderer.setupRotations: a zombie converting shakes (AbstractZombieRenderer.isShaking). */
    @Override
    protected void rotateCorpse(EntityLivingBase e, float age, float yaw, float partial) {
        if (e instanceof EntityModZombie && ((EntityModZombie) e).isUnderWaterConverting()) {
            yaw += (float) (Math.cos(MathHelper.floor_float(age) * 3.25F) * Math.PI * 0.4F);
        }
        super.rotateCorpse(e, age, yaw, partial);
    }

    // ------------------------------------------------------------------ armor

    /** A baby's armor: 26.3's baby armor model in humanoid_baby's texture of its material (leather dyed). */
    @Override
    protected int shouldRenderPass(EntityLiving e, int pass, float partial) {
        if (!isBaby(e)) {
            return super.shouldRenderPass(e, pass, partial);
        }
        ItemStack stack = e.func_130225_q(3 - pass);
        if (stack == null || !(stack.getItem() instanceof ItemArmor)) {
            return -1;
        }
        ItemArmor armor = (ItemArmor) stack.getItem();
        bindTexture(babyArmorTexture(armor, false));
        setRenderPassModel(this.babyArmor[pass]);
        int color = armor.getColor(stack);
        if (color != -1) {
            GL11.glColor3f((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F);
            return stack.isItemEnchanted() ? 31 : 16;
        }
        GL11.glColor3f(1.0F, 1.0F, 1.0F);
        return stack.isItemEnchanted() ? 15 : 1;
    }

    /** The dyed leather's overlay of a baby's armor. */
    @Override
    protected void func_82408_c(EntityLiving e, int pass, float partial) {
        if (!isBaby(e)) {
            super.func_82408_c(e, pass, partial);
            return;
        }
        ItemStack stack = e.func_130225_q(3 - pass);
        if (stack != null && stack.getItem() instanceof ItemArmor) {
            bindTexture(babyArmorTexture((ItemArmor) stack.getItem(), true));
            GL11.glColor3f(1.0F, 1.0F, 1.0F);
        }
    }

    /** EquipmentAssets of the armor (26.3's names), its humanoid_baby texture. */
    private static ResourceLocation babyArmorTexture(ItemArmor armor, boolean overlay) {
        String material;
        if (armor instanceof ItemModArmor) {
            material = ((ItemModArmor) armor).material();
        } else {
            switch (armor.getArmorMaterial()) {
                case CLOTH:
                    material = "leather";
                    break;
                case CHAIN:
                    material = "chainmail";
                    break;
                case GOLD:
                    material = "gold";
                    break;
                case DIAMOND:
                    material = "diamond";
                    break;
                default:
                    material = "iron";
                    break;
            }
        }
        return new ResourceLocation(
            FutureOld.MOD_ID,
            "textures/entity/equipment/humanoid_baby/" + material + (overlay ? "_overlay" : "") + ".png");
    }

    // ------------------------------------------------------------------ held items

    @Override
    protected void renderEquippedItems(EntityLiving e, float partial) {
        ItemStack held = e.getHeldItem();
        boolean spear = held != null && held.getItem() instanceof ItemSpear;
        float armX = this.modelBipedMain.bipedRightArm.rotationPointX;
        if (this.skeleton) {
            this.modelBipedMain.bipedRightArm.rotationPointX += 1.0F;
        }
        if (spear) {
            // 1.7.10's hand without the spear (its head item), then the spear as 26.3 holds it
            e.setCurrentItemOrArmor(0, null);
            try {
                super.renderEquippedItems(e, partial);
            } finally {
                e.setCurrentItemOrArmor(0, held);
            }
            renderSpear(e, held, partial);
        } else {
            super.renderEquippedItems(e, partial);
        }
        this.modelBipedMain.bipedRightArm.rotationPointX = armX;
    }

    /**
     * ItemInHandLayer.submitArmWithItem for a spear: from the hand (translateToHand), turned to the item's space,
     * offset (a baby's less), the stab (thirdPersonAttackItem) and the charge (thirdPersonUseItem), the display.
     */
    private void renderSpear(EntityLiving e, ItemStack stack, float partial) {
        ItemSpear spear = (ItemSpear) stack.getItem();
        ModelHumanoid26 model = (ModelHumanoid26) this.modelBipedMain;
        boolean baby = isBaby(e);
        GL11.glPushMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        model.bipedRightArm.postRender(0.0625F);
        GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef((baby ? 0.0F : 1.0F) / 16.0F, (baby ? 1.0F : 2.0F) / 16.0F, (baby ? -4.5F : -10.0F) / 16.0F);
        float swing = model.onGround;
        float forward = spear.forwardMovement(stack);
        if (swing > 0.0F) {
            float attack = ModelHumanoid26.inQuad(ModelHumanoid26.progress(swing, 0.05F, 0.2F));
            float retract = ModelHumanoid26.inOutExpo(ModelHumanoid26.progress(swing, 0.4F, 1.0F));
            around(-70.0F * (attack - retract), 1, 0, 0, 0.0F, -0.125F, 0.125F);
            GL11.glTranslatef(0.0F, forward * (attack - retract), 0.0F);
        }
        if (model.useTicks != 0.0F) {
            float attack = ModelHumanoid26.inQuad(ModelHumanoid26.progress(swing, 0.05F, 0.2F));
            float retract = ModelHumanoid26.inOutExpo(ModelHumanoid26.progress(swing, 0.4F, 1.0F));
            ModelHumanoid26.UseParams p = new ModelHumanoid26.UseParams(spear, stack, model.useTicks);
            float raised = 1.0F - ModelHumanoid26.outBack(1.0F - p.raiseProgress);
            float hit = hitFeedback(model.sinceKineticHit);
            GL11.glTranslatef(0.0F, -hit * 0.4F, -forward * (raised - p.raiseBackProgress) + hit);
            around(
                -(70.0F * (p.raiseProgress - p.raiseBackProgress) - 40.0F * (attack - retract)),
                1,
                0,
                0,
                0.0F,
                -0.03125F,
                0.125F);
            around(90.0F * (p.raiseProgress - p.swayProgress + 3.0F * retract + attack), 0, 1, 0, 0.0F, 0.0F, 0.125F);
        }
        SpearRender.display(SPEAR_THIRD_RIGHT, false);
        SpearRender.sprite(spear.inHandIcon(), stack.hasEffect(0));
        GL11.glPopMatrix();
    }

    /** spear_in_hand.json's thirdperson_righthand. */
    private static final float[] SPEAR_THIRD_RIGHT = { 5, 270, -40, 0, 2, 2, 1.7F, 1.7F, 0.85F };

    /** SpearAnimations.hitFeedbackAmount. */
    private static float hitFeedback(float ticksSince) {
        return 0.4F * (ModelHumanoid26.outQuart(ModelHumanoid26.progress(ticksSince, 1.0F, 3.0F))
            - ModelHumanoid26.inOutSine(ModelHumanoid26.progress(ticksSince, 3.0F, 10.0F)));
    }

    /** PoseStack.rotateAround. */
    private static void around(float degrees, float ax, float ay, float az, float px, float py, float pz) {
        GL11.glTranslatef(px, py, pz);
        GL11.glRotatef(degrees, ax, ay, az);
        GL11.glTranslatef(-px, -py, -pz);
    }
}
