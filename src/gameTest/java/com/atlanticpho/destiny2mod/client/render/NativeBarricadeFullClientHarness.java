package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.network.*;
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

/** Actual paid class casts and their framebuffer. Development diagnostics only. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeBarricadeFullClientHarness {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.barricadeFullHarness");
    private static final String[] CASES=switch(System.getProperty("destiny2mod.solarGrenadeDiagnosticCase","suite")){
        case "suite"->new String[]{"tower_natural","rally_natural","tower_destroy","rally_destroy","tower_cancel","rally_death","tower_side","rally_side"};
        case "scale"->new String[]{"tower_side","rally_side"};
        default->new String[]{System.getProperty("destiny2mod.solarGrenadeDiagnosticCase","tower_natural")};};
    private static int index;private static String scenario=CASES[0];
    private static final Set<String> CAPTURED=new HashSet<>(),MATERIALS=new TreeSet<>(),HAND_VIEWS=new TreeSet<>();private static final ArrayDeque<String> CAPTURES=new ArrayDeque<>();
    private static Path output;private static NativeSolarGrenadeOwner.Identity identity;
    private static long begin=-1,ready=-1,request=-1,cast=-1,castStart=-1,birth=-1,terminal=-1,death=-1,quiet=-1,lastTick=-1,lastFrame=-1,lastParticle=-1;
    private static int cpuBirths,rasterFrames;private static boolean configured,aborted,wounded,broken,killed,respawned,viewRequested,returned,side,handFrameSeen,geometryAck,geometrySynced,checkSent,checkAck,complete,done;
    @SubscribeEvent public static void chat(ClientChatReceivedEvent.System e){if(!ENABLED)return;String m=e.getMessage().getString();var mc=Minecraft.getInstance();
        if(m.equals("[BarricadeFixture] READY "+scenario))ready=mc.level.getGameTime();
        if(m.startsWith("[BarricadeFixture] PAID ")){var fields=m.split(" ");cast=Long.parseLong(fields[2]);castStart=Long.parseLong(fields[3]);identity=new NativeSolarGrenadeOwner.Identity(mc.player.getId(),cast);journal("actual_paid_class_cast_accepted");}
        if(m.equals("[BarricadeFixture] VIEW_READY"))returned=true;
        if(m.startsWith("[BarricadeFixture] DEAD ")){death=Long.parseLong(m.substring("[BarricadeFixture] DEAD ".length()));journal("actual_owner_death_server_tick_received");}
        if(m.equals("[BarricadeFixture] GEOMETRY "+cast+" PASS")){geometryAck=true;journal("actual_paid_server_source_geometry_assertions_passed");}
        if(m.equals("[BarricadeFixture] CHECK "+cast+" PASS")){checkAck=true;journal("server_lifecycle_assertions_passed");}
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){if(!ENABLED||done)return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;
        long now=mc.level.getGameTime();if(now==lastTick)return;lastTick=now;if(begin<0)begin=now;if(now-begin>1200)fail("watchdog");
        if(output==null)output=mc.gameDirectory.toPath().resolve("barricade-development-diagnostic").resolve(System.getProperty("destiny2mod.solarGrenadeDiagnosticLabel","run1")).resolve(scenario);
        if(complete){if(CAPTURES.isEmpty()){journal("DEVELOPMENT_FLOW_CAPTURED_REVIEW_PNG");if(index+1<CASES.length)next(now);else done=true;}return;}
        if(!configured){configured=true;mc.setCameraEntity(mc.player);mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.hideGui=false;mc.setScreen(null);mc.player.connection.sendCommand("d2barricadefull "+scenario);return;}
        if(ready<0||now-ready<40)return;
        if(request<0){if(!com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled())fail("real PlayerAnimator missing");
            mc.player.setYRot(0);mc.player.setXRot(0);mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot(0,0,mc.player.onGround()));
            NetworkHandler.sendToServer(new AbilityRequestPacket(0));request=now;journal("actual_paid_slot0_C2S_requested");return;}
        if(cast>0&&now-castStart<=30)capture("actual_action_age_"+(now-castStart));
        if(scenario.endsWith("cancel")&&cast>0&&!aborted&&now>=castStart+5){aborted=true;mc.player.connection.sendCommand("d2barricadefull abort");journal("real_server_pre_release_cancel_requested");}
        var live=NativeBarricadePresentation.diagnosticCasts().stream().filter(c->c.id.cast()==cast).findFirst().orElse(null);
        if(live!=null){
            if(live.placed.castIdentity()!=cast||live.placed.inventoryHash()!=(scenario.startsWith("rally")?2495523341L:2495523340L))fail("source cast owner/hash mismatch");
            if(birth<0){birth=live.placed.birthTick();journal("actual_construct_birth");}
            if(live.terminal!=null&&terminal<0){terminal=live.terminal.serverTick();journal("actual_construct_terminal");}
            long age=now-birth;for(int at:new int[]{0,2,4,8,20,50,100,190,390})if(age>=at)capture("actual_birth_age_"+at);
            if(!geometrySynced&&age>=4&&age<30){
                var entity=mc.level.getEntity(live.placed.barrierId());
                if(entity instanceof com.atlanticpho.destiny2mod.ability.BarricadeEntity b&&b.nativeStableGeometryEnabled()){
                    double y=com.atlanticpho.destiny2mod.ability.NativeSkillMetric.blocks(b.rally()?1.1:1.25);
                    var from=com.atlanticpho.destiny2mod.ability.BarricadeGeometry.world(new net.minecraft.world.phys.Vec3(0,y,com.atlanticpho.destiny2mod.ability.NativeSkillMetric.blocks(-3d)),b.position(),b.getYRot());
                    var to=com.atlanticpho.destiny2mod.ability.BarricadeGeometry.world(new net.minecraft.world.phys.Vec3(0,y,com.atlanticpho.destiny2mod.ability.NativeSkillMetric.blocks(4d)),b.position(),b.getYRot());
                    var hit=b.clip(from,to).orElseThrow(()->new IllegalStateException("Actual client source geometry central ray missing"));
                    double sourceZ=com.atlanticpho.destiny2mod.ability.NativeSkillMetric.sourceUnits(com.atlanticpho.destiny2mod.ability.BarricadeGeometry.local(hit,b.position(),b.getYRot()).z);
                    if(Math.abs(sourceZ-(b.rally()?.8173622456:1.7092214863))>1e-5)fail("actual client source geometry origin/scale differs from selected triangles");
                    geometrySynced=true;journal("actual_client_source_geometry_flag_and_bounds_received");
                }else if(age>=20)fail("paid source geometry flag/entity did not reach actual client");
            }
            if(!scenario.endsWith("death")&&!viewRequested&&age>=20){viewRequested=true;mc.player.connection.sendCommand("d2barricadefull view");}
            if(scenario.endsWith("side")&&!side&&age>=35){side=true;var p=live.placed.position();
                var observer=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,p.x-6,80.4,p.z-3);
                observer.setYRot(-63.435f);observer.yRotO=-63.435f;observer.setYHeadRot(-63.435f);observer.yHeadRotO=-63.435f;observer.setXRot(3);observer.xRotO=3;observer.setOldPosAndRot();
                mc.setCameraEntity(observer);mc.options.setCameraType(CameraType.FIRST_PERSON);capture("actual_side_reference_view");journal("actual_side_camera_selected");}
            if(scenario.endsWith("destroy")&&!wounded&&age>=30){wounded=true;mc.player.connection.sendCommand("d2barricadefull wound");journal("actual_construct_wound_requested");}
            if(scenario.endsWith("destroy")&&!broken&&age>=65){broken=true;mc.player.connection.sendCommand("d2barricadefull break");journal("actual_construct_break_requested");}
            if(scenario.endsWith("death")&&!killed&&age>=35){killed=true;mc.player.connection.sendCommand("d2barricadefull kill");journal("actual_owner_death_requested");}
            if(terminal>=0){long endAge=now-terminal;for(int at:new int[]{0,4,8,16,24,40})if(endAge>=at)capture("actual_terminal_age_"+at);}
        }
        if(killed&&!mc.player.isAlive()&&!respawned){respawned=true;mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundClientCommandPacket(net.minecraft.network.protocol.game.ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));}
        if(killed&&respawned&&mc.player.isAlive()&&!viewRequested){viewRequested=true;mc.player.connection.sendCommand("d2barricadefull view");}
        boolean ended=scenario.endsWith("cancel")?aborted&&castStart>=0&&now>castStart+40:birth>=0&&terminal>=0&&live==null;
        if(ended){if(quiet<0){if(!scenario.endsWith("cancel")&&!"source_tail_retired".equals(NativeBarricadePresentation.diagnosticRetirement(cast)))fail("barrier disappeared through watchdog/capacity instead of selected source drain");quiet=now;capture("retired");journal(scenario.endsWith("cancel")?"actual_pre_release_cancel_without_construct":"actual_source_tail_retired");}
            if(now-quiet>=20&&CAPTURES.isEmpty()&&(!killed||returned)){
                if(!scenario.endsWith("cancel")){
                    if(cpuBirths==0||rasterFrames==0||!MATERIALS.contains("80C32F0C"))fail("selected original particle/surface/distortion submissions missing");
                    var surfaces=scenario.startsWith("rally")?Set.of("80C32F08","80C32F0E"):Set.of("80C330F0","80C330FC");
                    if(!MATERIALS.containsAll(surfaces))fail("selected original shield surface not submitted");
                    var ending=scenario.startsWith("rally")?Set.of("80C339AD","80C339AF"):Set.of("80A5AE4D","80A5AE53");
                    if(!MATERIALS.containsAll(ending))fail("selected original terminal shield model not submitted");
                    if(!handFrameSeen)fail("paid class cast had no actual rendered hand pose");
                    if(!geometryAck||!geometrySynced)fail("actual paid source geometry/ray assertion or client SynchedData binding missing");
                }
                if(!checkSent){checkSent=true;mc.player.connection.sendCommand("d2barricadefull check");return;}if(!checkAck)return;
                capture("quiet20");complete=true;journal("actual_flow_complete");
            }
        }
    }
    private static void capture(String name){if(CAPTURED.add(name))CAPTURES.add(name);}
    @SubscribeEvent public static void frame(RenderFrameEvent.Post e){if(!ENABLED||output==null)return;var mc=Minecraft.getInstance();
        if(mc.player!=null&&castStart>=0&&mc.level.getGameTime()-castStart<30){
            // The accepted full-body class action selects its actual TP camera.
            // Require the drawn hand for that view, with the same fresh socket
            // admission as FP; an absent FP cache during TP is not a failure.
            var view=mc.options.getCameraType().isFirstPerson()?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
            boolean actual=NativeSolarMcSockets.phaseHandPosition(mc.player,view,GuardianPoseSockets.Socket.RIGHT_HAND).isPresent()
                ||NativeSolarMcSockets.phaseHandPosition(mc.player,view,GuardianPoseSockets.Socket.LEFT_HAND).isPresent();
            if(actual){handFrameSeen=true;HAND_VIEWS.add(view.name());}
        }
        for(var r:NativeSolarMcRenderer.particleReceipts())if(identity!=null&&r.cast().equals(identity)&&r.frameSerial()!=lastParticle){lastParticle=r.frameSerial();cpuBirths+=r.cpuBirths();if(r.rasterDraws()>0)rasterFrames++;}
        var frame=NativeSolarFrameReceipt.latest();if(frame!=null&&frame.serial()!=lastFrame){lastFrame=frame.serial();
            for(var draw:frame.submissions())if(draw.stage().equals("Raster")&&draw.commands()>0)MATERIALS.add(draw.material());
            var live=NativeBarricadePresentation.diagnosticCasts().stream().filter(c->c.id.cast()==cast).findFirst().orElse(null);
            // A short source child may be born between server-tick captures.
            // Capture its actual drawn frame ahead of queued age requests;
            // the journal records source age rather than labelling it age0.
            if(live!=null&&live.terminalSurfaceVisible()&&CAPTURED.add("actual_terminal_child_first_visible"))CAPTURES.addFirst("actual_terminal_child_first_visible");
            if(!CAPTURES.isEmpty()){String name=CAPTURES.removeFirst()+"_frame_"+lastFrame;
                try{Files.createDirectories(output);try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(output.resolve(name+".png"));}journal("actual_frame_png:"+name);}catch(Exception x){throw new IllegalStateException(x);}}
        }
        if(done&&CAPTURES.isEmpty())mc.stop();
    }
    private static void next(long now){index++;scenario=CASES[index];output=null;identity=null;begin=now;ready=request=cast=castStart=birth=terminal=death=quiet=lastParticle=-1;
        cpuBirths=rasterFrames=0;configured=aborted=wounded=broken=killed=respawned=viewRequested=returned=side=handFrameSeen=geometryAck=geometrySynced=checkSent=checkAck=complete=false;CAPTURED.clear();MATERIALS.clear();HAND_VIEWS.clear();}
    private static void journal(String event){if(output==null)return;var mc=Minecraft.getInstance();var row=new JsonObject();row.addProperty("event",event);row.addProperty("scenario",scenario);row.addProperty("game_tick",mc.level.getGameTime());
        var live=NativeBarricadePresentation.diagnosticCasts().stream().filter(c->c.id.cast()==cast).findFirst().orElse(null);
        // The renderer can consume the real terminal packet before the next
        // harness tick. First-child frames use that actual packet timestamp.
        long frameTerminal=terminal>=0?terminal:live!=null&&live.terminal!=null?live.terminal.serverTick():-1;
        row.addProperty("cast",cast);row.addProperty("cast_start",castStart);row.addProperty("birth_tick",birth);row.addProperty("terminal_tick",frameTerminal);row.addProperty("harness_tick_terminal",terminal);row.addProperty("actual_birth_age_ticks",birth<0?-1:mc.level.getGameTime()-birth);
        row.addProperty("actual_terminal_age_ticks",frameTerminal<0?-1:mc.level.getGameTime()-frameTerminal);row.addProperty("actual_camera",mc.gameRenderer.getMainCamera().getPosition().toString());row.addProperty("actual_camera_yaw",mc.gameRenderer.getMainCamera().getYRot());
        row.addProperty("actual_owner_death_server_tick",death);row.addProperty("terminal_after_death_ticks",death<0||frameTerminal<0?-1:frameTerminal-death);
        row.addProperty("actual_camera_pitch",mc.gameRenderer.getMainCamera().getXRot());row.addProperty("cpu_births",cpuBirths);row.addProperty("raster_frames",rasterFrames);var materials=new com.google.gson.JsonArray();MATERIALS.forEach(materials::add);row.add("submitted_raster_materials",materials);
        row.addProperty("actual_retirement_reason",NativeBarricadePresentation.diagnosticRetirement(cast));
        row.addProperty("actual_rendered_hand_seen",handFrameSeen);
        row.addProperty("actual_camera_type",mc.options.getCameraType().name());var handViews=new com.google.gson.JsonArray();HAND_VIEWS.forEach(handViews::add);row.add("actual_rendered_hand_views",handViews);
        row.addProperty("actual_source_birth_age_seconds",live==null||birth<0?-1:live.simulationTime-birth/20.0);
        row.addProperty("actual_source_terminal_age_seconds",live==null||frameTerminal<0?-1:live.simulationTime-frameTerminal/20.0);
        row.addProperty("actual_terminal_child_age_seconds",live==null?-1:live.terminalSurfaceAge());
        row.addProperty("actual_terminal_child_alive",live!=null&&live.terminalSurfaceVisible());
        row.addProperty("actual_paid_server_geometry_assertions",geometryAck);row.addProperty("actual_client_geometry_flag_received",geometrySynced);
        row.addProperty("development_diagnostic",true);row.addProperty("visual_acceptance_passed",false);
        try{Files.createDirectories(output);Files.writeString(output.resolve("timeline.jsonl"),row+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}catch(Exception x){throw new IllegalStateException(x);}}
    private static void fail(String reason){journal("FAIL:"+reason);done=true;Minecraft.getInstance().stop();throw new IllegalStateException(reason);}
    private NativeBarricadeFullClientHarness(){}
}
