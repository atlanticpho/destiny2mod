package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.joml.Quaternionf;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryUtil;

/** The three 803FFC impact children own Work16 placements. MC supplies the
 * collision surface, the gravity step and the seed of this client instance. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class StasisDebris extends SimplePreparableReloadListener<StasisDebris.Plan> {
    record Row(long model,float[] offset,float[] rotation,float[] speedScale,float[] spin,float[] cone){}
    record Plan(Map<Long,Row> byWork,float[] lifetime,byte[] volume){}
    private static Map<Long,Row> specs=Map.of();
    private static float[] lifetime;
    private static int noise;
    private static final List<Shard> active=new ArrayList<>();
    private static long key(int seq,int work){return (long)seq<<32|Integer.toUnsignedLong(work);}
    private static float[] floats(JsonObject row,String name,int size)throws IOException{
        var a=row.getAsJsonArray(name);
        if(a.size()!=size)throw new IOException(name);
        float[] v=new float[size];
        for(int i=0;i<size;i++)if(!Float.isFinite(v[i]=a.get(i).getAsFloat()))throw new IOException(name);
        return v;
    }
    private static ResourceLocation asset(String path){return ResourceLocation.fromNamespaceAndPath("destiny2mod","native_skills/"+path);}
    @Override protected Plan prepare(ResourceManager m,ProfilerFiller profiler){
        try(var in=m.openAsReader(asset("stasis/surface/debris.json"))){
            var json=JsonParser.parseReader(in).getAsJsonObject();
            var entries=new HashMap<Long,Row>();
            for(var elem:json.getAsJsonArray("works")){
                var w=elem.getAsJsonObject();
                var id=key(Integer.parseUnsignedInt(w.get("seq").getAsString(),16),w.get("work").getAsInt());
                var r=new Row(Long.parseLong(w.get("model").getAsString(),16),floats(w,"local",3),
                    floats(w,"rotation",4),floats(w,"velocityScale",4),floats(w,"spin",6),floats(w,"spread",4));
                if(entries.putIfAbsent(id,r)!=null)throw new IOException("Duplicate ice fragment");
            }
            try(var vol=m.open(asset(json.get("volume").getAsString()))){
                byte[] bytes=vol.readAllBytes();
                if(bytes.length!=1198372)throw new IOException("Incomplete 80D8A178 mip chain");
                return new Plan(Map.copyOf(entries),floats(json,"lifetime",2),bytes);
            }
        }catch(IOException e){throw new UncheckedIOException(e);}
    }
    @Override protected void apply(Plan plan,ResourceManager manager,ProfilerFiller profiler){
        var bytes=MemoryUtil.memAlloc(plan.volume.length);
        int old=GL11.glGetInteger(GL12.GL_TEXTURE_BINDING_3D),id=GL11.glGenTextures();
        try{
            bytes.put(plan.volume).flip();
            GL11.glBindTexture(GL12.GL_TEXTURE_3D,id);
            int offset=0;
            for(int level=0,n=64;n>0;level++,n>>=1){
                int len=4*n*n*n;
                GL12.glTexImage3D(GL12.GL_TEXTURE_3D,level,GL30.GL_R32F,n,n,n,0,GL11.GL_RED,GL11.GL_FLOAT,bytes.slice(offset,len));
                offset+=len;
            }
            GL11.glTexParameteri(GL12.GL_TEXTURE_3D,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_LINEAR_MIPMAP_LINEAR);
            GL11.glTexParameteri(GL12.GL_TEXTURE_3D,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_LINEAR);
        }catch(Throwable e){GL11.glDeleteTextures(id);throw e;}
        finally{MemoryUtil.memFree(bytes);GL11.glBindTexture(GL12.GL_TEXTURE_3D,old);}
        if(noise!=0)GL11.glDeleteTextures(noise);
        noise=id;specs=plan.byWork;lifetime=plan.lifetime;active.clear();
    }
    private static final class Shard{
        long model;
        float scale,age,life;
        Vec3 p,prev,v;
        Quaternionf rotation,previous;
        float x,y,z;
        boolean settled;
        void step(ClientLevel level){
            prev=p;previous.set(rotation);age++;
            if(settled)return;
            var next=v.add(0,-com.atlanticpho.destiny2mod.ability.NativeSkillMetric.HOST_ACCELERATION/20.,0);
            var target=p.add(v.add(next).scale(.025));
            rotation.rotateXYZ(x*.05f,y*.05f,z*.05f).normalize();
            var hit=level.clip(new ClipContext(p,target,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,net.minecraft.world.phys.shapes.CollisionContext.empty()));
            if(hit.getType()==HitResult.Type.BLOCK){
                var normal=Vec3.atLowerCornerOf(hit.getDirection().getNormal());
                p=hit.getLocation().add(normal.scale(.14*scale));
                double inward=next.dot(normal);
                v=next.subtract(normal.scale(1.3*inward)).scale(.58);
                x*=.5f;y*=.5f;z*=.5f;
                settled=normal.y>0&&v.lengthSqr()<.55;
            }else{p=target;v=next;}
        }
    }
    static void spawn(int seq,int work,Vec3 origin,float yaw,Vec3 normal,long id,NativeSolarFloatMath math){
        var row=specs.get(key(seq,work));
        if(row==null)return;
        var rng=new NativeSolarWorkClock.SharedRandom((int)(id^seq^work));
        var axes=NativeSolarSpawnTransform.axes(row.rotation);
        float[] c=row.cone,off=row.offset,ss=row.speedScale,spin=row.spin;
        var dir=NativeSolarSpawnDistribution.sample(axes.forward(),axes.perpendicular(),0,1,0,1,c[0],c[1],c[2],c[3],c[3],0,rng,math);
        var shard=new Shard();
        shard.model=row.model;
        // The shatter actor's forward axis points up. Mesh coordinates use Z-up.
        shard.p=shard.prev=origin.add(new Vec3(off[1],off[0],off[2]).yRot(yaw));
        shard.v=new Vec3(dir[1],dir[0],dir[2]).yRot(yaw).scale(rng.range(ss[0],ss[1]));
        shard.scale=rng.range(ss[2],ss[3]);
        if(normal!=null){
            var basis=new Quaternionf().rotationTo(new org.joml.Vector3f(0,1,0),normal.reverse().toVector3f());
            var offset=basis.transform(new org.joml.Vector3f(off[1],off[0],off[2]));
            shard.p=shard.prev=origin.add(offset.x,offset.y,offset.z);
            var velocity=basis.transform(shard.v.toVector3f());
            shard.v=new Vec3(velocity.x,velocity.y,velocity.z);
        }
        shard.x=spin[1]+rng.range(-spin[4],spin[4]);
        shard.y=spin[0]+rng.range(-spin[3],spin[3]);
        shard.z=spin[2]+rng.range(-spin[5],spin[5]);
        shard.rotation=new Quaternionf().rotationY(yaw).mul(new Quaternionf(row.rotation[0],row.rotation[2],-row.rotation[1],row.rotation[3]));
        if(normal!=null)shard.rotation.premul(new Quaternionf().rotationTo(new org.joml.Vector3f(0,1,0),normal.reverse().toVector3f()));
        shard.previous=new Quaternionf(shard.rotation);
        shard.life=20*rng.range(lifetime[0],lifetime[1]);
        active.add(shard);
    }
    @SubscribeEvent public static void unload(net.neoforged.neoforge.event.level.LevelEvent.Unload e){
        if(e.getLevel() instanceof ClientLevel)active.clear();
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        var mc=Minecraft.getInstance();
        if(mc.level==null||mc.isPaused())return;
        for(var it=active.iterator();it.hasNext();){
            var s=it.next();
            s.step(mc.level);
            if(s.age>=s.life)it.remove();
        }
    }
    // Iris replaces the main color attachment when it resolves the world.
    // Draw opaque ice against the retained scene depth before translucent FX.
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGHEST)
    public static void draw(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_LEVEL||(active.isEmpty()&&!StasisCrystalRenderer.hasBodies()))return;
        var eye=e.getCamera().getPosition();
        float dt=e.getPartialTick().getGameTimeDeltaPartialTick(false);
        var type=StasisCrystalSurface.type;
        type.setupRenderState();
        int unit=GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        GL13.glActiveTexture(GL13.GL_TEXTURE6);
        int old=GL11.glGetInteger(GL12.GL_TEXTURE_BINDING_3D);
        GL11.glBindTexture(GL12.GL_TEXTURE_3D,noise);
        GL13.glActiveTexture(unit);
        try{
            var view=e.getModelViewMatrix();
            StasisCrystalRenderer.bodies(e,view,dt);
            var q=new Quaternionf();
            var transform=new org.joml.Matrix4f();
            for(var s:active){
                var p=s.prev.lerp(s.p,dt);
                if(!e.getFrustum().isVisible(AABB.ofSize(p,2.0*s.scale,2.0*s.scale,2.0*s.scale)))continue;
                var center=p.subtract(eye);
                float size=s.scale*Math.clamp((s.life-s.age-dt)/10f,0f,1f);
                if(size>0)StasisBlockMesh.drawShard(s.model,transform.set(view).translate((float)center.x,(float)center.y,(float)center.z)
                    .rotate(s.previous.slerp(s.rotation,dt,q)).scale(size),e.getProjectionMatrix());
            }
        }finally{
            com.mojang.blaze3d.vertex.VertexBuffer.unbind();
            GL13.glActiveTexture(GL13.GL_TEXTURE6);GL11.glBindTexture(GL12.GL_TEXTURE_3D,old);GL13.glActiveTexture(unit);
            type.clearRenderState();
        }
    }
}
