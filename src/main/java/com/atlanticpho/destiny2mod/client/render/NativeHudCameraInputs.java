package com.atlanticpho.destiny2mod.client.render;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Current world lens for the original CUI 4EC47F43 input, in radians.
 * Source 007E5690 writes camera+D4 to HUD state+AF0, then thud+BC0.
 */
@EventBusSubscriber(modid="destiny2mod", value=Dist.CLIENT)
public final class NativeHudCameraInputs {
    private static Object level, player;
    private static float worldFovRadians = Float.NaN;
    private NativeHudCameraInputs() {}

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void captureWorldLens(ViewportEvent.ComputeFov event) {
        var mc = Minecraft.getInstance();
        if (!event.usedConfiguredFov() || mc.player == null || mc.level == null
                || event.getCamera().getEntity() != mc.player) return;
        level = mc.level;
        player = mc.player;
        double radians = Math.toRadians(event.getFOV());
        worldFovRadians = Double.isFinite(radians) && radians > 0 && radians < Math.PI
                ? (float)radians : Float.NaN;
    }

    public static float worldFovRadians() {
        var mc = Minecraft.getInstance();
        return mc.level == level && mc.player == player ? worldFovRadians : Float.NaN;
    }

    // MC adapter for reticle_autoaim. autoaim_angle_column stores radians,
    // independent of the spread curve and the server's box expansion in blocks.
    public static float projectAutoAim(net.minecraft.world.item.ItemStack stack,float fovRadians) {
        var stats=com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(stack)
                .map(data->data.getNativePerkStats()).orElse(null);
        if(stats==null)return 0;
        double angle=stats.valueFor(stack,"aim_assist",false);
        if(!(angle>0 && angle<Math.PI/2))return 0;
        float radians=(float)angle*com.atlanticpho.destiny2mod.perk.SharedPerkEffects.aimAssistCone(stack);
        return projectErrorAngle(radians,fovRadians);
    }

    /** Source 007E57FE..007E5855, including its small tangent branch. */
    public static float projectErrorAngle(float errorRadians, float fovRadians) {
        float tangentHalfFov = (float)Math.tan(fovRadians*.5f);
        float ratio = Math.abs(tangentHalfFov) >= .0001f
                ? (float)Math.tan(errorRadians)/tangentHalfFov : 1;
        return ratio*.5f;
    }
    @SubscribeEvent public static void unload(net.neoforged.neoforge.event.level.LevelEvent.Unload event){
        if(!(event.getLevel() instanceof net.minecraft.client.multiplayer.ClientLevel world))return;
        if(level==world){level=player=null;worldFovRadians=Float.NaN;}
        NativeFirstPersonFrame.releaseWorld(world);
        NativeMuzzleFlash.releaseWorld(world);
        NativeSolarMcCameraFeedback.releaseWorld(world);
        ProjectileMuzzleCapture.releaseWorld(world);
        com.atlanticpho.destiny2mod.client.NativeSuperCastContext.releaseWorld(world);
        com.atlanticpho.destiny2mod.client.render.armor.ArmorBuffState.releaseWorld(world);
        NativeThirdPersonCamera.releaseWorld(world);
        com.atlanticpho.destiny2mod.network.message.ServerMessageGunReload.releaseWorld(world);
        com.atlanticpho.destiny2mod.client.animation.GunSlidePose.releaseWorld(world);
        com.atlanticpho.destiny2mod.client.gameplay.GunAnimationStateMachineDriver.releaseWorld(world);
        com.atlanticpho.destiny2mod.client.ghost.GhostTravel.releaseWorld(world);
        com.atlanticpho.destiny2mod.client.input.SourceSwordInput.releaseWorld(world);
        com.atlanticpho.destiny2mod.client.input.WeaponTriggerInput.releaseWorld(world);
        com.atlanticpho.destiny2mod.client.mobility.MobilityClient.releaseWorld(world);
    }
}
