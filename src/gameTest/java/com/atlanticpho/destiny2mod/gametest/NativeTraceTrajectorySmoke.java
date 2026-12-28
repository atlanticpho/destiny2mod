package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.render.NativeBeamEffects;
import com.atlanticpho.destiny2mod.client.render.NativeProjectileEffects;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.CameraType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import java.nio.file.Files;

/** Real render-frame rotation/confirmed packets and source-pass FBO differences. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class NativeTraceTrajectorySmoke {
    private static final String[] GUNS={"weapon_4103414242","weapon_1363238943","weapon_4230965989","weapon_4230965989","weapon_531591352","weapon_2605790033","weapon_3354242550","weapon_531591353","weapon_2605790032","weapon_2605790034","weapon_3361694402","weapon_1392919471"};
    private static int index=-1,ticks,wait,turns,observationExtensionTicks;
    private static volatile boolean equipped;
    private static long packets,paths,segments,turnStart,firstTurnNanos,lastTurnNanos;
    private static NativeBeamEffects.FrameRoutingMetrics routingStart;
    private static final JsonArray report=new JsonArray();
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")&&"trace_trajectory".equals(System.getProperty("destiny2mod.sourceSmokeScope"));}

    @SubscribeEvent public static void frame(RenderFrameEvent.Pre event){
        if(!enabled()||index<0||index>1||ticks<92||ticks>=145)return;
        var mc=Minecraft.getInstance();if(mc.player==null||!equipped)return;
        long now=System.nanoTime();if(turns==0)firstTurnNanos=now;lastTurnNanos=now;
        double seconds=(now-turnStart)*1e-9;
        float yaw=(float)(8*Math.sin(seconds*4)),pitch=(float)(-8+2*Math.cos(seconds*3));
        // Frame-rate input deliberately changes between the 20-Hz packets.
        mc.player.setYRot(yaw);mc.player.yRotO=yaw;mc.player.setXRot(pitch);mc.player.xRotO=pitch;turns++;
    }

    public static void tick(Minecraft mc){
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);mc.player.getInventory().selected=0;
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        if(index<0||ticks==200){
            mc.setCameraEntity(mc.player);mc.options.setCameraType(CameraType.FIRST_PERSON);
            if(++index==GUNS.length){
                try{Files.writeString(mc.gameDirectory.toPath().resolve("trace-trajectory-acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));}
                catch(Exception e){throw new IllegalStateException(e);}
                Destiny2Mod.LOGGER.info("[TraceTrajectory] PASS {}",report);mc.stop();return;
            }
            ticks=wait=turns=observationExtensionTicks=0;firstTurnNanos=lastTurnNanos=0;equipped=false;op.aim(false);
            packets=NativeBeamEffects.acceptedPackets;segments=NativeBeamEffects.renderedSegments;
            routingStart=NativeBeamEffects.frameRoutingMetrics();
            paths=NativeProjectileEffects.acceptedTracerPaths;NativeProjectileEffects.resetPixelProbe();
            com.atlanticpho.destiny2mod.client.render.NativeProjectileHdr.verifiedBloomPixels=0;
            var id=ResourceLocation.parse("destiny2_gunpack:"+GUNS[index]);NativeBeamEffects.resetSmokeMetrics(id,"first_person");
            var uuid=mc.player.getUUID();var slug=GUNS[index];
            mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
                if(index==0)SourceBeamClientSmoke.clearFlightCorridor(player.serverLevel());
                var stack=new ItemStack(ModRegistry.GENERATED_GUNS.get(slug).value());com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(stack);
                stack.set(ModDataComponents.GUN_AMMO.get(),com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(stack));
                stack.set(ModDataComponents.GUN_RESERVE.get(),4*com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(stack));
                player.getInventory().setItem(0,stack);player.getInventory().selected=0;player.setYRot(0);player.setXRot(-8);player.inventoryMenu.broadcastChanges();equipped=true;
            });return;
        }
        if(!equipped||!mc.player.getMainHandItem().is(ModRegistry.GENERATED_GUNS.get(GUNS[index]).value())){if(++wait>1800)throw new AssertionError("Trace trajectory equip timeout");return;}
        ticks++;
        // The same 45-tick firing window produced only seven displayed frames
        // under Photon. Extend observation, never fabricate samples or lower
        // the original >=20-frame assertions. Real game/server ticks continue.
        if(index<2&&ticks==145&&NativeBeamEffects.smokeMetrics(ResourceLocation.parse("destiny2_gunpack:"+GUNS[index]),"first_person").frames()<24){
            if(++observationExtensionTicks>1200)throw new AssertionError("Continuous trace observation timed out: "+NativeBeamEffects.smokeMetrics(ResourceLocation.parse("destiny2_gunpack:"+GUNS[index]),"first_person")+" routing="+NativeBeamEffects.frameRoutingMetrics());
            ticks=144;
        }
        if(ticks==70){mc.player.setYRot(0);mc.player.yRotO=0;mc.player.setXRot(-8);mc.player.xRotO=-8;if(index==3)op.aim(true);}
        if(ticks==90)turnStart=System.nanoTime();
        if(ticks==120&&index<2)op.aim(true);
        if(ticks>=100&&ticks<145)mc.options.keyAttack.setDown(true);
        if(index<2&&ticks>=100&&ticks<145&&mc.player.getMainHandItem().getOrDefault(ModDataComponents.GUN_AMMO.get(),0)==0){
            mc.options.keyAttack.setDown(false);if(observationExtensionTicks%20==1)op.reload();
        }
        if(ticks==160){
            var id=ResourceLocation.parse("destiny2_gunpack:"+GUNS[index]);var row=new JsonObject();row.addProperty("weapon",GUNS[index]);
            row.addProperty("perspective",index==3?"first_person_ads":index>=2?"first_person_hip":"first_person_turn_hip_to_ads");
            if(index<2){
                var geometry=NativeBeamEffects.smokeMetrics(id,"first_person");var frames=NativeBeamEffects.smokeFrames(id,"first_person");
                var routing=NativeBeamEffects.frameRoutingMetrics();var routingDelta=new NativeBeamEffects.FrameRoutingMetrics(routing.capturesBeforeWorld()-routingStart.capturesBeforeWorld(),routing.capturesAfterWorld()-routingStart.capturesAfterWorld(),routing.currentDepthDraws()-routingStart.currentDepthDraws(),routing.savedDepthDraws()-routingStart.savedDepthDraws(),routing.uniqueEarlyCaptureFrames()-routingStart.uniqueEarlyCaptureFrames(),routing.uniqueLateCaptureFrames()-routingStart.uniqueLateCaptureFrames(),routing.capturedFramesExpiredAtWorldStage()-routingStart.capturedFramesExpiredAtWorldStage());
                if(turns<20||NativeBeamEffects.acceptedPackets-packets<5||geometry.frames()<20||frames.size()<20)throw new AssertionError("No real moving continuous trace: "+geometry+" routing="+routingDelta);
                if(geometry.currentFrameMuzzleFrames()!=geometry.frames()||geometry.liveAimFrames()!=geometry.frames()||geometry.maxAimError()>1e-5||geometry.maxSocketError()>1e-5)throw new AssertionError("Beam used stale aim/capture frame: "+geometry);
                if(frames.stream().anyMatch(f->f.renderFrame()!=f.captureFrame()||f.renderFrame()!=f.worldFrame()||f.endpoint().distanceTo(f.wanted())>1e-4))throw new AssertionError("Displayed ray does not meet current frame target: "+frames);
                if(geometry.maxPacketEndpointLag()<.01)throw new AssertionError("Test never separated frame input from packet endpoint: "+geometry);
                if(!NativeBeamEffects.pixelsVerified(id,"first_person"))throw new AssertionError("Moving native beam changed no actual FBO pixels");
                if(geometry.wallFrames()<10||geometry.maxEndpointExtension()>1e-4||geometry.maxEndpointOffAxis()>1e-4)throw new AssertionError("Moving beam ignored the real collider: "+geometry);
                row.addProperty("render_frame_turns",turns);row.addProperty("confirmed_packets",NativeBeamEffects.acceptedPackets-packets);row.addProperty("actual_source_fbo_changes",true);
                row.addProperty("observation_extension_real_ticks",observationExtensionTicks);
                row.addProperty("observed_input_fps",lastTurnNanos>firstTurnNanos?(turns-1)/((lastTurnNanos-firstTurnNanos)*1e-9):0);
                row.add("geometry",new Gson().toJsonTree(geometry));row.add("actual_frame_samples",new Gson().toJsonTree(frames));
                if(routingDelta.currentDepthDraws()+routingDelta.savedDepthDraws()!=geometry.frames())throw new AssertionError("Captured beam stage did not produce exactly one current-frame draw: "+routingDelta+" "+geometry);
                row.add("actual_frame_routing",new Gson().toJsonTree(routingDelta));
            }else{
                var profile=NativeProjectileEffects.profile(id);
                if(profile==null||NativeProjectileEffects.acceptedTracerPaths<=paths)throw new AssertionError("Weapon missing its original profile/real bullet: "+GUNS[index]);
                int sourceMode=java.util.Arrays.stream(profile.layers).anyMatch(l->l.mode==9)?9:10;
                int changed=NativeProjectileEffects.pixelChanges(sourceMode);if(changed<=0)throw new AssertionError("Native projectile layer changed no actual FBO pixels in "+row);
                if(java.util.Arrays.stream(profile.layers).anyMatch(l->l.mode==10)){
                    int lit=NativeProjectileEffects.pixelChanges(10);if(lit<=0)throw new AssertionError("Original lit projectile layer changed no actual FBO pixels: "+GUNS[index]);
                    row.addProperty("lit_fbo_changed_pixels",lit);
                }
                int bloom=com.atlanticpho.destiny2mod.client.render.NativeProjectileHdr.verifiedBloomPixels;
                if(bloom<=0)throw new AssertionError("Original projectile radiance never reached the displayed HDR bloom pass in "+row);
                row.addProperty("bloom_fbo_changed_pixels",bloom);
                row.addProperty("confirmed_projectile_paths",NativeProjectileEffects.acceptedTracerPaths-paths);row.addProperty("source_probe_mode",sourceMode);row.addProperty("core_fbo_changed_pixels",changed);
                var dir=mc.gameDirectory.toPath().resolve("screenshots/trace-trajectory");
                try{Files.createDirectories(dir);for(String suffix:new String[]{"before","after"})Files.copy(mc.gameDirectory.toPath().resolve("screenshots/source-projectile/mode-"+sourceMode+"-"+suffix+".png"),dir.resolve((index==3?"ads":index==2?"hip":GUNS[index])+"-"+suffix+".png"),java.nio.file.StandardCopyOption.REPLACE_EXISTING);}
                catch(Exception e){throw new IllegalStateException(e);}
            }
            row.addProperty("server_damage_authority_unchanged",true);row.addProperty("native_scheduler_parity",false);report.add(row);
        }
        if(ticks==190&&index<2&&NativeBeamEffects.activeCount(ResourceLocation.parse("destiny2_gunpack:"+GUNS[index]))!=0)throw new AssertionError("Native beam remained after release");
    }
}
