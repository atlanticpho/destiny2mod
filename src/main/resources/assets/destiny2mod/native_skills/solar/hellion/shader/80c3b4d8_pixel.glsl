#version 430
uniform vec4 C_cb0[128];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[6];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler3D C_t21_s3;
uniform sampler2D C_t20_s3;
uniform sampler2D C_t10_s2;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t2_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(C_cb0[127]).xxxx,(v0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xxxy,(v3).xxxy,(v3).zzzw);r0.zw=nativeValue4.zw;
vec4 nativeValue5=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f86a7f0u,0x3f86a7f0u,0x3f86a7f0u,0x3f86a7f0u)),uintBitsToFloat(uvec4(0xbd54fdf4u,0xbd54fdf4u,0xbd54fdf4u,0xbd54fdf4u))));r0.x=nativeValue6.x;
vec4 nativeValue7=texture(C_t1_s1,((r0).zwzz).xy).yxzw;r0.y=nativeValue7.y;
vec4 nativeValue8=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u)),uintBitsToFloat(uvec4(0xbe000000u,0xbe000000u,0xbe000000u,0xbe000000u))));r0.y=nativeValue8.y;
vec4 nativeValue9=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue10.y;
vec4 nativeValue11=inversesqrt((r0).yyyy);r0.y=nativeValue11.y;
vec4 nativeValue12=((r0).yyyy)*((v1).xxyz);r0.yzw=nativeValue12.yzw;
vec4 nativeValue13=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.x=nativeValue13.x;
vec4 nativeValue14=inversesqrt((r1).xxxx);r1.x=nativeValue14.x;
vec4 nativeValue15=((r1).xxxx)*((v2).xyzx);r1.xyz=nativeValue15.xyz;
vec4 nativeValue16=vec4(dot(((r1).xyzx).xyz,((r0).yzwy).xyz));r0.y=nativeValue16.y;
vec4 nativeValue17=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue17.y;
vec4 nativeValue18=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f98ed57u,0x3f98ed57u,0x3f98ed57u,0x3f98ed57u)),uintBitsToFloat(uvec4(0xbe476ab6u,0xbe476ab6u,0xbe476ab6u,0xbe476ab6u))));r0.y=nativeValue18.y;
vec4 nativeValue19=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue19.x;
vec4 nativeValue20=sourceSat(((r0).xxxx)*((v4).wwww));r0.x=nativeValue20.x;
vec4 nativeValue21=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.y=nativeValue21.y;
vec4 nativeValue22=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue22.x;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue23=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue23.y;
vec4 nativeValue24=sqrt((r0).yyyy);r0.y=nativeValue24.y;
vec4 nativeValue25=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.y=nativeValue25.y;
vec4 nativeValue26=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue26.y;
vec4 nativeValue27=sqrt((r0).yyyy);r1.z=nativeValue27.z;
vec4 nativeValue28=((v5).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue28.xy;
vec4 nativeValue29=textureLod(C_t21_s3,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r0.y=nativeValue29.y;
vec4 nativeValue30=textureLod(C_t20_s3,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r0.z=nativeValue30.z;
vec4 nativeValue31=texture(C_t10_s2,((r1).xyxx).xy).xywz;r1.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue32.z;
vec4 nativeValue33=fma((r0).yyyy,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue33.y;
vec4 nativeValue34=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue34.x;
vec4 nativeValue35=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.y=nativeValue35.y;
vec4 nativeValue36=((r1).xxxy)+(-((v0).wwww));r0.zw=nativeValue36.zw;
vec4 nativeValue37=sourceSat(((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x7f800000u,0x7f800000u))));r0.zw=nativeValue37.zw;
vec4 nativeValue38=(-((r0).zzzw))+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f800000u)));r0.zw=nativeValue38.zw;
vec4 nativeValue39=fma((C_cb2[5]).xxxx,(r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue39.y;
vec4 nativeValue40=(-((r0).wwww))+((r0).zzzz);r0.z=nativeValue40.z;
vec4 nativeValue41=fma((r0).yyyy,(r0).zzzz,(r0).wwww);r0.y=nativeValue41.y;
vec4 nativeValue42=(-((r0).yywy))+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)));r0.yz=nativeValue42.yz;
vec4 nativeValue43=((r0).zzzz)*((r0).xxxx);r0.z=nativeValue43.z;
vec4 nativeValue44=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue44.x;
vec4 nativeValue45=((C_cb13[1]).xxxx)*((C_cb13[1]).wwww);r0.y=nativeValue45.y;
vec4 nativeValue46=((r0).yyyy)*((C_cb8[7]).xyzx);r1.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r1).xyzx)*(uintBitsToFloat(uvec4(0x40000000u,0x3ece64b2u,0x3d9c7bd0u,0x00000000u)));r1.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r0).zzzz)*((r1).xyzx);o1.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue50.w;
vec4 nativeValue51=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue51.w;
vec4 nativeValue52=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xyzw=nativeValue53.xyzw;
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
layout(location=3) out vec4 Native_SV_TARGET3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
