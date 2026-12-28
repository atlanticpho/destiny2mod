#version 150
in vec3 Position;
in vec4 Color;
in vec2 UV0;
uniform mat4 ModelViewMat,ProjMat;
out vec2 texCoord;
out float visibility;
out vec3 sourceViewVector;
void main(){gl_Position=ProjMat*ModelViewMat*vec4(Position,1);sourceViewVector=(ModelViewMat*vec4(Position,1)).xyz;texCoord=UV0;visibility=Color.a;}
