// Ported from Minecraft 26.3: net.minecraft.world.level.block.EyeblossomBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;

public class EyeblossomBlock extends FlowerBlock {
   private static final int EYEBLOSSOM_XZ_RANGE = 3;
   private static final int EYEBLOSSOM_Y_RANGE = 2;
   private final EyeblossomBlock.Type type;

   public EyeblossomBlock(final EyeblossomBlock.Type type, final BlockBehaviour.Properties properties) {
      super(type.effectDuration, properties);
      this.type = type;
   }

   public EyeblossomBlock(final boolean open, final BlockBehaviour.Properties properties) {
      super(EyeblossomBlock.Type.fromBoolean(open).effectDuration, properties);
      this.type = EyeblossomBlock.Type.fromBoolean(open);
   }

   public enum Type {
      OPEN(true, 11.0F, 16545810),
      CLOSED(false, 7.0F, 6250335);

      private final boolean open;
      private final float effectDuration;
      private final int particleColor;

      Type(final boolean open, final float duration, final int particleColor) {
         this.open = open;
         this.effectDuration = duration;
         this.particleColor = particleColor;
      }

      public Block block() {
         return this.open ? Blocks.OPEN_EYEBLOSSOM : Blocks.CLOSED_EYEBLOSSOM;
      }

      public BlockState state() {
         return this.block().defaultBlockState();
      }

      public EyeblossomBlock.Type transform() {
         return fromBoolean(!this.open);
      }

      public boolean emitSounds() {
         return this.open;
      }

      public static EyeblossomBlock.Type fromBoolean(final boolean open) {
         return open ? OPEN : CLOSED;
      }
   }
}
