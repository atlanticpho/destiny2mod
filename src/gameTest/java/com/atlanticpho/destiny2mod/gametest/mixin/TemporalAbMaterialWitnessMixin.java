package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.event.ClientEvent;
import com.atlanticpho.destiny2mod.client.skin.NativeDynamicDyePbr;
import com.atlanticpho.destiny2mod.gametest.SourceBowCycleClientSmoke;
import net.minecraft.client.Minecraft;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.concurrent.atomic.AtomicBoolean;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Development-only, read-only counters at the fixture's actual screenshot boundary. */
@Mixin(value = SourceBowCycleClientSmoke.class, remap = false)
public abstract class TemporalAbMaterialWitnessMixin {
    @Unique private static final AtomicBoolean destiny2mod$temporalAbOriginsWitness = new AtomicBoolean();

    @Inject(method = "capture(Lnet/minecraft/client/Minecraft;Ljava/lang/String;)V",
        at = @At("HEAD"), require = 1, remap = false)
    private static void destiny2mod$temporalAbMaterialWitness(Minecraft mc, String suffix, CallbackInfo ci) {
        if (destiny2mod$temporalAbOriginsWitness.compareAndSet(false, true)) {
            destiny2mod$temporalAbRecordOrigins();
        }
        Destiny2Mod.LOGGER.info("[TemporalAB] capture suffix={} frameSeq={} dyeUpdates={} shellUpdates={} lastShellColor={}",
            suffix, ClientEvent.frameSeq(), NativeDynamicDyePbr.updates(),
            NativeDynamicDyePbr.shellUpdates(), NativeDynamicDyePbr.lastShellColor());
    }

    /** Raw module resource bytes identify the supplying artifact; this is not a transformed-bytecode claim. */
    @Unique private static void destiny2mod$temporalAbRecordOrigins() {
        String[] names = {
            "com.atlanticpho.destiny2mod.client.render.NativeGearRenderer",
            "com.atlanticpho.destiny2mod.client.render.IrisWeaponMotionBridge",
            "com.atlanticpho.destiny2mod.client.render.IrisWeaponTemporalBridge",
            "com.atlanticpho.destiny2mod.client.render.PhotonWeaponMotionPatch",
            "com.atlanticpho.destiny2mod.client.render.PhotonHandTemporalPatch",
            "com.atlanticpho.destiny2mod.client.render.SourceSkinGpu",
            "com.atlanticpho.destiny2mod.client.skin.NativeDynamicDyePbr",
            "com.atlanticpho.destiny2mod.client.renderer.item.GunItemRenderer"
        };
        for (String name : names) {
            try {
                Class<?> type = Class.forName(name, false, SourceBowCycleClientSmoke.class.getClassLoader());
                String resource = "/" + name.replace('.', '/') + ".class";
                var domain = type.getProtectionDomain();
                var source = domain == null ? null : domain.getCodeSource();
                Destiny2Mod.LOGGER.info("[TemporalAB] class={} module={} codeSource={} resource={} rawResourceSHA256={}",
                    name, type.getModule().getName(), source == null ? null : source.getLocation(),
                    type.getResource(resource), destiny2mod$temporalAbResourceSha(type, resource));
            } catch (ClassNotFoundException ex) {
                Destiny2Mod.LOGGER.info("[TemporalAB] class={} ABSENT", name);
            }
        }
        for (String resource : new String[]{"/destiny2mod.mixins.json",
                "/assets/destiny2mod/shaders/source_skin.comp"}) {
            Destiny2Mod.LOGGER.info("[TemporalAB] resource={} url={} rawResourceSHA256={}", resource,
                Destiny2Mod.class.getResource(resource), destiny2mod$temporalAbResourceSha(Destiny2Mod.class, resource));
        }
    }

    @Unique private static String destiny2mod$temporalAbResourceSha(Class<?> owner, String resource) {
        try (var input = owner.getResourceAsStream(resource)) {
            if (input == null) return "ABSENT";
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(input.readAllBytes()));
        } catch (IOException | NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Unable to witness actual runtime resource " + resource, ex);
        }
    }
}
