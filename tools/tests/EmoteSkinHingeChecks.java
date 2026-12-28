package com.atlanticpho.destiny2mod.client.mobility;

import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Direction;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Render the real split skin mesh into a CPU consumer across both shipped
 * Seismic clips. Check the seam, unchanged endpoints, UVs and unit normals. */
public final class EmoteSkinHingeChecks {
    private static int checks;
    private static float oldMaximumGap;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static final class Vertices implements VertexConsumer {
        final List<float[]> rows=new ArrayList<>();float[] row;
        public VertexConsumer addVertex(float x,float y,float z){row=new float[]{x,y,z,0,0,0,0,0};rows.add(row);return this;}
        public VertexConsumer setUv(float u,float v){row[3]=u;row[4]=v;return this;}
        public VertexConsumer setNormal(float x,float y,float z){row[5]=x;row[6]=y;row[7]=z;return this;}
        public VertexConsumer setColor(int r,int g,int b,int a){return this;}
        public VertexConsumer setUv1(int u,int v){return this;}
        public VertexConsumer setUv2(int u,int v){return this;}
    }
    @SuppressWarnings("unchecked") public static void main(String[] args)throws Exception {
        var field=EmoteSkinParts.class.getDeclaredField("BENDS");field.setAccessible(true);
        var bends=(Map<ModelPart,Object>)field.get(null);
        var type=Class.forName(EmoteSkinParts.class.getName()+"$Bend");
        var constructor=type.getDeclaredConstructor(float.class,Quaternionf.class,Quaternionf.class,boolean.class);constructor.setAccessible(true);
        var cube=new ModelPart.Cube(16,16,-4,0,-2,8,12,4,0,0,0,false,64,64,EnumSet.allOf(Direction.class));
        var body=new ModelPart(List.of(cube),Map.of());float pivot=.375f;
        List<float[]> referenceUv=null;
        for(String file:new String[]{"native_245048_seismic_strike_a6a7.json","native_245048_seismic_strike_a831.json"}){
            var clip=GuardianMotionClips.parse(JsonParser.parseString(Files.readString(Path.of(args[0],file))).getAsJsonObject());
            for(float time=0;time<=clip.length();time+=.5f){
                var angles=clip.sample("torso.joint_rotation",time);check(angles!=null,"source waist track missing");float rad=(float)Math.PI/180;
                var rotation=new Quaternionf().rotationZYX(angles[2]*rad,angles[1]*rad,angles[0]*rad);
                if(Math.abs(rotation.x)+Math.abs(rotation.y)+Math.abs(rotation.z)<.0001f)continue;
                var seam=new Quaternionf().slerp(rotation,.5f);bends.put(body,constructor.newInstance(pivot,rotation,seam,true));
                var vertices=new Vertices();check(EmoteSkinParts.render(body,new PoseStack(),vertices,0,0,-1),"actual joined renderer must consume source pose");
                check(vertices.rows.size()==40,"cube remains ten clipped quads, no extra cover geometry");
                for(float x:new float[]{-.25f,.25f})for(float z:new float[]{-.125f,.125f}){
                    var original=new Vector3f(x,0,z);var shared=seam.transform(new Vector3f(original)).add(0,pivot,0);
                    long count=vertices.rows.stream().filter(v->new Vector3f(v[0],v[1],v[2]).distance(shared)<1e-6f).count();
                    check(count==4,"both halves and adjoining side faces must share one waist corner");
                    oldMaximumGap=Math.max(oldMaximumGap,rotation.transform(new Vector3f(original)).distance(original));
                    for(float y:new float[]{0,.75f}){
                        var endpoint=new Vector3f(x,y-pivot,z);if(y<pivot)rotation.transform(endpoint);endpoint.y+=pivot;
                        check(vertices.rows.stream().anyMatch(v->new Vector3f(v[0],v[1],v[2]).distance(endpoint)<1e-6f),"original rigid endpoint moved");
                    }
                }
                if(referenceUv==null)referenceUv=vertices.rows.stream().map(v->new float[]{v[3],v[4]}).toList();
                for(int i=0;i<vertices.rows.size();i++){
                    var v=vertices.rows.get(i);check(v[3]==referenceUv.get(i)[0]&&v[4]==referenceUv.get(i)[1],"source skin UV changed across motion");
                    check(Math.abs(new Vector3f(v[5],v[6],v[7]).length()-1)<1e-5f,"deformed normal must remain unit length");
                }
            }
        }
        check(oldMaximumGap>.01f,"negative control: old independent ring must reproduce a visible source-pose gap");
        bends.clear();System.out.println("PASS "+checks+" actual skin checks; old maximum waist gap="+oldMaximumGap+" blocks; joined seam gap < 1e-6 blocks");
    }
}
