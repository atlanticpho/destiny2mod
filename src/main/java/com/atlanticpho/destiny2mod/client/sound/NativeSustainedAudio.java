package com.atlanticpho.destiny2mod.client.sound;

import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.google.gson.JsonObject;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Owned Wwise entry/companion voices, kept alive by confirmed MC shots. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeSustainedAudio {
    private static final Map<UUID,Session> ACTIVE=new HashMap<>();
    private static long starts,refreshes,stops,grains;
    private static long clearGeneration,lastClearedSessions,clearedSessions;
    private static final class Session {
        final LivingEntity owner;final Object level;final String instance,gun;final int slot;
        int grace;
        final JsonObject voice;final List<GunSoundInstance> sounds=new ArrayList<>();
        final NativeFutzBoxProfile tailDsp;
        final List<NativeSoundGrainSelector> grainSelectors=new ArrayList<>();
        long lastTick;boolean observed;
        Session(LivingEntity owner,ItemStack stack,JsonObject profile) {
            this.owner=owner;level=owner.level();instance=ShotContext.weaponId(stack);
            gun=IGun.getIGunOrNull(stack).getGunId(stack).toString();
            tailDsp=NativeWeaponAudioResources.tail(ResourceLocation.parse(gun));
            slot=owner instanceof Player player?player.getInventory().selected:-1;
            voice=profile.getAsJsonObject(owner==Minecraft.getInstance().player?"local":"remote");
            for(var grain:NativeWeaponAudioResources.definition(stack).sustainedGrains().get(owner==Minecraft.getInstance().player?"local":"remote"))
                grainSelectors.add(new NativeSoundGrainSelector(grain));
            refresh(stack);
        }
        void refresh(ItemStack stack) {
            var item=IGun.getIGunOrNull(stack);var data=GunDataAccess.gunData(stack).orElseThrow();
            var mode=item.getFireMode(stack);
            long interval=mode==com.atlanticpho.destiny2mod.api.item.gun.FireMode.BURST
                ?data.getBurstShootInterval():data.getShootInterval(owner,mode);
            if(interval<=0)throw new IllegalArgumentException("Invalid actual sustained shot interval");
            grace=Math.max(3,(int)Math.ceil(interval/50.)*2+1);
            lastTick=owner.level().getGameTime();
        }
        boolean held() {
            var stack=owner.getMainHandItem();var item=IGun.getIGunOrNull(stack);
            return item!=null&&gun.equals(item.getGunId(stack).toString())
                &&instance.equals(ShotContext.weaponId(stack))
                &&(!(owner instanceof Player p)||p.getInventory().selected==slot);
        }
        void emit(String field,boolean loop) {
            for(var value:voice.getAsJsonArray(field)) {
                var sound=SoundPlayManager.playClientSound(owner,ResourceLocation.parse(value.getAsString()),
                    owner==Minecraft.getInstance().player?.8f:.65f,1,96,loop);
                if(sound!=null)sounds.add(sound);
            }
        }
        void end(boolean tail) {
            sounds.forEach(GunSoundInstance::setStop);stops++;
            if(!tail)return;
            String environment=NativeWeaponAudio.enclosed(owner)?"inside":"outside";
            for(var value:voice.getAsJsonObject("end").getAsJsonArray(environment))
                SoundPlayManager.playNativeTailSound(owner,ResourceLocation.parse(value.getAsString()),.65f,1,96,tailDsp);
        }
        void grain() {
            // The source TriggerRate container starts a fresh short sample at
            // each accepted firing interval. Repeating one selected OGG at its
            // own duration loses the authored grain boundaries and spin-up.
            sounds.removeIf(sound->!Minecraft.getInstance().getSoundManager().isActive(sound));
            for(var selector:grainSelectors) {
                var sound=SoundPlayManager.playClientSound(owner,ResourceLocation.parse(selector.next(()->owner.getRandom().nextDouble())),
                    owner==Minecraft.getInstance().player?.8f:.65f,1,96,false);
                if(sound!=null)sounds.add(sound);
                grains++;
            }
        }
    }
    public static boolean shoot(LivingEntity owner,ItemStack stack,JsonObject data) {
        if(!data.has("sustained"))return false;
        var profile=data.getAsJsonObject("sustained");
        var current=ACTIVE.get(owner.getUUID());
        if(current!=null&&(current.level!=owner.level()||!current.instance.equals(ShotContext.weaponId(stack))
            ||!current.gun.equals(IGun.getIGunOrNull(stack).getGunId(stack).toString())||!current.held())) {
            ACTIVE.remove(owner.getUUID());current.end(false);current=null;
        }
        if(current==null) {
            current=new Session(owner,stack,profile);ACTIVE.put(owner.getUUID(),current);
            current.emit("start",false);current.emit("loop",true);starts++;
        } else refreshes++;
        current.grain();current.refresh(stack);current.observed|=current.held();return true;
    }
    public static void stop(LivingEntity owner) {
        var current=ACTIVE.remove(owner.getUUID());if(current!=null)current.end(false);
    }
    /** Resource reload invalidates sessions as well as parsed profiles. Do not
     * emit a companion tail from the old bank while replacing its resources. */
    public static void clear(){
        lastClearedSessions=ACTIVE.size();clearedSessions+=lastClearedSessions;clearGeneration++;
        ACTIVE.values().forEach(session->session.end(false));ACTIVE.clear();
    }
    public static long[] clearCounters(){return new long[]{clearGeneration,lastClearedSessions,clearedSessions};}
    public static long[] counters(){return new long[]{starts,refreshes,stops,ACTIVE.size()};}
    public static long grainCount(){return grains;}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        var mc=Minecraft.getInstance();if(mc.isPaused())return;
        var iterator=ACTIVE.values().iterator();
        while(iterator.hasNext()) {
            var current=iterator.next();var owner=current.owner;
            boolean held=current.held();current.observed|=held;
            boolean invalid=mc.level!=current.level||!owner.isAlive()||owner.isRemoved()
                ||(!held&&(current.observed||owner==mc.player));
            boolean released=owner==mc.player&&(mc.screen!=null||!mc.options.keyAttack.isDown());
            boolean expired=owner.level().getGameTime()-current.lastTick>current.grace;
            if(invalid||released||expired) {
                current.end(!invalid);iterator.remove();
            }
        }
    }
    private NativeSustainedAudio(){}
}
