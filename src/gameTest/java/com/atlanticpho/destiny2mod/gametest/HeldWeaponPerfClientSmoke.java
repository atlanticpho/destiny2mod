package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.client.SuperClient;
import com.atlanticpho.destiny2mod.client.render.IrisWeaponTemporalBridge;
import com.atlanticpho.destiny2mod.client.render.MeshShaders;
import com.atlanticpho.destiny2mod.client.render.SourceOpaqueFallback;
import com.atlanticpho.destiny2mod.client.skin.ClientSkinManager;
import com.atlanticpho.destiny2mod.client.skin.GunSkins;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.lwjgl.opengl.GL11;

/** Real fixed-frame first-person hot rendering, with current resources and a test-only
 * whole temporal-feature bypass. Source patch bypass is selected before Iris starts. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class HeldWeaponPerfClientSmoke {
    private record Scene(String gun,String action,String skin){Scene(String gun,String action){this(gun,action,null);}}
    private static final String PACK="photon_v1.3a + Clrwl_1.0.5.zip";
    private static final Scene[] SCENES=Boolean.getBoolean("destiny2mod.heldWeaponPerfMountaintop")?new Scene[]{
        new Scene("empty","still"),new Scene("mountaintop","still"),new Scene("mountaintop","turning"),new Scene("mountaintop","ads_still")
    }:Boolean.getBoolean("destiny2mod.heldWeaponPerfBows")?new Scene[]{
        new Scene("empty","still"),
        new Scene("weapon_3260753130","still"),new Scene("weapon_3260753130","turning"),new Scene("weapon_3260753130","charge"),new Scene("weapon_3260753130","ads_charge"),
        new Scene("weapon_720351794","still"),new Scene("weapon_720351794","turning"),new Scene("weapon_720351794","charge"),new Scene("weapon_720351794","ads_charge"),
        new Scene("weapon_814876685","still"),new Scene("weapon_814876685","turning"),new Scene("weapon_814876685","charge"),new Scene("weapon_814876685","ads_charge"),
        new Scene("weapon_4230965989","ads_still"),new Scene("weapon_1594120904","ads_still")
    }:new Scene[]{new Scene("empty","still"),new Scene("empty","turning"),
        new Scene("weapon_4230965989","still"),new Scene("weapon_4230965989","turning"),new Scene("weapon_4230965989","ads_still"),
        new Scene("weapon_1594120904","still"),new Scene("weapon_1594120904","turning"),new Scene("weapon_1594120904","ads_still"),
        new Scene("weapon_3487253372","still"),new Scene("weapon_3487253372","turning"),
        new Scene("weapon_4230965989","still","destiny2_shared:3650581589"),new Scene("weapon_4230965989","turning","destiny2_shared:3650581589")};
    private static final int FIXED_FRAMES=120;
    private static final Map<Path,byte[]> CONFIG=new LinkedHashMap<>();
    private static final JsonObject RECEIPT=new JsonObject();
    private static final JsonArray CASES=new JsonArray();
    private static Path output;
    private static int startup,phase,age,index,glErrors,warmFrames,drainTicks;
    private static boolean prepared,finished,warmReady;
    private static long started,measureStart,captureBase,readBase;
    private static long[] skinBase;
    private static volatile boolean equipped;
    private static volatile String instance,failure;
    private HeldWeaponPerfClientSmoke(){}
    private static boolean enabled(){return HeldWeaponPerfWitness.enabled();}
    private static boolean iris(){return Boolean.getBoolean("destiny2mod.heldWeaponPerfIris");}
    private static boolean thirdPersonGuns(){return Boolean.getBoolean("destiny2mod.heldWeaponPerfThirdPersonGuns");}
    private static boolean ads(){return SCENES[index].action.startsWith("ads_");}
    private static boolean charging(){return SCENES[index].action.endsWith("charge");}
    private static boolean bow(){return SCENES[index].gun.equals("weapon_3260753130")||SCENES[index].gun.equals("weapon_720351794")||SCENES[index].gun.equals("weapon_814876685");}
    private static long[] skinCounters(){return new long[]{
        com.atlanticpho.destiny2mod.client.render.SourceSkinGpu.restUploads,
        com.atlanticpho.destiny2mod.client.render.SourceSkinGpu.paletteBytes,
        com.atlanticpho.destiny2mod.client.render.SourceSkinGpu.dispatches,
        com.atlanticpho.destiny2mod.client.render.SourceSkinGpu.preparedVertices,
        com.atlanticpho.destiny2mod.client.render.SourceSkinGpu.verticesReadbacks,
        com.atlanticpho.destiny2mod.client.render.SourceMeshSkinning.cpuDeformations};}
    private static CameraType expectedCamera(){return thirdPersonGuns()||SCENES[index].gun.equals("weapon_3487253372")?CameraType.THIRD_PERSON_BACK:CameraType.FIRST_PERSON;}
    private static void check(boolean value,String why){if(!value)throw new AssertionError("Held weapon performance fixture: "+why);}
    private static Object callStatic(String type,String name)throws Exception{return Class.forName(type).getMethod(name).invoke(null);}
    private static Object call(Object owner,String name,Class<?> type,Object value)throws Exception{var m=owner.getClass().getMethod(name,type);m.setAccessible(true);return m.invoke(owner,value);}
    private static String sha(byte[] value)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value));}
    private static void configure(Minecraft mc)throws Exception{
        Path game=mc.gameDirectory.toPath().toRealPath();check(game.equals(Path.of("E:/destiny2mod-workspace/validation/runs/fallen-client-smoke").toRealPath()),"only disposable game directory");
        String label=System.getProperty("destiny2mod.heldWeaponPerfLabel","current");check(label.matches("[a-zA-Z0-9_-]+"),"bounded output label");
        output=game.resolve("held-weapon-perf-runtime/"+label);Files.createDirectories(output);
        RECEIPT.addProperty("actual_shaderpack_enabled",iris());RECEIPT.addProperty("test_only_temporal_feature_bypassed",HeldWeaponPerfWitness.bypass());
        Object config;
        try{config=callStatic("net.irisshaders.iris.Iris","getIrisConfig");}catch(ClassNotFoundException noIris){check(!iris(),"Photon needs actual Iris");return;}
        var field=config.getClass().getDeclaredField("propertiesPath");field.setAccessible(true);
        Path path=((Path)field.get(config)).toRealPath();check(path.equals(game.resolve("config/iris.properties").toRealPath()),"developer owned Iris configuration");CONFIG.put(path,Files.readAllBytes(path));
        if(iris()){
            Path user=Path.of("E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/shaderpacks");
            byte[] pack=Files.readAllBytes(user.resolve(PACK));Files.createDirectories(game.resolve("shaderpacks"));Files.write(game.resolve("shaderpacks/"+PACK),pack);
            RECEIPT.addProperty("actual_shaderpack",PACK);RECEIPT.addProperty("actual_shaderpack_sha256",sha(pack));
            Path settings=game.resolve("shaderpacks/"+PACK+".txt");CONFIG.put(settings,Files.exists(settings)?Files.readAllBytes(settings):null);
            var properties=new Properties();if(Files.isRegularFile(user.resolve(PACK+".txt")))properties.load(new ByteArrayInputStream(Files.readAllBytes(user.resolve(PACK+".txt"))));
            properties.setProperty("TAA","true");var bytes=new ByteArrayOutputStream();properties.store(bytes,"Disposable performance A/B: user settings read-only");Files.write(settings,bytes.toByteArray());
            RECEIPT.add("actual_shaderpack_options",new Gson().toJsonTree(properties));call(config,"setShaderPackName",String.class,PACK);
        }
        call(config,"setShadersEnabled",boolean.class,iris());
    }
    private static void saveAndActivate()throws Exception{
        if(CONFIG.isEmpty())return;Object config=callStatic("net.irisshaders.iris.Iris","getIrisConfig");config.getClass().getMethod("save").invoke(config);callStatic("net.irisshaders.iris.Iris","reload");
        check(MeshShaders.isIrisShaderPackInUse()==iris(),"requested actual shader pipeline");
        if(iris())check(!(boolean)callStatic("net.irisshaders.iris.Iris","isFallback"),"actual Photon not fallback");
    }
    private static void restore()throws Exception{
        for(var e:CONFIG.entrySet())if(e.getValue()==null)Files.deleteIfExists(e.getKey());else Files.write(e.getKey(),e.getValue());
        if(!CONFIG.isEmpty())callStatic("net.irisshaders.iris.Iris","reload");
        for(var e:CONFIG.entrySet()){if(e.getValue()==null)Files.deleteIfExists(e.getKey());else Files.write(e.getKey(),e.getValue());check(e.getValue()==null?!Files.exists(e.getKey()):Arrays.equals(e.getValue(),Files.readAllBytes(e.getKey())),"developer configuration restored exactly");}
        RECEIPT.addProperty("disposable_configuration_restored_exactly",true);
    }
    private static ItemStack weapon(String gun){
        if(gun.equals("empty"))return ItemStack.EMPTY;
        var held=new ItemStack(gun.equals("mountaintop")?ModRegistry.MOUNTAINTOP_GUN.get():ModRegistry.GENERATED_GUNS.get(gun).value());((GunItem)held.getItem()).initializeStoredComponents(held);held.set(ModDataComponents.GUN_AMMO.get(),57);ShotContext.ensureWeaponId(held);return held;
    }
    private static void equip(Minecraft mc){
        com.atlanticpho.destiny2mod.client.input.WeaponChargeInput.cancel();
        equipped=warmReady=false;age=warmFrames=0;phase=1;var uuid=mc.player.getUUID();String gun=SCENES[index].gun;
        mc.player.getInventory().selected=0;mc.getConnection().send(new ServerboundSetCarriedItemPacket(0));
        mc.getSingleplayerServer().execute(()->{try{
            var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);var level=player.serverLevel();
            com.atlanticpho.destiny2mod.ability.FistsAbilities.cancel(player);com.atlanticpho.destiny2mod.ability.ArcClassAbilities.cancel(player);
            player.setData(ModAttachmentTypes.SUPER_CHARGE.get(),0);player.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);player.setData(ModAttachmentTypes.ARC_BUSY.get(),0);com.atlanticpho.destiny2mod.ability.FistsAbilities.sync(player);
            player.setGameMode(GameType.CREATIVE);player.setInvulnerable(true);player.getAbilities().flying=false;player.onUpdateAbilities();level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
            if(index==0){
                for(int x=-20;x<=20;x++)for(int z=-64;z<=12;z++){level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);for(int y=80;y<=89;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);}
                for(var entity:level.getEntitiesOfClass(ArmorStand.class,new net.minecraft.world.phys.AABB(-24,75,-68,24,100,16)))entity.discard();
            }
            player.getInventory().clearContent();var held=weapon(gun);if(SCENES[index].skin!=null)held.set(ModDataComponents.GUN_SKIN.get(),SCENES[index].skin);instance=gun.equals("empty")?"empty":ShotContext.weaponId(held);player.getInventory().setItem(0,held);player.getInventory().selected=0;player.setItemSlot(EquipmentSlot.OFFHAND,ItemStack.EMPTY);
            player.teleportTo(level,0,80,4,180,0);player.inventoryMenu.broadcastFullState();equipped=true;
        }catch(Throwable error){failure=error.toString();}});
    }
    private static boolean selected(Minecraft mc){return SCENES[index].gun.equals("empty")?mc.player.getMainHandItem().isEmpty():instance!=null&&instance.equals(ShotContext.weaponId(mc.player.getMainHandItem()));}
    private static boolean materialReady(Minecraft mc){
        if(SCENES[index].skin==null)return true;var held=mc.player.getMainHandItem();if(!SCENES[index].skin.equals(held.get(ModDataComponents.GUN_SKIN.get())))return false;
        var display=TimelessAPI.getGunDisplay(held).orElseThrow();var texture=SourceOpaqueFallback.textureFor(held,display.getBaseModelTexture(),display.getGeoLocation(),ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,false);
        check(!GunSkins.failed(held,texture,display.getGeoLocation()),"actual shader bake did not fail");var material=ClientSkinManager.forColor(texture);
        return material!=null&&SCENES[index].skin.equals(material.key().request().shader());
    }
    private static void input(Minecraft mc){
        boolean turn=SCENES[index].action.equals("turning");float t=(float)(System.nanoTime()-measureStart)/1e9f;
        mc.player.setYRot(turn?180+(float)Math.sin(t*1.1)*12:180);mc.player.setXRot(turn?(float)Math.sin(t*.8)*4:0);
        IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(ads());
        if(charging()){
            mc.options.keyAttack.setDown(true);
            com.atlanticpho.destiny2mod.client.input.WeaponChargeInput.permit(mc.player.getMainHandItem());
        }
    }
    private static void measurement(){
        age=0;measureStart=System.nanoTime();captureBase=IrisWeaponTemporalBridge.captures;readBase=IrisWeaponTemporalBridge.validUniformReads;skinBase=skinCounters();HeldWeaponPerfWitness.begin();phase=2;
    }
    private static void complete(Minecraft mc)throws Exception{
        var row=HeldWeaponPerfWitness.result();row.addProperty("weapon",SCENES[index].gun);row.addProperty("input",SCENES[index].action);row.addProperty("shader",SCENES[index].skin);row.addProperty("first_person",expectedCamera().isFirstPerson());row.addProperty("actual_camera",mc.options.getCameraType().name());
        RECEIPT.add("in_progress_failed_case",row);
        row.addProperty("actual_temporal_captures",IrisWeaponTemporalBridge.captures-captureBase);row.addProperty("actual_temporal_valid_uniform_reads",IrisWeaponTemporalBridge.validUniformReads-readBase);
        row.addProperty("actual_aim_progress",IClientPlayerGunOperator.fromLocalPlayer(mc.player).getClientAimingProgress(mc.getTimer().getGameTimeDeltaPartialTick(true)));
        if(Boolean.getBoolean("destiny2mod.heldWeaponPerfBows")){
            var skin=new JsonObject();var now=skinCounters();String[] keys={"rest_uploads","palette_bytes","dispatches","prepared_vertices","vertex_readbacks","cpu_deformations"};
            for(int i=0;i<keys.length;i++)skin.addProperty(keys[i],now[i]-skinBase[i]);row.add("actual_gpu_skin_counters",skin);
            if(bow()){
                var contract=row.getAsJsonObject("actual_resident_bone_matrix_contract");
                if(contract.get("actual_visible_weighted_mesh_compiles").getAsLong()>0){
                    if(Boolean.getBoolean("destiny2mod.heldWeaponPerfCpuSkin"))
                        check(now[2]==skinBase[2]&&now[5]>skinBase[5],"test-only current-source CPU fallback exercised");
                    else check(now[2]>skinBase[2]&&now[3]>skinBase[3],"actual visible weighted bow compute dispatched");
                }
                else{
                    check(contract.get("actual_source_hidden_weighted_mesh_compiles").getAsLong()>0,"absent weighted draw explained by actual original visibility flags");
                    check(now[2]==skinBase[2]&&now[5]==skinBase[5],"source-hidden weighted part performs neither GPU nor CPU skinning");
                }
                check(now[0]==skinBase[0]&&now[4]==skinBase[4],"hot weighted draw has no rest upload or vertex readback");
                var resident=row.getAsJsonObject("actual_resident_vbo_counters").getAsJsonObject("delta");
                check(resident.get("uploaded_meshes").getAsLong()==0,"hot weighted draw has no geometry upload");
            }
            if(charging()){
                var charge=com.atlanticpho.destiny2mod.client.input.WeaponChargeInput.renderSnapshot(mc.player.getMainHandItem());
                check(charge!=null&&charge.fraction()>.99,"actual bow fully drawn input remains active");row.addProperty("actual_bow_charge_fraction",charge.fraction());
            }
        }
        row.addProperty("requested_third_person_gun_case",thirdPersonGuns());
        CASES.add(row);check(HeldWeaponPerfWitness.frames()==FIXED_FRAMES,"fixed actual displayed frame count");check(HeldWeaponPerfWitness.pending()==0,"GPU query ring fully drained");check(row.get("gpu_queries_dropped").getAsLong()==0,"no missing GPU timestamps");
        check(row.getAsJsonObject("actual_resident_bone_matrix_contract").get("valid").getAsBoolean(),"actual resident source-bone to draw matrix contract");
        if(!SCENES[index].gun.equals("empty")){
            boolean directDraw=row.get("actual_draws_inside_observed_scopes").getAsLong()>0;
            boolean deferredThirdPerson=!iris()&&!expectedCamera().isFirstPerson()
                &&row.getAsJsonObject("actual_resident_bone_matrix_contract").get("actual_streamed_vertex_submissions").getAsLong()>0
                &&row.getAsJsonObject("actual_vertex_buffer_draws_per_frame").get("mean").getAsDouble()>0;
            row.addProperty("actual_deferred_third_person_mesh_submission",deferredThirdPerson);
            check(directDraw||deferredThirdPerson,"actual held mesh draw or successful deferred third-person mesh submission present");
        }
        if(ads())check(row.get("actual_aim_progress").getAsDouble()>.99,"ADS reached actual target before acceptance");
        if(iris()&&!HeldWeaponPerfWitness.bypass()&&expectedCamera().isFirstPerson()&&!SCENES[index].gun.equals("empty"))check(row.get("actual_temporal_valid_uniform_reads").getAsLong()>0,"actual temporal uniform active");
        if(HeldWeaponPerfWitness.bypass())check(row.get("actual_temporal_captures").getAsLong()==0&&row.get("actual_temporal_valid_uniform_reads").getAsLong()==0,"complete temporal runtime bypass");
        if(Boolean.getBoolean("destiny2mod.heldWeaponPerfRequireResident")&&(SCENES[index].gun.equals("weapon_4230965989")||SCENES[index].gun.equals("mountaintop"))&&SCENES[index].skin==null){
            var resident=row.getAsJsonObject("actual_resident_vbo_counters").getAsJsonObject("delta");
            check(resident.get("cache_hits").getAsLong()>0&&resident.get("drawn_meshes").getAsLong()>0,"actual factory held resident cache used in current camera");
            check(row.getAsJsonObject("actual_resident_bone_matrix_contract").get("actual_draws").getAsLong()>0,"actual resident matrices observed at drawWithShader");
            check(resident.get("uploaded_meshes").getAsLong()==0&&resident.get("uploaded_vertices").getAsLong()==0,"no hot-frame resident geometry uploads after actual selected-item warmup");
        }
        var screenshot=output.resolve(String.format("%02d-%s-%s.png",index,SCENES[index].gun,SCENES[index].action));row.addProperty("actual_screenshot",screenshot.toAbsolutePath().toString());
        try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(screenshot);}
        Destiny2Mod.LOGGER.info("[HeldWeaponPerf] CASE {}",row);
        RECEIPT.remove("in_progress_failed_case");
        if(++index==SCENES.length){check(glErrors==0,"zero actual GL errors");finish(mc,"PASS",null);}else equip(mc);
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST)public static void frameStart(RenderFrameEvent.Pre event){if(enabled()&&!finished){if(phase==2)HeldWeaponPerfWitness.frameStart();else HeldWeaponPerfWitness.warm();}}
    @SubscribeEvent(priority=EventPriority.LOWEST)public static void frameEnd(RenderFrameEvent.Post event){
        if(!enabled()||finished)return;
        if(phase==1){if(warmReady)warmFrames++;else warmFrames=0;}
        if(phase==2){HeldWeaponPerfWitness.frameEnd();if(HeldWeaponPerfWitness.frames()==FIXED_FRAMES){HeldWeaponPerfWitness.stop();phase=3;drainTicks=0;}}
        for(int error;(error=GL11.glGetError())!=GL11.GL_NO_ERROR;)glErrors++;
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST)public static void neutralInput(ClientTickEvent.Pre event){
        if(!enabled()||finished)return;var mc=Minecraft.getInstance();SuperClient.SUPER.setDown(false);while(SuperClient.SUPER.consumeClick()){}
        mc.options.keyAttack.setDown(charging());mc.options.keyUse.setDown(false);mc.options.keyUp.setDown(false);mc.options.keySprint.setDown(false);com.atlanticpho.destiny2mod.client.AbilityClient.MELEE.setDown(false);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)public static void tick(ClientTickEvent.Post event){
        if(!enabled()||finished)return;var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(output==null)output=mc.gameDirectory.toPath().resolve("held-weapon-perf-runtime/error");
        try{
            if(failure!=null)throw new AssertionError(failure);
            if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
            if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){check(++startup<2400,"startup deadline");return;}
            if(!prepared){prepared=true;started=System.nanoTime();check(!Boolean.getBoolean("destiny2mod.heldWeaponPerfLateDiagnostic")||iris()&&HeldWeaponPerfWitness.bypass(),"late diagnostic requires Photon and temporal bypass");configure(mc);saveAndActivate();mc.options.renderDistance().set(4);mc.options.framerateLimit().set(260);mc.options.enableVsync().set(false);mc.options.bobView().set(false);mc.options.fov().set(70);mc.options.setCameraType(thirdPersonGuns()?CameraType.THIRD_PERSON_BACK:CameraType.FIRST_PERSON);mc.setCameraEntity(mc.player);mc.setScreen(null);RECEIPT.add("actual_gpu_device",HeldWeaponPerfWitness.gpuDevice());measureStart=System.nanoTime();equip(mc);return;}
            check(System.nanoTime()-started<240_000_000_000L,"four minute gameplay deadline");mc.setScreen(null);mc.getToasts().clear();mc.gui.getChat().clearMessages(true);age++;input(mc);
            if(phase==1){
                boolean ads=!ads()||IClientPlayerGunOperator.fromLocalPlayer(mc.player).getClientAimingProgress(mc.getTimer().getGameTimeDeltaPartialTick(true))>.99;
                warmReady=equipped&&selected(mc)&&!SuperClient.active(mc.player)&&mc.options.getCameraType()==expectedCamera()&&ads&&materialReady(mc);
                if(charging()){var charge=com.atlanticpho.destiny2mod.client.input.WeaponChargeInput.renderSnapshot(mc.player.getMainHandItem());warmReady&=charge!=null&&charge.fraction()>.99;}
            }
            if(phase>=2){check(selected(mc),"actual selected instance unchanged");check(!SuperClient.active(mc.player),"neutral super state");check(mc.options.getCameraType()==expectedCamera(),"actual expected camera "+expectedCamera());}
            if(phase==1&&equipped&&age>=20&&warmFrames>=20&&selected(mc)&&!SuperClient.active(mc.player)){
                boolean ads=!ads()||IClientPlayerGunOperator.fromLocalPlayer(mc.player).getClientAimingProgress(mc.getTimer().getGameTimeDeltaPartialTick(true))>.99;
                if(ads&&HeldWeaponPerfWitness.pending()==0&&materialReady(mc)&&mc.options.getCameraType()==expectedCamera())measurement();
            }else if(phase==3){HeldWeaponPerfWitness.poll();if(HeldWeaponPerfWitness.pending()==0)complete(mc);else check(++drainTicks<100,"asynchronous GPU timestamp drain deadline");}
        }catch(Throwable error){finish(mc,"FAIL",error);}
    }
    private static void finish(Minecraft mc,String status,Throwable error){
        com.atlanticpho.destiny2mod.client.input.WeaponChargeInput.cancel();
        finished=true;HeldWeaponPerfWitness.stop();if(error!=null){RECEIPT.addProperty("failure",error.toString());Destiny2Mod.LOGGER.error("[HeldWeaponPerf] FAIL",error);}
        try{restore();HeldWeaponPerfWitness.close();}catch(Throwable restoreFailure){status="FAIL";RECEIPT.addProperty("restore_failure",restoreFailure.toString());}
        RECEIPT.addProperty("schema","actual_held_weapon_performance_v1");RECEIPT.addProperty("status",status);RECEIPT.addProperty("gl_errors",glErrors);RECEIPT.add("cases",CASES);RECEIPT.addProperty("fixed_measured_frames_per_scene",FIXED_FRAMES);
        RECEIPT.addProperty("actual_temporal_programs_patched",IrisWeaponTemporalBridge.patchedPrograms);RECEIPT.addProperty("actual_temporal_uniform_registrations",IrisWeaponTemporalBridge.uniformRegistrations);RECEIPT.addProperty("test_bypassed_source_patch_calls",HeldWeaponPerfWitness.bypassedPatches);RECEIPT.addProperty("test_bypassed_capture_calls",HeldWeaponPerfWitness.bypassedCaptures);
        RECEIPT.addProperty("test_only_late_stage_diagnostic",Boolean.getBoolean("destiny2mod.heldWeaponPerfLateDiagnostic"));
        RECEIPT.addProperty("resident_cache_required",Boolean.getBoolean("destiny2mod.heldWeaponPerfRequireResident"));
        RECEIPT.addProperty("ordinary_gun_third_person_cases",thirdPersonGuns());
        RECEIPT.addProperty("test_only_cpu_skinning_fallback",Boolean.getBoolean("destiny2mod.heldWeaponPerfCpuSkin"));
        RECEIPT.addProperty("warmup_requires_actual_selected_item_and_material",true);
        RECEIPT.addProperty("user_configuration_modified",false);RECEIPT.addProperty("TAA_disabled_to_hide_defect",false);RECEIPT.addProperty("old_export_used",false);RECEIPT.addProperty("screenshots_outside_measured_segment",true);RECEIPT.addProperty("gpu_results_asynchronous_only",true);
        RECEIPT.addProperty("boundary","Actual current held-item render and complete frame GPU command intervals; GPU timestamps include normal driver dependencies and do not isolate a single fragment instruction. A/B bypass is test-only, source patch and runtime capture; same Photon TAA remains enabled.");
        try{Files.createDirectories(output);Files.writeString(output.resolve("acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(RECEIPT));}catch(Throwable write){Destiny2Mod.LOGGER.error("[HeldWeaponPerf] receipt",write);}Destiny2Mod.LOGGER.info("[HeldWeaponPerf] {}",status);mc.stop();
    }
}
