#version 150
#extension GL_ARB_texture_query_lod : require
#moj_import <destiny2_source_sampling.glsl>
uniform sampler2D Sampler0;
uniform float DitherLowAlpha;
uniform sampler2D SourceMaskAtlas,SourceMaskNoise;
uniform float SourceMovingMask,SourceNoise;
uniform vec3 SourceTint;
uniform vec4 SourceControl,SourceColorUV,SourceNoiseUV;
uniform float SourceTraceMode;
uniform vec2 SourceTraceFlips;
uniform vec4 SourceTraceNoise;
uniform sampler2D SourceTracePalette;
uniform vec4 SourceTraceA,SourceTraceB,SourceTraceC,SourceTraceAtlas;
uniform float SourceTraceTileCount;
#moj_import <destiny2_trace_muzzle.glsl>
in vec2 texCoord;
in vec4 tint;
out vec4 fragColor;
void main(){
    if(SourceTraceMode>0.5){
        vec2 uv=SourceTraceMode<1.5?round(SourceTraceFlips)*(vec2(1.0)-2.0*texCoord)+texCoord:texCoord;
        vec4 mask=texture(Sampler0,uv);
        vec4 control=SourceControl;control.w*=tint.a;
        if(SourceTraceMode<1.5)fragColor=sourceTraceRound(mask,SourceTint,control);
        else if(SourceTraceMode<2.5)fragColor=sourceTraceNeedle(mask,SourceTint,control);
        else if(SourceTraceMode<3.5)fragColor=sourceTraceNoise(mask,texCoord,SourceTraceNoise,SourceTint,control);
        else if(SourceTraceMode<5.5)fragColor=sourceTraceHalo(texCoord,SourceTint,control,SourceTraceA,SourceTraceB,SourceTraceC);
        else if(SourceTraceMode<6.5)fragColor=sourceTracePalette(texCoord,SourceTint,control,SourceTraceA,SourceTraceAtlas,SourceTraceTileCount);
        else fragColor=sourceTraceAxis(texCoord,SourceTint,control,SourceTraceA,SourceTraceAtlas,SourceTraceTileCount);
        return;
    }
    if(SourceMovingMask>0.5){
        // Source S2: authored mip chain, trilinear wrap and -0.5 bias.
        // Sample in world pixels so the native implicit derivatives survive.
        vec2 noise=sourceHardwareMip(SourceMaskNoise,texCoord*SourceNoiseUV.xy+SourceNoiseUV.zw).xy;
        vec2 uv=noise*SourceNoise+texCoord;
        uv=SourceNoise*vec2(-0.5)+uv;
        float mask=clamp(sourceHardwareMip(SourceMaskAtlas,uv).r*SourceControl.y+SourceControl.z,0.0,1.0);
        vec3 colour=max(vec3(0),(sourceHardwareMip(Sampler0,texCoord*SourceColorUV.xy+SourceColorUV.zw).rgb-2.51188652e-7)*1.00000024);
        if(all(lessThan(colour*mask,vec3(0.000001))))discard;
        fragColor=vec4(colour*SourceTint*SourceControl.x*(mask*SourceControl.w)*tint.rgb,0);
        return;
    }
    vec4 c=texture(Sampler0,texCoord)*tint;
    // Source smoke uses 1e-6; the vanilla .1 threshold removes the whole puff.
    if(c.a<0.000001)discard;
    // SDR adapter: unbiased spatial coverage for fades below one display step.
    // The source alpha is not amplified; the 8x8 mean retains it to 1/2048.
    if(DitherLowAlpha>0.5&&c.a<0.03125){
        ivec2 p=ivec2(gl_FragCoord.xy)&7;
        int threshold=0;
        for(int i=0;i<3;i++){
            int x=(p.x>>i)&1,y=(p.y>>i)&1;
            threshold|=(((x^y)<<1)|y)<<(2*(2-i));
        }
        c.a=floor(c.a*32.0+(float(threshold)+0.5)/64.0)/32.0;
        if(c.a==0.0)discard;
    }
    fragColor=c;
}
