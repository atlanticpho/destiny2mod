package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.entity.ShootResult;
import com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.client.render.NativeWeaponLayers;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.world.phys.Vec3;

/** Actual rendered wrists plus accepted shots. No substituted pose/heat values. */
final class RenegadesHeldContinuityProbe {
    private static String slug;
    private static int tick,view,shots,cooldownFrames;
    private static long serial;
    private static int lastRotorCapture;
    private static final java.util.concurrent.ExecutorService WRITER=java.util.concurrent.Executors.newSingleThreadExecutor(r->{var t=new Thread(r,"renegades-evidence-png");t.setDaemon(true);return t;});
    private static final List<java.util.concurrent.CompletableFuture<Void>> pendingImages=new ArrayList<>();
    private static double maximumStep;
    private static final Map<String,Vec3> previous=new HashMap<>();
    private static final List<Map<String,Object>> frames=new ArrayList<>();
    private static String capture;
    private static boolean bitter;
    private static final Map<String,org.joml.Matrix4f> meshPoses=new HashMap<>();
    private static final List<Runnable> undoMeshProbes=new ArrayList<>();
    private static void meshProbes(Minecraft mc){
        var model=com.atlanticpho.destiny2mod.api.TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getGunModel();
        if(Boolean.getBoolean("destiny2mod.renegadesHideDistortion")){
            var part=model.getNode("mesh_80d23a32_26_0");boolean visible=part.visible;part.visible=false;
            undoMeshProbes.add(()->part.visible=visible);
        }
        for(String name:List.of("mesh_80d23a32_0_0","mesh_80d23a32_0_1","mesh_80d23a32_8_1")){
            var part=model.getNode(name);check(part!=null&&!part.cubes.isEmpty(),"actual rotor mesh exists: "+name);
            for(int i=0;i<part.cubes.size();i++){
                int index=i;var original=part.cubes.get(i);
                part.cubes.set(i,(pose,consumer,light,overlay,r,g,b,a)->{
                    if(!com.atlanticpho.destiny2mod.client.compat.IrisShadowPass.active())meshPoses.put(name,new org.joml.Matrix4f(pose.pose()));
                    original.compile(pose,consumer,light,overlay,r,g,b,a);
                });
                undoMeshProbes.add(()->part.cubes.set(index,original));
            }
        }
    }
    static void begin(String weapon) {
        slug=weapon;tick=view=shots=cooldownFrames=0;lastRotorCapture=-1;serial=0;maximumStep=0;
        previous.clear();frames.clear();capture=null;bitter=slug.equals("weapon_954563454");
        meshPoses.clear();if(bitter)meshProbes(Minecraft.getInstance());
    }
    static boolean firstPerson(){return view==1;}
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(slug+" held continuity tick="+tick+" view="+view+": "+message);}
    static boolean tick(Minecraft mc) throws Exception {
        tick++;var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        mc.options.keyAttack.setDown(tick>=21&&tick<=60);op.aim(false);
        if(tick>=21&&tick<=60&&op.shoot()==ShootResult.SUCCESS)shots++;
        if(tick==20)capture="idle";
        if(tick==22)capture="fire-entry";
        if(tick==36)capture="fire-held";
        if(tick==60)capture="last-shot";
        if(tick==80)capture="release";
        if(tick==185)capture="settled";
        if(bitter&&tick==36){
            var rotor=NativeWeaponLayers.snapshot(mc.player);
            check(rotor!=null&&rotor.shots()>0&&rotor.speed()>.9,"accepted shots drive original rotor");serial=rotor.serial();
        }
        if(bitter&&tick==65){var rotor=NativeWeaponLayers.snapshot(mc.player);
            check(rotor!=null&&rotor.serial()==serial&&rotor.speed()>0&&rotor.speed()<1,"release preserves native coasting");}
        if(tick<=190)return false;
        mc.options.keyAttack.setDown(false);
        check(shots>0,"real network shots accepted");
        if(view==0){if(slug.equals("weapon_71057630"))check(cooldownFrames>0,"slow-fire regression observes positive synchronized cooldown");check(maximumStep<.08,"rendered wrist discontinuity: "+maximumStep);}
        if(bitter)check(NativeWeaponLayers.snapshot(mc.player).speed()<.0002,"native rotor settles after release");
        for(var image:pendingImages)image.join();pendingImages.clear();
        Files.writeString(mc.gameDirectory.toPath().resolve(slug+"-held-continuity-"+view+".json"),new GsonBuilder().setPrettyPrinting().create().toJson(
            Map.of("weapon",slug,"view",view==0?"third_person":"first_person","accepted_shots",shots,"cooldown_frames",cooldownFrames,
                "maximum_rendered_wrist_step_blocks",maximumStep,"frames",frames,"passed",true,
                "scope","wrist continuity, accepted shots and native rotor clock/draw matrices; visible rotation requires separate image review")));
        if(bitter&&view==0){view=1;tick=shots=cooldownFrames=0;maximumStep=0;lastRotorCapture=-1;frames.clear();previous.clear();mc.options.setCameraType(CameraType.FIRST_PERSON);return false;}
        undoMeshProbes.forEach(Runnable::run);undoMeshProbes.clear();
        return true;
    }
    private static void queueImage(Minecraft mc,java.nio.file.Path path){
        var pixels=Screenshot.takeScreenshot(mc.getMainRenderTarget());
        pendingImages.add(java.util.concurrent.CompletableFuture.runAsync(()->{
            try(pixels){Files.createDirectories(path.getParent());pixels.writeToFile(path);}
            catch(Exception error){throw new java.util.concurrent.CompletionException(error);}
        },WRITER));
    }
    static void frame(Minecraft mc) throws Exception {
        if(tick<10)return;
        var row=new LinkedHashMap<String,Object>();row.put("tick",tick);
        long cooldown=IGunOperator.fromLivingEntity(mc.player).getSynShootCoolDown();row.put("cooldown",cooldown);
        if(view==0){
            var pose=NativeGuardianGroundPose.presentation(mc.player,mc.getTimer().getGameTimeDeltaPartialTick(false));
            check(pose!=null&&pose.clip().tracks().containsKey("weapon.position"),"same native body and weapon socket remain active");
            if(cooldown>0)cooldownFrames++;
            for(var hand:List.of(GuardianPoseSockets.Socket.LEFT_HAND,GuardianPoseSockets.Socket.RIGHT_HAND)){
                var socket=GuardianPoseSockets.current(mc.player,GuardianPoseSockets.View.THIRD_PERSON,hand).orElseThrow(()->new AssertionError("Actual rendered wrist missing: "+hand));
                var p=socket.worldPosition().subtract(socket.actorPosition());var before=previous.put(hand.name(),p);
                if(before!=null)maximumStep=Math.max(maximumStep,p.distanceTo(before));
                row.put(hand.name(),List.of(p.x,p.y,p.z));
            }
        }
        var rotor=NativeWeaponLayers.snapshot(mc.player);
        if(rotor!=null){row.put("rotor_phase",rotor.phase());row.put("rotor_speed",rotor.speed());row.put("rotor_shots",rotor.shots());
            var q=rotor.rotations().get("native_34632d75");if(q!=null)row.put("rotor_requested_quaternion",List.of(q.x,q.y,q.z,q.w));}
        if(bitter&&meshPoses.containsKey("mesh_80d23a32_0_0")){
            var inverse=new org.joml.Matrix4f(meshPoses.get("mesh_80d23a32_0_0")).invert();
            for(String name:List.of("mesh_80d23a32_0_1","mesh_80d23a32_8_1"))if(meshPoses.containsKey(name)){
                var relative=new org.joml.Matrix4f(inverse).mul(meshPoses.get(name));
                row.put(name+"_actual_relative_pose",relative.get(new float[16]));
            }
        }
        frames.add(row);
        if(bitter&&tick>=22&&tick<=60&&tick%2==0&&tick!=lastRotorCapture){
            lastRotorCapture=tick;var path=mc.gameDirectory.toPath().resolve("screenshots/"+slug+"-rotor-"+view+"-"+String.format("%03d",tick)+".png");
            queueImage(mc,path);
        }
        if(capture!=null){
            var path=mc.gameDirectory.toPath().resolve("screenshots/"+slug+"-held-"+view+"-"+capture+".png");Files.createDirectories(path.getParent());
            queueImage(mc,path);capture=null;
        }
    }
}
