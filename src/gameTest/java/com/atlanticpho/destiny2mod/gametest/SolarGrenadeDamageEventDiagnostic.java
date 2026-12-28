package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadeDamage;
import com.atlanticpho.destiny2mod.armor.ArmorEffects;
import java.util.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** Observes actual NeoForge damage from paid casts; never supplies damage. */
@EventBusSubscriber(modid="destiny2mod")
public final class SolarGrenadeDamageEventDiagnostic {
    public record Seen(int target,long tick,float damage){}
    private static final Map<Long,List<Seen>> EVENTS=new LinkedHashMap<>();
    public static List<Seen> events(long cast){return List.copyOf(EVENTS.getOrDefault(cast,List.of()));}
    @SubscribeEvent public static void damage(LivingDamageEvent.Post e){
        if(java.util.stream.Stream.of("solar","thermite","fusion","incendiary","firebolt","healing","tripmine","swarm").noneMatch(k->Boolean.getBoolean("destiny2mod."+k+"GrenadeFullHarness")))return;
        if(!(e.getSource() instanceof ArmorEffects.AbilityDamageSource source)||source.grenadeEvent==null)return;
        var event=source.grenadeEvent;var kind=event.kind();
        if(event.cast()<=0||event.tick()!=e.getEntity().level().getGameTime()||NativeSolarGrenadeDamage.kind(kind.inventoryHash)!=kind)
            throw new IllegalStateException("Solar grenade damage identity mismatch");
        EVENTS.computeIfAbsent(event.cast(),k->new ArrayList<>()).add(new Seen(e.getEntity().getId(),event.tick(),e.getNewDamage()));
        while(EVENTS.size()>256)EVENTS.remove(EVENTS.keySet().iterator().next());
        Destiny2Mod.LOGGER.info("[SolarGrenadeDamageEvent] hash={} cast={} kind={} sequence={} work={} component={} tick={} target={} actualDamage={} controller={}",
            kind.inventoryHash,event.cast(),kind,Integer.toHexString(kind.sequence),kind.work,Integer.toHexString(kind.component),event.tick(),e.getEntity().getId(),e.getNewDamage(),Integer.toHexString(kind.controller));
    }
    private SolarGrenadeDamageEventDiagnostic(){}
}
