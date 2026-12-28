#version 150
#moj_import <light.glsl>
#moj_import <fog.glsl>

uniform sampler2D Sampler0;
uniform sampler2D ControlMap;
uniform sampler2D NormalMap;
uniform vec3 Light0_Direction;
uniform vec3 Light1_Direction;
uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
in vec3 surfacePosition;
in vec3 surfaceNormal;
in vec3 lighting;
in vec2 uv;
in float distanceToEye;
out vec4 fragColor;

float peak(vec3 c) { return max(c.r, max(c.g, c.b)); }
vec3 linearRGB(vec3 x) {
    return mix(pow((x + 0.055) / 1.055, vec3(2.4)), x / 12.92, lessThanEqual(x, vec3(0.04045)));
}
vec3 displayRGB(vec3 x) {
    return mix(1.055 * pow(x, vec3(1.0 / 2.4)) - 0.055, x * 12.92, lessThanEqual(x, vec3(0.0031308)));
}

// The rigid mesh stores positions, normals and UVs. Recover the signed
// tangent frame in the same posed space MC uses for entity lights.
vec3 mappedNormal(vec2 xy) {
    vec3 n = normalize(surfaceNormal);
    vec2 a = dFdx(uv), b = dFdy(uv);
    vec3 x = dFdx(surfacePosition), y = dFdy(surfacePosition);
    float hand = sign(a.x*b.y - a.y*b.x);
    vec3 t = (x*b.y - y*a.y) * hand;
    vec3 v = (y*a.x - x*b.x) * hand;
    t -= n * dot(n,t);
    if (dot(t,t) < 1e-20) return n;
    t = normalize(t);
    vec3 bitangent = cross(n,t);
    bitangent *= sign(dot(bitangent,v));
    return normalize(t*xy.x + bitangent*xy.y + n*sqrt(max(0.0,1.0-dot(xy,xy))));
}
void main() {
    // 80C333C7 / 80C37475, cb0[2..4]. Only slot zero is sRGB.
    vec3 albedo = linearRGB(texture(Sampler0,uv).rgb);
    vec3 emission = texture(ControlMap,uv).a * 2.0 * vec3(0.04000002,0.22315773,0.9925332);
    vec3 n = mappedNormal(texture(NormalMap,uv).rg * 1.9921875 - 1.0);
    vec3 diffuse = albedo * (1.0 - clamp(peak(albedo + emission) - 1.0, 0.0, 1.0));
    float scale = max(1.0,peak(diffuse + emission));
    // MC forward lighting in place of the deferred light pass.
    vec3 light = minecraft_mix_light(Light0_Direction,Light1_Direction,n,vec4(lighting,1.0)).rgb;
    // MC lighting bridge. The 80A5BABC energy colour lights the diffuse
    // term in linear space. Keep 80C333C7 emission and mapped detail.
    vec3 energy = vec3(0.719,0.496,4.98)/4.98;
    float edge = 1.0-clamp(abs(dot(n,normalize(surfacePosition))),0.0,1.0);
    vec3 rgb = displayRGB((diffuse * linearRGB(light) * energy + emission
                         + energy * edge * edge * texture(ControlMap,uv).r) / scale);
    fragColor = linear_fog(vec4(rgb,1.0) * ColorModulator,distanceToEye,FogStart,FogEnd,FogColor);
}
