// Original six-vec4 beam core pixel family. MC supplies world endpoints and
// neutral native atmosphere/exposure; hard scene depth remains in GL state.
// Sampler0 is the original texture with its SRGB flag, wrap and native mips.
vec4 sourceBeamCore(vec2 sourceUV, vec3 viewDelta, vec3 tint,
                    vec4 control, vec4 uvTransform, float maskMix) {
    float distanceFade = clamp(length(viewDelta) * 0.288991988 - 0.155968994, 0.0, 1.0);
    float mask = texture(Sampler0, sourceUV * uvTransform.xy + uvTransform.zw).r;
    mask = clamp(mix(maskMix, mask, distanceFade) * control.z + control.y, 0.0, 1.0);
    if (mask < 0.000001) discard;
    float coverage = clamp(control.x * mask, 0.0, 1.0);
    return vec4(tint * control.w * coverage, 0.0);
}
