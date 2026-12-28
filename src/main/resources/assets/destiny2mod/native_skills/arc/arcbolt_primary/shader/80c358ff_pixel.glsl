#version 430
uniform vec4 C_cb0[98];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;
uniform sampler2D C_t0_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=sourceMax((v4).wwww,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.x=nativeValue0.x;
vec4 nativeValue1=log2((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue2.x;
vec4 nativeValue3=exp2((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue4.x;
vec4 nativeValue5=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.y=nativeValue5.y;
vec4 nativeValue6=((r0).xxxx)/((r0).yyyy);r0.x=nativeValue6.x;
vec4 nativeValue7=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue7.x;
vec4 nativeValue8=(v5).wwww;r1.xy=nativeValue8.xy;
vec4 nativeValue9=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.z=nativeValue9.z;
vec4 nativeValue10=((r0).xxxx)*((r1).xyzx);r0.xyz=nativeValue10.xyz;
vec4 nativeValue11=(C_cb13[1]).wwww;r1.xy=nativeValue11.xy;
vec4 nativeValue12=(v5).wwww;r1.z=nativeValue12.z;
vec4 nativeValue13=((r0).xyzx)*((r1).xyzx);r0.xyz=nativeValue13.xyz;
vec4 nativeValue14=((r0).xyzx)*((C_cb13[1]).xxwx);r0.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat(uvec4(0x3dedf8b1u,0x3f087ffeu,0x00000000u,0x00000000u));r1.xy=nativeValue15.xy;
vec4 nativeValue16=(C_cb13[1]).xxxx;r1.z=nativeValue16.z;
vec4 nativeValue17=((r0).xyzx)*((r1).xyzx);r0.xyz=nativeValue17.xyz;
vec4 nativeValue18=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue18.w;
vec4 nativeValue19=sqrt((r0).wwww);r0.w=nativeValue19.w;
vec4 nativeValue20=((r0).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.w=nativeValue20.w;
vec4 nativeValue21=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue21.w;
vec4 nativeValue22=sqrt((r0).wwww);r1.z=nativeValue22.z;
vec4 nativeValue23=((v6).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue23.xy;
vec4 nativeValue24=textureLod(C_t21_s1,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzwx;r0.w=nativeValue24.w;
vec4 nativeValue25=textureLod(C_t20_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r1.z=nativeValue25.z;
vec4 nativeValue26=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue26.xy;
vec4 nativeValue27=intBitsToFloat(sourceFtoi((r1).xyxx));r2.xy=nativeValue27.xy;
vec4 nativeValue28=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue28.x;
vec4 nativeValue29=fma((r0).wwww,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue29.w;
vec4 nativeValue30=fma((v0).xyxx,(v3).xyxx,(v3).zwzz);r1.xy=nativeValue30.xy;
vec4 nativeValue31=texture(C_t0_s2,((r1).xyxx).xy).xyzw;r1.x=nativeValue31.x;
vec4 nativeValue32=log2((r1).xxxx);r1.x=nativeValue32.x;
vec4 nativeValue33=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue33.x;
vec4 nativeValue34=exp2((r1).xxxx);r1.x=nativeValue34.x;
vec4 nativeValue35=sourceSat(fma((r1).xxxx,(v5).zzzz,(v5).yyyy));r1.y=nativeValue35.y;
vec4 nativeValue36=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x3f800000u,0x00000000u)));r1.xz=nativeValue36.xz;
vec4 nativeValue37=sourceSat(((r1).yyyy)*((v0).zzzz));r1.y=nativeValue37.y;
vec4 nativeValue38=vec4(dot(((C_cb8[7]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.w=nativeValue38.w;
vec4 nativeValue39=((r1).wwww)*((r1).yyyy);r1.y=nativeValue39.y;
vec4 nativeValue40=((r0).wwww)*((r1).yyyy);r0.w=nativeValue40.w;
vec4 nativeValue41=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue41.zw;
vec4 nativeValue42=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yxzw;r1.y=nativeValue42.y;
vec4 nativeValue43=fma((r1).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.y=nativeValue43.y;
vec4 nativeValue44=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).yyyy);r1.y=nativeValue44.y;
vec4 nativeValue45=fma((r1).zzzz,(v5).xxxx,(v0).wwww);r1.z=nativeValue45.z;
vec4 nativeValue46=((r1).xxxx)*((v5).xxxx);r1.x=nativeValue46.x;
vec4 nativeValue47=(-((r1).zzzz))+((r1).yyyy);r1.y=nativeValue47.y;
vec4 nativeValue48=sourceSat(((r1).yyyy)/((r1).xxxx));r1.x=nativeValue48.x;
vec4 nativeValue49=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue49.x;
vec4 nativeValue50=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue50.x;
vec4 nativeValue51=((r0).wwww)*((r1).xxxx);r0.w=nativeValue51.w;
vec4 nativeValue52=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue52.xyz;
vec4 nativeValue53=sourceSat((C_cb0[97]).xxxx);r0.x=nativeValue53.x;
vec4 nativeValue54=((r0).xxxx)*((r0).wwww);o0.w=nativeValue54.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
