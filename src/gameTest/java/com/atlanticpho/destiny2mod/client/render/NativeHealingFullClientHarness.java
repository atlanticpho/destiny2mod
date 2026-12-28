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
public final class NativeHealingFullClientHarness {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.healingGrenadeFullHarness");
    private static final String[] CASES=switch(System.getProperty("destiny2mod.solarGrenadeDiagnosticCase","ground")){
        case "suite"->new String[]{"ground","cover","ally","pickup","cancel","death"};
        case "views"->new String[]{"ground","side"};
        default->new String[]{System.getProperty("destiny2mod.solarGrenadeDiagnosticCase","ground")};};
    private static int scenario;private static String CASE=CASES[0];
    private static final Set<String> CAPTURED=new HashSet<>();private static final ArrayDeque<String> CAPTURES=new ArrayDeque<>();
    private static final Set<Integer> PROJECTILES=new HashSet<>(),ACTUAL_FRAMES=new HashSet<>();
    private static NativeSolarGrenadeOwner.Identity identity;private static Path output;
    private static long ready=-1,start=-1,request=-1,lastTick=-1,quiet=-1,interrupted=-1,lastSerial=-1,lastFrame=-1,fieldTick=-1;
    private static long cpuBirths,gpuBirths,rasterFrames;private static int choice=-1;
    private static long acceptedTick=-1,releaseTick=-1;private static String fieldPosition;
    private static boolean configured,release,contact,tracked,pickedUp,orbRaster,sideCamera,ack,checkSent,checkAck,complete,done,respawn,returnSent,returned;
    @SubscribeEvent public static void joined(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e){if(ENABLED&&e.getLevel().isClientSide()&&e.getEntity() instanceof GuardianSkillProjectileEntity)PROJECTILES.add(e.getEntity().getId());}
    @SubscribeEvent public static void chat(ClientChatReceivedEvent.System e){if(!ENABLED)return;String m=e.getMessage().getString();
        if(m.startsWith("Healing cure/")||m.startsWith("Healing pickup")||m.startsWith("Healing actual"))fail(m);
        if(m.startsWith("[HealingFixture] READY "+CASE+" "))ready=Minecraft.getInstance().level.getGameTime();
        if(m.equals("[HealingFixture] VIEW_READY")){returned=true;quiet=Minecraft.getInstance().level.getGameTime();journal("actual_respawn_view_returned");}
        if(identity!=null&&m.equals("[HealingFixture] CHECK "+identity.cast()+" PASS")){checkAck=true;journal("actual_server_cure_pickup_cover_cleanup_checked");}}
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){if(!ENABLED||done)return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;long now=mc.level.getGameTime();
        if(now==lastTick)return;lastTick=now;if(start<0)start=now;if(now-start>1200)fail("watchdog");
        if(output==null)output=mc.gameDirectory.toPath().resolve("healing-development-diagnostic").resolve(System.getProperty("destiny2mod.solarGrenadeDiagnosticLabel","run1")).resolve(CASE);
        if(complete){if(CAPTURES.isEmpty()){journal("DEVELOPMENT_FLOW_CAPTURED_REVIEW_PNG");if(scenario+1<CASES.length)next(now);else done=true;}return;}
        if(!configured){configured=true;mc.setCameraEntity(mc.player);mc.options.hideGui=false;mc.setScreen(null);mc.options.setCameraType(CASE.equals("cover")?CameraType.THIRD_PERSON_BACK:CameraType.FIRST_PERSON);mc.player.connection.sendCommand("d2healingfull "+CASE);return;}
        if(ready<0||now-ready<40)return;
        if(request<0){if(!com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled())fail("PlayerAnimator missing");aim();NetworkHandler.sendToServer(new AbilityRequestPacket(1));request=now;journal("actual_paid_C2S_requested");return;}
        if(!release)aim();
        var cast=NativeHealingGrenadePresentation.diagnosticCasts().stream().filter(c->c.id.owner()==mc.player.getId()).findFirst().orElse(null);
        if(cast!=null){if(identity==null){identity=cast.id;acceptedTick=cast.accepted.serverTick();journal("actual_cast_received");}if(!identity.equals(cast.id))fail("cast identity changed");
            if(cast.release!=null){release=true;releaseTick=cast.release.serverTick();tracked|=mc.level.getEntity(cast.release.projectileId()) instanceof GuardianSkillProjectileEntity||PROJECTILES.contains(cast.release.projectileId());}
            if(cast.field!=null&&!contact){contact=true;fieldTick=cast.field.serverTick();fieldPosition=cast.field.position().toString();journal("actual_contact_cure_orb_created");}
            if(cast.pickup!=null&&!pickedUp){pickedUp=true;journal("actual_restoration_pickup");}
            if(CASE.equals("side")&&contact&&!sideCamera){sideCamera=true;var p=cast.field.position();var observer=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,p.x-7,p.y+.4,p.z);
                observer.setYRot(-90);observer.yRotO=-90;observer.setYHeadRot(-90);observer.yHeadRotO=-90;observer.setXRot(16);observer.xRotO=16;observer.setOldPosAndRot();mc.setCameraEntity(observer);mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.hideGui=true;}
            if(now-request<=20)capture("cast_tick_"+(now-request));if(release&&!contact)capture("actual_flight");
            if(contact){long age=now-fieldTick;for(int at:new int[]{0,4,10,20,30,40,60,100,150,160})if(age>=at)capture("orb_age_"+at);
                if(!sideCamera&&now>=cast.accepted.deadline()){var d=cast.field.position().subtract(mc.player.getEyePosition());mc.player.setXRot((float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance())));}
                if(interrupt()&&age>=30&&interrupted<0&&!com.atlanticpho.destiny2mod.client.AbilityClient.arcBusy()){
                    interrupted=now;if(CASE.equals("death"))mc.player.connection.sendCommand("d2healingfull kill");
                    else{var rows=com.atlanticpho.destiny2mod.ability.NativeGrenadeAnimations.options(com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN,com.atlanticpho.destiny2mod.ability.GuardianElement.SOLAR);for(int i=0;i<rows.size();i++)if(rows.get(i).inventoryHash()!=1841016428L){choice=i;break;}if(choice<0)fail("Alternative grenade absent");NetworkHandler.sendToServer(new SkillSelectionPacket(GuardianSkillClient.elementalLoadout,4,choice));}journal("actual_interruption_requested");}
            }
        }
        if(interrupted>=0){if(CASE.equals("cancel")){var l=com.atlanticpho.destiny2mod.client.GuardianSkillClient.loadout;ack|=l!=null&&l.grenade()==choice;}
            else if(!mc.player.isAlive()){ack=true;if(!respawn){respawn=true;mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundClientCommandPacket(net.minecraft.network.protocol.game.ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));}}
            if(CASE.equals("death")&&ack&&mc.player.isAlive()&&!returnSent){returnSent=true;mc.player.connection.sendCommand("d2healingfull view");}
            if(now-interrupted>12&&(!ack||cast!=null))fail("Real interruption failed to retire");}
        if(identity!=null&&cast==null){if(quiet<0){quiet=now;capture("retired");journal("actual_cast_retired");if(!interrupt()&&!"source_tail_retired".equals(NativeHealingGrenadePresentation.diagnosticRetirement(identity)))fail("Unexpected natural retirement");}
            if(now-quiet>=20&&CAPTURES.isEmpty()&&(!CASE.equals("death")||returned)){
                boolean expectedPickup=CASE.equals("pickup")||CASE.equals("ally");
                if(!release||!tracked||!contact||cpuBirths==0||rasterFrames==0||pickedUp!=expectedPickup||!CASE.equals("ally")&&!orbRaster||interrupt()&&!ack)fail("Complete-stage evidence missing");
                if(!checkSent){checkSent=true;mc.player.connection.sendCommand("d2healingfull check "+identity.cast());return;}if(!checkAck)return;capture("quiet20");complete=true;journal("actual_flow_complete");}}
    }
    private static boolean interrupt(){return CASE.equals("cancel")||CASE.equals("death");}
    private static void aim(){var mc=Minecraft.getInstance();float pitch=CASE.equals("ally")?0:35;mc.player.setYRot(0);mc.player.setXRot(pitch);mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot(0,pitch,mc.player.onGround()));}
    private static void capture(String label){if(CAPTURED.add(label))CAPTURES.add(label);}
    @SubscribeEvent public static void frame(RenderFrameEvent.Post e){if(!ENABLED||output==null)return;var mc=Minecraft.getInstance();
        if(mc.level!=null&&contact){int age=(int)(mc.level.getGameTime()-fieldTick);if(age>=0&&age<=16&&ACTUAL_FRAMES.add(age))CAPTURES.addFirst("actual_contact_tick_"+age);}
        for(var r:NativeSolarMcRenderer.particleReceipts())if(identity!=null&&r.cast().equals(identity)&&r.frameSerial()!=lastSerial){lastSerial=r.frameSerial();cpuBirths+=r.cpuBirths();gpuBirths+=r.gpuBirthDispatches();if(r.rasterDraws()>0)rasterFrames++;orbRaster|=r.rasterTags().contains("80C35E44");}
        var receipt=NativeSolarFrameReceipt.latest();if(receipt!=null&&receipt.serial()!=lastFrame&&!CAPTURES.isEmpty()){lastFrame=receipt.serial();String name=CAPTURES.removeFirst()+"_frame_"+lastFrame;
            try{Files.createDirectories(output);try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(output.resolve(name+".png"));}journal("actual_frame_png:"+name);}catch(Exception x){throw new IllegalStateException(x);}}
        if(done&&CAPTURES.isEmpty())mc.stop();}
    private static void next(long now){scenario++;CASE=CASES[scenario];output=null;identity=null;ready=request=quiet=interrupted=lastSerial=fieldTick=acceptedTick=releaseTick=-1;fieldPosition=null;start=now;cpuBirths=gpuBirths=rasterFrames=0;choice=-1;configured=release=contact=tracked=pickedUp=orbRaster=sideCamera=ack=checkSent=checkAck=complete=respawn=returnSent=returned=false;CAPTURED.clear();ACTUAL_FRAMES.clear();}
    private static void journal(String event){if(output==null)return;var mc=Minecraft.getInstance();var row=new JsonObject();row.addProperty("event",event);row.addProperty("game_tick",mc.level.getGameTime());row.addProperty("cast",String.valueOf(identity));row.addProperty("scenario",CASE);row.addProperty("release",release);row.addProperty("contact",contact);row.addProperty("tracked",tracked);row.addProperty("picked_up",pickedUp);row.addProperty("orb_raster",orbRaster);row.addProperty("actual_contact_age_ticks",fieldTick<0?-1:mc.level.getGameTime()-fieldTick);row.addProperty("retirement_reason",identity==null?null:NativeHealingGrenadePresentation.diagnosticRetirement(identity));
        row.addProperty("actual_action_age_ticks",acceptedTick<0?-1:mc.level.getGameTime()-acceptedTick);row.addProperty("actual_release_age_ticks",releaseTick<0?-1:mc.level.getGameTime()-releaseTick);row.addProperty("actual_field_position",fieldPosition);
        row.addProperty("cpu_births",cpuBirths);row.addProperty("gpu_birth_dispatches",gpuBirths);row.addProperty("raster_frames",rasterFrames);row.addProperty("interruption_acknowledged",ack);row.addProperty("respawn_view_returned",returned);row.addProperty("actual_camera_position",mc.gameRenderer.getMainCamera().getPosition().toString());row.addProperty("actual_camera_yaw",mc.gameRenderer.getMainCamera().getYRot());row.addProperty("actual_camera_pitch",mc.gameRenderer.getMainCamera().getXRot());row.addProperty("development_diagnostic",true);row.addProperty("visual_acceptance_passed",false);
        try{Files.createDirectories(output);Files.writeString(output.resolve("timeline.jsonl"),row+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}catch(Exception x){throw new IllegalStateException(x);}}
    private static void fail(String why){journal("FAIL:"+why);done=true;Minecraft.getInstance().stop();throw new IllegalStateException(why);}
    private NativeHealingFullClientHarness(){}
}
