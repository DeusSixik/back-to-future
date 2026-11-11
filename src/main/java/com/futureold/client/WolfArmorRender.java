package com.futureold.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelWolf;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.futureold.FutureOld;
import com.futureold.entity.WolfArmor;
import com.futureold.item.ArmorTrims;

/**
 * 26.3's WolfArmorLayer: the wolf's armor on a grown wolf, the wolf's model grown by 0.2 (ModelLayers.WOLF_ARMOR),
 * posed as the wolf: the armadillo scute layer, its overlay in the dye (only when dyed: 26.3 skips a dyeable layer
 * with no color), then its cracks (translucent).
 */
public final class WolfArmorRender {

    private static final ResourceLocation ARMOR = tex("entity/equipment/wolf_body/armadillo_scute");
    private static final ResourceLocation OVERLAY = tex("entity/equipment/wolf_body/armadillo_scute_overlay");
    private static final ResourceLocation[] CRACKS = { null, tex("entity/wolf/wolf_armor_crackiness_low"),
        tex("entity/wolf/wolf_armor_crackiness_medium"), tex("entity/wolf/wolf_armor_crackiness_high") };

    private static ResourceLocation tex(String path) {
        return new ResourceLocation(FutureOld.MOD_ID, "textures/" + path + ".png");
    }

    /** ModelWolf's boxes grown by 0.2 (CubeDeformation 0.2). */
    private static final class Model extends ModelBase {

        final ModelRenderer head, body, mane, leg1, leg2, leg3, leg4, tail;

        Model() {
            this.textureWidth = 64;
            this.textureHeight = 32;
            float f = 0.2F;
            this.head = new ModelRenderer(this, 0, 0);
            this.head.addBox(-3.0F, -3.0F, -2.0F, 6, 6, 4, f);
            this.body = new ModelRenderer(this, 18, 14);
            this.body.addBox(-4.0F, -2.0F, -3.0F, 6, 9, 6, f);
            this.mane = new ModelRenderer(this, 21, 0);
            this.mane.addBox(-4.0F, -3.0F, -3.0F, 8, 6, 7, f);
            this.leg1 = leg();
            this.leg2 = leg();
            this.leg3 = leg();
            this.leg4 = leg();
            this.tail = new ModelRenderer(this, 9, 18);
            this.tail.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, f);
            this.head.setTextureOffset(16, 14)
                .addBox(-3.0F, -5.0F, 0.0F, 2, 2, 1, f);
            this.head.setTextureOffset(16, 14)
                .addBox(1.0F, -5.0F, 0.0F, 2, 2, 1, f);
            this.head.setTextureOffset(0, 10)
                .addBox(-1.5F, 0.0F, -5.0F, 3, 3, 4, f);
        }

        private ModelRenderer leg() {
            ModelRenderer r = new ModelRenderer(this, 0, 18);
            r.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, 0.2F);
            return r;
        }

        /** The wolf model's pose, as it was just drawn. */
        void pose(ModelWolf wolf) {
            copy(wolf.wolfHeadMain, this.head);
            copy(wolf.wolfBody, this.body);
            copy(((com.futureold.mixins.early.client.AccessorModelWolf) wolf).futureold$mane(), this.mane);
            copy(wolf.wolfLeg1, this.leg1);
            copy(wolf.wolfLeg2, this.leg2);
            copy(wolf.wolfLeg3, this.leg3);
            copy(wolf.wolfLeg4, this.leg4);
            copy(((com.futureold.mixins.early.client.AccessorModelWolf) wolf).futureold$tail(), this.tail);
        }

        private static void copy(ModelRenderer from, ModelRenderer to) {
            to.rotationPointX = from.rotationPointX;
            to.rotationPointY = from.rotationPointY;
            to.rotationPointZ = from.rotationPointZ;
            to.rotateAngleX = from.rotateAngleX;
            to.rotateAngleY = from.rotateAngleY;
            to.rotateAngleZ = from.rotateAngleZ;
        }

        /** ModelWolf.render of a grown wolf. */
        void draw(float scale) {
            this.head.renderWithRotation(scale);
            this.body.render(scale);
            this.leg1.render(scale);
            this.leg2.render(scale);
            this.leg3.render(scale);
            this.leg4.render(scale);
            this.tail.renderWithRotation(scale);
            this.mane.render(scale);
        }
    }

    private static Model model;

    private WolfArmorRender() {}

    /** After the wolf is drawn (MixinRenderWolf), its model posed. */
    public static void render(EntityWolf wolf, ModelBase main, float scale) {
        ItemStack armor = WolfArmor.get(wolf);
        if (armor == null || wolf.isChild() || wolf.isInvisible() || !(main instanceof ModelWolf)) {
            return;
        }
        if (model == null) {
            model = new Model();
        }
        model.pose((ModelWolf) main);
        Minecraft mc = Minecraft.getMinecraft();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager()
            .bindTexture(ARMOR);
        model.draw(scale);
        int color = ArmorTrims.color(armor);
        if (color >= 0) {
            mc.getTextureManager()
                .bindTexture(OVERLAY);
            GL11.glColor4f((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F, 1.0F);
            model.draw(scale);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
        int crack = WolfArmor.crackiness(armor);
        if (crack > 0) {
            mc.getTextureManager()
                .bindTexture(CRACKS[crack]);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            model.draw(scale);
            GL11.glDisable(GL11.GL_BLEND);
        }
    }
}
