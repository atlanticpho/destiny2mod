package com.atlanticpho.destiny2mod.enemy.fallen;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.GZIPInputStream;
import net.minecraft.world.phys.Vec3;

/** Fixed common combat/pose samples, loaded by the corresponding entity type
 * registration. Resource-pack models and textures remain client-owned. */
public final class FallenAssets {
    public record Clip(double length,boolean loop,float[][][] frames,float[][] trajectory,int egressFrame) {
        public Clip(double length,boolean loop,float[][][] frames,float[][] trajectory){this(length,loop,frames,trajectory,0);}
        public float[] bone(int bone,double seconds) {return sample(frames,bone,seconds);}
        /** Same 30 Hz interpolation as bone(), writing a caller-owned pose. */
        void sampleInto(double seconds,float[][] dst) {
            double t=Math.max(0,Math.min(frames.length-1,seconds*30));
            int a=(int)t,b=Math.min(a+1,frames.length-1);
            float u=(float)(t-a);
            for(int i=0;i<dst.length;i++){
                float[] left=frames[a][i],right=frames[b][i],out=dst[i];
                for(int j=0;j<6;j++)out[j]=left[j]+(right[j]-left[j])*u;
            }
        }
        public float[] root(double seconds) {return sample(trajectory,seconds);}
        public double playbackSeconds(double elapsed) {
            double t=Math.max(0,elapsed);
            return loop&&length>0?t%length:Math.min(t,length);
        }
    }
    public record Bone(int index,float x,float y,float z,Bone parent) {}
    public record Bank(String[] names,Map<String,Clip> clips,Bone[] bones) {}
    public static final class Choice {
        private String clip;
        private double weight;
        private int bank_row;
        private transient double cumulative;
        public String clip(){return clip;}
        public double weight(){return weight;}
        public int bank_row(){return bank_row;}
    }
    public record Variant(String unit,String tag,String family,String[] textures,String attack,String idle,String walk,Map<String,Choice[]> roles,Map<String,float[][]> sockets,double carried_height,int muzzle_bone,float[] muzzle_anchor) {
        public Variant {
            for(var choices:roles.values()){
                double total=0;
                for(var choice:choices)choice.cumulative=(total+=choice.weight);
            }
        }
    }
    private static final Gson GSON=com.atlanticpho.destiny2mod.resource.manager.ResourceNumbers
            .arrays(new GsonBuilder()).create();

    // These are the packaged common pose banks, independent of client packs.
    // Read clip keys explicitly: Gson's generic Map adapter expects Gson's own tokenizer.
    static Bank readBank(Reader source)throws IOException {
        var in=new com.atlanticpho.destiny2mod.resource.manager.GeometryReader(source);
        String[] names=null;
        float[][] pivots=null;
        int[] parents=null;
        Map<String,Clip> clips=new LinkedHashMap<>();
        in.beginObject();
        while(in.hasNext()){
            switch(in.nextName()){
                case "names" -> names=GSON.fromJson(in,String[].class);
                case "pivots" -> pivots=GSON.fromJson(in,float[][].class);
                case "parents" -> parents=GSON.fromJson(in,int[].class);
                case "clips" -> {
                    in.beginObject();
                    while(in.hasNext()){
                        String name=in.nextName();
                        clips.put(name,GSON.fromJson(in,Clip.class));
                    }
                    in.endObject();
                }
                default -> in.skipValue();
            }
        }
        in.endObject();
        // Each slot remains the source animation and mesh index. Bind parent links in
        // source order, the same order in which the renderer evaluates transforms.
        var bones=new Bone[names.length];
        for(int i=0;i<bones.length;i++){
            float[] p=pivots[i];
            Bone parent=parents[i]<0?null:Objects.requireNonNull(bones[parents[i]],names[i]);
            bones[i]=new Bone(i,p[0],p[1],p[2],parent);
        }
        return new Bank(names,Map.copyOf(clips),bones);
    }
    private static final class Holder {
        static final Map<String,Variant> VARIANTS=loadVariants();
        static final Map<String,Bank> BANKS=new java.util.concurrent.ConcurrentHashMap<>();
    }
    private static Map<String,Variant> loadVariants() {
        try(var in=reader("variants.json",false)) {
            Map<String,Variant> variants=GSON.fromJson(in,new com.google.gson.reflect.TypeToken<LinkedHashMap<String,Variant>>(){}.getType());
            return Collections.unmodifiableMap(variants);
        } catch(IOException e){throw new UncheckedIOException(e);}
    }
    public static Variant variant(FallenVariant v) {return Objects.requireNonNull(Holder.VARIANTS.get(v.id()),v.id());}
    static void registerSpecies(String species) {
        Holder.BANKS.computeIfAbsent(species,s->{try(var in=reader(s+".json.gz",true)){return readBank(in);}catch(IOException e){throw new UncheckedIOException(e);}});
    }
    public static Bank bank(String species) {return Objects.requireNonNull(Holder.BANKS.get(species),species);}
    private static Reader reader(String name,boolean gzip) throws IOException {
        InputStream in=FallenAssets.class.getResourceAsStream("/data/destiny2mod/fallen/"+name);
        if(in==null)throw new FileNotFoundException(name);
        try {return new InputStreamReader(gzip?new GZIPInputStream(in):in,StandardCharsets.UTF_8);}
        catch(IOException | RuntimeException failure){try{in.close();}catch(IOException close){failure.addSuppressed(close);}throw failure;}
    }
    public static Clip clip(FallenVariant v,String name) {return Objects.requireNonNull(bank(v.species()).clips.get(name),name);}
    /** Selector weights are differences of the original cumulative thresholds. */
    public static String choose(FallenVariant v,String role,double roll,String fallback) {
        var choices=variant(v).roles().get(role);if(choices==null||choices.length==0)return fallback;
        double total=choices[choices.length-1].cumulative;
        double threshold=Math.clamp(roll,0,Math.nextDown(1.0))*total;
        for(var c:choices)if(threshold<c.cumulative)return c.clip();
        return choices[choices.length-1].clip();
    }
    public static boolean hasRole(FallenVariant v,String role,String clip) {
        var choices=variant(v).roles().get(role);if(choices==null)return false;
        for(var c:choices)if(c.clip().equals(clip))return true;return false;
    }
    /** Navigation owns locomotion displacement; clips only supply the body pose. */
    public static String locomotionRole(double localX,double localZ,double speed) {
        String direction=Math.abs(localZ)>=Math.abs(localX)?(localZ>=0?"front":"back"):(localX>=0?"left":"right");
        return "move_"+direction+(speed>=.18?"_fast":"_slow");
    }
    public static Vec3 socket(FallenVariant v,String name,double seconds) {
        var source=variant(v);
        var frames=source.sockets.get(name);if(frames==null)frames=source.sockets.get(source.idle);
        double t=Math.max(0,Math.min(frames.length-1,seconds*30));
        int a=(int)t;float u=(float)(t-a);
        var left=frames[a];var right=frames[Math.min(a+1,frames.length-1)];
        return new Vec3(left[0]+(right[0]-left[0])*u,left[1]+(right[1]-left[1])*u,left[2]+(right[2]-left[2])*u);
    }
    private static float[] sample(float[][] frames,double seconds) {
        double t=Math.max(0,Math.min(frames.length-1,seconds*30));int a=(int)t,b=Math.min(a+1,frames.length-1);float u=(float)(t-a);
        var out=new float[frames[0].length];for(int i=0;i<out.length;i++)out[i]=frames[a][i]+(frames[b][i]-frames[a][i])*u;return out;
    }
    private static float[] sample(float[][][] frames,int bone,double seconds) {
        double t=Math.max(0,Math.min(frames.length-1,seconds*30));int a=(int)t,b=Math.min(a+1,frames.length-1);float u=(float)(t-a);
        var out=new float[6];for(int i=0;i<6;i++)out[i]=frames[a][bone][i]+(frames[b][bone][i]-frames[a][bone][i])*u;return out;
    }
    private FallenAssets() {}
}
