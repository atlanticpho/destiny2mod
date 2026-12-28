package com.atlanticpho.destiny2mod.client.ghost;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

/** Original three-layer eye parallax; separate additive pass, no depth writes. */
public final class GhostEyeMaterial {
    private static ShaderInstance shader;
    public static boolean ready() { return shader != null; }
    public static void register(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
            ResourceLocation.withDefaultNamespace("d2_ghost_eye"), DefaultVertexFormat.NEW_ENTITY), s -> shader = s);
    }
    public static final java.util.List<ResourceLocation> INPUTS=java.util.List.of(
        texture("generalist_eye_mask"),texture("generalist_eye_lid"),texture("generalist_eye_lid_secondary"));
    public static final RenderType TYPE = RenderType.create("destiny2mod_ghost_eye", DefaultVertexFormat.NEW_ENTITY,
        VertexFormat.Mode.TRIANGLES, 256, false, false, RenderType.CompositeState.builder()
            .setShaderState(new RenderStateShard.ShaderStateShard(() -> shader))
            .setTextureState(RenderStateShard.MultiTextureStateShard.builder()
                .add(INPUTS.get(0), true, false)
                .add(INPUTS.get(1), true, false)
                .add(INPUTS.get(2), true, false).build())
            .setTransparencyState(RenderStateShard.ADDITIVE_TRANSPARENCY)
            .setCullState(RenderStateShard.NO_CULL)
            .setWriteMaskState(RenderStateShard.COLOR_WRITE)
            .createCompositeState(false));
    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath("destiny2mod", "textures/entity/ghost/" + name + ".png");
    }
    private GhostEyeMaterial() {}
}
