#version 150
in vec3 Position;
in vec2 UV0;
in vec3 Normal;
in vec4 Color;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
out vec2 texCoord;
out vec3 viewPosition;
out vec3 viewNormal;
out vec4 vertexTangent;
void main(){
    viewPosition=(ModelViewMat*vec4(Position,1.0)).xyz;
    viewNormal=Normal;
    vertexTangent=Color*2.0-1.0;
    texCoord=UV0;
    gl_Position=ProjMat*vec4(viewPosition,1.0);
}
