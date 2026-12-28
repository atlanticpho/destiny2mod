package com.atlanticpho.destiny2mod.client.render;

/** Blue-white mist and refractive-looking veins, concentrated along the side edges. */
public final class BarricadeAppearance {
    public static float unfold(float age) {
        float t=Math.clamp(age/com.atlanticpho.destiny2mod.ability.AbilityRules.UNFOLD_TICKS,0,1);
        return t*t*(3-2*t);
    }
    public static float birthFlash(float age) {return 1-Math.clamp(age/9f,0,1);}
    public static float edge(float x) {return (float)Math.exp(-Math.max(0,1.5f-Math.abs(x))*10);}
    public static float alpha(float x,float y,float time,float health) {
        float side=edge(x);
        float top=(float)Math.exp(-Math.abs(2-y)*22);
        float mist=.5f+.25f*(float)Math.sin(y*19+x*31-time*2)
            +.25f*(float)Math.sin(y*41-x*13+time);
        float web=Math.abs((float)Math.sin(x*39+4*Math.sin(y*18-time)+2*Math.sin(x*17+y*11)));
        float vein=Math.max(0,1-web/.14f);
        // About 20% opacity, with a slightly stronger mist along the edges.
        float bottom=(float)Math.exp(-Math.abs(y)*22);
        return Math.clamp((.14f+side*(.035f+.035f*mist)+(top+bottom)*.04f
            +vein*.014f)*(.9f+.1f*health),.12f,.26f);
    }
    public static float boundary(float x,float y,float time) {
        float radius=.22f;
        float inset=Math.max(0,radius-Math.min(y,2-y));
        float extent=1.5f-radius+(float)Math.sqrt(Math.max(0,radius*radius-inset*inset));
        return x/1.5f*extent;
    }
    public static float depth(float x){return .16f*(1-x*x/2.25f);}
    private BarricadeAppearance(){}
}
