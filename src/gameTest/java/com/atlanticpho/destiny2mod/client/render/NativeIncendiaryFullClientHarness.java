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
public final class NativeIncendiaryFullClientHarness {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.incendiaryGrenadeFullHarness");
    private static final String[] CASES=switch(System.getProperty("destiny2mod.solarGrenadeDiagnosticCase","ground")){
        case "suite"->new String[]{"ground","cover","air","cancel","death"};
        case "sparkviews"->new String[]{"ground","side"};
        case "scale"->new String[]{"ground","side","cover"};
        case "views"->new String[]{"cover","air"};
        case "boundaries"->new String[]{"cover","cancel","death"};
        default->new String[]{System.getProperty("destiny2mod.solarGrenadeDiagnosticCase","ground")};};
    private static int scenario;private static String CASE=CASES[0];
    private static final Set<String> CAPTURED=new HashSet<>();private static final ArrayDeque<String> CAPTURES=new ArrayDeque<>();
    private static final Set<Integer> PROJECTILES=new HashSet<>();
    private static NativeSolarGrenadeOwner.Identity identity;private static Path output;
    private static long ready=-1,start=-1,request=-1,lastTick=-1,quiet=-1,interrupted=-1,lastSerial=-1,lastFrame=-1;
    private static long cpuBirths,gpuBirths,rasterFrames;private static int choice=-1;
    private static boolean sideCamera;private static final Set<Integer> SPARK_FRAMES=new HashSet<>();
    private static boolean configured,release,contact,tracked,bounced,prepared,burst,ack,checkSent,checkAck,complete,done,respawn,returnSent,returned;
    @SubscribeEvent public static void joined(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e){if(ENABLED&&e.getLevel().isClientSide()&&e.getEntity() instanceof GuardianSkillProjectileEntity)PROJECTILES.add(e.getEntity().getId());}
    @SubscribeEvent public static void chat(ClientChatReceivedEvent.System e){if(!ENABLED)return;String m=e.getMessage().getString();
        if(m.startsWith("Incendiary damage/cover boundary differs"))fail("actual server damage fixture failed");
        if(m.startsWith("[IncendiaryFixture] READY "+CASE+" "))ready=Minecraft.getInstance().level.getGameTime();
        if(m.equals("[IncendiaryFixture] VIEW_READY")){returned=true;quiet=Minecraft.getInstance().level.getGameTime();journal("actual_respawn_view_returned_to_cast_arena");}
        if(identity!=null&&m.startsWith("[IncendiaryFixture] HITS "+identity.cast()+" PASS")){checkAck=true;journal("actual_server_damage_boundary_checked");}}
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){if(!ENABLED||done)return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;long now=mc.level.getGameTime();
        if(now==lastTick)return;lastTick=now;if(start<0)start=now;if(now-start>1200)fail("watchdog");
        if(output==null)output=mc.gameDirectory.toPath().resolve("incendiary-development-diagnostic").resolve(System.getProperty("destiny2mod.solarGrenadeDiagnosticLabel","run1")).resolve(CASE);
        if(complete){if(CAPTURES.isEmpty()){journal("DEVELOPMENT_FLOW_CAPTURED_REVIEW_PNG");if(scenario+1<CASES.length)next(now);else done=true;}return;}
        if(!configured){configured=true;mc.setCameraEntity(mc.player);mc.options.hideGui=false;mc.setScreen(null);mc.options.setCameraType(CASE.equals("cover")?CameraType.THIRD_PERSON_BACK:CameraType.FIRST_PERSON);mc.player.connection.sendCommand("d2incendiaryfull "+CASE);return;}
        if(ready<0||now-ready<40)return;
        if(request<0){if(!com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled())fail("actual PlayerAnimator missing");mc.options.hideGui=false;aimBeforeRelease();NetworkHandler.sendToServer(new AbilityRequestPacket(1));request=now;journal("actual_paid_C2S_requested");return;}
        if(!release)aimBeforeRelease();
        var cast=NativeIncendiaryGrenadePresentation.diagnosticCasts().stream().filter(c->c.id.owner()==mc.player.getId()).findFirst().orElse(null);
        if(cast!=null){if(identity==null){identity=cast.id;journal("actual_cast_received");}if(!identity.equals(cast.id))fail("cast identity changed");
            if(cast.release!=null){release=true;if(CASE.equals("air")&&cast.release.direction().y<.6)fail("actual paid air throw did not use the fixture's upward aim");var entity=mc.level.getEntity(cast.release.projectileId());tracked|=entity instanceof GuardianSkillProjectileEntity||PROJECTILES.contains(cast.release.projectileId());if(entity instanceof GuardianSkillProjectileEntity g)bounced|=g.grenadeBounceCount()>0;}
            if(cast.field!=null&&!contact){contact=true;journal("actual_contact");}
            if(cast.detonation!=null&&!prepared){prepared=true;journal("actual_fuse_preparation");}
            if(cast.burst!=null&&!burst){if(CASE.equals("air")&&(bounced||cast.burst.position().y<84))fail("air case was not an actual airborne fuse");burst=true;journal("actual_damage_burst");}
            if(CASE.equals("side")&&cast.burst!=null&&!sideCamera){sideCamera=true;var p=cast.burst.position();
                var observer=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,p.x-8.5,p.y+.4,p.z);
                observer.setYRot(-90);observer.yRotO=-90;observer.setYHeadRot(-90);observer.yHeadRotO=-90;observer.setXRot(14.4f);observer.xRotO=14.4f;observer.setOldPosAndRot();
                mc.setCameraEntity(observer);mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.hideGui=true;}
            if(now>=cast.accepted.deadline()){
                if(CASE.equals("air")&&cast.release!=null){
                    var projectile=mc.level.getEntity(cast.release.projectileId());
                    var point=projectile!=null?projectile.position():cast.burst!=null?cast.burst.position():null;
                    if(point!=null){var d=point.subtract(mc.player.getEyePosition());mc.player.setXRot((float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance())));}
                }else mc.player.setXRot(0);
            }
            if(now-request<=20)capture("cast_tick_"+(now-request));
            if(release&&!contact)capture("actual_flight");
            if(release){long age=now-cast.release.serverTick();for(int at:new int[]{0,4,10,20,30,38})if(age>=at)capture("flight_age_"+at);}
            if(contact){long age=now-cast.field.serverTick();for(int at:new int[]{0,4,10,15,18,20,24,30,40,60,90,120})if(age>=at)capture("contact_age_"+at);}
            if(interrupt()&&release&&interrupted<0&&now>=cast.accepted.deadline()&&!com.atlanticpho.destiny2mod.client.AbilityClient.arcBusy()){
                interrupted=now;if(CASE.equals("death"))mc.player.connection.sendCommand("d2incendiaryfull kill");
                else{var rows=com.atlanticpho.destiny2mod.ability.NativeGrenadeAnimations.options(com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN,com.atlanticpho.destiny2mod.ability.GuardianElement.SOLAR);for(int i=0;i<rows.size();i++)if(rows.get(i).inventoryHash()!=2581086849L){choice=i;break;}if(choice<0)fail("no real alternative grenade");NetworkHandler.sendToServer(new SkillSelectionPacket(GuardianSkillClient.elementalLoadout,4,choice));}journal("actual_interruption_requested");}
        }
        if(interrupted>=0){if(CASE.equals("cancel")){var l=com.atlanticpho.destiny2mod.client.GuardianSkillClient.loadout;ack|=l!=null&&l.grenade()==choice;}
            else if(!mc.player.isAlive()){ack=true;if(!respawn){respawn=true;mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundClientCommandPacket(net.minecraft.network.protocol.game.ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));}}
            if(CASE.equals("death")&&ack&&mc.player.isAlive()&&!returnSent){returnSent=true;mc.player.connection.sendCommand("d2incendiaryfull view");}
            if(now-interrupted>12&&(!ack||cast!=null))fail("real interruption did not retire within12 ticks");}
        if(identity!=null&&cast==null){if(quiet<0){quiet=now;capture("retired");journal("actual_cast_retired");String why=NativeIncendiaryGrenadePresentation.diagnosticRetirement(identity);
                if(!interrupt()&&!"source_tail_retired".equals(why))fail("unexpected natural retirement "+why);}
            if(now-quiet>=20&&CAPTURES.isEmpty()&&(!CASE.equals("death")||returned)){
                if(!release||!tracked||cpuBirths==0||rasterFrames==0||!interrupt()&&(!contact||!prepared||!burst||!CASE.equals("air")&&!bounced)||interrupt()&&(!ack||burst))fail("actual complete-stage evidence missing");
                if(!checkSent){checkSent=true;mc.player.connection.sendCommand("d2incendiaryfull hits "+identity.cast());return;}if(!checkAck)return;capture("quiet20");complete=true;journal("actual_flow_complete");}}
    }
    private static boolean interrupt(){return CASE.equals("cancel")||CASE.equals("death");}
    private static void aimBeforeRelease(){var mc=Minecraft.getInstance();float pitch=CASE.equals("air")?-65:CASE.equals("barrier")?0:55;
        mc.player.setYRot(0);mc.player.setXRot(pitch);
        //Send ordinary player input before the paid request, so a stale
        //teleport/mouse rotation cannot silently turn an air case into floor.
        mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot(0,pitch,mc.player.onGround()));}
    private static void capture(String s){if(CAPTURED.add(s))CAPTURES.add(s);}
    @SubscribeEvent public static void frame(RenderFrameEvent.Post e){if(!ENABLED||output==null)return;var mc=Minecraft.getInstance();
        if(CASE.equals("side")&&mc.level!=null)for(var cast:NativeIncendiaryGrenadePresentation.diagnosticCasts())if(cast.burst!=null){
            int bin=(int)Math.floor((mc.level.getGameTime()+mc.getTimer().getGameTimeDeltaPartialTick(false)-cast.burst.serverTick())*2);
            if(bin>=0&&bin<=28&&SPARK_FRAMES.add(bin))CAPTURES.addFirst("spark_age_bin_"+bin);}
        if(mc.level!=null)for(var c:NativeIncendiaryGrenadePresentation.diagnosticCasts())if(c.release!=null){var entity=mc.level.getEntity(c.release.projectileId());tracked|=entity instanceof GuardianSkillProjectileEntity;if(entity instanceof GuardianSkillProjectileEntity g)bounced|=g.grenadeBounceCount()>0;}
        for(var r:NativeSolarMcRenderer.particleReceipts())if(identity!=null&&r.cast().equals(identity)&&r.frameSerial()!=lastSerial){lastSerial=r.frameSerial();cpuBirths+=r.cpuBirths();gpuBirths+=r.gpuBirthDispatches();if(r.rasterDraws()>0)rasterFrames++;}
        var receipt=NativeSolarFrameReceipt.latest();if(receipt!=null&&receipt.serial()!=lastFrame&&!CAPTURES.isEmpty()){lastFrame=receipt.serial();String name=CAPTURES.removeFirst()+"_frame_"+lastFrame;
            try{Files.createDirectories(output);try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(output.resolve(name+".png"));}journal("actual_frame_png:"+name);}catch(Exception x){throw new IllegalStateException(x);}}
        if(done&&CAPTURES.isEmpty())mc.stop();}
    private static void next(long now){scenario++;CASE=CASES[scenario];output=null;identity=null;ready=request=quiet=interrupted=lastSerial=-1;start=now;cpuBirths=gpuBirths=rasterFrames=0;choice=-1;
        sideCamera=false;SPARK_FRAMES.clear();configured=release=contact=tracked=bounced=prepared=burst=ack=checkSent=checkAck=complete=respawn=returnSent=returned=false;CAPTURED.clear();}
    private static void journal(String event){if(output==null)return;var mc=Minecraft.getInstance();var row=new JsonObject();row.addProperty("event",event);row.addProperty("game_tick",mc.level.getGameTime());row.addProperty("cast",String.valueOf(identity));row.addProperty("scenario",CASE);
        row.addProperty("release",release);row.addProperty("tracked",tracked);row.addProperty("bounced",bounced);row.addProperty("contact",contact);row.addProperty("prepared",prepared);row.addProperty("burst",burst);row.addProperty("interruption_acknowledged",ack);row.addProperty("respawn_view_returned",returned);row.addProperty("viewer_position",mc.player==null?null:mc.player.position().toString());
        row.addProperty("cpu_births",cpuBirths);row.addProperty("gpu_birth_dispatches",gpuBirths);row.addProperty("raster_frames",rasterFrames);row.addProperty("development_diagnostic",true);row.addProperty("visual_acceptance_passed",false);
        row.addProperty("actual_camera_position",mc.gameRenderer.getMainCamera().getPosition().toString());row.addProperty("actual_camera_yaw",mc.gameRenderer.getMainCamera().getYRot());row.addProperty("actual_camera_pitch",mc.gameRenderer.getMainCamera().getXRot());
        row.addProperty("mc_spark_width",NativeSolarSparkPresentation.MC_INCENDIARY_WIDTH);
        var c=NativeIncendiaryGrenadePresentation.diagnosticCasts().stream().filter(x->x.id.equals(identity)).findFirst().orElse(null);row.addProperty("actual_burst_age_ticks",c==null||c.burst==null?-1:mc.level.getGameTime()+mc.getTimer().getGameTimeDeltaPartialTick(false)-c.burst.serverTick());row.addProperty("actual_field_age_ticks",c==null||c.field==null?-1:mc.level.getGameTime()+mc.getTimer().getGameTimeDeltaPartialTick(false)-c.field.serverTick());row.addProperty("retirement_reason",identity==null?null:NativeIncendiaryGrenadePresentation.diagnosticRetirement(identity));
        if(c!=null){row.addProperty("actual_flight_age_ticks",c.release==null?-1:mc.level.getGameTime()-c.release.serverTick());row.addProperty("server_fuse_ticks",c.release==null?-1:c.release.fuseTicks());row.addProperty("mc_fuse_ratio",c.release==null?-1:c.phases.stream().filter(x->x.scope==1).findFirst().map(x->x.scalar(0xC4173DA8)).orElse(-1f));row.addProperty("field_server_tick",c.field==null?-1:c.field.serverTick());row.addProperty("prepare_server_tick",c.detonation==null?-1:c.detonation.serverTick());row.addProperty("burst_server_tick",c.burst==null?-1:c.burst.serverTick());row.addProperty("burst_point",c.burst==null?null:c.burst.position().toString());row.addProperty("damage_radius",com.atlanticpho.destiny2mod.ability.NativeSolarGrenadeDamage.incendiaryRadiusBlocks());row.addProperty("packet_radius",c.burst==null?0:c.burst.radius());}
        try{Files.createDirectories(output);Files.writeString(output.resolve("timeline.jsonl"),row+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}catch(Exception x){throw new IllegalStateException(x);}}
    private static void fail(String why){journal("FAIL:"+why);throw new IllegalStateException(why);}
    private NativeIncendiaryFullClientHarness(){}
}
