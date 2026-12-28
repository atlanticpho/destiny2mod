package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.google.gson.Gson;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.io.*;
import java.nio.*;
import java.util.*;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

/** Each selected work follows its real primary projectile. The MC projectile supplies
 * the anchor and clock. This is a bounded material port, not a sequence interpreter. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class NativeVoidMesh {
    private record Route(long inventory, String particle, float start) {}
    private enum Kind {
        MESH(960,3), SPRITE(2,3), RING(2000,1), VORTEX(2,2), HALO(2,1);
        final int triangles,textureCount;
        Kind(int triangles,int textureCount){this.triangles=triangles;this.textureCount=textureCount;}
    }
    private record Layer(String program, String material, String vertices, String curves,
                         List<String> textures, float lifetime, Kind kind, float[] tint, float[] slope) {}
    private record Index(int schema, List<Route> routes, Map<String,Layer> layers) {}
    private record Mesh(String path,int triangles) {}
    private record Stream(Route route, Layer layer, float[] samples,Mesh mesh) {}
    public record Draw(long inventory, String particle, String program, String material, float age) {}
    private static ShaderInstance meshShader,spriteShader,ringShader,vortexShader,haloShader;
    private static Resident resident;
    private static final String[] MAPS={"Surface","Ramp","Warp"};
    private static final String[] ROWS={"SurfaceUV","WarpUV","Params","EmissionScale"};
    private static ResourceLocation file(String path){
        return ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"native_skills/void_mesh/"+path);
    }

    @SubscribeEvent public static void shaders(RegisterShadersEvent event)throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
            ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"native_void_mesh"),DefaultVertexFormat.NEW_ENTITY),
            value->meshShader=value);
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
            ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"native_void_sprite"),DefaultVertexFormat.NEW_ENTITY),
            value->spriteShader=value);
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
            ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"native_void_ring"),DefaultVertexFormat.NEW_ENTITY),
            value->ringShader=value);
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
            ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"native_void_vortex"),DefaultVertexFormat.NEW_ENTITY),
            value->vortexShader=value);
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
            ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"native_void_halo"),DefaultVertexFormat.NEW_ENTITY),
            value->haloShader=value);
    }

    private static final class Prepared implements AutoCloseable {
        final Map<String,NativeImage> images=new HashMap<>();
        final Map<Mesh,float[]> meshes=new HashMap<>();
        final Map<Long,List<Stream>> routes=new HashMap<>();
        @Override public void close(){images.values().forEach(NativeImage::close);}
    }
    private static final class Resident implements AutoCloseable {
        final Map<String,DynamicTexture> textures=new HashMap<>();
        final Map<Mesh,VertexBuffer> meshes=new HashMap<>();
        final Map<Long,List<Stream>> routes;
        Resident(Prepared data){
            routes=Map.copyOf(data.routes);
            try {
                for(var it=data.images.entrySet().iterator();it.hasNext();){
                    var e=it.next();
                    var texture=new DynamicTexture(e.getValue());
                    textures.put(e.getKey(),texture);
                    it.remove(); // DynamicTexture owns the NativeImage from here.
                    texture.setFilter(true,false);
                }
                data.meshes.forEach((key,vertices)->{
                    try(var bytes=new ByteBufferBuilder(vertices.length/8*DefaultVertexFormat.NEW_ENTITY.getVertexSize())){
                        var out=new BufferBuilder(bytes,VertexFormat.Mode.TRIANGLES,DefaultVertexFormat.NEW_ENTITY);
                        for(int i=0;i<vertices.length;i+=8){
                            out.addVertex(vertices[i+1],-vertices[i+2],-vertices[i]).setColor(-1)
                               .setUv(vertices[i+3],vertices[i+4]).setOverlay(0).setLight(0)
                               .setNormal(vertices[i+6],-vertices[i+7],-vertices[i+5]);
                        }
                        meshes.put(key,ResidentMeshBuffers.upload(out.buildOrThrow()));
                    }
                });
            }catch(Throwable t){close();throw t;}
        }
        @Override public void close(){
            textures.values().forEach(DynamicTexture::close);
            meshes.values().forEach(VertexBuffer::close);
        }
    }
    private static float[] floats(ResourceManager manager,String name,int count,ByteBuffer scratch)throws IOException {
        float[] values=new float[count];
        var floats=scratch.asFloatBuffer();
        try(var input=new DataInputStream(manager.open(file(name)))){
            for(int offset=0;offset<count;){
                int n=Math.min(count-offset,scratch.capacity()/Float.BYTES);
                input.readFully(scratch.array(),0,n*Float.BYTES);
                floats.get(0,values,offset,n);
                offset+=n;
            }
        }
        return values;
    }

    @SubscribeEvent public static void reload(RegisterClientReloadListenersEvent event){
        event.registerReloadListener(new SimplePreparableReloadListener<Prepared>(){
            @Override protected Prepared prepare(ResourceManager manager,ProfilerFiller profiler){
                var data=new Prepared();
                try(var reader=manager.openAsReader(file("index.json"))){
                    var index=new Gson().fromJson(reader,Index.class);
                    var scratch=ByteBuffer.allocate(16384).order(ByteOrder.LITTLE_ENDIAN);
                    var samples=new HashMap<String,float[]>();
                    for(var r:index.routes){
                        var l=index.layers.get(r.particle);
                        if(!samples.containsKey(l.curves)){
                            var table=floats(manager,l.curves,257*16,scratch);
                            for(int i=15;i<table.length;i+=16)table[i]=NativeSkillMetric.blocks(table[i]);
                            samples.put(l.curves,table);
                        }
                        var mesh=new Mesh(l.vertices,l.kind.triangles);
                if(!data.meshes.containsKey(mesh))
                            data.meshes.put(mesh,floats(manager,l.vertices,l.kind.triangles*3*8,scratch));
                        for(var tex:l.textures)if(!data.images.containsKey(tex))
                            try(var input=manager.open(file(tex))){data.images.put(tex,NativeImage.read(input));}
                        data.routes.computeIfAbsent(r.inventory,k->new ArrayList<>()).add(new Stream(r,l,samples.get(l.curves),mesh));
                    }
                    data.routes.replaceAll((hash,streams)->List.copyOf(streams));
                    return data;
                }catch(Exception ex){data.close();throw new IllegalStateException("Invalid exported Void mesh data",ex);}
            }
            @Override protected void apply(Prepared data,ResourceManager manager,ProfilerFiller profiler){
                var old=resident;
                try(data){resident=new Resident(data);}
                if(old!=null)old.close();
            }
        });
    }

    private static float mix(float[] a,int i,float t){return a[i]+(a[i+16]-a[i])*t;}
    static boolean usesDepth(long inventory){
        var assets=resident;
        return assets!=null&&assets.routes.containsKey(inventory);
    }
    static void render(GuardianSkillProjectileEntity entity,float partial,PoseStack pose){
        var assets=resident;
        if(assets==null||entity.isDerivedProjectile()||entity.isResting())return;
        var streams=assets.routes.get(entity.inventoryHash());
        if(streams==null||entity.birthGameTime()<0)return;
        float elapsed=(entity.level().getGameTime()-entity.birthGameTime()+partial)/20f;
        for(int i=0;i<streams.size();i++){
            var stream=streams.get(i);
            renderRecord(assets,stream,elapsed-stream.route.start,pose);
        }
    }
    private static void renderRecord(Resident assets,Stream stream,float seconds,PoseStack pose){
        var l=stream.layer;
        if(seconds<0||seconds>=l.lifetime)return;
        var shader=switch(l.kind){
            case MESH->meshShader;
            case SPRITE->spriteShader;
            case RING->ringShader;
            case VORTEX->vortexShader;
            case HALO->haloShader;
        };
        if(shader==null)return;
        float age=seconds/l.lifetime;
        if(l.kind!=Kind.MESH&&age>.99900001f)return;
        float sample=age*256;
        int frame=Math.min(255,(int)sample);
        float t=sample-frame;
        var a=stream.samples;
        for(int row=0;row<4;row++){
            if(l.kind==Kind.RING&&row==1)continue;
            int i=frame*16+row*4;
            shader.safeGetUniform(ROWS[row]).set(mix(a,i,t),mix(a,i+1,t),mix(a,i+2,t),mix(a,i+3,t));
        }
        if(l.kind==Kind.SPRITE||l.kind==Kind.HALO||l.kind==Kind.VORTEX)
            shader.safeGetUniform("UnitsPerBlock").set(NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
        if(l.kind!=Kind.SPRITE){
            shader.safeGetUniform("Tint").set(l.tint[0],l.tint[1],l.tint[2],l.tint[3]);
            if(l.kind==Kind.MESH)shader.safeGetUniform("Slope").set(l.slope[0],l.slope[1],l.slope[2],l.slope[3]);
        }
        for(int i=0;i<l.kind.textureCount;i++)shader.setSampler(MAPS[i],assets.textures.get(l.textures.get(i)).getId());
        var buffer=assets.meshes.get(stream.mesh);

        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GL11.GL_ONE,l.kind==Kind.MESH?GL11.GL_ONE:GL11.GL_ONE_MINUS_SRC_ALPHA);
        buffer.bind();
        try {
            buffer.drawWithShader(new Matrix4f(RenderSystem.getModelViewMatrix()).mul(pose.last().pose()),
                                  RenderSystem.getProjectionMatrix(),shader);
        }finally{
            VertexBuffer.unbind();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
        }

    }
    private NativeVoidMesh(){}
}
