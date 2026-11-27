// Ported from Minecraft 26.3: net.minecraft.world.level.block.state.properties.NoteBlockInstrument (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block.state.properties;

import com.futureold.worldgen.util.StringRepresentable;

public enum NoteBlockInstrument implements StringRepresentable {
   HARP("harp", NoteBlockInstrument.Type.BASE_BLOCK),
   BASEDRUM("basedrum", NoteBlockInstrument.Type.BASE_BLOCK),
   SNARE("snare", NoteBlockInstrument.Type.BASE_BLOCK),
   HAT("hat", NoteBlockInstrument.Type.BASE_BLOCK),
   BASS("bass", NoteBlockInstrument.Type.BASE_BLOCK),
   FLUTE("flute", NoteBlockInstrument.Type.BASE_BLOCK),
   BELL("bell", NoteBlockInstrument.Type.BASE_BLOCK),
   GUITAR("guitar", NoteBlockInstrument.Type.BASE_BLOCK),
   CHIME("chime", NoteBlockInstrument.Type.BASE_BLOCK),
   XYLOPHONE("xylophone", NoteBlockInstrument.Type.BASE_BLOCK),
   IRON_XYLOPHONE("iron_xylophone", NoteBlockInstrument.Type.BASE_BLOCK),
   COW_BELL("cow_bell", NoteBlockInstrument.Type.BASE_BLOCK),
   DIDGERIDOO("didgeridoo", NoteBlockInstrument.Type.BASE_BLOCK),
   BIT("bit", NoteBlockInstrument.Type.BASE_BLOCK),
   BANJO("banjo", NoteBlockInstrument.Type.BASE_BLOCK),
   PLING("pling", NoteBlockInstrument.Type.BASE_BLOCK),
   TRUMPET("trumpet", NoteBlockInstrument.Type.BASE_BLOCK),
   TRUMPET_EXPOSED("trumpet_exposed", NoteBlockInstrument.Type.BASE_BLOCK),
   TRUMPET_OXIDIZED("trumpet_oxidized", NoteBlockInstrument.Type.BASE_BLOCK),
   TRUMPET_WEATHERED("trumpet_weathered", NoteBlockInstrument.Type.BASE_BLOCK),
   ZOMBIE("zombie", NoteBlockInstrument.Type.MOB_HEAD),
   SKELETON("skeleton", NoteBlockInstrument.Type.MOB_HEAD),
   CREEPER("creeper", NoteBlockInstrument.Type.MOB_HEAD),
   DRAGON("dragon", NoteBlockInstrument.Type.MOB_HEAD),
   WITHER_SKELETON("wither_skeleton", NoteBlockInstrument.Type.MOB_HEAD),
   PIGLIN("piglin", NoteBlockInstrument.Type.MOB_HEAD),
   CUSTOM_HEAD("custom_head", NoteBlockInstrument.Type.CUSTOM);

   private final String name;
   private final NoteBlockInstrument.Type type;

   NoteBlockInstrument(final String name, final NoteBlockInstrument.Type type) {
      this.name = name;
      this.type = type;
   }

   @Override
   public String getSerializedName() {
      return this.name;
   }

   public boolean isTunable() {
      return this.type == NoteBlockInstrument.Type.BASE_BLOCK;
   }

   public boolean hasCustomSound() {
      return this.type == NoteBlockInstrument.Type.CUSTOM;
   }

   public boolean worksAboveNoteBlock() {
      return this.type != NoteBlockInstrument.Type.BASE_BLOCK;
   }

   private enum Type {
      BASE_BLOCK,
      MOB_HEAD,
      CUSTOM;
   }
}
