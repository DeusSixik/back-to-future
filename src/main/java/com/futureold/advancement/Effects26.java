package com.futureold.advancement;

import net.minecraft.potion.Potion;

import com.futureold.entity.BreathOfTheNautilus;
import com.futureold.entity.ConduitPower;
import com.futureold.entity.Darkness;
import com.futureold.entity.DolphinsGrace;
import com.futureold.entity.Glowing;
import com.futureold.entity.Omens;
import com.futureold.entity.PotionEffects26;

/** 26.3's effects by name: 1.7.10's potions and the mod's effects. */
public final class Effects26 {

    private Effects26() {}

    public static Potion byName(String name) {
        switch (name) {
            case "speed":
                return Potion.moveSpeed;
            case "slowness":
                return Potion.moveSlowdown;
            case "haste":
                return Potion.digSpeed;
            case "mining_fatigue":
                return Potion.digSlowdown;
            case "strength":
                return Potion.damageBoost;
            case "instant_health":
                return Potion.heal;
            case "instant_damage":
                return Potion.harm;
            case "jump_boost":
                return Potion.jump;
            case "nausea":
                return Potion.confusion;
            case "regeneration":
                return Potion.regeneration;
            case "resistance":
                return Potion.resistance;
            case "fire_resistance":
                return Potion.fireResistance;
            case "water_breathing":
                return Potion.waterBreathing;
            case "invisibility":
                return Potion.invisibility;
            case "blindness":
                return Potion.blindness;
            case "night_vision":
                return Potion.nightVision;
            case "hunger":
                return Potion.hunger;
            case "weakness":
                return Potion.weakness;
            case "poison":
                return Potion.poison;
            case "wither":
                return Potion.wither;
            case "health_boost":
                return Potion.field_76434_w;
            case "absorption":
                return Potion.field_76444_x;
            case "saturation":
                return Potion.field_76443_y;
            case "darkness":
                return Darkness.DARKNESS;
            case "glowing":
                return Glowing.GLOWING;
            case "bad_omen":
                return Omens.BAD_OMEN;
            case "raid_omen":
                return Omens.RAID_OMEN;
            case "trial_omen":
                return Omens.TRIAL_OMEN;
            case "conduit_power":
                return ConduitPower.POWER;
            case "dolphins_grace":
                return DolphinsGrace.GRACE;
            case "breath_of_the_nautilus":
                return BreathOfTheNautilus.BREATH;
            default:
                return PotionEffects26.byName(name);
        }
    }
}
