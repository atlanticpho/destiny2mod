package com.atlanticpho.destiny2mod.ability;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import static com.atlanticpho.destiny2mod.network.GuardianActionPacket.*;

/** 245298 independent 8B42 translation. Only the admitted axis is exported.
 * MC horizontal attack movement is independent from the vertical tracks. */
public final class NativeCastTranslations {
    private static final String PATH="/data/destiny2mod/native_cast_translations.json";
    public static final class Track {
        public final int duration;
        private final float[] samples;
        private Track(com.google.gson.JsonObject row){
            var source=row.getAsJsonArray("values");
            duration=row.get("duration").getAsInt();
            samples=new float[source.size()];
            for(int i=0;i<samples.length;i++)samples[i]=source.get(i).getAsFloat();
        }
        float frame(double time){return (float)(Math.clamp(time,0,duration)*(samples.length-1)/duration);}
        float sample(float frame){
            int a=(int)frame,b=Math.min(samples.length-1,a+1);
            return samples[a]+(samples[b]-samples[a])*(frame-a)-samples[0];
        }
        double blocks(double time){return NativeSkillMetric.blocks(sample(frame(time)));}
    }
    record Data(Map<String,Track> tracks,Map<Integer,Track> forward,Map<Integer,Track> left,Map<Integer,Track> attack) {}
    static Data prepare(GuardianAdditionalComponents.Inputs inputs)throws IOException{
        var tracks=new HashMap<String,Track>();
        var forward=new HashMap<Integer,Track>();
        var left=new HashMap<Integer,Track>();
        var attack=new HashMap<Integer,Track>();
        for(var node:inputs.json(PATH).getAsJsonArray("tracks")){
            var row=node.getAsJsonObject();
            var track=new Track(row);
            if(row.has("attack_action")){
                attack.put(row.get("attack_action").getAsInt(),track);
            }else if(row.has("cast_action")){
                (row.get("axis").getAsInt()==0?forward:left).put(row.get("cast_action").getAsInt(),track);
            }else{
                tracks.put(row.get("clip").getAsString(),track);
            }
        }
        return new Data(tracks,forward,left,attack);
    }
    public static boolean vertical(int action){return action==NATIVE_STORMS_EDGE||action==NATIVE_TWILIGHT_ARSENAL||action==NATIVE_SILENCE_AND_SQUALL||action==NATIVE_SHIVER_STRIKE;}
    public static Track verticalTrack(int action){
        if(!vertical(action))throw new IllegalArgumentException("Not a vertical action");
        return GuardianSkillDefinitions.additionalComponents().castTracks().tracks().get(
            action==NATIVE_STORMS_EDGE?"80A8ACCE":action==NATIVE_TWILIGHT_ARSENAL?"80A8AC96":action==NATIVE_SILENCE_AND_SQUALL?"80A8AB62":"80A8AB67");
    }
    static Track phantom(boolean airborne){
        return GuardianSkillDefinitions.additionalComponents().castTracks().tracks()
                .get(airborne?"80A8B55A":"80A8B4F5");
    }
    static Track slam(){return GuardianSkillDefinitions.additionalComponents().castTracks().tracks().get("80A8AB91");}
    static Track forward(int action){return GuardianSkillDefinitions.additionalComponents().castTracks().forward().get(action);}
    static Track left(int action){return GuardianSkillDefinitions.additionalComponents().castTracks().left().get(action);}
    /** One accepted attack phase. Retain its track across reloads, never a player.
     * Facing is fixed on admission. Advance signed sample differences, including
     * the authored backswing. Blocked distance is never repaid on a later tick. */
    static final class AttackMotion {
        private final Track track;
        private final Vec3 direction;
        private final GuardianActionPacket phase;
        private final GuardianActionAuthority.Channel channel;
        private double distance;
        private AttackMotion(Track track,float yaw,GuardianActionPacket phase,GuardianActionAuthority.Channel channel){
            this.track=track;
            this.direction=Vec3.directionFromRotation(0,yaw);
            this.phase=phase;
            this.channel=channel;
        }
        boolean advance(ServerPlayer owner){
            if(GuardianActionAuthority.tracking(owner,channel)!=phase)return false;
            long age=owner.level().getGameTime()-phase.start();
            if(age<=0)return true;
            double next=track.blocks(age);
            double increment=next-distance;
            Vec3 step=direction.scale(increment);
            // Unsubmitted subpixel deltas still belong to the next sample.
            // After a collision only the authored difference may be applied.
            if(!NativeMeleeAnimations.submittable(step))return age<track.duration;
            distance=next;
            // MC living targets generally do not block Player.move. Constrain the
            // approach at contact so a short-range target cannot end up BEHIND
            // the strike plane before the existing damage tick. No early damage.
            if(increment>0){
                var box=owner.getBoundingBox();
                var from=box.getCenter();
                for(var target:owner.level().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
                        box.expandTowards(step),t->MeleeCombat.enemy(owner,t))){
                    var contact=target.getBoundingBox().inflate(box.getXsize()*.5,box.getYsize()*.5,box.getZsize()*.5);
                    var center=contact.getCenter();
                    if((center.x-from.x)*direction.x+(center.y-from.y)*direction.y+(center.z-from.z)*direction.z<=0)continue;
                    if(contact.inflate(1e-6).contains(from))return age<track.duration;
                    var hit=contact.clip(from,from.add(step));
                    if(hit.isPresent())step=hit.get().subtract(from);
                }
            }
            boolean moved=!NativeMeleeAnimations.submittable(step)||NativeRoamingSupers.moveRoot(owner,step);
            return moved&&age<track.duration;
        }
    }
    static AttackMotion attack(GuardianActionPacket packet,float yaw,GuardianActionAuthority.Channel channel){
        if(packet==null)return null;
        var track=GuardianSkillDefinitions.additionalComponents().castTracks().attack().get(packet.action());
        return track==null?null:new AttackMotion(track,yaw,packet,channel);
    }
    private NativeCastTranslations(){}
}
