package com.futureold.item;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemSoup;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.futureold.content.Spec;

/**
 * 26.3's suspicious stew (Items.SUSPICIOUS_STEW, Foods.SUSPICIOUS_STEW: a stew of 6, always edible, one to a stack,
 * the bowl back): eaten, it gives the effects its recipe's flower put in it (26.3's suspicious_stew_effects, kept as
 * NBT "Effects": EffectId, EffectDuration), shown in its tooltip in creative mode only, as 26.3's.
 */
public class ItemSuspiciousStew extends ItemSoup {

    public ItemSuspiciousStew() {
        super(6);
        setAlwaysEdible();
    }

    /** 26.3's effect ids of the flowers' effects, as 1.7.10's potions. */
    private static Potion potion(String id) {
        switch (id) {
            case "saturation":
                return Potion.field_76443_y;
            case "night_vision":
                return Potion.nightVision;
            case "fire_resistance":
                return Potion.fireResistance;
            case "blindness":
                return Potion.blindness;
            case "weakness":
                return Potion.weakness;
            case "regeneration":
                return Potion.regeneration;
            case "jump_boost":
                return Potion.jump;
            case "wither":
                return Potion.wither;
            case "poison":
                return Potion.poison;
            case "nausea":
                return Potion.confusion;
            default:
                return null;
        }
    }

    public static void setEffects(ItemStack stack, List<Spec.StewEffect> effects) {
        NBTTagList list = new NBTTagList();
        for (Spec.StewEffect e : effects) {
            Potion p = potion(e.id);
            if (p != null) {
                NBTTagCompound t = new NBTTagCompound();
                t.setByte("EffectId", (byte) p.id);
                t.setInteger("EffectDuration", e.duration);
                list.appendTag(t);
            }
        }
        NBTTagCompound tag = new NBTTagCompound();
        tag.setTag("Effects", list);
        stack.setTagCompound(tag);
    }

    private static NBTTagList effects(ItemStack stack) {
        return stack.hasTagCompound() ? stack.getTagCompound()
            .getTagList("Effects", 10) : new NBTTagList();
    }

    @Override
    protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            NBTTagList list = effects(stack);
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound t = list.getCompoundTagAt(i);
                player.addPotionEffect(new PotionEffect(t.getByte("EffectId") & 255, t.getInteger("EffectDuration"), 0));
            }
        }
    }

    @Override
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        if (player == null || !player.capabilities.isCreativeMode) {
            return;
        }
        NBTTagList list = effects(stack);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound t = list.getCompoundTagAt(i);
            Potion p = Potion.potionTypes[t.getByte("EffectId") & 255];
            if (p != null) {
                String name = StatCollector.translateToLocal(p.getName()).trim();
                lines.add(
                    (p.isBadEffect() ? EnumChatFormatting.RED : EnumChatFormatting.BLUE) + name
                        + " ("
                        + Potion.getDurationString(new PotionEffect(p.id, t.getInteger("EffectDuration")))
                        + ")");
            }
        }
    }
}
