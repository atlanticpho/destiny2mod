package com.atlanticpho.destiny2mod.combat;

import com.google.gson.stream.JsonReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Map;

/** Packed camera tracks shared by Arc startup and additional Fists Work21 requests. */
final class NativeFistsActionCameraProfileData {
    static final String RESOURCE="/data/destiny2mod/native_fists_action_camera_tracks.json";

    static void read(String path,Map<String,NativeArcStartCameraProfile.Source> result){
        try(var stream=NativeFistsActionCameraProfileData.class.getResourceAsStream(path)){
            if(stream==null)throw new IllegalStateException("Missing camera tracks "+path);
            try(var in=new JsonReader(new InputStreamReader(stream,StandardCharsets.UTF_8))){
                in.beginObject();
                while(in.hasNext()){
                    if(!in.nextName().equals("profiles")){in.skipValue();continue;}
                    in.beginObject();
                    while(in.hasNext())result.put(in.nextName(),readTrack(in));
                    in.endObject();
                }
                in.endObject();
            }
        }catch(IOException e){throw new IllegalStateException("Cannot read camera tracks "+path,e);}
    }
    private static NativeArcStartCameraProfile.Source readTrack(JsonReader in)throws IOException{
        double minimum=Double.NaN,step=Double.NaN;
        var rows=new ArrayList<double[]>();
        in.beginObject();
        while(in.hasNext())switch(in.nextName()){
            case "pitch_min" -> minimum=in.nextDouble();
            case "pitch_step" -> step=in.nextDouble();
            case "samples" -> {
                in.beginArray();
                while(in.hasNext()){
                    in.beginArray();
                    var row=new double[7];
                    for(int i=0;i<row.length;i++)row[i]=in.nextDouble();
                    in.endArray();
                    rows.add(row);
                }
                in.endArray();
            }
            default -> in.skipValue();
        }
        in.endObject();
        return new NativeArcStartCameraProfile.Source(minimum,step,rows.toArray(double[][]::new));
    }
    private NativeFistsActionCameraProfileData(){}
}
