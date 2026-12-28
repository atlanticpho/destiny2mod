package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.TreeSet;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Same pinned selected opaque VB/IB and eight-bone palette as the real draw. */
final class NativeHunterGoldenOpaqueGeometry {
    private final float[] points;
    private final byte[] bones;
    private final int[] front;
    private NativeHunterGoldenOpaqueGeometry(float[] points,byte[] bones){
        this.points=points;this.bones=bones;
        float first=NativeGoldenShotMuzzle.sourceSU().x-.14f;
        front=java.util.stream.IntStream.range(0,bones.length).filter(i->points[3*i]>=first).toArray();
    }
    static NativeHunterGoldenOpaqueGeometry read(NativeSolarSourceAssets assets)throws IOException {
        var vb=assets.modelBufferData("80A5BFED");var ib=assets.modelBufferData("80A5BFF0");
        return decode(assets.model("80C3342C"),assets.parameter("golden_shader_abi"),vb.stride(),vb.payload(),ib.payload());
    }
    static NativeHunterGoldenOpaqueGeometry decode(com.google.gson.JsonObject model,com.google.gson.JsonObject abi,
            int stride,byte[] vertexBytes,byte[] indexBytes)throws IOException {
        var transform=model.getAsJsonArray("source_model_translation");
        if(stride!=24)throw new IOException("Golden opaque position stream differs");
        var vertices=ByteBuffer.wrap(vertexBytes).order(ByteOrder.LITTLE_ENDIAN);
        var indices=ByteBuffer.wrap(indexBytes).order(ByteOrder.LITTLE_ENDIAN);
        var used=new TreeSet<Integer>();int parts=0;
        for(var value:abi.getAsJsonObject("palette_adapter").getAsJsonArray("selected_main_view_parts")){
            var row=value.getAsJsonObject();if(row.get("render_stage").getAsInt()!=0)continue;
            int part=row.get("part").getAsInt();if(part!=0&&part!=4)throw new IOException("Different Golden opaque selection");parts++;
            int first=row.get("index_offset").getAsInt(),count=row.get("index_count").getAsInt();
            for(int i=0;i<count;i++){int index=Short.toUnsignedInt(indices.getShort(2*(first+i)));if(index!=65535)used.add(index);}
        }
        if(parts!=2||used.size()!=4686)throw new IOException("Golden opaque source membership differs");
        float[] points=new float[used.size()*3];byte[] bones=new byte[used.size()];int at=0;
        for(int index:used){
            for(int axis=0;axis<3;axis++)points[3*at+axis]=Math.max(-1f,vertices.getShort(index*24+axis*2)/32767f)*transform.get(3).getAsFloat()+transform.get(axis).getAsFloat();
            int bone=(int)(32767.0996f*Math.max(-1f,vertices.getShort(index*24+6)/32767f));
            if(bone<0||bone>=8)throw new IOException("Golden opaque palette index differs");bones[at++]=(byte)bone;
        }
        return new NativeHunterGoldenOpaqueGeometry(points,bones);
    }
    float[] sample(Matrix4f[] palette){
        float[] result=new float[points.length];var point=new Vector3f();
        for(int i=0;i<bones.length;i++){palette[bones[i]].transformPosition(point.set(points[3*i],points[3*i+1],points[3*i+2]));result[3*i]=point.x;result[3*i+1]=point.y;result[3*i+2]=point.z;}
        return result;
    }
    /** Original typed E042 muzzle followed by the original front barrel.
     * Stock and hands are allowed their normal third-person body occlusion. */
    float[] framingSample(Matrix4f[] palette,float[] transformed){
        float[] result=new float[(front.length+1)*3];var p=palette[0].transformPosition(NativeGoldenShotMuzzle.sourceSU());
        result[0]=p.x;result[1]=p.y;result[2]=p.z;int at=3;
        for(int index:front){System.arraycopy(transformed,index*3,result,at,3);at+=3;}
        return result;
    }
}
