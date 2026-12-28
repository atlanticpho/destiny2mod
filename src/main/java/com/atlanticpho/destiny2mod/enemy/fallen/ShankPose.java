package com.atlanticpho.destiny2mod.enemy.fallen;

import java.io.*;
import java.util.zip.GZIPInputStream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** One evaluator for the server release socket and the client palette.
 * The common rig is fixed at entity registration. Pack overrides are client-owned. */
public class ShankPose {
    private static final int MAX=22;
    private static final java.util.Map<String,Rig> registered=new java.util.HashMap<>();
    static void register(String key){registered.computeIfAbsent(key,Rig::canonical);}
    private static final ThreadLocal<ShankPose> release=ThreadLocal.withInitial(ShankPose::new);
    static Vec3 release(ShankEntity entity,CaptainRound shot){
        var pose=release.get();
        var rig=registered.get(entity.kind.rig());
        pose.animate(entity,0,rig,entity.level().getGameTime());
        return pose.muzzle(entity,shot,rig,entity.getYRot(),entity.position());
    }

    public static float height(ShankEntity.Kind kind){return kind==ShankEntity.Kind.HEAVY?-.49f:-.24f;}

    /** Heavy: authored hull attachment x b_barrel x primary_fire. Both mounts use body 1. */
    public Vec3 muzzle(ShankEntity e,CaptainRound shot,Rig rig,float yaw,Vec3 position){
        exit(e.kind,shot,rig).rotateY((180-yaw)*Mth.DEG_TO_RAD);
        return position.add(point.x,point.y+height(e.kind),point.z);
    }
    public Vector3f exit(ShankEntity.Kind kind,CaptainRound shot,Rig rig){
        switch(kind){
            case STANDARD -> anchor(rig,1,0,.824f,-.575f);
            case TRACER -> anchor(rig,1,0,.825f,-.677f);
            case REPEATER -> anchor(rig,7,0,.360929f,-.937909f);
            case HEAVY -> anchor(rig,1,shot==CaptainRound.HEAVY_LEFT?1.027610f:-1.021838f,1.199281f,-1.628759f);
            case EXPLODER -> anchor(rig,1,0,.49f,-.29f);
        }
        return point;
    }
    private final Vector3f point=new Vector3f();
    public Vector3f anchor(Rig rig,int node,float x,float y,float z){
        return matrix(rig,node).transformPosition(point.set(x,y,z));
    }
    protected Matrix4f matrix(Rig rig,int node){return global[node].mul(rig.inverse[node],out);}
    public record Clip(int source,int frames,float[] data){}
    public record Rig(int[] parent,Matrix4f[] inverse,Clip[] clips) {
        public static Rig load(ResourceManager resources,String rig)throws IOException{
            var name=ResourceLocation.fromNamespaceAndPath("destiny2mod","enemy/shank/"+rig+".poses.gz");
            return decode(resources.open(name),rig);
        }
        private static Rig canonical(String key) {
            String path="/assets/destiny2mod/enemy/shank/"+key+".poses.gz";
            try{return decode(java.util.Objects.requireNonNull(ShankPose.class.getResourceAsStream(path),path),key);}
            catch(IOException e){throw new UncheckedIOException(e);}
        }
        private static Rig decode(InputStream raw,String name)throws IOException{
            try(raw;var in=new DataInputStream(new BufferedInputStream(new GZIPInputStream(raw)))){
                if(in.readInt()!=0x53484b31)throw new IOException("Invalid pose format "+name);
                int count=in.readInt();
                int lastSocket=name.equals(ShankEntity.Kind.REPEATER.rig())?7:1;
                if(count<=lastSocket||count>MAX)throw new IOException("Invalid rig size "+name);
                int[] parent=new int[count];
                for(int i=0;i<count;i++){
                    int p=parent[i]=in.readByte();
                    if(i==0?p!=-1:p<0||p>=i)throw new IOException("Invalid parent "+name);
                }
                Matrix4f[] inverse=new Matrix4f[count];
                var rot=new Quaternionf();
                for(int i=0;i<count;i++){
                    rot.set(in.readFloat(),in.readFloat(),in.readFloat(),in.readFloat()).normalize();
                    inverse[i]=new Matrix4f().translationRotate(in.readFloat(),in.readFloat(),in.readFloat(),rot);
                }
                Clip[] clips=new Clip[5];
                for(int i=0;i<clips.length;i++){
                    int id=in.readInt(),frames=in.readInt();
                    if(frames<2||frames>4096)throw new IOException("Invalid clip "+name);
                    clips[i]=new Clip(id,frames,keys(in,frames*count));
                }
                return new Rig(parent,inverse,clips);
            }
        }
        private static float[] keys(DataInputStream in,int count)throws IOException{
            float[] values=new float[count*7];
            for(int i=0;i<values.length;i++)values[i]=in.readFloat();
            return values;
        }
    }

    private final Matrix4f[] global=new Matrix4f[MAX];
    private final Matrix4f local=new Matrix4f(),out=new Matrix4f();
    private final Quaternionf a=new Quaternionf(),b=new Quaternionf();

    public ShankPose(){for(int i=0;i<global.length;i++)global[i]=new Matrix4f();}

    private Matrix4f sample(Clip clip,float frame,int count,int bone){
        int i=(int)frame;
        float f=frame-i;
        int off=(i*count+bone)*7,next=Math.min(i+1,clip.frames-1)*count*7+bone*7;
        float[] k=clip.data;
        a.set(k[off],k[off+1],k[off+2],k[off+3]);
        b.set(k[next],k[next+1],k[next+2],k[next+3]);
        a.slerp(b,f).normalize();
        return local.translationRotate(Mth.lerp(f,k[off+4],k[next+4]),Mth.lerp(f,k[off+5],k[next+5]),
                Mth.lerp(f,k[off+6],k[next+6]),a);
    }

    public void animate(ShankEntity e,float partial,Rig rig,long shot){
        long event=e.action(),now=e.level().getGameTime();
        int role=(int)(event&3);
        float frame=(now-(event>>>2)+partial)*1.5f;
        if(role==0||frame<0||frame>=rig.clips[role].frames){
            role=0;
            frame=((e.tickCount+partial)*1.5f)%(rig.clips[0].frames-1);
        }
        float fire=shot<0?-1:(now-shot+partial)*1.5f;
        solve(rig,role,Math.min(frame,rig.clips[role].frames-1),fire);
    }

    protected void solve(Rig rig,int role,float frame,float fire){
        int count=rig.parent.length;
        boolean firing=fire>=0&&fire<rig.clips[4].frames;
        for(int i=0;i<count;i++){
            var m=global[i];
            if(i==0)m.identity();else m.set(global[rig.parent[i]]);
            m.mul(sample(rig.clips[role],frame,count,i));
            // fire_1 is a relative layer, never replace the underlying hover or fan keys.
            if(firing)m.mul(sample(rig.clips[4],fire,count,i));
        }
    }
}
