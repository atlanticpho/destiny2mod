package com.atlanticpho.destiny2mod.client.input;

import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.item.SourceEffigyOrbItem;
import com.atlanticpho.destiny2mod.network.*;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Strict relic-only input, leaving every weapon's class melee binding intact. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class SourceEffigyOrbInput {
    private SourceEffigyOrbInput(){}
    private static boolean attack,use,guard;
    private static String instance="";private static int slot=-1,ticks;
    public static boolean holding(){var p=Minecraft.getInstance().player;return p!=null&&!com.atlanticpho.destiny2mod.client.render.VoidAspectView.ownsEquipment(p)&&p.getMainHandItem().getItem() instanceof SourceEffigyOrbItem;}
    private static void send(int operation){if(!instance.isEmpty())NetworkHandler.sendToServer(new SourceSwordPackets.Input(operation,slot,instance));}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        var mc=Minecraft.getInstance();var p=mc.player;
        if(!holding()||mc.screen!=null||mc.isPaused()||!p.isAlive()||p.isSpectator()||com.atlanticpho.destiny2mod.client.AbilityClient.arcBusy()) {
            if(guard&&mc.getConnection()!=null)send(SourceSwordPackets.GUARD_OFF);
            attack=use=guard=false;instance="";slot=-1;return;
        }
        String id=ShotContext.weaponId(p.getMainHandItem());if(!id.equals(instance)||slot!=p.getInventory().selected){attack=use=guard=false;instance=id;slot=p.getInventory().selected;}
        boolean guarding=com.atlanticpho.destiny2mod.client.AbilityClient.MELEE.isDown();
        if(guarding!=guard||guarding&&++ticks%10==0)send(guarding?SourceSwordPackets.GUARD_ON:SourceSwordPackets.GUARD_OFF);
        guard=guarding;boolean down=mc.options.keyAttack.isDown();if(down&&!attack)send(SourceSwordPackets.LIGHT);attack=down;
        down=mc.options.keyUse.isDown();if(down&&!use)send(SourceSwordPackets.HEAVY);use=down;
        while(mc.options.keyAttack.consumeClick()){}while(mc.options.keyUse.consumeClick()){}
    }
    @SubscribeEvent public static void interaction(InputEvent.InteractionKeyMappingTriggered event) {
        if(holding()&&(event.isAttack()||event.isUseItem())){event.setCanceled(true);event.setSwingHand(false);}
    }
}
