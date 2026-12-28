#version 430
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s2;
uniform sampler2D C_t1_s3;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.zw=nativeValue0.zw;
vec4 nativeValue1=((v7).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue1.xy;
vec4 nativeValue2=((r1).xyxx)*((C_cb12[12]).xyxx);r2.xy=nativeValue2.xy;
vec4 nativeValue3=intBitsToFloat(sourceFtoi((r2).xyxx));r0.xy=nativeValue3.xy;
vec4 nativeValue4=sourceLoad_t10(floatBitsToUint((r0).xyzw)).xyzw;r0.x=nativeValue4.x;
vec4 nativeValue5=fma((r0).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).xxxx)+(-((v0).wwww));r0.x=nativeValue7.x;
vec4 nativeValue8=sourceSat(((r0).xxxx)*(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u))));r0.x=nativeValue8.x;
vec4 nativeValue9=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)+((v5).zzzz);r2.y=nativeValue10.y;
vec4 nativeValue11=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue11.x;
vec4 nativeValue12=fma((v0).xxyx,(v3).xxyx,(v3).zzwz);r0.yz=nativeValue12.yz;
vec4 nativeValue13=texture(C_t0_s2,((r0).yzyy).xy).xyzw;r2.xw=nativeValue13.xw;
vec4 nativeValue14=sourceSat(fma((r2).wwww,(v6).zzzz,uintBitsToFloat(uvec4(0xbf1851ecu,0xbf1851ecu,0xbf1851ecu,0xbf1851ecu))));r0.y=nativeValue14.y;
vec4 nativeValue15=texture(C_t1_s3,((r2).xyxx).xy).xyzw;r2.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r2).xyzx)+(uintBitsToFloat(uvec4(0xbe5edc67u,0xbe5edc67u,0xbe5edc67u,0x00000000u)));r2.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r2).xyzx)*(uintBitsToFloat(uvec4(0x3fa39b68u,0x3fa39b68u,0x3fa39b68u,0x00000000u)));r2.xyz=nativeValue17.xyz;
vec4 nativeValue18=sourceMax((r2).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r0).yyyy)*((r2).xyzx);r3.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r2).xyzx)*((C_cb13[1]).wwww);r2.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r2).xyzx)*((C_cb13[1]).xxxx);r2.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r2).xyzx)*((C_cb8[7]).xyzx);r2.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r2).xyzx)*(uintBitsToFloat(uvec4(0x42e5e667u,0x418a8b43u,0x43ccef1bu,0x00000000u)));r2.xyz=nativeValue23.xyz;
vec4 nativeValue24=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue24.y;
vec4 nativeValue25=uintBitsToFloat(uvec4(lessThan((r3).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r3.xyz=nativeValue25.xyz;
vec4 nativeValue26=uintBitsToFloat((floatBitsToUint((r3).yyyy))&(floatBitsToUint((r3).xxxx)));r0.z=nativeValue26.z;
vec4 nativeValue27=uintBitsToFloat((floatBitsToUint((r3).zzzz))&(floatBitsToUint((r0).zzzz)));r0.z=nativeValue27.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue28=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue28.z;
vec4 nativeValue29=sqrt((r0).zzzz);r0.z=nativeValue29.z;
vec4 nativeValue30=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue30.z;
vec4 nativeValue31=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue31.z;
vec4 nativeValue32=sqrt((r0).zzzz);r1.z=nativeValue32.z;
vec4 nativeValue33=textureLod(C_t21_s1,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue33.z;
vec4 nativeValue34=textureLod(C_t20_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.w=nativeValue34.w;
vec4 nativeValue35=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue35.w;
vec4 nativeValue36=fma((r0).zzzz,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue36.z;
vec4 nativeValue37=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue37.y;
vec4 nativeValue38=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue38.x;
vec4 nativeValue39=((r0).xxxx)*((r2).xyzx);o0.xyz=nativeValue39.xyz;
vec4 nativeValue40=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue40.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyz=(Native_TEXCOORD6).xyz;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
