// Original additive outer beams. Visibility/depth/exposure are passed by the
// source contract or explicitly adapted by MC, not hardcoded weapon colours.
vec4 sourceBeamOuter(vec2 uv,vec3 delta,vec3 tint,vec4 control,vec4 uvTransform,
                     vec4 maskTransform,float maskMix,int mode,float phase){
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
