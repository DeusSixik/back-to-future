package com.futureold.client;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

/** 26.3's small_flame: vanilla's flame at half its size (a candle's wick). */
final class SmallFlame extends EntityFX {

    private final float base;

    SmallFlame(World world, double x, double y, double z) {
        super(world, x, y, z, 0.0D, 0.0D, 0.0D);
        this.motionX *= 0.01D;
        this.motionY *= 0.01D;
        this.motionZ *= 0.01D;
        this.base = this.particleScale * 0.5F;
        this.particleRed = this.particleGreen = this.particleBlue = 1.0F;
        this.particleMaxAge = (int) (8.0D / (Math.random() * 0.8D + 0.2D)) + 4;
        this.noClip = true;
        setParticleTextureIndex(48);
    }

    @Override
    public void renderParticle(Tessellator t, float partial, float rx, float rz, float ryz, float rxy, float rxz) {
        float f = (this.particleAge + partial) / this.particleMaxAge;
        this.particleScale = this.base * (1.0F - f * f * 0.5F);
        super.renderParticle(t, partial, rx, rz, ryz, rxy, rxz);
    }

    /** As vanilla's flame: brighter as it burns out. */
    @Override
    public int getBrightnessForRender(float partial) {
        float f = Math.max(0.0F, Math.min(1.0F, (this.particleAge + partial) / this.particleMaxAge));
        int i = super.getBrightnessForRender(partial);
        int sky = i & 255;
        int block = i >> 16 & 255;
        sky = Math.min(240, sky + (int) (f * 15.0F * 16.0F));
        return sky | block << 16;
    }

    @Override
    public float getBrightness(float partial) {
        float f = Math.max(0.0F, Math.min(1.0F, (this.particleAge + partial) / this.particleMaxAge));
        return super.getBrightness(partial) * f + (1.0F - f);
    }

    @Override
    public void onUpdate() {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        if (this.particleAge++ >= this.particleMaxAge) {
            setDead();
            return;
        }
        moveEntity(this.motionX, this.motionY, this.motionZ);
        this.motionX *= 0.96D;
        this.motionY *= 0.96D;
        this.motionZ *= 0.96D;
        if (this.onGround) {
            this.motionX *= 0.7D;
            this.motionZ *= 0.7D;
        }
    }

}
