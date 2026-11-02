package com.futureold.item;

import java.util.Map;

import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionHelper;

import cpw.mods.fml.relauncher.ReflectionHelper;

/**
 * 26.3's potion of leaping (PotionBrewing: awkward potion and a rabbit's foot; redstone makes it long, glowstone
 * strong, a fermented spider eye turns it to slowness), made in 1.7.10's brewing as 1.8 made it there: the foot sets
 * the potion's bits to 11 (jump boost), which glowstone can raise a level. Its durations are 1.7.10's for every potion
 * (3:00, 8:00 long, 1:30 strong), as 26.3's.
 */
public final class RabbitFoot {

    /** The foot's change of a potion's bits (1.8's rabbitFootEffect). */
    public static final String EFFECT = "+0+1-2+3&4-4+13";

    private RabbitFoot() {}

    /** Call in pre-init: jump boost is the potion of bits 11 (1.8's requirement), with levels. */
    @SuppressWarnings("unchecked")
    public static void register() {
        Map<Integer, String> requirements = ReflectionHelper
            .getPrivateValue(PotionHelper.class, null, "potionRequirements", "field_77927_l");
        Map<Integer, String> amplifiers = ReflectionHelper
            .getPrivateValue(PotionHelper.class, null, "potionAmplifiers", "field_77928_m");
        requirements.put(Potion.jump.getId(), "0 & 1 & !2 & 3 & 3+6");
        amplifiers.put(Potion.jump.getId(), "5");
    }
}
