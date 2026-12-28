package com.atlanticpho.destiny2mod.client.mobility;

import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.mobility.SparrowEntity;
import com.google.gson.JsonParser;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.sounds.*;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.player.Player;

/** Original settled seat pose and Wwise media, driven by Minecraft vehicle state.
 * MC drives connected transitions/dynamics and audio roles; native IK and Wwise DSP are not emulated.
 */
public final class SparrowPresentationClient extends SimplePreparableReloadListener<Map<String,List<ResourceLocation>>> {
    private static Map<String,List<ResourceLocation>> audio=Map.of();
    private static final Map<UUID,State> states=new HashMap<>();
    private static ClientLevel level;

    @Override protected Map<String,List<ResourceLocation>> prepare(ResourceManager manager,ProfilerFiller profiler) {
        try(var reader=manager.getResourceOrThrow(ResourceLocation.parse("destiny2mod:mobility/sparrow_audio.json")).openAsReader()) {
            Map<String,List<ResourceLocation>> result=new HashMap<>();
            JsonParser.parseReader(reader).getAsJsonObject().entrySet().forEach(e->{
                List<ResourceLocation> voices=new ArrayList<>();
                e.getValue().getAsJsonArray().forEach(v->voices.add(ResourceLocation.parse(v.getAsString())));
                result.put(e.getKey(),List.copyOf(voices));
            });
            for(String role:List.of("engine","boost_engine","idle_jet","cruise_jet","boost_jet"))
                if(!result.containsKey(role)||result.get(role).isEmpty())throw new IllegalStateException("Missing Sparrow audio role "+role);
            return Map.copyOf(result);
        }catch(Exception e){throw new IllegalStateException("Original Sparrow audio manifest failed",e);}
    }
    @Override protected void apply(Map<String,List<ResourceLocation>> value,ResourceManager manager,ProfilerFiller profiler){reset();audio=value;}
    private static void reset(){states.values().forEach(State::stop);states.clear();}

    public static void tick(){
        var mc=Minecraft.getInstance();
        if(level!=mc.level){reset();level=mc.level;}
        if(level==null||mc.isPaused())return;
        Set<UUID> seen=new HashSet<>();
        for(var entity:com.atlanticpho.destiny2mod.client.RenderSubjects.of(level).sparrows())if(entity instanceof SparrowEntity sparrow&&sparrow.isAlive()&&!sparrow.getPassengers().isEmpty()) {
            seen.add(sparrow.getUUID());
            states.computeIfAbsent(sparrow.getUUID(),id->new State()).tick(sparrow);
        }
        states.entrySet().removeIf(e->{if(seen.contains(e.getKey()))return false;e.getValue().stop();return true;});
    }
    public static EmoteClient.Sample sample(Player player,float partial){
        if(!player.isAlive()||!(player.getVehicle() instanceof SparrowEntity sparrow))return null;
        int gesture=sparrow.gesture();
        float age=(float)(player.level().getGameTime()-sparrow.gestureStarted()+partial);
        boolean playing=gesture>=0&&age>=0&&age<SparrowEntity.gestureTicks(gesture);
        var motion=GuardianMotionClips.motion(sparrow instanceof com.atlanticpho.destiny2mod.mobility.PikeEntity pike&&!playing
                ?(pike.heavy?"pike/heavy":"pike/normal"):"sparrow/"+(playing?SparrowEntity.gestureClip(gesture):"driver_seated"));if(motion==null)return null;
        var clip=motion.clip();
        if(!playing){
            var state=states.get(sparrow.getUUID());
            float pitch=state==null?0:Mth.lerp(partial,state.oldPitch,state.pitch);
            float roll=state==null?0:Mth.lerp(partial,state.oldRoll,state.roll);
            if(state==null)clip=SparrowRiderPose.sample(motion.rider(),SparrowRiderPose.seated(sparrow,partial),pitch,roll);
            else{
                long tick=player.level().getGameTime();
                if(state.pose==null||state.poseTick!=tick||state.posePartial!=partial||state.posePhase!=sparrow.ridePhase()){
                    state.pose=SparrowRiderPose.sample(motion.rider(),SparrowRiderPose.seated(sparrow,partial),pitch,roll);
                    state.poseTick=tick;state.posePartial=partial;state.posePhase=sparrow.ridePhase();
                }
                clip=state.pose;
            }
        }
        return new EmoteClient.Sample(clip,playing?age:0,1);
    }
    public static int voiceCount(){return states.values().stream().mapToInt(s->s.voices.size()).sum();}
    public static long playingVoiceCount(){return states.values().stream().flatMap(s->s.voices.values().stream()).filter(Minecraft.getInstance().getSoundManager()::isActive).count();}

    private static final class State {
        boolean cruising;
        float oldPitch,pitch,oldRoll,roll,lastSpeed,lastYaw;
        boolean initialized;
        GuardianMotionClips.Clip pose;long poseTick;float posePartial;int posePhase;
        final Map<ResourceLocation,Voice> voices=new HashMap<>();
        void tick(SparrowEntity sparrow){
            if(!initialized){lastYaw=sparrow.getYRot();initialized=true;}
            oldPitch=pitch;oldRoll=roll;
            float targetPitch=sparrow.ridePhase()!=0?0:Mth.clamp((sparrow.groundSpeed()-lastSpeed)*1.2f+(sparrow.boosting()?.07f:0)-(float)sparrow.getDeltaMovement().y*.06f,-.12f,.12f);
            float targetRoll=sparrow.ridePhase()!=0?0:Mth.clamp(Mth.wrapDegrees(sparrow.getYRot()-lastYaw)*-.025f,-.16f,.16f)*Math.min(1,sparrow.groundSpeed()*5);
            pitch=Mth.lerp(.3f,pitch,targetPitch);roll=Mth.lerp(.3f,roll,targetRoll);
            if(Math.abs(pitch)<.0001f)pitch=0;if(Math.abs(roll)<.0001f)roll=0;
            lastSpeed=sparrow.groundSpeed();lastYaw=sparrow.getYRot();
            // Hysteresis prevents near-zero speed jitter from restarting the jet loops.
            if(sparrow.groundSpeed()>.08f)cruising=true;else if(sparrow.groundSpeed()<.035f)cruising=false;
            voices.entrySet().removeIf(e->e.getValue().isStopped());
            voices.values().forEach(v->v.target=0);
            role(sparrow,sparrow.boosting()?"boost_engine":"engine",.42f);
            role(sparrow,sparrow.boosting()?"boost_jet":cruising?"cruise_jet":"idle_jet",.28f);
        }
        void role(SparrowEntity sparrow,String role,float gain){
            var ids=audio.getOrDefault(role,List.of());
            for(var id:ids){
                var voice=voices.get(id);
                if(voice==null){voice=new Voice(sparrow,id);voices.put(id,voice);Minecraft.getInstance().getSoundManager().play(voice);}
                voice.target=gain/Math.max(1,ids.size());
            }
        }
        void stop(){voices.values().forEach(Voice::finish);voices.clear();}
    }
    private static final class Voice extends EntityBoundSoundInstance {
        private final SparrowEntity sparrow;
        float target;
        Voice(SparrowEntity entity,ResourceLocation id){
            super(SoundEvent.createVariableRangeEvent(id),SoundSource.PLAYERS,.001f,1,entity,entity.getUUID().getLeastSignificantBits());
            sparrow=entity;looping=true;delay=0;
        }
        @Override public boolean canStartSilent(){return true;}
        @Override public void tick(){
            super.tick();
            if(sparrow.isRemoved()||!sparrow.isAlive()||sparrow.getPassengers().isEmpty()){finish();return;}
            volume=Mth.approach(volume,target,.07f);
            if(target==0&&volume==0)finish();
        }
        void finish(){stop();}
    }
}
