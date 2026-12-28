package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Resource-owned, ordered entity geometry. Positions and normals have separate
 * indices: sharing a position must not weld a UV seam or a hard edge. Meshes
 * never retain a consumer, pose, material selection or entity.
 */
public final class FixedMesh {
    private enum Normal { POSE, SMOOTH, FACE, SCREEN, PIXELS }
    private final float[] positions,normals,uv;
    private final int[] points,directions,corners,colors;
    private final int count,stride;
    private final Normal mode;

    private FixedMesh(float[] positions,float[] normals,float[] uv,int[] points,int[] directions,
                      int[] corners,int[] colors,int count,int stride,Normal mode){
        this.positions=positions;
        this.normals=normals;
        this.uv=uv;
        this.points=points;
        this.directions=directions;
        this.corners=corners;
        this.colors=colors;
        this.count=count;
        this.stride=stride;
        this.mode=mode;
    }

    // Interleaved xyz, uv, normal. Keep the existing source array for cloth,
    // sockets and skill surface readers. No second expanded vertex array.
    static FixedMesh pixelTriangles(float[] data,int[] indices){
        return new FixedMesh(data,data,data,null,null,indices,null,data.length/8,8,Normal.PIXELS);
    }

    public static FixedMesh triangles(float[] data){
        if(data.length%24!=0)throw new IllegalArgumentException("Incomplete triangle");
        return interleaved(data);
    }
    public static FixedMesh quads(float[] data){
        if(data.length%32!=0)throw new IllegalArgumentException("Incomplete entity quad");
        return interleaved(data);
    }
    public FixedMesh withUV(float[] coordinates){
        return new FixedMesh(positions,normals,coordinates,points,directions,corners,colors,count,stride,mode);
    }
    private static FixedMesh interleaved(float[] data){
        int count=data.length/8;
        return new FixedMesh(data,data,data,links(data,0),links(data,5),null,null,count,8,Normal.POSE);
    }

    // First occurrence in input order. Exact float bits only, including signed zero.
    private static int[] links(float[] data,int offset){
        int count=data.length/8;
        if(count<4)return null;
        int[] table=new int[Integer.highestOneBit(count-1)<<2];
        int[] result=new int[count];
        int duplicates=0;
        for(int i=0;i<count;i++){
            int base=8*i+offset;
            int x=Float.floatToRawIntBits(data[base]);
            int y=Float.floatToRawIntBits(data[base+1]);
            int z=Float.floatToRawIntBits(data[base+2]);
            int hash=31*(31*x+y)+z;
            hash=(hash^(hash>>>16))*0x9e3779b9;
            int slot=(hash^(hash>>>16))&(table.length-1);
            while(table[slot]!=0){
                int k=(table[slot]-1)*8+offset;
                if(Float.floatToRawIntBits(data[k])==x&&Float.floatToRawIntBits(data[k+1])==y
                        &&Float.floatToRawIntBits(data[k+2])==z)break;
                slot=(slot+1)&(table.length-1);
            }
            if(table[slot]==0)table[slot]=i+1;
            else duplicates++;
            result[i]=table[slot]-1;
        }
        return duplicates==0?null:result;
    }

    public interface TriangleInput {
        float[][] vertices();
        int[][] triangles();
    }

    /** Concatenate only adjacent charts with identical pass materials. Preserve
     * the original paint address and triangle order across part boundaries. */
    public static FixedMesh triangles(TriangleInput[] source,int first,int end){
        int vertices=0,faces=0;
        for(int p=first;p<end;p++){
            vertices=Math.addExact(vertices,source[p].vertices().length);
            faces=Math.addExact(faces,source[p].triangles().length);
        }
        float[] data=new float[Math.multiplyExact(vertices,8)];
        int[] indices=new int[Math.multiplyExact(faces,3)];
        int start=0,k=0;
        for(int p=first;p<end;p++){
            var part=source[p];
            int offset=start*8;
            for(var v:part.vertices()){
                System.arraycopy(v,0,data,offset,3);
                System.arraycopy(v,6,data,offset+3,2);
                System.arraycopy(v,3,data,offset+5,3);
                offset+=8;
            }
            for(var face:part.triangles()){
                if(face.length!=3)throw new IllegalArgumentException("Incomplete triangle");
                for(int i:face)indices[k++]=start+java.util.Objects.checkIndex(i,part.vertices().length);
            }
            start+=part.vertices().length;
        }
        return indexedTriangles(data,indices);
    }

    /** Takes ownership of xyz/uv/normal vertices and ordered triangle indices. */
    public static FixedMesh indexedTriangles(float[] data,int[] indices){
        return new FixedMesh(data,data,data,null,null,indices,null,data.length/8,8,Normal.POSE);
    }

    /** Bone-local vertices use the source's cyclic axis convention. One frame
     * covers every material, including disconnected eye and reflection layers. */
    public static final class RigidSkin {
        private final FixedMesh mesh;
        private final int[] bones;
        private final int[] tangentIndex;
        private final float[] tangents;
        public RigidSkin(TriangleInput[] parts){
            mesh=triangles(parts,0,parts.length);
            int count=0;
            for(var part:parts)for(var v:part.vertices())if(v.length==13)count++;
            bones=new int[mesh.count];
            tangentIndex=count==0?null:new int[mesh.count];
            tangents=new float[4*count];
            int i=0,k=0;
            for(var part:parts)for(var v:part.vertices()){
                bones[i]=(int)v[8];
                if(v.length==13){
                    tangentIndex[i]=k/4;
                    System.arraycopy(v,9,tangents,k,4);k+=4;
                }else if(tangentIndex!=null)tangentIndex[i]=-1;
                i++;
            }
        }
        public int tangentCount(){return tangents.length/4;}
        /** Source-space bounds for the thumbnail's scale and pivot. */
        public void bounds(Matrix4f[] transforms,Vector3f min,Vector3f max){
            var point=new Vector3f();var data=mesh.positions;
            for(int i=0;i<bones.length;i++){
                int k=i*8;
                transforms[bones[i]].transformPosition(point.set(data[k],data[k+1],data[k+2]));
                min.min(point);max.max(point);
            }
        }
        public Frame pose(PoseStack.Pose pose,Matrix4f[] transforms,org.joml.Matrix3f[] normals,boolean normalizeTangent){
            Frame frame=POOL.get().acquire();
            try{
                frame.fillRigid(this,pose,transforms,normals,normalizeTangent);
                return frame;
            }catch(RuntimeException|Error e){frame.close();throw e;}
        }
    }

    /** A material range in the original order. Alternate layers may reference
     * the same vertex array without repeating the skin calculation. */
    public record Range(int first,int count,int[] alternate){
        public Range(int first,int count){this(first,count,null);}
        public static Range layer(int[][] triangles){
            int[] order=new int[Math.multiplyExact(3,triangles.length)];
            int k=0;
            for(var tri:triangles)for(int i:tri)order[k++]=i;
            return new Range(0,order.length,order);
        }
    }

    public static final class Chart implements AutoCloseable {
        private final FixedMesh geometry;
        private final ResourceLocation color,emission;
        private final int firstVertex;
        final ResidentEntityMesh resident;
        public Chart(FixedMesh geometry,ResourceLocation color,ResourceLocation emission,int firstVertex){
            this.geometry=geometry;
            this.color=color;
            this.emission=emission;
            this.firstVertex=firstVertex;
            resident=ResidentEntityMesh.trianglesInBlocks(geometry.positions,geometry.corners);
        }
        public ResourceLocation color(){return color;}
        public ResourceLocation emission(){return emission;}
        public int firstVertex(){return firstVertex;}
        public FixedMesh geometry(){return geometry;}
        public long bytes(){
            return (long)geometry.count*DefaultVertexFormat.NEW_ENTITY.getVertexSize()
                +(long)geometry.corners.length*com.mojang.blaze3d.vertex.VertexFormat.IndexType.least(geometry.count).bytes;
        }
        @Override public void close(){resident.close();}
    }

    /** Process a complete vehicle in source pass order. Do not interleave
     * emission with later opaque charts or move reflection ahead of emission. */
    public static void drawCharts(Chart[] charts,PoseStack.Pose pose,MultiBufferSource source,int light,
            int[] color,int[] emission,int[] reflected,ResourceLocation substrate){
        // Keep Iris entity IDs, tangent generation, wrapped captures, per-vertex
        // dye, mirrored poses and sortable transparency in their owning buffers.
        boolean local=color==null&&emission==null&&reflected==null
            &&source.getClass()==MultiBufferSource.BufferSource.class
            &&com.atlanticpho.destiny2mod.Destiny2Mod.USE_MESH_VBO
            &&SourceSwordMeshRender.similarity(pose.pose())
            &&SourceMeshDrawAttributes.effectiveFormat()==DefaultVertexFormat.NEW_ENTITY
            &&ResidentEntityShader.available(false)&&ResidentEntityShader.available(true)
            &&SourceMeshDrawAttributes.Stream.supported();
        var pool=POOL.get();
        var frames=pool.charts;
        pool.charts=null;
        if(frames==null||frames.length<charts.length)frames=new Frame[charts.length];
        try{
            for(int pass=0;pass<(reflected==null?2:3);pass++){
                for(int i=0;i<charts.length;i++){
                    Chart chart=charts[i];
                    if(pass==1&&chart.emission==null)continue;
                    var type=switch(pass){
                        case 0 -> MeshRenderTypes.entityCutoutTriangles(chart.color);
                        case 1 -> MeshRenderTypes.emissiveTriangles(chart.emission);
                        default -> MeshRenderTypes.entityTranslucentTriangles(substrate);
                    };
                    int[] palette=pass==0?color:pass==1?emission:reflected;
                    int packedLight=pass==1?LightTexture.FULL_BRIGHT:light;
                    var out=source.getBuffer(type);
                    if(local&&chart.geometry.corners.length>0&&out.getClass()==BufferBuilder.class){
                        var mesh=chart.resident.requestFixed();
                        if(mesh!=null){
                            // This custom chart is a shared, not fixed, vanilla batch.
                            // Finish only preceding vertices of the same material.
                            ((MultiBufferSource.BufferSource)source).endBatch(type);
                            if(SourceSwordMeshRender.drawChart(mesh,type,pose,packedLight,OverlayTexture.NO_OVERLAY))continue;
                            out=source.getBuffer(type);
                        }
                    }
                    if(frames[i]==null)frames[i]=chart.geometry.pose(pose);
                    frames[i].emit(out,palette,chart.firstVertex,-1,OverlayTexture.NO_OVERLAY,packedLight);
                }
            }
        }finally{
            for(int i=0;i<charts.length;i++)if(frames[i]!=null){frames[i].close();frames[i]=null;}
            pool.charts=frames;
        }
    }

    /** NPC attachments use a cutout QUADS type with the third corner repeated. */
    public static FixedMesh prop(float[] data){
        if(data.length%27!=0)throw new IllegalArgumentException("Incomplete attachment triangle");
        int count=data.length/9;
        int[] colors=new int[count],indices=new int[count/3*4];
        for(int i=0;i<count;i++)colors[i]=0xff000000|(int)data[i*9+8];
        for(int i=0;i<indices.length;i++)indices[i]=3*(i/4)+Math.min(2,i%4);
        return new FixedMesh(data,data,data,null,null,indices,colors,count,9,Normal.POSE);
    }

    /** NPC emissive charts use a constant post-transform normal. */
    public static FixedMesh strips(float[] xyzuv,int[] colors){
        if(xyzuv.length!=colors.length*5||colors.length%4!=0)throw new IllegalArgumentException("Bad emission strip");
        return new FixedMesh(xyzuv,null,xyzuv,null,null,null,colors,colors.length,5,Normal.SCREEN);
    }

    public static FixedMesh indexed(float[] positions,float[] normals,int[] points,int[] directions,float[] uv,boolean smooth){
        if(positions.length%3!=0||normals.length%3!=0||points.length!=directions.length||
                points.length%4!=0||uv.length!=points.length*2)throw new IllegalArgumentException("Bad entity mesh");
        for(int i=0;i<points.length;i++){
            java.util.Objects.checkIndex(points[i],positions.length/3);
            java.util.Objects.checkIndex(directions[i],normals.length/3);
        }
        return new FixedMesh(positions,normals,uv,points,directions,null,null,points.length,3,smooth?Normal.SMOOTH:Normal.FACE);
    }

    public int vertexCount(){return count;}
    public int cornerCount(){return corners==null?count:corners.length;}
    public void draw(PoseStack.Pose pose,VertexConsumer out,int color,int overlay,int light){
        try(var frame=pose(pose)){frame.emit(out,color,overlay,light);}
    }
    Frame pixels(PoseStack.Pose pose,float[] current){
        return transform(pose==null?null:pose.pose(),pose,current);
    }
    public Frame pose(PoseStack.Pose pose){return transform(pose.pose(),pose,null);}
    public Frame surface(PoseStack.Pose pose,float[] current){
        return transform(pose.pose(),pose,current==positions?null:current);
    }
    public Frame strips(Matrix4f pose){return transform(pose,null,null);}

    private Frame transform(Matrix4f matrix,PoseStack.Pose pose,float[] changed){
        Frame frame=POOL.get().acquire();
        try{
            frame.fill(this,matrix,pose,changed);
            return frame;
        }catch(RuntimeException|Error e){frame.close();throw e;}
    }

    // Nested material callbacks can draw another mesh. Only retain scratch
    // arrays at the thread's high-water mark, never an asset or posed object.
    static void releaseWorld(){POOL.remove();}
    private static final ThreadLocal<Pool> POOL=ThreadLocal.withInitial(Pool::new);
    private static final class Pool {
        Frame free;
        Frame[] charts;
        Frame acquire(){
            if(free==null)return new Frame(this);
            Frame f=free;free=f.next;f.next=null;return f;
        }
    }
    public static final class Frame implements AutoCloseable {
        private final Pool pool;
        private final Vector3f temp=new Vector3f();
        private Frame next;
        private FixedMesh mesh;
        private float[] transformed=new float[0],tex;
        private int[] points,directions;
        private int normalBase;
        private Frame(Pool pool){this.pool=pool;}
        private int[] tangentIndex;
        private int[] packed=new int[0];
        private static int snorm(float v){return Math.round(Math.clamp(v,-1,1)*32767);}
        private void fillRigid(RigidSkin skin,PoseStack.Pose pose,Matrix4f[] transforms,
                               org.joml.Matrix3f[] normals,boolean normalizeTangent){
            mesh=skin.mesh;tex=mesh.uv;normalBase=3*mesh.count;
            tangentIndex=skin.tangentIndex;
            if(transformed.length<normalBase*2)transformed=new float[normalBase*2];
            if(packed.length<skin.tangents.length)packed=new int[skin.tangents.length];
            var t=skin.tangents;
            for(int i=0;i<mesh.count;i++){
                int k=i*8,at=i*3,bone=skin.bones[i];
                temp.set(tex[k],tex[k+1],tex[k+2]);
                if(transforms!=null){
                    transforms[bone].transformPosition(temp);
                    temp.set(temp.y,temp.z,temp.x);
                }
                pose.pose().transformPosition(temp);
                transformed[at]=temp.x;transformed[at+1]=temp.y;transformed[at+2]=temp.z;
                at+=normalBase;
                temp.set(tex[k+5],tex[k+6],tex[k+7]);
                if(transforms!=null){
                    normals[bone].transform(temp).normalize();
                    temp.set(temp.y,temp.z,temp.x);
                }
                pose.transformNormal(temp.x,temp.y,temp.z,temp);
                transformed[at]=temp.x;transformed[at+1]=temp.y;transformed[at+2]=temp.z;
                if(tangentIndex==null||tangentIndex[i]<0)continue;
                int j=4*tangentIndex[i];
                normals[bone].transform(temp.set(t[j],t[j+1],t[j+2]));
                if(normalizeTangent)temp.normalize();
                pose.normal().transform(temp.set(temp.y,temp.z,temp.x)).normalize();
                packed[j]=snorm(temp.x);packed[j+1]=snorm(temp.y);packed[j+2]=snorm(temp.z);packed[j+3]=snorm(t[j+3]);
            }
        }
        public void eye(VertexConsumer out,Range range,int threshold){
            int[] order=range.alternate==null?mesh.corners:range.alternate;
            for(int c=range.first,end=c+range.count;c<end;c++){
                int i=order[c],p=i*3,n=normalBase+p,k=8*i,j=4*tangentIndex[i];
                out.addVertex(transformed[p],transformed[p+1],transformed[p+2])
                    .setColor(threshold>>8,threshold&255,255,255).setUv(tex[k+3],tex[k+4])
                    .setUv1(packed[j],packed[j+1]).setUv2(packed[j+2],packed[j+3])
                    .setNormal(transformed[n],transformed[n+1],transformed[n+2]);
            }
        }
        private void fill(FixedMesh m,Matrix4f matrix,PoseStack.Pose pose,float[] changed){
            mesh=m;
            int stride=m.stride;
            float[] p=changed!=null?changed:m.positions,n=changed!=null?changed:m.normals;
            // Cloth and cowl simulation may separate formerly coincident vertices.
            points=changed==null?m.points:null;
            directions=changed==null?m.directions:null;
            tex=changed!=null?changed:m.uv;
            normalBase=p.length/stride*3;
            int needed=normalBase+(n==null?3:n.length/stride*3);
            if(transformed.length<needed)transformed=new float[needed];
            float[] values=transformed;
            for(int i=0,k=0;i<p.length;i+=stride,k++){
                if(stride!=3&&points!=null&&points[k]!=k)continue;
                if(m.mode==Normal.PIXELS){
                    if(pose==null)temp.set(p[i]/16f,p[i+1]/16f,p[i+2]/16f);
                    else matrix.transformPosition(p[i]/16f,p[i+1]/16f,p[i+2]/16f,temp);
                }else matrix.transformPosition(p[i],p[i+1],p[i+2],temp);
                values[3*k]=temp.x;values[3*k+1]=temp.y;values[3*k+2]=temp.z;
            }
            if(m.mode==Normal.SCREEN){
                values[normalBase]=values[normalBase+1]=0;values[normalBase+2]=1;
                return;
            }
            for(int i=stride==3?0:5,k=0;i<n.length;i+=stride,k++){
                if(stride!=3&&directions!=null&&directions[k]!=k)continue;
                if(pose==null)temp.set(n[i],n[i+1],n[i+2]);
                else if(m.mode==Normal.POSE)pose.transformNormal(n[i],n[i+1],n[i+2],temp);
                else{
                    pose.normal().transform(n[i],n[i+1],n[i+2],temp);
                    if(m.mode==Normal.SMOOTH)temp.normalize();
                }
                int at=normalBase+3*k;values[at]=temp.x;values[at+1]=temp.y;values[at+2]=temp.z;
            }
        }
        // Preserve the float colour setter used by the weapon material wrappers.
        // Debug colours always refer to bind-space coordinates and original UVs.
        void emitPixels(VertexConsumer out,int light,int overlay,float r,float g,float b,float alpha,
                        int debug,boolean invert,boolean local,DynamicMesh.Bounds bounds){
            var rest=mesh.positions;
            for(int i:mesh.corners){
                int k=8*i,p=3*i,n=normalBase+p;
                float u=rest[k+3],v=invert?1-rest[k+4]:rest[k+4];
                if(debug==1){r=u;g=local?v:rest[k+4];b=.5f;}
                else if(debug==2){
                    r=bounds.sizeX()>0?(rest[k]-bounds.minX())/bounds.sizeX():.5f;
                    g=bounds.sizeY()>0?(rest[k+1]-bounds.minY())/bounds.sizeY():.5f;
                    b=bounds.sizeZ()>0?(rest[k+2]-bounds.minZ())/bounds.sizeZ():.5f;
                }
                out.addVertex(transformed[p],transformed[p+1],transformed[p+2]).setColor(r,g,b,alpha)
                    .setUv(u,v).setOverlay(overlay).setLight(light)
                    .setNormal(transformed[n],transformed[n+1],transformed[n+2]);
            }
        }
        public void emit(VertexConsumer out,int color,int overlay,int light){
            emit(out,mesh.colors,0,color,overlay,light);
        }
        public void emit(VertexConsumer out,int[] palette,int start,int color,int overlay,int light){
            emit(out,palette,start,color,overlay,light,null);
        }
        public void emit(VertexConsumer out,int[] palette,int start,int color,int overlay,int light,Range range){
            emit(out,palette,start,color,overlay,light,range,false);
        }
        void emit(VertexConsumer out,int[] palette,int start,int color,int overlay,int light,Range range,boolean invert){
            int[] order=range!=null&&range.alternate!=null?range.alternate:mesh.corners;
            float[] data=transformed;
            int stride=mesh.stride;
            boolean separateUV=stride==3||(tex!=mesh.positions&&tex==mesh.uv);
            int first=range==null?0:range.first;
            int end=range==null?mesh.cornerCount():first+range.count;
            for(int c=first;c<end;c++){
                int i=order==null?c:order[c];
                int p=3*(points==null?i:points[i]);
                int n=normalBase+(mesh.mode==Normal.SCREEN?0:3*(directions==null?i:directions[i]));
                int uv=separateUV?2*i:stride*i+3;
                out.addVertex(data[p],data[p+1],data[p+2],palette==null?color:palette[start+i],
                    tex[uv],invert?1-tex[uv+1]:tex[uv+1],overlay,light,data[n],data[n+1],data[n+2]);
            }
        }
        @Override public void close(){
            if(mesh==null)return;
            mesh=null;points=directions=tangentIndex=null;tex=null;
            next=pool.free;pool.free=this;
        }
    }
}
