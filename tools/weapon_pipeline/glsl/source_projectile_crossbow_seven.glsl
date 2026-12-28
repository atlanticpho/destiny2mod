// Material-owned prefix of exact 80A6C7F7 PS (full pair pinned by converter).
// The caller must supply actual/declaratively adapted depth and scene lighting.
// This is not an admitted runtime mode and supplies no default birth frame.
vec4 sourceCrossbowSevenMaterialCore(vec2 coord,vec4 sourceUV,vec3 sourceTint,
    float sourceMaskPower,float sourceRadiance,float sourcePathDistance,
    float sourceVisibility,float actualSoftIntersection){
    vec2 uv=coord*sourceUV.xy+sourceUV.zw;
    float mask=texture(SourceMask,uv).r;
    mask=exp2(log2(mask)*2.20000005);
    // DXBC sample r0.y, ..., t0.yxzw: destination Y selects source R.
    mask*=texture(Sampler0,coord).r;
    mask=exp2(log2(mask)*sourceMaskPower);
    mask=min(clamp(sourcePathDistance*2.0,0.0,1.0)*mask,1.0);
    if(mask<.000001)discard;
    float alpha=clamp(mask*sourceVisibility,0.0,1.0)*actualSoftIntersection;
    return vec4(sourceTint*sourceRadiance*alpha,alpha);
}
