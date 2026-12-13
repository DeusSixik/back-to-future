package com.futureold.entity;

import net.minecraft.entity.EntityList;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.futureold.FutureOld;
import com.futureold.entity.ai.Goals;
import com.futureold.entity.ai.GroundPathNavigation;
import com.futureold.entity.ai.LookControl;
import com.futureold.entity.ai.MobAi;
import com.futureold.entity.ai.MoveControl;

/**
 * 26.3's Ocelot on 1.7.10's EntityOcelot (MixinEntityOcelot; drawn by client/RenderOcelot26). It cannot be tamed: fed
 * its food (ocelot_food: raw cod and salmon) while it is tempted, within 3 blocks, it may come to trust the player (1 in
 * 3: hearts, else smoke; saved as "Trusting"). Its goals on the AI port in place of 1.7.10's tasks (Ocelot.registerGoals):
 * float, tempted at 0.6 (scared off by a quick move unless trusting), avoiding players within 16 (0.8, running at 1.33)
 * unless trusting, leaping at and stalking its target (OcelotAttackGoal), breeding at 0.8 with any ocelot in love (not
 * only tame ones), strolling away from water, looking at players; its targets: chickens, baby turtles on land. Walking
 * at 0.6 it crouches, at 1.33 it runs. 0.6 by 0.7 (a kitten 0.3 by 0.35, eyes at 0.34375), its own sounds at full
 * volume (ambient every 900 ticks at most), no fall damage (fall_damage_immune, 1.7.10's already), no loot; a stray
 * that does not trust goes after 2 minutes. Spawning: no 1.7.10 litter of two kittens (26.3's group gives the
 * kittens: AgeableMobGroupData(1.0), MobTypes26).
 * <p>
 * 1.7.10's tamed ocelots of old worlds are 26.3's EntityCatSplitFix: an ocelot of CatType 1 to 3 loads as the mod's cat
 * of that coat (black, red, siamese) with its owner, sitting and name ({@link #convertTag}, MixinEntityListOcelot); one
 * of CatType 0 with an owner is a trusting ocelot (the fix means to set Trusting, though its own code drops it).
 */
public final class Ocelots {

    /** The ocelot's watcher slot (1.7.10's tamable takes 16 and 17, its skin 18): trusting. */
    public static final int DATA_TRUSTING = 19;
    public static final double CROUCH_SPEED_MOD = 0.6D;
    public static final double WALK_SPEED_MOD = 0.8D;
    public static final double SPRINT_SPEED_MOD = 1.33D;
    /** EntityTypes.OCELOT and Ocelot.BABY_DIMENSIONS (its size the half of the adult's: 1.7.10's setScaleForAge). */
    public static final float WIDTH = 0.6F;
    public static final float HEIGHT = 0.7F;
    private static final float BABY_EYE_HEIGHT = 0.34375F;

    private Ocelots() {}

    /** 1.7.10's ocelot as MixinEntityOcelot makes it. */
    public interface Ocelot {

        MobAi futureold$ai();

        /** The tempt goal is running (Ocelot.temptGoal.isRunning). */
        boolean futureold$tempted();

        /** reassessTrustingGoals. */
        void futureold$reassessTrustingGoals();
    }

    /** ocelot_food: raw cod and salmon (1.7.10's fish 0 and 1). */
    public static boolean isFood(ItemStack stack) {
        return stack != null && stack.getItem() == Items.fish && stack.getItemDamage() <= 1;
    }

    public static boolean isTrusting(EntityOcelot o) {
        return o.getDataWatcher()
            .getWatchableObjectByte(DATA_TRUSTING) != 0;
    }

    public static void setTrusting(EntityOcelot o, boolean trusting) {
        o.getDataWatcher()
            .updateObject(DATA_TRUSTING, (byte) (trusting ? 1 : 0));
        ((Ocelot) o).futureold$reassessTrustingGoals();
    }

    // ------------------------------------------------------------------ the AI

    /** Its controls and navigation (a plain Mob's), and Ocelot.registerGoals. */
    public static MobAi createAi(EntityOcelot o, com.futureold.entity.ai.AiMob owner, Goals.Tempt[] tempt) {
        MobAi ai = new MobAi(owner);
        ai.moveControl = new MoveControl(ai);
        ai.lookControl = new LookControl(ai);
        ai.navigation = new GroundPathNavigation(ai);
        Goals.Tempt temptGoal = new Goals.Tempt(ai, CROUCH_SPEED_MOD, Ocelots::isFood, true) {

            @Override
            protected boolean canScare() {
                return super.canScare() && !isTrusting(o);
            }
        };
        tempt[0] = temptGoal;
        ai.goalSelector.addGoal(1, new Goals.Float(ai));
        ai.goalSelector.addGoal(3, temptGoal);
        ai.goalSelector.addGoal(7, new Goals.LeapAtTarget(ai, 0.3F));
        ai.goalSelector.addGoal(8, new Goals.OcelotAttack(ai));
        ai.goalSelector.addGoal(9, new Goals.Breed(ai, 0.8D));
        ai.goalSelector.addGoal(10, new Goals.WaterAvoidingRandomStroll(ai, 0.8D, 1.0000001E-5F));
        ai.goalSelector.addGoal(11, new Goals.LookAtPlayer(ai, 10.0F));
        ai.targetSelector.addGoal(1, new Goals.NearestAttackableTarget(ai, EntityChicken.class, false));
        ai.targetSelector.addGoal(
            1,
            new Goals.NearestAttackableTarget(ai, EntityTurtle.class, 10, false, EntityTurtle.BABY_ON_LAND));
        return ai;
    }

    /** OcelotAvoidEntityGoal: players (not creative), while it does not trust. */
    public static Goals.AvoidEntity avoidPlayersGoal(EntityOcelot o, MobAi ai) {
        return new Goals.AvoidEntity(ai, EntityPlayer.class, 16.0F, WALK_SPEED_MOD, SPRINT_SPEED_MOD) {

            @Override
            public boolean canUse() {
                return !isTrusting(o) && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !isTrusting(o) && super.canContinueToUse();
            }
        };
    }

    /** customServerAiStep: walking at the crouching speed it crouches, at the sprinting one it runs. */
    public static void customServerAiStep(EntityOcelot o, MobAi ai) {
        if (ai.moveControl.hasWanted()) {
            double speed = ai.moveControl.getSpeedModifier();
            o.setSneaking(speed == CROUCH_SPEED_MOD);
            o.setSprinting(speed == SPRINT_SPEED_MOD);
        } else {
            o.setSneaking(false);
            o.setSprinting(false);
        }
    }

    /** Animal.getWalkTargetValue: grass is worth 10, else the light less a half. */
    public static float walkTargetValue(EntityOcelot o, int x, int y, int z) {
        return o.worldObj.getBlock(x, y - 1, z) == Blocks.grass ? 10.0F : o.worldObj.getLightBrightness(x, y, z) - 0.5F;
    }

    // ------------------------------------------------------------------ interaction

    /**
     * Ocelot.mobInteract's own part: tempted and not trusting yet, its food within 3 blocks makes it trust the player
     * 1 time in 3 (hearts, else smoke: 1.7.10's tame effects, events 7 and 6, as 26.3's 41 and 40). True if done;
     * else Animal.mobInteract (1.7.10's interact: breeding).
     */
    public static boolean interact(EntityOcelot o, EntityPlayer player) {
        ItemStack held = player.inventory.getCurrentItem();
        if (isTrusting(o) || !isFood(held) || player.getDistanceSqToEntity(o) >= 9.0D) {
            return false;
        }
        if (o.worldObj.isRemote) {
            // the client knows nothing of its goals: the server decides, the client only takes the click
            return true;
        }
        if (!((Ocelot) o).futureold$tempted()) {
            return false;
        }
        if (!player.capabilities.isCreativeMode) {
            held.stackSize--;
            if (held.stackSize <= 0) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
            }
        }
        if (o.getRNG()
            .nextInt(3) == 0) {
            setTrusting(o, true);
            o.worldObj.setEntityState(o, (byte) 7);
        } else {
            o.worldObj.setEntityState(o, (byte) 6);
        }
        return true;
    }

    /** Animal.canMateWith: another ocelot, both in love (1.7.10's only mated tame ones). */
    public static boolean canMateWith(EntityOcelot o, Object partner) {
        return partner != o && partner instanceof EntityOcelot && o.isInLove() && ((EntityOcelot) partner).isInLove();
    }

    // ------------------------------------------------------------------ sounds, size

    public static String sound(String event) {
        return FutureOld.MOD_ID + ":entity.ocelot." + event;
    }

    /** A kitten's eyes (BABY_DIMENSIONS); an adult's 0.85 of its height (EntityType's default). */
    public static float eyeHeight(EntityOcelot o) {
        return o.isChild() ? BABY_EYE_HEIGHT : o.height * 0.85F;
    }

    // ------------------------------------------------------------------ saving

    public static void write(EntityOcelot o, NBTTagCompound tag) {
        tag.setBoolean("Trusting", isTrusting(o));
    }

    /**
     * readAdditionalSaveData: Trusting. An ocelot still tamed (1.7.10's, CatType 0: those of 1 to 3 load as cats) is
     * a trusting one without an owner (EntityCatSplitFix).
     */
    public static void read(EntityOcelot o, NBTTagCompound tag) {
        boolean trusting = tag.getBoolean("Trusting");
        if (o.isTamed()) {
            o.setTamed(false);
            o.func_152115_b("");
            o.setSitting(false);
            trusting = true;
        }
        setTrusting(o, trusting);
    }

    /**
     * EntityCatSplitFix, as an entity is loaded (EntityList.createEntityFromNBT): 1.7.10's ocelot of CatType 1 to 3
     * (tamed: black, red, siamese) becomes the mod's cat of that coat, keeping the rest (owner, sitting, name, age,
     * health, its UUID).
     */
    public static void convertTag(NBTTagCompound tag) {
        if (!"Ozelot".equals(tag.getString("id"))) {
            return;
        }
        int type = tag.getInteger("CatType");
        if (type < 1 || type > 3) {
            return;
        }
        String id = (String) EntityList.classToStringMapping.get(EntityCat.class);
        if (id == null) {
            return;
        }
        tag.setString("id", id);
        tag.setString("variant", "minecraft:" + EntityCat.VARIANTS[type]);
        tag.removeTag("CatType");
    }
}
