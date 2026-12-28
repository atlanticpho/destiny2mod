package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.client.render.NativeArcStartCameraWork;
import com.atlanticpho.destiny2mod.client.render.NativeThirdPersonCamera;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import java.util.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** Passive witnesses of the already paid F and already completed camera setup.
 * No source/profile sampling, camera selection/setter, ray, clock or draw call.
 * Expected track interpolation and baseline/feedback math are checked offline. */
public final class ArcNativeStartCameraWitness {
    private final UUID owner;private final int ownerId,work;private final long inventory;
    private final String sequence,track,selection;private final Object level;
    private final List<Map<String,Object>> observations=new ArrayList<>();
    private final Set<String> seen=new HashSet<>();private final Set<Long> appliedFrames=new LinkedHashSet<>(),cleanupFrames=new LinkedHashSet<>(),cleanupTicks=new LinkedHashSet<>();
    private final Set<Long> observedCasts=new LinkedHashSet<>();private final List<String> errors=new ArrayList<>();
    private long firstWorkFrame=-1,firstAppliedFrame=-1,lastAppliedFrame=-1;
    private boolean activeObserved,naturalEndObserved,stopObserved,firstSetupBeforeBegin;
    ArcNativeStartCameraWitness(long inventory,String sequence,int work,String track){
        var p=Minecraft.getInstance().player;if(p==null)throw new IllegalStateException("Camera observer needs existing local owner");
        this.owner=p.getUUID();ownerId=p.getId();level=p.level();this.inventory=inventory;this.sequence=sequence;this.work=work;this.track=track;
        selection="MC_paid_F_original_Work21_"+sequence+"_W"+work;
    }
    private static long number(Object value){return ((Number)value).longValue();}
    private static double[] vector(Vec3 v){return new double[]{v.x,v.y,v.z};}
    private static boolean exact(float a,float b){return Float.floatToRawIntBits(a)==Float.floatToRawIntBits(b);}
    static Map<String,Object> applied(NativeThirdPersonCamera.Applied a){
        var r=new LinkedHashMap<String,Object>();r.put("frame",a.frame());r.put("owner",a.owner());r.put("profile",a.profile());r.put("selection",a.selection());r.put("inventory",a.inventory());
        r.put("action",a.action());r.put("identity",a.identity());r.put("input_pitch",a.inputPitch());r.put("input_yaw",a.inputYaw());
        var s=a.source();r.put("selected_sample",Map.of("forward",s.forward(),"left",s.left(),"up",s.up(),"w",s.orientationW(),"x",s.orientationX(),"y",s.orientationY(),"z",s.orientationZ()));
        var p=a.presented();r.put("presented_offsets",Map.of("forward",p.forward(),"left",p.left(),"up",p.up()));
        r.put("position_transition_remaining_seconds",a.transitionRemaining());
        r.put("rotation_transition_remaining_seconds",a.angularTransitionRemaining());
        r.put("presented_orientation",List.of(p.orientationW(),p.orientationX(),p.orientationY(),p.orientationZ()));
        r.put("eye",vector(a.eye()));r.put("desired",vector(a.desired()));r.put("actual",vector(a.actual()));r.put("baseline_direction",vector(a.direction()));r.put("collision",a.collision());
        r.put("original_pitch_feedback",a.pitchFeedback());r.put("original_yaw_feedback",a.yawFeedback());
        r.put("applied_pitch",a.appliedPitch());r.put("applied_yaw",a.appliedYaw());r.put("applied_roll",a.appliedRoll());return r;
    }
    public void observe(String phase){
        if(cleanupFrames.size()>=2&&cleanupTicks.size()>=2)return;
        try{
            var mc=Minecraft.getInstance();var player=mc.player;if(player==null||player.level()!=level||!owner.equals(player.getUUID()))return;
            long frame=GuardianPoseSockets.frame(),tick=player.level().getGameTime();
            var rows=NativeArcStartCameraWork.snapshot().stream().filter(r->number(r.get("owner"))==ownerId&&owner.toString().equals(r.get("owner_uuid"))
                &&number(r.get("inventory_hash"))==inventory&&sequence.equals(r.get("source_sequence"))&&number(r.get("source_work"))==work&&track.equals(r.get("source_track"))).toList();
            if(rows.isEmpty())return;
            for(var row:rows){
                long cast=number(row.get("cast"));observedCasts.add(cast);boolean active=Boolean.TRUE.equals(row.get("active"));
                if(active){activeObserved=true;if(firstWorkFrame<0)firstWorkFrame=frame;}
                naturalEndObserved|=!active&&"original_Work21_end".equals(row.get("reason"));stopObserved|=!active&&"source_STOP".equals(row.get("reason"));
                var a=NativeThirdPersonCamera.lastApplied();var camera=mc.gameRenderer.getMainCamera();
                boolean back=mc.options.getCameraType()==CameraType.THIRD_PERSON_BACK&&mc.getCameraEntity()==player;
                boolean sameFrame=a!=null&&a.frame()==frame&&a.owner()==ownerId;
                boolean arc=sameFrame&&a.inventory()==inventory&&a.identity()==cast&&track.equals(a.profile())&&selection.equals(a.selection());
                boolean actualPosition=sameFrame&&a.actual().equals(camera.getPosition());
                boolean actualRotation=sameFrame&&exact(a.appliedPitch(),camera.getXRot())&&exact(a.appliedYaw(),camera.getYRot())&&exact(a.appliedRoll(),camera.getRoll());
                boolean selectedAtSetup=arc&&number(row.get("selected_camera_frame"))==a.frame();
                boolean joined=back&&selectedAtSetup&&actualPosition&&actualRotation;
                if(joined){appliedFrames.add(frame);lastAppliedFrame=frame;if(firstAppliedFrame<0)firstAppliedFrame=frame;}
                // Camera.setup precedes the source Work update in this frame.
                // The first active Work can therefore still have the generic
                // camera; that boundary never counts as an Arc application.
                boolean firstBoundary=active&&firstWorkFrame==frame&&sameFrame&&!arc&&number(row.get("selected_camera_frame"))<0;
                firstSetupBeforeBegin|=firstBoundary;
                boolean restored=back&&!active&&sameFrame&&!arc&&lastAppliedFrame>=0&&frame>lastAppliedFrame&&actualPosition&&actualRotation;
                if(restored&&"completed_render_frame".equals(phase)){cleanupFrames.add(frame);cleanupTicks.add(tick);}
                String key=phase+":"+frame+":"+tick+":"+cast+":"+active+":"+row.get("reason");if(!seen.add(key))continue;
                var out=new LinkedHashMap<String,Object>();out.put("phase",phase);out.put("world_frame",frame);out.put("client_tick",tick);out.put("owner_uuid",owner.toString());
                out.put("actual_source_work",new LinkedHashMap<>(row));out.put("camera_type",mc.options.getCameraType().name());out.put("camera_entity_is_actual_owner",mc.getCameraEntity()==player);
                out.put("last_applied",a==null?null:applied(a));out.put("actual_main_camera_position",vector(camera.getPosition()));
                out.put("actual_main_camera_pitch",camera.getXRot());out.put("actual_main_camera_yaw",camera.getYRot());out.put("actual_main_camera_roll",camera.getRoll());
                out.put("same_frame_applied_owner",sameFrame);out.put("same_actual_source_track_cast",arc);out.put("selected_at_this_camera_setup",selectedAtSetup);
                out.put("actual_position_equals_applied",actualPosition);out.put("actual_rotation_equals_applied",actualRotation);out.put("joined_actual_BACK_camera",joined);
                out.put("first_frame_setup_before_Work_begin",firstBoundary);out.put("restored_after_source_Work_end",restored);out.put("source_Work_may_end_after_setup_in_this_frame",!active&&arc);
                observations.add(out);
            }
        }catch(Throwable error){String text=error.toString();if(!errors.contains(text))errors.add(text);}
    }
    public Map<String,Object> finish(long paidIdentity,Set<Long> paidParents){
        observe("finish");var failures=new ArrayList<>(errors);
        if(paidIdentity==0||!observedCasts.equals(Set.of(paidIdentity))||!paidParents.equals(Set.of(GuardianActionIdentity.cast(paidIdentity))))failures.add("Camera Work must join this same one original paid F identity/parent");
        if(!activeObserved)failures.add("Original camera Work active state was not observed");
        if(appliedFrames.isEmpty())failures.add("No actual BACK frame applied the corresponding original track position and rotation");
        if(!naturalEndObserved)failures.add("Original camera Work natural end was not observed");
        if(cleanupFrames.size()<2||cleanupTicks.size()<2)failures.add("Camera restoration was not observed over two actual frames and client ticks");
        var out=new LinkedHashMap<String,Object>();out.put("attempted",true);out.put("complete",true);out.put("all_logic_passed",failures.isEmpty());out.put("failure",failures.isEmpty()?null:String.join("; ",failures));
        out.put("owner",ownerId);out.put("owner_uuid",owner.toString());out.put("inventory_hash",inventory);out.put("source_sequence",sequence);out.put("source_work",work);out.put("source_track",track);
        out.put("same_paid_F_identity",paidIdentity);out.put("same_paid_parent_casts",Set.copyOf(paidParents));out.put("observed_casts",Set.copyOf(observedCasts));out.put("actual_BACK_applied_frames",Set.copyOf(appliedFrames));
        out.put("source_active_observed",activeObserved);out.put("natural_Work_end_observed",naturalEndObserved);out.put("source_STOP_observed",stopObserved);out.put("actual_cleanup_frames",Set.copyOf(cleanupFrames));out.put("actual_cleanup_client_ticks",Set.copyOf(cleanupTicks));
        out.put("first_source_Work_frame",firstWorkFrame);out.put("first_actual_BACK_applied_frame",firstAppliedFrame);out.put("first_frame_setup_before_Work_begin_observed",firstSetupBeforeBegin);
        out.put("observations",List.copyOf(observations));out.put("expected_math_validation","Offline frozen track interpolation, shared metric, selected direction, original feedback and final actual camera; observer never samples a profile");
        out.put("new_F_requests",0);out.put("camera_source_sampling_or_step_or_setter_calls",0);out.put("native_creator_priority_anchor_or_FP_transition_recovered",false);out.put("visual_acceptance",false);return out;
    }
}
