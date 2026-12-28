#version 150

// 采样器约定：Sampler0=主贴图、Sampler1=Overlay（MC 占用）、Sampler2=Lightmap（MC 占用）
//             Sampler3=法线、Sampler4=粗糙度、Sampler5=金属度
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;
uniform sampler2D Sampler3;
uniform sampler2D Sampler4;
uniform sampler2D Sampler5;

uniform vec4 ColorModulator;
uniform vec3 Light0_Direction;
uniform vec3 Light1_Direction;
uniform float LabPbrNormal;

in vec4 vertexColor;
in vec2 texCoord0;
in vec2 texCoord2;
in vec3 normal;
in vec3 modelPos;

out vec4 fragColor;

// 管线诊断开关：置 1 时输出纯色（品红）验证顶点/矩阵/绑定连通性，排查完改回 0。
#define MAGENTA_DEBUG 0

void main() {
#if MAGENTA_DEBUG
    fragColor = vec4(1.0, 0.2, 0.8, 1.0) * vertexColor * ColorModulator;
    return;
#endif

    vec4 albedo = texture(Sampler0, texCoord0);
    if (albedo.a < 0.1) {
        discard;
    }

    vec3 N = normalize(normal);

    // TBN in MODEL space via modelPos derivatives.
    // modelPos / normal / Light0_Direction are all in the same space,
    // so the perturbed normal stays consistent with the vanilla entity lighting setup.
    vec3 dpdx = dFdx(modelPos);
    vec3 dpdy = dFdy(modelPos);
    vec2 dstdx = dFdx(texCoord0);
    vec2 dstdy = dFdy(texCoord0);
    vec3 T = dpdx * dstdy.y - dpdy * dstdx.y;
    if (dot(T, T) < 1e-12) {
        T = abs(N.y) < 0.99 ? normalize(cross(vec3(0.0, 1.0, 0.0), N)) : vec3(1.0, 0.0, 0.0);
    }
    T = normalize(T);
    vec3 B = normalize(cross(N, T));
    mat3 tbn = mat3(T, B, N);

    vec3 packedNormal = texture(Sampler3, texCoord0).rgb;
    vec2 normalXY = packedNormal.rg * 2.0 - 1.0;
    // LabPBR B contains AO, not Z. Older unlabelled XYZ textures keep their original decode.
    vec3 tangentNormal = LabPbrNormal > 0.5
        ? vec3(normalXY, sqrt(max(0.0, 1.0 - dot(normalXY, normalXY))))
        : packedNormal * 2.0 - 1.0;
    float ao = LabPbrNormal > 0.5 ? packedNormal.b : 1.0;
    vec3 nrm = normalize(tbn * tangentNormal);

    // metalness workflow
    float metal = clamp(texture(Sampler5, texCoord0).r, 0.0, 1.0);
    float rough = clamp(texture(Sampler4, texCoord0).r, 0.05, 1.0);
    vec3 F0 = mix(vec3(0.04), albedo.rgb, metal);

    float d0 = max(dot(nrm, Light0_Direction), 0.0);
    float d1 = max(dot(nrm, Light1_Direction), 0.0);
    float lightAccum = min(1.0, (d0 + d1) * 0.6 + 0.4 * ao);
    vec3 lightmap = texture(Sampler2, texCoord2).rgb;
    vec3 diffuse = albedo.rgb * (1.0 - metal) * lightmap * lightAccum;

    // specular tied to both light directions (no view-dependent term):
    // surfaces facing the light get a highlight; direction-light fallback term
    // (envTerm) keeps metal parts from ever going fully black.
    float facing = max(d0 * 0.6 + d1 * 0.4, 0.0);
    float shininess = mix(64.0, 8.0, rough);
    float specStrength = mix((1.0 - rough) * 0.4, 1.2 - rough * 0.7, metal);
    float specTerm = pow(facing, shininess * 0.5) * specStrength;
    float envTerm = 0.25 * ao;
    vec3 spec = F0 * (envTerm + specTerm) * lightmap;

    fragColor = vec4(diffuse + spec, albedo.a) * vertexColor * ColorModulator;
}
