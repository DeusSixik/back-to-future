// Ported from Minecraft 26.3: net.minecraft.world.level.block.PlainSignBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.util.StringRepresentable;
import com.futureold.worldgen.world.level.block.state.BlockState;

public interface PlainSignBlock {
   PlainSignBlock.Attachment attachmentPoint(BlockState state);

   static PlainSignBlock.Attachment getAttachmentPoint(final BlockState blockState) {
      return blockState.getBlock() instanceof PlainSignBlock plainSignBlock ? plainSignBlock.attachmentPoint(blockState) : PlainSignBlock.Attachment.GROUND;
   }

   enum Attachment implements StringRepresentable {
      WALL("wall"),
      GROUND("ground");

      public static final Codec<PlainSignBlock.Attachment> CODEC = StringRepresentable.fromEnum(PlainSignBlock.Attachment::values);
      private final String name;

      Attachment(final String name) {
         this.name = name;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }
   }
}
