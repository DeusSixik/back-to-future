package com.futureold.trade;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/**
 * 26.3's Merchant: what trades (1.7.10's villager through entity/Villagers, the wandering trader, and on the client
 * {@link ClientMerchant}) and what its trading screen asks of it.
 */
public interface Merchant {

    EntityPlayer getTradingPlayer();

    void setTradingPlayer(EntityPlayer player);

    /** Its offers (made on first use on the server). */
    MerchantOffers getOffers();

    /** The client's offers from the server. */
    void overrideOffers(MerchantOffers offers);

    /** A trade made: its uses, the merchant's experience and reward (AbstractVillager.notifyTrade). */
    void notifyTrade(MerchantOffer offer);

    /** The result slot changed: its yes or no (AbstractVillager.notifyTradeUpdated). */
    void notifyTradeUpdated(ItemStack stack);

    int getVillagerXp();

    void overrideXp(int xp);

    boolean showProgressBar();

    boolean canRestock();

    /** The sound of a trade taken by shift-click (getNotifyTradeSound). */
    String getNotifyTradeSound();

    boolean isClientSide();

    /** The player may go on trading (AbstractVillager.stillValid: its player, alive, within reach and 4 more). */
    boolean stillValid(EntityPlayer player);
}
