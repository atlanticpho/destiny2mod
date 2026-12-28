#version 430
uniform vec4 C_cb0[120];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[14];
uniform vec4 C_cb2[6];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t0_s1;
uniform sampler3D C_t21_s4;
uniform sampler2D C_t20_s4;
uniform sampler2D C_t11_s3;
uniform sampler2D C_t13_s3;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=fma((v7).xyxx,(C_cb12[12]).zwzz,uintBitsToFloat(uvec4(0xbf000000u,0xbf19999au,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue1.x;
vec4 nativeValue2=sqrt((r0).xxxx);r0.x=nativeValue2.x;
vec4 nativeValue3=((r0).xxxx)+((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue4.x;
vec4 nativeValue5=log2((r0).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=((r0).xxxx)*((C_cb0[110]).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=exp2((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=((C_cb0[12]).zzzz)*((C_cb12[13]).yyyy);r0.y=nativeValue8.y;
vec4 nativeValue9=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=fma((v0).xxyx,(v3).xxyx,(v3).zzwz);r0.yz=nativeValue10.yz;
vec4 nativeValue11=texture(C_t2_s1,((r0).yzyy).xy).zxyw;r0.yz=nativeValue11.yz;
vec4 nativeValue12=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue12.yz;
vec4 nativeValue13=fma((r0).yyzy,(C_cb0[11]).wwww,(v0).xxyx);r0.yz=nativeValue13.yz;
vec4 nativeValue14=fma((r0).yzyy,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r1.xy=nativeValue14.xy;
vec4 nativeValue15=texture(C_t1_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue15.y;
vec4 nativeValue16=sourceSat(fma((r0).yyyy,(v4).xxxx,(v4).yyyy));r0.y=nativeValue16.y;
vec4 nativeValue17=texture(C_t0_s1,((r1).xyxx).xy).yzxw;r0.z=nativeValue17.z;
vec4 nativeValue18=sourceSat(fma((r0).zzzz,(v4).zzzz,(v4).wwww));r0.z=nativeValue18.z;
vec4 nativeValue19=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue19.y;
vec4 nativeValue20=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue20.x;
vec4 nativeValue21=sourceSat(((r0).xxxx)*((v6).xxxx));r0.x=nativeValue21.x;
vec4 nativeValue22=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue22.y;
vec4 nativeValue23=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue23.x;
vec4 nativeValue24=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue24.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue25=((v0).xxyx)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue25.yz;
vec4 nativeValue26=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.y=nativeValue26.y;
vec4 nativeValue27=sqrt((r0).yyyy);r0.y=nativeValue27.y;
vec4 nativeValue28=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x40354d98u,0x40354d98u,0x40354d98u,0x40354d98u)),uintBitsToFloat(uvec4(0xbe624420u,0xbe624420u,0xbe624420u,0xbe624420u))));r0.y=nativeValue28.y;
vec4 nativeValue29=(-((C_cb0[97]).xyzx))+((C_cb0[98]).xyzx);r1.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((r0).yyyy,(r1).xxyz,(C_cb0[97]).xxyz);r0.yzw=nativeValue30.yzw;
vec4 nativeValue31=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue31.yzw;
vec4 nativeValue32=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue32.yzw;
vec4 nativeValue33=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r0).yyzw)*((v6).yyyy);r0.yzw=nativeValue34.yzw;
vec4 nativeValue35=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue35.yzw;
vec4 nativeValue36=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue36.yzw;
vec4 nativeValue37=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue37.yzw;
vec4 nativeValue38=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue38.x;
vec4 nativeValue39=sqrt((r1).xxxx);r1.x=nativeValue39.x;
vec4 nativeValue40=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue40.y;
vec4 nativeValue41=sourceSat(fma((r1).xxxx,(C_cb0[119]).xxxx,(C_cb0[119]).yyyy));r1.x=nativeValue41.x;
vec4 nativeValue42=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue42.y;
vec4 nativeValue43=sqrt((r1).yyyy);r2.z=nativeValue43.z;
vec4 nativeValue44=((v7).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue44.xy;
vec4 nativeValue45=textureLod(C_t21_s4,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue45.y;
vec4 nativeValue46=textureLod(C_t20_s4,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=fma((r0).yyzw,(r3).wwww,(r3).xxyz);r0.yzw=nativeValue49.yzw;
vec4 nativeValue50=texture(C_t11_s3,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=texture(C_t13_s3,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=texture(C_t10_s2,((r2).xyxx).xy).zxyw;r1.yzw=nativeValue52.yzw;
vec4 nativeValue53=((r3).xyzw)+(-((r4).xyzw));r2.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=fma((r1).xxxx,(r2).xyzw,(r4).xyzw);r2.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r2).xyzx)*((C_cb8[5]).xyzx);r2.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r2).wwww,(C_cb8[6]).xyzx,(r2).xyzx);r2.xyz=nativeValue56.xyz;
vec4 nativeValue57=fma((r2).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue58.x;
vec4 nativeValue59=((r1).yyzy)+(-((v0).wwww));r1.yz=nativeValue59.yz;
vec4 nativeValue60=sourceSat(((r1).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u))));r1.yz=nativeValue60.yz;
vec4 nativeValue61=(-((r1).yyzy))+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)));r1.yz=nativeValue61.yz;
vec4 nativeValue62=fma((C_cb2[5]).xxxx,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue62.x;
vec4 nativeValue63=(-((r1).zzzz))+((r1).yyyy);r1.y=nativeValue63.y;
vec4 nativeValue64=fma((r1).xxxx,(r1).yyyy,(r1).zzzz);r1.x=nativeValue64.x;
vec4 nativeValue65=(-((r1).xzxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue65.xy;
vec4 nativeValue66=((r0).xxxx)*((r1).yyyy);r2.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=((r0).xxxx)*((r1).xxxx);r1.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((r0).yzwy)*((r1).wwww);o0.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r0).yzwy)*((r2).xyzx);o1.xyz=nativeValue69.xyz;
vec4 nativeValue70=(r1).wwww;o0.w=nativeValue70.w;
vec4 nativeValue71=(r1).xyzw;o2.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=(r2).wwww;o1.w=nativeValue72.w;
vec4 nativeValue73=(r2).xyzw;o3.xyzw=nativeValue73.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD6;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
layout(location=3) out vec4 Native_SV_TARGET3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v6.xy=(Native_TEXCOORD6).xy;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
