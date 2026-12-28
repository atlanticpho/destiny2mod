#version 430 core
uniform sampler2D NativeMask;
uniform vec4 CB13;
in vec4 nativeUvOpacity;
in vec2 nativeSizeBrightness;
out vec4 fragColor;
void main() {
    vec3 c=nativeSizeBrightness.y*vec3(CB13.w,CB13.w,1.0)*CB13.zzw;
    float coverage=clamp(nativeUvOpacity.z*pow(texture(NativeMask,nativeUvOpacity.xy).r,2.20000005),0.0,1.0);
    c*=vec3(coverage,coverage,CB13.z);
    fragColor=vec4(c*vec3(0.0669009984,0.467738986,coverage),0.0);
}
