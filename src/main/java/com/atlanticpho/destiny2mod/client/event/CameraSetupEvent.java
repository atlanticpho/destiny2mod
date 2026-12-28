package com.atlanticpho.destiny2mod.client.event;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.other.KeepingItemRenderer;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Quaternionf;

/**
 * 与 TACZ com.tacz.guns.client.event.CameraSetupEvent 对应（相机动画消费端）。
 *
 * 动画的 camera 骨骼（换弹/拔枪的视角微动）由 CameraRotateListener 采集进
 * CameraAnimationObject.rotationQuaternion，本类把它叠加到真实相机（ComputeCameraAngles）。
 * 此前缺失消费端，导致 camera 骨骼动画整体无效（换弹动画缺视角微动）。
 */
@EventBusSubscriber(value = Dist.CLIENT, modid = Destiny2Mod.MODID)
public final class CameraSetupEvent {
    private CameraSetupEvent() {
    }

    @SubscribeEvent
    public static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (com.atlanticpho.destiny2mod.client.ghost.GhostFirstPerson.hidesHands((float) event.getPartialTick())) return;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            return;
        }
        var superState=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(player);
        if (superState!=null&&superState.consumesWeapons()
                ||com.atlanticpho.destiny2mod.client.NativeSuperCastContext.context(player)!=null) return;
        ItemStack stack = KeepingItemRenderer.getRenderer().getCurrentItem();
        if (!(stack.getItem() instanceof IGun)) {
            return;
        }
        GunDisplayInstance display = TimelessAPI.getGunDisplay(stack).orElse(null);
        if (display == null || display.getGunModel() == null) {
            return;
        }
        boolean nativePose=com.atlanticpho.destiny2mod.client.render.NativeFirstPersonFrame.nativePose(display);
        if (nativePose) {
            com.atlanticpho.destiny2mod.client.render.NativeFirstPersonFrame.prepare(display, stack, (float) event.getPartialTick());
            com.atlanticpho.destiny2mod.client.render.NativeFirstPersonFrame.cameraConsumed();
        }
        // The native pose still advances before the hand pass when bobbing is
        // disabled; only the optional visual camera rotation is suppressed.
        if (!Minecraft.getInstance().options.bobView().get()) return;
        Quaternionf q = nativePose
            ? com.atlanticpho.destiny2mod.client.render.NativeFirstPersonFrame.cameraRotation(display)
            : display.getGunModel().getCameraAnimationObject().rotationQuaternion;
        double yaw = Math.asin(MthSafeClamp(2.0f * (q.w() * q.y() - q.x() * q.z())));
        double pitch = Math.atan2(2.0f * (q.w() * q.x() + q.y() * q.z()), 1.0f - 2.0f * (q.x() * q.x() + q.y() * q.y()));
        double roll = Math.atan2(2.0f * (q.w() * q.z() + q.x() * q.y()), 1.0f - 2.0f * (q.y() * q.y() + q.z() * q.z()));
        event.setYaw(event.getYaw() + (float) Math.toDegrees(yaw));
        event.setPitch(event.getPitch() + (float) Math.toDegrees(pitch));
        event.setRoll(event.getRoll() + (float) Math.toDegrees(roll));
    }

    private static float MthSafeClamp(float v) {
        return Math.max(-1.0f, Math.min(1.0f, v));
    }
}
