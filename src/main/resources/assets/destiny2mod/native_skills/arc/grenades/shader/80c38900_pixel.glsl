#version 430
uniform vec4 C_cb0[98];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t3_s2;
uniform sampler2D C_t2_s2;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;
uniform sampler2D C_t0_s2;
uniform sampler2D C_t1_s3;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=texture(C_t3_s2,((v0).xyxx).xy).xyzw;r0.xy=nativeValue0.xy;
vec4 nativeValue1=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x00000000u,0x00000000u)),(v0).xyxx);r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbba3d70au,0xbba3d70au,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=((r0).yyyx)+((v6).yyyz);r0.zw=nativeValue3.zw;
vec4 nativeValue4=roundEven((r0).zwzz);r1.xy=nativeValue4.xy;
vec4 nativeValue5=((r0).zzzw)+(-((r1).xxxy));r0.zw=nativeValue5.zw;
vec4 nativeValue6=fma(abs((r0).zwzz),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue6.xy;
vec4 nativeValue7=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue7.zw;
vec4 nativeValue8=fma(abs((r0).zwzz),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r1.xy=nativeValue8.xy;
vec4 nativeValue9=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue9.zw;
vec4 nativeValue10=fma((r0).zwzz,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue10.xy;
vec4 nativeValue11=texture(C_t2_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue11.x;
vec4 nativeValue12=log2((r0).xxxx);r0.x=nativeValue12.x;
vec4 nativeValue13=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue13.x;
vec4 nativeValue14=exp2((r0).xxxx);r0.x=nativeValue14.x;
vec4 nativeValue15=sourceSat(((r0).xxxx)*((v6).wwww));r0.y=nativeValue15.y;
vec4 nativeValue16=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue16.x;
vec4 nativeValue17=fma((r0).xxxx,(C_cb0[11]).yyyy,(v0).wwww);r0.x=nativeValue17.x;
vec4 nativeValue18=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue18.y;
vec4 nativeValue19=vec4(dot(((C_cb8[7]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r0.z=nativeValue19.z;
vec4 nativeValue20=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue20.y;
vec4 nativeValue21=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue21.z;
vec4 nativeValue22=sqrt((r0).zzzz);r0.z=nativeValue22.z;
vec4 nativeValue23=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue23.z;
vec4 nativeValue24=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue24.z;
vec4 nativeValue25=sqrt((r0).zzzz);r1.z=nativeValue25.z;
vec4 nativeValue26=((v7).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue26.xy;
vec4 nativeValue27=textureLod(C_t21_s1,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue27.z;
vec4 nativeValue28=textureLod(C_t20_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.w=nativeValue28.w;
vec4 nativeValue29=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue29.xy;
vec4 nativeValue30=intBitsToFloat(sourceFtoi((r1).xyxx));r1.xy=nativeValue30.xy;
vec4 nativeValue31=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue31.w;
vec4 nativeValue32=fma((r0).zzzz,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue32.z;
vec4 nativeValue33=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue33.y;
vec4 nativeValue34=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue34.zw;
vec4 nativeValue35=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue35.z;
vec4 nativeValue36=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue36.z;
vec4 nativeValue37=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue37.z;
vec4 nativeValue38=(-((r0).xxxx))+((r0).zzzz);r0.x=nativeValue38.x;
vec4 nativeValue39=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))*((C_cb0[11]).yyyy);r0.z=nativeValue39.z;
vec4 nativeValue40=sourceSat(((r0).xxxx)/((r0).zzzz));r0.x=nativeValue40.x;
vec4 nativeValue41=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue41.y;
vec4 nativeValue42=(-((r1).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue42.x;
vec4 nativeValue43=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue43.x;
vec4 nativeValue44=((v0).xxyx)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue44.yz;
vec4 nativeValue45=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.w=nativeValue45.w;
vec4 nativeValue46=((r0).wwww)*((r0).wwww);r0.w=nativeValue46.w;
vec4 nativeValue47=((r0).wwww)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r0.w=nativeValue47.w;
vec4 nativeValue48=fma((r0).yyzy,(r0).wwww,(v0).xxyx);r0.yz=nativeValue48.yz;
vec4 nativeValue49=(v6).xxxx;r2.y=nativeValue49.y;
vec4 nativeValue50=(v5).wwww;r2.x=nativeValue50.x;
vec4 nativeValue51=((r0).zzzy)+((r2).xxxy);r1.zw=nativeValue51.zw;
vec4 nativeValue52=roundEven((r1).zwzz);r2.xy=nativeValue52.xy;
vec4 nativeValue53=((r1).zzzw)+(-((r2).xxxy));r1.zw=nativeValue53.zw;
vec4 nativeValue54=fma(abs((r1).zwzz),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r2.xy=nativeValue54.xy;
vec4 nativeValue55=((r1).zzzw)*((r2).xxxy);r1.zw=nativeValue55.zw;
vec4 nativeValue56=fma(abs((r1).zwzz),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r2.xy=nativeValue56.xy;
vec4 nativeValue57=((r1).zzzw)*((r2).xxxy);r1.zw=nativeValue57.zw;
vec4 nativeValue58=fma((r1).zzwz,uintBitsToFloat(uvec4(0x00000000u,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r0).yyzy);r0.yz=nativeValue58.yz;
vec4 nativeValue59=fma((r0).yyzy,(v3).xxyx,(v3).zzwz);r0.yz=nativeValue59.yz;
vec4 nativeValue60=texture(C_t0_s2,((r0).yzyy).xy).xyzw;r1.x=nativeValue60.x;
vec4 nativeValue61=texture(C_t1_s3,((r1).xyxx).xy).wxyz;r0.yzw=nativeValue61.yzw;
vec4 nativeValue62=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xbced7eedu,0xbced7eedu,0xbced7eedu)));r0.yzw=nativeValue62.yzw;
vec4 nativeValue63=log2((C_cb0[11]).xxxx);r1.x=nativeValue63.x;
vec4 nativeValue64=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue64.x;
vec4 nativeValue65=exp2((r1).xxxx);r1.x=nativeValue65.x;
vec4 nativeValue66=((r1).xxxx)+(uintBitsToFloat(uvec4(0xbced7eedu,0xbced7eedu,0xbced7eedu,0xbced7eedu)));r1.x=nativeValue66.x;
vec4 nativeValue67=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.x=nativeValue67.x;
vec4 nativeValue68=((r0).yyzw)/((r1).xxxx);r0.yzw=nativeValue68.yzw;
vec4 nativeValue69=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue69.yzw;
vec4 nativeValue70=((r0).yyzw)*((C_cb0[11]).zzzz);r0.yzw=nativeValue70.yzw;
vec4 nativeValue71=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue71.yzw;
vec4 nativeValue72=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue72.yzw;
vec4 nativeValue73=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue73.xyz;
vec4 nativeValue74=sourceSat((C_cb0[97]).xxxx);r0.y=nativeValue74.y;
vec4 nativeValue75=((r0).yyyy)*((r0).xxxx);o0.w=nativeValue75.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
