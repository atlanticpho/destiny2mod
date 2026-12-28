#version 150
in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV1;
in ivec2 UV2;
in vec3 Normal;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform mat4 MeshPose;
uniform mat3 MeshNormal;
out vec4 vertexColor;
out vec2 uv;
out vec2 lightUv;
out vec3 position;
out vec3 normal;
out vec3 viewPosition;
void main(){
    vec4 meshPosition=MeshPose*vec4(Position,1.0);
    vec4 p=ModelViewMat*meshPosition;
    // Match the base/entity and emissive passes exactly for coplanar LEQUAL depth.
    gl_Position=ProjMat*ModelViewMat*meshPosition;
    vertexColor=Color;uv=UV0;
    // Packed light coordinates address 16x16 texels, as vanilla UV2/16 does.
    lightUv=(vec2(UV2/16)+vec2(.5))/16.0;
    position=meshPosition.xyz;normal=MeshNormal*Normal;viewPosition=p.xyz;
}
