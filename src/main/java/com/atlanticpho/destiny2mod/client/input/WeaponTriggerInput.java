package com.atlanticpho.destiny2mod.client.input;

import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.network.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Change messages plus a bounded heartbeat keep trigger-sensitive perks exact. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class WeaponTriggerInput {
    private static boolean down;
    private static String instance="";
    private static int slot=-1,ticks;
    private static ResourceLocation gun;
    private static Object world;
    @SubscribeEvent public static void tick(ClientTickEvent.Post e) {
        var mc=Minecraft.getInstance();var p=mc.player;
        if(p==null||mc.level==null){releaseWorld(world);return;}
        var stack=p.getMainHandItem();var iGun=IGun.getIGunOrNull(stack);String id=ShotContext.weaponId(stack);
        boolean held=iGun!=null&&!id.isEmpty()&&p.isAlive()&&mc.screen==null&&!mc.isPaused()&&mc.options.keyAttack.isDown();
        boolean same=world==mc.level&&slot==p.getInventory().selected&&instance.equals(id);
        if(down&&(!held||!same))NetworkHandler.sendToServer(new WeaponTriggerPacket(false,gun,slot,instance));
        if(held&&(!down||!same||++ticks>=5)) {
            gun=iGun.getGunId(stack);slot=p.getInventory().selected;instance=id;world=mc.level;ticks=0;
            NetworkHandler.sendToServer(new WeaponTriggerPacket(true,gun,slot,instance));
        }
        down=held;
    }
    private WeaponTriggerInput(){}
    public static void releaseWorld(Object world){if(WeaponTriggerInput.world==world){down=false;instance="";slot=-1;ticks=0;gun=null;WeaponTriggerInput.world=null;}}
}
