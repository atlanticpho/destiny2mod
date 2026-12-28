#version 430
uniform vec4 C_cb0[50];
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
vec4 r0,r1,r2,r3;
vec4 nativeValue0=vec4(dot(((C_cb0[4]).xyxx).xy,((v3).xyxx).xy));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+((C_cb0[4]).zzzz);r0.x=nativeValue1.x;
vec4 nativeValue2=fract((r0).xxxx);r0.x=nativeValue2.x;
vec4 nativeValue3=((r0).xxxx)+((C_cb0[5]).zzzz);r0.x=nativeValue3.x;
vec4 nativeValue4=sourceSat(fma((C_cb0[5]).yyyy,abs((r0).xxxx),(C_cb0[5]).xxxx));r0.x=nativeValue4.x;
vec4 nativeValue5=fma((C_cb0[7]).xxyz,(r0).xxxx,(C_cb0[6]).xxyz);r0.yzw=nativeValue5.yzw;
vec4 nativeValue6=fma((C_cb0[16]).xyzx,(r0).xxxx,(C_cb0[15]).xyzx);r1.xyz=nativeValue6.xyz;
vec4 nativeValue7=(-((C_cb0[0]).xyzx))+((C_cb0[1]).xyzx);r2.xyz=nativeValue7.xyz;
vec4 nativeValue8=fma((C_cb0[2]).xxxx,(r2).xyzx,(C_cb0[0]).xyzx);r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=((r0).yzwy)*((r2).xyzx);r3.xyz=nativeValue9.xyz;
vec4 nativeValue10=fma(-((r2).xyzx),(r0).yzwy,(C_cb0[8]).xyzx);r0.xyz=nativeValue10.xyz;
vec4 nativeValue11=texture(C_t0_s1,((v3).xyxx).xy).yzwx;r0.w=nativeValue11.w;
vec4 nativeValue12=fma((r0).wwww,(r0).xyzx,(r3).xyzx);r0.xyz=nativeValue12.xyz;
vec4 nativeValue13=(-((C_cb0[12]).xyzx))+((C_cb0[13]).xyzx);r2.xyz=nativeValue13.xyz;
vec4 nativeValue14=fma((C_cb0[14]).xxxx,(r2).xyzx,(C_cb0[12]).xyzx);r2.xyz=nativeValue14.xyz;
vec4 nativeValue15=fma((r2).xyzx,(r1).xyzx,-((C_cb0[11]).xyzx));r1.xyz=nativeValue15.xyz;
vec4 nativeValue16=texture(C_t1_s1,((v3).xyxx).xy).xyzw;r1.w=nativeValue16.w;
vec4 nativeValue17=fma((r1).wwww,(r1).xyzx,(C_cb0[11]).xyzx);r1.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r0).xyzx)+((r1).xyzx);r2.xyz=nativeValue18.xyz;
vec4 nativeValue19=sourceMax((r2).zzzz,(r2).yyyy);r1.w=nativeValue19.w;
vec4 nativeValue20=sourceMax((r1).wwww,(r2).xxxx);r1.w=nativeValue20.w;
vec4 nativeValue21=sourceSat(((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r1.w=nativeValue21.w;
vec4 nativeValue22=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue22.w;
vec4 nativeValue23=fma((r0).xyzx,(r1).wwww,(r1).xyzx);r0.xyz=nativeValue23.xyz;
vec4 nativeValue24=sourceMax((r0).zzzz,(r0).yyyy);r1.w=nativeValue24.w;
vec4 nativeValue25=sourceMax((r0).xxxx,(r1).wwww);r1.w=nativeValue25.w;
vec4 nativeValue26=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue26.w;
vec4 nativeValue27=((r0).xyzx)/((r1).wwww);o0.xyz=nativeValue27.xyz;
vec4 nativeValue28=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue28.w;
vec4 nativeValue29=texture(C_t2_s1,((v3).xyxx).xy).xyzw;r0.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((r0).xyxx,(C_cb0[17]).xxxx,(C_cb0[17]).yyyy);r0.xy=nativeValue30.xy;
vec4 nativeValue31=sourceSat(((r0).zzzz)+((C_cb0[17]).zzzz));r0.z=nativeValue31.z;
vec4 nativeValue32=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r1.w=nativeValue32.w;
vec4 nativeValue33=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue33.w;
vec4 nativeValue34=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.w=nativeValue34.w;
vec4 nativeValue35=sqrt((r1).wwww);r1.w=nativeValue35.w;
vec4 nativeValue36=((r0).yyyy)*((v2).xyzx);r2.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((v1).xyzx,(r0).xxxx,(r2).xyzx);r2.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((v0).xyzx,(r1).wwww,(r2).xyzx);r2.xyz=nativeValue38.xyz;
vec4 nativeValue39=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.x=nativeValue39.x;
vec4 nativeValue40=inversesqrt((r0).xxxx);r0.x=nativeValue40.x;
vec4 nativeValue41=((r0).xxxx)*((r2).xyzx);r2.xyz=nativeValue41.xyz;
vec4 nativeValue42=(-((C_cb0[47]).xxxx))+((C_cb0[49]).xxxx);r0.x=nativeValue42.x;
vec4 nativeValue43=sourceSat(fma((r0).wwww,(r0).xxxx,(C_cb0[47]).xxxx));r0.x=nativeValue43.x;
vec4 nativeValue44=sourceMin((r0).zzzz,(r0).xxxx);r0.x=nativeValue44.x;
vec4 nativeValue45=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)),uintBitsToFloat(uvec4(0x3ec00000u,0x3ec00000u,0x3ec00000u,0x3ec00000u)));r0.x=nativeValue45.x;
vec4 nativeValue46=sourceSat(fma((r2).xyzx,(r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u))));o1.xyz=nativeValue46.xyz;
vec4 nativeValue47=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue47.w;
vec4 nativeValue48=sourceMax((r1).zzzz,(r1).yyyy);r0.x=nativeValue48.x;
vec4 nativeValue49=sourceMax((r0).xxxx,(r1).xxxx);r0.x=nativeValue49.x;
vec4 nativeValue50=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3c000000u,0x3c000000u,0x3c000000u,0x3c000000u)));r0.x=nativeValue50.x;
vec4 nativeValue51=log2((r0).xxxx);r0.x=nativeValue51.x;
vec4 nativeValue52=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3d9d89d9u,0x3d9d89d9u,0x3d9d89d9u,0x3d9d89d9u)),uintBitsToFloat(uvec4(0x3f09d89eu,0x3f09d89eu,0x3f09d89eu,0x3f09d89eu))));r0.x=nativeValue52.x;
vec4 nativeValue53=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue53.x;
vec4 nativeValue54=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));o2.y=nativeValue54.y;
vec4 nativeValue55=(-((C_cb0[47]).xxxx))+((C_cb0[48]).xxxx);r0.x=nativeValue55.x;
vec4 nativeValue56=fma((r0).wwww,(r0).xxxx,(C_cb0[47]).xxxx);o2.x=nativeValue56.x;
vec4 nativeValue57=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.z=nativeValue57.z;
vec4 nativeValue58=(v0).wwww;o2.w=nativeValue58.w;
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
