package com.atlanticpho.destiny2mod.client.sanctuary;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.gui.SanctuaryVendorScreen;
import com.atlanticpho.destiny2mod.client.render.NativeThirdPersonCamera;
import com.atlanticpho.destiny2mod.sanctuary.SanctuaryNpcEntity;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** MC presentation ownership. Native transition curves and action-layer selection are not invented here. */
@EventBusSubscriber(modid = Destiny2Mod.MODID, value = Dist.CLIENT)
public final class SanctuaryVendorInteraction {
    private record Session(SanctuaryVendorScreen screen, ClientLevel level, SanctuaryNpcEntity npc) {}
    public record Pose(Vec3 position, float yaw, float pitch, float roll, double verticalDegrees) {}
    private static Session session;
    private static Pose lastPose;

    public static boolean open(SanctuaryVendorScreen screen, String vendor, java.util.UUID identity) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || !(mc.level.getEntity(screen.entityId()) instanceof SanctuaryNpcEntity npc)
                || !npc.getUUID().equals(identity) || !npc.characterId().equals(vendor)
                || SanctuaryVendorCameraAssets.get(vendor) == null) return false;
        if (session != null && session.screen == screen && session.npc == npc && session.level == mc.level) return true;
        if (session != null) session.npc.setVendorPresentation(false);
        NativeThirdPersonCamera.releaseView();
        session = new Session(screen, mc.level, npc);
        npc.setVendorPresentation(true);
        lastPose = null;
        return true;
    }
    public static void close(SanctuaryVendorScreen owner) {
        if (session != null && session.screen == owner) {
            session.npc.setVendorPresentation(false);
            session = null; lastPose = null;
        }
    }
    public static boolean active() {
        var mc = Minecraft.getInstance();
        return session != null && mc.screen == session.screen && mc.level == session.level && mc.player != null
                && mc.getCameraEntity() == mc.player && !session.npc.isRemoved()
                && session.level.getEntity(session.npc.getId()) == session.npc
                && SanctuaryVendorCameraAssets.get(session.npc.characterId()) != null;
    }
    public static void tick() {
        if (session == null) return;
        var mc = Minecraft.getInstance();
        if (!active() || !mc.player.isAlive() || mc.player.distanceToSqr(session.npc) > 64) {
            var owner = session.screen;
            close(owner);
            if (mc.screen == owner) owner.onClose();
        }
    }
    /** 37A710 -> 104FB10 -> 1016820 gives source actors the sequence-owner QTS;
     * 6A3E90 copies that same owner's +70/+80 for these mode-0 cameras.
     * All seven actor+30/+38 optional binding/transform overrides are absent.
     * Entity feet/yaw replace that shared owner: an explicit MC placement policy.
     * Basis follows the model retarget; scale/origin are fitted to complete source/MC mesh heights in preparation.
     * Limb-retarget units are deliberately not used as camera units. No per-NPC framing adjustments. */
    public static Pose transform(SanctuaryVendorCameraAssets.Profile profile, Vec3 feet, float renderYaw) {
        float angle = (180 - renderYaw) * Mth.DEG_TO_RAD;
        var model = new Quaternionf().rotationY(angle);
        var offset = model.transform(profile.localPosition().toVector3f());
        var euler = model.mul(profile.rotation()).getEulerAnglesYXZ(new Vector3f());
        return new Pose(feet.add(offset.x, offset.y, offset.z), 180 - euler.y * Mth.RAD_TO_DEG,
                -euler.x * Mth.RAD_TO_DEG, -euler.z * Mth.RAD_TO_DEG, profile.verticalDegrees());
    }
    public static boolean apply(Camera camera, Entity entity, float partialTick) {
        if (!active() || entity != Minecraft.getInstance().player) return false;
        var npc = session.npc;
        var profile = SanctuaryVendorCameraAssets.get(npc.characterId());
        var feet = new Vec3(Mth.lerp(partialTick, npc.xo, npc.getX()), Mth.lerp(partialTick, npc.yo, npc.getY()),
                Mth.lerp(partialTick, npc.zo, npc.getZ()));
        var pose = transform(profile, feet, Mth.rotLerp(partialTick, npc.yRotO, npc.getYRot()));
        var access = (NativeThirdPersonCamera.Access) camera;
        access.destiny2mod$thirdPersonPosition(pose.position());
        access.destiny2mod$thirdPersonRotation(pose.yaw(), pose.pitch(), pose.roll());
        lastPose = pose;
        return true;
    }
    public static double verticalDegrees() {
        return SanctuaryVendorCameraAssets.get(session.npc.characterId()).verticalDegrees();
    }
    public static Pose lastPose() { return active() ? lastPose : null; }
    // GuiLayerManager.render returns before both layers and Post overlays when Pre is cancelled.
    // Cancelling individual layers leaves Post-based MOD HUDs visible over the vendor page.
    @SubscribeEvent(priority = EventPriority.HIGHEST) public static void hud(RenderGuiEvent.Pre event) {
        // The journal owns the full UI even without an NPC camera session.
        // Tie HUD suppression to its screen lifetime, not the camera owner.
        if (Minecraft.getInstance().screen instanceof SanctuaryVendorScreen) event.setCanceled(true);
    }
    // The detached NPC camera can sit behind the local player's body. Its screen owner
    // hides that body without changing player visibility or other viewers' world state.
    @SubscribeEvent(priority = EventPriority.HIGHEST) public static void player(RenderPlayerEvent.Pre event) {
        if (active() && event.getEntity() == Minecraft.getInstance().player) event.setCanceled(true);
    }
    private SanctuaryVendorInteraction() {}
}
