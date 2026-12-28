package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.GunItem;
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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.common.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.joml.Vector4f;

/** Isolated real LAN lift -> grenade -> natural landing regression, with no synthetic STOP or ground flag. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class GuardianLiftThrowClientSmoke {
    private record Control(String runId,int stage,UUID owner,int ownerEntity){}
    private record Ack(String runId,int stage,String state){}
    private record FinalReady(String runId,int stage,long time,int cooldown,int grenades,boolean landedDuringCast,boolean released){}
    private record Wire(int stage,String direction,long time,String kind,GuardianActionPacket action){}
    private record ServerState(long time,int stage,int busy,int lift,int cooldown,int grenades,int players,boolean grounded,double x,double y,double z,float targetHealth){}
    private record View(long time,int stage,int entity,int action,long start,int duration,String clip,String camera,boolean motionActive,boolean layerActive,boolean grounded,double x,double y,double z,String weapon,String sourceAction,boolean reloading,boolean stateLock){}
    private record Pose(long frame,long time,int stage,float leftArmX,float leftArmY,float leftArmZ,float rightArmX,float rightArmY,float rightArmZ,float bodyX,float leftLegX,float rightLegX){}
    private record Capture(String label,int stage,long frame,int action){}
    private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
    private static final Path SHARED=Path.of("E:/destiny2mod-workspace/validation/runs/guardian-lift-throw-client-smoke/control");
    private static final boolean HOST="host".equals(System.getProperty("destiny2mod.guardianLiftThrowClientSmoke"));
    private static boolean active(){return HOST||"observer".equals(System.getProperty("destiny2mod.guardianLiftThrowClientSmoke"));}
    private static final List<String> checks=new ArrayList<>(),captures=new ArrayList<>();
    private static final List<ServerState> snapshots=new ArrayList<>();
    private static final List<View> views=new ArrayList<>(),captureViews=new ArrayList<>();
    private static final List<Pose> capturePoses=new ArrayList<>();
    private static final List<Object> captureHandEvidence=new ArrayList<>(),inputs=new ArrayList<>();
    private static final ConcurrentLinkedQueue<Wire> wire=new ConcurrentLinkedQueue<>();
    private static volatile ServerState serverState;private static volatile Throwable serverFailure;private static volatile boolean fixtureReady;
    private static volatile int stage;private static Control control;private static Path output;private static String runId,weaponInstance="";
    private static int age,total,lastStage=-1;private static long frames;private static Pose pose;private static Capture capture;
    private static boolean prepared,hooked,finished,submitted,liftRequested,throwRequested,observerPositioned;
    private static boolean capturedEarly,capturedLanded,capturedClean,landedDuringCast,released,finalPublished,observerAcked;
    private static Zombie target;private static double handFov,worldFov;
    private static void check(boolean ok,String message){if(!ok)throw new IllegalStateException(message);checks.add(message);}
    private static <T>T read(Path path,Class<T> type)throws Exception{return Files.exists(path)?GSON.fromJson(Files.readString(path),type):null;}
    private static void write(Path path,Object value)throws Exception{Files.createDirectories(path.getParent());var tmp=path.resolveSibling(path.getFileName()+".tmp");Files.writeString(tmp,GSON.toJson(value));Files.move(tmp,path,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
    private static void server(Minecraft mc,java.util.function.Consumer<ServerPlayer> action){var srv=mc.getSingleplayerServer();var id=mc.player.getUUID();srv.execute(()->{try{action.accept(Objects.requireNonNull(srv.getPlayerList().getPlayer(id)));}catch(Throwable t){serverFailure=t;}});}
    private static ServerState snapshot(ServerPlayer p){int n=0;for(var e:p.serverLevel().getAllEntities())if(e instanceof PulseGrenadeEntity)n++;
        return new ServerState(p.level().getGameTime(),stage,p.getData(ModAttachmentTypes.ARC_BUSY.get()),p.getData(ModAttachmentTypes.ROCKET_LIFT_TICKS.get()),p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get()),n,p.server.getPlayerCount(),p.onGround(),p.getX(),p.getY(),p.getZ(),target==null?-1:target.getHealth());}
    private static void prepare(ServerPlayer p,boolean arena){
        GuardianAbilities.cancel(p);p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.getAbilities().flying=false;p.onUpdateAbilities();p.getInventory().clearContent();
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.TITAN,GuardianElement.ARC));
        p.setData(ModAttachmentTypes.ARC_GRENADE.get(),0);p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.AIR_JUMPS.get(),0);
        p.setData(ModAttachmentTypes.LAST_AIR_JUMP.get(),p.level().getGameTime()-10);p.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),0L);GunItem.clearReloadSession(p);
        for(var slot:ArmorSlot.values())ArmorEquipment.set(p,slot,ItemStack.EMPTY);
        ArmorEquipment.set(p,ArmorSlot.GAUNTLET,ArmorItems.create("brave_titan",ArmorSlot.GAUNTLET,1,10,new Random(1)));
        var level=p.serverLevel();if(arena){
            var entities=new ArrayList<net.minecraft.world.entity.Entity>();level.getAllEntities().forEach(entities::add);entities.stream().filter(e->!(e instanceof net.minecraft.world.entity.player.Player)).forEach(net.minecraft.world.entity.Entity::discard);
            level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
            for(int x=-8;x<=8;x++)for(int z=-12;z<=8;z++){level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);for(int y=80;y<86;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);}
            // Real collision limits ascent so natural landing occurs while the replacement throw is active.
            for(int x=-1;x<=1;x++)for(int z=2;z<=4;z++)level.setBlock(new BlockPos(x,83,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
            for(int x=-2;x<=2;x++)for(int y=80;y<84;y++)level.setBlock(new BlockPos(x,y,-5),Blocks.SMOOTH_STONE.defaultBlockState(),2);
        }
        p.teleportTo(level,.5,80,3.5,180,0);p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);p.getFoodData().setFoodLevel(20);p.setHealth(p.getMaxHealth());
        if(target!=null)target.discard();target=new Zombie(EntityType.ZOMBIE,level);target.setNoAi(true);target.setPersistenceRequired();target.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(net.minecraft.world.item.Items.CARVED_PUMPKIN));target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);target.setHealth(200);target.setPos(.5,80,-3.5);level.addFreshEntity(target);
        for(var other:p.server.getPlayerList().getPlayers())if(other!=p){other.setGameMode(GameType.CREATIVE);other.setInvulnerable(true);other.getAbilities().flying=false;other.onUpdateAbilities();other.getInventory().clearContent();for(var slot:ArmorSlot.values())ArmorEquipment.set(other,slot,ItemStack.EMPTY);other.teleportTo(level,4.5,80,3.5,90,0);}
        var stack=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:weapon_1946491241_gun")));((GunItem)stack.getItem()).initializeStoredComponents(stack);ShotContext.ensureWeaponId(stack);stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),WeaponPerkData.empty());stack.set(ModDataComponents.GUN_AMMO.get(),1);stack.set(ModDataComponents.GUN_RESERVE.get(),4);weaponInstance=ShotContext.weaponId(stack);p.getInventory().selected=0;p.getInventory().setItem(0,stack);p.inventoryMenu.broadcastChanges();GuardianMovementEvents.sync(p,"");GuardianAbilities.sync(p);serverState=snapshot(p);fixtureReady=true;
    }
    private static void hook(Minecraft mc){if(hooked||mc.getConnection()==null)return;hooked=true;var channel=mc.getConnection().getConnection().channel();channel.eventLoop().execute(()->channel.pipeline().addBefore("packet_handler","guardian_lift_throw_readonly",new ChannelDuplexHandler(){
        private void observe(Object message,String dir){Object payload=message instanceof ClientboundCustomPayloadPacket p?p.payload():message instanceof ServerboundCustomPayloadPacket p?p.payload():null;
            if(payload instanceof GuardianActionPacket p)wire.add(new Wire(stage,dir,System.nanoTime(),"action",p));
            else if(payload instanceof GuardianJumpPacket)wire.add(new Wire(stage,dir,System.nanoTime(),"jump_request",null));
            else if(payload instanceof AbilityRequestPacket)wire.add(new Wire(stage,dir,System.nanoTime(),"ability_request",null));}
        @Override public void channelRead(ChannelHandlerContext c,Object m)throws Exception{observe(m,"S2C");super.channelRead(c,m);}
        @Override public void write(ChannelHandlerContext c,Object m,ChannelPromise promise)throws Exception{observe(m,"C2S");super.write(c,m,promise);}
    }));}
    private static AbstractClientPlayer owner(Minecraft mc){if(control==null||mc.level==null)return null;for(var p:mc.level.players())if(p.getUUID().equals(control.owner()))return p;return null;}
    private static View view(Minecraft mc){var p=owner(mc);if(p==null)return null;var m=GuardianActionClient.motion(p);
        var layer=dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess.getPlayerAssociatedData(p).get(com.atlanticpho.destiny2mod.compat.playeranimator.animation.GuardianLocomotionAnimation.ID);
        boolean active=layer instanceof dev.kosmx.playerAnim.api.layered.ModifierLayer<?> l&&l.getAnimation() instanceof com.atlanticpho.destiny2mod.compat.playeranimator.animation.GuardianLocomotionAnimation a&&a.isActive();
        var client=p==mc.player?IClientPlayerGunOperator.fromLocalPlayer(mc.player):null;String source=client==null?"remote_not_exposed":TimelessAPI.getGunDisplay(p.getMainHandItem()).map(d->d.getAnimationStateMachine() instanceof com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine sm?sm.currentSourceAction():"different").orElse("missing");
        return new View(mc.level.getGameTime(),stage,p.getId(),GuardianActionClient.actionKind(p),m==null?-1:m.start(),m==null?0:m.duration(),m==null?"":m.definition().clip(),mc.options.getCameraType().name(),GuardianActionClient.motionFrame(p,0)!=null,active,p.onGround(),p.getX(),p.getY(),p.getZ(),ShotContext.weaponId(p.getMainHandItem()),source,client!=null&&client.getDataHolder().clientReloading,client!=null&&client.getDataHolder().clientStateLock);}
    private static boolean clean(Minecraft mc){var v=view(mc);return v!=null&&v.action()==0&&!v.motionActive();}
    private static GuardianActionPacket received(int kind){return wire.stream().filter(w->w.stage()==stage&&w.direction().equals("S2C")&&w.action()!=null&&w.action().entityId()==control.ownerEntity()&&w.action().action()==kind).map(Wire::action).findFirst().orElse(null);}
    @SubscribeEvent public static void playerRendered(RenderPlayerEvent.Post e){if(!active()||finished||control==null||!e.getEntity().getUUID().equals(control.owner()))return;var m=e.getRenderer().getModel();pose=new Pose(frames,e.getEntity().level().getGameTime(),stage,m.leftArm.xRot,m.leftArm.yRot,m.leftArm.zRot,m.rightArm.xRot,m.rightArm.yRot,m.rightArm.zRot,m.body.xRot,m.leftLeg.xRot,m.rightLeg.xRot);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void fov(ViewportEvent.ComputeFov e){if(!active()||finished)return;if(e.usedConfiguredFov())worldFov=e.getFOV();else handFov=e.getFOV();}
    private static void request(String label,int kind){if(capture==null)capture=new Capture(label,stage,frames,kind);}
    @SubscribeEvent public static void render(RenderFrameEvent.Post e){if(!active()||finished)return;frames++;if(capture==null||frames<capture.frame()+2)return;var mc=Minecraft.getInstance();try{
        var v=Objects.requireNonNull(view(mc));if(capture.label().contains("landed-active")&&!v.grounded())return;check(v.stage()==capture.stage()&&v.action()==capture.action(),"capture actual phase/action "+capture.label());
        if(capture.action()==6)check(v.motionActive()&&v.layerActive(),"actual Guardian layer remains active "+capture.label());
        var file=output.resolve(runId+"-"+(HOST?"host":"observer")+"-"+capture.label()+".png");try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(file);}captures.add(file.toString());captureViews.add(v);capturePoses.add(pose!=null&&pose.stage()==stage&&v.time()-pose.time()<=2?pose:null);
        var hand=new LinkedHashMap<String,Object>();hand.put("stage",stage);hand.put("label",capture.label());hand.put("hand_fov",handFov);hand.put("world_fov",worldFov);hand.put("camera",v.camera());hand.put("frame",GuardianPoseSockets.frame());
        if(HOST&&stage==1&&capture.action()==6){check(Math.abs(handFov-70)<.001,"actual postfix incoming pulse hand lens in multiplayer");
            GuardianPoseSockets.current(mc.player,GuardianPoseSockets.View.FIRST_PERSON,GuardianPoseSockets.Socket.LEFT_HAND).ifPresent(s->{var p=s.cameraPosition();hand.put("actual_hand_camera",new double[]{p.x,p.y,p.z});});}
        captureHandEvidence.add(hand);if(capture.label().contains("early-active"))capturedEarly=true;else if(capture.label().contains("landed-active"))capturedLanded=true;else capturedClean=true;capture=null;
    }catch(Throwable t){finish(mc,t);}}
    private static void keys(Minecraft mc,boolean jump){mc.options.keyJump.setDown(jump);mc.options.keyUp.setDown(false);mc.options.keyDown.setDown(false);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);mc.options.keyShift.setDown(false);mc.options.keySprint.setDown(false);mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);}
    private static boolean ack(String state)throws Exception{var a=read(SHARED.resolve("observer-ack.json"),Ack.class);return a!=null&&a.runId().equals(runId)&&a.stage()==stage&&a.state().equals(state);}
    private static void begin(Minecraft mc,int next)throws Exception{keys(mc,false);stage=next;age=0;submitted=liftRequested=throwRequested=false;capturedEarly=capturedLanded=capturedClean=landedDuringCast=released=finalPublished=false;fixtureReady=false;pose=null;control=new Control(runId,stage,mc.player.getUUID(),mc.player.getId());write(SHARED.resolve("control.json"),control);if(stage<=2)server(mc,p->prepare(p,false));else fixtureReady=true;}
    private static void host(Minecraft mc)throws Exception{
        if(!prepared){if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null||mc.getOverlay()!=null)return;prepared=true;runId="lift-throw-"+System.currentTimeMillis();output=mc.gameDirectory.toPath().resolve("lift-throw-evidence");Files.createDirectories(output);
            check(com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled(),"optional PlayerAnimator actually installed");var game=mc.gameDirectory.toPath().toAbsolutePath().normalize();check(game.equals(Path.of("E:/destiny2mod-workspace/validation/runs/guardian-lift-throw-host").toAbsolutePath().normalize()),"isolated host directory");check(mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().startsWith(game.resolve("saves")),"isolated copied world");
            mc.setScreen(null);mc.options.fov().set(70);mc.options.bobView().set(false);server(mc,p->{prepare(p,true);p.server.setUsesAuthentication(false);});mc.getSingleplayerServer().setUsesAuthentication(false);check(mc.getSingleplayerServer().publishServer(GameType.CREATIVE,false,25583),"isolated LAN published");control=new Control(runId,0,mc.player.getUUID(),mc.player.getId());write(SHARED.resolve("control.json"),control);hook(mc);return;}
        if(serverFailure!=null)throw new IllegalStateException("Server fixture failed",serverFailure);if(mc.player==null||mc.level==null)return;server(mc,p->serverState=snapshot(p));var state=serverState;if(state!=null)snapshots.add(state);
        if(stage==0){if(state==null||state.players()!=2)return;if(!observerPositioned){observerPositioned=true;server(mc,p->{for(var q:p.server.getPlayerList().getPlayers())if(q!=p){q.setGameMode(GameType.CREATIVE);q.setInvulnerable(true);q.getAbilities().flying=false;q.onUpdateAbilities();q.getInventory().clearContent();q.teleportTo(p.serverLevel(),4.5,80,3.5,90,0);}});return;}if(!ack("ready"))return;check(state.players()==2,"two actual distinct LAN players");begin(mc,1);return;}
        if(stage==3){var r=read(SHARED.resolve("observer-result.json"),JsonObject.class);if(r!=null&&r.get("run_id").getAsString().equals(runId)){check(r.get("passed").getAsBoolean(),"observer actual captures completed");finish(mc,null);}return;}
        if(!fixtureReady||state==null)return;mc.setScreen(null);mc.options.setCameraType(stage==1?CameraType.FIRST_PERSON:CameraType.THIRD_PERSON_BACK);
        if(!submitted){keys(mc,false);if(!ack("ready")||age<55||!weaponInstance.equals(ShotContext.weaponId(mc.player.getMainHandItem()))||!mc.player.onGround())return;submitted=true;age=0;return;}
        keys(mc,age==1);var v=view(mc);if(v!=null)views.add(v);
        if(!liftRequested&&age>=2&&!mc.player.onGround()&&mc.player.getY()>80.02){NetworkHandler.sendToServer(new GuardianJumpPacket());liftRequested=true;inputs.add(Map.of("stage",stage,"time",mc.level.getGameTime(),"input","real GuardianJump C2S after physical jump","y",mc.player.getY()));}
        if(!throwRequested&&v.action()==5&&mc.player.verticalCollision&&!mc.player.onGround()&&state.lift()>0){NetworkHandler.sendToServer(new AbilityRequestPacket(1));throwRequested=true;inputs.add(Map.of("stage",stage,"time",mc.level.getGameTime(),"input","real grenade C2S after natural ceiling collision","y",mc.player.getY(),"lift",state.lift()));}
        if(liftRequested&&!throwRequested&&age>35)throw new IllegalStateException("No real airborne ceiling collision/lift observed: "+state+" client="+v);
        if(throwRequested&&state.busy()>0&&state.lift()==0&&state.grounded()&&received(GuardianActionPacket.STOP_LIFT)!=null){landedDuringCast=true;write(SHARED.resolve("landing.json"),Map.of("runId",runId,"stage",stage,"time",state.time(),"busy",state.busy()));}
        if(throwRequested&&state.grenades()>0)released=true;
        if(v.action()==6){long elapsed=v.time()-v.start();if(!capturedEarly&&elapsed>=5&&elapsed<10)request("case"+stage+"-early-active",6);
            if(capturedEarly&&!capturedLanded&&landedDuringCast&&state.lift()==0&&state.grounded()&&v.grounded()&&received(GuardianActionPacket.STOP_LIFT)!=null&&elapsed>=12&&elapsed<21)request("case"+stage+"-landed-active",6);}
        if(capture!=null||age<170||!clean(mc)||state.busy()!=0||state.lift()!=0||state.grenades()!=0||!"idle".equals(v.sourceAction())||v.reloading()||v.stateLock())return;
        check(capturedEarly&&capturedLanded,"both actual active captures retained through natural landing stage "+stage);check(landedDuringCast&&released,"actual grounded stop occurs during a real server throw with real release stage "+stage);
        var lift=received(5);var throwing=received(6);var stop=received(GuardianActionPacket.STOP_LIFT);check(lift!=null&&throwing!=null&&stop!=null&&stop.start()==lift.start(),"actual stop targets original lift start stage "+stage);check(state.cooldown()>0&&state.cooldown()<900,"natural finish retains spent grenade budget stage "+stage);
        if(!finalPublished){write(SHARED.resolve("host-final.json"),new FinalReady(runId,stage,state.time(),state.cooldown(),state.grenades(),landedDuringCast,released));finalPublished=true;}
        if(!ack("clean"))return;if(!capturedClean){request("case"+stage+"-clean",0);return;}begin(mc,stage+1);
    }
    private static void observer(Minecraft mc)throws Exception{var next=read(SHARED.resolve("control.json"),Control.class);if(next==null)return;control=next;runId=next.runId();stage=next.stage();if(mc.player==null||mc.level==null||mc.getOverlay()!=null)return;
        if(!prepared){prepared=true;output=mc.gameDirectory.toPath().resolve("lift-throw-evidence");Files.createDirectories(output);check(com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled(),"optional PlayerAnimator actually installed");check(!mc.player.getUUID().equals(control.owner()),"distinct actual observer UUID");hook(mc);}
        var p=owner(mc);if(p==null)return;mc.setScreen(null);mc.options.setCameraType(CameraType.FIRST_PERSON);keys(mc,false);
        if(lastStage!=stage){lastStage=stage;age=0;capturedEarly=capturedLanded=capturedClean=observerAcked=false;pose=null;write(SHARED.resolve("observer-ack.json"),new Ack(runId,stage,"ready"));}
        if(stage==0)return;if(stage==3){finish(mc,null);return;}var v=view(mc);views.add(v);if(capture!=null)return;
        if(v.action()==6){long elapsed=v.time()-v.start();if(!capturedEarly&&elapsed>=5&&elapsed<10){request("case"+stage+"-early-active",6);return;}
            if(capturedEarly&&!capturedLanded&&received(GuardianActionPacket.STOP_LIFT)!=null&&v.grounded()&&elapsed>=12&&elapsed<21){request("case"+stage+"-landed-active",6);return;}}
        var ready=read(SHARED.resolve("host-final.json"),FinalReady.class);if(ready==null||!ready.runId().equals(runId)||ready.stage()!=stage||v.time()<ready.time()||!clean(mc))return;
        check(capturedEarly&&capturedLanded,"remote actual action retained after lift stop stage "+stage);check(ready.landedDuringCast()&&ready.released()&&ready.grenades()==0,"authoritative natural release and final cleanup handshake stage "+stage);
        var lift=received(5);var stop=received(GuardianActionPacket.STOP_LIFT);check(lift!=null&&stop!=null&&lift.start()==stop.start(),"remote receives exact original lift stop target stage "+stage);
        if(!capturedClean){request("case"+stage+"-clean",0);return;}if(!observerAcked){observerAcked=true;write(SHARED.resolve("observer-ack.json"),new Ack(runId,stage,"clean"));}
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){if(!active()||finished)return;var mc=Minecraft.getInstance();try{mc.noRender=false;mc.options.pauseOnLostFocus=false;mc.options.renderDistance().set(3);mc.options.framerateLimit().set(30);if(++total>7000||++age>2500)throw new IllegalStateException("Lift throw timeout stage="+stage+" state="+serverState);if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}if(mc.screen instanceof net.minecraft.client.gui.screens.DisconnectedScreen)throw new IllegalStateException("Test LAN disconnected");if(HOST)host(mc);else observer(mc);}catch(Throwable t){finish(mc,t);}}
    @SubscribeEvent public static void initialEntities(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e){if(HOST&&!prepared&&!e.getLevel().isClientSide&&!(e.getEntity() instanceof net.minecraft.world.entity.player.Player)&&e.getLevel() instanceof net.minecraft.server.level.ServerLevel l&&l.getServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().startsWith(Path.of("E:/destiny2mod-workspace/validation/runs/guardian-lift-throw-host/saves")))e.setCanceled(true);}
    private static void finish(Minecraft mc,Throwable error){if(finished)return;finished=true;try{if(output==null){output=mc.gameDirectory.toPath().resolve("lift-throw-evidence");Files.createDirectories(output);}if(runId==null)runId="lift-throw-failed-"+System.currentTimeMillis();var r=new LinkedHashMap<String,Object>();r.put("run_id",runId);r.put("role",HOST?"host":"observer");r.put("time_utc",Instant.now().toString());r.put("passed",error==null);r.put("error",error==null?null:error.toString());r.put("stage",stage);r.put("checks",checks);r.put("server_snapshots",snapshots);r.put("views",views);r.put("capture_views",captureViews);r.put("capture_rendered_poses",capturePoses);r.put("capture_hand_evidence",captureHandEvidence);r.put("captures",captures);r.put("wire",new ArrayList<>(wire));r.put("inputs",inputs);r.put("player_animator_installed",com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled());r.put("player_animator_version",net.neoforged.fml.ModList.get().getModContainerById("playeranimator").map(m->m.getModInfo().getVersion().toString()).orElse("absent"));r.put("weapon","destiny2mod:weapon_1946491241_gun");r.put("new_weapon_export_performed",false);r.put("native_skill_animation_verified",false);r.put("synthetic_ground_or_stop_used",false);r.put("scope","existing manual Arc lift/throw actual LAN, real C2S and natural collision/landing; owner FP/TP and remote, no native conversion claim");write(output.resolve(runId+"-"+(HOST?"host":"observer")+".json"),r);if(!HOST)write(SHARED.resolve("observer-result.json"),r);}catch(Throwable t){Destiny2Mod.LOGGER.error("[GuardianLiftThrowClientSmoke] receipt write failed",t);}if(error==null)Destiny2Mod.LOGGER.info("[GuardianLiftThrowClientSmoke] PASS role={} stage={} captures={}",HOST?"host":"observer",stage,captures.size());else Destiny2Mod.LOGGER.error("[GuardianLiftThrowClientSmoke] FAIL role="+(HOST?"host":"observer")+" stage="+stage,error);mc.stop();}
    private GuardianLiftThrowClientSmoke(){}
}
