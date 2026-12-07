package com.futureold.mixins.early;

import java.util.Random;

import net.minecraft.world.World;
import net.minecraft.world.gen.MapGenBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** A generator's world and random: /locate asks a structure generator as its generation does (command/StructureLocators). */
@Mixin(MapGenBase.class)
public interface AccessorMapGenBase {

    @Accessor("worldObj")
    World futureold$world();

    @Accessor("worldObj")
    void futureold$setWorld(World world);

    @Accessor("rand")
    Random futureold$rand();
}
