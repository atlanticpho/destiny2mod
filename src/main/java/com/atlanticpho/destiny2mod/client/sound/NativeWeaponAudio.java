package com.atlanticpho.destiny2mod.client.sound;

import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import java.util.*;

/** Original audio branches with Minecraft enclosure and remote-action scheduling. */
@EventBusSubscriber(modid="destiny2mod", value=Dist.CLIENT)
public final class NativeWeaponAudio {
    public static long shotAnnouncements;
    private static final Map<UUID, Reload> RELOADS=new HashMap<>();
    private record Vent(String weapon,String stage,Reload audio){}
    private static final Map<UUID,Vent> VENTS=new HashMap<>();
    /** Stops version-bound playback; static definitions are published by the
     * resource listener and survive a world/session transition. */
    public static void clearProfiles(){
        RenegadesExoticAudio.clear();
        NativeChargeAudio.clear();
        NativeSustainedAudio.clear();RELOADS.values().forEach(Reload::stop);RELOADS.clear();
        VENTS.values().forEach(v->v.audio.stop());VENTS.clear();
    }
    public static long[] profileCacheCounters(){return NativeWeaponAudioResources.counters();}
    private record Marker(double seconds, ResourceLocation sound, double playbackRate) {}
    private static final class Reload {
        final LivingEntity entity;
        final String weapon;
        final List<Marker> markers;
        final List<GunSoundInstance> voices=new ArrayList<>();
        double duration;
        final float playbackRate;
        long sessionTick;
        int confirmedLoop=-1;
        int next;
        double elapsed;
        boolean weaponObserved;
        Reload(LivingEntity entity, String weapon, List<Marker> markers, double duration, double playbackRate) {
            this.entity=entity;this.weapon=weapon;this.markers=markers;this.duration=duration;
            this.playbackRate=(float)playbackRate;
        }
        void stop(){voices.forEach(GunSoundInstance::setStop);}
    }
    private NativeWeaponAudio() {}
    public static JsonObject config(net.minecraft.world.item.ItemStack stack) {
        var prepared=NativeWeaponAudioResources.definition(stack);return prepared==null?null:prepared.source();
    }
    public static boolean shoot(LivingEntity shooter, GunDisplayInstance display, net.minecraft.world.item.ItemStack announcedWeapon) {
        NativeChargeAudio.stop(shooter,null);
        var prepared=NativeWeaponAudioResources.definition(announcedWeapon);if(prepared==null)return false;
        var data=prepared.source();
        shotAnnouncements++;
        stopReload(shooter);
        NativeWeaponSequenceAudio.shoot(shooter,announcedWeapon,data);
        if(NativeSustainedAudio.shoot(shooter,announcedWeapon,data))return true;
        var mc=Minecraft.getInstance();
        boolean local=shooter==mc.player;
        boolean aimed=shooter instanceof com.atlanticpho.destiny2mod.api.entity.IGunOperator operator && operator.getSynIsAiming();
        boolean alternate=false;
        if(data.has("alternate_adapter")){
            String adapter=data.get("alternate_adapter").getAsString();
            alternate=adapter.equals("heirloom_full_charge")
                ?com.atlanticpho.destiny2mod.combat.RenegadesExotics.aimCharge(announcedWeapon)>=1
                :adapter.equals("luzaku_healing")&&shooter instanceof net.minecraft.world.entity.player.Player player
                    &&com.atlanticpho.destiny2mod.combat.RenegadesExotics.healingTarget(player,announcedWeapon)!=null;
            var mode=com.atlanticpho.destiny2mod.perk.SharedPerkEffects.state(announcedWeapon);
            if(mode.getBoolean("renegades_audio_mode_bound"))alternate=mode.getBoolean("renegades_audio_alternate");
        }
        var events=prepared.events();
        var shots=alternate&&data.has("alternate_shot")?events.alternate():
                aimed&&data.has("aimed_shot")?events.aimed():events.shot();
        if(shots==events.shot()&&local&&!data.has("local_shot"))
            SoundPlayManager.playClientSound(shooter,display.getSounds("shoot"),.8f,1,96);
        else for(var sound:shots.forListener(local))
            SoundPlayManager.playClientSound(shooter,sound,local?.8f:.65f,1,96);
        var environment=enclosed(shooter)?events.inside():events.outside();
        for(var sound:environment.forListener(local))
            SoundPlayManager.playClientSound(shooter,sound,local?.38f:.45f,1,96);
        return true;
    }
    public static boolean enclosed(LivingEntity shooter) {
        Vec3 start=shooter.getEyePosition();int hits=0;
        for(int i=0;i<5;i++) {
            Vec3 end=switch(i) {
                case 0 -> start.add(0,12,0);
                case 1 -> start.add(12,0,0);
                case 2 -> start.add(-12,0,0);
                case 3 -> start.add(0,0,12);
                default -> start.add(0,0,-12);
            };
            boolean hit=shooter.level().clip(new ClipContext(start,end,ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE,shooter)).getType()!=HitResult.Type.MISS;
            if(hit) {
                if(++hits==3)return true;
            } else if(i==0 || hits+4-i<3)return false;
        }
        return false;
    }
    public static boolean reload(LivingEntity entity, int durationMs, net.minecraft.world.item.ItemStack announcedWeapon) {
        return reload(entity,durationMs,announcedWeapon,0);
    }
    public static boolean reload(LivingEntity entity, int durationMs, net.minecraft.world.item.ItemStack announcedWeapon,double nativeLoopSeconds) {
        return reload(entity,durationMs,announcedWeapon,nativeLoopSeconds,0);
    }
    public static boolean reload(LivingEntity entity, int durationMs, net.minecraft.world.item.ItemStack announcedWeapon,double nativeLoopSeconds,long sessionTick) {
        NativeSustainedAudio.stop(entity);
        NativeWeaponSequenceAudio.interrupt(entity,announcedWeapon);
        stopReload(entity);
        if(entity==Minecraft.getInstance().player || durationMs<=0)return false;
        var prepared=NativeWeaponAudioResources.definition(announcedWeapon);if(prepared==null)return false;
        var data=prepared.source();
        double source=data.get("reload_length").getAsDouble();
        double duration=Math.clamp(durationMs/1000.0,.05,60);
        double playbackRate;
        List<Marker> markers=new ArrayList<>();
        if (data.has("segmented_reload")) {
            var timeline = prepared.segmented()
                .withClock(announcedWeapon,entity instanceof net.minecraft.world.entity.player.Player p?p:null);
            if(timeline.schema==2&&Double.isFinite(nativeLoopSeconds)&&nativeLoopSeconds>0)
                timeline=timeline.withLoopSeconds(nativeLoopSeconds);
            int ammo = IGun.getIGunOrNull(announcedWeapon).getCurrentAmmoCount(announcedWeapon);
            int rounds = Math.max(1, com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(announcedWeapon) - ammo);
            if (!creativeReload(entity))
                rounds = Math.max(1, Math.min(rounds, com.atlanticpho.destiny2mod.item.AmmoEconomy.count(announcedWeapon)));
            var stages = prepared.events().reload();
            double start=0;
            double intro=timeline.stageMillis("reload_intro",rounds,durationMs)/1000;
            double loop=timeline.stageMillis("reload_loop",rounds,durationMs)/1000;
            double end=timeline.stageMillis("reload_end",rounds,durationMs)/1000;
            playbackRate=timeline.sourceStageSeconds("reload_intro")/intro;
            addReloadStage(markers,stages,"reload_intro",start,intro/timeline.sourceStageSeconds("reload_intro"));
            start+=intro;
            for(int i=0;sessionTick==0 && i<timeline.loops(rounds);i++) {
                addReloadStage(markers,stages,"reload_loop",start,loop/timeline.sourceStageSeconds("reload_loop"));
                start+=loop;
            }
            if(sessionTick==0 && end>0) addReloadStage(markers,stages,"reload_end",start,end/timeline.sourceStageSeconds("reload_end"));
            markers.sort(Comparator.comparingDouble(Marker::seconds));
        } else {
            // Native mode-2 retimes the full clip to its evaluated full
            // duration; insertion/readiness are separate content deadlines.
            double scale = duration / source;
            playbackRate = 1 / scale;
            for(var marker:prepared.events().reload().getOrDefault("remote_reload",List.of()))
                markers.add(new Marker(marker.time()*scale,marker.effect(),playbackRate));
            duration = Math.max(duration, source * scale);
        }
        Reload action=new Reload(entity,ShotContext.weaponId(announcedWeapon),markers,duration,playbackRate);
        action.sessionTick=sessionTick;
        action.weaponObserved=action.weapon.equals(ShotContext.weaponId(entity.getMainHandItem()));
        RELOADS.put(entity.getUUID(),action);emit(action);
        return true;
    }

    /** Append only a confirmed loop. Never reschedule the intro, previously
     * emitted markers, or voices still finishing from the preceding phase. */
    public static boolean reloadStage(LivingEntity entity,net.minecraft.world.item.ItemStack stack,long sessionTick,
                                      int index,double startSeconds,double loopSeconds,int remainingRounds) {
        var action=RELOADS.get(entity.getUUID());
        if(action==null || action.sessionTick!=sessionTick || index<=action.confirmedLoop
                || !action.weapon.equals(ShotContext.weaponId(stack)))return false;
        if(!Double.isFinite(startSeconds)||startSeconds<0||remainingRounds<0)return false;
        if(remainingRounds>0 && (!Double.isFinite(loopSeconds)||loopSeconds<.05||loopSeconds>10))return false;
        action.confirmedLoop=index;
        if(remainingRounds==0) {action.duration=startSeconds;return true;}
        var prepared=NativeWeaponAudioResources.definition(stack);
        if(prepared==null||prepared.segmented()==null)return false;
        var timeline=prepared.segmented();
        addReloadStage(action.markers,prepared.events().reload(),"reload_loop",startSeconds,
            loopSeconds/timeline.sourceStageSeconds("reload_loop"));
        action.duration=Math.max(action.duration,startSeconds+loopSeconds);
        emit(action);return true;
    }
    private static boolean creativeReload(LivingEntity entity) {
        if (!(entity instanceof net.minecraft.world.entity.player.Player player)) return false;
        var mc=Minecraft.getInstance();
        // Abilities packets update only the local player. Remote game mode is
        // synchronized in PlayerInfo, even when its entity abilities stay false.
        if (player!=mc.player && mc.getConnection()!=null) {
            var info=mc.getConnection().getPlayerInfo(player.getUUID());
            if (info!=null) return info.getGameMode().isCreative();
        }
        return player.getAbilities().instabuild;
    }
    private static void addReloadStage(List<Marker> markers, Map<String,List<NativeWeaponAudioResources.Cue>> stages,
                                       String stage, double start, double scale) {
        for(var marker:stages.getOrDefault(stage,List.of()))
            markers.add(new Marker(start+marker.time()*scale,marker.effect(),1/scale));
    }
    public static void stopReload(LivingEntity entity) {
        Reload action=RELOADS.remove(entity.getUUID());if(action!=null)action.stop();
    }
    private static void emit(Reload action) {
        var manager=Minecraft.getInstance().getSoundManager();
        action.voices.removeIf(sound->sound.isStopped()||!manager.isActive(sound));
        while(action.next<action.markers.size() && action.markers.get(action.next).seconds<=action.elapsed+1e-8) {
            var marker=action.markers.get(action.next++);
            var sound=SoundPlayManager.playClientSound(action.entity,marker.sound,.75f,(float)marker.playbackRate,32);
            if(sound!=null)action.voices.add(sound);
        }
    }
    /** Heat equipment state is server synchronized. Local audio belongs to the
     * source animation; observers follow the same three-stage state clock. */
    private static void tickVents(Minecraft mc){
        if(mc.level!=null)for(var player:mc.level.players()){
            if(player==mc.player)continue;
            var stack=player.getMainHandItem();var profile=com.atlanticpho.destiny2mod.combat.HeatWeapons.profile(stack);
            if(profile==null||!player.isAlive())continue;
            var state=com.atlanticpho.destiny2mod.combat.HeatWeapons.state(stack);String stage=state.animationStage();
            if(stage==null)continue;
            var prepared=NativeWeaponAudioResources.definition(stack);
            if(prepared==null||!prepared.source().has("remote_vent_stages"))continue;
            var data=prepared.source();
            String weapon=ShotContext.weaponId(stack);
            var old=VENTS.get(player.getUUID());
            if(old==null||!weapon.equals(old.weapon)||!stage.equals(old.stage)){
                var heat=data.getAsJsonObject("heat_vent");double source=heat.get(stage+"_seconds").getAsDouble();
                double duration=stage.equals("vent_enter")?profile.ventEnterTicks/20.0:stage.equals("vent_exit")?profile.ventExitTicks/20.0:source;
                if(!Double.isFinite(source)||source<=0||duration<=0)continue;
                if(old!=null)old.audio.stop();
                List<Marker> markers=new ArrayList<>();addReloadStage(markers,prepared.events().reload(),stage,0,duration/source);
                var audio=new Reload(player,weapon,markers,duration,source/duration);
                audio.elapsed=stage.equals("vent_loop")?0:Math.max(0,duration-state.phaseTicks()/20.0);
                // Equipment packets arriving late must not replay earlier markers.
                while(audio.next<markers.size()&&markers.get(audio.next).seconds<audio.elapsed-.05)audio.next++;
                audio.weaponObserved=true;
                VENTS.put(player.getUUID(),new Vent(weapon,stage,audio));emit(audio);
            }else{
                var audio=old.audio;audio.weaponObserved=true;audio.elapsed+=.05;
                if(stage.equals("vent_loop")&&audio.elapsed>=audio.duration){
                    double remainder=audio.elapsed%audio.duration;
                    audio.elapsed=audio.duration;emit(audio);
                    audio.elapsed=remainder;audio.next=0;
                }
                emit(audio);
            }
        }
        // Vent voices live only in VENTS, separate from announced reload sessions.
        var iterator=VENTS.values().iterator();
        while(iterator.hasNext()){
            var audio=iterator.next().audio;
            if(audio.weaponObserved)audio.weaponObserved=false;
            else {audio.stop();iterator.remove();}
        }
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        var mc=Minecraft.getInstance();if(mc.isPaused())return;
        tickVents(mc);
        var it=RELOADS.values().iterator();
        while(it.hasNext()) {
            var action=it.next();var entity=action.entity;
            boolean held=IGun.getIGunOrNull(entity.getMainHandItem())!=null && action.weapon.equals(ShotContext.weaponId(entity.getMainHandItem()));
            // The action packet can precede vanilla equipment synchronization by a few ticks.
            if(mc.level==null || entity.level()!=mc.level || !entity.isAlive() || entity.isRemoved()
                || (!held && (action.weaponObserved || action.elapsed>=.25))) {
                action.stop();it.remove();continue;
            }
            action.weaponObserved|=held;
            action.elapsed+=.05;emit(action);
            if(action.elapsed>action.duration+2){action.stop();it.remove();}
        }
    }
}
