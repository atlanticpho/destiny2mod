package com.atlanticpho.destiny2mod.client.animation.statemachine;

import java.util.ArrayList;
import java.util.List;

/** Recovered 1044FE0 control composition, before control-rig evaluation.
 * Controls are qx,qy,qz,qw,tx,ty,tz,scale; masks are scale, quaternion, xyz.
 * A layer must already contain the activity accumulator's grouped sources.
 * Duplicate IDs are rejected: the original low-level duplicate sort is not stable.
 * No gameplay weight, source time or missing input is manufactured here.
 */
public final class NativeControlCompositor {
    private static final float MIN_WEIGHT = 0.0001f; // original 1BA64E4
    private static final float FULL_WEIGHT = 0.9999f; // original 1BCCED4
    private NativeControlCompositor() {}

    public record Sample(int compositionMode, int acceptedControls, float[][] controls, int[][] masks) {
        public Sample {
            if (compositionMode != 0 && compositionMode != 1 && compositionMode != 2)
                throw new IllegalArgumentException("Unverified original control composition mode " + compositionMode);
            if (acceptedControls < 0 || acceptedControls > controls.length || masks.length != 3)
                throw new IllegalArgumentException("Invalid original control prefix/masks");

        }
    }
    public record Source(Sample sample, float weight) {
        public Source { if (!Float.isFinite(weight) || weight < 0) throw new IllegalArgumentException("Invalid source weight"); }
    }
    public record Layer(int id, float weight, boolean special, boolean enabled, List<Source> sources) {
        public Layer {
            if (id < 0 || id > 65535 || !Float.isFinite(weight) || weight < 0 || weight > 1 || sources.size() > 64)
                throw new IllegalArgumentException("Invalid original layer inputs");
            sources = List.copyOf(sources);
        }
        public Layer(int id, float weight, List<Source> sources) { this(id, weight, false, true, sources); }
    }

    /** A sampled request before rig/IK and MC retargeting. The optional base
     * belongs to the host locomotion provider of a sparse secondary request. */
    public record Pose(List<Layer> layers,float[][] base) {
        public Pose { layers=List.copyOf(layers); }
        public Pose(List<Layer> layers){this(layers,null);}
    }
    public record Activity(Pose pose,int group,float weight) {}

    /** 714050/B5E740 keep primary and secondary requests in separate groups.
     * Normalize inside each group, preserve secondary opacity, and group the
     * route layers before 51AD70. Rig and auxiliary solve run only afterwards.
     * Request selection and a secondary-only locomotion base are MC inputs. */
    public static float[][] composeActivities(float[][] rest,List<Activity> requests) {
        float primary=0,secondary=0;float[][] base=rest;
        for(var request:requests){
            if(!Float.isFinite(request.weight)||request.weight<0||request.group<1||request.group>2)
                throw new IllegalArgumentException("Invalid activity contribution");
            if(request.weight<=MIN_WEIGHT)continue;
            if(request.group==1)primary+=request.weight;
            else {secondary+=request.weight;if(base==rest&&request.pose.base!=null)base=request.pose.base;}
        }
        var result=primary>MIN_WEIGHT?composeCurrent(rest,grouped(requests,1,primary,1)):copy(base);
        return secondary>MIN_WEIGHT?composeCurrent(rest,result,grouped(requests,2,secondary,Math.min(1,secondary))):result;
    }
    private static List<Layer> grouped(List<Activity> requests,int group,float total,float opacity){
        var sources=new java.util.TreeMap<Integer,List<Source>>();
        for(var request:requests){
            if(request.group!=group||request.weight<=MIN_WEIGHT)continue;
            for(var layer:request.pose.layers){
                if(!layer.enabled||layer.weight<=MIN_WEIGHT)continue;
                int key=layer.id|(layer.special?65536:0);
                var out=sources.computeIfAbsent(key,k->new ArrayList<>());
                // Inner pose-space/travel stacks already carry successive
                // fractions. Recover their independent contribution before
                // combining requests; never multiply fractions as weights.
                float remaining=request.weight/total*layer.weight;
                int start=out.size();
                for(int i=layer.sources.size()-1;i>=0;i--){
                    var source=layer.sources.get(i);
                    float weight=i==0?remaining:remaining*source.weight;
                    if(weight>0)out.add(new Source(source.sample,weight));
                    remaining*=1-source.weight;
                }
                for(int a=start,b=out.size()-1;a<b;a++,b--)java.util.Collections.swap(out,a,b);
            }
        }
        var result=new ArrayList<Layer>(sources.size());
        for(var entry:sources.entrySet()){
            float sum=0;var fractions=entry.getValue();
            for(int i=0;i<fractions.size();i++){
                var source=fractions.get(i);
                sum+=source.weight;
                fractions.set(i,new Source(source.sample,source.weight/sum));
            }
            result.add(new Layer(entry.getKey()&65535,Math.min(1,sum)*opacity,(entry.getKey()&65536)!=0,true,fractions));
        }
        return result;
    }

    /** Source activity contributions are grouped once; layer opacity is capped,
     * while source ratios retain their original unbounded sum. */
    static Layer accumulated(int id, ArrayList<Source> sources) {
        if (sources.size() > 4) throw new IllegalArgumentException("Original activity accumulator capacity exceeded");
        float total = 0;
        for (Source s : sources) total += s.weight;
        if (total == 0) return new Layer(id, 0, List.of());
        // The caller hands off its own contribution list. The baseline has separate slots.
        for (int i=0;i<sources.size();i++) {
            Source s=sources.get(i);
            sources.set(i,new Source(s.sample,s.weight / total));
        }
        return new Layer(id, Math.min(1, total), sources);
    }

    public static float[][] compose(float[][] rest, List<Layer> input) {
        return compose(rest, rest, input);
    }

    public static float[][] compose(float[][] rest, float[][] initial, List<Layer> input) {
        return compose(rest, initial, input, false);
    }

    /** Current 51AD70 grouped requests already store successive blend
     * fractions. Three-source pose-space requests must consume those original
     * values directly; FP1044FE0's independent accumulator remains unchanged. */
    public static float[][] composeCurrent(float[][] rest,List<Layer> input) {
        return compose(rest,rest,input,true);
    }
    public static float[][] composeCurrent(float[][] rest,float[][] initial,List<Layer> input) {
        return compose(rest,initial,input,true);
    }
    private static float[][] compose(float[][] rest,float[][] initial,List<Layer> input,boolean currentFractions) {
        if (rest.length != initial.length) throw new IllegalArgumentException("Control basis size mismatch");
        float[][] result = copy(initial);
        List<Layer> layers=input;
        if(input.size()>1){
            layers=new ArrayList<>(input);
            layers.sort((a,b)->a.special==b.special?Integer.compare(a.id,b.id):Boolean.compare(a.special,b.special));
        }
        int previous=-1;
        for (Layer layer : layers) {
            int key = layer.id | (layer.special ? 65536 : 0);
            // Equal keys are adjacent in the original special/id order.
            if (previous==key) throw new IllegalArgumentException("Activity layers must be grouped before original control composition");
            previous=key;
            if (!layer.enabled || layer.weight <= MIN_WEIGHT) continue;
            int mode=-1,count=0;
            for (Source source : layer.sources) if (source.weight > MIN_WEIGHT) {
                if(count++==0)mode=source.sample.compositionMode;
            }
            if (count==0) continue;
            if(mode==2&&!currentFractions)
                throw new IllegalArgumentException("Current mode2 requires the original 51AD70 body consumer");
            float[][] mixed = null;
            byte[] touched = new byte[rest.length];
            float cumulative = 0;
            for (Source source : layer.sources) {
                if(source.weight<=MIN_WEIGHT)continue;
                Sample sample = source.sample;
                if (sample.compositionMode != mode) throw new IllegalArgumentException("Mixed original composition modes in one layer");
                if (sample.acceptedControls > rest.length) throw new IllegalArgumentException("Source prefix exceeds owned rig");
                // Current 51AD70 mode2 is a sparse absolute override: its full
                // branch writes codec lanes directly, partial branch5 calls
                // 174DB30. It must not enter mode1's additive multiply path.
                boolean single=count==1;
                float[][] value = single ? sample.controls : mode != 1 ? copy(rest) : identity(rest.length);
                for (int kind = 0; kind < 3; kind++) for (int id : sample.masks[kind]) {
                    if (id >= sample.acceptedControls) continue;
                    touched[id] |= (byte)(1<<kind);
                    if(single)continue;
                    if (kind == 0) value[id][7] = sample.controls[id][7];
                    else if (kind == 1) System.arraycopy(sample.controls[id], 0, value[id], 0, 4);
                    else System.arraycopy(sample.controls[id], 4, value[id], 4, 3);
                }
                cumulative += source.weight;
                if (mixed == null) mixed = value;
                else blend(mixed, value, currentFractions ? source.weight : source.weight / cumulative, sample.acceptedControls);
            }
            float w = layer.weight;
            float[] partial=mode==1&&w<=FULL_WEIGHT?new float[4]:null;
            for (int i = 0; i < result.length; i++) {
                if(touched[i]==0)continue;
                float[] out = result[i], value = mixed[i];
                if ((touched[i]&1)!=0) out[7] = mode != 1
                    ? (w > FULL_WEIGHT ? value[7] : out[7] + w * (value[7] - out[7]))
                    : out[7] * (w > FULL_WEIGHT ? value[7] : 1 + w * (value[7] - 1));
                if ((touched[i]&2)!=0) {
                    if (mode != 1) {
                        if (w > FULL_WEIGHT) System.arraycopy(value, 0, out, 0, 4);
                        else nlerp(out, value, w);
                    } else {
                        float[] delta = value;
                        if (w <= FULL_WEIGHT) {
                            delta=partial;delta[0]=delta[1]=delta[2]=0;delta[3]=1;
                            nlerp(delta,value,w);
                        }
                        multiply(out, delta);
                    }
                }
                if ((touched[i]&4)!=0) for (int k = 4; k < 7; k++) out[k] = mode != 1
                    ? (w > FULL_WEIGHT ? value[k] : out[k] + w * (value[k] - out[k]))
                    : out[k] + (w > FULL_WEIGHT ? value[k] : w * value[k]);
            }
        }
        return result;
    }

    private static void blend(float[][] out, float[][] value, float alpha, int prefix) {
        for (int i=0; i<prefix; i++) {
            nlerp(out[i], value[i], alpha);
            for (int k=4; k<8; k++) out[i][k] += alpha * (value[i][k] - out[i][k]);
        }
    }
    /** 103FBA0/103FE60 use hemisphere-corrected normalized linear interpolation,
     * not spherical interpolation. CPU reciprocal-square-root seed differs;
     * normalization parity is bounded against actual original instructions. */
    static void nlerp(float[] out, float[] value, float alpha) {
        nlerp(out,value,0,alpha);
    }
    static void nlerp(float[] out, float[] value, int base, float alpha) {
        float dot = (out[0]*value[base+0]+out[2]*value[base+2]) + (out[1]*value[base+1]+out[3]*value[base+3]);
        float sign = dot < 0 ? -1 : 1;
        for (int k=0; k<4; k++) out[k] += alpha * (sign*value[base+k]-out[k]);
        float squared = (out[0]*out[0]+out[2]*out[2]) + (out[1]*out[1]+out[3]*out[3]);
        if (!(squared > 0) || !Float.isFinite(squared)) throw new IllegalArgumentException("Degenerate source quaternion");
        float inverse = (float)(1 / Math.sqrt(squared));
        for (int k=0; k<4; k++) out[k] *= inverse;
    }
    private static void multiply(float[] out, float[] b) {
        float x=out[0],y=out[1],z=out[2],w=out[3];
        out[0]=((x*b[3]+w*b[0])+y*b[2])-z*b[1];
        out[1]=((y*b[3]+w*b[1])+z*b[0])-x*b[2];
        out[2]=((z*b[3]+w*b[2])+x*b[1])-y*b[0];
        out[3]=((w*b[3]-x*b[0])-y*b[1])-z*b[2];
    }
    private static float[][] copy(float[][] value) {
        float[][] out = new float[value.length][];
        for (int i=0;i<value.length;i++) { if (value[i].length!=8) throw new IllegalArgumentException("Eight control floats required"); out[i]=value[i].clone(); }
        return out;
    }
    private static float[][] identity(int count) {
        float[][] out=new float[count][8];
        for (float[] c:out) { c[3]=1; c[7]=1; }
        return out;
    }
}
