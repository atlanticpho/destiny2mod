package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.network.StasisResponsePacket;
import com.atlanticpho.destiny2mod.ability.StasisPassives;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.component.WeaponElement;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity.Payload;
import java.lang.ref.WeakReference;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Skill-owned elemental statuses. All health, geometry and timing here are MC
 * adapters, not recovered Destiny values. No synthetic weapon/ShotContext is used. */
@EventBusSubscriber(modid="destiny2mod")
public final class SkillElementCombat {
    private static final class Status {
        WeakReference<ServerPlayer> owner;
        ServerLevel level;
        ArmorStat kind;
        int scorch;
        long scorchUntil,volatileUntil,weakenUntil;
        float volatileDamage;
        double volatileRadius;
    }
    private static final class TargetStatuses {
        final Map<ServerPlayer,EnumMap<ArmorStat,Status>> owners=new WeakHashMap<>();
        long nextBurn;
        WeakReference<net.minecraft.world.damagesource.DamageSource> volatileLethal;
    }
    private static final Map<LivingEntity,TargetStatuses> STATUSES=new WeakHashMap<>();
    private static final Map<LivingEntity,Long> IGNITIONS=new WeakHashMap<>();
    private static final Map<net.minecraft.world.damagesource.DamageSource,GuardianElement> SOURCE_ELEMENTS=new WeakHashMap<>();
    public static GuardianElement sourceElement(net.minecraft.world.damagesource.DamageSource source){return SOURCE_ELEMENTS.get(source);}
    private static final class Slow {
        final ServerLevel level;
        final MobEffectInstance prior;
        final long priorUntil;
        long appliedUntil;
        final Map<SlowSource,Long> owners=new HashMap<>();
        Slow(LivingEntity target){level=(ServerLevel)target.level();var effect=target.getEffect(StasisStatusEffects.SLOW);prior=effect==null?null:new MobEffectInstance(effect);priorUntil=effect==null?0:level.getGameTime()+effect.getDuration();}
        long until(){long until=0;for(long value:owners.values())until=Math.max(until,value);return until;}
    }
    private static final Map<LivingEntity,Slow> SLOWS=new WeakHashMap<>();
    private record SlowSource(ServerPlayer owner,ArmorStat kind) {}
    private static boolean emitting;
    private static Status state(ServerPlayer owner,LivingEntity target,ArmorStat kind){
        var group=STATUSES.computeIfAbsent(target,k->new TargetStatuses());
        var channels=group.owners.computeIfAbsent(owner,k->new EnumMap<>(ArmorStat.class));
        var s=channels.computeIfAbsent(kind,k->new Status());
        s.owner=new WeakReference<>(owner);s.level=owner.serverLevel();s.kind=kind;return s;
    }
    private static List<Status> states(LivingEntity target){
        var group=STATUSES.get(target);if(group==null)return List.of();
        var result=new ArrayList<Status>();for(var channels:group.owners.values())result.addAll(channels.values());return result;
    }
    public static int scorchTotal(LivingEntity target){
        int total=0;long now=target.level().getGameTime();
        for(var s:states(target))if(s.scorchUntil>now&&valid(s.owner.get(),target,s))total=Math.min(100,total+s.scorch);
        return total;
    }
    /** Deterministic attribution for one aggregate proc, independent of map iteration. */
    private static boolean stronger(Status candidate,Status current,boolean scorch){
        if(current==null)return true;
        int compare=Double.compare(scorch?candidate.scorch:candidate.volatileDamage,scorch?current.scorch:current.volatileDamage);
        if(compare!=0)return compare>0;
        compare=candidate.owner.get().getUUID().compareTo(current.owner.get().getUUID());
        return compare<0||compare==0&&candidate.kind.ordinal()<current.kind.ordinal();
    }
    public static WeaponElement weaponElement(GuardianElement element){return WeaponElement.valueOf(element.name());}
    public static boolean hurt(ServerPlayer owner,LivingEntity target,ArmorStat kind,GuardianElement element,float damage,Entity direct){
        return hurt(owner,target,kind,element,damage,direct,(NativeSolarGrenadeDamage.Event)null);
    }
    public static boolean hurt(ServerPlayer owner,LivingEntity target,ArmorStat kind,GuardianElement element,float damage,Entity direct,NativeSolarGrenadeDamage.Event grenadeEvent){
        if(!MeleeCombat.enemy(owner,target)||owner.level()!=target.level()||!Float.isFinite(damage)||damage<=0)return false;
        var original=owner.damageSources().indirectMagic(direct,owner);
        var source=new ArmorEffects.AbilityDamageSource(original,kind,true,grenadeEvent);SOURCE_ELEMENTS.put(source,element);
        boolean accepted=target.hurt(source,damage);
        if(accepted){
            SourcePerkBridge.abilityHit(owner,target,kind,true,weaponElement(element));
            if(element==GuardianElement.VOID)VoidPassives.hit(owner,target,kind,emitting,direct);
        }
        return accepted;
    }
    public static boolean hurt(ServerPlayer owner,LivingEntity target,ArmorStat kind,GuardianElement element,float damage,Entity direct,NativeThrowingHammerDamage.Event hammerEvent){
        if(!MeleeCombat.enemy(owner,target)||owner.level()!=target.level()||!Float.isFinite(damage)||damage<=0)return false;
        var original=owner.damageSources().indirectMagic(direct,owner);
        var source=new ArmorEffects.AbilityDamageSource(original,kind,true,hammerEvent);SOURCE_ELEMENTS.put(source,element);
        boolean accepted=target.hurt(source,damage);
        if(accepted)SourcePerkBridge.abilityHit(owner,target,kind,true,weaponElement(element));
        return accepted;
    }
    public static boolean hurt(ServerPlayer owner,LivingEntity target,ArmorStat kind,GuardianElement element,float damage,Entity direct,NativeHammerOfSolDamage.Event hammerOfSolEvent){
        if(!MeleeCombat.enemy(owner,target)||owner.level()!=target.level()||!Float.isFinite(damage)||damage<=0)return false;
        var original=owner.damageSources().indirectMagic(direct,owner);
        var source=new ArmorEffects.AbilityDamageSource(original,kind,true,hammerOfSolEvent);SOURCE_ELEMENTS.put(source,element);
        boolean accepted=target.hurt(source,damage);
        if(accepted)SourcePerkBridge.abilityHit(owner,target,kind,true,weaponElement(element));
        return accepted;
    }
    public static boolean hurt(ServerPlayer owner,LivingEntity target,ArmorStat kind,GuardianElement element,float damage,Entity direct,NativeHammerStrikeDamage.Event hammerStrikeEvent){
        if(!MeleeCombat.enemy(owner,target)||owner.level()!=target.level()||!Float.isFinite(damage)||damage<=0)return false;
        var original=owner.damageSources().indirectMagic(direct,owner);
        var source=new ArmorEffects.AbilityDamageSource(original,kind,true,hammerStrikeEvent);SOURCE_ELEMENTS.put(source,element);
        boolean accepted=target.hurt(source,damage);
        if(accepted)SourcePerkBridge.abilityHit(owner,target,kind,true,weaponElement(element));
        return accepted;
    }
    public static boolean hurt(ServerPlayer owner,LivingEntity target,ArmorStat kind,GuardianElement element,float damage,Entity direct,NativeProximityKnifeDamage.Event proximityKnifeEvent){
        if(!MeleeCombat.enemy(owner,target)||owner.level()!=target.level()||!Float.isFinite(damage)||damage<=0)return false;
        var original=owner.damageSources().indirectMagic(direct,owner);
        var source=new ArmorEffects.AbilityDamageSource(original,kind,true,proximityKnifeEvent);SOURCE_ELEMENTS.put(source,element);
        boolean accepted=target.hurt(source,damage);
        if(accepted)SourcePerkBridge.abilityHit(owner,target,kind,true,weaponElement(element));
        return accepted;
    }
    public static boolean hurt(ServerPlayer owner,LivingEntity target,ArmorStat kind,GuardianElement element,float damage,Entity direct,NativeHunterSolarKnifeDamage.Event hunterSolarKnifeEvent){
        if(!MeleeCombat.enemy(owner,target)||owner.level()!=target.level()||!Float.isFinite(damage)||damage<=0)return false;
        var original=owner.damageSources().indirectMagic(direct,owner);
        var source=new ArmorEffects.AbilityDamageSource(original,kind,true,hunterSolarKnifeEvent);SOURCE_ELEMENTS.put(source,element);
        boolean accepted=target.hurt(source,damage);
        if(accepted)SourcePerkBridge.abilityHit(owner,target,kind,true,weaponElement(element));
        return accepted;
    }
    public static boolean hurt(ServerPlayer owner,LivingEntity target,ArmorStat kind,GuardianElement element,float damage,Entity direct,NativeBurningMaulHitActions.Event maulEvent){
        if(!MeleeCombat.enemy(owner,target)||owner.level()!=target.level()||!Float.isFinite(damage)||damage<=0)return false;
        var original=owner.damageSources().indirectMagic(direct,owner);
        var source=new ArmorEffects.AbilityDamageSource(original,kind,true,maulEvent);SOURCE_ELEMENTS.put(source,element);
        boolean accepted=target.hurt(source,damage);
        if(accepted)SourcePerkBridge.abilityHit(owner,target,kind,true,weaponElement(element));
        return accepted;
    }
    public static boolean scorched(LivingEntity target){return scorchTotal(target)>0;}
    public static void weakenGrenade(ServerPlayer owner,LivingEntity target,int ticks){
        weaken(owner,target,ArmorStat.GRENADE,ticks);
    }
    public static void weaken(ServerPlayer owner,LivingEntity target,ArmorStat kind,int ticks){
        if(ticks<=0||owner.level()!=target.level()||!MeleeCombat.enemy(owner,target))return;
        var status=state(owner,target,kind);
        status.weakenUntil=Math.max(status.weakenUntil,owner.level().getGameTime()+ticks);
        com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.elementalDebuff(owner);
    }
    public static boolean abilityWeakened(LivingEntity target){
        var group=STATUSES.get(target);if(group==null)return false;
        long now=target.level().getGameTime();
        for(var entry:group.owners.entrySet())for(var s:entry.getValue().values())
            if(s.weakenUntil>now&&valid(entry.getKey(),target,s))return true;
        return false;
    }
    public static boolean volatileAtDeath(LivingEntity target,net.minecraft.world.damagesource.DamageSource source){
        var group=STATUSES.get(target);
        return group!=null&&(group.volatileLethal!=null&&group.volatileLethal.get()==source||volatileMarked(target));
    }
    public static boolean grenadeWeakened(LivingEntity target){
        var group=STATUSES.get(target);if(group==null)return false;
        for(var entry:group.owners.entrySet()){
            var status=entry.getValue().get(ArmorStat.GRENADE);
            if(status!=null&&status.weakenUntil>target.level().getGameTime()&&valid(entry.getKey(),target,status))return true;
        }
        return false;
    }
    public static boolean volatileMarked(LivingEntity target){
        long now=target.level().getGameTime();for(var s:states(target))if(s.volatileUntil>now&&valid(s.owner.get(),target,s))return true;return false;
    }
    public static int debuffCount(LivingEntity target){return (scorched(target)?1:0)+(volatileMarked(target)?1:0);}
    public static void scorch(ServerPlayer owner,LivingEntity target,int stacks,ArmorStat kind){
        if(stacks<=0||owner.level()!=target.level()||!MeleeCombat.enemy(owner,target))return;
        boolean first=scorchTotal(target)==0;
        var s=state(owner,target,kind);long now=owner.level().getGameTime();
        if(s.scorchUntil<=now)s.scorch=0;
        s.scorch=Math.min(100,s.scorch+SolarPassives.scorchStacks(owner,stacks));s.scorchUntil=now+80;
        if(first)STATUSES.get(target).nextBurn=now+10;
        SolarPassives.scorched(owner);
        com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.elementalDebuff(owner);
        if(scorchTotal(target)+SourcePerkBridge.weaponScorch(target)>=100)ignite(owner,target,kind);
    }
    public static void ignite(ServerPlayer owner,LivingEntity target,ArmorStat kind){
        if(target==owner||target.level()!=owner.level()||owner.isAlliedTo(target)
            ||target instanceof net.minecraft.world.entity.player.Player other&&!owner.canHarmPlayer(other))return;
        long now=target.level().getGameTime();boolean alreadyEmitted=Objects.equals(IGNITIONS.put(target,now),now);
        // Ignition consumes the target's combined scorch once. Independent
        // ownership affects retirement; it never multiplies explosion count.
        for(var s:states(target))s.scorch=0;
        SourcePerkBridge.consumeScorchForAbility(target);
        if(alreadyEmitted)return;
        // MC radius/damage, independent of any weapon's rarity conversion.
        if(target instanceof com.atlanticpho.destiny2mod.enemy.cabal.CabalEntity cabal)cabal.stagger();
        SolarPassives.ignition(owner,target,kind);
    }
    public static void volatileMark(ServerPlayer owner,LivingEntity target,int ticks,ArmorStat kind){
        if(ticks<=0||owner.level()!=target.level()||!MeleeCombat.enemy(owner,target))return;
        var s=state(owner,target,kind);s.volatileUntil=owner.level().getGameTime()+ticks;s.volatileDamage=5;s.volatileRadius=2.5;
        com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.elementalDebuff(owner);
    }
    public static void slow(ServerPlayer owner,LivingEntity target,int ticks){slow(owner,target,ticks,ArmorStat.MELEE);}
    public static void slow(ServerPlayer owner,LivingEntity target,int ticks,ArmorStat kind){
        if(ticks<=0||!MeleeCombat.enemy(owner,target)||NativeRoamingSupers.stasisImmune(target))return;
        com.atlanticpho.destiny2mod.enemy.fallen.FallenChampion.disrupt(owner,target,null);
        ticks=StasisPassives.slowTicks(owner,ticks);
        StasisPassives.slowed(owner);
        com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.elementalDebuff(owner);
        var s=SLOWS.computeIfAbsent(target,Slow::new);long now=owner.level().getGameTime();
        s.owners.merge(new SlowSource(owner,kind),now+ticks,Math::max);s.appliedUntil=s.until();
        StasisResponsePacket.send(target,StasisResponsePacket.SLOW,s.appliedUntil);
        target.addEffect(new MobEffectInstance(StasisStatusEffects.SLOW,(int)(s.appliedUntil-now),1,false,false,true));
    }
    public static void freeze(ServerPlayer owner,LivingEntity target,int ticks){freeze(owner,target,ticks,ArmorStat.MELEE);}
    public static void freeze(ServerPlayer owner,LivingEntity target,int ticks,ArmorStat kind){if(MeleeCombat.enemy(owner,target)){
        boolean already=StasisCrystalCombat.frozen(target);
        StasisCrystalCombat.freeze(target,ticks,owner,kind);
        if(!already&&StasisCrystalCombat.frozen(target)){StasisPassives.froze(owner,target);com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.elementalDebuff(owner);}
    }}
    public static void apply(ServerPlayer owner,LivingEntity target,Payload p,Vec3 center){
        ArmorStat kind=p.kind().startsWith("super")?ArmorStat.SUPER:p.kind().startsWith("grenade")?ArmorStat.GRENADE:ArmorStat.MELEE;
        boolean wasScorched=SourcePerkBridge.isScorched(target);
        if(!target.isAlive()){
            if(p.igniteScorched()&&wasScorched)ignite(owner,target,kind);
            return;
        }
        if(!MeleeCombat.enemy(owner,target))return;
        if(p.freezeTicks()>0)freeze(owner,target,p.freezeTicks(),kind);
        if(p.slowTicks()>0)slow(owner,target,p.slowTicks(),kind);
        if(p.scorchStacks()>0)scorch(owner,target,p.scorchStacks(),kind);
        if(p.volatileTicks()>0)volatileMark(owner,target,p.volatileTicks(),kind);
        if(p.igniteScorched()&&wasScorched)ignite(owner,target,kind);
        if(p.knockback()>0){
            Vec3 away=target.getBoundingBox().getCenter().subtract(center).normalize();
            if(away.horizontalDistanceSqr()<1e-6)away=owner.getLookAngle();
            target.knockback(p.knockback(),-away.x,-away.z);target.hurtMarked=true;
        }
    }
    public static void splash(ServerPlayer owner,Vec3 center,double radius,float damage,ArmorStat kind,GuardianElement element,Entity direct,LivingEntity except){
        if(radius<=0||damage<=0)return;
        double diameter=2d*radius;
        for(var target:owner.level().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(center,diameter,diameter,diameter),t->t!=except&&MeleeCombat.enemy(owner,t)))
            if(target.getBoundingBox().distanceToSqr(center)<=radius*radius&&MeleeCombat.visible(owner,center,target.getBoundingBox().getCenter()))
                hurt(owner,target,kind,element,damage,direct);
    }
    @SubscribeEvent public static void damage(LivingDamageEvent.Post event){
        if(emitting||event.getNewDamage()<=0)return;
        var target=event.getEntity();long now=target.level().getGameTime();Status s=null;
        for(var candidate:states(target))if(candidate.volatileUntil>now&&valid(candidate.owner.get(),target,candidate)){
            if(stronger(candidate,s,false))s=candidate;
            candidate.volatileUntil=0; // Consume before callbacks; one proc for this target/event.
        }
        if(s==null)return;var owner=s.owner.get();
        // Post-damage consumes the mark before LivingDeathEvent. Keep the
        // lethal hit identity, never a grace period for unrelated attacks.
        if(target.getHealth()<=0)STATUSES.get(target).volatileLethal=new WeakReference<>(event.getSource());
        emitting=true;
        try{
            var center=target.getBoundingBox().getCenter();
            VoidPassives.detonation(owner,center);
            splash(owner,center,s.volatileRadius,s.volatileDamage,s.kind,GuardianElement.VOID,null,target);
        }
        finally{emitting=false;}
    }
    private static boolean valid(ServerPlayer owner,LivingEntity target,Status s){
        return owner!=null&&owner.isAlive()&&!owner.isRemoved()&&!owner.hasDisconnected()
            &&(owner.server.getPlayerList().getPlayer(owner.getUUID())==null||owner.server.getPlayerList().getPlayer(owner.getUUID())==owner)
            &&owner.level()==s.level&&target.level()==s.level&&target!=owner&&!target.isSpectator()&&!owner.isAlliedTo(target)
            &&(!(target instanceof net.minecraft.world.entity.player.Player other)||owner.canHarmPlayer(other));
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        for(var entry:List.copyOf(STATUSES.entrySet())){
            var target=entry.getKey();var group=entry.getValue();
            if(!target.isAlive()||target.isRemoved()){STATUSES.remove(target);continue;}
            long now=target.level().getGameTime();
            group.owners.entrySet().removeIf(e->{e.getValue().values().removeIf(s->{
                if(!valid(e.getKey(),target,s))return true;
                if(s.scorchUntil<=now)s.scorch=0;
                return s.scorch==0&&s.volatileUntil<=now&&s.weakenUntil<=now;
            });return e.getValue().isEmpty();});
            int total=0;Status producer=null;
            for(var s:states(target))if(s.scorch>0){total=Math.min(100,total+s.scorch);if(stronger(s,producer,true))producer=s;}
            if(total>0&&now>=group.nextBurn){
                group.nextBurn=now+10;var owner=producer.owner.get();
                // One burn at the original cadence and combined-stack cap.
                // The strongest contribution supplies attribution/armor stat;
                // more channels cannot create extra ticks or base damage.
                float damage=Math.min((.3f+total*.012f)*ArmorStatRules.damage(producer.kind,ArmorEffects.value(owner,producer.kind)),Math.max(0,target.getHealth()-.1f));
                if(damage>0)target.hurt(new SkillScorchDamageSource(owner.damageSources().indirectMagic(null,owner)),damage);
            }
            if(group.owners.isEmpty())STATUSES.remove(target);
        }
        for(var entry:List.copyOf(SLOWS.entrySet())){
            var target=entry.getKey();var s=entry.getValue();long now=target.level().getGameTime();
            s.owners.entrySet().removeIf(e->!e.getKey().owner().isAlive()||e.getKey().owner().isRemoved()||e.getKey().owner().serverLevel()!=s.level||e.getValue()<=now);
            if(target.isRemoved()||target.level()!=s.level||s.until()<=now){SLOWS.remove(target);restoreSlow(target,s);}else shortenSlow(target,s);
        }
    }
    public static final class SkillScorchDamageSource extends net.minecraft.world.damagesource.DamageSource {
        private SkillScorchDamageSource(net.minecraft.world.damagesource.DamageSource original){super(original.typeHolder(),original.getDirectEntity(),original.getEntity(),original.getSourcePosition());}
    }
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST) public static void nonlethal(LivingDamageEvent.Pre event){
        if(event.getSource() instanceof SkillScorchDamageSource)event.setNewDamage(Math.min(event.getNewDamage(),Math.max(0,event.getEntity().getHealth()-.1f)));
    }
    private static void shortenSlow(LivingEntity target,Slow s){
        long until=s.until();
        if(until==s.appliedUntil||target.level()!=s.level)return;
        long now=s.level.getGameTime();
        var effect=target.getEffect(StasisStatusEffects.SLOW);
        if(effect!=null&&effect.getAmplifier()==1&&Math.abs(effect.getDuration()-(s.appliedUntil-now))<=1){
            target.removeEffect(StasisStatusEffects.SLOW);
            target.addEffect(new MobEffectInstance(StasisStatusEffects.SLOW,(int)(until-now),1,false,false,true));
        }
        s.appliedUntil=until;
        StasisResponsePacket.send(target,StasisResponsePacket.SLOW,until);
    }
    private static void restoreSlow(LivingEntity target,Slow s){
        if(target.level()==s.level)StasisResponsePacket.send(target,StasisResponsePacket.CLEAR_SLOW,0);
        var effect=target.getEffect(StasisStatusEffects.SLOW);long now=target.level().getGameTime();
        if(effect!=null&&effect.getAmplifier()==1&&Math.abs(effect.getDuration()-(s.appliedUntil-now))<=1){
            target.removeEffect(StasisStatusEffects.SLOW);
            if(s.prior!=null&&s.priorUntil>now)target.addEffect(new MobEffectInstance(StasisStatusEffects.SLOW,(int)(s.priorUntil-now),s.prior.getAmplifier(),s.prior.isAmbient(),s.prior.isVisible(),s.prior.showIcon()));
        }
    }
    public static void clear(ServerPlayer owner){
        SourcePerkBridge.clearAbilitySuppression(owner);
        STATUSES.entrySet().removeIf(e->{e.getValue().owners.remove(owner);return e.getValue().owners.isEmpty();});
        StasisCrystalCombat.clearOwned(owner);
        java.util.function.Predicate<SlowSource> owned=source->source.owner()==owner;
        for(var entry:List.copyOf(SLOWS.entrySet())){
            var target=entry.getKey();var s=entry.getValue();if(!s.owners.keySet().removeIf(owned))continue;
            if(s.until()<=target.level().getGameTime()){SLOWS.remove(target);restoreSlow(target,s);}else shortenSlow(target,s);
        }
    }
    /** Retire one ability channel without removing another channel's statuses. */
    public static void clear(ServerPlayer owner,ArmorStat kind){
        SourcePerkBridge.clearAbilitySuppression(owner,kind);
        STATUSES.entrySet().removeIf(e->{var channels=e.getValue().owners.get(owner);
            if(channels!=null){channels.remove(kind);if(channels.isEmpty())e.getValue().owners.remove(owner);}return e.getValue().owners.isEmpty();});
        StasisCrystalCombat.clearOwned(owner,kind);
        var channel=new SlowSource(owner,kind);
        for(var entry:List.copyOf(SLOWS.entrySet())){
            var target=entry.getKey();var state=entry.getValue();
            if(state.owners.remove(channel)==null)continue;
            if(state.until()<=target.level().getGameTime()){SLOWS.remove(target);restoreSlow(target,state);}else shortenSlow(target,state);
        }
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){STATUSES.clear();IGNITIONS.clear();SLOWS.clear();SOURCE_ELEMENTS.clear();emitting=false;}
    private SkillElementCombat(){}
}
