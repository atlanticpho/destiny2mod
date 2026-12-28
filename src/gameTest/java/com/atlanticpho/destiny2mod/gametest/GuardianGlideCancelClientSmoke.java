package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import io.netty.channel.*;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.*;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

    /** Post-repair validation of real glide/throw and a viewer entering tracking after throw expiry. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class GuardianGlideCancelClientSmoke {
    private record Control(String run,int stage,UUID owner,int entity){}
    private record Ack(String run,int stage,String status){}
    private record Wire(int stage,long nanos,String direction,GuardianActionPacket packet,String input){}
    private record Tracking(long time,String event,UUID viewer,UUID target,int entity){}
    private record State(long time,int busy,int cooldown,boolean grounded,double x,double y,double z,double vy,int grenades,GuardianActionPacket glide,List<GuardianActionPacket> tracking){}
    private record View(long time,int stage,int entity,int action,long start,int duration,boolean grounded,double x,double y,double z,boolean motion,String camera){}
    private record Pose(long frame,long time,int action,float leftArmX,float leftArmZ,float rightArmX,float rightArmZ,float bodyX,float leftLegX,float rightLegX){}
    private record Capture(String label,int action,long frame){}
    private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
    private static final Path SHARED=Path.of("E:/destiny2mod-workspace/validation/runs/guardian-glide-cancel-client-probe/control");
    private static final String ROLE=System.getProperty("destiny2mod.guardianGlideCancelClientSmoke","");
    private static final boolean HOST=ROLE.equals("host");
    private static boolean active(){return HOST||ROLE.equals("observer");}
    private static final List<String> checks=new ArrayList<>(),captures=new ArrayList<>();
    private static final List<State> states=new ArrayList<>();
    private static final List<View> views=new ArrayList<>(),captureViews=new ArrayList<>();
    private static final List<Pose> capturePoses=new ArrayList<>();
    private static final ConcurrentLinkedQueue<Wire> wire=new ConcurrentLinkedQueue<>();
    private static final ConcurrentLinkedQueue<Tracking> tracking=new ConcurrentLinkedQueue<>();
    private static volatile State state;private static volatile Throwable serverFailure;
    private static volatile boolean ready;private static Control control;private static Path output;private static String run;
    private static int stage,age,total,lastStage=-1;private static long frames;private static Pose pose;private static Capture capture;
    private static boolean prepared,finished,hooked,observerSentAway,spawned,jumpRequested,throwRequested,returnRequested,apiCanceled;
    private static boolean baseCaptured,throwCaptured,afterCaptured,cleanCaptured,observerAcknowledged;
    private static View ownerAfter,observerAfter;private static State restoreState;private static int maxGrenades;
    private static void check(boolean ok,String message){if(!ok)throw new IllegalStateException(message);checks.add(message);}
    private static <T>T read(Path p,Class<T> type)throws Exception{return Files.exists(p)?GSON.fromJson(Files.readString(p),type):null;}
    private static void write(Path p,Object value)throws Exception{Files.createDirectories(p.getParent());var tmp=p.resolveSibling(p.getFileName()+".tmp");Files.writeString(tmp,GSON.toJson(value));Files.move(tmp,p,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
    private static void server(Minecraft mc,java.util.function.Consumer<ServerPlayer> action){var srv=mc.getSingleplayerServer();var id=mc.player.getUUID();srv.execute(()->{try{action.accept(Objects.requireNonNull(srv.getPlayerList().getPlayer(id)));}catch(Throwable t){serverFailure=t;}});}
    private static State snapshot(ServerPlayer p){int n=0;for(var e:p.serverLevel().getAllEntities())if(e instanceof PulseGrenadeEntity)n++;
        return new State(p.level().getGameTime(),p.getData(ModAttachmentTypes.ARC_BUSY.get()),p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get()),p.onGround(),p.getX(),p.getY(),p.getZ(),p.getDeltaMovement().y,n,GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.GLIDE),GuardianActionAuthority.trackingPackets(p));}
    private static void prepare(ServerPlayer p){
        GuardianAbilities.cancel(p);p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.getAbilities().flying=false;p.onUpdateAbilities();p.getInventory().clearContent();
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.WARLOCK);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.WARLOCK,GuardianElement.ARC));
        p.setData(ModAttachmentTypes.ARC_GRENADE.get(),0);p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);p.setData(ModAttachmentTypes.AIR_JUMPS.get(),0);p.setData(ModAttachmentTypes.LAST_AIR_JUMP.get(),p.level().getGameTime()-10);
        for(var slot:ArmorSlot.values())ArmorEquipment.set(p,slot,ItemStack.EMPTY);
        var level=p.serverLevel();var entities=new ArrayList<net.minecraft.world.entity.Entity>();level.getAllEntities().forEach(entities::add);entities.stream().filter(e->!(e instanceof net.minecraft.world.entity.player.Player)).forEach(net.minecraft.world.entity.Entity::discard);
        level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
        for(int x=-32;x<=32;x++)for(int z=-64;z<=16;z++){level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);for(int y=80;y<104;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);}
        p.teleportTo(level,.5,80,3.5,180,0);p.setDeltaMovement(Vec3.ZERO);p.getFoodData().setFoodLevel(20);p.setHealth(p.getMaxHealth());GuardianMovementEvents.sync(p,"");GuardianAbilities.sync(p);state=snapshot(p);ready=true;
    }
    private static void hook(Minecraft mc){if(hooked||mc.getConnection()==null)return;hooked=true;var c=mc.getConnection().getConnection().channel();c.eventLoop().execute(()->c.pipeline().addBefore("packet_handler","guardian_glide_overlay_observer",new ChannelDuplexHandler(){
        @Override public void channelRead(ChannelHandlerContext c,Object m)throws Exception{if(m instanceof ClientboundCustomPayloadPacket p&&p.payload() instanceof GuardianActionPacket a)wire.add(new Wire(stage,System.nanoTime(),"S2C",a,"original_unchanged"));super.channelRead(c,m);}
        @Override public void write(ChannelHandlerContext c,Object m,ChannelPromise promise)throws Exception{if(m instanceof ServerboundCustomPayloadPacket p&&(p.payload() instanceof GuardianJumpPacket||p.payload() instanceof AbilityRequestPacket))wire.add(new Wire(stage,System.nanoTime(),"C2S",null,p.payload().getClass().getSimpleName()));super.write(c,m,promise);}
    }));}
    @SubscribeEvent public static void startedTracking(PlayerEvent.StartTracking e){if(HOST&&active()&&prepared&&e.getTarget() instanceof ServerPlayer p)tracking.add(new Tracking(p.level().getGameTime(),"start",e.getEntity().getUUID(),p.getUUID(),p.getId()));}
    @SubscribeEvent public static void stoppedTracking(PlayerEvent.StopTracking e){if(HOST&&active()&&prepared&&e.getTarget() instanceof ServerPlayer p)tracking.add(new Tracking(p.level().getGameTime(),"stop",e.getEntity().getUUID(),p.getUUID(),p.getId()));}
    private static AbstractClientPlayer owner(Minecraft mc){if(control==null||mc.level==null)return null;for(var p:mc.level.players())if(p.getUUID().equals(control.owner()))return p;return null;}
    private static View view(Minecraft mc){var p=owner(mc);if(p==null)return null;var m=GuardianActionClient.motion(p);return new View(mc.level.getGameTime(),stage,p.getId(),GuardianActionClient.actionKind(p),m==null?-1:m.start(),m==null?0:m.duration(),p.onGround(),p.getX(),p.getY(),p.getZ(),GuardianActionClient.motionFrame(p,0)!=null,mc.options.getCameraType().name());}
    private static void keys(Minecraft mc){mc.options.keyJump.setDown(false);mc.options.keyUp.setDown(false);mc.options.keyDown.setDown(false);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);mc.options.keyShift.setDown(false);mc.options.keySprint.setDown(false);mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);}
    private static void faceOwner(Minecraft mc,AbstractClientPlayer p){var d=p.position().add(0,.9,0).subtract(mc.player.getEyePosition());float yaw=(float)Math.toDegrees(Math.atan2(-d.x,d.z)),pitch=(float)-Math.toDegrees(Math.atan2(d.y,Math.hypot(d.x,d.z)));mc.player.setYRot(yaw);mc.player.yRotO=yaw;mc.player.setXRot(pitch);mc.player.xRotO=pitch;}
    private static boolean ack(String value)throws Exception{var a=read(SHARED.resolve("ack.json"),Ack.class);return a!=null&&a.run().equals(run)&&a.stage()==stage&&a.status().equals(value);}
    private static void next(Minecraft mc,int value)throws Exception{stage=value;age=0;control=new Control(run,stage,mc.player.getUUID(),mc.player.getId());write(SHARED.resolve("control.json"),control);}
    private static void request(String label,int action){if(capture==null)capture=new Capture(label,action,frames);}
    @SubscribeEvent public static void playerRendered(RenderPlayerEvent.Post e){if(!active()||finished||control==null||!e.getEntity().getUUID().equals(control.owner()))return;var m=e.getRenderer().getModel();pose=new Pose(frames,e.getEntity().level().getGameTime(),GuardianActionClient.actionKind(e.getEntity()),m.leftArm.xRot,m.leftArm.zRot,m.rightArm.xRot,m.rightArm.zRot,m.body.xRot,m.leftLeg.xRot,m.rightLeg.xRot);}
    @SubscribeEvent public static void render(RenderFrameEvent.Post e){if(!active()||finished)return;frames++;if(capture==null||frames<capture.frame()+2)return;var mc=Minecraft.getInstance();try{var v=Objects.requireNonNull(view(mc));check(v.action()==capture.action(),"rendered expected action for "+capture.label());var path=output.resolve(run+"-"+ROLE+"-"+capture.label()+".png");try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(path);}captures.add(path.toString());captureViews.add(v);capturePoses.add(pose!=null&&v.time()-pose.time()<=2?pose:null);
        switch(capture.label()){case "base-glide"->baseCaptured=true;case "throw-overlay"->throwCaptured=true;case "after-throw"->{afterCaptured=true;if(HOST)ownerAfter=v;else observerAfter=v;}case "natural-clean"->cleanCaptured=true;}capture=null;
    }catch(Throwable t){finish(mc,t);}}
    private static void host(Minecraft mc)throws Exception{
        if(!prepared){if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null||mc.getOverlay()!=null)return;prepared=true;run="glide-cancel-after-"+System.currentTimeMillis();output=mc.gameDirectory.toPath().resolve("overlay-evidence");Files.createDirectories(output);check(mc.gameDirectory.toPath().toAbsolutePath().normalize().equals(Path.of("E:/destiny2mod-workspace/validation/runs/guardian-glide-cancel-host").toAbsolutePath().normalize()),"isolated host directory");check(mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().startsWith(mc.gameDirectory.toPath().toAbsolutePath().normalize().resolve("saves")),"isolated save copy");check(com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled(),"actual PlayerAnimator installed");mc.setScreen(null);mc.options.fov().set(70);mc.options.bobView().set(false);server(mc,p->prepare(p));mc.getSingleplayerServer().setUsesAuthentication(false);check(mc.getSingleplayerServer().publishServer(GameType.CREATIVE,false,25587),"isolated LAN published");control=new Control(run,0,mc.player.getUUID(),mc.player.getId());write(SHARED.resolve("control.json"),control);hook(mc);return;}
        if(serverFailure!=null)throw new IllegalStateException("Server probe failed",serverFailure);if(mc.player==null||mc.level==null||!ready)return;server(mc,p->state=snapshot(p));var s=state;if(s==null)return;states.add(s);maxGrenades=Math.max(maxGrenades,s.grenades());mc.setScreen(null);mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);keys(mc);var v=view(mc);if(v!=null)views.add(v);
        if(stage==0){if(mc.getSingleplayerServer().getPlayerCount()!=2||!ack("ready"))return;server(mc,p->{for(var q:p.server.getPlayerList().getPlayers())if(q!=p){q.setGameMode(GameType.CREATIVE);q.setInvulnerable(true);q.getInventory().clearContent();q.getAbilities().flying=true;q.onUpdateAbilities();q.teleportTo(p.serverLevel(),p.getX()+4,101,p.getZ(),90,0);}});observerSentAway=true;next(mc,1);return;}
        if(stage==1){if(!ack("owner-present"))return;check(observerSentAway,"viewer kept in actual tracking");server(mc,p->{p.teleportTo(p.serverLevel(),.5,100,3.5,180,0);p.setDeltaMovement(Vec3.ZERO);});spawned=true;next(mc,2);return;}
        if(stage==2){if(!jumpRequested&&spawned&&!mc.player.onGround()&&mc.player.getY()>96&&age>2){NetworkHandler.sendToServer(new GuardianJumpPacket());jumpRequested=true;return;}if(v==null)return;
            if(throwCaptured&&!apiCanceled&&v.action()==6){apiCanceled=true;server(mc,p->ArcAbilities.cancel(p));return;}
            if(!baseCaptured&&v.action()==38&&v.time()-v.start()>=5){request("base-glide",38);return;}
            if(baseCaptured&&!throwRequested){check(s.glide()!=null&&s.glide().action()==38&&s.busy()==0&&!s.grounded(),"real live normal glide permits grenade without artificial busy reset");NetworkHandler.sendToServer(new AbilityRequestPacket(1));throwRequested=true;return;}
            if(throwRequested&&v.action()==6&&!throwCaptured&&v.time()-v.start()>=2){request("throw-overlay",6);return;}
            if(throwCaptured&&apiCanceled&&v.action()==38&&v.motion()&&s.busy()==0&&!s.grounded()&&s.glide()!=null&&s.time()-s.glide().start()<s.glide().duration()-25){check(maxGrenades==0&&s.grenades()==0&&s.cooldown()>0,"early production Arc cancel preserves spent charge without releasing grenade");check(v.start()==s.glide().start()&&v.duration()==s.glide().duration(),"restored owner uses original glide clock");restoreState=s;request("after-throw",38);next(mc,3);return;}
            return;}
        if(stage==3){if(!afterCaptured||capture!=null)return;if(!returnRequested){returnRequested=true;return;}if(!ack("fresh-glide-captured"))return;var d=read(SHARED.resolve("observer-after.json"),View.class);check(d!=null,"actual remote after-view received");observerAfter=d;check(s.glide()!=null&&s.time()-s.glide().start()<s.glide().duration(),"server original glide still unexpired at comparison");check(ownerAfter.action()==38&&observerAfter.action()==38&&ownerAfter.start()==observerAfter.start()&&ownerAfter.duration()==observerAfter.duration(),"restored owner and fresh tracker share the original glide");next(mc,4);return;}
        if(stage==4){if(v==null||v.action()!=0||s.glide()==null||s.time()-s.glide().start()<s.glide().duration()+8||!s.grounded())return;if(!cleanCaptured){request("natural-clean",0);return;}if(!ack("natural-clean"))return;next(mc,5);return;}
        if(stage==5){var r=read(SHARED.resolve("observer-result.json"),JsonObject.class);if(r!=null&&r.get("run_id").getAsString().equals(run)){check(r.get("experiment_completed").getAsBoolean(),"observer experiment completed");finish(mc,null);}}
    }
    private static void observer(Minecraft mc)throws Exception{var c=read(SHARED.resolve("control.json"),Control.class);if(c==null)return;control=c;run=c.run();stage=c.stage();if(mc.player==null||mc.level==null||mc.getOverlay()!=null)return;if(!prepared){prepared=true;output=mc.gameDirectory.toPath().resolve("overlay-evidence");Files.createDirectories(output);check(!mc.player.getUUID().equals(c.owner()),"different actual viewer UUID");check(com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled(),"actual PlayerAnimator installed");hook(mc);}mc.setScreen(null);mc.options.setCameraType(CameraType.FIRST_PERSON);keys(mc);if(lastStage!=stage){lastStage=stage;age=0;observerAcknowledged=false;}var p=owner(mc);var v=view(mc);if(v!=null)views.add(v);
        if(stage==0){if(p!=null)write(SHARED.resolve("ack.json"),new Ack(run,stage,"ready"));return;}
        if(stage==1){if(p!=null)write(SHARED.resolve("ack.json"),new Ack(run,stage,"owner-present"));return;}
        if(stage==2){if(p!=null)faceOwner(mc,p);check(p!=null,"viewer remains in real tracking during glide and canceled throw");return;}
        if(stage==3){if(p==null||v==null)return;faceOwner(mc,p);if(v.action()==38&&!afterCaptured&&pose!=null&&pose.action()==38&&v.time()-pose.time()<=1&&frames-pose.frame()<=2){check(wire.stream().anyMatch(w->w.packet()!=null&&w.packet().entityId()==control.entity()&&w.packet().action()==6),"nearby viewer received original throw START before cancellation");request("after-throw",38);return;}if(afterCaptured&&!observerAcknowledged){observerAcknowledged=true;write(SHARED.resolve("observer-after.json"),observerAfter);write(SHARED.resolve("ack.json"),new Ack(run,stage,"fresh-glide-captured"));}return;}
        if(stage==4){if(p!=null)faceOwner(mc,p);if(v!=null&&v.action()==0&&!v.motion()){if(!cleanCaptured){request("natural-clean",0);return;}write(SHARED.resolve("ack.json"),new Ack(run,stage,"natural-clean"));}return;}
        if(stage==5)finish(mc,null);
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){if(!active()||finished)return;var mc=Minecraft.getInstance();try{mc.noRender=false;mc.options.pauseOnLostFocus=false;mc.options.renderDistance().set(3);mc.options.framerateLimit().set(30);if(++total>7000||++age>2400)throw new IllegalStateException("Glide overlay timeout stage="+stage+" state="+state);if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}if(mc.screen instanceof net.minecraft.client.gui.screens.DisconnectedScreen)throw new IllegalStateException("Probe LAN disconnected");if(HOST)host(mc);else observer(mc);}catch(Throwable t){finish(mc,t);}}
    @SubscribeEvent public static void initialEntities(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e){if(HOST&&!prepared&&!e.getLevel().isClientSide&&!(e.getEntity() instanceof net.minecraft.world.entity.player.Player)&&e.getLevel() instanceof net.minecraft.server.level.ServerLevel l&&l.getServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().startsWith(Path.of("E:/destiny2mod-workspace/validation/runs/guardian-glide-cancel-host/saves")))e.setCanceled(true);}
    private static void finish(Minecraft mc,Throwable error){if(finished)return;finished=true;try{if(output==null){output=mc.gameDirectory.toPath().resolve("overlay-evidence");Files.createDirectories(output);}if(run==null)run="glide-overlay-failed-"+System.currentTimeMillis();var r=new LinkedHashMap<String,Object>();r.put("run_id",run);r.put("role",ROLE);r.put("time_utc",Instant.now().toString());r.put("experiment_completed",error==null);r.put("behavior_correct",error==null);r.put("expected_before_reproduction",false);r.put("error",error==null?null:error.toString());r.put("stage",stage);r.put("checks",checks);r.put("server_states",states);r.put("views",views);r.put("capture_views",captureViews);r.put("capture_poses",capturePoses);r.put("captures",captures);r.put("wire",wire);r.put("tracking_events",tracking);r.put("owner_after",ownerAfter);r.put("observer_after",observerAfter);r.put("server_restore_state",restoreState);r.put("max_real_grenades",maxGrenades);r.put("player_animator_installed",com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled());r.put("fixture_uses_production_server_cancel_api",true);r.put("api_cancel_invoked",apiCanceled);r.put("no_c2s_single_throw_cancel_claim",true);r.put("protocol","19");r.put("native_accepted_skill_samples",0);r.put("scope","post-repair validation: normal Warlock glide, real C2S throw, test-only invocation of production ArcAbilities.cancel, nearby tracked viewer, natural glide expiry; no packet mutation, busy reset during cast, forced ground, new assets, or sustained-super claim");write(output.resolve(run+"-"+ROLE+".json"),r);if(!HOST)write(SHARED.resolve("observer-result.json"),r);}catch(Throwable t){Destiny2Mod.LOGGER.error("[GuardianGlideCancelClientSmoke] receipt failed",t);}if(error==null)Destiny2Mod.LOGGER.info("[GuardianGlideCancelClientSmoke] PASS role={} stage={} captures={}",ROLE,stage,captures.size());else Destiny2Mod.LOGGER.error("[GuardianGlideCancelClientSmoke] FAIL role="+ROLE+" stage="+stage,error);mc.stop();}
    private GuardianGlideCancelClientSmoke(){}
}
