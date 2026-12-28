package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.phys.Vec3;

/** Source streams in the ordinary projectile batch. All resources belong to
 * the reload, only the launch basis and current age vary per flight. */
final class ProjectileFlightLayer {
    static final class Chain {
        String resource;
        int width,height,format,levels;
        boolean wrap;
        NativeMipTexture.Sampler prepare(ResourceManager manager, Map<ResourceLocation,BlockTexture> cache)throws IOException{
            var id=ResourceLocation.parse(resource);
            var blocks=cache.get(id);
            if(blocks==null){
                try(var stream=manager.open(id)){
                    blocks=BlockTexture.nativeChain(width,height,format,levels,stream.readAllBytes());
                }
                cache.put(id,blocks);
            }
            if(blocks.width!=width||blocks.height!=height||blocks.format!=format||blocks.levels!=levels)
                throw new IOException("Conflicting native texture "+id);
            return NativeMipTexture.blockSampler(id,blocks,wrap);
        }
    }
    static final class Mesh {
        String vertices;
        float scale;
        Quad prepare(ResourceManager manager)throws IOException{
            // Expansion consumes only four XY pairs. The index order belongs to the quad emitter.
            var vb=ByteBuffer.allocate(128).order(ByteOrder.LITTLE_ENDIAN);
            try(var input=new java.io.DataInputStream(manager.open(ResourceLocation.parse(vertices)))){
                input.readFully(vb.array());
            }
            float[] xy=new float[8];
            for(int i=0;i<4;i++){
                xy[2*i]=vb.getFloat(32*i)*scale;
                xy[2*i+1]=vb.getFloat(32*i+4)*scale;
            }
            return new Quad(xy);
        }
    }
    record Quad(float[] xy){}
    static float life(float seconds){
        float u=Math.clamp(seconds,0f,1f);
        return Math.clamp(((.655172f*u-.310345f)*u-1.344828f)*u+1,0f,1f);
    }
    private static Vec3 local(Vec3 forward,Vec3 side,Vec3 up,double x,double y,double z){
        return new Vec3(forward.x*x+side.x*y+up.x*z,forward.y*x+side.y*y+up.y*z,forward.z*x+side.z*y+up.z*z);
    }
    static void expand(NativeProjectileGeometry geometry,NativeProjectileEffects.Layer layer,float[] s,
                       Vec3 position,Vec3 direction,Vec3 eye,Vec3 cameraBack){
        var lateral=direction.cross(new Vec3(0,1,0));
        lateral=lateral.lengthSqr()<1e-8?new Vec3(1,0,0):lateral.normalize();
        var vertical=lateral.cross(direction);
        var centre=position.add(local(direction,lateral,vertical,s[10],s[11],s[12]));
        double distance=eye.distanceTo(centre);
        if(distance<1.e-6||s[1]<=0)return;
        float visible=(float)Math.clamp(Math.min(distance*4-2,10000-distance),0,1);
        var toEye=eye.subtract(centre);
        double depth=toEye.dot(cameraBack);
        if(layer.mode==31){
            if(s[7]<1.e-6)return;
            var axis=local(direction,lateral,vertical,s[16],s[17],s[18]).normalize();
            if(axis.lengthSqr()<1e-8)return;
            var rot=new org.joml.Quaternionf().rotationAxis(s[2],(float)axis.x,(float)axis.y,(float)axis.z);
            var rx=rot.transform(direction.toVector3f());
            var ry=rot.transform(lateral.toVector3f());
            double ratio=Math.max(1,depth/(1760*s[1]));
            double extent=s[1]*ratio;
            var x=new Vec3(rx).scale(s[3]*extent);
            var y=new Vec3(ry).scale(s[4]*extent);
            // Vec3.normalize collapses a sub-centimetre cross product to ZERO.
            // Rotate the unit source normal before applying the tiny artwork scale.
            var normal=new Vec3(rot.transform(vertical.toVector3f()));
            double dot=normal.dot(toEye)/distance;
            float facing=(float)Math.clamp(dot*dot*2.331002-1.331002,0,1);
            if(facing<=0)return;
            s[9]=facing;
            var mesh=layer.quad;
            geometry.shard(centre,x,y,mesh.xy,(float)(1/(ratio*ratio)));
            return;
        }
        if(visible<=0)return;
        Vec3 motion=local(direction,lateral,vertical,s[16],s[17],s[18]);
        double speed=motion.length();
        if(speed<1.e-8)return;
        var view=toEye.scale(1/distance);
        var axis=motion.scale(1/speed);
        var across=view.cross(axis);
        double span=across.length();if(span<1.e-6)return;
        across=across.scale(1/span);
        var along=across.cross(view);
        double cosine=Math.cos(s[2]),sine=Math.sin(s[2]);
        if(layer.mode==29){
            double dot=Math.abs(view.dot(axis));
            visible*=Math.clamp((dot-COS3)/(COS4-COS3),0.,1.);
            if(visible<=0)return;
            var x=across.scale(sine).add(along.scale(cosine)).scale(s[1]*s[8]);
            var y=across.scale(cosine).subtract(along.scale(sine)).scale(s[1]*s[9]);
            geometry.billboard(centre,x,y,visible);
        }else{
            double ratio=Math.max(1,depth/(1584*s[1]));
            double half=s[1]*ratio;
            double stretch=Math.min(1,(speed+.0001)/60);
            visible/=ratio*ratio*(1+stretch/(2*half));
            geometry.motionQuad(centre,along,across,motion,cosine,sine,half,stretch/(speed+.0001),visible);
        }
    }
    private static final double COS3=Math.cos(Math.toRadians(3)),COS4=Math.cos(Math.toRadians(4));
}
