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
