#version 150
// Source PS f4f7a0a8...: depth fade and the signed projected vertex normal.
uniform sampler2D Sampler0;
uniform mat4 InverseProjection;
uniform vec4 Parameters;
uniform vec2 ScreenSize;
in vec3 viewPosition;
in vec3 viewNormal;
out vec4 fragColor;
void main(){
    vec2 uv=gl_FragCoord.xy/ScreenSize;
    float depth=texelFetch(Sampler0,ivec2(gl_FragCoord.xy),0).r;
    vec4 back=InverseProjection*vec4(uv*2.0-1.0,depth*2.0-1.0,1.0);
    float sceneDistance=depth>=0.999999?1e6:abs(back.z/back.w);
    float difference=sceneDistance-abs(viewPosition.z)*Parameters.w;
    float fade=clamp(difference*Parameters.y+Parameters.z,0.0,1.0);
    // Source uses top-left Y; both normal and UV Y are reversed in OpenGL.
    // Do not normalize the interpolated normal: the source PS doesn't do so.
    vec2 offset=-viewNormal.xy*Parameters.x*fade;
    fragColor=clamp(vec4(offset,-offset),0.0,1.0);
}
