package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.item.IGun;
import java.lang.invoke.MethodHandle;
import net.minecraft.world.item.ItemStack;

/** Optional Iris hand-pass integration; no configuration-file or shader-pack-name guesses. */
public final class IrisGunHandCompat {
    private static boolean resolved;
    private static Object renderer;
    private static MethodHandle active;
    private static MethodHandle solid;
    private static boolean warned;

    private IrisGunHandCompat() {}

    public static boolean needsTranslucentHand(ItemStack stack) {
        // Advertise a late callback for the flash only. The presence of an
        // alpha effect never makes the opaque weapon body translucent.
        return stack.getItem() instanceof IGun && NativeMuzzleFlash.hasProfile(stack);
    }

    public static boolean needsSolidHand(ItemStack stack) { return stack.getItem() instanceof IGun; }

    public static boolean isSolidPass() { return pass() == 1; }

    private static int pass() {
        resolve();
        if (renderer == null) return 0;
        try {
            if (!(boolean) active.invokeExact()) return 0;
            return (boolean) solid.invokeExact() ? 1 : 2;
        } catch (VirtualMachineError | ThreadDeath fatal) { throw fatal; } catch (Throwable ex) {
            active = solid = null;
            renderer = null;
            warn(ex);
            return 0;
        }
    }

    /** NeoForge fires RenderHandEvent before Iris's renderArmWithItem pass filter. */
    public static boolean skipCurrentPass(ItemStack stack) {
        // EMPTY is also used by ability/Ghost hand renderers; those remain
        // solid-only as before. The late flash has its own explicit callback.
        return pass() == 2;
    }

    private static void resolve() {
        if (resolved) return;
        resolved = true;
        try {
            Class<?> type = Class.forName("net.irisshaders.iris.pathways.HandRenderer");
            var instance = type.getField("INSTANCE").get(null);
            var lookup = java.lang.invoke.MethodHandles.publicLookup();
            active = lookup.unreflect(type.getMethod("isActive")).bindTo(instance);
            solid = lookup.unreflect(type.getMethod("isRenderingSolid")).bindTo(instance);
            renderer = instance;
        } catch (ClassNotFoundException ignored) {
            // Iris is optional. The normal hand render path remains unchanged.
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            warn(ex);
        }
    }

    private static void warn(Throwable ex) {
        if (!warned) {
            warned = true;
            Destiny2Mod.LOGGER.warn("[GunRender] Unable to read Iris hand pass; using normal hand rendering", ex);
        }
    }
}
