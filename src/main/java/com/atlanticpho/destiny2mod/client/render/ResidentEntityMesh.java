package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.mojang.blaze3d.vertex.*;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;
import org.joml.Matrix3f;

/** Resource-owned local geometry. Light, overlay, colour and Iris entity inputs
 * belong to the queued draw, never to a second copy of these vertex bytes. */
@net.neoforged.fml.common.EventBusSubscriber(modid=Destiny2Mod.MODID,value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class ResidentEntityMesh implements AutoCloseable {
    private static final java.util.Set<ResidentEntityMesh> LIVE=java.util.Collections.newSetFromMap(new IdentityHashMap<>());
    private final float[] vertices;
    private final int[] indices;
    // Format identity belongs to the current resource generation; each UV direction
    // has at most one buffer. Weighted outputs remain private to this mesh cache.
    // Lookup for world batch segments. The existing GL buffer is the handle,
    // and remains alive for exactly the lifetime of its prepared resource.
    private static final it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<Prepared> byBuffer=
        new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>();
    static Prepared recorded(int id){return byBuffer.get(id);}
    public record Prepared(VertexBuffer vertices,SourceMeshDrawAttributes.Stream attributes) implements AutoCloseable {
        int handle(){return ((com.atlanticpho.destiny2mod.mixin.client.VertexBufferAccessor)vertices).destiny2mod$vertexBufferId();}
        @Override public void close(){byBuffer.remove(handle());attributes.close();vertices.close();}
    }
    private final Map<VertexFormat,Prepared[]> buffers=new IdentityHashMap<>();
    private record Variant(VertexFormat format, boolean invertV) {
        @Override public boolean equals(Object other){
            return other instanceof Variant v&&format==v.format&&invertV==v.invertV;
        }
        @Override public int hashCode(){return System.identityHashCode(format)*31+(invertV?1:0);}
    }
    private record Packed(ByteBufferBuilder memory, MeshData data) implements AutoCloseable {
        public void close(){try{data.close();}finally{memory.close();}}
    }
    private final Map<Variant,CompletableFuture<Packed>> packing=new java.util.HashMap<>();
    private final boolean indexedBlocks;
    /** Bedrock positions in pixels, with material-selected UV orientation. */
    public ResidentEntityMesh(float[] vertices,int[] indices){this(vertices,indices,false);}
    private ResidentEntityMesh(float[] vertices,int[] indices,boolean indexedBlocks){
        this.vertices=vertices;this.indices=indices;this.indexedBlocks=indexedBlocks;
    }
    public static ResidentEntityMesh trianglesInBlocks(float[] vertices,int[] indices){
        return new ResidentEntityMesh(vertices,indices,true);
    }
    public Prepared requestFixed(){
        return request(DefaultVertexFormat.NEW_ENTITY,false);
    }

    public boolean queue(RenderType type,Matrix4f pose,int light,int overlay,float red,float green,float blue,float alpha,boolean emission){
        return queue(type,pose,new Matrix3f(pose).invert().transpose(),light,overlay,red,green,blue,alpha,emission);
    }
    public boolean queue(RenderType type,Matrix4f pose,Matrix3f normal,int light,int overlay,float red,float green,float blue,float alpha,boolean emission){
        return queue(type,pose,normal,light,overlay,red,green,blue,alpha,emission,null);
    }
    public boolean queue(RenderType type,Matrix4f pose,Matrix3f normal,int light,int overlay,float red,float green,float blue,float alpha,boolean emission,
                  SourceSwordMeshRender.VertexPreparation preparation){
        if(type==null||!SourceSwordMeshRender.active()||!SourceSwordMeshRender.localVerticesSupported(type,emission))return false;
        if(!SourceSwordMeshRender.localPoseSupported(pose)||!residentDebug(Destiny2Mod.DEBUG_MESH_MODE)||!SourceMeshDrawAttributes.Stream.supported())return false;
        boolean iris=com.atlanticpho.destiny2mod.client.render.MeshShaders.isIrisShaderPackInUse();
        var entity=iris?com.atlanticpho.destiny2mod.client.render.IrisEntityVertexContext.capture():null;
        if(iris&&entity==null)return false;
        var format=SourceMeshDrawAttributes.effectiveFormat();
        var prepared=request(format,Destiny2Mod.INVERT_MESH_V);
        if(prepared==null)return false;
        if(preparation!=null&&!preparation.compatible(prepared.vertices))return false;
        var attributes=SourceMeshDrawAttributes.Values.of(light,overlay,red,green,blue,alpha,entity);
        if(emission&&SourceSwordMeshRender.worldGun()){
            // A weighted output can be overwritten by a later holder before Iris flushes.
            return preparation==null&&skin==null&&iris==(format!=DefaultVertexFormat.NEW_ENTITY)
                &&SourceSwordMeshRender.worldEmission(type,prepared,pose,attributes);
        }
        SourceSwordMeshRender.enqueue(prepared.vertices,type,pose,normal,emission,preparation,this,prepared.attributes,attributes);return true;
    }
    // Debug 1/2 use the existing streaming emitter's per-vertex RGB and alpha.
    // Replacing that vec4 array by a constant would lose its diagnostic colours.
    public static boolean residentDebug(int debug){return debug==0;}

    // A miss may schedule packing, never wait or create a static GL object in draw.
    // The same future is consumed by explicit weapon preparation or this frame lane.
    private record Request(ResidentEntityMesh owner,Variant variant) {}
    private static final java.util.Set<Request> pending=new java.util.LinkedHashSet<>();
    /** Weighted models own their output storage and palette lifetime. */
    public interface SkinOutput { void prepareOutput(VertexBuffer output,int floats); }
    private SkinOutput skin;
    private int paletteFloats;
    public void attachSkin(SkinOutput engine,int floats){skin=engine;paletteFloats=floats;}
    public Prepared request(VertexFormat format,boolean invertV){
        var variants=buffers.get(format);
        var value=variants==null?null:variants[invertV?1:0];
        if(value!=null){SourceSwordMeshRender.cacheHits++;return value;}
        stage(format,invertV);
        pending.add(new Request(this,new Variant(format,invertV)));
        return null;
    }

    @net.neoforged.bus.api.SubscribeEvent
    public static void frame(net.neoforged.neoforge.client.event.RenderFrameEvent.Pre event){
        if(!pending.isEmpty())RenderUploads.offer(RenderUploads.Lane.MESH,ResidentEntityMesh::advance);
    }

    static void advance(FrameUploadBudget budget){
        UploadState guard=null;
        try{
            var it=pending.iterator();
            while(it.hasNext()){
                var request=it.next();
                var owner=request.owner;
                var key=request.variant;
                var job=owner.packing.get(key);
                if(job==null)it.remove(); // Already admitted by the material owner.
                else if(job.isDone()){
                    it.remove();
                    if(guard==null)guard=new UploadState();
                    var output=owner.prepare(key.format,key.invertV);
                    if(owner.skin!=null)owner.skin.prepareOutput(output.vertices,owner.paletteFloats);
                }
                if(!budget.more())break;
            }
        }finally{if(guard!=null)guard.close();}
    }

    public CompletableFuture<?> stage(VertexFormat format,boolean invertV){
        var existing=buffers.get(format);
        if(existing!=null&&existing[invertV?1:0]!=null)return CompletableFuture.completedFuture(null);
        LIVE.add(this);
        return packing.computeIfAbsent(new Variant(format,invertV),key->
            CompletableFuture.supplyAsync(()->pack(format,invertV),Util.backgroundExecutor()));
    }
    public Prepared prepare(VertexFormat format,boolean invertV){
        var variants=buffers.computeIfAbsent(format,ignored->new Prepared[2]);
        int variant=invertV?1:0;
        if(variants[variant]!=null){SourceSwordMeshRender.cacheHits++;return variants[variant];}
        stage(format,invertV);
        try(var packed=packing.remove(new Variant(format,invertV)).join()){
            return ResidentMeshBuffers.upload(packed.data,buffer->{
                var attributes=new SourceMeshDrawAttributes.Stream(buffer.getFormat());
                SourceSwordMeshRender.uploadedMeshes++;SourceSwordMeshRender.uploadedVertices+=indexedBlocks?vertices.length/8:indices.length;
                Prepared prepared=new Prepared(buffer,attributes);
                if(!indexedBlocks)byBuffer.put(prepared.handle(),prepared);
                return variants[variant]=prepared;
            });
        }
    }
    private Packed pack(VertexFormat expectedFormat,boolean invertV){
        if(indexedBlocks){
            int bytes=Math.multiplyExact(vertices.length/8,expectedFormat.getVertexSize());
            var memory=new ByteBufferBuilder(Math.addExact(bytes,Math.multiplyExact(indices.length,4)));
            try(var temporary=new ByteBufferBuilder(bytes)){
                var builder=com.atlanticpho.destiny2mod.client.render.MeshShaders.entityBuilder(temporary,expectedFormat);
                for(int k=0;k<vertices.length;k+=8){
                    builder.addVertex(vertices[k],vertices[k+1],vertices[k+2],-1,vertices[k+3],invertV?1-vertices[k+4]:vertices[k+4],
                        0,0,vertices[k+5],vertices[k+6],vertices[k+7]);
                }
                try(var data=builder.buildOrThrow()){
                    if(data.drawState().format()!=expectedFormat)throw new IllegalStateException("Fixed entity format changed");
                    return new Packed(memory,ResidentMeshBuffers.indexedTriangles(memory,data,indices));
                }
            }catch(RuntimeException|Error error){memory.close();throw error;}
        }
        var memory=new ByteBufferBuilder(Math.max(256,Math.multiplyExact(indices.length,expectedFormat.getVertexSize())));
        try{
            var builder=com.atlanticpho.destiny2mod.client.render.MeshShaders.entityBuilder(memory,expectedFormat);
            for(int index:indices){
                int k=index*8;
                builder.addVertex(vertices[k]/16f,vertices[k+1]/16f,vertices[k+2]/16f).setColor(1f,1f,1f,1f)
                    .setUv(vertices[k+3],invertV?1-vertices[k+4]:vertices[k+4]).setOverlay(0).setLight(0)
                    .setNormal(vertices[k+5],vertices[k+6],vertices[k+7]);
            }
            var data=builder.buildOrThrow();
            if(data.drawState().format()!=expectedFormat){
                data.close();throw new IllegalStateException("Prepared entity vertex format differs from requested format");
            }
            return new Packed(memory,data);
        }catch(RuntimeException|Error error){memory.close();throw error;}
    }
    public static void clearAll(){
        pending.clear();
        for(var cache:java.util.List.copyOf(LIVE))cache.close();
        LIVE.clear();
    }

    @Override public void close(){
        pending.removeIf(request->request.owner==this);
        skin=null;
        for(var job:packing.values())job.thenAccept(Packed::close);
        packing.clear();
        for(var variants:buffers.values())for(var buffer:variants)if(buffer!=null)buffer.close();
        buffers.clear();
        LIVE.remove(this);
    }
}
