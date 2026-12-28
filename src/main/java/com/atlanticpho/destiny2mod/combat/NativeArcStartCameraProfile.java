package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import java.util.Map;

/** Source Work21 track lookup. Actual request selection and MC eye/collision
 * are explicit adapters; extra source6077 controls remain separate. */
public final class NativeArcStartCameraProfile {
    public static final String RESOURCE="/assets/destiny2mod/native_skills/arc/start_camera_tracks.json";
    public record Definition(long inventory,int sequence,int work,String track,float duration) {}
    public static final Definition THUNDER=new Definition(119041298L,0x80C3DEB0,24,"80C2FF2F",Float.intBitsToFloat(0x3F441893));
    public static final Definition FISTS=new Definition(119041299L,0x80C3D860,1,"80C36DEA",1.25f);
    public static final Definition FISTS_STANDING=new Definition(119041299L,0x80C3D844,57,"80C36DEA",0f);
    public static final Definition FISTS_ATTACK=new Definition(119041299L,0x80C3D862,0,"80C36DEA",0f);
    public static final Definition FISTS_END=new Definition(119041299L,0x80C3D84D,0,"80C3A5F9",1f);
    public static final Definition FISTS_ALTERNATE=new Definition(119041299L,0x80C3D863,0,"80C36DF8",0f);
    public static final Definition FISTS_LANDING=new Definition(119041299L,0x80C3B92F,0,"80C36DF8",0f);
    public static final Definition FISTS_MODEL_D876=new Definition(119041299L,0x80C3D876,0,"80C36DEA",0f);
    public static final Definition FISTS_MODEL_D899=new Definition(119041299L,0x80C3D899,1,"80C38EC1",1.25f);
    public static final Definition FISTS_MODEL_D89A=new Definition(119041299L,0x80C3D89A,0,"80C36DF8",2f);
    private record Key(int sequence,int work){}
    private static final Map<Key,Definition> DEFINITIONS=definitions();
    private static Map<Key,Definition> definitions(){
        var result=new java.util.LinkedHashMap<Key,Definition>();
        for(var definition:new Definition[]{THUNDER,FISTS,FISTS_STANDING,FISTS_ATTACK,FISTS_END,
                FISTS_ALTERNATE,FISTS_LANDING,FISTS_MODEL_D876,FISTS_MODEL_D899,FISTS_MODEL_D89A}){
            result.put(new Key(definition.sequence(),definition.work()),definition);
        }
        return result;
    }
    public record Source(double minimum,double step,double[][] rows) {
    }
    /** Resource-generation compiler for an actually referenced 6076 track. */
    public static Source prepareTrack(com.google.gson.JsonObject profile){
        var array=profile.getAsJsonArray("samples");
        double minimum=profile.get("pitch_min").getAsDouble(),step=profile.get("pitch_step").getAsDouble();
        double[][] rows=new double[array.size()][7];
        for(int i=0;i<rows.length;i++){
            var row=array.get(i).getAsJsonArray();
            for(int k=0;k<7;k++)rows[i][k]=row.get(k).getAsDouble();
        }
        return new Source(minimum,step,rows);
    }
    private static final class Holder {static final Map<String,Source> SOURCES=load();}
    public static Definition definition(int sequence,int work){
        var definition=DEFINITIONS.get(new Key(sequence,work));
        if(definition==null)throw new IllegalArgumentException("Unadmitted Arc camera Work21");
        return definition;
    }
    private static Map<String,Source> load(){
        var tracks=new java.util.LinkedHashMap<String,Source>();
        NativeFistsActionCameraProfileData.read(RESOURCE,tracks);
        NativeFistsActionCameraProfileData.read(NativeFistsActionCameraProfileData.RESOURCE,tracks);
        return tracks;
    }
    public static void prepare(){Holder.SOURCES.size();}
    /** These Arc tracks use the shared character metric. The source
     * displacement is converted once; orientation and pitch are not lengths. */
    public static NativeThirdPersonCameraProfile.Sample sample(Definition definition,float pitch){
        return sample(Holder.SOURCES.get(definition.track()),pitch);
    }
    public static NativeThirdPersonCameraProfile.Sample sample(Source source,float pitch){
        if(!Float.isFinite(pitch))throw new IllegalArgumentException("Actual finite Arc camera input required");
        double cursor=Math.clamp((pitch-source.minimum())/source.step(),0,source.rows().length-1);
        int first=Math.min((int)Math.floor(cursor),source.rows().length-2);double alpha=cursor-first;
        var a=source.rows()[first];var b=source.rows()[first+1];double dot=0;for(int k=3;k<7;k++)dot+=a[k]*b[k];double sign=dot<0?-1:1;
        double w=a[3]+(sign*b[3]-a[3])*alpha,x=a[4]+(sign*b[4]-a[4])*alpha,
            y=a[5]+(sign*b[5]-a[5])*alpha,z=a[6]+(sign*b[6]-a[6])*alpha,norm=Math.sqrt(w*w+x*x+y*y+z*z);
        return new NativeThirdPersonCameraProfile.Sample(NativeSkillMetric.blocks(a[0]+(b[0]-a[0])*alpha),NativeSkillMetric.blocks(a[1]+(b[1]-a[1])*alpha),
            NativeSkillMetric.blocks(a[2]+(b[2]-a[2])*alpha),w/norm,x/norm,y/norm,z/norm);
    }
    private NativeArcStartCameraProfile(){}
}
