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
        mask=min(1,pow(max(mask,0),MaskExponent)*clamp((coord.x-.5)*2,0,1));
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
