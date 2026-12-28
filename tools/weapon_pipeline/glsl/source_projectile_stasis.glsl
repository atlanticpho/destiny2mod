// Admitted source PS e98d372b76e88697b8464930bc5c3239472b3d81d8794707811a7b6d6d673ecc.
// Add uniforms vec4 SourceAtlas=(scale.xy,step.xy), float SourceAtlasCount.
// Sampler0=original sRGB colour, SourceMask=mask atlas, SourceShape=noise RG.
// Control=(neutral ambient intensity, native mask gain, atlas phase, noise).
// UVTransform=noise UV, MaskTransform=colour UV, Tint=source fixed colour.
// Neutral scene SH white, exposure 1, fog 0, hard depth; not original full MRT.
vec4 sourceProjectileStasis(vec2 uv, float visible) {
    vec2 noise = texture(SourceShape, uv * UVTransform.xy + UVTransform.zw).xy;
    vec2 maskUv = (uv + (noise - vec2(0.5)) * Control.w) * SourceAtlas.xy
        + floor(SourceAtlasCount * Control.z) * SourceAtlas.zw;
    float mask = clamp(pow(max(texture(SourceMask, maskUv).r, 0.0), 2.20000005) * Control.y, 0.0, 1.0);
    if (mask < 0.000001) discard;
    vec3 colour = clamp(texture(Sampler0, uv * MaskTransform.xy + MaskTransform.zw).rgb * 0.5 + 0.25, 0.0, 1.0);
    colour = max((colour - vec3(2.51188652e-7)) * 1.00000024, vec3(0.0)) * Tint * Control.x;
    float alpha = clamp(mask * visible, 0.0, 1.0);
    return vec4(colour * alpha, alpha);
}
