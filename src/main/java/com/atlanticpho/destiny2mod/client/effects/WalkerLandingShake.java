package com.atlanticpho.destiny2mod.client.effects;

import java.util.ArrayList;
import java.util.UUID;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerImpactShake;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerLandingImpactEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Nearby landing impulses layered over the existing camera, never written to player aim. */
@EventBusSubscriber(modid=Destiny2Mod.MODID, value=Dist.CLIENT)
public final class WalkerLandingShake {
    private record Impact(UUID walker, Vec3 position, long tick) {}
    private static final ArrayList<Impact> impacts = new ArrayList<>();
    private static ClientLevel level;

    @SubscribeEvent public static void landing(WalkerLandingImpactEvent event) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.level != event.walker().level() || mc.getCameraEntity() == null) return;
        resetLevel(mc.level);
        Vec3 position = event.walker().position();
        if (mc.getCameraEntity().position().distanceTo(position) >= WalkerImpactShake.RADIUS) return;
        long now = level.getGameTime();
        UUID id = event.walker().getUUID();
        if (impacts.stream().anyMatch(i -> i.walker().equals(id) && now - i.tick() < WalkerImpactShake.DURATION_TICKS)) return;
        if (impacts.size() >= 8) impacts.remove(0);
        impacts.add(new Impact(id, position, now));
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        resetLevel(Minecraft.getInstance().level);
        if (level != null) impacts.removeIf(i -> level.getGameTime() - i.tick() >= WalkerImpactShake.DURATION_TICKS);
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void camera(ViewportEvent.ComputeCameraAngles event) {
        var mc = Minecraft.getInstance();
        resetLevel(mc.level);
        if (level == null || mc.getCameraEntity() == null || impacts.isEmpty()) return;
        // Respect the existing accessibility effect-strength control.
        double intensity = mc.options.screenEffectScale().get();
        double now = level.getGameTime() + event.getPartialTick();
        Vec3 camera = event.getCamera().getPosition();
        double pitch = 0, yaw = 0, roll = 0;
        for (var impact : impacts) {
            var sample = WalkerImpactShake.sample(now - impact.tick(), camera.distanceTo(impact.position()), intensity);
            pitch += sample.pitch(); yaw += sample.yaw(); roll += sample.roll();
        }
        // Multiple simultaneous landings stay bounded and do not accumulate across frames.
        event.setPitch(event.getPitch() + (float)Math.clamp(pitch, -3, 3));
        event.setYaw(event.getYaw() + (float)Math.clamp(yaw, -1.1, 1.1));
        event.setRoll(event.getRoll() + (float)Math.clamp(roll, -1.6, 1.6));
    }

    private static void resetLevel(ClientLevel current) {
        if (level != current) { impacts.clear(); level = current; }
    }
    private WalkerLandingShake() {}
}
