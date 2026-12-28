package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.api.event.common.GunShootEvent;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.network.message.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.neoforged.fml.LogicalSide;
import net.neoforged.bus.api.EventPriority;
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

/** Independent existing-gun ADS/attack/reload and real C2S/S2C Guardian action regression. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class GuardianWeaponActionClientSmoke {
    private record Control(String runId,int stage,UUID owner,int ownerEntity,String label,long movementStart){}
    private record Ack(String runId,int stage,String state){}
    private record FinalReady(String runId,int stage,long time,String weapon,int ammo,int reserve,int shots){}
    private record Inbound(long nanoTime,int stage,GuardianActionPacket packet){}
    private record ServerState(long time,int busy,int cast,int grenadeCooldown,int classCooldown,int grenades,int barriers,float targetHealth,GuardianElement element,int players,int stage,double x,double y,double z,boolean grounded,boolean crouching,boolean sprinting,int ammo,int reserve,int acceptedShots,long reloadUntil,boolean reloading,boolean aiming,float aimingProgress,String weaponInstance,boolean consumesAmmo){}
    private record View(long time,int stage,int entity,int action,long start,int duration,String clip,String camera,boolean motionActive,int clientGrenades,int clientBarriers,boolean actionLayerActive,double x,double y,double z,boolean grounded,boolean crouching,boolean sprinting,boolean holdingGun,String weaponInstance,float aimingProgress,boolean aiming,boolean reloading,String sourceAction,boolean clientReloading,boolean clientStateLock){}
    private record RenderedPose(long time,int stage,float leftArmX,float leftArmY,float leftArmZ,float rightArmX,float rightArmY,float rightArmZ,float bodyX,float bodyY,float bodyZ,float leftLegX,float leftLegY,float leftLegZ,float rightLegX,float rightLegY,float rightLegZ,float bodyPY,float headPY,float leftArmPY,float rightArmPY,float leftLegPY,float leftLegPZ,float rightLegPY,float rightLegPZ){}
    private record CaptureRequest(String label,int stage,long frame,int expectedKind){}
    private record Wire(int stage,String direction,String kind,int entity,int action,long start,int duration,String intent,String weapon,boolean flag){}
    private record Input(int stage,long time,String input,int serverBusy,int serverAmmo,int serverShots){}
    private static final ConcurrentLinkedQueue<Wire> wire=new ConcurrentLinkedQueue<>();
    private static final List<Input> inputs=new ArrayList<>();
    private static final List<FinalReady> finalReady=new ArrayList<>();
    private static boolean finalPublished,observerAcked;
    private static volatile String weaponInstance="";
    private static volatile int acceptedShots;
    private static boolean busyAttack,serverProbe,positiveAttack,reloadRequested,reloadSeen,castRequested;
    private static int positiveAge;
    private static final Gson gson=new GsonBuilder().setPrettyPrinting().create();
    private static final Path shared=Path.of("E:/destiny2mod-workspace/validation/runs/guardian-weapon-action-client-smoke/control");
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
    private static final boolean host="host".equals(System.getProperty("destiny2mod.guardianWeaponActionClientSmoke"));
    private static boolean active(){return host||"observer".equals(System.getProperty("destiny2mod.guardianWeaponActionClientSmoke"));}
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
            p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get()),p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get()),grenades,barriers,target==null?-1:target.getHealth(),GuardianLoadouts.current(p).element(),p.server.getPlayerCount(),stage,p.getX(),p.getY(),p.getZ(),p.onGround(),p.isCrouching(),p.isSprinting(),
            p.getMainHandItem().getOrDefault(ModDataComponents.GUN_AMMO.get(),0),p.getMainHandItem().getOrDefault(ModDataComponents.GUN_RESERVE.get(),0),acceptedShots,
            p.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get()),IGunOperator.fromLivingEntity(p).getSynReloadState().getStateType().isReloading(),
            IGunOperator.fromLivingEntity(p).getSynIsAiming(),IGunOperator.fromLivingEntity(p).getSynAimingProgress(),ShotContext.weaponId(p.getMainHandItem()),IGunOperator.fromLivingEntity(p).consumesAmmoOrNot());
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
            // existing-gun Guardian regression; retire only entities in this isolated fixture.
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
        p.setGameMode(GameType.SURVIVAL);p.setHealth(p.getMaxHealth());p.getFoodData().setFoodLevel(20);
        p.getInventory().selected=0;p.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),0L);GunItem.clearReloadSession(p);
        var stack=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:weapon_1946491241_gun")));
        ((GunItem)stack.getItem()).initializeStoredComponents(stack);ShotContext.ensureWeaponId(stack);
        stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),WeaponPerkData.empty());
        stack.set(ModDataComponents.GUN_AMMO.get(),stage==3||stage==4?0:1);stack.set(ModDataComponents.GUN_RESERVE.get(),4);
        weaponInstance=ShotContext.weaponId(stack);acceptedShots=0;p.getInventory().setItem(0,stack);p.inventoryMenu.broadcastChanges();
        GuardianMovementEvents.sync(p,"");GuardianAbilities.sync(p);serverState=snapshot(p);fixtureReady=true;
    }
    private static void installHook(Minecraft mc){
        if(hooked||mc.getConnection()==null)return;hooked=true;
        var channel=mc.getConnection().getConnection().channel();channel.eventLoop().execute(()->channel.pipeline().addBefore("packet_handler","guardian_weapon_action_readonly",new ChannelDuplexHandler(){
            private void observe(Object message,String direction){
                Object payload=message instanceof ClientboundCustomPayloadPacket packet?packet.payload():message instanceof ServerboundCustomPayloadPacket packet?packet.payload():null;
                if(payload instanceof GuardianActionPacket action){inbound.add(new Inbound(System.nanoTime(),stage,action));wire.add(new Wire(stage,direction,"guardian_action",action.entityId(),action.action(),action.start(),action.duration(),"","",false));}
                else if(payload instanceof ClientMessagePlayerShoot shot)wire.add(new Wire(stage,direction,"shoot",0,0,shot.timestamp(),0,"",shot.weaponInstance(),false));
                else if(payload instanceof ClientMessagePlayerAim aim)wire.add(new Wire(stage,direction,"aim",0,0,0,0,"","",aim.isAim()));
                else if(payload instanceof ClientMessagePlayerReloadGun reload)wire.add(new Wire(stage,direction,"reload_request",0,0,0,0,reload.intent(),reload.weapon().instance(),false));
                else if(payload instanceof ServerMessageGunReload reload)wire.add(new Wire(stage,direction,"reload_reply",reload.entityId(),0,reload.sessionTick(),reload.durationMs(),reload.intent(),ShotContext.weaponId(reload.gunItemStack()),reload.cancelled()));
            }
            @Override public void channelRead(ChannelHandlerContext context,Object message)throws Exception{observe(message,"S2C");super.channelRead(context,message);}
            @Override public void write(ChannelHandlerContext context,Object message,ChannelPromise promise)throws Exception{observe(message,"C2S");super.write(context,message,promise);}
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
        boolean local=p==mc.player;var op=IGunOperator.fromLivingEntity(p);var client=local?IClientPlayerGunOperator.fromLocalPlayer(mc.player):null;
        String source=local?TimelessAPI.getGunDisplay(p.getMainHandItem()).map(d->d.getAnimationStateMachine() instanceof com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine machine?machine.currentSourceAction():"different_machine").orElse("missing"):"remote_not_exposed";
        return new View(mc.level.getGameTime(),stage,p.getId(),GuardianActionClient.actionKind(p),motion==null?-1:motion.start(),motion==null?0:motion.duration(),
            motion==null?"":motion.definition().clip(),mc.options.getCameraType().name(),GuardianActionClient.motionFrame(p,0)!=null,grenades,barriers,layerActive,p.getX(),p.getY(),p.getZ(),p.onGround(),p.isCrouching(),p.isSprinting(),IGun.getIGunOrNull(p.getMainHandItem())!=null,
            ShotContext.weaponId(p.getMainHandItem()),local?client.getClientAimingProgress(0):op.getSynAimingProgress(),local?client.isAim():op.getSynIsAiming(),
            op.getSynReloadState().getStateType().isReloading(),source,local&&client.getDataHolder().clientReloading,local&&client.getDataHolder().clientStateLock);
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
            check(v.holdingGun(),"actual MOD gun held at capture stage "+stage);
            if(request.expectedKind()>0)check(v.motionActive()&&v.actionLayerActive(),"actual Guardian animation layer active at rendered capture stage "+stage);
            var file=output.resolve(runId+"-"+(host?"host":"observer")+"-"+request.label()+".png");
            try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(file);}captures.add(file.toString());captureViews.add(v);
            capturePoses.add(renderedPose!=null&&renderedPose.stage()==stage&&v.time()-renderedPose.time()<=2?renderedPose:null);
            if(request.label().endsWith("active"))capturedActive=true;else if(request.label().endsWith("deployed"))capturedDeployed=true;else capturedClean=true;
            capture=null;
        }catch(Throwable error){finish(mc,error);}
    }
    private static boolean castStage(){return stage>=2&&stage<=4;}
    private static String label(int value){return switch(value){case 1->"gun-ads-shoot-reload-control";case 2->"ads-grenade-busy-shoot-gate";case 3->"reload-before-grenade-tp";case 4->"reload-during-grenade-fp";default->"finished";};}
    private static void keys(Minecraft mc,boolean aim,boolean attack){
        mc.options.keyUp.setDown(false);mc.options.keyDown.setDown(false);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);
        mc.options.keySprint.setDown(false);mc.options.keyShift.setDown(false);mc.options.keyJump.setDown(false);
        mc.options.keyAttack.setDown(attack);mc.options.keyUse.setDown(aim);
    }
    private static void input(Minecraft mc,String value){var snapshot=serverState;inputs.add(new Input(stage,mc.level.getGameTime(),value,snapshot==null?-1:snapshot.busy(),snapshot==null?-1:snapshot.ammo(),snapshot==null?-1:snapshot.acceptedShots()));}
    private static void begin(Minecraft mc,int next)throws Exception{
        keys(mc,false,false);stage=next;age=0;submitted=sent=false;capturedActive=capturedClean=capturedDeployed=false;fixtureReady=false;renderedPose=null;
        busyAttack=serverProbe=positiveAttack=reloadRequested=reloadSeen=castRequested=false;positiveAge=-1;finalPublished=false;
        control=new Control(runId,stage,mc.player.getUUID(),mc.player.getId(),label(stage),-1);
        if(stage<=4)server(mc,p->prepareFixture(p,false));else fixtureReady=true;
        write(shared.resolve("control.json"),control);
    }
    private static boolean ack(String state)throws Exception{var a=read(shared.resolve("observer-ack.json"),Ack.class);return a!=null&&a.runId().equals(runId)&&a.stage()==stage&&a.state().equals(state);}
    private static boolean received(int action){return inbound.stream().anyMatch(p->p.stage()==stage&&p.packet().entityId()==control.ownerEntity()&&p.packet().action()==action);}
    private static void hostTick(Minecraft mc)throws Exception{
        if(!prepared){
            if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null||mc.getOverlay()!=null)return;
            prepared=true;runId="weapon-action-"+System.currentTimeMillis();output=mc.gameDirectory.toPath().resolve("weapon-action-evidence");Files.createDirectories(output);
            check(com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled(),"existing optional PlayerAnimator loaded");
            var game=mc.gameDirectory.toPath().toAbsolutePath().normalize();check(game.equals(Path.of("E:/destiny2mod-workspace/validation/runs/guardian-weapon-action-host").toAbsolutePath().normalize()),"isolated weapon/action host directory");
            check(mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().startsWith(game.resolve("saves")),"isolated world copy");
            mc.setScreen(null);server(mc,p->{prepareFixture(p,true);p.server.setUsesAuthentication(false);});mc.getSingleplayerServer().setUsesAuthentication(false);
            check(mc.getSingleplayerServer().publishServer(GameType.CREATIVE,false,Integer.getInteger("destiny2mod.guardianWeaponActionTestPort",25582)),"actual isolated LAN published");
            control=new Control(runId,0,mc.player.getUUID(),mc.player.getId(),"waiting-observer",-1);write(shared.resolve("control.json"),control);installHook(mc);return;
        }
        if(serverFailure!=null)throw new IllegalStateException("Server fixture failed",serverFailure);
        if(mc.player==null||mc.level==null)return;server(mc,p->serverState=snapshot(p));if(serverState!=null)snapshots.add(serverState);
        if(stage==0){
            if(serverState==null||serverState.players()!=2)return;
            if(!observerPositioned){observerPositioned=true;server(mc,p->{for(var other:p.server.getPlayerList().getPlayers())if(other!=p){other.setGameMode(GameType.CREATIVE);other.setInvulnerable(true);other.getInventory().clearContent();other.teleportTo(p.serverLevel(),4.5,80,1.5,90,0);}});return;}
            if(!ack("ready"))return;check(serverState.players()==2,"two actual players connected");begin(mc,1);return;
        }
        if(stage==5){var receipt=read(shared.resolve("observer-result.json"),JsonObject.class);if(receipt==null||!receipt.get("run_id").getAsString().equals(runId))return;check(receipt.get("passed").getAsBoolean(),"actual observer captures completed");finish(mc,null);return;}
        if(!fixtureReady)return;
        var client=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        if(!submitted){
            keys(mc,false,false);if(!ack("ready")||age<55||!weaponInstance.equals(ShotContext.weaponId(mc.player.getMainHandItem())))return;
            check(serverState.consumesAmmo(),"survival server really consumes ammunition stage "+stage);
            mc.setScreen(null);mc.options.setCameraType(stage==3?CameraType.THIRD_PERSON_BACK:CameraType.FIRST_PERSON);
            submitted=true;age=0;control=new Control(runId,stage,mc.player.getUUID(),mc.player.getId(),label(stage),mc.level.getGameTime());write(shared.resolve("control.json"),control);return;
        }
        var v=view(mc);if(v!=null)views.add(v);var state=serverState;if(state==null)return;
        boolean holdAim=(stage==1||stage==2)&&!positiveAttack;boolean attack=false;
        if(stage==1){
            if(!capturedActive&&v.aimingProgress()>.95&&state.aimingProgress()>.95){requestCapture(control.label()+"-active",0);}
            if(capturedActive&&!positiveAttack){positiveAttack=true;positiveAge=age;input(mc,"one physical attack edge, positive loaded control");}
            attack=positiveAttack&&age-positiveAge<2;
        }else if(stage==2){
            if(!castRequested&&v.aimingProgress()>.95&&state.aimingProgress()>.95){NetworkHandler.sendToServer(new AbilityRequestPacket(1));castRequested=true;input(mc,"production grenade C2S while actual ADS held");}
            if(v.action()==6){long elapsed=v.time()-v.start();
                if(elapsed>=8&&elapsed<10){attack=true;if(!busyAttack){busyAttack=true;input(mc,"physical attack edge during ARC_BUSY");}}
                if(elapsed>=10&&!serverProbe){serverProbe=true;var stack=mc.player.getMainHandItem();var gun=IGun.getIGunOrNull(stack);
                    NetworkHandler.sendToServer(new ClientMessagePlayerShoot(System.currentTimeMillis()-client.getDataHolder().clientBaseTimestamp,null,false,gun.getGunId(stack),mc.player.getInventory().selected,ShotContext.weaponId(stack)));
                    input(mc,"explicit production shoot C2S with current weapon identity during busy; tests server authority");}
                if(!capturedActive&&elapsed>=11)requestCapture(control.label()+"-active",6);
            }
            if(capturedActive&&busyAttack&&serverProbe&&!positiveAttack&&age>60&&clean(mc)){
                check(state.acceptedShots()==0&&state.ammo()==1,"busy physical attack and valid-identity network shot cannot consume ammo or fire");
                positiveAttack=true;positiveAge=age;input(mc,"fresh physical attack edge after action ended, positive gate control");
            }
            if(positiveAttack)attack=age-positiveAge<2;
        }else if(stage==3){
            if(!reloadRequested){client.reload();reloadRequested=true;input(mc,"actual client operator reload before grenade");}
            if(state.reloading()&&state.reloadUntil()>state.time()){reloadSeen=true;if(!castRequested){NetworkHandler.sendToServer(new AbilityRequestPacket(1));castRequested=true;input(mc,"production grenade C2S during accepted real reload");}}
            if(!capturedActive&&v.action()==6&&v.time()-v.start()>=6)requestCapture(control.label()+"-active",6);
        }else if(stage==4){
            if(!castRequested){NetworkHandler.sendToServer(new AbilityRequestPacket(1));castRequested=true;input(mc,"production grenade C2S before reload request");}
            if(v.action()==6&&v.time()-v.start()>=4&&!reloadRequested){client.reload();reloadRequested=true;input(mc,"actual client operator reload requested during ARC_BUSY");}
            if(state.reloading()&&state.reloadUntil()>state.time())reloadSeen=true;
            if(!capturedActive&&v.action()==6&&v.time()-v.start()>=10)requestCapture(control.label()+"-active",6);
            if(age>65&&!reloadSeen&&state.ammo()==0&&!state.reloading()){client.reload();input(mc,"retry reload after cast if busy request was rejected; unknown design policy remains observational");}
        }
        keys(mc,holdAim,attack);if(capture!=null)return;
        if(age<150||!clean(mc)||state.busy()!=0||state.cast()!=0||state.reloadUntil()!=0
                ||state.reloading()||state.aiming()||state.aimingProgress()>=.01
                ||v.reloading()||v.clientReloading()||v.clientStateLock()||v.aiming()||v.aimingProgress()>=.01
                ||!"idle".equals(v.sourceAction()))return;
        if(!finalPublished){
            var ready=new FinalReady(runId,stage,state.time(),state.weaponInstance(),state.ammo(),state.reserve(),state.acceptedShots());
            write(shared.resolve("host-final.json"),ready);finalReady.add(ready);finalPublished=true;
        }
        if(!ack("clean"))return;
        check(capturedActive,"actual rendered gun/action capture stage "+stage);
        check(state.ammo()==1,"real reload eventually restores one-round magazine stage "+stage);
        check(state.acceptedShots()==(stage<=2?1:0),"server actual accepted shot count stage "+stage);
        if(stage>=3)check(reloadSeen,"actual server reload was observed stage "+stage);
        check(!v.aiming()&&v.aimingProgress()<.01,"local ADS returns to neutral after release stage "+stage);
        if(!capturedClean){requestCapture(control.label()+"-clean",0);return;}begin(mc,stage+1);
    }
    private static void observerTick(Minecraft mc)throws Exception{
        var next=read(shared.resolve("control.json"),Control.class);if(next==null)return;control=next;runId=control.runId();stage=control.stage();
        if(mc.player==null||mc.level==null||mc.getOverlay()!=null)return;
        if(!prepared){prepared=true;output=mc.gameDirectory.toPath().resolve("weapon-action-evidence");Files.createDirectories(output);check(com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled(),"existing optional PlayerAnimator loaded");check(!mc.player.getUUID().equals(control.owner()),"distinct real observer UUID");installHook(mc);}
        var actor=owner(mc);if(actor==null)return;mc.setScreen(null);mc.options.setCameraType(CameraType.FIRST_PERSON);keys(mc,false,false);
        if(lastStage!=stage){age=0;capturedActive=capturedClean=observerAcked=false;lastStage=stage;renderedPose=null;write(shared.resolve("observer-ack.json"),new Ack(runId,stage,"ready"));}
        if(stage==0)return;if(stage==5){finish(mc,null);return;}
        var v=view(mc);views.add(v);if(capture!=null)return;
        if(!capturedActive&&v.holdingGun()&&(stage==1?v.aimingProgress()>.95:v.action()==6&&v.time()-v.start()>=6)){requestCapture(control.label()+"-active",stage==1?0:6);return;}
        var ready=read(shared.resolve("host-final.json"),FinalReady.class);
        if(ready!=null&&ready.runId().equals(runId)&&ready.stage()==stage&&v.time()>=ready.time()
                &&v.weaponInstance().equals(ready.weapon())&&clean(mc)&&capturedActive
                &&!v.reloading()&&!v.aiming()&&v.aimingProgress()<.01){
            if(!capturedClean){requestCapture(control.label()+"-clean",0);return;}
            if(!observerAcked){
                check(ready.ammo()==1&&ready.reserve()==3&&ready.shots()==(stage<=2?1:0),"real host final ammo/reserve/shot state before remote clean capture stage "+stage);
                if(stage>=2)check(received(6),"actual tracking grenade packet stage "+stage);
                finalReady.add(ready);observerAcked=true;
                write(shared.resolve("observer-ack.json"),new Ack(runId,stage,"clean"));
            }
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
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void shot(GunShootEvent event){
        if(active()&&host&&control!=null&&event.getShooter().getUUID().equals(control.owner())&&event.getLogicalSide()==LogicalSide.SERVER&&!event.isCanceled())acceptedShots++;
    }
    @SubscribeEvent public static void initialEntities(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event){
        if(host&&!prepared&&!event.getLevel().isClientSide&&!(event.getEntity() instanceof net.minecraft.world.entity.player.Player)
            &&event.getLevel() instanceof net.minecraft.server.level.ServerLevel level
            &&level.getServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().startsWith(Path.of("E:/destiny2mod-workspace/validation/runs/guardian-weapon-action-host/saves")))event.setCanceled(true);
    }
    private static void finish(Minecraft mc,Throwable error){
        if(finished)return;finished=true;
        try{
            if(output==null){output=mc.gameDirectory.toPath().resolve("weapon-action-evidence");Files.createDirectories(output);}if(runId==null)runId="weapon-action-failed-"+System.currentTimeMillis();
            var receipt=new LinkedHashMap<String,Object>();receipt.put("run_id",runId);receipt.put("time_utc",Instant.now().toString());receipt.put("role",host?"host":"observer");receipt.put("passed",error==null);receipt.put("stage",stage);receipt.put("error",error==null?null:error.toString());
            receipt.put("checks",checks);receipt.put("server_snapshots",snapshots);receipt.put("views",views);receipt.put("capture_views",captureViews);receipt.put("capture_rendered_poses",capturePoses);receipt.put("captures",captures);receipt.put("inbound_packets",new ArrayList<>(inbound));
            receipt.put("player_animator_installed",com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled());
            receipt.put("player_animator_version",net.neoforged.fml.ModList.get().getModContainerById("playeranimator").map(m->m.getModInfo().getVersion().toString()).orElse("absent"));
            receipt.put("fixture_budget_reset_between_cases",true);receipt.put("weapon","destiny2mod:weapon_1946491241_gun");receipt.put("wire",new ArrayList<>(wire));receipt.put("inputs",inputs);receipt.put("host_final_ready",finalReady);
            receipt.put("weapon_input","actual aim/attack KeyMapping, production client reload API and explicit valid-identity C2S busy authority probe; no direct server shoot invocation");
            receipt.put("ads_reload_concurrency_policy_approved",false);receipt.put("third_person_weapon_reload_clip_declared",false);receipt.put("new_weapon_export_performed",false);receipt.put("current_native_pose_backend_verified",false);receipt.put("held_mod_weapon_verified",error==null);receipt.put("native_skill_animation_verified",false);receipt.put("scope","one existing MOD grenade launcher ADS/attack/reload with manual Arc throw on actual LAN; concurrency observed, not new gameplay policy or native conversion");
            write(output.resolve(runId+"-"+(host?"host":"observer")+".json"),receipt);if(!host)write(shared.resolve("observer-result.json"),receipt);
        }catch(Throwable write){Destiny2Mod.LOGGER.error("[GuardianWeaponActionClientSmoke] receipt failure",write);}
        if(error==null)Destiny2Mod.LOGGER.info("[GuardianWeaponActionClientSmoke] PASS role={} stages={} captures={} packets={}",host?"host":"observer",stage,captures.size(),inbound.size());
        else Destiny2Mod.LOGGER.error("[GuardianWeaponActionClientSmoke] FAIL role="+(host?"host":"observer")+" stage="+stage,error);
        mc.stop();
    }
    private GuardianWeaponActionClientSmoke(){}
}
