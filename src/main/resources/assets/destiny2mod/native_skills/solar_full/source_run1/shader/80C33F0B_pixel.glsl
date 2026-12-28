#version 430
uniform vec4 C_cb0[122];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=((C_cb0[10]).xxxx)*((C_cb0[121]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=floor((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((C_cb0[118]).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((v0).xyxx,(C_cb0[117]).xyxx,(r0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=texture(C_t2_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue4.x;
vec4 nativeValue5=log2((r0).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue6.x;
vec4 nativeValue7=exp2((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f2ca57au,0x3f2ca57au,0x3f2ca57au,0x3f2ca57au)));r0.y=nativeValue8.y;
vec4 nativeValue9=sourceSat(fma((r0).xxxx,(v5).wwww,(v5).zzzz));r0.x=nativeValue9.x;
vec4 nativeValue10=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue10.zw;
vec4 nativeValue11=((v6).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue11.xy;
vec4 nativeValue12=((r2).xxxy)*((C_cb12[12]).xxxy);r0.zw=nativeValue12.zw;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r0).zwzz));r1.xy=nativeValue13.xy;
vec4 nativeValue14=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue14.z;
vec4 nativeValue15=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue15.z;
vec4 nativeValue16=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue16.z;
vec4 nativeValue17=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue17.z;
vec4 nativeValue18=sourceSat(((r0).zzzz)/((r0).yyyy));r0.y=nativeValue18.y;
vec4 nativeValue19=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue19.y;
vec4 nativeValue20=((r0).yyyy)+((v5).yyyy);r1.y=nativeValue20.y;
vec4 nativeValue21=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue21.y;
vec4 nativeValue22=fma((v0).xxxy,(v3).xxxy,(v3).zzzw);r0.zw=nativeValue22.zw;
vec4 nativeValue23=texture(C_t0_s2,((r0).zwzz).xy).xyzw;r1.x=nativeValue23.x;
vec4 nativeValue24=texture(C_t1_s3,((r1).xyxx).xy).xyzw;r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r1).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r1.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r1).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r1.xyz=nativeValue26.xyz;
vec4 nativeValue27=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r0).xxxx)*((r1).xyzx);r3.xyz=nativeValue28.xyz;
vec4 nativeValue29=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue29.x;
vec4 nativeValue30=uintBitsToFloat(uvec4(lessThan((r3).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r3.xyz=nativeValue30.xyz;
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r3).yyyy))&(floatBitsToUint((r3).xxxx)));r0.z=nativeValue31.z;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r3).zzzz))&(floatBitsToUint((r0).zzzz)));r0.z=nativeValue32.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue33=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue33.z;
vec4 nativeValue34=sqrt((r0).zzzz);r0.z=nativeValue34.z;
vec4 nativeValue35=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue35.z;
vec4 nativeValue36=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue36.z;
vec4 nativeValue37=sqrt((r0).zzzz);r2.z=nativeValue37.z;
vec4 nativeValue38=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue38.z;
vec4 nativeValue39=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.w=nativeValue39.w;
vec4 nativeValue40=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue40.w;
vec4 nativeValue41=fma((r0).zzzz,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue41.z;
vec4 nativeValue42=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue42.x;
vec4 nativeValue43=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue43.x;
vec4 nativeValue44=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r2.x=nativeValue44.x;
vec4 nativeValue45=(v1).wwww;r2.yz=nativeValue45.yz;
vec4 nativeValue46=((r1).xxyz)*((r2).xxyz);r0.yzw=nativeValue46.yzw;
vec4 nativeValue47=(v1).wwww;r1.x=nativeValue47.x;
vec4 nativeValue48=(C_cb13[1]).wwww;r1.yz=nativeValue48.yz;
vec4 nativeValue49=((r0).yyzw)*((r1).xxyz);r0.yzw=nativeValue49.yzw;
vec4 nativeValue50=((r0).yyzw)*((C_cb13[1]).wwxx);r0.yzw=nativeValue50.yzw;
vec4 nativeValue51=((r0).yyyy)*((C_cb13[1]).xxxx);r0.y=nativeValue51.y;
vec4 nativeValue52=((r0).zzzw)*((C_cb8[7]).yyyz);r0.zw=nativeValue52.zw;
vec4 nativeValue53=((r0).zzwz)*(uintBitsToFloat(uvec4(0x00000000u,0x3e93cf70u,0x3d9633ceu,0x00000000u)));r1.yz=nativeValue53.yz;
vec4 nativeValue54=((r0).yyyy)*((C_cb8[7]).xxxx);r1.x=nativeValue54.x;
vec4 nativeValue55=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue55.xyz;
vec4 nativeValue56=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue56.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD6).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
