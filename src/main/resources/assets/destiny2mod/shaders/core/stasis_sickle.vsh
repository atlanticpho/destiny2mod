#version 150
#moj_import <fog.glsl>

in vec3 Position;
in vec4 Color;
out vec3 localPosition;
in vec2 UV0;
in ivec2 UV2;
in vec3 Normal;
uniform sampler2D Sampler2;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform int FogShape;
out vec3 surfacePosition;
out vec3 surfaceNormal;
out vec3 lighting;
out vec2 uv;
out float distanceToEye;

void main() {
    surfacePosition = (ModelViewMat * vec4(Position,1.0)).xyz;
    localPosition = Color.rgb*2.0-1.0;
    surfaceNormal = mat3(ModelViewMat)*Normal;
    uv = UV0;
    lighting = texelFetch(Sampler2, UV2 / 16, 0).rgb;
    distanceToEye = fog_distance(Position, FogShape);
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
}
