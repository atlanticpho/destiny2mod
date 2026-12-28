package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockPart;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** One resource, one vertex order and one resident output per format.
 * A sample owns the mutable pose until all immediate passes have submitted.
 * Deferred GPU passes and optical consumers receive independent snapshots. */
public final class DynamicMesh implements AutoCloseable {
    public record Bounds(float minX,float minY,float minZ,float sizeX,float sizeY,float sizeZ){}
    private final float[] rest;
    private final int[] indices;
    private final Bounds bounds;
    private final FixedMesh mesh;
    private final SourceMeshSkinning skin;
    private final Sample primary;
    private ResidentEntityMesh resident;
    private CompletableFuture<SourceSkinGpu> staging;
    private SourceSkinGpu engine;

    public DynamicMesh(float[] rest,int[] indices,Bounds bounds,SourceMeshSkinning.Definition definition){
        this.rest=rest;this.indices=indices;this.bounds=bounds;
        mesh=FixedMesh.pixelTriangles(rest,indices);
        skin=definition==null?null:new SourceMeshSkinning(definition);
        primary=new Sample(skin);
    }
    public void bind(String host,Function<String,BedrockPart> lookup){if(skin!=null)skin.bind(host,lookup);}
    public boolean weighted(){return skin!=null;}
    public ResidentEntityMesh resident(){
        if(resident==null)resident=new ResidentEntityMesh(rest,indices);
        return resident;
    }
    private CompletableFuture<SourceSkinGpu> stageSkin(){
        if(staging==null)staging=CompletableFuture.supplyAsync(()->skin.createGpu(rest,indices),Util.backgroundExecutor());
        return staging;
    }
    public CompletableFuture<Runnable> stage(CompletableFuture<?> material){
        if(!SourceMeshDrawAttributes.Stream.supported()||indices.length==0)return material.thenApply(done->()->{});
        var format=SourceMeshDrawAttributes.effectiveFormat();
        boolean invert=Destiny2Mod.INVERT_MESH_V;
        var cache=resident();
        var geometry=CompletableFuture.allOf(cache.stage(format,invert),material);
        if(!weighted()||!SourceSkinGpu.supported())return geometry.thenApply(done->()->{
            if(resident==cache)cache.prepare(format,invert);
        });
        return geometry.thenCombine(stageSkin(),(done,gpu)->()->{
            if(resident!=cache)return;
            var output=cache.prepare(format,invert);
            gpu.prepareOutput(output.vertices(),skin.paletteFloats());
            cache.attachSkin(gpu,skin.paletteFloats());
            engine=gpu;
        });
    }
    public void emitLocal(VertexConsumer out,int light,int overlay,float r,float g,float b,float alpha){
        try(var frame=mesh.pixels(null,rest)){
            frame.emitPixels(out,light,overlay,r,g,b,alpha,Destiny2Mod.DEBUG_MESH_MODE,Destiny2Mod.INVERT_MESH_V,true,bounds);
        }
    }
    public Sample sample(PoseStack.Pose pose,float[] geometry){
        if(weighted()&&geometry!=rest)throw new IllegalStateException("Mechanical prefix on weighted geometry");
        var value=primary.pose==null?primary:new Sample(skin==null?null:skin.nested());
        value.pose=pose;
        value.geometry=geometry;
        return value;
    }
    public final class Sample implements AutoCloseable {
        private final SourceMeshSkinning rig;
        private SourceMeshSkinning.Rig palette;
        private SourceSkinGpu.Draw deferred;
        private FixedMesh.Frame frame;
        private float[] geometry,deformed;
        private PoseStack.Pose pose;
        private Sample(SourceMeshSkinning rig){this.rig=rig;}
        private SourceMeshSkinning.Rig palette(){
            if(palette==null)palette=rig.palette();
            return palette;
        }
        private float[] surface(){
            if(rig!=null&&geometry==rest){
                if(deformed==null)deformed=new float[rest.length];
                rig.deform(palette(),rest,deformed);
                geometry=deformed;
            }
            return geometry;
        }
        public float[] snapshot(){return rig==null?geometry:surface().clone();}
        public void emit(VertexConsumer out,int light,int overlay,float r,float g,float b,float alpha){
            if(frame==null)frame=mesh.pixels(pose,surface());
            frame.emitPixels(out,light,overlay,r,g,b,alpha,Destiny2Mod.DEBUG_MESH_MODE,Destiny2Mod.INVERT_MESH_V,false,bounds);
        }
        public boolean queue(RenderType type,int light,int overlay,float r,float g,float b,float alpha,boolean emission){
            if(emission&&rig!=null&&SourceSwordMeshRender.worldGun())return false;
            if(type==null||!SourceSwordMeshRender.localVerticesSupported(type,emission))return false;
            if(rig==null)return resident().queue(type,pose.pose(),pose.normal(),light,overlay,r,g,b,alpha,emission);
            if(!SourceSkinGpu.supported()||indices.length==0)return false;
            if(engine==null)return false;
            if(deferred==null){
                if(!pose.pose().isFinite()||!pose.normal().isFinite())return false;
                var data=rig.capture(palette());
                for(float x:data)if(!Float.isFinite(x))return false;
                deferred=engine.new Draw(data,pose.pose(),pose.normal(),Destiny2Mod.INVERT_MESH_V);

            }
            // The compute pass already includes the host pose.
            return resident().queue(type,IDENTITY,NORMAL,light,overlay,r,g,b,alpha,emission,deferred);
        }
        @Override public void close(){
            if(frame!=null)frame.close();
            frame=null;palette=null;deferred=null;geometry=null;pose=null;
        }
    }
    private static final Matrix4f IDENTITY=new Matrix4f();
    private static final Matrix3f NORMAL=new Matrix3f();
    @Override public void close(){
        if(resident!=null)resident.close();
        if(engine!=null)engine.close();
        resident=null;engine=null;staging=null;
    }
}
