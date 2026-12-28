package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import com.google.gson.annotations.SerializedName;
import java.util.*;

/** Authored CUI data with a separately declared MC layout/clock adapter. */
public final class SourceTargetHudProgram {
    public int schema,style;
    @SerializedName("source_tag") public String sourceTag;
    public String texture;
    @SerializedName("on_screen_node") public int onScreenNode;
    @SerializedName("off_screen_node") public int offScreenNode;
    @SerializedName("off_screen_rotation") public int offScreenRotation;
    public List<Node> nodes;
    public List<Track> animations;
    public Map<String,JsonObject> curves;
    public static final class Node {
        public int id,parent;
        public String kind;
        public float x,y,rotation;
        public Float width,height;
        @SerializedName("desired_width") public float desiredWidth;
        @SerializedName("desired_height") public float desiredHeight;
        @SerializedName("pivot_x") public float pivotX;
        @SerializedName("pivot_y") public float pivotY;
        public float opacity=1;
        public float[] color={1,1,1,1};
        public transient boolean animateWidth,animateHeight;
        transient int parentIndex;
    }
    public static final class Track {
        public String name,property;
        public int node,duration,flags;
        @SerializedName("node_duration") public int nodeDuration;
        public List<Key> keys;
        transient int index;
    }
    public static final class Key {
        @SerializedName("time_word") public int timeWord;
        public String curve;
        public float[] value;
        transient int end;
        transient NativeHudCurve expression;
    }
    public record Value(float width,float height,float opacity,float[] color){}
    private transient Value[] defaults;
    public void prepare(){
        var compiled=HashMap.<String,NativeHudCurve>newHashMap(curves.size());
        for(var curve:curves.entrySet())compiled.put(curve.getKey(),new NativeHudCurve(curve.getValue()));
        curves=null;
        var indices=HashMap.<Integer,Integer>newHashMap(nodes.size()+1);
        indices.put(0,0);
        defaults=new Value[nodes.size()+1];
        for(var n:nodes){
            n.parentIndex=indices.get(n.parent);
            int index=indices.size();
            indices.put(n.id,index);
            defaults[index]=new Value(n.width==null?n.desiredWidth:n.width,n.height==null?n.desiredHeight:n.height,n.opacity,n.color);
            n.animateWidth=n.animateHeight=false;
        }
        for(var t:animations){
            int duration=0;
            for(var k:t.keys){
                duration+=k.timeWord;
                k.end=duration;
                k.expression=compiled.get(k.curve);
            }
            t.index=indices.get(t.node);
            var node=nodes.get(t.index-1);
            if(t.property.equals("width"))node.animateWidth=true;
            if(t.property.equals("height"))node.animateHeight=true;
        }
    }
    /** Per-target manual progress is authoritative; only the free-running clock
     * and segment-duration interpretation are MC scheduling adaptations. */
    Value[] sample(float progress,float elapsedSeconds){
        if(!Float.isFinite(progress)||progress<0||progress>1||!Float.isFinite(elapsedSeconds)||elapsedSeconds<0)
            throw new IllegalArgumentException("Target HUD time/progress");
        var result=defaults.clone();
        for(var t:animations){float clock=t.name.equals("5EC663C9")?(int)(progress*t.nodeDuration):elapsedSeconds*1000;
            if(t.flags==1)clock%=t.duration;else clock=Math.min(clock,t.duration);
            var old=result[t.index];
            var value=sampleTrack(t,clock);
            result[t.index]=switch(t.property){
                case "width" -> new Value(value[0],old.height,old.opacity,old.color);
                case "height" -> new Value(old.width,value[0],old.opacity,old.color);
                case "color" -> new Value(old.width,old.height,old.opacity,value);
                default -> new Value(old.width,old.height,value[0],old.color);
            };
        }
        return result;
    }
    private float[] sampleTrack(Track t,float clock){
        int lo=0,hi=t.keys.size()-1;
        while(lo<hi){int mid=(lo+hi)>>>1;if(clock>t.keys.get(mid).end)lo=mid+1;else hi=mid;}
        var k=t.keys.get(lo);
        if(lo==0)return k.value;
        var previous=t.keys.get(lo-1);
        float f=k.expression.evaluateScalar(k.timeWord==0?1:(clock-previous.end)/k.timeWord);
        var value=new float[k.value.length];
        for(int lane=0;lane<value.length;lane++)value[lane]=previous.value[lane]+f*(k.value[lane]-previous.value[lane]);
        return value;
    }
}
