#version 150
// 80C36B54 and 80C36B07, unobscured color target. No native scene buffers.
uniform sampler2D Surface;
uniform sampler2D Ramp;
uniform sampler2D Warp;
uniform vec4 SurfaceUV;
uniform vec4 WarpUV;
uniform vec4 Params;
uniform vec4 EmissionScale;
in vec2 uv;
in float visibility;
out vec4 fragColor;
void main() {
    vec2 warp = texture(Warp, uv * WarpUV.xy + WarpUV.zw).rg;
    vec2 st = (uv + (warp - 0.5) * Params.x) * SurfaceUV.xy + SurfaceUV.zw;
    float c = texture(Ramp, st).r;
    float noise = c <= 0.04045 ? c / 12.92 : pow((c + 0.055) / 1.055, 2.4);
    float a = clamp(texture(Surface, uv).r * noise * Params.w - Params.y, 0.0, 1.0) * visibility;
    if (a < 0.000001) discard;
    // Source gain with MC unit exposure. Encode straight RGB before premultiplication.
    vec3 rgb = max(EmissionScale.rgb * 10.0, vec3(0.0));
    vec3 encoded = mix(12.92 * rgb, 1.055 * pow(rgb, vec3(1.0 / 2.4)) - 0.055,
                       greaterThan(rgb, vec3(0.0031308)));
    fragColor = vec4(encoded * a, a);
}
