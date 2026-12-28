package com.atlanticpho.destiny2mod.client.sound;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;

/** Compiled voice parameters; unresolved source inputs remain in the profile
 * and are never replaced with made-up defaults. */
public final class NativeAudioRtpcMix {
    @FunctionalInterface public interface Inputs { float sample(String hash); }
    private final float volumeDb,pitchCents;
    public static final class Definition {
        private final float volumeDb,pitchCents;private final List<NativeAudioCurve> curves;
        private final VolumeLfo modulator;
        private Definition(float volumeDb,float pitchCents,List<NativeAudioCurve> curves,VolumeLfo modulator){this.modulator=modulator;this.volumeDb=volumeDb;this.pitchCents=pitchCents;this.curves=List.copyOf(curves);}
    }
    private final List<NativeAudioCurve> curves;
    private float gain,pitch,positioningBlend=Float.NaN;
    private final VolumeLfo modulator;
    private volatile float control;
    // Wwise v150, additive volume driven by a two-curve, countdown-controlled LFO.
    // MC adapter: evaluate the bank graphs once on reload. The stream owns oscillator phase.
    private static final class VolumeLfo {
        final String input;
        final float[] gain=new float[1025];
        final float[][] frequency,smoothing;
        final float hz,depth,duty;
        VolumeLfo(JsonObject spec,NativeAudioCurve volume){
            var p=spec.getAsJsonObject("properties");
            if(p.get("0").getAsInt()!=1||p.get("3").getAsFloat()!=0||p.get("5").getAsInt()!=2
                    ||volume.property!=0||volume.accumulation!=2)throw new IllegalArgumentException("Unsupported LFO shape");
            hz=p.get("4").getAsFloat();
            depth=p.get("2").getAsFloat()*.01f;
            duty=p.get("7").getAsFloat()*.01f;
            var rows=spec.getAsJsonArray("controls");
            if(rows.size()!=2)throw new IllegalArgumentException("Unsupported LFO control count");
            var sm=rows.get(0).getAsJsonObject();
            var rate=rows.get(1).getAsJsonObject();
            input=rate.get("parameter").getAsString();
            if(!input.equals(sm.get("parameter").getAsString())||!(hz>0&&depth>=0&&depth<=1&&duty>0&&duty<1))
                throw new IllegalArgumentException("Unsupported LFO controls");
            frequency=points(rate,2,0);
            smoothing=points(sm,4,3);
            for(int i=0;i<gain.length;i++)gain[i]=(float)Math.pow(10,volume.sample(i/1024f)/20.);
        }
        static float[][] points(JsonObject row,int prop,int scaling){
            if(row.get("property").getAsInt()!=prop||row.get("scaling").getAsInt()!=scaling
                    ||row.get("accumulation").getAsInt()!=1)throw new IllegalArgumentException("Unsupported LFO control");
            var points=row.getAsJsonArray("points");
            var table=new float[points.size()][3];
            for(int i=0;i<table.length;i++){
                var p=points.get(i).getAsJsonObject();
                int mode=p.get("interpolation").getAsInt();
                float x=p.get("x").getAsFloat(),y=p.get("y").getAsFloat();
                if((mode!=4&&mode!=9)||!Float.isFinite(x)||!Float.isFinite(y)||i>0&&x<=table[i-1][0])
                    throw new IllegalArgumentException("Unsupported LFO curve");
                table[i][0]=x;table[i][1]=y;table[i][2]=mode;
            }
            if(table.length<2)throw new IllegalArgumentException("Empty LFO control");
            return table;
        }
        static float sample(float[][] p,float x){
            if(x<=p[0][0])return p[0][1];
            for(int i=1;i<p.length;i++)if(x<p[i][0]){
                var a=p[i-1];var b=p[i];
                return a[2]==9?a[1]:a[1]+(b[1]-a[1])*(x-a[0])/(b[0]-a[0]);
            }
            return p[p.length-1][1];
        }
    }
    public static final class Oscillator {
        private double phase;
        private float smoothed,step,alpha;
        private NativeAudioRtpcMix source;
        private float control;
        public float next(NativeAudioRtpcMix mix){
            var m=mix.modulator;
            if(m==null)return 1;
            float x=mix.control;
            if(mix!=source||x!=control){
                source=mix;control=x;
                step=Math.max(0,m.hz+VolumeLfo.sample(m.frequency,x))/48000f;
                float smooth=(float)Math.pow(10,VolumeLfo.sample(m.smoothing,x))*.01f;
                alpha=Math.min(1,step/Math.max(1e-6f,smooth));
            }
            // Approximate the source PWM smoothing with a single-pole filter at PCM rate.
            smoothed+=((phase<m.duty?m.depth:0)-smoothed)*alpha;
            phase+=step;
            if(phase>=1)phase-=Math.floor(phase);
            return m.gain[Math.clamp(Math.round(smoothed*1024),0,1024)];
        }
    }
    public NativeAudioRtpcMix(JsonObject source){this(prepare(source));}
    public NativeAudioRtpcMix(Definition definition){
        volumeDb=definition.volumeDb;pitchCents=definition.pitchCents;curves=definition.curves;modulator=definition.modulator;
        gain=(float)Math.pow(10,volumeDb/20.);pitch=(float)Math.pow(2,pitchCents/1200.);
    }
    public static Definition prepare(JsonObject source){
        float volumeDb=source==null?0:source.get("volume_db").getAsFloat();
        float pitchCents=source==null?0:source.get("pitch_cents").getAsFloat();
        var curves=new ArrayList<NativeAudioCurve>();
        VolumeLfo lfo=null;
        if(source!=null&&source.has("rtpc_curves"))for(var row:source.getAsJsonArray("rtpc_curves")){
            var spec=row.getAsJsonObject();
            var curve=new NativeAudioCurve(spec);
            if(spec.has("lfo")){
                if(lfo!=null)throw new IllegalArgumentException("Multiple voice LFOs");
                lfo=new VolumeLfo(spec.getAsJsonObject("lfo"),curve);
            }else curves.add(curve);
        }
        return new Definition(volumeDb,pitchCents,curves,lfo);
    }
    public void update(Inputs inputs){update(inputs,false);}
    public void updateSpatial(Inputs inputs){update(inputs,true);}
    private void update(Inputs inputs,boolean continuousPositioning){
        float volume=volumeDb,cents=pitchCents,blend=Float.NaN;
        if(modulator!=null){
            float sample=inputs.sample(modulator.input);
            if(!Float.isFinite(sample))throw new IllegalArgumentException("Nonfinite volume LFO input");
            control=sample;
        }
        for(var curve:curves){
            float value=curve.sample(inputs.sample(curve.parameter));
            if(curve.property==42){
                if(!Float.isFinite(value)||value<0||value>100)throw new IllegalArgumentException("Invalid listener blend");
                if(!continuousPositioning&&value!=0&&value!=100)throw new IllegalStateException("Host requires binary native listener positioning");
                blend=value;continue;
            }
            float current=curve.property==0?volume:cents;
            float result=switch(curve.accumulation){
                case 1 -> value;
                case 2 -> current+value;
                case 3 -> current*value;
                case 5 -> Math.max(current,value);
                default -> throw new IllegalStateException("Unknown source accumulation");
            };
            if(curve.property==0)volume=result;else cents=result;
        }
        gain=(float)Math.pow(10,volume/20.);pitch=(float)Math.pow(2,cents/1200.);
        positioningBlend=blend;
        if(!Float.isFinite(gain)||!Float.isFinite(pitch)||gain<0||pitch<=0)
            throw new IllegalArgumentException("Invalid original voice parameter result");
    }
    public float gain(){return gain;}
    public float pitch(){return pitch;}
    /** NaN means no authored positioning override; 0 is 2D and 100 is 3D. */
    public float positioningBlend(){return positioningBlend;}
    public int boundCurves(){return curves.size();}
}
