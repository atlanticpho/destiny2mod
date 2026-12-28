package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.AbilityClient;
import com.atlanticpho.destiny2mod.client.input.SourceSwordInput;
import com.atlanticpho.destiny2mod.client.render.NativeLensRenderer;
import com.atlanticpho.destiny2mod.client.render.NativeObjectChannels;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.combat.SourceSwordCombat;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.lwjgl.opengl.*;

/** Live source graph/real sword energy acceptance. Never freezes the clock,
 * sets an animation, writes a material input or substitutes a source layer. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class SourceMaterial14ClientSmoke {
    private static final String GUN="weapon_3366545721";
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static final JsonObject RECEIPT=new JsonObject();
    private static final JsonArray CASES=new JsonArray(),TRACE=new JsonArray(),ATTEMPTS=new JsonArray();
    private static int stage,age,startup,stable,glErrors;
    private static long drawBase,depthBase,frames;
    private static volatile boolean equipped;
    private static volatile String instance,serverFailure;
    private static Path output;
    private static NativeLensRenderer.Layer blade;
    private static boolean done,pending;
    private static boolean lightRequested;
    private static int lightPulseUntil;
    private static int probeAttempts;
    private static String pendingName;
    private static long observedCameraFrames;
    private static JsonObject lastCamera;

    private static boolean active(){return !done&&Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")&&"material14".equals(System.getProperty("destiny2mod.sourceSmokeScope"));}
    static String pendingDrawPhase(){return active()&&pending?pendingName:null;}
    private static void check(boolean value,String reason){if(!value)throw new AssertionError("Material14: "+reason);}
    private static void write(String status)throws Exception{
        RECEIPT.addProperty("status",status);RECEIPT.addProperty("gl_errors",glErrors);RECEIPT.addProperty("actual_render_frames",frames);
        RECEIPT.add("cases",CASES);RECEIPT.add("live_trace",TRACE);
        RECEIPT.add("all_live_pixel_attempts",ATTEMPTS);
        RECEIPT.add("actual_submitted_draw_witness",SourceMaterial14DrawWitness.receipt());Files.writeString(output.resolve("acceptance.json"),JSON.toJson(RECEIPT));
    }
    private static void fail(Throwable error){
        done=true;AbilityClient.MELEE.setDown(false);Destiny2Mod.LOGGER.error("[Material14] FAIL",error);
        try{if(output!=null){RECEIPT.addProperty("failure",error.toString());write("FAIL");}}catch(Exception e){Destiny2Mod.LOGGER.error("[Material14] receipt failed",e);}
        Minecraft.getInstance().stop();
    }
    public static void tick(Minecraft mc){
        if(!active())return;
        try{
            mc.noRender=false;mc.options.pauseOnLostFocus=false;
            if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
            if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){check(++startup<2400,"world startup");return;}
            check(serverFailure==null,"server preparation "+serverFailure);
            mc.options.keyAttack.setDown(lightRequested&&age<=lightPulseUntil);mc.options.keyUse.setDown(false);mc.options.keyJump.setDown(false);
            AbilityClient.MELEE.setDown(stage==2);mc.player.getInventory().selected=0;
            if(stage==0){
                String label=System.getProperty("destiny2mod.material14Label","current");check(label.matches("[a-zA-Z0-9_-]+"),"bounded label");
                output=mc.gameDirectory.toPath().resolve("material14-runtime/"+label);Files.createDirectories(output);
                RECEIPT.addProperty("schema","actual_material14_live_sword_energy_v1");RECEIPT.addProperty("weapon",GUN);
                RECEIPT.addProperty("actual_shaderpack_enabled",(boolean)Class.forName("net.irisshaders.iris.Iris").getMethod("isPackInUseQuick").invoke(null));
                RECEIPT.addProperty("clock_frozen",false);RECEIPT.addProperty("material_inputs_injected",false);RECEIPT.addProperty("source_layers_removed",false);
                RECEIPT.addProperty("ordinary_80D0307C_dynamic_emission_verified",false);RECEIPT.addProperty("optional_BB5A90E4_provider_recovered",false);
                RECEIPT.addProperty("scope","Existing original variant16 only; ordinary 49FCE899/C33EAB31 producer and final visual user acceptance remain separate");
                var profileMethod=NativeLensRenderer.class.getDeclaredMethod("profile",ResourceLocation.class);profileMethod.setAccessible(true);
                var profile=(NativeLensRenderer.Profile)profileMethod.invoke(null,ResourceLocation.parse("destiny2_gunpack:"+GUN));check(profile!=null,"actual lens profile");
                check(profile.layers.length==1&&profile.layers[0].gear_variant==16&&"80D0307F".equals(profile.layers[0].material),"one original blade layer; no unrelated layer can supply pixel evidence");
                blade=profile.layers[0];check(!profile.object_graph.keys().contains("59E4FF8D"),"body probe cannot invoke synthetic firing input");
                mc.setScreen(null);mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);mc.options.fov().set(70);mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
                UUID playerId=mc.player.getUUID();equipped=false;
                mc.getSingleplayerServer().execute(()->{try{
                    var p=mc.getSingleplayerServer().getPlayerList().getPlayer(playerId);var level=p.serverLevel();level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
                    for(int x=-4;x<=4;x++)for(int z=-20;z<=5;z++){level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);for(int y=80;y<85;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);}
                    p.setGameMode(GameType.CREATIVE);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.getInventory().clearContent();p.getInventory().selected=0;
                    var stack=new ItemStack(ModRegistry.GENERATED_GUNS.get(GUN).value());((GunItem)stack.getItem()).initializeStoredComponents(stack);ShotContext.ensureWeaponId(stack);
                    stack.set(ModDataComponents.GUN_AMMO.get(),60);stack.set(ModDataComponents.GUN_RESERVE.get(),100);instance=ShotContext.weaponId(stack);p.getInventory().setItem(0,stack);
                    p.getAbilities().flying=false;p.onUpdateAbilities();p.connection.teleport(.5,80,.5,180,0);p.connection.resetPosition();p.inventoryMenu.broadcastChanges();
                    // Establish the normal production state for a new sword. No energy setter.
                    SourceSwordCombat.guard(p,false);equipped=true;
                }catch(Throwable error){serverFailure=error.toString();Destiny2Mod.LOGGER.error("[Material14] SERVER_FAIL",error);}});
                stage=1;age=0;return;
            }
            check(++age<500,"bounded phase "+stage+"; no live rendered gate reached");
        }catch(Throwable error){fail(error);}
    }
    @SubscribeEvent public static void camera(ViewportEvent.ComputeCameraAngles event){
        if(!active()||!equipped||stage==0)return;
        var mc=Minecraft.getInstance();if(mc.player==null)return;
        try{
            // Observe the opposite side after the front-view depth witness
            // located original part8 behind the actor's head. No
            // player/body rotation, animation clock or material input changes.
            float yaw=mc.player.getYRot()+55,pitch=8;
            double y=Math.toRadians(yaw),p=Math.toRadians(pitch),distance=3.4;
            var target=mc.player.position().add(0,1.25,0);
            double x=target.x+Math.sin(y)*Math.cos(p)*distance;
            double eyeY=target.y+Math.sin(p)*distance;
            double z=target.z-Math.cos(y)*Math.cos(p)*distance;
            var position=net.minecraft.client.Camera.class.getDeclaredMethod("setPosition",double.class,double.class,double.class);
            position.setAccessible(true);position.invoke(event.getCamera(),x,eyeY,z);
            event.setYaw(yaw);event.setPitch(pitch);
            lastCamera=new JsonObject();lastCamera.addProperty("yaw",yaw);lastCamera.addProperty("pitch",pitch);
            lastCamera.add("position",JSON.toJsonTree(new double[]{x,eyeY,z}));lastCamera.addProperty("observer_only",true);observedCameraFrames++;
        }catch(Throwable error){fail(error);}
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post ignored){
        if(!active()||!equipped||stage==0||age<60&&stage==1)return;
        var mc=Minecraft.getInstance();if(mc.player==null)return;
        try{
            var stack=mc.player.getMainHandItem();if(!instance.equals(ShotContext.weaponId(stack)))return;
            check(stack.is(ModRegistry.GENERATED_GUNS.get(GUN).value()),"actual selected weapon");
            frames++;while(GL11.glGetError()!=GL11.GL_NO_ERROR)glErrors++;
            var values=NativeObjectChannels.renderSnapshot(mc.player,stack);if(!values.containsKey("0F148B54"))return;
            float energy=SourceSwordInput.energyFraction(mc.player,stack),gate=values.get("0F148B54")[0];
            var row=new JsonObject();row.addProperty("stage",stage);row.addProperty("age",age);row.addProperty("game_time",mc.level.getGameTime());row.addProperty("energy",energy);row.addProperty("gate",gate);row.addProperty("instance",instance);
            row.addProperty("rendered_meshes",NativeLensRenderer.renderedMeshes);row.addProperty("passed_depth_samples",NativeLensRenderer.passedDepthSamples);TRACE.add(row);if(TRACE.size()>1000)TRACE.remove(0);
            if(lastCamera!=null)row.add("actual_observer_camera",lastCamera.deepCopy());
            boolean goal=stage==2?energy<.5f&&gate<.65f:energy>=.999f&&gate>=.999f;
            stable=goal?stable+1:0;
            if(!pending){
                if(stable<12)return;
                {
                    // The live idle part8 lies behind the actor's head from
                    // both observed sides. Use a real zero-energy-cost light
                    // attack to expose it through its original moving pose.
                    if(!lightRequested){lightRequested=true;lightPulseUntil=age+2;return;}
                    var action=SourceSwordInput.state(mc.player);
                    if(action==null||!action.instance().equals(instance)||!action.action().startsWith("light"))return;
                    long actionAge=mc.level.getGameTime()-action.startTick();
                    if(actionAge<4)return;
                    check(actionAge/20d<action.durationSeconds(),"capture occurs during server-accepted light action");
                    row.addProperty("server_accepted_action",action.action());row.addProperty("action_start_tick",action.startTick());
                    row.addProperty("action_instance",action.instance());row.addProperty("action_age_ticks",actionAge);
                    row.addProperty("guard_key_held",AbilityClient.MELEE.isDown());
                    row.addProperty("server_guarding",action.guarding());
                    RECEIPT.add(stage==1?"full_energy_real_light_input":stage==2?"drained_real_light_input":"recovered_real_light_input",row.deepCopy());
                }
                pendingName=(stage==1?"full-energy":stage==2?"real-guard-drained":"released-recovered")+"-sample-"+probeAttempts;
                NativeLensRenderer.lastProbePixels=-1;drawBase=NativeLensRenderer.renderedMeshes;depthBase=NativeLensRenderer.passedDepthSamples;
                // body- observes one normal draw. It disables the old diagnostic
                // extra time/ammo/firing passes and does not mutate source input.
                NativeLensRenderer.requestPixelProbe("body-material14-"+pendingName);pending=true;return;
            }
            if(NativeLensRenderer.lastProbePixels<0)return;
            check(goal,"real gate changed before its capture");
            var expected=blade.object_constants.get("14").evaluate(values);
            var field=NativeLensRenderer.class.getDeclaredField("bowForwardShader");field.setAccessible(true);var shader=(ShaderInstance)field.get(null);
            float[] mode=new float[1],actual=new float[4];GL20.glGetUniformfv(shader.getId(),GL20.glGetUniformLocation(shader.getId(),"ProgramMode"),mode);
            GL20.glGetUniformfv(shader.getId(),GL20.glGetUniformLocation(shader.getId(),"Cb14"),actual);
            check(mode[0]==23,"actual last native draw is variant16");
            check(observedCameraFrames>=12&&lastCamera!=null,"actual oblique observer camera executed");
            for(int i=0;i<4;i++)check(Float.floatToRawIntBits(expected[i])==Float.floatToRawIntBits(actual[i]),"actual CB14 uses consumed graph gate");
            check(NativeLensRenderer.renderedMeshes>drawBase,"actual blade draw was submitted");
            row.addProperty("capture",pendingName);row.addProperty("depth_samples_since_probe",NativeLensRenderer.passedDepthSamples-depthBase);
            row.addProperty("actual_changed_pixels",NativeLensRenderer.lastProbePixels);ATTEMPTS.add(row.deepCopy());probeAttempts++;
            // A moving source part can legitimately pass behind the actor.
            // Retain every zero sample and require a visible contribution
            // within this same live, server-accepted action (no time freezing).
            if(NativeLensRenderer.passedDepthSamples<=depthBase||NativeLensRenderer.lastProbePixels==0){
                check(probeAttempts<16,"no visible blade contribution in bounded live action window");pending=false;return;
            }
            row.addProperty("case",pendingName);row.addProperty("actual_changed_pixels",NativeLensRenderer.lastProbePixels);row.add("actual_gpu_cb14",JSON.toJsonTree(actual));
            row.add("original_cb14_from_consumed_snapshot",JSON.toJsonTree(expected));row.add("source_inputs",JSON.toJsonTree(values));CASES.add(row.deepCopy());
            Destiny2Mod.LOGGER.info("[Material14] CASE {} energy={} gate={} pixels={}",pendingName,energy,gate,NativeLensRenderer.lastProbePixels);
            pending=false;lightRequested=false;probeAttempts=0;mc.options.keyAttack.setDown(false);stable=0;age=0;stage++;write("RUNNING");
            if(stage==4){check(glErrors==0,"GL errors");AbilityClient.MELEE.setDown(false);write("PASS");done=true;Destiny2Mod.LOGGER.info("[Material14] PASS 3 live energy cases");mc.stop();}
        }catch(Throwable error){fail(error);}
    }
}
