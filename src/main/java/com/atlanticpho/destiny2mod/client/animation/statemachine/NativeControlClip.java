package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.Arrays;
import java.util.Base64;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** Decoded source control components. Sparse masks are never filled by the sampler. */
public final class NativeControlClip {
    // Only share private, read-only numeric payloads. Phase axes, masks, rig
    // binding and composition mode are still validated on the new document.
    private final float[] phases;
    private final int[][] masks = new int[3][];
    // Per component, animated [phase][lane][coordinate], then fixed lanes.
    private static final int[] WIDTH = {1,4,3};
    private static final String[] NAMES={"scale","rotation_xyzw","translation"};
    private final Component[] values = new Component[3];

    // Animated lanes are contiguous by sample. Constant lanes share one tail
    // row, with the same indices and mask order as in the original document.
    private record Component(float[] data, int stride, int[] slots) {
        static Component pack(float[] source,int frames,int lanes,int width){
            int stride=lanes*width;
            if(frames<2||stride==0)return new Component(source,stride,null);
            int[] slots=new int[lanes];
            int moving=0;
            for(int lane=0;lane<lanes;lane++){
                int first=lane*width;
                for(int at=first+stride;at<source.length;at+=stride){
                    if(!Arrays.equals(source,first,first+width,source,at,at+width)){
                        slots[lane]=1;
                        moving+=width;
                        break;
                    }
                }
            }
            int size=moving*(frames-1)+stride;
            if(size+lanes+4>=source.length)return new Component(source,stride,null);
            float[] packed=new float[size];
            int fixed=frames*moving,next=0;
            for(int lane=0;lane<lanes;lane++){
                if(slots[lane]==0){
                    slots[lane]=~fixed;
                    System.arraycopy(source,lane*width,packed,fixed,width);
                    fixed+=width;
                }else{
                    slots[lane]=next;
                    for(int frame=0;frame<frames;frame++)
                        System.arraycopy(source,frame*stride+lane*width,packed,frame*moving+next,width);
                    next+=width;
                }
            }
            return new Component(packed,moving,slots);
        }
    }
    private final int controls, mode;
    private final float duration;

    public NativeControlClip(JsonObject document) {
        if (document.get("schema").getAsInt()!=1
                ||!document.get("absent_components_omitted").getAsBoolean()
                ||!document.getAsJsonArray("codec_component_order").toString().equals("[\"scale\",\"rotation_xyzw\",\"translation\"]"))
            throw new IllegalArgumentException("Unsupported native control stream");
        var header=document.getAsJsonObject("source_header");
        controls=header.get("channels").getAsInt();mode=header.get("composition_mode_raw").getAsInt();
        duration=document.get("source_duration_seconds").getAsFloat();
        if(controls<=0||controls>1024||duration<0||!Float.isFinite(duration))throw new IllegalArgumentException("Invalid control stream dimensions");
        var axis=document.getAsJsonArray("phase_axis");phases=new float[axis.size()];
        for(int i=0;i<phases.length;i++) { phases[i]=finite(axis.get(i).getAsFloat());
            if(i>0&&phases[i]<=phases[i-1])throw new IllegalArgumentException("Unordered source sample phases"); }
        if(phases.length==0||phases[0]!=0||phases.length>1&&phases[phases.length-1]!=1)
            throw new IllegalArgumentException("Incomplete original control domain");
        byte[] scratch=null,decoded=null;
        for(int kind=0;kind<3;kind++) {
            var component=document.getAsJsonObject("components").getAsJsonObject(NAMES[kind]);
            var indices=component.getAsJsonArray("control_indices");masks[kind]=new int[indices.size()];
            for(int i=0;i<indices.size();i++) { masks[kind][i]=indices.get(i).getAsInt();
                if(masks[kind][i]<0||masks[kind][i]>=controls||i>0&&masks[kind][i]<=masks[kind][i-1])
                    throw new IllegalArgumentException("Invalid source component mask"); }
            if(component.has("values_f32_le_base64")) {
                if(component.has("values"))throw new IllegalArgumentException("Ambiguous source component representation");
                String encoded=component.get("values_f32_le_base64").getAsString();
                int count=indices.size(),width=WIDTH[kind];
                if(scratch==null){scratch=new byte[8192];decoded=new byte[6144];}
                values[kind]=Component.pack(unpack(encoded,phases.length,count,width,scratch,decoded),phases.length,count,width);
                continue;
            }
            int size=Math.multiplyExact(phases.length,Math.multiplyExact(indices.size(),WIDTH[kind]));
            float[] dense=new float[size];
            int cursor=0;
            var samples=component.getAsJsonArray("values");
            if(samples.size()!=phases.length)throw new IllegalArgumentException("Source sample count mismatch");
            for(int t=0;t<samples.size();t++) { var row=samples.get(t).getAsJsonArray();
                if(row.size()!=indices.size())throw new IllegalArgumentException("Source component count mismatch");
                for(int c=0;c<row.size();c++) { var item=row.get(c).getAsJsonArray();
                    if(item.size()!=WIDTH[kind])throw new IllegalArgumentException("Source component width mismatch");
                    for(int k=0;k<WIDTH[kind];k++)dense[cursor++]=finite(item.get(k).getAsFloat()); } }
            values[kind]=Component.pack(dense,phases.length,indices.size(),WIDTH[kind]);
        }
    }

    // 8192 Base64 characters yield 6144 bytes (whole floats). Decode into
    // the final component array without two full-size transient byte arrays.
    private static float[] unpack(String encoded,int frames,int count,int width,byte[] block,byte[] bytes) {
        long expected=(long)frames*count*width*Float.BYTES;
        if(expected*4/3>encoded.length()||encoded.length()>((expected+2)/3)*4)
            throw new IllegalArgumentException("Packed source component length mismatch");
        var values=new float[(int)(expected/Float.BYTES)];
        var buffer=ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer();
        var decoder=Base64.getDecoder();
        int offset=0;
        for(int start=0;start<encoded.length();start+=block.length){
            int size=Math.min(encoded.length()-start,block.length);
            var input=size==block.length?block:new byte[size];
            for(int i=0;i<size;i++)input[i]=(byte)encoded.charAt(start+i);
            int decoded=decoder.decode(input,bytes);
            if(decoded%Float.BYTES!=0||decoded/Float.BYTES>values.length-offset
                    ||(start+size<encoded.length()&&decoded!=bytes.length))
                throw new IllegalArgumentException("Packed source component length mismatch");
            buffer.get(0,values,offset,decoded/Float.BYTES);
            offset+=decoded/Float.BYTES;
        }
        if(offset!=values.length)throw new IllegalArgumentException("Packed source component length mismatch");
        for(float value:values)finite(value);
        return values;
    }

    public float duration(){return duration;}
    public int controlCount(){return controls;}
    public int compositionMode(){return mode;}

    /** Precision-checked source samples retain the original mask; interpolate only written lanes. */
    public NativeControlCompositor.Sample sample(float phase,int acceptedControls) {
        if(!Float.isFinite(phase))throw new IllegalArgumentException("Nonfinite source phase");
        phase=Math.clamp(phase,0,1);
        int index=Arrays.binarySearch(phases,phase);
        if(index<0)index=Math.max(0,-index-2);
        int next=Math.min(index+1,phases.length-1);
        float t=index==next?0:(phase-phases[index])/(phases[next]-phases[index]);
        float[][] result=new float[controls][];
        for(int kind=0;kind<3;kind++) {
            Component component=values[kind];
            int width=WIDTH[kind],base=index*component.stride,nextBase=next*component.stride;
            float[] data=component.data;
            for(int c=0;c<masks[kind].length;c++){
                int slot=component.slots==null?c*width:component.slots[c];
                int a=slot<0?~slot:base+slot,b=slot<0?a:nextBase+slot;
                int id=masks[kind][c];
                float[] out=result[id];
                if(out==null){
                    out=result[id]=new float[8];
                    Arrays.fill(out,Float.NaN);
                }
                if(kind==1) {
                    // Keep source quaternion bits at exact keyframes.
                    System.arraycopy(data,t==1?b:a,out,0,4);
                    if(t!=0&&t!=1)NativeControlCompositor.nlerp(out,data,b,t);
                } else {
                    int offset=kind==0?7:4;
                    for(int k=0;k<width;k++)out[offset+k]=data[a+k]+(data[b+k]-data[a+k])*t;
                }
            }
        }
        return new NativeControlCompositor.Sample(mode,acceptedControls,result,masks);
    }

    private static float finite(float value){if(!Float.isFinite(value))throw new IllegalArgumentException("Nonfinite source component");return value;}
}
