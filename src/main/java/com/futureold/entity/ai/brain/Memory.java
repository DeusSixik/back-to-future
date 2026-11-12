package com.futureold.entity.ai.brain;

import java.util.List;
import java.util.UUID;

import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;

import com.futureold.entity.ai.Path;

/**
 * 26.3's MemoryModuleType: a kind of memory of a brain, by 26.3's name; those 26.3 saves (with a codec) are saved as
 * an int, a boolean, a UUID (four ints, UUIDUtil's), a block (BlockPos.CODEC: three ints, an int[] here) or a unit (26.3's
 * Unit is {@link Boolean#TRUE} here). With MemoryStatus.
 */
public final class Memory<T> {

    /** MemoryStatus. */
    public enum Status {
        VALUE_PRESENT,
        VALUE_ABSENT,
        REGISTERED
    }

    enum Codec {
        NONE,
        INT,
        BOOL,
        UNIT,
        UUID,
        POS
    }

    public static final Memory<List<EntityLivingBase>> NEAREST_LIVING_ENTITIES = new Memory<>("mobs", Codec.NONE);
    public static final Memory<NearestVisibleLivingEntities> NEAREST_VISIBLE_LIVING_ENTITIES = new Memory<>(
        "visible_mobs",
        Codec.NONE);
    public static final Memory<WalkTarget> WALK_TARGET = new Memory<>("walk_target", Codec.NONE);
    public static final Memory<PositionTracker> LOOK_TARGET = new Memory<>("look_target", Codec.NONE);
    public static final Memory<EntityLivingBase> ATTACK_TARGET = new Memory<>("attack_target", Codec.NONE);
    public static final Memory<EntityAgeable> BREED_TARGET = new Memory<>("breed_target", Codec.NONE);
    public static final Memory<Path> PATH = new Memory<>("path", Codec.NONE);
    public static final Memory<DamageSource> HURT_BY = new Memory<>("hurt_by", Codec.NONE);
    public static final Memory<EntityLivingBase> HURT_BY_ENTITY = new Memory<>("hurt_by_entity", Codec.NONE);
    public static final Memory<EntityLivingBase> NEAREST_ATTACKABLE = new Memory<>("nearest_attackable", Codec.NONE);
    public static final Memory<Long> CANT_REACH_WALK_TARGET_SINCE = new Memory<>(
        "cant_reach_walk_target_since",
        Codec.NONE);
    public static final Memory<EntityPlayer> TEMPTING_PLAYER = new Memory<>("tempting_player", Codec.NONE);
    public static final Memory<java.util.UUID> ANGRY_AT = new Memory<>("angry_at", Codec.UUID);
    public static final Memory<Integer> ATTACK_TARGET_COOLDOWN = new Memory<>("attack_target_cooldown", Codec.INT);
    public static final Memory<Integer> CHARGE_COOLDOWN_TICKS = new Memory<>("charge_cooldown_ticks", Codec.INT);
    public static final Memory<Integer> TEMPTATION_COOLDOWN_TICKS = new Memory<>(
        "temptation_cooldown_ticks",
        Codec.INT);
    public static final Memory<Integer> GAZE_COOLDOWN_TICKS = new Memory<>("gaze_cooldown_ticks", Codec.INT);
    public static final Memory<Integer> LONG_JUMP_COOLDOWN_TICKS = new Memory<>("long_jump_cooling_down", Codec.INT);
    public static final Memory<Boolean> LONG_JUMP_MID_JUMP = new Memory<>("long_jump_mid_jump", Codec.NONE);
    public static final Memory<Boolean> IS_IN_WATER = new Memory<>("is_in_water", Codec.UNIT);
    public static final Memory<Boolean> IS_PREGNANT = new Memory<>("is_pregnant", Codec.UNIT);
    public static final Memory<Boolean> IS_PANICKING = new Memory<>("is_panicking", Codec.BOOL);
    // The warden's (Warden, WardenAi and its behaviors)
    public static final Memory<Boolean> ATTACK_COOLING_DOWN = new Memory<>("attack_cooling_down", Codec.NONE);
    public static final Memory<EntityLivingBase> ROAR_TARGET = new Memory<>("roar_target", Codec.NONE);
    /** A place, as {x, y, z}. */
    public static final Memory<int[]> DISTURBANCE_LOCATION = new Memory<>("disturbance_location", Codec.NONE);
    public static final Memory<Boolean> RECENT_PROJECTILE = new Memory<>("recent_projectile", Codec.UNIT);
    public static final Memory<Boolean> IS_SNIFFING = new Memory<>("is_sniffing", Codec.UNIT);
    public static final Memory<Boolean> IS_EMERGING = new Memory<>("is_emerging", Codec.UNIT);
    public static final Memory<Boolean> ROAR_SOUND_DELAY = new Memory<>("roar_sound_delay", Codec.UNIT);
    public static final Memory<Boolean> DIG_COOLDOWN = new Memory<>("dig_cooldown", Codec.UNIT);
    public static final Memory<Boolean> ROAR_SOUND_COOLDOWN = new Memory<>("roar_sound_cooldown", Codec.UNIT);
    public static final Memory<Boolean> SNIFF_COOLDOWN = new Memory<>("sniff_cooldown", Codec.UNIT);
    public static final Memory<Boolean> TOUCH_COOLDOWN = new Memory<>("touch_cooldown", Codec.UNIT);
    public static final Memory<Boolean> VIBRATION_COOLDOWN = new Memory<>("vibration_cooldown", Codec.UNIT);
    public static final Memory<Boolean> SONIC_BOOM_COOLDOWN = new Memory<>("sonic_boom_cooldown", Codec.UNIT);
    public static final Memory<Boolean> SONIC_BOOM_SOUND_COOLDOWN = new Memory<>(
        "sonic_boom_sound_cooldown",
        Codec.UNIT);
    public static final Memory<Boolean> SONIC_BOOM_SOUND_DELAY = new Memory<>("sonic_boom_sound_delay", Codec.UNIT);
    public static final Memory<List<UUID>> UNREACHABLE_TONGUE_TARGETS = new Memory<>(
        "unreachable_tongue_targets",
        Codec.NONE);
    public static final Memory<List<EntityPlayer>> NEAREST_PLAYERS = new Memory<>("nearest_players", Codec.NONE);
    public static final Memory<EntityPlayer> NEAREST_VISIBLE_PLAYER = new Memory<>("nearest_visible_player", Codec.NONE);
    public static final Memory<EntityPlayer> NEAREST_VISIBLE_ATTACKABLE_PLAYER = new Memory<>(
        "nearest_visible_targetable_player",
        Codec.NONE);
    public static final Memory<List<EntityPlayer>> NEAREST_VISIBLE_ATTACKABLE_PLAYERS = new Memory<>(
        "nearest_visible_targetable_players",
        Codec.NONE);
    public static final Memory<EntityLivingBase> AVOID_TARGET = new Memory<>("avoid_target", Codec.NONE);
    public static final Memory<EntityLivingBase> NEAREST_VISIBLE_ADULT = new Memory<>("nearest_visible_adult", Codec.NONE);
    /** The hoglins seen (26.3's List<Hoglin>). */
    public static final Memory<List<EntityLivingBase>> NEAREST_VISIBLE_ADULT_HOGLINS = new Memory<>(
        "nearest_visible_adult_hoglins",
        Codec.NONE);
    /** 26.3's AbstractPiglin (the mod has no piglins yet). */
    public static final Memory<EntityLivingBase> NEAREST_VISIBLE_ADULT_PIGLIN = new Memory<>(
        "nearest_visible_adult_piglin",
        Codec.NONE);
    public static final Memory<Integer> VISIBLE_ADULT_PIGLIN_COUNT = new Memory<>("visible_adult_piglin_count", Codec.NONE);
    public static final Memory<Integer> VISIBLE_ADULT_HOGLIN_COUNT = new Memory<>("visible_adult_hoglin_count", Codec.NONE);
    /** A block (x, y, z). */
    public static final Memory<int[]> NEAREST_REPELLENT = new Memory<>("nearest_repellent", Codec.NONE);
    public static final Memory<Boolean> PACIFIED = new Memory<>("pacified", Codec.NONE);
    public static final Memory<Integer> PLAY_DEAD_TICKS = new Memory<>("play_dead_ticks", Codec.INT);
    public static final Memory<Boolean> HAS_HUNTING_COOLDOWN = new Memory<>("has_hunting_cooldown", Codec.BOOL);
    // the breeze's (entity/BreezeAi)
    public static final Memory<Boolean> BREEZE_JUMP_COOLDOWN = new Memory<>("breeze_jump_cooldown", Codec.UNIT);
    public static final Memory<Boolean> BREEZE_SHOOT = new Memory<>("breeze_shoot", Codec.UNIT);
    public static final Memory<Boolean> BREEZE_SHOOT_CHARGING = new Memory<>("breeze_shoot_charging", Codec.UNIT);
    public static final Memory<Boolean> BREEZE_SHOOT_RECOVERING = new Memory<>("breeze_shoot_recover", Codec.UNIT);
    public static final Memory<Boolean> BREEZE_SHOOT_COOLDOWN = new Memory<>("breeze_shoot_cooldown", Codec.UNIT);
    public static final Memory<Boolean> BREEZE_JUMP_INHALING = new Memory<>("breeze_jump_inhaling", Codec.UNIT);
    /** A block (x, y, z). */
    public static final Memory<int[]> BREEZE_JUMP_TARGET = new Memory<>("breeze_jump_target", Codec.POS);
    public static final Memory<Boolean> BREEZE_LEAVING_WATER = new Memory<>("breeze_leaving_water", Codec.UNIT);

    public final String name;
    final Codec codec;

    private Memory(String name, Codec codec) {
        this.name = name;
        this.codec = codec;
    }

    @Override
    public String toString() {
        return "minecraft:" + this.name;
    }
}
