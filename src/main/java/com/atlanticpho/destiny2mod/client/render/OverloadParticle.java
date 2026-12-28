package com.atlanticpho.destiny2mod.client.render;

/** 80C30A22 work 13 (80C37C32) and burst/core work 2 (80C37BFB).
 * The MC clocks feed host scalar 1, lane 30 (elapsed) and lane 0 (normalized).
 * This is a translation of these two CPU programs, not a general particle VM. */
record OverloadParticle(float u,float v,float slowU,float slowV,float warp,float mask,
                        float cutoff,float gain,float red,float green,float blue,float scale){
    static final float BURST_SECONDS=.24f;
    private static float fract(float t){return t-(float)Math.floor(t);}
    private static float wave(float t){
        t-=(float)Math.rint(t);
        return (8-16*Math.abs(t))*t;
    }
    private static float wander(float x){
        float a=.02f*wave(x*1.83f+.12f)*wave(x*4.08f+.92f);
        float b=.02f*wave(x*3.09f+.37f)*wave(x*1.02f+.33f);
        float c=.28f*wave(x*.39f+.16f)*wave(x*(3f/5.37f)+.26f);
        float d=.28f*wave(x*.87f+.79f)*wave(x*(3f/9.67f)+.54f);
        return Math.clamp((a+c)+(b+d)+.5f,0,1);
    }
    static OverloadParticle sample(int seed,float age,boolean burst){
        // Stage 7 (persistent) or 6 (burst). Reconstruct the same two draws on every frame.
        int a=seed*1664525+1013904223,b=a*1664525+1013904223;
        float x=(a>>>16)/65535f,y=(b>>>16)/65535f;
        float u=fract(age*.05f)*y,v=fract(age*.1f)*(burst?y:x);
        float slow=fract(age*.000001f),warp=fract(age*.01f),mask=.75f+.25f*wander(age*10);
        if(burst){
            float t=Math.clamp(age/BURST_SECONDS,0,1);
            float cutoff=.8f*((-1.957747f*t+2.915493f)*t+.042253f)*t;
            float gain=500*Math.max(0,((-.04f*t+1.08f)*t-2.04f)*t+1);
            float color=((-.76f*t+.52f)*t+1.24f)*t;
            return new OverloadParticle(u,v,slow*y,slow*x,warp,mask,cutoff,gain,
                    .08022f+.91978f*color,.283149f-.111708f*color,1-.9001f*color,1+t);
        }
        float t=Math.clamp(age*.2f,0,1);
        float cutoff=.8f*Math.max(0,(1.957747f*t-2.957747f)*t*t+1);
        float gate=Math.clamp(986895.0625f*Math.min(1,age*5)-986894.0625f,0,1);
        return new OverloadParticle(u,v,slow*y,slow*x,warp,mask,cutoff,
                100*fract(age*.243902f)*gate,.116971f,.533276f,1,1);
    }
}
