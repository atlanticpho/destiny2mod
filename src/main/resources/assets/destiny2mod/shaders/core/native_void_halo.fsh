#version 150
// 80C3793F, t0 and the two animated UV rows carried by v6 and v5.
uniform sampler2D Surface;
uniform vec4 SurfaceUV;
uniform vec4 WarpUV;
uniform vec4 Params;
uniform vec4 Tint;
in vec2 uv;
out vec4 fragColor;
void main() {
    vec2 st = vec2(dot(SurfaceUV.xyz, vec3(uv,1.0)), dot(WarpUV.xyz, vec3(uv,1.0)));
    vec2 noise = texture(Surface, st).rg - 0.5;
    vec2 p = uv - 0.5;
    float r = length(p + noise * Params.x);
    float mask = pow(min(5.025126 * r, 1.0), 4.0);
    float a = clamp(pow(clamp(1.25 - 2.5 * r, 0.0, 1.0), 3.0) * Params.w, 0.0, 1.0);
    vec3 rgb = max((Tint.rgb * mask - 2.5118865e-7) * 1.0000002, vec3(0.0));
    if (a < 0.000001) discard;
    vec3 encoded = mix(12.92 * rgb, 1.055 * pow(rgb, vec3(1.0 / 2.4)) - 0.055,
                       greaterThan(rgb, vec3(0.0031308)));
    fragColor = vec4(encoded * a, a);
}
