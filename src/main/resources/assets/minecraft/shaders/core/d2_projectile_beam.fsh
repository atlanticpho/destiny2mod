#version 150
uniform sampler2D Sampler0,SourceMask,SourcePalette;
#ifndef D2_BEAM_BATCH
uniform vec3 Tint;
uniform vec4 Control,UVTransform,MaskTransform;
uniform float PalettePhase;
#else
flat in vec3 Tint;
flat in vec4 Control,UVTransform,MaskTransform;
flat in float PalettePhase;
#endif
uniform float MaskMix,Mode,PaletteMaxLod;
in vec2 sourceUV;
in vec3 viewDelta;
out vec4 fragColor;
#moj_import <d2_beam_core.glsl>
// Original additive outer beams. Visibility/depth/exposure are passed by the
// source contract or explicitly adapted by MC, not hardcoded weapon colours.
#ifdef D2_BEAM_BATCH
uniform sampler2D PrismDetail;
uniform vec4 Prism2,Prism3,Prism4,Prism5,Prism7,Prism10,Prism11,Prism12,Prism13;
vec2 prismCycle(vec2 x){
    vec2 d=x-round(x);
    d*=8.-16.*abs(d);
    return d*(.775+.225*abs(d));
}
// 80CEB477 PS. cb9/10 arrive through the strip, remaining TFX vectors
// come from the particle instance. MC hard depth, neutral scene lighting.
vec4 prismLayer(vec2 coord,vec4 a,vec4 b,float gain,vec3 delta){
    vec2 wave=texture(Sampler0,coord*Prism5.xy+Prism5.zw).rg-.5;
    float shape=max(0.,1.-2.*abs(coord.y+.2*wave.y-.5));
    vec2 p=abs(coord-vec2(0.,.5));
    float sum=p.x+p.y;
    float angle=sum>1.e-5 ? 6.28318548*(1.-fract((p.x-p.y)/sum*.125+.375)) : 3.14159274;
    float radius=sqrt(length(p));
    float cycle=(Prism11.w+angle)/Prism12.y;
    float turn=abs(sign(cycle)*fract(abs(cycle))*Prism12.y-Prism12.x)/(1.+radius);
    vec2 spin=prismCycle(vec2(.25,0.)+turn*.159154937)*radius;
    vec2 shift=texture(Sampler0,spin*Prism3.xy+Prism3.zw).rg-.5;
    float dust=texture(SourcePalette,spin*Prism4.xy+Prism4.zw+shift*Prism10.w).r;
    float ramp=sqrt(max(texture(SourceMask,vec2(.2*dust,0.)).g,0.));
    float noise=max(texture(SourcePalette,coord*Prism2.xy+Prism2.zw).r,0.);
    float edge=clamp(1.5-20.*abs(coord.y-1.),0.,1.);
    float band=edge>=.3?0.:.275*(1.-clamp(10.*(edge-.2),0.,1.));
    shape*=min(1.,ramp)+25.*noise*noise*noise*pow(band,1.5);
    vec2 warp=texture(Sampler0,coord*b.xy+b.zw).rg-.5;
    shape*=clamp(texture(PrismDetail,(coord+warp*.1)*a.xy+a.zw).r,0.,1.);
    float alpha=clamp(shape*gain,0.,1.)*clamp(4.*length(delta)-2.,0.,1.);
    if(alpha<.000001)discard;
    float t=clamp(abs(coord.y+Prism7.z)*Prism7.y+Prism7.x,0.,1.);
    vec3 red=vec3(1.,.1333333,.1333333);
    vec3 base=mix(vec3(dot(red,vec3(.3,.59,.11))),red,Prism13.y);
    vec3 rgb=mix(base,vec3(.1454545,.4251238,1.),1.-abs(2.*t-1.));
    return vec4(rgb*alpha,alpha);
}
#endif
vec4 sourceBeamOuter(vec2 uv,vec3 delta,vec3 tint,vec4 control,vec4 uvTransform,
                     vec4 maskTransform,float maskMix,int mode,float phase){
    #ifdef D2_BEAM_BATCH
    if(mode==4)return prismLayer(uv,uvTransform,maskTransform,control.z,delta);
    #endif
    if(mode==3){
        // Source t0 displaces the shared sampling coordinates of t1 and t2.
        vec2 offset=texture(Sampler0,uv*maskTransform.xy+maskTransform.zw).rg-vec2(.5);
        vec2 source=(uv+offset*phase)*uvTransform.xy+uvTransform.zw;
        float coverage=clamp(mix(maskMix,texture(SourceMask,source).r,texture(SourcePalette,source).r)*control.z,0.,1.);
        if(coverage<.000001)discard;
        return vec4(tint*control.w*clamp(coverage*control.x,0.,1.),0.);
    }
    float distanceFade=clamp(length(delta)*.288991988-.155968994,0,1);
    float mask=texture(Sampler0,uv*uvTransform.xy+uvTransform.zw).r;
    mask=clamp(mix(maskMix,mask,distanceFade)*control.z+control.y,0,1);
    vec3 colour;
    if(mode==1){
        float c=max(0,(texture(SourceMask,uv*maskTransform.xy+maskTransform.zw).r-2.51188652e-7)*1.00000024);
        if(c*mask<.000001)discard;
        colour=tint*c*control.w;
    }else{
        float c=pow(max(texture(SourceMask,uv*maskTransform.xy+maskTransform.zw).r,0),2.20000005);
        vec2 puv=vec2(c,phase);vec2 size=vec2(textureSize(SourcePalette,0));
        vec2 dx=dFdx(puv)*size,dy=dFdy(puv)*size;
        float lod=clamp(floor(.5*log2(max(1e-20,max(dot(dx,dx),dot(dy,dy))))),0,PaletteMaxLod);
        vec3 sampleColour=max((textureLod(SourcePalette,puv,lod).rgb-2.51188652e-7)*1.00000024,vec3(0));
        if(all(lessThan(sampleColour*mask,vec3(.000001))))discard;
        colour=tint*sampleColour*control.w;
    }
    return vec4(colour*clamp(mask*control.x,0,1),0);
}

void main(){fragColor=Mode<.5?sourceBeamCore(sourceUV,viewDelta,Tint,Control,UVTransform,MaskMix):sourceBeamOuter(sourceUV,viewDelta,Tint,Control,UVTransform,MaskTransform,MaskMix,int(Mode),PalettePhase);}
