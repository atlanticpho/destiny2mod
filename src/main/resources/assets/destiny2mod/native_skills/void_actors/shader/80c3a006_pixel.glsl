#version 430
uniform vec4 C_cb0[110];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[6];
uniform vec4 C_cb8[8];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=texture(C_t1_s4,((v0).xyxx).xy).xyzw;r0.x=nativeValue0.x;
vec4 nativeValue1=log2((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue2.x;
vec4 nativeValue3=exp2((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue4.x;
vec4 nativeValue5=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue6.x;
vec4 nativeValue7=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue7.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue8=((v0).xxyx)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue8.yz;
vec4 nativeValue9=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.w=nativeValue9.w;
vec4 nativeValue10=((r0).wwww)*((r0).wwww);r0.w=nativeValue10.w;
vec4 nativeValue11=((r0).wwww)*(uintBitsToFloat(uvec4(0x42200000u,0x42200000u,0x42200000u,0x42200000u)));r0.w=nativeValue11.w;
vec4 nativeValue12=fma((r0).yyzy,(r0).wwww,(v0).xxyx);r0.yz=nativeValue12.yz;
vec4 nativeValue13=((r0).zyzz)+((C_cb0[14]).yzyy);r1.xy=nativeValue13.xy;
vec4 nativeValue14=roundEven((r1).xxxy);r1.zw=nativeValue14.zw;
vec4 nativeValue15=(-((r1).zwzz))+((r1).xyxx);r1.xy=nativeValue15.xy;
vec4 nativeValue16=fma(abs((r1).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41000000u,0x41000000u)));r1.zw=nativeValue16.zw;
vec4 nativeValue17=((r1).zwzz)*((r1).xyxx);r1.xy=nativeValue17.xy;
vec4 nativeValue18=fma(abs((r1).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f466666u,0x3f466666u)));r1.zw=nativeValue18.zw;
vec4 nativeValue19=((r1).zwzz)*((r1).xyxx);r1.xy=nativeValue19.xy;
vec4 nativeValue20=fma((r1).xxyx,uintBitsToFloat(uvec4(0x00000000u,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r0).yyzy);r0.yz=nativeValue20.yz;
vec4 nativeValue21=fma((r0).yyzy,(C_cb0[9]).xxyx,(C_cb0[9]).zzwz);r0.yz=nativeValue21.yz;
vec4 nativeValue22=texture(C_t0_s4,((r0).yzyy).xy).wxyz;r0.yzw=nativeValue22.yzw;
vec4 nativeValue23=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue23.yzw;
vec4 nativeValue24=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue24.yzw;
vec4 nativeValue25=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue25.yzw;
vec4 nativeValue26=((r0).yyzw)*((C_cb0[12]).xxyz);r0.yzw=nativeValue26.yzw;
vec4 nativeValue27=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue27.yzw;
vec4 nativeValue28=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue28.yzw;
vec4 nativeValue29=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue29.yzw;
vec4 nativeValue30=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue30.x;
vec4 nativeValue31=sqrt((r1).xxxx);r1.x=nativeValue31.x;
vec4 nativeValue32=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue32.y;
vec4 nativeValue33=sourceSat(fma((r1).xxxx,(C_cb0[109]).xxxx,(C_cb0[109]).yyyy));r1.x=nativeValue33.x;
vec4 nativeValue34=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue34.y;
vec4 nativeValue35=sqrt((r1).yyyy);r2.z=nativeValue35.z;
vec4 nativeValue36=((v3).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue36.xy;
vec4 nativeValue37=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue37.y;
vec4 nativeValue38=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=fma((r0).yyzw,(r3).wwww,(r3).xxyz);r0.yzw=nativeValue41.yzw;
vec4 nativeValue42=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=texture(C_t10_s1,((r2).xyxx).xy).zxyw;r1.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r3).xyzw)+(-((r4).xyzw));r2.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=fma((r1).xxxx,(r2).xyzw,(r4).xyzw);r2.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=((r2).xyzx)*((C_cb8[5]).xyzx);r2.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((r2).wwww,(C_cb8[6]).xyzx,(r2).xyzx);r2.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((r2).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue49.yzw;
vec4 nativeValue50=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue50.x;
vec4 nativeValue51=((r1).yyzy)+(-((v0).wwww));r1.yz=nativeValue51.yz;
vec4 nativeValue52=sourceSat(((r1).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u))));r1.yz=nativeValue52.yz;
vec4 nativeValue53=(-((r1).yyzy))+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)));r1.yz=nativeValue53.yz;
vec4 nativeValue54=fma((C_cb2[5]).xxxx,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue54.x;
vec4 nativeValue55=(-((r1).zzzz))+((r1).yyyy);r1.y=nativeValue55.y;
vec4 nativeValue56=fma((r1).xxxx,(r1).yyyy,(r1).zzzz);r1.x=nativeValue56.x;
vec4 nativeValue57=(-((r1).xzxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue57.xy;
vec4 nativeValue58=((r0).xxxx)*((r1).yyyy);r2.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=((r0).xxxx)*((r1).xxxx);r1.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r0).yzwy)*((r1).wwww);o0.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r0).yzwy)*((r2).xyzx);o1.xyz=nativeValue61.xyz;
vec4 nativeValue62=(r1).wwww;o0.w=nativeValue62.w;
vec4 nativeValue63=(r1).xyzw;o2.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=(r2).wwww;o1.w=nativeValue64.w;
vec4 nativeValue65=(r2).xyzw;o3.xyzw=nativeValue65.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
layout(location=3) out vec4 Native_SV_TARGET3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
