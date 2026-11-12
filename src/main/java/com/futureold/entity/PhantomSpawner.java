package com.futureold.entity;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.world.WorldEvent;

import com.futureold.mixins.early.AccessorWorld;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * 26.3's PhantomSpawner in the overworld: every 1 to 2 minutes, at night (sky darkened by 5 or more), with monsters
 * allowed, each player under the open sky at sea level or over may call 1 to (difficulty + 1) phantoms 20 to 34 over
 * them, the likelier the longer they have not slept (none before three days: a random number under their time since
 * rest must reach 72000) and the harder the place (DifficultyInstance).
 *
 * <p>
 * 1.7.10 has no TIME_SINCE_REST statistic: it is counted here (a tick while awake, from 0 on sleeping and on dying),
 * kept with the player as "futureold:TimeSinceRest" (persisted across the End's return). The game rule is 1.13's
 * doInsomnia (26.3's spawn_phantoms), true by default; spawning also needs doMobSpawning.
 */
public final class PhantomSpawner {

    public static final String RULE = "doInsomnia";
    private static final String TIME_SINCE_REST = "futureold:TimeSinceRest";
    private static final int SEA_LEVEL = 63;

    private int nextTick;

    private static NBTTagCompound persisted(EntityPlayer player) {
        NBTTagCompound data = player.getEntityData();
        if (!data.hasKey(EntityPlayer.PERSISTED_NBT_TAG)) {
            data.setTag(EntityPlayer.PERSISTED_NBT_TAG, new NBTTagCompound());
        }
        return data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
    }

    @SubscribeEvent
    public void onWorldLoad(WorldEvent.Load event) {
        GameRules rules = event.world.getGameRules();
        if (!rules.hasRule(RULE)) {
            rules.addGameRule(RULE, "true");
        }
    }

    /** ServerPlayer.tick: TIME_SINCE_REST counts while awake; sleeping starts it again. */
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.worldObj.isRemote) {
            return;
        }
        NBTTagCompound data = persisted(event.player);
        if (event.player.isPlayerSleeping()) {
            data.setInteger(TIME_SINCE_REST, 0);
        } else if (event.player.isEntityAlive()) {
            int t = data.getInteger(TIME_SINCE_REST);
            if (t < Integer.MAX_VALUE) {
                data.setInteger(TIME_SINCE_REST, t + 1);
            }
        }
    }

    @SubscribeEvent
    public void onDeath(LivingDeathEvent event) {
        if (event.entityLiving instanceof EntityPlayer && !event.entityLiving.worldObj.isRemote) {
            persisted((EntityPlayer) event.entityLiving).setInteger(TIME_SINCE_REST, 0);
        }
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        World world = event.world;
        if (event.phase != TickEvent.Phase.END || world.isRemote || world.provider.dimensionId != 0) {
            return;
        }
        GameRules rules = world.getGameRules();
        if (!rules.getGameRuleBooleanValue("doMobSpawning") || !((AccessorWorld) world).futureold$spawnHostileMobs()
            || rules.hasRule(RULE) && !rules.getGameRuleBooleanValue(RULE)) {
            return;
        }
        tick((WorldServer) world);
    }

    private void tick(WorldServer world) {
        Random random = world.rand;
        this.nextTick--;
        if (this.nextTick > 0) {
            return;
        }
        this.nextTick += (60 + random.nextInt(60)) * 20;
        if (world.skylightSubtracted < 5) {
            return;
        }
        for (Object o : world.playerEntities) {
            EntityPlayer player = (EntityPlayer) o;
            int x = MathHelper.floor_double(player.posX);
            int y = MathHelper.floor_double(player.boundingBox.minY);
            int z = MathHelper.floor_double(player.posZ);
            if (y < SEA_LEVEL || !world.canBlockSeeTheSky(x, y, z)) {
                continue;
            }
            float difficulty = effectiveDifficulty(world, x, z);
            if (!(difficulty > random.nextFloat() * 3.0F)) {
                continue;
            }
            int value = Math.max(1, persisted(player).getInteger(TIME_SINCE_REST));
            if (random.nextInt(value) < 72000) {
                continue;
            }
            int sx = x - 10 + random.nextInt(21);
            int sy = y + 20 + random.nextInt(15);
            int sz = z - 10 + random.nextInt(21);
            if (!isValidEmptySpawnBlock(world, sx, sy, sz)) {
                continue;
            }
            int groupSize = 1 + random.nextInt(world.difficultySetting.getDifficultyId() + 1);
            for (int i = 0; i < groupSize; i++) {
                EntityPhantom phantom = new EntityPhantom(world);
                phantom.setLocationAndAngles(sx + 0.5D, sy, sz + 0.5D, 0.0F, 0.0F);
                phantom.onSpawnWithEgg(null);
                world.spawnEntityInWorld(phantom);
            }
        }
    }

    /** NaturalSpawner.isValidEmptySpawnBlock: not a full block, no power source, no liquid, no rail, not harmful. */
    private static boolean isValidEmptySpawnBlock(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        if (block.isNormalCube() || block.canProvidePower() || block.getMaterial()
            .isLiquid()) {
            return false;
        }
        if (block instanceof net.minecraft.block.BlockRailBase) {
            return false;
        }
        return block != net.minecraft.init.Blocks.fire && block != net.minecraft.init.Blocks.cactus
            && block != net.minecraft.init.Blocks.web
            && !(block instanceof net.minecraft.block.BlockPressurePlate);
    }

    /** DifficultyInstance.calculateDifficulty at a place (its chunk's inhabited time, the moon). */
    static float effectiveDifficulty(World world, int x, int z) {
        int base = world.difficultySetting.getDifficultyId();
        if (base == 0) {
            return 0.0F;
        }
        boolean hard = base == 3;
        float scale = 0.75F;
        float globalScale = MathHelper.clamp_float((world.getTotalWorldTime() - 72000.0F) / 1440000.0F, 0.0F, 1.0F)
            * 0.25F;
        scale += globalScale;
        float localScale = 0.0F;
        long local = world.getChunkFromBlockCoords(x, z).inhabitedTime;
        localScale += MathHelper.clamp_float(local / 3600000.0F, 0.0F, 1.0F) * (hard ? 1.0F : 0.75F);
        localScale += MathHelper.clamp_float(world.getCurrentMoonPhaseFactor() * 0.25F, 0.0F, globalScale);
        if (base == 1) {
            localScale *= 0.5F;
        }
        scale += localScale;
        return base * scale;
    }
}
