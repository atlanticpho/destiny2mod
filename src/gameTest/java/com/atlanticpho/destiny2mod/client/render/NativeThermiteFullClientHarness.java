package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.GuardianSkillClient;
import com.atlanticpho.destiny2mod.network.AbilityRequestPacket;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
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

/** Opt-in development diagnostic: real paid C2S cast, final-frame PNGs and
 * collector evidence. Captures are not original-game visual acceptance. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeThermiteFullClientHarness {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.thermiteGrenadeFullHarness");
    private static final boolean SHARED=Boolean.getBoolean("destiny2mod.solarGrenadeDiagnosticShared");
    private static final boolean OBSERVER=System.getProperty("destiny2mod.thermiteGrenadeFullRole","caster").equals("observer");
    private static final boolean SUITE=Boolean.getBoolean("destiny2mod.thermiteGrenadeSuite");
    private static final String[] CASES=SUITE?new String[]{"tp","steps","cancel","death"}:
            System.getProperty("destiny2mod.solarGrenadeDiagnosticCase","fp").equals("presentationchecks")?new String[]{"near","steps","cancel"}:
            System.getProperty("destiny2mod.solarGrenadeDiagnosticCase","fp").equals("projectionchecks")?new String[]{"steps","cancel"}:
            System.getProperty("destiny2mod.solarGrenadeDiagnosticCase","fp").equals("repeat")?new String[]{"castlayers","near"}:
            new String[]{System.getProperty("destiny2mod.solarGrenadeDiagnosticCase","fp")};
    private static int scenario;private static String CASE=CASES[0];
    private static final Set<String> CAPTURED=new HashSet<>();
    private static final Set<Integer> CLIENT_PROJECTILES=new HashSet<>();
    private static final ArrayDeque<String> CAPTURES=new ArrayDeque<>();
    private static long ready=-1,lastTick=-1,start=-1,requested=-1,lastFrame=-1,quiet=-1,lastCollectorSerial=-1;
    private static boolean configured,done,seenRelease,seenField,seenTracked,remoteReady,observerConfigured,observerReadySent,localComplete,barrierAcknowledged;
    private static boolean combatCheckSent,combatAcknowledged;
    private static NativeSolarGrenadeOwner.Identity identity;
    private static long fieldTick=-1,cpuBirths,rasterFrames,gpuBirths;
    private static int maxWaves,maxTrailWaves,maxProjectionBirths,maxProjectionDraws;
    private static long interruption=-1;private static int cancelChoice=-1;private static boolean acknowledged,respawnSent;
    private static double highestWave,furthestWave;
    private static Path output;
    @SubscribeEvent public static void joined(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if(ENABLED&&event.getLevel().isClientSide()&&event.getEntity() instanceof com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity)
            CLIENT_PROJECTILES.add(event.getEntity().getId());
    }
    @SubscribeEvent public static void chat(ClientChatReceivedEvent.System event) {
        if(!ENABLED)return;String message=event.getMessage().getString();
        if(message.startsWith("[SolarFullFixture] READY "+fixtureCase()+" "))ready=Minecraft.getInstance().level.getGameTime();
        if(message.startsWith("[SolarFullFixture] OBSERVER_READY "))remoteReady=true;
        if(message.startsWith("[SolarFullFixture] OBSERVER_CONFIGURED ")){observerConfigured=true;ready=Minecraft.getInstance().level.getGameTime();}
        if(identity!=null&&message.startsWith("[SolarFullFixture] CASE_ACK "+identity.cast()+" "+CASE))barrierAcknowledged=true;
        if(identity!=null&&message.startsWith("[SolarFullFixture] THERMITE_HITS "+identity.cast()+" PASS")){combatAcknowledged=true;journal("actual_server_center_side_endpoint_hits_checked");}
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        if(!ENABLED||done)return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;
        //hideGui also hides the real first-person hand. Keep it until the
        //actual throw/recovery finishes; only then clean the field capture.
        //No options file is explicitly saved by this diagnostic.
        mc.options.hideGui=seenField&&requested>=0&&mc.level.getGameTime()-requested>=24;
        long now=mc.level.getGameTime();if(now==lastTick)return;lastTick=now;if(start<0)start=now;
        if(output==null){output=mc.gameDirectory.toPath().resolve("thermite-development-diagnostic").resolve(System.getProperty("destiny2mod.solarGrenadeDiagnosticLabel","run1"));if(SUITE)output=output.resolve(CASE);}
        if(now-start>1800)fail("development cast timeout");
        if(SHARED&&!OBSERVER) {
            var server=mc.getSingleplayerServer();if(server==null)fail("actual integrated server absent");server.setUsesAuthentication(false);
            if(!server.isPublished()&&!server.publishServer(net.minecraft.world.level.GameType.SURVIVAL,false,25596))fail("actual diagnostic LAN publication failed");
        }
        if(!configured){configured=true;System.setProperty("destiny2mod.thermiteGrenadeLayerCase",CASE);mc.setScreen(null);mc.options.setCameraType(!OBSERVER&&CASE.equals("tp")?CameraType.THIRD_PERSON_BACK:CameraType.FIRST_PERSON);mc.player.connection.sendCommand("d2solarfull "+(OBSERVER?"observer":fixtureCase()));journal("fixture_requested");return;}
        if(OBSERVER&&observerConfigured&&!observerReadySent&&now-ready>=40){observerReadySent=true;mc.setScreen(null);mc.player.connection.sendCommand("d2solarfull observer_ready");}
        if(localComplete) {
            if(CAPTURES.isEmpty()&&(!SHARED||barrierAcknowledged)){
                journal(SHARED?"SHARED_DEVELOPMENT_DIAGNOSTIC_CAPTURED_REVIEW_PNG":"DEVELOPMENT_FLOW_CAPTURED_REVIEW_PNG");
                if(scenario+1<CASES.length)nextCase(now);else done=true;
            }
            return;
        }
        if(ready<0||now-ready<40)return;
        if(requested<0){
            if(!com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled())fail("actual PlayerAnimator runtime absent");
            if(SHARED&&!OBSERVER&&!remoteReady)return;
            if(!OBSERVER)NetworkHandler.sendToServer(new AbilityRequestPacket(1));requested=now;journal(OBSERVER?"waiting_actual_remote_cast":"actual_C2S_cast_requested");return;
        }
        var casts=NativeThermiteGrenadePresentation.diagnosticCasts();
        var cast=casts.stream().filter(c->OBSERVER?c.id.owner()!=mc.player.getId():c.id.owner()==mc.player.getId()).findFirst().orElse(null);
        if(cast!=null) {
            if(cast.batch.collect(0).stream().anyMatch(p->p.source().tag().startsWith("80C321")))fail("basic MC throw enabled the unprovided alternate hand branch");
            maxProjectionBirths=Math.max(maxProjectionBirths,cast.projectionBirths);maxProjectionDraws=Math.max(maxProjectionDraws,cast.projectionDraws);
            if(identity==null){identity=cast.id;journal("actual_cast_received");}
            if(!cast.id.equals(identity))fail("cast identity changed");
            if(cast.release!=null){seenRelease=true;var entity=mc.level.getEntity(cast.release.projectileId());seenTracked|=entity instanceof com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity||CLIENT_PROJECTILES.contains(cast.release.projectileId());}
            if(cast.field!=null){if(!seenField&&nearView())mc.player.setXRot(24);
                if(!seenField)com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[ThermiteDiagnostic] actual field={} direction={}",cast.field.position(),cast.field.direction());
                seenField=true;fieldTick=cast.field.serverTick();}
            if(cast.field!=null)for(var phase:cast.phases)if(phase.wavePoint!=null){
                highestWave=Math.max(highestWave,phase.wavePoint.y-cast.field.position().y);
                furthestWave=Math.max(furthestWave,phase.wavePoint.subtract(cast.field.position()).dot(cast.field.direction()));
            }
            maxWaves=Math.max(maxWaves,(int)cast.phases.stream().filter(p->p.scope==3).count());
            maxTrailWaves=Math.max(maxTrailWaves,cast.waveModelsSubmitted.size());
            if(!seenField&&now-requested<14)capture("cast_"+(now-requested));
            if(seenRelease&&!seenField)capture("tracked_flight");
            if(seenField&&CASE.equals("impactlayers")&&now-fieldTick<=12)capture("impact_tick_"+(now-fieldTick));
            if(seenField&&CASE.startsWith("eruptionlayers")&&cast.batch.collect(0).stream().anyMatch(p->p.source().tag().equals("80C394A9")&&(p.effect().flagsAC&1)!=0))capture("eruption_tick_"+(now-fieldTick));
            if(seenField)for(int age:new int[]{0,4,12,24,40,64,88,110,128,150,180,220})if(now-fieldTick>=age)capture("field_"+age);
            if(interrupt()&&seenField&&now-fieldTick>=25&&interruption<0) {
                interruption=now;
                if(CASE.equals("death"))mc.player.connection.sendCommand("d2solarfull diagnostic_death");
                else {
                    var rows=com.atlanticpho.destiny2mod.ability.NativeGrenadeAnimations.options(com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN,com.atlanticpho.destiny2mod.ability.GuardianElement.SOLAR);
                    for(int index=0;index<rows.size();index++)if(rows.get(index).inventoryHash()!=3969294337L){cancelChoice=index;break;}
                    if(cancelChoice<0)fail("actual alternative grenade absent");
                    NetworkHandler.sendToServer(new com.atlanticpho.destiny2mod.network.SkillSelectionPacket(GuardianSkillClient.elementalLoadout,4,cancelChoice));
                }
                journal("actual_interruption_requested");
            }
        }
        if(interruption>=0) {
            if(CASE.equals("cancel")){var loadout=com.atlanticpho.destiny2mod.client.GuardianSkillClient.loadout;acknowledged|=loadout!=null&&loadout.grenade()==cancelChoice;}
            else if(!mc.player.isAlive()) {
                acknowledged=true;
                if(!respawnSent){respawnSent=true;mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundClientCommandPacket(net.minecraft.network.protocol.game.ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));}
            }
            if(now-interruption>10&&(!acknowledged||cast!=null))fail("actual interruption was not acknowledged and retired within10 ticks");
        }
        if(identity!=null&&cast==null) {
            if(quiet<0){quiet=now;capture("retired");journal("cast_retired");
                String reason=NativeThermiteGrenadePresentation.diagnosticRetirement(identity);
                if(!interrupt()&&!"source_tail_retired".equals(reason))fail("natural case retired through "+reason);
                if(interrupt()&&!"terminal_packet".equals(reason)&&!"owner_invalid".equals(reason))fail("interrupted case retired through "+reason);}
            if(now-quiet>=20&&CAPTURES.isEmpty()) {
                capture("quiet20");
                if(!seenRelease||!seenTracked||!seenField||cpuBirths==0||rasterFrames==0||!interrupt()&&maxWaves!=4||interrupt()&&!acknowledged)fail("actual stage/particle/four-wave evidence incomplete");
                if(CASE.equals("steps")&&highestWave<1.5)fail("actual wave did not climb the fixture terrain");
                if(CASE.equals("steps")&&furthestWave<3)fail("wave height changed without actual forward travel");
                if(CASE.equals("tp")&&furthestWave>.6)fail("actual wave crossed the wall collider");
                if(!interrupt()&&maxTrailWaves!=4)fail("one or more source-model Works never submitted raster geometry (submission does not prove the ground shape)");
                if(!interrupt()&&!CASE.equals("tp")&&(maxProjectionBirths!=48||maxProjectionDraws==0))fail("selected spatial projection events were not fully routed and submitted");
                if(CASE.equals("near")&&!OBSERVER&&!combatAcknowledged){if(!combatCheckSent){combatCheckSent=true;mc.player.connection.sendCommand("d2solarfull diagnostic_thermite_hits "+identity.cast());}return;}
                localComplete=true;
                if(SHARED)mc.player.connection.sendCommand("d2solarfull done "+identity.cast()+" "+CASE);
                journal("actual_flow_complete_waiting_final_images_and_barrier");
            }
        }
    }
    private static boolean interrupt(){return CASE.equals("cancel")||CASE.equals("death");}
    private static boolean nearView(){return CASE.equals("near")||CASE.equals("castlayers")||CASE.equals("impactlayers")||CASE.equals("eruptionlayers");}
    private static String fixtureCase(){return CASE.equals("tp")?"tp":CASE.equals("steps")?"steps":nearView()?"near":"fp";}
    private static void nextCase(long now) {
        scenario++;CASE=CASES[scenario];CAPTURED.clear();CAPTURES.clear();CLIENT_PROJECTILES.clear();identity=null;output=null;
        NativeSolarMcRenderer.resetDiagnosticLayers();
        ready=requested=lastFrame=quiet=lastCollectorSerial=interruption=-1;start=now;
        configured=seenRelease=seenField=seenTracked=localComplete=barrierAcknowledged=acknowledged=respawnSent=false;
        combatCheckSent=combatAcknowledged=false;
        fieldTick=-1;cpuBirths=rasterFrames=gpuBirths=0;maxWaves=maxTrailWaves=maxProjectionBirths=maxProjectionDraws=0;cancelChoice=-1;highestWave=furthestWave=0;
    }
    private static void capture(String label){if(CAPTURED.add(label))CAPTURES.add(label);}
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event) {
        if(!ENABLED||output==null)return;
        //A close throw can live for fewer ticks than a stalled screenshot.
        //Observe the real entity on render frames too; no packet substitutes
        //for an actual client projectile in this assertion.
        var mc=Minecraft.getInstance();
        if(mc.level!=null)for(var cast:NativeThermiteGrenadePresentation.diagnosticCasts())
            if(cast.release!=null&&(identity==null||identity.equals(cast.id)))
                seenTracked|=mc.level.getEntity(cast.release.projectileId()) instanceof com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
        if(done&&CAPTURES.isEmpty()){Minecraft.getInstance().stop();return;}
        //Birth dispatches can occupy only one render frame between MC ticks.
        //Read every actual collector receipt once, including capture-free frames.
        for(var r:NativeSolarMcRenderer.particleReceipts())if(identity!=null&&r.cast().equals(identity)&&r.frameSerial()!=lastCollectorSerial) {
            lastCollectorSerial=r.frameSerial();cpuBirths+=r.cpuBirths();gpuBirths+=r.gpuBirthDispatches();if(r.rasterDraws()>0)rasterFrames++;
        }
        var receipt=NativeSolarFrameReceipt.latest();if(receipt==null||receipt.serial()==lastFrame||CAPTURES.isEmpty())return;
        lastFrame=receipt.serial();String name=CAPTURES.removeFirst()+"_frame_"+lastFrame;
        try{Files.createDirectories(output);try(var image=Screenshot.takeScreenshot(Minecraft.getInstance().getMainRenderTarget())){image.writeToFile(output.resolve(name+".png"));}}
        catch(Exception error){throw new IllegalStateException("Thermite frame capture failed",error);}
        journal("actual_frame_png:"+name);
        if(done&&CAPTURES.isEmpty())Minecraft.getInstance().stop();
    }
    private static void journal(String label) {
        var row=new JsonObject();row.addProperty("event",label);row.addProperty("game_tick",Minecraft.getInstance().level.getGameTime());
        row.addProperty("development_diagnostic",true);row.addProperty("visual_acceptance_passed",false);
        row.addProperty("cast",String.valueOf(identity));row.addProperty("release",seenRelease);row.addProperty("tracked",seenTracked);row.addProperty("field",seenField);
        row.addProperty("wave_children",maxWaves);row.addProperty("cpu_births_observed",cpuBirths);row.addProperty("raster_frames_observed",rasterFrames);
        row.addProperty("source_wave_models_submitted",maxTrailWaves);
        row.addProperty("source_projection_births",maxProjectionBirths);row.addProperty("source_projection_draws",maxProjectionDraws);
        row.addProperty("gpu_birth_dispatches_observed",gpuBirths);
        row.addProperty("observer",OBSERVER);row.addProperty("barrier_acknowledged",barrierAcknowledged);
        row.addProperty("retirement_reason",identity==null?null:NativeThermiteGrenadePresentation.diagnosticRetirement(identity));
        row.addProperty("field_server_tick",fieldTick);row.addProperty("actual_field_age_ticks",fieldTick<0?-1:Minecraft.getInstance().level.getGameTime()-fieldTick);
        row.addProperty("scenario",CASE);row.addProperty("interruption_acknowledged",acknowledged);row.addProperty("max_wave_height_gain",highestWave);
        row.addProperty("max_wave_forward_distance",furthestWave);row.addProperty("runtime_diagnostic_override",NativeThermiteSourceAssetPins.developmentEnabled());
        try{Files.createDirectories(output);Files.writeString(output.resolve("timeline.jsonl"),row+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}
        catch(Exception error){throw new IllegalStateException(error);}
    }
    private static void fail(String reason){journal("FAIL:"+reason);throw new IllegalStateException(reason);}
    private NativeThermiteFullClientHarness(){}
}
