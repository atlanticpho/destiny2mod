#version 150
// 80C37938. Open-space branch with no external scene illumination.
uniform sampler2D Surface;
uniform sampler2D Ramp;
uniform vec4 EmissionScale;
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
    float radius2 = dot(p,p);
    vec2 flow = uv - p * (100.0 * radius2 * radius2);
    vec2 w = flow.yx + EmissionScale.yx;
    w -= roundEven(w);
    w *= 8.0 - 16.0 * abs(w);
    w *= 0.775 + 0.225 * abs(w);
    float c = texture(Ramp, flow + 0.1 * w).r;
    float textureMask = c <= 0.04045 ? c / 12.92 : pow((c + 0.055) / 1.055, 2.4);
    float r = length(p + noise * 0.1);
    float edge = pow(clamp(1.25 - 2.5 * r, 0.0, 1.0), 3.0);
    float gap = clamp(r * Params.x + Params.y, 0.0, 1.0);
    float a = clamp(edge * textureMask * gap * gap * Params.w, 0.0, 1.0);
    float brightness = pow(max(1.0 - 1.70068 * sqrt(radius2), 0.0), 4.0);
    vec3 rgb = max((Tint.rgb * brightness - 2.5118865e-7) * 1.0000002, vec3(0.0)) * Params.z;
    if (a < 0.000001) discard;
    vec3 encoded = mix(12.92 * rgb, 1.055 * pow(rgb, vec3(1.0 / 2.4)) - 0.055,
                       greaterThan(rgb, vec3(0.0031308)));
    fragColor = vec4(encoded * a, a);
}
