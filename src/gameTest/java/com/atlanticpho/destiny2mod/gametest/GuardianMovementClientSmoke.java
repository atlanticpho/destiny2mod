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

/** Independent observational movement controls and real C2S/S2C cast composition on two clients. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class GuardianMovementClientSmoke {
    private record Control(String runId,int stage,UUID owner,int ownerEntity,String label,long movementStart){}
    private record Ack(String runId,int stage,String state){}
    private record Inbound(long nanoTime,int stage,GuardianActionPacket packet){}
    private record ServerState(long time,int busy,int cast,int grenadeCooldown,int classCooldown,int grenades,int barriers,float targetHealth,GuardianElement element,int players,int stage,double x,double y,double z,boolean grounded,boolean crouching,boolean sprinting){}
    private record View(long time,int stage,int entity,int action,long start,int duration,String clip,String camera,boolean motionActive,int clientGrenades,int clientBarriers,boolean actionLayerActive,double x,double y,double z,boolean grounded,boolean crouching,boolean sprinting){}
    private record RenderedPose(long time,int stage,float leftArmX,float leftArmY,float leftArmZ,float rightArmX,float rightArmY,float rightArmZ,float bodyX,float bodyY,float bodyZ,float leftLegX,float leftLegY,float leftLegZ,float rightLegX,float rightLegY,float rightLegZ,float bodyPY,float headPY,float leftArmPY,float rightArmPY,float leftLegPY,float leftLegPZ,float rightLegPY,float rightLegPZ){}
    private record CaptureRequest(String label,int stage,long frame,int expectedKind){}
    private static final Gson gson=new GsonBuilder().setPrettyPrinting().create();
    private static final Path shared=Path.of("E:/destiny2mod-workspace/validation/runs/guardian-movement-client-smoke/control");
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
    private static boolean prepared,hooked,submitted,finished,capturedActive,capturedClean,capturedDeployed,observerPositioned,sent;
    private static CaptureRequest capture;
    private static Zombie target;
    private static final boolean host="host".equals(System.getProperty("destiny2mod.guardianMovementClientSmoke"));
    private static boolean active(){return host||"observer".equals(System.getProperty("destiny2mod.guardianMovementClientSmoke"));}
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
            p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get()),p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get()),grenades,barriers,target==null?-1:target.getHealth(),GuardianLoadouts.current(p).element(),p.server.getPlayerCount(),stage,p.getX(),p.getY(),p.getZ(),p.onGround(),p.isCrouching(),p.isSprinting());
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
            for(int x=-10;x<=10;x++)for(int z=-20;z<=10;z++){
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
            observer.teleportTo(level,4.5,80,1.5,90,0);observer.getInventory().clearContent();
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
            motion==null?"":motion.definition().clip(),mc.options.getCameraType().name(),GuardianActionClient.motionFrame(p,0)!=null,grenades,barriers,layerActive,p.getX(),p.getY(),p.getZ(),p.onGround(),p.isCrouching(),p.isSprinting());
    }
    @SubscribeEvent public static void renderedPlayer(RenderPlayerEvent.Post event){
        if(!active()||finished||control==null||!event.getEntity().getUUID().equals(control.owner()))return;
        var model=event.getRenderer().getModel();renderedPose=new RenderedPose(event.getEntity().level().getGameTime(),stage,
            model.leftArm.xRot,model.leftArm.yRot,model.leftArm.zRot,model.rightArm.xRot,model.rightArm.yRot,model.rightArm.zRot,model.body.xRot,model.body.yRot,model.body.zRot,model.leftLeg.xRot,model.leftLeg.yRot,model.leftLeg.zRot,model.rightLeg.xRot,model.rightLeg.yRot,model.rightLeg.zRot,model.body.y,model.head.y,model.leftArm.y,model.rightArm.y,model.leftLeg.y,model.leftLeg.z,model.rightLeg.y,model.rightLeg.z);
    }
    private static boolean clean(Minecraft mc){var p=owner(mc);return p!=null&&GuardianActionClient.actionKind(p)==0&&GuardianActionClient.motionFrame(p,0)==null;}
    private static void requestCapture(String label,int expectedKind){if(capture==null)capture=new CaptureRequest(label,stage,frames,expectedKind);}
    @SubscribeEvent public static void render(RenderFrameEvent.Post event){
        if(!active()||finished)return;frames++;var request=capture;if(request==null||frames<request.frame()+2)return;
        var mc=Minecraft.getInstance();
        try{
            var v=Objects.requireNonNull(view(mc));if(v.stage()!=request.stage()||v.action()!=request.expectedKind())throw new IllegalStateException("Capture phase/action changed: "+request+" actual="+v);
            if(request.label().endsWith("active")&&(stage==3||stage==4))check(!v.grounded()&&v.y()>80.2,"capture actual airborne frame stage "+stage);
            if(request.expectedKind()>0)check(v.motionActive()&&v.actionLayerActive(),"actual Guardian animation layer active at rendered capture stage "+stage);
            var file=output.resolve(runId+"-"+(host?"host":"observer")+"-"+request.label()+".png");
            try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(file);}captures.add(file.toString());captureViews.add(v);
            capturePoses.add(renderedPose!=null&&renderedPose.stage()==stage&&v.time()-renderedPose.time()<=2?renderedPose:null);
            if(request.label().endsWith("active"))capturedActive=true;else if(request.label().endsWith("deployed"))capturedDeployed=true;else capturedClean=true;
            capture=null;
        }catch(Throwable error){finish(mc,error);}
    }
    private static boolean castStage(){return stage==2||stage==4||stage==6;}
    private static String label(int value){return switch(value){case 1->"walk-control";case 2->"walk-grenade-fp";case 3->"jump-control";case 4->"jump-grenade-tp";case 5->"crouch-control";case 6->"crouch-grenade-tp";default->"finished";};}
    private static void keys(Minecraft mc,boolean moving){
        mc.options.keyUp.setDown(moving);mc.options.keyDown.setDown(false);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);
        mc.options.keySprint.setDown(false);mc.options.keyShift.setDown(moving&&(stage==5||stage==6));
        mc.options.keyJump.setDown(moving&&(stage==3||stage==4)&&age<3);mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
    }
    private static void begin(Minecraft mc,int next)throws Exception{
        keys(mc,false);stage=next;age=0;submitted=sent=false;capturedActive=capturedClean=capturedDeployed=false;fixtureReady=false;renderedPose=null;
        control=new Control(runId,stage,mc.player.getUUID(),mc.player.getId(),label(stage),-1);
        if(stage<=6)server(mc,p->prepareFixture(p,false));else fixtureReady=true;
        write(shared.resolve("control.json"),control);
    }
    private static boolean ack(String state)throws Exception{var a=read(shared.resolve("observer-ack.json"),Ack.class);return a!=null&&a.runId().equals(runId)&&a.stage()==stage&&a.state().equals(state);}
    private static boolean received(int action){return inbound.stream().anyMatch(p->p.stage()==stage&&p.packet().entityId()==control.ownerEntity()&&p.packet().action()==action);}
    private static void hostTick(Minecraft mc)throws Exception{
        if(!prepared){
            if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null||mc.getOverlay()!=null)return;
            prepared=true;runId="movement-"+System.currentTimeMillis();output=mc.gameDirectory.toPath().resolve("movement-evidence");Files.createDirectories(output);
            check(com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled(),"existing optional PlayerAnimator is loaded");
            var game=mc.gameDirectory.toPath().toAbsolutePath().normalize();
            check(game.equals(Path.of("E:/destiny2mod-workspace/validation/runs/guardian-movement-host").toAbsolutePath().normalize()),"isolated movement host directory");
            check(mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().startsWith(game.resolve("saves")),"isolated world copy");
            mc.setScreen(null);server(mc,p->{prepareFixture(p,true);p.server.setUsesAuthentication(false);});
            mc.getSingleplayerServer().setUsesAuthentication(false);
            check(mc.getSingleplayerServer().publishServer(GameType.CREATIVE,false,Integer.getInteger("destiny2mod.guardianMovementTestPort",25581)),"actual isolated LAN published");
            control=new Control(runId,0,mc.player.getUUID(),mc.player.getId(),"waiting-observer",-1);write(shared.resolve("control.json"),control);installHook(mc);return;
        }
        if(serverFailure!=null)throw new IllegalStateException("Server fixture failed",serverFailure);
        if(mc.player==null||mc.level==null)return;
        server(mc,p->serverState=snapshot(p));if(serverState!=null)snapshots.add(serverState);
        if(stage==0){
            if(serverState==null||serverState.players()!=2)return;
            if(!observerPositioned){observerPositioned=true;server(mc,p->{for(var other:p.server.getPlayerList().getPlayers())if(other!=p){other.setGameMode(GameType.CREATIVE);other.setInvulnerable(true);other.getAbilities().flying=false;other.onUpdateAbilities();other.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);other.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);other.getInventory().clearContent();other.teleportTo(p.serverLevel(),4.5,80,1.5,90,0);}});return;}
            if(!ack("ready"))return;check(serverState.players()==2,"two actual players connected");begin(mc,1);return;
        }
        if(stage==7){
            var receipt=read(shared.resolve("observer-result.json"),JsonObject.class);if(receipt==null||!receipt.get("run_id").getAsString().equals(runId))return;
            check(receipt.get("passed").getAsBoolean(),"observer transport and captures completed");
            var packets=receipt.getAsJsonArray("inbound_packets");
            for(var packet:inbound){if(packet.packet().entityId()!=control.ownerEntity()||packet.packet().action()!=6)continue;
                check(java.util.stream.StreamSupport.stream(packets.spliterator(),false).map(JsonElement::getAsJsonObject).map(o->o.getAsJsonObject("packet"))
                    .anyMatch(o->o.get("entityId").getAsInt()==packet.packet().entityId()&&o.get("action").getAsInt()==6&&o.get("start").getAsLong()==packet.packet().start()&&o.get("duration").getAsInt()==packet.packet().duration()),"same cast/start/duration reached actual observer");
            }finish(mc,null);return;
        }
        if(!fixtureReady)return;
        if(!submitted){
            keys(mc,false);if(!ack("ready")||age<14)return;
            mc.setScreen(null);mc.options.setCameraType(stage==2?CameraType.FIRST_PERSON:CameraType.THIRD_PERSON_BACK);
            submitted=true;age=0;control=new Control(runId,stage,mc.player.getUUID(),mc.player.getId(),label(stage),mc.level.getGameTime());write(shared.resolve("control.json"),control);keys(mc,true);return;
        }
        keys(mc,age<22);
        if(castStage()&&!sent&&age>=4){NetworkHandler.sendToServer(new AbilityRequestPacket(1));sent=true;}
        var v=view(mc);if(v!=null)views.add(v);
        if(capture!=null)return;
        if(!capturedActive&&v!=null&&(castStage()?v.action()==6&&v.time()-v.start()>=(host&&stage==2?10:6):stage==3?age>=6&&!v.grounded()&&v.y()>80.5:age>=11)){
            requestCapture(control.label()+"-active",castStage()?6:0);return;
        }
        if(age<58||!clean(mc)||!ack("clean"))return;
        check(capturedActive,"rendered active movement capture stage "+stage);
        var samples=snapshots.stream().filter(x->x.stage()==stage&&x.time()>=control.movementStart()).toList();
        check(samples.stream().anyMatch(x->Math.abs(x.z()-3.5)>.5),"real server position moved from actual forward key stage "+stage);
        if(stage==3||stage==4)check(samples.stream().anyMatch(x->!x.grounded()&&x.y()>80.5),"actual jump has server airborne height stage "+stage);
        if(stage==5||stage==6)check(samples.stream().anyMatch(ServerState::crouching),"actual crouch reached server stage "+stage);
        if(castStage()){check(received(6),"actual grenade packet received stage "+stage);check(samples.stream().anyMatch(x->x.grenadeCooldown()>0),"server consumed grenade charge stage "+stage);}
        if(!capturedClean){requestCapture(control.label()+"-clean",0);return;}begin(mc,stage+1);
    }
    private static void observerTick(Minecraft mc)throws Exception{
        var next=read(shared.resolve("control.json"),Control.class);if(next==null)return;control=next;runId=control.runId();stage=control.stage();
        if(mc.player==null||mc.level==null||mc.getOverlay()!=null)return;
        if(!prepared){prepared=true;output=mc.gameDirectory.toPath().resolve("movement-evidence");Files.createDirectories(output);
            check(com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled(),"existing optional PlayerAnimator loaded");
            check(mc.gameDirectory.toPath().toAbsolutePath().normalize().equals(Path.of("E:/destiny2mod-workspace/validation/runs/guardian-movement-observer").toAbsolutePath().normalize()),"isolated movement observer directory");
            check(!mc.player.getUUID().equals(control.owner()),"distinct actual player UUID");installHook(mc);}
        var actor=owner(mc);if(actor==null)return;mc.setScreen(null);mc.options.setCameraType(CameraType.FIRST_PERSON);keys(mc,false);
        if(lastStage!=stage){age=0;capturedActive=capturedClean=false;lastStage=stage;renderedPose=null;write(shared.resolve("observer-ack.json"),new Ack(runId,stage,"ready"));}
        if(stage==0)return;if(stage==7){finish(mc,null);return;}
        var v=view(mc);views.add(v);if(capture!=null)return;
        if(!capturedActive&&control.movementStart()>0&&(castStage()?v.action()==6&&v.time()-v.start()>=(host&&stage==2?10:6):stage==3?v.time()-control.movementStart()>=6&&!v.grounded()&&v.y()>80.5:v.time()-control.movementStart()>=11)){
            requestCapture(control.label()+"-active",castStage()?6:0);return;
        }
        if(age>50&&clean(mc)&&capturedActive){
            if(!capturedClean){requestCapture(control.label()+"-clean",0);return;}
            if(castStage())check(received(6),"actual tracking grenade packet stage "+stage);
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
            &&level.getServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().startsWith(Path.of("E:/destiny2mod-workspace/validation/runs/guardian-movement-host/saves")))event.setCanceled(true);
    }
    private static void finish(Minecraft mc,Throwable error){
        if(finished)return;finished=true;
        try{
            if(output==null){output=mc.gameDirectory.toPath().resolve("movement-evidence");Files.createDirectories(output);}if(runId==null)runId="movement-failed-"+System.currentTimeMillis();
            var receipt=new LinkedHashMap<String,Object>();receipt.put("run_id",runId);receipt.put("time_utc",Instant.now().toString());receipt.put("role",host?"host":"observer");receipt.put("passed",error==null);receipt.put("stage",stage);receipt.put("error",error==null?null:error.toString());
            receipt.put("checks",checks);receipt.put("server_snapshots",snapshots);receipt.put("views",views);receipt.put("capture_views",captureViews);receipt.put("capture_rendered_poses",capturePoses);receipt.put("captures",captures);receipt.put("inbound_packets",new ArrayList<>(inbound));
            receipt.put("player_animator_installed",com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled());
            receipt.put("player_animator_version",net.neoforged.fml.ModList.get().getModContainerById("playeranimator").map(m->m.getModInfo().getVersion().toString()).orElse("absent"));
            receipt.put("fixture_budget_reset_between_cases",true);receipt.put("movement_input","actual vanilla KeyMapping forward/jump/crouch; no server motion rewrite during cases");receipt.put("composition_verdict","observational: lower-body masking is not accepted from transport checks; compare control/action rendered poses and images");receipt.put("held_mod_weapon_verified",false);receipt.put("native_skill_animation_verified",false);receipt.put("scope","existing manual Arc throw while walking, jumping, crouching on two real clients; empty hands only; not native Destiny or held-gun compatibility");
            write(output.resolve(runId+"-"+(host?"host":"observer")+".json"),receipt);if(!host)write(shared.resolve("observer-result.json"),receipt);
        }catch(Throwable write){Destiny2Mod.LOGGER.error("[GuardianMovementClientSmoke] receipt failure",write);}
        if(error==null)Destiny2Mod.LOGGER.info("[GuardianMovementClientSmoke] PASS role={} stages={} captures={} packets={}",host?"host":"observer",stage,captures.size(),inbound.size());
        else Destiny2Mod.LOGGER.error("[GuardianMovementClientSmoke] FAIL role="+(host?"host":"observer")+" stage="+stage,error);
        mc.stop();
    }
    private GuardianMovementClientSmoke(){}
}
