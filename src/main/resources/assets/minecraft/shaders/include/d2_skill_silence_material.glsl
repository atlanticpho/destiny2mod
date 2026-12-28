struct D2SilenceInput {
    vec4 uvAlphaClip; // original PS v0: uv, VS visibility, clip.w
    vec4 warpTransform; // original PS v3 = VS input v0
    vec4 colorTransform; // original PS v4 = VS input v1
    float warpStrength; // original PS v6.w = VS input v6.y
    float atlasPhase; // original PS v7.y = VS input v6.z
    float opacity; // original PS v8.x = VS input v7.y
    float tint; // original PS v8.y = VS input v7.z
    vec3 normal; // normalized original PS v1 (source VS curved billboard normal)
};
struct D2SilenceScene {
    vec3 irradiance; // original max(0, SH probe dot(normal,1)); MC LIVE sky/block adapter
    vec3 directColor; // source cb0[120].xyz
    vec3 directDirection; // source cb0[121].xyz
    float directPower; // pow(max(1e-4,cb8[6].w^2),cb0[123].x)
    float occlusion; // source mix(1,t19 sample,probeBlend)
    vec3 colorScale; // source cb8[7].xyz
    float exposure; // source cb13[1].x
    vec3 depthLayers; // source t10.x,y,w: two LINEAR depths and coverage
    float depthCoverageScale; // source cb2[5].x
    vec3 fogAdd; // already composed source volumetric + atmospheric scene term
    float fogTransmittance; // source volumetric t20/21 transmittance
};
struct D2SilenceMrt { vec4 target0; vec4 target1; vec4 target2; vec4 target3; };
uniform sampler2D NativeSilenceColor0; // 80D8A475, HARDWARE sRGB, 10 original mips
uniform sampler2D NativeSilenceAtlas1; // 80D8A3E4, linear, 11 original mips
uniform sampler2D NativeSilenceWarp2; // 80A683A8, linear, 8 original mips
// All three use source s1 = material sampler0: repeat, trilinear, mip bias -.5.
// Sampler objects install that bias; do not add shader bias a second time.
vec3 d2SilenceLighting(vec3 normal,D2SilenceScene scene){
    float directional=clamp(dot(scene.directDirection,normalize(normal)),0.0,1.0);
    return directional * scene.directColor * scene.directPower * scene.occlusion
           * 0.318309873 + scene.irradiance;
}
D2SilenceMrt d2SilenceMaterial(D2SilenceInput source,D2SilenceScene scene) {
    vec2 uv=source.uvAlphaClip.xy;
    vec2 warp=texture(NativeSilenceWarp2,uv*source.warpTransform.xy+source.warpTransform.zw).xy;
    vec2 warped=warp*source.warpStrength+uv-source.warpStrength*vec2(0.5);
    float frame=floor(3*source.atlasPhase);
    vec2 atlasUv=warped*vec2(0.5,0.5)+frame*vec2(0.5,0.25);
    float mask=texture(NativeSilenceAtlas1,atlasUv).x;
    mask=clamp(source.opacity*exp2(2.20000005*log2(mask)),0.0,1.0);
    if(mask-9.99999997e-7<0.0)discard;
    vec3 color=texture(NativeSilenceColor0,uv*source.colorTransform.xy+source.colorTransform.zw).xyz;
    color=clamp(color*0.5+vec3(0.25),0.0,1.0);
    color=max(vec3(0.0),(color-vec3(2.51188652e-7))*1.00000024);
    // Preserve BOTH source tint multiplies, including the blue lane.
    color*=vec3(source.tint,source.tint,1.0);
    color*=vec3(0.379447013,0.459421009,source.tint);
    vec3 lighting=d2SilenceLighting(source.normal,scene);
    vec3 lit=color*lighting;
    lit*=scene.exposure;
    lit*=scene.colorScale;
    lit=lit*scene.fogTransmittance+scene.fogAdd;
    float alpha=clamp(source.uvAlphaClip.z*mask,0.0,1.0);
    vec2 covered=vec2(1.0)-clamp((scene.depthLayers.xy-source.uvAlphaClip.ww)*0.333333343,0.0,1.0);
    float coverage=scene.depthCoverageScale*(scene.depthLayers.z-1.0)+1.0;
    float split=coverage*(covered.x-covered.y)+covered.y;
    float alpha0=(1.0-split)*alpha,alpha1=(1.0-covered.y)*alpha;
    return D2SilenceMrt(vec4(lit*alpha0,alpha0),vec4(lit*alpha1,alpha1),vec4(alpha0),vec4(alpha1));
}
