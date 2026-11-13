package com.futureold.client;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.futureold.FutureOld;
import com.futureold.entity.EntityCopperGolem;

/**
 * 26.3's CopperGolemRenderer: the texture of its age (CopperGolemOxidationLevels), shadow 0.5; its eyes of that age
 * (LivingEntityEmissiveLayer with RenderTypes.eyes: added on at full light, not writing depth; not when it is
 * invisible); what it holds (ItemInHandLayer, CopperGolemModel.translateToHand: turned out sideways while idle, else
 * 0.55 the size into the chest); the block on its antenna (BlockDecorationLayer: the poppy's model over the antenna,
 * applyBlockOnAntennaTransform).
 * <p>
 * 1.7.10's ways: the held item is shown by its model's thirdperson_righthand as 26.3 would pick it: block/block's
 * for a block drawn in 3D, item/handheld's for a full 3D item, else item/generated's (1.7.10 draws the rest). A head worn by it (CustomHeadLayer) is not drawn: 1.7.10 gives it
 * none.
 */
public class RenderCopperGolem extends RenderLiving {

    /** item/handheld's thirdperson_righthand. */
    private static final float[] HANDHELD = { 0, -90, 55, 0, 4, 0.5F, 0.85F, 0.85F, 0.85F };
    /** block/block's thirdperson_righthand. */
    private static final float[] BLOCK = { 75, 45, 0, 0, 2.5F, 0, 0.375F, 0.375F, 0.375F };
    /** item/generated's thirdperson_righthand. */
    private static final float[] GENERATED = { 0, 0, 0, 0, 3, 1, 0.55F, 0.55F, 0.55F };
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[4];
    private static final ResourceLocation[] EYES = new ResourceLocation[4];
    static {
        for (EntityCopperGolem.Weather w : EntityCopperGolem.Weather.values()) {
            TEXTURES[w.ordinal()] = texture("copper_golem" + w.suffix);
            EYES[w.ordinal()] = texture("copper_golem_eyes" + w.suffix);
        }
    }

    private final ModelCopperGolem golemModel;
    private final RenderBlocks blocks = new RenderBlocks();

    public RenderCopperGolem() {
        super(new ModelCopperGolem(), 0.5F);
        this.golemModel = (ModelCopperGolem) this.mainModel;
        setRenderPassModel(new ModelCopperGolem());
    }

    static ResourceLocation texture(String name) {
        return new ResourceLocation(FutureOld.MOD_ID, "textures/entity/copper_golem/" + name + ".png");
    }

    /** The texture of an age (the statues' too). */
    public static ResourceLocation texture(EntityCopperGolem.Weather w) {
        return TEXTURES[w.ordinal()];
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURES[((EntityCopperGolem) entity).getWeatherState()
            .ordinal()];
    }

    /** Pass 0: the eyes; 1 puts back what they changed. */
    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partial) {
        if (pass == 1) {
            GL11.glDepthMask(true);
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            return -1;
        }
        if (pass != 0 || entity.isInvisible()) {
            return -1;
        }
        bindTexture(EYES[((EntityCopperGolem) entity).getWeatherState()
            .ordinal()]);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
        GL11.glDepthMask(false);
        int light = 61680;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light % 65536, light / 65536);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        return 1;
    }

    @Override
    protected void renderEquippedItems(EntityLivingBase entity, float partial) {
        EntityCopperGolem golem = (EntityCopperGolem) entity;
        int light = golem.getBrightnessForRender(partial);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light % 65536, light / 65536);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        ItemStack held = golem.getHeldItem();
        if (held != null) {
            renderHeld(golem, held);
        }
        ItemStack antenna = golem.getAntenna();
        if (antenna != null && antenna.getItem() instanceof ItemBlock) {
            renderAntenna(antenna);
        }
    }

    /** ItemInHandLayer.submitArmWithItem of the right arm (CopperGolemModel.translateToHand). */
    private void renderHeld(EntityCopperGolem golem, ItemStack held) {
        GL11.glPushMatrix();
        float s = 0.0625F;
        this.golemModel.root.translateAndRotate(s);
        this.golemModel.body.translateAndRotate(s);
        this.golemModel.rightArm.translateAndRotate(s);
        if (golem.getState() == EntityCopperGolem.State.IDLE) {
            GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(0.0F, 0.0F, 0.125F);
        } else {
            GL11.glScalef(0.55F, 0.55F, 0.55F);
            GL11.glTranslatef(-0.125F, 0.3125F, -0.1875F);
        }
        GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(1.0F / 16.0F, 2.0F / 16.0F, -10.0F / 16.0F);
        drawHeld(this.renderManager, golem, held);
        GL11.glPopMatrix();
    }

    /**
     * ItemInHandLayer's item, from the hand's space turned to the item's: its model's thirdperson_righthand as 26.3
     * would pick it (block/block's for a block drawn in 3D, item/handheld's for a full 3D item, else
     * item/generated's).
     */
    static void drawHeld(net.minecraft.client.renderer.entity.RenderManager renderManager, EntityLivingBase holder,
        ItemStack held) {
        Block block = held.getItem() instanceof ItemBlock ? Block.getBlockFromItem(held.getItem()) : null;
        boolean custom = net.minecraftforge.client.MinecraftForgeClient
            .getItemRenderer(held, net.minecraftforge.client.IItemRenderer.ItemRenderType.EQUIPPED) != null;
        if (custom || block != null && RenderBlocks.renderItemIn3d(block.getRenderType())) {
            // block/block's thirdperson_righthand; 1.7.10 draws a block (and an item of its own renderer, as a block)
            // about its middle, with no transform of its own
            SpearRender.display(BLOCK, false);
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
            renderManager.itemRenderer.renderItem(holder, held, 0);
        } else {
            // A sprite (item/generated, item/handheld), drawn here: 1.7.10's renderItem turns a sprite to its own hand
            SpearRender.display(
                held.getItem()
                    .isFull3D() ? HANDHELD : GENERATED,
                false);
            net.minecraft.util.ResourceLocation atlas = held.getItemSpriteNumber() == 0
                ? TextureMap.locationBlocksTexture
                : TextureMap.locationItemsTexture;
            int passes = held.getItem()
                .requiresMultipleRenderPasses()
                    ? held.getItem()
                        .getRenderPasses(held.getItemDamage())
                    : 1;
            for (int pass = 0; pass < passes; pass++) {
                SpearRender.sprite(
                    holder.getItemIcon(held, pass),
                    held.hasEffect(pass),
                    atlas,
                    held.getItem()
                        .getColorFromItemStack(held, pass));
            }
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    /**
     * BlockDecorationLayer: at the head, 1.75 up, the block's unit cube turned over about its middle (its bottom's middle
     * on the antenna).
     */
    private void renderAntenna(ItemStack antenna) {
        Block block = Block.getBlockFromItem(antenna.getItem());
        if (block == null) {
            return;
        }
        GL11.glPushMatrix();
        float s = 0.0625F;
        this.golemModel.root.translateAndRotate(s);
        this.golemModel.body.translateAndRotate(s);
        this.golemModel.head.translateAndRotate(s);
        GL11.glTranslatef(0.0F, -1.75F, 0.0F);
        // translation(-0.5, 0, -0.5).rotateAround(Z 180, 0.5, 0.5, 0.5), then the cube's middle (1.7.10 draws it
        // about its middle)
        GL11.glTranslatef(0.0F, 0.5F, 0.0F);
        GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
        bindTexture(TextureMap.locationBlocksTexture);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        this.blocks.renderBlockAsItem(block, antenna.getItemDamage(), 1.0F);
        GL11.glPopMatrix();
    }
}
