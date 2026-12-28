package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.sanctuary.FixedMeshChecks;
import com.atlanticpho.destiny2mod.client.render.armor.ArmorArtAssets;
import com.google.gson.Gson;
import com.mojang.blaze3d.vertex.*;
import java.nio.file.*;
import java.util.*;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class DynamicMeshChecks {
    record Entry(String kind,String model){}
    record Collection(Part[] parts){}
    record Layer(int[][] triangles,String texture){}
    record Part(float[][] vertices,int[][] triangles,boolean eye,Layer[] layers) implements FixedMesh.TriangleInput {}
    record Armor(Batch[] batches){}
    record Batch(String segment,String cloth,float[] vertices,int[] cell,float[] weights){}
    static final Gson gson=new Gson();
    static final PoseStack stack=new PoseStack();
    static final Matrix4f[] transforms=new Matrix4f[13];
    static final Matrix3f[] normals=new Matrix3f[13];
    static int ghosts,eyeCorners,corners,cloth,cowl,quadVertices;
    static int snorm(float v){return Math.round(Math.clamp(v,-1,1)*32767);}
    static void check(boolean pass,String name){if(!pass)throw new AssertionError(name);}
    static void layer(Part part,int[][] order,boolean eye,boolean generalist,int offset,
                      FixedMesh.Frame frame,FixedMesh.Range range,int[] colors){
        int threshold=0x135a,light=0x800030;
        FixedMeshChecks.compare("Ghost",VertexFormat.Mode.TRIANGLES,out->{
            var p=new Vector3f();var n=new Vector3f();var t=new Vector3f();
            for(var face:order)for(int i:face){
                var v=part.vertices[i];int bone=(int)v[8];
                transforms[bone].transformPosition(p.set(v[0],v[1],v[2]));
                normals[bone].transform(n.set(v[3],v[4],v[5])).normalize();
                var target=out.addVertex(stack.last(),p.y,p.z,p.x);
                if(eye){
                    normals[bone].transform(t.set(v[9],v[10],v[11]));
                    if(generalist)t.normalize();
                    stack.last().normal().transform(t.set(t.y,t.z,t.x)).normalize();
                    target.setColor(threshold>>8,threshold&255,255,255).setUv(v[6],v[7])
                          .setUv1(snorm(t.x),snorm(t.y)).setUv2(snorm(t.z),snorm(v[12]));
                    eyeCorners++;
                }else target.setColor(colors[offset+i]).setUv(v[6],v[7]).setOverlay(0xa0000).setLight(light);
                target.setNormal(stack.last(),n.y,n.z,n.x);
                corners++;
            }
        },out->{
            if(eye)frame.eye(out,range,threshold);
            else frame.emit(out,colors,0,-1,0xa0000,light,range);
        });
    }
    static long measure(ByteBufferBuilder memory,Part[] parts,FixedMesh.RigidSkin skin,FixedMesh.Range[] ranges,int[] paint,boolean indexed){
        var p=new Vector3f();var n=new Vector3f();
        long start=System.nanoTime();
        try(var frame=indexed?skin.pose(stack.last(),transforms,normals,false):null){
            for(int pass=0;pass<2;pass++){
                var out=new BufferBuilder(memory,VertexFormat.Mode.TRIANGLES,DefaultVertexFormat.NEW_ENTITY);
                for(int j=0,offset=0;j<parts.length;j++){
                    Part part=parts[j];
                    if(part.eye){offset+=part.vertices.length;continue;}
                    if(indexed)frame.emit(out,paint,0,-1,0xa0000,0x800030,ranges[j]);
                    else for(var tri:part.triangles)for(int index:tri){
                        var v=part.vertices[index];int bone=(int)v[8];
                        transforms[bone].transformPosition(p.set(v[0],v[1],v[2]));
                        normals[bone].transform(n.set(v[3],v[4],v[5])).normalize();
                        out.addVertex(stack.last(),p.y,p.z,p.x).setColor(paint[offset+index]).setUv(v[6],v[7])
                            .setOverlay(0xa0000).setLight(0x800030).setNormal(stack.last(),n.y,n.z,n.x);
                    }
                    offset+=part.vertices.length;
                }
                try(var data=out.buildOrThrow()){check(data.drawState().vertexCount()>0,"benchmark vertices");}
                memory.clear();
            }
        }
        return System.nanoTime()-start;
    }
    static void benchmark(Part[] parts,String model){
        var skin=new FixedMesh.RigidSkin(parts);
        int[] colors=new int[Arrays.stream(parts).mapToInt(p->p.vertices.length).sum()];
        Arrays.setAll(colors,i->i*1879981);
        var ranges=new FixedMesh.Range[parts.length];
        int count=0;
        for(int j=0;j<parts.length;j++){
            ranges[j]=new FixedMesh.Range(count,3*parts[j].triangles.length);
            count+=ranges[j].count();
        }
        long[][] times=new long[2][101];
        try(var memory=new ByteBufferBuilder(4096)){
            for(int i=-100;i<101;i++)for(int j=0;j<2;j++){
                int method=(i+j)&1;
                long elapsed=measure(memory,parts,skin,ranges,colors,method==1);
                if(i>=0)times[method][i]=elapsed;
            }
        }
        for(var row:times)Arrays.sort(row);
        System.out.printf(Locale.ROOT,"Ghost shell base + reflection CPU only, %s, 101 pairs, old median %.3f ms p95 %.3f ms, shared median %.3f ms p95 %.3f ms%n",
            model,times[0][50]/1e6,times[0][95]/1e6,times[1][50]/1e6,times[1][95]/1e6);
    }
    static void ghost(Part[] parts,boolean generalist){
        var skin=new FixedMesh.RigidSkin(parts);
        int[] colors=new int[Arrays.stream(parts).mapToInt(p->p.vertices.length).sum()];
        for(int i=0;i<colors.length;i++)colors[i]=i*178341;
        if(generalist)check(skin.tangentCount()==35,"default tangents");
        var min=new Vector3f(Float.POSITIVE_INFINITY);var max=new Vector3f(Float.NEGATIVE_INFINITY);
        skin.bounds(transforms,min,max);
        var lo=new Vector3f(Float.POSITIVE_INFINITY);var hi=new Vector3f(Float.NEGATIVE_INFINITY);
        try(var frame=skin.pose(stack.last(),transforms,normals,generalist)){
            int start=0,offset=0;
            for(var p:parts){
                for(var v:p.vertices){
                    var point=transforms[(int)v[8]].transformPosition(new Vector3f(v[0],v[1],v[2]));
                    lo.min(point);hi.max(point);
                }
                layer(p,p.triangles,p.eye,generalist,offset,frame,new FixedMesh.Range(start,3*p.triangles.length),colors);
                if(generalist)for(var extra:p.layers)layer(p,extra.triangles,extra.texture.equals("generalist_eye"),
                    true,offset,frame,FixedMesh.Range.layer(extra.triangles),colors);
                start+=3*p.triangles.length;offset+=p.vertices.length;
            }
        }
        check(lo.equals(min)&&hi.equals(max),"thumbnail bounds");
        ghosts++;
    }
    static Vector3f edge(float[] a,int k,int d){
        return new Vector3f(a[k+d]-a[k],a[k+d+1]-a[k+1],a[k+d+2]-a[k+2]);
    }
    static void referenceNormals(float[] v,float[] rest){
        for(int k=0;k<v.length;k+=32){
            var n=edge(v,k,8).cross(edge(v,k,16));
            if(n.lengthSquared()<1e-12f)continue;
            float sign=edge(rest,k,8).cross(edge(rest,k,16)).dot(rest[k+5],rest[k+6],rest[k+7])<0?-1:1;
            n.normalize().mul(sign);
            for(int j=0;j<4;j++){int at=k+j*8+5;v[at]=n.x;v[at+1]=n.y;v[at+2]=n.z;}
        }
    }
    static void surface(Batch b){
        boolean hood="cowl".equals(b.segment);
        if(!hood&&(b.cloth==null||b.cloth.isEmpty()))return;
        var batch=new ArmorArtAssets.Batch("body",b.segment,b.vertices,b.cloth==null?"":b.cloth,b.cell,b.weights);
        var output=batch.skin().output();
        var delta=new Vector3f[hood?0:Arrays.stream(b.cell).max().orElse(0)+1];
        var inverse=new Matrix4f(stack.last().pose()).invert();
        for(int sample=0;sample<3;sample++){
            float[] v=b.vertices.clone(),actual;
            if(hood){
                for(int i=0;i<v.length;i+=8){
                    float y=24-v[i+1]*16,t=Math.clamp((y-23.5f)/2,0,1);
                    var p=new Vector3f(v[i],v[i+1],v[i+2]);
                    var body=new Vector3f(p).mulPosition(transforms[0]);
                    body.lerp(p.mulPosition(transforms[1+sample]),t).mulPosition(inverse);
                    v[i]=body.x;v[i+1]=body.y;v[i+2]=body.z;
                }
                actual=output.blend(transforms[0],transforms[1+sample],inverse);
            }else{
                for(int i=0;i<delta.length;i++)delta[i]=new Vector3f(.003f*i,.023f*sample,-.008f*i*sample);
                for(int i=0;i<v.length;i+=8)for(int j=0;j<4;j++){
                    var d=delta[b.cell[(b.cell.length==4?0:i/2)+j]];float w=b.weights[i/2+j];
                    v[i]+=w*d.x;v[i+1]+=w*d.y;v[i+2]+=w*d.z;
                }
                actual=output.cage(delta,sample);
                check(actual==output.cage(delta,sample),"pass reuse");
            }
            referenceNormals(v,b.vertices);
            check(Arrays.equals(v,actual),"surface "+b.segment+" at "+Arrays.mismatch(v,actual));
            quadVertices+=v.length/8;
        }
        if(hood)cowl++;else cloth++;
    }
    static void pixels(){
        var rest=new float[8*300];
        var random=new Random(604);
        for(int i=0;i<rest.length;i++)rest[i]=random.nextFloat()-.5f;
        var geom=rest.clone();for(int i=0;i<geom.length;i+=8){geom[i]+=.13f;geom[i+5]-=.07f;}
        var order=new int[900];Arrays.setAll(order,i->random.nextInt(300));
        var mesh=FixedMesh.pixelTriangles(rest,order);
        var bounds=new DynamicMesh.Bounds(-.5f,-.5f,-.5f,1,1,1);
        try(var frame=mesh.pixels(stack.last(),geom)){
            for(int mode:new int[]{0,1,2})for(boolean flip:new boolean[]{true,false}){
                FixedMeshChecks.compare("pixels",VertexFormat.Mode.TRIANGLES,out->{
                    for(int index:order){
                        int k=8*index;
                        var p=stack.last().pose().transformPosition(new Vector3f(geom[k]/16,geom[k+1]/16,geom[k+2]/16));
                        var n=stack.last().normal().transform(new Vector3f(geom[k+5],geom[k+6],geom[k+7]));
                        float r=mode==0?.6f:mode==1?rest[k+3]:rest[k]+.5f;
                        float g=mode==0?.3f:mode==1?rest[k+4]:rest[k+1]+.5f;
                        float b=mode==0?.2f:mode==1?.5f:rest[k+2]+.5f;
                        out.addVertex(p.x,p.y,p.z).setColor(r,g,b,.9f).setUv(rest[k+3],flip?1-rest[k+4]:rest[k+4])
                            .setOverlay(1).setLight(2).setNormal(n.x,n.y,n.z);
                    }
                },out->frame.emitPixels(out,2,1,.6f,.3f,.2f,.9f,mode,flip,false,bounds));
            }
        }
    }
    public static void main(String[] args)throws Exception{
        Path root=Path.of(args[0]);
        for(int i=0;i<13;i++){
            transforms[i]=new Matrix4f().translation(.2f*i,.3f,-.1f).rotateXYZ(.3f,.17f*i,.56f).scale(.8f,1.32f,.54f);
            normals[i]=new Matrix3f(transforms[i]).invert().transpose();
        }
        stack.mulPose(new org.joml.Quaternionf().rotationXYZ(.11f,.42f,.67f));
        stack.scale(-1.11f,.67f,1.33f);
        pixels();
        ghost(new Part[]{gson.fromJson(Files.readString(root.resolve("models/ghost/generalist.json")),Part.class)},true);
        for(var e:gson.fromJson(Files.readString(root.resolve("collections/catalogue.json")),Entry[].class)){
            if(!"ghost".equals(e.kind))continue;
            var parts=gson.fromJson(Files.readString(root.resolve(e.model.split(":")[1])),Collection.class).parts;
            if(ghosts==1)benchmark(parts,e.model);
            ghost(parts,false);
        }
        try(var paths=Files.walk(root.resolve("armor_models"))){
            for(var path:paths.filter(p->p.toString().endsWith(".json")).toList())
                for(var b:gson.fromJson(Files.readString(path),Armor.class).batches)surface(b);
        }
        check(ghosts>1&&eyeCorners>0&&cloth>0,"coverage");
        System.out.printf("PASS ghosts=%d corners=%d eye=%d cage batches=%d cowls=%d deformed vertices=%d pixel corners=5400%n",
            ghosts,corners,eyeCorners,cloth,cowl,quadVertices);
    }
}
