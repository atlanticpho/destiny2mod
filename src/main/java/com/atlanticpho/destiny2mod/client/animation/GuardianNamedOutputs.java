package com.atlanticpho.destiny2mod.client.animation;

import java.util.HashMap;
import java.util.Map;

/** Actor-owned named action outputs, independent of a super's material instance.
 * 245114 79FA10 normalizes available outputs within each source group, then
 * mixes the two groups. A missing group is not a zero sample; if both are
 * missing, 79EA20/16E0830/D16E20 preserve the graph's previous value.
 * MC supplies its actual playback groups/clock, not an invented native scheduler. */
public final class GuardianNamedOutputs {
    private static final float MIN_WEIGHT=0.0001f; // Original 245114 constant21A3C04.
    private static final class Channel {
        final float[] value=new float[4],first=new float[4],second=new float[4],sample=new float[4];
        float firstWeight,secondWeight;boolean valid;
    }
    private final Map<String,Channel> channels=new HashMap<>();
    public void begin(){
        for(var c:channels.values()){
            c.firstWeight=c.secondWeight=0;
            java.util.Arrays.fill(c.first,0);java.util.Arrays.fill(c.second,0);
        }
    }
    public void add(GuardianMotionClips.Clip clip,float time,float weight,boolean second){
        if(clip==null||weight<=0)return;
        for(String name:clip.namedOutputs().keySet()){
            var c=channels.get(name);if(c==null){c=new Channel();channels.put(name,c);}
            clip.namedOutput(name,time,c.sample);
            var sum=second?c.second:c.first;
            for(int i=0;i<4;i++)sum[i]+=c.sample[i]*weight;
            if(second)c.secondWeight+=weight;else c.firstWeight+=weight;
        }
    }
    public void finish(float transition){
        for(var c:channels.values()){
            boolean a=c.firstWeight>MIN_WEIGHT,b=c.secondWeight>MIN_WEIGHT;
            if(!a&&!b)continue;
            for(int i=0;i<4;i++){
                float from=a?c.first[i]/c.firstWeight:0,to=b?c.second[i]/c.secondWeight:0;
                c.value[i]=a&&b?from+(to-from)*transition:a?from:to;
            }
            c.valid=true;
        }
    }
    /** Does not mutate the caller's authored initial value when no output has ever succeeded. */
    public boolean copy(String name,float[] destination){
        var c=channels.get(name);if(c==null||!c.valid)return false;
        System.arraycopy(c.value,0,destination,0,4);return true;
    }
}
