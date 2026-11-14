package com.futureold.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.world.WorldEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * 26.3's WanderingTraderSpawner in the overworld: every 1200 ticks a day's delay (24000) counts down 1200; when it is
 * out it starts again, and with its chance (25%, 25 more each failed try, up to 75%) a random player has one in 10 to
 * get a wandering trader near (within 48 of a bell within 48 of the player, else of the player: 10 tries on the
 * surface where it fits, 2 by 3), with two trader llamas leashed to it (each 10 tries within 4), the trader gone after
 * 48000 ticks and wandering about the place (within 16). A success (or no player) sets the chance back to 25%. Its
 * delay and chance are kept with the world ("futureold_wandering_trader": spawn_delay, spawn_chance, 26.3's
 * WanderingTraderData). The game rule is 1.14's doTraderSpawning (26.3's spawn_wandering_traders), true by default;
 * spawning also needs doMobSpawning. 1.7.10 has no void biome, which 26.3 keeps traders out of.
 */
public final class WanderingTraderSpawner {

    public static final String RULE = "doTraderSpawning";
    private static final int DEFAULT_TICK_DELAY = 1200;
    public static final int DEFAULT_SPAWN_DELAY = 24000;

    private final Random random = new Random();
    private int tickDelay = DEFAULT_TICK_DELAY;

    /** WanderingTraderData. */
    public static final class Data extends WorldSavedData {

        int spawnDelay = DEFAULT_SPAWN_DELAY;
        int spawnChance = 25;

        public Data(String name) {
            super(name);
        }

        @Override
        public void readFromNBT(NBTTagCompound tag) {
            this.spawnDelay = tag.hasKey("spawn_delay") ? tag.getInteger("spawn_delay") : DEFAULT_SPAWN_DELAY;
            this.spawnChance = tag.hasKey("spawn_chance") ? tag.getInteger("spawn_chance") : 25;
        }

        @Override
        public void writeToNBT(NBTTagCompound tag) {
            tag.setInteger("spawn_delay", this.spawnDelay);
            tag.setInteger("spawn_chance", this.spawnChance);
        }
    }

    private static Data data(World world) {
        String name = "futureold_wandering_trader";
        Data d = (Data) world.mapStorage.loadData(Data.class, name);
        if (d == null) {
            d = new Data(name);
            world.mapStorage.setData(name, d);
        }
        return d;
    }

    @SubscribeEvent
    public void onWorldLoad(WorldEvent.Load event) {
        GameRules rules = event.world.getGameRules();
        if (!rules.hasRule(RULE)) {
            rules.addGameRule(RULE, "true");
        }
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        World world = event.world;
        if (event.phase != TickEvent.Phase.END || world.isRemote || world.provider.dimensionId != 0) {
            return;
        }
        GameRules rules = world.getGameRules();
        if (!rules.getGameRuleBooleanValue("doMobSpawning") || rules.hasRule(RULE)
            && !rules.getGameRuleBooleanValue(RULE)) {
            return;
        }
        if (--this.tickDelay > 0) {
            return;
        }
        this.tickDelay = DEFAULT_TICK_DELAY;
        Data d = data(world);
        d.spawnDelay -= DEFAULT_TICK_DELAY;
        d.markDirty();
        if (d.spawnDelay <= 0) {
            d.spawnDelay = DEFAULT_SPAWN_DELAY;
            int chance = d.spawnChance;
            d.spawnChance = Math.max(25, Math.min(chance + 25, 75));
            if (this.random.nextInt(100) <= chance && spawn((WorldServer) world)) {
                d.spawnChance = 25;
            }
        }
    }

    /** Level.getRandomPlayer: one of the living players. */
    private EntityPlayer randomPlayer(World world) {
        List<EntityPlayer> alive = new ArrayList<>();
        for (Object o : world.playerEntities) {
            EntityPlayer p = (EntityPlayer) o;
            if (p.isEntityAlive()) {
                alive.add(p);
            }
        }
        return alive.isEmpty() ? null : alive.get(this.random.nextInt(alive.size()));
    }

    private boolean spawn(WorldServer world) {
        EntityPlayer player = randomPlayer(world);
        if (player == null) {
            return true;
        }
        if (this.random.nextInt(10) != 0) {
            return false;
        }
        int px = (int) Math.floor(player.posX);
        int py = (int) Math.floor(player.posY);
        int pz = (int) Math.floor(player.posZ);
        Pois.Poi bell = Pois.find(world, px, py, pz, 48, i -> i == Pois.MEETING, p -> true, Pois.Occupancy.ANY);
        int[] ref = bell == null ? new int[] { px, py, pz } : bell.pos();
        int[] pos = findSpawnPositionNear(world, ref, 48);
        if (pos == null || !hasEnoughSpace(world, pos)) {
            return false;
        }
        EntityWanderingTrader trader = new EntityWanderingTrader(world);
        trader.setLocationAndAngles(pos[0] + 0.5D, pos[1], pos[2] + 0.5D, this.random.nextFloat() * 360.0F, 0.0F);
        trader.onSpawnWithEgg(null);
        world.spawnEntityInWorld(trader);
        for (int i = 0; i < 2; i++) {
            tryToSpawnLlamaFor(world, trader, 4);
        }
        trader.setDespawnDelay(48000);
        trader.setWanderTarget(ref[0], ref[1], ref[2]);
        trader.setHomeArea(ref[0], ref[1], ref[2], 16);
        return true;
    }

    private void tryToSpawnLlamaFor(WorldServer world, EntityWanderingTrader trader, int radius) {
        int[] pos = findSpawnPositionNear(
            world,
            new int[] { (int) Math.floor(trader.posX), (int) Math.floor(trader.posY), (int) Math.floor(trader.posZ) },
            radius);
        if (pos != null) {
            EntityTraderLlama llama = new EntityTraderLlama(world);
            llama.setLocationAndAngles(pos[0] + 0.5D, pos[1], pos[2] + 0.5D, this.random.nextFloat() * 360.0F, 0.0F);
            llama.onSpawnWithEgg(null);
            // finalizeSpawn by an event: an adult
            llama.setGrowingAge(0);
            world.spawnEntityInWorld(llama);
            llama.setLeashedToEntity(trader, true);
        }
    }

    /**
     * findSpawnPositionNear: 10 tries at random within the radius on the surface (MOTION_BLOCKING: 1.7.10's
     * precipitation height) where it may stand (ON_GROUND: a solid top under it, nothing solid or liquid there).
     */
    private int[] findSpawnPositionNear(World world, int[] ref, int radius) {
        for (int i = 0; i < 10; i++) {
            int x = ref[0] + this.random.nextInt(radius * 2) - radius;
            int z = ref[2] + this.random.nextInt(radius * 2) - radius;
            int y = world.getPrecipitationHeight(x, z);
            if (World.doesBlockHaveSolidTopSurface(world, x, y - 1, z) && !world.getBlock(x, y, z)
                .isNormalCube()
                && !world.getBlock(x, y, z)
                    .getMaterial()
                    .isLiquid()
                && !world.getBlock(x, y + 1, z)
                    .isNormalCube()) {
                return new int[] { x, y, z };
            }
        }
        return null;
    }

    /** hasEnoughSpace: nothing to collide with from the place to 1, 2, 1 more. */
    private static boolean hasEnoughSpace(World world, int[] pos) {
        for (int x = pos[0]; x <= pos[0] + 1; x++) {
            for (int y = pos[1]; y <= pos[1] + 2; y++) {
                for (int z = pos[2]; z <= pos[2] + 1; z++) {
                    AxisAlignedBB box = world.getBlock(x, y, z)
                        .getCollisionBoundingBoxFromPool(world, x, y, z);
                    if (box != null) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}
