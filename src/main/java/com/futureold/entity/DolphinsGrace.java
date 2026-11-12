package com.futureold.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import com.futureold.FutureOld;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * 26.3's dolphin's grace (MobEffects.DOLPHINS_GRACE: beneficial, color 8954814), which 1.7.10 lacks: a dolphin gives
 * it to a player swimming near. It acts in LivingEntity.travelInWater only: the water's drag is 0.96 instead of 0.8
 * (0.9 sprinting) sideways. So a nautilus, whose travelInWater is its own, does not feel it, nor does a rider (they do
 * not travel). A player's swimming is Modern Poses' (drag 0.8, 0.9 sprinting): after the player's move the effect
 * brings its motion to 0.96 of it ({@link Ticks}). Its id is the first free one after the breath of the nautilus's.
 */
public final class DolphinsGrace extends Potion {

    public static Potion GRACE;

    private DolphinsGrace(int id) {
        super(id, false, 8954814);
        setPotionName("potion." + FutureOld.MOD_ID + ".dolphins_grace");
    }

    /** Registers the effect (pre-init, after the breath of the nautilus). */
    public static void register() {
        Potion[] types = Potion.potionTypes;
        int id = -1;
        for (int i = 26; id < 0 && i < types.length; i++) {
            if (types[i] == null) {
                id = i;
            }
        }
        if (id < 0) {
            FutureOld.LOGGER.error("No free potion id for dolphin's grace (dolphins will not give it)");
            return;
        }
        GRACE = new DolphinsGrace(id);
    }

    public static boolean has(EntityLivingBase e) {
        return GRACE != null && e.isPotionActive(GRACE);
    }

    /** MobEffectInstance(DOLPHINS_GRACE, duration). */
    public static void give(EntityLivingBase e, int duration) {
        if (GRACE != null) {
            e.addPotionEffect(new PotionEffect(GRACE.id, duration, 0));
        }
    }

    /** travelInWater's slowDown of 0.96 for a swimming player with the effect (the move it made this tick). */
    public static final class Ticks {

        @SubscribeEvent
        public void onTick(TickEvent.PlayerTickEvent event) {
            EntityPlayer p = event.player;
            // the own player's client moves it
            if (event.phase != TickEvent.Phase.END || !p.worldObj.isRemote
                || !has(p)
                || p.ridingEntity != null
                || p.capabilities.isFlying
                || !p.isInsideOfMaterial(Material.water) && !p.isInWater()) {
                return;
            }
            double drag = p.isSprinting() ? 0.9D : 0.8D;
            p.motionX *= 0.96D / drag;
            p.motionZ *= 0.96D / drag;
        }
    }

    @Override
    public boolean hasStatusIcon() {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderInventoryEffect(int x, int y, PotionEffect effect, net.minecraft.client.Minecraft mc) {
        mc.getTextureManager()
            .bindTexture(new net.minecraft.util.ResourceLocation(FutureOld.MOD_ID, "textures/mob_effect/dolphins_grace.png"));
        org.lwjgl.opengl.GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        net.minecraft.client.gui.Gui.func_146110_a(x + 6, y + 7, 0.0F, 0.0F, 18, 18, 18.0F, 18.0F);
    }
}
