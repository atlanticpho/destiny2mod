package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockPart;
import com.atlanticpho.destiny2mod.combat.HeatWeapons;
import com.atlanticpho.destiny2mod.combat.HeatWeaponState;
import com.google.gson.Gson;
import java.io.Reader;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Weapon-owned vent curves and mechanical shader prefixes. MC supplies the
 * authoritative vent stage; original action curves supply the opening value. */
public final class NativeThermalWeaponParts implements AutoCloseable {
    private static final class Part {String bone;float[] translation;}
    private static final class Stage {
        int source_frames;float source_duration_seconds;boolean loop;
        float[] sample_frames,curve_0797;
        float sample(float phase){
            float frame=Math.clamp(phase,0,1)*source_frames;
            int at=Arrays.binarySearch(sample_frames,frame);if(at>=0)return curve_0797[at];
            int hi=-at-1;if(hi==0)return curve_0797[0];if(hi==sample_frames.length)return curve_0797[curve_0797.length-1];
            int lo=hi-1;return curve_0797[lo]+(curve_0797[hi]-curve_0797[lo])*(frame-sample_frames[lo])/(sample_frames[hi]-sample_frames[lo]);
        }
    }
    static final class Profile {
        int schema;Part[] parts;Map<String,Stage> stages;
        NativeObjectChannels.Channel[] channels;NativeMechanicalDeformation[] deformations;
        Map<String,NativeMechanicalDeformation> meshPrograms=Map.of();
        void prepareMeshes(){
            if(schema==1)return;
            var meshes=new HashMap<String,NativeMechanicalDeformation>();
            for(var program:deformations){
                program.prepare();
                for(String bone:program.meshes.keySet())meshes.put(bone,program);
            }
            meshPrograms=meshes;
        }
    }
    private static final class Clock {ItemStack stack;String stage;double start;}
    private static final Map<net.minecraft.world.entity.LivingEntity,Clock> CLOCKS=new WeakHashMap<>();
    private static NativeThermalWeaponParts current;
    private Map<BedrockPart,float[]> saved;
    private Map<String,float[]> surfaces;
    private NativeThermalWeaponParts previous;
    private Profile activeProfile;private Map<String,float[]> inputs=Map.of();
    public static long appliedFrames;
    public static float lastOpening,lastDisplacement;
    public static void clear(){CLOCKS.clear();current=null;}
    static Profile profile(ResourceLocation id){return NativeWeaponDynamicDefinitions.thermal(id);}
    private static final Gson GSON=new Gson();
    static Profile read(Reader reader){
        var profile=GSON.fromJson(reader,Profile.class);profile.prepareMeshes();return profile;
    }
    public static float opening(ItemStack stack){
        var p=HeatWeapons.profile(stack);if(p==null)return 0;
        var s=HeatWeapons.state(stack);if(!s.venting())return 0;
        float partial=Minecraft.getInstance().isPaused()?0:Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
        if(s.entering())return Math.clamp(1-(s.phaseTicks()-partial)/Math.max(1f,p.ventEnterTicks),0,1);
        if(s.mode()==HeatWeaponState.EXIT)return Math.clamp((s.phaseTicks()-partial)/Math.max(1f,p.ventExitTicks),0,1);
        return 1;
    }
    public static boolean deforms(ResourceLocation gun,String bone){
        var definition=profile(gun);return definition!=null&&definition.meshPrograms.containsKey(bone);
    }
    public static NativeThermalWeaponParts begin(BedrockGunModel model,ItemStack stack){
        return begin(model,stack,null);
    }
    public static NativeThermalWeaponParts begin(BedrockGunModel model,ItemStack stack,net.minecraft.world.entity.LivingEntity owner){
        var scope=new NativeThermalWeaponParts();scope.previous=current;current=scope;
        try{
        var gun=IGun.getIGunOrNull(stack);
        var p=gun==null?null:profile(gun.getGunId(stack));
        if(p==null){
            if(owner!=null&&NativeWeaponInstance.same(stack,owner.getMainHandItem()))CLOCKS.remove(owner);
            return scope;
        }
        if(p.schema==2){
            scope.activeProfile=p;scope.surfaces=new HashMap<>();boolean held=owner!=null&&NativeWeaponInstance.same(stack,owner.getMainHandItem());
            var actual=held?owner.getMainHandItem():stack;var heat=HeatWeapons.state(actual);String name=heat.animationStage();
            var values=new HashMap<String,float[]>();float curve=0;
            if(name!=null&&held){
                var stage=p.stages.get(name);var rates=HeatWeapons.profile(actual);
                float partial=Minecraft.getInstance().isPaused()?0:Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
                double now=owner.level().getGameTime()+partial;var clock=CLOCKS.computeIfAbsent(owner,e->new Clock());
                if(!NativeWeaponInstance.same(clock.stack,actual)||!Objects.equals(clock.stage,name)){clock.stack=actual;clock.stage=name;clock.start=now;}
                float phase;
                if(name.equals("vent_enter"))phase=Math.clamp(1-(heat.phaseTicks()-partial)/Math.max(1f,rates.ventEnterTicks),0,1);
                else if(name.equals("vent_exit"))phase=Math.clamp(1-(heat.phaseTicks()-partial)/Math.max(1f,rates.ventExitTicks),0,1);
                else{float elapsed=(float)Math.max(0,(now-clock.start)/20/stage.source_duration_seconds);phase=stage.loop?elapsed-(float)Math.floor(elapsed):Math.min(1,elapsed);}
                curve=stage.sample(phase);
            }else if(held)CLOCKS.remove(owner);
            // Explicit MC reloader-state adapter for the original boolean
            // getter; the continuous scalar comes from the owned clip, never heat.
            values.put("ECDE609E",NativeObjectChannels.splat(name!=null&&held?1:0));
            values.put("0797F983",NativeObjectChannels.splat(curve));
            for(var c:p.channels)values.put(c.hash,c.expression.evaluate(values));
            scope.inputs=values;lastOpening=values.get("391A377D")[0];lastDisplacement=0;appliedFrames++;
            return scope;
        }
        if(owner!=null&&NativeWeaponInstance.same(stack,owner.getMainHandItem()))CLOCKS.remove(owner);
        float fraction=opening(stack),maximum=0;scope.saved=new LinkedHashMap<>();
        for(var row:p.parts){
            var part=model.getNode(row.bone);
            scope.saved.computeIfAbsent(part,bone->new float[]{bone.x,bone.y,bone.z});
            part.x+=row.translation[0]*fraction;part.y+=row.translation[1]*fraction;part.z+=row.translation[2]*fraction;
            for(float x:row.translation)maximum=Math.max(maximum,Math.abs(x*fraction));
        }
        lastOpening=fraction;lastDisplacement=maximum;appliedFrames++;return scope;
        }catch(RuntimeException|Error failure){scope.close();throw failure;}
    }
    /** Called once before every ordinary mesh consumer, including Iris's resident
     * atlas path. The immutable base VBO remains available for the next owner. */
    public static NativeMechanicalDeformation deformation(ResourceLocation gun,String bone){
        var profile=profile(gun);return profile==null?null:profile.meshPrograms.get(bone);
    }
    public static NativeMechanicalDeformation activeDeformation(String bone){
        var scope=current;return scope==null||scope.activeProfile==null?null:scope.activeProfile.meshPrograms.get(bone);
    }
    public static float[] vertices(String bone,float[] original,NativeMechanicalDeformation.Binding binding){
        var scope=current;if(scope==null||scope.activeProfile==null)return original;
        var program=scope.activeProfile.meshPrograms.get(bone);if(program==null||binding==null||binding.program()!=program)return original;
        return scope.surfaces.computeIfAbsent(bone,key->binding.apply(scope.inputs));
    }
    public static float[][] tangents(String bone,float[][] original){
        var scope=current;if(scope==null||scope.activeProfile==null)return original;
        var program=scope.activeProfile.meshPrograms.get(bone);return program==null?original:program.applyTangents(bone,original,scope.inputs);
    }
    @Override public void close(){try{if(saved!=null)saved.forEach((part,p)->{part.x=p[0];part.y=p[1];part.z=p[2];});saved=null;}
        finally{current=previous;surfaces=null;}}
}
