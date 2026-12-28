#version 430
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t3_s1;
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,vec4 v14,out vec4 o0){
vec4 r0,r1;
vec4 nativeValue0=fma((v0).xyxx,(v4).xyxx,(v4).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t3_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,(v10).zzzz,(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((v10).zzzz,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.xyz=nativeValue5.xyz;
vec4 nativeValue6=sourceMax((v11).yyyy,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue6.w;
vec4 nativeValue7=log2((r0).wwww);r0.w=nativeValue7.w;
vec4 nativeValue8=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue8.w;
vec4 nativeValue9=exp2((r0).wwww);r0.w=nativeValue9.w;
vec4 nativeValue10=(-((r0).wwww))+((r0).xyzx);r0.xyz=nativeValue10.xyz;
vec4 nativeValue11=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue11.w;
vec4 nativeValue12=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue12.w;
vec4 nativeValue13=((r0).xyzx)/((r0).wwww);r0.xyz=nativeValue13.xyz;
vec4 nativeValue14=sourceMax((r0).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyz=nativeValue14.xyz;
vec4 nativeValue15=fma((v0).xyxx,(v5).xyxx,(v5).zwzz);r1.xy=nativeValue15.xy;
vec4 nativeValue16=texture(C_t1_s1,((r1).xyxx).xy).yzwx;r0.w=nativeValue16.w;
vec4 nativeValue17=log2((r0).wwww);r0.w=nativeValue17.w;
vec4 nativeValue18=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue18.w;
vec4 nativeValue19=exp2((r0).wwww);r0.w=nativeValue19.w;
vec4 nativeValue20=texture(C_t2_s1,((v0).xyxx).xy).xyzw;r1.x=nativeValue20.x;
vec4 nativeValue21=log2((r1).xxxx);r1.x=nativeValue21.x;
vec4 nativeValue22=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue22.x;
vec4 nativeValue23=exp2((r1).xxxx);r1.x=nativeValue23.x;
vec4 nativeValue24=((r0).wwww)*((r1).xxxx);r0.w=nativeValue24.w;
vec4 nativeValue25=sourceSat(fma((r0).wwww,(v12).xxxx,(v11).wwww));r0.w=nativeValue25.w;
vec4 nativeValue26=((r0).wwww)*((r0).xyzx);r1.xyz=nativeValue26.xyz;
vec4 nativeValue27=sourceSat(((r0).wwww)*((v0).zzzz));r0.w=nativeValue27.w;
vec4 nativeValue28=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue28.xyz;
vec4 nativeValue29=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue29.x;
vec4 nativeValue30=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue30.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue31=((v13).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue31.xy;
vec4 nativeValue32=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue32.xy;
vec4 nativeValue33=intBitsToFloat(sourceFtoi((r1).xyxx));r1.xy=nativeValue33.xy;
vec4 nativeValue34=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue34.zw;
vec4 nativeValue35=sourceLoad_t10(floatBitsToUint((r1).xyzw)).xyzw;r1.x=nativeValue35.x;
vec4 nativeValue36=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue36.x;
vec4 nativeValue37=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue37.x;
vec4 nativeValue38=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue38.x;
vec4 nativeValue39=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r1.x=nativeValue39.x;
vec4 nativeValue40=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue40.x;
vec4 nativeValue41=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue41.x;
vec4 nativeValue42=((r0).wwww)*((r1).xxxx);r0.w=nativeValue42.w;
vec4 nativeValue43=(v12).yyyy;r1.x=nativeValue43.x;
vec4 nativeValue44=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.z=nativeValue44.z;
vec4 nativeValue45=((r0).xyzx)*((r1).xxzx);r0.xyz=nativeValue45.xyz;
vec4 nativeValue46=(C_cb13[1]).wwww;r1.x=nativeValue46.x;
vec4 nativeValue47=(v12).yyyy;r1.z=nativeValue47.z;
vec4 nativeValue48=((r0).xyzx)*((r1).xxzx);r0.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r0).xyzx)*((C_cb13[1]).xxwx);r0.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r0).xyxx)*((C_cb8[7]).xyxx);r0.xy=nativeValue50.xy;
vec4 nativeValue51=((r0).zzzz)*((C_cb13[1]).xxxx);r0.z=nativeValue51.z;
vec4 nativeValue52=((r0).zzzz)*((C_cb8[7]).zzzz);r1.z=nativeValue52.z;
vec4 nativeValue53=((r0).xyxx)*(uintBitsToFloat(uvec4(0x3ea40e7cu,0x3f02a099u,0x00000000u,0x00000000u)));r1.xy=nativeValue53.xy;
vec4 nativeValue54=((r0).wwww)*((r1).xyzx);o0.xyz=nativeValue54.xyz;
vec4 nativeValue55=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue55.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD10;
in vec4 Native_TEXCOORD11;
in vec4 Native_TEXCOORD12;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 v14;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v10.xyzw=(Native_TEXCOORD10).xyzw;v11.xyzw=(Native_TEXCOORD11).xyzw;v12.xy=(Native_TEXCOORD12).xy;v13.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,v14,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
