#version 430
uniform vec4 C_cb0[98];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0){
vec4 r0,r1;
vec4 nativeValue0=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.x=nativeValue0.x;
vec4 nativeValue1=sqrt((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue3.x;
vec4 nativeValue4=sqrt((r0).xxxx);r0.z=nativeValue4.z;
vec4 nativeValue5=((v4).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue5.xy;
vec4 nativeValue6=textureLod(C_t21_s1,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue6.z;
vec4 nativeValue7=textureLod(C_t20_s1,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.w=nativeValue7.w;
vec4 nativeValue8=((r0).xyxx)*((C_cb12[12]).xyxx);r0.xy=nativeValue8.xy;
vec4 nativeValue9=intBitsToFloat(sourceFtoi((r0).xyxx));r1.xy=nativeValue9.xy;
vec4 nativeValue10=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.x=nativeValue10.x;
vec4 nativeValue11=fma((r0).zzzz,(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue11.x;
vec4 nativeValue12=fma((v0).xxyx,uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0x00000000u)));r0.yz=nativeValue12.yz;
vec4 nativeValue13=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.y=nativeValue13.y;
vec4 nativeValue14=sqrt((r0).yyyy);r0.y=nativeValue14.y;
vec4 nativeValue15=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue15.y;
vec4 nativeValue16=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue16.y;
vec4 nativeValue17=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue17.z;
vec4 nativeValue18=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue18.y;
vec4 nativeValue19=((r0).zzzz)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r0.z=nativeValue19.z;
vec4 nativeValue20=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),(r0).zzzz);r0.y=nativeValue20.y;
vec4 nativeValue21=sourceSat(((r0).yyyy)*((v3).yyyy));r0.z=nativeValue21.z;
vec4 nativeValue22=sourceSat(((r0).zzzz)*((v0).zzzz));r0.z=nativeValue22.z;
vec4 nativeValue23=vec4(dot(((C_cb8[7]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r0.w=nativeValue23.w;
vec4 nativeValue24=((r0).wwww)*((r0).zzzz);r0.z=nativeValue24.z;
vec4 nativeValue25=((r0).xxxx)*((r0).zzzz);r0.x=nativeValue25.x;
vec4 nativeValue26=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue26.zw;
vec4 nativeValue27=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue27.z;
vec4 nativeValue28=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue28.z;
vec4 nativeValue29=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue29.z;
vec4 nativeValue30=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e99999au,0xbf4ccccdu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f4ccccdu,0x00000000u,0x00000000u)));r1.xy=nativeValue30.xy;
vec4 nativeValue31=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.y=nativeValue31.y;
vec4 nativeValue32=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.y=nativeValue32.y;
vec4 nativeValue33=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue33.y;
vec4 nativeValue34=fma((r1).yyyy,(v3).xxxx,(v0).wwww);r0.w=nativeValue34.w;
vec4 nativeValue35=((r1).xxxx)*((v3).xxxx);r1.x=nativeValue35.x;
vec4 nativeValue36=(-((r0).wwww))+((r0).zzzz);r0.z=nativeValue36.z;
vec4 nativeValue37=sourceSat(((r0).zzzz)/((r1).xxxx));r0.z=nativeValue37.z;
vec4 nativeValue38=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue38.z;
vec4 nativeValue39=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue39.z;
vec4 nativeValue40=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue40.x;
vec4 nativeValue41=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.x=nativeValue41.x;
vec4 nativeValue42=(v3).zzzz;r1.yz=nativeValue42.yz;
vec4 nativeValue43=((r0).yyyy)*((r1).xxyz);r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=(v3).zzzz;r1.x=nativeValue44.x;
vec4 nativeValue45=(C_cb13[1]).wwww;r1.yz=nativeValue45.yz;
vec4 nativeValue46=((r0).yyzw)*((r1).xxyz);r0.yzw=nativeValue46.yzw;
vec4 nativeValue47=((r0).yyzw)*((C_cb13[1]).wwxx);r0.yzw=nativeValue47.yzw;
vec4 nativeValue48=(C_cb13[1]).xxxx;r1.x=nativeValue48.x;
vec4 nativeValue49=uintBitsToFloat(uvec4(0x00000000u,0x3ea07af2u,0x3d84ff43u,0x00000000u));r1.yz=nativeValue49.yz;
vec4 nativeValue50=((r0).yyzw)*((r1).xxyz);r0.yzw=nativeValue50.yzw;
vec4 nativeValue51=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue51.xyz;
vec4 nativeValue52=sourceSat((C_cb0[97]).xxxx);r0.y=nativeValue52.y;
vec4 nativeValue53=((r0).yyyy)*((r0).xxxx);o0.w=nativeValue53.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyz=(Native_TEXCOORD3).xyz;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
