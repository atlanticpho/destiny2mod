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

/** Development evidence only. Normal selection, paid C2S request, actual
 * projectile/bounce/damage and final framebuffer; never user acceptance. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeSwarmFullClientHarness {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.swarmGrenadeFullHarness");
    private static final String[] CASES=switch(System.getProperty("destiny2mod.solarGrenadeDiagnosticCase","ground")){
        case "suite"->new String[]{"ground","cover","idle","acquire","cancel","death"};
        case "damagecheck"->new String[]{"ground","region","cover","live_cancel","live_death"};
        case "feedback"->new String[]{"ground","cover","idle","acquire","entity","moving","live_cancel","live_death"};
        case "targeting"->new String[]{"retarget","occluded","ground","cover","idle","acquire","entity","moving","live_cancel","live_death"};
        case "policy_views"->new String[]{"retarget","occluded","side"};
        case "live_interruptions"->new String[]{"live_cancel","live_death"};
        case "sidewarm"->new String[]{"ground","side"};
        case "views"->new String[]{"cover","air"};
        case "boundaries"->new String[]{"cover","cancel","death"};
        default->new String[]{System.getProperty("destiny2mod.solarGrenadeDiagnosticCase","ground")};};
    private static int scenario;private static String CASE=CASES[0];
    private static final Set<String> CAPTURED=new HashSet<>();private static final ArrayDeque<String> CAPTURES=new ArrayDeque<>();
    private static final Set<Integer> PROJECTILES=new HashSet<>();
    private static NativeSolarGrenadeOwner.Identity identity;private static Path output;
    private static long ready=-1,start=-1,request=-1,lastTick=-1,quiet=-1,interrupted=-1,lastSerial=-1,lastFrame=-1;
    private static long cpuBirths,gpuBirths,rasterFrames;private static int choice=-1;
    private static net.minecraft.world.phys.Vec3 interruptionPoint;private static boolean sideCamera;private static int sideFrames;
    private static final Set<Integer> INWARD_FRAMES=new HashSet<>();
    private static final Set<Integer> RETIRED_FLIGHTS=new HashSet<>();
    private static boolean droneBirth,droneUpdate,droneRaster;
    private static boolean configured,release,contact,tracked,bounced,prepared,burst,ack,checkSent,checkAck,complete,done,respawn,returnSent,returned;
    @SubscribeEvent public static void joined(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e){if(ENABLED&&e.getLevel().isClientSide()&&e.getEntity() instanceof GuardianSkillProjectileEntity)PROJECTILES.add(e.getEntity().getId());}
    @SubscribeEvent public static void chat(ClientChatReceivedEvent.System e){if(!ENABLED)return;String m=e.getMessage().getString();
        if(m.startsWith("Swarm damage/cover boundary differs"))fail("actual server damage fixture failed");
        if(m.startsWith("[SwarmFixture] READY "+CASE+" "))ready=Minecraft.getInstance().level.getGameTime();
        if(m.equals("[SwarmFixture] VIEW_READY")){returned=true;quiet=Minecraft.getInstance().level.getGameTime();journal("actual_respawn_view_returned_to_cast_arena");}
        if(identity!=null&&m.startsWith("[SwarmFixture] HITS "+identity.cast()+" PASS")){checkAck=true;journal("actual_server_damage_boundary_checked");}}
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){if(!ENABLED||done)return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;long now=mc.level.getGameTime();
        if(now==lastTick)return;lastTick=now;if(start<0)start=now;if(now-start>1200)fail("watchdog");
        if(output==null)output=mc.gameDirectory.toPath().resolve("swarm-development-diagnostic").resolve(System.getProperty("destiny2mod.solarGrenadeDiagnosticLabel","run1")).resolve(CASE);
        if(complete){if(CAPTURES.isEmpty()){journal("DEVELOPMENT_FLOW_CAPTURED_REVIEW_PNG");if(scenario+1<CASES.length)next(now);else done=true;}return;}
        if(!configured){configured=true;mc.setCameraEntity(mc.player);mc.options.hideGui=false;mc.setScreen(null);mc.options.setCameraType(CASE.equals("cover")?CameraType.THIRD_PERSON_BACK:CameraType.FIRST_PERSON);mc.player.connection.sendCommand("d2swarmfull "+CASE);return;}
        if(ready<0||now-ready<40)return;
        if(request<0){if(!com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled())fail("actual PlayerAnimator missing");mc.options.hideGui=false;aimBeforeRelease();NetworkHandler.sendToServer(new AbilityRequestPacket(1));request=now;journal("actual_paid_C2S_requested");return;}
        if(!release)aimBeforeRelease();
        var cast=NativeSwarmGrenadePresentation.diagnosticCasts().stream().filter(c->c.id.owner()==mc.player.getId()).findFirst().orElse(null);
        if(cast!=null){if(identity==null){identity=cast.id;journal("actual_cast_received");}if(!identity.equals(cast.id))fail("cast identity changed");
            if(cast.release!=null){release=true;if(CASE.equals("side")&&!sideCamera){sideCamera=true;
                var observer=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,-8.5,80.4,3.5);observer.setYRot(-90);observer.yRotO=-90;observer.setYHeadRot(-90);observer.yHeadRotO=-90;observer.setXRot(10);observer.xRotO=10;observer.setOldPosAndRot();
                mc.setCameraEntity(observer);mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.hideGui=true;
            }if(CASE.equals("air")&&cast.release.direction().y<.6)fail("actual paid air throw did not use the fixture's upward aim");var entity=mc.level.getEntity(cast.release.projectileId());tracked|=entity instanceof GuardianSkillProjectileEntity||PROJECTILES.contains(cast.release.projectileId());if(entity instanceof GuardianSkillProjectileEntity g)bounced|=g.grenadeBounceCount()>0;}
            if(cast.field!=null&&!contact){contact=true;journal("actual_contact");}
            if(cast.phases.stream().anyMatch(NativeSwarmGrenadePresentation.Phase::targetBolt)&&!prepared){prepared=true;journal("actual_drones_created");}
            if(cast.phases.stream().anyMatch(NativeSwarmGrenadePresentation.Phase::droneContact)&&!burst){burst=true;journal("actual_drone_collision");}
            if(now>=cast.accepted.deadline()||contact&&!interrupt()){
                if(CASE.equals("air")&&cast.release!=null){
                    var projectile=mc.level.getEntity(cast.release.projectileId());
                    var point=projectile!=null?projectile.position():cast.field!=null?cast.field.position():null;
                    if(point!=null){var d=point.subtract(mc.player.getEyePosition());mc.player.setXRot((float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance())));}
                }else if(policyView()&&cast.field!=null&&now-cast.field.serverTick()<30){
                    var central=cast.phases.stream().filter(p->p.targetBolt()&&p.scope==7&&p.bolt!=null).findFirst().orElse(null);
                    var drone=central==null?null:mc.level.getEntity(central.bolt.projectileId());
                    var point=drone==null?cast.field.position().add(0,2,0):drone.position();var d=point.subtract(mc.player.getEyePosition());
                    mc.player.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));mc.player.setXRot((float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance())));
                }else mc.player.setXRot(25);
            }
            if(now-request<=20)capture("cast_tick_"+(now-request));
            if(release&&!contact)capture("actual_flight");
            if(release){long age=now-cast.release.serverTick();for(int at:new int[]{0,2,4,8,14,20})if(age>=at)capture("flight_age_"+at);}
            if(contact){long age=now-cast.field.serverTick();for(int at:new int[]{0,4,8,10,12,16,24,40,60})if(age>=at)capture("contact_age_"+at);}
            if(interrupt()&&release&&interrupted<0&&(!CASE.startsWith("live_")||cast.field!=null&&now-cast.field.serverTick()>=25)&&now>=cast.accepted.deadline()&&!com.atlanticpho.destiny2mod.client.AbilityClient.arcBusy()){
                interrupted=now;var projectile=mc.level.getEntity(cast.release.projectileId());interruptionPoint=CASE.startsWith("live_")?cast.field.position():projectile==null?cast.release.position():projectile.position();if(CASE.endsWith("death"))mc.player.connection.sendCommand("d2swarmfull kill");
                else{var rows=com.atlanticpho.destiny2mod.ability.NativeGrenadeAnimations.options(com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN,com.atlanticpho.destiny2mod.ability.GuardianElement.SOLAR);for(int i=0;i<rows.size();i++)if(rows.get(i).inventoryHash()!=3199702642L){choice=i;break;}if(choice<0)fail("no real alternative grenade");NetworkHandler.sendToServer(new SkillSelectionPacket(GuardianSkillClient.elementalLoadout,4,choice));}journal("actual_interruption_requested");}
        }
        if(interrupted>=0&&interruptionPoint!=null&&mc.player.isAlive()&&(!CASE.endsWith("death")||returned)){
            var d=interruptionPoint.subtract(mc.player.getEyePosition());mc.player.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));mc.player.setXRot((float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance())));
        }
        if(interrupted>=0){if(CASE.endsWith("cancel")){var l=com.atlanticpho.destiny2mod.client.GuardianSkillClient.loadout;ack|=l!=null&&l.grenade()==choice;}
            else if(!mc.player.isAlive()){ack=true;if(!respawn){respawn=true;mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundClientCommandPacket(net.minecraft.network.protocol.game.ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));}}
            if(CASE.endsWith("death")&&ack&&mc.player.isAlive()&&!returnSent){returnSent=true;mc.player.connection.sendCommand("d2swarmfull view");}
            if(now-interrupted>12&&(!ack||cast!=null))fail("real interruption did not retire within12 ticks");}
        if(identity!=null&&cast==null){if(quiet<0){quiet=now;capture("retired");journal("actual_cast_retired");String why=NativeSwarmGrenadePresentation.diagnosticRetirement(identity);
                if(!interrupt()&&!"source_tail_retired".equals(why))fail("unexpected natural retirement "+why);}
            if(now-quiet>=20&&CAPTURES.isEmpty()&&(!CASE.endsWith("death")||returned)){
                if(!release||!tracked||cpuBirths==0||rasterFrames==0||!interrupt()&&(!contact||!prepared||!CASE.equals("idle")&&!burst)||interrupt()&&(!ack||burst))fail("actual complete-stage evidence missing");
                if(!interrupt()&&(!prepared||!droneBirth||!droneUpdate||!droneRaster))fail("actual drone source birth/update/raster missing");
                if(!checkSent){checkSent=true;mc.player.connection.sendCommand("d2swarmfull hits "+identity.cast());return;}if(!checkAck)return;capture("quiet20");complete=true;journal("actual_flow_complete");}}
    }
    private static boolean interrupt(){return CASE.endsWith("cancel")||CASE.endsWith("death");}
    private static boolean policyView(){return CASE.equals("retarget")||CASE.equals("occluded");}
    private static void aimBeforeRelease(){var mc=Minecraft.getInstance();float pitch=CASE.equals("air")?-65:CASE.equals("entity")?0:interrupt()&&!CASE.startsWith("live_")?-35:55;
        mc.player.setYRot(0);mc.player.setXRot(pitch);
        //Send ordinary player input before the paid request, so a stale
        //teleport/mouse rotation cannot silently turn an air case into floor.
        mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot(0,pitch,mc.player.onGround()));}
    private static void capture(String s){if(CAPTURED.add(s))CAPTURES.add(s);}
    @SubscribeEvent public static void frame(RenderFrameEvent.Post e){if(!ENABLED||output==null)return;var mc=Minecraft.getInstance();
        if(mc.level!=null)for(var c:NativeSwarmGrenadePresentation.diagnosticCasts()){
            if(c.release!=null){var entity=mc.level.getEntity(c.release.projectileId());tracked|=entity instanceof GuardianSkillProjectileEntity;if(entity instanceof GuardianSkillProjectileEntity g)bounced|=g.grenadeBounceCount()>0;}
            for(var phase:c.phases)if(phase.targetBolt()&&phase.boltEnd!=null){
                if(!phase.stopped||c.batch.collect(0).stream().anyMatch(p->c.batch.diagnosticScope(p.effect())==phase.scope))fail("A contacted drone retained its flight representation");
                if(RETIRED_FLIGHTS.add(phase.bolt.projectileId())){capture("flight_retired_id_"+phase.bolt.projectileId());journal("actual_child_flight_retired:"+phase.bolt.projectileId()+":terminal_age_ticks="+(mc.level.getGameTime()-phase.boltEnd.serverTick()));}
            }
        }
        if(mc.level!=null)for(var c:NativeSwarmGrenadePresentation.diagnosticCasts())if(c.phases.stream().anyMatch(p->p.scope>=3&&p.bolt!=null&&p.boltEnd==null&&mc.level.getEntity(p.bolt.projectileId())!=null))if(CAPTURED.add("live_drones"))CAPTURES.addFirst("live_drones");
        if(CASE.equals("side")&&mc.level!=null)for(var c:NativeSwarmGrenadePresentation.diagnosticCasts())if(c.field!=null){
            int bin=(int)Math.floor((mc.level.getGameTime()+mc.getTimer().getGameTimeDeltaPartialTick(false)-c.field.serverTick())*2);
            if(bin>=0&&bin<=30&&INWARD_FRAMES.add(bin))CAPTURES.addFirst("side_inward_bin_"+bin);break;
        }
        if(policyView()&&mc.level!=null)for(var c:NativeSwarmGrenadePresentation.diagnosticCasts())if(c.field!=null){
            int bin=(int)Math.floor((mc.level.getGameTime()+mc.getTimer().getGameTimeDeltaPartialTick(false)-c.field.serverTick())*2);
            if(bin>=0&&bin<=40&&INWARD_FRAMES.add(bin))CAPTURES.addFirst("policy_actual_age_bin_"+bin);break;
        }
        for(var r:NativeSolarMcRenderer.particleReceipts())if(identity!=null&&r.cast().equals(identity)&&r.frameSerial()!=lastSerial){lastSerial=r.frameSerial();cpuBirths+=r.cpuBirths();gpuBirths+=r.gpuBirthDispatches();if(r.rasterDraws()>0)rasterFrames++;
            droneBirth|=r.cpuTags().contains("80C3B0E8")||r.cpuTags().contains("80C3B0EB")||r.cpuTags().contains("80C3B0ED");
            droneUpdate|=droneBirth&&r.cpuUpdates()>0;droneRaster|=r.rasterTags().contains("80C3B0E7")||r.rasterTags().contains("80C3B0EA");}

        var receipt=NativeSolarFrameReceipt.latest();if(receipt!=null&&receipt.serial()!=lastFrame&&!CAPTURES.isEmpty()){lastFrame=receipt.serial();String name=CAPTURES.removeFirst()+"_frame_"+lastFrame;
            try{Files.createDirectories(output);try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(output.resolve(name+".png"));}journal("actual_frame_png:"+name);}catch(Exception x){throw new IllegalStateException(x);}}
        if(done&&CAPTURES.isEmpty())mc.stop();}
    private static void next(long now){scenario++;CASE=CASES[scenario];output=null;identity=null;ready=request=quiet=interrupted=lastSerial=-1;start=now;cpuBirths=gpuBirths=rasterFrames=0;choice=-1;
        interruptionPoint=null;sideCamera=false;sideFrames=0;droneBirth=droneUpdate=droneRaster=false;INWARD_FRAMES.clear();RETIRED_FLIGHTS.clear();configured=release=contact=tracked=bounced=prepared=burst=ack=checkSent=checkAck=complete=respawn=returnSent=returned=false;CAPTURED.clear();}
    private static void journal(String event){if(output==null)return;var mc=Minecraft.getInstance();var row=new JsonObject();row.addProperty("event",event);row.addProperty("game_tick",mc.level.getGameTime());row.addProperty("cast",String.valueOf(identity));row.addProperty("scenario",CASE);
        row.addProperty("release",release);row.addProperty("tracked",tracked);row.addProperty("bounced",bounced);row.addProperty("contact",contact);row.addProperty("prepared",prepared);row.addProperty("burst",burst);row.addProperty("interruption_acknowledged",ack);row.addProperty("respawn_view_returned",returned);row.addProperty("viewer_position",mc.player==null?null:mc.player.position().toString());
        row.addProperty("actual_interruption_point",interruptionPoint==null?null:interruptionPoint.toString());row.addProperty("actual_camera_yaw",mc.gameRenderer.getMainCamera().getYRot());row.addProperty("actual_camera_pitch",mc.gameRenderer.getMainCamera().getXRot());row.addProperty("actual_camera_position",mc.gameRenderer.getMainCamera().getPosition().toString());row.addProperty("cpu_births",cpuBirths);row.addProperty("gpu_birth_dispatches",gpuBirths);row.addProperty("raster_frames",rasterFrames);row.addProperty("development_diagnostic",true);row.addProperty("visual_acceptance_passed",false);
        var c=NativeSwarmGrenadePresentation.diagnosticCasts().stream().filter(x->x.id.equals(identity)).findFirst().orElse(null);row.addProperty("actual_contact_age_ticks",c==null||c.field==null?-1:mc.level.getGameTime()-c.field.serverTick());row.addProperty("retirement_reason",identity==null?null:NativeSwarmGrenadePresentation.diagnosticRetirement(identity));
        row.addProperty("drone_source_birth",droneBirth);row.addProperty("drone_source_update",droneUpdate);row.addProperty("drone_source_raster",droneRaster);
        if(c!=null){row.addProperty("actual_drone_count",c.phases.stream().filter(NativeSwarmGrenadePresentation.Phase::targetBolt).count());row.addProperty("actual_response_source_age",c.field==null?-1:c.simulationTime-c.field.serverTick()/20.0);row.addProperty("actual_flight_age_ticks",c.release==null?-1:mc.level.getGameTime()-c.release.serverTick());row.addProperty("field_server_tick",c.field==null?-1:c.field.serverTick());row.addProperty("actual_action_age_ticks",mc.level.getGameTime()-c.accepted.serverTick());row.addProperty("player_animator_installed",com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled());}
        try{Files.createDirectories(output);Files.writeString(output.resolve("timeline.jsonl"),row+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}catch(Exception x){throw new IllegalStateException(x);}}
    private static void fail(String why){journal("FAIL:"+why);done=true;Minecraft.getInstance().stop();throw new IllegalStateException(why);}
    private NativeSwarmFullClientHarness(){}
}
