package com.atlanticpho.destiny2mod.client.render;

import net.minecraft.world.phys.Vec3;

/** Original strip order with float32 per-segment source parameters. Adjacent
 * identical material layers share a submission, never fewer strip quads. */
final class NativeBeamBatch extends NativeQuadBatch<NativeBeamBatch.Draw> {
    static final int TEXELS=5;
    NativeBeamBatch(){super(TEXELS,131072);}
    @Override Draw newDraw(){return new Draw();}
    static final class Draw extends NativeQuadBatch.Draw {
        final float[][] prism=new float[NativeBeamUniforms.PRISM_KEYS.length][];
        NativeBeamEffects.Layer layer;float scale;
        void reset(NativeBeamEffects.Layer next,float metres){layer=next;scale=metres;}
    }
    int segment(NativeBeamEffects.Layer layer,float scale,float[] tint,
        float visibility,float bias,float gain,float intensity,float[] uv,float[] mask,float phase,NativeBeamUniforms prism){
        if(states>=CAPACITY)throw new IllegalStateException("Source beam segment budget exceeded");
        if(prism!=null||current==null||current.layer!=layer||Float.floatToRawIntBits(current.scale)!=Float.floatToRawIntBits(scale)){
            nextDraw();
            current.reset(layer,scale);
            if(prism!=null)for(int i=0;i<current.prism.length;i++)current.prism[i]=prism.value(NativeBeamUniforms.PRISM+i,0);
        }
        int row=states++;
        parameters.put(tint[0]).put(tint[1]).put(tint[2]).put(1);
        parameters.put(visibility).put(bias).put(gain).put(intensity);
        parameters.put(uv[0]).put(uv[1]).put(uv[2]).put(uv[3]);
        if(mask==null)parameters.put(1).put(1).put(0).put(0);
        else parameters.put(mask[0]).put(mask[1]).put(mask[2]).put(mask[3]);
        parameters.put(phase).put(0).put(0).put(0);
        return row;
    }
    void quad(Vec3[] q,float start,float end,int state){
        for(int i=0;i<4;i++){
            var v=q[i];builder.addVertex(pose,(float)v.x,(float)v.y,(float)v.z).setColor(0xffffffff)
                .setUv(i<2?start:end,i==1||i==2?1:0).setOverlay(state).setLight(0xf000f0).setNormal(0,0,1);
        }
        current.quads++;
    }
}
