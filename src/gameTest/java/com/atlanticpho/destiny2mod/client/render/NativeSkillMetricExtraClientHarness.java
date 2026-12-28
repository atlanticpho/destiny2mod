package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.client.*;
import net.minecraft.client.Screenshot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Two actual paid casts exercise the shield and Silence source renderers. Every
 * PNG is captured in the frame of its actual drawProbe receipt. An observer
 * camera changes only diagnostics, never the owner/carrier/source geometry. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeSkillMetricExtraClientHarness {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.nativeSkillMetricExtraHarness");
    private static final String[] CASES=cases();
    private static String[] cases(){
        if(!ENABLED)return new String[]{"shield"};
        String selected=System.getProperty("destiny2mod.solarGrenadeDiagnosticCase","suite");
        if(selected.equals("hammer"))throw new IllegalArgumentException("The legacy Hammer of Sol metric probe used a held effect as a projectile. Use -PhammerOfSolDiagnostic -PsolarDiagnosticCase=side for the complete own-source paid diagnostic.");
        return selected.equals("suite")?new String[]{"shield","silence"}:new String[]{selected};
    }
    private static int index;private static String scenario=CASES[0];private static long hash=hash(scenario);
    private static Path output;private static long begin=-1,ready=-1,request=-1,cast=-1,start=-1,quiet=-1,lastTick=-1,lastDrawTick=-1,lastShot=-1,frame;
    private static int chargeSpent,meleeCooldown,stableFrames,images;private static boolean configured,installed,cleanupSent,cleanup,checkSent,checkAck,actionCaptured,done;
    private static ArmorStand observer;
    private static final Map<Integer,Long> BIRTHS=new TreeMap<>();private static final Set<Integer> OBSERVED=new TreeSet<>();
    private static final Set<String> PATHS=new TreeSet<>(),PICTURED=new TreeSet<>();private static final List<JsonObject> FRAME_DRAWS=new ArrayList<>();
    private static Consumer<NativeShieldThrowEffect.Draw> previousShield;private static Consumer<NativeShieldThrowTrailEffect.Draw> previousRibbon;
    private static Consumer<NativeSilenceSquallEffect.Draw> previousSilence;
    private static long hash(String s){return switch(s){case "shield"->4220332374L;case "silence"->2625980631L;default->throw new IllegalArgumentException("Unknown metric diagnostic case "+s);};}
    @SubscribeEvent public static void chat(ClientChatReceivedEvent.System event){if(!ENABLED||done)return;String text=event.getMessage().getString();var mc=Minecraft.getInstance();
        if(text.equals("[MetricExtraFixture] READY "+scenario))ready=mc.level.getGameTime();
        if(text.startsWith("[MetricExtraFixture] PAID ")){var a=text.split(" ");cast=Long.parseLong(a[2]);start=Long.parseLong(a[3]);chargeSpent=Integer.parseInt(a[4]);meleeCooldown=Integer.parseInt(a[5]);journal("actual_paid_normal_action",null);}
        if(text.startsWith("[MetricExtraFixture] PROJECTILE ")){var a=text.split(" ");if(Long.parseLong(a[4])!=hash||Long.parseLong(a[5])!=cast)fail("foreign actual server carrier");BIRTHS.put(Integer.parseInt(a[2]),Long.parseLong(a[3]));journal("actual_server_same_cast_projectile",null);}
        if(text.startsWith("[MetricExtraFixture] CLEANUP ")){if(Long.parseLong(text.split(" ")[2])!=cast)fail("foreign cleanup");cleanup=true;quiet=mc.level.getGameTime();journal("normal_owner_cancel_after_real_carrier_retirement",null);}
        if(text.equals("[MetricExtraFixture] CHECK "+cast+" PASS"))checkAck=true;
    }
    private static void install(){if(installed)return;installed=true;
        previousShield=NativeShieldThrowEffect.drawProbe;NativeShieldThrowEffect.drawProbe=d->{if(previousShield!=null)previousShield.accept(d);var row=draw("shield_source",d.entityId(),d.material());if(row!=null){row.addProperty("actual_mc_half_size",d.size());row.addProperty("source_half_size_from_actual_mc_upload",NativeSkillMetric.sourceUnits(d.size()));row.addProperty("actual_alpha",d.alpha());}};
        previousRibbon=NativeShieldThrowTrailEffect.drawProbe;NativeShieldThrowTrailEffect.drawProbe=d->{if(previousRibbon!=null)previousRibbon.accept(d);var row=draw("shield_ribbon",d.entityId(),d.material());if(row!=null){row.addProperty("source_half_width",.449999988f);row.addProperty("mc_half_width",NativeSkillMetric.blocks(.449999988f));row.addProperty("actual_segments",d.segments());row.addProperty("actual_depth_texture",d.depthTexture());}};
        previousSilence=NativeSilenceSquallEffect.drawProbe;NativeSilenceSquallEffect.drawProbe=d->{if(previousSilence!=null)previousSilence.accept(d);var row=draw(d.particle().equals("80C31E9E")?"silence_smoke":"silence_radial",d.entityId(),d.material());if(row!=null){row.addProperty("actual_source_age_seconds",d.ageSeconds());row.addProperty("source_half_size",d.halfSize());row.addProperty("mc_half_size",NativeSkillMetric.blocks(d.halfSize()));row.addProperty("source_opacity",d.opacity());row.addProperty("actual_depth_texture",d.depthTexture());}};
    }
    private static JsonObject draw(String path,int entityId,String material){if(!ENABLED||done||cast<=0||cleanup)return null;var mc=Minecraft.getInstance();
        if(!(mc.level.getEntity(entityId)instanceof GuardianSkillProjectileEntity g)||g.inventoryHash()!=hash||g.getOwner()!=mc.player||g.birthGameTime()<start)return null;
        if(!BIRTHS.containsKey(entityId)||BIRTHS.get(entityId)!=g.birthGameTime())return null;
        if(scenario.equals("shield")&&!path.startsWith("shield")||scenario.equals("silence")&&!path.startsWith("silence"))return null;
        var row=new JsonObject();row.addProperty("path",path);row.addProperty("material",material);row.addProperty("actual_frame",frame);row.addProperty("entity",entityId);row.addProperty("server_birth",g.birthGameTime());
        row.addProperty("actual_client_entity_age",g.tickCount);row.addProperty("actual_birth_age_ticks",mc.level.getGameTime()-g.birthGameTime());row.addProperty("actual_position",g.getPosition(mc.getTimer().getGameTimeDeltaPartialTick(false)).toString());
        row.addProperty("actual_camera",mc.gameRenderer.getMainCamera().getPosition().toString());row.addProperty("actual_camera_yaw",mc.gameRenderer.getMainCamera().getYRot());row.addProperty("actual_camera_pitch",mc.gameRenderer.getMainCamera().getXRot());
        row.addProperty("actual_source_units_per_block",NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);PATHS.add(path);OBSERVED.add(entityId);FRAME_DRAWS.add(row);lastDrawTick=mc.level.getGameTime();return row;
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){if(!ENABLED||done)return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;
        long now=mc.level.getGameTime();if(now==lastTick)return;lastTick=now;if(begin<0)begin=now;if(now-begin>900)fail("watchdog");
        if(output==null)output=mc.gameDirectory.toPath().resolve("native-skill-metric-extra-development-diagnostic").resolve(System.getProperty("destiny2mod.solarGrenadeDiagnosticLabel","run1")).resolve(scenario);
        install();if(!configured){configured=true;mc.setScreen(null);mc.options.hideGui=true;mc.player.connection.sendCommand("d2metricextra "+scenario);return;}
        if(ready<0)return;
        if(observer==null){double x=scenario.equals("silence")?-20:-6;observer=new ArmorStand(mc.level,x,80,6);observer.setYRot(-90);observer.yRotO=-90;observer.setYHeadRot(-90);observer.yHeadRotO=-90;observer.setXRot(0);observer.xRotO=0;observer.setOldPosAndRot();}
        mc.setCameraEntity(observer);mc.options.setCameraType(CameraType.FIRST_PERSON);
        if(request<0&&now-ready>=40&&stableFrames>=2){mc.player.setYRot(0);mc.player.setXRot(-3);mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot(0,-3,mc.player.onGround()));NetworkHandler.sendToServer(new AbilityRequestPacket(scenario.equals("shield")?2:3));request=now;journal("actual_normal_paid_C2S_requested",null);return;}
        if(cast<=0)return;
        boolean absent=!BIRTHS.isEmpty()&&OBSERVED.containsAll(BIRTHS.keySet())&&BIRTHS.keySet().stream().noneMatch(id->mc.level.getEntity(id)instanceof GuardianSkillProjectileEntity);
        if(!cleanupSent&&now-start>=140&&absent){requirePaths();cleanupSent=true;mc.player.connection.sendCommand("d2metricextra finish");journal("actual_carriers_absent_before_cleanup_requested",null);}
        if(cleanup&&quiet>=0&&now-quiet>=20&&lastDrawTick<=quiet){if(!quietSources())fail("independent source renderer leaked through quiet20");requirePaths();
            if(!checkSent){checkSent=true;mc.player.connection.sendCommand("d2metricextra check");return;}if(!checkAck)return;
            capture("quiet20");journal("DEVELOPMENT_FLOW_CAPTURED_REVIEW_PNG",null);
            if(index+1<CASES.length)next(now);else{done=true;restore();mc.stop();}
        }
    }
    private static void requirePaths(){var expected=scenario.equals("shield")?Set.of("shield_source","shield_ribbon"):Set.of("silence_smoke","silence_radial");if(!PATHS.containsAll(expected)||!PICTURED.containsAll(expected))fail("actual same-frame source draw/PNG missing "+expected+" vs "+PATHS+" / "+PICTURED);}
    private static boolean quietSources(){return switch(scenario){case "shield"->NativeShieldThrowEffect.snapshot().get("active_projectiles")==0&&NativeShieldThrowTrailEffect.snapshot().get("history_points")==0;case "silence"->NativeSilenceSquallEffect.snapshot().get("active_projectiles")==0;default->throw new IllegalStateException("Unadmitted metric diagnostic "+scenario);};}
    @SubscribeEvent public static void pre(RenderFrameEvent.Pre event){if(!ENABLED||done)return;frame++;FRAME_DRAWS.clear();}
    @SubscribeEvent public static void post(RenderFrameEvent.Post event){if(!ENABLED||done||output==null)return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;
        if(ready>=0&&mc.getCameraEntity()==observer&&mc.options.getCameraType().isFirstPerson())stableFrames++;
        if(cast>0&&!actionCaptured){actionCaptured=true;capture("actual_action");}
        if(FRAME_DRAWS.isEmpty())return;
        boolean first=FRAME_DRAWS.stream().anyMatch(r->!PICTURED.contains(r.get("path").getAsString()));
        if(first||images<5&&mc.level.getGameTime()-lastShot>=6){String name=capture("actual_source_draw");images++;lastShot=mc.level.getGameTime();
            var rows=new JsonArray();for(var row:FRAME_DRAWS){row.addProperty("actual_frame_png",name);rows.add(row);PICTURED.add(row.get("path").getAsString());}journal("actual_same_frame_source_draw_and_png",rows);}
    }
    private static String capture(String label){var mc=Minecraft.getInstance();String name=label+"_actual_action_age_"+(start<0?-1:mc.level.getGameTime()-start)+"_frame_"+frame+".png";
        try{Files.createDirectories(output);try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(output.resolve(name));}}catch(Exception e){throw new IllegalStateException(e);}return name;}
    private static void journal(String event,JsonArray draws){if(output==null)return;var mc=Minecraft.getInstance();var row=new JsonObject();row.addProperty("event",event);row.addProperty("case",scenario);row.addProperty("inventory_hash",hash);row.addProperty("cast",cast);row.addProperty("cast_start",start);row.addProperty("game_tick",mc.level.getGameTime());row.addProperty("actual_action_age",start<0?-1:mc.level.getGameTime()-start);row.addProperty("actual_frame",frame);row.addProperty("actual_normal_super_charge_spent",chargeSpent);row.addProperty("actual_normal_melee_cooldown",meleeCooldown);row.addProperty("stable_observer_frames_before_request",stableFrames);row.addProperty("actual_camera",mc.gameRenderer.getMainCamera().getPosition().toString());row.addProperty("actual_camera_type",mc.options.getCameraType().name());
        var ids=new JsonArray();for(var id:BIRTHS.keySet())ids.add(id);row.add("actual_server_carrier_ids",ids);var paths=new JsonArray();PATHS.forEach(paths::add);row.add("actual_submitted_paths",paths);if(draws!=null)row.add("actual_same_frame_draws",draws);
        row.addProperty("cleanup",cleanup);row.addProperty("cleanup_reason","normal_owner_cancel_after_real_carrier_retirement");row.addProperty("quiet_start",quiet);row.addProperty("last_actual_draw_tick",lastDrawTick);row.addProperty("development_diagnostic",true);row.addProperty("visual_acceptance_passed",false);
        try{Files.createDirectories(output);Files.writeString(output.resolve("timeline.jsonl"),row+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}catch(Exception e){throw new IllegalStateException(e);}}
    private static void next(long now){index++;scenario=CASES[index];hash=hash(scenario);output=null;observer=null;begin=now;ready=request=cast=start=quiet=lastDrawTick=lastShot=-1;chargeSpent=meleeCooldown=stableFrames=images=0;configured=cleanupSent=cleanup=checkSent=checkAck=actionCaptured=false;BIRTHS.clear();OBSERVED.clear();PATHS.clear();PICTURED.clear();FRAME_DRAWS.clear();}
    private static void restore(){NativeShieldThrowEffect.drawProbe=previousShield;NativeShieldThrowTrailEffect.drawProbe=previousRibbon;NativeSilenceSquallEffect.drawProbe=previousSilence;}
    private static void fail(String reason){journal("FAIL:"+reason,null);done=true;restore();Minecraft.getInstance().stop();throw new IllegalStateException(reason);}
    private NativeSkillMetricExtraClientHarness(){}
}
