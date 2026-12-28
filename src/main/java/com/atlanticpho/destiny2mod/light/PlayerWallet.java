package com.atlanticpho.destiny2mod.light;

import com.atlanticpho.destiny2mod.menu.GuardianMenuData;
import net.minecraft.server.level.ServerPlayer;

/** The server write boundary for the player's persisted Glimmer balance. */
public final class PlayerWallet {
    public static int glimmer(ServerPlayer player){return Math.max(0,player.getData(ModAttachmentTypes.GLIMMER.get()));}
    public static void setGlimmer(ServerPlayer player,int value){
        int next=Math.max(0,value);
        if(player.getData(ModAttachmentTypes.GLIMMER.get())==next)return;
        player.setData(ModAttachmentTypes.GLIMMER.get(),next);
        GuardianMenuData.walletChanged(player);
    }
    static int credited(int current,int amount){return (int)Math.min(Integer.MAX_VALUE,(long)Math.max(0,current)+Math.max(0,amount));}
    public static void credit(ServerPlayer player,int amount){setGlimmer(player,credited(glimmer(player),amount));}
    private PlayerWallet(){}
}
