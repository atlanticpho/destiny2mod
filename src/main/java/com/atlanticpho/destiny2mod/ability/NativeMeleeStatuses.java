package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.SourcePerkBridge;
import com.atlanticpho.destiny2mod.combat.SkillElementCombat;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Owned MC keyword adapters, independent of native pose/event recovery. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeMeleeStatuses {
    private record Grant(ServerLevel level,NativeMeleeGameplay.Profile profile,long until) {}
    private static boolean valid(ServerPlayer owner,Grant grant){
        var loadout=owner.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        return owner.isAlive()&&!owner.isRemoved()&&!owner.hasDisconnected()&&GuardianPlayerInstances.canPublish(owner)
            &&owner.serverLevel()==grant.level()&&loadout.guardianClass()==grant.profile().guardianClass()&&loadout.element()==grant.profile().element()
            &&owner.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==grant.profile().guardianClass()&&grant.until()>grant.level().getGameTime();
    }
    private static final class Blind {
        long priorUntil,priorEffectUntil;
        int priorAmplifier;
        boolean priorAmbient,priorVisible,priorIcon;
        void remember(MobEffectInstance effect,long now){
            priorEffectUntil=now+effect.getDuration();
            priorAmplifier=effect.getAmplifier();
            priorAmbient=effect.isAmbient();
            priorVisible=effect.isVisible();
            priorIcon=effect.showIcon();
        }
        final Map<ServerPlayer,Grant> owners=new WeakHashMap<>();long publishedUntil;
        Blind(LivingEntity target){long now=target.level().getGameTime();priorUntil=now+target.getData(ModAttachmentTypes.ARC_BLIND.get());
            var effect=target.getEffect(MobEffects.BLINDNESS);if(effect!=null)remember(effect,now);}
    }
    private static final Map<LivingEntity,Blind> BLIND=new WeakHashMap<>();
    private static final Map<ServerPlayer,Grant> RADIANT=new WeakHashMap<>();
    private static final class Amplification {long priorUntil;Grant grant;long publishedUntil;
        Amplification(ServerPlayer owner){priorUntil=owner.level().getGameTime()+owner.getData(ModAttachmentTypes.AMPLIFIED.get());}}
    private static final Map<ServerPlayer,Amplification> AMPLIFIED=new WeakHashMap<>();
    private record FreezeHits(Grant grant,int hits) {}
    private static final Map<LivingEntity,Map<ServerPlayer,FreezeHits>> FREEZE_HITS=new WeakHashMap<>();
    static void hit(ServerPlayer owner,LivingEntity target,NativeMeleeGameplay.Profile profile,Vec3 point){
        var m=profile.mechanics();long now=owner.level().getGameTime();
        if(m.blindTicks()>0&&target.isAlive()){
            var state=BLIND.computeIfAbsent(target,Blind::new);state.owners.put(owner,new Grant(owner.serverLevel(),profile,now+m.blindTicks()));refreshBlind(target,state);
            if(target instanceof Mob mob){mob.setTarget(null);mob.getNavigation().stop();}
        }
        if(m.amplifiedTicks()>0){
            var state=AMPLIFIED.computeIfAbsent(owner,Amplification::new);state.grant=new Grant(owner.serverLevel(),profile,now+m.amplifiedTicks());
            long current=now+owner.getData(ModAttachmentTypes.AMPLIFIED.get());if(state.publishedUntil>0&&current>state.publishedUntil+1)state.priorUntil=Math.max(state.priorUntil,current);
            state.publishedUntil=Math.max(now+owner.getData(ModAttachmentTypes.AMPLIFIED.get()),state.grant.until());
            owner.setData(ModAttachmentTypes.AMPLIFIED.get(),(int)(state.publishedUntil-now));GuardianAbilities.sync(owner);
        }
        if(m.boltCharges()>0)SourcePerkBridge.addBoltCharge(owner,m.boltCharges());
        // Precision is an explicit MC top-quarter collision region. It is not
        // a recovered Destiny precision mask or native handoff event.
        if(m.radiantTicks()>0&&point.y>=target.getY()+target.getBbHeight()*.75)
            RADIANT.put(owner,new Grant(owner.serverLevel(),profile,now+SolarPassives.duration(owner,m.radiantTicks())));
        if(m.freezeHits()>0&&target.isAlive()){
            var counters=FREEZE_HITS.computeIfAbsent(target,k->new WeakHashMap<>());var prior=counters.get(owner);
            int count=prior!=null&&valid(owner,prior.grant())?prior.hits()+1:1;
            if(count>=m.freezeHits()){counters.remove(owner);SkillElementCombat.freeze(owner,target,m.freezeTicks());}
            else counters.put(owner,new FreezeHits(new Grant(owner.serverLevel(),profile,now+m.freezeWindowTicks()),count));
        }
    }
    public static double radiantMultiplier(ServerPlayer owner){var grant=RADIANT.get(owner);return grant!=null&&valid(owner,grant)?grant.profile().mechanics().radiantMultiplier():1;}
    static void extendRadiance(ServerPlayer owner,long now){
        var g=RADIANT.get(owner);
        if(g!=null&&valid(owner,g))RADIANT.put(owner,new Grant(g.level(),g.profile(),SolarPassives.extend(g.until(),now)));
    }
    public static boolean radiant(ServerPlayer owner){return radiantMultiplier(owner)>1;}
    private static boolean refreshBlind(LivingEntity target,Blind state){
        long now=target.level().getGameTime();
        long latest=Long.MIN_VALUE;
        for(var it=state.owners.entrySet().iterator();it.hasNext();){
            var entry=it.next();
            var grant=entry.getValue();
            if(!valid(entry.getKey(),grant)||target.level()!=grant.level()||!target.isAlive())it.remove();
            else latest=Math.max(latest,grant.until());
        }
        long currentUntil=now+target.getData(ModAttachmentTypes.ARC_BLIND.get());var external=target.getEffect(MobEffects.BLINDNESS);
        if(state.publishedUntil>0&&currentUntil>state.publishedUntil+1)state.priorUntil=Math.max(state.priorUntil,currentUntil);
        if(state.publishedUntil>0&&external!=null&&now+external.getDuration()>state.publishedUntil+1){state.remember(external,now);}
        if(state.owners.isEmpty()){
            if(Math.abs(now+target.getData(ModAttachmentTypes.ARC_BLIND.get())-state.publishedUntil)<=1)
                target.setData(ModAttachmentTypes.ARC_BLIND.get(),(int)Math.max(0,state.priorUntil-now));
            var current=target.getEffect(MobEffects.BLINDNESS);
            if(current!=null&&current.getAmplifier()==0&&Math.abs(now+current.getDuration()-state.publishedUntil)<=1){
                target.removeEffect(MobEffects.BLINDNESS);
                if(state.priorEffectUntil>now)target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,(int)(state.priorEffectUntil-now),state.priorAmplifier,state.priorAmbient,state.priorVisible,state.priorIcon));
            }
            return false;
        }
        long until=Math.max(latest,Math.max(state.priorUntil,state.priorEffectUntil));
        // Preserve a later external blind instead of replacing its deadline.
        until=Math.max(until,currentUntil);
        if(external!=null)until=Math.max(until,now+external.getDuration());
        state.publishedUntil=until;
        if(currentUntil<until)target.setData(ModAttachmentTypes.ARC_BLIND.get(),(int)(until-now));
        if(external==null||now+external.getDuration()<until)
            target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,(int)Math.max(1,until-now),0,false,false,true));
        return true;
    }
    private static void clearAmplification(ServerPlayer owner,Amplification state){
        long now=owner.level().getGameTime();if(Math.abs(now+owner.getData(ModAttachmentTypes.AMPLIFIED.get())-state.publishedUntil)<=1)
            owner.setData(ModAttachmentTypes.AMPLIFIED.get(),(int)Math.max(0,state.priorUntil-now));
    }
    static void clear(ServerPlayer owner){
        RADIANT.remove(owner);var amplified=AMPLIFIED.remove(owner);if(amplified!=null)clearAmplification(owner,amplified);
        for(var entry:List.copyOf(BLIND.entrySet()))if(entry.getValue().owners.remove(owner)!=null&&!refreshBlind(entry.getKey(),entry.getValue()))BLIND.remove(entry.getKey());
        for(var counters:FREEZE_HITS.values())counters.remove(owner);
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        RADIANT.entrySet().removeIf(e->!valid(e.getKey(),e.getValue()));
        for(var it=AMPLIFIED.entrySet().iterator();it.hasNext();){
            var entry=it.next();
            var owner=entry.getKey();
            var state=entry.getValue();
            if(!valid(owner,state.grant)){it.remove();clearAmplification(owner,state);}
        }
        for(var entry:List.copyOf(BLIND.entrySet()))if(!refreshBlind(entry.getKey(),entry.getValue()))BLIND.remove(entry.getKey());
        FREEZE_HITS.entrySet().removeIf(e->{
            var target=e.getKey();
            for(var it=e.getValue().entrySet().iterator();it.hasNext();){
                var counter=it.next();
                var grant=counter.getValue().grant();
                if(!valid(counter.getKey(),grant)||!target.isAlive()||target.level()!=grant.level())it.remove();
            }
            return e.getValue().isEmpty();
        });
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){BLIND.clear();RADIANT.clear();AMPLIFIED.clear();FREEZE_HITS.clear();}
    private NativeMeleeStatuses(){}
}
