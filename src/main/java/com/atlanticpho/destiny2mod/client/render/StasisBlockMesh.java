package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.*;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.*;
import java.util.*;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;

/** Flight meshes use the diffuse transfer. Crystal surface meshes use a
 * resource-generation vertex buffer and per-instance growth and health. */
public final class StasisBlockMesh extends SimplePreparableReloadListener<List<StasisBlockMesh.Prepared>> {
    private static ResourceLocation file(String path){
        return ResourceLocation.fromNamespaceAndPath("destiny2mod","native_skills/stasis/"+path);
    }
    static final ResourceLocation MATERIAL=file("block_small_diffuse");
    record Prepared(ResourceLocation material,List<Long> owners,float[] vertices,int[] corners,NativeImage pixels,Upload surface){}
    private record Upload(ByteBufferBuilder memory,MeshData data) implements AutoCloseable{
        @Override public void close(){try{data.close();}finally{memory.close();}}
    }
    private static Prepared crystal(ResourceLocation material,List<Long> owners,float[] v,int[] indices){
        var format=DefaultVertexFormat.NEW_ENTITY;
        var memory=new ByteBufferBuilder(indices.length/4*3*format.getVertexSize());
        try{
            var buffer=new BufferBuilder(memory,VertexFormat.Mode.TRIANGLES,format);
            for(int i=0;i<indices.length;i+=4)for(int j=0;j<3;j++){
                int n=indices[i+j];
                buffer.addVertex(v[n],v[n+1],v[n+2]).setColor(-1)
                    .setUv(v[n+6],v[n+7]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0)
                    .setNormal(v[n+3],v[n+4],v[n+5]);
            }
            return new Prepared(material,owners,null,null,null,new Upload(memory,buffer.buildOrThrow()));
        }catch(Throwable error){memory.close();throw error;}
    }
    private record Surface(String mask,int[] ramp,ResourceLocation location){}
    private record Mesh(ResourceLocation material,RenderType type,float[] vertices,int[] corners,VertexBuffer surface){}
    private static boolean alternate;
    private static Map<Long,Mesh> meshes=Map.of();
    private static final long BLOCK=0,WALL=-1;
    private static float sat(float x){return Math.clamp(x,0,1);}
    private static int channel(float value){
        double linear=sat(value);
        return (int)Math.round(255*(linear<=.0031308?12.92*linear:1.055*Math.pow(linear,1/2.4)-.055));
    }
    @Override protected List<Prepared> prepare(ResourceManager manager,ProfilerFiller profiler){
        var result=new ArrayList<Prepared>();
        var shared=new HashMap<String,Surface>();
        try(var reader=manager.openAsReader(file("meshes.json"))){
            for(var value:JsonParser.parseReader(reader).getAsJsonArray()){
                var row=value.getAsJsonObject();
                var owners=new ArrayList<Long>();
                for(var entry:row.getAsJsonArray("owners"))owners.add(entry.getAsJsonObject().get("inventory").getAsLong());
                if(row.has("break_model")&&row.get("break_model").getAsBoolean())owners.add(Long.parseLong(row.get("entity").getAsString(),16));
                if(owners.isEmpty()&&row.get("asset").getAsString().equals("block_small"))owners.add(BLOCK);
                if(owners.isEmpty()&&row.get("asset").getAsString().equals("glacier_wall"))owners.add(WALL);
                result.add(load(manager,row.get("asset").getAsString(),row.get("mask").getAsString(),
                    Integer.parseUnsignedInt(row.get("entity").getAsString(),16),List.copyOf(owners),shared,
                    row.has("material_source")?row.get("material_source").getAsString():null));
            }
            return result;
        }catch(Exception error){
            result.forEach(p->{if(p.pixels()!=null)p.pixels().close();if(p.surface()!=null)p.surface().close();});
            throw new IllegalStateException("Stasis mesh preparation failed",error);
        }
    }
    private static Prepared load(ResourceManager manager,String name,String texture,int tag,List<Long> owners,
                                 Map<String,Surface> shared,String reuse)throws IOException{
        try(var input=new DataInputStream(new BufferedInputStream(manager.open(file(name+".bin"))))){
            if(input.readInt()!=tag)throw new IOException("Incorrect Stasis entity");
            int count=input.readInt(),triangles=input.readInt();
            if(count<=0||count>65536||triangles<=0||triangles>131072)throw new IOException("Invalid block dimensions");
            var v=new float[8*count];var indices=new int[triangles*4];
            for(int i=0;i<v.length;i++)v[i]=input.readFloat();
            for(int i=0;i<indices.length;i+=4){
                for(int n=0;n<3;n++){
                    int index=input.readUnsignedShort();
                    if(index>=count)throw new IOException("Block index exceeds vertex count");
                    indices[i+n]=8*index;
                }
                indices[i+3]=indices[i+2]; // MC entity layer consumes quads.
            }
            float[][] cb=new float[14][4];
            for(int row=7;row<=13;row++)for(int i=0;i<4;i++){
                cb[row][i]=input.readFloat();
            }
            int[] ramp=new int[256];
            for(int i=0;i<256;i++){
                // Static coverage 1.0, t0 only. Constants are packed in source order.
                float mask=sat((i/255f)*cb[7][0]+cb[8][0])*sat(cb[9][0]+cb[9][1]);
                float amount=sat(mask*cb[10][0]+cb[10][1]);
                int abgr=0xff000000;
                for(int k=0;k<3;k++)abgr|=channel(cb[11][k]+cb[12][k]*amount+cb[13][k])<<(8*k);
                ramp[i]=abgr;
            }
            if(reuse!=null){
                var surface=shared.get(reuse);
                if(surface==null||!surface.mask().equals(texture)||!Arrays.equals(surface.ramp(),ramp))
                    throw new IOException("Incompatible shared Stasis surface "+reuse);
                return surface.location().equals(MATERIAL)?crystal(MATERIAL,owners,v,indices):new Prepared(surface.location(),owners,v,indices,null,null);
            }
            boolean crystalOwner=owners.contains(BLOCK)||owners.contains(WALL)||owners.contains(2021620139L)||owners.contains(Integer.toUnsignedLong(tag));
            var location=crystalOwner?MATERIAL:file(name+"_diffuse");
            shared.put(name,new Surface(texture,ramp,location));
            if(crystalOwner)return crystal(MATERIAL,owners,v,indices);
            try(var data=manager.open(file(texture+".png"));var mask=NativeImage.read(data)){
                var out=new NativeImage(mask.getWidth(),mask.getHeight(),false);
                try{
                    for(int y=0;y<out.getHeight();y++)for(int x=0;x<out.getWidth();x++)
                        out.setPixelRGBA(x,y,ramp[mask.getPixelRGBA(x,y)&255]);
                    return new Prepared(location,owners,v,indices,out,null);
                }catch(Throwable error){out.close();throw error;}
            }
        }
    }
    @Override protected void apply(List<Prepared> prepared,ResourceManager manager,ProfilerFiller profiler){
        var textures=Minecraft.getInstance().getTextureManager();
        var next=new HashMap<Long,Mesh>();
        var old=meshes;
        String prefix=alternate?"flight_a/":"flight_b/";
        var active=new HashSet<ResourceLocation>();
        var uploaded=new ArrayList<VertexBuffer>();
        try{
            for(var data:prepared)if(data.surface()!=null){
                var gpu=ResidentMeshBuffers.upload(data.surface().data());
                uploaded.add(gpu);
                var mesh=new Mesh(data.material(),null,null,null,gpu);
                for(long owner:data.owners())next.put(owner,mesh);
            }
            for(var data:prepared)if(data.surface()==null){
                var key=data.material().withPrefix(prefix);
                if(data.pixels()!=null){
                    var tex=new DynamicTexture(data.pixels());
                    try{textures.register(key,tex);}catch(Throwable error){tex.close();throw error;}
                    active.add(key);
                }
                var mesh=new Mesh(key,RenderType.entityCutoutNoCull(key),data.vertices(),data.corners(),null);
                for(long owner:data.owners())next.put(owner,mesh);
            }
            meshes=Map.copyOf(next);
        }catch(Throwable error){
            active.forEach(textures::release);
            uploaded.forEach(VertexBuffer::close);
            prepared.forEach(p->{if(p.pixels()!=null)p.pixels().close();});
            throw error;
        }finally{prepared.forEach(p->{if(p.surface()!=null)p.surface().close();});}
        alternate=!alternate;
        old.values().stream().map(Mesh::surface).filter(Objects::nonNull).distinct().forEach(VertexBuffer::close);
        old.values().stream().filter(m->m.surface()==null).map(Mesh::material).distinct().forEach(textures::release);
    }
    static void flush(long inventory,MultiBufferSource.BufferSource buffers){
        var mesh=meshes.get(inventory);
        if(mesh!=null&&mesh.type()!=null)buffers.endBatch(mesh.type());
    }
    static boolean flight(long inventory,PoseStack poses,MultiBufferSource buffers,int light){
        var mesh=inventory==BLOCK?null:meshes.get(inventory);
        if(mesh==null||mesh.surface()!=null)return false;
        drawMesh(mesh,poses,buffers,light);
        return true;
    }
    static void draw(org.joml.Matrix4f view,org.joml.Matrix4f projection,com.atlanticpho.destiny2mod.entity.StasisCrystalEntity block,float partial){
        var mesh=meshes.get(block.wall()?WALL:block.quake()?2021620139L:BLOCK);
        float growth=block.growth(partial);
        if(mesh==null||mesh.surface()==null||growth<=0)return;
        var shader=RenderSystem.getShader();
        float life=Math.clamp((block.lifetime()-block.age()-partial)/60f,0f,1f);
        shader.safeGetUniform("CrystalNoise").set(6);
        shader.safeGetUniform("CrystalState").set(growth,life,block.damaged(),block.top());
        mesh.surface().bind();
        mesh.surface().drawWithShader(view,projection,shader);
    }
    static void drawShard(long id,org.joml.Matrix4f view,org.joml.Matrix4f projection){
        var mesh=meshes.get(id);
        if(mesh==null||mesh.surface()==null)return;
        var shader=RenderSystem.getShader();
        shader.safeGetUniform("CrystalNoise").set(6);
        shader.safeGetUniform("CrystalState").set(1f,1f,0f,-1f);
        mesh.surface().bind();
        mesh.surface().drawWithShader(view,projection,shader);
    }
    private static void drawMesh(Mesh mesh,PoseStack poses,MultiBufferSource buffers,int light){
        var pose=poses.last();var buffer=buffers.getBuffer(mesh.type());
        var v=mesh.vertices();
        for(int n:mesh.corners()){
            buffer.addVertex(pose,v[n],v[n+1],v[n+2]).setColor(-1).setUv(v[n+6],v[n+7])
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,v[n+3],v[n+4],v[n+5]);
        }
    }
}
