package com.futureold.entity;

import java.util.Random;

import net.minecraft.entity.passive.EntitySheep;

/**
 * 26.3's Sheep on 1.7.10's EntitySheep (MixinEntitySheep; drawn by client/RenderSheep26): its wool color when it
 * spawns (SheepColorSpawnRules: the warm, cold or temperate configuration by the farm animals' biome tags at its block,
 * as the pig's variant), its eyes (EntityTypes.SHEEP's 1.235, BABY_DIMENSIONS' 0.65625; a lamb's size, 0.45 by 0.65, is
 * 1.7.10's half). The color is 1.7.10's wool meta, which is DyeColor's id; its goals, shearing, eating grass and a lamb's
 * color mixed from its parents' (DyeColor.getMixedColor: the crafting recipe of the two dyes, else one of the two) stay
 * 1.7.10's, which does the same.
 */
public final class Sheeps {

    /** DyeColor's ids (= wool metas) the rules name. */
    private static final int WHITE = 0;
    private static final int PINK = 6;
    private static final int GRAY = 7;
    private static final int LIGHT_GRAY = 8;
    private static final int BROWN = 12;
    private static final int BLACK = 15;

    /** EntityTypes.SHEEP's eye height and Sheep.BABY_DIMENSIONS'. */
    private static final float EYE_HEIGHT = 1.235F;
    private static final float BABY_EYE_HEIGHT = 0.65625F;

    private Sheeps() {}

    /**
     * Sheep.finalizeSpawn → getRandomSheepColor: SheepColorSpawnRules' configuration of its biome (warm, cold, else
     * temperate), drawn from the level's random.
     */
    public static int spawnColor(EntitySheep sheep) {
        Random random = sheep.worldObj.rand;
        switch (TemperatureVariants.farmAnimalAt(sheep)) {
            case TemperatureVariants.WARM:
                return weighted(random, GRAY, LIGHT_GRAY, WHITE, BLACK, BROWN);
            case TemperatureVariants.COLD:
                return weighted(random, LIGHT_GRAY, GRAY, WHITE, BROWN, BLACK);
            default:
                return weighted(random, BLACK, GRAY, LIGHT_GRAY, BROWN, WHITE);
        }
    }

    /**
     * A configuration's WeightedList: the first three of weight 5, the fourth of 3, the common one of 82
     * (commonColors: itself 499, pink 1).
     */
    private static int weighted(Random random, int a, int b, int c, int d, int common) {
        int i = random.nextInt(100);
        if (i < 5) {
            return a;
        }
        if (i < 10) {
            return b;
        }
        if (i < 15) {
            return c;
        }
        if (i < 18) {
            return d;
        }
        return random.nextInt(500) < 499 ? common : PINK;
    }

    /** EntityTypes.SHEEP's eyes, a lamb's BABY_DIMENSIONS'. */
    public static float eyeHeight(EntitySheep sheep) {
        return sheep.isChild() ? BABY_EYE_HEIGHT : EYE_HEIGHT;
    }
}
