package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import java.util.*;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** One clipped MC skin for worn equipment, emotes and character previews.
 * The seam belongs to both halves and follows the joint bisector. */
public final class HingedMesh {
    private final float[] data;
    private final byte[] flags;
    private final float pivot;
    private static final int LOWER=1,JOINT=2;

    private HingedMesh(float pivot,List<float[]> vertices,List<Boolean> lower){
        this.pivot=pivot;
        flags=new byte[vertices.size()];
        data=new float[8*vertices.size()];
        for(int i=0;i<vertices.size();i++){
            var v=vertices.get(i);
            System.arraycopy(v,0,data,i*8,8);
            flags[i]=(byte)((lower.get(i/4)?LOWER:0)|(v[1]==pivot?JOINT:0));
        }
    }
    public static HingedMesh bake(ModelPart part,float pivot,boolean preview){
        var collector=new Collector();
        boolean[] children={false};
        var identity=new PoseStack();
        part.visit(new PoseStack(),(pose,path,index,cube)->{
            if(!path.isEmpty())children[0]=true;
            else cube.compile(identity.last(),collector,0,0,-1);
        });
        // Custom child hierarchies belong to the original model renderer.
        if(children[0]&&!preview)return EMPTY;
        var vertices=new ArrayList<float[]>();
        var sides=new ArrayList<Boolean>();
        for(int i=0;i+3<collector.vertices.size();i+=4){
            var face=collector.vertices.subList(i,i+4);
            if(Float.isNaN(pivot)||face.get(0)[1]==pivot&&face.get(1)[1]==pivot&&face.get(2)[1]==pivot&&face.get(3)[1]==pivot){vertices.addAll(face);sides.add(false);continue;}
            for(int side=0;side<2;side++){
                var clipped=clip(face,pivot,side==1);
                if(clipped.size()<3)continue;
                if(clipped.size()==3)clipped.add(clipped.getLast());
                if(clipped.size()!=4){
                    if(!preview)return EMPTY;
                    throw new IllegalArgumentException("Player cube split is not a quad");
                }
                vertices.addAll(clipped);sides.add(side==1);
            }
        }
        return new HingedMesh(pivot,vertices,sides);
    }
    private static final HingedMesh EMPTY=new HingedMesh(Float.NaN,List.of(),List.of());
    public boolean isEmpty(){return flags.length==0;}
    public void draw(PoseStack.Pose pose,VertexConsumer out,int color,int overlay,int light,
                     int covered,float centre,boolean upper,Quaternionf joint,Quaternionf seam,
                     NativeSolarMcMeshCapture.PartScope capture){
        var p=new Vector3f();var n=new Vector3f();
        for(int i=0;i<flags.length;i++){
            boolean lower=(flags[i]&LOWER)!=0;
            if((covered&(lower?2:1))!=0)continue;
            boolean atJoint=(flags[i]&JOINT)!=0,rotated=lower!=upper;
            if(capture!=null)capture.vertex(atJoint,rotated);
            var rotation=Float.isNaN(pivot)?null:atJoint?seam:rotated?joint:null;
            int k=i*8;
            p.set(data[k]-centre,data[k+1],data[k+2]);
            n.set(data[k+5],data[k+6],data[k+7]);
            if(rotation!=null){
                p.y-=pivot;rotation.transform(p);p.y+=pivot;rotation.transform(n);
            }
            submit(pose,out,color,overlay,light,p.x,p.y,p.z,data[k+3],data[k+4],n.x,n.y,n.z);
        }
    }
    public interface PixelVertex {
        float x();float y();float z();float u();float v();float nx();float ny();float nz();
    }
    public interface PixelQuad { List<? extends PixelVertex> vertices(); }
    /** Explicitly deformed shoulder triangles already carry their face normals.
     * Retain the caller's diagnostic quads without repacking another array. */
    public static int drawPixels(List<? extends PixelQuad> quads,PoseStack.Pose pose,VertexConsumer out,
                                 int color,int overlay,int light){
        int count=0;
        for(var quad:quads)for(var v:quad.vertices()){
            submit(pose,out,color,overlay,light,v.x()/16,v.y()/16,v.z()/16,v.u(),v.v(),v.nx(),v.ny(),v.nz());
            count++;
        }
        return count;
    }
    private static void submit(PoseStack.Pose pose,VertexConsumer out,int color,int overlay,int light,
                               float x,float y,float z,float u,float v,float nx,float ny,float nz){
        out.addVertex(pose,x,y,z).setColor(color).setUv(u,v).setOverlay(overlay).setLight(light).setNormal(pose,nx,ny,nz);
    }
    private static List<float[]> clip(List<float[]> input,float pivot,boolean lower){
        List<float[]> out=new ArrayList<>();var previous=input.getLast();boolean previousIn=lower?previous[1]>=pivot:previous[1]<=pivot;
        for(var current:input){boolean inside=lower?current[1]>=pivot:current[1]<=pivot;
            if(inside!=previousIn&&previous[1]!=pivot&&current[1]!=pivot){float t=(pivot-previous[1])/(current[1]-previous[1]);var vertex=new float[8];for(int k=0;k<8;k++)vertex[k]=previous[k]+t*(current[k]-previous[k]);vertex[1]=pivot;out.add(vertex);}
            if(inside)out.add(current);previous=current;previousIn=inside;
        }return out;
    }
    private static final class Collector implements VertexConsumer {
        final List<float[]> vertices=new ArrayList<>();private float[] current;
        public VertexConsumer addVertex(float x,float y,float z){current=new float[]{x,y,z,0,0,0,0,0};vertices.add(current);return this;}
        public VertexConsumer setUv(float u,float v){current[3]=u;current[4]=v;return this;}
        public VertexConsumer setNormal(float x,float y,float z){current[5]=x;current[6]=y;current[7]=z;return this;}
        public VertexConsumer setColor(int r,int g,int b,int a){return this;}
        public VertexConsumer setUv1(int u,int v){return this;}
        public VertexConsumer setUv2(int u,int v){return this;}
    }
}
