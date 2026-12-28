#version 150
in vec3 Position;
in vec3 Normal;
in vec4 Color;
in vec2 UV0;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec4 CrystalState;
out vec3 viewPos;
out vec3 n;
out vec2 uv;
out vec4 state;
out vec3 originalPosition;
void main(){
    vec4 p=ModelViewMat*vec4(Position.x,Position.y*CrystalState.x,Position.z,1);
    viewPos=p.xyz;
    n=mat3(ModelViewMat)*normalize(vec3(Normal.x*CrystalState.x,Normal.y,Normal.z*CrystalState.x));
    uv=UV0;
    originalPosition=vec3(Position.x,-Position.z,Position.y);
    state=vec4(CrystalState.yz,clamp(.5+.5*Position.y/abs(CrystalState.w),0.,1.),CrystalState.w<0.?-1.:Color.a);
    gl_Position=ProjMat*p;
}
