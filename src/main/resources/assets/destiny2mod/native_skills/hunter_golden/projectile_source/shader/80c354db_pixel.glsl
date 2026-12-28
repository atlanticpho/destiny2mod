#version 430
uniform vec4 C_cb0[124];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
uniform sampler2D C_t2_s1;
uniform sampler2D C_t3_s3;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,out vec4 o0){
vec4 r0,r1;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,(v4).xyxx,(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=((r0).xyxx)+((v4).zwzz);r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=log2((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue7.x;
vec4 nativeValue8=exp2((r0).xxxx);r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)+(-((C_cb0[98]).xxxx));r0.x=nativeValue9.x;
vec4 nativeValue10=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.y=nativeValue10.y;
vec4 nativeValue11=sqrt((r0).yyyy);r0.y=nativeValue11.y;
vec4 nativeValue12=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e93f6c2u,0x3e93f6c2u,0x3e93f6c2u,0x3e93f6c2u)),uintBitsToFloat(uvec4(0xbe1fb656u,0xbe1fb656u,0xbe1fb656u,0xbe1fb656u))));r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,(r0).xxxx,(C_cb0[98]).xxxx);r0.x=nativeValue13.x;
vec4 nativeValue14=log2((r0).xxxx);r0.x=nativeValue14.x;
vec4 nativeValue15=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[123]).xxxx);r0.y=nativeValue15.y;
vec4 nativeValue16=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue16.x;
vec4 nativeValue17=exp2((r0).xxxx);r0.x=nativeValue17.x;
vec4 nativeValue18=fma((r0).xxxx,(v8).zzzz,(v8).yyyy);r0.x=nativeValue18.x;
vec4 nativeValue19=((v5).wwww)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.y=nativeValue19.y;
vec4 nativeValue20=sourceSat(((r0).yyyy)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r0.y=nativeValue20.y;
vec4 nativeValue21=sourceSat(((r0).yyyy)*((r0).xxxx));r0.x=nativeValue21.x;
vec4 nativeValue22=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue22.x;
vec4 nativeValue23=vec4(dot(((C_cb8[7]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r0.y=nativeValue23.y;
vec4 nativeValue24=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue24.x;
vec4 nativeValue25=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue25.y;
vec4 nativeValue26=sqrt((r0).yyyy);r0.y=nativeValue26.y;
vec4 nativeValue27=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.y=nativeValue27.y;
vec4 nativeValue28=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue28.y;
vec4 nativeValue29=sqrt((r0).yyyy);r1.z=nativeValue29.z;
vec4 nativeValue30=((v9).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue30.xy;
vec4 nativeValue31=textureLod(C_t21_s2,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r0.y=nativeValue31.y;
vec4 nativeValue32=textureLod(C_t20_s2,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r0.z=nativeValue32.z;
vec4 nativeValue33=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue33.xy;
vec4 nativeValue34=intBitsToFloat(sourceFtoi((r1).xyxx));r1.xy=nativeValue34.xy;
vec4 nativeValue35=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue35.z;
vec4 nativeValue36=fma((r0).yyyy,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue36.y;
vec4 nativeValue37=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue37.x;
vec4 nativeValue38=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue38.zw;
vec4 nativeValue39=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yxzw;r0.y=nativeValue39.y;
vec4 nativeValue40=fma((r0).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.y=nativeValue40.y;
vec4 nativeValue41=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue41.y;
vec4 nativeValue42=((r0).yyyy)+(-((v0).wwww));r0.y=nativeValue42.y;
vec4 nativeValue43=sourceSat(((r0).yyyy)+((r0).yyyy));r0.y=nativeValue43.y;
vec4 nativeValue44=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue44.y;
vec4 nativeValue45=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue45.z;
vec4 nativeValue46=((r0).yyyy)+((v7).yyyy);r1.y=nativeValue46.y;
vec4 nativeValue47=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue47.x;
vec4 nativeValue48=fma((v0).xxyx,(v3).xxyx,(v3).zzwz);r0.yz=nativeValue48.yz;
vec4 nativeValue49=texture(C_t2_s1,((r0).yzyy).xy).xyzw;r1.x=nativeValue49.x;
vec4 nativeValue50=texture(C_t3_s3,((r1).xyxx).xy).wxyz;r0.yzw=nativeValue50.yzw;
vec4 nativeValue51=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue51.yzw;
vec4 nativeValue52=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue52.yzw;
vec4 nativeValue53=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue53.yzw;
vec4 nativeValue54=((r0).yyzw)*((v5).xxyz);r0.yzw=nativeValue54.yzw;
vec4 nativeValue55=((r0).yyzw)*((v8).wwww);r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue58.xyz;
vec4 nativeValue59=sourceSat((C_cb0[97]).xxxx);r0.y=nativeValue59.y;
vec4 nativeValue60=((r0).yyyy)*((r0).xxxx);o0.w=nativeValue60.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD8;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v8.xyzw=(Native_TEXCOORD8).xyzw;v9.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
