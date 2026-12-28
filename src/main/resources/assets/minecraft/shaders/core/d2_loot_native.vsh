#version 150
in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV1;
in ivec2 UV2;
in vec3 Normal;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec3 CameraWorld;
out vec2 uv;
out vec3 eyePosition;
out vec3 N;
out vec3 T;
out vec3 B;
out float worldLight;
out vec3 worldSource;
void main(){
    vec4 p=ModelViewMat*vec4(Position,1.0);gl_Position=ProjMat*p;
    eyePosition=p.xyz;uv=UV0;worldLight=Color.r;
    vec3 world=Position+CameraWorld;worldSource=vec3(world.x,-world.z,world.y);
    N=normalize(mat3(ModelViewMat)*Normal);
    T=normalize(mat3(ModelViewMat)*(vec3(UV1,UV2.x)/32767.0));
    B=cross(N,T)*sign(float(UV2.y));
}
