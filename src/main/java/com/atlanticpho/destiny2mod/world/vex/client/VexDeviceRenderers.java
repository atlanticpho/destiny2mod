package com.atlanticpho.destiny2mod.world.vex.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.atlanticpho.destiny2mod.world.vex.VexConfluxBlockEntity;
import com.atlanticpho.destiny2mod.world.vex.VexDevices;
import com.atlanticpho.destiny2mod.world.vex.VexNodeBlockEntity;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client-only entry point. Attach register to the mod bus from client setup.
 * Both models use the vanilla white texel. Their vertex colours are in sRGB.
 */
public final class VexDeviceRenderers {
    private VexDeviceRenderers() {}

    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        // The renderer providers run during resource reload. Geometry is independent
        // of resource versions and is compiled once, outside the draw path.
        var conflux = DeviceMesh.buildCONFLUX();
        var node = DeviceMesh.buildNODE();
        event.registerBlockEntityRenderer(VexDevices.CONFLUX_TYPE.get(), context ->
            new Renderer<>(conflux, VexConfluxBlockEntity::renderBounds, VexConfluxBlockEntity::charge));
        event.registerBlockEntityRenderer(VexDevices.NODE_TYPE.get(), context ->
            new Renderer<>(node, VexNodeBlockEntity::renderBounds, target -> 0));
    }

    private static final class Renderer<T extends BlockEntity> implements BlockEntityRenderer<T> {
        private static final ResourceLocation WHITE = ResourceLocation.withDefaultNamespace("textures/misc/white.png");
        private final RenderType solid = RenderType.entityCutoutNoCull(WHITE, false);
        private final RenderType wash = RenderType.entityTranslucent(WHITE, false);
        private final RenderType glow = RenderType.entityTranslucentEmissive(WHITE, false);
        private final DeviceGeometry mesh;
        private final DeviceGeometry.Frame frame;
        private final Function<T, AABB> bounds;
        private final ToIntFunction<T> charge;

        Renderer(DeviceGeometry mesh, Function<T, AABB> bounds, ToIntFunction<T> charge) {
            this.mesh = mesh;
            this.frame = mesh.new Frame();
            this.bounds = bounds;
            this.charge = charge;
        }

        @Override public AABB getRenderBoundingBox(T target) {
            return bounds.apply(target);
        }

        @Override public boolean shouldRender(T target, Vec3 eye) {
            double distance = getViewDistance();
            return getRenderBoundingBox(target).distanceToSqr(eye) < distance * distance;
        }

        @Override public void render(T target, float partial, PoseStack poses, MultiBufferSource buffers,
                                     int packedLight, int packedOverlay) {
            var level = target.getLevel();
            if (level == null) return;
            double cycle = ((level.getGameTime() % 60L) + partial) * (Math.PI / 30.0);
            float pulse = 0.915f + 0.04f * (float) Math.sin(cycle) + 0.00045f * charge.applyAsInt(target);
            frame.prepare(poses.last(), pulse);
            if (mesh.solid.length != 0) frame.draw(mesh.solid, buffers.getBuffer(solid), packedLight, packedOverlay);
            if (mesh.wash.length != 0) frame.draw(mesh.wash, buffers.getBuffer(wash), packedLight, packedOverlay);
            if (mesh.glow.length != 0) frame.draw(mesh.glow, buffers.getBuffer(glow), LightTexture.FULL_BRIGHT, packedOverlay);
        }
    }
}
