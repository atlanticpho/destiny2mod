package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.SkillElementCombat;
import com.atlanticpho.destiny2mod.combat.SourcePerkBridge;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import java.util.*;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.VoidCloakPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Inventory meanings and stat deltas follow the bundled catalogue. Durations,
 * radii, health and energy are MC tuning. No native VFX or clock implied. */
@EventBusSubscriber(modid="destiny2mod")
public final class VoidPassives {
    private static final long STEP=187655373L, DEMOLITION=1602994568L, FEED=2321824284L;
    private static final long BASTION=1602994569L,POCKET=2299867342L;
    public static final long SIPHON=2321824286L;
    private static final Set<ServerPlayer> PRIMED=Collections.newSetFromMap(new IdentityHashMap<>());
    private static final long PROVISION=2272984664L, EXPULSION=2272984665L, REMNANTS=2272984666L,
        EXCHANGE=2272984667L, UNDERMINING=2272984668L;
    private static final long REPRISAL=2272984669L,LEECHING=2272984670L,PERSISTENCE=2272984671L,VIGILANCE=3854948621L;
    private static final int STEP_TICKS=100, DEVOUR_TICKS=200;
    private record Step(MobEffectInstance effect,long until,long source) {}
    private static final Map<ServerPlayer,Step> STEPS=new IdentityHashMap<>();
    private static final Map<ServerPlayer,Long> DEVOUR=new IdentityHashMap<>();
    private static final Set<ServerPlayer> EXPLODING=Collections.newSetFromMap(new IdentityHashMap<>());

    static GuardianLoadout active(ServerPlayer owner){
        var l=owner.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        return l.element()==GuardianElement.VOID&&l.guardianClass()==owner.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())
            &&owner.getData(ModAttachmentTypes.CLASS_CHOSEN.get())&&owner.isAlive()&&!owner.isRemoved()
            &&!owner.isSpectator()&&!owner.hasDisconnected()&&GuardianPlayerInstances.canPublish(owner)?l:null;
    }

    public static void applyStats(Player p,List<Integer> totals){
        var l=p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        if(l.element()==GuardianElement.VOID&&l.guardianClass()==p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())){
            int loss=l.fragments().contains(PERSISTENCE)?10:0;
            int dilation=l.fragments().contains(VoidKeywords.DILATION)?10:0;
            totals.set(ArmorStat.HEALTH.ordinal(),applyStat(p,l,ArmorStat.HEALTH,totals.get(ArmorStat.HEALTH.ordinal()),loss,dilation));
            totals.set(ArmorStat.CLASS.ordinal(),applyStat(p,l,ArmorStat.CLASS,totals.get(ArmorStat.CLASS.ordinal()),loss,dilation));
            totals.set(ArmorStat.WEAPONS.ordinal(),applyStat(p,l,ArmorStat.WEAPONS,totals.get(ArmorStat.WEAPONS.ordinal()),loss,dilation));
            totals.set(ArmorStat.GRENADE.ordinal(),applyStat(p,l,ArmorStat.GRENADE,totals.get(ArmorStat.GRENADE.ordinal()),loss,dilation));
            totals.set(ArmorStat.MELEE.ordinal(),applyStat(p,l,ArmorStat.MELEE,totals.get(ArmorStat.MELEE.ordinal()),loss,dilation));
            totals.set(ArmorStat.SUPER.ordinal(),applyStat(p,l,ArmorStat.SUPER,totals.get(ArmorStat.SUPER.ordinal()),loss,dilation));
        }
    }
    public static int applyStat(Player p,GuardianLoadout l,ArmorStat stat,int value){
        int loss=(stat==ArmorStat.HEALTH||stat==ArmorStat.WEAPONS||stat==ArmorStat.CLASS)&&l.fragments().contains(PERSISTENCE)?10:0;
        int dilation=(stat==ArmorStat.WEAPONS||stat==ArmorStat.SUPER)&&l.fragments().contains(VoidKeywords.DILATION)?10:0;
        return applyStat(p,l,stat,value,loss,dilation);
    }
    private static int applyStat(Player p,GuardianLoadout l,ArmorStat stat,int value,int loss,int dilation){
        var f=l.fragments();
        int delta=switch(stat){
            case HEALTH -> (f.contains(LEECHING)?10:0)-loss;
            case CLASS -> (f.contains(VoidFinisher.OBSCURITY)?10:0)-loss-(f.contains(VoidKeywords.STARVATION)?10:0);
            case WEAPONS -> dilation+(f.contains(VoidKeywords.DOMINEERING)&&p.hasEffect(VoidStatusEffects.DOMINANCE)?30:0)-loss;
            case GRENADE -> (f.contains(PROVISION)?10:0)-(f.contains(UNDERMINING)?10:0)+(f.contains(VoidKeywords.DOMINEERING)?10:0);
            case MELEE -> (f.contains(EXCHANGE)?10:0)+(f.contains(VoidKeywords.INSTABILITY)?10:0);
            case SUPER -> dilation+(f.contains(EXPULSION)?10:0);
        };
        return Math.clamp(value+delta,0,200);
    }
    /** Resolve at grant time on the recipient. Do not rescale a running buff on a loadout edit. */
    public static int buffTicks(ServerPlayer recipient,int ticks){
        var l=active(recipient);
        return l!=null&&l.fragments().contains(PERSISTENCE)?ticks+ticks/2:ticks;
    }
    static void dodge(ServerPlayer owner){
        var l=active(owner);
        if(l==null||l.guardianClass()!=GuardianClass.HUNTER||!l.aspects().contains(STEP))return;
        invisible(owner,false);
    }
    static void invisible(ServerPlayer owner,boolean stylish){
        grantInvisibility(owner,stylish?VoidKeywords.STYLISH:STEP);
    }
    static void grantInvisibility(ServerPlayer owner,long source){
        // Do not take ownership of a potion or Spectral Blades effect.
        var prior=STEPS.get(owner);
        int duration=buffTicks(owner,STEP_TICKS);
        if(source==VoidKeywords.STYLISH)owner.addEffect(new MobEffectInstance(VoidStatusEffects.SIGHT,duration,0,false,false,false));
        if(owner.hasEffect(MobEffects.INVISIBILITY)&&(prior==null||owner.getEffect(MobEffects.INVISIBILITY)!=prior.effect()))return;
        removeStep(owner);
        var effect=new MobEffectInstance(MobEffects.INVISIBILITY,duration,0,false,false,true);
        if(owner.addEffect(effect))STEPS.put(owner,new Step(effect,owner.level().getGameTime()+duration,source));
    }
    private static void removeStep(ServerPlayer owner){
        var step=STEPS.remove(owner);
        if(step!=null&&owner.getEffect(MobEffects.INVISIBILITY)==step.effect()&&step.effect().getAmplifier()==0
            &&step.effect().getDuration()<=step.until()-owner.level().getGameTime()+1)
            owner.removeEffect(MobEffects.INVISIBILITY);
    }
    static boolean voidBuff(ServerPlayer owner){
        return STEPS.containsKey(owner)||DEVOUR.getOrDefault(owner,0L)>owner.level().getGameTime()
            ||SourcePerkBridge.overshieldAmount(owner)>0;
    }
    static void ambushKill(ServerPlayer owner){
        DEVOUR.put(owner,owner.level().getGameTime()+buffTicks(owner,DEVOUR_TICKS));
    }
    private static boolean bastion(ServerPlayer owner){
        var l=active(owner);
        return l!=null&&l.guardianClass()==GuardianClass.TITAN&&l.aspects().contains(BASTION);
    }
    static void bastionCast(ServerPlayer owner,BarricadeEntity wall){
        if(!bastion(owner))return;
        if(wall!=null){
            wall.bastion=true;
            SourcePerkBridge.addAbilityOvershield(owner,ArmorStat.CLASS,45,200);
        }
        for(var ally:owner.serverLevel().players())if(ally!=owner&&ally.distanceToSqr(owner)<=100
            &&NativeGrenadeGameplay.healingAlly(owner,ally))
            SourcePerkBridge.addAbilityOvershield(ally,wall==null?ArmorStat.SUPER:ArmorStat.CLASS,45,200);
    }
    static void bastionPulse(ServerPlayer owner,BarricadeEntity wall){
        if(!wall.bastion||wall.tickCount==0||wall.tickCount%10!=0)return;
        if(wall.level()!=owner.level()||!bastion(owner)){wall.bastion=false;return;}
        replenish(owner,wall);
        double halfWidth=wall.wallWidth()/2;
        double radiusSquared=25+halfWidth*halfWidth+1.5*1.5;
        for(var ally:owner.serverLevel().players())if(ally!=owner&&ally.distanceToSqr(wall)<=radiusSquared&&NativeGrenadeGameplay.healingAlly(owner,ally))replenish(ally,wall);
    }
    private static void replenish(ServerPlayer ally,BarricadeEntity wall){
        var local=BarricadeGeometry.local(ally.position(),wall.position(),wall.getYRot());
        if(local.z<0&&local.z>=-5&&Math.abs(local.x)<=wall.wallWidth()/2&&Math.abs(local.y)<=1.5)
            SourcePerkBridge.addAbilityOvershield(ally,ArmorStat.CLASS,5,200);
    }
    public static boolean siphonEquipped(GuardianLoadout l){
        return l!=null&&l.guardianClass()==GuardianClass.WARLOCK&&l.element()==GuardianElement.VOID&&l.aspects().contains(SIPHON);
    }
    public static boolean siphonReady(ServerPlayer p){return PRIMED.contains(p);}
    private record Drain(long id,long start,net.minecraft.server.level.ServerLevel level){}
    private static final Map<ServerPlayer,Drain> DRAINS=new IdentityHashMap<>();
    static boolean draining(ServerPlayer p){return DRAINS.containsKey(p);}
    static boolean siphon(ServerPlayer p,NativeMeleeAnimations.Entry entry){
        if(entry.inventoryHash()!=POCKET||!PRIMED.contains(p)||!siphonEquipped(active(p)))return false;
        if(!VoidGrenadeCharge.free(p)||VoidGrenadeCharge.holding(p)||draining(p))return true;
        PRIMED.remove(p);
        var drain=new Drain(GuardianElementFx.nextId(),p.level().getGameTime(),p.serverLevel());
        DRAINS.put(p,drain);
        VoidAspectRuntime.show(p,drain.id,com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.SIPHON,
                drain.start+30,p.getEyePosition(),p.getLookAngle(),-1,0);
        GuardianAbilities.sync(p);
        return true;
    }
    private static void stopDrain(ServerPlayer p){
        var drain=DRAINS.remove(p);if(drain!=null)VoidAspectRuntime.stop(drain.id);
    }
    private static void pulse(ServerPlayer p){
        var drain=DRAINS.get(p);if(drain==null)return;
        long age=p.level().getGameTime()-drain.start;
        if(age>=30||drain.level!=p.level()||!p.isAlive()||!siphonEquipped(active(p))||!VoidGrenadeCharge.free(p)){
            stopDrain(p);return;
        }
        // MC channel. Split the previous per-target budget across three independent cone queries.
        if(age!=3&&age!=14&&age!=25)return;
        Vec3 eye=p.getEyePosition(),forward=p.getLookAngle();int hits=0;
        for(var target:p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(8),e->MeleeCombat.enemy(p,e))){
            var center=target.getBoundingBox().getCenter();var offset=center.subtract(eye);
            if(offset.lengthSqr()>64||forward.dot(offset.normalize())<.70710678||!MeleeCombat.visible(p,eye,center))continue;
            if(!SkillElementCombat.hurt(p,target,ArmorStat.MELEE,GuardianElement.VOID,
                    7f/3,p))continue;
            if(DRAINS.get(p)!=drain)return;
            VoidAspectRuntime.link(p,eye,target,true,(int)Math.min(11,30-age));hits++;
        }
        if(hits>0){
            SourcePerkBridge.addAbilityOvershield(p,ArmorStat.MELEE,5*hits,200);
            int left=p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get());
            p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),Math.max(0,left-20*hits));
            GuardianAbilities.sync(p);
        }
    }
    static boolean remnants(ServerPlayer owner){
        var l=active(owner);
        return l!=null&&l.fragments().contains(REMNANTS);
    }
    /** Invoked only after a real Void hit has been accepted. A volatile splash
     * may propagate marks, but cannot grant another grenade impact reward. */
    public static void hit(ServerPlayer owner,LivingEntity target,ArmorStat kind,boolean volatileSplash,net.minecraft.world.entity.Entity direct){
        var l=active(owner);
        if(l==null||owner.level()!=target.level())return;
        if(kind==ArmorStat.MELEE&&!volatileSplash&&siphonEquipped(l)&&direct instanceof GuardianSkillProjectileEntity projectile
            &&projectile.getOwner()==owner&&projectile.inventoryHash()==POCKET&&PRIMED.add(owner))ArcAbilities.sync(owner);
        if(l.guardianClass()==GuardianClass.TITAN&&l.aspects().contains(DEMOLITION)&&target.isAlive())
            SkillElementCombat.volatileMark(owner,target,120,kind);
        if(kind!=ArmorStat.GRENADE||volatileSplash||EXPLODING.contains(owner))return;
        if(l.fragments().contains(UNDERMINING)&&target.isAlive())SkillElementCombat.weakenGrenade(owner,target,100);
        if(l.fragments().contains(PROVISION))NativeMeleeGameplay.refundTicks(owner,60);
    }
    public static void detonation(ServerPlayer owner,Vec3 center){
        var l=active(owner);
        if(l==null||l.guardianClass()!=GuardianClass.TITAN||!l.aspects().contains(DEMOLITION)
            ||owner.distanceToSqr(center)>100)return;
        owner.heal(4);
        for(var ally:owner.serverLevel().players())if(ally!=owner&&ally.distanceToSqr(center)<=100
            &&NativeGrenadeGameplay.healingAlly(owner,ally))ally.heal(4);
    }
    public static boolean harvest(ServerPlayer p,LivingEntity target){
        var l=active(p);
        return l!=null&&l.fragments().contains(VoidKeywords.HARVEST)&&target.level()==p.level()
            &&!target.isSpectator()&&VoidKeywords.weakened(target);
    }
    public static boolean starvation(ServerPlayer p){
        var l=active(p);
        return l!=null&&l.fragments().contains(VoidKeywords.STARVATION);
    }
    public static void orbCollected(ServerPlayer p){
        if(!starvation(p))return;
        ambushKill(p);
        if(p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).aspects().contains(FEED))p.heal(p.getMaxHealth());
        else p.heal(6);
    }
    public static boolean devouring(ServerPlayer p){return DEVOUR.getOrDefault(p,0L)>p.level().getGameTime();}
    public static boolean collectBreach(ServerPlayer p,boolean devour){
        if(active(p)==null||!devour&&p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())<=0)return false;
        classEnergy(p,100);
        if(devour)orbCollected(p);
        com.atlanticpho.destiny2mod.perk.RollEffects.breach(p);
        com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.elementalPickup(p,com.atlanticpho.destiny2mod.component.WeaponElement.VOID);
        return true;
    }
    static void classEnergy(ServerPlayer owner,int ticks){
        int left=owner.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get());
        if(left<=0)return;
        owner.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),Math.max(0,left-ticks));
        GuardianAbilities.sync(owner);
    }
    static void grenadeEnergy(ServerPlayer owner,int ticks){
        int left=owner.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get());
        if(ticks>left)VoidGrenadeCharge.recharge(owner,ticks-left);
        if(left<=0)return;
        owner.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),Math.max(0,left-ticks));
        ArcAbilities.sync(owner);
    }
    private static boolean nearbyCombatant(ServerPlayer owner,LivingEntity e){
        return (e instanceof net.minecraft.world.entity.Mob||e instanceof Player)&&owner.distanceToSqr(e)<=64;
    }
    private static boolean surrounded(ServerPlayer owner,LivingEntity victim){
        // The death callback can run after the victim has ceased to be alive.
        int count=nearbyCombatant(owner,victim)?1:0;
        for(var enemy:owner.level().getEntitiesOfClass(LivingEntity.class,owner.getBoundingBox().inflate(8),
                e->e!=victim&&nearbyCombatant(owner,e)&&MeleeCombat.enemy(owner,e))){
            if(++count>=3)return true;
        }
        return false;
    }
    private static void regenerate(ServerPlayer player){
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION,80,0,false,false,true));
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void killed(LivingDeathEvent event){
        if(event.isCanceled()||!(event.getSource().getEntity() instanceof ServerPlayer owner))return;
        var l=active(owner);var victim=event.getEntity();
        VoidProwl.killed(owner,victim);
        if(l==null||victim==owner||victim.level()!=owner.level()||owner.isAlliedTo(victim)||victim.isSpectator()
            ||victim instanceof Player other&&!owner.canHarmPlayer(other))return;
        var source=event.getSource();
        var ability=source instanceof ArmorEffects.AbilityDamageSource a?a:null;
        boolean skill=ability!=null&&ability.powered&&SkillElementCombat.sourceElement(source)==GuardianElement.VOID;
        long now=owner.level().getGameTime();
        int energy=0;
        if(l.guardianClass()==GuardianClass.WARLOCK&&l.aspects().contains(FEED)
            &&(skill||DEVOUR.getOrDefault(owner,0L)>now)){
            DEVOUR.put(owner,now+buffTicks(owner,DEVOUR_TICKS));
            owner.heal(owner.getMaxHealth());
            energy+=150;
        }else if(DEVOUR.getOrDefault(owner,0L)>now){
            ambushKill(owner);
            owner.heal(6);energy+=90;
        }
        var fragments=l.fragments();
        boolean melee=!EXPLODING.contains(owner)&&VoidKeywords.melee(source);
        energy+=VoidKeywords.kill(owner,victim,l,source,skill&&ability.stat==ArmorStat.GRENADE&&!EXPLODING.contains(owner),melee);
        if(melee&&fragments.contains(EXCHANGE))energy+=90;
        if(melee&&fragments.contains(LEECHING)){
            regenerate(owner);
            for(var ally:owner.serverLevel().players())if(ally!=owner&&owner.distanceToSqr(ally)<=100
                &&NativeGrenadeGameplay.healingAlly(owner,ally))regenerate(ally);
        }
        if(fragments.contains(VIGILANCE)&&owner.getData(ModAttachmentTypes.PLAYER_SHIELD.get())<=0)
            SourcePerkBridge.addAbilityOvershield(owner,ArmorStat.CLASS,45,100);
        if(fragments.contains(REPRISAL)&&owner.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==0&&surrounded(owner,victim)){
            int current=owner.getData(ModAttachmentTypes.SUPER_CHARGE.get());
            owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),Math.min(FistsRules.CHARGE,current+ArmorEffects.superGain(owner,120)));
            FistsAbilities.sync(owner);
        }
        if(energy>0)grenadeEnergy(owner,energy);
        if(skill&&l.fragments().contains(EXPULSION)&&EXPLODING.add(owner)){
            try{
                SkillElementCombat.splash(owner,victim.getBoundingBox().getCenter(),3,5,ability.stat,GuardianElement.VOID,null,victim);
            }finally{EXPLODING.remove(owner);}
        }
    }
    static void changed(ServerPlayer owner,GuardianLoadout next){
        VoidKeywords.changed(owner,next);if(!siphonEquipped(next))stopDrain(owner);
        var step=STEPS.get(owner);
        if(step!=null&&step.source()!=0&&!next.aspects().contains(step.source())&&!next.fragments().contains(step.source()))removeStep(owner);
        VoidGrenadeCharge.changed(owner,next);VoidProwl.changed(owner,next);
        if(!TrappersAmbush.equipped(next)){
            TrappersAmbush.clear(owner);
            if(!next.aspects().contains(FEED)&&!next.aspects().contains(VoidGrenadeCharge.SHIELD)&&!next.fragments().contains(VoidKeywords.STARVATION))DEVOUR.remove(owner);
        }
        if(!siphonEquipped(next)&&PRIMED.remove(owner))ArcAbilities.sync(owner);
        if(!next.aspects().contains(BASTION))NativeClassGameplay.retireBastion(owner);
    }
    private static final Set<ServerPlayer> CLOAKED=Collections.newSetFromMap(new WeakHashMap<>());
    private static boolean cloaked(ServerPlayer p){
        if(!p.isAlive()||!p.hasEffect(MobEffects.INVISIBILITY))return false;
        var step=STEPS.get(p);
        return step!=null&&step.effect()==p.getEffect(MobEffects.INVISIBILITY)
                ||NativeRoamingSupers.spectralInvisible(p);
    }
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking event){
        if(event.getTarget() instanceof ServerPlayer owner&&event.getEntity() instanceof ServerPlayer viewer&&cloaked(owner))
            NetworkHandler.sendToClientPlayer(new VoidCloakPacket(owner.getId(),true),viewer);
    }
    static void publishCloak(ServerPlayer p){
        boolean active=cloaked(p);
        if(active?CLOAKED.add(p):CLOAKED.remove(p))
            NetworkHandler.sendToTrackingEntityAndSelf(new VoidCloakPacket(p.getId(),active),p);
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer owner))return;
        pulse(owner);TrappersAmbush.tick(owner);VoidKeywords.tick(owner);VoidGrenadeCharge.tick(owner);VoidProwl.tick(owner);
        var step=STEPS.get(owner);
        if(step!=null&&owner.getEffect(MobEffects.INVISIBILITY)!=step.effect())STEPS.remove(owner);
        publishCloak(owner);
        var until=DEVOUR.get(owner);
        if(until!=null&&until<=owner.level().getGameTime())DEVOUR.remove(owner);
    }
    static void clear(ServerPlayer owner){stopDrain(owner);VoidAspectRuntime.clear(owner);removeStep(owner);DEVOUR.remove(owner);PRIMED.remove(owner);TrappersAmbush.clear(owner);
        VoidKeywords.clear(owner);VoidGrenadeCharge.clear(owner);VoidProwl.clear(owner);
        SourcePerkBridge.clearAbilityOvershield(owner,ArmorStat.CLASS);
        SourcePerkBridge.clearAbilityOvershield(owner,ArmorStat.SUPER);}
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){
        CLOAKED.clear();
        for(var owner:List.copyOf(STEPS.keySet()))removeStep(owner);
        DRAINS.clear();DEVOUR.clear();EXPLODING.clear();PRIMED.clear();TrappersAmbush.stopped();VoidKeywords.stopped();VoidGrenadeCharge.stopped();VoidProwl.stopped();
    }
    private VoidPassives(){}
}
