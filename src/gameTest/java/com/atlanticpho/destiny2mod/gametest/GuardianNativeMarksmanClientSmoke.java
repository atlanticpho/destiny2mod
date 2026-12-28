package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.entity.AmmoPickupEntity;
import com.atlanticpho.destiny2mod.item.*;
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
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** One isolated MC integration sample. No Destiny game execution or native view/event equivalence claim. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class GuardianNativeMarksmanClientSmoke {
    private static final int NATIVE_ACTION=47,PORT=25591;
    private static final String PROPERTY="destiny2mod.guardianNativeMarksmanSmoke",WEAPON="destiny2mod:weapon_1946491241_gun";
    private static final Path BASE=Path.of("E:/destiny2mod-workspace/validation/runs/guardian-native-marksman-client-smoke"),SHARED=BASE.resolve("control");
    private static final boolean HOST="host".equals(System.getProperty(PROPERTY));
    private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
    private record Control(String runId,int stage,UUID owner,int ownerEntity){}
    private record Ack(String runId,int stage,String state){}
    private record Wire(int stage,String direction,long time,GuardianActionPacket packet,String input){}
    private record ServerView(int stage,long time,int entity,int identity,boolean alive,int busy,int cooldown,
                              GuardianElement element,List<Integer> ammo,List<Integer> reserve,int bricks,
                              double x,double y,double z,double vx,double vz,GuardianActionPacket packet){}
    private record Activation(int stage,long time,String thread,List<Integer> ammo,List<Integer> reserve,
                              boolean nearbyConsumed,boolean blockedRetained,List<String> weaponInstances,
                              int identity,double x,double y,double z){}
    private record InputView(int stage,long time,boolean keyUp,boolean inputUp,float forwardImpulse,boolean nativeAction){}
    private record RawInput(int stage,long time,long sequence,boolean keyUp,boolean up,float forward,float left,boolean nativeAction){}
    private record InputFilterView(int stage,long time,long sequence,boolean keyUp,boolean rawUp,float rawForward,float rawLeft,
                                   boolean filteredUp,float filteredForward,float filteredLeft,boolean nativeAction){}
    private record View(int stage,long time,int entity,int action,long start,int duration,String clip,String camera,
                        boolean motion,boolean layer,boolean hideHeld,double x,double y,double z,List<Integer> ammo){}
    private record Pose(long frame,int stage,long time,float bodyX,float bodyY,float leftArmX,float rightArmX,float leftLegX,float rightLegX,boolean heldWeapon){}
    private record Capture(String label,int stage,long frame,int action){}
    private static final List<String> checks=new ArrayList<>(),captures=new ArrayList<>();
    private static final List<View> views=new ArrayList<>(),captureViews=new ArrayList<>();
    private static final List<Pose> capturePoses=new ArrayList<>();
    private static final Queue<Wire> wire=new ConcurrentLinkedQueue<>();
    private static final Queue<ServerView> serverViews=new ConcurrentLinkedQueue<>();
    private static final Queue<Activation> activations=new ConcurrentLinkedQueue<>();
    private static final List<InputView> inputs=new ArrayList<>();
    private static final List<InputFilterView> inputFilters=new ArrayList<>();
    private static final List<Map<String,Object>> motionChecks=new ArrayList<>();
    private static final Queue<Map<String,Object>> lifecycle=new ConcurrentLinkedQueue<>();
    private static volatile Control control;
    private static volatile int stage;
    private static volatile ServerView serverView;
    private static volatile Throwable serverFailure;
    private static volatile boolean fixtureReady,cleanupTriggered,deathTriggered;
    private static volatile long cleanupTick=-1;
    private static volatile ServerPlayer priorServerPlayer;
    private static AmmoPickupEntity nearbyBrick,blockedBrick;
    private static volatile boolean finished,submitted;
    private static boolean prepared,hooked,capturedActive,capturedClean,triggerSent,respawnSent,respawnCompleted,finalSent,positioned,verified,forwardReleased;
    private static int age,total,lastStage=-1;
    private static long frames;
    private static String runId;
    private static Path output;
    private static Capture capture;
    private static Pose pose;
    private static long inputSequence;
    private static MovementInputUpdateEvent rawInputEvent;
    private static RawInput rawInput;
    private static boolean active(){return HOST||"observer".equals(System.getProperty(PROPERTY));}
    private static void check(boolean ok,String message){if(!ok)throw new IllegalStateException(message);checks.add(message);}
    private static <T>T read(Path path,Class<T> type)throws Exception{return Files.exists(path)?GSON.fromJson(Files.readString(path),type):null;}
    private static void write(Path path,Object value)throws Exception{Files.createDirectories(path.getParent());var tmp=path.resolveSibling(path.getFileName()+".tmp");Files.writeString(tmp,GSON.toJson(value));Files.move(tmp,path,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
    private static void server(Minecraft mc,java.util.function.Consumer<ServerPlayer> task){var srv=mc.getSingleplayerServer();var id=mc.player.getUUID();srv.execute(()->{try{task.accept(Objects.requireNonNull(srv.getPlayerList().getPlayer(id)));}catch(Throwable t){serverFailure=t;}});}
    private static List<Integer> ammo(net.minecraft.world.entity.player.Player p){var values=new ArrayList<Integer>();for(int i:new int[]{0,1,2,9})values.add(p.getInventory().getItem(i).getOrDefault(ModDataComponents.GUN_AMMO.get(),-1));return List.copyOf(values);}
    private static List<Integer> reserve(ServerPlayer p){var values=new ArrayList<Integer>();for(int i:new int[]{0,1,2,9})values.add(AmmoEconomy.count(p.getInventory().getItem(i)));return List.copyOf(values);}
    private static ServerView snapshot(ServerPlayer p){int bricks=0;for(var e:p.serverLevel().getAllEntities())if(e instanceof AmmoPickupEntity)bricks++;
        var v=p.getDeltaMovement();return new ServerView(stage,p.level().getGameTime(),p.getId(),System.identityHashCode(p),p.isAlive(),p.getData(ModAttachmentTypes.ARC_BUSY.get()),p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get()),GuardianLoadouts.current(p).element(),ammo(p),reserve(p),bricks,p.getX(),p.getY(),p.getZ(),v.x,v.z,GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.CLASS));}
    private static void monitorActivation(ServerPlayer p){p.inventoryMenu.addSlotListener(new ContainerListener(){
        @Override public void dataChanged(AbstractContainerMenu menu,int id,int value){}
        @Override public void slotChanged(AbstractContainerMenu menu,int slot,ItemStack stack){
            if(!fixtureReady||cleanupTriggered||!submitted||control==null||!p.getUUID().equals(control.owner())||activations.stream().anyMatch(a->a.stage()==stage))return;
            var current=ammo(p);if(current.get(0)!=1||current.get(1)!=1||current.get(2)!=1)return;
            var ids=new ArrayList<String>();for(int i=0;i<3;i++)ids.add(ShotContext.weaponId(p.getInventory().getItem(i)));
            activations.add(new Activation(stage,p.level().getGameTime(),Thread.currentThread().getName(),current,reserve(p),nearbyBrick!=null&&nearbyBrick.isRemoved(),blockedBrick!=null&&!blockedBrick.isRemoved(),List.copyOf(ids),System.identityHashCode(p),p.getX(),p.getY(),p.getZ()));
        }
    });}
    private static void prepare(ServerPlayer p,boolean arena){
        fixtureReady=false;GuardianAbilities.cancel(p);p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.getAbilities().flying=false;p.onUpdateAbilities();p.getInventory().clearContent();
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.HUNTER);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.HUNTER,GuardianElement.ARC));p.getPersistentData().putInt("d2_HUNTER_class",0);
        p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);p.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),0L);GunItem.clearReloadSession(p);
        for(var slot:ArmorSlot.values())ArmorEquipment.set(p,slot,ItemStack.EMPTY);
        var level=p.serverLevel();var entities=new ArrayList<net.minecraft.world.entity.Entity>();level.getAllEntities().forEach(entities::add);entities.stream().filter(e->!(e instanceof net.minecraft.world.entity.player.Player)).forEach(net.minecraft.world.entity.Entity::discard);
        if(arena){level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,p.server);level.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).set(true,p.server);
            for(int x=-10;x<=10;x++)for(int z=-9;z<=14;z++){level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);for(int y=80;y<88;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);}
            for(int x=1;x<=2;x++)for(int y=80;y<84;y++)level.setBlock(new BlockPos(x,y,2),Blocks.SMOOTH_STONE.defaultBlockState(),2);
        }
        // One column centred exactly three blocks in front of (.5,80,3.5), only in case 7.
        // Its front face is z=6, so the actual player half-width gives a z=5.7 stop.
        for(int y=80;y<84;y++)level.setBlock(new BlockPos(0,y,6),stage==7?Blocks.STONE.defaultBlockState():Blocks.AIR.defaultBlockState(),2);
        p.teleportTo(level,.5,80,3.5,0,0);p.setDeltaMovement(Vec3.ZERO);p.getFoodData().setFoodLevel(20);p.setHealth(p.getMaxHealth());
        for(int i:new int[]{0,1,2,9}){var stack=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(WEAPON)));((GunItem)stack.getItem()).initializeStoredComponents(stack);ShotContext.ensureWeaponId(stack);stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),WeaponPerkData.empty());stack.set(ModDataComponents.GUN_AMMO.get(),0);stack.set(ModDataComponents.GUN_RESERVE.get(),i==9?5:i+2);p.getInventory().setItem(i,stack);}p.getInventory().selected=0;
        AmmoPickupEntity.spawn(level,new Vec3(-2,80.2,3.5),AmmoType.SPECIAL,1);AmmoPickupEntity.spawn(level,new Vec3(2.5,80.2,1.5),AmmoType.SPECIAL,1);
        nearbyBrick=blockedBrick=null;for(var e:level.getAllEntities())if(e instanceof AmmoPickupEntity b){b.setDeltaMovement(Vec3.ZERO);if(b.getX()<0)nearbyBrick=b;else blockedBrick=b;}
        if(nearbyBrick==null||blockedBrick==null)throw new IllegalStateException("Actual two test ammo bricks were not inserted");
        for(var q:p.server.getPlayerList().getPlayers())if(q!=p){q.setGameMode(GameType.CREATIVE);q.setInvulnerable(true);q.getAbilities().flying=false;q.onUpdateAbilities();q.getInventory().clearContent();for(var slot:ArmorSlot.values())ArmorEquipment.set(q,slot,ItemStack.EMPTY);q.teleportTo(level,4.5,80,8.5,141,0);}
        p.inventoryMenu.broadcastFullState();monitorActivation(p);GuardianAbilities.sync(p);GuardianMovementEvents.sync(p,"");fixtureReady=true;serverView=snapshot(p);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void serverTick(PlayerTickEvent.Post event){if(!active()||!HOST||finished||!fixtureReady||control==null||!(event.getEntity() instanceof ServerPlayer p)||!p.getUUID().equals(control.owner()))return;try{
        var s=snapshot(p);serverView=s;serverViews.add(s);
        if(cleanupTriggered&&p.isAlive()&&s.ammo().stream().anyMatch(n->n>0))throw new IllegalStateException("Late magazine refill after cleanup at "+s.time());
    }catch(Throwable t){serverFailure=t;}}
    private static void clearMagazines(ServerPlayer p){for(int i=0;i<3;i++)p.getInventory().getItem(i).set(ModDataComponents.GUN_AMMO.get(),0);p.inventoryMenu.broadcastChanges();}
    private static void cleanup(ServerPlayer p,String cause){cleanupTriggered=true;cleanupTick=p.level().getGameTime();
        if(cause.equals("cancel"))GuardianAbilities.cancel(p);
        else if(cause.equals("death")){priorServerPlayer=p;p.setInvulnerable(false);p.hurt(p.damageSources().genericKill(),Float.MAX_VALUE);if(p.isAlive())throw new IllegalStateException("Real fatal damage did not kill owner");deathTriggered=true;}
        else if(cause.equals("tp-command")){
            p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4).withSuppressedOutput(),"tp @s 0.5 80 12.5");
            if(Math.abs(p.getX()-.5)>.002||Math.abs(p.getY()-80)>.002||Math.abs(p.getZ()-12.5)>.002)throw new IllegalStateException("Actual /tp command did not reach the test destination");
            lifecycle.add(Map.of("stage",stage,"event","actual-server-command","command","tp @s 0.5 80 12.5","time",cleanupTick,"destination",List.of(p.getX(),p.getY(),p.getZ()),"post_command_busy",p.getData(ModAttachmentTypes.ARC_BUSY.get())));
        }
        clearMagazines(p);lifecycle.add(Map.of("stage",stage,"event",cause,"time",cleanupTick,"entity",p.getId(),"identity",System.identityHashCode(p),"ammo_reset_is_fixture_probe",true));serverView=snapshot(p);
    }
    private static void hook(Minecraft mc){if(hooked||mc.getConnection()==null)return;hooked=true;var channel=mc.getConnection().getConnection().channel();channel.eventLoop().execute(()->channel.pipeline().addBefore("packet_handler","native_marksman_readonly_wire",new ChannelDuplexHandler(){
        @Override public void channelRead(ChannelHandlerContext ctx,Object message)throws Exception{if(message instanceof ClientboundCustomPayloadPacket p&&p.payload() instanceof GuardianActionPacket a)wire.add(new Wire(stage,"S2C",System.nanoTime(),a,""));super.channelRead(ctx,message);}
        @Override public void write(ChannelHandlerContext ctx,Object message,ChannelPromise promise)throws Exception{if(message instanceof ServerboundCustomPayloadPacket p){if(p.payload() instanceof ThrusterRequestPacket r)wire.add(new Wire(stage,"C2S",System.nanoTime(),null,"dodge:"+r.forward()+","+r.strafe()));if(p.payload() instanceof GuardianLoadoutRequest r)wire.add(new Wire(stage,"C2S",System.nanoTime(),null,"element:"+r.value()));}if(message instanceof ServerboundClientCommandPacket p)wire.add(new Wire(stage,"C2S",System.nanoTime(),null,p.getAction().name()));super.write(ctx,message,promise);}
    }));}
    private static AbstractClientPlayer owner(Minecraft mc){if(control==null||mc.level==null)return null;for(var p:mc.level.players())if(p.getUUID().equals(control.owner()))return p;return null;}
    private static View view(Minecraft mc){var p=owner(mc);if(p==null)return null;var m=GuardianActionClient.motion(p);var layer=dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess.getPlayerAssociatedData(p).get(com.atlanticpho.destiny2mod.compat.playeranimator.animation.GuardianLocomotionAnimation.ID);
        boolean live=layer instanceof dev.kosmx.playerAnim.api.layered.ModifierLayer<?> l&&l.getAnimation() instanceof com.atlanticpho.destiny2mod.compat.playeranimator.animation.GuardianLocomotionAnimation a&&a.isActive();
        return new View(stage,mc.level.getGameTime(),p.getId(),GuardianActionClient.actionKind(p),m==null?-1:m.start(),m==null?0:m.duration(),m==null?"":m.definition().clip(),mc.options.getCameraType().name(),GuardianActionClient.motionFrame(p,0)!=null,live,GuardianActionClient.hideHeld(p),p.getX(),p.getY(),p.getZ(),ammo(p));}
    private static boolean clean(Minecraft mc){var p=owner(mc);return p==null||GuardianActionClient.actionKind(p)==0&&GuardianActionClient.motionFrame(p,0)==null;}
    private static boolean ack(String state)throws Exception{var a=read(SHARED.resolve("observer-ack.json"),Ack.class);return a!=null&&a.runId().equals(runId)&&a.stage()==stage&&a.state().equals(state);}
    private static String label(){return switch(stage){case 1->"from-fp";case 2->"from-tp";case 3->"cancel";case 4->"element";case 5->"death";case 6->"held-forward";case 7->"front-wall";case 8->"tp-command";default->"finished";};}
    private static boolean cleanupCase(){return stage>=3&&stage<=5||stage==8;}
    private static CameraType initialCamera(){return stage==2?CameraType.THIRD_PERSON_BACK:CameraType.FIRST_PERSON;}
    private static void neutral(Minecraft mc){mc.options.keyUp.setDown(false);mc.options.keyDown.setDown(false);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);mc.options.keyJump.setDown(false);mc.options.keyShift.setDown(false);mc.options.keySprint.setDown(false);mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);}
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void rawMovementInput(MovementInputUpdateEvent event){
        var mc=Minecraft.getInstance();if(!active()||!HOST||finished||!submitted||mc.player==null||event.getEntity()!=mc.player)return;
        var input=event.getInput();rawInputEvent=event;rawInput=new RawInput(stage,mc.level.getGameTime(),++inputSequence,mc.options.keyUp.isDown(),input.up,input.forwardImpulse,input.leftImpulse,GuardianActionClient.actionKind(mc.player)==NATIVE_ACTION);
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void filteredMovementInput(ClientTickEvent.Post event){
        // Production itself uses LOWEST on MovementInputUpdateEvent. Sample after that event
        // has fully completed, avoiding an ordering assumption between equal-priority handlers.
        if(rawInputEvent==null||rawInput==null)return;var input=rawInputEvent.getInput();var raw=rawInput;
        inputFilters.add(new InputFilterView(raw.stage(),raw.time(),raw.sequence(),raw.keyUp(),raw.up(),raw.forward(),raw.left(),input.up,input.forwardImpulse,input.leftImpulse,raw.nativeAction()));rawInputEvent=null;rawInput=null;
    }
    private static void requestCapture(String label,int action){if(capture==null)capture=new Capture(label,stage,frames,action);}
    @SubscribeEvent public static void playerRendered(RenderPlayerEvent.Post event){if(!active()||finished||control==null||!event.getEntity().getUUID().equals(control.owner()))return;var m=event.getRenderer().getModel();pose=new Pose(frames,stage,event.getEntity().level().getGameTime(),m.body.xRot,m.body.yRot,m.leftArm.xRot,m.rightArm.xRot,m.leftLeg.xRot,m.rightLeg.xRot,!event.getEntity().getMainHandItem().isEmpty());}
    @SubscribeEvent public static void rendered(RenderFrameEvent.Post event){if(!active()||finished)return;frames++;if(capture==null||frames<capture.frame()+2)return;var mc=Minecraft.getInstance();try{var v=view(mc);check(v!=null&&v.stage()==capture.stage()&&v.action()==capture.action(),"actual rendered capture phase "+capture.label());if(capture.action()==NATIVE_ACTION)check(v.motion()&&v.layer()&&!v.hideHeld()&&v.clip().equals("native_245048_marksman_a9f9"),"native sample actual clip/layer and held weapon "+capture.label());
        var file=output.resolve(runId+"-"+(HOST?"host":"observer")+"-"+capture.label()+".png");try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(file);}captures.add(file.toString());captureViews.add(v);capturePoses.add(pose!=null&&pose.stage()==stage&&v.time()-pose.time()<=2?pose:null);if(capture.action()==NATIVE_ACTION)capturedActive=true;else capturedClean=true;capture=null;
    }catch(Throwable t){finish(mc,t);}}
    private static void begin(Minecraft mc,int next)throws Exception{neutral(mc);stage=next;age=0;submitted=capturedActive=capturedClean=triggerSent=respawnSent=respawnCompleted=finalSent=verified=forwardReleased=false;cleanupTriggered=deathTriggered=false;cleanupTick=-1;fixtureReady=false;pose=null;priorServerPlayer=null;control=new Control(runId,stage,mc.player.getUUID(),mc.player.getId());write(SHARED.resolve("control.json"),control);if(stage<=8){mc.options.setCameraType(initialCamera());server(mc,p->prepare(p,false));}else fixtureReady=true;}
    private static List<GuardianActionPacket> starts(){return wire.stream().filter(w->w.stage()==stage&&w.direction().equals("S2C")&&w.packet()!=null&&w.packet().action()==NATIVE_ACTION&&w.packet().entityId()==control.ownerEntity()).map(Wire::packet).distinct().toList();}
    private static double sourceDistance(double tick)throws Exception{
        // Independent fixture reading of the frozen data; never call the production distance().
        try(var stream=Objects.requireNonNull(GuardianNativeMarksmanClientSmoke.class.getResourceAsStream("/data/destiny2mod/abilities/native_245048_marksman_a9f9_motion.json"))){
            var samples=JsonParser.parseString(new String(stream.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonArray("samples");
            double previousTime=0,previousDistance=0;
            for(var value:samples){var row=value.getAsJsonObject();double time=row.get("mc_tick").getAsDouble(),distance=row.get("displacement_blocks").getAsDouble();
                if(tick<=time)return time==previousTime?distance:previousDistance+(distance-previousDistance)*(tick-previousTime)/(time-previousTime);
                previousTime=time;previousDistance=distance;
            }return previousDistance;
        }
    }
    private static void verifyMotion(GuardianActionPacket packet,Activation origin,ServerView finalState)throws Exception{
        var rows=serverViews.stream().filter(r->r.stage()==stage&&r.identity()==origin.identity()).toList();
        var proof=new LinkedHashMap<String,Object>();proof.put("stage",stage);proof.put("start",packet.start());proof.put("origin",origin);proof.put("observation_phase","PlayerTick.Post LOWEST, after production movement");
        if(!cleanupCase()){
            var castRows=rows.stream().filter(r->r.time()>=packet.start()&&r.time()<=packet.start()+20).toList();
            var endpoint=castRows.stream().filter(r->r.time()==packet.start()+20).findFirst().orElseThrow(()->new IllegalStateException("No exact server endpoint tick case "+stage));
            check(castRows.size()==21,"all 21 actual server curve ticks captured case "+stage);
            double expected=sourceDistance(20),dx=endpoint.x()-origin.x(),dz=endpoint.z()-origin.z(),maxError=0;
            for(var row:castRows)maxError=Math.max(maxError,Math.hypot(row.x()-origin.x(),row.z()-origin.z()-sourceDistance(row.time()-packet.start())));
            proof.put("actual_server_rows",castRows);proof.put("expected_endpoint",expected);proof.put("endpoint_dx",dx);proof.put("endpoint_dz",dz);proof.put("max_curve_error",maxError);
            if(stage==7){
                proof.put("wall",Map.of("block_x",0,"block_z",6,"bottom_y",80,"top_y_exclusive",84,"centre_distance_from_start",3,"front_face_z",6));
                proof.put("expected_collision_endpoint_z",6-.3);
                motionChecks.add(proof);
                check(castRows.stream().allMatch(r->r.z()<=5.700001),"actual server curve never crosses front wall case 7");
                check(Math.abs(endpoint.z()-5.7)<.002&&Math.abs(dx)<.002&&dz<expected-.5,"single solid wall truncates actual source curve at player collision face case 7");
            }else{
                motionChecks.add(proof);
                check(Math.abs(dx)<.002&&Math.abs(dz-expected)<.002,"actual 20tick server displacement matches frozen 5.071080396 source curve case "+stage);
                check(maxError<.002,"every actual server position follows source curve without extra input movement case "+stage);
                if(stage<=2)check(Math.abs(finalState.z()-origin.z()-expected)<.002&&Math.abs(finalState.x()-origin.x())<.002,"natural final position retains source endpoint case "+stage);
            }
            if(stage==6){
                var actual=inputs.stream().filter(i->i.stage()==6&&i.time()>=packet.start()&&i.time()<packet.start()+20).toList();
                var filtered=inputFilters.stream().filter(i->i.stage()==6&&i.time()>=packet.start()&&i.time()<packet.start()+20).toList();
                var restored=inputFilters.stream().filter(i->i.stage()==6&&i.time()>=packet.start()+20&&i.keyUp()&&!i.nativeAction()).toList();
                var restoredRows=rows.stream().filter(r->r.time()>packet.start()+20&&r.time()<=packet.start()+27).toList();
                proof.put("client_input_samples",actual);proof.put("raw_and_filtered_input",filtered);proof.put("restored_input_with_key_still_held",restored);proof.put("ordinary_walk_after_action_rows",restoredRows);proof.put("input_release_time",inputs.stream().filter(i->i.stage()==6&&!i.keyUp()&&i.time()>=packet.start()+25).mapToLong(InputView::time).min().orElse(-1));
                check(actual.size()>=15&&actual.stream().allMatch(InputView::keyUp),"real forward key remains held during native action case 6");
                check(filtered.size()>=15&&filtered.stream().anyMatch(i->i.rawUp()&&i.rawForward()>0),"actual HIGHEST KeyboardInput is forward and nonzero before production filter case 6");
                check(filtered.stream().filter(InputFilterView::nativeAction).count()>=15&&filtered.stream().filter(InputFilterView::nativeAction).allMatch(i->i.filteredForward()==0&&i.filteredLeft()==0),"actual completed input event filters horizontal input only during native action case 6");
                check(restored.size()>=2&&restored.stream().anyMatch(i->i.rawForward()>0&&i.filteredForward()==i.rawForward()&&i.filteredLeft()==i.rawLeft()),"ordinary horizontal input restored after action while key remains held case 6");
                check(restoredRows.stream().anyMatch(r->r.z()>endpoint.z()+.05),"real ordinary walking resumes after native endpoint case 6");
                check(forwardReleased&&inputs.stream().anyMatch(i->i.stage()==6&&!i.keyUp()&&!i.inputUp()&&i.time()>packet.start()+27),"real forward key and LocalPlayer input released after ordinary walking control case 6");
            }
        }else if(stage<=4||stage==8){
            var after=rows.stream().filter(r->r.time()>=cleanupTick+2).toList();check(after.size()>=20,"actual post-cleanup position window captured case "+stage);
            double minX=after.stream().mapToDouble(ServerView::x).min().orElseThrow(),maxX=after.stream().mapToDouble(ServerView::x).max().orElseThrow();
            double minZ=after.stream().mapToDouble(ServerView::z).min().orElseThrow(),maxZ=after.stream().mapToDouble(ServerView::z).max().orElseThrow();
            proof.put("cleanup_tick",cleanupTick);proof.put("post_cleanup_rows",after);proof.put("x_range",maxX-minX);proof.put("z_range",maxZ-minZ);motionChecks.add(proof);
            check(Math.hypot(maxX-minX,maxZ-minZ)<.002,"actual horizontal position stops after cleanup case "+stage);
            if(stage==8){proof.put("command_destination",List.of(.5,80.,12.5));check(after.stream().allMatch(r->Math.abs(r.x()-.5)<.002&&Math.abs(r.y()-80)<.002&&Math.abs(r.z()-12.5)<.002&&r.busy()==0),"actual /tp destination persists without native curve pullback case 8");}
            var bypass=inputFilters.stream().filter(i->i.stage()==stage&&i.time()>=cleanupTick+2&&!i.nativeAction()).toList();proof.put("post_cleanup_neutral_input",bypass);
            check(bypass.size()>=20&&bypass.stream().allMatch(i->i.rawForward()==i.filteredForward()&&i.rawLeft()==i.filteredLeft()),"post-cleanup neutral input no longer differs between raw and filtered phases case "+stage);
        }
    }
    private static void host(Minecraft mc)throws Exception{
        if(!prepared){if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null||mc.getOverlay()!=null)return;prepared=true;runId="native-marksman-"+System.currentTimeMillis();output=mc.gameDirectory.toPath().resolve("marksman-evidence");Files.createDirectories(output);
            check(com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled(),"PlayerAnimator actually installed");var game=mc.gameDirectory.toPath().toAbsolutePath().normalize();check(game.equals(BASE.resolve("host").toAbsolutePath().normalize()),"isolated host directory");check(mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().startsWith(game.resolve("saves")),"isolated copied world");mc.setScreen(null);mc.options.fov().set(70);mc.options.bobView().set(false);mc.getSingleplayerServer().setUsesAuthentication(false);server(mc,p->prepare(p,true));check(mc.getSingleplayerServer().publishServer(GameType.CREATIVE,false,PORT),"isolated real LAN published");control=new Control(runId,0,mc.player.getUUID(),mc.player.getId());write(SHARED.resolve("control.json"),control);hook(mc);return;}
        if(serverFailure!=null)throw new IllegalStateException("Server fixture failed",serverFailure);if(mc.player==null||mc.level==null)return;var state=serverView;
        if(stage==0){if(mc.getSingleplayerServer().getPlayerCount()!=2)return;if(!positioned){positioned=true;server(mc,p->{for(var q:p.server.getPlayerList().getPlayers())if(q!=p){q.getInventory().clearContent();q.teleportTo(p.serverLevel(),4.5,80,8.5,141,0);}});return;}if(ack("ready")){check(mc.getSingleplayerServer().getPlayerCount()==2,"two real distinct LAN players");begin(mc,1);}return;}
        if(stage==9){var result=read(SHARED.resolve("observer-result.json"),JsonObject.class);if(result!=null&&result.get("run_id").getAsString().equals(runId)){check(result.get("passed").getAsBoolean(),"observer completed sample captures");finish(mc,null);}return;}
        if(!fixtureReady||state==null)return;neutral(mc);
        if(stage==6&&submitted&&!forwardReleased){if(state.packet()!=null&&state.packet().action()==NATIVE_ACTION&&state.time()>=state.packet().start()+25)forwardReleased=true;else mc.options.keyUp.setDown(true);}
        var v=view(mc);if(v!=null)views.add(v);
        if(!submitted){mc.setScreen(null);mc.options.setCameraType(initialCamera());if(age<55||!ack("ready"))return;check(state.ammo().equals(List.of(0,0,0,0))&&state.bricks()==2,"pre-cast four empty magazines and two ready bricks case "+stage);submitted=true;age=0;if(stage==6)mc.options.keyUp.setDown(true);NetworkHandler.sendToServer(new ThrusterRequestPacket(1,0));NetworkHandler.sendToServer(new ThrusterRequestPacket(1,0));return;}
        if(v!=null&&v.action()==NATIVE_ACTION&&!capturedActive&&v.time()-v.start()>=4&&v.time()-v.start()<13){requestCapture(label()+"-active",NATIVE_ACTION);return;}
        if(cleanupCase()&&!triggerSent&&capturedActive&&ack("active")){
            triggerSent=true;if(stage==4){NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,GuardianElement.SOLAR.ordinal()));}
            else server(mc,p->cleanup(p,stage==3?"cancel":stage==5?"death":"tp-command"));return;
        }
        if(stage==4&&triggerSent&&!cleanupTriggered&&state.element()==GuardianElement.SOLAR)server(mc,p->{cleanupTriggered=true;cleanupTick=p.level().getGameTime();clearMagazines(p);lifecycle.add(Map.of("stage",stage,"event","real-element-C2S-accepted","time",cleanupTick,"ammo_reset_is_fixture_probe",true));});
        if(stage==5&&deathTriggered&&!respawnSent&&mc.screen instanceof net.minecraft.client.gui.screens.DeathScreen&&age>35){respawnSent=true;mc.getConnection().send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));return;}
        if(stage==5&&respawnSent&&!respawnCompleted&&mc.player.isAlive()&&priorServerPlayer!=null&&priorServerPlayer!=mc.getSingleplayerServer().getPlayerList().getPlayer(control.owner())){check(true,"actual new server Player instance after real respawn C2S, entityId reuse allowed");respawnCompleted=true;control=new Control(runId,stage,mc.player.getUUID(),mc.player.getId());write(SHARED.resolve("control.json"),control);server(mc,p->{lifecycle.add(Map.of("stage",stage,"event","real-respawn-new-instance","time",p.level().getGameTime(),"old_identity",System.identityHashCode(priorServerPlayer),"new_identity",System.identityHashCode(p),"entity",p.getId()));p.teleportTo(p.serverLevel(),.5,80,3.5,0,0);p.setDeltaMovement(Vec3.ZERO);p.setInvulnerable(true);});}
        if(capture!=null||age<85||!clean(mc)||state.busy()!=0||!state.alive()||cleanupCase()&&!cleanupTriggered||stage==5&&(!respawnCompleted||Math.abs(state.x()-.5)>.002||Math.abs(state.z()-3.5)>.002||Math.abs(state.y()-80)>.1))return;
        if(!verified){
        check(wire.stream().filter(w->w.stage()==stage&&w.direction().equals("C2S")&&w.input().equals("dodge:1,0")).count()==2,"two original forward dodge C2S observed case "+stage);
        var actualStarts=wire.stream().filter(w->w.stage()==stage&&w.packet()!=null&&w.packet().action()==NATIVE_ACTION).map(Wire::packet).distinct().toList();check(actualStarts.size()==1,"duplicate real C2S produced exactly one native cast case "+stage);var packet=actualStarts.getFirst();check(GuardianActionIdentity.valid(packet.instance()),"production cast has instance identity case "+stage);
        var events=activations.stream().filter(a->a.stage()==stage).toList();check(events.size()==1,"one synchronous three-slot activation event case "+stage);var activation=events.getFirst();check(activation.time()==packet.start(),"all equipped reload and packet start share accepted server tick case "+stage);check(activation.ammo().equals(List.of(1,1,1,0))&&activation.nearbyConsumed()&&activation.blockedRetained(),"activation consumes visible nearby brick, preserves wall brick and backpack magazine case "+stage);check(new HashSet<>(activation.weaponInstances()).size()==3,"three actual independent equipped weapon stacks case "+stage);
        check(activation.reserve().equals(List.of(5,6,7,9)),"one brick pickup then three per-stack reserve transfers case "+stage);
        check(mc.options.getCameraType()==initialCamera(),"initial camera restored case "+stage);check(capturedActive,"actual owner native action rendered case "+stage);
        if(!cleanupCase())check(state.ammo().equals(List.of(1,1,1,0)),"natural completion keeps activation reload without backpack reload case "+stage);
        else{check(state.ammo().equals(List.of(0,0,0,0)),"no late reload after cleanup probe case "+stage);check(Math.abs(state.vx())<.002&&Math.abs(state.vz())<.002,"no sustained dodge velocity after cleanup case "+stage);check(state.cooldown()>0,"cleanup retains spent class cooldown case "+stage);}verifyMotion(packet,activation,state);verified=true;}
        if(!capturedClean){requestCapture(label()+"-clean",0);return;}if(!finalSent){write(SHARED.resolve("host-final.json"),Map.of("runId",runId,"stage",stage));finalSent=true;}if(ack("clean"))begin(mc,stage+1);
    }
    private static void observer(Minecraft mc)throws Exception{var next=read(SHARED.resolve("control.json"),Control.class);if(next==null)return;control=next;runId=next.runId();stage=next.stage();if(mc.player==null||mc.level==null||mc.getOverlay()!=null)return;
        if(!prepared){prepared=true;output=mc.gameDirectory.toPath().resolve("marksman-evidence");Files.createDirectories(output);check(com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled(),"PlayerAnimator actually installed");check(!mc.player.getUUID().equals(control.owner()),"observer is a distinct real player");hook(mc);}if(stage==9){finish(mc,null);return;}var p=owner(mc);if(p==null)return;mc.setScreen(null);mc.options.setCameraType(CameraType.FIRST_PERSON);neutral(mc);
        if(stage==8&&p.getZ()>10){mc.player.setYRot((float)Math.toDegrees(Math.atan2(-(p.getX()-mc.player.getX()),p.getZ()-mc.player.getZ())));mc.player.setXRot(0);}
        if(lastStage!=stage){lastStage=stage;age=0;capturedActive=capturedClean=false;pose=null;write(SHARED.resolve("observer-ack.json"),new Ack(runId,stage,"ready"));}if(stage==0)return;var v=view(mc);views.add(v);
        if(capture!=null)return;if(v.action()==NATIVE_ACTION&&!capturedActive&&v.time()-v.start()>=4&&v.time()-v.start()<13){requestCapture(label()+"-active",NATIVE_ACTION);return;}if(capturedActive&&!capturedClean)write(SHARED.resolve("observer-ack.json"),new Ack(runId,stage,"active"));
        var finalState=read(SHARED.resolve("host-final.json"),JsonObject.class);if(finalState==null||!finalState.get("runId").getAsString().equals(runId)||finalState.get("stage").getAsInt()!=stage||!clean(mc))return;check(capturedActive,"remote actual native sample rendered case "+stage);if(!capturedClean){requestCapture(label()+"-clean",0);return;}write(SHARED.resolve("observer-ack.json"),new Ack(runId,stage,"clean"));
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){if(!active()||finished)return;var mc=Minecraft.getInstance();try{mc.noRender=false;mc.options.pauseOnLostFocus=false;mc.options.renderDistance().set(3);mc.options.framerateLimit().set(30);if(++total>9000||++age>1800)throw new IllegalStateException("Native Marksman timeout stage="+stage+" state="+serverView);if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}if(mc.screen instanceof net.minecraft.client.gui.screens.DisconnectedScreen)throw new IllegalStateException("Test LAN disconnected");if(HOST&&submitted&&mc.player!=null&&mc.level!=null)inputs.add(new InputView(stage,mc.level.getGameTime(),mc.options.keyUp.isDown(),mc.player.input.up,mc.player.input.forwardImpulse,GuardianActionClient.actionKind(mc.player)==NATIVE_ACTION));if(HOST)host(mc);else observer(mc);}catch(Throwable t){finish(mc,t);}}
    @SubscribeEvent public static void initialEntities(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event){if(HOST&&!prepared&&!event.getLevel().isClientSide&&!(event.getEntity() instanceof net.minecraft.world.entity.player.Player)&&event.getLevel() instanceof net.minecraft.server.level.ServerLevel level&&level.getServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().startsWith(BASE.resolve("host/saves")))event.setCanceled(true);}
    private static void finish(Minecraft mc,Throwable error){if(finished)return;neutral(mc);finished=true;try{if(output==null){output=mc.gameDirectory.toPath().resolve("marksman-evidence");Files.createDirectories(output);}if(runId==null)runId="native-marksman-failed-"+System.currentTimeMillis();var r=new LinkedHashMap<String,Object>();r.put("run_id",runId);r.put("role",HOST?"host":"observer");r.put("time_utc",Instant.now().toString());r.put("passed",error==null);r.put("error",error==null?null:error.toString());r.put("stage",stage);r.put("checks",checks);r.put("captures",captures);r.put("capture_views",captureViews);r.put("capture_rendered_poses",capturePoses);r.put("views",views);r.put("wire",new ArrayList<>(wire));r.put("server_snapshots",new ArrayList<>(serverViews));r.put("activation_events",new ArrayList<>(activations));r.put("motion_checks",motionChecks);r.put("client_input_samples",inputs);r.put("raw_and_filtered_input_samples",inputFilters);r.put("input_sample_phases","raw=MovementInputUpdateEvent HIGHEST; filtered=ClientTick.Post HIGHEST after complete input event including production LOWEST");r.put("case_count",8);r.put("server_position_observation_phase","PlayerTick.Post LOWEST after production; first five-case run used normal priority and is preserved separately");r.put("lifecycle",new ArrayList<>(lifecycle));r.put("player_animator_installed",com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled());r.put("player_animator_version",net.neoforged.fml.ModList.get().getModContainerById("playeranimator").map(m->m.getModInfo().getVersion().toString()).orElse("absent"));r.put("action",NATIVE_ACTION);r.put("weapon",WEAPON);r.put("source_clip","80A8A9F9");r.put("new_weapon_export_performed",false);r.put("destiny_runtime_or_visual_equivalence_verified",false);r.put("native_fp_tp_route_verified",false);r.put("native_exact_event_frame_verified",false);r.put("activation_basis","Bungie Update 9.1.5 on activation; MC server acceptance transaction, not decoded original native event frame");r.put("fixture_magazines_reset_after_cleanup",true);r.put("all_slots_use_distinct_copies_of_one_light_actual_gun",true);r.put("scope","Single conditional source clip integrated as action47, real MC LAN/C2S/S2C, actual server ammo and lifecycle, owner camera policy and remote rendering; not Destiny live skill selection/FP-TP/event or complete four-element coverage");write(output.resolve(runId+"-"+(HOST?"host":"observer")+".json"),r);if(!HOST)write(SHARED.resolve("observer-result.json"),r);}catch(Throwable t){Destiny2Mod.LOGGER.error("[GuardianNativeMarksmanClientSmoke] receipt write failed",t);}if(error==null)Destiny2Mod.LOGGER.info("[GuardianNativeMarksmanClientSmoke] PASS role={} stage={} captures={}",HOST?"host":"observer",stage,captures.size());else Destiny2Mod.LOGGER.error("[GuardianNativeMarksmanClientSmoke] FAIL role="+(HOST?"host":"observer")+" stage="+stage,error);mc.stop();}
    private GuardianNativeMarksmanClientSmoke(){}
}
