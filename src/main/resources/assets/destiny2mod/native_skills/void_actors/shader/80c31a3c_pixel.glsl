#version 430
uniform vec4 C_cb0[109];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[6];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s4;
uniform sampler2D C_t1_s4;
uniform sampler2D C_t0_s4;
uniform sampler3D C_t21_s3;
uniform sampler2D C_t20_s3;
uniform sampler2D C_t11_s2;
uniform sampler2D C_t13_s2;
uniform sampler2D C_t10_s1;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t2_s4,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,(v3).xxxx,(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((v3).xxxx,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=texture(C_t1_s4,((r0).xyxx).xy).xyzw;r0.x=nativeValue4.x;
vec4 nativeValue5=log2((r0).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue6.x;
vec4 nativeValue7=exp2((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=sourceSat(((r0).xxxx)*((v3).zzzz));r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue9.y;
vec4 nativeValue10=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue10.x;
vec4 nativeValue11=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue11.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue12=((v0).xxyx)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue12.yz;
vec4 nativeValue13=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)*((r0).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=((r0).wwww)*(uintBitsToFloat(uvec4(0xc1200000u,0xc1200000u,0xc1200000u,0xc1200000u)));r0.w=nativeValue15.w;
vec4 nativeValue16=fma((r0).yyzy,(r0).wwww,(v0).xxyx);r0.yz=nativeValue16.yz;
vec4 nativeValue17=fma((r0).yyzy,(C_cb0[9]).xxyx,(C_cb0[9]).zzwz);r0.yz=nativeValue17.yz;
vec4 nativeValue18=texture(C_t0_s4,((r0).yzyy).xy).wxyz;r0.yzw=nativeValue18.yzw;
vec4 nativeValue19=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue19.yzw;
vec4 nativeValue20=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue20.yzw;
vec4 nativeValue21=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue21.yzw;
vec4 nativeValue22=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue22.yzw;
vec4 nativeValue23=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue23.yzw;
vec4 nativeValue24=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue24.yzw;
vec4 nativeValue25=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue25.x;
vec4 nativeValue26=sqrt((r1).xxxx);r1.x=nativeValue26.x;
vec4 nativeValue27=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue27.y;
vec4 nativeValue28=sourceSat(fma((r1).xxxx,(C_cb0[108]).xxxx,(C_cb0[108]).yyyy));r1.x=nativeValue28.x;
vec4 nativeValue29=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue29.y;
vec4 nativeValue30=sqrt((r1).yyyy);r2.z=nativeValue30.z;
vec4 nativeValue31=((v4).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue31.xy;
vec4 nativeValue32=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue32.y;
vec4 nativeValue33=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=((r0).yyzw)*((r3).wwww);r0.yzw=nativeValue36.yzw;
vec4 nativeValue37=fma((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3e4489d2u,0x3df551d7u,0x3ed1da38u)),(r3).xxyz);r0.yzw=nativeValue37.yzw;
vec4 nativeValue38=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=texture(C_t10_s1,((r2).xyxx).xy).zxyw;r1.yzw=nativeValue40.yzw;
vec4 nativeValue41=((r3).xyzw)+(-((r4).xyzw));r2.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=fma((r1).xxxx,(r2).xyzw,(r4).xyzw);r2.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=((r2).xyzx)*((C_cb8[5]).xyzx);r2.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r2).wwww,(C_cb8[6]).xyzx,(r2).xyzx);r2.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((r2).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue45.yzw;
vec4 nativeValue46=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue46.x;
vec4 nativeValue47=((r1).yyzy)+(-((v0).wwww));r1.yz=nativeValue47.yz;
vec4 nativeValue48=fma((C_cb2[5]).xxxx,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue48.x;
vec4 nativeValue49=((v3).yyyy)+((v3).yyyy);r1.w=nativeValue49.w;
vec4 nativeValue50=sourceSat(((r1).yyzy)/((r1).wwww));r1.yz=nativeValue50.yz;
vec4 nativeValue51=(-((r1).yyzy))+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)));r1.yz=nativeValue51.yz;
vec4 nativeValue52=(-((r1).zzzz))+((r1).yyyy);r1.y=nativeValue52.y;
vec4 nativeValue53=fma((r1).xxxx,(r1).yyyy,(r1).zzzz);r1.x=nativeValue53.x;
vec4 nativeValue54=(-((r1).xzxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue54.xy;
vec4 nativeValue55=((r0).xxxx)*((r1).yyyy);r2.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=((r0).xxxx)*((r1).xxxx);r1.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=((r0).yzwy)*((r1).wwww);o0.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r0).yzwy)*((r2).xyzx);o1.xyz=nativeValue58.xyz;
vec4 nativeValue59=(r1).wwww;o0.w=nativeValue59.w;
vec4 nativeValue60=(r1).xyzw;o2.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=(r2).wwww;o1.w=nativeValue61.w;
vec4 nativeValue62=(r2).xyzw;o3.xyzw=nativeValue62.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
layout(location=3) out vec4 Native_SV_TARGET3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyz=(Native_TEXCOORD3).xyz;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
