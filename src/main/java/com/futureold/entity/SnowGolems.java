package com.futureold.entity;

import net.minecraft.entity.monster.EntitySnowman;

/** 26.3's snow golem's pumpkin (SnowGolem.DATA_PUMPKIN_ID: bit 16 of a byte), on 1.7.10's (MixinEntitySnowman). */
public final class SnowGolems {

    /** Its watcher index: 1.7.10's snow golem has none past EntityLiving's. */
    public static final int DATA_PUMPKIN = 16;

    private SnowGolems() {}

    public static void defineData(EntitySnowman e) {
        e.getDataWatcher()
            .addObject(DATA_PUMPKIN, (byte) 16);
    }

    public static boolean hasPumpkin(EntitySnowman e) {
        return (e.getDataWatcher()
            .getWatchableObjectByte(DATA_PUMPKIN) & 16) != 0;
    }

    public static void setPumpkin(EntitySnowman e, boolean pumpkin) {
        byte b = e.getDataWatcher()
            .getWatchableObjectByte(DATA_PUMPKIN);
        e.getDataWatcher()
            .updateObject(DATA_PUMPKIN, (byte) (pumpkin ? b | 16 : b & ~16));
    }
}
