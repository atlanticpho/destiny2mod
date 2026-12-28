package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import com.mojang.blaze3d.systems.RenderSystem;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.combat.ProjectileMuzzle;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

/** Capture the actual animated gun anchor in view space, before recoil starts. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class ProjectileMuzzleCapture {
    // Rendering writes one immutable snapshot; the firing scheduler reads it atomically.
    private record Sample(Vec3 offset,ItemStack stack,String instance,ResourceLocation gun,
                          Object player,Object level,int slot,long sampledAt,net.minecraft.client.CameraType cameraType) {}
    private static volatile Sample sample;
    private static volatile String status="not_rendered";
    private static final java.util.concurrent.atomic.AtomicLong lastWarning=new java.util.concurrent.atomic.AtomicLong();
    private static final ProjectileMuzzleProjection camera=new ProjectileMuzzleProjection();
    private static boolean worldReady;
    private static boolean worldPass;
    private ProjectileMuzzleCapture() {}
    private static void reject(String reason) {sample=null;status=reason;}
    public static String diagnostic() {
        var current=sample;
        if(current==null)return status;
        return (current.cameraType().isFirstPerson()?"rendered:":"third_person_rendered:")+current.offset();
    }
    private static Vec3 fallback(String reason) {
        long now=System.nanoTime(),last=lastWarning.get();
        if(now-last>5_000_000_000L&&lastWarning.compareAndSet(last,now))
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.warn("[WeaponMuzzle] rendered anchor unavailable: {}; capture={}",reason,diagnostic());
        return null;
    }
    @SubscribeEvent public static void beginFrame(RenderFrameEvent.Pre event) {worldReady=false;worldPass=false;}
    @SubscribeEvent public static void world(RenderLevelStageEvent event) {
        if(event.getStage()==RenderLevelStageEvent.Stage.AFTER_LEVEL)worldPass=false;
        if(event.getStage()==RenderLevelStageEvent.Stage.AFTER_SKY) {
            worldReady=camera.capture(event.getProjectionMatrix(),event.getModelViewMatrix());
            worldPass=worldReady;
        }
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {reject("not_rendered");worldReady=false;}
    public static void capture(PoseStack renderedPose, BedrockGunModel model, ItemStack stack) {
        var mc=Minecraft.getInstance();var path=model.getMuzzleFlashPosPath();
        if(!worldReady){reject("world_projection_missing");return;}
        if(mc.player==null||!mc.options.getCameraType().isFirstPerson()){reject("not_first_person");return;}
        if(path==null||path.isEmpty()){reject("muzzle_flash_bone_missing");return;}
        var gun=IGun.getIGunOrNull(stack);if(gun==null){reject("not_a_gun");return;}
        var pose=new PoseStack();pose.last().pose().set(renderedPose.last().pose());
        for(var part:path)part.translateAndRotateAndScale(pose);
        // RenderHandEvent's stack contains inverse camera rotation. The real mesh
        // draw multiplies the global model-view matrix as well; neither may be omitted.
        var modelToCamera=new Matrix4f(RenderSystem.getModelViewMatrix()).mul(pose.last().pose());
        var point=camera.worldOffset(modelToCamera,RenderSystem.getProjectionMatrix());
        if(point.isEmpty()){reject("projection_invalid");return;}
        var offset=ProjectileMuzzle.viewOffset(new Vec3(point.get()),mc.player.getXRot(),mc.player.getYRot());
        if(!ProjectileMuzzle.valid(offset)){reject("outside_server_bounds:"+offset);return;}
        sample=new Sample(offset,stack,ShotContext.weaponId(stack),gun.getGunId(stack),mc.player,mc.level,
            mc.player.getInventory().selected,System.nanoTime(),mc.options.getCameraType());
    }
    public static void captureThirdPerson(PoseStack renderedPose,BedrockGunModel model,ItemStack stack) {
        var mc=Minecraft.getInstance();var context=HeldWeaponRenderContext.current();
        // Ignore remote players and inventory paper dolls; they must not overwrite this shooter's sample.
        if(!worldPass||mc.screen!=null||context==null||context.owner()!=mc.player||mc.player==null||mc.options.getCameraType().isFirstPerson())return;
        var path=model.getMuzzleFlashPosPath();var gun=IGun.getIGunOrNull(stack);
        if(!worldReady||path==null||path.isEmpty()||gun==null){reject("third_person_anchor_missing");return;}
        var pose=new PoseStack();pose.last().pose().set(renderedPose.last().pose());
        for(var part:path)part.translateAndRotateAndScale(pose);
        var inverse=camera.inverseView();
        if(inverse.isEmpty()){reject("third_person_view_invalid");return;}
        var point=new org.joml.Vector4f(0,0,0,1).mul(pose.last().pose()).mul(RenderSystem.getModelViewMatrix()).mul(inverse.get());
        if(!point.isFinite()||Math.abs(point.w)<1e-5f){reject("third_person_point_invalid");return;}
        var world=new Vec3(point.x/point.w,point.y/point.w,point.z/point.w).add(mc.gameRenderer.getMainCamera().getPosition());
        var offset=ProjectileMuzzle.viewOffset(world.subtract(mc.player.getEyePosition(context.partialTick())),mc.player.getXRot(),mc.player.getYRot());
        if(!ProjectileMuzzle.valid(offset,true)){reject("third_person_outside_server_bounds:"+offset);return;}
        sample=new Sample(offset,stack,ShotContext.weaponId(stack),gun.getGunId(stack),mc.player,mc.level,
            mc.player.getInventory().selected,System.nanoTime(),mc.options.getCameraType());
    }
    public static Vec3 forShot(ItemStack stack) {
        var mc=Minecraft.getInstance();var current=sample;var gun=IGun.getIGunOrNull(stack);
        if(gun==null||mc.player==null)return null;
        if(current==null)return fallback("no_sample");
        if(current.cameraType!=mc.options.getCameraType())return fallback("camera_mode_changed");
        if(current.player!=mc.player||current.level!=mc.level||current.slot!=mc.player.getInventory().selected
            ||!current.gun.equals(gun.getGunId(stack)))return fallback("weapon_or_world_changed");
        if(System.nanoTime()-current.sampledAt>150_000_000L)return fallback("sample_older_than_150ms");
        if(current.instance.isEmpty()?current.stack!=stack:!current.instance.equals(ShotContext.weaponId(stack)))return fallback("weapon_instance_changed");
        return current.offset;
    }
    static void releaseWorld(Object world){if(sample!=null&&sample.level==world)reject("not_rendered");worldReady=worldPass=false;}
}
