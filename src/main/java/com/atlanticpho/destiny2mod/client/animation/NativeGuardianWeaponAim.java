package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationLayerClock;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationParameters;
import com.atlanticpho.destiny2mod.client.render.NativeWeaponInstance;
import com.google.gson.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Body-owned iron_sight_offset keys and parameter program, with MC input adapters. */
final class NativeGuardianWeaponAim {
    private record Layer(String clip,String reference,float end,String weight,NativeAnimationLayerClock.Spec clock) {}
    private static final Map<Player,State> STATES=new WeakHashMap<>();
    private static Map<ResourceLocation,Map<String,Layer>> profiles=Map.of();
    private static NativeAnimationParameters.Program program;
    private static Object world;
    private static final class State {
        ItemStack stack;int slot;NativeAnimationParameters parameters;
        double updated=Double.NaN;float phase,weight;
        GuardianMotionClips.Clip base,result;
    }
    static void clear(){STATES.clear();world=null;}
    record Resources(Map<ResourceLocation,Map<String,Layer>> profiles,NativeAnimationParameters.Program program){}
    private static void ensureWorld(){var level=Minecraft.getInstance().level;if(world!=level){world=level;STATES.clear();}}
    static Resources prepare(JsonObject root,java.util.Set<String> requested){
        var loaded=new HashMap<ResourceLocation,Map<String,Layer>>();
        for(var entry:root.getAsJsonObject("profiles").entrySet()){
            var stances=new HashMap<String,Layer>();
            for(var stance:entry.getValue().getAsJsonObject().entrySet()){
                var row=stance.getValue().getAsJsonObject();String clip=row.get("clip").getAsString(),reference=row.get("reference").getAsString();
                float end=row.get("end").getAsFloat();String weight=row.get("weight_parameter").getAsString();
                var clock=NativeAnimationLayerClock.Spec.read(row.getAsJsonObject("clock"));
                requested.add(clip);requested.add(reference);
                stances.put(stance.getKey(),new Layer(clip,reference,end,weight,clock));
            }
            loaded.put(ResourceLocation.parse(entry.getKey()),Map.copyOf(stances));
        }
        var program=NativeAnimationParameters.compileProgram(root.getAsJsonObject("parameter_program"));
        return new Resources(Map.copyOf(loaded),program);
    }
    static void resources(Resources prepared){clear();profiles=prepared.profiles();program=prepared.program();}
    static GuardianMotionClips.Clip compose(Player player,float partial,GuardianMotionClips.Clip base){
        ensureWorld();var stack=player.getMainHandItem();var gun=IGun.getIGunOrNull(stack);
        if(gun==null||program==null)return base;
        var profile=profiles.get(gun.getGunId(stack));if(profile==null)return base;
        var layer=profile.get(player.isCrouching()?"crouch":"stand");if(layer==null)return base;
        var clip=GuardianMotionClips.get(layer.clip);var reference=GuardianMotionClips.get(layer.reference);
        if(clip==null||reference==null||!clip.localRig()||!reference.localRig())return base;
        int slot=NativeWeaponInstance.slot(player);var s=STATES.get(player);
        if(s==null||s.slot!=slot||!NativeWeaponInstance.same(s.stack,stack)){
            s=new State();s.stack=stack.copy();s.slot=slot;s.parameters=program.newState();STATES.put(player,s);
        }
        partial=SourceSwordPoseCache.partial(partial);double now=player.level().getGameTime()+(double)partial;
        if(now==s.updated&&base==s.base)return s.result;
        if(!Double.isFinite(s.updated)||now>s.updated){
            float dt=Double.isFinite(s.updated)?(float)Math.max(0,(now-s.updated)/20):0;
            float scope=IGunOperator.fromLivingEntity(player).getSynAimingProgress();
            if(player==Minecraft.getInstance().player&&player instanceof LocalPlayer local)
                scope=com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator.fromLocalPlayer(local).getClientAimingProgress(partial);
            float body=Mth.rotLerp(partial,player.yBodyRotO,player.yBodyRot);
            float yaw=Mth.wrapDegrees(player.getViewYRot(partial)-body)*(float)(Math.PI/180);
            float pitch=-player.getViewXRot(partial)*(float)(Math.PI/180);
            // These are actual MC inputs to the exact source slots, not a claim
            // that the native Destiny actor's input producer runs in Minecraft.
            s.parameters.begin(dt,Map.of("43A361CE",NativeAnimationParameters.scalar(Math.clamp(scope,0,1))),
                Map.of(10,new float[]{yaw,pitch,0,0}),Map.of());
            s.phase=Math.clamp(s.parameters.read(layer.clock.parameter())[0],0,1);
            s.weight=Math.clamp(s.parameters.read(layer.weight)[0],0,1);s.updated=now;
        }
        float time=NativeAnimationLayerClock.advance(layer.clock,0,layer.end,0,true,s.phase);
        s.base=base;s.result=s.weight<=0?base:GuardianPoseComposition.weaponDelta(base,clip,reference,time,s.weight,false);
        return s.result;
    }
    private NativeGuardianWeaponAim(){}
}
