#version 430
uniform vec4 C_cb0[119];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler3D C_t21_s3;
uniform sampler2D C_t20_s3;
uniform sampler2D C_t11_s2;
uniform sampler2D C_t13_s2;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue1.x;
vec4 nativeValue2=log2((r0).xxxx);r0.x=nativeValue2.x;
vec4 nativeValue3=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue3.x;
vec4 nativeValue4=exp2((r0).xxxx);r0.x=nativeValue4.x;
vec4 nativeValue5=((r0).xxxx)+(-((C_cb0[97]).xxxx));r0.x=nativeValue5.x;
vec4 nativeValue6=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.y=nativeValue6.y;
vec4 nativeValue7=sqrt((r0).yyyy);r0.y=nativeValue7.y;
vec4 nativeValue8=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3dd2d44eu,0x3dd2d44eu,0x3dd2d44eu,0x3dd2d44eu)),uintBitsToFloat(uvec4(0xbcf13059u,0xbcf13059u,0xbcf13059u,0xbcf13059u))));r0.y=nativeValue8.y;
vec4 nativeValue9=fma((r0).yyyy,(r0).xxxx,(C_cb0[97]).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=fma((v0).xxyx,(C_cb0[9]).xxyx,(C_cb0[9]).zzwz);r0.yz=nativeValue10.yz;
vec4 nativeValue11=texture(C_t1_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue11.y;
vec4 nativeValue12=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3faa7efau,0x3faa7efau,0x3faa7efau,0x3faa7efau)),uintBitsToFloat(uvec4(0xbe29fbe7u,0xbe29fbe7u,0xbe29fbe7u,0xbe29fbe7u))));r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue13.x;
vec4 nativeValue14=fma((r0).xxxx,(v4).wwww,(v4).zzzz);r0.x=nativeValue14.x;
vec4 nativeValue15=((v3).wwww)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.y=nativeValue15.y;
vec4 nativeValue16=sourceSat(((r0).yyyy)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r0.y=nativeValue16.y;
vec4 nativeValue17=sourceSat(((r0).yyyy)*((r0).xxxx));r0.x=nativeValue17.x;
vec4 nativeValue18=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue18.y;
vec4 nativeValue19=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue19.x;
vec4 nativeValue20=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue20.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue21=((v1).wwww)*((v3).xxyz);r0.yzw=nativeValue21.yzw;
vec4 nativeValue22=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue22.yzw;
vec4 nativeValue23=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue23.yzw;
vec4 nativeValue24=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue24.yzw;
vec4 nativeValue25=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue25.x;
vec4 nativeValue26=sqrt((r1).xxxx);r1.x=nativeValue26.x;
vec4 nativeValue27=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue27.y;
vec4 nativeValue28=sourceSat(fma((r1).xxxx,(C_cb0[118]).xxxx,(C_cb0[118]).yyyy));r1.x=nativeValue28.x;
vec4 nativeValue29=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue29.y;
vec4 nativeValue30=sqrt((r1).yyyy);r2.z=nativeValue30.z;
vec4 nativeValue31=((v5).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue31.xy;
vec4 nativeValue32=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue32.y;
vec4 nativeValue33=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=fma((r0).yyzw,(r3).wwww,(r3).xxyz);r0.yzw=nativeValue36.yzw;
vec4 nativeValue37=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=fma((r1).xxxx,(r3).xyzw,(r2).xyzw);r1.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue44.xyz;
vec4 nativeValue45=(r0).xxxx;o0.w=nativeValue45.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD5).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
