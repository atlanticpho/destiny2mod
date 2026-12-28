#version 430
uniform vec4 C_cb0[119];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb8[8];
uniform sampler2D C_t3_s2;
uniform sampler2D C_t0_s2;
uniform sampler2D C_t1_s3;
uniform sampler2D C_t2_s2;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=roundEven((v5).yxyy);r0.xy=nativeValue0.xy;
vec4 nativeValue1=fma((v0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f800000u)));r0.zw=nativeValue1.zw;
vec4 nativeValue2=fma((r0).xyxx,(r0).zwzz,(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=texture(C_t3_s2,((r0).xyxx).xy).xyzw;r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(v5).zzzz,(v0).xyxx);r0.xy=nativeValue4.xy;
vec4 nativeValue5=fma((v5).zzzz,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue5.xy;
vec4 nativeValue6=fma((r0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f800000u)));r0.zw=nativeValue6.zw;
vec4 nativeValue7=roundEven((v4).wzww);r1.xy=nativeValue7.xy;
vec4 nativeValue8=fma((r1).xyxx,(r0).zwzz,(r0).xyxx);r0.xy=nativeValue8.xy;
vec4 nativeValue9=texture(C_t0_s2,((r0).xyxx).xy).zwxy;r0.z=nativeValue9.z;
vec4 nativeValue10=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.w=nativeValue10.w;
vec4 nativeValue11=texture(C_t1_s3,((r0).zwzz).xy).xyzw;r1.xyz=nativeValue11.xyz;
vec4 nativeValue12=((r1).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r1.xyz=nativeValue12.xyz;
vec4 nativeValue13=((r1).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r1.xyz=nativeValue13.xyz;
vec4 nativeValue14=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue14.xyz;
vec4 nativeValue15=((v6).xxxx)*((C_cb0[118]).xxxx);r0.z=nativeValue15.z;
vec4 nativeValue16=floor((r0).zzzz);r0.z=nativeValue16.z;
vec4 nativeValue17=((r0).zzzz)*((C_cb0[115]).xxxy);r0.zw=nativeValue17.zw;
vec4 nativeValue18=fma((r0).xyxx,(C_cb0[114]).xyxx,(r0).zwzz);r0.xy=nativeValue18.xy;
vec4 nativeValue19=texture(C_t2_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue19.x;
vec4 nativeValue20=sourceSat(((r0).xxxx)+((v6).yyyy));r0.x=nativeValue20.x;
vec4 nativeValue21=((r0).xxxx)*((r1).xxyz);r0.yzw=nativeValue21.yzw;
vec4 nativeValue22=((r1).xyzx)*((C_cb0[10]).xxxx);r1.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue25.xyz;
vec4 nativeValue26=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue26.x;
vec4 nativeValue27=uintBitsToFloat(uvec4(lessThan((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.yzw=nativeValue27.yzw;
vec4 nativeValue28=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue28.y;
vec4 nativeValue29=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue29.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue30=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue30.y;
vec4 nativeValue31=sqrt((r0).yyyy);r0.y=nativeValue31.y;
vec4 nativeValue32=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.y=nativeValue32.y;
vec4 nativeValue33=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue33.y;
vec4 nativeValue34=sqrt((r0).yyyy);r2.z=nativeValue34.z;
vec4 nativeValue35=((v7).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue35.xy;
vec4 nativeValue36=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r0.y=nativeValue36.y;
vec4 nativeValue37=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r0.z=nativeValue37.z;
vec4 nativeValue38=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue38.z;
vec4 nativeValue39=fma((r0).yyyy,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue39.y;
vec4 nativeValue40=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue40.x;
vec4 nativeValue41=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue41.xyz;
vec4 nativeValue42=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue42.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xy=(Native_TEXCOORD6).xy;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
