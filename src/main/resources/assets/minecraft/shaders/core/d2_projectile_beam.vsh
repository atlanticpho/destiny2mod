#version 150
in vec3 Position;
in vec2 UV0;
uniform mat4 ModelViewMat,ProjMat;
uniform float SourceScale;
out vec2 sourceUV;
out vec3 viewDelta;
void main(){vec4 p=ModelViewMat*vec4(Position,1);gl_Position=ProjMat*p;sourceUV=UV0;viewDelta=p.xyz/SourceScale;}
