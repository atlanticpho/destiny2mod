package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.client.mobility.EmoteClient;
import com.atlanticpho.destiny2mod.client.mobility.EmotePose;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.network.StormsEdgeArrivalPacket;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.IdentityHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

/** Actual server arrival owns this pose; recast-budget closure does not.
 * Current 245114 resources use the separately identified 245048 decoder.
 * Target support query selects bank2134/2141. Host airborne independently
 * supplies source property6A68789F on2141; it never selects the arrival bank. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeStormsEdgeMotion {
    public static final float SOURCE_END_TICKS=40f*20f/30f;
    private static final String PREFIX="arc/storms_edge_arrival_";
    private static ClientLevel world;
    private static final Map<Player,Arrival> ARRIVALS=new IdentityHashMap<>();
    private static final class Arrival {
        final Player owner;final StormsEdgeArrivalPacket packet;
        final NativeSkillCastClock clock;final float facing;
        boolean stopped,consumed,airborne,serverNaturalEnd;String reason="active",clip;
        long consumedFrame=-1;float consumedTime;
        GuardianActionClient.MotionFrame frame;
        Arrival(Player owner,StormsEdgeArrivalPacket packet,double ordinal){
            this.owner=owner;this.packet=packet;facing=packet.yaw();
            clock=new NativeSkillCastClock(packet.serverTick(),packet.publishedTick(),ordinal);
        }
        int bank(){return packet.queryHit()?2134:2141;}
    }
    public static void clear(){ARRIVALS.clear();com.atlanticpho.destiny2mod.client.render.NativeStormsEdgeSocketSource.clearCompleted();world=null;}
    private static void sync(){var level=Minecraft.getInstance().level;if(world!=level){ARRIVALS.clear();com.atlanticpho.destiny2mod.client.render.NativeStormsEdgeSocketSource.clearCompleted();world=level;}}
    public static void receive(StormsEdgeArrivalPacket packet){
        sync();if(world==null)return;
        if(!(world.getEntity(packet.ownerId()) instanceof Player owner))return;
        com.atlanticpho.destiny2mod.client.NativeBladeRootMotionClient.arrival(packet.ownerId(),packet.castIdentity());
        var old=ARRIVALS.get(owner);
        if(old!=null){
            if(packet.sessionId()<old.packet.sessionId()||packet.castIdentity()<old.packet.castIdentity())return;
            if(packet.castIdentity()==old.packet.castIdentity()){
                if(packet.sessionId()!=old.packet.sessionId()||packet.serverTick()<old.packet.serverTick())return;
                // Authority expiry does not estimate transport latency or cut
                // the last frames off the independent received pose clock.
                if(packet.naturalEnd())old.serverNaturalEnd=true;
                else if(packet.stopped()){old.stopped=true;old.reason="server_stop";old.frame=null;}
                // Duplicate START must neither seek nor restart a completed pose.
                return;
            }
        }
        var actual=new Arrival(owner,packet,NativeSkillClientClock.eventOrdinal(
            Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)));
        if(packet.stopped()){actual.stopped=true;actual.reason="server_stop_before_start";}
        ARRIVALS.put(owner,actual);
    }
    private static Arrival active(Player player,float partial){
        sync();var state=ARRIVALS.get(player);
        if(state==null||state.stopped)return null;
        if(player.level()!=world||world.getEntity(player.getId())!=player||!player.isAlive()||player.isRemoved()||player.isSpectator()){
            state.stopped=true;state.reason="owner_ineligible";state.frame=null;return null;
        }
        if(state.clock.elapsedTicks(NativeSkillClientClock.eventOrdinal(partial))>=SOURCE_END_TICKS){
            state.stopped=true;state.reason="source_end";state.frame=null;return null;
        }
        return state;
    }
    public static boolean active(Player player){return active(player,0)!=null;}
    /** Skin, armor and hand consumers reuse one completed frame. */
    public static GuardianActionClient.MotionFrame frame(Player player,float partial){
        var state=active(player,partial);if(state==null)return null;
        float time=(float)state.clock.elapsedTicks(NativeSkillClientClock.eventOrdinal(partial));
        boolean airborne=!player.onGround();long render=GuardianPoseSockets.frame();
        if(state.frame!=null&&state.consumedFrame==render&&state.consumedTime==time&&state.airborne==airborne)return state.frame;
        String name=state.bank()==2134?PREFIX+"2134_airborne_0":airborne?PREFIX+"2141_airborne_1":PREFIX+"2141_airborne_0";
        var source=GuardianMotionClips.get(name);
        if(source==null)throw new IllegalStateException("Source-bound Storm arrival clip missing: "+name);

        var body=EmotePose.sample(source,time,1);
        // These presentation IDs are source bank identities, not new server
        // GuardianAction kinds and not a replacement for the paid throw.
        var definition=state.frame!=null&&name.equals(state.clip)?state.frame.definition():new GuardianActionDefinitions.Definition(state.bank(),name,GuardianActionPlayback.Mode.SOURCE_ONCE,true,false);
        var result=new GuardianActionClient.MotionFrame(definition,body,new GuardianActionPlayback.Sample(time,1,true));
        state.frame=result;state.consumed=true;state.consumedFrame=render;
        state.consumedTime=time;state.airborne=airborne;state.clip=name;
        com.atlanticpho.destiny2mod.client.render.NativeStormsEdgeSocketSource.completed(player,
            state.packet.sessionId(),state.packet.castIdentity(),name,result,render,time);
        return result;
    }
    public static EmoteClient.Sample presentation(Player player,float partial){
        var frame=frame(player,partial);return frame==null?null:new EmoteClient.Sample(frame.clip(),0,1);
    }
    public static Float facingYaw(Player player,float partial){var state=active(player,partial);return state==null?null:state.facing;}
    /** A prop shares this completed arrival frame and its independent identity. */
    public record HeldFrame(long sessionId,long castIdentity,int sourceBank,float sourceTime,
            String bodyClip,GuardianMotionClips.Clip body){}
    public static HeldFrame heldFrame(Player player,float partial){
        var frame=frame(player,partial);var state=active(player,partial);
        return frame==null||state==null?null:new HeldFrame(state.packet.sessionId(),state.packet.castIdentity(),
            state.bank(),state.consumedTime,state.clip,frame.clip());
    }
    public static boolean ownsHeld(Player player,long cast,int bank,String clip,float sourceTime){
        var state=active(player,0);
        return state!=null&&state.packet.castIdentity()==cast&&state.bank()==bank&&clip.equals(state.clip)
            &&state.consumedTime==sourceTime&&state.consumedFrame==GuardianPoseSockets.frame();
    }
    /** Read-only identity admission for the sidecar of this exact completed
     * body. It must not call frame(), heldFrame() or advance the source clock. */
    public static boolean ownsCompletedFrame(Player player,long session,long cast,long renderFrame){
        sync();var state=ARRIVALS.get(player);
        return state!=null&&state.consumed&&!state.stopped&&player.level()==world&&player.isAlive()&&!player.isRemoved()&&!player.isSpectator()
                &&state.packet.sessionId()==session&&state.packet.castIdentity()==cast&&state.frame!=null
                &&state.consumedFrame==renderFrame&&renderFrame==GuardianPoseSockets.frame();
    }
    public static boolean ownsCompletedFrame(Player player,long session,long cast,GuardianMotionClips.Clip body,long renderFrame,float time){
        sync();var state=ARRIVALS.get(player);
        return state!=null&&!state.stopped&&player.level()==world&&player.isAlive()&&!player.isRemoved()&&!player.isSpectator()
            &&state.packet.sessionId()==session&&state.packet.castIdentity()==cast&&state.frame!=null&&state.frame.clip()==body
            &&state.consumedFrame==renderFrame&&renderFrame==GuardianPoseSockets.frame()&&state.consumedTime==time;
    }
    /** Read-only actual-consumer evidence; does not request or sample a pose. */
    public static Map<String,Object> snapshot(Player player){
        sync();var state=ARRIVALS.get(player);if(state==null)return Map.of("received",false,"consumed",false);
        var out=new LinkedHashMap<String,Object>();
        out.put("received",true);out.put("consumed",state.consumed);out.put("stopped",state.stopped);out.put("reason",state.reason);
        out.put("server_natural_end_received",state.serverNaturalEnd);
        out.put("owner",player.getId());out.put("session",state.packet.sessionId());out.put("cast",state.packet.castIdentity());
        out.put("arrival_server_tick",state.packet.serverTick());out.put("arrival_x",state.packet.x());out.put("arrival_y",state.packet.y());out.put("arrival_z",state.packet.z());
        out.put("target_adjustment_query_hit",state.packet.queryHit());out.put("source_bank_row",state.bank());
        out.put("source_main_clip","80A8ACD4");out.put("source_route_index",state.bank()==2134?65535:1314);
        out.put("source_end_ticks",SOURCE_END_TICKS);out.put("source_duration_scale",1);
        out.put("source_reader_version","245048");out.put("source_resource_version","245114");out.put("current245114_reader_verified",false);
        out.put("native_target_query_recreated",false);out.put("MC_target_support_query_adapter",true);
        out.put("clock_origin","independent actual arrival server tick plus continuous receipt simulation ordinal");
        out.put("receipt_ordinal",state.clock.receivedOrdinal());out.put("actual_elapsed_ticks",state.clock.lastElapsedTicks());
        out.put("render_frame",state.consumedFrame);out.put("source_time_ticks",state.consumedTime);
        out.put("source_layer_weight_property","6A68789F");out.put("MC_airborne_provider",state.airborne);
        out.put("source_layer_weight",state.bank()==2141&&state.airborne?1:0);out.put("facing_at_arrival",state.facing);
        if(state.clip!=null)out.put("actual_clip",state.clip);
        if(state.frame!=null){
            out.put("actual_completed_clip_identity",System.identityHashCode(state.frame.clip()));
            out.put("actual_torso_rotation",state.frame.clip().sample("torso.rotation",0));
            out.put("actual_torso_joint_rotation",state.frame.clip().sample("torso.joint_rotation",0));
            out.put("actual_left_leg_rotation",state.frame.clip().sample("leftLeg.rotation",0));
            out.put("actual_right_arm_rotation",state.frame.clip().sample("rightArm.rotation",0));
        }
        return out;
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){clear();}
    @SubscribeEvent public static void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event){
        sync();for(var player:java.util.List.copyOf(ARRIVALS.keySet())){
            active(player,0);
            if(player.isRemoved()||player.level()!=world)ARRIVALS.remove(player);
        }
    }
    @SubscribeEvent public static void removed(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent event){
        if(event.getLevel().isClientSide&&event.getEntity() instanceof Player player){var state=ARRIVALS.remove(player);if(state!=null){state.stopped=true;state.reason="owner_removed";state.frame=null;}}
    }
    private NativeStormsEdgeMotion(){}
}
