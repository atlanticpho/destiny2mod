package com.atlanticpho.destiny2mod.ability;

/** Original AD86 independent 8B42 translation, not the completed rig root.
 * Actor admission, SOURCE_ONCE retiming, vertical ownership and MC collisions
 * are explicit MC adapters; the original movement creator remains unknown. */
public final class NativeBladeRootMotion {
    public static final int ACTION=141,DURATION=40,FRAMES=60;
    public static final long INVENTORY=375052471L;
    public static final String RESOURCE_SHA256="70a0b95103cc11e9a44aa1e766d57b913359f578f019b99a512c0a842f0f30cd";
    static final class Source {
        final float[] z=new float[FRAMES];final int action;final long inventoryHash;final String source;
        Source(GuardianAdditionalComponents.Inputs inputs){
            try{
                var root=inputs.json("/data/destiny2mod/native_blade_root_motion.json");
                var policy=root.getAsJsonObject("MC_adapter");var track=root.getAsJsonObject("translation");
                action=policy.get("action").getAsInt();source=root.get("source").getAsString();inventoryHash=inputs.inventoryForAction(action);
                float scale=track.getAsJsonArray("ranges").get(2).getAsFloat()*(1f/65535f);
                float offset=track.getAsJsonArray("offsets").get(2).getAsFloat();
                var words=track.getAsJsonArray("words");
                for(int i=0;i<FRAMES;i++)z[i]=words.get(i).getAsJsonArray().get(2).getAsInt()*scale+offset;
            }catch(java.io.IOException error){throw new IllegalStateException("Cannot read own AD86 trajectory",error);}
        }
    }
    static Source loadDefinitions(GuardianAdditionalComponents.Inputs inputs){return new Source(inputs);}
    public static float sourceFrame(double acceptedElapsed){
        if(!Double.isFinite(acceptedElapsed))throw new IllegalArgumentException("Actual accepted time required");
        return (float)(Math.clamp(acceptedElapsed,0,DURATION)*(FRAMES-1)/DURATION);
    }
    /** Original type2 translation: quantize endpoints first, then float lerp.
     * This is not a fitted curve through exported integer-frame floats. */
    public static float sourceZAtFrame(float frame){
        if(!Float.isFinite(frame))throw new IllegalArgumentException("Finite source frame required");
        var s=GuardianSkillDefinitions.additionalComponents().bladeRootMotion();float time=Math.clamp(frame,0,FRAMES-1);int a=(int)time,b=Math.min(a+1,FRAMES-1);float f=time-a;
        float first=s.z[a],second=s.z[b];
        return first+(second-first)*f;
    }
    public static double height(double elapsed){return NativeSkillMetric.blocks(sourceZAtFrame(sourceFrame(elapsed))-sourceZAtFrame(0));}
    public record Step(int actualTick,double elapsed,float sourceFrame,float sourceZ,double wantedDy,boolean firstAlignment){}
    /** Once-per-actual-tick cursor shared by server and local movement. A
     * collision consumes its source interval; it never stores blocked lift. */
    public static final class Cursor {
        public final long identity,start;public final double anchorY;
        private int lastTick=Integer.MIN_VALUE;private double elapsed,height;private Step step;
        private final float initialZ;
        private final NativeCastTranslations.Track translation;
        public Cursor(long identity,long start,double anchorY){this(identity,start,anchorY,ACTION);}
        public Cursor(long identity,long start,double anchorY,int action){
            translation=action==ACTION?null:NativeCastTranslations.verticalTrack(action);
            initialZ=translation==null?sourceZAtFrame(0):0;
            if(identity<=0||start<0||!Double.isFinite(anchorY))throw new IllegalArgumentException("Paid cast and anchor required");
            this.identity=identity;this.start=start;this.anchorY=anchorY;
        }
        public Step consume(int tick,double acceptedElapsed,double currentY){
            if(tick<=lastTick||!Double.isFinite(acceptedElapsed)||acceptedElapsed<elapsed||acceptedElapsed<0||acceptedElapsed>(translation==null?DURATION:translation.duration))return null;
            boolean first=step==null;
            float frame=translation==null?sourceFrame(acceptedElapsed):translation.frame(acceptedElapsed);
            float z=translation==null?sourceZAtFrame(frame):translation.sample(frame);
            double next=translation==null?NativeSkillMetric.blocks(z-initialZ):NativeSkillMetric.blocks(z);
            double dy=first?anchorY+next-currentY:next-height;
            lastTick=tick;elapsed=acceptedElapsed;height=next;
            return step=new Step(tick,acceptedElapsed,frame,z,dy,first);
        }
        public Step last(){return step;}
        public double sourceHeight(){return height;}
    }
    private NativeBladeRootMotion(){}
}
