// Latest original PS math. Native exposure/ambient/atmosphere are neutral;
// Minecraft supplies hard scene depth. Derivatives and authored mips survive.
vec4 sourceTraceRound(vec4 mask,vec3 color,vec4 control){
    float coverage=clamp(pow(mask.r,2.2)*control.y+control.z,0.0,1.0);
    if(coverage<0.000001)discard;
    return vec4(color*control.x*clamp(control.w*coverage,0.0,1.0),0.0);
}
vec4 sourceTraceNeedle(vec4 mask,vec3 color,vec4 control){
    vec2 linearMask=pow(mask.ra,vec2(2.2));
    float radiance=max(0.0,(linearMask.x-2.51188652e-7)*1.00000024);
    float coverage=clamp(control.y*linearMask.y,0.0,1.0);
    if(radiance*coverage<0.000001)discard;
    return vec4(color*radiance*control.x*clamp(control.w*coverage,0.0,1.0),0.0);
}
vec4 sourceTraceNoise(vec4 mask,vec2 uv,vec4 noiseUniform,vec3 color,vec4 control){
    vec4 noise=fract(uv.xyxy*noiseUniform+uv.yxyx);
    float grain=fract(dot(noise*noise,vec4(251.0)))*0.1;
    float linearMask=pow(mask.r,2.2);
    float coverage=clamp((linearMask*2.0+grain)*control.y+control.z,0.0,1.0);
    float radiance=max(0.0,(linearMask-2.51188652e-7)*1.00000024);
    if(radiance*coverage<0.000001)discard;
    return vec4(color*radiance*2.0*clamp(control.w*coverage,0.0,1.0),0.0);
}
vec4 sourceTraceHalo(vec2 uv,vec3 color,vec4 control,vec4 colorUV,vec4 noiseUV,vec4 parameters){
    vec2 wave=uv.yx*0.05+parameters.yz;
    wave-=roundEven(wave);
    wave*=8.0-16.0*abs(wave);
    wave*=0.775+0.225*abs(wave);
    float mask=clamp(pow(texture(SourceMaskAtlas,uv+wave*0.05).r,2.2)*control.y,0.0,1.0);
    if(mask<0.000001)discard;
    vec2 noise=texture(SourceMaskNoise,uv*noiseUV.xy+noiseUV.zw).xy;
    vec2 colourUV=(uv+parameters.x*(noise-0.5))*colorUV.xy+colorUV.zw;
    float threshold=pow(max(0.001,parameters.w),2.2);
    vec3 radiance=max(vec3(0),(texture(Sampler0,colourUV).rgb-threshold)/max(0.00001,1.0-threshold));
    float coverage=clamp(control.w*mask,0.0,1.0);
    return vec4(radiance*color*control.x*coverage,coverage);
}
vec4 sourceTracePalette(vec2 uv,vec3 color,vec4 control,vec4 parameters,vec4 atlas,float count){
    vec2 noise=texture(SourceMaskNoise,uv*0.02).xy;
    float scalar=texture(Sampler0,uv+parameters.x*(noise-0.5)).r;
    vec3 radiance=texture(SourceTracePalette,vec2(scalar,parameters.y)).rgb;
    float threshold=pow(max(0.001,parameters.w),2.2);
    radiance=max(vec3(0),(radiance-threshold)/max(0.00001,1.0-threshold));
    vec2 maskUV=uv*atlas.xy+floor(count*parameters.z)*atlas.zw;
    float mask=clamp(texture(SourceMaskAtlas,maskUV).r*control.y+control.z,0.0,1.0);
    if(all(lessThan(radiance*mask,vec3(0.000001))))discard;
    return vec4(radiance*color*control.x*clamp(control.w*mask,0.0,1.0),0.0);
}
vec4 sourceTraceAxis(vec2 uv,vec3 color,vec4 control,vec4 parameters,vec4 atlas,float count){
    vec2 maskUV=uv*atlas.xy+floor(count*parameters.x)*atlas.zw;
    float mask=clamp(pow(texture(Sampler0,maskUV).r,parameters.y)*control.y+control.z,0.0,1.0);
    if(mask<0.000001)discard;
    float coverage=clamp(control.w*mask,0.0,1.0);
    return vec4(color*control.x*coverage,coverage);
}
