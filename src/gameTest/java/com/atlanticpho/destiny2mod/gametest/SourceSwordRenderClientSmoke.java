package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.AbilityClient;
import com.atlanticpho.destiny2mod.client.input.SourceSwordInput;
import com.atlanticpho.destiny2mod.client.render.MeshShaders;
import com.atlanticpho.destiny2mod.client.render.NativeLensRenderer;
import com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.lwjgl.opengl.GL11;

/** Test-only real third-person rendering. CPU timings include the real item
 * submission; they are not GPU timestamps or a claim of original visual parity. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class SourceSwordRenderClientSmoke {
    private static final String PACK="photon_v1.3a + Clrwl_1.0.5.zip";
    private static final String[] GUNS={"weapon_3487253372","weapon_3366545721","weapon_1270948323"};
    private static final String[] STAGES={"standing","moving","light-attacking","heavy-attacking","guarding","guarded-heavy","camera-and-weapon-switch","standing-after-switch","front-grip","front-guard-grip","front-heavy-grip","guard-moving"};
    private static final Map<Path,byte[]> CONFIG=new LinkedHashMap<>();
    private static final JsonObject RECEIPT=new JsonObject();
    private static final JsonArray CASES=new JsonArray();
    private static final ArrayList<Long> FRAME_CPU=new ArrayList<>();
    private static Path output;
    private static int phase,age,startup,index,stage,glErrors,measuredFrames,lastScreenshot=-1;
    private static long started,frameStarted,uploadBaseline,verticesBaseline,hitsBaseline,drawsBaseline,shadowBaseline;
    private static boolean prepared,finished,measuring,sawAction,stageGuard,stageLight,stageHeavy,stagePoweredHeavy,stageGuardMoving;
    private static volatile boolean equipped;
    private static volatile String instance,failure;
    private static final java.util.Set<String> ACTIONS=new java.util.LinkedHashSet<>();
    private static final java.util.Set<String> STAGE_ACTIONS=new java.util.LinkedHashSet<>();
    private SourceSwordRenderClientSmoke(){}
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.sourceSwordRenderClientSmoke");}
    private static void check(boolean value,String why){if(!value)throw new AssertionError("Sword render fixture: "+why);}
    private static Object callStatic(String type,String name)throws Exception{return Class.forName(type).getMethod(name).invoke(null);}
    private static Object call(Object owner,String name,Class<?> type,Object value)throws Exception{var m=owner.getClass().getMethod(name,type);m.setAccessible(true);return m.invoke(owner,value);}
    private static Object call(Object owner,String name)throws Exception{var m=owner.getClass().getMethod(name);m.setAccessible(true);return m.invoke(owner);}
    private static void configure(Minecraft mc)throws Exception{
        Path game=mc.gameDirectory.toPath().toRealPath();check(game.equals(Path.of("E:/destiny2mod-workspace/validation/runs/fallen-client-smoke").toRealPath()),"only disposable game directory");
        output=game.resolve("source-sword-render-runtime");Files.createDirectories(output);
        var user=Path.of("E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/shaderpacks");
        byte[] pack=Files.readAllBytes(user.resolve(PACK));Files.write(game.resolve("shaderpacks/"+PACK),pack);
        RECEIPT.addProperty("actual_shaderpack",PACK);RECEIPT.addProperty("actual_shaderpack_sha256",HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(pack)));
        var config=callStatic("net.irisshaders.iris.Iris","getIrisConfig");var field=config.getClass().getDeclaredField("propertiesPath");field.setAccessible(true);
        Path iris=((Path)field.get(config)).toRealPath();check(iris.equals(game.resolve("config/iris.properties").toRealPath()),"developer Iris configuration");CONFIG.put(iris,Files.readAllBytes(iris));
        Path options=game.resolve("shaderpacks/"+PACK+".txt");CONFIG.put(options,Files.exists(options)?Files.readAllBytes(options):null);
        var properties=new Properties();if(Files.exists(user.resolve(PACK+".txt")))properties.load(new ByteArrayInputStream(Files.readAllBytes(user.resolve(PACK+".txt"))));
        var bytes=new ByteArrayOutputStream();properties.store(bytes,"Disposable sword renderer fixture, user settings read-only");Files.write(options,bytes.toByteArray());
        RECEIPT.add("actual_pack_options",new com.google.gson.Gson().toJsonTree(properties));
        boolean irisEnabled=Boolean.parseBoolean(System.getProperty("destiny2mod.sourceSwordRenderIris","true"));
        call(config,"setShaderPackName",String.class,PACK);call(config,"setShadersEnabled",boolean.class,irisEnabled);call(config,"save");callStatic("net.irisshaders.iris.Iris","reload");
        check(MeshShaders.isIrisShaderPackInUse()==irisEnabled,"requested real shaderpack mode active");
        if(irisEnabled)check(!(boolean)callStatic("net.irisshaders.iris.Iris","isFallback"),"Iris is not fallback");
        RECEIPT.addProperty("actual_shaderpack_enabled",irisEnabled);
        boolean animator=com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled();
        RECEIPT.addProperty("actual_player_animator_installed",animator);
        check(animator==Boolean.getBoolean("destiny2mod.sourceSwordExpectedPlayerAnimator"),"requested optional PlayerAnimator mode actually loaded");
    }
    private static void restore()throws Exception{
        for(var e:CONFIG.entrySet())if(e.getValue()==null)Files.deleteIfExists(e.getKey());else Files.write(e.getKey(),e.getValue());
        if(!CONFIG.isEmpty())callStatic("net.irisshaders.iris.Iris","reload");
        for(var e:CONFIG.entrySet()){if(e.getValue()==null)Files.deleteIfExists(e.getKey());else Files.write(e.getKey(),e.getValue());
            check(e.getValue()==null?!Files.exists(e.getKey()):java.util.Arrays.equals(e.getValue(),Files.readAllBytes(e.getKey())),"developer configuration restored exactly");}
        RECEIPT.addProperty("disposable_configuration_restored_exactly",true);
    }
    private static ItemStack weapon(String name){var held=new ItemStack(ModRegistry.GENERATED_GUNS.get(name).value());((GunItem)held.getItem()).initializeStoredComponents(held);
        held.set(ModDataComponents.GUN_AMMO.get(),65);ShotContext.ensureWeaponId(held);return held;}
    private static void select(Minecraft mc,int slot){mc.player.getInventory().selected=slot;mc.getConnection().send(new ServerboundSetCarriedItemPacket(slot));}
    private static void equip(Minecraft mc){
        equipped=false;sawAction=false;var uuid=mc.player.getUUID();int selected=index;select(mc,0);
        mc.getSingleplayerServer().execute(()->{try{
            var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);var level=player.serverLevel();player.setGameMode(GameType.CREATIVE);player.setInvulnerable(true);
            player.getAbilities().flying=false;player.onUpdateAbilities();level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
            for(int x=-10;x<=10;x++)for(int z=-18;z<=10;z++){level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);for(int y=80;y<=85;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);}
            for(var entity:level.getEntitiesOfClass(net.minecraft.world.entity.decoration.ArmorStand.class,new net.minecraft.world.phys.AABB(-10,78,-18,10,86,10)))entity.discard();
            var held=weapon(GUNS[selected]);instance=ShotContext.weaponId(held);player.getInventory().setItem(0,held);player.getInventory().setItem(1,weapon("weapon_4230965989"));player.getInventory().selected=0;
            player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND,ItemStack.EMPTY);player.teleportTo(level,0,80,4,180,0);player.inventoryMenu.broadcastFullState();equipped=true;
        }catch(Throwable error){failure=error.toString();}});
    }
    private static void measurement(){
        measuring=true;measuredFrames=0;FRAME_CPU.clear();SourceSwordRenderWitness.clear();
        uploadBaseline=SourceSwordMeshRender.uploadedMeshes;verticesBaseline=SourceSwordMeshRender.uploadedVertices;
        hitsBaseline=SourceSwordMeshRender.cacheHits;drawsBaseline=SourceSwordMeshRender.drawnMeshes;shadowBaseline=NativeLensRenderer.shadowCapturesRejected;
    }
    private static void completeStage(){
        measuring=false;var row=new JsonObject();row.addProperty("weapon",GUNS[index]);row.addProperty("stage",STAGES[stage]);row.addProperty("measured_frames",measuredFrames);
        row.add("frame_cpu_ms",SourceSwordRenderWitness.stats(FRAME_CPU));row.add("actual_render_observers",SourceSwordRenderWitness.sample());
        row.addProperty("hot_gpu_uploads",SourceSwordMeshRender.uploadedMeshes-uploadBaseline);row.addProperty("hot_uploaded_vertices",SourceSwordMeshRender.uploadedVertices-verticesBaseline);
        row.addProperty("actual_cache_hits",SourceSwordMeshRender.cacheHits-hitsBaseline);row.addProperty("actual_gpu_mesh_draws",SourceSwordMeshRender.drawnMeshes-drawsBaseline);
        row.addProperty("actual_shadow_captures_rejected",NativeLensRenderer.shadowCapturesRejected-shadowBaseline);row.addProperty("pending_rigid_commands",SourceSwordMeshRender.pendingDraws());
        row.addProperty("cpu_timing_is_not_gpu_timestamp",true);row.addProperty("full_visual_parity_verified",false);CASES.add(row);
        row.add("actual_server_action_states",new com.google.gson.Gson().toJsonTree(STAGE_ACTIONS));row.addProperty("actual_guard_state_seen",stageGuard);
        check(measuredFrames>=60,"stable segment measured at least sixty actual frames");check(SourceSwordMeshRender.pendingDraws()==0,"item draw queue empty at frame boundary");
        check(SourceSwordRenderWitness.sample().get("actual_palm_mount_samples").getAsInt()>0,"real sword mesh palm attachment observed");
        if(stage==0||stage==7){check(SourceSwordMeshRender.uploadedMeshes==uploadBaseline,"standing stable segment has zero hot GPU reuploads");
            if(index==0)check(SourceSwordMeshRender.drawnMeshes>drawsBaseline,"Lament standing cached mesh drawn in real renderer");
            // Bequest already takes the older no-surface resident VBO route;
            // it must actually render, but need not enter the new surface cache.
            check(SourceSwordRenderWitness.sample().getAsJsonObject("main_item_draw_cpu_ms").get("samples").getAsInt()>0,"standing actual third-person item renderer observed");}
        if(stage==2)check(stageLight,"left-button stage produced server light action");
        if(stage==3)check(stageHeavy,"right-button stage produced server heavy action");
        if(stage==4||stage==9){check(stageGuard,"held C stage produced server guarding state");
            check(SourceSwordRenderWitness.sample().get("actual_static_guard_rendered_ticks").getAsInt()>=12,"actual stationary guard pelvis/legs retain original standing base");}
        if(stage==5&&index==0)check(stagePoweredHeavy,"Lament actual guarded-heavy stage uses its own powered action");
        if(stage==11){check(stageGuardMoving,"actual guard and movement use original gait plus chest-relative original guard");
            var observed=SourceSwordRenderWitness.sample();
            check(observed.get("actual_guard_moving_rendered_ticks").getAsInt()>=12,"actual player renderer observed guard walking over twelve ticks without test pre-sampling");
            check(observed.get("actual_guard_moving_leg_range_radians").getAsDouble()>.05,"final rendered legs change during guard movement, not only a locomotion debug label");}
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST)public static void before(RenderFrameEvent.Pre ignored){if(enabled()&&!finished&&measuring)frameStarted=System.nanoTime();}
    @SubscribeEvent(priority=EventPriority.LOWEST)public static void frame(RenderFrameEvent.Post ignored){
        if(!enabled()||finished)return;var mc=Minecraft.getInstance();for(int error;(error=GL11.glGetError())!=GL11.GL_NO_ERROR;)glErrors++;
        if(measuring){FRAME_CPU.add(System.nanoTime()-frameStarted);measuredFrames++;if(SourceSwordMeshRender.pendingDraws()!=0)failure="Rigid sword commands survived actual frame boundary";}
        if(phase==2&&(age==45||age==75||stage==11&&age==55)&&lastScreenshot!=age){lastScreenshot=age;
            try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(output.resolve(String.format("%d-%s-%s-%03d.png",index,GUNS[index],STAGES[stage],age)));}
            catch(Throwable error){failure=error.toString();}
        }
    }
    private static void finish(Minecraft mc,String status,Throwable error){
        finished=true;measuring=false;if(error!=null){RECEIPT.addProperty("failure",error.toString());Destiny2Mod.LOGGER.error("[SourceSwordRenderClientSmoke] FAIL",error);}
        try{restore();}catch(Throwable e){status="FAIL";RECEIPT.addProperty("restore_failure",e.toString());}
        RECEIPT.addProperty("status",status);RECEIPT.addProperty("schema","actual_source_sword_render_v1");RECEIPT.addProperty("gl_errors",glErrors);RECEIPT.add("cases",CASES);
        RECEIPT.add("actual_server_action_states",new com.google.gson.Gson().toJsonTree(ACTIONS));RECEIPT.addProperty("normal_attack_input_reached_server",sawAction);
        RECEIPT.addProperty("old_export_used",false);RECEIPT.addProperty("native_animation_or_pose_replaced",false);RECEIPT.addProperty("user_configuration_modified",false);
        RECEIPT.addProperty("mc_grip_policy","mc_palm_grip_v1");RECEIPT.addProperty("original_ik_recovered",false);
        RECEIPT.addProperty("sword_input_contract","left=light; right=heavy; held C=guard; guarded-heavy test combines held C and right");
        RECEIPT.addProperty("reported_world_duplicate_visually_closed",false);RECEIPT.addProperty("complete_performance_issue_closed",false);
        RECEIPT.addProperty("boundary","Actual third-person GPU submissions, hot uploads, per-frame/item CPU timings and shadow-to-main queue isolation. Screenshots need review; this does not prove complete original visual fidelity or hardware-independent FPS.");
        try{Files.createDirectories(output);Files.writeString(output.resolve("acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(RECEIPT));}catch(Exception e){Destiny2Mod.LOGGER.error("[SourceSwordRenderClientSmoke] receipt write",e);}
        Destiny2Mod.LOGGER.info("[SourceSwordRenderClientSmoke] {}",status);mc.stop();
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)public static void tick(ClientTickEvent.Post ignored){
        if(!enabled()||finished)return;var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(output==null)output=mc.gameDirectory.toPath().resolve("source-sword-render-runtime");
        try{
            if(failure!=null||SourceSwordRenderWitness.failure()!=null)throw new AssertionError(failure!=null?failure:SourceSwordRenderWitness.failure());
            if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
            if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){check(++startup<2400,"startup deadline");return;}
            if(!prepared){prepared=true;started=System.nanoTime();configure(mc);mc.setScreen(null);mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);mc.options.fov().set(70);mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);equip(mc);phase=1;age=0;return;}
            check(System.nanoTime()-started<300_000_000_000L,"five-minute deadline");age++;mc.getToasts().clear();
            mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);mc.options.keyUp.setDown(false);mc.options.keySprint.setDown(false);AbilityClient.MELEE.setDown(false);
            if(phase==1){if(equipped&&age>50&&instance.equals(ShotContext.weaponId(mc.player.getMainHandItem()))){phase=2;stage=0;age=0;lastScreenshot=-1;mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);}}
            else if(phase==2){
                if(age==30)measurement();
                if(stage==1){mc.options.keyUp.setDown(age<80);mc.player.setYRot(180+(float)Math.sin(age/10.)*15);}
                else if(stage==2){mc.options.keyAttack.setDown(age==6||age==7||age==38||age==39||age==68||age==69);mc.player.setYRot(180+(float)Math.sin(age/13.)*8);}
                else if(stage==3){mc.options.keyUse.setDown(age==6||age==7||age==38||age==39||age==68||age==69);}
                else if(stage==4){AbilityClient.MELEE.setDown(age<80);}
                else if(stage==5){AbilityClient.MELEE.setDown(age<65);mc.options.keyUse.setDown(age==18||age==19||age==50||age==51);}
                else if(stage==6){if(age==10)mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);if(age==30){select(mc,1);mc.options.setCameraType(CameraType.FIRST_PERSON);}if(age==60){select(mc,0);mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);}}
                else if(stage>=8){mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                    if(stage==9)AbilityClient.MELEE.setDown(age<80);
                    if(stage==10)mc.options.keyUse.setDown(age==6||age==7||age==38||age==39||age==68||age==69);
                    if(stage==11){
                        if(age==1){var owner=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                            var p=mc.getSingleplayerServer().getPlayerList().getPlayer(owner);p.connection.teleport(0,80,4,180,0);p.connection.resetPosition();});}
                        AbilityClient.MELEE.setDown(age<80);mc.options.keyUp.setDown(age>10&&age<65);}}
                var action=SourceSwordInput.state(mc.player);if(action!=null){ACTIONS.add(GUNS[index]+":"+action.action());STAGE_ACTIONS.add(action.action());stageGuard|=action.guarding();
                    stageLight|=action.action().startsWith("light_");stageHeavy|=action.action().startsWith("heavy");stagePoweredHeavy|=action.action().equals("powered_heavy");if(stageLight||stageHeavy)sawAction=true;}
                if(stage==11&&action!=null&&action.guarding()){
                    var motion=com.atlanticpho.destiny2mod.client.animation.SourceSwordPose.debug(mc.player);
                    if(motion!=null&&motion.mode().equals("guard_locomotion")&&motion.speed()>.5&&motion.clips().size()>1)stageGuardMoving=true;
                    if(age==45)check(mc.player.onGround()&&motion!=null&&motion.mode().equals("guard_locomotion"),"guard-moving visual witness stays on actual test floor");
                }
                if(age>90){completeStage();age=0;lastScreenshot=-1;STAGE_ACTIONS.clear();stageGuard=stageLight=stageHeavy=stagePoweredHeavy=stageGuardMoving=false;if(++stage>=STAGES.length){check(sawAction,"normal sword input produced an actual server attack state");
                    if(++index<GUNS.length){equip(mc);phase=1;}else{check(glErrors==0,"zero GL errors");finish(mc,"PASS",null);}}}
            }
        }catch(Throwable error){finish(mc,"FAIL",error);}
    }
}
