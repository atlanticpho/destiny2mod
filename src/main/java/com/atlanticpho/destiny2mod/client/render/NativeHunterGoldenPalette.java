package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.util.*;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Golden's eight original model bones, driven by its matching FP rig suffix.
 * The MC attachment is applied after the source pose and its own inverse bind.
 * This class does not select an action, invent a pose or supply shader inputs. */
final class NativeHunterGoldenPalette {
    private static final List<String> BONES=List.of("C410084A","27F93422","3F83373F","9C3D639A",
        "A702B70C","3F83373C","BD1A81BE","0AB6C582");
    private record Srt(Quaternionf rotation,Vector3f position,float scale) {
        Matrix4f matrix(){return new Matrix4f().translationRotateScale(position,rotation,scale);}
        Srt mix(Srt other,float weight){return new Srt(new Quaternionf(rotation).slerp(other.rotation,weight),
            new Vector3f(position).lerp(other.position,weight),scale+(other.scale-scale)*weight);}
    }
    private record Key(float time,List<Srt> poses) {}
    private final String source;
    private final List<Matrix4f> inverse;
    private final List<Key> keys;
    private final float end,closure;
    private final boolean loop,complete;
    NativeHunterGoldenPalette(JsonObject data){
        var suffix=data.getAsJsonArray("fp_suffix_indices");
        if(suffix.size()!=8)throw new IllegalArgumentException("Golden FP/model suffix differs");
        for(int i=0;i<8;i++)if(suffix.get(i).getAsInt()!=72+i)throw new IllegalArgumentException("Changed Golden FP bone correspondence");
        source=data.get("source_clip").getAsString();end=data.get("source_end_ticks").getAsFloat();
        loop=data.get("source_loop_raw").getAsInt()==1;
        closure=loop?(data.has("loop_closure_ticks")?data.get("loop_closure_ticks").getAsFloat():20f/30f):0;
        complete=data.has("composition_complete")&&data.get("composition_complete").getAsBoolean();
        if(!Float.isFinite(end)||end<=0||!Float.isFinite(closure)||closure<0||closure>1)
            throw new IllegalArgumentException("Invalid Golden source clock");
        inverse=srts(data.getAsJsonArray("own_inverse_bind_srt")).stream().map(Srt::matrix).toList();var rows=new ArrayList<Key>();float previous=-1;
        for(var value:data.getAsJsonArray("frames")){
            var row=value.getAsJsonObject();float time=row.get("time_ticks").getAsFloat();
            if(!Float.isFinite(time)||time<=previous||time<0||time>end+.002f)throw new IllegalArgumentException("Invalid Golden palette key time");
            rows.add(new Key(time,srts(row.getAsJsonArray("relative_object_srt"))));previous=time;
        }
        if(rows.size()<2||rows.getFirst().time()!=0||Math.abs(rows.getLast().time()-end)>.002)
            throw new IllegalArgumentException("Incomplete Golden palette range");
        keys=List.copyOf(rows);
    }
    private static List<Srt> srts(JsonArray values){
        if(values.size()!=8)throw new IllegalArgumentException("Missing original Golden bone pose");var result=new ArrayList<Srt>();
        float[] v=new float[8];
        for(var value:values){var row=value.getAsJsonArray();if(row.size()!=8)throw new IllegalArgumentException("Golden source SRT shape");
            for(int i=0;i<8;i++){v[i]=row.get(i).getAsFloat();if(!Float.isFinite(v[i]))throw new IllegalArgumentException("Nonfinite Golden source SRT");}
            var q=new Quaternionf(v[0],v[1],v[2],v[3]);
            if(Math.abs(q.lengthSquared()-1)>.003||v[7]<=0)throw new IllegalArgumentException("Invalid original Golden SRT");
            result.add(new Srt(q.normalize(),new Vector3f(v[4],v[5],v[6]),v[7]));
        }return List.copyOf(result);
    }
    String source(){return source;}
    void requireComplete(){if(!complete)throw new IllegalStateException("Golden palette still lacks its own complete source layer composition: "+source);}
    Matrix4f[] sample(float time){
        var result=sampleObject(time);
        for(int i=0;i<8;i++)result[i].mul(inverse.get(i));
        return result;
    }
    /** Source object bones for sockets/FX. Skin inverse-bind matrices are
     * deliberately absent; sample() retains its existing skin-palette result. */
    Matrix4f[] sampleObject(float time){return sampleObject(time,8);}
    Matrix4f root(float time,boolean skin){
        var root=sampleObject(time,1)[0];
        return skin?root.mul(inverse.getFirst()):root;
    }
    private Matrix4f[] sampleObject(float time,int count){
        if(!Float.isFinite(time)||time<0)throw new IllegalArgumentException("Actual Golden action time required");
        float t=loop?time%(end+closure):Math.min(time,end);Key a=keys.getFirst(),b=keys.getLast();float weight=0;
        if(t>end&&closure>0){a=keys.getLast();b=keys.getFirst();weight=(t-end)/closure;}
        else if(t<=a.time())b=a;
        else if(t>=b.time())a=b;
        else for(int i=1;i<keys.size();i++)if(t<=keys.get(i).time()){
            a=keys.get(i-1);b=keys.get(i);weight=(t-a.time())/(b.time()-a.time());break;
        }
        Matrix4f[] result=new Matrix4f[count];for(int i=0;i<count;i++)
            result[i]=a.poses().get(i).mix(b.poses().get(i),weight).matrix();
        return result;
    }
    /** Explicit MC palette binding: every addressed bone row comes from the
     * selected source pose. View7 and floating-origin15 retain the actual frame. */
    interface Skin { float[] heldRows(float time,float[] modelRows,float[] actualView); }
    // The 72-node dodge actions have no weapon animation suffix. At bind pose
    // object * inverse-bind is identity for every one of the eight bones.
    static final Skin BIND=(time,modelRows,view)->rows(modelRows,view,null);
    float[] heldRows(float time,float[] modelRows,float[] actualView){
        requireComplete();
        return rows(modelRows,actualView,sample(time));
    }
    private static float[] rows(float[] modelRows,float[] actualView,Matrix4f[] poses){
        if(modelRows.length<32||actualView.length<64)throw new IllegalArgumentException("Complete Golden model and actual view rows required");
        float[] rows=Arrays.copyOf(modelRows,128);var attachment=new Matrix4f().set(modelRows);
        var transformed=poses==null?null:new Matrix4f();
        for(int bone=0;bone<8;bone++){
            var matrix=poses==null?attachment:transformed.set(attachment).mul(poses[bone]);
            for(int row=0;row<3;row++)for(int column=0;column<4;column++)
                rows[32+bone*12+row*4+column]=matrix.get(column,row)-(column==3?actualView[28+row]+actualView[60+row]:0);
        }
        return rows;
    }
}
