package com.atlanticpho.destiny2mod.client.resource.pojo.display.gun;

import com.atlanticpho.destiny2mod.client.resource.pojo.display.IDisplay;
import com.google.gson.annotations.SerializedName;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import javax.annotation.Nullable;

/** Per-state usage of shared atlas textures. A missing state retains legacy behavior. */
public final class CrosshairSet {
    private Style hip;
    private Style sprint;
    private Style ads;

    @Nullable
    public Style select(boolean sprinting, float aimProgress) {
        return aimProgress > .9f ? ads : sprinting ? sprint : hip;
    }

    // Called from material planning after the resource version (including shared
    // HUD programs) is published. Resolve only the displayed gun's styles.
    public void textureReads(java.util.Set<ResourceLocation> targets) {
        for (int index=0;index<3;index++) {
            Style style=index==0?hip:index==1?sprint:ads;
            if (style==null||style.hide) continue;
            var program=style.sourceProgramRef==null?style.sourceProgram:
                com.atlanticpho.destiny2mod.client.resource.ClientAssetsManager.INSTANCE.getReticleProgram(style.sourceProgramRef);
            if (program!=null) for(var primitive:program.primitives)
                if(primitive.texture!=null)targets.add(primitive.texture);
            for(var layer:style.layers){
                targets.add(layer.texture);
                if(layer.nativeMaterial!=null&&layer.nativeMaterial.isFlow())targets.add(layer.nativeMaterial.flowImage());
            }
        }
    }

    public void init() {
        for (int index=0;index<3;index++) {
            Style style=index==0?hip:index==1?sprint:ads;
            if (style == null) continue;
            if (style.sourceProgram != null) style.sourceProgram.init();
            for (Layer layer : style.layers) layer.init();
        }
    }

    public static final class Style {
        public boolean hide;
        @SerializedName("source_program") public ReticleProgram sourceProgram;
        @SerializedName("source_program_ref") public ResourceLocation sourceProgramRef;
        public List<Layer> layers = List.of();
    }

    public static final class Layer {
        public ResourceLocation texture;
        @SerializedName("texture_size") public int[] textureSize;
        /** Pixel rectangle in the original shared atlas; no image cropping. */
        public int[] uv;
        public int[] size;
        public int[] offset = new int[]{0, 0};
        /** RGBA modulation belongs to the usage, never to a recolored copy. */
        public float[] color = new float[]{1, 1, 1, 1};
        @SerializedName("native_material") public ReticleMaterial nativeMaterial;
        @SerializedName("source_mesh") public ReticleMesh sourceMesh;

        private void init() {
            if (nativeMaterial != null) nativeMaterial.init();
            texture = IDisplay.converter.idToFile(texture);
        }
    }
}
