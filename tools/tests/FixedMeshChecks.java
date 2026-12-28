package com.atlanticpho.destiny2mod.client.sanctuary;

import com.atlanticpho.destiny2mod.client.render.FixedMesh;
import com.google.gson.Gson;
import com.mojang.blaze3d.vertex.*;
import java.nio.file.*;
import java.util.*;
import java.util.function.Consumer;
import org.joml.Vector3f;
import org.joml.Vector4f;

/** Compare the packed NEW_ENTITY stream, not just rendered bounds or counts. */
public final class FixedMeshChecks {
    private static final int COLOR=0xc17fb228, OVERLAY=0x10427121, LIGHT=0x00f00030;
    private static final Gson gson=new Gson();
    private static final PoseStack pose=new PoseStack();
    private static final ByteBufferBuilder a=new ByteBufferBuilder(4096),b=new ByteBufferBuilder(4096);
    private static long corners;
    private static int passes;
    public static void compare(String name,VertexFormat.Mode mode,Consumer<VertexConsumer> before,Consumer<VertexConsumer> after){
        var left=new BufferBuilder(a,mode,DefaultVertexFormat.NEW_ENTITY);
        var right=new BufferBuilder(b,mode,DefaultVertexFormat.NEW_ENTITY);
        before.accept(left);after.accept(right);
        try(var l=left.build();var r=right.build()){
            if(l==null&&r==null)return;
            if(l==null||r==null||!l.drawState().equals(r.drawState()))throw new AssertionError(name+" draw state");
            var x=l.vertexBuffer();var y=r.vertexBuffer();
            int stride=l.drawState().format().getVertexSize();
            if(stride!=36)throw new AssertionError("unexpected ABI");
            // Last byte of a NEW_ENTITY normal is unused padding.
            for(int k=0;k<x.remaining();k++)if(k%stride!=35&&x.get(k)!=y.get(k))
                throw new AssertionError(name+" vertex="+k/stride+" byte="+k%stride+" "+x.get(k)+" / "+y.get(k));
            corners+=l.drawState().vertexCount();passes++;
        }finally{a.clear();b.clear();}
    }
    record Armor(Batch[] batches){}
    record Batch(float[] vertices){}
    static void original(VertexConsumer out,float[] v,int i,int color){
        out.addVertex(pose.last(),v[i],v[i+1],v[i+2]).setColor(color).setUv(v[i+3],v[i+4])
            .setOverlay(OVERLAY).setLight(LIGHT).setNormal(pose.last(),v[i+5],v[i+6],v[i+7]);
    }
    static int armor(Path root)throws Exception{
        int count=0;
        try(var paths=Files.walk(root.resolve("armor_models"))){
            for(var p:paths.filter(x->x.toString().endsWith(".json")).toList()){
                var model=gson.fromJson(Files.readString(p),Armor.class);
                for(var row:model.batches){
                    var v=row.vertices;
                    var mesh=FixedMesh.quads(v);
                    compare(p.toString(),VertexFormat.Mode.QUADS,out->{
                        for(int i=0;i<v.length;i+=8)original(out,v,i,COLOR);
                    },out->mesh.draw(pose.last(),out,COLOR,OVERLAY,LIGHT));
                }
                count++;
            }
        }
        return count;
    }
    record Geometry(Bone[] bones){}
    record Bone(Poly poly_mesh){}
    record Poly(double[] positions,double[] normals,double[] uvs,double[][][] polys){}
    static int npcs(Path root)throws Exception{
        int count=0;
        try(var paths=Files.list(root.resolve("geo/npc"))){
            for(var p:paths.filter(x->x.toString().endsWith(".geo.json")).toList()){
                var obj=com.google.gson.JsonParser.parseString(Files.readString(p)).getAsJsonObject();
                var geo=gson.fromJson(obj.getAsJsonArray("minecraft:geometry").get(0),Geometry.class);
                for(var bone:geo.bones){
                    var m=bone.poly_mesh;
                    if(m==null||m.polys.length==0)continue;
                    var cube=NpcMeshFactory.bake(m.positions,m.normals,m.uvs,m.polys);
                    if(cube.quads().length!=m.polys.length)throw new AssertionError("Gecko face count "+p);
                    for(int f=0;f<m.polys.length;f++)for(int j=0;j<4;j++){
                        var v=cube.quads()[f].vertices()[j];var corner=m.polys[f][j];
                        int i=(int)corner[0]*3,t=(int)corner[2]*2;
                        if(v.position().x!=(float)m.positions[i]||v.position().y!=(float)m.positions[i+1]
                                ||v.position().z!=(float)m.positions[i+2]||v.texU()!=(float)m.uvs[t]
                                ||v.texV()!=(float)m.uvs[t+1])throw new AssertionError("Gecko vertex "+p);
                    }
                    var mesh=((NpcMeshFactory.Surface)cube.quads()[0].vertices()[0].position()).mesh;
                    boolean smooth=Arrays.stream(m.polys).anyMatch(f->f[0][1]!=f[1][1]||f[0][1]!=f[2][1]||f[0][1]!=f[3][1]);
                    compare(p.toString(),VertexFormat.Mode.QUADS,out->{
                        var point=new Vector3f();var n=new Vector3f();var flat=new Vector4f();
                        for(var face:m.polys)for(var c:face){
                            int i=(int)c[0]*3,j=(int)c[1]*3,t=(int)c[2]*2;
                            point.set((float)m.positions[i],(float)m.positions[i+1],(float)m.positions[i+2]);
                            n.set((float)m.normals[j],(float)m.normals[j+1],(float)m.normals[j+2]);
                            pose.last().normal().transform(n);
                            if(smooth){pose.last().pose().transformPosition(point);n.normalize();}
                            else {pose.last().pose().transform(flat.set(point,1));point.set(flat.x,flat.y,flat.z);}
                            out.addVertex(point.x,point.y,point.z,COLOR,(float)m.uvs[t],(float)m.uvs[t+1],OVERLAY,LIGHT,n.x,n.y,n.z);
                        }
                    },out->mesh.draw(pose.last(),out,COLOR,OVERLAY,LIGHT));
                }
                count++;
            }
        }
        return count;
    }
    record Vehicle(float[][] vertices,int[][] triangles) implements FixedMesh.TriangleInput {}
    static void vehicle(Path root)throws Exception{
        var model=gson.fromJson(Files.readString(root.resolve("models/sparrow/wayfarer_zero.json")),Vehicle.class);
        var mesh=FixedMesh.triangles(new Vehicle[]{model},0,1);
        var paint=new int[model.vertices.length+23];
        for(int i=0;i<paint.length;i++)paint[i]=i*337;
        try(var sample=mesh.pose(pose.last())){
            for(int pass=0;pass<3;pass++){
                int light=pass==1?0xf000f0:LIGHT;
                var tint=pass==0?null:paint;
                compare("vehicle",VertexFormat.Mode.TRIANGLES,out->{
                    for(var f:model.triangles)for(int i:f){
                        var v=model.vertices[i];
                        out.addVertex(pose.last(),v[0],v[1],v[2]).setColor(tint==null?-1:tint[23+i]).setUv(v[6],v[7])
                            .setOverlay(OVERLAY).setLight(light).setNormal(pose.last(),v[3],v[4],v[5]);
                    }
                },out->sample.emit(out,tint,23,-1,OVERLAY,light));
            }
        }
    }
    /** Paired CPU measurements only. Same two passes, NEW_ENTITY format and storage. */
    static long timeVehicle(Vehicle src,FixedMesh mesh,boolean indexed){
        long t=System.nanoTime();
        try(var frame=indexed?mesh.pose(pose.last()):null){
            for(int pass=0;pass<2;pass++){
                var out=new BufferBuilder(a,VertexFormat.Mode.TRIANGLES,DefaultVertexFormat.NEW_ENTITY);
                int light=pass==0?LIGHT:0xf000f0;
                if(indexed)frame.emit(out,-1,OVERLAY,light);
                else for(var f:src.triangles)for(int i:f){
                    var v=src.vertices[i];
                    out.addVertex(pose.last(),v[0],v[1],v[2]).setColor(-1).setUv(v[6],v[7])
                        .setOverlay(OVERLAY).setLight(light).setNormal(pose.last(),v[3],v[4],v[5]);
                }
                try(var data=out.buildOrThrow()){
                    if(data.drawState().vertexCount()!=mesh.cornerCount())throw new AssertionError("benchmark geometry");
                }
                a.clear();
            }
        }
        return System.nanoTime()-t;
    }
    static void measure(Path root)throws Exception{
        var model=gson.fromJson(Files.readString(root.resolve("models/sparrow/wayfarer_zero.json")),Vehicle.class);
        var mesh=FixedMesh.triangles(new Vehicle[]{model},0,1);
        long[][] samples=new long[2][101];
        for(int i=-60;i<101;i++){
            for(int j=0;j<2;j++){
                int path=(i+j)&1;
                long duration=timeVehicle(model,mesh,path==1);
                if(i>=0)samples[path][i]=duration;
            }
        }
        for(var row:samples)Arrays.sort(row);
        System.out.printf(Locale.ROOT,"CPU only, two passes, 101 pairs: old median %.3f ms p95 %.3f ms, indexed median %.3f ms p95 %.3f ms%n",
            samples[0][50]/1e6,samples[0][95]/1e6,samples[1][50]/1e6,samples[1][95]/1e6);
    }
    static void specialty(){
        var rest=new float[32];
        var cloth=rest.clone();
        for(int i=0;i<4;i++){cloth[8*i]=i;cloth[8*i+5]=i;cloth[8*i+6]=1;}
        var q=FixedMesh.quads(rest);
        try(var outer=q.surface(pose.last(),cloth)){
            try(var inner=q.pose(pose.last())){}
            compare("cloth",VertexFormat.Mode.QUADS,out->{for(int i=0;i<4;i++)original(out,cloth,i*8,COLOR);},
                out->outer.emit(out,COLOR,OVERLAY,LIGHT));
        }
        var prop=new float[27];
        for(int k=0;k<3;k++){prop[9*k]=k;prop[9*k+7]=1;prop[9*k+8]=0x772211+k;}
        compare("prop",VertexFormat.Mode.QUADS,out->{for(int i=0;i<4;i++){int k=Math.min(i,2)*9;original(out,prop,k,0xff000000|(int)prop[k+8]);}},
            out->FixedMesh.prop(prop).draw(pose.last(),out,-1,OVERLAY,LIGHT));
        var strip=new float[20];int[] colors={1,2,3,4};
        compare("strip",VertexFormat.Mode.QUADS,out->{
            for(int i=0;i<4;i++)out.addVertex(pose.last().pose(),0,0,0).setColor(colors[i]).setUv(0,0).setOverlay(OVERLAY).setLight(LIGHT).setNormal(0,0,1);
        },out->{try(var mesh=FixedMesh.strips(strip,colors).strips(pose.last().pose())){mesh.emit(out,-1,OVERLAY,LIGHT);}});
    }
    public static void main(String[] args)throws Exception{
        Path root=Path.of(args[0]);
        pose.translate(.124,-.97,.213);
        pose.mulPose(new org.joml.Quaternionf().rotationXYZ(.24f,-.35f,.72f));
        pose.scale(-1.2f,.73f,1.12f);
        try{
            measure(root);
            specialty();
            vehicle(root);
            int armors=armor(root),npcs=npcs(root);
            System.out.printf("PASS armor=%d npc=%d passes=%d corners=%d%n",armors,npcs,passes,corners);
        }finally{a.close();b.close();}
    }
}
