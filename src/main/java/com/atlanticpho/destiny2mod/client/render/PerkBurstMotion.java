package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** The reload owns the sampled control streams and BC inputs. A blast owns
 * only the event ID, position and start tick already in MiniScreebRenderer. */
final class PerkBurstMotion {
    int work;
    String curves;
    ProjectileFlightLayer.Chain[] maps;
    transient float seconds;
    transient int mode;
    private transient int stride;
    private transient float[][] tracks;
    private transient float[] frame;

    void prepare(ResourceManager manager, NativePerkParticles.Layer layer,
                 Map<ResourceLocation,BlockTexture> blocks)throws IOException {
        mode=switch(work){case 6->33;case 9->34;case 10->35;case 11->36;default->throw new IOException("Unknown burst stream");};
        int expected=work==9?3:work==10?4:1;
        if(maps==null||maps.length!=expected)throw new IOException("Burst sampler layout");
        ByteBuffer data;
        try(var in=manager.open(ResourceLocation.parse(curves))){
            data=ByteBuffer.wrap(in.readAllBytes()).order(ByteOrder.LITTLE_ENDIAN);
        }
        if(data.remaining()<24||data.getInt()!=0x31424d46||data.getShort()!=work)
            throw new IOException("Burst motion header");
        stride=data.getShort();
        if(stride!=(work==6?12:work==9?20:work==10?24:16))throw new IOException("Burst motion layout");
        tracks=new float[8][];
        frame=new float[stride];
        seconds=0;
        for(int i=0;i<8;i++){
            int count=data.getShort();
            if(count<2||count>480)throw new IOException("Burst frame count");
            seconds=Math.max(seconds,count/60f);
            tracks[i]=new float[stride*count];
        }
        for(var track:tracks){
            if(data.remaining()<track.length*4)throw new IOException("Truncated burst motion");
            for(int i=0;i<track.length;i++){
                float value=data.getFloat();
                if(!Float.isFinite(value))throw new IOException("Invalid burst motion control");
                track[i]=value;
            }
        }
        if(data.hasRemaining())throw new IOException("Unexpected burst motion tail");
        layer.samplers=new NativeMipTexture.Sampler[expected];
        for(int i=0;i<expected;i++)layer.samplers[i]=maps[i].prepare(manager,blocks);
    }

    float duration(int seed){return (tracks[seed&7].length/stride)/60f;}
    boolean sample(int seed,float age){
        float[] track=tracks[seed&7];
        float f=age*60;
        if(!(age>=0&&age<duration(seed)))return false;
        f=Math.min(f,track.length/stride-1);
        int a=(int)f*stride,b=Math.min(a+stride,track.length-stride);
        float t=f-(int)f;
        for(int i=0;i<stride;i++)frame[i]=track[a+i]+(track[b+i]-track[a+i])*t;
        return true;
    }
    private static Vec3 local(float[] v,int i){return new Vec3(v[i+1],v[i+2],-v[i]);}
    boolean draw(PoseStack pose,MultiBufferSource.BufferSource buffers,RenderType type,ShaderInstance shader,
                 Camera camera,Vec3 at,float age,int seed){
        if(!sample(seed,age))return false;
        var f=frame;
        if(f[3]<=0)return false;
        Vec3 centre=at.add(local(f,0)),eye=camera.getPosition().subtract(centre);
        double distance=eye.length();
        if(distance<1.e-6)return false;
        double half=f[3];
        float visible=(float)Math.clamp(Math.min(distance*4-2,10000-distance),0,1);
        Vec3 x,y;
        double angle;
        double width=1,height=1,offset=0;
        Vec3 trailing=centre;
        if(work==6||work==11){
            var velocity=local(f,4);
            var across=eye.cross(velocity);
            if(across.lengthSqr()<1.e-12)return false;
            if(work==6){
                x=across.normalize();y=velocity.normalize();
                width=f[8];height=f[9];offset=.75;angle=f[10];
                shader.safeGetUniform("BurstTint").set(0f,0f,0f,f[7]);
            }else{
                y=across.normalize();x=y.cross(eye).normalize();
                double projected=eye.dot(new Vec3(new Vector3f(0,0,1).rotate(camera.rotation())));
                double ratio=Math.max(1,projected/(880*half));
                half*=ratio;
                angle=f[7];
                double speed=velocity.length();
                double stretch=Math.min(1,(speed+.0001)/60.);
                trailing=centre.subtract(velocity.scale(stretch/(speed+.0001)));
                visible/=ratio*ratio*(1+stretch/(2*half));
                shader.safeGetUniform("BurstTint").set(f[8],f[9],f[10],f[11]);
                shader.safeGetUniform("BurstParams").set(f[12],0f,0f,0f);
            }
        }else{
            if(work==9)visible=(float)Math.clamp(Math.min(distance/3-1,10-distance*.05),0,1);
            x=new Vec3(new Vector3f(1,0,0).rotate(camera.rotation()));
            y=new Vec3(new Vector3f(0,1,0).rotate(camera.rotation()));
            angle=f[6];width=f[4];height=f[5];
            shader.safeGetUniform("BurstTint").set(f[8],f[9],f[10],f[11]);
            shader.safeGetUniform("BurstUV").set(f[12],f[13],f[14],f[15]);
            shader.safeGetUniform("BurstParams").set(f[16],f[17],f[18],work==10?f[19]:(float)half);
            if(work==10)shader.safeGetUniform("BurstPalette").set(f[20],f[21],f[22],f[23]);
        }
        if(visible<=0)return false;
        var vertices=buffers.getBuffer(type);
        double cos=Math.cos(angle),sin=Math.sin(angle);
        for(int i=0;i<4;i++){
            int u=i<2?0:1,v=i==1||i==2?1:0;
            double a=(2*u-1+offset)*width,b=(1-2*v)*height;
            double dx=half*(a*cos-b*sin),dy=half*(a*sin+b*cos);
            emit(vertices,pose,dx<=0?trailing:centre,x,y,dx,dy,u,v,visible);
        }
        buffers.endBatch(type);
        return true;
    }
    private static void emit(com.mojang.blaze3d.vertex.VertexConsumer out,PoseStack pose,Vec3 centre,
                             Vec3 x,Vec3 y,double dx,double dy,int u,int v,float visible){
        out.addVertex(pose.last().pose(),(float)(centre.x+dx*x.x+dy*y.x),
                      (float)(centre.y+dx*x.y+dy*y.y),(float)(centre.z+dx*x.z+dy*y.z))
            .setUv(u,v).setColor(1f,1f,1f,visible);
    }
}
