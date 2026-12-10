package com.futureold.entity;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.futureold.FutureOld;
import com.futureold.item.ItemElytra;
import com.futureold.network.SignNet;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * 26.3's gliding on elytra (fall flying), for players.
 * <ul>
 * <li>The state is 26.3's shared entity flag 7: bit 7 of the entity's flags byte (the data watcher's 0; 1.7.10 uses
 * bits 0 to 5), so the server and every client that sees the player know it, as in 26.3.</li>
 * <li>Start: the own client, when jump is pressed in the air (not held from before, not as creative flight is toggled,
 * not on a ladder), with elytra on that are not about to break, not in water or lava, not riding, flying or under
 * levitation (LocalPlayer.aiStep, Player.tryToStartFallFlying); it sets the flag and asks the server, which sets it
 * too or, if it disagrees, sends the flag back cleared (ServerGamePacketListenerImpl: START_FALL_FLYING).</li>
 * <li>The server ends it when the player cannot glide any more (on the ground, riding, flying, levitating, elytra
 * off or worn out) and wears the elytra down by 1 every 20 ticks of gliding (LivingEntity.updateFallFlying).</li>
 * <li>Movement (LivingEntity.travelFallFlying, after water and lava, which keep their own): the own client's, as
 * 1.7.10's clients move their players. A ladder ends the glide. Flying into a wall hurts (the speed lost times 10,
 * less 3); the client measures it, as only it moves the player, and the server deals it.</li>
 * <li>The fall distance is kept at 1 while the glide does not fall faster than 0.5 a tick
 * (checkFallDistanceAccumulation:
 * on the server per movement packet, MixinEntityPlayerMP).</li>
 * </ul>
 * 1.7.10's servers kick players that hover without flight allowed; a glider is not kicked (MixinNetHandlerPlayServer),
 * as 26.3 skips that check while fall flying.
 */
public final class Elytra {

    /** 26.3's shared flag of fall flying. */
    private static final int FLAG = 1 << 7;
    /** 26.3's damage type fly_into_wall (bypasses armor). */
    public static final DamageSource FLY_INTO_WALL = new DamageSource("flyIntoWall").setDamageBypassesArmor();

    /** Server: ticks of gliding (26.3's fallFlyTicks) and the chest item of the last tick, per player. */
    private static final Map<EntityPlayer, int[]> TICKS = new WeakHashMap<>();
    private static final Map<EntityPlayer, Item> CHEST = new WeakHashMap<>();

    private Elytra() {}

    /** Gliding right now (both sides, every player a client sees). */
    public static boolean isFlying(Entity e) {
        return e instanceof EntityLivingBase && (e.getDataWatcher()
            .getWatchableObjectByte(0) & FLAG) != 0;
    }

    private static void setFlying(Entity e, boolean on) {
        byte b = e.getDataWatcher()
            .getWatchableObjectByte(0);
        e.getDataWatcher()
            .updateObject(0, (byte) (on ? b | FLAG : b & ~FLAG));
    }

    /**
     * Ends the glide (26.3's stopFallFlying, which sets the flag on and off to send it again): on the server the flags
     * go to the clients even if they did not change, so a client that started on its own learns the server did not.
     */
    public static void stop(EntityLivingBase e) {
        setFlying(e, false);
        if (!e.worldObj.isRemote) {
            e.getDataWatcher()
                .setObjectWatched(0);
        }
    }

    /** The elytra the entity wears, if they can still glide (26.3's canGlideUsing: not one damage from breaking). */
    public static ItemStack glider(EntityLivingBase e) {
        ItemStack chest = e.getEquipmentInSlot(3);
        if (chest == null || !(chest.getItem() instanceof ItemElytra)) {
            return null;
        }
        return chest.getItemDamage() >= chest.getMaxDamage() - 1 ? null : chest;
    }

    /** Player.canGlide and LivingEntity.canGlide. */
    public static boolean canGlide(EntityPlayer p) {
        return !p.capabilities.isFlying && !p.onGround
            && p.ridingEntity == null
            && Levitation.of(p) == null
            && glider(p) != null;
    }

    /** Player.tryToStartFallFlying. */
    public static boolean tryToStart(EntityPlayer p) {
        // 26.3's isInWater is any touch of water; 1.7.10's needs water 0.4 above the feet, so a player jumping out of
        // shallow water started gliding over it and fell back into it in the glide's pose
        if (!isFlying(p) && canGlide(p)
            && !p.isInWater()
            && !p.handleLavaMovement()
            && !p.worldObj.isAnyLiquid(p.boundingBox)) {
            setFlying(p, true);
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------------ the own client

    /**
     * EntityPlayerSP.onLivingUpdate, after creative flight was toggled (LocalPlayer.aiStep): jump pressed this tick
     * starts the glide and tells the server.
     */
    public static void clientJump(EntityPlayer p, boolean wasJumping, boolean jumping, boolean toggledFlight) {
        if (jumping && !wasJumping && !toggledFlight && !p.isOnLadder()) {
            if (tryToStart(p)) {
                debug(p, String.format("client: started (motion y %.2f)", p.motionY));
                SignNet.startGliding();
            } else if (!isFlying(p)) {
                debug(p, "client: jump, no start (on ground " + p.onGround + ", can glide " + canGlide(p) + ")");
            }
        }
    }

    /**
     * EntityLivingBase.moveEntityWithHeading of the own player while gliding (LivingEntity.travelFallFlying); true if
     * it moved the player (vanilla's travel is then skipped). Water, lava and creative flight keep vanilla's.
     */
    public static boolean travel(EntityLivingBase e) {
        if (!e.worldObj.isRemote || !(e instanceof EntityPlayer) || !isFlying(e) || !FutureOld.proxy.isOwnPlayer(e)) {
            return false;
        }
        EntityPlayer p = (EntityPlayer) e;
        if (p.capabilities.isFlying || p.isInWater() || p.handleLavaMovement()) {
            return false;
        }
        if (p.isOnLadder()) { // travelInAir this tick, as vanilla's
            debug(p, "client: stopped on a ladder");
            stop(p);
            return false;
        }
        travelCalls++;
        checkFall(p, p.motionY);
        double lastSpeed = Math.sqrt(p.motionX * p.motionX + p.motionZ * p.motionZ);
        glide(p);
        p.moveEntity(p.motionX, p.motionY, p.motionZ);
        skim(p);
        // A hit is the tick it meets the wall: pressed against it (by a rocket, by flying on into it) it is not hit
        // again each tick
        boolean wasAgainstWall = againstWall;
        againstWall = p.isCollidedHorizontally;
        if (p.isCollidedHorizontally && !wasAgainstWall) {
            double speed = Math.sqrt(p.motionX * p.motionX + p.motionZ * p.motionZ);
            float damage = (float) ((lastSpeed - speed) * 10.0D - 3.0D);
            if (damage > 0.0F) {
                SignNet.flewIntoWall(damage);
            }
        }
        // the limbs, as at the end of vanilla's travel
        p.prevLimbSwingAmount = p.limbSwingAmount;
        double dx = p.posX - p.prevPosX, dz = p.posZ - p.prevPosZ;
        float f = Math.min(1.0F, MathHelper.sqrt_double(dx * dx + dz * dz) * 4.0F);
        p.limbSwingAmount += (f - p.limbSwingAmount) * 0.4F;
        p.limbSwing += p.limbSwingAmount;
        return true;
    }

    /** Horizontal speed a tick above which a free-flying glider skims the ground instead of landing. */
    private static final double SKIM_SPEED = 0.25D;

    /**
     * Free flight's skimming (elytraControls=realistic, not 26.3's): a glider that touches the ground fast flies on:
     * the ground stops its fall but is not reported (the server ends a glide on the ground), so flying low and level
     * does not stand the player up. Slower, it lands as in 26.3. Sneak does not land it: in free flight it only levels
     * the roll (client/FreeFlight), and it is often held low over the ground.
     */
    private static void skim(EntityPlayer p) {
        if (!p.onGround || !com.futureold.ModConfig.elytraFreeFlight) {
            return;
        }
        if (Math.sqrt(p.motionX * p.motionX + p.motionZ * p.motionZ) < SKIM_SPEED) {
            return;
        }
        p.onGround = false;
        if (p.motionY < 0.0D) {
            p.motionY = 0.0D;
        }
    }

    /** Calls of the own player's glide (client/ElytraSpeedProbe counts them per tick). */
    public static int travelCalls;

    /** The own player was against a wall last tick while gliding. */
    private static boolean againstWall;

    /** LivingEntity.updateFallFlyingMovement: lift by the pitch, the fall turned into speed and back, air drag. */
    private static void glide(EntityPlayer p) {
        Vec3 look = p.getLook(1.0F);
        double lean = p.rotationPitch * Math.PI / 180.0D;
        double lookHor = Math.sqrt(look.xCoord * look.xCoord + look.zCoord * look.zCoord);
        double moveHor = Math.sqrt(p.motionX * p.motionX + p.motionZ * p.motionZ);
        double gravity = 0.08D; // 26.3's getEffectiveGravity (the mod has no slow falling)
        double cos = Math.cos(lean);
        double lift = cos * cos;
        double mx = p.motionX, my = p.motionY + gravity * (-1.0D + lift * 0.75D), mz = p.motionZ;
        if (my < 0.0D && lookHor > 0.0D) {
            double convert = my * -0.1D * lift;
            mx += look.xCoord * convert / lookHor;
            my += convert;
            mz += look.zCoord * convert / lookHor;
        }
        if (lean < 0.0D && lookHor > 0.0D) {
            double convert = moveHor * -Math.sin(lean) * 0.04D;
            mx += -look.xCoord * convert / lookHor;
            my += convert * 3.2D;
            mz += -look.zCoord * convert / lookHor;
        }
        if (lookHor > 0.0D) {
            mx += (look.xCoord / lookHor * moveHor - mx) * 0.1D;
            mz += (look.zCoord / lookHor * moveHor - mz) * 0.1D;
        }
        p.motionX = mx * 0.99F;
        p.motionY = my * 0.98F;
        p.motionZ = mz * 0.99F;
    }

    /**
     * A firework rocket used while gliding (FireworkRocketItem.use, MixinItemFirework): fired stuck to the player
     * (EntityModFirework), the leashes the player holds dropped (a fence rope too), one rocket used up (none in
     * creative).
     */
    public static ItemStack useRocket(ItemStack stack, World world, EntityPlayer p) {
        if (world.isRemote) {
            return stack;
        }
        if (!isFlying(p)) {
            debug(p, "server: rocket used, not gliding: nothing");
            return stack;
        }
        debug(p, "server: rocket fired");
        boolean dropped = false;
        for (Object o : world.getEntitiesWithinAABB(EntityLiving.class, p.boundingBox.expand(10.0D, 10.0D, 10.0D))) {
            EntityLiving mob = (EntityLiving) o;
            if (mob.getLeashed() && mob.getLeashedToEntity() == p) {
                mob.clearLeashed(true, true);
                dropped = true;
            }
        }
        dropped |= EntityFenceRope.dropHeld(p);
        if (dropped) {
            world.playSoundAtEntity(p, FutureOld.MOD_ID + ":item.lead.break", 1.0F, 1.0F);
        }
        world.spawnEntityInWorld(new EntityModFirework(world, stack, p));
        if (!p.capabilities.isCreativeMode) {
            stack.stackSize--;
        }
        p.addStat(StatList.objectUseStats[Item.getIdFromItem(stack.getItem())], 1);
        return stack;
    }

    // ------------------------------------------------------------------ the server

    /** Entity.checkFallDistanceAccumulation while gliding; {@code dy} is this tick's vertical movement. */
    public static void checkFall(EntityLivingBase e, double dy) {
        if (isFlying(e) && dy > -0.5D && e.fallDistance > 1.0F) {
            e.fallDistance = 1.0F;
        }
    }

    /**
     * The server's checkFall, from a player's move (EntityPlayerMP.handleFalling): 26.3 looks at the speed before the
     * move, the server sees only how far the player moved. The move that lands is cut short by the ground: it keeps
     * the fall distance as it was (else a fast landing would hurt nothing).
     */
    public static void serverCheckFall(EntityPlayerMP p, double dy, boolean onGround) {
        if (!onGround) {
            checkFall(p, dy);
        } else if (isFlying(p)) {
            debug(p, String.format("server: landed gliding, fall distance %.1f", p.fallDistance));
        }
    }

    /** /elytraspeed's log of the glide's starts and ends (singleplayer: its client's switch). */
    public static void debug(EntityPlayer p, String message) {
        if (debugOn) {
            p.addChatMessage(new net.minecraft.util.ChatComponentText(message));
        }
    }

    /** Set by the client's /elytraspeed (the integrated server shares it). */
    public static volatile boolean debugOn;

    /** The own client asks to glide (ServerGamePacketListenerImpl.handlePlayerCommand: START_FALL_FLYING). */
    public static void serverStart(EntityPlayerMP p) {
        if (!tryToStart(p)) {
            debug(
                p,
                "server: start refused (gliding " + isFlying(p)
                    + ", on ground "
                    + p.onGround
                    + ", in water "
                    + p.isInWater()
                    + ", can glide "
                    + canGlide(p)
                    + ")");
            stop(p);
        } else {
            debug(p, "server: started");
        }
    }

    /** The own client flew into a wall: LivingEntity.handleFallFlyingCollisions (its fall sound, then the damage). */
    public static void serverWallHit(EntityPlayerMP p, float damage) {
        if (!isFlying(p) || !(damage > 0.0F)) {
            return;
        }
        damage = Math.min(damage, 100.0F);
        // The sound only with a hit that is taken (not while still unhurtable from the last one)
        if (p.attackEntityFrom(FLY_INTO_WALL, damage)) {
            p.worldObj.playSoundAtEntity(
                p,
                damage > 4.0F ? "game.player.hurt.fall.big" : "game.player.hurt.fall.small",
                1.0F,
                1.0F);
        }
    }

    /** Server, every player tick: LivingEntity.updateFallFlying (the glide's end, the elytra's wear), equip sound. */
    public static final class Ticks {

        @SubscribeEvent
        public void onPlayerTick(TickEvent.PlayerTickEvent event) {
            EntityPlayer p = event.player;
            if (event.phase != TickEvent.Phase.START || p.worldObj.isRemote) {
                return;
            }
            equipSound(p);
            int[] ticks = TICKS.computeIfAbsent(p, k -> new int[1]);
            if (!isFlying(p)) {
                ticks[0] = 0;
                return;
            }
            if (!canGlide(p)) {
                debug(p, "server: stopped (on ground " + p.onGround + ", elytra " + (glider(p) != null) + ")");
                setFlying(p, false);
                ticks[0] = 0;
                return;
            }
            ticks[0]++;
            if (ticks[0] % 20 == 0) {
                glider(p).damageItem(1, p);
            }
        }

        /**
         * 26.3 plays the elytra's equip sound (item.armor.equip_elytra) whenever they come into the chest slot
         * (LivingEntity.onEquipItem), not on the player's first tick.
         */
        private static void equipSound(EntityPlayer p) {
            ItemStack chest = p.getEquipmentInSlot(3);
            Item now = chest == null ? null : chest.getItem();
            boolean known = CHEST.containsKey(p);
            Item before = CHEST.put(p, now);
            if (known && now != before && now instanceof ItemElytra) {
                p.worldObj.playSoundAtEntity(p, FutureOld.MOD_ID + ":item.armor.equip_elytra", 1.0F, 1.0F);
            }
        }
    }
}
