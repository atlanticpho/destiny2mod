#version 150
in vec3 Position;
in vec2 UV0;
in ivec2 UV2;
in vec3 Normal;
uniform mat4 ModelViewMat,ProjMat;
uniform sampler2D Sampler2;
out vec3 eyePosition,eyeNormal,worldLight;
out vec2 uv;
void main(){
    vec4 p=ModelViewMat*vec4(Position,1.);
    gl_Position=ProjMat*p;
    eyePosition=p.xyz;
    eyeNormal=mat3(ModelViewMat)*Normal;
    worldLight=texelFetch(Sampler2,clamp(UV2/16,ivec2(0),ivec2(15)),0).rgb;
    uv=UV0;
}
