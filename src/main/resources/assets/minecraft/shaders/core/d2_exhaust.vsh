#version 150
in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV1;
in ivec2 UV2;
in vec3 Normal;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
out vec4 tint;
out vec2 uv;
out vec4 transformUV;
out vec3 param;
out vec3 eye;
void main(){
 vec4 p=ModelViewMat*vec4(Position,1.);
 gl_Position=ProjMat*p;
 eye=p.xyz;
 uv=UV0;
 tint=Color;
 transformUV=vec4(vec2(UV1),vec2(UV2))/8192.;
 param=Normal;
}
