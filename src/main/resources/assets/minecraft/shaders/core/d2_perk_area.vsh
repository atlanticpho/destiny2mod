#version 150
in vec3 Position;
in vec3 Normal;
in vec2 UV0;
uniform mat4 ModelViewMat,ProjMat;
uniform vec4 Control2,Control5;
out vec3 cameraDelta,normal;
out vec2 uv;

void main(){
    vec4 pos=ModelViewMat*vec4(Position*Control2.xyz*Control5.x,1.);
    cameraDelta=-pos.xyz;
    normal=mat3(ModelViewMat)*Normal;
    uv=UV0;
    gl_Position=ProjMat*pos;
}
