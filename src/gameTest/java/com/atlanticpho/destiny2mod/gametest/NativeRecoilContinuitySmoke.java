package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerRecoil;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import java.nio.file.*;
import java.util.*;

/** Actual rendered camera integration of every installed source angular profile.
 * Controlled calls to the production recoil entry point isolate the angular
 * bridge from unrelated trigger/charge/reload rules. This is not a firing test.
 */
final class NativeRecoilContinuitySmoke {
    private record Case(String slug,int fps) {}
    private static List<Case> cases;
    private static int index=-1,tick;
    private static volatile boolean equipped;
    private static boolean tracking;
    private static JsonObject row;
    private static JsonArray frames,shots;
    private static final JsonArray results=new JsonArray(),excluded=new JsonArray();
    private static double appliedBase,queuedBase,consumedBase,injected,lastPitch;
    private static long failureBase,shotBase,previousTime;
    private static int betweenShotMovingFrames;

    private static ItemStack stack(String slug) {
        return new ItemStack(slug.equals("mountaintop")?ModRegistry.MOUNTAINTOP_GUN.get():ModRegistry.GENERATED_GUNS.get(slug).value());
    }
    private static void require(boolean condition,String message) {
        if(condition)return;
        if(row!=null){row.addProperty("passed",false);row.addProperty("failure",message);results.add(row);save(Minecraft.getInstance());}
        throw new AssertionError(message);
    }
    private static void save(Minecraft mc) {
        var report=new JsonObject();report.addProperty("production_entry_point_integration",true);
        report.addProperty("actual_trigger_dispatch",false);report.addProperty("original_visual_parity_claimed",false);
        report.add("excluded_profiles",excluded);report.add("cases",results);
        try {Files.writeString(mc.gameDirectory.toPath().resolve("native-recoil-continuity.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));}
        catch(Exception e){throw new IllegalStateException(e);}
    }
    static void tick(Minecraft mc) {
        mc.mouseHandler.releaseMouse();
        if(cases==null) {
            var all=new TreeSet<>(ModRegistry.GENERATED_GUNS.keySet());all.add("mountaintop");
            cases=new ArrayList<>();
            for(String slug:all) {
                var data=GunDataAccess.gunData(stack(slug)).orElse(null);
                var profile=data==null?null:data.getSourceRecoil();
                if(profile!=null&&profile.hasAngularMotion()&&profile.angularMotion.usesShotAim())cases.add(new Case(slug,60));
                else {var e=new JsonObject();e.addProperty("weapon",slug);e.addProperty("reason",profile==null?"no_source_angular_profile":"no_source_shot_aim_policy");excluded.add(e);}
            }
            // Repeat two actual profiles at distinct render rates; never alter
            // their native recoil parameters to make the test pass.
            var selected=new ArrayList<>(cases.subList(0,Math.min(2,cases.size())));
            for(int fps:new int[]{30,144})for(var c:selected)cases.add(new Case(c.slug,fps));
            require(!cases.isEmpty(),"No source angular profiles");
            Destiny2Mod.LOGGER.info("[RecoilContinuity] cases={} excluded={}",cases.size(),excluded.size());
        }
        if(index<0||tick>=170&&LocalPlayerRecoil.pendingAimCount()==0) {
            tracking=false;mc.options.keyAttack.setDown(false);
            IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(false);
            if(index>=0) {
                require(shots.size()==6,"Missing controlled source impulses");
                require(LocalPlayerRecoil.angularFailures==failureBase,"Source recoil fell back");
                require(Math.abs((LocalPlayerRecoil.queuedAimPitchRadians()-queuedBase)-(LocalPlayerRecoil.consumedAimPitchRadians()-consumedBase))<.000002,"Pending source pitch was lost");
                boolean longLeg=false;
                for(var shot:shots)if(shot.getAsJsonObject().get("duration_seconds").getAsDouble()>2./cases.get(index).fps)longLeg=true;
                if(longLeg)require(betweenShotMovingFrames>0,"No frame-rate motion between shot ticks");
                row.addProperty("source_leg_resolvable_across_frames",longLeg);
                row.addProperty("between_shot_moving_frames",betweenShotMovingFrames);row.addProperty("passed",true);
                results.add(row);save(mc);Destiny2Mod.LOGGER.info("[RecoilContinuity] PASS {} fps={} frames={}",cases.get(index).slug,cases.get(index).fps,frames.size());
            }
            if(++index>=cases.size()){save(mc);mc.stop();return;}
            tick=0;equipped=false;var c=cases.get(index);
            row=new JsonObject();row.addProperty("weapon",c.slug);row.addProperty("fps_limit",c.fps);
            frames=new JsonArray();shots=new JsonArray();row.add("frames",frames);row.add("shots",shots);
            mc.options.framerateLimit().set(c.fps);mc.options.bobView().set(false);
            mc.player.getInventory().selected=1;
            var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
                var gun=stack(c.slug);gun.set(ModDataComponents.GUN_AMMO.get(),GunDataAccess.magazineSize(gun));
                p.getInventory().setItem(0,gun);p.getInventory().setItem(1,ItemStack.EMPTY);p.inventoryMenu.broadcastChanges();equipped=true;
            });return;
        }
        if(!equipped)return;
        tick++;require(tick<600,"Native outward leg did not settle");
        if(tick==5)mc.player.getInventory().selected=0;
        if(tick==30) {
            mc.player.setXRot(0);mc.player.xRotO=0;injected=0;
            appliedBase=LocalPlayerRecoil.appliedPitchDegrees;queuedBase=LocalPlayerRecoil.queuedAimPitchRadians();consumedBase=LocalPlayerRecoil.consumedAimPitchRadians();
            failureBase=LocalPlayerRecoil.angularFailures;shotBase=LocalPlayerRecoil.angularShots;
            lastPitch=0;previousTime=0;betweenShotMovingFrames=0;tracking=true;
            require(LocalPlayerRecoil.pendingAimCount()==0,"Previous weapon aim survived switch");
        }
        if(tick==40||tick==45||tick==50||tick==100||tick==105||tick==110) {
            if(tick>=100)require(IClientPlayerGunOperator.fromLocalPlayer(mc.player).getClientAimingProgress(1)>.99,"ADS did not settle");
            LocalPlayerRecoil.beforeShot(mc.player);
            double before=LocalPlayerRecoil.queuedAimPitchRadians(),consumed=LocalPlayerRecoil.consumedAimPitchRadians();
            var gun=mc.player.getMainHandItem();LocalPlayerRecoil.fired(mc.player,gun,GunDataAccess.gunData(gun).orElseThrow());
            var s=new JsonObject();s.addProperty("tick",tick);s.addProperty("time_ns",System.nanoTime());
            s.addProperty("duration_seconds",LocalPlayerRecoil.lastShotDuration());s.addProperty("source_delta_radians",LocalPlayerRecoil.queuedAimPitchRadians()-before);
            s.addProperty("immediate_consumed_radians",LocalPlayerRecoil.consumedAimPitchRadians()-consumed);s.addProperty("pending",LocalPlayerRecoil.pendingAimCount());shots.add(s);
            if(tick==40&&LocalPlayerRecoil.lastShotDuration()>0)require(Math.abs(LocalPlayerRecoil.consumedAimPitchRadians()-consumed)<.0000001,"First source impulse still applied instantly");
            require(LocalPlayerRecoil.angularShots-shotBase==shots.size(),"Controlled shot did not reach original angular solver");
        }
        if(tick==60){mc.player.setXRot(mc.player.getXRot()+3);mc.player.xRotO+=3;injected+=3;}
        if(tick==75)IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(true);
        if(tracking)require(Math.abs(mc.player.getXRot()-injected-(LocalPlayerRecoil.appliedPitchDegrees-appliedBase))<.002,"Recoil overwrote external look input");
    }
    static void frame(Minecraft mc) {
        if(!tracking||mc.player==null)return;
        long now=System.nanoTime();double pitch=mc.player.getXRot();
        var f=new JsonObject();f.addProperty("tick",tick);f.addProperty("time_ns",now);f.addProperty("frame_ms",previousTime==0?0:(now-previousTime)/1e6);
        f.addProperty("pitch",pitch);f.addProperty("camera_pitch",mc.gameRenderer.getMainCamera().getXRot());
        f.addProperty("source_applied_degrees",LocalPlayerRecoil.appliedPitchDegrees-appliedBase);f.addProperty("pending",LocalPlayerRecoil.pendingAimCount());
        f.addProperty("pending_radians",LocalPlayerRecoil.pendingAimLength());f.addProperty("angular_shots",LocalPlayerRecoil.angularShots-shotBase);
        if(tick>40&&tick<59||tick>100&&tick<130)if(Math.abs(pitch-lastPitch)>1e-7&&shots.size()>0&&tick!=shots.get(shots.size()-1).getAsJsonObject().get("tick").getAsInt())betweenShotMovingFrames++;
        require(Math.abs(mc.gameRenderer.getMainCamera().getXRot()-pitch)<.002,"Rendered camera did not follow frame recoil");
        frames.add(f);previousTime=now;lastPitch=pitch;
    }
}
