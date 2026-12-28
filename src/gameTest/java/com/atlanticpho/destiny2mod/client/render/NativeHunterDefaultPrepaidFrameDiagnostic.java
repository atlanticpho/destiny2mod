package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** Test-only readiness of the actual view before the real six-tick paid cast.
 * This does not replay an action, move its clock or permit a late held sample. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeHunterDefaultPrepaidFrameDiagnostic {
    private static final boolean ENABLED=System.getProperty("destiny2mod.solarGrenadeDiagnosticCase","").equals("defaultfp")
        &&(Boolean.getBoolean("destiny2mod.hunterSolarKnifeFullHarness")||Boolean.getBoolean("destiny2mod.proximityKnifeFullHarness"));
    private static final long MAX_FRAME_NANOS=100_000_000L;
    private static final int TOTAL_FRAMES=200,CONSECUTIVE_FRAMES=60;
    private static final class State {
        final long hash;final boolean firstPerson;final Path output;
        final Object level,player,viewer;
        long preWall=-1,preTick=-1,lastFinish=-1,lastFrame=-1;
        int total,consecutive;boolean requested;
        State(long hash,boolean firstPerson,Path output){
            var mc=Minecraft.getInstance();this.hash=hash;this.firstPerson=firstPerson;this.output=output;
            level=mc.level;player=mc.player;viewer=mc.getCameraEntity();
        }
    }
    private static State state;

    static boolean beforePaid(long hash,boolean firstPerson,Path output){
        if(!ENABLED)return true;var mc=Minecraft.getInstance();
        if(hash!=4016776973L&&hash!=4016776974L)throw new IllegalArgumentException("Only own Light/Proximity defaultfp cases enter the prepaid view gate");
        if(state==null||state.hash!=hash||state.firstPerson!=firstPerson||!state.output.equals(output)
                ||state.level!=mc.level||state.player!=mc.player||state.viewer!=mc.getCameraEntity())state=new State(hash,firstPerson,output);
        if(state.requested)throw new IllegalStateException("The same prepaid case already sent its paid request");
        long now=System.nanoTime();
        return actualView(state)&&state.total>=TOTAL_FRAMES&&state.consecutive>=CONSECUTIVE_FRAMES
            &&state.lastFinish>0&&now-state.lastFinish<MAX_FRAME_NANOS;
    }
    static void paidRequested(){
        if(!ENABLED)return;if(state==null||!beforePaid(state.hash,state.firstPerson,state.output))throw new IllegalStateException("Paid request lacks a current stable rendered view");
        state.requested=true;var row=base(state);row.addProperty("event","actual_paid_request_after_stable_rendered_view");write(state,row);
    }
    private static boolean actualView(State s){
        var mc=Minecraft.getInstance();
        if(mc.level!=s.level||mc.player!=s.player||mc.player==null||!mc.player.isAlive()||mc.player.isRemoved()
                ||mc.getCameraEntity()!=s.viewer||mc.screen!=null||!mc.options.getCameraType().isFirstPerson()
                ||mc.getWindow().getWidth()<=1||mc.getWindow().getHeight()<=1)return false;
        if(s.firstPerson)return mc.getCameraEntity()==mc.player&&!mc.options.hideGui;
        if(!(mc.getCameraEntity()instanceof net.minecraft.world.entity.decoration.ArmorStand observer))return false;
        var camera=mc.gameRenderer.getMainCamera();
        return camera.getPosition().distanceTo(observer.getEyePosition())<1e-4
            &&Math.abs(net.minecraft.util.Mth.wrapDegrees(camera.getYRot()-observer.getYRot()))<1e-4
            &&Math.abs(camera.getXRot()-observer.getXRot())<1e-4;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void beforeFrame(RenderFrameEvent.Pre event){
        if(!ENABLED||state==null||state.requested)return;var mc=Minecraft.getInstance();
        state.preWall=System.nanoTime();state.preTick=mc.level==null?-1:mc.level.getGameTime();
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void finishedFrame(RenderFrameEvent.Post event){
        if(!ENABLED||state==null||state.requested)return;var s=state;var mc=Minecraft.getInstance();long now=System.nanoTime(),frame=GuardianPoseSockets.frame();
        long duration=s.preWall<0?-1:now-s.preWall,interval=s.lastFinish<0?-1:now-s.lastFinish;
        boolean actual=actualView(s)&&frame!=s.lastFrame&&s.preWall>0;
        if(actual)s.total++;
        boolean fast=actual&&duration>=0&&duration<MAX_FRAME_NANOS&&interval>=0&&interval<MAX_FRAME_NANOS;
        s.consecutive=fast?s.consecutive+1:0;
        var row=base(s);row.addProperty("event","actual_prepaid_render_frame_finished");row.addProperty("actual_pose_frame",frame);
        row.addProperty("actual_frame_pre_wall_nanoseconds",s.preWall);row.addProperty("actual_frame_finish_wall_nanoseconds",now);
        row.addProperty("actual_frame_pre_world_tick",s.preTick);row.addProperty("actual_frame_finish_world_tick",mc.level==null?-1:mc.level.getGameTime());
        row.addProperty("actual_pre_to_finish_nanoseconds",duration);row.addProperty("actual_finish_to_finish_nanoseconds",interval);
        row.addProperty("actual_expected_view",actual);row.addProperty("actual_under_100ms_frame",fast);
        var receipt=NativeSolarFrameReceipt.latest();row.addProperty("actual_latest_source_receipt_serial",receipt==null?-1:receipt.serial());
        write(s,row);s.lastFinish=now;s.lastFrame=frame;s.preWall=-1;
    }
    private static JsonObject base(State s){
        var mc=Minecraft.getInstance();var row=new JsonObject();row.addProperty("actual_inventory_hash",s.hash);
        row.addProperty("expected_view",s.firstPerson?"FP_OWNER":"TP_OBSERVER");row.addProperty("actual_owner",mc.player==null?-1:mc.player.getId());
        row.addProperty("actual_camera_entity",mc.getCameraEntity()==null?-1:mc.getCameraEntity().getId());row.addProperty("actual_camera_type",mc.options.getCameraType().name());
        row.addProperty("actual_camera_position",mc.gameRenderer.getMainCamera().getPosition().toString());
        row.addProperty("actual_total_view_frames",s.total);row.addProperty("actual_consecutive_under_100ms_frames",s.consecutive);
        row.addProperty("required_total_frames",TOTAL_FRAMES);row.addProperty("required_consecutive_frames",CONSECUTIVE_FRAMES);
        row.addProperty("actual_paid_request_sent",s.requested);row.addProperty("development_diagnostic",true);return row;
    }
    private static void write(State s,JsonObject row){
        try{Files.createDirectories(s.output);Files.writeString(s.output.resolve("prepaid-render-frames.jsonl"),row+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}
        catch(java.io.IOException error){throw new IllegalStateException("Actual prepaid frame journal failed",error);}
    }
    private NativeHunterDefaultPrepaidFrameDiagnostic(){}
}
