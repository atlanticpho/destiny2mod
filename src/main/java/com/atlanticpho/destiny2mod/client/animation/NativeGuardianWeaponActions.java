package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.render.NativeWeaponInstance;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.google.gson.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Original Guardian body actions. MC owns event acceptance and playback clocks.
 * One sampled pose is consumed by skin, armor and the held weapon together. */
public final class NativeGuardianWeaponActions {
    private record Action(String clip,String reference,float end,float threshold) {}
    private record Profile(Map<String,Map<String,List<Action>>> stances,String type,String bodyFamily) {}
    private record PendingDraw(ItemStack stack,double start,double duration) {}
    private static final Map<Player,State> STATES=new WeakHashMap<>();
    private static final Map<Player,PendingDraw> DRAWS=new WeakHashMap<>();
    private static Map<ResourceLocation,Profile> profiles=Map.of();
    private static Object world;
    private static final class State {
        ItemStack stack; int slot; ResourceLocation gun;
        double shot=Double.NEGATIVE_INFINITY,shotInterval,draw=Double.NEGATIVE_INFINITY,drawDuration;
        double chamber=Double.NEGATIVE_INFINITY,chamberDuration;
        double reload=Double.NEGATIVE_INFINITY,reloadDuration,loopDuration,introDuration;
        int heatMode=-1;double heatStart;
        long session;int loopIndex=-1;double loopStart;boolean empty,reloading;
        long serial; double cachedTime=Double.NaN;long cachedSerial=-1;
        GuardianMotionClips.Clip cachedBase,cachedPose;
    }
    public static void clear(){STATES.clear();DRAWS.clear();world=null;NativeGuardianWeaponAim.clear();NativeGuardianBowPose.clear();NativeGuardianSuperMotion.clear();}
    public static boolean supports(Player player){
        ensureWorld();var stack=player.getMainHandItem();var gun=IGun.getIGunOrNull(stack);
        return gun!=null&&profiles.containsKey(gun.getGunId(stack));
    }
    static String bodyFamily(Player player){
        ensureWorld();var stack=player.getMainHandItem();var gun=IGun.getIGunOrNull(stack);
        var profile=gun==null?null:profiles.get(gun.getGunId(stack));return profile==null?null:profile.bodyFamily;
    }
    record Resources(Map<ResourceLocation,Profile> profiles){}
    private static void ensureWorld(){var level=Minecraft.getInstance().level;if(world!=level){STATES.clear();DRAWS.clear();world=level;}}
    static Resources prepare(JsonObject root,java.util.Set<String> requested){
        var loaded=new HashMap<ResourceLocation,Profile>();
        for(var item:root.getAsJsonObject("profiles").entrySet()){
            var p=item.getValue().getAsJsonObject();var stances=new HashMap<String,Map<String,List<Action>>>();
            for(var stance:p.getAsJsonObject("stances").entrySet()){
                var actions=new HashMap<String,List<Action>>();
                for(var action:stance.getValue().getAsJsonObject().entrySet()){
                    var choices=new ArrayList<Action>(action.getValue().getAsJsonArray().size());
                    for(var element:action.getValue().getAsJsonArray()){
                        var row=element.getAsJsonObject();String clip=row.get("clip").getAsString(),reference=row.get("reference").getAsString();
                        float end=row.get("end").getAsFloat(),threshold=row.get("weight").getAsFloat();
                        requested.add(clip);requested.add(reference);
                        choices.add(new Action(clip,reference,end,threshold));
                    }
                    actions.put(action.getKey(),List.copyOf(choices));
                }
                stances.put(stance.getKey(),Map.copyOf(actions));
            }
            loaded.put(ResourceLocation.parse(item.getKey()),new Profile(Map.copyOf(stances),p.get("type").getAsString(),p.get("body_family").getAsString()));
        }
        return new Resources(Map.copyOf(loaded));
    }
    static void resources(Resources prepared){clear();profiles=prepared.profiles();}
    private static State state(LivingEntity entity,ItemStack stack,boolean create){
        ensureWorld();
        if(!(entity instanceof Player player)||entity.level()!=world||!entity.isAlive()||entity.isRemoved())return null;
        var gun=IGun.getIGunOrNull(stack);
        if(gun==null||!NativeWeaponInstance.same(stack,entity.getMainHandItem()))return null;
        var id=gun.getGunId(stack);if(!profiles.containsKey(id))return null;
        var s=STATES.get(player);int slot=NativeWeaponInstance.slot(entity);
        if(s!=null&&(!s.gun.equals(id)||s.slot!=slot||!NativeWeaponInstance.same(s.stack,stack))){STATES.remove(player);s=null;}
        if(s==null&&create){s=new State();s.stack=stack.copy();s.gun=id;s.slot=slot;STATES.put(player,s);}
        return s;
    }
    public static void shot(LivingEntity owner,ItemStack stack,long intervalMs){
        var s=state(owner,stack,true);if(s==null)return;
        s.shot=owner.level().getGameTime();s.shotInterval=Math.max(.05,intervalMs/50.);s.reloading=false;s.serial++;
    }
    public static void draw(LivingEntity owner,ItemStack stack,long delayMs){
        ensureWorld();var gun=IGun.getIGunOrNull(stack);
        if(!(owner instanceof Player player)||owner.level()!=world||gun==null||!profiles.containsKey(gun.getGunId(stack)))return;
        double start=owner.level().getGameTime()+Math.max(0,delayMs)/50.;
        double duration=GunDataAccess.gunData(stack).map(d->d.getDrawTime()*20d*
            com.atlanticpho.destiny2mod.perk.WeaponStats.actionTime(stack,"draw")).orElse(0d);
        var s=state(owner,stack,true);
        // The custom draw notification can precede vanilla MAINHAND equipment.
        // Retain its identity and original clock; never animate the previous gun.
        if(s==null){DRAWS.put(player,new PendingDraw(stack.copy(),start,duration));return;}
        DRAWS.remove(player);beginDraw(s,start,duration);
    }
    private static void beginDraw(State s,double start,double duration){
        s.draw=start;s.drawDuration=duration;
        s.reloading=false;s.shot=Double.NEGATIVE_INFINITY;s.serial++;
        s.chamber=Double.NEGATIVE_INFINITY;
    }
    public static void chamber(LivingEntity owner,ItemStack stack){
        var s=state(owner,stack,true);if(s==null)return;
        s.chamber=owner.level().getGameTime();
        var data=GunDataAccess.gunData(stack).orElse(null);
        var gun=IGun.getIGunOrNull(stack);
        s.chamberDuration=data==null||gun==null?1:Math.max(1,data.getShootInterval(owner,gun.getFireMode(stack))/50d);s.serial++;
    }
    public static void reload(LivingEntity owner,ItemStack stack,int durationMs,boolean cancelled,double loopSeconds,long sessionTick){
        var s=state(owner,stack,true);if(s==null)return;
        if(cancelled){s.reloading=false;s.serial++;return;}
        boolean same=s.reloading&&s.session==sessionTick&&sessionTick>0;
        s.reload=sessionTick>0?sessionTick:owner.level().getGameTime();s.reloadDuration=Math.max(1,durationMs/50.);
        s.loopDuration=Math.max(0,loopSeconds*20);s.reloading=true;s.session=sessionTick;
        var segmented=GunDataAccess.gunData(stack).map(d->d.getSegmentedReload()).orElse(null);
        s.introDuration=segmented==null?0:segmented.withClock(stack,(Player)owner).introSeconds*20;
        if(!same){s.loopIndex=-1;var gun=IGun.getIGunOrNull(stack);s.empty=gun!=null&&gun.getCurrentAmmoCount(stack)==0;}
        s.shot=Double.NEGATIVE_INFINITY;s.serial++;
    }
    public static void reloadStage(LivingEntity owner,ItemStack stack,long session,int index,double start,double duration){
        var s=state(owner,stack,false);
        if(s==null||!s.reloading||s.session!=session||index<=s.loopIndex)return;
        s.loopIndex=index;s.loopStart=s.reload+start*20;s.loopDuration=duration*20;s.serial++;
    }
    /** Weapon internals consume the same accepted nock clock as the TP body. */
    public static float bowNockPhase(Player owner,float partial){
        var s=state(owner,owner.getMainHandItem(),false);
        if(s==null||!s.reloading||s.reloadDuration<=0)return -1;
        double elapsed=owner.level().getGameTime()+(double)SourceSwordPoseCache.partial(partial)-s.reload;
        return elapsed>=0&&elapsed<=s.reloadDuration?(float)(elapsed/s.reloadDuration):-1;
    }
    private static Action choose(State s,Player player,String name){
        var profile=profiles.get(s.gun);if(profile==null)return null;
        var stance=profile.stances.get(player.isCrouching()?"crouch":"stand");if(stance==null)return null;
        var choices=stance.get(name);if(choices==null||choices.isEmpty())return null;
        if(choices.size()==1)return choices.getFirst();
        // Source weights are cumulative choice thresholds, not additive weights.
        float sample=new Random(player.getUUID().getLeastSignificantBits()^s.serial).nextFloat();
        for(var choice:choices)if(sample<=choice.threshold)return choice;
        return choices.getLast();
    }
    public static GuardianMotionClips.Clip compose(Player player,float partial,GuardianMotionClips.Clip base){
        if(com.atlanticpho.destiny2mod.client.SuperClient.active(player)||NativeGuardianSuperMotion.goldenPresentation(player,partial)!=null)return base;
        base=NativeGuardianWeaponAim.compose(player,partial,base);
        var s=state(player,player.getMainHandItem(),true);if(s==null){com.atlanticpho.destiny2mod.client.render.NativeBowWorldPose.release(player);return base;}
        double now=player.level().getGameTime()+(double)SourceSwordPoseCache.partial(partial);
        var draw=DRAWS.get(player);
        if(draw!=null){
            if(now>draw.start+draw.duration)DRAWS.remove(player);
            else if(NativeWeaponInstance.same(draw.stack,player.getMainHandItem())){
                beginDraw(s,draw.start,draw.duration);DRAWS.remove(player);
            }
        }
        if(s.cachedTime==now&&s.cachedBase==base&&s.cachedSerial==s.serial)return s.cachedPose;
        String name=null;double start=0,duration=0;Action action=null;
        var heatProfile=com.atlanticpho.destiny2mod.combat.HeatWeapons.profile(player.getMainHandItem());
        var heat=heatProfile==null?null:com.atlanticpho.destiny2mod.combat.HeatWeapons.state(player.getMainHandItem());
        if(heat!=null&&heat.venting()){
            if(s.heatMode!=heat.mode()){s.heatMode=heat.mode();s.heatStart=now;}
            name=heat.entering()?"reload_enter":heat.mode()==com.atlanticpho.destiny2mod.combat.HeatWeaponState.EXIT?"reload_exit":"reload_continue_empty";
            action=choose(s,player,name);start=s.heatStart;
            duration=heat.entering()?heatProfile.ventEnterTicks:heat.mode()==com.atlanticpho.destiny2mod.combat.HeatWeaponState.EXIT?heatProfile.ventExitTicks:action==null?1:action.end;
            // The authored heat sustain clips are noncyclic three-frame poses.
            // Hold their final source sample until the authoritative exit phase.
            if(heat.entering()||heat.mode()==com.atlanticpho.destiny2mod.combat.HeatWeaponState.EXIT)
                start=now-(duration-heat.phaseTicks()+SourceSwordPoseCache.partial(partial));
        }else if(s.reloading&&now-s.reload<=s.reloadDuration){
            name=s.empty?"reload_empty":"reload_1";start=s.reload;duration=s.reloadDuration;
            if(s.loopDuration>0){
                if(s.loopIndex<0){name="reload_enter";duration=Math.max(1,s.introDuration);}
                else {name=s.empty&&s.loopIndex==0?"reload_continue_empty":"reload_continue";start=s.loopStart;duration=s.loopDuration;
                    if(now>=start+duration){name="reload_exit";start+=duration;duration=Math.max(1,s.reload+s.reloadDuration-start);}}
            }
        }else if(now>=s.draw&&now-s.draw<s.drawDuration){name="ready";start=s.draw;duration=s.drawDuration;}
        else if(now-s.chamber<s.chamberDuration){name="chamber_1";start=s.chamber;duration=s.chamberDuration;}
        else {
            var shot=choose(s,player,"fire_1");
            if(shot!=null&&now-s.shot<shot.end){name="fire_1";action=shot;start=s.shot;duration=shot.end;}
        }
        var result=base;if(name!=null&&(heat==null||!heat.venting())&&action==null)action=choose(s,player,name);
        if(heat==null||!heat.venting())s.heatMode=-1;
        if(action!=null){
            var clip=GuardianMotionClips.get(action.clip);var reference=GuardianMotionClips.get(action.reference);
            if(clip!=null&&reference!=null&&clip.localRig()&&reference.localRig()){
                float elapsed=(float)Math.max(0,now-start);
                float time=(float)Math.clamp(elapsed/Math.max(.001,duration)*action.end,0,action.end);
                float weight=Math.clamp((float)((duration-elapsed)/Math.min(2,Math.max(.01,duration))),0,1);
                // A three-frame native vent loop is a sustained pose. Fading
                // every repetition would pulse both hands back to the idle pose.
                if(name.equals("reload_continue")||name.equals("reload_continue_empty"))weight=1;
                else if(name.equals("reload_enter"))weight=Math.clamp(elapsed,0,1);
                else if(!name.equals("fire_1")&&!name.equals("reload_exit"))weight=Math.min(weight,Math.clamp(elapsed,0,1));
                result=GuardianPoseComposition.weaponDelta(base,clip,reference,time,weight,name.equals("fire_1"));
            }
        }
        if("chamber_1".equals(name)){
            var firing=choose(s,player,"fire_1");
            if(firing!=null&&now-s.shot<firing.end){
                var clip=GuardianMotionClips.get(firing.clip);var reference=GuardianMotionClips.get(firing.reference);
                if(clip!=null&&reference!=null)result=GuardianPoseComposition.weaponDelta(result,clip,reference,
                    (float)Math.max(0,now-s.shot),Math.clamp((float)(firing.end-(now-s.shot)),0,1),true);
            }
        }
        result=NativeGuardianBowPose.compose(player,partial,result);
        s.cachedTime=now;s.cachedBase=base;s.cachedSerial=s.serial;s.cachedPose=result;return result;
    }
    private NativeGuardianWeaponActions(){}
}
