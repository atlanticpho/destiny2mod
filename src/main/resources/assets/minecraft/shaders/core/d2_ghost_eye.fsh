#version 150

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;
uniform vec2 Parallax;
uniform vec4 NearColour;
uniform vec4 SurfaceColour;
uniform vec4 FarColour;
uniform float LayerMix;
uniform float FogStart;
uniform float FogEnd;
in vec2 uv;
in vec3 eyePosition;
in vec3 eyeNormal;
in vec3 eyeTangent;
in vec3 eyeBitangent;
in float eyeClosure;
out vec4 fragColor;

float sourceMask(vec2 coord) {
    // Native sampler s4 (80CF64E6) has a black border, not repeat. The
    // extracted mask's entire outer texel row/column is zero, so this guard
    // preserves its bilinear border without changing shared MC sampler state.
    if (any(lessThan(coord, vec2(0.0))) || any(greaterThan(coord, vec2(1.0)))) return 0.0;
    return texture(Sampler0, coord).r;
}

void main() {
    // Original 80CF64DF / PS 80CF64E1: three t6 samples, tangent-space
    // perspective offset and cb0[13..18] colour blend. Source TBN already
    // passes through the rigid skin and the D2-to-Minecraft axis transform.
    vec3 view = normalize(-eyePosition);
    float normalView = dot(view, eyeNormal);
    if (normalView <= 0.0001) discard;
    vec2 offset = vec2(dot(view, eyeTangent), dot(view, eyeBitangent)) / normalView;
    // Exporter flips V once; flip the parallax displacement the same way.
    offset.y = -offset.y;
    float nearMask = sourceMask(uv - Parallax.x * offset);
    float baseMask = sourceMask(uv);
    float farMask = sourceMask(uv - Parallax.y * offset);
    vec4 nativeColour = nearMask * NearColour + mix(baseMask * SurfaceColour, farMask * FarColour, LayerMix);
    // Native t4/t5 comparisons select black/white cb0[8]/[9]. t4's threshold
    // consumes the original C9759679 scalar track; t5 retains source cb0[11]=0.
    float lid = eyeClosure >= texture(Sampler1, uv).r ? 0.0 : 1.0;
    lid *= 0.0 >= texture(Sampler2, uv).r ? 0.0 : 1.0;
    nativeColour.rgb *= lid;
    // External exposure remains neutral. Gamma and distance fog are
    // explicit MC adapters, not the original game's HDR composition/Bloom.
    vec3 colour = pow(clamp(nativeColour.rgb * nativeColour.a, 0.0, 1.0), vec3(1.0 / 2.2));
    float visibility = 1.0 - smoothstep(FogStart, max(FogStart + 0.0001, FogEnd), length(eyePosition));
    colour *= visibility;
    fragColor = vec4(colour, max(colour.r, max(colour.g, colour.b)));
}
