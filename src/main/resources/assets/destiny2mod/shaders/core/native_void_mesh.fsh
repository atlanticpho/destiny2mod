#version 150
// Common live color path of 80C32187, 80C3218C and 80C328E6, paired with their
// respective VS output layouts in export_void_mesh_layers.py.
uniform sampler2D Surface;
uniform sampler2D Ramp;
uniform sampler2D Warp;
uniform vec4 SurfaceUV;
uniform vec4 WarpUV;
uniform vec4 Params;
uniform vec4 EmissionScale;
uniform vec4 Tint;
uniform vec4 Slope;
in vec2 uv;
in vec3 surfaceNormal;
in vec3 toEye;
out vec4 fragColor;
vec3 linearRGB(vec3 c) {
    return mix(c / 12.92, pow((c + 0.055) / 1.055, vec3(2.4)), greaterThan(c, vec3(0.04045)));
}
void main() {
    vec2 d = texture(Warp, uv * WarpUV.xy + WarpUV.zw).xy;
    vec2 st = (uv + (d - 0.5) * Params.x) * SurfaceUV.xy + SurfaceUV.zw;
    vec4 surface = texture(Surface, st);
    float x = linearRGB(surface.rgb).r;
    float n = min(abs(dot(normalize(surfaceNormal), normalize(toEye))), 1.0);
    // 80C3218C reads t0.a (the exported surface has alpha 1), and its
    // cb0[101] + slope * rim also modulates alpha. The two core programs
    // instead use the squared view cosine for coverage and constant alpha.
    float grazing = (1.0 - n) * (1.0 - n);
    float rim = Slope.a > 0.0
        ? clamp(-2.65216804 * (1.0 - grazing) + 2.50629902, 0.0, 1.0)
        : min(6.79578686 * grazing, 1.0);
    vec4 color = Tint + Slope * rim;
    float coverage = Slope.a > 0.0 ? surface.a
        : clamp(n * n * 1.56054902 - 0.26248401, 0.0, 1.0);
    float opacity = clamp(coverage * Params.w, 0.0, 1.0) * color.a;
    // MC uses its normal depth test. Open-space branch of t10, visibility
    // and exposure from the native t20/t21 and scene buffers are not present.
    vec3 ramp = linearRGB(texture(Ramp, vec2(x, Params.y)).rgb);
    float cutoff = pow(max(Params.z, 0.001), 2.2);
    vec3 light = max((ramp - cutoff) / max(1.0 - cutoff, 0.00001), vec3(0.0));
    if (all(lessThan(light * opacity, vec3(0.000001)))) discard;
    vec3 rgb = color.rgb * light * EmissionScale.rgb * opacity;
    // Encode source-linear color for MC's LDR additive framebuffer.
    fragColor = vec4(mix(12.92 * rgb, 1.055 * pow(rgb, vec3(1.0 / 2.4)) - 0.055,
                         greaterThan(rgb, vec3(0.0031308))), 0.0);
}
