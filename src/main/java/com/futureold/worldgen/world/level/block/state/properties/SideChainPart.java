// Ported from Minecraft 26.3: net.minecraft.world.level.block.state.properties.SideChainPart (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block.state.properties;

import com.futureold.worldgen.util.StringRepresentable;

public enum SideChainPart implements StringRepresentable {
   UNCONNECTED("unconnected"),
   RIGHT("right"),
   CENTER("center"),
   LEFT("left");

   private final String name;

   SideChainPart(final String name) {
      this.name = name;
   }

   @Override
   public String toString() {
      return this.getSerializedName();
   }

   @Override
   public String getSerializedName() {
      return this.name;
   }

   public boolean isConnected() {
      return this != UNCONNECTED;
   }

   public boolean isConnectionTowards(final SideChainPart endPart) {
      return this == CENTER || this == endPart;
   }

   public boolean isChainEnd() {
      return this != CENTER;
   }

   public SideChainPart whenConnectedToTheRight() {
      return switch (this) {
         case UNCONNECTED, LEFT -> LEFT;
         case RIGHT, CENTER -> CENTER;
      };
   }

   public SideChainPart whenConnectedToTheLeft() {
      return switch (this) {
         case UNCONNECTED, RIGHT -> RIGHT;
         case CENTER, LEFT -> CENTER;
      };
   }

   public SideChainPart whenDisconnectedFromTheRight() {
      return switch (this) {
         case UNCONNECTED, LEFT -> UNCONNECTED;
         case RIGHT, CENTER -> RIGHT;
      };
   }

   public SideChainPart whenDisconnectedFromTheLeft() {
      return switch (this) {
         case UNCONNECTED, RIGHT -> UNCONNECTED;
         case CENTER, LEFT -> LEFT;
      };
   }
}
