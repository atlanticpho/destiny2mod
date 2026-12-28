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
