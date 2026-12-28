#version 430
uniform vec4 C_cb0[3];
uniform sampler2D C_t4_s1;

float sourceMin(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a<b?a:b;}
float sourceMax(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a>=b?a:b;}
vec4 sourceMin(vec4 a,vec4 b){return vec4(sourceMin(a.x,b.x),sourceMin(a.y,b.y),sourceMin(a.z,b.z),sourceMin(a.w,b.w));}
vec4 sourceMax(vec4 a,vec4 b){return vec4(sourceMax(a.x,b.x),sourceMax(a.y,b.y),sourceMax(a.z,b.z),sourceMax(a.w,b.w));}
vec4 sourceSat(vec4 a){return sourceMin(vec4(1.0),sourceMax(vec4(0.0),a));}
int sourceFtoi(float a){if(isnan(a))return 0;if(a>=2147483648.0)return 2147483647;if(a<=-2147483648.0)return (-2147483647-1);return int(a);}
ivec4 sourceFtoi(vec4 a){return ivec4(sourceFtoi(a.x),sourceFtoi(a.y),sourceFtoi(a.z),sourceFtoi(a.w));}

void d2SourcePixel(vec4 v0,out vec4 o0){
vec4 r0;
vec4 nativeValue0=((v0).xyxx)*((C_cb0[1]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t4_s1,((r0).xyxx).xy).xyzw;r0.xyzw=nativeValue1.xyzw;
vec4 nativeValue2=((r0).xyzw)*((C_cb0[2]).xyzw);o0.xyzw=nativeValue2.xyzw;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 o0;d2SourcePixel(gl_FragCoord,o0);Native_SV_TARGET0=o0;}
