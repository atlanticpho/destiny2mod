#version 430
uniform vec4 C_cb0[124];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s2;
uniform sampler2D C_t1_s2;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;
uniform sampler2D C_t10_load;uniform int C_t10_mipCount;uniform vec4 C_t10_outOfBounds;
vec4 sourceLoad_t10(uvec4 address){if(address.w>=uint(C_t10_mipCount))return C_t10_outOfBounds;ivec2 extent=textureSize(C_t10_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t10_outOfBounds;return texelFetch(C_t10_load,ivec2(address.xy),int(address.w));}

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue1.x;
vec4 nativeValue2=log2((r0).xxxx);r0.x=nativeValue2.x;
vec4 nativeValue3=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue3.x;
vec4 nativeValue4=exp2((r0).xxxx);r0.x=nativeValue4.x;
vec4 nativeValue5=sourceMax((v7).xxxx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.y=nativeValue5.y;
vec4 nativeValue6=log2((r0).yyyy);r0.y=nativeValue6.y;
vec4 nativeValue7=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue7.y;
vec4 nativeValue8=exp2((r0).yyyy);r0.y=nativeValue8.y;
vec4 nativeValue9=(-((r0).yyyy))+((r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue10.y;
vec4 nativeValue11=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.y=nativeValue11.y;
vec4 nativeValue12=((r0).xxxx)/((r0).yyyy);r0.x=nativeValue12.x;
vec4 nativeValue13=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue13.x;
vec4 nativeValue14=((v0).yyxy)+((v6).xxyx);r0.yz=nativeValue14.yz;
vec4 nativeValue15=roundEven((r0).yzyy);r1.xy=nativeValue15.xy;
vec4 nativeValue16=((r0).yyzy)+(-((r1).xxyx));r0.yz=nativeValue16.yz;
vec4 nativeValue17=fma(abs((r0).yzyy),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue17.xy;
vec4 nativeValue18=((r0).yyzy)*((r1).xxyx);r0.yz=nativeValue18.yz;
vec4 nativeValue19=fma(abs((r0).yzyy),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r1.xy=nativeValue19.xy;
vec4 nativeValue20=((r0).yyzy)*((r1).xxyx);r0.yz=nativeValue20.yz;
vec4 nativeValue21=fma((r0).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x3c23d70au,0x3c23d70au,0x00000000u)),(v0).xxyx);r0.yz=nativeValue21.yz;
vec4 nativeValue22=((v6).wwww)*((C_cb0[123]).xxxx);r0.w=nativeValue22.w;
vec4 nativeValue23=floor((r0).wwww);r0.w=nativeValue23.w;
vec4 nativeValue24=((r0).wwww)*((C_cb0[120]).xyxx);r1.xy=nativeValue24.xy;
vec4 nativeValue25=fma((r0).yyzy,(C_cb0[119]).xxyx,(r1).xxyx);r0.yz=nativeValue25.yz;
vec4 nativeValue26=texture(C_t1_s2,((r0).yzyy).xy).yxzw;r0.y=nativeValue26.y;
vec4 nativeValue27=log2((r0).yyyy);r0.y=nativeValue27.y;
vec4 nativeValue28=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue28.y;
vec4 nativeValue29=exp2((r0).yyyy);r0.y=nativeValue29.y;
vec4 nativeValue30=sourceSat(((r0).yyyy)*((v7).zzzz));r0.z=nativeValue30.z;
vec4 nativeValue31=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e99999au,0x00000000u,0xbf4ccccdu)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f4ccccdu)));r0.yw=nativeValue31.yw;
vec4 nativeValue32=((r0).zzzz)*((r0).xxxx);r1.x=nativeValue32.x;
vec4 nativeValue33=sourceSat(((r0).zzzz)*((v0).zzzz));r0.z=nativeValue33.z;
vec4 nativeValue34=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.x=nativeValue34.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue35=((r0).yyyy)*((v7).yyyy);r0.y=nativeValue35.y;
vec4 nativeValue36=fma((r0).wwww,(v7).yyyy,(v0).wwww);r0.w=nativeValue36.w;
vec4 nativeValue37=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue37.zw;
vec4 nativeValue38=((v8).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue38.xy;
vec4 nativeValue39=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue39.xy;
vec4 nativeValue40=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue40.xy;
vec4 nativeValue41=sourceLoad_t10(floatBitsToUint((r1).xyzw)).xyzw;r1.x=nativeValue41.x;
vec4 nativeValue42=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue42.x;
vec4 nativeValue43=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue43.x;
vec4 nativeValue44=(-((r0).wwww))+((r1).xxxx);r0.w=nativeValue44.w;
vec4 nativeValue45=sourceSat(((r0).wwww)/((r0).yyyy));r0.y=nativeValue45.y;
vec4 nativeValue46=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue46.y;
vec4 nativeValue47=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue47.y;
vec4 nativeValue48=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue48.w;
vec4 nativeValue49=sqrt((r0).wwww);r0.w=nativeValue49.w;
vec4 nativeValue50=((r0).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.w=nativeValue50.w;
vec4 nativeValue51=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue51.w;
vec4 nativeValue52=sqrt((r0).wwww);r2.z=nativeValue52.z;
vec4 nativeValue53=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzwx;r0.w=nativeValue53.w;
vec4 nativeValue54=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).wxyz;r1.x=nativeValue54.x;
vec4 nativeValue55=((r1).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue55.x;
vec4 nativeValue56=fma((r0).wwww,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue56.w;
vec4 nativeValue57=((r0).wwww)*((r0).zzzz);r0.z=nativeValue57.z;
vec4 nativeValue58=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue58.y;
vec4 nativeValue59=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.x=nativeValue59.x;
vec4 nativeValue60=(v7).wwww;r1.yz=nativeValue60.yz;
vec4 nativeValue61=((r0).xxxx)*((r1).xxyx);r0.xz=nativeValue61.xz;
vec4 nativeValue62=(C_cb13[1]).wwww;r1.w=nativeValue62.w;
vec4 nativeValue63=((r0).xxzx)*((r1).zzwz);r0.xz=nativeValue63.xz;
vec4 nativeValue64=((r0).xxzx)*((C_cb13[1]).wwxw);r0.xz=nativeValue64.xz;
vec4 nativeValue65=((r0).xxxx)*((C_cb13[1]).xxxx);r0.x=nativeValue65.x;
vec4 nativeValue66=((r0).zzzz)*((C_cb8[7]).yyyz);r0.zw=nativeValue66.zw;
vec4 nativeValue67=((r0).zzwz)*(uintBitsToFloat(uvec4(0x00000000u,0x3f15286bu,0x3eaa1af8u,0x00000000u)));r1.yz=nativeValue67.yz;
vec4 nativeValue68=((r0).xxxx)*((C_cb8[7]).xxxx);r1.x=nativeValue68.x;
vec4 nativeValue69=((r0).yyyy)*((r1).xyzx);o0.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue70.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD7;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v8.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
