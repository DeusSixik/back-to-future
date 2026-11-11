package com.futureold.entity;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.futureold.FutureOld;

import cpw.mods.fml.common.registry.EntityRegistry;

/** 26.3's Cod (an AbstractSchoolingFish): 0.5 by 0.3, schools of up to 8; drops raw cod (cooked if burning). */
public class EntityCod extends EntityModSchoolingFish {

    public EntityCod(World world) {
        super(world);
        setSize(0.5F, 0.3F);
    }

    public static void register(Object mod) {
        EntityRegistry.registerModEntity(EntityCod.class, "cod", 16, mod, 64, 3, true);
    }

    @Override
    public float getEyeHeight() {
        return 0.195F;
    }

    @Override
    protected String flopSound() {
        return FutureOld.MOD_ID + ":entity.cod.flop";
    }

    @Override
    protected String getHurtSound() {
        return FutureOld.MOD_ID + ":entity.cod.hurt";
    }

    @Override
    protected String getDeathSound() {
        return FutureOld.MOD_ID + ":entity.cod.death";
    }

    @Override
    protected String bucket() {
        return "cod_bucket";
    }

    @Override
    protected void dropFish(boolean burning) {
        entityDropItem(new ItemStack(burning ? Items.cooked_fished : Items.fish, 1, 0), 0.0F);
    }
}
