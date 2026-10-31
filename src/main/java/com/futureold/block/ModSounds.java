package com.futureold.block;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;

/**
 * Block sounds: vanilla ones by name, and {@code futureold:<type>} for the sound types of 26.3, whose events
 * ({@code block.<type>.break} and so on) are in the mod's sounds.json.
 */
final class ModSounds {

    private static final Map<String, Block.SoundType> SOUNDS = new HashMap<>();

    static {
        SOUNDS.put("stone", Block.soundTypeStone);
        SOUNDS.put("wood", Block.soundTypeWood);
        SOUNDS.put("gravel", Block.soundTypeGravel);
        SOUNDS.put("grass", Block.soundTypeGrass);
        SOUNDS.put("metal", Block.soundTypeMetal);
        SOUNDS.put("glass", Block.soundTypeGlass);
        SOUNDS.put("cloth", Block.soundTypeCloth);
        SOUNDS.put("sand", Block.soundTypeSand);
        SOUNDS.put("snow", Block.soundTypeSnow);
        SOUNDS.put("ladder", Block.soundTypeLadder);
        SOUNDS.put("anvil", Block.soundTypeAnvil);
    }

    private ModSounds() {}

    static Block.SoundType get(String name) {
        return SOUNDS.computeIfAbsent(name, Modern::new);
    }

    /** A 26.3 sound type: break, step (also played while mining) and place. */
    private static final class Modern extends Block.SoundType {

        private final String prefix;

        Modern(String name) {
            super(name, 1.0F, 1.0F);
            int at = name.indexOf(':');
            this.prefix = name.substring(0, at + 1) + "block." + name.substring(at + 1) + ".";
        }

        @Override
        public String getBreakSound() {
            return this.prefix + "break";
        }

        @Override
        public String getStepResourcePath() {
            return this.prefix + "step";
        }

        @Override
        public String func_150496_b() {
            return this.prefix + "place";
        }
    }

}
