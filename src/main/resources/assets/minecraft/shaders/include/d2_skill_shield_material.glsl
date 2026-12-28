// Exact material 80C36015 / Pixel shader 80C3113E.
// Sampler objects own original wrap, trilinear filtering, mip bias -0.5.
// NativeNoise1 MUST be hardware sRGB; NativeNoise0 linear. Never bias twice.
uniform sampler2D NativeNoise0;
uniform sampler2D NativeNoise1;
uniform vec4 SourceCb10; // Generic[1] from source material TFX; supplied by owner.
uniform vec4 SourceCb11; // Generic[2] from source material TFX; supplied by owner.
const vec3 SourceColor100 = vec3(0.32689324, 0.20437221, 0.6962496);
const float SourceWarp103 = 0.1;
const float SourceAlphaExponent110 = 3.0;
// Exposure cb13[1].x/w=1, cb8[7].xyz=1; scene fog contribution=0.
// These are declared MC scene adapters, not recovered Destiny scene inputs.
vec4 d2ShieldMaterial(vec3 v0) {
    vec2 flow = texture(NativeNoise0, v0.xy * SourceCb11.xy + SourceCb11.zw).xy;
    vec2 warped = v0.xy + (flow - vec2(0.5)) * SourceWarp103;
    vec3 noise = clamp(texture(NativeNoise1, warped * SourceCb10.xy + SourceCb10.zw).xyz
                       * 0.75 + vec3(0.25), 0.0, 1.0);
    float radial = clamp(length(warped - vec2(0.5)) * -2.5 + 1.25, 0.0, 1.0);
    // Preserve source log2/exp2 order and edge discard; do not replace shape.
    radial = min(1.0, exp2(SourceAlphaExponent110 * log2(radial)));
    if (radial * 0.400000006 - 9.99999997e-7 < 0.0) discard;
    float alpha = clamp(v0.z * (0.400000006 * radial), 0.0, 1.0);
    float colorRadius = clamp(length(v0.xy - vec2(0.5)) * 5.78034687 - 0.393063992, 0.0, 1.0);
    vec3 color = SourceColor100 + colorRadius * vec3(-0.233869001, -0.130364001, -0.225270003);
    color = max(vec3(0.0), (color * noise - vec3(2.51188652e-7)) * 1.00000024);
    return vec4(color * 10.0 * alpha, alpha); // source HDR10, premultiplied.
}
