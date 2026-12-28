package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.event.common.GunFireEvent;
import com.atlanticpho.destiny2mod.api.event.common.GunShootEvent;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine;
import com.atlanticpho.destiny2mod.client.render.NativeBeamEffects;
import com.atlanticpho.destiny2mod.client.render.NativeLensRenderer;
import com.atlanticpho.destiny2mod.client.render.NativeMuzzleFlash;
import com.atlanticpho.destiny2mod.client.render.NativeProjectileEffects;
import com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects;
import com.atlanticpho.destiny2mod.client.render.WeaponResourcePreparation;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.LogicalSide;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

/** Three real-input cases in the same frozen client. Inventory ownership must
 * prepare the gun/effects before selection; no manual FX calls or cache reset.
 * Whole-frame timings and actual submission counts do not assert pixels,
 * visual acceptance, exclusive weapon GPU cost or first-ever process use. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class ResourceEffectsClientSmoke {
    private static final String PROPERTY="destiny2mod.resourceEffects";
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    // These are bounded test cases, verified in generated_weapons.json and
    // data/destiny2_gunpack/index/guns, not a production preload list.
    private static final List<String> GUNS=List.of("weapon_2399110176","weapon_4103414242","weapon_814876685");
    private static final List<Map<String,Object>> CASES=new ArrayList<>();
    private static final ArrayDeque<Map<String,Object>> recentFrames=new ArrayDeque<>();
    private static final List<Map<String,Object>> fireFrames=new ArrayList<>();
    private static volatile int phase;
    private static int age,index,total,clientShots;
    private static volatile int serverShots;
    private static volatile boolean staged,serverRestored;
    private static volatile String instance="";
    private static volatile Throwable serverFailure;
    private static volatile Backup backup;
    private static boolean done,restoring,clientRestored,settingsRestored;
    private static MinecraftServer server;
    private static UUID owner;
    private static Path output;
    private static Map<String,Object> row;
    private static Map<String,Long> before;
    private static volatile String failure;
    private static long frameSequence,frameStart,lastFrameStart,firstFireNs,firstFireFrame;
    private static CameraType cameraType;
    private static Entity cameraEntity;
    private static Screen screen;
    private static boolean attackBefore,useBefore,pauseBefore;
    private static float yawBefore,pitchBefore;
    private ResourceEffectsClientSmoke(){}
    private static boolean active(){return Boolean.getBoolean(PROPERTY)&&!done;}
    private static void check(boolean value,String reason){if(!value)throw new IllegalStateException(reason);}
    private static ResourceLocation gun(){return ResourceLocation.fromNamespaceAndPath("destiny2_gunpack",GUNS.get(index));}
    private static String identity(ItemStack stack){return stack.isEmpty()?"":ShotContext.weaponId(stack);}
    private static boolean held(Minecraft mc){return instance.equals(identity(mc.player.getMainHandItem()));}
    private static void next(int value){phase=value;age=0;}

    @SubscribeEvent(priority=EventPriority.LOWEST) public static void tick(ClientTickEvent.Post event){
        if(!active())return;var mc=Minecraft.getInstance();
        try{
            if(phase==0){if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null||mc.getOverlay()!=null)return;start(mc);return;}
            if(phase==6){
                if(serverRestored&&mc.player!=null&&backup!=null){
                    if(mc.player.getInventory().selected!=backup.selected){mc.player.getInventory().selected=backup.selected;mc.getConnection().send(new ServerboundSetCarriedItemPacket(backup.selected));}
                    clientRestored=backup.matches(mc.player.getInventory());if(clientRestored){finish(mc);return;}
                }
                if(++age>200){failure=append(failure,"Original inventory restoration acknowledgement timed out");finish(mc);}return;
            }
            check(++total<12000,"Effects batch timed out");
            if(serverFailure!=null)throw new IllegalStateException("Server fixture failed",serverFailure);
            check(mc.player!=null&&mc.level!=null&&mc.getSingleplayerServer()==server,"Effects test world disconnected");
            check(owner.equals(mc.player.getUUID()),"Effects player changed");
            check(mc.getOverlay()==null,"Unexpected resource reload during real firing case");
            check(++age<1800,"Effects stage timed out: "+phase+" gun="+gun()+" preparation="+WeaponResourcePreparation.snapshotForTest());
            mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(index==2&&phase>=2&&phase<=4);
            switch(phase){
                case 1->{
                    if(!staged||instance.isEmpty()||!instance.equals(identity(mc.player.getInventory().getItem(1))))return;
                    var snapshot=WeaponResourcePreparation.snapshotForTest();
                    if(!row.containsKey("inventory_delivery_snapshot"))row.put("inventory_delivery_snapshot",snapshot);
                    if(!prepared(snapshot))return;
                    row.put("prepared_before_first_hold",snapshot);row.put("actual_owner",Map.of("player_uuid",owner.toString(),"entity_id",mc.player.getId(),"weapon_uuid",instance,"inventory_slot",1));
                    if(index==2)row.put("cube_residency_before_hold",cubeResidency());
                    Destiny2Mod.LOGGER.info("[ResourceEffects] pre-hold ready gun={} owner={}",gun(),instance);
                    mc.player.getInventory().selected=1;mc.getConnection().send(new ServerboundSetCarriedItemPacket(1));
                    row.put("selection_request_frame",frameSequence);next(2);
                }
                case 2->{
                    if(!held(mc)||age<70)return;
                    row.put("selected_snapshot",WeaponResourcePreparation.snapshotForTest());
                    before=counters();row.put("counters_before_trigger",before);row.put("ammo_before_trigger",mc.player.getMainHandItem().getOrDefault(ModDataComponents.GUN_AMMO.get(),0));
                    firstFireNs=0;firstFireFrame=-1;recentFrames.clear();fireFrames.clear();clientShots=serverShots=0;
                    row.put("trigger_press_frame",frameSequence);next(3);
                }
                case 3->{
                    check(held(mc),"Held weapon changed during trigger input");mc.options.keyAttack.setDown(true);
                    if(index==2){
                        var machine=TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getAnimationStateMachine();
                        check(machine instanceof NativeSourceStateMachine,"Trinity native state machine missing");
                        var charge=((NativeSourceStateMachine)machine).chargeController();check(charge!=null,"Trinity charge reader missing");
                        if(age<90||charge.phase()<.99f)return;row.put("actual_release_charge",charge.phase());
                    }else if(age<40)return;
                    mc.options.keyAttack.setDown(false);row.put("trigger_release_frame",frameSequence);next(4);
                }
                case 4->{
                    if(age<120)return;
                    verifyCase(mc);CASES.add(row);
                    if(++index<GUNS.size())stage(mc);else beginRestore(mc,null);
                }
                default->throw new IllegalStateException("Unknown effects fixture phase "+phase);
            }
        }catch(Throwable error){beginRestore(mc,error.toString());}
    }
    private static void start(Minecraft mc)throws Exception{
        check(!Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke"),"Independent effects batch requires the SourceWeapon dispatcher disabled");
        String configured=System.getProperty(PROPERTY+".output","");
        if(configured.isBlank())configured=Path.of(System.getProperty("destiny2mod.resourceLifecycle.output",mc.gameDirectory.toString())).resolve("effects").toString();
        output=Path.of(configured).toAbsolutePath().normalize();Files.createDirectories(output);
        owner=mc.player.getUUID();server=mc.getSingleplayerServer();cameraType=mc.options.getCameraType();cameraEntity=mc.getCameraEntity();screen=mc.screen;
        attackBefore=mc.options.keyAttack.isDown();useBefore=mc.options.keyUse.isDown();pauseBefore=mc.options.pauseOnLostFocus;
        yawBefore=mc.player.getYRot();pitchBefore=mc.player.getXRot();
        mc.setScreen(null);mc.setCameraEntity(mc.player);mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.pauseOnLostFocus=false;
        stage(mc);
    }
    private static void stage(Minecraft mc){
        next(1);staged=false;instance="";firstFireNs=0;firstFireFrame=-1;
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);mc.player.getInventory().selected=0;
        mc.getConnection().send(new ServerboundSetCarriedItemPacket(0));
        row=new LinkedHashMap<>();row.put("gun_id",gun().toString());row.put("registered_item","destiny2mod:"+GUNS.get(index)+"_gun");
        Destiny2Mod.LOGGER.info("[ResourceEffects] staging real input case gun={}",gun());
        row.put("request_origin","real server inventory broadcast, observed by the production inventory ownership lifecycle");row.put("before_inventory_request",WeaponResourcePreparation.snapshotForTest());
        var item=ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,GUNS.get(index)+"_gun");
        server.execute(()->{try{
            var player=server.getPlayerList().getPlayer(owner);check(player!=null,"Missing server fixture player");
            if(backup==null)backup=new Backup(player);
            check(BuiltInRegistries.ITEM.containsKey(item)&&BuiltInRegistries.ITEM.get(item) instanceof GunItem,"Actual registered gun missing: "+item);
            player.setGameMode(GameType.CREATIVE);player.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);player.getInventory().clearContent();player.getInventory().selected=0;
            var stack=new ItemStack(BuiltInRegistries.ITEM.get(item));((GunItem)stack.getItem()).initializeStoredComponents(stack);ShotContext.ensureWeaponId(stack);
            stack.set(ModDataComponents.GUN_AMMO.get(),GunDataAccess.magazineSize(stack));stack.set(ModDataComponents.GUN_RESERVE.get(),100);
            instance=identity(stack);player.getInventory().setItem(1,stack);player.setXRot(-30);player.inventoryMenu.broadcastFullState();staged=true;
        }catch(Throwable error){serverFailure=error;}});
        mc.player.setXRot(-30);
    }
    private static boolean prepared(Map<String,Object> snapshot){
        boolean ownerReady=false,effectReady=false;
        for(var value:(List<?>)snapshot.get("instances")){
            var instanceRow=(Map<?,?>)value;
            if(instance.equals(instanceRow.get("weapon_uuid"))&&gun().toString().equals(instanceRow.get("gun"))&&Boolean.TRUE.equals(instanceRow.get("ready")))ownerReady=true;
        }
        for(var value:(List<?>)snapshot.get("effects")){
            var effect=(Map<?,?>)value;if(gun().toString().equals(effect.get("source"))&&Boolean.TRUE.equals(effect.get("ready")))effectReady=true;
        }
        return ownerReady&&effectReady;
    }
    private static Map<String,Long> counters(){
        var result=new LinkedHashMap<String,Long>();
        result.put("muzzle_mesh_submissions",NativeMuzzleFlash.renderedLayers);result.put("world_shots_queued",NativeWeaponEffects.shotsQueued);result.put("world_shots_started",NativeWeaponEffects.shotsStarted);
        result.put("projectile_entity_paths",NativeProjectileEffects.acceptedEntityPaths);result.put("projectile_tracer_paths",NativeProjectileEffects.acceptedTracerPaths);
        result.put("projectile_body_submissions",NativeProjectileEffects.bodyDrawSubmissions);result.put("projectile_hdr_submissions",NativeProjectileEffects.hdrDrawSubmissions);
        result.put("beam_packets",NativeBeamEffects.acceptedPackets);result.put("beam_segments",NativeBeamEffects.renderedSegments);result.put("beam_draw_submissions",NativeBeamEffects.drawSubmissions);
        result.put("native_lens_mesh_submissions",NativeLensRenderer.renderedMeshes);return result;
    }
    private static void verifyCase(Minecraft mc)throws Exception{
        var after=counters();var deltas=new LinkedHashMap<String,Long>();after.forEach((key,value)->deltas.put(key,value-before.get(key)));
        row.put("counter_deltas",deltas);row.put("client_real_fire_events",clientShots);row.put("server_accepted_shoot_events",serverShots);row.put("ammo_after_trigger",mc.player.getMainHandItem().getOrDefault(ModDataComponents.GUN_AMMO.get(),0));
        row.put("after_shot_preparation",WeaponResourcePreparation.snapshotForTest());row.put("first_fire_ns",firstFireNs);row.put("first_fire_frame",firstFireFrame);row.put("whole_frame_samples",List.copyOf(fireFrames));
        check(clientShots>0&&serverShots>0,"Real client/server shot missing: "+gun());check(!fireFrames.isEmpty(),"No rendered whole-frame sample after actual shot");
        if(index==0){
            check(deltas.get("muzzle_mesh_submissions")>0,"Eyes first-person source muzzle submitted no mesh");
            check(deltas.get("projectile_entity_paths")+deltas.get("projectile_tracer_paths")>0,"Eyes projectile received no actual accepted path");
            check(deltas.get("projectile_body_submissions")>0,"Eyes projectile submitted no body pass");
        }
        if(index==1){check(deltas.get("beam_packets")>=5,"Beam did not receive sustained real trigger packets");check(deltas.get("beam_draw_submissions")>0,"Beam submitted no geometry");check(NativeBeamEffects.activeCount(gun())==0,"Beam did not retire after real trigger release");}
        if(index==2){row.put("cube_residency_after_fire",cubeResidency());check(deltas.get("native_lens_mesh_submissions")>0,"Trinity submitted no native material meshes");row.put("cube_layer_draw_count_available",false);}
        row.put("passed",true);
        Destiny2Mod.LOGGER.info("[ResourceEffects] case PASS gun={} client_fire={} server_shoot={} deltas={}",gun(),clientShots,serverShots,deltas);
    }
    /** Read the existing typed source identity and its real GPU owner. This
     * observes residency without introducing a production test hook. */
    private static List<Map<String,Object>> cubeResidency()throws Exception{
        var profileMethod=NativeLensRenderer.class.getDeclaredMethod("profile",ResourceLocation.class);profileMethod.setAccessible(true);
        var profile=(NativeLensRenderer.Profile)profileMethod.invoke(null,gun());check(profile!=null,"Trinity material profile missing");
        var type=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeBowCubeTexture");
        var cacheField=type.getDeclaredField("CACHE");cacheField.setAccessible(true);var cache=(Map<?,?>)cacheField.get(null);
        var sourceField=NativeLensRenderer.Layer.class.getDeclaredField("cubeSource");sourceField.setAccessible(true);
        var result=new ArrayList<Map<String,Object>>();
        for(var layer:profile.layers)if(layer.gear_variant==54||layer.gear_variant==55){
            var source=sourceField.get(layer);check(source!=null,"Trinity cube source identity missing");
            var uploaded=type.getDeclaredMethod("uploaded",source.getClass());uploaded.setAccessible(true);
            check((boolean)uploaded.invoke(null,source),"Trinity cube was not resident before its consumer");
            var texture=(Integer)cache.get(source);check(texture!=null&&org.lwjgl.opengl.GL11.glIsTexture(texture),"Trinity cube has no live GPU texture");
            result.add(Map.of("variant",layer.gear_variant,"material",layer.material,"gpu_texture",texture,"resident",true,"faces",layer.faces.length,"mips_per_face",layer.faces[0].mips.length));
        }
        check(result.size()==2,"Actual Trinity cube variants54/55 not both discovered");return result;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void clientFire(GunFireEvent event){
        if(!active()||phase!=3&&phase!=4||event.getLogicalSide()!=LogicalSide.CLIENT||!event.getShooter().getUUID().equals(owner)||!instance.equals(identity(event.getGunItemStack())))return;
        clientShots++;if(firstFireNs==0){firstFireNs=System.nanoTime();firstFireFrame=frameSequence;fireFrames.addAll(recentFrames);}
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void serverShot(GunShootEvent event){
        if(active()&&(phase==3||phase==4)&&event.getLogicalSide()==LogicalSide.SERVER&&!event.isCanceled()&&event.getShooter().getUUID().equals(owner)&&instance.equals(identity(event.getGunItemStack())))serverShots++;
    }
    @SubscribeEvent public static void frameStart(RenderFrameEvent.Pre event){if(active()){frameSequence++;frameStart=System.nanoTime();}}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void frameEnd(RenderFrameEvent.Post event){
        if(!active()||frameStart==0)return;long end=System.nanoTime();
        if(phase==3||phase==4){
            var sample=new LinkedHashMap<String,Object>();sample.put("frame",frameSequence);sample.put("start_ns",frameStart);sample.put("whole_frame_wall_ms",(end-frameStart)/1_000_000d);
            if(lastFrameStart!=0)sample.put("start_interval_ms",(frameStart-lastFrameStart)/1_000_000d);
            recentFrames.addLast(sample);while(recentFrames.size()>4)recentFrames.removeFirst();
            if(firstFireNs!=0&&frameSequence-firstFireFrame<=16)fireFrames.add(sample);
        }
        lastFrameStart=frameStart;frameStart=0;
    }
    private static void beginRestore(Minecraft mc,String problem){
        if(problem!=null)failure=append(failure,problem);if(restoring)return;restoring=true;next(6);
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
        if(server==null||backup==null){serverRestored=backup==null;clientRestored=backup==null;finish(mc);return;}
        server.execute(()->{try{restore(server.getPlayerList().getPlayer(owner));}catch(Throwable error){failure=append(failure,"Restore: "+error);}});
    }
    private static synchronized void restore(ServerPlayer player){
        if(serverRestored||backup==null)return;check(player!=null,"Server player missing during restoration");var saved=backup;
        player.getInventory().clearContent();for(int i=0;i<saved.inventory.size();i++)player.getInventory().setItem(i,saved.inventory.get(i).copy());player.getInventory().selected=saved.selected;
        player.setData(ModAttachmentTypes.ARMORY.get(),saved.armory.copy());player.setData(ModAttachmentTypes.ARMORY_VIEW.get(),saved.armoryView.copy());player.setData(ModAttachmentTypes.DISCOVERED_ITEMS.get(),saved.discovered);player.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),saved.classChosen);
        player.setGameMode(saved.gameMode);player.connection.teleport(saved.position.x,saved.position.y,saved.position.z,saved.yaw,saved.pitch);player.inventoryMenu.broadcastFullState();serverRestored=saved.matches(player.getInventory());
    }
    @SubscribeEvent public static void stopping(ServerStoppingEvent event){if(server==event.getServer()&&backup!=null&&!serverRestored)restore(server.getPlayerList().getPlayer(owner));}
    private static void finish(Minecraft mc){
        if(done)return;
        if(cameraType!=null){mc.options.setCameraType(cameraType);mc.setCameraEntity(cameraEntity==null?mc.player:cameraEntity);mc.options.pauseOnLostFocus=pauseBefore;mc.options.keyAttack.setDown(attackBefore);mc.options.keyUse.setDown(useBefore);mc.setScreen(screen);if(mc.player!=null){mc.player.setYRot(yawBefore);mc.player.setXRot(pitchBefore);}settingsRestored=true;}
        if(CASES.size()!=GUNS.size())failure=append(failure,"Not all three real-input cases completed");
        if(!serverRestored||!clientRestored)failure=append(failure,"Original inventory was not verified on both sides");
        try{
            var receipt=new LinkedHashMap<String,Object>();receipt.put("schema","actual_resource_effects_v1");receipt.put("time",Instant.now().toString());
            receipt.put("candidate_sha256",System.getProperty(PROPERTY+".candidate",System.getProperty("destiny2mod.guardianFeedbackCandidate","unbound")));
            receipt.put("plan_sha256",System.getProperty(PROPERTY+".planSha256",System.getProperty("destiny2mod.guardianFeedbackPlanSha256",System.getProperty("destiny2mod.resourceLifecycle.planSha256","unbound"))));
            receipt.put("complete",CASES.size()==GUNS.size());receipt.put("passed",failure==null);receipt.put("failure",failure);receipt.put("cases",CASES);if(failure!=null&&row!=null&&!CASES.contains(row))receipt.put("incomplete_case",row);
            receipt.put("server_inventory_restored",serverRestored);receipt.put("client_inventory_restored",clientRestored);receipt.put("camera_input_settings_restored",settingsRestored);
            receipt.put("visual_acceptance",false);receipt.put("audible_acceptance",false);receipt.put("boundary","Real keyAttack through production client/server firing, observed submissions and resident cube owners. Whole-frame wall timings are not exclusive weapon GPU time; no pixel or reference-parity assertion.");
            if(output==null)output=mc.gameDirectory.toPath().resolve("effects");Files.createDirectories(output);Files.writeString(output.resolve("resource-effects-acceptance.json"),JSON.toJson(receipt));
        }catch(Throwable error){failure=append(failure,"Receipt write: "+error);Destiny2Mod.LOGGER.error("[ResourceEffects] receipt failed",error);}
        done=true;System.setProperty(PROPERTY,"false");
        if(failure==null){Destiny2Mod.LOGGER.info("[ResourceEffects] PASS real-input cases={}",CASES.size());System.setProperty("destiny2mod.arcIntegrationClientSmoke","true");}
        else{Destiny2Mod.LOGGER.error("[ResourceEffects] FAIL {}",failure);mc.stop();}
    }
    private static String append(String prior,String next){return prior==null?next:prior+"; "+next;}
    private static final class Backup {
        final List<ItemStack> inventory;final int selected;final CompoundTag armory,armoryView;final List<String> discovered;
        final boolean classChosen;final GameType gameMode;final Vec3 position;final float yaw,pitch;
        Backup(ServerPlayer player){
            var items=new ArrayList<ItemStack>();for(int i=0;i<player.getInventory().getContainerSize();i++)items.add(player.getInventory().getItem(i).copy());inventory=List.copyOf(items);selected=player.getInventory().selected;
            armory=player.getData(ModAttachmentTypes.ARMORY.get()).copy();armoryView=player.getData(ModAttachmentTypes.ARMORY_VIEW.get()).copy();discovered=List.copyOf(player.getData(ModAttachmentTypes.DISCOVERED_ITEMS.get()));classChosen=player.getData(ModAttachmentTypes.CLASS_CHOSEN.get());
            gameMode=player.gameMode.getGameModeForPlayer();position=player.position();yaw=player.getYRot();pitch=player.getXRot();
        }
        boolean matches(Inventory actual){if(actual.selected!=selected||actual.getContainerSize()!=inventory.size())return false;for(int i=0;i<inventory.size();i++)if(!ItemStack.matches(inventory.get(i),actual.getItem(i)))return false;return true;}
    }
}
