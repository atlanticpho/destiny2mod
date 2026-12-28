package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.render.MeshShaders;
import com.atlanticpho.destiny2mod.client.render.SourceOpaqueFallback;
import com.atlanticpho.destiny2mod.client.skin.ClientSkinManager;
import com.atlanticpho.destiny2mod.client.skin.GunSkins;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.client.SuperClient;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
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
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.lwjgl.opengl.GL11;

/** Identical input sequence for a frozen-production negative and the current-production repair.
 * An expected old-path failure still completes all cases and writes the complete observations. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class WeaponHandTemporalClientSmoke {
    private static final String PACK = "photon_v1.3a + Clrwl_1.0.5.zip";
    private static final String[] GUNS = {"weapon_1594120904", "weapon_4230965989", "weapon_2907129557", "mountaintop", "weapon_4230965989", "weapon_4230965989"};
    private static final String[] SKINS = {null, null, null, null, "destiny2_shared:3650581589", null};
    private static final Map<Path,byte[]> CONFIG = new LinkedHashMap<>();
    private static final JsonObject RECEIPT = new JsonObject();
    private static final JsonArray FRAMES = new JsonArray();
    private static Path output;
    private static int phase, age, startup, index, lastCaptureAge=-1, glErrors;
    private static long start;
    private static boolean prepared, finished, witnessStarted;
    private static volatile boolean equipped;
    private static volatile String failure, instance;
    private WeaponHandTemporalClientSmoke() {}
    @SubscribeEvent(priority=EventPriority.LOWEST,receiveCanceled=true)
    public static void observeOffhand(RenderHandEvent event) {
        if(enabled()&&!finished&&event.getHand()==InteractionHand.OFF_HAND)
            WeaponHandTemporalWitness.offhandEvent(event.isCanceled());
    }
    private static boolean enabled() { return Boolean.getBoolean("destiny2mod.weaponHandTemporalClientSmoke"); }
    private static void check(boolean value,String why) { if(!value)throw new AssertionError("Hand temporal fixture: "+why); }
    private static Object callStatic(String type,String name)throws Exception { return Class.forName(type).getMethod(name).invoke(null); }
    private static Object call(Object owner,String name)throws Exception { var m=owner.getClass().getMethod(name);m.setAccessible(true);return m.invoke(owner); }
    private static Object call(Object owner,String name,Class<?> type,Object value)throws Exception { var m=owner.getClass().getMethod(name,type);m.setAccessible(true);return m.invoke(owner,value); }
    private static String sha(byte[] data)throws Exception { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data)); }
    private static void configure(Minecraft mc)throws Exception {
        var game=mc.gameDirectory.toPath().toRealPath(); check(game.equals(Path.of("E:/destiny2mod-workspace/validation/runs/fallen-client-smoke").toRealPath()),"only disposable game directory");
        String label=System.getProperty("destiny2mod.weaponHandTemporalLabel","current"); check(label.matches("[a-zA-Z0-9_-]+"),"bounded receipt directory label");
        output=game.resolve("weapon-hand-temporal-runtime/"+label);Files.createDirectories(output);
        var user=Path.of("E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/shaderpacks");
        var source=user.resolve(PACK);check(Files.isRegularFile(source),"actual reported shaderpack exists");
        byte[] pack=Files.readAllBytes(source);Files.createDirectories(game.resolve("shaderpacks"));Files.write(game.resolve("shaderpacks/"+PACK),pack);
        RECEIPT.addProperty("actual_shaderpack",PACK);RECEIPT.addProperty("actual_shaderpack_sha256",sha(pack));
        var config=callStatic("net.irisshaders.iris.Iris","getIrisConfig");var f=config.getClass().getDeclaredField("propertiesPath");f.setAccessible(true);
        Path configPath=((Path)f.get(config)).toRealPath();check(configPath.equals(game.resolve("config/iris.properties").toRealPath()),"configuration is developer owned");CONFIG.put(configPath,Files.readAllBytes(configPath));
        Path options=game.resolve("shaderpacks/"+PACK+".txt");CONFIG.put(options,Files.exists(options)?Files.readAllBytes(options):null);
        byte[] userOptions=Files.isRegularFile(user.resolve(PACK+".txt"))?Files.readAllBytes(user.resolve(PACK+".txt")):new byte[0];
        var properties=new Properties();properties.load(new ByteArrayInputStream(userOptions));
        properties.setProperty("TAA","true");var bytes=new ByteArrayOutputStream();properties.store(bytes,"Disposable hand temporal probe; user pack options copied read-only");Files.write(options,bytes.toByteArray());
        RECEIPT.add("actual_shaderpack_options",new com.google.gson.Gson().toJsonTree(properties));RECEIPT.addProperty("TAA_enabled",true);RECEIPT.addProperty("TAA_disabled_to_hide_defect",false);
        call(config,"setShaderPackName",String.class,PACK);call(config,"setShadersEnabled",boolean.class,true);call(config,"save");
        callStatic("net.irisshaders.iris.Iris","reload");check(MeshShaders.isIrisShaderPackInUse(),"actual shaderpack active");
        check(!(boolean)callStatic("net.irisshaders.iris.Iris","isFallback"),"actual Iris not fallback");
    }
    private static void restore()throws Exception {
        for(var e:CONFIG.entrySet()){if(e.getValue()==null)Files.deleteIfExists(e.getKey());else Files.write(e.getKey(),e.getValue());}
        if(!CONFIG.isEmpty())callStatic("net.irisshaders.iris.Iris","reload");
        for(var e:CONFIG.entrySet()) {if(e.getValue()==null)Files.deleteIfExists(e.getKey());else Files.write(e.getKey(),e.getValue());
            check(e.getValue()==null?!Files.exists(e.getKey()):java.util.Arrays.equals(e.getValue(),Files.readAllBytes(e.getKey())),"developer config restored exactly");}
        RECEIPT.addProperty("disposable_configuration_restored_exactly",true);
    }
    private static ItemStack gun(int choice) {
        ItemStack value=GUNS[choice].equals("mountaintop")?new ItemStack(ModRegistry.MOUNTAINTOP_GUN.get()):new ItemStack(ModRegistry.GENERATED_GUNS.get(GUNS[choice]).value());
        ((GunItem)value.getItem()).initializeStoredComponents(value);value.set(ModDataComponents.GUN_AMMO.get(),17);if(SKINS[choice]!=null)value.set(ModDataComponents.GUN_SKIN.get(),SKINS[choice]);ShotContext.ensureWeaponId(value);return value;
    }
    private static void equip(Minecraft mc) {
        equipped=false;witnessStarted=false;var uuid=mc.player.getUUID();int choice=index;
        mc.player.getInventory().selected=0;mc.getConnection().send(new ServerboundSetCarriedItemPacket(0));
        mc.getSingleplayerServer().execute(()->{try{
            var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);var level=player.serverLevel();
            com.atlanticpho.destiny2mod.ability.FistsAbilities.cancel(player);
            com.atlanticpho.destiny2mod.ability.ArcClassAbilities.cancel(player);
            player.setData(ModAttachmentTypes.SUPER_CHARGE.get(),0);
            player.setData(ModAttachmentTypes.ARC_BUSY.get(),0);
            com.atlanticpho.destiny2mod.ability.FistsAbilities.sync(player);
            player.setGameMode(GameType.CREATIVE);player.setInvulnerable(true);player.getAbilities().flying=false;player.onUpdateAbilities();level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
            for(int x=-8;x<=8;x++)for(int z=-12;z<=8;z++){level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);for(int y=80;y<=84;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);}
            var held=gun(choice);instance=ShotContext.weaponId(held);player.getInventory().setItem(0,held);player.getInventory().selected=0;
            player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND,choice==5?new ItemStack(Blocks.GLASS):ItemStack.EMPTY);
            player.teleportTo(level,0,80,4,180,0);player.inventoryMenu.broadcastFullState();equipped=true;
        }catch(Throwable t){failure=t.toString();}});
    }
    private static boolean materialReady(Minecraft mc) {
        if(SKINS[index]==null)return true;
        var held=mc.player.getMainHandItem();
        check(SKINS[index].equals(held.get(ModDataComponents.GUN_SKIN.get())),"actual held shader component synchronized");
        var display=TimelessAPI.getGunDisplay(held).orElseThrow();
        var texture=SourceOpaqueFallback.textureFor(held,display.getBaseModelTexture(),display.getGeoLocation(),ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,false);
        var material=ClientSkinManager.forColor(texture);
        check(!GunSkins.failed(held,texture,display.getGeoLocation()),"actual dye bake did not fail");
        if(material==null)return false;
        check(SKINS[index].equals(material.key().request().shader()),"actual rendered material uses intended shader");
        return true;
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event) {
        if(!enabled()||finished||phase!=2)return;
        var mc=Minecraft.getInstance();for(int error;(error=GL11.glGetError())!=GL11.GL_NO_ERROR;)glErrors++;
        if(!((age>=40&&age<=46)||(age>=73&&age<=76))||lastCaptureAge==age)return;
        lastCaptureAge=age;
        check(!SuperClient.active(mc.player),"gun screenshot is not contaminated by active super");
        check(mc.options.getCameraType()==CameraType.FIRST_PERSON,"gun screenshot stays first person");
        check(materialReady(mc),"actual intended dye material is ready at screenshot");
        try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){
            String name=String.format("%02d-%s-%s%s-tick-%03d.png",index,GUNS[index],SKINS[index]==null?"factory":"bergusian",index==5?"-glass-offhand":"",age);image.writeToFile(output.resolve(name));
            var row=new JsonObject();row.addProperty("image",name);row.addProperty("frame",com.atlanticpho.destiny2mod.client.event.ClientEvent.frameSeq());row.addProperty("tick",age);
            row.addProperty("elapsed_nanos",System.nanoTime()-start);row.addProperty("actual_camera_yaw",mc.gameRenderer.getMainCamera().getYRot());row.addProperty("actual_camera_pitch",mc.gameRenderer.getMainCamera().getXRot());
            row.addProperty("actual_player_x",mc.player.getX());row.addProperty("actual_player_y",mc.player.getY());row.addProperty("actual_player_z",mc.player.getZ());
            row.addProperty("actual_partial_tick",mc.getTimer().getGameTimeDeltaPartialTick(true));row.addProperty("actual_aim_progress",IClientPlayerGunOperator.fromLocalPlayer(mc.player).getClientAimingProgress(mc.getTimer().getGameTimeDeltaPartialTick(true)));FRAMES.add(row);
            row.addProperty("actual_super_remaining",SuperClient.remaining(mc.player));row.addProperty("actual_camera_type",mc.options.getCameraType().name());
            row.addProperty("actual_shader",mc.player.getMainHandItem().get(ModDataComponents.GUN_SKIN.get()));row.addProperty("intended_material_ready",true);
        }catch(Throwable t){failure=t.toString();}
    }
    @SubscribeEvent public static void firstFrame(RenderFrameEvent.Pre event) {
        if(!enabled()||finished||phase!=1||witnessStarted||!equipped)return;
        var mc=Minecraft.getInstance();if(mc.player==null||instance==null||!instance.equals(ShotContext.weaponId(mc.player.getMainHandItem())))return;
        WeaponHandTemporalWitness.begin(GUNS[index]+(SKINS[index]==null?"-factory":"-bergusian")+(index==5?"-glass-offhand":""));witnessStarted=true;
    }
    private static void finish(Minecraft mc,String status,Throwable error) {
        finished=true;if(error!=null){RECEIPT.addProperty("failure",error.toString());Destiny2Mod.LOGGER.error("[WeaponHandTemporalClientSmoke] FAIL",error);}
        try{restore();}catch(Throwable t){status="FAIL";RECEIPT.addProperty("restore_failure",t.toString());}
        RECEIPT.addProperty("schema","actual_weapon_hand_temporal_gpu_v1");RECEIPT.addProperty("status",status);RECEIPT.addProperty("gl_errors",glErrors);RECEIPT.add("cases",WeaponHandTemporalWitness.rows());RECEIPT.add("movement_sequence_frames",FRAMES);
        RECEIPT.addProperty("old_export_or_oracle_used",false);RECEIPT.addProperty("user_game_configuration_modified",false);RECEIPT.addProperty("native_animation_or_pose_replaced",false);
        RECEIPT.addProperty("full_user_reported_ghosting_visually_closed",false);RECEIPT.addProperty("boundary","Actual source mesh VertexBuffer.draw, live Iris hand classification, GL program/depth writes and real depth readbacks before composite/TAA. Stage/depth proof is not final temporal image parity; movement frames require review.");
        try{Files.createDirectories(output);Files.writeString(output.resolve("acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(RECEIPT));}catch(Exception t){Destiny2Mod.LOGGER.error("[WeaponHandTemporalClientSmoke] receipt write",t);}
        Destiny2Mod.LOGGER.info("[WeaponHandTemporalClientSmoke] {}",status);mc.stop();
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        if(!enabled()||finished)return;var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(output==null)output=mc.gameDirectory.toPath().resolve("weapon-hand-temporal-runtime/"+System.getProperty("destiny2mod.weaponHandTemporalLabel","current"));
        try {
            if(failure!=null||WeaponHandTemporalWitness.failure()!=null)throw new AssertionError(failure!=null?failure:WeaponHandTemporalWitness.failure());
            if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
            if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){check(++startup<2400,"startup deadline");return;}
            if(!prepared){prepared=true;start=System.nanoTime();configure(mc);mc.setScreen(null);mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.bobView().set(false);mc.options.fov().set(70);equip(mc);phase=1;age=0;return;}
            check(System.nanoTime()-start<240_000_000_000L,"four-minute deadline");age++;mc.getToasts().clear();mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);mc.options.keySprint.setDown(false);
            SuperClient.SUPER.setDown(false);while(SuperClient.SUPER.consumeClick()){}
            if(phase==1){mc.options.keyUp.setDown(false);if(witnessStarted&&equipped&&age>50&&instance.equals(ShotContext.weaponId(mc.player.getMainHandItem()))&&materialReady(mc)&&!SuperClient.active(mc.player)){mc.options.setCameraType(CameraType.FIRST_PERSON);phase=2;age=0;lastCaptureAge=-1;}}
            else if(phase==2){
                var operator=IClientPlayerGunOperator.fromLocalPlayer(mc.player);mc.options.keyUp.setDown(age<50);mc.player.setYRot(180+(float)Math.sin(age/9.0)*9);mc.player.setXRot((float)Math.sin(age/13.0)*3);operator.aim(age>=55&&age<95);
                if(age==40||age==73)WeaponHandTemporalWitness.requestDepth();if(age==70||age==85)operator.shoot();
                if(age>105){operator.aim(false);mc.options.keyUp.setDown(false);WeaponHandTemporalWitness.end();
                    if(++index<GUNS.length){equip(mc);phase=1;age=0;}else {boolean passed=glErrors==0;for(var row:WeaponHandTemporalWitness.rows()){passed&=row.getAsJsonObject().get("solid_body_contract_passed").getAsBoolean();if(Boolean.getBoolean("destiny2mod.weaponHandTemporalRequireUniforms"))passed&=row.getAsJsonObject().getAsJsonObject("actual_temporal_composite_gpu").get("contract_passed").getAsBoolean();}finish(mc,passed?"PASS":"FAIL",passed?null:new AssertionError("Actual hand draw or temporal GPU contract failed; all cases retained"));}}
            }
        }catch(Throwable t){finish(mc,"FAIL",t);}
    }
}
