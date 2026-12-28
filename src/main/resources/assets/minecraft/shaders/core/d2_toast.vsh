#version 150
in vec3 Position;
in vec3 Normal;
in vec4 Color;
in vec2 UV0;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
out vec2 uv;
out vec4 tint;
out vec3 viewPosition;
out vec3 viewNormal;
void main(){
 vec4 p=ModelViewMat*vec4(Position,1.0);
 gl_Position=ProjMat*p;viewPosition=p.xyz;
 viewNormal=mat3(ModelViewMat)*Normal;uv=UV0;tint=Color;
}
