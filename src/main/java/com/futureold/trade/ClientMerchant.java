package com.futureold.trade;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/** 26.3's ClientSideMerchant: the client's side of a trade, its offers and experience as the server sent them. */
public final class ClientMerchant implements Merchant {

    private final EntityPlayer source;
    private MerchantOffers offers = new MerchantOffers();
    private int xp;

    public ClientMerchant(EntityPlayer source) {
        this.source = source;
    }

    @Override
    public EntityPlayer getTradingPlayer() {
        return this.source;
    }

    @Override
    public void setTradingPlayer(EntityPlayer player) {}

    @Override
    public MerchantOffers getOffers() {
        return this.offers;
    }

    @Override
    public void overrideOffers(MerchantOffers offers) {
        this.offers = offers;
    }

    @Override
    public void notifyTrade(MerchantOffer offer) {
        offer.increaseUses();
    }

    @Override
    public void notifyTradeUpdated(ItemStack stack) {}

    @Override
    public int getVillagerXp() {
        return this.xp;
    }

    @Override
    public void overrideXp(int xp) {
        this.xp = xp;
    }

    @Override
    public boolean showProgressBar() {
        return true;
    }

    @Override
    public boolean canRestock() {
        return true;
    }

    @Override
    public String getNotifyTradeSound() {
        return "futureold:entity.villager.yes";
    }

    @Override
    public boolean isClientSide() {
        return true;
    }

    @Override
    public boolean stillValid(EntityPlayer player) {
        return this.source == player;
    }
}
