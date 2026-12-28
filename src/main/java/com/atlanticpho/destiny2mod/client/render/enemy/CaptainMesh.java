package com.atlanticpho.destiny2mod.client.render.enemy;

import com.atlanticpho.destiny2mod.client.render.ResidentMeshBuffers;
import com.atlanticpho.destiny2mod.enemy.fallen.FallenAssets;
import com.atlanticpho.destiny2mod.enemy.fallen.FallenInfantryEntity;
import com.mojang.blaze3d.vertex.*;
import java.io.*;
import java.util.Arrays;
import java.util.zip.GZIPInputStream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryUtil;

/** Shared static quad data. Shader packs consume the same corners through the entity vertex format. */
final class CaptainMesh {
    static final int MAX_BONES=76;
    static ResourceLocation resource(String path){return ResourceLocation.fromNamespaceAndPath("destiny2mod",path);}
    final ResourceLocation texture;
    final boolean cloak;
    final int[] pairs;
    final CaptainIrisBatch.Input iris;
    private final float[] attributes;
    private final int[] offsets, rows;
    private final float[] weights;
    private final byte[] packed;
    private final MeshData.DrawState layout;

    // Prepared input only. VAOs, residency, textures and per-entity state remain
    // independently owned by the new generation. No strong history of old packs.
    private static final com.atlanticpho.destiny2mod.resource.manager.PreparedContent<CaptainMesh> MESHES=
            new com.atlanticpho.destiny2mod.resource.manager.PreparedContent<>();
    static CaptainMesh prepare(String species,String name,ResourceLocation texture,ResourceManager manager,int jointCount)throws IOException{
        var id=resource("enemy/"+species+"/"+name+".mesh.gz");
        boolean iris=net.neoforged.fml.ModList.get().isLoaded("iris");
        var resource=manager.getResourceOrThrow(id);
        if(com.atlanticpho.destiny2mod.client.render.ModelBlocks.installed(resource)){
            String binding=id+"/"+texture+"/"+jointCount+"/"+iris+"/"+DefaultVertexFormat.NEW_ENTITY;
            return MESHES.resolve(binding,()->new CaptainMesh(species,id,texture,resource.open(),jointCount,iris));
        }
        return new CaptainMesh(species,id,texture,resource.open(),jointCount,iris);
    }
    private CaptainMesh(String species,ResourceLocation id,ResourceLocation texture,InputStream source,int jointCount,boolean useIris) throws IOException {
        this.texture=texture;
        cloak=species.equals("marauder");
        try(source;var input=new DataInputStream(new BufferedInputStream(new GZIPInputStream(source)))){
            if(input.readInt()!=0x43415031)throw new IOException("Unknown captain format "+id);
            int slots=input.readInt(),count=input.readInt();
            if(slots<=0||slots>MAX_BONES||count<4||count>65536||count%4!=0)throw new IOException("Invalid dimensions "+id);
            pairs=new int[slots*2];
            for(int i=0;i<pairs.length;i++){
                int bone=pairs[i]=input.readInt();
                if(bone<-(i&1)||bone>=jointCount)throw new IOException("Invalid joint "+id);
            }
            attributes=new float[count*8];
            offsets=new int[count+1];
            int[] indices=new int[count*4];
            float[] influences=new float[count*4];
            int[] joints=new int[4],q=new int[4];
            try(var scratch=new ByteBufferBuilder(count*DefaultVertexFormat.NEW_ENTITY.getVertexSize())){
                var builder=new BufferBuilder(scratch,VertexFormat.Mode.QUADS,DefaultVertexFormat.NEW_ENTITY);
                int next=0;
                for(int i=0;i<count;i++){
                    int a=i*8;
                for(int j=0;j<8;j++)attributes[a+j]=input.readFloat();
                    for(int j=0;j<4;j++)joints[j]=input.readUnsignedByte();

                    for(int j=0;j<4;j++){
                        float w=input.readFloat();

                        q[j]=Math.round(w*32767);
                        if(w!=0){
                            indices[next]=joints[j]*12;
                            influences[next++]=w;
                        }
                    }

                    offsets[i+1]=next;
                    builder.addVertex(attributes[a],attributes[a+1],attributes[a+2])
                            .setColor(joints[0],joints[1],joints[2],joints[3]).setUv(attributes[a+3],attributes[a+4])
                            .setUv1(q[0],q[1]).setUv2(q[2],q[3])
                            .setNormal(attributes[a+5],attributes[a+6],attributes[a+7]);
                }
                rows=next==indices.length?indices:Arrays.copyOf(indices,next);
                weights=next==influences.length?influences:Arrays.copyOf(influences,next);
                iris=cloak||useIris
                        ?new CaptainIrisBatch.Input(attributes,offsets,rows,weights,cloak):null;
                try(var result=builder.buildOrThrow()){
                    var vertices=result.vertexBuffer();
                    packed=new byte[vertices.remaining()];
                    vertices.get(packed);
                    layout=result.drawState();
                }
            }
        }
    }

    VertexBuffer upload(){
        try(var storage=new ByteBufferBuilder(packed.length)){
            MemoryUtil.memByteBuffer(storage.reserve(packed.length),packed.length).put(packed);
            return ResidentMeshBuffers.upload(new MeshData(storage.build(),layout));
        }
    }

    // Use the active MC / Iris consumer for shader-pack geometry, shadow, outline and tinted passes.
    void emit(VertexConsumer out,float[] mat,int color,int overlay,int light){
        float[] v=attributes;
        for(int i=0,a=0;i<offsets.length-1;i++,a+=8){
            float x=v[a],y=v[a+1],z=v[a+2],nx=v[a+5],ny=v[a+6],nz=v[a+7];
            int start=offsets[i],end=offsets[i+1],r=rows[start];
            float px=mat[r]*x+mat[r+1]*y+mat[r+2]*z+mat[r+3];
            float py=mat[r+4]*x+mat[r+5]*y+mat[r+6]*z+mat[r+7];
            float pz=mat[r+8]*x+mat[r+9]*y+mat[r+10]*z+mat[r+11];
            float dx=mat[r]*nx+mat[r+1]*ny+mat[r+2]*nz;
            float dy=mat[r+4]*nx+mat[r+5]*ny+mat[r+6]*nz;
            float dz=mat[r+8]*nx+mat[r+9]*ny+mat[r+10]*nz;
            if(end>start+1){
                float f=weights[start];
                px*=f;py*=f;pz*=f;dx*=f;dy*=f;dz*=f;
                for(int j=start+1;j<end;j++){
                    int b=rows[j];float w=weights[j];
                    px+=w*(mat[b]*x+mat[b+1]*y+mat[b+2]*z+mat[b+3]);
                    py+=w*(mat[b+4]*x+mat[b+5]*y+mat[b+6]*z+mat[b+7]);
                    pz+=w*(mat[b+8]*x+mat[b+9]*y+mat[b+10]*z+mat[b+11]);
                    dx+=w*(mat[b]*nx+mat[b+1]*ny+mat[b+2]*nz);
                    dy+=w*(mat[b+4]*nx+mat[b+5]*ny+mat[b+6]*nz);
                    dz+=w*(mat[b+8]*nx+mat[b+9]*ny+mat[b+10]*nz);
                }
            }
            float inv=org.joml.Math.invsqrt(Math.max(1e-16f,dx*dx+dy*dy+dz*dz));
            out.addVertex(px,py,pz,color,v[a+3],v[a+4],overlay,light,dx*inv,dy*inv,dz*inv);
        }
    }

    static void store(float[] rows,int r,Matrix4f w){
        rows[r]=w.m00();rows[r+1]=w.m10();rows[r+2]=w.m20();rows[r+3]=w.m30();
        rows[r+4]=w.m01();rows[r+5]=w.m11();rows[r+6]=w.m21();rows[r+7]=w.m31();
        rows[r+8]=w.m02();rows[r+9]=w.m12();rows[r+10]=w.m22();rows[r+11]=w.m32();
    }

    /** Scratch owned by one renderer. A segment is a draw transform, never a parent or socket pose. */
    static final class Pose {
        private final FallenAssets.Bank bank;
        private final Matrix4f[] skin;
        private final Vector3f[] pivots;
        private final Vector3f start=new Vector3f(),dir=new Vector3f(),end=new Vector3f();
        private final Quaternionf swing=new Quaternionf();
        private final Matrix4f temp=new Matrix4f(),world=new Matrix4f();
        final float[] rows=new float[MAX_BONES*12];

        Pose(String species){
            bank=FallenAssets.bank(species);
            skin=new Matrix4f[bank.names().length];
            pivots=new Vector3f[skin.length];
            for(int i=0;i<skin.length;i++){
                skin[i]=new Matrix4f();
                var bone=bank.bones()[i];
                pivots[i]=new Vector3f(bone.x(),bone.y(),bone.z()).mul(1f/16);
            }
        }

        void sample(FallenInfantryEntity entity,float partial,int[] pairs,Matrix4f pose){
            for(int i=0;i<skin.length;i++){
                float[] v=entity.poseBone(i,partial);
                var p=pivots[i];var parent=bank.bones()[i].parent();
                var matrix=skin[i];
                if(parent==null)matrix.identity();else matrix.set(skin[parent.index()]);
                matrix.translate(p.x+v[0]/16,p.y+v[1]/16,p.z+v[2]/16)
                        .rotateZYX(v[5],v[4],v[3]).translate(-p.x,-p.y,-p.z);
            }
            writePalette(pairs,pose);
        }

        private void writePalette(int[] pairs,Matrix4f pose){
            for(int j=0;j<pairs.length;j+=2){
                int a=pairs[j],b=pairs[j+1];
                var m=skin[a];
                if(b>=0){
                    m.transformPosition(pivots[a],start);
                    skin[b].transformPosition(pivots[b],end).sub(start);
                    m.transformDirection(dir.set(pivots[b]).sub(pivots[a]));
                    if(end.lengthSquared()>1e-12f){
                        swing.rotationTo(dir,end);
                        m=temp.translation(start).rotate(swing).translate(-start.x,-start.y,-start.z).mul(m);
                    }
                }
                var w=pose.mul(m,world);
                int r=j*6;
                store(rows,r,w);
            }
        }
    }
}
