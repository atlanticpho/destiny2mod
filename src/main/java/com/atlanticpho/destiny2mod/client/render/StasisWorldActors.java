package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.io.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Geometry and materials are owned by the resource generation. The server
 * field identity owns each watcher, including updates of its firing axis. */
@EventBusSubscriber(modid="destiny2mod", value=Dist.CLIENT)
public final class StasisWorldActors extends SimplePreparableReloadListener<StasisWorldActors.Data> {
    private record Part(float[] vertices, int[] indices, RenderType type, boolean lit,int[] source){}
    private record Prepared(float[] vertices,int[] indices,ResourceLocation texture,String mode,Shell shell){}
    private record Shell(int[] source,List<ResourceLocation> maps,float radius,float centre){}
    record Data(Map<String,List<Prepared>> meshes, Map<ResourceLocation,NativeImage> images,ResourceLocation held,Map<ResourceLocation,String> bindings){}
    private static Map<String,List<Part>> meshes=Map.of();
    private static boolean alternate;
    private static Set<ResourceLocation> textures=Set.of();
    private static ResourceLocation held;
    private static Map<ResourceLocation,String> bindings=Map.of();
    private static ResourceLocation loadImage(ResourceManager manager,Map<ResourceLocation,NativeImage> images,String name)throws IOException{
        var key=file("resident/"+name);
        if(!images.containsKey(key)){
            try(var source=manager.open(file(name+".png"))){images.put(key,NativeImage.read(source));}
        }
        return key;
    }
    private static int unorm(float x){
        return Math.clamp(Math.round((x+1)*127.5f),0,255);
    }
    // GBuffer shader TEXCOORD5 reads the packed vertex, before the mesh transform.
    private static Shell shell(ResourceManager manager,Map<ResourceLocation,NativeImage> images,
                               com.google.gson.JsonObject layer,float[] v)throws IOException{
        var maps=new ArrayList<ResourceLocation>();
        for(var m:layer.getAsJsonArray("maps"))maps.add(loadImage(manager,images,m.getAsString()));
        var offset=layer.getAsJsonArray("offset");
        float x=offset.get(0).getAsFloat(),y=offset.get(1).getAsFloat(),z=offset.get(2).getAsFloat();
        float scale=layer.get("scale").getAsFloat(),radius=layer.get("inner").getAsFloat(),centre=layer.get("centre").getAsFloat();
        if(maps.size()!=3||!(scale>0&&radius>0)||!Float.isFinite(x+y+z+scale+radius+centre))throw new IOException("Invalid ice material");
        int[] source=new int[v.length/8];
        for(int i=0;i<v.length;i+=8){
            int r=unorm((-v[i+2]-x)/scale),g=unorm((v[i]-y)/scale),b=unorm((-v[i+1]-z)/scale);
            source[i/8]=0xff000000|(r<<16)|(g<<8)|b;
        }
        return new Shell(source,List.copyOf(maps),radius,centre);
    }
    private static ResourceLocation file(String s){
        return ResourceLocation.fromNamespaceAndPath("destiny2mod","native_skills/stasis/actors/"+s);
    }
    @Override protected Data prepare(ResourceManager manager,ProfilerFiller profiler){
        var images=new HashMap<ResourceLocation,NativeImage>();
        var models=new HashMap<String,List<Prepared>>();
        try(var input=manager.openAsReader(file("models.json"))){
            var root=JsonParser.parseReader(input).getAsJsonObject();
            for(var entry:root.getAsJsonObject("actors").entrySet()){
                var parts=new ArrayList<Prepared>();
                for(var value:entry.getValue().getAsJsonArray()){
                    var row=value.getAsJsonObject();
                    var name=row.get("asset").getAsString();
                    try(var stream=new DataInputStream(new BufferedInputStream(manager.open(file(name+".bin"))))){
                        int n=stream.readInt(),count=stream.readInt();
                        if(n<3||n>65536||count<3||count%3!=0||count>450000)throw new IOException(name);
                        float[] vertices=new float[n*8];int[] indices=new int[count];
                        for(int i=0;i<vertices.length;i++)
                            vertices[i]=stream.readFloat();
                        for(int i=0;i<count;i++){
                            int idx=stream.readUnsignedShort();
                            if(idx>=n)throw new IOException(name);
                            indices[i]=idx*8;
                        }
                        for(var surface:row.getAsJsonArray("surfaces")){
                            var layer=surface.getAsJsonObject();
                            String mode=layer.get("mode").getAsString();
                            String image=layer.get("image").getAsString();
                            var key=loadImage(manager,images,image);
                            Shell shell=mode.equals("ice_shell")?shell(manager,images,layer,vertices):null;
                            if(shell==null&&!mode.equals("surface")&&!mode.equals("emission")&&!mode.equals("translucent"))
                                throw new IOException("Invalid actor material "+mode);
                            parts.add(new Prepared(vertices,indices,key,mode,shell));
                        }
                    }
                }
                models.put(entry.getKey(),List.copyOf(parts));
            }
            var mounts=new HashMap<ResourceLocation,String>();
            if(root.has("models_by_binding"))for(var row:root.getAsJsonObject("models_by_binding").entrySet()){
                String model=row.getValue().getAsString();
                if(!models.containsKey(model))throw new IOException("Unbound actor "+model);
                mounts.put(ResourceLocation.parse(row.getKey()),model);
            }
            return new Data(Map.copyOf(models),images,ResourceLocation.parse(root.get("held").getAsString()),Map.copyOf(mounts));
        }catch(IOException|RuntimeException error){
            images.values().forEach(NativeImage::close);
            throw new IllegalStateException("Stasis actor preparation",error);
        }
    }
    @Override protected void apply(Data data,ResourceManager manager,ProfilerFiller profiler){
        // RenderType caches are shared with entity rendering on the render thread.
        var tm=Minecraft.getInstance().getTextureManager();
        String prefix=alternate?"actor_a/":"actor_b/";
        var registered=new java.util.HashSet<ResourceLocation>();
        var old=textures;
        try{
        for(var key:new java.util.ArrayList<>(data.images.keySet())){
            var id=key.withPrefix(prefix);
            var tex=new DynamicTexture(data.images.get(key));
            data.images.remove(key);
            try{tm.register(id,tex);}catch(Throwable error){tex.close();throw error;}
            registered.add(id);
        }
        var resident=new HashMap<String,List<Part>>();
        data.meshes.forEach((name,geometry)->resident.put(name,geometry.stream().map(g->{
            var type=switch(g.mode){
                case "ice_shell" -> StasisSickleMaterial.surface(g.texture.withPrefix(prefix),g.shell.maps.stream().map(id->id.withPrefix(prefix)).toList(),g.shell.radius,g.shell.centre,tm);
                case "surface" -> MeshRenderTypes.entityCutoutTriangles(g.texture.withPrefix(prefix));
                case "translucent" -> MeshRenderTypes.entityTranslucentTriangles(g.texture.withPrefix(prefix));
                case "emission" -> MeshRenderTypes.emissiveTriangles(g.texture.withPrefix(prefix));
                default -> throw new IllegalStateException(g.mode);
            };
            return new Part(g.vertices,g.indices,type,g.mode.equals("surface")||g.shell!=null,g.shell==null?null:g.shell.source);
        }).toList()));
        var ready=Map.copyOf(resident);
        textures=Set.copyOf(registered);
        meshes=ready;
        held=data.held;bindings=data.bindings;
        alternate=!alternate;
        }catch(Throwable error){
            registered.forEach(tm::release);
            throw error;
        }finally{data.images.values().forEach(NativeImage::close);}
        old.forEach(tm::release);
    }
    private static int submit(String name,PoseStack stack,MultiBufferSource buffers,int light){
        var pose=stack.last();
        int count=0;
        for(var part:meshes.getOrDefault(name,List.of())){
            var dst=buffers.getBuffer(part.type);
            var v=part.vertices;
            int packed=part.lit?light:LightTexture.FULL_BRIGHT;
            for(int i:part.indices){
                dst.addVertex(pose,v[i],v[i+1],v[i+2]).setColor(part.source==null?-1:part.source[i/8]).setUv(v[i+3],v[i+4])
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(packed).setNormal(pose,v[i+5],v[i+6],v[i+7]);
            }
            count+=part.indices.length;
        }
        return count;
    }
    static String binding(ResourceLocation texture){return bindings.get(texture);}
    static int boundMesh(String name,PoseStack pose,MultiBufferSource buffers,int light){
        float scale=com.atlanticpho.destiny2mod.ability.NativeSkillMetric.blocks(1f);
        pose.pushPose();
        try{pose.scale(scale,scale,scale);return submit(name,pose,buffers,light);}
        finally{pose.popPose();}
    }
    static boolean ownsHeld(ResourceLocation texture){return held!=null&&held.equals(texture);}
    static int staff(PoseStack pose,MultiBufferSource buffers,int light){return submit("staff",pose,buffers,light);}
    static void splinter(PoseStack pose,MultiBufferSource buffers,int light,Vec3 delta){
        pose.pushPose();
        try{
            if(delta.lengthSqr()>1e-8)pose.mulPose(new Quaternionf().rotationTo(new Vector3f(0,0,-1),delta.normalize().toVector3f()));
            submit("splinter",pose,buffers,light);
        }finally{pose.popPose();}
    }
    static void blade(PoseStack pose,MultiBufferSource buffers,int light,Vec3 delta,float tick){
        pose.pushPose();
        try{
            if(delta.lengthSqr()>1e-8)pose.mulPose(new Quaternionf().rotationTo(new Vector3f(0,0,-1),delta.normalize().toVector3f()));
            // Native thin axis is Y. Spin speed is the MC travel adapter.
            pose.mulPose(Axis.YP.rotationDegrees(tick*42f));
            submit("blade",pose,buffers,light);
        }finally{pose.popPose();}
    }
    private record Watcher(int owner,Vec3 point,Vec3 aim,long until){}
    private static final Map<Long,Watcher> watchers=new HashMap<>();
    private static ClientLevel level;
    public static void watcher(ClientLevel world,int owner,long id,Vec3 point,Vec3 aim,long start,int duration,boolean stop,boolean replay){
        if(level!=world){watchers.clear();level=world;}
        if(stop||start+duration<=world.getGameTime()){watchers.remove(id);return;}
        if(aim.lengthSqr()<1e-8)return;
        watchers.put(id,new Watcher(owner,point,aim.normalize(),start+duration));
    }
    @SubscribeEvent public static void unload(LevelEvent.Unload event){
        if(event.getLevel()==level){watchers.clear();level=null;}
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event){
        if(level!=null&&!watchers.isEmpty())watchers.values().removeIf(w->level.getGameTime()>=w.until||level.getEntity(w.owner)==null);
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent event){
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_ENTITIES||watchers.isEmpty())return;
        var mc=Minecraft.getInstance();
        if(level==null||level!=mc.level)return;
        var buffers=mc.renderBuffers().bufferSource();
        var stack=event.getPoseStack();
        var eye=event.getCamera().getPosition();
        boolean drawn=false;
        for(var w:watchers.values()){
            if(!event.getFrustum().isVisible(AABB.ofSize(w.point,2.0*2.5,2.0*2.5,2.0*2.5)))continue;
            stack.pushPose();
            try{
                stack.translate(w.point.x-eye.x,w.point.y-eye.y,w.point.z-eye.z);
                stack.mulPose(Axis.YP.rotation((float)Math.atan2(-w.aim.x,-w.aim.z)));
                drawn|=submit("watcher",stack,buffers,LevelRenderer.getLightColor(level,net.minecraft.core.BlockPos.containing(w.point)))>0;
            }finally{stack.popPose();}
        }
        if(drawn)for(var part:meshes.get("watcher"))buffers.endBatch(part.type);
    }
}
