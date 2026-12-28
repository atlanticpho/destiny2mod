#version 150

#moj_import <fog.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;

uniform mat4 MeshPose;
uniform mat3 MeshNormal;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform int FogShape;

out float vertexDistance;
out vec4 vertexColor;
out vec2 texCoord0;

void main() {
    vec3 posedPosition = (MeshPose * vec4(Position, 1.0)).xyz;
    gl_Position = ProjMat * ModelViewMat * vec4(posedPosition, 1.0);

    vertexDistance = fog_distance(posedPosition, FogShape);
    vertexColor = Color;
    texCoord0 = UV0;
}
