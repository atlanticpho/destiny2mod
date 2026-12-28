package com.atlanticpho.destiny2mod.client.sound;

import com.atlanticpho.destiny2mod.client.render.NativeObjectChannels;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.google.gson.Gson;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import java.util.*;

/** Source range gates and object expressions; MC supplies the charge clock. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeChargeAudio {
    public static final class Gate { public String key; public float minimum,maximum; }
    public static final class Voice { public Gate[] gates; public boolean loop; public String[] local,remote; private transient ResourceLocation[] localIds,remoteIds; }
    public static final class Profile { public NativeObjectChannels.Graph graph; public Voice[] voices; }
    private static final Map<UUID,Session> ACTIVE=new HashMap<>();
    private static final class Session {
        final LivingEntity entity; final Object level; final String token,weapon;
        final double duration,maximumLifetime; final Profile profile; final NativeObjectChannels.State state;
        final List<List<GunSoundInstance>> sounds=new ArrayList<>(); final boolean[] active;
        double elapsed; long last=System.nanoTime(); boolean matchedHeld;
        Session(LivingEntity e,ItemStack stack,String token,int duration,Profile p) {
            entity=e;level=e.level();this.token=token;weapon=ShotContext.weaponId(stack);
            this.duration=duration/1000.0;profile=p;state=new NativeObjectChannels.State(p.graph);
            var charge=com.atlanticpho.destiny2mod.combat.WeaponChargeProfile.of(stack);
            // Match WeaponChargeService.valid(): release weapons retain their
            // session for 1200 ticks; other charge weapons use duration+100.
            maximumLifetime=charge!=null&&charge.fireOnRelease?60:Math.ceil(duration/50.0)*.05+5;
            active=new boolean[p.voices.length];for(var v:p.voices)sounds.add(new ArrayList<>());
        }
        void stop(){for(var list:sounds)for(var s:list)s.setStop();}
    }
    public static void start(LivingEntity entity,ItemStack stack,String token,int duration) {
        stop(entity,null);
        if(duration<1||duration>60000)return;
        var definition=NativeWeaponAudioResources.definition(stack);if(definition==null||definition.charge()==null)return;
        ACTIVE.put(entity.getUUID(),new Session(entity,stack,token,duration,definition.charge()));
    }
    static Profile prepare(com.google.gson.JsonObject source,Gson gson){
        Profile p=gson.fromJson(source,Profile.class);p.graph.prepare();
        if(p.voices==null||p.voices.length>32)throw new IllegalArgumentException("Charge voice count");
        for(var v:p.voices){
            v.localIds=new ResourceLocation[v.local.length];
            for(int i=0;i<v.local.length;i++)v.localIds[i]=ResourceLocation.parse(v.local[i]);
            v.remoteIds=new ResourceLocation[v.remote.length];
            for(int i=0;i<v.remote.length;i++)v.remoteIds[i]=ResourceLocation.parse(v.remote[i]);
        }
        return p;
    }
    public static void stop(LivingEntity entity,String token) {
        if(entity==null)return;var s=ACTIVE.get(entity.getUUID());
        if(s!=null&&(token==null||token.equals(s.token))){ACTIVE.remove(entity.getUUID());s.stop();}
    }
    static void clear(){ACTIVE.values().forEach(Session::stop);ACTIVE.clear();}
    public static boolean active(LivingEntity entity){return entity!=null&&ACTIVE.containsKey(entity.getUUID());}
    /** Presentation only: reuse the accepted charge packet's instance-owned clock.
     * The local input adapter has its own request snapshot. No audio voice or
     * tick boundary authorizes firing, nor is an unknown native getter inferred. */
    public record RenderSnapshot(float elapsedSeconds,float durationSeconds) {}
    public static float renderFraction(LivingEntity entity,ItemStack stack){
        var input=renderSnapshot(entity,stack);return input==null?0:Math.clamp(input.elapsedSeconds()/input.durationSeconds(),0,1);
    }
    public static RenderSnapshot renderSnapshot(LivingEntity entity,ItemStack stack){
        var mc=Minecraft.getInstance();var s=entity==null?null:ACTIVE.get(entity.getUUID());
        var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
        var held=entity==null?ItemStack.EMPTY:entity.getMainHandItem();
        var heldGun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(held);
        if(s==null||s.entity!=entity||mc.level!=s.level||entity.level()!=s.level
            ||!entity.isAlive()||entity.isRemoved()||s.duration<=0
            ||gun==null||heldGun==null||!gun.getGunId(stack).equals(heldGun.getGunId(held))
            ||!s.weapon.equals(ShotContext.weaponId(stack))||!s.weapon.equals(ShotContext.weaponId(held)))return null;
        // Interpolate from the audio scheduler's last update. Paused time is
        // never added, and the next tick resumes from the same elapsed clock.
        double extra=mc.isPaused()?0:Math.clamp((System.nanoTime()-s.last)/1e9,0,.25);
        return new RenderSnapshot((float)(s.elapsed+extra),(float)s.duration);
    }
    public static boolean audible(LivingEntity entity){
        var s=entity==null?null:ACTIVE.get(entity.getUUID());if(s==null)return false;
        var manager=Minecraft.getInstance().getSoundManager();
        return s.sounds.stream().flatMap(List::stream).anyMatch(manager::isActive);
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        var mc=Minecraft.getInstance();var it=ACTIVE.values().iterator();long now=System.nanoTime();
        while(it.hasNext()){
            var s=it.next();var e=s.entity;
            double dt=Math.clamp((now-s.last)/1e9,0,.25);s.last=now;
            boolean held=s.weapon.equals(ShotContext.weaponId(e.getMainHandItem()));
            // Tracking equipment and charge packets can arrive in adjacent ticks.
            // Once equipment has matched, every subsequent switch cancels immediately.
            s.matchedHeld|=held;
            if(mc.level!=s.level||!e.isAlive()||e.isRemoved()||(!held&&(s.matchedHeld||e==mc.player||s.elapsed>.35))||s.elapsed>s.maximumLifetime){
                s.stop();it.remove();continue;
            }
            if(mc.isPaused())continue;
            s.elapsed+=dt;
            if(!held)continue;
            var values=s.state.step(0,false,(float)dt,(float)Math.min(1,s.elapsed/s.duration));
            for(int i=0;i<s.profile.voices.length;i++){
                var v=s.profile.voices[i];boolean enabled=true;
                for(var g:v.gates){float x=values.get(g.key)[0];enabled&=x>=g.minimum&&x<=g.maximum;}
                if(enabled&&!s.active[i]){
                    for(var id:e==mc.player?v.localIds:v.remoteIds){
                        var sound=SoundPlayManager.playClientSound(e,id,.65f,1,64,v.loop);
                        if(sound!=null)s.sounds.get(i).add(sound);
                    }
                }else if(!enabled&&s.active[i]){s.sounds.get(i).forEach(GunSoundInstance::setStop);s.sounds.get(i).clear();}
                s.active[i]=enabled;
            }
        }
    }
    private NativeChargeAudio(){}
}
