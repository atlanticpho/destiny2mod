// Exact 80C3601C / PS 80C31147 core. No intrinsic textures or samplers.
// Inputs are native VS varyings, not a newly chosen MC particle shape/color.
// Neutral MC scene adapter: exposure and color scale=1, volumetric fog=0.
// softIntersection=1 for documented hard MC depth; source soft depth below.
float d2ShieldRibbonSoftDepth(float sceneLinearDepth, float sourceClipW) {
    return clamp(2.0 * (sceneLinearDepth - sourceClipW), 0.0, 1.0);
}
vec4 d2ShieldRibbonMaterial(vec4 sourceV0, vec3 sourceColor,
                           float sourceFade, float sourceOpacity,
                           float softIntersection) {
    float side = sourceV0.y;
    float edge0 = clamp(abs(side) * -5.71428585 + 1.5, 0.0, 1.0);
    float edge1 = clamp(abs(side - 1.0) * -5.71428585 + 1.5, 0.0, 1.0);
    float middle = max(0.0, 1.0 - 2.0 * abs(side - 0.5));
    float across = middle * clamp(middle * 0.1 + edge0 + edge1, 0.0, 1.0);
    float longitudinal = exp2(10.0 * log2(clamp(0.5 * (sourceV0.x - 0.5), 0.0, 1.0)));
    float rawAlpha = clamp(sourceOpacity * across * longitudinal, 0.0, 1.0);
    // Source tests raw shape before multiplying source visibility.
    if (rawAlpha - 9.99999997e-7 < 0.0) discard;
    float alpha = clamp(sourceV0.z * rawAlpha, 0.0, 1.0);
    float remaining = 1.0 - exp2(2.20000005 * log2(max(0.00100000005, sourceFade)));
    float colorScale = max(0.0, remaining / max(9.99999975e-6, remaining));
    alpha *= softIntersection;
    return vec4(sourceColor * colorScale * 5.0 * alpha, alpha); // HDR5, premultiplied
}
