#version 430
uniform vec4 C_cb0[12];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0){
vec4 r0,r1;
vec4 nativeValue0=texture(C_t0_s1,((v0).xyxx).xy).xwyz;r0.xy=nativeValue0.xy;
vec4 nativeValue1=log2((r0).xyxx);r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=exp2((r0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.x=nativeValue4.x;
vec4 nativeValue5=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.x=nativeValue5.x;
vec4 nativeValue6=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue6.x;
vec4 nativeValue7=sourceSat(((r0).yyyy)*((v1).wwww));r0.z=nativeValue7.z;
vec4 nativeValue8=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x00000000u,0x3f800000u)));r0.yw=nativeValue8.yw;
vec4 nativeValue9=((r0).zzzz)*((r0).xxxx);r1.x=nativeValue9.x;
vec4 nativeValue10=sourceSat(((r0).zzzz)*((v0).zzzz));r0.z=nativeValue10.z;
vec4 nativeValue11=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.x=nativeValue11.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue12=((v3).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue12.xy;
vec4 nativeValue13=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue13.xy;
vec4 nativeValue14=intBitsToFloat(sourceFtoi((r1).xyxx));r1.xy=nativeValue14.xy;
vec4 nativeValue15=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue15.zw;
vec4 nativeValue16=sourceLoad_t10(floatBitsToUint((r1).xyzw)).xyzw;r1.x=nativeValue16.x;
vec4 nativeValue17=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue17.x;
vec4 nativeValue18=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue18.x;
vec4 nativeValue19=fma((r0).wwww,(C_cb0[11]).xxxx,(v0).wwww);r0.w=nativeValue19.w;
vec4 nativeValue20=((r0).yyyy)*((C_cb0[11]).xxxx);r0.y=nativeValue20.y;
vec4 nativeValue21=(-((r0).wwww))+((r1).xxxx);r0.w=nativeValue21.w;
vec4 nativeValue22=sourceSat(((r0).wwww)/((r0).yyyy));r0.y=nativeValue22.y;
vec4 nativeValue23=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue23.y;
vec4 nativeValue24=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue24.y;
vec4 nativeValue25=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue25.y;
vec4 nativeValue26=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.y=nativeValue26.y;
vec4 nativeValue27=(C_cb0[11]).yyyy;r1.xw=nativeValue27.xw;
vec4 nativeValue28=((r0).xxxx)*((r1).xxyx);r0.xz=nativeValue28.xz;
vec4 nativeValue29=(C_cb13[1]).wwww;r1.z=nativeValue29.z;
vec4 nativeValue30=((r1).zzwz)*((r0).xxzx);r0.xz=nativeValue30.xz;
vec4 nativeValue31=((r0).xxzx)*((C_cb13[1]).xxwx);r0.xz=nativeValue31.xz;
vec4 nativeValue32=((r0).xxxx)*((C_cb8[7]).xxxy);r0.xw=nativeValue32.xw;
vec4 nativeValue33=((r0).zzzz)*((C_cb13[1]).xxxx);r0.z=nativeValue33.z;
vec4 nativeValue34=((r0).zzzz)*((C_cb8[7]).zzzz);r1.z=nativeValue34.z;
vec4 nativeValue35=((r0).xwxx)*(uintBitsToFloat(uvec4(0x3dedf8b1u,0x3f087ffeu,0x00000000u,0x00000000u)));r1.xy=nativeValue35.xy;
vec4 nativeValue36=((r0).yyyy)*((r1).xyzx);o0.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue37.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
