package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.render.NativeLensRenderer;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.lwjgl.opengl.*;

/** Actual Photon compatibility fixture. Full source layers are tested first;
 * glyph-only and glyph-excluded cases are diagnostics, never full-stack acceptance.
 * Iris is reloaded through its real optional API. No source constants or GL state
 * used by production rendering are changed by this fixture.
 */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class SourceNtteIrisClientSmoke {
    private static final String SLUG="weapon_1594120904", GLYPH="80D0B631";
    private static final Path OUTPUT=Path.of("E:/destiny2mod-workspace/research/runs/weapon-followup-20261007/ntte-iris-runtime");
    private record Case(String label,boolean shaders,boolean ads,int rounds,String selection){}
    private static final Case[] PLAN={
        new Case("vanilla-full-hip-24",false,false,24,"all"),
        new Case("vanilla-full-ads-24",false,true,24,"all"),
        new Case("vanilla-full-ads-9",false,true,9,"all"),
        new Case("vanilla-glyph-only-ads-9",false,true,9,"glyph"),
        new Case("vanilla-glyph-excluded-ads-9",false,true,9,"without-glyph"),
        new Case("photon-full-hip-24",true,false,24,"all"),
        new Case("photon-full-ads-24",true,true,24,"all"),
        new Case("photon-full-ads-9",true,true,9,"all"),
        new Case("photon-glyph-only-ads-9",true,true,9,"glyph"),
        new Case("photon-glyph-excluded-ads-9",true,true,9,"without-glyph")
    };
    private static final JsonArray rows=new JsonArray();
    private static final JsonArray reloads=new JsonArray();
    private static int startup,tick,index=-1,frames;
    private static volatile boolean equipped;
    private static volatile String expectedInstance;
    private static boolean prepared,pending,initialShaders;
    private static String initialPack;
    private static Path devConfigPath;
    private static byte[] initialConfigBytes;
    private static boolean configRestored;
    private static NativeLensRenderer.Profile profile;
    private static NativeLensRenderer.Layer[] original;
    private static long depthBefore,drawsBefore,logStart;
    private static JsonObject current;

    private static boolean active(){return Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")
        &&"ntte_iris".equals(System.getProperty("destiny2mod.sourceSmokeScope",""));}

    static void tick(Minecraft mc){
        try{tickInternal(mc);}catch(RuntimeException|Error e){restoreConfiguration(mc);throw e;}
    }
    private static void tickInternal(Minecraft mc){
        mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){if(++startup>2400)throw new AssertionError("NTTE Iris fixture startup timeout");return;}
        if(!prepared){
            prepared=true;mc.setScreen(null);mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);
            mc.options.fov().set(70);mc.options.bobView().set(false);mc.options.cloudStatus().set(CloudStatus.OFF);
            mc.options.setCameraType(CameraType.FIRST_PERSON);mc.player.getInventory().selected=0;
            mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
            var config=irisConfig();initialShaders=(boolean)call(config,"areShadersEnabled");
            initialPack=((Optional<?>)call(config,"getShaderPackName")).map(Object::toString).orElse(null);
            try{
                var field=config.getClass().getDeclaredField("propertiesPath");field.setAccessible(true);
                devConfigPath=((Path)field.get(config)).toAbsolutePath().normalize().toRealPath();
                var allowed=Path.of("E:/destiny2mod-workspace/validation/runs/fallen-client-smoke/config/iris.properties").toRealPath();
                if(!devConfigPath.equals(allowed))throw new AssertionError("Fixture may write only disposable dev Iris configuration: "+devConfigPath);
                initialConfigBytes=Files.readAllBytes(devConfigPath);
            }catch(ReflectiveOperationException|java.io.IOException e){throw new IllegalStateException("Cannot guard the disposable Iris test configuration",e);}
            var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);var level=player.serverLevel();
                level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
                level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT).set(false,mc.getSingleplayerServer());
                for(var entity:level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class,new net.minecraft.world.phys.AABB(-10,76,-38,10,88,10)))
                    if(!(entity instanceof net.minecraft.world.entity.player.Player))entity.discard();
                for(int x=-6;x<=6;x++)for(int z=-8;z<=6;z++){
                    level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
                    for(int y=80;y<=85;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
                }
                var gun=new ItemStack(ModRegistry.GENERATED_GUNS.get(SLUG).value());
                expectedInstance=com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(gun);
                gun.set(ModDataComponents.GUN_AMMO.get(),24);
                player.setGameMode(GameType.CREATIVE);player.getAbilities().flying=false;player.onUpdateAbilities();
                player.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);
                player.getInventory().setItem(0,gun);player.getInventory().setItem(8,ItemStack.EMPTY);player.getInventory().selected=0;
                player.teleportTo(level,0,80,4,180,0);player.inventoryMenu.broadcastChanges();equipped=true;
            });return;
        }
        if(!equipped)return;
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);mc.options.keyUp.setDown(false);mc.options.keySprint.setDown(false);
        mc.player.getInventory().selected=0;
        var held=mc.player.getMainHandItem();
        if(!held.is(ModRegistry.GENERATED_GUNS.get(SLUG).value())||!Objects.equals(expectedInstance,com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(held)))return;
        if(pending)return;
        if(index<0){
            if(++tick<90)return;
            index=0;start(mc);return;
        }
        if(index>=PLAN.length){finish(mc);return;}
        var c=PLAN[index];
        if(++tick<90)return;
        if(com.atlanticpho.destiny2mod.client.render.MeshShaders.isIrisShaderPackInUse()!=c.shaders)
            throw new AssertionError("Actual Iris API state disagrees with test case: "+c.label+" "+irisState());
        if(held.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)!=c.rounds){if(tick>200)throw new AssertionError("Server ammo did not synchronize");return;}
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        float aim=op.getClientAimingProgress(1);
        if(c.ads?aim<.999f:aim>.001f){if(tick>200)throw new AssertionError("Actual aiming transition did not settle");return;}
        profile=profile();original=profile.layers;
        if(original.length!=3)throw new AssertionError("Complete loaded source material stack changed: "+original.length);
        if(c.selection.equals("glyph"))profile.layers=Arrays.stream(original).filter(l->GLYPH.equals(l.material)).toArray(NativeLensRenderer.Layer[]::new);
        else if(c.selection.equals("without-glyph"))profile.layers=Arrays.stream(original).filter(l->!GLYPH.equals(l.material)).toArray(NativeLensRenderer.Layer[]::new);
        freeze(held);current=new JsonObject();current.addProperty("label",c.label);current.addProperty("full_source_stack",c.selection.equals("all"));
        current.addProperty("selection",c.selection);current.addProperty("actual_rounds",held.getOrDefault(ModDataComponents.GUN_AMMO.get(),0));current.addProperty("actual_aim",aim);
        var materials=new JsonArray();for(var layer:profile.layers)materials.add(layer.material);current.add("active_source_materials",materials);
        current.add("actual_iris",irisState());
        depthBefore=NativeLensRenderer.passedDepthSamples;drawsBefore=NativeLensRenderer.renderedMeshes;
        try{logStart=Files.size(mc.gameDirectory.toPath().resolve("logs/latest.log"));}catch(Exception ignored){logStart=0;}
        NativeLensRenderer.lastProbePixels=-1;NativeLensRenderer.requestPixelProbe("body-ntte-iris-"+c.label);
        frames=0;pending=true;
    }

    private static void start(Minecraft mc){
        tick=0;var c=PLAN[index];var config=irisConfig();
        boolean enabled=(boolean)call(config,"areShadersEnabled");
        String pack=((Optional<?>)call(config,"getShaderPackName")).map(Object::toString).orElse("");
        if(enabled!=c.shaders||c.shaders&&!pack.equals("photon_v1.3a.zip")){
            call(config,"setShaderPackName",String.class,"photon_v1.3a.zip");call(config,"setShadersEnabled",boolean.class,c.shaders);
            // Real Iris.reload() calls IrisConfig.initialize() and reloads disk.
            // Match the real IrisApiConfig apply implementation: save then reload.
            call(config,"save");
            callStatic("net.irisshaders.iris.Iris","reload");var row=irisState();row.addProperty("requested_shaders",c.shaders);reloads.add(row);
        }
        IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(c.ads);
        var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
            player.getInventory().getItem(0).set(ModDataComponents.GUN_AMMO.get(),c.rounds);player.inventoryMenu.broadcastChanges();
        });
        Destiny2Mod.LOGGER.info("[NtteIrisRuntime] BEGIN {} all original constants unchanged",c.label);
    }

    @SubscribeEvent public static void frame(RenderFrameEvent.Post event){
        if(!active()||!pending||++frames<2)return;
        var mc=Minecraft.getInstance();var c=PLAN[index];
        try{
            Files.createDirectories(OUTPUT);
            current.addProperty("actual_final_pass_changed_pixels",NativeLensRenderer.lastProbePixels);
            current.addProperty("actual_depth_samples_total",NativeLensRenderer.passedDepthSamples-depthBefore);
            current.addProperty("actual_rendered_meshes",NativeLensRenderer.renderedMeshes-drawsBefore);
            var range=org.lwjgl.system.MemoryUtil.memAllocDouble(2);
            try{GL11.glGetDoublev(GL11.GL_DEPTH_RANGE,range);var values=new JsonArray();values.add(range.get(0));values.add(range.get(1));current.add("final_gl_depth_range",values);}
            finally{org.lwjgl.system.MemoryUtil.memFree(range);}
            current.addProperty("final_draw_framebuffer",GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING));
            var log=mc.gameDirectory.toPath().resolve("logs/latest.log");String suffix="";
            if(Files.exists(log)){
                byte[] bytes=Files.readAllBytes(log);int begin=(int)Math.min(logStart,bytes.length);
                suffix=new String(bytes,begin,bytes.length-begin,java.nio.charset.StandardCharsets.UTF_8);
            }
            var diagnostic=new JsonArray();for(String line:suffix.split("\\R"))if(line.contains("[LensMaterialSamples]")||line.contains("[LensPixelAcceptance]"))diagnostic.add(line);
            current.add("production_pass_diagnostics",diagnostic);
            var matcher=java.util.regex.Pattern.compile("80D0B631=(\\d+)").matcher(suffix);
            if(matcher.find())current.addProperty("actual_counter_depth_samples",Integer.parseInt(matcher.group(1)));
            try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(OUTPUT.resolve(c.label+"-final.png"));}
            for(String ending:List.of("-before.png","-after.png")){
                var from=mc.gameDirectory.toPath().resolve("screenshots/lens-body-ntte-iris-"+c.label+ending);
                if(Files.exists(from))Files.copy(from,OUTPUT.resolve(c.label+ending),StandardCopyOption.REPLACE_EXISTING);
            }
            rows.add(current);Destiny2Mod.LOGGER.info("[NtteIrisRuntime] CASE {}",current);
            if(original!=null)profile.layers=original;original=null;
            pending=false;index++;save();if(index<PLAN.length)start(mc);
        }catch(Exception e){restoreConfiguration(mc);throw new IllegalStateException("Cannot save actual NTTE Iris evidence",e);}
    }

    private static void finish(Minecraft mc){
        restoreConfiguration(mc);save();
        Destiny2Mod.LOGGER.info("[NtteIrisRuntime] CAPTURED {} actual full-stack/diagnostic cases; original disposable Iris config restored exactly",rows.size());mc.stop();
    }

    private static void restoreConfiguration(Minecraft mc){
        if(configRestored||initialConfigBytes==null||devConfigPath==null)return;
        configRestored=true;
        if(profile!=null&&original!=null){profile.layers=original;original=null;}
        try{
            Files.write(devConfigPath,initialConfigBytes);
            callStatic("net.irisshaders.iris.Iris","reload");
            // initialize() can normalize properties; retain the exact original file.
            Files.write(devConfigPath,initialConfigBytes);
        }catch(Exception e){throw new IllegalStateException("Cannot restore disposable Iris fixture configuration",e);}
    }

    private static void save(){
        var result=new JsonObject();result.addProperty("weapon",SLUG);result.add("actual_cases",rows);result.add("actual_iris_reloads",reloads);
        result.addProperty("source_constants_modified",false);result.addProperty("diagnostic_layer_filter_is_full_stack_acceptance",false);
        result.addProperty("method","Full three-layer original material pass with real Iris Photon state; exact same-frame before/after plus per-material GL depth samples. Diagnostic exclusions are labelled separately.");
        try{Files.createDirectories(OUTPUT);Files.writeString(OUTPUT.resolve("actual-ntte-iris-cases.json"),new GsonBuilder().setPrettyPrinting().create().toJson(result));}
        catch(Exception e){throw new IllegalStateException(e);}
    }

    private static void freeze(ItemStack held){
        var machine=TimelessAPI.getGunDisplay(held).orElseThrow().getAnimationStateMachine();if(machine.getContext()==null)return;
        for(int track:machine.getContext().getTrackArray())for(var runner=machine.getAnimationController().getAnimation(track);runner!=null;runner=runner.getTransitionTo())runner.pause();
    }

    private static NativeLensRenderer.Profile profile(){
        try{var method=NativeLensRenderer.class.getDeclaredMethod("profile",ResourceLocation.class);method.setAccessible(true);
            return (NativeLensRenderer.Profile)method.invoke(null,ResourceLocation.parse("destiny2_gunpack:"+SLUG));}
        catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
    }
    private static Object irisConfig(){return callStatic("net.irisshaders.iris.Iris","getIrisConfig");}
    private static Object callStatic(String type,String method){
        try{return Class.forName(type).getMethod(method).invoke(null);}catch(ReflectiveOperationException e){throw new IllegalStateException("Real Iris is required by ntte_iris fixture",e);}
    }
    private static Object call(Object owner,String method){
        try{return owner.getClass().getMethod(method).invoke(owner);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
    }
    private static Object call(Object owner,String method,Class<?> type,Object value){
        try{return owner.getClass().getMethod(method,type).invoke(owner,value);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
    }
    private static JsonObject irisState(){
        var result=new JsonObject();var config=irisConfig();result.addProperty("version",String.valueOf(callStatic("net.irisshaders.iris.Iris","getVersion")));
        result.addProperty("actual_pack_name",String.valueOf(callStatic("net.irisshaders.iris.Iris","getCurrentPackName")));
        result.addProperty("actual_api_pack_in_use",com.atlanticpho.destiny2mod.client.render.MeshShaders.isIrisShaderPackInUse());
        result.addProperty("config_shaders_enabled",(boolean)call(config,"areShadersEnabled"));
        result.addProperty("actual_fallback",(boolean)callStatic("net.irisshaders.iris.Iris","isFallback"));
        var pipeline=call(callStatic("net.irisshaders.iris.Iris","getPipelineManager"),"getPipelineNullable");
        result.addProperty("actual_pipeline",pipeline==null?"none":pipeline.getClass().getName());
        if(pipeline!=null){
            result.addProperty("actual_pipeline_phase",String.valueOf(call(pipeline,"getPhase")));
            try{var field=pipeline.getClass().getDeclaredField("isRenderingWorld");field.setAccessible(true);result.addProperty("actual_pipeline_rendering_world",field.getBoolean(pipeline));}
            catch(ReflectiveOperationException ignored){}
        }
        return result;
    }
}
