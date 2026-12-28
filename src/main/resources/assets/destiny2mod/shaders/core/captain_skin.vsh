#version 150

#moj_import <light.glsl>
#moj_import <fog.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in vec3 Normal;
in ivec2 UV1;
in ivec2 UV2;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform int FogShape;
uniform vec3 Light0_Direction;
uniform vec3 Light1_Direction;

// Joint indices use normalized RGBA8. UV1 and UV2 carry four positive signed-short weights.
uniform vec4 BoneRows[228];
uniform ivec4 LightOverlay;
out float vertexDistance;
out vec4 vertexColor;
out vec4 lightMapColor;
out vec4 overlayColor;
out vec2 texCoord0;

mat3x4 bone(int slot) {
    int j = slot * 3;
    return mat3x4(BoneRows[j], BoneRows[j+1], BoneRows[j+2]);
}

void main() {
    ivec4 slots = ivec4(Color * 255.0 + 0.5);
    mat3x4 transform = bone(slots.x);
    if (UV1.y != 0 || UV2.x != 0 || UV2.y != 0) {
        vec4 weight = vec4(UV1, UV2);
        weight /= dot(weight, vec4(1.0));
        transform = transform * weight.x + bone(slots.y) * weight.y;
        if (weight.z > 0.0) transform += bone(slots.z) * weight.z;
        if (weight.w > 0.0) transform += bone(slots.w) * weight.w;
    }
    vec3 world = vec4(Position,1.0) * transform;
    vec3 normal = normalize(vec4(Normal,0.0) * transform);
    gl_Position = ProjMat * ModelViewMat * vec4(world,1.0);
    vertexDistance = fog_distance(world,FogShape);
    vertexColor = minecraft_mix_light(Light0_Direction, Light1_Direction, normal, vec4(1.0));
    lightMapColor = texelFetch(Sampler2,LightOverlay.xy,0);
    overlayColor = texelFetch(Sampler1,LightOverlay.zw,0);
    texCoord0 = UV0;
}
