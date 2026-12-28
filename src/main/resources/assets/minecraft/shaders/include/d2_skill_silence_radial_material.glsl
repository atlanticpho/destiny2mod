// Original 80C31EB1 core, from pinned PS DXBC. No intrinsic textures.
// SceneColorScale/Exposure/Emissive and soft depth are explicit scene inputs.
vec4 d2SilenceRadial(vec2 uv, float visibility, float opacity,
                      float sourceClipW, float sceneLinearDepth,
                      vec3 sceneColorScale, float exposure, float emissive) {
    float radial = max(0.0, 1.0-length(uv*2.0-1.0));
    float rawAlpha = clamp(opacity*radial,0.0,1.0);
    if(rawAlpha < 9.99999997e-7) discard;
    float alpha = clamp(visibility*rawAlpha,0.0,1.0);
    float signal = max(0.0,(radial-2.51188652e-7)*1.00000024);
    vec3 rgb = signal*exposure*emissive*sceneColorScale*vec3(0.131999999,0.243864,1.0);
    float surface = sourceClipW+0.5*(1.0-radial);
    float span = 0.5*(2.0-radial);
    alpha *= clamp((sceneLinearDepth-surface)/span,0.0,1.0);
    return vec4(rgb*alpha,alpha);
}
