package com.futureold.trade;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatBasic;
import net.minecraft.util.ChatComponentTranslation;

/** 26.3's statistics of trading (Stats.TALKED_TO_VILLAGER, TRADED_WITH_VILLAGER), among 1.7.10's general ones. */
public final class TradeStats {

    public static StatBase talkedToVillager;
    public static StatBase tradedWithVillager;

    private TradeStats() {}

    /** Call in init. */
    public static void register() {
        talkedToVillager = new StatBasic(
            "stat.futureold.talked_to_villager",
            new ChatComponentTranslation("futureold.talked_to_villager")).registerStat();
        tradedWithVillager = new StatBasic(
            "stat.futureold.traded_with_villager",
            new ChatComponentTranslation("futureold.traded_with_villager")).registerStat();
    }

    public static void talked(EntityPlayer player) {
        if (talkedToVillager != null) {
            player.addStat(talkedToVillager, 1);
        }
    }

    public static void traded(EntityPlayer player) {
        if (tradedWithVillager != null) {
            player.addStat(tradedWithVillager, 1);
        }
    }
}
