package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.SuperClient;
import com.atlanticpho.destiny2mod.client.render.ClientTracerStore;
import com.atlanticpho.destiny2mod.client.render.MeshShaders;
import com.atlanticpho.destiny2mod.client.render.NativeBeamEffects;
import com.atlanticpho.destiny2mod.client.render.NativeProjectileEffects;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.ServerMessageTracer;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.lwjgl.opengl.GL11;

/** Controlled client-packet stress of the actual current production renderer.
 * This is deliberately not claimed to be a natural single-weapon firing rate.
 * The same current-resource profiles and deterministic packet workload run on
 * both production revisions. Test classes and mixins live only in gameTest. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class SourceProjectilePerfClientSmoke {
    private static final String PACK="photon_v1.3a + Clrwl_1.0.5.zip";
    private static final String[] GUNS={"weapon_2399110176","weapon_370712896","weapon_1594120904","weapon_4230965989","weapon_4103414242","weapon_1363238943"};
    private static final int[] COUNTS={1,16,64};
    private static final Map<Path,byte[]> CONFIG=new LinkedHashMap<>();
    private static final JsonObject RECEIPT=new JsonObject();
    private static final JsonArray CASES=new JsonArray();
    private static final ArrayList<Long> FRAME_CPU=new ArrayList<>(),FRAME_ALLOC=new ArrayList<>(),FRAME_INTERVAL=new ArrayList<>(),ACTIVE=new ArrayList<>();
    private static final ArrayList<ArmorStand> ACTORS=new ArrayList<>();
    private static final Field PATHS=field(NativeProjectileEffects.class,"PATHS"),BEAMS=field(NativeBeamEffects.class,"BEAMS");
    private static int startup,phase,age,index=-1,glErrors,lastCapture=-1,measuredFrames,packetSerial;
    private static boolean prepared,finished,measuring,occluding;
    private static int occlusionCase;
    private static volatile boolean worldReady,wallReady;
    private static volatile String failure;
    private static Path output;
    private static long started,frameStarted,frameAllocated,lastFrame,bodyDraws,hdrDraws,bodyQuads,hdrQuads,beamDraws,beamQuads,pathsAccepted,beamPackets;
    private static ArmorStand observer;
    private static Field field(Class<?> type,String name){try{var f=type.getDeclaredField(name);f.setAccessible(true);return f;}catch(Exception e){throw new ExceptionInInitializerError(e);}}
    private static Map<?,?> paths(){try{return (Map<?,?>)PATHS.get(null);}catch(Exception e){throw new IllegalStateException(e);}}
    private static Map<?,?> beams(){try{return (Map<?,?>)BEAMS.get(null);}catch(Exception e){throw new IllegalStateException(e);}}
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.sourceProjectilePerfClientSmoke");}
    private static boolean iris(){return Boolean.getBoolean("destiny2mod.projectilePerfIris");}
    private static boolean beam(){return index>=0&&index/3>=4;}
    private static String gun(){return GUNS[Math.max(0,index)/3];}
    private static int count(){return index<0?0:occluding?1:COUNTS[index%3];}
    private static void check(boolean value,String why){if(!value)throw new AssertionError("Projectile performance fixture: "+why);}
    private static Object callStatic(String type,String name)throws Exception{return Class.forName(type).getMethod(name).invoke(null);}
    private static Object call(Object owner,String name,Class<?> type,Object value)throws Exception{var m=owner.getClass().getMethod(name,type);m.setAccessible(true);return m.invoke(owner,value);}
    private static String sha(byte[] b)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}
    private static void superTimingContract()throws ReflectiveOperationException{
        var method=SuperClient.class.getDeclaredMethod("remainingTicks",int.class,long.class,long.class);method.setAccessible(true);
        String[] names={"authoritative_zero_clock_rewind","authoritative_zero_current","positive_elapsed","positive_exact_expiry","positive_after_expiry","positive_clock_rewind","elapsed_exceeds_signed_int","elapsed_long_max","late_long_clock","long_difference_overflow","reverse_extreme_clock"};
        long[][] inputs={{0,100,99,0},{0,100,100,0},{360,100,105,355},{360,100,460,0},{360,100,461,0},{360,100,99,360},
            {360,100,100L+Integer.MAX_VALUE+1,0},{360,0,Long.MAX_VALUE,0},{360,Long.MAX_VALUE-5,Long.MAX_VALUE,355},
            {360,Long.MIN_VALUE,Long.MAX_VALUE,0},{360,Long.MAX_VALUE,Long.MIN_VALUE,360}};
        var cases=new JsonArray();var contract=new JsonObject();contract.addProperty("actual_production_method","SuperClient.remainingTicks(int remaining,long received,long now)");contract.add("cases",cases);RECEIPT.add("actual_super_clock_contract",contract);
        for(int i=0;i<inputs.length;i++){
            var input=inputs[i];int actual=(Integer)method.invoke(null,(int)input[0],input[1],input[2]);
            var row=new JsonObject();row.addProperty("case",names[i]);row.addProperty("source_remaining",input[0]);row.addProperty("received_tick",input[1]);row.addProperty("current_tick",input[2]);row.addProperty("expected",input[3]);row.addProperty("actual",actual);cases.add(row);
            check(actual==input[3],"actual super clock contract "+names[i]);
        }
        contract.addProperty("status","PASS");
    }
    private static void configure(Minecraft mc)throws Exception{
        Path game=mc.gameDirectory.toPath().toRealPath();check(game.equals(Path.of("E:/destiny2mod-workspace/validation/runs/fallen-client-smoke").toRealPath()),"only disposable client directory");
        String label=System.getProperty("destiny2mod.projectilePerfLabel","current");check(label.matches("[a-zA-Z0-9_-]+"),"bounded label");
        output=game.resolve("source-projectile-perf-runtime/"+label+(iris()?"-photon":"-vanilla"));Files.createDirectories(output);
        var config=callStatic("net.irisshaders.iris.Iris","getIrisConfig");var f=config.getClass().getDeclaredField("propertiesPath");f.setAccessible(true);
        Path irisFile=((Path)f.get(config)).toRealPath();check(irisFile.equals(game.resolve("config/iris.properties").toRealPath()),"developer Iris config");CONFIG.put(irisFile,Files.readAllBytes(irisFile));
        if(iris()){
            var user=Path.of("E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/shaderpacks");byte[] pack=Files.readAllBytes(user.resolve(PACK));
            Files.createDirectories(game.resolve("shaderpacks"));Files.write(game.resolve("shaderpacks/"+PACK),pack);
            RECEIPT.addProperty("actual_shaderpack",PACK);RECEIPT.addProperty("actual_shaderpack_sha256",sha(pack));
            Path options=game.resolve("shaderpacks/"+PACK+".txt");CONFIG.put(options,Files.exists(options)?Files.readAllBytes(options):null);
            var p=new Properties();if(Files.exists(user.resolve(PACK+".txt")))p.load(new ByteArrayInputStream(Files.readAllBytes(user.resolve(PACK+".txt"))));p.setProperty("TAA","true");
            var bytes=new ByteArrayOutputStream();p.store(bytes,"Disposable projectile perf fixture; user configuration read-only");Files.write(options,bytes.toByteArray());
            RECEIPT.add("actual_shaderpack_options",new Gson().toJsonTree(p));call(config,"setShaderPackName",String.class,PACK);
        }
        call(config,"setShadersEnabled",boolean.class,iris());
    }
    private static void activateShaders()throws Exception{
        var config=callStatic("net.irisshaders.iris.Iris","getIrisConfig");config.getClass().getMethod("save").invoke(config);callStatic("net.irisshaders.iris.Iris","reload");
        check(MeshShaders.isIrisShaderPackInUse()==iris(),"requested actual shader state");
        if(iris())check(!(boolean)callStatic("net.irisshaders.iris.Iris","isFallback"),"actual Photon not fallback");
    }
    private static void restore()throws Exception{
        for(var e:CONFIG.entrySet())if(e.getValue()==null)Files.deleteIfExists(e.getKey());else Files.write(e.getKey(),e.getValue());
        if(!CONFIG.isEmpty())callStatic("net.irisshaders.iris.Iris","reload");
        for(var e:CONFIG.entrySet()){if(e.getValue()==null)Files.deleteIfExists(e.getKey());else Files.write(e.getKey(),e.getValue());check(e.getValue()==null?!Files.exists(e.getKey()):Arrays.equals(e.getValue(),Files.readAllBytes(e.getKey())),"configuration restoration exact");}
        RECEIPT.addProperty("disposable_configuration_restored_exactly",true);
    }
    private static void prepareWorld(Minecraft mc){
        var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{try{
            var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);var level=player.serverLevel();
            com.atlanticpho.destiny2mod.ability.FistsAbilities.cancel(player);com.atlanticpho.destiny2mod.ability.ArcClassAbilities.cancel(player);
            player.setData(ModAttachmentTypes.SUPER_CHARGE.get(),0);player.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);player.setData(ModAttachmentTypes.ARC_BUSY.get(),0);com.atlanticpho.destiny2mod.ability.FistsAbilities.sync(player);
            player.setGameMode(GameType.CREATIVE);player.setInvulnerable(true);level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
            for(int x=-16;x<=16;x++)for(int z=-8;z<=72;z++){level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);for(int y=80;y<=89;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);}
            for(var e:level.getEntitiesOfClass(ArmorStand.class,new net.minecraft.world.phys.AABB(-20,75,-12,20,100,80)))e.discard();
            player.getInventory().clearContent();player.setItemSlot(EquipmentSlot.OFFHAND,ItemStack.EMPTY);player.teleportTo(level,0,80,-4,0,0);player.inventoryMenu.broadcastFullState();worldReady=true;
        }catch(Throwable e){failure=e.toString();}});
    }
    private static void camera(Minecraft mc){
        observer=new ArmorStand(mc.level,8,82,0);observer.setYRot(23);observer.yRotO=23;observer.setXRot(3);observer.xRotO=3;
        observer.xo=observer.xOld=8;observer.yo=observer.yOld=82;observer.zo=observer.zOld=0;mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);mc.setCameraEntity(observer);
    }
    private static void clear(Minecraft mc){paths().clear();beams().clear();for(var actor:ACTORS)actor.discard();ACTORS.clear();}
    private static void scene(Minecraft mc){
        clear(mc);age=0;lastCapture=-1;packetSerial=0;measuring=false;lastFrame=0;
        SourceProjectilePerfWitness.scene(beam()?"beam":"projectile",output.resolve("pixels"));
        if(index>=0){var id=ResourceLocation.parse("destiny2_gunpack:"+gun());
            if(beam()){
                check(NativeBeamEffects.profile(id)!=null,"actual native beam profile "+id);
                for(int n=0;n<count();n++){var actor=new ArmorStand(mc.level,0,-200,0);actor.setId(-1900000-n);actor.setInvisible(true);actor.setNoGravity(true);
                    var held=new ItemStack(ModRegistry.GENERATED_GUNS.get(gun()).value());((GunItem)held.getItem()).initializeStoredComponents(held);actor.setItemSlot(EquipmentSlot.MAINHAND,held);mc.level.addEntity(actor);ACTORS.add(actor);}
            }else check(NativeProjectileEffects.profile(id)!=null,"actual native projectile profile "+id);
        }
    }
    private static void feed(Minecraft mc){
        if(index<0)return;var id=ResourceLocation.parse("destiny2_gunpack:"+gun());
        if(beam()){
            for(int n=0;n<count();n++){var p=origin(n);ClientTracerStore.add(new ServerMessageTracer(p,new Vec3(0,0,1),0,26,ACTORS.get(n).getId(),id));}
        }else {
            int missing=count()-paths().size();for(int n=0;n<missing;n++){var p=origin(packetSerial++%count());ClientTracerStore.add(new ServerMessageTracer(p,new Vec3(0,0,1),2,120,-1800000-packetSerial,id));}
        }
    }
    private static Vec3 origin(int n){return new Vec3((n%8-3.5)*.32,81.3+(n/8)*.18,occluding?18:8);}
    private static void wall(Minecraft mc){
        wallReady=false;mc.getSingleplayerServer().execute(()->{try{var level=mc.getSingleplayerServer().overworld();
            for(int x=-16;x<=16;x++)for(int y=80;y<=99;y++)level.setBlock(new BlockPos(x,y,14),Blocks.STONE.defaultBlockState(),2);wallReady=true;
        }catch(Throwable e){failure=e.toString();}});
    }
    private static void measurement(){
        measuring=true;measuredFrames=0;FRAME_CPU.clear();FRAME_ALLOC.clear();FRAME_INTERVAL.clear();ACTIVE.clear();lastFrame=0;SourceProjectilePerfWitness.measure();
        bodyDraws=NativeProjectileEffects.bodyDrawSubmissions;hdrDraws=NativeProjectileEffects.hdrDrawSubmissions;bodyQuads=NativeProjectileEffects.bodyQuads;hdrQuads=NativeProjectileEffects.hdrQuads;
        beamDraws=NativeBeamEffects.drawSubmissions;beamQuads=NativeBeamEffects.renderedQuads;pathsAccepted=NativeProjectileEffects.acceptedTracerPaths;beamPackets=NativeBeamEffects.acceptedPackets;
    }
    private static void complete(){
        measuring=false;var row=new JsonObject();row.addProperty("weapon",index<0?"idle":gun());row.addProperty("kind",index<0?"idle":beam()?"trace":"projectile");row.addProperty("simultaneous_requested",count());row.addProperty("entire_source_path_behind_real_wall",occluding);
        row.addProperty("measured_frames",measuredFrames);row.addProperty("measured_game_ticks",age-20);row.add("frame_cpu_ms",SourceProjectilePerfWitness.stats(FRAME_CPU,1e6));row.add("frame_interval_ms",SourceProjectilePerfWitness.stats(FRAME_INTERVAL,1e6));
        row.add("frame_thread_allocated_bytes",SourceProjectilePerfWitness.allocationSupported()?SourceProjectilePerfWitness.stats(FRAME_ALLOC,1):JsonNull.INSTANCE);row.add("active_source_paths_per_frame",SourceProjectilePerfWitness.stats(ACTIVE,1));
        row.add("actual_render",SourceProjectilePerfWitness.result());row.addProperty("body_draw_submissions",NativeProjectileEffects.bodyDrawSubmissions-bodyDraws);row.addProperty("hdr_draw_submissions",NativeProjectileEffects.hdrDrawSubmissions-hdrDraws);
        row.addProperty("body_quads",NativeProjectileEffects.bodyQuads-bodyQuads);row.addProperty("hdr_quads",NativeProjectileEffects.hdrQuads-hdrQuads);row.addProperty("beam_draw_submissions",NativeBeamEffects.drawSubmissions-beamDraws);row.addProperty("beam_quads",NativeBeamEffects.renderedQuads-beamQuads);
        try{row.add("actual_last_hdr_frame",index<0||beam()?JsonNull.INSTANCE:new Gson().toJsonTree(Class.forName("com.atlanticpho.destiny2mod.client.render.NativeProjectileHdr").getMethod("stats").invoke(null)));}
        catch(NoSuchMethodException unavailable){row.add("actual_last_hdr_frame",JsonNull.INSTANCE);}
        catch(ReflectiveOperationException error){throw new IllegalStateException(error);}
        row.addProperty("accepted_paths_during_measurement",NativeProjectileEffects.acceptedTracerPaths-pathsAccepted);row.addProperty("accepted_beam_packets_during_measurement",NativeBeamEffects.acceptedPackets-beamPackets);CASES.add(row);
        check(measuredFrames>=20,"at least 20 actual displayed frames per scene");
        if(index>=0){var render=row.getAsJsonObject("actual_render");check(render.getAsJsonObject("actual_vbo_draws_per_effect_frame").get("mean").getAsDouble()>0,"source effects actually drew");
            check(ACTIVE.stream().allMatch(v->v==count()),"requested simultaneous scale persisted every measured frame");
            var probes=render.getAsJsonArray("actual_fbo_pixel_probes");check(probes.size()==1,"one actual source FBO probe outside measurement");
            int pixels=probes.get(0).getAsJsonObject().get("changed_pixels").getAsInt();
            if(occluding)check(pixels==0,"opaque wall occludes the complete source effect and bloom");
            else check(pixels>0,"visible source effect produces actual FBO pixels");}
        Destiny2Mod.LOGGER.info("[SourceProjectilePerf] CASE {}",row);SourceProjectilePerfWitness.stop();
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST)public static void before(RenderFrameEvent.Pre ignored){if(enabled()&&!finished&&measuring){frameAllocated=SourceProjectilePerfWitness.allocated();frameStarted=System.nanoTime();}}
    @SubscribeEvent(priority=EventPriority.LOWEST)public static void frame(RenderFrameEvent.Post ignored){
        if(!enabled()||finished)return;var mc=Minecraft.getInstance();for(int e;(e=GL11.glGetError())!=GL11.GL_NO_ERROR;)glErrors++;
        if(measuring){long now=System.nanoTime(),bytes=SourceProjectilePerfWitness.allocated();FRAME_CPU.add(now-frameStarted);if(frameAllocated>=0&&bytes>=frameAllocated)FRAME_ALLOC.add(bytes-frameAllocated);if(lastFrame>0)FRAME_INTERVAL.add(now-lastFrame);lastFrame=now;measuredFrames++;ACTIVE.add((long)(beam()?beams().size():paths().size()));}
        if(phase==2&&age==35&&lastCapture!=age){lastCapture=age;try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(output.resolve(String.format("%02d-%s-%d%s.png",index,index<0?"idle":gun(),count(),occluding?"-occluded":"")));}catch(Exception e){failure=e.toString();}}
    }
    private static void finish(Minecraft mc,String status,Throwable error){
        finished=true;measuring=false;SourceProjectilePerfWitness.stop();if(error!=null){RECEIPT.addProperty("failure",error.toString());Destiny2Mod.LOGGER.error("[SourceProjectilePerf] FAIL",error);}
        try{clear(mc);mc.setCameraEntity(mc.player);mc.options.setCameraType(CameraType.FIRST_PERSON);restore();}catch(Throwable e){status="FAIL";RECEIPT.addProperty("restore_failure",e.toString());}
        RECEIPT.addProperty("schema","actual_source_projectile_perf_v1");RECEIPT.addProperty("status",status);RECEIPT.addProperty("gl_errors",glErrors);RECEIPT.add("cases",CASES);
        RECEIPT.addProperty("shaderpack_enabled",iris());RECEIPT.addProperty("TAA_disabled_to_hide_defect",false);RECEIPT.addProperty("user_configuration_modified",false);RECEIPT.addProperty("old_export_used",false);
        RECEIPT.addProperty("controlled_client_packet_stress",true);RECEIPT.addProperty("natural_single_weapon_fire_rate_claimed",false);RECEIPT.addProperty("cpu_timing_is_not_gpu_timestamp",true);
        RECEIPT.addProperty("source_pixel_readbacks_outside_measured_segment",true);RECEIPT.addProperty("thread_allocation_supported",SourceProjectilePerfWitness.allocationSupported());RECEIPT.addProperty("full_visual_parity_verified",false);
        RECEIPT.addProperty("boundary","Actual current production render, actual VBO draws and render-thread allocation; controlled packet concurrency 1/16/64, original profiles unchanged. Screenshots require review; no natural fire-rate, complete emitter fidelity or hardware-independent FPS claim.");
        try{Files.createDirectories(output);Files.writeString(output.resolve("acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(RECEIPT));}catch(Exception e){Destiny2Mod.LOGGER.error("[SourceProjectilePerf] receipt",e);}
        Destiny2Mod.LOGGER.info("[SourceProjectilePerf] {}",status);mc.stop();
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)public static void tick(ClientTickEvent.Post ignored){
        if(!enabled()||finished)return;var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(output==null)output=mc.gameDirectory.toPath().resolve("source-projectile-perf-runtime/error");
        try{
            if(failure!=null)throw new AssertionError(failure);if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
            if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){check(++startup<2400,"startup deadline");return;}
            if(!prepared){prepared=true;started=System.nanoTime();superTimingContract();configure(mc);activateShaders();mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);mc.options.fov().set(70);mc.setScreen(null);prepareWorld(mc);phase=1;age=0;return;}
            check(System.nanoTime()-started<240_000_000_000L,"four minute gameplay deadline");mc.setScreen(null);mc.getToasts().clear();mc.gui.getChat().clearMessages(true);
            mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);mc.options.keyUp.setDown(false);mc.options.keySprint.setDown(false);
            if(phase==2)check(!SuperClient.active(mc.player),"neutral super state");age++;
            if(phase==1){if(worldReady&&age>50){camera(mc);phase=2;scene(mc);}return;}
            if(phase==3){if(wallReady&&age>15){phase=2;scene(mc);}return;}
            feed(mc);if(age==18&&index>=0)SourceProjectilePerfWitness.probe(String.format("%02d-%s-%d%s",index,gun(),count(),occluding?"-occluded":""));if(age==20)measurement();
            if(age>=60&&measuredFrames>=20){complete();
                if(occluding){if(++occlusionCase>=2){check(glErrors==0,"zero GL errors");finish(mc,"PASS",null);}else{index=14;scene(mc);}}
                else if(++index>=GUNS.length*3){occluding=true;occlusionCase=0;index=8;phase=3;age=0;clear(mc);wall(mc);}
                else scene(mc);}
        }catch(Throwable e){finish(mc,"FAIL",e);}
    }
}
