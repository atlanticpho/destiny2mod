// Preserve the bound source sampler's derivatives, anisotropic tap footprint,
// address modes, sRGB conversion and bias. GL's implicit fractional mip blend
// can quantize weights differently from D3D11; blend integer samples ourselves.
// Query .y includes the sampler bias and retains the unclamped source lambda.
vec4 sourceHardwareMip(sampler2D image,vec2 uv){
    float lambda=textureQueryLOD(image,uv).y;
    vec4 lo=texture(image,uv,floor(lambda)-lambda);
    vec4 hi=texture(image,uv,ceil(lambda)-lambda);
    return mix(lo,hi,fract(lambda));
}
