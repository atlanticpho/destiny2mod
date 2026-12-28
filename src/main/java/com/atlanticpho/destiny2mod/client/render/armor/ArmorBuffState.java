package com.atlanticpho.destiny2mod.client.render.armor;
public final class ArmorBuffState {
 private static long until;private static net.minecraft.client.multiplayer.ClientLevel world;
 public static void receive(int ticks){var mc=net.minecraft.client.Minecraft.getInstance();world=ticks>0?mc.level:null;until=world==null?0:world.getGameTime()+Math.clamp(ticks,0,120);}
 public static float recoil(net.minecraft.world.item.ItemStack stack){var mc=net.minecraft.client.Minecraft.getInstance();return mc.level!=null&&mc.level==world&&mc.level.getGameTime()<until&&mc.player!=null&&com.atlanticpho.destiny2mod.armor.ActiumEffect.equipped(mc.player)&&com.atlanticpho.destiny2mod.armor.ActiumEffect.weapon(stack)?.8f:1;}
    public static void releaseWorld(Object world){if(ArmorBuffState.world==world){ArmorBuffState.world=null;until=0;}}
}
