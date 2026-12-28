#version 430
uniform vec4 C_cb0[39];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s1;

float sourceMin(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a<b?a:b;}
float sourceMax(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a>=b?a:b;}
vec4 sourceMin(vec4 a,vec4 b){return vec4(sourceMin(a.x,b.x),sourceMin(a.y,b.y),sourceMin(a.z,b.z),sourceMin(a.w,b.w));}
vec4 sourceMax(vec4 a,vec4 b){return vec4(sourceMax(a.x,b.x),sourceMax(a.y,b.y),sourceMax(a.z,b.z),sourceMax(a.w,b.w));}
vec4 sourceSat(vec4 a){return sourceMin(vec4(1.0),sourceMax(vec4(0.0),a));}
int sourceFtoi(float a){if(isnan(a))return 0;if(a>=2147483648.0)return 2147483647;if(a<=-2147483648.0)return (-2147483647-1);return int(a);}
ivec4 sourceFtoi(vec4 a){return ivec4(sourceFtoi(a.x),sourceFtoi(a.y),sourceFtoi(a.z),sourceFtoi(a.w));}
uint sourceFtou(float a){if(isnan(a)||a<=0.0)return 0u;if(a>=4294967296.0)return 0xffffffffu;return uint(a);}
uvec4 sourceFtou(vec4 a){return uvec4(sourceFtou(a.x),sourceFtou(a.y),sourceFtou(a.z),sourceFtou(a.w));}
uint sourceUdiv(uint a,uint b){return b==0u?0xffffffffu:a/b;}
uint sourceUrem(uint a,uint b){return b==0u?0xffffffffu:a%b;}
uvec4 sourceUdiv(uvec4 a,uvec4 b){return uvec4(sourceUdiv(a.x,b.x),sourceUdiv(a.y,b.y),sourceUdiv(a.z,b.z),sourceUdiv(a.w,b.w));}
uvec4 sourceUrem(uvec4 a,uvec4 b){return uvec4(sourceUrem(a.x,b.x),sourceUrem(a.y,b.y),sourceUrem(a.z,b.z),sourceUrem(a.w,b.w));}
uint sourceBfi(uint width,uint offset,uint insertValue,uint original){width&=31u;offset&=31u;uint mask=width==0u?0u:((1u<<width)-1u)<<offset;return (original&~mask)|((insertValue<<offset)&mask);}
uvec4 sourceBfi(uvec4 w,uvec4 o,uvec4 i,uvec4 b){return uvec4(sourceBfi(w.x,o.x,i.x,b.x),sourceBfi(w.y,o.y,i.y,b.y),sourceBfi(w.z,o.z,i.z,b.z),sourceBfi(w.w,o.w,i.w,b.w));}

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0,out vec4 o1,out vec4 o2){
vec4 r0,r1;
vec4 nativeValue0=(C_cb0[0]).xyzx;o0.xyz=nativeValue0.xyz;
vec4 nativeValue1=uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u));o0.w=nativeValue1.w;
vec4 nativeValue2=texture(C_t0_s1,((v3).xyxx).xy).xyzw;r0.xy=nativeValue2.xy;
vec4 nativeValue3=((r0).xyxx)+(-((C_cb0[2]).xyxx));r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(C_cb0[1]).xxxx,(v3).xyxx);r0.xy=nativeValue4.xy;
vec4 nativeValue5=fma((r0).xyxx,(C_cb0[3]).xyxx,(C_cb0[3]).zwzz);r0.xy=nativeValue5.xy;
vec4 nativeValue6=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.xyz=nativeValue6.xyz;
vec4 nativeValue7=fma((r0).xyxx,(C_cb0[4]).xxxx,(C_cb0[4]).yyyy);r0.xy=nativeValue7.xy;
vec4 nativeValue8=sourceSat(((r0).zzzz)+((C_cb0[4]).zzzz));r0.z=nativeValue8.z;
vec4 nativeValue9=((r0).yyyy)*((v2).xyzx);r1.xyz=nativeValue9.xyz;
vec4 nativeValue10=fma((v1).xyzx,(r0).xxxx,(r1).xyzx);r1.xyz=nativeValue10.xyz;
vec4 nativeValue11=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue11.x;
vec4 nativeValue12=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue12.x;
vec4 nativeValue13=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue13.x;
vec4 nativeValue14=sqrt((r0).xxxx);r0.x=nativeValue14.x;
vec4 nativeValue15=fma((v0).xyxz,(r0).xxxx,(r1).xyxz);r0.xyw=nativeValue15.xyw;
vec4 nativeValue16=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.x=nativeValue16.x;
vec4 nativeValue17=inversesqrt((r1).xxxx);r1.x=nativeValue17.x;
vec4 nativeValue18=((r0).xyxw)*((r1).xxxx);r0.xyw=nativeValue18.xyw;
vec4 nativeValue19=fma((v3).xyxx,(C_cb0[36]).xyxx,(C_cb0[36]).zwzz);r1.xy=nativeValue19.xy;
vec4 nativeValue20=texture(C_t2_s1,((r1).xyxx).xy).xyzw;r1.x=nativeValue20.x;
vec4 nativeValue21=fma((C_cb0[37]).yyyy,(r1).xxxx,(C_cb0[37]).xxxx);r1.x=nativeValue21.x;
vec4 nativeValue22=((r1).xxxx)+((C_cb0[35]).xxxx);r1.x=nativeValue22.x;
vec4 nativeValue23=sourceSat(fma((C_cb0[38]).yyyy,(r1).xxxx,(C_cb0[38]).xxxx));r1.x=nativeValue23.x;
vec4 nativeValue24=sourceMin((r0).zzzz,(r1).xxxx);r0.z=nativeValue24.z;
vec4 nativeValue25=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)),uintBitsToFloat(uvec4(0x3ec00000u,0x3ec00000u,0x3ec00000u,0x3ec00000u)));r0.z=nativeValue25.z;
vec4 nativeValue26=sourceSat(fma((r0).xywx,(r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u))));o1.xyz=nativeValue26.xyz;
vec4 nativeValue27=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue27.w;
vec4 nativeValue28=(C_cb0[34]).xxxx;o2.x=nativeValue28.x;
vec4 nativeValue29=uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x00000000u));o2.yz=nativeValue29.yz;
vec4 nativeValue30=(v0).wwww;o2.w=nativeValue30.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;vec4 o1;vec4 o2;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyzw=(Native_TEXCOORD1).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0,o1,o2);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;}
