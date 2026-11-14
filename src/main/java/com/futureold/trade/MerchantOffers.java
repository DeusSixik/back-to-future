package com.futureold.trade;

import java.util.ArrayList;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import io.netty.buffer.ByteBuf;

/** 26.3's MerchantOffers: a merchant's offers, saved as {"Recipes": [offer...]} (1.7.10's MerchantRecipeList's too). */
public final class MerchantOffers extends ArrayList<MerchantOffer> {

    private static final long serialVersionUID = 1L;

    /** The offer the payment buys: the selected one if it does, else the first that does (getRecipeFor). */
    public MerchantOffer getRecipeFor(ItemStack buyA, ItemStack buyB, int selectionHint) {
        if (selectionHint > 0 && selectionHint < size()) {
            MerchantOffer offer = get(selectionHint);
            return offer.satisfiedBy(buyA, buyB) ? offer : null;
        }
        for (MerchantOffer offer : this) {
            if (offer.satisfiedBy(buyA, buyB)) {
                return offer;
            }
        }
        return null;
    }

    public MerchantOffers copy() {
        MerchantOffers offers = new MerchantOffers();
        for (MerchantOffer offer : this) {
            offers.add(offer.copy());
        }
        return offers;
    }

    public NBTTagCompound save() {
        NBTTagList list = new NBTTagList();
        for (MerchantOffer offer : this) {
            list.appendTag(offer.save());
        }
        NBTTagCompound t = new NBTTagCompound();
        t.setTag("Recipes", list);
        return t;
    }

    public static MerchantOffers load(NBTTagCompound t) {
        MerchantOffers offers = new MerchantOffers();
        NBTTagList list = t.getTagList("Recipes", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            MerchantOffer offer = MerchantOffer.load(list.getCompoundTagAt(i));
            if (offer != null) {
                offers.add(offer);
            }
        }
        return offers;
    }

    public void write(ByteBuf buf) {
        buf.writeInt(size());
        for (MerchantOffer offer : this) {
            offer.write(buf);
        }
    }

    public static MerchantOffers read(ByteBuf buf) {
        MerchantOffers offers = new MerchantOffers();
        for (int i = buf.readInt(); i > 0; i--) {
            offers.add(MerchantOffer.read(buf));
        }
        return offers;
    }
}
