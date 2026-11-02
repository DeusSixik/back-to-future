package com.futureold.client;

import net.minecraft.client.renderer.tileentity.TileEntitySkullRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.opengl.GL11;

import com.mojang.authlib.GameProfile;

/**
 * Vanilla's mob heads as items in 3D, as in 26.3 (1.7.10 draws them flat): the head's own model, drawn by vanilla's
 * skull renderer, in the inventory, in the hand and on the ground; a player head with its owner's skin.
 */
final class SkullItemRender implements IItemRenderer {

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return type != ItemRenderType.FIRST_PERSON_MAP;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return helper == ItemRendererHelper.INVENTORY_BLOCK || helper == ItemRendererHelper.ENTITY_BOBBING
            || helper == ItemRendererHelper.ENTITY_ROTATION;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        GameProfile owner = null;
        if (item.getItemDamage() == 3 && item.hasTagCompound()) {
            NBTTagCompound tag = item.getTagCompound();
            if (tag.hasKey("SkullOwner", 10)) {
                owner = NBTUtil.func_152459_a(tag.getCompoundTag("SkullOwner"));
            }
        }
        GL11.glPushMatrix();
        if (type == ItemRenderType.INVENTORY || type == ItemRenderType.ENTITY) {
            // 26.3's template_skull shows the head at scale 1 where blocks are at 0.625 (1.6 times a block's);
            // centered as a block, the head's base a quarter below the middle, its face to the right (east)
            GL11.glScalef(1.6F, 1.6F, 1.6F);
            TileEntitySkullRenderer.field_147536_b
                .func_152674_a(-0.5F, -0.25F, -0.5F, 1, 90.0F, item.getItemDamage(), owner);
        } else {
            TileEntitySkullRenderer.field_147536_b
                .func_152674_a(0.0F, 0.25F, 0.0F, 1, 135.0F, item.getItemDamage(), owner);
        }
        GL11.glPopMatrix();
    }

}
