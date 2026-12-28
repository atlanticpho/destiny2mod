package com.atlanticpho.destiny2mod.client.sound;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.render.NativeWeaponInstance;
import com.atlanticpho.destiny2mod.combat.HeatWeapons;
import com.atlanticpho.destiny2mod.combat.RenegadesExotics;
import com.atlanticpho.destiny2mod.perk.SharedPerkEffects;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Owned bank entry/companion voices. MC supplies the actual accepted gameplay
 * lifecycle; this class does not claim native producer or Wwise DSP parity. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class RenegadesExoticAudio {
    private static final Map<LivingEntity,Session> SESSIONS=new WeakHashMap<>();
    private static final List<Voice> TAILS=new ArrayList<>();
    private static Object world,resources;private static long ticks;
    private static final class Voice {
        final GunSoundInstance sound;final long started=ticks;boolean observed;
        Voice(GunSoundInstance sound){this.sound=sound;}
    }
    private static final class Session {
        final LivingEntity owner;final ItemStack identity;final int slot;final NativeWeaponAudioResources.ExoticProfile profile;
        final Map<String,List<Voice>> active=new HashMap<>();long lastShot=-10000,overheatDue=-1;boolean out,wasOverheated;int tier,shotGrace=3;
        Session(LivingEntity owner,ItemStack stack,NativeWeaponAudioResources.ExoticProfile profile){this.owner=owner;identity=stack;slot=NativeWeaponInstance.slot(owner);this.profile=profile;out=away(stack);}
        boolean held(){return !owner.isSpectator()&&owner.isAlive()&&!owner.isRemoved()&&owner.level()==Minecraft.getInstance().level
            &&slot==NativeWeaponInstance.slot(owner)&&NativeWeaponInstance.same(identity,owner.getMainHandItem());}
        void phase(String role,boolean on){
            if(on&&!active.containsKey(role))active.put(role,play(this,role,"entry"));
            else if(!on&&active.containsKey(role)){active.remove(role).forEach(RenegadesExoticAudio::stop);TAILS.addAll(play(this,role,"exit"));}
        }
        void close(boolean stow){active.values().forEach(v->v.forEach(RenegadesExoticAudio::stop));active.clear();
            if(stow&&RenegadesExotics.is(identity,RenegadesExotics.PRAXIC)&&!out)TAILS.addAll(play(this,"retract","entry"));}
        void update(){
            var stack=owner.getMainHandItem();
            if(HeatWeapons.isHeat(stack)){
                boolean hot=HeatWeapons.state(stack).heat()>=.9999f;
                if(hot&&!wasOverheated&&profile.roles().containsKey("overheat"))overheatDue=ticks+Math.round(20*profile.roles().get("overheat").delaySeconds());
                if(overheatDue>=0&&ticks>=overheatDue){TAILS.addAll(play(this,"overheat","entry"));overheatDue=-1;}
                wasOverheated=hot;
                if(RenegadesExotics.is(stack,RenegadesExotics.HEIRLOOM)){
                    tier=RenegadesExotics.heirloomTier(RenegadesExotics.aimCharge(stack));
                    phase("charge_1",tier==1);phase("charge_2",tier==2);phase("charge_3",tier==3);
                    phase("heat_warning",HeatWeapons.state(stack).heat()>=.9001f);
                }
            }else if(RenegadesExotics.is(stack,RenegadesExotics.PRAXIC)){
                boolean next=away(stack);
                if(out&&!next)TAILS.addAll(play(this,"catch","entry"));
                phase("ignite",!next);phase("hum",!next);out=next;
            }else{
                boolean firing=ticks-lastShot<=shotGrace;
                boolean inside=firing&&NativeWeaponAudio.enclosed(owner);
                phase("firing_inside",firing&&inside);phase("firing_outside",firing&&!inside);
            }
            active.values().forEach(v->v.forEach(RenegadesExoticAudio::observe));
        }
    }
    private static boolean away(ItemStack stack){return SharedPerkEffects.state(stack).getBoolean("renegades_praxic_out");}
    private static NativeWeaponAudioResources.ExoticProfile profile(ItemStack stack){
        var item=IGun.getIGunOrNull(stack);if(item==null)return null;var id=item.getGunId(stack);
        return NativeWeaponAudioResources.exotic(id);
    }
    private static List<Voice> play(Session session,String role,String phase){
        var result=new ArrayList<Voice>();var definition=session.profile.roles().get(role);if(definition==null)return result;
        var mc=Minecraft.getInstance();String view=session.owner==mc.player?"local":"remote";
        var voices=definition.views().get(view);
        for(var row:phase.equals("entry")?voices.entry():voices.exit()){
            var event=row.event();
            var sound=new GunSoundInstance(SoundEvent.createVariableRangeEvent(event),SoundSource.PLAYERS,1,1,session.owner,32,event);
            sound.setLooping(row.loop());mc.getSoundManager().play(sound);
            result.add(new Voice(sound));

        }
        return result;
    }
    private static void observe(Voice v){
        if(!v.observed)v.observed=Minecraft.getInstance().getSoundManager().isActive(v.sound);
    }
    private static void stop(Voice v){v.sound.setStop();}
    public static void shoot(LivingEntity owner,ItemStack stack){
        changed();if(!NativeWeaponInstance.same(stack,owner.getMainHandItem()))return;
        var session=session(owner);if(session!=null){
            var item=IGun.getIGunOrNull(stack);var mode=item.getFireMode(stack);
            var data=com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(stack).orElseThrow();
            long interval=mode==com.atlanticpho.destiny2mod.api.item.gun.FireMode.BURST?data.getBurstShootInterval():data.getShootInterval(owner,mode);
            // Confirmed shots may arrive on adjacent network ticks. Preserve a
            // continuous burst across the actual weapon cadence before its tail.
            session.shotGrace=Math.max(3,(int)Math.ceil(interval/50.)*2+1);session.lastShot=ticks;
        }
    }
    private static Session session(LivingEntity owner){
        if(!owner.isAlive()||owner.isRemoved()||owner.isSpectator())return null;
        var old=SESSIONS.get(owner);if(old!=null&&!old.held()){old.close(true);SESSIONS.remove(owner);old=null;}
        if(old==null){var p=profile(owner.getMainHandItem());if(p!=null){old=new Session(owner,owner.getMainHandItem(),p);SESSIONS.put(owner,old);}}
        return old;
    }
    public static void clear(){SESSIONS.values().forEach(s->s.close(false));SESSIONS.clear();TAILS.forEach(v->v.sound.setStop());TAILS.clear();world=null;resources=null;}
    private static void changed(){var mc=Minecraft.getInstance();if(world!=mc.level||resources!=mc.getResourceManager()){clear();world=mc.level;resources=mc.getResourceManager();}}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        changed();var mc=Minecraft.getInstance();if(mc.level==null||mc.isPaused())return;ticks++;
        var iterator=SESSIONS.values().iterator();while(iterator.hasNext()){var s=iterator.next();if(!s.held()){s.close(!s.owner.isSpectator()&&s.owner.isAlive()&&!s.owner.isRemoved());iterator.remove();}}
        for(var player:mc.level.players()){var s=session(player);if(s!=null)s.update();}
        TAILS.removeIf(v->{observe(v);if(ticks-v.started>600){v.sound.setStop();return true;}return v.sound.isStopped()||v.observed&&!mc.getSoundManager().isActive(v.sound);});
        while(TAILS.size()>128)TAILS.removeFirst().sound.setStop();
    }

    private RenegadesExoticAudio(){}
}
