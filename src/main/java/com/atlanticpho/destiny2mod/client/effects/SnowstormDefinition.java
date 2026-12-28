package com.atlanticpho.destiny2mod.client.effects;

import com.google.gson.*;
import java.util.*;
import static com.atlanticpho.destiny2mod.client.effects.ParticleExpression.*;

/** Native Snowstorm JSON, restricted to our parametric billboard authoring profile. */
public final class SnowstormDefinition {
    public final int count,frames,textureWidth,textureHeight,tileWidth,tileHeight,baseU,baseV;
    private final int firstRow,columns;
    public final double lifetime,period,fps;
    public final boolean stretch,loop,groundPlane;
    public final String texture;
    private final Expr[] position,size,color;private final Expr rotation;
    public record Sample(double x,double y,double z,double width,double height,double rotation,float r,float g,float b,float alpha,int frame){}
    public SnowstormDefinition(JsonObject root){
        var e=root.getAsJsonObject("particle_effect");var render=e.getAsJsonObject("description").getAsJsonObject("basic_render_parameters");
        if(!render.get("material").getAsString().equals("particles_blend"))throw new IllegalArgumentException("Use Snowstorm Blend material");
        texture=render.get("texture").getAsString();
        var c=e.getAsJsonObject("components");
        count=(int)number(c,"emitter_rate_instant","num_particles",1,512);
        lifetime=number(c,"particle_lifetime_expression","max_lifetime",.01,10);
        var timing=component(c,"emitter_lifetime_looping");period=timing.get("active_time").getAsDouble()+(timing.has("sleep_time")?timing.get("sleep_time").getAsDouble():0);
        if(!Double.isFinite(period)||period<.01||period>30)throw new IllegalArgumentException("Invalid emitter period");
        var motion=component(c,"particle_motion_parametric");position=expressions(motion.getAsJsonArray("relative_position"),3);rotation=compile(motion.get("rotation").getAsString());
        var bill=component(c,"particle_appearance_billboard");
        groundPlane=bill.get("facing_camera_mode").getAsString().equals("emitter_transform_xz");
        if(!groundPlane&&!bill.get("facing_camera_mode").getAsString().equals("lookat_xyz"))throw new IllegalArgumentException("Unsupported facing mode");
        size=expressions(bill.getAsJsonArray("size"),2);color=expressions(component(c,"particle_appearance_tinting").getAsJsonArray("color"),4);
        var uv=bill.getAsJsonObject("uv");textureWidth=uv.get("texture_width").getAsInt();textureHeight=uv.get("texture_height").getAsInt();var flip=uv.getAsJsonObject("flipbook");
        tileWidth=flip.getAsJsonArray("size_UV").get(0).getAsInt();tileHeight=flip.getAsJsonArray("size_UV").get(1).getAsInt();
        baseU=flip.getAsJsonArray("base_UV").get(0).getAsInt();baseV=flip.getAsJsonArray("base_UV").get(1).getAsInt();frames=flip.get("max_frame").getAsInt();fps=flip.get("frames_per_second").getAsDouble();
        stretch=flip.has("stretch_to_lifetime")&&flip.get("stretch_to_lifetime").getAsBoolean();loop=flip.has("loop")&&flip.get("loop").getAsBoolean();
        // Count whole tiles only. A partial strip at the right edge cannot
        // contribute pixels to the next row.
        columns=textureWidth/tileWidth;
        firstRow=(textureWidth-baseU)/tileWidth;
    }
    private static JsonObject component(JsonObject c,String name){return Objects.requireNonNull(c.getAsJsonObject("minecraft:"+name),name);}
    private static double number(JsonObject c,String component,String key,double min,double max){double n=component(c,component).get(key).getAsDouble();if(!Double.isFinite(n)||n<min||n>max)throw new IllegalArgumentException(key);return n;}
    private static Expr[] expressions(JsonArray a,int n){if(a==null||a.size()!=n)throw new IllegalArgumentException("Expression vector length");Expr[] out=new Expr[n];for(int i=0;i<n;i++)out[i]=compile(a.get(i).getAsString());return out;}
    public Sample sample(double age,int index,long seed){
        var rng=new Random(seed+index*7919L);double[] v={age,lifetime,rng.nextDouble(),rng.nextDouble(),rng.nextDouble(),rng.nextDouble(),age};
        double x=position[0].eval(v),y=position[1].eval(v),z=position[2].eval(v),w=size[0].eval(v),h=size[1].eval(v),rot=rotation.eval(v);
        float r=clamp(color[0].eval(v)),g=clamp(color[1].eval(v)),b=clamp(color[2].eval(v)),a=clamp(color[3].eval(v));
        if(!Double.isFinite(x+y+z+w+h+rot)||Math.abs(x)+Math.abs(y)+Math.abs(z)>128)return null;
        int frame=Math.max(0,(int)(stretch?age/lifetime*frames:age*fps));frame=loop?frame%frames:Math.min(frames-1,frame);
        return new Sample(x,y,z,Math.clamp(w,0,4),Math.clamp(h,0,4),rot,r,g,b,a,frame);
    }
    private static float clamp(double n){return Double.isFinite(n)?(float)Math.clamp(n,0,1):0;}
    int tileU(int frame){return frame<firstRow?baseU+frame*tileWidth:((frame-firstRow)%columns)*tileWidth;}
    int tileV(int frame){return frame<firstRow?baseV:baseV+(1+(frame-firstRow)/columns)*tileHeight;}
    public float[] uv(int frame){
        int u=tileU(frame),v=tileV(frame);
        return new float[]{(float)u/textureWidth,(float)v/textureHeight,(float)(u+tileWidth)/textureWidth,(float)(v+tileHeight)/textureHeight};
    }
}
