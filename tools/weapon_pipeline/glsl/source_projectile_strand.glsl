// Exact admitted 80A6CA55 PS. Source sampler1 is clamp, linear / point mip.
// NativeMipTexture supplies hardware filter20 and the original -.5 LOD bias.
// Requires
// sourceViewVector and actual SourceViewportWidth from the MC scene bridge.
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
