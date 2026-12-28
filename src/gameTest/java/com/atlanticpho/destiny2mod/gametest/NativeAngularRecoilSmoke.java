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

/** Real fire dispatch and actual player rotation, with view bob disabled. */
final class NativeAngularRecoilSmoke {
    static List<String> weapons;static int index=-1,tick;static volatile boolean equipped;
    static final JsonArray results=new JsonArray();static JsonObject row;
    static long startShots,adsShots,failures,directStart;static double startPitch,peak;static float switchPitch,expectedReturn,retainedPitch;
    static String slug;
    static boolean tracking,failed;
    static double injectedPitch;
    static JsonArray aimLedger;
    static double lastLoggedPitch=Double.NaN,lastLoggedSource=Double.NaN;
    static int reticleFrames,opticFrames;static double opticError;
    static final java.util.function.Consumer<net.neoforged.neoforge.client.event.RenderFrameEvent.Pre> beforeFrame = event -> {
        var mc=Minecraft.getInstance();
        // An unattended test must not interpret desktop pointer movement as
        // lost recoil. ShootInputHandler uses keyAttack and does not require
        // a captured mouse; the deliberate +3-degree look input stays active.
        mc.mouseHandler.releaseMouse();
        sampleAim(mc,"render_pre");
    };
    static final java.util.function.Consumer<net.neoforged.neoforge.client.event.RenderFrameEvent.Post> afterFrame = event -> sampleAim(Minecraft.getInstance(),"render_post");
    static void require(boolean value,String message){
        if(value)return;
        if(row!=null&&!failed){
            failed=true;row.addProperty("passed",false);row.addProperty("failure_tick",tick);row.addProperty("failure",message);
            results.add(row);
            try{save(Minecraft.getInstance());}catch(Exception failure){throw new AssertionError(slug+": could not preserve failure evidence",failure);}
        }
        throw new AssertionError(slug+": "+message);
    }
    static void sampleAim(Minecraft mc,String phase){
        if(!tracking||mc.player==null||failed)return;
        if("render_post".equals(phase)&&tick>=190&&tick<226) {
            if(com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.appliedThisFrame) {
                reticleFrames++;
                var a=com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.actualOpticNdc;
                var b=com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.neutralOpticNdc;
                if(a!=null&&b!=null) {
                    opticFrames++;var w=mc.getWindow();
                    opticError=Math.max(opticError,Math.max(
                        Math.abs(com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.lastX-(a.x-b.x)*w.getGuiScaledWidth()*.5),
                        Math.abs(com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.lastY+(a.y-b.y)*w.getGuiScaledHeight()*.5)));
                    require(opticError<.05,"ADS reticle detached from same-frame optical anchor");
                }
            }
        }
        double actual=mc.player.getXRot(),source=LocalPlayerRecoil.appliedPitchDegrees-startPitch;
        double residual=actual-injectedPitch-source;
        if(actual!=lastLoggedPitch||source!=lastLoggedSource||Math.abs(residual)>=.002){
            var sample=new JsonObject();sample.addProperty("tick",tick);sample.addProperty("phase",phase);
            sample.addProperty("time_ns",System.nanoTime());sample.addProperty("pitch",actual);
            sample.addProperty("source_pitch_delta",source);sample.addProperty("injected_pitch_delta",injectedPitch);
            sample.addProperty("residual_degrees",residual);sample.addProperty("angular_shots",LocalPlayerRecoil.angularShots-startShots);
            sample.addProperty("mouse_grabbed",mc.mouseHandler.isMouseGrabbed());
            sample.addProperty("mouse_dx",mc.mouseHandler.getXVelocity());sample.addProperty("mouse_dy",mc.mouseHandler.getYVelocity());
            aimLedger.add(sample);lastLoggedPitch=actual;lastLoggedSource=source;
        }
        // Same tolerance as the original final assertion, now checked at
        // every real frame and saved before failure. No pitch reset or
        // correction is allowed after the tick-40 measurement baseline.
        require(Math.abs(residual)<.002,"Aim not consuming frame deltas: pitch="+actual+", source="+source+", input="+injectedPitch+", residual="+residual+", phase="+phase);
    }
    static void save(Minecraft mc)throws Exception {
        Files.writeString(mc.gameDirectory.toPath().resolve("native-angular-recoil.json"),new GsonBuilder().setPrettyPrinting().create().toJson(results));
    }
    static void tick(Minecraft mc)throws Exception {
        mc.mouseHandler.releaseMouse();
        if(weapons==null) {
            weapons=mc.getResourceManager().listResources("native",id->id.getNamespace().equals("destiny2_gunpack")&&id.getPath().endsWith("_inventory.json"))
                .keySet().stream().map(id->id.getPath().substring(7).replace("_inventory.json","")).sorted().toList();
            String selection=System.getProperty("destiny2mod.sourceSmokeWeapon","");
            if(selection.contains(",")) {
                var requested=Set.of(selection.split(","));weapons=weapons.stream().filter(requested::contains).toList();
                require(weapons.size()==requested.size(),"Unknown angular selection "+selection);
            }
            require(!weapons.isEmpty(),"No installed weapon inventory");
            for(String id:weapons){
                var stack=new ItemStack(id.equals("mountaintop")?ModRegistry.MOUNTAINTOP_GUN.get():ModRegistry.GENERATED_GUNS.get(id).value());
                var p=GunDataAccess.gunData(stack).orElseThrow().getSourceRecoil();
                require(p!=null&&p.hasAngularMotion(),"Missing angular profile: "+id);
            }
            Destiny2Mod.LOGGER.info("[NativeAngular] inventory count={}",weapons.size());
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.RenderFrameEvent.Pre.class,beforeFrame);
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.RenderFrameEvent.Post.class,afterFrame);
        }
        if(index<0||tick>=280) {
            tracking=false;
            mc.options.keyAttack.setDown(false);IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(false);
            if(index>=0){row.addProperty("passed",true);results.add(row);save(mc);Destiny2Mod.LOGGER.info("[NativeAngular] {}",row);}
            if(++index>=weapons.size()){
                net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(beforeFrame);
                net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(afterFrame);
                Destiny2Mod.LOGGER.info("[NativeAngular] COMPLETE count={}",results.size());mc.stop();return;
            }
            slug=weapons.get(index);tick=0;equipped=false;row=new JsonObject();row.addProperty("weapon",slug);
            aimLedger=new JsonArray();row.add("aim_ledger",aimLedger);row.addProperty("desktop_mouse_look_isolated",true);
            reticleFrames=opticFrames=0;opticError=0;
            mc.player.getInventory().selected=0;var uuid=mc.player.getUUID();String next=slug;
            mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
                var gun=new ItemStack(next.equals("mountaintop")?ModRegistry.MOUNTAINTOP_GUN.get():ModRegistry.GENERATED_GUNS.get(next).value());
                gun.set(ModDataComponents.GUN_AMMO.get(),GunDataAccess.magazineSize(gun));
                player.getInventory().selected=0;player.getInventory().setItem(0,gun);player.getInventory().setItem(1,ItemStack.EMPTY);
                player.inventoryMenu.broadcastChanges();equipped=true;
            });return;
        }
        if(!equipped)return;tick++;
        sampleAim(mc,"tick_before");
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        if(tick==40) {
            int fps=Integer.getInteger("destiny2mod.recoilSmokeFps",60);
            mc.options.bobView().set(false);mc.options.framerateLimit().set(fps);row.addProperty("fps_limit",fps);mc.player.setXRot(0);mc.player.xRotO=0;
            startShots=LocalPlayerRecoil.angularShots;failures=LocalPlayerRecoil.angularFailures;
            directStart=LocalPlayerRecoil.directSourceShots;
            startPitch=LocalPlayerRecoil.appliedPitchDegrees;peak=0;expectedReturn=3;
            injectedPitch=0;tracking=true;lastLoggedPitch=lastLoggedSource=Double.NaN;sampleAim(mc,"baseline");
            var stack=mc.player.getMainHandItem();var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
            require(gun.getGunId(stack).getPath().equals(slug),"Wrong equipped inventory");
            require(GunDataAccess.gunData(stack).orElseThrow().getSourceRecoil().angularMotion.usesShotAim(),"Regressed to recovering presentation offsets as aim");
            row.addProperty("mode",gun.getFireMode(stack).name());
        }
        if(tick==45)mc.options.keyAttack.setDown(true);
        if(tick>45&&tick<90)peak=Math.max(peak,Math.abs(mc.player.getXRot()));
        if(tick==85)mc.options.keyAttack.setDown(false);
        if(tick==100){
            retainedPitch=mc.player.getXRot();
            require(Math.abs(retainedPitch)>.001,"Per-shot aim was canceled by presentation return");
            if(LocalPlayerRecoil.directSourceShots>directStart)expectedReturn=mc.player.getXRot()+3;
            float before=mc.player.getXRot();mc.player.setXRot(before+3);mc.player.xRotO+=3;
            injectedPitch=mc.player.getXRot()-before;
            require(Math.abs(injectedPitch-3)<.00001,"External look input was clamped");
            sampleAim(mc,"injected_look");
        }
        if(tick==155) {
            row.addProperty("hip_shots",LocalPlayerRecoil.angularShots-startShots);row.addProperty("hip_peak_degrees",peak);
            row.addProperty("returned_offset_radians",LocalPlayerRecoil.angularOffsetLength());row.addProperty("preserved_input_degrees",mc.player.getXRot());
            require(LocalPlayerRecoil.angularShots>startShots&&peak>.001,"No actual angular firing kick");
            require(LocalPlayerRecoil.angularOffsetLength()<.00015,"Did not finish source return within native lane tolerance");
            require(Math.abs(mc.player.getXRot()-expectedReturn)<.006,"Return overwrote external look input");
            require(Math.abs(mc.player.getXRot()-3-(LocalPlayerRecoil.appliedPitchDegrees-startPitch))<.002,"Aim not consuming frame deltas");
            row.addProperty("direct_source_shots",LocalPlayerRecoil.directSourceShots-directStart);
            row.addProperty("source_pitch_delta",LocalPlayerRecoil.appliedPitchDegrees-startPitch);
            row.addProperty("retained_hip_degrees",retainedPitch);
            require(LocalPlayerRecoil.directSourceShots-directStart==LocalPlayerRecoil.angularShots-startShots,"Not every shot contributed aim");
            op.aim(true);adsShots=LocalPlayerRecoil.angularShots;
            var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
                p.getMainHandItem().set(ModDataComponents.GUN_AMMO.get(),GunDataAccess.magazineSize(p.getMainHandItem()));p.inventoryMenu.broadcastChanges();
            });
        }
        if(tick==190){require(op.getClientAimingProgress(1)>.99,"ADS not active");mc.options.keyAttack.setDown(true);}
        if(tick==225){mc.options.keyAttack.setDown(false);row.addProperty("ads_shots",LocalPlayerRecoil.angularShots-adsShots);require(LocalPlayerRecoil.angularShots>adsShots,"No ADS angular shots");}
        if(tick==226){mc.player.getInventory().selected=1;switchPitch=mc.player.getXRot();}
        if(tick==240) {
            require(LocalPlayerRecoil.angularOffsetLength()==0,"Switch did not clear angular state");
            require(Math.abs(mc.player.getXRot()-switchPitch)<.002,"Previous weapon keeps changing aim");
            require(LocalPlayerRecoil.angularFailures==failures,"Runtime fell back after a binding error");
            row.addProperty("switch_cleared",true);row.addProperty("fallback_errors",LocalPlayerRecoil.angularFailures-failures);
            row.addProperty("ads_reticle_frames",reticleFrames);row.addProperty("same_frame_optical_anchor_checks",opticFrames);
            row.addProperty("maximum_optical_anchor_error_gui_pixels",opticError);
        }
        sampleAim(mc,"tick_after");
    }
}
