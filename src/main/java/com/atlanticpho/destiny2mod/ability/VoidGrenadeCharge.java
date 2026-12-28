package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.VoidChargeState;
import com.atlanticpho.destiny2mod.network.VoidGrenadeHand;
import com.atlanticpho.destiny2mod.network.VoidGrenadeHand.Stage;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** MC hold times, drain and damage. Read the selected grenade behaviour directly. */
@EventBusSubscriber(modid="destiny2mod")
public final class VoidGrenadeCharge {
    public static final int START=11,RELEASE=12,CANCEL=13;
    public static final long SHIELD=1602994571L,CHAOS=2321824285L;
    private static final int ARM=6,FULL=20,DRAIN=80;
    enum Mode { VORTEX, SCATTER, AXION, BLAST }
    private static Mode overcharge(NativeGrenadeGameplay.Profile profile){
        return switch(profile.behaviour()){
            case "vortex" -> Mode.VORTEX;
            case "axion" -> Mode.AXION;
            case "scatter" -> Mode.SCATTER;
            case "magnetic","wall","spike","suppressor" -> Mode.BLAST;
            default -> null;
        };
    }
    private static final class Hold {
        final ServerLevel level;
        final NativeGrenadeGameplay.Profile profile;
        final long start;
        final boolean titan;
        final long cast=GuardianElementFx.nextId();
        Stage shown=Stage.END;
        VoidGrenadeHand packet(ServerPlayer p){
            return new VoidGrenadeHand(p.getId(),p.getUUID(),cast,profile.inventoryHash(),shown);
        }
        void show(ServerPlayer p,Stage stage){
            if(shown==stage)return;
            shown=stage;
            if(!p.hasDisconnected()&&GuardianPlayerInstances.canPublish(p))
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,packet(p));
        }
        float blocked;
        int paid;
        Hold(ServerPlayer p,NativeGrenadeGameplay.Profile profile,boolean titan){
            level=p.serverLevel();start=level.getGameTime();this.profile=profile;this.titan=titan;
        }
        long age(){return level.getGameTime()-start;}
    }
    private static final Map<ServerPlayer,Hold> HOLDS=new IdentityHashMap<>();
    // While a grenade is ready this counts down the spare. Once both have been
    // spent the ordinary cooldown runs first and this stores the queued charge.
    private static final Map<ServerPlayer,Integer> RESERVE=new IdentityHashMap<>();
    public static boolean equipped(GuardianLoadout l){
        return l!=null&&l.element()==GuardianElement.VOID&&(chaos(l)||l.guardianClass()==GuardianClass.TITAN&&l.aspects().contains(SHIELD));
    }
    private static boolean chaos(GuardianLoadout l){
        return l!=null&&l.guardianClass()==GuardianClass.WARLOCK&&l.aspects().contains(CHAOS);
    }
    static int spend(ServerPlayer p,NativeGrenadeGameplay.Profile profile,Mode mode){
        int cost=profile.cooldownTicks();
        if(profile.element()!=GuardianElement.VOID||!chaos(VoidPassives.active(p)))return cost;
        if(mode==Mode.BLAST)cost=cost*3/4;
        return spendDouble(p,cost);
    }
    static int spendDouble(ServerPlayer p,int cost){
        var prior=RESERVE.put(p,cost);
        return prior==null?0:prior;
    }
    static void recharge(ServerPlayer p,int amount){
        var left=RESERVE.get(p);
        if(left==null)return;
        if(left<=amount)RESERVE.remove(p);else RESERVE.put(p,left-amount);
    }
    static int reserveTicks(ServerPlayer p){return RESERVE.getOrDefault(p,0);}
    static boolean spareCharging(ServerPlayer p){return RESERVE.containsKey(p);}
    static boolean holding(ServerPlayer p){return HOLDS.containsKey(p);}
    static boolean free(ServerPlayer p){
        return NativeMeleeAnimations.eligible(p)&&!GuardianSlideEvents.isSliding(p)
            &&p.getData(ModAttachmentTypes.ARC_BUSY.get())<=0&&p.getData(ModAttachmentTypes.ABILITY_CAST.get())<=0
            &&p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())<=0;
    }
    private static boolean valid(ServerPlayer p,Hold hold){
        var l=VoidPassives.active(p);
        if(!equipped(l)||hold.level!=p.serverLevel()||hold.titan==chaos(l)||!free(p))return false;
        var options=NativeGrenadeAnimations.options(l.guardianClass(),l.element());
        return options.get(NativeGrenadeAnimations.choice(p,l)).inventoryHash()==hold.profile.inventoryHash();
    }
    private static Hold endHold(ServerPlayer p){
        var hold=HOLDS.remove(p);
        if(hold!=null){hold.show(p,Stage.END);if(hold.titan)VoidAspectRuntime.stop(hold.cast);}
        return hold;
    }
    @SubscribeEvent public static void track(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking event){
        if(event.getTarget() instanceof ServerPlayer owner&&event.getEntity() instanceof ServerPlayer viewer){
            var hold=HOLDS.get(owner);
            if(hold!=null&&hold.shown!=Stage.END&&viewer.connection.hasChannel(VoidGrenadeHand.TYPE))
                NetworkHandler.sendToClientPlayer(hold.packet(owner),viewer);
        }
    }
    static boolean request(ServerPlayer p,int slot){
        if(slot==CANCEL){
            var hold=HOLDS.remove(p);
            if(hold!=null&&hold.titan)VoidAspectRuntime.stop(hold.cast);
            if(hold!=null&&hold.shown!=Stage.END)hold.show(p,Stage.CANCEL);
            return true;
        }
        if(slot==RELEASE){
            var hold=endHold(p);
            if(hold!=null&&valid(p,hold)){
                if(hold.paid>0)blast(p,hold);
                else NativeGrenadeAnimations.throwSelected(p,!hold.titan&&hold.age()>=FULL?
                    overcharge(hold.profile):null);
            }
            return true;
        }
        if(HOLDS.containsKey(p))return true;
        if(slot!=START)return false;
        var l=VoidPassives.active(p);
        if(!equipped(l)||!free(p))return true;
        var selected=NativeGrenadeAnimations.selected(p);
        if(selected==null||!com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning.allowAbilityRequest(p,1))return true;
        var profile=NativeGrenadeGameplay.profile(selected.inventoryHash());
        if(NativeGrenadeGameplay.ready(p,profile))HOLDS.put(p,new Hold(p,profile,!chaos(l)));
        return true;
    }
    private static final Map<ServerPlayer,VoidChargeState> PUBLISHED=new IdentityHashMap<>();
    private static void publish(ServerPlayer p){
        var hold=HOLDS.get(p);
        boolean spare=RESERVE.containsKey(p);
        var prior=PUBLISHED.get(p);
        int progress=0;
        if(hold!=null&&hold.age()>=ARM){
            if(hold.titan)progress=-(DRAIN-hold.paid)*100/DRAIN;
            else progress=(int)Math.min(FULL,hold.age())*100/FULL;
        }
        if(progress==0&&!spare){
            if(prior==null)return;
            PUBLISHED.remove(p);
            if(GuardianPlayerInstances.canPublish(p)&&!p.hasDisconnected())NetworkHandler.sendToClientPlayer(VoidChargeState.IDLE,p);
        }else if(prior==null||prior.progress()!=progress||prior.spareCharging()!=spare){
            var next=new VoidChargeState(progress,spare);
            PUBLISHED.put(p,next);
            NetworkHandler.sendToClientPlayer(next,p);
        }
    }
    static void tick(ServerPlayer p){
        if(HOLDS.containsKey(p))advance(p);
        publish(p);
    }
    private static void advance(ServerPlayer p){
        var hold=HOLDS.get(p);
        if(hold==null)return;
        if(!valid(p,hold)){endHold(p);return;}
        long age=hold.age();
        if(age<ARM)return;
        if(!hold.titan){
            boolean blast=overcharge(hold.profile)==Mode.BLAST;
            hold.show(p,blast?(age>=FULL?Stage.BLAST_READY:Stage.BLAST):(age>=FULL?Stage.CHARGED:Stage.CHARGE));
            return;
        }
        int used=(int)Math.min(DRAIN,age-ARM+1);
        if(used<=hold.paid)return;
        if(hold.paid==0){
            VoidAspectRuntime.show(p,hold.cast,com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.GUARD,
                    hold.start+ARM+DRAIN,p.getEyePosition(),p.getLookAngle(),-1,0);
            SourcePerkBridge.abilityUsed(p,"grenade",SkillElementCombat.weaponElement(GuardianElement.VOID));
        }
        int pulses=(used+4)/5-(hold.paid+4)/5;
        // B7090D60 is enable_grenade_consume on the Warlock action graph.
        // Paying Unbreakable's guard cost never activates that actor.
        hold.paid=used;
        p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),Math.max(1,hold.profile.cooldownTicks()*used/DRAIN));
        if(pulses>0){
            SourcePerkBridge.addAbilityOvershield(p,ArmorStat.GRENADE,4*pulses,100);
            for(var mob:p.serverLevel().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(10),
                m->MeleeCombat.enemy(p,m)&&p.hasLineOfSight(m))){
                if(front(p,mob,2))disorient(mob);
                else if(mob.canAttack(p)&&mob.getTarget()!=p)mob.setTarget(p);
            }
            ArcAbilities.sync(p);
        }
        if(used==DRAIN){endHold(p);blast(p,hold);}
    }
    @SubscribeEvent(priority=EventPriority.HIGH)
    public static void guard(LivingIncomingDamageEvent event){
        if(event.isCanceled()||!(event.getEntity() instanceof ServerPlayer p))return;
        var hold=HOLDS.get(p);
        if(hold==null||hold.paid==0||!valid(p,hold)||event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_SHIELD))return;
        Vec3 source=event.getSource().getSourcePosition();
        if(source==null||source.subtract(p.position()).normalize().dot(p.getLookAngle())<.25)return;
        float blocked=event.getAmount()*.70f;
        hold.blocked+=blocked;event.setAmount(event.getAmount()-blocked);
        VoidAspectRuntime.flash(p,com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.BLOCK,7,
                p.getEyePosition(),p.getLookAngle(),-1,Math.min(1,hold.blocked/30));
    }
    private static boolean front(ServerPlayer p,LivingEntity target,int radius){
        var delta=target.getBoundingBox().getCenter().subtract(p.getEyePosition());
        return delta.lengthSqr()<=radius*radius&&delta.normalize().dot(p.getLookAngle())>.45;
    }
    private static void disorient(Mob mob){
        mob.setTarget(null);mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,40,3));
        mob.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,40));
    }
    static void chaosBlast(ServerPlayer p){blast(p,null);}
    private static void blast(ServerPlayer p,Hold shield){
        float damage=shield==null?24:10+Math.min(30,shield.blocked);
        if(shield!=null)VoidAspectRuntime.flash(p,com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.WAVE,14,
                p.getEyePosition(),p.getLookAngle(),-1,Math.min(1,shield.blocked/30));
        for(var target:p.serverLevel().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(6),
                m->MeleeCombat.enemy(p,m)&&front(p,m,6)&&p.hasLineOfSight(m))){
            if(shield!=null)disorient(target);
            if(SkillElementCombat.hurt(p,target,ArmorStat.GRENADE,GuardianElement.VOID,damage,null)
                &&shield!=null&&!target.isAlive())VoidPassives.ambushKill(p);
        }
    }
    static void changed(ServerPlayer p,GuardianLoadout next){
        if(!equipped(next))endHold(p);
        if(!chaos(next)&&!next.aspects().contains(ArcPassives.TOUCH))retireReserve(p);
        if(!next.aspects().contains(SHIELD))SourcePerkBridge.clearAbilityOvershield(p,ArmorStat.GRENADE);
    }
    static void retireReserve(ServerPlayer p){
        Integer debt=RESERVE.remove(p);
        if(debt!=null&&p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==0){
            p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),debt);ArcAbilities.sync(p);
        }
    }
    static void clear(ServerPlayer p){
        endHold(p);retireReserve(p);publish(p);SourcePerkBridge.clearAbilityOvershield(p,ArmorStat.GRENADE);
    }
    static void stopped(){HOLDS.clear();RESERVE.clear();PUBLISHED.clear();}
    private VoidGrenadeCharge(){}
}
