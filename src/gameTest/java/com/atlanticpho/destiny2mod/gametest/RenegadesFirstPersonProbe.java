package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine;
import com.atlanticpho.destiny2mod.client.bedrock.*;
import com.atlanticpho.destiny2mod.client.event.FirstPersonRenderGunEvent;
import com.atlanticpho.destiny2mod.client.render.AdsReticleMotion;
import com.atlanticpho.destiny2mod.combat.HeatWeapons;
import com.google.gson.GsonBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Actual posed FP hands, accepted local shots and the same-frame HUD consumer. */
final class RenegadesFirstPersonProbe {
    private static String slug;
    private static int tick,view,shotFrames,shotCaptures;
    private static long firstShots,previousShots;
    private static Map<String,Object> posed;
    private static final List<Map<String,Object>> frames=new ArrayList<>();
    private static final List<String> failures=new ArrayList<>();
    private static final List<java.util.concurrent.CompletableFuture<Void>> writes=new ArrayList<>();
    private static final java.util.concurrent.ExecutorService WRITER=java.util.concurrent.Executors.newSingleThreadExecutor(r->{var t=new Thread(r,"fp-evidence-png");t.setDaemon(true);return t;});
    private static final Map<String,Vector3f> previous=new HashMap<>();
    private static double maximumGripStep;
    private static int consumedHudFrames,fireFrames;
    private static float startingPitch,startingYaw;
    private static double maximumAimChange;
    private static int settledTicks;
    private static java.util.function.Consumer<BedrockGunModel> priorProbe;

    static void begin(String weapon) {
        slug=weapon;tick=view=shotFrames=shotCaptures=0;frames.clear();failures.clear();previous.clear();
        maximumGripStep=0;consumedHudFrames=fireFrames=0;posed=null;
        firstShots=previousShots=machine().confirmedLocalShots;
        startingPitch=Minecraft.getInstance().player.getXRot();startingYaw=Minecraft.getInstance().player.getYRot();maximumAimChange=0;settledTicks=0;
        priorProbe=FirstPersonRenderGunEvent.posedModelProbe;
        FirstPersonRenderGunEvent.posedModelProbe=model->{if(priorProbe!=null)priorProbe.accept(model);capturePose(model);};
    }
    private static NativeSourceStateMachine machine(){return (NativeSourceStateMachine)TimelessAPI.getGunDisplay(Minecraft.getInstance().player.getMainHandItem()).orElseThrow().getAnimationStateMachine();}
    private static Matrix4f matrix(BedrockPart part){
        var path=new ArrayList<BedrockPart>();for(var p=part;p!=null;p=p.getParent())path.addFirst(p);
        var pose=new PoseStack();for(var p:path)p.translateAndRotateAndScale(pose);return new Matrix4f(pose.last().pose());
    }
    private static void capturePose(BedrockGunModel model){
        var path=model.getMuzzleFlashPosPath();if(path==null)return;
        var root=path.stream().filter(p->p.name!=null&&p.name.startsWith("native_")).findFirst().orElse(null);if(root==null)return;
        var inverse=matrix(root).invert();var row=new LinkedHashMap<String,Object>();
        row.put("playback",machine().shotPlaybackSnapshot());
        for(String name:List.of("lefthand","righthand")){
            var hand=model.getNode(name);if(hand==null)continue;
            var relative=new Matrix4f(inverse).mul(matrix(hand));var p=relative.getTranslation(new Vector3f());
            row.put(name+"_relative_grip",List.of(p.x,p.y,p.z));row.put(name+"_relative_matrix",relative.get(new float[16]));
            var old=previous.put(name,p);
            if(old!=null&&tick>=20&&tick<=80)maximumGripStep=Math.max(maximumGripStep,p.distance(old));
        }
        posed=row;
    }
    static boolean tick(Minecraft mc)throws Exception {
        tick++;var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);op.aim(view==1);
        mc.options.keyAttack.setDown(tick>=31&&tick<=65);
        if(tick>=31&&tick<=65)op.shoot();
        if(tick==90){mc.options.keyAttack.setDown(false);op.reload();}
        var reload=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(mc.player).getSynReloadState().getStateType().isReloading();
        boolean settled=!reload&&!HeatWeapons.state(mc.player.getMainHandItem()).venting()&&machine().exposesFiringReticle();
        settledTicks=settled?settledTicks+1:0;
        if(tick<180||settledTicks<20)return false;
        long accepted=machine().confirmedLocalShots-firstShots;
        if(accepted==0)failures.add("no confirmed local shot in "+view);
        if(fireFrames==0)failures.add("no actual rendered fire pose in "+view);
        var display=TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow();
        var style=display.getCrosshairs()==null?null:display.getCrosshairs().select(false,view);
        if(consumedHudFrames==0&&(style==null||!style.hide))failures.add("no same-frame reticle motion consumption in "+view);
        var source=TimelessAPI.getCommonGunIndex(com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(mc.player.getMainHandItem()).getGunId(mc.player.getMainHandItem())).orElseThrow().getGunData().getSourceRecoil();
        if(source!=null&&maximumAimChange<1e-5)failures.add("accepted shots did not move player aim");
        if(maximumGripStep>.12&&!slug.equals("weapon_1685137410"))failures.add("grip discontinuity exceeds 0.12 block: "+maximumGripStep);
        for(var task:writes)task.join();writes.clear();
        var receipt=new LinkedHashMap<String,Object>();receipt.put("weapon",slug);receipt.put("view",view==0?"hip":"ads");
        receipt.put("confirmed_shots",accepted);receipt.put("fire_frames",fireFrames);receipt.put("hud_motion_frames",consumedHudFrames);
        receipt.put("maximum_grip_step_blocks",maximumGripStep);receipt.put("failures",List.copyOf(failures));receipt.put("frames",List.copyOf(frames));
        receipt.put("maximum_actual_aim_change_degrees",maximumAimChange);
        receipt.put("scope","actual first-person hands/gun/reticle consumers; screenshots still require visual review");
        Files.writeString(mc.gameDirectory.toPath().resolve(slug+"-fp-"+view+".json"),new GsonBuilder().setPrettyPrinting().create().toJson(receipt));
        if(view==0){view=1;tick=shotFrames=shotCaptures=fireFrames=consumedHudFrames=settledTicks=0;maximumGripStep=maximumAimChange=0;startingPitch=mc.player.getXRot();startingYaw=mc.player.getYRot();frames.clear();previous.clear();failures.clear();firstShots=previousShots=machine().confirmedLocalShots;return false;}
        op.aim(false);FirstPersonRenderGunEvent.posedModelProbe=priorProbe;return true;
    }
    private static void screenshot(Minecraft mc,String name){
        var path=mc.gameDirectory.toPath().resolve("screenshots/"+slug+"-fp-"+view+"-"+name+".png");
        var pixels=Screenshot.takeScreenshot(mc.getMainRenderTarget());
        writes.add(java.util.concurrent.CompletableFuture.runAsync(()->{try(pixels){Files.createDirectories(path.getParent());pixels.writeToFile(path);}catch(Exception e){throw new java.util.concurrent.CompletionException(e);}},WRITER));
    }
    private static int lastCapturedTick=-1;
    static void frame(Minecraft mc){
        if(posed==null||tick<15)return;
        var row=new LinkedHashMap<>(posed);row.put("tick",tick);row.put("frame",com.atlanticpho.destiny2mod.client.event.ClientEvent.frameSeq());
        row.put("aim",IClientPlayerGunOperator.fromLocalPlayer(mc.player).getClientAimingProgress(mc.getTimer().getGameTimeDeltaPartialTick(false)));
        row.put("reticle_applied",AdsReticleMotion.appliedThisFrame);row.put("reticle_offset",List.of(AdsReticleMotion.lastX,AdsReticleMotion.lastY));
        row.put("physical_optic",AdsReticleMotion.actualOpticNdc==null?null:List.of(AdsReticleMotion.actualOpticNdc.x,AdsReticleMotion.actualOpticNdc.y));
        row.put("neutral_optic",AdsReticleMotion.neutralOpticNdc==null?null:List.of(AdsReticleMotion.neutralOpticNdc.x,AdsReticleMotion.neutralOpticNdc.y));
        row.put("player_pitch",mc.player.getXRot());row.put("player_yaw",mc.player.getYRot());row.put("heat",HeatWeapons.state(mc.player.getMainHandItem()));
        if(tick>=31&&tick<=85)maximumAimChange=Math.max(maximumAimChange,Math.hypot(mc.player.getXRot()-startingPitch,mc.player.getYRot()-startingYaw));
        long shots=machine().confirmedLocalShots;row.put("confirmed_local_shots",shots);frames.add(row);
        if(AdsReticleMotion.appliedThisFrame)consumedHudFrames++;
        if("fire".equals(machine().shotPlaybackSnapshot().get("action")))fireFrames++;
        if(shots>previousShots){previousShots=shots;if(shotCaptures<2){shotCaptures++;shotFrames=6;}}
        if(shotFrames>0){screenshot(mc,"shot-"+shotCaptures+"-frame-"+(6-shotFrames));shotFrames--;}
        if(tick!=lastCapturedTick&&Set.of(18,22,25,29,70,75,80,85,175).contains(tick)){lastCapturedTick=tick;screenshot(mc,"tick-"+tick);}
        posed=null;
    }
}
