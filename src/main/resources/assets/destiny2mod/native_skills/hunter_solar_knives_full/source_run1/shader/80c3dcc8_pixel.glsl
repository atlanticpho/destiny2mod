#version 430
uniform vec4 C_cb0[12];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s2;
uniform sampler2D C_t1_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,out vec4 o0){
vec4 r0,r1;
vec4 nativeValue0=((v0).yxyy)+((v7).xyxx);r0.xy=nativeValue0.xy;
vec4 nativeValue1=roundEven((r0).xxxy);r0.zw=nativeValue1.zw;
vec4 nativeValue2=(-((r0).zwzz))+((r0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma(abs((r0).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41000000u,0x41000000u)));r0.zw=nativeValue3.zw;
vec4 nativeValue4=((r0).zwzz)*((r0).xyxx);r0.xy=nativeValue4.xy;
vec4 nativeValue5=fma(abs((r0).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f466666u,0x3f466666u)));r0.zw=nativeValue5.zw;
vec4 nativeValue6=((r0).zwzz)*((r0).xyxx);r0.xy=nativeValue6.xy;
vec4 nativeValue7=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x00000000u,0x00000000u)),(v0).xyxx);r0.xy=nativeValue7.xy;
vec4 nativeValue8=fma((r0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue8.xy;
vec4 nativeValue9=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue9.x;
vec4 nativeValue10=log2((r0).xxxx);r0.x=nativeValue10.x;
vec4 nativeValue11=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue11.x;
vec4 nativeValue12=exp2((r0).xxxx);r0.x=nativeValue12.x;
vec4 nativeValue13=sourceMax((v8).zzzz,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.y=nativeValue13.y;
vec4 nativeValue14=log2((r0).yyyy);r0.y=nativeValue14.y;
vec4 nativeValue15=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue15.y;
vec4 nativeValue16=exp2((r0).yyyy);r0.y=nativeValue16.y;
vec4 nativeValue17=(-((r0).yyyy))+((r0).xxxx);r0.x=nativeValue17.x;
vec4 nativeValue18=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue18.y;
vec4 nativeValue19=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.y=nativeValue19.y;
vec4 nativeValue20=((r0).xxxx)/((r0).yyyy);r0.x=nativeValue20.x;
vec4 nativeValue21=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue21.x;
vec4 nativeValue22=(v8).xxxx;r1.y=nativeValue22.y;
vec4 nativeValue23=(v7).wwww;r1.x=nativeValue23.x;
vec4 nativeValue24=((r1).xxyx)+((v0).yyxy);r0.yz=nativeValue24.yz;
vec4 nativeValue25=roundEven((r0).yzyy);r1.xy=nativeValue25.xy;
vec4 nativeValue26=((r0).yyzy)+(-((r1).xxyx));r0.yz=nativeValue26.yz;
vec4 nativeValue27=fma(abs((r0).yzyy),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue27.xy;
vec4 nativeValue28=((r0).yyzy)*((r1).xxyx);r0.yz=nativeValue28.yz;
vec4 nativeValue29=fma(abs((r0).yzyy),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r1.xy=nativeValue29.xy;
vec4 nativeValue30=((r0).yyzy)*((r1).xxyx);r0.yz=nativeValue30.yz;
vec4 nativeValue31=fma((r0).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x3ca3d70au,0x3ca3d70au,0x00000000u)),(v0).xxyx);r0.yz=nativeValue31.yz;
vec4 nativeValue32=fma((r0).yyzy,(v4).xxyx,(v4).zzwz);r0.yz=nativeValue32.yz;
vec4 nativeValue33=texture(C_t1_s2,((r0).yzyy).xy).yxzw;r0.y=nativeValue33.y;
vec4 nativeValue34=log2((r0).yyyy);r0.y=nativeValue34.y;
vec4 nativeValue35=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue35.y;
vec4 nativeValue36=exp2((r0).yyyy);r0.y=nativeValue36.y;
vec4 nativeValue37=fma((r0).yyyy,(C_cb0[11]).zzzz,uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u)));r0.y=nativeValue37.y;
vec4 nativeValue38=((v6).zzzz)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.z=nativeValue38.z;
vec4 nativeValue39=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))));r0.z=nativeValue39.z;
vec4 nativeValue40=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue40.w;
vec4 nativeValue41=((r0).wwww)*((r0).zzzz);r0.z=nativeValue41.z;
vec4 nativeValue42=sourceSat(((r0).zzzz)*((r0).yyyy));r0.y=nativeValue42.y;
vec4 nativeValue43=((r0).yyyy)*((r0).xxxx);r0.z=nativeValue43.z;
vec4 nativeValue44=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue44.y;
vec4 nativeValue45=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.z=nativeValue45.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue46=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue46.z;
vec4 nativeValue47=sqrt((r0).zzzz);r0.z=nativeValue47.z;
vec4 nativeValue48=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue48.z;
vec4 nativeValue49=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue49.z;
vec4 nativeValue50=sqrt((r0).zzzz);r1.z=nativeValue50.z;
vec4 nativeValue51=((v9).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue51.xy;
vec4 nativeValue52=textureLod(C_t21_s1,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue52.z;
vec4 nativeValue53=textureLod(C_t20_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.w=nativeValue53.w;
vec4 nativeValue54=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue54.w;
vec4 nativeValue55=fma((r0).zzzz,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue55.z;
vec4 nativeValue56=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue56.y;
vec4 nativeValue57=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.x=nativeValue57.x;
vec4 nativeValue58=(v1).wwww;r1.yz=nativeValue58.yz;
vec4 nativeValue59=((r0).xxxx)*((r1).xxyx);r0.xz=nativeValue59.xz;
vec4 nativeValue60=(C_cb13[1]).wwww;r1.w=nativeValue60.w;
vec4 nativeValue61=((r0).xxzx)*((r1).zzwz);r0.xz=nativeValue61.xz;
vec4 nativeValue62=((r0).xxzx)*((C_cb13[1]).wwxw);r0.xz=nativeValue62.xz;
vec4 nativeValue63=((r0).xxxx)*((C_cb13[1]).xxxx);r0.x=nativeValue63.x;
vec4 nativeValue64=((r0).zzzz)*((C_cb8[7]).yyyz);r0.zw=nativeValue64.zw;
vec4 nativeValue65=((r0).zzwz)*(uintBitsToFloat(uvec4(0x00000000u,0x3e93cf70u,0x3d9633ceu,0x00000000u)));r1.yz=nativeValue65.yz;
vec4 nativeValue66=((r0).xxxx)*((C_cb8[7]).xxxx);r1.x=nativeValue66.x;
vec4 nativeValue67=((r0).yyyy)*((r1).xyzx);o0.xyz=nativeValue67.xyz;
vec4 nativeValue68=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue68.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD9;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD8;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD9).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v8.xyzw=(Native_TEXCOORD8).xyzw;v9.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
