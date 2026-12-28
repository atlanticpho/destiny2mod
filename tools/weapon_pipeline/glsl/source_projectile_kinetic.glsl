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
