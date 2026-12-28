#moj_import <destiny2_simple_optics.glsl>
// PS ef99052e...: native radial t4 + environment t5 + Fresnel + ADS gain.
// Original mip chains and sampler LOD; exposure=1, no D2 atmosphere/visibility.
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;
uniform sampler2D Sampler3;
uniform sampler2D Sampler4;
uniform sampler2D Sampler5;
uniform sampler2D Sampler6;
uniform sampler2D Sampler7;
uniform sampler2D Sampler8;
uniform sampler2D Sampler9;
uniform sampler2D Sampler10;
uniform sampler2D Sampler11;
uniform vec3 Light0_Direction,Light1_Direction;
uniform mat4 NativeLightTransform;
uniform vec2 NativeLightUv;
uniform float SourceGbufferAudit;
uniform float NativeWorldPass,FogStart,FogEnd;
uniform int FogShape;
uniform vec4 FogColor;
uniform mat4 InverseSceneProjection;
uniform mat4 InverseHandProjection;
uniform vec2 SceneSize;
uniform float SourceDepthScale;
uniform mat4 CameraToWorld;
uniform float SourceGain;
uniform float ProgramMode;
uniform vec4 ViewTangent;
uniform float SourceTangentStream;
uniform vec2 Srgb;
uniform vec2 SourceSampler;
uniform vec4 Cb8,Cb9,Cb10,Cb11,Cb12,Cb17,Cb19,Cb20,Cb21,Cb26,Cb28,Cb35,Cb36,Cb37,Cb38,Cb39,Cb40,Cb41;
uniform vec4 Cb3,Cb4,Cb6,Cb7,Cb14,Cb15,Cb22,Cb23,Cb24,Cb25;
uniform vec4 Cb0,Cb1,Cb2,Cb5;
uniform vec4 Cb13,Cb16,Cb18,Cb27,Cb29,Cb30,Cb31,Cb32,Cb33,Cb34;
uniform vec4 Cb42,Cb43,Cb44,Cb45,Cb46,Cb47,Cb48,Cb49,Cb50,Cb51,Cb52,Cb53,Cb54,Cb55,Cb56,Cb57;
uniform vec4 Cb58,Cb59,Cb60,Cb61,Cb62,Cb63,Cb64,Cb65,Cb66,Cb67,Cb68,Cb69,Cb70,Cb71,Cb72,Cb73,Cb74,Cb75,Cb76;
uniform vec3 FlowSrgb;
uniform vec3 FlowBorder;
uniform vec2 FlowWrap1,FlowWrap2,FlowWrap3;
uniform vec4 FlowLod1,FlowLod2,FlowLod3,CubeLod,MaskLod,AuxLod,NormalLod;
uniform vec4 PatternSample0,PatternSample1,PatternSample2,PatternSample3,PatternSample4,PatternSample5,PatternSample6;
uniform vec4 PatternLod0,PatternLod1,PatternLod2,PatternLod3,PatternLod4,PatternLod5,PatternLod6;
in vec2 texCoord;
in vec3 viewPosition;
in vec3 viewNormal;
in vec4 vertexTangent;
#if D2_SOURCE_OPAQUE_PBR
layout(location=0) out vec4 fragColor;
layout(location=1) out vec4 sourcePbrNormal;
layout(location=2) out vec4 sourcePbrSpecular;
flat in float sourceOriginalFacing;
uniform mat4 OriginalProjection;
uniform vec2 OriginalViewport;
// The UV target is a storage domain, not the source sampler's screen. Recover
// the posed triangle's screen Jacobian before LOD, band AA and native dither.
mat2 sourceScreenToAtlas(){
    vec4 p=OriginalProjection*vec4(viewPosition,1);
    vec4 dx=OriginalProjection*vec4(dFdx(viewPosition),0);
    vec4 dy=OriginalProjection*vec4(dFdy(viewPosition),0);
    float ww=max(p.w*p.w,1e-16);
    vec2 sx=(dx.xy*p.w-p.xy*dx.w)/ww*OriginalViewport*.5;
    vec2 sy=(dy.xy*p.w-p.xy*dy.w)/ww*OriginalViewport*.5;
    mat2 jacobian=mat2(sx,sy);
    return abs(determinant(jacobian))>1e-12?inverse(jacobian):mat2(0);
}
vec2 sourceDx(vec2 uv){mat2 j=sourceScreenToAtlas();return dFdx(uv)*j[0].x+dFdy(uv)*j[0].y;}
vec2 sourceDy(vec2 uv){mat2 j=sourceScreenToAtlas();return dFdx(uv)*j[1].x+dFdy(uv)*j[1].y;}
float sourceDx(float v){mat2 j=sourceScreenToAtlas();return dFdx(v)*j[0].x+dFdy(v)*j[0].y;}
float sourceDy(float v){mat2 j=sourceScreenToAtlas();return dFdx(v)*j[1].x+dFdy(v)*j[1].y;}
#else
out vec4 fragColor;
#define sourceDx dFdx
#define sourceDy dFdy
#endif
#moj_import <destiny2_native_lighting.glsl>
#if D2_SOURCE_ANISO_MIP
#moj_import <destiny2_source_sampling.glsl>
#endif
vec4 readLinear(sampler2D image,ivec2 p,ivec2 size,float srgb){
    vec4 c=texelFetch(image,clamp(p,ivec2(0),size-ivec2(1)),0);
    if(srgb>0.5)c.rgb=mix(c.rgb/12.92,pow((c.rgb+0.055)/1.055,vec3(2.4)),greaterThan(c.rgb,vec3(0.04045)));
    return c;
}
vec4 sampleLinear(sampler2D image,vec2 uv,float srgb){
    ivec2 size=textureSize(image,0);vec2 p=uv*vec2(size)-0.5;ivec2 b=ivec2(floor(p));vec2 f=fract(p);
    return mix(mix(readLinear(image,b,size,srgb),readLinear(image,b+ivec2(1,0),size,srgb),f.x),
               mix(readLinear(image,b+ivec2(0,1),size,srgb),readLinear(image,b+ivec2(1,1),size,srgb),f.x),f.y);
}
vec4 readRepeat(sampler2D image,ivec2 p,ivec2 size,float srgb,vec2 wrap){
    return readLinear(image,ivec2(mix(vec2(p),mod(vec2(p),vec2(size)),wrap)),size,srgb);
}
vec4 sampleRepeat(sampler2D image,vec2 uv,float srgb,vec2 wrap){
    ivec2 size=textureSize(image,0);vec2 p=mix(clamp(uv,0.0,1.0),fract(uv),wrap)*vec2(size)-0.5;ivec2 b=ivec2(floor(p));vec2 f=fract(p);
    return mix(mix(readRepeat(image,b,size,srgb,wrap),readRepeat(image,b+ivec2(1,0),size,srgb,wrap),f.x),
               mix(readRepeat(image,b+ivec2(0,1),size,srgb,wrap),readRepeat(image,b+ivec2(1,1),size,srgb,wrap),f.x),f.y);
}
float sourceBand(float v,vec4 c){return clamp(c.y*abs(v+c.z)+c.x,0.0,1.0);}
vec4 nativeTexel(sampler2D image,ivec2 p,int level,float srgb,vec2 wrap,bool border){
    ivec2 size=textureSize(image,level);
    if(border&&(any(lessThan(p,ivec2(0)))||any(greaterThanEqual(p,size))))return vec4(0);
    p=ivec2(mix(vec2(p),mod(vec2(p),vec2(size)),wrap));
    vec4 c=texelFetch(image,clamp(p,ivec2(0),size-ivec2(1)),level);
    if(srgb>.5)c.rgb=mix(c.rgb/12.92,pow((c.rgb+.055)/1.055,vec3(2.4)),greaterThan(c.rgb,vec3(.04045)));
    return c;
}
vec4 nativeLevel(sampler2D image,vec2 uv,int level,float srgb,vec2 wrap,bool border){
    vec2 p=uv*vec2(textureSize(image,level))-.5;ivec2 b=ivec2(floor(p));vec2 f=fract(p);
    return mix(mix(nativeTexel(image,b,level,srgb,wrap,border),nativeTexel(image,b+ivec2(1,0),level,srgb,wrap,border),f.x),mix(nativeTexel(image,b+ivec2(0,1),level,srgb,wrap,border),nativeTexel(image,b+ivec2(1,1),level,srgb,wrap,border),f.x),f.y);
}
vec4 nativeSampleGrad(sampler2D image,vec2 uv,float srgb,vec2 wrap,bool border,vec4 lod,float minimum,vec2 dx,vec2 dy){
    vec2 size=vec2(textureSize(image,0));float footprint=max(length(dx*size),length(dy*size));
    float level=clamp(max(minimum,log2(max(footprint,1e-8))+lod.x),lod.y,max(lod.y,lod.z));
    if(lod.w<.5)return nativeLevel(image,uv,int(floor(level+.5)),srgb,wrap,border);
    int lo=int(floor(level)),hi=int(ceil(level));
    return mix(nativeLevel(image,uv,lo,srgb,wrap,border),nativeLevel(image,uv,hi,srgb,wrap,border),fract(level));
}
vec4 nativeSample(sampler2D image,vec2 uv,float srgb,vec2 wrap,bool border,vec4 lod,float minimum){return nativeSampleGrad(image,uv,srgb,wrap,border,lod,minimum,sourceDx(uv),sourceDy(uv));}
// The unclamped sampler lambda matches the source D3D11 sampler. The GL
// hardware trilinear optimization changes fractional mip weights, so retain
// integer-mip hardware bilinear filtering and mix those mips explicitly.
vec4 sourceBilinearMip(sampler2D image,vec2 uv,int level,vec2 wrap){
    return textureLod(image,uv,float(level));
}
vec4 sourceLinearMip(sampler2D image,vec2 uv,vec4 lod,vec2 wrap){
#if D2_SOURCE_QUERY_LOD
    float level=clamp(textureQueryLOD(image,uv).y+lod.x,lod.y,lod.z);
#else
    vec2 size=vec2(textureSize(image,0));
    float level=clamp(log2(max(max(length(sourceDx(uv)*size),length(sourceDy(uv)*size)),1e-8))+lod.x,lod.y,lod.z);
#endif
    int lo=int(floor(level)),hi=int(ceil(level));
    return mix(sourceBilinearMip(image,uv,lo,wrap),sourceBilinearMip(image,uv,hi,wrap),fract(level));
}
vec4 sourceHeight(vec2 uv){return nativeSample(Sampler9,uv,0.0,FlowWrap1,false,AuxLod,0);}
// Zero-border bilinear filtering equals clamp-to-edge filtering multiplied
// by the separable coverage of the four original in-bounds texels.
vec4 sourceBorderLevel(sampler2D image,vec2 uv,int level){
    vec2 size=vec2(textureSize(image,level)),p=uv*size-.5;
    vec2 coverage=clamp(p+1.0,0.0,1.0)*clamp(size-p,0.0,1.0);
    return textureLod(image,uv,float(level))*coverage.x*coverage.y;
}
vec4 sourceLinearMipBorder(sampler2D image,vec2 uv,vec4 lod){
#if D2_SOURCE_QUERY_LOD
    float level=clamp(textureQueryLOD(image,uv).y+lod.x,lod.y,lod.z);
#else
    vec2 size=vec2(textureSize(image,0));
    float level=clamp(log2(max(max(length(sourceDx(uv)*size),length(sourceDy(uv)*size)),1e-8))+lod.x,lod.y,lod.z);
#endif
    int lo=int(floor(level)),hi=int(ceil(level));
    return mix(sourceBorderLevel(image,uv,lo),sourceBorderLevel(image,uv,hi),fract(level));
}
#moj_import <destiny2_trinity_transparents.glsl>
#if D2_TRINITY_NATIVE_CUBE
#moj_import <destiny2_trinity_gear.glsl>
#endif
vec4 sampleCubeRgbaSamplerLod(vec3 d,float minimum,vec4 sourceLod){
    // DX face convention and source row order; no Charm preview-cross rotations.
    vec3 a=abs(d);vec2 uv;
    if(a.x>=a.y && a.x>=a.z){
        if(d.x>0.0){uv=vec2(-d.z,-d.y)/a.x*0.5+0.5;return nativeSample(Sampler1,uv,Srgb.y,vec2(0),false,sourceLod,minimum);}
        uv=vec2(d.z,-d.y)/a.x*0.5+0.5;return nativeSample(Sampler2,uv,Srgb.y,vec2(0),false,sourceLod,minimum);
    }
    if(a.y>=a.z){
        if(d.y>0.0){uv=vec2(d.x,d.z)/a.y*0.5+0.5;return nativeSample(Sampler3,uv,Srgb.y,vec2(0),false,sourceLod,minimum);}
        uv=vec2(d.x,-d.z)/a.y*0.5+0.5;return nativeSample(Sampler4,uv,Srgb.y,vec2(0),false,sourceLod,minimum);
    }
    if(d.z>0.0){uv=vec2(d.x,-d.y)/a.z*0.5+0.5;return nativeSample(Sampler5,uv,Srgb.y,vec2(0),false,sourceLod,minimum);}
    uv=vec2(-d.x,-d.y)/a.z*0.5+0.5;return nativeSample(Sampler6,uv,Srgb.y,vec2(0),false,sourceLod,minimum);
}
vec4 sampleCubeRgbaLod(vec3 d,float minimum){return sampleCubeRgbaSamplerLod(d,minimum,CubeLod);}
vec4 sourceFresnelCubeSample(vec3 d,float minimum){
    // b7170c90 uses CalculateLevelOfDetail then SampleLevel. D3D applies
    // the sampler's bias again to that explicit LOD (verified against DXBC).
    return sampleCubeRgbaSamplerLod(d,minimum+CubeLod.x,vec4(CubeLod.x*2.0,CubeLod.yzw));
}
vec4 sampleCubeRgba(vec3 d){return sampleCubeRgbaLod(d,0.0);}
vec3 sampleCube(vec3 d){return sampleCubeRgba(d).rgb;}
float filteredBand(float coordinate,float frequency,float width,float softness){
    float v=coordinate*frequency;
    float footprint=length(vec2(sourceDx(v),sourceDy(v)));
    return clamp((abs(fract(v)-0.5)-width)*softness/max(footprint,1e-8)+0.5,0.0,1.0);
}
vec2 sourceAffine(vec2 uv,vec4 a,vec4 b){return vec2(dot(a.xy,uv)+a.z,dot(b.xy,uv)+b.z);}
float sourceClamp(float v,float bias,vec4 p){vec2 q=(v-bias)*p.zw+p.xy;return clamp(min(q.x,q.y),0.0,1.0);}
vec4 readBorder(sampler2D image,ivec2 p,ivec2 size,float srgb){if(any(lessThan(p,ivec2(0)))||any(greaterThanEqual(p,size)))return vec4(0);return readLinear(image,p,size,srgb);}
vec4 sampleBorder(sampler2D image,vec2 uv,float srgb){ivec2 size=textureSize(image,0);vec2 p=uv*vec2(size)-.5;ivec2 b=ivec2(floor(p));vec2 f=fract(p);return mix(mix(readBorder(image,b,size,srgb),readBorder(image,b+ivec2(1,0),size,srgb),f.x),mix(readBorder(image,b+ivec2(0,1),size,srgb),readBorder(image,b+ivec2(1,1),size,srgb),f.x),f.y);}
float scanMask(int source,vec2 uv){
    if(source==0)return nativeSample(Sampler1,uv,FlowSrgb.x,FlowWrap1,FlowBorder.x>.5,FlowLod1,0).r;
    if(source==1)return nativeSample(Sampler2,uv,FlowSrgb.y,FlowWrap2,FlowBorder.y>.5,FlowLod2,0).r;
    return nativeSample(Sampler3,uv,FlowSrgb.z,FlowWrap3,FlowBorder.z>.5,FlowLod3,0).r;
}
float sourceDither(vec2 uv,float threshold){
    float level=log2(1.0/max(max(length(sourceDx(uv)),length(sourceDy(uv))),1e-8));
    vec2 a=floor(uv*exp2(floor(level))),b=floor(uv*exp2(ceil(level)));
    float x=fract(sin(dot(a,vec2(17.0,.1)))*10000.0*(.1+abs(sin(a.x+a.y*13.0))));
    float y=fract(sin(dot(b,vec2(17.0,.1)))*10000.0*(.1+abs(sin(b.x+b.y*13.0))));
    float f=fract(level),value=mix(x,y,f),d=min(f,1.0-f),inv=1.0-d;
    value=value<d?value*value/max(2.0*d*inv,1e-8):value<inv?(value-.5*d)/inv:1.0-(1.0-value)*(1.0-value)/max(2.0*d*inv,1e-8);
    return threshold<=.5?2.0*threshold*(1.0-value):value*(2.0*threshold-2.0)+1.0;
}
vec4 sourceOpaque(vec3 base,vec3 emission,vec3 N,float smoothness,float metal,float index){
    float code=index>=0.0?(index+128.5)/256.0:0.0;
    vec3 combined=base*(1.0-clamp(max(max(base.r+emission.r,base.g+emission.g),base.b+emission.b)-1.0,0.0,1.0))+emission;
    vec3 gbufferColor=ProgramMode==38.0?base:combined/max(1.0,max(max(combined.r,combined.g),combined.b));
    float peak=max(max(emission.r,emission.g),emission.b);
    float emissionParameter=.5*(1.0+clamp(log2(peak+.0078125)*.0769230798+.538461566,0.0,1.0));
#if D2_SOURCE_OPAQUE_PBR
    vec3 nn=normalize(viewNormal),tt=normalize(vertexTangent.xyz);
    // Variants 31/33/34 have no normal perturbation; 34 uses vertex color.
    vec3 localN=ProgramMode==39.0?normalize(vec3(dot(N,tt),dot(N,cross(nn,tt)*vertexTangent.w),dot(N,nn))):vec3(0,0,1);
    sourcePbrNormal=vec4(localN.xy*.5+.5,1,1);
    float radiance=max(gbufferColor.r,max(gbufferColor.g,gbufferColor.b))*nativeGbufferEmission(emissionParameter);
    float glow=peak>0.0?max(1.0,floor(clamp(radiance,0.0,1.0)*254.0+.5))/255.0:1.0;
    sourcePbrSpecular=vec4(smoothness,metal>=.5?1.0:10.0/255.0,0,glow);
    vec3 display=max(gbufferColor,vec3(0));
    display=mix(display*12.92,1.055*pow(display,vec3(1.0/2.4))-.055,step(vec3(.0031308),display));
    return vec4(display,1);
#endif
    // Compare the exact producer MRTs; production below also consumes these.
    if(SourceGbufferAudit>.5){
        if(SourceGbufferAudit<1.5)return vec4(gbufferColor,code);
        if(SourceGbufferAudit<2.5)return vec4(clamp(N*(smoothness*.125+.375)+.5,0.0,1.0),index>=0.0?.33:0.0);
        return vec4(metal,emissionParameter,0,1);
    }
    // The native deferred shader uses o0 for both lit material and emitted color,
    // not the pre-GBuffer base/raw emission. MC scene exposure is explicitly 1.
    base=gbufferColor;emission=gbufferColor*nativeGbufferEmission(emissionParameter);
    vec3 map=texture(Sampler10,NativeLightUv).rgb;
    map=mix(map/12.92,pow((map+.055)/1.055,vec3(2.4)),greaterThan(map,vec3(.04045)));
    vec3 lit=nativeGearLighting(Sampler11,base,normalize(N),normalize(-viewPosition),1.0-smoothness,metal,1.0,code,map,mat3(NativeLightTransform)*Light0_Direction,mat3(NativeLightTransform)*Light1_Direction)+emission;
    if(NativeWorldPass>.5){
        float distance=FogShape==0?length(viewPosition):max(length(viewPosition.xz),abs(viewPosition.y));
        vec3 fog=mix(FogColor.rgb/12.92,pow((FogColor.rgb+.055)/1.055,vec3(2.4)),greaterThan(FogColor.rgb,vec3(.04045)));
        lit=mix(lit,fog,smoothstep(FogStart,max(FogStart+.00001,FogEnd),distance)*FogColor.a);
    }
    return vec4(lit,1);
}
vec3 sourceRadialBody(){
    float r=clamp(length(texCoord-Cb6.xy)*Cb8.x+Cb8.y,0.0,1.0);
    vec3 color=mix(Cb0.rgb,Cb1.rgb,r);
    color+=clamp(nativeSample(Sampler0,texCoord*Cb9.xy+Cb9.zw,Srgb.x,FlowWrap1,false,MaskLod,0).rgb*nativeSample(Sampler0,texCoord*Cb10.xy+Cb10.zw,Srgb.x,FlowWrap1,false,MaskLod,0).rgb*Cb11.x+Cb11.y,0.0,1.0);
    r=clamp(length(texCoord-Cb18.xy)*Cb20.x+Cb20.y,0.0,1.0);
    return color*mix(Cb12.rgb,Cb13.rgb,r)*Cb21.rgb;
}
vec4 nativeCompositeSample(int slot,vec2 uv){
    if(slot==0)return nativeSample(Sampler0,uv,PatternSample0.z,PatternSample0.xy,false,PatternLod0,0);
    if(slot==1)return nativeSample(Sampler1,uv,PatternSample1.z,PatternSample1.xy,false,PatternLod1,0);
    if(slot==2)return nativeSample(Sampler2,uv,PatternSample2.z,PatternSample2.xy,false,PatternLod2,0);
    if(slot==3)return nativeSample(Sampler3,uv,PatternSample3.z,PatternSample3.xy,false,PatternLod3,0);
    if(slot==4)return nativeSample(Sampler4,uv,PatternSample4.z,PatternSample4.xy,false,PatternLod4,0);
    if(slot==5)return nativeSample(Sampler5,uv,PatternSample5.z,PatternSample5.xy,false,PatternLod5,0);
    return nativeSample(Sampler6,uv,PatternSample6.z,PatternSample6.xy,false,PatternLod6,0);
}
// Source thermal PlayerGear suffix. Static original dye/detail inputs are
// preintegrated, while heat, overheat, vent and animated noise remain live.
vec4 sourceThermalBody(){
    vec2 uv=texCoord*Cb8.xy+Cb8.zw;
    // b0[2,6,10,11,12,15,16,19] are the eight live outputs of the
    // independent scrolling surface. Its four inputs are t4..t7, not a dye.
    vec4 raw,normal,material;
    vec3 emission;
    if(Cb11.y>1.5){
        vec2 st=texCoord*Cb9.xy+Cb9.zw;
        float f=clamp(nativeCompositeSample(1,st*Cb0.xy+Cb0.zw).r*Cb15.y+Cb15.x,0.,1.);
        float g=clamp(nativeCompositeSample(2,st*Cb1.xy+Cb1.zw).r*Cb15.w+Cb15.z,0.,1.);
        raw=nativeCompositeSample(0,st);
        vec3 activeColor=Cb6.x<Cb17.x ? Cb2.rgb+Cb3.x*Cb4.x*Cb10.rgb : Cb5.rgb*Cb13.rgb;
        emission=(Cb7.x>=1.-st.y ? activeColor : Cb14.rgb)*clamp(raw.a*f*g,0.,1.);
        vec3 n=nativeCompositeSample(3,st).rgb;
        normal=vec4(n.xy*Cb16.x*.5+Cb16.y*.5+.5,1.,min(clamp(Cb16.w,0.,1.),clamp(n.z+Cb16.z,0.,1.)));
        material=vec4(Cb17.x,0.,0.,0.);
    }else{
        raw=nativeCompositeSample(0,uv);
        normal=nativeCompositeSample(1,uv);
        material=nativeCompositeSample(2,uv);
        if(Cb12.z>0.0&&Cb11.y<.5){
            vec2 at=(Cb12.xy+clamp(uv*Cb12.zw,vec2(.5),Cb12.zw-.5))/vec2(textureSize(Sampler4,0));
            vec3 rgb=texture(Sampler4,at).rgb;
            raw.rgb=mix(rgb/12.92,pow((rgb+.055)/1.055,vec3(2.4)),step(vec3(.04045),rgb));
            normal=vec4(texture(Sampler5,at).rgb,texture(Sampler6,at).r);
            material.rg=texture(Sampler7,at).gr;
        }
        emission=abs(Cb2.x-Cb6.x)<.00001?Cb1.rgb:Cb0.rgb;
        if(Cb11.x>.5){
            vec2 nativeUv=texCoord*Cb9.xy+Cb9.zw;
            vec2 noiseUv=vec2(dot(Cb3.xy,nativeUv)+Cb3.z,dot(Cb4.xy,nativeUv)+Cb4.z);
            emission=(nativeCompositeSample(3,noiseUv).rgb*Cb5.x+Cb5.y)*Cb0.rgb*Cb6.x*Cb10.x;
        }
        emission*=raw.a;
    }
    vec3 base=raw.rgb*(Cb11.y>1.5?1.:Cb7.x);
    vec3 combined=base*(1.0-clamp(max(max(base.r+emission.r,base.g+emission.g),base.b+emission.b)-1.0,0.0,1.0))+emission;
    vec3 color=combined/max(1.0,max(max(combined.r,combined.g),combined.b));
    float parameter=.5*(clamp(normal.b,0.0,1.0)+clamp(log2(max(max(emission.r,emission.g),emission.b)+.0078125)*.0769230798+.538461566,0.0,1.0));
#if D2_SOURCE_OPAQUE_PBR
    sourcePbrNormal=vec4(normal.xy,normal.b,1);
    float peak=max(max(emission.r,emission.g),emission.b);
    float radiance=max(color.r,max(color.g,color.b))*nativeGbufferEmission(parameter);
    float glow=peak>0.0?max(1.0,floor(clamp(radiance,0.0,1.0)*254.0+.5))/255.0:1.0;
    sourcePbrSpecular=vec4(normal.a,material.r>=.5?1.0:10.0/255.0,0,glow);
    vec3 display=max(color,vec3(0));
    display=mix(display*12.92,1.055*pow(display,vec3(1.0/2.4))-.055,step(vec3(.0031308),display));
    return vec4(display,1);
#endif
    vec2 xy=normal.xy*2.0-1.0;
    vec3 nn=normalize(viewNormal),tt=normalize(vertexTangent.xyz),bb=cross(nn,tt)*vertexTangent.w;
    vec3 N=normalize(tt*xy.x+bb*xy.y+nn*sqrt(max(0.0,1.0-dot(xy,xy))));
    if(SourceGbufferAudit>.5){
        if(SourceGbufferAudit<1.5)return vec4(color,material.g);
        if(SourceGbufferAudit<2.5)return vec4(clamp(N*(normal.a*.125+.375)+.5,0.0,1.0),0);
        return vec4(material.r,parameter,0,1);
    }
    vec3 map=texture(Sampler10,NativeLightUv).rgb;
    map=mix(map/12.92,pow((map+.055)/1.055,vec3(2.4)),greaterThan(map,vec3(.04045)));
    vec3 lit=nativeGearLighting(Sampler11,color,N,normalize(-viewPosition),1.0-normal.a,material.r,normal.b,material.g,map,mat3(NativeLightTransform)*Light0_Direction,mat3(NativeLightTransform)*Light1_Direction)+color*nativeGbufferEmission(parameter);
    if(NativeWorldPass>.5){
        float distance=FogShape==0?length(viewPosition):max(length(viewPosition.xz),abs(viewPosition.y));
        vec3 fog=mix(FogColor.rgb/12.92,pow((FogColor.rgb+.055)/1.055,vec3(2.4)),greaterThan(FogColor.rgb,vec3(.04045)));
        lit=mix(lit,fog,smoothstep(FogStart,max(FogStart+.00001,FogEnd),distance)*FogColor.a);
    }
    return vec4(lit,1);
}
#ifdef D2_CURRENT_FORWARD
float d2CurrentSaturate(float x){return clamp(x,0.0,1.0);}
vec2 d2CurrentSaturate(vec2 x){return clamp(x,0.0,1.0);}
vec3 d2CurrentSaturate(vec3 x){return clamp(x,0.0,1.0);}
vec4 d2CurrentSaturate(vec4 x){return clamp(x,0.0,1.0);}
#endif
#moj_import <destiny2_layered_flow.glsl>
#moj_import <destiny2_bow_forward.glsl>
#moj_import <destiny2_divinity_cooldown.glsl>
vec4 sourceOpaqueProgram(int variant){
        if(variant==87)return sourceThermalBody();
        if(variant==31){
            vec2 p=clamp(texCoord,0.0,1.0)*Cb4.z+Cb3.xy;
            float digit=floor(10.0*fract(Cb4.x*exp2(-3.32192802*ceil(Cb4.z-p.x))));
            vec2 uv=(vec2(fract(p.x),p.y)-0.5)*Cb4.y+0.5;uv.y=clamp(uv.y,0.0,1.0);
            float mask=nativeSample(Sampler0,uv*Cb1.xy+digit*Cb2.xy,Srgb.x,FlowWrap1,false,MaskLod,0).a;
            if(mask<(Cb6.x!=0.0?sourceDither(texCoord,Cb5.x):Cb5.x))discard;
            return sourceOpaque(Cb0.rgb,vec3(0),normalize(viewNormal),0.0,0.0,-1.0);
        }else if(variant==32){
            vec2 uv=texCoord*Cb17.xy+Cb17.zw;
            float radial=1.0-clamp(length(uv-Cb18.xy)*Cb20.x+Cb20.y,0.0,1.0);
            if(radial<(Cb22.x!=0.0?sourceDither(texCoord,Cb21.x):Cb21.x))discard;
            float v=texCoord.y*Cb5.y+Cb5.w;
            vec3 stripes=mix(Cb0.rgb,Cb1.rgb,filteredBand(texCoord.y,Cb2.x,Cb3.x,Cb4.x));
            stripes*=mix(Cb6.rgb,Cb7.rgb,filteredBand(v,Cb8.x,Cb9.x,Cb10.x))*mix(Cb11.rgb,Cb12.rgb,filteredBand(v,Cb13.x,Cb14.x,Cb15.x));
            float mask=clamp(scanMask(0,uv*Cb25.xy+Cb25.zw)*Cb26.x+Cb26.y,0.0,1.0);
            vec3 emission=(mask*Cb27.rgb+scanMask(1,uv)*Cb28.rgb)*Cb29.rgb;
            vec3 packedNormal=nativeSample(Sampler3,uv,FlowSrgb.z,FlowWrap3,FlowBorder.z>.5,FlowLod3,0).xyz;
            vec2 normalXY=packedNormal.xy*Cb30.x+Cb30.y;
#if D2_SOURCE_OPAQUE_PBR
            vec3 faceNormal=normalize(viewNormal)*(sourceOriginalFacing>.5?1.0:-1.0),tangent=normalize(vertexTangent.xyz);
#else
            vec3 faceNormal=normalize(viewNormal)*(gl_FrontFacing?1.0:-1.0),tangent=normalize(vertexTangent.xyz);
#endif
            vec3 nativeNormal=normalize(tangent*normalXY.x+cross(normalize(viewNormal),tangent)*vertexTangent.w*normalXY.y+faceNormal*sqrt(max(0.0,1.0-dot(normalXY,normalXY))));
            return sourceOpaque(stripes*Cb16.rgb,emission,nativeNormal,clamp(Cb30.z+packedNormal.z,0.0,1.0),0.0,Cb60.x);
        }else if(variant==33){
            return sourceOpaque(sourceRadialBody(),Cb24.rgb,normalize(viewNormal),clamp(Cb54.x,0.0,1.0),Cb54.x,-1.0);
        }else if(variant==34){
            float v=texCoord.y*Cb31.y+Cb31.w;
            vec3 stripes=mix(Cb32.rgb,Cb33.rgb,filteredBand(v,Cb34.x,Cb35.x,Cb36.x))*mix(Cb37.rgb,Cb38.rgb,filteredBand(v,Cb39.x,Cb40.x,Cb41.x));
            stripes*=mix(Cb26.rgb,Cb27.rgb,filteredBand(texCoord.y,Cb28.x,Cb29.x,Cb30.x));
            float mask=clamp(scanMask(1,texCoord*Cb43.xy+Cb43.zw)*Cb44.x+Cb44.y,0.0,1.0);
            vec3 emission=(stripes*Cb25.rgb+mask*Cb42.rgb+scanMask(2,texCoord*Cb9.xy+Cb9.zw)*Cb45.rgb)*clamp(vertexTangent.x*.5+.5,0.0,1.0)+Cb24.rgb;
            return sourceOpaque(sourceRadialBody(),emission*Cb46.x,normalize(viewNormal),clamp(Cb76.x,0.0,1.0),Cb76.x,-1.0);
        }else if(variant==35){
            vec3 nn=normalize(viewNormal),tt=normalize(vertexTangent.xyz),bb=cross(nn,tt)*vertexTangent.w,vv=normalize(-viewPosition);
            float height=sourceHeight(texCoord).r,originalHeight=height;
            float hx=sourceHeight(texCoord+vec2(Cb23.x,0)).r,hy=sourceHeight(texCoord+vec2(0,Cb23.x)).r;
            vec3 tn=normalize(vec3((height-hx)*Cb22.y*Cb24.x,(height-hy)*Cb22.y*Cb24.x,1));
            vec3 bump=normalize(tt*tn.x+bb*tn.y+nn*tn.z);float facing=dot(vv,bump);
            vec3 reflection=(CameraToWorld*vec4(2.0*facing*bump-vv,0)).xyz;
            float mask=nativeSample(Sampler0,texCoord,Srgb.x,FlowWrap1,false,MaskLod,0).r;
            vec3 base=Cb0.rgb*mask+Cb3.rgb+Cb4.rgb*min(1.0,pow(clamp(facing*facing*Cb1.x+Cb1.y,0.0,1.0),Cb2.x));
            facing=clamp(facing,0.0,1.0);base+=sampleCubeRgbaLod(vec3(-reflection.z,reflection.x,reflection.y),Cb9.x).rgb*clamp(facing*facing*Cb10.x+Cb10.y,0.0,1.0);
            vec2 uv=(texCoord*Cb14.xy+Cb14.zw)*Cb15.xy+Cb15.zw;vec2 heightDx=vec2(dFdx(uv).y),heightDy=vec2(dFdy(uv).y);
            if(Cb18.x>0.0){
                vec3 viewT=vec3(dot(vv,tt),dot(vv,bb),dot(vv,nn));
                int steps=int(mix(Cb19.x,Cb20.x,facing));
                if(steps>0&&abs(viewT.z)>1e-6){
                    vec2 offset=Cb18.x*viewT.xy/viewT.z,at=uv;float stepSize=1.0/float(steps),previousDepth=1.0,previousHeight=1.0;vec4 hit=vec4(0);
                    for(int i=0;i<steps;i++){at-=stepSize*offset;float nextHeight=clamp(nativeSampleGrad(Sampler9,at,0.0,FlowWrap1,false,AuxLod,0,heightDx,heightDy).r,0.0,1.0),depth=previousDepth-stepSize;if(depth<nextHeight){hit=vec4(depth,nextHeight,previousDepth,previousHeight);break;}previousDepth=depth;previousHeight=nextHeight;}
                    float a=hit.z-hit.w,b=hit.x-hit.y,den=a-b;float fraction=den==0.0?1.0:1.0-(hit.x*a-hit.z*b)/den;uv-=offset*fraction;
                }
            }
            height=clamp(sourceHeight((uv-Cb15.zw)/Cb15.xy).r,0.0,1.0);
            vec3 emission=Cb13.rgb*clamp(height*Cb21.y+Cb21.x,0.0,1.0);
            float smoothness=min(min(Cb25.x,1.0),clamp(mask*Cb56.y+Cb56.x+Cb57.x+clamp(clamp(originalHeight,0.0,1.0)*Cb58.y+Cb58.x,0.0,1.0),0.0,1.0));
            return sourceOpaque(base,emission,bump,smoothness,0.0,Cb55.x);
        }
    return vec4(0);
}
#ifdef D2_CURRENT_FORWARD
void sourceCurrentForward(int variant){
    #moj_import <destiny2_current_forward.glsl>
}
#endif
void main(){
#if defined(D2_CURRENT_VARIANT)
    int variant=D2_CURRENT_VARIANT;
#if D2_CURRENT_VARIANT == 87
    fragColor=sourceThermalBody();return;
#else
    sourceCurrentForward(variant);return;
#endif
#elif D2_SOURCE_OPAQUE_PBR
    fragColor=sourceOpaqueProgram(int(ProgramMode+.5)-7);return;
#else
    if(ProgramMode>7.5){
        int variant=int(ProgramMode+0.5)-7;
        if(variant==87){fragColor=sourceThermalBody();return;}
#ifdef D2_CURRENT_FORWARD
        if(variant>=60){sourceCurrentForward(variant);return;}
#endif
        if(variant==57){fragColor=sourceOpticVertexMask(sourceLinearMip(Sampler0,texCoord*Cb11.xy+Cb11.zw,MaskLod,FlowWrap1),Cb9,Cb17,Cb18.x)*SourceGain;return;}
        if(variant==56){fragColor=sourceDivinityCooldown(texCoord)*SourceGain;return;}
#if D2_TRINITY_NATIVE_CUBE
        if(variant==54||variant==55){
            vec4 c[50]=vec4[50](Cb0,Cb1,Cb2,Cb3,Cb4,Cb5,Cb6,Cb7,Cb8,Cb9,Cb10,Cb11,Cb12,Cb13,Cb14,Cb15,Cb16,Cb17,Cb18,Cb19,Cb20,Cb21,Cb22,Cb23,Cb24,Cb25,Cb26,Cb27,Cb28,Cb29,Cb30,Cb31,Cb32,Cb33,Cb34,Cb35,Cb36,Cb37,Cb38,Cb39,Cb40,Cb41,Cb42,Cb43,Cb44,Cb45,Cb46,Cb47,Cb48,Cb49);
            fragColor=sourceTrinityGear(variant==55,c);return;
        }
#endif
        if(variant==53){
            float mask=texture(Sampler0,texCoord).z;
            float noise=sourceLinearMipBorder(Sampler1,texCoord*Cb9.xy+Cb9.zw,FlowLod1).r;
            fragColor=sourceTrinityPulse(mask,noise);return;
        }
        if(variant==52){
            vec4 c[21]=vec4[21](Cb0,Cb1,Cb2,Cb3,Cb4,Cb5,Cb6,Cb7,Cb8,Cb9,Cb10,Cb11,Cb12,Cb13,Cb14,Cb15,Cb16,Cb17,Cb18,Cb19,Cb20);
            vec2 displaced=sourceLinearMip(Sampler1,texCoord*Cb8.xy+Cb8.zw,FlowLod1,FlowWrap1).xy*Cb9.xy+texCoord+Cb9.zw;
            float mask5=sourceLinearMip(Sampler2,displaced*Cb10.xy+Cb10.zw,FlowLod2,FlowWrap2).r;
            float mask6=sourceLinearMip(Sampler3,displaced*Cb13.xy+Cb13.zw,FlowLod3,FlowWrap3).r;
            fragColor=sourceBowTripleFlow(texCoord,clamp(vertexTangent*.5+.5,0.0,1.0),mask5,mask6,c);return;
        }
        if(variant==48){
            vec4 c[29]=vec4[29](Cb0,Cb1,Cb2,Cb3,Cb4,Cb5,Cb6,Cb7,Cb8,Cb9,Cb10,Cb11,Cb12,Cb13,Cb14,Cb15,Cb16,Cb17,Cb18,Cb19,Cb20,Cb21,Cb22,Cb23,Cb24,Cb25,Cb26,Cb27,Cb28);
            vec2 uv=(sourceLinearMip(Sampler8,texCoord,AuxLod,FlowWrap1).xy-Cb17.xy)*Cb16.x+texCoord.yx*Cb15.xy+Cb15.zw;
            uv+=(sourceLinearMip(Sampler8,texCoord*Cb18.xy+Cb18.zw,AuxLod,FlowWrap1).xy-Cb19.xy)*Cb16.x;
            vec4 noise=sourceLinearMip(Sampler8,uv,AuxLod,FlowWrap1);
            float mask=sourceLinearMip(Sampler0,texCoord*Cb11.xy+Cb11.zw,MaskLod,FlowWrap1).r;
            fragColor=sourceOpticFlowBands(texCoord,noise,mask,c);return;
        }
        if(variant==46){
            vec4 c[19]=vec4[19](Cb0,Cb1,Cb2,Cb3,Cb4,Cb5,Cb6,Cb7,Cb8,Cb9,Cb10,Cb11,Cb12,Cb13,Cb14,Cb15,Cb16,Cb17,Cb18);
            fragColor=sourceBowArrow(texCoord,viewNormal,normalize(-viewPosition),c);return;
        }
        if(variant==47){
            vec4 c[16]=vec4[16](Cb0,Cb1,Cb2,Cb3,Cb4,Cb5,Cb6,Cb7,Cb8,Cb9,Cb10,Cb11,Cb12,Cb13,Cb14,Cb15);
            vec4 sampleValue=nativeSample(Sampler0,texCoord*Cb11.xy+Cb11.zw,Srgb.x,FlowWrap1,false,MaskLod,0);
            fragColor=sourceBowBody(texCoord,sampleValue,clamp(vertexTangent*.5+.5,0.0,1.0),c);return;
        }
        if(variant==44||variant==45){
            vec4 c[45]=vec4[45](Cb0,Cb1,Cb2,Cb3,Cb4,Cb5,Cb6,Cb7,Cb8,Cb9,Cb10,Cb11,Cb12,Cb13,Cb14,Cb15,Cb16,Cb17,Cb18,Cb19,Cb20,Cb21,Cb22,Cb23,Cb24,Cb25,Cb26,Cb27,Cb28,Cb29,Cb30,Cb31,Cb32,Cb33,Cb34,Cb35,Cb36,Cb37,Cb38,Cb39,Cb40,Cb41,Cb42,Cb43,Cb44);
            fragColor=sourceLayeredFlow(variant==45,texCoord,normalize(viewNormal),normalize(-viewPosition),c);return;
        }
        if(variant>=40&&variant<=43){
            if(variant==40){
                vec3 reflection=(CameraToWorld*vec4(reflect(normalize(viewPosition),normalize(viewNormal)),0.0)).xyz;
                fragColor=sourceOpticCube(sampleCubeRgbaLod(vec3(-reflection.z,reflection.x,reflection.y),Cb12.x),Cb13.x,Cb14.x);
            }else if(variant==41){
                fragColor=sourceOpticSplit(texCoord,sampleLinear(Sampler0,texCoord,Srgb.x).rgb,sampleLinear(Sampler8,texCoord,0.0),Cb6,Cb7,Cb8,Cb9,Cb10,Cb11,Cb12,Cb13,Cb14,Cb15);
            }else if(variant==42){
                fragColor=sourceOpticBands(texCoord,sampleLinear(Sampler8,texCoord,0.0),Cb6,Cb7,Cb8,Cb9,Cb10,Cb11,Cb12);
            }else{
                vec4 a=nativeSample(Sampler0,texCoord*Cb9.xy+Cb9.zw,Srgb.x,FlowWrap1,false,MaskLod,0);
                vec4 b=nativeSample(Sampler8,texCoord*Cb11.xy+Cb11.zw,FlowSrgb.z,FlowWrap1,false,AuxLod,0);
                fragColor=sourceOpticTwoMasks(a,b,Cb8,Cb10,Cb12,Cb13,Cb14.x);
            }
            if(max(max(fragColor.r,fragColor.g),fragColor.b)<1e-6&&fragColor.a<=0.0)discard;
            return;
        }
        if(variant==59){
            // Current 6ed4052c: two authored roughness masks, tangent-space
            // normal, cube reflection and source blade color gradient.
            float b=1.0-nativeSample(Sampler8,texCoord*Cb22.xy+Cb22.zw,FlowSrgb.z,FlowWrap1,false,AuxLod,0).r;
            b=clamp(b*Cb23.x+Cb23.y,0.0,1.0);b=min(Cb25.x,max(Cb24.x,Cb26.y*b+Cb26.x))*Cb10.x;
            float a=1.0-nativeSample(Sampler0,texCoord*Cb17.xy+Cb17.zw,Srgb.x,FlowWrap1,false,MaskLod,0).r;
            a=min(Cb20.x,max(Cb19.x,Cb21.y*(a*Cb18.x+Cb18.y)+Cb21.x));
            float lod=a*b*(Cb16.x-Cb15.x)+Cb15.x;
            vec2 xy=nativeSample(Sampler7,texCoord*Cb32.xy+Cb32.zw,0.0,FlowWrap1,false,NormalLod,0).xy*Cb33.x+Cb33.y;
            vec3 n=normalize(viewNormal),t=normalize(vertexTangent.xyz);
            n=normalize(n*sqrt(max(0.0,1.0-dot(xy,xy)))+t*xy.x+cross(n,t)*vertexTangent.w*xy.y);
            vec3 view=normalize(-viewPosition);float facing=dot(view,n);
            vec3 reflection=(CameraToWorld*vec4(2.0*facing*n-view,0.0)).xyz;
            float fresnel=pow(clamp(1.0-facing,0.0,1.0),Cb27.z)*Cb27.y+Cb27.x;
            float coverage=(clamp(Cb10.x,0.0,1.0)*Cb28.y+Cb28.x)*fresnel*Cb29.a;
            vec3 emission=Cb34.x*Cb11.rgb;
            vec3 color=sourceFresnelCubeSample(vec3(-reflection.z,reflection.x,reflection.y),lod).rgb*Cb30.x*Cb29.rgb;
            color=color*(emission*Cb31.x+Cb31.y)*coverage+emission;
            float alpha=Cb11.w*(dot(color,vec3(.3,.59,.11))*Cb4.x-1.0)+1.0;
            fragColor=vec4(Cb3.x*Cb11.w*color,1.0-alpha);return;
        }
        if(variant==58){
            // Current 5c5870b7: authored blade tint/mask. Native atmosphere,
            // exposure and scene occlusion use the existing neutral MC adapter.
            vec4 value=nativeSample(Sampler0,texCoord,Srgb.x,FlowWrap1,false,MaskLod,0)*(Cb8*Cb9.x+Cb9.y);
            value.rgb*=Cb10.x;
            if(max(max(value.r,value.g),value.b)*value.a<1e-6)discard;
            fragColor=vec4(value.rgb*value.a,0.0);return;
        }
        if(variant>=36&&variant<=39){
            // Original decimal-glyph producers 272a060e / 408e32b2 /
            // b849a084 / a0ba35d9. Distinct tint, UV constants and inversion
            // are source program differences, not per-weapon templates.
            vec4 number=variant==37?Cb12:Cb11;
            vec2 offset=variant==37?Cb11.xy:Cb10.xy;
            vec2 scale=variant==37?Cb9.xy:Cb8.xy;
            vec2 stepUv=variant==37?Cb10.xy:Cb9.xy;
            vec2 p=clamp(texCoord,0.0,1.0)*number.z+offset;
            float digit=floor(10.0*fract(number.x*exp2(-3.32192802*ceil(number.z-p.x))));
            vec2 uv=(vec2(fract(p.x),p.y)-0.5)*number.y+0.5;uv.y=clamp(uv.y,0.0,1.0);
            vec4 value=nativeSample(Sampler0,uv*scale+digit*stepUv,Srgb.x,FlowWrap1,false,MaskLod,0);
            if(variant==36)value*=Cb12;
            else if(variant==37)value*=Cb8;
            else if(variant==39)value=vec4(1.0)-value;
            value.rgb*=Cb13.x;
            if(max(max(value.r,value.g),value.b)*value.a<1e-6)discard;
            fragColor=vec4(value.rgb*value.a,0.0);return;
        }
        // Owned scope programs e4c82e96 / e92233a3 / e1833c80 / 102961a5.
        // Detail-normal branch is proven inactive from the source gstack alpha.
        // Authored anisotropic samplers use separate textures whose sRGB
        // storage, mip chain, bias, address modes and anisotropy are native.
#if D2_SOURCE_ANISO_MIP
        vec3 albedo=(SourceSampler.x>.5?sourceHardwareMip(Sampler0,texCoord):sampleLinear(Sampler0,texCoord,Srgb.x)).rgb;
        vec4 stack=SourceSampler.y>.5?sourceHardwareMip(Sampler8,texCoord):sampleLinear(Sampler8,texCoord,0.0);
#else
        vec3 albedo=(SourceSampler.x>.5?texture(Sampler0,texCoord):sampleLinear(Sampler0,texCoord,Srgb.x)).rgb;
        vec4 stack=SourceSampler.y>.5?texture(Sampler8,texCoord):sampleLinear(Sampler8,texCoord,0.0);
#endif
        vec4 normalDecode=variant==15?vec4(2.0,-1.0,0.0,0.0):variant==11||variant==51?Cb11:variant==25?Cb7:Cb4;
        vec2 xy=sampleLinear(Sampler7,texCoord,0.0).xy*normalDecode.x+normalDecode.y;
        vec3 tn=normalize(vec3(xy,sqrt(max(0.0,1.0-dot(xy,xy)))));
        vec3 n=normalize(viewNormal),t=normalize(vertexTangent.xyz);
        n=normalize(n*tn.z+t*tn.x+cross(n,t)*vertexTangent.w*tn.y);
        vec3 view=normalize(-viewPosition);
        vec3 world=(CameraToWorld*vec4(2.0*dot(view,n)*n-view,0.0)).xyz;
        vec3 env=vec3(0.0);
        if(variant<7 || variant==11 || variant==12 || variant==15 || variant==19 || variant==20 || variant==25)env=sampleCube(vec3(-world.z,world.x,world.y));
        vec3 color;float gain,alpha;
        float coverage=clamp(stack.g,0.0,1.0);
        if(variant==51){
            vec4 c[25]=vec4[25](Cb0,Cb1,Cb2,Cb3,Cb4,Cb5,Cb6,Cb7,Cb8,Cb9,Cb10,Cb11,Cb12,Cb13,Cb14,Cb15,Cb16,Cb17,Cb18,Cb19,Cb20,Cb21,Cb22,Cb23,Cb24);
            fragColor=sourceOpticFresnelCube(sourceFresnelCubeSample(vec3(-world.z,world.x,world.y),Cb19.x).rgb,dot(view,n),c);return;
        }
        if(variant==49){
            vec4 c[20]=vec4[20](Cb0,Cb1,Cb2,Cb3,Cb4,Cb5,Cb6,Cb7,Cb8,Cb9,Cb10,Cb11,Cb12,Cb13,Cb14,Cb15,Cb16,Cb17,Cb18,Cb19);
            fragColor=sourceOpticGearSplit(texCoord,albedo,stack,sampleCubeRgbaLod(vec3(-world.z,world.x,world.y),Cb10.x).rgb,c);return;
        }
        if(variant>=31&&variant<=35){fragColor=sourceOpaqueProgram(variant);return;
        }else if(variant==26||variant==27){
            vec3 vc=clamp(vertexTangent.xyz*.5+.5,0.0,1.0);vec4 value;
            float xy=clamp(vc.x*vc.y,0.0,1.0),xz=clamp(vc.x*vc.z,0.0,1.0),yz=clamp(vc.y*vc.z,0.0,1.0);
            float red=vc.x*(1.0-vc.y)*(1.0-vc.z),green=vc.y*(1.0-vc.x)*(1.0-vc.z),blue=vc.z*(1.0-vc.x)*(1.0-vc.y);
            if(variant==26){
                float noise=Cb11.x*(scanMask(0,texCoord*Cb12.xy+Cb12.zw)+scanMask(0,texCoord*Cb10.xy+Cb10.zw)+scanMask(0,texCoord*Cb13.xy+Cb13.zw));
                noise+=scanMask(1,sourceAffine(texCoord,Cb14,Cb15))*scanMask(2,sourceAffine(texCoord,Cb16,Cb17));
                noise=clamp(noise*clamp(Cb18.x*(1.0-sourceBand(texCoord.y,Cb19)),0.0,1.0),0.0,1.0);
                noise*=scanMask(1,sourceAffine(texCoord,Cb20,Cb21))*scanMask(2,sourceAffine(texCoord,Cb22,Cb23))*Cb24.x;
                float facing=dot(normalize(-viewPosition),normalize(viewNormal));
                value=vec4(noise)+Cb9*clamp(facing*facing*Cb8.x+Cb8.y,0.0,1.0);
                float scan=Cb11.x*(scanMask(0,texCoord*Cb36.xy+Cb36.zw)+scanMask(0,texCoord*Cb35.xy+Cb35.zw)+scanMask(0,texCoord*Cb37.xy+Cb37.zw));
                scan+=scanMask(1,sourceAffine(texCoord,Cb38,Cb39))*scanMask(2,sourceAffine(texCoord,Cb40,Cb41));
                scan=clamp(scan*Cb34.x,0.0,1.0)*sourceClamp(sourceBand(texCoord.y,Cb31),Cb32.x,Cb33);
                scan-=sourceBand(texCoord.y*Cb42.y+Cb42.w,Cb43);
                scan=sourceClamp(scan,Cb44.x,Cb45);
                scan*=clamp((1.0-scanMask(1,texCoord*Cb25.xy+Cb25.zw))*Cb26.x*Cb27.x+Cb27.y,0.0,1.0);
                scan*=clamp((1.0-scanMask(1,texCoord*Cb28.xy+Cb28.zw))*Cb29.x*Cb30.x+Cb30.y,0.0,1.0);
                scan*=sourceClamp(0.0,Cb32.x,Cb47);
                value=value*vc.x+vec4(scan*green)+Cb48*(xy+xz+yz+blue);
                value*=Cb49*Cb50.x;value.rgb*=Cb51.x;
            }else{
                float scan=scanMask(1,sourceAffine(texCoord,Cb18,Cb19))*scanMask(2,sourceAffine(texCoord,Cb20,Cb21));
                scan+=scanMask(0,texCoord*Cb16.xy+Cb16.zw)*Cb17.x;
                scan=clamp(scan*Cb15.x,0.0,1.0)*sourceClamp(sourceBand(texCoord.y,Cb12),Cb13.x,Cb14);
                scan-=sourceBand(texCoord.y*Cb22.y+Cb22.w,Cb23);
                scan=sourceClamp(scan,Cb24.x,Cb25)*sourceClamp(0.0,Cb13.x,Cb27);
                float band=sourceClamp(sourceBand(texCoord.y,Cb8),Cb9.x,Cb10)*Cb11.x;
                value=(vec4(scan*green+band*red)+Cb28*(xy+xz+yz+blue))*Cb29;value.rgb*=Cb30.x;
            }
            fragColor=vec4(value.rgb*value.a,0.0);return;
        }else if(variant==28){
            // Native 69245573: gstack.a proves the PlayerGear dye branch inactive.
            float threshold=Cb9.x!=0.0?sourceDither(texCoord,Cb8.x):Cb8.x;
            if(clamp(stack.b*7.96875,0.0,1.0)<threshold)discard;
            vec4 value=Cb6*Cb7;fragColor=vec4(value.rgb*value.a,0.0);return;
        }else if(variant==29){
            vec4 value=sampleLinear(Sampler0,texCoord,Srgb.x);value=clamp(pow(value,vec4(5.0))*Cb4.x*Cb5+Cb4.y*Cb5,0.0,1.0);
            vec4 p=value.g<value.b?vec4(value.bg,-1.0,2.0/3.0):vec4(value.gb,0.0,-1.0/3.0);
            vec4 q=value.r<p.x?vec4(p.x,p.y,p.w,value.r):vec4(value.r,p.y,p.z,p.x);
            float d=q.x-min(q.w,q.y),h=clamp(Cb6.x+abs(q.z+(q.w-q.y)/(6.0*d+1e-7)),0.0,1.0);
            float saturation=clamp(Cb7.x+d/(q.x+1e-7),0.0,1.0),brightness=clamp(Cb8.x+q.x,0.0,1.0);
            value.rgb=brightness*mix(vec3(1.0),clamp(abs(fract(h+vec3(1.0,2.0/3.0,1.0/3.0))*6.0-3.0)-1.0,0.0,1.0),saturation);
            value=clamp(value,Cb9.x,Cb10.x);value.rgb*=Cb11.x;
            fragColor=vec4(value.rgb*value.a,0.0);return;
        }else if(variant==30){
            vec2 uv=texCoord*Cb8.xy+Cb8.zw;
            float center=sampleLinear(Sampler0,uv,Srgb.x).r;
            float dx=center-sampleLinear(Sampler0,(texCoord+vec2(Cb20.x,0.0))*Cb8.xy+Cb8.zw,Srgb.x).r;
            float dy=center-sampleLinear(Sampler0,(texCoord+vec2(0.0,Cb20.x))*Cb8.xy+Cb8.zw,Srgb.x).r;
            vec3 tn=normalize(vec3(dx*Cb21.x,dy*Cb21.x,1.0)),nn=normalize(viewNormal),tt=normalize(vertexTangent.xyz);
            nn=normalize(tt*tn.x+cross(nn,tt)*vertexTangent.w*tn.y+nn*tn.z);
            vec3 vv=normalize(-viewPosition);vec3 reflected=(CameraToWorld*vec4(2.0*dot(vv,nn)*nn-vv,0.0)).xyz;
            vec4 value=(sampleCubeRgba(vec3(-reflected.z,reflected.x,reflected.y))*Cb18+Cb19)*Cb12.x+clamp(center*Cb11.y+Cb11.x,Cb9.x,Cb10.x);
            value.rgb*=Cb24.x;value.a*=Cb25.x;fragColor=vec4(value.rgb*value.a,0.0);return;
        }else if(variant==24){
            // Native 92fb53ef: UV-windowed additive glow, source frame/charge TFX.
            float mask=clamp(sampleLinear(Sampler0,texCoord*Cb11.xy+Cb11.zw,Srgb.x).r,0.0,1.0);
            vec4 value=(Cb12+Cb13*mask+Cb14)*sourceBand(texCoord.x,Cb15)*sourceBand(texCoord.y,Cb16);
            value.rgb*=Cb17.x;
            if(max(max(value.r,value.g),value.b)*value.a<1e-6)discard;
            fragColor=vec4(value.rgb*value.a,0.0);return;
        }else if(variant==25){
            // Native 30526778: independent radial colors for glass and reflection.
            float radial=clamp(length(texCoord-Cb17.xy)*Cb19.x+Cb19.y,0.0,1.0);
            vec3 surface=albedo.g*mix(Cb11.rgb,Cb12.rgb,radial)+albedo.r*Cb10.rgb;
            radial=clamp(length(texCoord-Cb31.xy)*Cb33.x+Cb33.y,0.0,1.0);
            surface+=env*albedo.b*mix(Cb25.rgb,Cb26.rgb,radial);
            color=surface*Cb9.rgb*Cb34.x;gain=Cb35.x;alpha=Cb36.x;
        }else if(variant==22){
            // Native 63b6cb09: authored RGBA forward decal, atmosphere adapter = one.
            vec4 value=nativeSample(Sampler0,texCoord,Srgb.x,FlowWrap1,false,MaskLod,0);value.rgb*=Cb9.x;
            if(max(max(value.r,value.g),value.b)*value.a<1e-6)discard;
            fragColor=vec4(value.rgb*value.a,0.0);return;
        }else if(variant==23){
            // Native e7622290: source numerical glyph sampling; the supplied number
            // stays authored unless its TFX actually declares a runtime input.
            vec2 p=clamp(texCoord,0.0,1.0)*Cb12.z+Cb11.xy;
            float digit=floor(10.0*fract(Cb12.x*exp2(-3.32192802*ceil(Cb12.z-p.x))));
            vec2 uv=(vec2(fract(p.x),p.y)-0.5)*Cb12.y+0.5;uv.y=clamp(uv.y,0.0,1.0);
            vec2 glyphUv=uv*Cb9.xy+digit*Cb10.xy;
            vec4 value=nativeSample(Sampler0,glyphUv,Srgb.x,FlowWrap1,false,MaskLod,0)*Cb8;value.rgb*=Cb14.x;
            if(max(max(value.r,value.g),value.b)*value.a<1e-6)discard;
            fragColor=vec4(value.rgb*value.a,0.0);return;
        }else if(variant==17){
            // Native d05869af: loaded-ammo comparison selects the red-channel tint.
            color=(albedo.r*(Cb9.x>=Cb6.x?Cb7.rgb:Cb8.rgb)+albedo.g*Cb10.rgb+albedo.b*Cb11.rgb)*Cb12.x;
            coverage=clamp(stack.g*Cb13.y+Cb13.x,0.0,1.0);gain=Cb14.x;alpha=Cb15.x;
        }else if(variant==18){
            // Native bbe40d1a: authored UV threshold and independent RGB channel colors.
            color=(Cb6.rgb+albedo.r*Cb7.rgb+albedo.g*Cb8.rgb+albedo.b*(texCoord.x<=Cb12.x?Cb9.rgb*Cb10.rgb:Cb11.rgb))*Cb13.x;
            gain=Cb14.x;alpha=Cb15.x;
        }else if(variant==19){
            vec3 probeDirection=vec3(-world.z,world.x,world.y);
            float probeMask=sampleCubeRgbaLod(probeDirection,Cb23.x).r;
            env=sampleCubeRgbaLod(probeDirection,Cb38.x).rgb;
            // Native d71f7040: two radial colors, reflection and three derivative-filtered bands.
            float radial=clamp(length(texCoord-Cb16.xy)*Cb18.x+Cb18.y,0.0,1.0);
            float edge=sourceBand(texCoord.y,Cb7)-Cb8.x;
            edge=clamp(min(Cb9.x+Cb9.z*edge,Cb9.y+Cb9.w*edge),0.0,1.0);
            vec3 base=albedo.g*mix(Cb10.rgb,Cb11.rgb,radial)+vec3(edge)+albedo.r*Cb6.rgb;
            radial=clamp(length(texCoord-Cb32.xy)*Cb34.x+Cb34.y,0.0,1.0);
            base+=albedo.b*(Cb24.rgb+Cb25.rgb*clamp(probeMask,0.0,1.0))*mix(Cb26.rgb,Cb27.rgb,radial);
            float v=texCoord.y*Cb44.y+Cb44.w;
            vec3 bands=mix(Cb39.rgb,Cb40.rgb,filteredBand(texCoord.y,Cb41.x,Cb42.x,Cb43.x));
            bands*=mix(Cb45.rgb,Cb46.rgb,filteredBand(v,Cb47.x,Cb48.x,Cb49.x));
            bands*=mix(Cb50.rgb,Cb51.rgb,filteredBand(v,Cb52.x,Cb53.x,Cb54.x));
            color=(base+stack.b*env*Cb35.rgb+bands)*Cb55.x;gain=Cb56.x;alpha=Cb57.x;
        }else if(variant==20){
            // Native 27a6c712: RGB gear reflection with the original three stripe products.
            vec3 base=albedo.r*Cb6.rgb+albedo.g*Cb7.rgb+albedo.b*Cb15.rgb*(Cb13.rgb+Cb14.rgb*clamp(env.r,0.0,1.0));
            float v=texCoord.y*Cb22.y+Cb22.w;
            vec3 bands=mix(Cb17.rgb,Cb18.rgb,filteredBand(texCoord.y,Cb19.x,Cb20.x,Cb21.x));
            bands*=mix(Cb23.rgb,Cb24.rgb,filteredBand(v,Cb25.x,Cb26.x,Cb27.x));
            bands*=mix(Cb28.rgb,Cb29.rgb,filteredBand(v,Cb30.x,Cb31.x,Cb32.x));
            color=(base+Cb16.rgb*bands)*Cb33.x;gain=Cb34.x;alpha=Cb35.x;
        }else if(variant==21){
            // Native b2a14f6f: red tint and source ADS-dependent coverage.
            color=albedo.r*Cb6.rgb*Cb7.x;coverage=stack.g*Cb8.x;gain=Cb9.x;alpha=Cb10.x;
        }else if(variant==15){
            // PS f70c1513: source PlayerGear RGBA and dye/detail normal are baked;
            // the cube term remains view-dependent. Native world probe placement
            // and atmosphere are the same explicit MC adapters as other gear.
            if(Cb19.x<Cb20.x)discard;
            vec4 base=sampleLinear(Sampler0,texCoord,Srgb.x);
            vec4 value=(base+Cb15+Cb16*clamp(env.r*Cb14.x+Cb14.y,0.0,1.0))*Cb17.x;
            fragColor=vec4(value.rgb*value.a,value.a*clamp(Cb18.x,0.0,1.0));
            return;
        }else if(variant==16){
            // PS add01845: two authored scrolling samples, bands and blade_render.
            vec4 value=Cb13*sourceLinearMip(Sampler0,texCoord*Cb12.xy+Cb12.zw,MaskLod,FlowWrap1).r;
            value+=Cb11*sourceLinearMip(Sampler0,texCoord*Cb10.xy+Cb10.zw,MaskLod,FlowWrap1).r;
            value*=sourceBand(texCoord.x,Cb8)*sourceBand(texCoord.y,Cb9);
            value.rgb*=Cb14.x;
            if(max(max(value.r,value.g),value.b)*value.a<1e-6)discard;
            fragColor=vec4(value.rgb*value.a,0.0);return;
        }else if(variant==6){
            float first=filteredBand(texCoord.y*Cb13.y+Cb13.w,Cb16.x,Cb17.x,Cb18.x);
            float second=filteredBand(texCoord.y*Cb19.y+Cb19.w,Cb22.x,Cb23.x,Cb24.x);
            vec3 bands=mix(Cb14.rgb,Cb15.rgb,first)*mix(Cb20.rgb,Cb21.rgb,second);
            bands*=mix(Cb25.rgb,Cb26.rgb,filteredBand(texCoord.y,Cb27.x,Cb28.x,Cb29.x));
            color=((env*Cb12.rgb+bands*Cb6.rgb)*albedo.b+(albedo.r+albedo.g)*Cb6.rgb)*Cb30.x;
            gain=Cb31.x;alpha=Cb32.x;
        }else if(variant==7){
            color=(albedo.r+albedo.g+albedo.b)*Cb6.rgb*Cb7.x;gain=Cb8.x;alpha=Cb9.x;
        }else if(variant==8){
            color=(albedo.r*Cb6.rgb+albedo.g*Cb7.rgb+albedo.b*Cb8.rgb)*Cb9.x;
            coverage=clamp(stack.g+mix(Cb10.x,Cb11.x,clamp(length(texCoord-Cb16.xy)*Cb18.x+Cb18.y,0.0,1.0)),0.0,1.0);
            gain=Cb19.x;alpha=Cb20.x;
        }else if(variant==9){
            color=stack.b*Cb6.rgb*Cb7.x;coverage=1.0;gain=Cb8.x;alpha=Cb9.x;
        }else if(variant==10){
            vec3 bands=mix(Cb11.rgb,Cb12.rgb,filteredBand(dot(Cb10.xy,texCoord)+Cb10.z,Cb13.x,Cb14.x,Cb15.x));
            bands*=mix(Cb11.rgb,Cb12.rgb,filteredBand(texCoord.x,Cb13.x,Cb14.x,Cb15.x));
            bands*=sourceBand(texCoord.y*Cb7.y+Cb7.w,Cb8);
            color=(albedo.b*bands+(albedo.r+albedo.g)*Cb6.rgb)*Cb16.x;gain=Cb17.x;alpha=Cb18.x;
        }else if(variant==11){
            color=(env*Cb18.rgb+albedo.r*(texCoord.x<=Cb21.x?Cb19.rgb:Cb20.rgb)+albedo.g*Cb22.rgb+albedo.b*Cb23.rgb)*Cb24.x;
            gain=Cb25.x;alpha=Cb26.x;
        }else if(variant==12){
            float highlight=sourceHeight(texCoord).r*Cb17.x;
            color=env*stack.g*Cb11.rgb+Cb12.rgb*(env+Cb13.rgb)+highlight*env+Cb21.rgb+Cb22.rgb*clamp(albedo.r,0.0,1.0);
            coverage=(1.0-stack.r*Cb23.x)*Cb24.x+Cb24.y;gain=Cb25.x;alpha=Cb26.x;
        }else if(variant==13){
            // Converter proves the source dither-enable constant is zero.
            if(Cb21.x>0.5)discard; // MC neutral source visibility threshold.
            color=(sampleLinear(Sampler0,texCoord*Cb9.xy+Cb9.zw,Srgb.x).r*Cb12.rgb+
                   sampleLinear(Sampler0,texCoord*Cb13.xy+Cb13.zw,Srgb.x).g*Cb16.rgb)*Cb20.x*Cb24.x;
            coverage=1.0;gain=1.0;alpha=Cb3.x;
        }else if(variant==14){
            vec2 p=clamp(texCoord,0.0,1.0)*Cb13.z+Cb12.xy;
            float digit=floor(10.0*fract(Cb13.x*exp2(-3.32192802*ceil(Cb13.z-p.x))));
            vec2 uv=(vec2(fract(p.x),p.y)-0.5)*Cb13.y+0.5;uv.y=clamp(uv.y,0.0,1.0);
            float mask=dot(nativeSample(Sampler0,uv*Cb10.xy+digit*Cb11.xy,Srgb.x,FlowWrap1,false,MaskLod,0),Cb14);
            color=Cb15.x*Cb9.rgb;coverage=mask;gain=1.0;alpha=Cb3.x;
        }else if(variant==5){
            color=(env*Cb11.rgb+albedo.r*Cb12.rgb+albedo.g*Cb13.rgb+albedo.b*Cb14.rgb)*Cb15.x;
            gain=Cb16.x;alpha=Cb17.x;
        }else if(ProgramMode<8.5){
            vec3 blue=texCoord.x<=Cb17.x?Cb15.rgb*Cb14.rgb:Cb16.rgb;
            color=env*Cb11.rgb+albedo.r*Cb12.rgb+albedo.g*Cb13.rgb+albedo.b*blue;
            color*=Cb18.x;gain=Cb19.x;alpha=Cb20.x;
        }else if(ProgramMode<9.5){
            float v=texCoord.y*Cb13.y+Cb13.w;
            vec3 bands=mix(Cb14.rgb,Cb15.rgb,filteredBand(v,Cb16.x,Cb17.x,Cb18.x));
            bands*=mix(Cb19.rgb,Cb20.rgb,filteredBand(v,Cb21.x,Cb22.x,Cb23.x));
            bands*=mix(Cb24.rgb,Cb25.rgb,filteredBand(texCoord.y,Cb26.x,Cb27.x,Cb28.x));
            color=(env*Cb12.rgb+bands*Cb29.rgb)*albedo.b+(albedo.r+albedo.g)*Cb6.rgb;
            color*=Cb30.x;gain=Cb31.x;alpha=Cb32.x;
        }else if(ProgramMode<10.5){
            float v=texCoord.y*Cb12.y+Cb12.w;
            vec3 bands=mix(Cb13.rgb,Cb14.rgb,filteredBand(v,Cb15.x,Cb16.x,Cb17.x));
            bands*=mix(Cb18.rgb,Cb19.rgb,filteredBand(v,Cb20.x,Cb21.x,Cb22.x));
            bands*=mix(Cb23.rgb,Cb24.rgb,filteredBand(texCoord.y,Cb25.x,Cb26.x,Cb27.x));
            color=env*Cb11.rgb+bands*Cb28.rgb+albedo.r*Cb29.rgb+albedo.g*Cb30.rgb+albedo.b*Cb31.rgb;
            color*=Cb32.x;gain=Cb33.x;alpha=Cb34.x;
        }else{
            float v=texCoord.y*Cb13.y+Cb13.w;
            vec3 bands=mix(Cb14.rgb,Cb15.rgb,filteredBand(v,Cb16.x,Cb17.x,Cb18.x));
            bands*=mix(Cb19.rgb,Cb20.rgb,filteredBand(v,Cb21.x,Cb22.x,Cb23.x));
            bands*=mix(Cb24.rgb,Cb25.rgb,filteredBand(texCoord.y,Cb26.x,Cb27.x,Cb28.x));
            color=(env*Cb11.rgb+bands*Cb29.rgb)*albedo.r+(albedo.g+albedo.b)*Cb30.rgb;
            color*=Cb31.x;gain=Cb32.x;alpha=Cb33.x;
        }
        coverage*=gain;
        fragColor=vec4(color*gain*coverage,coverage*clamp(alpha,0.0,1.0));
        if(max(max(fragColor.r,fragColor.g),max(fragColor.b,fragColor.a))<1e-6)discard;
        return;
    }
    if(ProgramMode>3.5){
        // Verified body programs f0ebde75 / 9e29a2a5 / 1cdd84dd / 5edd1395.
        // Source object gains are supplied by the converter; no invented heat pulse.
        float nv=dot(normalize(-viewPosition),normalize(viewNormal));float n2=nv*nv;
        float gap=0.0;
        if(ProgramMode<4.5 || ProgramMode>6.5){
            vec2 screen=gl_FragCoord.xy/SceneSize;
            float depth=texture(Sampler9,screen).r;
            vec4 scene=InverseSceneProjection*vec4(screen*2.0-1.0,depth*2.0-1.0,1.0);
            // The source reads opaque depth, including the weapon itself. MC
            // renders hands with another projection and a freshly cleared depth
            // buffer, so reconstruct both before taking the nearest surface.
            float handDepth=texture(Sampler10,screen).r;
            vec4 hand=InverseHandProjection*vec4(screen*2.0-1.0,handDepth*2.0-1.0,1.0);
            float sceneDistance=depth>=0.999999?1e6:abs(scene.z/scene.w);
            float handDistance=handDepth>=0.999999?1e6:abs(hand.z/hand.w);
            gap=(min(sceneDistance,handDistance)-abs(viewPosition.z))*SourceDepthScale;
        }
        vec4 value;
        if(ProgramMode<4.5){
            float band=min(1.0,pow(sourceBand(texCoord.y,Cb10),Cb11.x));
            vec3 color=Cb12.rgb+Cb13.rgb*band;
            float facing=clamp(n2*Cb9.x+Cb9.y,0.0,1.0);
            float coverage=sourceBand(texCoord.y,Cb14)*sourceBand(texCoord.x,Cb15)*clamp(gap*Cb16.x+Cb16.y,0.0,1.0);
            coverage*=coverage;
            value=vec4(color*facing*facing*Cb17.x*coverage*coverage,0.0);
        }else if(ProgramMode<5.5){
            float facing=clamp(n2*Cb12.x+Cb12.y,0.0,1.0);
            float weight=facing*facing*pow(sourceBand(texCoord.y,Cb13),Cb14.x);
            value=(Cb10+Cb11*min(1.0,pow(sourceBand(texCoord.y,Cb8),Cb9.x)))*weight;
            value=vec4(value.rgb*Cb15.x*value.a,0.0);
        }else if(ProgramMode<6.5){
            vec4 base=sampleLinear(Sampler0,texCoord,Srgb.x);
            float g=sampleLinear(Sampler8,texCoord,0.0).g;
            value=(base+Cb7+Cb8*clamp((1.0-g)*Cb6.x+Cb6.y,0.0,1.0))*Cb9.x;
            value=vec4(value.rgb*value.a,0.0);
        }else{
            vec4 base=sampleLinear(Sampler0,texCoord,Srgb.x);
            float g=sampleLinear(Sampler8,texCoord,0.0).g;
            vec4 a=Cb9+Cb10*min(1.0,pow(clamp(n2*Cb7.x+Cb7.y,0.0,1.0),Cb8.x));
            vec4 b=Cb13+Cb14*min(1.0,pow(clamp(n2*Cb11.x+Cb11.y,0.0,1.0),Cb12.x));
            a+=b*(Cb16.x+Cb16.y*clamp(g*Cb15.x+Cb15.y,0.0,1.0));
            a*=Cb19+Cb20*min(1.0,pow(clamp(n2*Cb17.x+Cb17.y,0.0,1.0),Cb18.x));
            value=(base+a*pow(clamp(gap*Cb21.x+Cb21.y,0.0,1.0),Cb22.x))*Cb23.x;
            value=vec4(value.rgb*value.a,0.0);
        }
        if(max(max(value.r,value.g),value.b)<1e-6)discard;
        fragColor=value;return;
    }
    if(ProgramMode>2.5){
        // PS b3d76e9d...: original two-noise flow and source TFX UV transforms.
        vec2 uv=texCoord*Cb16.xy+Cb16.zw;
        vec2 a=sampleRepeat(Sampler2,uv*Cb22.xy+Cb22.zw,FlowSrgb.y,FlowWrap2).xy-Cb24.xy;
        vec2 b=sampleRepeat(Sampler2,uv*Cb25.xy+Cb25.zw,FlowSrgb.y,FlowWrap2).xy-Cb26.xy;
        vec2 flow=(a+b)*Cb23.x+uv.yx*Cb21.xy+Cb21.zw;
        float noise=sampleRepeat(Sampler3,flow,FlowSrgb.z,FlowWrap3).r;
        float mask=sampleRepeat(Sampler1,uv*Cb17.xy+Cb17.zw,FlowSrgb.x,FlowWrap1).r;
        mask=clamp(mask*Cb18.x+Cb18.y,0.0,1.0)*Cb20.x+Cb19.x;
        float v=pow(sourceBand(texCoord.x,Cb13),Cb14.x)*sourceBand(texCoord.y,Cb15);
        vec3 color=Cb28.rgb+Cb29.rgb*clamp(v*mask*noise*Cb27.x+Cb27.y,0.0,1.0);
        float edge=sourceBand(texCoord.x,Cb30)*sourceBand(texCoord.y,Cb31);
        color+=(Cb32.rgb+Cb33.rgb*edge*edge)*sampleRepeat(Sampler2,uv*Cb35.xy+Cb35.zw,FlowSrgb.y,FlowWrap2).rgb*sourceBand(uv.y,Cb34);
        color*=Cb11.rgb+Cb12.rgb*sourceBand(texCoord.y,Cb10);
        float nv=dot(normalize(-viewPosition),normalize(viewNormal));
        float fresnel=min(1.0,pow(clamp(nv*nv*Cb6.x+Cb6.y,0.0,1.0),Cb7.x));
        color*=(Cb8.rgb+Cb9.rgb*fresnel)*Cb36.rgb;
        vec3 albedo=sampleLinear(Sampler0,texCoord,Srgb.x).rgb;
        color=(color*albedo.r+(albedo.g+albedo.b)*Cb37.rgb*Cb38.rgb)*Cb39.x*Cb40.x;
        float coverage=clamp(sampleLinear(Sampler8,texCoord,0.0).g,0.0,1.0)*Cb40.x;
        fragColor=vec4(color*coverage,coverage*clamp(Cb41.x,0.0,1.0));
        if(max(max(fragColor.r,fragColor.g),max(fragColor.b,fragColor.a))<1e-6)discard;
        return;
    }
    if(ProgramMode>1.5){
        // Source forward-mask families 2ecb9ee8 / 986c399a / f21562b7.
        // Constants normalized by the converter; original RGB channel weights.
        vec3 mask=sampleLinear(Sampler0,texCoord,Srgb.x).rgb;
        vec3 color=(mask.r*Cb6.rgb+mask.g*Cb7.rgb+mask.b*Cb8.rgb)*Cb9.x*Cb10.x;
        float coverage=sampleLinear(Sampler8,texCoord,0.0).g*Cb10.x;
        fragColor=vec4(color*coverage,coverage*clamp(Cb11.x,0.0,1.0));
        if(max(max(fragColor.r,fragColor.g),max(fragColor.b,fragColor.a))<1e-6)discard;
        return;
    }
    if(ProgramMode>0.5){
        // PS 101684cf...: inactive detail or source-factory combined normal.
        // Preserve each source tangent where the original stream varies.
        vec3 albedo=sampleLinear(Sampler0,texCoord,Srgb.x).rgb;
        vec2 xy=sampleLinear(Sampler7,texCoord,0.0).xy*Cb4.x+Cb4.y;
        vec3 tn=normalize(vec3(xy,sqrt(max(0.0,1.0-dot(xy,xy)))));
        vec4 sourceTangent=SourceTangentStream>.5?vertexTangent:ViewTangent;
        vec3 n=normalize(viewNormal),t=normalize(sourceTangent.xyz);
        vec3 b=cross(n,t)*sourceTangent.w;
        n=normalize(n*tn.z+t*tn.x+b*tn.y);
        vec3 view=normalize(-viewPosition);
        vec3 world=(CameraToWorld*vec4(2.0*dot(view,n)*n-view,0.0)).xyz;
        vec3 env=sampleCube(vec3(-world.z,world.x,world.y));
        float radial=clamp(length(texCoord-Cb20.xy)*Cb22.x+Cb22.y,0.0,1.0);
        vec3 color=Cb6.rgb*(env*mix(Cb14.rgb,Cb15.rgb,radial)*albedo.b+Cb8.rgb*albedo.g+Cb7.rgb*albedo.r);
        color*=Cb23.x*Cb24.x;
        float coverage=clamp(sampleLinear(Sampler8,texCoord,0.0).g,0.0,1.0)*Cb24.x;
        // MC neutral gear ambient=1; native exposure/scene visibility omitted.
        fragColor=vec4(color*coverage,coverage*clamp(Cb25.x,0.0,1.0));
        if(max(max(fragColor.r,fragColor.g),max(fragColor.b,fragColor.a))<1e-6)discard;
        return;
    }
    float radialA=clamp(length(texCoord-Cb17.xy)*Cb19.x+Cb19.y,0.0,1.0);
    vec4 base=mix(Cb11,Cb12,radialA);
    vec4 mask=sampleLinear(Sampler0,texCoord*Cb9.xy+Cb9.zw,Srgb.x)*Cb10.x+Cb10.y;
    float radialB=clamp(length(texCoord-Cb26.xy)*Cb28.x+Cb28.y,0.0,1.0);
    vec4 radial=mix(Cb20,Cb21,radialB);
    vec4 color=Cb8+mask*base+radial;
    vec3 tint=SourceGain*color.rgb;
    if(all(lessThan(tint*color.a,vec3(1e-6))))discard;
    vec3 view=normalize(-viewPosition),normal=normalize(viewNormal);
    float nv=dot(view,normal);
    float fresnel=pow(max(0.0,1.0-nv),Cb40.x);
    vec3 reflected=2.0*nv*normal-view;
    vec3 world=(CameraToWorld*vec4(reflected,0.0)).xyz;
    vec3 sourceDirection=vec3(-world.z,world.x,world.y);
    vec4 environment=vec4(sampleCube(sourceDirection),Cb35.x+Cb35.y)*radial;
    environment.rgb*=tint*Cb36.x+Cb36.y;
    color.rgb=environment.rgb*environment.a+tint;
    float f=clamp((1.0-(Cb41.x*(1.0-fresnel)+fresnel))*Cb38.x+Cb38.y,0.0,1.0);
    color*=Cb37+Cb39*f;
    fragColor=vec4(color.rgb*color.a,0.0);
#endif
}
