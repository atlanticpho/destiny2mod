#version 150
// 80C37945, open-space path with MC exposure.
uniform sampler2D Surface;
uniform vec4 SurfaceUV;
uniform vec4 Params;
uniform vec4 Tint;
in vec2 uv;
in vec3 surfaceNormal;
in vec3 toEye;
out vec4 fragColor;
void main() {
    float n = dot(normalize(surfaceNormal), normalize(toEye));
    float view = clamp(n * n * 2.544529 - 0.615776, 0.0, 1.0);
    float band = max(1.0 - abs(uv.y - 0.5) * 2.0, 0.0);
    float texel = texture(Surface, uv * SurfaceUV.xy + SurfaceUV.zw).r;
    float mask = clamp(texel * Params.x + Params.y, 0.0, 1.0);
    float a = clamp(view * view * band * mask * Params.w, 0.0, 1.0);
    if (a < 0.000001) discard;
    vec3 rgb = max((Tint.rgb - 2.5118865e-7) * 1.0000002, vec3(0.0)) * 120.0;
    vec3 encoded = mix(12.92 * rgb, 1.055 * pow(rgb, vec3(1.0 / 2.4)) - 0.055,
                       greaterThan(rgb, vec3(0.0031308)));
    fragColor = vec4(encoded * a, a);
}
