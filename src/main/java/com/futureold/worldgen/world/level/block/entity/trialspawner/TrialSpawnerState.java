// Ported from Minecraft 26.3: net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block.entity.trialspawner;

import com.futureold.worldgen.util.Mth;
import com.futureold.worldgen.util.StringRepresentable;

public enum TrialSpawnerState implements StringRepresentable {
   INACTIVE("inactive", 0, -1.0, false),
   WAITING_FOR_PLAYERS("waiting_for_players", 4, 200.0, true),
   ACTIVE("active", 8, 1000.0, true),
   WAITING_FOR_REWARD_EJECTION("waiting_for_reward_ejection", 8, -1.0, false),
   EJECTING_REWARD("ejecting_reward", 8, -1.0, false),
   COOLDOWN("cooldown", 0, -1.0, false);

   private static final float DELAY_BEFORE_EJECT_AFTER_KILLING_LAST_MOB = 40.0F;
   private static final int TIME_BETWEEN_EACH_EJECTION = Mth.floor(30.0F);
   private final String name;
   private final int lightLevel;
   private final double spinningMobSpeed;
   private final boolean isCapableOfSpawning;

   TrialSpawnerState(final String name, final int lightLevel, final double spinningMobSpeed, final boolean isCapableOfSpawning) {
      this.name = name;
      this.lightLevel = lightLevel;
      this.spinningMobSpeed = spinningMobSpeed;
      this.isCapableOfSpawning = isCapableOfSpawning;
   }

   public int lightLevel() {
      return this.lightLevel;
   }

   public double spinningMobSpeed() {
      return this.spinningMobSpeed;
   }

   public boolean hasSpinningMob() {
      return this.spinningMobSpeed >= 0.0;
   }

   public boolean isCapableOfSpawning() {
      return this.isCapableOfSpawning;
   }

   @Override
   public String getSerializedName() {
      return this.name;
   }

   private static class LightLevel {
      private static final int UNLIT = 0;
      private static final int HALF_LIT = 4;
      private static final int LIT = 8;
   }

   private static class SpinningMob {
      private static final double NONE = -1.0;
      private static final double SLOW = 200.0;
      private static final double FAST = 1000.0;
   }
}
