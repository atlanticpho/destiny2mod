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
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Opt-in two real clients. Fixture writes never substitute for production C2S or S2C. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class GuardianLifecycleClientSmoke {
    private record Control(String runId,int stage,UUID owner,int ownerEntity,String label){}
    private record Ack(String runId,int stage,String state){}
    private record Inbound(long nanoTime,int stage,GuardianActionPacket packet){}
    private record ServerState(int stage,long time,String dimension,int playerIdentity,int playerEntity,boolean alive,boolean replacement,int busy,int cast,int grenadeCooldown,int classCooldown,int grenades,int barriers,float targetHealth,GuardianElement element,int players){}
    private record LifecycleEvent(int stage,long time,String event,int entity,int identity,String dimension,int busy,int cast){}
    private record Outbound(long nanoTime,int stage,String action){}
    private record View(long time,int stage,int entity,int identity,String dimension,boolean alive,String screen,int action,long start,int duration,String clip,String camera,boolean motionActive,int clientGrenades,int clientBarriers,boolean actionLayerActive){}
    private record RenderedPose(long time,int stage,float leftArmX,float leftArmY,float leftArmZ,float rightArmX,float rightArmY,float rightArmZ,float bodyX,float bodyY,float bodyZ){}
    private record CaptureRequest(String label,int stage,long frame,int expectedKind){}
    private static final Gson gson=new GsonBuilder().setPrettyPrinting().create();
    private static final Path shared=Path.of("E:/destiny2mod-workspace/validation/runs/guardian-lifecycle-client-smoke/control");
    private static final List<String> checks=new ArrayList<>(),captures=new ArrayList<>();
    private static final List<ServerState> snapshots=new ArrayList<>();
    private static final List<View> views=new ArrayList<>(),captureViews=new ArrayList<>();
    private static final List<RenderedPose> capturePoses=new ArrayList<>();
    private static RenderedPose renderedPose;
    private static final ConcurrentLinkedQueue<Inbound> inbound=new ConcurrentLinkedQueue<>();
    private static final ConcurrentLinkedQueue<Outbound> outbound=new ConcurrentLinkedQueue<>();
    private static final ConcurrentLinkedQueue<LifecycleEvent> lifecycle=new ConcurrentLinkedQueue<>();
    private static volatile ServerPlayer previousServerPlayer;
    private static Object previousClientPlayer;
    private static volatile boolean deathWatch,deathKilled,dimensionWatch,dimensionMoved,trackingWatch;
    private static volatile long trackingStart=-1;
    private static volatile boolean viewerMovedOut,viewerMovedBack;
    private static boolean respawnClicked,identityRecorded;
    private static long respawnAge,dimensionAge;
    private static Object previousClientLevel;
    private static AbstractClientPlayer previousObserverActor;
    private static volatile ServerState serverState;
    private static volatile Throwable serverFailure;
    private static volatile boolean fixtureReady;
    private static volatile int stage;
    private static Control control;
    private static int age,total,lastStage=-1;
    private static long frames;
    private static String runId;
    private static Path output;
    private static boolean prepared,hooked,submitted,finished,capturedActive,capturedClean,capturedDeployed,observerPositioned;
    private static CaptureRequest capture;
    private static Zombie target;
    private static final boolean host="host".equals(System.getProperty("destiny2mod.guardianLifecycleClientSmoke"));
    private static boolean active(){return host||"observer".equals(System.getProperty("destiny2mod.guardianLifecycleClientSmoke"));}
    private static void check(boolean condition,String message){if(!condition)throw new IllegalStateException(message);checks.add(message);}
    private static <T>T read(Path file,Class<T> type)throws Exception{return Files.exists(file)?gson.fromJson(Files.readString(file),type):null;}
    private static void write(Path file,Object value)throws Exception{
        Files.createDirectories(file.getParent());var tmp=file.resolveSibling(file.getFileName()+".tmp");Files.writeString(tmp,gson.toJson(value));
        Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);
    }
    private static void server(Minecraft mc,java.util.function.Consumer<ServerPlayer> task){
        var server=mc.getSingleplayerServer();var id=mc.player.getUUID();server.execute(()->{try{task.accept(Objects.requireNonNull(server.getPlayerList().getPlayer(id)));}catch(Throwable error){serverFailure=error;}});
    }
    private static ServerState snapshot(ServerPlayer p){
        int grenades=0,barriers=0;for(var loaded:p.server.getAllLevels())for(var e:loaded.getAllEntities()){
            if(e instanceof PulseGrenadeEntity)grenades++;
            if(e instanceof BarricadeEntity b&&p.getUUID().equals(b.owner))barriers++;
        }
        return new ServerState(stage,p.level().getGameTime(),p.level().dimension().location().toString(),System.identityHashCode(p),p.getId(),p.isAlive(),previousServerPlayer!=null&&p!=previousServerPlayer,p.getData(ModAttachmentTypes.ARC_BUSY.get()),p.getData(ModAttachmentTypes.ABILITY_CAST.get()),
            p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get()),p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get()),grenades,barriers,target==null?-1:target.getHealth(),GuardianLoadouts.current(p).element(),p.server.getPlayerCount());
    }
    private static void prepareFixture(ServerPlayer p,boolean arena){
        GuardianAbilities.cancel(p);p.setGameMode(GameType.CREATIVE);p.setInvulnerable(true);p.getAbilities().flying=false;p.onUpdateAbilities();p.getInventory().clearContent();
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.TITAN,GuardianElement.ARC));
        p.setData(ModAttachmentTypes.ARC_GRENADE.get(),0);p.setData(ModAttachmentTypes.THRUSTER.get(),false);p.setData(ModAttachmentTypes.RALLY_BARRICADE.get(),false);
        p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),0);
        var level=p.serverLevel();
        if(arena){
            // This copy contains showcase NPCs holding very large guns. They are outside this
            // empty-hand Guardian regression; retire only entities in this isolated fixture.
            var existing=new ArrayList<net.minecraft.world.entity.Entity>();level.getAllEntities().forEach(existing::add);
            existing.stream().filter(e->!(e instanceof net.minecraft.world.entity.player.Player)).forEach(net.minecraft.world.entity.Entity::discard);
            level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DO_IMMEDIATE_RESPAWN).set(false,p.server);level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
            for(int x=-10;x<=10;x++)for(int z=-10;z<=10;z++){
                level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
                for(int y=80;y<86;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
            }
            for(int x=-2;x<=2;x++)for(int y=80;y<84;y++)level.setBlock(new BlockPos(x,y,-5),Blocks.SMOOTH_STONE.defaultBlockState(),2);
        }
        p.teleportTo(level,.5,80,3.5,180,0);p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        p.setRespawnPosition(net.minecraft.world.level.Level.OVERWORLD,new BlockPos(0,80,3),180,true,false);
        if(target!=null)target.discard();target=new Zombie(EntityType.ZOMBIE,level);target.setNoAi(true);target.setPersistenceRequired();
        target.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CARVED_PUMPKIN));
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);target.setHealth(200);target.setPos(.5,80,-3.5);level.addFreshEntity(target);
        for(var observer:p.server.getPlayerList().getPlayers())if(observer!=p){
            observer.setGameMode(GameType.CREATIVE);observer.setInvulnerable(true);observer.getAbilities().flying=false;observer.onUpdateAbilities();
            observer.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);observer.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);
            observer.teleportTo(level,3.5,80,5.5,124,0);observer.getInventory().clearContent();
        }
        GuardianMovementEvents.sync(p,"");GuardianAbilities.sync(p);serverState=snapshot(p);fixtureReady=true;
    }
    private static void installHook(Minecraft mc){
        if(hooked||mc.getConnection()==null)return;hooked=true;
        var channel=mc.getConnection().getConnection().channel();channel.eventLoop().execute(()->channel.pipeline().addBefore("packet_handler","guardian_lifecycle_readonly",new ChannelDuplexHandler(){
            @Override public void channelRead(ChannelHandlerContext context,Object message)throws Exception{
                if(message instanceof ClientboundCustomPayloadPacket packet&&packet.payload() instanceof GuardianActionPacket action)
                    inbound.add(new Inbound(System.nanoTime(),stage,action));
                super.channelRead(context,message);
            }
            @Override public void write(ChannelHandlerContext context,Object message,ChannelPromise promise)throws Exception{
                if(message instanceof net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket packet&&packet.payload() instanceof AbilityRequestPacket request)
                    outbound.add(new Outbound(System.nanoTime(),stage,"ABILITY_REQUEST:"+request.slot()));
                if(message instanceof net.minecraft.network.protocol.game.ServerboundClientCommandPacket command)
                    outbound.add(new Outbound(System.nanoTime(),stage,command.getAction().name()));
                super.write(context,message,promise);
            }
        }));
    }
    private static AbstractClientPlayer owner(Minecraft mc){
        if(control==null||mc.level==null)return null;for(var p:mc.level.players())if(p.getUUID().equals(control.owner()))return p;return null;
    }
    private static View view(Minecraft mc){
        var p=owner(mc);if(p==null)return new View(mc.level.getGameTime(),stage,-1,0,mc.level.dimension().location().toString(),false,mc.screen==null?"none":mc.screen.getClass().getSimpleName(),0,-1,0,"",mc.options.getCameraType().name(),false,0,(int)java.util.stream.StreamSupport.stream(mc.level.entitiesForRendering().spliterator(),false).filter(e->e instanceof BarricadeEntity).count(),false);var motion=GuardianActionClient.motion(p);
        int grenades=0,barriers=0;for(var entity:mc.level.entitiesForRendering()){if(entity instanceof PulseGrenadeEntity)grenades++;if(entity instanceof BarricadeEntity)barriers++;}
        var layer=dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess.getPlayerAssociatedData(p).get(com.atlanticpho.destiny2mod.compat.playeranimator.animation.GuardianLocomotionAnimation.ID);
        boolean layerActive=layer instanceof dev.kosmx.playerAnim.api.layered.ModifierLayer<?> modifier
            &&modifier.getAnimation() instanceof com.atlanticpho.destiny2mod.compat.playeranimator.animation.GuardianLocomotionAnimation action&&action.isActive();
        return new View(mc.level.getGameTime(),stage,p.getId(),System.identityHashCode(p),mc.level.dimension().location().toString(),p.isAlive(),mc.screen==null?"none":mc.screen.getClass().getSimpleName(),GuardianActionClient.actionKind(p),motion==null?-1:motion.start(),motion==null?0:motion.duration(),
            motion==null?"":motion.definition().clip(),mc.options.getCameraType().name(),GuardianActionClient.motionFrame(p,0)!=null,grenades,barriers,layerActive);
    }
    @SubscribeEvent public static void renderedPlayer(RenderPlayerEvent.Post event){
        if(!active()||finished||control==null||!event.getEntity().getUUID().equals(control.owner()))return;
        var model=event.getRenderer().getModel();renderedPose=new RenderedPose(event.getEntity().level().getGameTime(),stage,
            model.leftArm.xRot,model.leftArm.yRot,model.leftArm.zRot,model.rightArm.xRot,model.rightArm.yRot,model.rightArm.zRot,model.body.xRot,model.body.yRot,model.body.zRot);
    }
    private static boolean clean(Minecraft mc){var p=owner(mc);return p==null||GuardianActionClient.actionKind(p)==0&&GuardianActionClient.motionFrame(p,0)==null;}
    private static void requestCapture(String label,int expectedKind){if(capture==null)capture=new CaptureRequest(label,stage,frames,expectedKind);}
    @SubscribeEvent public static void render(RenderFrameEvent.Post event){
        if(!active()||finished)return;frames++;var request=capture;if(request==null||frames<request.frame()+2)return;
        var mc=Minecraft.getInstance();
        try{
            var v=Objects.requireNonNull(view(mc));if(v.stage()!=request.stage()||v.action()!=request.expectedKind())throw new IllegalStateException("Capture phase/action changed: "+request+" actual="+v);
            if(request.expectedKind()>0)check(v.motionActive()&&v.actionLayerActive(),"actual Guardian animation layer active at rendered capture stage "+stage);
            var file=output.resolve(runId+"-"+(host?"host":"observer")+"-"+request.label()+".png");
            try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(file);}captures.add(file.toString());captureViews.add(v);
            capturePoses.add(renderedPose!=null&&renderedPose.stage()==stage&&v.time()-renderedPose.time()<=2?renderedPose:null);
            if(request.label().endsWith("active"))capturedActive=true;else if(request.label().endsWith("deployed"))capturedDeployed=true;else capturedClean=true;
            capture=null;
        }catch(Throwable error){finish(mc,error);}
    }
    private static String label(int value){return switch(value){
        case 1->"grenade-death";case 2->"grenade-after-respawn";case 3->"barricade-death";
        case 4->"barricade-after-respawn";case 5->"dimension-during-grenade";case 6->"tracking-reentry";default->"finished";};}
    private static boolean hasCapture(String label){return captures.stream().anyMatch(p->p.endsWith("-"+label+".png"));}
    private static void begin(Minecraft mc,int next)throws Exception{
        stage=next;age=0;submitted=false;capturedActive=capturedClean=capturedDeployed=false;fixtureReady=false;
        respawnClicked=identityRecorded=false;deathWatch=deathKilled=dimensionWatch=dimensionMoved=trackingWatch=false;
        viewerMovedOut=viewerMovedBack=false;if(next<7)trackingStart=-1;respawnAge=dimensionAge=-1;
        previousClientPlayer=mc.player;previousClientLevel=mc.level;
        control=new Control(runId,stage,mc.player.getUUID(),mc.player.getId(),label(stage));
        if(stage==5){fixtureReady=true;}
        else if(stage<7)server(mc,p->{
            if(stage==6){
                var overworld=Objects.requireNonNull(p.server.getLevel(net.minecraft.world.level.Level.OVERWORLD));
                p.changeDimension(new net.minecraft.world.level.portal.DimensionTransition(overworld,new net.minecraft.world.phys.Vec3(.5,80,3.5),net.minecraft.world.phys.Vec3.ZERO,180,0,net.minecraft.world.level.portal.DimensionTransition.DO_NOTHING));
            }
            prepareFixture(p,false);
            if(stage==1||stage==3){p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(false);p.setHealth(p.getMaxHealth());p.getFoodData().setFoodLevel(20);}
            if(stage==5)throw new IllegalStateException("Dimension test must preserve the existing barrier and budget");
        });else fixtureReady=true;
        write(shared.resolve("control.json"),control);
    }
    private static boolean ack(String state)throws Exception{var a=read(shared.resolve("observer-ack.json"),Ack.class);return a!=null&&a.runId().equals(runId)&&a.stage()==stage&&a.state().equals(state);}
    private static boolean received(int action){return inbound.stream().anyMatch(p->p.stage()==stage&&p.packet().entityId()==control.ownerEntity()&&p.packet().action()==action);}
    private static boolean event(String name){return lifecycle.stream().anyMatch(e->e.stage()==stage&&e.event().equals(name));}
    private static void trace(ServerPlayer p,String name){lifecycle.add(new LifecycleEvent(stage,p.level().getGameTime(),name,p.getId(),System.identityHashCode(p),p.level().dimension().location().toString(),p.getData(ModAttachmentTypes.ARC_BUSY.get()),p.getData(ModAttachmentTypes.ABILITY_CAST.get())));}
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGHEST)
    public static void beforeServerPlayer(net.neoforged.neoforge.event.tick.PlayerTickEvent.Pre event){
        if(!host||finished||control==null||!(event.getEntity() instanceof ServerPlayer p)||!p.getUUID().equals(control.owner()))return;
        try{
            if(deathWatch&&p.isAlive()&&(stage==1?p.getData(ModAttachmentTypes.ARC_BUSY.get())>0:p.getData(ModAttachmentTypes.ABILITY_CAST.get())>0)){
                deathWatch=false;previousServerPlayer=p;trace(p,"cast-before-real-death");
                p.hurt(p.damageSources().genericKill(),Float.MAX_VALUE);
                if(p.isAlive())throw new IllegalStateException("Real fatal damage did not kill the owner");
                deathKilled=true;trace(p,"owner-really-dead");serverState=snapshot(p);
            }
            if(dimensionWatch&&p.getData(ModAttachmentTypes.ARC_BUSY.get())>0){
                dimensionWatch=false;trace(p,"cast-before-real-dimension");
                var other=Objects.requireNonNull(p.server.getLevel(net.minecraft.world.level.Level.NETHER));
                for(int x=-2;x<=2;x++)for(int z=-2;z<=6;z++){
                    other.getChunk(x>>4,z>>4);other.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
                    for(int y=80;y<85;y++)other.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
                }
                var oldLevel=p.level();
                p.changeDimension(new net.minecraft.world.level.portal.DimensionTransition(other,new net.minecraft.world.phys.Vec3(.5,80,3.5),net.minecraft.world.phys.Vec3.ZERO,180,0,net.minecraft.world.level.portal.DimensionTransition.DO_NOTHING));
                if(p.level()==oldLevel)throw new IllegalStateException("Actual dimension transition failed");
                dimensionMoved=true;trace(p,"owner-actually-transferred");serverState=snapshot(p);
            }
            if(trackingWatch){
                var packet=GuardianAbilities.trackingAction(p);
                if(packet!=null){
                    if(trackingStart<0){trackingStart=packet.start();trace(p,"tracking-original-cast");}
                    long elapsed=p.level().getGameTime()-trackingStart;
                    for(var viewer:p.server.getPlayerList().getPlayers())if(viewer!=p){
                        if(elapsed>=3&&!viewerMovedOut){viewerMovedOut=true;viewer.teleportTo(p.serverLevel(),256.5,80,3.5,180,0);trace(p,"viewer-moved-out");}
                        else if(elapsed>=9&&viewerMovedOut&&!viewerMovedBack){viewerMovedBack=true;viewer.teleportTo(p.serverLevel(),3.5,80,5.5,124,0);trace(p,"viewer-moved-back");}
                    }
                }
            }
        }catch(Throwable error){serverFailure=error;}
    }
    @SubscribeEvent public static void respawned(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent event){
        if(host&&control!=null&&event.getEntity() instanceof ServerPlayer p&&p.getUUID().equals(control.owner()))trace(p,"real-player-respawn-event");
    }
    @SubscribeEvent public static void changedDimension(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent event){
        if(host&&control!=null&&event.getEntity() instanceof ServerPlayer p&&p.getUUID().equals(control.owner()))trace(p,"real-player-dimension-event:"+event.getFrom().location()+"->"+event.getTo().location());
    }
    @SubscribeEvent public static void stoppedTracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StopTracking event){
        if(host&&control!=null&&event.getTarget() instanceof ServerPlayer p&&p.getUUID().equals(control.owner()))trace(p,"real-stop-tracking");
    }
    @SubscribeEvent public static void startedTracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking event){
        if(host&&control!=null&&event.getTarget() instanceof ServerPlayer p&&p.getUUID().equals(control.owner()))trace(p,"real-start-tracking");
    }
    private static void hostTick(Minecraft mc)throws Exception{
        if(!prepared){
            if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null||mc.getOverlay()!=null)return;
            prepared=true;runId="lifecycle-"+System.currentTimeMillis();output=mc.gameDirectory.toPath().resolve("lifecycle-evidence");Files.createDirectories(output);
            check(com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled(),"existing optional PlayerAnimator is loaded for actual third-person pose verification");
            var game=mc.gameDirectory.toPath().toAbsolutePath().normalize();
            check(game.equals(Path.of("E:/destiny2mod-workspace/validation/runs/guardian-lifecycle-host").toAbsolutePath().normalize()),"host uses isolated game directory");
            check(mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().startsWith(game.resolve("saves")),"host uses isolated world copy");
            mc.setScreen(null);server(mc,p->{prepareFixture(p,true);p.server.setUsesAuthentication(false);});
            mc.getSingleplayerServer().setUsesAuthentication(false);
            check(mc.getSingleplayerServer().publishServer(GameType.CREATIVE,false,Integer.getInteger("destiny2mod.guardianLifecycleTestPort",25580)),"isolated integrated server published LAN");
            control=new Control(runId,0,mc.player.getUUID(),mc.player.getId(),"waiting-observer");write(shared.resolve("control.json"),control);installHook(mc);return;
        }
        if(serverFailure!=null)throw new IllegalStateException("Server fixture failed",serverFailure);
        if(mc.player==null||mc.level==null)return;if(age%2==0)server(mc,p->serverState=snapshot(p));
        if(age%100==0)write(output.resolve(runId+"-host-live.json"),Map.of("stage",stage,"age",age,"fixture_ready",fixtureReady,"submitted",submitted,"server",serverState,"view",view(mc)));
        if(stage==0){if(serverState==null||serverState.players()!=2)return;
            if(!observerPositioned){observerPositioned=true;server(mc,p->{for(var other:p.server.getPlayerList().getPlayers())if(other!=p){other.setGameMode(GameType.CREATIVE);other.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);other.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);other.getInventory().clearContent();other.teleportTo(p.serverLevel(),3.5,80,5.5,124,0);}});return;}
            if(!ack("ready"))return;check(serverState.players()==2,"two actual server players connected");begin(mc,1);return;}
        if(stage==7){
            var receipt=read(shared.resolve("observer-result.json"),JsonObject.class);if(receipt==null||!receipt.get("run_id").getAsString().equals(runId))return;
            check(receipt.get("passed").getAsBoolean(),"observer real lifecycle/tracking/capture checks passed");
            var observerPackets=receipt.getAsJsonArray("inbound_packets");
            for(int phase:new int[]{2,4,6})for(var packet:inbound){if(packet.stage()!=phase||packet.packet().action()==0)continue;
                check(java.util.stream.StreamSupport.stream(observerPackets.spliterator(),false).map(JsonElement::getAsJsonObject)
                    .anyMatch(o->o.get("stage").getAsInt()==phase&&o.getAsJsonObject("packet").get("action").getAsInt()==packet.packet().action()&&o.getAsJsonObject("packet").get("start").getAsLong()==packet.packet().start()&&o.getAsJsonObject("packet").get("duration").getAsInt()==packet.packet().duration()),"same action/start/duration reached owner and observer phase "+phase);
            }
            check(outbound.stream().filter(o->o.action().equals("PERFORM_RESPAWN")).count()==2,"two actual vanilla PERFORM_RESPAWN C2S packets observed");
            finish(mc,null);return;
        }
        if(!fixtureReady)return;
        if(!submitted){
            if(!ack("ready")||age<12)return;mc.setScreen(null);mc.options.setCameraType(CameraType.FIRST_PERSON);
            if(stage==1||stage==3){previousClientPlayer=mc.player;deathWatch=true;NetworkHandler.sendToServer(new AbilityRequestPacket(stage==1?1:0));}
            else if(stage==2)NetworkHandler.sendToServer(new AbilityRequestPacket(1));
            else if(stage==4)NetworkHandler.sendToServer(new AbilityRequestPacket(0));
            else if(stage==5){check(serverState.barriers()==1,"actual old-world deployed owner barrier exists before dimension test");previousClientPlayer=mc.player;previousClientLevel=mc.level;dimensionWatch=true;NetworkHandler.sendToServer(new AbilityRequestPacket(1));}
            else if(stage==6){trackingWatch=true;NetworkHandler.sendToServer(new AbilityRequestPacket(0));}
            submitted=true;age=0;return;
        }
        if(capture!=null)return;var v=view(mc);views.add(v);var s=serverState;if(s==null)return;
        if(stage==1||stage==3){
            if(!deathKilled)return;
            if(!respawnClicked){
                if(!(mc.screen instanceof net.minecraft.client.gui.screens.DeathScreen screen))return;
                if(!hasCapture(control.label()+"-death-clean")){requestCapture(control.label()+"-death-clean",0);return;}
                var text=net.minecraft.network.chat.Component.translatable("deathScreen.respawn").getString();
                var button=screen.children().stream().filter(c->c instanceof net.minecraft.client.gui.components.Button b&&b.getMessage().getString().equals(text)).map(c->(net.minecraft.client.gui.components.Button)c).findFirst().orElse(null);
                if(button==null||!button.active)return;
                check(screen.mouseClicked(button.getX()+button.getWidth()/2.0,button.getY()+button.getHeight()/2.0,0),"actual DeathScreen respawn button clicked phase "+stage);respawnClicked=true;return;
            }
            if(!s.alive()||!s.replacement()||mc.player==previousClientPlayer||!mc.player.isAlive())return;
            mc.setScreen(null);
            if(!identityRecorded){
                check(event("real-player-respawn-event"),"actual server PlayerRespawnEvent observed phase "+stage);
                check(outbound.stream().anyMatch(o->o.stage()==stage&&o.action().equals("PERFORM_RESPAWN")),"actual vanilla respawn C2S observed phase "+stage);
                check(previousServerPlayer!=null&&!previousServerPlayer.isAlive()&&previousServerPlayer.getData(ModAttachmentTypes.ARC_BUSY.get())==0&&previousServerPlayer.getData(ModAttachmentTypes.ABILITY_CAST.get())==0,"old server Player cast transients cleared phase "+stage);
                check(GuardianActionClient.actionKind((AbstractClientPlayer)previousClientPlayer)==0&&GuardianActionClient.motionFrame((AbstractClientPlayer)previousClientPlayer,0)==null,"old local Player action is clean after replacement phase "+stage);
                control=new Control(runId,stage,mc.player.getUUID(),mc.player.getId(),label(stage));write(shared.resolve("control.json"),control);
                identityRecorded=true;respawnAge=age;
            }
            if(age-respawnAge<140||!ack("respawn-clean"))return;
            check(clean(mc)&&s.busy()==0&&s.cast()==0&&s.grenades()==0&&s.barriers()==0&&s.targetHealth()==200,"actual death/respawn has no delayed damage or transient/entity residue phase "+stage);
            check(mc.options.getCameraType()==CameraType.FIRST_PERSON,"cast camera restored after actual death/respawn phase "+stage);
            if(stage==1)check(s.grenadeCooldown()>0,"grenade charge stays spent after death and real respawn");
            else check(s.classCooldown()==0,"barricade death before deploy spends no class charge");
            snapshots.add(s);if(!hasCapture(control.label()+"-respawn-clean")){requestCapture(control.label()+"-respawn-clean",0);return;}begin(mc,stage+1);
        }else if(stage==2||stage==4||stage==6){
            int wanted=stage==2?6:3;int min=stage==2?5:stage==6?11:8;
            if(!capturedActive&&v.action()==wanted&&v.time()-v.start()>=min){requestCapture(control.label()+"-active",wanted);return;}
            if(age<70||!clean(mc)||!ack("clean"))return;
            check(capturedActive&&received(wanted),"new/current owner production cast and active renderer work phase "+stage);
            if(stage==2)check(s.targetHealth()<200&&s.grenadeCooldown()>0,"fresh grenade after actual respawn damages target and spends charge");
            else check(s.barriers()==1&&s.classCooldown()>0,"fresh real barricade deploy/charge positive phase "+stage);
            if(stage==6){
                check(viewerMovedOut&&viewerMovedBack&&event("real-stop-tracking")&&event("real-start-tracking"),"actual range exit and reentry produced real stop/start tracking events");
                check(trackingStart>=0&&inbound.stream().anyMatch(p->p.stage()==6&&p.packet().action()==3&&p.packet().start()==trackingStart),"original server cast start recorded independently of tracking replay");
            }
            snapshots.add(s);if(!hasCapture(control.label()+"-clean")){requestCapture(control.label()+"-clean",0);return;}begin(mc,stage+1);
        }else if(stage==5){
            if(!dimensionMoved||!mc.level.dimension().equals(net.minecraft.world.level.Level.NETHER)||mc.level==previousClientLevel||!ack("dimension-clean"))return;
            mc.setScreen(null);if(dimensionAge<0)dimensionAge=age;if(age-dimensionAge<140)return;
            check(s.dimension().equals("minecraft:the_nether")&&s.grenades()==0&&s.barriers()==0&&s.busy()==0&&s.cast()==0&&s.targetHealth()==200,"real dimension transfer cancels pre-release grenade and removes deployed old-world owner barrier without late damage");
            check(GuardianActionClient.actionKind((AbstractClientPlayer)previousClientPlayer)==0&&GuardianActionClient.motionFrame((AbstractClientPlayer)previousClientPlayer,0)==null&&clean(mc),"old and new local dimension actions are clean");
            check(mc.options.getCameraType()==CameraType.FIRST_PERSON&&s.classCooldown()>0&&s.grenadeCooldown()>0,"dimension transfer restores camera and preserves spent cooldowns");
            check(lifecycle.stream().anyMatch(e->e.stage()==5&&e.event().equals("real-player-dimension-event:minecraft:overworld->minecraft:the_nether")),"actual cross-world PlayerChangedDimensionEvent observed");
            snapshots.add(s);if(!hasCapture(control.label()+"-clean")){requestCapture(control.label()+"-clean",0);return;}begin(mc,6);
        }
    }
    private static void observerTick(Minecraft mc)throws Exception{
        var next=read(shared.resolve("control.json"),Control.class);if(next==null)return;control=next;runId=control.runId();stage=control.stage();
        if(mc.player==null||mc.level==null||mc.getOverlay()!=null)return;
        if(!prepared){prepared=true;output=mc.gameDirectory.toPath().resolve("lifecycle-evidence");Files.createDirectories(output);
            check(com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled(),"existing optional PlayerAnimator is loaded for actual third-person pose verification");
            check(mc.gameDirectory.toPath().toAbsolutePath().normalize().equals(Path.of("E:/destiny2mod-workspace/validation/runs/guardian-lifecycle-observer").toAbsolutePath().normalize()),"observer uses isolated directory");
            check(!mc.player.getUUID().equals(control.owner()),"observer has distinct actual player UUID");installHook(mc);}
        var actor=owner(mc);mc.setScreen(null);mc.options.setCameraType(CameraType.FIRST_PERSON);
        if(lastStage!=stage){
            if(stage!=5&&stage!=7&&actor==null)return;
            age=0;capturedActive=capturedClean=false;lastStage=stage;previousObserverActor=actor;
            write(shared.resolve("observer-ack.json"),new Ack(runId,stage,"ready"));
        }
        if(stage==0)return;if(stage==7){finish(mc,null);return;}
        var v=view(mc);views.add(v);if(capture!=null)return;
        if(stage==1||stage==3){
            if(actor==null||!actor.isAlive()||actor==previousObserverActor||age<40||!clean(mc)||v.clientGrenades()!=0||v.clientBarriers()!=0)return;
            if(!hasCapture(control.label()+"-respawn-clean")){
                check(GuardianActionClient.actionKind(previousObserverActor)==0&&GuardianActionClient.motionFrame(previousObserverActor,0)==null,"old remote Player action is clean after actual respawn phase "+stage);
                check(received(stage==1?6:3),"real interrupted cast packet reached observer phase "+stage);
                requestCapture(control.label()+"-respawn-clean",0);return;
            }
            write(shared.resolve("observer-ack.json"),new Ack(runId,stage,"respawn-clean"));return;
        }
        if(stage==5){
            if(actor!=null||age<40||v.clientGrenades()!=0||v.clientBarriers()!=0)return;
            if(!hasCapture(control.label()+"-dimension-clean")){
                check(previousObserverActor!=null&&GuardianActionClient.actionKind(previousObserverActor)==0&&GuardianActionClient.motionFrame(previousObserverActor,0)==null,"old remote actor pose cleared after actual dimension removal");
                requestCapture(control.label()+"-dimension-clean",0);return;
            }
            write(shared.resolve("observer-ack.json"),new Ack(runId,stage,"dimension-clean"));return;
        }
        if(actor==null)return;int wanted=stage==2?6:3;int min=stage==2?5:stage==6?11:8;
        if(!capturedActive&&v.action()==wanted&&v.time()-v.start()>=min){requestCapture(control.label()+"-active",wanted);return;}
        if(age>40&&clean(mc)&&capturedActive&&(stage==2||v.clientBarriers()==1)){
            if(!capturedClean){requestCapture(control.label()+"-clean",0);return;}
            check(received(wanted),"decoded real tracking packet for positive action phase "+stage);
            if(stage==6){
                var packets=inbound.stream().filter(p->p.stage()==6&&p.packet().action()==3).map(Inbound::packet).toList();
                check(packets.size()>=2&&packets.stream().allMatch(p->p.start()==packets.getFirst().start()&&p.duration()==packets.getFirst().duration()),"actual tracking reentry resends the original cast start/duration without restarting phase");
                check(captureViews.stream().filter(c->c.stage()==6&&c.action()==3).allMatch(c->c.time()-c.start()>=11),"observer reentry capture retains elapsed phase rather than replaying from zero");
            }
            write(shared.resolve("observer-ack.json"),new Ack(runId,stage,"clean"));
        }
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!active()||finished)return;var mc=Minecraft.getInstance();
        try{
            mc.options.pauseOnLostFocus=false;mc.noRender=false;mc.options.renderDistance().set(3);mc.options.framerateLimit().set(30);
            if(++total>10000)throw new IllegalStateException("Total two-client timeout stage="+stage);
            if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
            if(mc.screen instanceof net.minecraft.client.gui.screens.DisconnectedScreen)throw new IllegalStateException("Real test connection disconnected before completion");
            age++;if(age>3000)throw new IllegalStateException("Stage timeout stage="+stage+" server="+serverState);
            if(host)hostTick(mc);else observerTick(mc);
        }catch(Throwable error){finish(mc,error);}
    }
    @SubscribeEvent public static void initialEntities(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event){
        if(host&&!prepared&&!event.getLevel().isClientSide&&!(event.getEntity() instanceof net.minecraft.world.entity.player.Player)
            &&event.getLevel() instanceof net.minecraft.server.level.ServerLevel level
            &&level.getServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().startsWith(Path.of("E:/destiny2mod-workspace/validation/runs/guardian-lifecycle-host/saves")))event.setCanceled(true);
    }
    private static void finish(Minecraft mc,Throwable error){
        if(finished)return;finished=true;
        try{
            if(output==null){output=mc.gameDirectory.toPath().resolve("lifecycle-evidence");Files.createDirectories(output);}if(runId==null)runId="lifecycle-failed-"+System.currentTimeMillis();
            var receipt=new LinkedHashMap<String,Object>();receipt.put("run_id",runId);receipt.put("time_utc",Instant.now().toString());receipt.put("role",host?"host":"observer");receipt.put("passed",error==null);receipt.put("stage",stage);receipt.put("error",error==null?null:error.toString());
            receipt.put("final_server_state",serverState);receipt.put("fixture_ready",fixtureReady);receipt.put("submitted",submitted);receipt.put("age",age);receipt.put("checks",checks);receipt.put("server_snapshots",snapshots);receipt.put("views",views);receipt.put("capture_views",captureViews);receipt.put("capture_rendered_poses",capturePoses);receipt.put("captures",captures);receipt.put("inbound_packets",new ArrayList<>(inbound));
            receipt.put("player_animator_installed",com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled());
            receipt.put("player_animator_version",net.neoforged.fml.ModList.get().getModContainerById("playeranimator").map(m->m.getModInfo().getVersion().toString()).orElse("absent"));
            receipt.put("outbound_vanilla_commands",new ArrayList<>(outbound));receipt.put("lifecycle_events",new ArrayList<>(lifecycle));receipt.put("tracking_original_start",trackingStart);
            receipt.put("fixture_budget_reset_between_cases",true);receipt.put("native_skill_animation_verified",false);receipt.put("scope","existing manual Arc actual death, vanilla respawn, real cross-world transfer and tracking range reentry on two real clients; not native animation equivalence or arbitrary network disorder");
            write(output.resolve(runId+"-"+(host?"host":"observer")+".json"),receipt);if(!host)write(shared.resolve("observer-result.json"),receipt);
        }catch(Throwable write){Destiny2Mod.LOGGER.error("[GuardianLifecycleClientSmoke] receipt failure",write);}
        if(error==null)Destiny2Mod.LOGGER.info("[GuardianLifecycleClientSmoke] PASS role={} stages={} captures={} packets={}",host?"host":"observer",stage,captures.size(),inbound.size());
        else Destiny2Mod.LOGGER.error("[GuardianLifecycleClientSmoke] FAIL role="+(host?"host":"observer")+" stage="+stage,error);
        mc.stop();
    }
    private GuardianLifecycleClientSmoke(){}
}
