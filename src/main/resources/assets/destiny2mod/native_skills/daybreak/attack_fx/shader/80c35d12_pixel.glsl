#version 430
uniform vec4 C_cb0[151];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t3_s2;
uniform sampler2D C_t2_s2;
uniform sampler2D C_t4_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,out vec4 o0){
vec4 r0,r1;
vec4 nativeValue0=((v6).wwww)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue0.x;
vec4 nativeValue1=sourceSat(((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r0.x=nativeValue1.x;
vec4 nativeValue2=log2((r0).xxxx);r0.x=nativeValue2.x;
vec4 nativeValue3=((r0).xxxx)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r0.x=nativeValue3.x;
vec4 nativeValue4=exp2((r0).xxxx);r0.x=nativeValue4.x;
vec4 nativeValue5=fma((v0).xxyx,(v5).xxyx,(v5).zzwz);r0.yz=nativeValue5.yz;
vec4 nativeValue6=texture(C_t3_s2,((r0).yzyy).xy).zxyw;r0.yz=nativeValue6.yz;
vec4 nativeValue7=fma((r0).yyzy,(v9).wwww,(v0).xxyx);r0.yz=nativeValue7.yz;
vec4 nativeValue8=fma((v9).wwww,uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)),(r0).yyzy);r0.yz=nativeValue8.yz;
vec4 nativeValue9=fma((r0).yyzy,(C_cb0[9]).xxyx,(C_cb0[9]).zzwz);r0.yz=nativeValue9.yz;
vec4 nativeValue10=texture(C_t2_s2,((r0).yzyy).xy).yxzw;r0.y=nativeValue10.y;
vec4 nativeValue11=fma((v0).xxxy,(v4).xxxy,(v4).zzzw);r0.zw=nativeValue11.zw;
vec4 nativeValue12=texture(C_t4_s2,((r0).zwzz).xy).yzxw;r0.z=nativeValue12.z;
vec4 nativeValue13=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue13.y;
vec4 nativeValue14=log2((r0).yyyy);r0.z=nativeValue14.z;
vec4 nativeValue15=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[150]).xxxx);r0.w=nativeValue15.w;
vec4 nativeValue16=((r0).zzzz)*((r0).wwww);r0.z=nativeValue16.z;
vec4 nativeValue17=exp2((r0).zzzz);r0.z=nativeValue17.z;
vec4 nativeValue18=fma((r0).zzzz,(v11).xxxx,(v10).wwww);r0.z=nativeValue18.z;
vec4 nativeValue19=sourceSat(((r0).xxxx)*((r0).zzzz));r0.x=nativeValue19.x;
vec4 nativeValue20=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue20.x;
vec4 nativeValue21=vec4(dot(((C_cb8[7]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r0.z=nativeValue21.z;
vec4 nativeValue22=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue22.x;
vec4 nativeValue23=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue23.z;
vec4 nativeValue24=sqrt((r0).zzzz);r0.z=nativeValue24.z;
vec4 nativeValue25=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue25.z;
vec4 nativeValue26=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue26.z;
vec4 nativeValue27=sqrt((r0).zzzz);r1.z=nativeValue27.z;
vec4 nativeValue28=((v12).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue28.xy;
vec4 nativeValue29=textureLod(C_t21_s1,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue29.z;
vec4 nativeValue30=textureLod(C_t20_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.w=nativeValue30.w;
vec4 nativeValue31=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue31.xy;
vec4 nativeValue32=intBitsToFloat(sourceFtoi((r1).xyxx));r1.xy=nativeValue32.xy;
vec4 nativeValue33=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue33.w;
vec4 nativeValue34=fma((r0).zzzz,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue34.z;
vec4 nativeValue35=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue35.x;
vec4 nativeValue36=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue36.zw;
vec4 nativeValue37=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue37.z;
vec4 nativeValue38=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue38.z;
vec4 nativeValue39=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue39.z;
vec4 nativeValue40=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3b7f9726u,0x3b7f9726u,0x3b7f9726u,0x3b7f9726u)),(v0).wwww);r0.w=nativeValue40.w;
vec4 nativeValue41=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e7cd35bu,0x3e7cd35bu,0x3e7cd35bu,0x3e7cd35bu)),uintBitsToFloat(uvec4(0x3d3851ecu,0x3d3851ecu,0x3d3851ecu,0x3d3851ecu)));r0.y=nativeValue41.y;
vec4 nativeValue42=((r0).wwww)+(uintBitsToFloat(uvec4(0x3bf5c28fu,0x3bf5c28fu,0x3bf5c28fu,0x3bf5c28fu)));r0.w=nativeValue42.w;
vec4 nativeValue43=(-((r0).wwww))+((r0).zzzz);r0.z=nativeValue43.z;
vec4 nativeValue44=sourceSat(((r0).zzzz)/((r0).yyyy));r0.y=nativeValue44.y;
vec4 nativeValue45=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue45.y;
vec4 nativeValue46=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue46.z;
vec4 nativeValue47=((r0).yyyy)+((v10).xxxx);r1.y=nativeValue47.y;
vec4 nativeValue48=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue48.x;
vec4 nativeValue49=fma((v0).xxyx,(v3).xxyx,(v3).zzwz);r0.yz=nativeValue49.yz;
vec4 nativeValue50=texture(C_t0_s2,((r0).yzyy).xy).xyzw;r1.x=nativeValue50.x;
vec4 nativeValue51=texture(C_t1_s3,((r1).xyxx).xy).wxyz;r0.yzw=nativeValue51.yzw;
vec4 nativeValue52=sourceMax(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(C_cb0[13]).xxxx);r1.x=nativeValue52.x;
vec4 nativeValue53=log2((r1).xxxx);r1.x=nativeValue53.x;
vec4 nativeValue54=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue54.x;
vec4 nativeValue55=exp2((r1).xxxx);r1.x=nativeValue55.x;
vec4 nativeValue56=((r0).yyzw)+(-((r1).xxxx));r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue57.x;
vec4 nativeValue58=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.x=nativeValue58.x;
vec4 nativeValue59=((r0).yyzw)/((r1).xxxx);r0.yzw=nativeValue59.yzw;
vec4 nativeValue60=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue60.yzw;
vec4 nativeValue61=((r0).yyzw)*((v6).xxyz);r0.yzw=nativeValue61.yzw;
vec4 nativeValue62=((r0).yyzw)*((v11).yyyy);r0.yzw=nativeValue62.yzw;
vec4 nativeValue63=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue63.yzw;
vec4 nativeValue64=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue64.yzw;
vec4 nativeValue65=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue65.xyz;
vec4 nativeValue66=sourceSat((C_cb0[97]).xxxx);r0.y=nativeValue66.y;
vec4 nativeValue67=((r0).yyyy)*((r0).xxxx);o0.w=nativeValue67.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD9;
in vec4 Native_TEXCOORD10;
in vec4 Native_TEXCOORD11;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v9.xyzw=(Native_TEXCOORD9).xyzw;v10.xyzw=(Native_TEXCOORD10).xyzw;v11.xy=(Native_TEXCOORD11).xy;v12.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
