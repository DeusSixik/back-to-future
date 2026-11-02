package com.futureold.client;

import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

import org.lwjgl.opengl.GL11;

import com.futureold.FutureOld;
import com.futureold.entity.EntityBee;
import com.futureold.entity.Stingers;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * 26.3's BeeRenderer: the adult or the baby model (shadow 0.4, halved for a baby), its texture by anger and nectar.
 * With it, the client's other bee things: the flying sound of each bee that comes into the world, and the stingers
 * left in players (BeeStingerLayer).
 */
public class RenderBee extends RenderLiving {

    private static final ResourceLocation[] TEXTURES = new ResourceLocation[8];

    static {
        String[] names = { "bee", "bee_nectar", "bee_angry", "bee_angry_nectar" };
        for (int i = 0; i < 4; i++) {
            TEXTURES[i] = new ResourceLocation(FutureOld.MOD_ID, "textures/entity/bee/" + names[i] + ".png");
            TEXTURES[i + 4] = new ResourceLocation(FutureOld.MOD_ID, "textures/entity/bee/" + names[i] + "_baby.png");
        }
    }

    private static final ResourceLocation STINGER = new ResourceLocation(
        FutureOld.MOD_ID,
        "textures/entity/bee/bee_stinger.png");

    private final ModelBee adult = new ModelBee(false);
    private final ModelBee baby = new ModelBee(true);
    private final ModelBee.Stinger stinger = new ModelBee.Stinger();

    public RenderBee() {
        super(new ModelBee(false), 0.4F);
    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partial) {
        ModelBee model = entity.isChild() ? this.baby : this.adult;
        model.partial = partial;
        this.mainModel = model;
        this.shadowSize = entity.isChild() ? 0.2F : 0.4F;
        super.doRender(entity, x, y, z, yaw, partial);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        EntityBee bee = (EntityBee) entity;
        int i = (bee.hasNectar() ? 1 : 0) + (bee.isAngry() ? 2 : 0) + (bee.isChild() ? 4 : 0);
        return TEXTURES[i];
    }

    // ------------------------------------------------------------------ the bees' sounds

    @SubscribeEvent
    public void onJoin(EntityJoinWorldEvent event) {
        if (event.world.isRemote && event.entity instanceof EntityBee) {
            EntityBee bee = (EntityBee) event.entity;
            Minecraft.getMinecraft()
                .getSoundHandler()
                .playSound(new BeeSound(bee, bee.isAngry()));
        }
    }

    // ------------------------------------------------------------------ stingers in players

    /**
     * StuckInBodyLayer: each stinger at a random place on the surface of a random box of a random part (the same for
     * the player each frame), pointing out of it.
     */
    @SubscribeEvent
    public void onRenderPlayer(RenderPlayerEvent.Specials.Post event) {
        EntityPlayer player = event.entityPlayer;
        int count = Stingers.count(player);
        if (count <= 0) {
            return;
        }
        ModelRenderer[] parts = { event.renderer.modelBipedMain.bipedHead, event.renderer.modelBipedMain.bipedBody,
            event.renderer.modelBipedMain.bipedRightArm, event.renderer.modelBipedMain.bipedLeftArm,
            event.renderer.modelBipedMain.bipedRightLeg, event.renderer.modelBipedMain.bipedLeftLeg };
        Minecraft.getMinecraft().renderEngine.bindTexture(STINGER);
        Random random = new Random(player.getEntityId());
        for (int i = 0; i < count; i++) {
            GL11.glPushMatrix();
            ModelRenderer part = parts[random.nextInt(parts.length)];
            ModelBox box = (ModelBox) part.cubeList.get(random.nextInt(part.cubeList.size()));
            part.postRender(0.0625F);
            float midX = random.nextFloat();
            float midY = random.nextFloat();
            float midZ = random.nextFloat();
            switch (random.nextInt(3)) {
                case 0:
                    midX = midX > 0.5F ? 1.0F : 0.5F;
                    break;
                case 1:
                    midY = midY > 0.5F ? 1.0F : 0.5F;
                    break;
                default:
                    midZ = midZ > 0.5F ? 1.0F : 0.5F;
                    break;
            }
            GL11.glTranslatef(
                (box.posX1 + (box.posX2 - box.posX1) * midX) / 16.0F,
                (box.posY1 + (box.posY2 - box.posY1) * midY) / 16.0F,
                (box.posZ1 + (box.posZ2 - box.posZ1) * midZ) / 16.0F);
            float dx = -(midX * 2.0F - 1.0F);
            float dy = -(midY * 2.0F - 1.0F);
            float dz = -(midZ * 2.0F - 1.0F);
            float dxz = (float) Math.sqrt(dx * dx + dz * dz);
            float yRot = (float) (Math.atan2(dx, dz) * 180.0D / Math.PI);
            float xRot = (float) (Math.atan2(dy, dxz) * 180.0D / Math.PI);
            GL11.glRotatef(yRot - 90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(xRot, 0.0F, 0.0F, 1.0F);
            this.stinger.render(0.0625F);
            GL11.glPopMatrix();
        }
        if (player instanceof AbstractClientPlayer) {
            Minecraft.getMinecraft().renderEngine.bindTexture(((AbstractClientPlayer) player).getLocationSkin());
        }
    }
}
