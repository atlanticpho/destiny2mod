#version 430
uniform vec4 C_cb12[10];

float sourceMin(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a<b?a:b;}
float sourceMax(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a>=b?a:b;}
vec4 sourceMin(vec4 a,vec4 b){return vec4(sourceMin(a.x,b.x),sourceMin(a.y,b.y),sourceMin(a.z,b.z),sourceMin(a.w,b.w));}
vec4 sourceMax(vec4 a,vec4 b){return vec4(sourceMax(a.x,b.x),sourceMax(a.y,b.y),sourceMax(a.z,b.z),sourceMax(a.w,b.w));}
vec4 sourceSat(vec4 a){return sourceMin(vec4(1.0),sourceMax(vec4(0.0),a));}
int sourceFtoi(float a){if(isnan(a))return 0;if(a>=2147483648.0)return 2147483647;if(a<=-2147483648.0)return (-2147483647-1);return int(a);}
ivec4 sourceFtoi(vec4 a){return ivec4(sourceFtoi(a.x),sourceFtoi(a.y),sourceFtoi(a.z),sourceFtoi(a.w));}

void d2SourceVertex(vec4 v0,out vec4 o0){
vec4 r0;
vec4 nativeValue0=vec4(floatBitsToUint((v0).xxxx));r0.x=nativeValue0.x;
vec4 nativeValue1=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3f000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3e000000u,0x3e800000u,0x00000000u,0x00000000u)));r0.xy=nativeValue1.xy;
vec4 nativeValue2=fract((r0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=uintBitsToFloat(uvec4(greaterThanEqual((r0).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.xy=nativeValue3.xy;
vec4 nativeValue4=uintBitsToFloat((floatBitsToUint((r0).xyxx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)))));r0.xy=nativeValue4.xy;
vec4 nativeValue5=fma((r0).xyxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0x00000000u)));o0.xy=nativeValue5.xy;
vec4 nativeValue6=(C_cb12[9]).xxxx;o0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));o0.w=nativeValue7.w;
return;
}


void main(){vec4 o0;d2SourceVertex(uintBitsToFloat(uvec4(uint(gl_VertexID))),o0);gl_Position=vec4(o0.x,-o0.y,2.0*o0.z-o0.w,o0.w);}
