package com.atlanticpho.destiny2mod.client.sanctuary;
import com.atlanticpho.destiny2mod.client.render.FixedMesh;
import com.atlanticpho.destiny2mod.client.render.ModelBlocks;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.render.armor.ArmorEmissionRenderType;
import com.atlanticpho.destiny2mod.sanctuary.SanctuaryNpcEntity;
import com.google.gson.*;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;
import org.joml.Matrix4f;
import software.bernie.geckolib.cache.object.*;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

import java.io.*;
import java.util.*;

/** Immutable material data per reload. Only models with an emission definition opt in. */
final class NpcEmissionLayer extends GeoRenderLayer<SanctuaryNpcEntity> {
    private record Binding(ResourceLocation image,Map<String,FixedMesh> strips) {}
    private record Material(RenderType type,Map<String,FixedMesh> strips) {}
    private record Prepared(Map<String,Binding> entries,Map<ResourceLocation,NativeImage> masks) {}
    private static Map<String,Material> current=Map.of();

    static final class Assets extends SimplePreparableReloadListener<Prepared> {
        private static boolean alternate;
        private static Set<ResourceLocation> owned=Set.of();
        private static int channel(JsonArray tint,int i) {
            int n=tint.get(i).getAsInt();
            if(n<0 || n>255) throw new JsonParseException("Invalid emission color");
            return n;
        }
        private static int parse(JsonElement row,int rgb,float[] values,int k) {
            var data=row.getAsJsonObject();
            float gain=data.get("gain").getAsFloat();
            var corners=data.getAsJsonArray("vertices");
            if(!(gain>0 && gain<=1) || corners.size()!=4) throw new JsonParseException("Invalid light quad");
            for(var vertex:corners) {
                var v=vertex.getAsJsonArray();
                if(v.size()!=5) throw new JsonParseException("Need x,y,z,u,v");
                for(int i=0;i<5;i++) {
                    float n=v.get(i).getAsFloat();
                    if(!Float.isFinite(n) || (i>=3 && (n<0 || n>1))) throw new JsonParseException("Invalid coordinate");
                    values[k++]=n;
                }
            }
            return (Math.round(255*gain)<<24)|rgb;
        }
        @Override protected Prepared prepare(ResourceManager manager,ProfilerFiller profiler) {
            var masks=new HashMap<ResourceLocation,NativeImage>();
            var entries=new HashMap<String,Binding>();
            try {
                var files=manager.listResources("npc_emission",id->id.getNamespace().equals(Destiny2Mod.MODID)
                    && id.getPath().endsWith(".json"));
                for(var file:files.entrySet()) {
                    var name=file.getKey().getPath();
                    var key=name.substring("npc_emission/".length(),name.length()-5);
                    JsonObject root;
                    try(var reader=file.getValue().openAsReader()) {root=JsonParser.parseReader(reader).getAsJsonObject();}
                    ResourceLocation source=ResourceLocation.parse(root.get("mask").getAsString());
                    var target=source.withPath("dynamic/npc_emission/"+source.getPath());
                    var tint=root.getAsJsonArray("tint");
                    int rgb=channel(tint,0)<<16 | channel(tint,1)<<8 | channel(tint,2);
                    var strips=new HashMap<String,FixedMesh>();
                    for(var bone:root.getAsJsonObject("bones").entrySet()) {
                        var rows=bone.getValue().getAsJsonArray();
                        var data=new float[20*rows.size()];
                        var colors=new int[4*rows.size()];
                        for(int i=0;i<rows.size();i++){
                            int color=parse(rows.get(i),rgb,data,20*i);
                            java.util.Arrays.fill(colors,4*i,4*i+4,color);
                        }
                        strips.put(bone.getKey(),FixedMesh.strips(data,colors));
                    }
                    if(!masks.containsKey(target)) {
                        var model=ModelBlocks.builtIn(manager,source);
                        var image=model==null?NativeImage.read(manager.open(source)):model.redMask(manager);
                        masks.put(target,image);
                        // t0.r is the scalar from the sRGB texture. Convert to linear coverage once.
                        for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth();x++) {
                            double a=(image.getPixelRGBA(x,y)&255)/255.;
                            int intensity=(int)Math.round(255*(a<=.04045?a/12.92:Math.pow((a+.055)/1.055,2.4)));
                            image.setPixelRGBA(x,y,0xff000000|intensity*0x010101);
                        }
                    }
                    entries.put(key,new Binding(target,Map.copyOf(strips)));
                }
                return new Prepared(Map.copyOf(entries),masks);
            } catch(IOException ex) {
                masks.values().forEach(NativeImage::close);
                throw new UncheckedIOException(ex);
            } catch(RuntimeException|Error ex) {
                masks.values().forEach(NativeImage::close);
                throw ex;
            }
        }
        @Override protected void apply(Prepared data,ResourceManager manager,ProfilerFiller profiler) {
            var textures=Minecraft.getInstance().getTextureManager();
            var next=new HashMap<String,Material>();
            var keep=new HashSet<ResourceLocation>();
            var old=owned;
            String prefix=alternate?"npc_a/":"npc_b/";
            try {
                for(var id:new HashSet<>(data.masks.keySet())) {
                    DynamicTexture tex=new DynamicTexture(data.masks.get(id));
                    data.masks.remove(id);
                    var key=id.withPrefix(prefix);
                    try {textures.register(key,tex);keep.add(key);} catch(RuntimeException|Error ex) {tex.close();throw ex;}
                }
                data.entries.forEach((key,b)->next.put(key,new Material(ArmorEmissionRenderType.get(b.image.withPrefix(prefix)),b.strips)));
                var ready=Map.copyOf(next);
                owned=Set.copyOf(keep);
                current=ready;
                alternate=!alternate;
            } catch(Throwable error) {
                keep.forEach(textures::release);
                throw error;
            } finally {data.masks.values().forEach(NativeImage::close);}
            old.forEach(textures::release);
        }
    }

    // One transient pose per emitting bone, reused for each sequential entity render.
    private static final class Pose {
        final Matrix4f matrix=new Matrix4f();
        FixedMesh strips;
    }
    private final ArrayList<Pose> poses=new ArrayList<>();
    private int count;
    private Material active;
    NpcEmissionLayer(GeoRenderer<SanctuaryNpcEntity> renderer) {
        super(renderer);
    }
    @Override public void preRender(PoseStack stack,SanctuaryNpcEntity npc,BakedGeoModel model,
            RenderType type,MultiBufferSource buffers,VertexConsumer buffer,float tick,int light,int overlay) {
        count=0;
        active=!npc.isInvisible()?current.get(npc.characterId()):null;
    }
    @Override public void renderForBone(PoseStack stack,SanctuaryNpcEntity npc,GeoBone bone,
            RenderType type,MultiBufferSource buffers,VertexConsumer buffer,float tick,int light,int overlay) {
        if(active==null||bone.isHidden())return;
        var strips=active.strips.get(bone.getName());
        if(strips==null)return;
        for(var parent=bone.getParent();parent!=null;parent=parent.getParent())
            if(parent.isHidden()||parent.isHidingChildren())return;
        if(poses.size()==count)poses.add(new Pose());
        var pose=poses.get(count++);
        pose.matrix.set(stack.last().pose());
        pose.strips=strips;
    }
    @Override public void render(PoseStack stack,SanctuaryNpcEntity npc,BakedGeoModel model,
            RenderType type,MultiBufferSource buffers,VertexConsumer buffer,float tick,int light,int overlay) {
        if(count==0){active=null;return;}
        // Draw once after opaque depth has been written, including all occluding armor.
        var out=buffers.getBuffer(active.type);
        for(int i=0;i<count;i++) {
            var pose=poses.get(i);
            try(var mesh=pose.strips.strips(pose.matrix)){
                mesh.emit(out,-1,OverlayTexture.NO_OVERLAY,LightTexture.FULL_BRIGHT);
            }
            pose.strips=null;
        }
        count=0;
        active=null;
    }
}
