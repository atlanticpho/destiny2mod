#version 150
#extension GL_ARB_texture_query_lod : require
uniform sampler2D Sampler0,SourceMask,SourceShape,SourcePalette;
uniform sampler2D SourceOpacity;
uniform vec4 PaletteUV0,PaletteUV1,PaletteUV2,PaletteUV3,PaletteUV4,PaletteUV5;
uniform vec4 PaletteBlend,PaletteRadial,PaletteThreshold,PaletteNoise,PaletteTintControl;
uniform vec4 PaletteTintA,PaletteTintB,PaletteSettings0,PaletteSettings1,PaletteSettings2;
uniform float Mode,MaskExponent,SourceAtlasCount,SourceUVScale,SourceMaskMaxLod;
uniform vec4 SourceAtlas;
uniform int SourceLinearHeadFade;
uniform float SourceViewportWidth;
#ifndef D2_PROJECTILE_BATCH
uniform vec3 Tint;
uniform vec4 Control,UVTransform,MaskTransform,NoiseTransform,ExtraMasks;
#else
flat in vec3 Tint;
flat in vec4 Control,UVTransform,MaskTransform,NoiseTransform,ExtraMasks;
#endif
in vec2 texCoord;
in float visibility;
in vec3 sourceViewVector;
out vec4 fragColor;
// Admitted source PS e98d372b76e88697b8464930bc5c3239472b3d81d8794707811a7b6d6d673ecc.
// Add uniforms vec4 SourceAtlas=(scale.xy,step.xy), float SourceAtlasCount.
// Sampler0=original sRGB colour, SourceMask=mask atlas, SourceShape=noise RG.
// Control=(neutral ambient intensity, native mask gain, atlas phase, noise).
// UVTransform=noise UV, MaskTransform=colour UV, Tint=source fixed colour.
// Neutral scene SH white, exposure 1, fog 0, hard depth; not original full MRT.
vec4 sourceProjectileStasis(vec2 uv, float visible) {
    vec2 noise = texture(SourceShape, uv * UVTransform.xy + UVTransform.zw).xy;
    vec2 maskUv = (uv + (noise - vec2(0.5)) * Control.w) * SourceAtlas.xy
        + floor(SourceAtlasCount * Control.z) * SourceAtlas.zw;
    float mask = clamp(pow(max(texture(SourceMask, maskUv).r, 0.0), 2.20000005) * Control.y, 0.0, 1.0);
    if (mask < 0.000001) discard;
    vec3 colour = clamp(texture(Sampler0, uv * MaskTransform.xy + MaskTransform.zw).rgb * 0.5 + 0.25, 0.0, 1.0);
    colour = max((colour - vec3(2.51188652e-7)) * 1.00000024, vec3(0.0)) * Tint * Control.x;
    float alpha = clamp(mask * visible, 0.0, 1.0);
    return vec4(colour * alpha, alpha);
}


// Original 80A6CA0D PS. MC supplies neutral exposure/fog/soft depth.
// texCoord.x is original unscaled trail distance; native VS scales only UV.x.
vec4 sourceProjectileKinetic(vec2 coord,float visible){
    vec2 uv=vec2(coord.x*.100000001,coord.y);
    vec2 noise=texture(Sampler0,uv*NoiseTransform.xy+NoiseTransform.zw).xy-.5;
    uv+=noise*Control.z;
    float a=clamp(pow(max(texture(SourceShape,uv*UVTransform.xy+UVTransform.zw).r,0),2.20000005)*ExtraMasks.x+ExtraMasks.y,0,1);
    float b=clamp(pow(max(texture(SourceMask,uv*MaskTransform.xy+MaskTransform.zw).r,0),2.20000005)*ExtraMasks.z+ExtraMasks.w,0,1);
    float distanceFade=clamp((coord.x-.800000012)*.5,0,1);
    float mask=clamp(a*b*Control.y*distanceFade*distanceFade,0,1);
    if(mask<.000001)discard;
    vec3 c=Tint*Control.x;
    float grey=dot(c,vec3(.300000012,.589999974,.109999999));
    c=(c-grey)*.800000012+grey;
    float alpha=clamp(mask*visible*Control.w,0,1);
    return vec4(c*alpha,alpha);
}

// Original admitted four/six/eight-float4 trail pixel programs. Scene exposure,
// atmosphere and soft intersection are neutral adapters; hard depth is active.
vec4 sourceProjectileRibbon(vec2 coord,float visible,int mode){
    vec2 uv=vec2(coord.x*SourceUVScale,coord.y);
    float mask;vec3 colour;
    if(mode==5){
        mask=pow(max(texture(SourceMask,uv*MaskTransform.xy+MaskTransform.zw).r,0),MaskExponent)*Control.y+Control.z;
        mask=clamp(mask*clamp((coord.x-.800000012)*.416666657,0,1),0,1);
        float dark=pow(max(.00100000005,Control.w),2.20000005);
        colour=max((texture(Sampler0,uv*UVTransform.xy+UVTransform.zw).rgb-dark)/max(.00000999999975,1-dark),vec3(0))*Tint*Control.x;
    }else if(mode==6){
        mask=pow(max(texture(SourceMask,uv*UVTransform.xy+UVTransform.zw).r,0),2.20000005)*texture(Sampler0,uv).r;
        mask=min(1,pow(max(mask,0),MaskExponent)*Control.y*clamp((coord.x-.5)*2,0,1));
        colour=Tint*Control.x;
    }else if(mode==7){
        mask=clamp(pow(max(texture(Sampler0,uv).r,0),2.20000005)*Control.y*clamp((coord.x-1.5)*.333333343,0,1),0,1);
        colour=Tint*Control.x;
    }else{
        float a=pow(max(texture(SourceShape,uv*UVTransform.xy+UVTransform.zw).r,0),2.20000005)*texture(SourcePalette,uv).r;
        mask=clamp(pow(max(a,0),MaskExponent)*Control.y*clamp((coord.x-.800000012)*.416666657,0,1),0,1);
        vec2 paletteUV=vec2(texture(Sampler0,uv).r,Control.z);
        // Source s6 is MIN_MAG_LINEAR_MIP_POINT, LOD bias -.5. Integer LOD
        // preserves that filter while the shared image owns the original mips.
        vec2 size=vec2(textureSize(SourceMask,0));vec2 dx=dFdx(paletteUV)*size,dy=dFdy(paletteUV)*size;
        float lod=clamp(floor(.5*log2(max(1e-20,max(dot(dx,dx),dot(dy,dy))))),0,SourceMaskMaxLod);
        float dark=pow(max(.00100000005,Control.w),2.20000005);
        colour=max((textureLod(SourceMask,paletteUV,lod).rgb-dark)/max(.00000999999975,1-dark),vec3(0))*Tint*Control.x;
    }
    if(mask<.000001)discard;
    float alpha=clamp(mask*visible,0,1);
    return vec4(colour*alpha,mode==7?0:alpha);
}

// Original admitted 80A6CA41 six-record PS, neutral scene/soft intersection.
// Its visible core has no angular fade; retain the separate thin-tail gate.
// Preserve the original -.5 sampler bias and authored mips. On some GL
// drivers implicit trilinear interpolation differs from the reported lambda;
// interpolate the two actual native levels explicitly (ANISO is source 1).
// +.5 cancels the admitted sampler's -.5 bias in explicit-level fetches;
// the lambda already includes that bias. The source descriptor is validated.
vec4 sourceProjectileLinearSample(sampler2D image,vec2 uv){
    float lambda=max(0,textureQueryLOD(image,uv).y);
    return mix(textureLod(image,uv,floor(lambda)+.5),textureLod(image,uv,ceil(lambda)+.5),fract(lambda));
}
vec4 sourceProjectileVoidCore(vec2 coord,float visible){
    vec2 uv=vec2(coord.x*.0599999987,coord.y);
    float paletteX=sourceProjectileLinearSample(SourceShape,uv).r;
    vec2 noise=sourceProjectileLinearSample(Sampler0,uv*NoiseTransform.xy+NoiseTransform.zw).xy-.5;
    vec2 warped=uv+noise*.2;
    float a=clamp(sourceProjectileLinearSample(SourceShape,warped*UVTransform.xy+UVTransform.zw).r*ExtraMasks.x+ExtraMasks.y,0,1);
    float b=clamp(sourceProjectileLinearSample(SourceMask,warped*MaskTransform.xy+MaskTransform.zw).r*ExtraMasks.z+ExtraMasks.w,0,1);
    float fade=clamp((coord.x-.800000012)*.416666657,0,1);
    float mask=clamp(pow(max(a*b,0),MaskExponent)*Control.y*fade*fade,0,1);
    if(mask<.000001)discard;
    vec2 paletteUV=vec2(paletteX,Control.z);
    vec2 size=vec2(textureSize(SourcePalette,0));vec2 dx=dFdx(paletteUV)*size,dy=dFdy(paletteUV)*size;
    float lod=clamp(floor(.5*log2(max(1e-20,max(dot(dx,dx),dot(dy,dy))))),0,SourceMaskMaxLod);
    float dark=pow(max(.00100000005,Control.w),2.20000005);
    vec3 colour=max((textureLod(SourcePalette,paletteUV,lod).rgb-dark)/max(.00000999999975,1-dark),vec3(0))*Tint*Control.x;
    float alpha=clamp(mask*visible,0,1);
    return vec4(colour*alpha,alpha);
}

// Original admitted PS 84ed5865 / VS 0144c367 five-float4 lit trail.
// Tint retains PS97/98 -> Generic7.x -> source linear threshold conversion.
// Scene adapter: isotropic white SH, no direct light, exposure 1, fog and
// atmosphere 0, unobstructed soft intersection. MC still applies hard depth.
vec4 sourceProjectileLit(vec2 coord,float visible){
    vec2 uv=vec2(coord.x*SourceUVScale,coord.y);
    vec2 noise=sourceProjectileLinearSample(Sampler0,uv*NoiseTransform.xy+NoiseTransform.zw).xy-.5;
    vec2 warped=uv+noise*Control.z;
    float a=clamp(sourceProjectileLinearSample(SourceShape,warped*UVTransform.xy+UVTransform.zw).r*ExtraMasks.x+ExtraMasks.y,0,1);
    float b=clamp(sourceProjectileLinearSample(SourceMask,warped*MaskTransform.xy+MaskTransform.zw).r*ExtraMasks.z+ExtraMasks.w,0,1);
    float fade=clamp((coord.x-.800000012)*(SourceLinearHeadFade!=0?.416666657:.25),0,1);
    if(SourceLinearHeadFade==0)fade*=fade;
    float mask=clamp(a*b*Control.y*fade,0,1);
    if(mask<.000001)discard;
    float alpha=clamp(mask*visible,0,1);
    return vec4(Tint*Control.x*alpha,alpha);
}

// Original 80A6CA55 PS, five-vector radial Strand trail. The screen line uses
// the actual viewport reciprocal, independent of GUI scale and FOV. Source
// exposure/fog/soft intersection stay explicit neutral MC scene adapters.
vec4 sourceProjectileStrand(vec2 coord,float visible){
    vec2 noiseUV=coord*MaskTransform.xy+MaskTransform.zw;
    vec2 noise=texture(Sampler0,noiseUV).xy-.5;
    vec2 maskUV=(coord+noise*Control.w)*UVTransform.xy+UVTransform.zw;
    float mask=texture(SourceMask,maskUV).r;
    float distance=length(sourceViewVector);
    float nearFade=clamp(distance*.555555999-.111111,0,1);
    float farFade=clamp(distance*-.0526320003+1.05263197,0,1);
    float phase=abs(fract((gl_FragCoord.x/SourceViewportWidth*70+1)*3)-.5);
    float line=max(0,phase*-10+1)+(phase*-1.66666698+1)*.08;
    mask+=line*farFade*clamp(mask*2-.5,0,1);
    mask=clamp(mask*nearFade*Control.y*clamp(coord.x*.416666657,0,1),0,1);
    if(mask<.000001)discard;
    vec3 colour=Tint+max(0,abs(coord.y-.5)*-7.14285707+.75)*vec3(.225161999,.608428001,.234708995);
    colour=colour+Control.x*(Tint-colour);
    colour=max((colour-vec3(2.51188652e-7))*1.00000024,vec3(0))*Control.z;
    float alpha=clamp(mask*visible,0,1);
    return vec4(colour*alpha,alpha);
}

// Original 80A6C7F7 seven-vector radial strip. The source VS scales only UV.x;
// record1.w remains the unscaled path distance for its separate head mask.
// Source exposure/fog/atmosphere and soft intersection remain the declared MC
// scene adapter; normal world depth still rejects occluded geometry.
vec4 sourceProjectileCrossbowSeven(vec2 coord,float visible){
    vec2 uv=vec2(coord.x*SourceUVScale,coord.y);
    float mask=texture(SourceMask,uv*UVTransform.xy+UVTransform.zw).r;
    mask=exp2(log2(mask)*2.20000005)*texture(Sampler0,uv).r;
    mask=exp2(log2(mask)*MaskExponent);
    mask=min(clamp(coord.x*2,0,1)*mask,1);
    if(mask<.000001)discard;
    float alpha=clamp(mask*visible,0,1);
    return vec4(Tint*Control.x*alpha,alpha);
}

//Original80CF3118 PS: one linear BC4 mask, literal2.2 power, source
//Generic1.rgb and record2.w radiance. Scene uses the declared neutral MC
//adapter; original ONE/INV_SRC_ALPHA premultiplication is retained.
vec4 sourceProjectileStretched(vec2 coord,float visible){
    float mask=min(exp2(log2(texture(Sampler0,coord).r)*2.20000005),1);
    if(mask<.000001)discard;
    float alpha=clamp(mask*visible,0,1);
    return vec4(Tint*Control.x*alpha,alpha);
}

// Original 80CF3111 PS/VS four-record stream: raw path UV, source emitter
// age scroll, record3.z mask bias, linear head fade and live radiance jitter.
// Own colour is sRGB-decoded by its native texture format; mask is linear BC4.
vec4 sourceProjectileColourHead(vec2 coord,float visible){
    float mask=texture(SourceMask,coord*UVTransform.xy+UVTransform.zw).r+Control.y;
    mask=clamp(mask*clamp((coord.x-.5)*.5,0,1),0,1);
    if(mask<.000001)discard;
    vec3 colour=max((texture(Sampler0,coord).rgb-vec3(2.51188652e-7))*1.00000024,vec3(0))*Tint*Control.x;
    float alpha=clamp(mask*visible,0,1);
    return vec4(colour*alpha,alpha);
}

// Exact 80CF184D five-texture material family, PS a210bd88 / VS cc7514c2.
// Only an actually qualified native 811C9DC5:9F03B41A alpha may reach this
// function. Missing eligibility is retained outside active layers, not gain0/1.
// MC scene contract: isotropic white SH, direct light0, exposure1, fog and
// atmosphere0, unobstructed soft intersection; actual MC world depth remains.
// UVTransform.xy=record4.xy, Control.xyz=record5.y/record3.zw,
// MaskTransform.x=the complete qualified record5.x alpha, not merely its age.
vec4 sourceProjectilePalette(vec2 coord,float visible){
    vec2 uv=vec2(coord.x*SourceUVScale,coord.y);
    float spine=sourceProjectileLinearSample(Sampler0,uv*PaletteUV5.xy+PaletteUV5.zw).g-.5;
    spine=max(0,1-abs(spine*PaletteSettings0.y+uv.y-.5)*2);

    vec2 centred=uv-UVTransform.xy;
    float l1=abs(centred.x)+abs(centred.y);
    float polar=1-fract(((abs(centred.x)-abs(centred.y))/l1)*.125+.375);
    float radius=exp2(log2(length(abs(centred)))*PaletteSettings0.z);
    float cycle=l1>.00001?(polar*6.28318548+.314159006)*.795775354:2.75000191;
    cycle=(cycle>=-cycle?fract(cycle):-fract(cycle))*1.25663602-.628318012;
    cycle=abs(cycle)/(1+radius);
    vec2 wave=cycle*.159154937+vec2(.25,0);
    wave-=roundEven(wave);
    wave=(abs(wave)*-16+8)*wave;
    wave=(abs(wave)*.224999994+.774999976)*wave;
    vec2 polarUV=radius*wave;
    vec2 warped=polarUV*PaletteUV4.xy+PaletteUV4.zw;
    vec2 noise=sourceProjectileLinearSample(Sampler0,polarUV*2).xy-.5;
    warped+=noise*PaletteNoise.x;
    float shape=sourceProjectileLinearSample(SourceShape,warped).r;
    // Source s2 is a separate clamp/linear/nearest-mip sampler. It samples
    // the palette's G channel; substituting RGB luminance changes this mask.
    float palette=texture(SourceMask,vec2(shape*PaletteSettings0.w,0)).g;
    palette=min(exp2(log2(max(0,palette))*PaletteSettings0.w),1);
    float body=sourceProjectileLinearSample(SourceShape,uv*PaletteUV3.xy+PaletteUV3.zw).r;
    body=exp2(log2(max(0,body))*PaletteSettings1.x)*PaletteSettings0.w*PaletteSettings1.y;
    float radial=min(length(uv-.5)*4,1);
    float inner=clamp((radial-PaletteRadial.z)*PaletteRadial.w,0,1);
    float outer=clamp((radial-PaletteRadial.x)*PaletteRadial.y,0,1);
    float taper=radial<PaletteThreshold.y?mix(PaletteSettings1.z,1,inner):1-outer;
    taper=exp2(log2(clamp(taper,0,1))*PaletteSettings1.w);
    body*=taper;
    float base=clamp(sourceProjectileLinearSample(SourcePalette,uv*PaletteUV2.xy+PaletteUV2.zw).r*.00999999978,0,1);
    float mask=spine*(palette*body)+base;
    noise=sourceProjectileLinearSample(Sampler0,uv*PaletteUV1.xy+PaletteUV1.zw).xy-.5;
    warped=(uv+noise*PaletteSettings2.x)*PaletteUV0.xy+PaletteUV0.zw;
    float opacity=clamp(sourceProjectileLinearSample(SourceOpacity,warped).r*Control.y+Control.z,0,1);
    // Original ASM adds -1 to raw record0.w, then multiplies by .5. The old
    // 3Dmigoto HLSL prints -.5 at this instruction and is not authoritative.
    mask=clamp(mask*opacity*MaskTransform.x*clamp((coord.x-1)*.5,0,1),0,1);
    if(mask<.000001)discard;

    float mixPosition=clamp(PaletteBlend.y*abs(uv.y+PaletteBlend.z)+PaletteBlend.x,0,1);
    float greyA=dot(PaletteTintA.rgb,vec3(.300000012,.589999974,.109999999));
    float greyB=dot(PaletteTintB.rgb,vec3(.300000012,.589999974,.109999999));
    vec3 tintA=(PaletteTintA.rgb-greyA)*PaletteTintControl.y+greyA;
    vec3 tintB=(PaletteTintB.rgb-greyB)*PaletteSettings0.x+greyB;
    vec3 colour=mixPosition<.5?mix(tintA,tintB,min(mixPosition*2,1))
        :mix(tintB,tintA,max((mixPosition-.5)*2,0));
    colour=max((colour-vec3(2.51188652e-7))*1.00000024,vec3(0))*Control.x;
    float alpha=clamp(mask*visible,0,1);
    return vec4(colour*alpha,alpha);
}

// These three passes share the current frame's independent world depth.
uniform vec2 FlightProjection;
float flightDepthGap(){
    float depth=texelFetch(SourceShape,ivec2(gl_FragCoord.xy),0).r;
    float delta=(2.*depth-gl_DepthRange.near-gl_DepthRange.far)/gl_DepthRange.diff-FlightProjection.x;
    return abs(delta)<1.e-8?1.e8:FlightProjection.y/delta-1./gl_FragCoord.w;
}
void main(){
    if(Mode>32.5){
        vec2 uv=texCoord;
        float noise=texture(Sampler0,uv*MaskTransform.xy+MaskTransform.zw).r;
        float gain=clamp(.25*(uv.x-.5),0.,1.);
        float fade=clamp(flightDepthGap(),0.,1.);
        float coverage=clamp(pow(max(noise,0.),.2)*Control.w*gain,0.,1.);
        float index=texture(Sampler0,uv*UVTransform.xy+UVTransform.zw).r;
        vec3 palette=texture(SourceMask,vec2(index,Control.x+1.-fade)).rgb;
        float gate=pow(max(.001,Control.y),2.2);
        vec3 emission=max(vec3(0.),(palette-gate)/max(1.e-5,1.-gate));
        float alpha=coverage*fade*visibility;
        fragColor=vec4(emission*Tint*Control.z*alpha,alpha);
        return;
    }
    if(Mode>31.5){
        float mask=texture(Sampler0,texCoord*vec2(.35,1.)).r;
        float entry=clamp((texCoord.x-.8)/.9,0.,1.);
        float body=clamp(pow(max(mask,0.),2.2)*Control.x*entry,0.,1.);
        float a=body*visibility*clamp(2.*flightDepthGap(),0.,1.);
        fragColor=vec4(.45*a,.45*a,0.,0.);
        return;
    }
    if(Mode>30.5){
        float alpha=clamp(texture(Sampler0,texCoord).r*Control.y,0.,1.)*visibility;
        vec3 response=mix(vec3(.015779076,.029151114,.119538434),vec3(.13200008,.24386412,1.),clamp(Control.x,0.,1.));
        fragColor=vec4(response*Control.w*Control.z*alpha,alpha);
        return;
    }
    if(Mode>29.5){
        // Independent RGB and alpha tile selectors, wrap selects the 2x2 tile.
        vec4 tile=floor(Control.yyxx*4.)*vec4(.5,.25,.5,.25);
        vec3 albedo=texture(Sampler0,texCoord*.5+tile.xy).rgb;
        float alpha=sqrt(max(0.,texture(Sampler0,texCoord*.5+tile.zw).a))*visibility;
        albedo=max(vec3(0.),(albedo-2.51188652e-7)*1.00000024);
        fragColor=vec4(albedo*vec3(.132,.243864,1.)*Control.z*alpha,alpha);
        return;
    }
    if(Mode>28.5){
        float mask=pow(max(0.,texture(Sampler0,texCoord).r),2.2);
        float edge=clamp(flightDepthGap()/max(.000001,.3*UVTransform.w),0.,1.);
        float alpha=clamp(mask*Control.x,0.,1.)*visibility*edge;
        fragColor=vec4(Tint*Control.y*alpha,alpha);
        return;
    }
    // Direct particle records. x is cumulative source distance along the shot.
    // The lit smoke pass uses neutral scene lighting with hard world depth.
    // 80CF25EF. The two texture reads share the original distorted UV.
    // Control contains emission, mask weight, distortion and white point.
    // 80CEAD69 / 80A6C9D4. TEXCOORD5.z distorts the radial UV,
    // TEXCOORD6.yz modulate opacity and emission independently.
    // Secondary strips use world distance for the live trail register.
    // Keep the head ramp independent of texture tiling, and premultiply
    // before compositing into the MC color target.
    if(Mode>27.5){
        vec2 p=vec2(texCoord.x*SourceUVScale,texCoord.y);
        float mask=pow(texture(Sampler0,p*UVTransform.xy+UVTransform.zw).r,2.2);
        float light=clamp((mask+Control.z)*clamp(texCoord.x-.75,0.,1.),0.,1.);
        fragColor=vec4(Tint*light*Control.x*visibility,0.);
        return;
    }
    if(Mode>26.5){
        vec2 p=vec2(texCoord.x*SourceUVScale,texCoord.y);
        float density=texture(Sampler0,p*UVTransform.xy+UVTransform.zw).r;
        float alpha=clamp((density*Control.y+Control.z)*clamp((texCoord.x-.8)/.9,0.,1.),0.,1.)*visibility;
        fragColor=vec4(Tint*Control.x*alpha,alpha);
        return;
    }
    if(Mode>25.5){
        vec2 p=texCoord*UVTransform.xy+UVTransform.zw;
        float alpha=clamp(pow(texture(Sampler0,p).r,2.2)*Control.y,0.,1.)*visibility;
        fragColor=vec4(Tint*Control.x*alpha,alpha);
        return;
    }
    if(Mode>24.5){
        vec2 p=vec2(texCoord.x*SourceUVScale,texCoord.y);
        float mask=pow(texture(SourceMask,p*UVTransform.xy+UVTransform.zw).r,2.2);
        float response=pow(mask*texture(Sampler0,p).r,MaskExponent);
        float alpha=clamp(response*clamp(2.*texCoord.x-1.,0.,1.),0.,1.)*visibility;
        fragColor=vec4(Tint*Control.x*alpha,alpha);
        return;
    }
    if(Mode>23.5){
        vec2 d=texCoord-.5;
        float rr=dot(d,d);
        vec2 uv=(texCoord+d*(rr*rr*Control.z))*UVTransform.xy+UVTransform.zw;
        float v=pow(max(0.,texture(Sampler0,uv).r),2.2)*texture(SourceMask,texCoord).r;
        float a=clamp(pow(max(v,0.),MaskExponent)*Control.y,0.,1.)*visibility;
        float white=1.-pow(max(.001,Control.w),2.2);
        fragColor=vec4(Tint*Control.x*max(0.,white/max(1.e-5,white))*a,a);
        return;
    }
    if(Mode>22.5){
        vec2 noise=texture(SourceMask,texCoord).rg-vec2(.5);
        vec4 t=texture(Sampler0,(texCoord+noise*Control.z)*UVTransform.xy+UVTransform.zw);
        float alpha=clamp(t.a*Control.y*clamp(texCoord.x-.5,0.,1.),0.,1.)*visibility;
        vec3 rgb=max(t.rgb-vec3(2.51188652e-7),vec3(0.))/max(1.e-5,pow(Control.w,2.2)-2.51188652e-7);
        fragColor=vec4(rgb*Tint*Control.x*alpha,.1*alpha);
        return;
    }
    if(Mode>16.5){
        int kind=int(Mode+.5);
        vec2 uv=texCoord*UVTransform.xy+UVTransform.zw;
        vec3 base=texture(Sampler0,uv).rgb;
        float fade=clamp((texCoord.x-.8)*.416666657,0.,1.);
        float cut=pow(max(.001,Control.w),2.2);
        float mask=base.r;
        vec3 rgb=vec3(max(0.,(1.-cut)/max(1.e-5,1.-cut)));
        if(kind==18 || kind==19 || kind==22){
            float second=texture(SourceMask,texCoord*MaskTransform.xy+MaskTransform.zw).r;
            if(kind==18){
                mask=base.r*second*Control.y+Control.z;
            }else if(kind==19){
                rgb=vec3(max(0.,(base.r-2.51188652e-7)*1.00000024));
                mask=pow(max(second,0.),2.2/max(1.e-5,Control.w))*Control.y+Control.z;
                fade=clamp((texCoord.x-.25)*1.33333337,0.,1.);
            }else{
                rgb=max((base-cut)/max(1.e-5,1.-cut),vec3(0.));
                // Keep the selected low-opacity storm layer legible in
                // the LDR world pass, preserving the original noise mask.
                mask=second*sqrt(clamp(Control.y,0.,1.));
                fade=clamp((texCoord.x-.8)*1.11111116,0.,1.);
            }
        }else if(kind==21){
            mask=pow(max(base.r,0.),2.2);
            fade=clamp((texCoord.x-1.5)/3.,0.,1.);
        }
        float alpha=clamp(clamp(mask*fade,0.,1.)*visibility,0.,1.);
        if(alpha<.000001)discard;
        // In the SDR composite the dark volume should not extinguish
        // the self-lit core. Separate extinction from emitted radiance.
        float exposure=kind==22?4.:1.;
        float extinction=kind==22?.2*alpha:((kind==17||kind==19)?alpha:0.);
        fragColor=vec4(rgb*Tint*Control.x*exposure*alpha,extinction);
        return;
    }
    // Seven/ten-vector elemental arrow strips. Control = gain, mask strength,
    // reserved, black point. The source writes premultiplied RGB and zero alpha.
    if(Mode>15.5){
        vec2 uv=vec2(texCoord.x*SourceUVScale,texCoord.y);
        vec3 base=texture(Sampler0,uv*UVTransform.xy+UVTransform.zw).rgb;
        float dark=pow(max(.00100000005,Control.w),2.20000005);
        base=max((base-dark)/max(.00000999999975,1.-dark),vec3(0));
        float mask=texture(SourceMask,uv*MaskTransform.xy+MaskTransform.zw).r*Control.y;
        mask=clamp(mask*clamp((texCoord.x-.800000012)*.416666657,0.,1.),0.,1.);
        if(all(lessThan(base*mask,vec3(.000001))))discard;
        fragColor=vec4(base*Tint*Control.x*clamp(mask*visibility,0.,1.),0.);
        return;
    }
    if(Mode>14.5){fragColor=sourceProjectilePalette(texCoord,visibility);return;}
    if(Mode>13.5){fragColor=sourceProjectileColourHead(texCoord,visibility);return;}
    if(Mode>12.5){fragColor=sourceProjectileStretched(texCoord,visibility);return;}
    if(Mode>11.5){fragColor=sourceProjectileCrossbowSeven(texCoord,visibility);return;}
    if(Mode>10.5){fragColor=sourceProjectileStrand(texCoord,visibility);return;}
    if(Mode>9.5){fragColor=sourceProjectileLit(texCoord,visibility);return;}
    if(Mode>8.5){fragColor=sourceProjectileVoidCore(texCoord,visibility);return;}
    if(Mode>4.5){fragColor=sourceProjectileRibbon(texCoord,visibility,int(Mode));return;}
    if(Mode>3.5){fragColor=sourceProjectileKinetic(texCoord,visibility);return;}
    if(Mode>2.5){fragColor=sourceProjectileStasis(texCoord,visibility);return;}
    // These textures retain original sRGB formats/mips/sampler. The extra
    // 2.2 exponent below is present in source PS; it is not an sRGB substitute.
    float mask;
    vec3 colour;
    if(Mode<1.5){
        vec2 noise=texture(SourceMask,texCoord).xy;
        vec2 uv=(texCoord+noise*Control.w)*UVTransform.xy+UVTransform.zw;
        mask=pow(max(texture(Sampler0,uv).r,0),2.20000005)*texture(SourceShape,texCoord).r;
        mask=clamp(mask*Control.y+Control.z,0,1);
        colour=Tint*Control.x;
    }else{
        float a=pow(max(texture(Sampler0,texCoord*MaskTransform.xy+MaskTransform.zw).r,0),2.20000005);
        float b=texture(SourceMask,texCoord*UVTransform.xy+UVTransform.zw).r;
        mask=pow(max(a*b,0),MaskExponent)*Control.y+Control.z;
        mask=clamp(mask*clamp((texCoord.x-.800000012)*.416666657,0,1),0,1);
        float dark=1-pow(max(.00100000005,Control.w),2.20000005);
        colour=Tint*max(0,dark/max(.00000999999975,dark))*Control.x;
    }
    if(mask<.000001)discard;
    float alpha=clamp(mask*visibility,0,1);
    // Native ONE / INV_SRC_ALPHA. MC supplies neutral exposure/atmosphere;
    // actual world depth remains active, original soft-depth is unsupported.
    fragColor=vec4(colour*alpha,alpha);
}
