package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.GuardianSkillClient;
import com.atlanticpho.destiny2mod.network.*;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.google.gson.JsonObject;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Real paid casting, actual framebuffer and server checks; development only. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeTripmineFullClientHarness {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.tripmineGrenadeFullHarness");
    private static final boolean SHARED=Boolean.getBoolean("destiny2mod.tripmineSharedDiagnostic");
    private static final boolean OBSERVER=System.getProperty("destiny2mod.solarGrenadeFullRole","caster").equals("observer");
    private static boolean published,remoteReady,remoteDone,observerConfigured,observerSendingDone;
    private static final String[] CASES=switch(System.getProperty("destiny2mod.solarGrenadeDiagnosticCase","ground")){
        case "suite"->new String[]{"ground","wall","early","edge","cover","ally","timeout","cancel","death","expiry"};
        case "views"->new String[]{"ground","wall"};
        case "burstviews"->new String[]{"overview","walloverview"};
        case "eventcheck"->new String[]{"barrier","walloverview"};
        case "spacecleanup"->new String[]{"wall","worldspace"};
        case "repeat"->new String[]{"ground","wall","wall"};
        default->new String[]{System.getProperty("destiny2mod.solarGrenadeDiagnosticCase","ground")};};
    private static int scenario;private static String CASE=CASES[0];
    private static final Set<String> CAPTURED=new HashSet<>();private static final ArrayDeque<String> CAPTURES=new ArrayDeque<>();
    private static final Set<Integer> PROJECTILES=new HashSet<>(),ACTUAL_FRAMES=new HashSet<>();
    private static final Set<String> HEAD_RASTERS=new HashSet<>();private static int headPoseFrames;
    private static NativeSolarGrenadeOwner.Identity identity;private static Path output;
    private static long ready=-1,start=-1,request=-1,lastTick=-1,quiet=-1,interrupted=-1,lastSerial=-1,lastFrame=-1,fieldTick=-1;
    private static long cpuBirths,gpuBirths,rasterFrames;private static int recipientSurfaceFrames;private static boolean recipientCpuRaster,recipientGpuRaster;private static int choice=-1,worldView=-1;
    private static long acceptedTick=-1,releaseTick=-1;private static String fieldPosition;
    private static boolean configured,release,contact,tracked,pickedUp,damageReceived,orbRaster,sideCamera,ack,checkSent,checkAck,complete,done,respawn,returnSent,returned;
    @SubscribeEvent public static void joined(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e){if(ENABLED&&e.getLevel().isClientSide()&&e.getEntity() instanceof GuardianSkillProjectileEntity)PROJECTILES.add(e.getEntity().getId());}
    @SubscribeEvent public static void chat(ClientChatReceivedEvent.System e){if(!ENABLED)return;String m=e.getMessage().getString();
        if(m.startsWith("Tripmine damage")||m.startsWith("Tripmine detonation")||m.startsWith("Tripmine actual"))fail(m);
        if(m.startsWith("[TripmineFixture] READY "+CASE+" "))ready=Minecraft.getInstance().level.getGameTime();
        if(m.equals("[TripmineFixture] VIEW_READY")){returned=true;quiet=Minecraft.getInstance().level.getGameTime();journal("actual_respawn_view_returned");}
        if(m.equals("[TripmineFixture] OBSERVER_READY"))remoteReady=true;
        if(m.equals("[TripmineFixture] OBSERVER_DONE"))remoteDone=true;
        if(identity!=null&&m.equals("[TripmineFixture] CHECK "+identity.cast()+" PASS")){checkAck=true;journal("actual_server_damage_cover_cleanup_checked");}}
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){if(!ENABLED||done)return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;long now=mc.level.getGameTime();
        if(now==lastTick)return;lastTick=now;if(start<0)start=now;if(now-start>(SHARED?7200:1200))fail("watchdog");
        if(output==null)output=mc.gameDirectory.toPath().resolve("tripmine-development-diagnostic").resolve(System.getProperty("destiny2mod.solarGrenadeDiagnosticLabel","run1")).resolve(CASE);
        if(OBSERVER){observerTick(now);return;}
        if(SHARED&&!published&&mc.getSingleplayerServer()!=null){published=true;var server=mc.getSingleplayerServer();server.setUsesAuthentication(false);
            if(!server.isPublished()&&!server.publishServer(net.minecraft.world.level.GameType.SURVIVAL,false,25596))fail("Tripmine observer publication failed");journal("actual_server_published_wait_observer");}
        if(complete){if(CAPTURES.isEmpty()&&(!SHARED||remoteDone)){journal("DEVELOPMENT_FLOW_CAPTURED_REVIEW_PNG");if(scenario+1<CASES.length)next(now);else done=true;}return;}
        if(CASE.equals("guardian")&&SHARED&&!remoteReady)return;
        if(!configured){configured=true;mc.setCameraEntity(mc.player);mc.options.hideGui=false;mc.setScreen(null);mc.options.setCameraType(CASE.equals("wall")?CameraType.THIRD_PERSON_BACK:CameraType.FIRST_PERSON);mc.player.connection.sendCommand("d2tripminefull "+CASE);return;}
        if(ready<0||now-ready<40)return;
        if(SHARED&&!remoteReady)return;
        if(request<0){if(!com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled())fail("PlayerAnimator missing");aim();NetworkHandler.sendToServer(new AbilityRequestPacket(1));request=now;journal("actual_paid_C2S_requested");return;}
        if(!release)aim();
        var cast=NativeTripmineGrenadePresentation.diagnosticCasts().stream().filter(c->c.id.owner()==mc.player.getId()).findFirst().orElse(null);
        if(cast!=null){if(identity==null){identity=cast.id;acceptedTick=cast.accepted.serverTick();journal("actual_cast_received");}if(!identity.equals(cast.id))fail("cast identity changed");
            if(cast.release!=null){release=true;releaseTick=cast.release.serverTick();tracked|=mc.level.getEntity(cast.release.projectileId()) instanceof GuardianSkillProjectileEntity||PROJECTILES.contains(cast.release.projectileId());}
            if(cast.field!=null&&!contact){contact=true;fieldTick=cast.field.serverTick();fieldPosition=cast.field.position().toString();journal("actual_contact_mine_created");}
            if(cast.trigger!=null&&!pickedUp){pickedUp=true;journal("actual_trigger_cue");}
            if(cast.detonation!=null&&!damageReceived){damageReceived=true;journal("actual_own_damage_controller");capture("actual_damage_controller_tick_"+(now-cast.detonation.serverTick()));}
            if(CASE.equals("worldspace")&&contact){
                long age=now-fieldTick;int view=age<25?0:age<45?1:age<65?2:age<78?3:4;
                if(view!=worldView){worldView=view;sideCamera=true;var p=cast.field.position();
                    double dx=view==0?-3:view==1?3:view==4?-4:0,dz=view==2?-2:view==3?-6:view==4?-3:-4;
                    var observer=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,p.x+dx,p.y-.5,p.z+dz);
                    var d=p.subtract(observer.getEyePosition());float yaw=(float)Math.toDegrees(Math.atan2(-d.x,d.z)),pitch=(float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance()));
                    observer.setYRot(yaw);observer.yRotO=yaw;observer.setYHeadRot(yaw);observer.yHeadRotO=yaw;observer.setXRot(pitch);observer.xRotO=pitch;observer.setOldPosAndRot();
                    mc.setCameraEntity(observer);mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.hideGui=true;journal("actual_world_camera_changed_"+view);}
                if(age==8||age==32||age==52||age==72)capture("world_space_view_"+view);
            }
            if(CASE.equals("wall")&&contact&&!sideCamera&&now>=cast.accepted.deadline()){sideCamera=true;var p=cast.field.position();var observer=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,p.x-6,p.y+.4,p.z-2.5);
                observer.setYRot(-67.38f);observer.yRotO=-67.38f;observer.setYHeadRot(-67.38f);observer.yHeadRotO=-67.38f;observer.setXRot(17.32f);observer.xRotO=17.32f;observer.setOldPosAndRot();mc.setCameraEntity(observer);mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.hideGui=true;}
            if(Set.of("overview","walloverview","guardian").contains(CASE)&&contact&&!sideCamera&&now-fieldTick>=20){
                // Development overview of the whole authored burst; the cast,
                // world transform, scale and actual damage remain unchanged.
                sideCamera=true;var p=CASE.equals("guardian")?cast.field.position().add(cast.field.normal().scale(com.atlanticpho.destiny2mod.ability.NativeSkillMetric.blocks(4))):cast.field.position();var observer=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,p.x-(CASE.equals("guardian")?3:10),p.y+(CASE.equals("guardian")?1:5),p.z-(CASE.equals("guardian")?3:10));
                var d=p.add(cast.field.normal().scale(2.5)).subtract(observer.getEyePosition());float yaw=(float)Math.toDegrees(Math.atan2(-d.x,d.z)),pitch=(float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance()));
                observer.setYRot(yaw);observer.yRotO=yaw;observer.setYHeadRot(yaw);observer.yHeadRotO=yaw;observer.setXRot(pitch);observer.xRotO=pitch;observer.setOldPosAndRot();mc.setCameraEntity(observer);mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.hideGui=true;journal("actual_burst_overview_camera");
            }
            if(now-request<=20)capture("cast_tick_"+(now-request));if(release&&!contact)capture("actual_flight");
            if(contact){long age=now-fieldTick;for(int at:new int[]{0,4,10,20,30,40,60,79,80,85,100,150,400})if(age>=at)capture("armed_age_"+at);
                if(!sideCamera&&now>=cast.accepted.deadline()){var d=cast.field.position().subtract(mc.player.getEyePosition());mc.player.setXRot((float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance())));}
                if(interrupt()&&age>=30&&interrupted<0&&!com.atlanticpho.destiny2mod.client.AbilityClient.arcBusy()){
                    interrupted=now;if(CASE.equals("death"))mc.player.connection.sendCommand("d2tripminefull kill");
                    else{var rows=com.atlanticpho.destiny2mod.ability.NativeGrenadeAnimations.options(com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN,com.atlanticpho.destiny2mod.ability.GuardianElement.SOLAR);for(int i=0;i<rows.size();i++)if(rows.get(i).inventoryHash()!=2946990961L){choice=i;break;}if(choice<0)fail("Alternative grenade absent");NetworkHandler.sendToServer(new SkillSelectionPacket(GuardianSkillClient.elementalLoadout,4,choice));}journal("actual_interruption_requested");}
            }
        }
        if(interrupted>=0){if(CASE.equals("cancel")){var l=com.atlanticpho.destiny2mod.client.GuardianSkillClient.loadout;ack|=l!=null&&l.grenade()==choice;}
            else if(!mc.player.isAlive()){ack=true;if(!respawn){respawn=true;mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundClientCommandPacket(net.minecraft.network.protocol.game.ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));}}
            if(CASE.equals("death")&&ack&&mc.player.isAlive()&&!returnSent){returnSent=true;mc.player.connection.sendCommand("d2tripminefull view");}
            if(now-interrupted>12&&(!ack||cast!=null))fail("Real interruption failed to retire");}
        if(identity!=null&&cast==null){if(quiet<0){quiet=now;capture("retired");journal("actual_cast_retired");if(!interrupt()&&!CASE.equals("expiry")&&!"source_tail_retired".equals(NativeTripmineGrenadePresentation.diagnosticRetirement(identity)))fail("Unexpected natural retirement");}
            if(now-quiet>=20&&CAPTURES.isEmpty()&&(!CASE.equals("death")||returned)){
                boolean expectedPickup=!Set.of("timeout","cancel","death","expiry").contains(CASE);
                if(!release||!tracked||contact==CASE.equals("expiry")||cpuBirths==0||rasterFrames==0||pickedUp!=expectedPickup||damageReceived!=expectedPickup||interrupt()&&!ack)fail("Complete-stage evidence missing");
                if(CASE.equals("guardian")&&(recipientSurfaceFrames==0||!recipientCpuRaster||!recipientGpuRaster))fail("Guardian recipient actual source particles/body draw missing");
                if(CASE.equals("guardian")&&(headPoseFrames==0||NativeTripmineFullClientHarness.selectedRasterMaterials().size()!=3||!HEAD_RASTERS.containsAll(NativeTripmineFullClientHarness.selectedRasterMaterials())))fail("Guardian recipient actual same-frame TP HEAD/three source rasters missing");
                if(!checkSent){checkSent=true;mc.player.connection.sendCommand("d2tripminefull check "+identity.cast());return;}if(!checkAck)return;capture("quiet20");complete=true;journal("actual_flow_complete");}}
    }
    private static void observerTick(long now){var mc=Minecraft.getInstance();
        if(!observerConfigured){observerConfigured=true;mc.setScreen(null);mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.hideGui=true;mc.player.connection.sendCommand("d2tripminefull observer");journal("actual_enemy_observer_requested");return;}
        if(!remoteReady)return;
        var cast=NativeTripmineGrenadePresentation.diagnosticCasts().stream().filter(c->c.owner.getName().getString().equals("SolarCaster")).findFirst().orElse(null);
        if(cast!=null){
            if(identity==null){identity=cast.id;acceptedTick=cast.accepted.serverTick();journal("actual_remote_paid_cast_received");}
            if(cast.relationship()!=0)fail("Actual enemy observer relation did not select0");
            if(cast.release!=null){release=true;releaseTick=cast.release.serverTick();tracked|=mc.level.getEntity(cast.release.projectileId()) instanceof GuardianSkillProjectileEntity||PROJECTILES.contains(cast.release.projectileId());}
            if(cast.field!=null&&!contact){contact=true;fieldTick=cast.field.serverTick();fieldPosition=cast.field.position().toString();journal("actual_remote_contact");}
            if(cast.trigger!=null&&!pickedUp){pickedUp=true;journal("actual_remote_burst");}
            if(now-acceptedTick<20)capture("remote_action_age_"+(now-acceptedTick));
            if(contact){long age=now-fieldTick;if(age==60||age==79)capture("enemy_static_age_"+age);}
        }else if(identity!=null){
            if(quiet<0){quiet=now;journal("actual_remote_cast_retired");}
            if(now-quiet>=20&&!complete){if(!release||!tracked||!contact||!pickedUp||rasterFrames==0)fail("Remote complete-stage evidence missing");capture("enemy_quiet20");complete=true;journal("actual_enemy_observer_flow_complete");}
            if(complete&&CAPTURES.isEmpty()&&!observerSendingDone){observerSendingDone=true;mc.player.connection.sendCommand("d2tripminefull observer_done");journal("actual_enemy_png_written");}
            if(observerSendingDone&&remoteDone)done=true;
        }
    }
    private static boolean interrupt(){return CASE.equals("cancel")||CASE.equals("death");}
    private static void aim(){var mc=Minecraft.getInstance();float pitch=Set.of("wall","walloverview","barrier","worldspace","expiry","edge","cover","ally","guardian").contains(CASE)?0:35;mc.player.setYRot(0);mc.player.setXRot(pitch);mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot(0,pitch,mc.player.onGround()));}
    private static void capture(String label){if(CAPTURED.add(label))CAPTURES.add(label);}
    @SubscribeEvent public static void frame(RenderFrameEvent.Post e){if(!ENABLED||output==null)return;var mc=Minecraft.getInstance();
        for(var cast:NativeTripmineGrenadePresentation.diagnosticCasts())if(cast.trigger!=null){
            int age=(int)(mc.level.getGameTime()-cast.trigger.serverTick());
            if(age>=0&&age<=16&&CAPTURED.add("actual_trigger_cue_tick_"+age))CAPTURES.addFirst("actual_trigger_cue_tick_"+age);
        }
        if(mc.level!=null&&contact){int age=(int)(mc.level.getGameTime()-fieldTick);if(((age>=0&&age<=16)||(age>=38&&age<=55))&&ACTUAL_FRAMES.add(age))CAPTURES.addFirst("actual_contact_tick_"+age);}
        if(identity!=null&&CASE.equals("guardian"))for(var draw:NativeTripmineRecipientSurface.diagnosticDraws(identity.cast()))if(draw.frame()==GuardianPoseSockets.frame()&&draw.submittedPasses()>0){recipientSurfaceFrames++;double age=draw.sourceAgeSeconds();int bin=age<.5?0:age<1?10:age>=2&&age<3?40:-1;String tag="actual_guardian_surface_age_bin_"+bin;if(bin>=0&&CAPTURED.add(tag)){try{Files.createDirectories(output);try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(output.resolve(tag+".png"));}journal("actual_frame_png:"+tag);}catch(Exception x){throw new IllegalStateException(x);}}break;}
        if(identity!=null&&CASE.equals("guardian")&&!OBSERVER)for(var sample:NativeTripmineHeadBinding.diagnosticSamples(identity.cast()))if(sample.frame()==GuardianPoseSockets.frame()){
            headPoseFrames++;String label="actual_guardian_HEAD_age_bin_"+(int)(sample.sourceAgeSeconds()*4);
            if(sample.sourceAgeSeconds()<1&&CAPTURED.add(label)){
                try{Files.createDirectories(output);try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(output.resolve(label+"_frame_"+sample.frame()+".png"));}journal("actual_frame_png:"+label);}
                catch(Exception x){throw new IllegalStateException(x);}
            }break;
        }
        for(var r:NativeSolarMcRenderer.particleReceipts())if(identity!=null&&r.cast().equals(identity)&&r.frameSerial()!=lastSerial){lastSerial=r.frameSerial();cpuBirths+=r.cpuBirths();gpuBirths+=r.gpuBirthDispatches();if(r.rasterDraws()>0)rasterFrames++;HEAD_RASTERS.addAll(r.rasterTags());recipientCpuRaster|=r.rasterTags().contains("80A5B758");recipientGpuRaster|=r.rasterTags().contains("80A5B773");orbRaster|=r.rasterTags().contains("80C44B59")||r.rasterTags().contains("80C44B5D")||r.rasterTags().contains("80C44B62");}
        var receipt=NativeSolarFrameReceipt.latest();if(receipt!=null&&receipt.serial()!=lastFrame&&!CAPTURES.isEmpty()){lastFrame=receipt.serial();String name=CAPTURES.removeFirst()+"_frame_"+lastFrame;
            try{Files.createDirectories(output);try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(output.resolve(name+".png"));}journal("actual_frame_png:"+name);}catch(Exception x){throw new IllegalStateException(x);}}
        if(done&&CAPTURES.isEmpty())mc.stop();}
    private static void next(long now){scenario++;CASE=CASES[scenario];output=null;identity=null;ready=request=quiet=interrupted=lastSerial=fieldTick=acceptedTick=releaseTick=-1;fieldPosition=null;start=now;cpuBirths=gpuBirths=rasterFrames=0;recipientSurfaceFrames=0;recipientCpuRaster=recipientGpuRaster=false;choice=-1;configured=release=contact=tracked=pickedUp=damageReceived=orbRaster=sideCamera=ack=checkSent=checkAck=complete=respawn=returnSent=returned=false;CAPTURED.clear();ACTUAL_FRAMES.clear();HEAD_RASTERS.clear();headPoseFrames=0;}
    private static void journal(String event){if(output==null)return;var mc=Minecraft.getInstance();var row=new JsonObject();row.addProperty("event",event);row.addProperty("game_tick",mc.level.getGameTime());row.addProperty("cast",String.valueOf(identity));row.addProperty("scenario",CASE);row.addProperty("release",release);row.addProperty("contact",contact);row.addProperty("tracked",tracked);row.addProperty("triggered",pickedUp);row.addProperty("detonated",damageReceived);row.addProperty("source_raster",orbRaster);row.addProperty("actual_contact_age_ticks",fieldTick<0?-1:mc.level.getGameTime()-fieldTick);row.addProperty("retirement_reason",identity==null?null:NativeTripmineGrenadePresentation.diagnosticRetirement(identity));
        row.addProperty("actual_action_age_ticks",acceptedTick<0?-1:mc.level.getGameTime()-acceptedTick);row.addProperty("actual_release_age_ticks",releaseTick<0?-1:mc.level.getGameTime()-releaseTick);row.addProperty("actual_field_position",fieldPosition);
        var cast=NativeTripmineGrenadePresentation.diagnosticCasts().stream().filter(c->identity!=null&&c.id.equals(identity)).findFirst().orElse(null);
        if(cast!=null){row.addProperty("actual_relationship",cast.relationship());row.addProperty("actual_burst_age_ticks",cast.trigger==null?-1:mc.level.getGameTime()-cast.trigger.serverTick());row.addProperty("source_simulation_seconds",cast.simulationTime);
            var phaseRows=new com.google.gson.JsonArray();for(var phase:cast.phases){var r=new JsonObject();r.addProperty("sequence",String.format("%08X",phase.sequence));r.addProperty("scope",phase.scope);r.addProperty("stopped",phase.stopped);r.addProperty("source_age_seconds",cast.simulationTime-phase.born);if(phase.recipient==null){r.addProperty("C4173DA8",phase.scalar(0xC4173DA8));r.addProperty("31786B3A",phase.scalar(0x31786B3A));}else{r.addProperty("actual_recipient",phase.recipient.packet().targetId());r.addProperty("MC_recipient_head_stop_reason",phase.recipientStopReason);r.addProperty("066031AE",phase.scalar(0x066031AE));r.addProperty("414428AF",phase.scalar(0x414428AF));r.add("actual_recipient_packet",new com.google.gson.Gson().toJsonTree(phase.recipient.packet()));}phaseRows.add(r);}row.add("actual_phases",phaseRows);}
        if(event.contains("quiet20")||event.equals("actual_contact_mine_created")){
            var entities=new com.google.gson.JsonArray();for(var entity:mc.level.entitiesForRendering()){
                if(entity.distanceToSqr(mc.gameRenderer.getMainCamera().getPosition())>100)continue;
                var r=new JsonObject();r.addProperty("type",net.minecraft.world.entity.EntityType.getKey(entity.getType()).toString());r.addProperty("id",entity.getId());r.addProperty("position",entity.position().toString());r.addProperty("removed",entity.isRemoved());r.addProperty("class",entity.getClass().getName());entities.add(r);
            }row.add("actual_nearby_client_entities",entities);
        }
        row.addProperty("actual_HEAD_pose_frames",headPoseFrames);row.add("actual_HEAD_raster_material_tags",new com.google.gson.Gson().toJsonTree(HEAD_RASTERS));if(identity!=null)row.add("actual_HEAD_socket_samples",new com.google.gson.Gson().toJsonTree(NativeTripmineHeadBinding.diagnosticSamples(identity.cast())));
        row.addProperty("actual_pose_frame",GuardianPoseSockets.frame());row.addProperty("actual_guardian_surface_frames",recipientSurfaceFrames);row.addProperty("actual_guardian_cpu_raster",recipientCpuRaster);row.addProperty("actual_guardian_gpu_raster",recipientGpuRaster);if(identity!=null)row.add("actual_guardian_surface_draws",new com.google.gson.Gson().toJsonTree(NativeTripmineRecipientSurface.diagnosticDraws(identity.cast())));
        row.addProperty("cpu_births",cpuBirths);row.addProperty("gpu_birth_dispatches",gpuBirths);row.addProperty("raster_frames",rasterFrames);row.addProperty("interruption_acknowledged",ack);row.addProperty("respawn_view_returned",returned);row.addProperty("actual_camera_position",mc.gameRenderer.getMainCamera().getPosition().toString());row.addProperty("actual_camera_yaw",mc.gameRenderer.getMainCamera().getYRot());row.addProperty("actual_camera_pitch",mc.gameRenderer.getMainCamera().getXRot());row.addProperty("development_diagnostic",true);row.addProperty("hostile_relation_override",Boolean.getBoolean("destiny2mod.tripmineHostileProbe"));row.addProperty("visual_acceptance_passed",false);
        try{Files.createDirectories(output);Files.writeString(output.resolve("timeline.jsonl"),row+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}catch(Exception x){throw new IllegalStateException(x);}}
    private static void fail(String why){journal("FAIL:"+why);done=true;Minecraft.getInstance().stop();throw new IllegalStateException(why);}
    private NativeTripmineFullClientHarness(){}
    static java.util.Set<String> selectedRasterMaterials(){
        var selected=new java.util.LinkedHashSet<String>();
        var assets=NativeSolarMcRenderer.menuResourceGeneration().assets;
        try{
            for(String tag:java.util.List.of("80C31073","80C31078","80C3107F"))
                selected.add(assets.particle(tag).requireSlot(24));
        }catch(java.io.IOException e){throw new java.io.UncheckedIOException(e);}
        return selected;
    }
}
