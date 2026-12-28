#version 430
uniform vec4 C_cb0[109];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb8[8];
uniform sampler2D C_t1_s3;
uniform sampler2D C_t0_s3;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
uniform sampler2D C_t11_s1;
uniform sampler2D C_t13_s1;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,vec4 v14,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=uintBitsToFloat(uvec4(greaterThanEqual((C_cb0[98]).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.x=nativeValue0.x;
vec4 nativeValue1=mix(uintBitsToFloat(uvec4(0xb851b717u,0xb851b717u,0xb851b717u,0xb851b717u)),uintBitsToFloat(uvec4(0x3851b717u,0x3851b717u,0x3851b717u,0x3851b717u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)+((C_cb0[98]).xxxx);r0.x=nativeValue2.x;
vec4 nativeValue3=(-((v0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue3.y;
vec4 nativeValue4=((r0).yyyy)+(-((v11).wwww));r0.y=nativeValue4.y;
vec4 nativeValue5=sourceSat(((r0).yyyy)/((r0).xxxx));r0.x=nativeValue5.x;
vec4 nativeValue6=((r0).xxxx)*((r0).xxxx);r0.y=nativeValue6.y;
vec4 nativeValue7=((r0).xxxx)*((r0).yyyy);r0.y=nativeValue7.y;
vec4 nativeValue8=fma((r0).xxxx,(C_cb0[99]).xxxx,-((C_cb0[100]).xxxx));r0.z=nativeValue8.z;
vec4 nativeValue9=fma((r0).xxxx,(r0).zzzz,(C_cb0[101]).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue10.x;
vec4 nativeValue11=fma((v0).xxyx,(v4).xxyx,(v4).zzwz);r0.yz=nativeValue11.yz;
vec4 nativeValue12=texture(C_t1_s3,((r0).yzyy).xy).zxyw;r0.yz=nativeValue12.yz;
vec4 nativeValue13=fma((r0).yyzy,(v7).wwww,(v0).xxyx);r0.yz=nativeValue13.yz;
vec4 nativeValue14=fma((v7).wwww,uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)),(r0).yyzy);r0.yz=nativeValue14.yz;
vec4 nativeValue15=fma((r0).yyzy,(v3).xxyx,(v3).zzwz);r0.yz=nativeValue15.yz;
vec4 nativeValue16=((C_cb0[10]).xxxx)*((C_cb0[108]).xxxx);r0.w=nativeValue16.w;
vec4 nativeValue17=floor((r0).wwww);r0.w=nativeValue17.w;
vec4 nativeValue18=((r0).wwww)*((C_cb0[105]).xyxx);r1.xy=nativeValue18.xy;
vec4 nativeValue19=fma((r0).yyzy,(C_cb0[104]).xxyx,(r1).xxyx);r0.yz=nativeValue19.yz;
vec4 nativeValue20=texture(C_t0_s3,((r0).yzyy).xy).yxzw;r0.y=nativeValue20.y;
vec4 nativeValue21=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue21.x;
vec4 nativeValue22=sourceSat(((r0).xxxx)*((v12).yyyy));r0.x=nativeValue22.x;
vec4 nativeValue23=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue23.y;
vec4 nativeValue24=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue24.x;
vec4 nativeValue25=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue25.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue26=((v5).xxyz)*((C_cb13[1]).wwww);r0.yzw=nativeValue26.yzw;
vec4 nativeValue27=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue27.yzw;
vec4 nativeValue28=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue28.yzw;
vec4 nativeValue29=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue29.x;
vec4 nativeValue30=sqrt((r1).xxxx);r1.x=nativeValue30.x;
vec4 nativeValue31=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue31.y;
vec4 nativeValue32=sourceSat(fma((r1).xxxx,(C_cb0[102]).xxxx,(C_cb0[102]).yyyy));r1.x=nativeValue32.x;
vec4 nativeValue33=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue33.y;
vec4 nativeValue34=sqrt((r1).yyyy);r2.z=nativeValue34.z;
vec4 nativeValue35=((v13).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue35.xy;
vec4 nativeValue36=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue36.y;
vec4 nativeValue37=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=((r0).yyzw)*((r3).wwww);r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=fma((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x42480000u,0x42480000u,0x42480000u)),(r3).xxyz);r0.yzw=nativeValue41.yzw;
vec4 nativeValue42=texture(C_t11_s1,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=texture(C_t13_s1,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=fma((r1).xxxx,(r3).xyzw,(r2).xyzw);r1.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue48.yzw;
vec4 nativeValue49=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue49.xyz;
vec4 nativeValue50=(r0).xxxx;o0.w=nativeValue50.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD11;
in vec4 Native_TEXCOORD12;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 v14;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v11.xyzw=(Native_TEXCOORD11).xyzw;v12.xy=(Native_TEXCOORD12).xy;v13.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,v14,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
