#version 430
uniform vec4 C_cb0[39];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;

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
vec4 r0,r1,r2,r3;
vec4 nativeValue0=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf800000u,0x3f2aaaabu));r0.zw=nativeValue0.zw;
vec4 nativeValue1=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xbeaaaaabu));r1.zw=nativeValue1.zw;
vec4 nativeValue2=texture(C_t0_s1,((v3).xyxx).xy).yzwx;r2.xyw=nativeValue2.xyw;
vec4 nativeValue3=sourceSat((r2).xyxw);r2.xyw=nativeValue3.xyw;
vec4 nativeValue4=uintBitsToFloat(uvec4(lessThan((r2).xxxx,(r2).yyyy))*0xffffffffu);r3.x=nativeValue4.x;
vec4 nativeValue5=(r2).yxyy;r0.xy=nativeValue5.xy;
vec4 nativeValue6=(r0).yxyy;r1.xy=nativeValue6.xy;
vec4 nativeValue7=mix((r1).xyzw,(r0).xyzw,notEqual(floatBitsToUint((r3).xxxx),uvec4(0u)));r0.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat(uvec4(lessThan((r2).wwww,(r0).xxxx))*0xffffffffu);r1.x=nativeValue8.x;
vec4 nativeValue9=(r0).xywx;r2.xyz=nativeValue9.xyz;
vec4 nativeValue10=(r2).wywx;r0.xyw=nativeValue10.xyw;
vec4 nativeValue11=mix((r0).xyzw,(r2).xyzw,notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));r0.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceMin((r0).yyyy,(r0).wwww);r1.x=nativeValue12.x;
vec4 nativeValue13=((r0).xxxx)+(-((r1).xxxx));r1.x=nativeValue13.x;
vec4 nativeValue14=fma((r1).xxxx,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0x33d6bf95u,0x33d6bf95u,0x33d6bf95u,0x33d6bf95u)));r1.y=nativeValue14.y;
vec4 nativeValue15=(-((r0).yyyy))+((r0).wwww);r0.y=nativeValue15.y;
vec4 nativeValue16=((r0).yyyy)/((r1).yyyy);r0.y=nativeValue16.y;
vec4 nativeValue17=((r0).yyyy)+((r0).zzzz);r0.y=nativeValue17.y;
vec4 nativeValue18=sourceSat((abs((r0).yyyy))+((C_cb0[0]).xxxx));r0.y=nativeValue18.y;
vec4 nativeValue19=((r0).yyyy)+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f2aaaabu,0x3eaaaaabu)));r0.yzw=nativeValue19.yzw;
vec4 nativeValue20=fract((r0).yyzw);r0.yzw=nativeValue20.yzw;
vec4 nativeValue21=fma((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.yzw=nativeValue21.yzw;
vec4 nativeValue22=sourceSat((abs((r0).yyzw))+(uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0xbf800000u))));r0.yzw=nativeValue22.yzw;
vec4 nativeValue23=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.yzw=nativeValue23.yzw;
vec4 nativeValue24=((r0).xxxx)+(uintBitsToFloat(uvec4(0x33d6bf95u,0x33d6bf95u,0x33d6bf95u,0x33d6bf95u)));r1.y=nativeValue24.y;
vec4 nativeValue25=sourceSat(((r0).xxxx)+((C_cb0[2]).xxxx));r0.x=nativeValue25.x;
vec4 nativeValue26=((r1).xxxx)/((r1).yyyy);r1.x=nativeValue26.x;
vec4 nativeValue27=sourceSat(((r1).xxxx)+((C_cb0[1]).xxxx));r1.x=nativeValue27.x;
vec4 nativeValue28=fma((r1).xxxx,(r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.yzw=nativeValue28.yzw;
vec4 nativeValue29=((r0).yzwy)*((r0).xxxx);r0.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r0).xyzx)*((C_cb0[3]).xyzx);o0.xyz=nativeValue30.xyz;
vec4 nativeValue31=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue31.w;
vec4 nativeValue32=texture(C_t1_s1,((v3).xyxx).xy).xyzw;r0.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((r0).xyxx,(C_cb0[7]).xxxx,(C_cb0[7]).yyyy);r0.xy=nativeValue33.xy;
vec4 nativeValue34=sourceSat(((r0).zzzz)+((C_cb0[7]).zzzz));r0.z=nativeValue34.z;
vec4 nativeValue35=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.w=nativeValue35.w;
vec4 nativeValue36=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue36.w;
vec4 nativeValue37=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue37.w;
vec4 nativeValue38=sqrt((r0).wwww);r0.w=nativeValue38.w;
vec4 nativeValue39=((r0).yyyy)*((v2).xyzx);r1.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((v1).xyzx,(r0).xxxx,(r1).xyzx);r1.xyz=nativeValue40.xyz;
vec4 nativeValue41=fma((v0).xyxz,(r0).wwww,(r1).xyxz);r0.xyw=nativeValue41.xyw;
vec4 nativeValue42=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.x=nativeValue42.x;
vec4 nativeValue43=inversesqrt((r1).xxxx);r1.x=nativeValue43.x;
vec4 nativeValue44=((r0).xyxw)*((r1).xxxx);r0.xyw=nativeValue44.xyw;
vec4 nativeValue45=sourceSat((C_cb0[38]).xxxx);r1.x=nativeValue45.x;
vec4 nativeValue46=sourceMin((r0).zzzz,(r1).xxxx);r0.z=nativeValue46.z;
vec4 nativeValue47=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)),uintBitsToFloat(uvec4(0x3ec00000u,0x3ec00000u,0x3ec00000u,0x3ec00000u)));r0.z=nativeValue47.z;
vec4 nativeValue48=sourceSat(fma((r0).xywx,(r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u))));o1.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue49.w;
vec4 nativeValue50=(C_cb0[37]).xxxx;o2.x=nativeValue50.x;
vec4 nativeValue51=uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x00000000u));o2.yz=nativeValue51.yz;
vec4 nativeValue52=(v0).wwww;o2.w=nativeValue52.w;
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
