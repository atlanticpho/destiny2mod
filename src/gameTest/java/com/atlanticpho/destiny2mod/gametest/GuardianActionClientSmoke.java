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
public final class GuardianActionClientSmoke {
    private record Control(String runId,int stage,UUID owner,int ownerEntity,String label){}
    private record Ack(String runId,int stage,String state){}
    private record Inbound(long nanoTime,int stage,GuardianActionPacket packet){}
    private record ServerState(long time,int busy,int cast,int grenadeCooldown,int classCooldown,int grenades,int barriers,float targetHealth,GuardianElement element,int players){}
    private record View(long time,int stage,int entity,int action,long start,int duration,String clip,String camera,boolean motionActive,int clientGrenades,int clientBarriers,boolean actionLayerActive){}
    private record RenderedPose(long time,int stage,float leftArmX,float leftArmY,float leftArmZ,float rightArmX,float rightArmY,float rightArmZ,float bodyX,float bodyY,float bodyZ){}
    private record CaptureRequest(String label,int stage,long frame,int expectedKind){}
    private static final Gson gson=new GsonBuilder().setPrettyPrinting().create();
    private static final Path shared=Path.of("E:/destiny2mod-workspace/validation/runs/guardian-action-client-smoke/control");
    private static final List<String> checks=new ArrayList<>(),captures=new ArrayList<>();
    private static final List<ServerState> snapshots=new ArrayList<>();
    private static final List<View> views=new ArrayList<>(),captureViews=new ArrayList<>();
    private static final List<RenderedPose> capturePoses=new ArrayList<>();
    private static RenderedPose renderedPose;
    private static final ConcurrentLinkedQueue<Inbound> inbound=new ConcurrentLinkedQueue<>();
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
    private static final boolean host="host".equals(System.getProperty("destiny2mod.guardianActionClientSmoke"));
    private static boolean active(){return host||"observer".equals(System.getProperty("destiny2mod.guardianActionClientSmoke"));}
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
        int grenades=0,barriers=0;for(var e:p.serverLevel().getAllEntities()){
            if(e instanceof PulseGrenadeEntity)grenades++;
            if(e instanceof BarricadeEntity b&&p.getUUID().equals(b.owner))barriers++;
        }
        return new ServerState(p.level().getGameTime(),p.getData(ModAttachmentTypes.ARC_BUSY.get()),p.getData(ModAttachmentTypes.ABILITY_CAST.get()),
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
            level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
            for(int x=-10;x<=10;x++)for(int z=-10;z<=10;z++){
                level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
                for(int y=80;y<86;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
            }
            for(int x=-2;x<=2;x++)for(int y=80;y<84;y++)level.setBlock(new BlockPos(x,y,-5),Blocks.SMOOTH_STONE.defaultBlockState(),2);
        }
        p.teleportTo(level,.5,80,3.5,180,0);p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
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
        var channel=mc.getConnection().getConnection().channel();channel.eventLoop().execute(()->channel.pipeline().addBefore("packet_handler","guardian_smoke_readonly",new ChannelInboundHandlerAdapter(){
            @Override public void channelRead(ChannelHandlerContext context,Object message)throws Exception{
                if(message instanceof ClientboundCustomPayloadPacket packet&&packet.payload() instanceof GuardianActionPacket action)
                    inbound.add(new Inbound(System.nanoTime(),stage,action));
                super.channelRead(context,message);
            }
        }));
    }
    private static AbstractClientPlayer owner(Minecraft mc){
        if(control==null||mc.level==null)return null;for(var p:mc.level.players())if(p.getUUID().equals(control.owner()))return p;return null;
    }
    private static View view(Minecraft mc){
        var p=owner(mc);if(p==null)return null;var motion=GuardianActionClient.motion(p);
        int grenades=0,barriers=0;for(var entity:mc.level.entitiesForRendering()){if(entity instanceof PulseGrenadeEntity)grenades++;if(entity instanceof BarricadeEntity)barriers++;}
        var layer=dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess.getPlayerAssociatedData(p).get(com.atlanticpho.destiny2mod.compat.playeranimator.animation.GuardianLocomotionAnimation.ID);
        boolean layerActive=layer instanceof dev.kosmx.playerAnim.api.layered.ModifierLayer<?> modifier
            &&modifier.getAnimation() instanceof com.atlanticpho.destiny2mod.compat.playeranimator.animation.GuardianLocomotionAnimation action&&action.isActive();
        return new View(mc.level.getGameTime(),stage,p.getId(),GuardianActionClient.actionKind(p),motion==null?-1:motion.start(),motion==null?0:motion.duration(),
            motion==null?"":motion.definition().clip(),mc.options.getCameraType().name(),GuardianActionClient.motionFrame(p,0)!=null,grenades,barriers,layerActive);
    }
    @SubscribeEvent public static void renderedPlayer(RenderPlayerEvent.Post event){
        if(!active()||finished||control==null||!event.getEntity().getUUID().equals(control.owner()))return;
        var model=event.getRenderer().getModel();renderedPose=new RenderedPose(event.getEntity().level().getGameTime(),stage,
            model.leftArm.xRot,model.leftArm.yRot,model.leftArm.zRot,model.rightArm.xRot,model.rightArm.yRot,model.rightArm.zRot,model.body.xRot,model.body.yRot,model.body.zRot);
    }
    private static boolean clean(Minecraft mc){var p=owner(mc);return p!=null&&GuardianActionClient.actionKind(p)==0&&GuardianActionClient.motionFrame(p,0)==null;}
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
    private static void begin(Minecraft mc,int next)throws Exception{
        stage=next;age=0;submitted=false;capturedActive=capturedClean=capturedDeployed=false;fixtureReady=false;
        control=new Control(runId,stage,mc.player.getUUID(),mc.player.getId(),switch(stage){case 1->"grenade-fp";case 2->"grenade-tp";case 3->"grenade-cancel-before-release";case 4->"barricade";case 5->"barricade-cancel-deployed";default->"finished";});
        if(stage<=4)server(mc,p->prepareFixture(p,false));else fixtureReady=true;
        write(shared.resolve("control.json"),control);
    }
    private static boolean ack(String state)throws Exception{var a=read(shared.resolve("observer-ack.json"),Ack.class);return a!=null&&a.runId().equals(runId)&&a.stage()==stage&&a.state().equals(state);}
    private static boolean received(int action){return inbound.stream().anyMatch(p->p.stage()==stage&&p.packet().entityId()==control.ownerEntity()&&p.packet().action()==action);}
    private static void hostTick(Minecraft mc)throws Exception{
        if(!prepared){
            if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null||mc.getOverlay()!=null)return;
            prepared=true;runId="action-"+System.currentTimeMillis();output=mc.gameDirectory.toPath().resolve("action-evidence");Files.createDirectories(output);
            check(com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled(),"existing optional PlayerAnimator is loaded for actual third-person pose verification");
            var game=mc.gameDirectory.toPath().toAbsolutePath().normalize();
            check(game.equals(Path.of("E:/destiny2mod-workspace/validation/runs/guardian-action-host").toAbsolutePath().normalize()),"host uses isolated game directory");
            check(mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().startsWith(game.resolve("saves")),"host uses isolated world copy");
            mc.setScreen(null);server(mc,p->{prepareFixture(p,true);p.server.setUsesAuthentication(false);});
            mc.getSingleplayerServer().setUsesAuthentication(false);
            check(mc.getSingleplayerServer().publishServer(GameType.CREATIVE,false,Integer.getInteger("destiny2mod.guardianActionTestPort",25579)),"isolated integrated server published LAN");
            control=new Control(runId,0,mc.player.getUUID(),mc.player.getId(),"waiting-observer");write(shared.resolve("control.json"),control);installHook(mc);return;
        }
        if(serverFailure!=null)throw new IllegalStateException("Server fixture failed",serverFailure);
        if(mc.player==null||mc.level==null)return;if(age%2==0)server(mc,p->serverState=snapshot(p));
        if(stage==0){if(serverState==null||serverState.players()!=2)return;
            if(!observerPositioned){observerPositioned=true;server(mc,p->{for(var other:p.server.getPlayerList().getPlayers())if(other!=p){other.setGameMode(GameType.CREATIVE);other.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);other.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);other.getInventory().clearContent();other.teleportTo(p.serverLevel(),3.5,80,5.5,124,0);}});return;}
            if(!ack("ready"))return;
            check(serverState.players()==2,"two actual server players connected");begin(mc,1);return;}
        if(stage==6){
            var receipt=read(shared.resolve("observer-result.json"),JsonObject.class);if(receipt==null||!receipt.get("run_id").getAsString().equals(runId))return;
            check(receipt.get("passed").getAsBoolean(),"observer real tracking/capture checks passed");
            var observerPackets=receipt.getAsJsonArray("inbound_packets");
            for(int wanted:new int[]{6,3,0})check(java.util.stream.StreamSupport.stream(observerPackets.spliterator(),false).map(JsonElement::getAsJsonObject)
                .map(o->o.getAsJsonObject("packet")).anyMatch(o->o.get("entityId").getAsInt()==control.ownerEntity()&&o.get("action").getAsInt()==wanted),"observer decoded real owner action "+wanted);
            for(var packet:inbound){if(packet.packet().entityId()!=control.ownerEntity()||packet.packet().action()==0)continue;
                check(java.util.stream.StreamSupport.stream(observerPackets.spliterator(),false).map(JsonElement::getAsJsonObject).map(o->o.getAsJsonObject("packet"))
                    .anyMatch(o->o.get("entityId").getAsInt()==packet.packet().entityId()&&o.get("action").getAsInt()==packet.packet().action()&&o.get("start").getAsLong()==packet.packet().start()&&o.get("duration").getAsInt()==packet.packet().duration()),"same action/start/duration reached owner and observer");
            }finish(mc,null);return;
        }
        if(!fixtureReady)return;
        if(!submitted){
            if(!ack("ready")||age<12)return;mc.setScreen(null);mc.options.setCameraType(stage==2?CameraType.THIRD_PERSON_BACK:CameraType.FIRST_PERSON);
            if(stage==1||stage==2)NetworkHandler.sendToServer(new AbilityRequestPacket(1));
            else if(stage==3){NetworkHandler.sendToServer(new AbilityRequestPacket(1));NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,GuardianElement.SOLAR.ordinal()));}
            else if(stage==4)NetworkHandler.sendToServer(new AbilityRequestPacket(0));
            else NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,GuardianElement.SOLAR.ordinal()));
            submitted=true;age=0;return;
        }
        if(capture!=null)return;var v=view(mc);if(v!=null)views.add(v);var s=serverState;if(s==null)return;
        if(stage==1||stage==2){
            if(!capturedActive&&v!=null&&v.action()==6&&v.time()-v.start()>=5){requestCapture(control.label()+"-active",6);return;}
            if(age<70||s.targetHealth()>=200||s.grenadeCooldown()<=0||!clean(mc)||!ack("clean"))return;
            check(capturedActive&&received(6),"owner actual grenade animation and decoded packet stage "+stage);
            check(s.targetHealth()<200&&s.grenadeCooldown()>0,"real server grenade damage/charge positive stage "+stage);snapshots.add(s);
            if(!capturedClean){requestCapture(control.label()+"-clean",0);return;}begin(mc,stage+1);
        }else if(stage==3){
            if(age<140||!clean(mc)||!ack("clean"))return;
            check(received(6)&&received(0),"ordered real cast then STOP reached owner");check(s.targetHealth()==200&&s.grenades()==0&&s.busy()==0&&s.element()==GuardianElement.SOLAR,"cancel before release has no late grenade/damage");
            check(s.grenadeCooldown()>0,"cancelled grenade charge remains spent");snapshots.add(s);
            if(!capturedClean){requestCapture(control.label()+"-clean",0);return;}begin(mc,4);
        }else if(stage==4){
            if(!capturedActive&&v!=null&&v.action()==3&&v.time()-v.start()>=8){requestCapture(control.label()+"-active",3);return;}
            if(age<40||s.barriers()!=1||s.classCooldown()<=0||!clean(mc)||!ack("clean"))return;
            check(capturedActive&&received(3),"owner actual barricade animation and decoded packet");check(s.barriers()==1&&s.classCooldown()>0,"real server barricade deploy/charge positive");snapshots.add(s);
            if(!capturedDeployed){requestCapture(control.label()+"-deployed",0);return;}begin(mc,5);
        }else if(stage==5){
            if(age<70||!clean(mc)||!ack("clean"))return;
            check(s.barriers()==0&&s.grenades()==0&&s.cast()==0&&s.classCooldown()>0&&s.element()==GuardianElement.SOLAR,"deployed barrier cancelled without refill or later residue");snapshots.add(s);
            if(!capturedClean){requestCapture(control.label()+"-clean",0);return;}begin(mc,6);
        }
    }
    private static void observerTick(Minecraft mc)throws Exception{
        var next=read(shared.resolve("control.json"),Control.class);if(next==null)return;control=next;runId=control.runId();stage=control.stage();
        if(mc.player==null||mc.level==null||mc.getOverlay()!=null)return;
        if(!prepared){prepared=true;output=mc.gameDirectory.toPath().resolve("action-evidence");Files.createDirectories(output);
            check(com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled(),"existing optional PlayerAnimator is loaded for actual third-person pose verification");
            check(mc.gameDirectory.toPath().toAbsolutePath().normalize().equals(Path.of("E:/destiny2mod-workspace/validation/runs/guardian-action-observer").toAbsolutePath().normalize()),"observer uses isolated directory");
            check(!mc.player.getUUID().equals(control.owner()),"observer has distinct actual player UUID");installHook(mc);}
        var actor=owner(mc);if(actor==null)return;mc.setScreen(null);mc.options.setCameraType(CameraType.FIRST_PERSON);
        if(lastStage!=stage){age=0;capturedActive=capturedClean=false;lastStage=stage;write(shared.resolve("observer-ack.json"),new Ack(runId,stage,"ready"));}
        if(stage==0)return;if(stage==6){finish(mc,null);return;}
        var v=view(mc);views.add(v);if(capture!=null)return;
        boolean actionExpected=stage==1||stage==2||stage==4;int wanted=stage==4?3:6;
        if(actionExpected&&!capturedActive&&v.action()==wanted&&v.time()-v.start()>=(wanted==3?8:5)){requestCapture(control.label()+"-active",wanted);return;}
        if(age>40&&clean(mc)&&(!actionExpected||capturedActive)&&(stage!=4||v.clientBarriers()==1)&&(stage!=3&&stage!=5||v.clientGrenades()==0&&v.clientBarriers()==0)){
            if(!capturedClean){requestCapture(control.label()+"-clean",0);return;}
            if(actionExpected&&!received(wanted))throw new IllegalStateException("No decoded tracking packet for expected action "+wanted);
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
            &&level.getServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().startsWith(Path.of("E:/destiny2mod-workspace/validation/runs/guardian-action-host/saves")))event.setCanceled(true);
    }
    private static void finish(Minecraft mc,Throwable error){
        if(finished)return;finished=true;
        try{
            if(output==null){output=mc.gameDirectory.toPath().resolve("action-evidence");Files.createDirectories(output);}if(runId==null)runId="action-failed-"+System.currentTimeMillis();
            var receipt=new LinkedHashMap<String,Object>();receipt.put("run_id",runId);receipt.put("time_utc",Instant.now().toString());receipt.put("role",host?"host":"observer");receipt.put("passed",error==null);receipt.put("stage",stage);receipt.put("error",error==null?null:error.toString());
            receipt.put("checks",checks);receipt.put("server_snapshots",snapshots);receipt.put("views",views);receipt.put("capture_views",captureViews);receipt.put("capture_rendered_poses",capturePoses);receipt.put("captures",captures);receipt.put("inbound_packets",new ArrayList<>(inbound));
            receipt.put("player_animator_installed",com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled());
            receipt.put("player_animator_version",net.neoforged.fml.ModList.get().getModContainerById("playeranimator").map(m->m.getModInfo().getVersion().toString()).orElse("absent"));
            receipt.put("fixture_budget_reset_between_cases",true);receipt.put("native_skill_animation_verified",false);receipt.put("scope","existing manual Arc cast/branch cancel on two real clients; not all abilities/multiplayer cases");
            write(output.resolve(runId+"-"+(host?"host":"observer")+".json"),receipt);if(!host)write(shared.resolve("observer-result.json"),receipt);
        }catch(Throwable write){Destiny2Mod.LOGGER.error("[GuardianActionClientSmoke] receipt failure",write);}
        if(error==null)Destiny2Mod.LOGGER.info("[GuardianActionClientSmoke] PASS role={} stages={} captures={} packets={}",host?"host":"observer",stage,captures.size(),inbound.size());
        else Destiny2Mod.LOGGER.error("[GuardianActionClientSmoke] FAIL role="+(host?"host":"observer")+" stage="+stage,error);
        mc.stop();
    }
    private GuardianActionClientSmoke(){}
}
