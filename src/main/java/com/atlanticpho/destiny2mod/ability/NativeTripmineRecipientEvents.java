package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.ArmorEffects;

import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.TripmineRecipientPacket;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Narrow MC recipient publication after actual own C2E137 health damage. Does not deal damage. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeTripmineRecipientEvents {
    private record Before(DamageSource source,ServerPlayer owner,long cast,long tick,GuardianDamageTransaction damage) {}
    private static final java.util.ArrayList<Before> PENDING=new java.util.ArrayList<>();

    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGHEST) public static void before(LivingDamageEvent.Pre e){
        if(!(e.getSource().getEntity() instanceof ServerPlayer owner)
            ||e.getEntity()==owner||!(e.getSource() instanceof ArmorEffects.AbilityDamageSource source)||source.grenadeEvent==null)return;
        var event=source.grenadeEvent;if(event.kind()!=NativeSolarGrenadeDamage.Kind.TRIPMINE||event.kind().component!=0x80C2E137
            ||event.cast()<=0||event.tick()!=e.getEntity().level().getGameTime()||!(e.getNewDamage()>0))return;
        var damage=GuardianDamageTransaction.before(e.getEntity());if(damage==null)return;
        if(PENDING.size()>=256)throw new IllegalStateException("Too many unfinished actual Tripmine recipient damage transactions");
        PENDING.add(new Before(e.getSource(),owner,event.cast(),event.tick(),damage));
    }
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST) public static void after(LivingDamageEvent.Post e){
        Before before=null;
        for(int i=PENDING.size()-1;i>=0;i--){
            var entry=PENDING.get(i);
            if(entry.source()==e.getSource()&&entry.damage().target()==e.getEntity()){before=PENDING.remove(i);break;}
        }
        if(before==null)return;
        var target=before.damage().target();
        if(target.level()!=before.owner().level()||before.tick()!=target.level().getGameTime())return;
        var hit=before.damage().finish();if(hit==null)return;
        var p=new TripmineRecipientPacket(before.owner().getId(),before.cast(),hit.targetId(),hit.targetUuid(),before.tick(),
            hit.healthBefore(),hit.healthAfter(),hit.maximumHealth(),hit.shieldBefore(),hit.shieldAfter(),hit.overshieldBefore(),hit.overshieldAfter(),hit.guardianClass());

        for(var viewer:target.serverLevel().players())if(viewer==before.owner()||viewer==target||viewer.distanceToSqr(target)<96*96)
            if(!(viewer instanceof net.neoforged.neoforge.common.util.FakePlayer)&&viewer.connection.hasChannel(TripmineRecipientPacket.TYPE))NetworkHandler.sendToClientPlayer(p,viewer);
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){PENDING.removeIf(x->x.damage().target().isRemoved()||x.damage().target().level().getGameTime()>x.tick());}
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e){PENDING.clear();}
    private NativeTripmineRecipientEvents(){}
}
