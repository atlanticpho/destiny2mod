#version 430
uniform vec4 C_cb0[105];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s1,((r0).xyxx).xy).yxzw;r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=fma((r0).xxxx,(C_cb0[104]).xxxx,(v0).yyyy);r0.x=nativeValue3.x;
vec4 nativeValue4=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue4.x;
vec4 nativeValue5=fma(abs((r0).xxxx),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue5.x;
vec4 nativeValue6=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue6.x;
vec4 nativeValue7=log2((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=((r0).xxxx)*((v4).xxxx);r0.x=nativeValue8.x;
vec4 nativeValue9=exp2((r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=fma((v0).xxyx,(C_cb0[12]).xxyx,(C_cb0[12]).zzwz);r0.yz=nativeValue10.yz;
vec4 nativeValue11=texture(C_t0_s1,((r0).yzyy).xy).zxyw;r0.yz=nativeValue11.yz;
vec4 nativeValue12=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue12.yz;
vec4 nativeValue13=fma((r0).yyzy,(C_cb0[99]).xxxx,(v0).xxyx);r0.yz=nativeValue13.yz;
vec4 nativeValue14=fma((r0).yyzy,(C_cb0[11]).xxyx,(C_cb0[11]).zzwz);r0.yz=nativeValue14.yz;
vec4 nativeValue15=texture(C_t1_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue15.y;
vec4 nativeValue16=sourceSat(fma((r0).yyyy,(v3).xxxx,(v3).yyyy));r0.y=nativeValue16.y;
vec4 nativeValue17=((r0).xxxx)+((r0).yyyy);r0.x=nativeValue17.x;
vec4 nativeValue18=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue18.x;
vec4 nativeValue19=((r0).xxxx)*((v4).wwww);r0.x=nativeValue19.x;
vec4 nativeValue20=((v3).zzzz)+(uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));r0.y=nativeValue20.y;
vec4 nativeValue21=sourceSat(((r0).yyyy)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r0.y=nativeValue21.y;
vec4 nativeValue22=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue22.y;
vec4 nativeValue23=sourceSat(((r0).yyyy)*((r0).xxxx));r0.x=nativeValue23.x;
vec4 nativeValue24=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue24.x;
vec4 nativeValue25=((v5).xxyx)*((C_cb12[12]).zzwz);r0.yz=nativeValue25.yz;
vec4 nativeValue26=((r0).yyzy)*((C_cb12[12]).xxyx);r0.yz=nativeValue26.yz;
vec4 nativeValue27=intBitsToFloat(sourceFtoi((r0).yzyy));r1.xy=nativeValue27.xy;
vec4 nativeValue28=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue28.zw;
vec4 nativeValue29=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yxzw;r0.y=nativeValue29.y;
vec4 nativeValue30=fma((r0).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.y=nativeValue30.y;
vec4 nativeValue31=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue31.y;
vec4 nativeValue32=((r0).yyyy)+(-((v0).wwww));r0.y=nativeValue32.y;
vec4 nativeValue33=sourceSat(((r0).yyyy)+((r0).yyyy));r0.y=nativeValue33.y;
vec4 nativeValue34=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue34.y;
vec4 nativeValue35=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue35.y;
vec4 nativeValue36=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue36.x;
vec4 nativeValue37=(C_cb13[1]).wwww;r1.xy=nativeValue37.xy;
vec4 nativeValue38=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.z=nativeValue38.z;
vec4 nativeValue39=((r1).xxyz)*((v1).wwww);r0.yzw=nativeValue39.yzw;
vec4 nativeValue40=((r0).yyzw)*((C_cb13[1]).xxxw);r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=uintBitsToFloat(uvec4(0x3da3d6ebu,0x3ec91d10u,0x00000000u,0x00000000u));r1.xy=nativeValue41.xy;
vec4 nativeValue42=(C_cb13[1]).xxxx;r1.z=nativeValue42.z;
vec4 nativeValue43=((r0).yyzw)*((r1).xxyz);r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue44.xyz;
vec4 nativeValue45=sourceSat((C_cb0[97]).xxxx);r0.y=nativeValue45.y;
vec4 nativeValue46=((r0).yyyy)*((r0).xxxx);o0.w=nativeValue46.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD5).w;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
