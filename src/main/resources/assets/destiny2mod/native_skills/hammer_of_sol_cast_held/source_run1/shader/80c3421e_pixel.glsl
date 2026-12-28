#version 430
uniform vec4 C_cb0[38];
uniform vec4 C_cb12[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s2;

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
vec4 r0,r1,r2;
vec4 nativeValue0=(-((v4).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=vec4(dot(((r0).xyzx).xyz,((v0).xyzx).xyz));r0.x=nativeValue4.x;
vec4 nativeValue5=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=sourceSat(fma((r0).xxxx,(C_cb0[2]).xxxx,(C_cb0[2]).yyyy));r0.x=nativeValue6.x;
vec4 nativeValue7=fma((C_cb0[4]).xyzx,(r0).xxxx,(C_cb0[3]).xyzx);r0.xyz=nativeValue7.xyz;
vec4 nativeValue8=texture(C_t0_s1,((v3).xyxx).xy).xyzw;r1.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=((r0).xyzx)+((r1).xyzx);r2.xyz=nativeValue9.xyz;
vec4 nativeValue10=sourceMax((r2).zzzz,(r2).yyyy);r0.w=nativeValue10.w;
vec4 nativeValue11=sourceMax((r0).wwww,(r2).xxxx);r0.w=nativeValue11.w;
vec4 nativeValue12=sourceSat(((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r0.w=nativeValue12.w;
vec4 nativeValue13=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue13.w;
vec4 nativeValue14=fma((r1).xyzx,(r0).wwww,(r0).xyzx);r1.xyz=nativeValue14.xyz;
vec4 nativeValue15=fma((r1).wwww,(C_cb0[35]).xxxx,(C_cb0[35]).yyyy);r0.w=nativeValue15.w;
vec4 nativeValue16=sourceMax((r1).zzzz,(r1).yyyy);r1.w=nativeValue16.w;
vec4 nativeValue17=sourceMax((r1).wwww,(r1).xxxx);r1.w=nativeValue17.w;
vec4 nativeValue18=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue18.w;
vec4 nativeValue19=((r1).xyzx)/((r1).wwww);o0.xyz=nativeValue19.xyz;
vec4 nativeValue20=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue20.w;
vec4 nativeValue21=texture(C_t1_s2,((v3).xyxx).xy).xyzw;r1.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((r1).xyxx,(C_cb0[5]).xxxx,(C_cb0[5]).yyyy);r1.xy=nativeValue22.xy;
vec4 nativeValue23=sourceSat(((r1).zzzz)+((C_cb0[5]).zzzz));r1.z=nativeValue23.z;
vec4 nativeValue24=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r1.w=nativeValue24.w;
vec4 nativeValue25=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue25.w;
vec4 nativeValue26=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.w=nativeValue26.w;
vec4 nativeValue27=sqrt((r1).wwww);r1.w=nativeValue27.w;
vec4 nativeValue28=((r1).yyyy)*((v2).xyzx);r2.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((v1).xyzx,(r1).xxxx,(r2).xyzx);r2.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((v0).xyxz,(r1).wwww,(r2).xyxz);r1.xyw=nativeValue30.xyw;
vec4 nativeValue31=vec4(dot(((r1).xywx).xyz,((r1).xywx).xyz));r2.x=nativeValue31.x;
vec4 nativeValue32=inversesqrt((r2).xxxx);r2.x=nativeValue32.x;
vec4 nativeValue33=((r1).xyxw)*((r2).xxxx);r1.xyw=nativeValue33.xyw;
vec4 nativeValue34=sourceSat(fma((C_cb0[37]).yyyy,(r0).wwww,(C_cb0[37]).xxxx));r2.x=nativeValue34.x;
vec4 nativeValue35=fma((C_cb0[36]).yyyy,(r0).wwww,(C_cb0[36]).xxxx);o2.x=nativeValue35.x;
vec4 nativeValue36=sourceMin((r1).zzzz,(r2).xxxx);r0.w=nativeValue36.w;
vec4 nativeValue37=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)),uintBitsToFloat(uvec4(0x3ec00000u,0x3ec00000u,0x3ec00000u,0x3ec00000u)));r0.w=nativeValue37.w;
vec4 nativeValue38=sourceSat(fma((r1).xywx,(r0).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u))));o1.xyz=nativeValue38.xyz;
vec4 nativeValue39=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue39.w;
vec4 nativeValue40=sourceMax((r0).zzzz,(r0).yyyy);r0.y=nativeValue40.y;
vec4 nativeValue41=sourceMax((r0).yyyy,(r0).xxxx);r0.x=nativeValue41.x;
vec4 nativeValue42=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3c000000u,0x3c000000u,0x3c000000u,0x3c000000u)));r0.x=nativeValue42.x;
vec4 nativeValue43=log2((r0).xxxx);r0.x=nativeValue43.x;
vec4 nativeValue44=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3d9d89d9u,0x3d9d89d9u,0x3d9d89d9u,0x3d9d89d9u)),uintBitsToFloat(uvec4(0x3f09d89eu,0x3f09d89eu,0x3f09d89eu,0x3f09d89eu))));r0.x=nativeValue44.x;
vec4 nativeValue45=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue45.x;
vec4 nativeValue46=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));o2.y=nativeValue46.y;
vec4 nativeValue47=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.z=nativeValue47.z;
vec4 nativeValue48=(v0).wwww;o2.w=nativeValue48.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;vec4 o1;vec4 o2;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyzw=(Native_TEXCOORD1).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0,o1,o2);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;}
