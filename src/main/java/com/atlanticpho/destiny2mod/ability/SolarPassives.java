package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.network.SolarHunterCue;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Inventory IDs and predicates from the skill catalogue. Numbers below are MC tuning.
 * Passive equipment belongs to the caster, timed benefits to the recipient. */
@EventBusSubscriber(modid="destiny2mod")
public final class SolarPassives {
    public static final double GAMBLE_SPEED=1.1;
    public static final long GAMBLE=3066103996L,CRACK=3066103997L,KNOCK=3066103998L,MARK=3066103999L;
    static final long ROARING=2984351204L,CONSECRATION=2984351206L,BASTION=2984351207L;
    public static final long SOL=2984351205L;
    public static final long HELLION=83039192L;
    public static Vec3 mortarPoint(net.minecraft.world.entity.Entity owner){
        return SolarHellionPose.follow(owner,1f,-1f);
    }
    static final long TOUCH=83039193,HEAT=83039194,DASH=83039195;
    static final long TORCHES=362132288,COMBUSTION=362132289,TEMPERING=362132290,CHAR=362132291,
        BENEVOLENCE=362132292,SINGEING=362132293,EMPYREAN=362132294,BEAMS=362132295,
        SOLACE=362132300,BLISTERING=362132301,ERUPTION=1051276348,ASHES=1051276349,
        WONDER=1051276350,SEARING=1051276351,RESOLVE=4180586736L,MERCY=4180586737L;
    private static final Set<Long> ASPECTS=Set.of(GAMBLE,CRACK,KNOCK,MARK,ROARING,SOL,CONSECRATION,BASTION,HELLION,TOUCH,HEAT,DASH);
    private static final Set<Long> FRAGMENTS=Set.of(TORCHES,COMBUSTION,TEMPERING,CHAR,BENEVOLENCE,SINGEING,
        EMPYREAN,BEAMS,SOLACE,BLISTERING,ERUPTION,ASHES,WONDER,SEARING,RESOLVE,MERCY);
    static boolean implemented(String category,long hash){
        return category.equals("aspect")?ASPECTS.contains(hash):category.equals("fragment")&&FRAGMENTS.contains(hash);
    }
    static final SourcePerkBridge BRIDGE=new SourcePerkBridge();
    private static final Map<ServerPlayer,State> STATES=new IdentityHashMap<>();
    static final class State {
        final ServerLevel level;
        final SolarAspects.Actions actions=new SolarAspects.Actions();
        long radiant,restoration,strongRestoration,empower,aid,singe,heat,dash,airKills,wonder,
            temper,mark,roar,sun,nextHeal,nextSprite;
        int temperStacks,marks,roaring;
        final List<Field> fields=new ArrayList<>();
        State(ServerPlayer p){level=p.serverLevel();}
    }
    // 80A5AC6A -> 80C34DEA +0x2A8, constant float4(25) seconds.
    static final int FIRESPRITE_TICKS=25*20;
    private record Field(Vec3 center,long end,boolean sprite,long event,long source){}
    static long now(ServerPlayer p){return p.level().getGameTime();}
    public static boolean canConsume(GuardianLoadout l){
        return l!=null&&l.element()==GuardianElement.SOLAR&&l.aspects().contains(HEAT);
    }
    static boolean solar(Player p){
        var l=p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        return l.element()==GuardianElement.SOLAR&&l.guardianClass()==p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());
    }
    public static boolean has(Player p,long id){
        if(!solar(p))return false;
        var l=p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        return l.aspects().contains(id)||l.fragments().contains(id);
    }
    static State state(ServerPlayer p){
        var s=STATES.get(p);
        if(s==null||s.level!=p.level()){s=new State(p);STATES.put(p,s);}
        return s;
    }
    static boolean ownsWall(ServerPlayer p,BarricadeEntity wall){
        var s=STATES.get(p);
        return s!=null&&s.level==wall.level()&&s.actions.wall==wall;
    }
    static void clear(ServerPlayer p){
        var state=STATES.remove(p);
        if(state!=null){
            state.actions.endStrike(p);
            state.actions.stopMortar(p);
            state.actions.clearMarks(p);
            for(var field:state.fields)GuardianElementFx.stopField(p,field.event);
        }
    }
    @SubscribeEvent public static void track(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking event){
        if(event.getEntity() instanceof ServerPlayer viewer&&event.getTarget() instanceof ServerPlayer owner){
            var s=STATES.get(owner);
            if(s!=null&&s.level==viewer.level()&&s.actions.motion!=null)
                com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(s.actions.motion,viewer);
        }
    }
    static void changed(ServerPlayer p,GuardianLoadout l){
        var s=STATES.get(p);if(s==null)return;
        s.actions.changed(p,l);
        if(!l.aspects().contains(HEAT))s.heat=s.dash=0;
        if(!l.aspects().contains(ROARING))s.roar=0;
        if(!l.aspects().contains(DASH))s.airKills=0;
        if(!l.fragments().contains(BENEVOLENCE))s.aid=0;
        if(!l.fragments().contains(SINGEING))s.singe=0;
        if(!l.fragments().contains(WONDER))s.wonder=0;
        if(!l.aspects().contains(SOL)){
            s.sun=0;
            s.fields.removeIf(f->{
                if(f.sprite)return false;
                GuardianElementFx.stopField(p,f.event);
                return true;
            });
        }
    }
    static List<LivingEntity> enemies(ServerPlayer p,Vec3 at,double radius){
        double diameter=2d*radius;
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(at,diameter,diameter,diameter),
            t->MeleeCombat.enemy(p,t)&&t.getBoundingBox().distanceToSqr(at)<=radius*radius
                &&MeleeCombat.visible(p,at,t.getBoundingBox().getCenter()));
    }
    static List<ServerPlayer> allies(ServerPlayer p){
        var result=new ArrayList<ServerPlayer>();result.add(p);
        for(var t:p.serverLevel().players())if(t!=p&&t.distanceToSqr(p)<=144&&NativeGrenadeGameplay.healingAlly(p,t))result.add(t);
        return result;
    }
    static void energy(ServerPlayer p,int ticks){
        VoidPassives.classEnergy(p,ticks);VoidPassives.grenadeEnergy(p,ticks);NativeMeleeGameplay.refundTicks(p,ticks);
    }
    static void empower(ServerPlayer p,long time){
        var s=state(p);
        if(time>=s.empower){s.empower=time+10;energy(p,10);}
    }
    static int duration(ServerPlayer p,int ticks){return has(p,SOLACE)?ticks+ticks/2:ticks;}
    static long extend(long until,long time){return until>time?Math.max(until,Math.min(time+300,until+60)):until;}
    public static void aided(ServerPlayer p,ServerPlayer ally){
        if(p!=null&&ally!=null&&p!=ally&&p.level()==ally.level()&&p.isAlive()&&!p.isSpectator()
                &&has(p,BENEVOLENCE)&&NativeGrenadeGameplay.healingAlly(p,ally))state(p).aid=now(p)+120;
    }
    static void restore(ServerPlayer caster,ServerPlayer recipient,int ticks,int strength){
        var s=state(recipient);long end=now(recipient)+duration(recipient,ticks);
        if(strength>=2)s.strongRestoration=Math.max(s.strongRestoration,end);
        else s.restoration=Math.max(s.restoration,end);
        aided(caster,recipient);
    }
    public static double radiantMultiplier(ServerPlayer p){
        var s=STATES.get(p);return s!=null&&s.radiant>now(p)?1.25:1;
    }
    static boolean heat(ServerPlayer p){var s=STATES.get(p);return s!=null&&s.heat>now(p)&&has(p,HEAT);}
    static boolean extraDash(ServerPlayer p,long time,long ready){
        if(!heat(p)||time>=ready)return false;
        var s=state(p);if(s.dash==ready)return false;
        s.dash=ready;return true;
    }
    static boolean sun(ServerPlayer p){var s=STATES.get(p);return s!=null&&s.sun>now(p)&&has(p,SOL);}
    public static int scorchStacks(ServerPlayer p,int amount){
        return has(p,ASHES)?amount+(amount+1)/2:amount;
    }
    public static void scorched(ServerPlayer p){if(has(p,SINGEING))state(p).singe=now(p)+60;}
    static void spot(ServerPlayer p,Vec3 at){
        if(!has(p,SOL))return;
        var s=state(p);
        for(var f:s.fields)if(!f.sprite&&f.center.distanceToSqr(at)<1&&f.end>now(p))return;
        long id=GuardianElementFx.nextId();
        int duration=120;
        s.fields.add(new Field(at,now(p)+duration,false,id,SOL));
        GuardianElementFx.send(p,SOL,GuardianElement.SOLAR,"field_start",at,Vec3.ZERO,0,duration,id);
    }
    private static void sprite(ServerPlayer p,Vec3 at,long source){
        var s=state(p);if(s.nextSprite>now(p))return;
        long event=GuardianElementFx.nextId();
        s.nextSprite=now(p)+20;
        s.fields.add(new Field(at,now(p)+FIRESPRITE_TICKS,true,event,source));
        GuardianElementFx.send(p,source,GuardianElement.SOLAR,"field_start",at,Vec3.ZERO,0,FIRESPRITE_TICKS,event);
    }
    private static void finishSprite(ServerPlayer p,Field f,int remaining){
        GuardianElementFx.stopField(p,f.event);
        // The field and its terminal child have independent transport families.
        // Cancellation publishes only field_stop. A pickup carries the remaining timer.
        GuardianElementFx.send(p,f.source,GuardianElement.SOLAR,remaining>0?"impact_child":"impact",
                f.center,Vec3.ZERO,0,remaining,f.event);
    }
    static void collect(ServerPlayer p){
        com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.elementalPickup(p,com.atlanticpho.destiny2mod.component.WeaponElement.SOLAR);
        VoidPassives.grenadeEnergy(p,100);
        if(has(p,MERCY))restore(p,p,60,1);
    }
    public static void revived(ServerPlayer rescuer,ServerPlayer ally){
        if(rescuer!=ally&&rescuer.level()==ally.level()&&rescuer.distanceToSqr(ally)<=144&&has(rescuer,MERCY)&&NativeGrenadeGameplay.healingAlly(rescuer,ally))
            for(var t:allies(rescuer))restore(rescuer,t,60,1);
    }
    private static void fields(ServerPlayer p,State s,long t){
        for(int i=s.fields.size()-1;i>=0;i--){
            var f=s.fields.get(i);
            if(t>=f.end){
                s.fields.remove(i);
                if(f.sprite)finishSprite(p,f,0);else GuardianElementFx.stopField(p,f.event);
                continue;
            }
            if(f.sprite){
                if(p.getBoundingBox().distanceToSqr(f.center)<=1.44&&MeleeCombat.visible(p,p.getEyePosition(),f.center.add(0,.2,0))){
                    s.fields.remove(i);finishSprite(p,f,(int)(f.end-t));collect(p);
                }
            }else if(t%10==0){
                if(p.getBoundingBox().distanceToSqr(f.center)<=4){s.sun=t+12;restore(p,p,60,1);}
                for(var mob:enemies(p,f.center.add(0,.3,0),2.5))
                    if(SkillElementCombat.hurt(p,mob,ArmorStat.CLASS,GuardianElement.SOLAR,2,p))
                        SkillElementCombat.scorch(p,mob,10,ArmorStat.CLASS);
            }
        }
    }
    // A kill is an ignition kill only inside the matching owner's synchronous splash.
    private record Blast(Vec3 center,double radius,Runnable damage){}
    private static final Map<ServerPlayer,ArrayDeque<Blast>> IGNITING=new IdentityHashMap<>();
    public static int weaponIgnitionRadius(ServerPlayer p){return has(p,ERUPTION)?11:8;}
    public static void gamble(ServerPlayer p,Vec3 center){
        double radius=has(p,ERUPTION)?7:5;
        withIgnition(p,center,radius,()->SkillElementCombat.splash(p,center,radius,20,ArmorStat.GRENADE,
            GuardianElement.SOLAR,p,null));
    }
    public static void ignition(ServerPlayer p,LivingEntity victim,ArmorStat kind){
        Vec3 center=victim.getBoundingBox().getCenter();
        double radius=has(p,ERUPTION)?5:3.5;
        withIgnition(p,center,radius,()->SkillElementCombat.splash(p,center,radius,8,kind,GuardianElement.SOLAR,null,null));
    }
    public static void withIgnition(ServerPlayer p,Vec3 center,double radius,Runnable damage){
        // A Char spread can consume another target's full stack during this splash.
        // Drain those events in order. SkillElementCombat deduplicates by target and tick.
        var blast=new Blast(center,radius,damage);
        var queue=IGNITING.get(p);
        if(queue!=null){queue.addLast(blast);return;}
        queue=new ArrayDeque<>();IGNITING.put(p,queue);
        try{
            queue.addLast(blast);
            while(!queue.isEmpty()){
                var current=queue.removeFirst();
                current.damage.run();
                if(has(p,CHAR))for(var mob:enemies(p,current.center,current.radius))
                    SkillElementCombat.scorch(p,mob,20,ArmorStat.CLASS);
            }
        }finally{IGNITING.remove(p);}
    }
    public static void applyStats(Player p,List<Integer> totals){
        var l=p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        if(l.element()==GuardianElement.SOLAR&&l.guardianClass()==p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())){
            totals.set(ArmorStat.GRENADE.ordinal(),applyStat(l,ArmorStat.GRENADE,totals.get(ArmorStat.GRENADE.ordinal())));
            totals.set(ArmorStat.CLASS.ordinal(),applyStat(l,ArmorStat.CLASS,totals.get(ArmorStat.CLASS.ordinal())));
            totals.set(ArmorStat.MELEE.ordinal(),applyStat(l,ArmorStat.MELEE,totals.get(ArmorStat.MELEE.ordinal())));
            totals.set(ArmorStat.HEALTH.ordinal(),applyStat(l,ArmorStat.HEALTH,totals.get(ArmorStat.HEALTH.ordinal())));
            totals.set(ArmorStat.SUPER.ordinal(),applyStat(l,ArmorStat.SUPER,totals.get(ArmorStat.SUPER.ordinal())));
        }
        if(p instanceof ServerPlayer owner){
            var s=STATES.get(owner);
            if(s!=null){
                int health=ArmorStat.HEALTH.ordinal(),weapons=ArmorStat.WEAPONS.ordinal();
                totals.set(health,timedStat(owner,s,ArmorStat.HEALTH,totals.get(health)));
                totals.set(weapons,timedStat(owner,s,ArmorStat.WEAPONS,totals.get(weapons)));
            }
        }
    }
    public static int timedStat(ServerPlayer p,ArmorStat stat,int value){
        return stat==ArmorStat.HEALTH||stat==ArmorStat.WEAPONS?timedStat(p,STATES.get(p),stat,value):value;
    }
    private static int timedStat(ServerPlayer p,State s,ArmorStat stat,int value){
        if(s!=null){
            if(stat==ArmorStat.HEALTH&&s.temper>now(p))return Math.clamp(value+10*s.temperStacks,0,200);
            if(stat==ArmorStat.WEAPONS&&s.mark>now(p))return Math.clamp(value+3*s.marks,0,200);
        }
        return value;
    }
    private static int bonus(GuardianLoadout l,long key){return l.aspects().contains(key)||l.fragments().contains(key)?10:0;}
    public static int applyStat(GuardianLoadout l,ArmorStat stat,int value){
        int delta=switch(stat){
            case GRENADE -> bonus(l,CHAR)-bonus(l,TORCHES)-bonus(l,BENEVOLENCE);
            case CLASS -> bonus(l,SEARING)-bonus(l,TEMPERING);
            case MELEE -> bonus(l,COMBUSTION)+bonus(l,ERUPTION);
            case HEALTH -> bonus(l,MERCY)+bonus(l,WONDER)-bonus(l,EMPYREAN);
            case SUPER -> bonus(l,BEAMS);
            case WEAPONS -> 0;
        };
        return Math.clamp(value+delta,0,200);
    }
    public static int reload(ServerPlayer p){var s=STATES.get(p);return s!=null&&s.mark>now(p)?4*s.marks:0;}
    public static int airborne(ServerPlayer p){var s=STATES.get(p);return s!=null&&s.temper>now(p)&&has(p,TEMPERING)?20:0;}

    static void mark(ServerPlayer p){
        for(var t:allies(p)){
            var s=state(t);s.marks=s.mark<=now(t)?1:Math.min(10,s.marks+1);s.mark=now(t)+150;
        }
    }
    static boolean markedDodge(ServerPlayer p){
        var s=STATES.get(p);
        return s!=null&&s.level==p.level()&&!s.actions.marks.isEmpty()&&has(p,CRACK);
    }
    public static void classCast(ServerPlayer p){
        if(!solar(p))return;
        if(has(p,MARK))mark(p);
        if(has(p,HELLION)||has(p,CRACK))state(p).actions.cast(p);
    }
    @SubscribeEvent public static void incoming(LivingIncomingDamageEvent e){
        if(e.isCanceled()||!(e.getSource().getEntity() instanceof ServerPlayer p)||!solar(p))return;
        var s=STATES.get(p);
        if(s!=null&&s.roar>now(p)&&has(p,ROARING)&&SkillElementCombat.sourceElement(e.getSource())==GuardianElement.SOLAR)
            e.setAmount(e.getAmount()*(1+.15f*s.roaring));
    }
    @SubscribeEvent public static void hit(LivingDamageEvent.Post e){
        if(e.getNewDamage()<=0||!(e.getSource().getEntity() instanceof ServerPlayer p))return;
        var target=e.getEntity();if(target==p||target.isAlliedTo(p))return;
        if(e.getSource() instanceof ShotContext.GunDamageSource gun){
            if(gun.precision()&&has(p,MARK))mark(p);
            if(target.isAlive()&&(gun.element()==WeaponElement.SOLAR||gun.element()==WeaponElement.KINETIC)
                &&SolarAspects.cover(p))SkillElementCombat.scorch(p,target,10,ArmorStat.CLASS);
        }
        if(!solar(p))return;
        var s=STATES.get(p);
        if(s!=null)s.actions.dealt(e.getNewDamage());
        if(!(e.getSource() instanceof ArmorEffects.AbilityDamageSource src)||!src.powered||
            SkillElementCombat.sourceElement(src)!=GuardianElement.SOLAR||IGNITING.containsKey(p))return;
        if(src.stat==ArmorStat.MELEE&&has(p,TORCHES)&&target instanceof Mob){
            for(var ally:allies(p)){
                var a=state(ally);a.radiant=Math.max(a.radiant,now(ally)+duration(ally,160));aided(p,ally);
            }
        }
    }
    private static void temper(ServerPlayer p){
        for(var ally:allies(p)){
            var a=state(ally);a.temperStacks=a.temper<=now(ally)?1:Math.min(3,a.temperStacks+1);a.temper=now(ally)+160;
        }
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void kill(LivingDeathEvent event){
        if(event.isCanceled()||!(event.getSource().getEntity() instanceof ServerPlayer p))return;
        var victim=event.getEntity();
        if(p==victim||victim.isAlliedTo(p)||victim.isSpectator()||p.level()!=victim.level())return;
        var s=STATES.get(p);long t=now(p);
        if(s!=null&&s.mark>t&&s.marks>=10)BRIDGE.cure(p,1);
        if(!solar(p))return;
        var l=p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        if(l.fragments().isEmpty()&&l.aspects().getFirst()==0&&l.aspects().getLast()==0)return;
        s=state(p);
        var src=event.getSource();
        var a=src instanceof ArmorEffects.AbilityDamageSource ability?ability:null;
        boolean skill=a!=null&&a.powered&&SkillElementCombat.sourceElement(src)==GuardianElement.SOLAR;
        boolean weapon=src instanceof ShotContext.GunDamageSource;
        boolean gun=src instanceof ShotContext.GunDamageSource g&&g.element()==WeaponElement.SOLAR;
        boolean ignition=IGNITING.containsKey(p),burn=BRIDGE.scorched(victim);
        boolean superKill=skill&&a.stat==ArmorStat.SUPER&&!ignition;
        if(has(p,GAMBLE)&&s.actions.charge<6){
            s.actions.charge++;
            if(s.actions.charge==6)SolarHunterCue.send(p,SolarHunterCue.READY);
        }
        if(has(p,ROARING)&&(skill||ignition)){
            s.roaring=s.roar<=t?1:Math.min(3,s.roaring+1);s.roar=t+200;
        }
        if(skill||burn)spot(p,victim.position());
        if(skill&&a.stat==ArmorStat.MELEE&&!ignition&&has(p,KNOCK)
                &&(NativeClassGameplay.radiant(p)||NativeMeleeStatuses.radiant(p)||NativeRoamingSupers.weaponMultiplier(p)>1)){
            var selected=NativeMeleeAnimations.selected(p);
            long knife=a.hunterSolarKnifeEvent!=null?a.hunterSolarKnifeEvent.inventoryHash():
                    a.proximityKnifeEvent!=null?4016776973L:0L;
            if(selected!=null&&selected.inventoryHash()==knife)
                NativeMeleeGameplay.restoreOneCharge(p,NativeMeleeGameplay.profile(knife));
        }
        if(!p.onGround()){
            if(heat(p)){s.heat=Math.min(t+600,s.heat+80);NativeMeleeGameplay.refundTicks(p,100);}
            if(has(p,DASH)&&(weapon||superKill)){
                if(s.airKills>t){BRIDGE.cure(p,1);s.airKills=0;}else s.airKills=t+80;
            }
        }
        if(gun&&has(p,TEMPERING)){
            if(s.temper>t)sprite(p,victim.position(),TEMPERING);
            temper(p);
        }
        if((gun||skill)&&has(p,EMPYREAN)){
            s.radiant=extend(s.radiant,t);s.restoration=extend(s.restoration,t);
            s.strongRestoration=extend(s.strongRestoration,t);
            NativeClassGameplay.extendRadiance(p,t);NativeMeleeStatuses.extendRadiance(p,t);
        }
        if(ignition&&has(p,BLISTERING))VoidPassives.grenadeEnergy(p,100);
        if(ignition&&has(p,WONDER)){
            if(s.wonder>t){OrbEvents.spawn(p,victim.position(),false);s.wonder=0;}else s.wonder=t+80;
        }
        if(burn&&has(p,SEARING)){NativeMeleeGameplay.refundTicks(p,100);sprite(p,victim.position(),SEARING);}
        if(skill&&a.stat==ArmorStat.GRENADE&&has(p,RESOLVE))BRIDGE.cure(p,1);
        if(superKill&&has(p,COMBUSTION)){
            sprite(p,victim.position(),COMBUSTION);SkillElementCombat.ignite(p,victim,ArmorStat.SUPER);
        }
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p))return;
        var s=STATES.get(p);
        if(s==null&&has(p,CRACK))s=state(p);
        if(s==null)return;
        if(!p.isAlive()||p.isSpectator()||p.isRemoved()||s.level!=p.level()||p.hasDisconnected()){clear(p);return;}
        long t=now(p);
        if(t>=s.nextHeal&&(s.restoration>t||s.strongRestoration>t)){
            s.nextHeal=t+10;SourceHealing.heal(p,p,s.strongRestoration>t?2:1);
        }
        if(!solar(p))return;
        if(t%10==0){
            if(s.aid>t||s.sun>t)energy(p,10);
            if(s.singe>t)VoidPassives.classEnergy(p,10);
        }
        if(!s.fields.isEmpty())fields(p,s,t);
        s.actions.tick(p,s,t);
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){STATES.clear();IGNITING.clear();}
    private SolarPassives(){}
}
