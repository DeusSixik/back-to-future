package com.futureold.compat;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import io.github.extendedheight.api.gen.CubeEvent;

/**
 * ExtendedHeight's events (registered only with the mod loaded: the event bus reads the handlers' event classes). In
 * a cubic world a column shows other mods 0…255, so what the mod finds by chunk it finds there by cube: the villagers'
 * places (entity/Pois).
 */
public final class HeightEvents {

    @SubscribeEvent
    public void onCubeLoad(CubeEvent.Load event) {
        com.futureold.entity.Pois.scanCube(event.world, event.cx, event.cy, event.cz);
    }
}
