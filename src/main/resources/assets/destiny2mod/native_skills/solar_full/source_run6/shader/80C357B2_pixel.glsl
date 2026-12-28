#version 430
uniform vec4 C_cb0[113];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t4_s1;
uniform sampler2D C_t2_s1;
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t3_s1;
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
vec4 r0,r1,r2;
vec4 nativeValue0=((v3).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=((r0).xyxx)*((C_cb12[12]).xyxx);r0.xy=nativeValue1.xy;
vec4 nativeValue2=intBitsToFloat(sourceFtoi((r0).xyxx));r0.xy=nativeValue2.xy;
vec4 nativeValue3=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.zw=nativeValue3.zw;
vec4 nativeValue4=sourceLoad_t10(floatBitsToUint((r0).xyzw)).xyzw;r0.x=nativeValue4.x;
vec4 nativeValue5=fma((r0).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).xxxx)+(-((v0).wwww));r0.x=nativeValue7.x;
vec4 nativeValue8=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f83aff3u,0x3f83aff3u,0x3f83aff3u,0x3f83aff3u)),uintBitsToFloat(uvec4(0x3d3da0e0u,0x3d3da0e0u,0x3d3da0e0u,0x3d3da0e0u))));r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)*((C_cb0[99]).xxxx);r0.y=nativeValue9.y;
vec4 nativeValue10=fma((v0).xxxy,(C_cb0[9]).xxxy,(C_cb0[9]).zzzw);r0.zw=nativeValue10.zw;
vec4 nativeValue11=texture(C_t4_s1,((r0).zwzz).xy).zwxy;r0.zw=nativeValue11.zw;
vec4 nativeValue12=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue12.zw;
vec4 nativeValue13=fma((r0).zzzw,(C_cb0[112]).xxxx,(v0).xxxy);r0.zw=nativeValue13.zw;
vec4 nativeValue14=fma((r0).zwzz,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r1.xy=nativeValue14.xy;
vec4 nativeValue15=fma((r0).zzzw,(C_cb0[10]).xxxy,(C_cb0[10]).zzzw);r0.zw=nativeValue15.zw;
vec4 nativeValue16=texture(C_t2_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue16.z;
vec4 nativeValue17=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f672b02u,0x3f672b02u,0x3f672b02u,0x3f672b02u)),uintBitsToFloat(uvec4(0x3d46a7f0u,0x3d46a7f0u,0x3d46a7f0u,0x3d46a7f0u))));r0.z=nativeValue17.z;
vec4 nativeValue18=texture(C_t0_s1,((r1).xyxx).xy).yzwx;r0.w=nativeValue18.w;
vec4 nativeValue19=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3f7ced91u,0x3f7ced91u,0x3f7ced91u,0x3f7ced91u)),uintBitsToFloat(uvec4(0x3a788334u,0x3a788334u,0x3a788334u,0x3a788334u))));r0.x=nativeValue19.x;
vec4 nativeValue20=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue20.x;
vec4 nativeValue21=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f90e560u,0x3f90e560u,0x3f90e560u,0x3f90e560u)),uintBitsToFloat(uvec4(0xbd872b02u,0xbd872b02u,0xbd872b02u,0xbd872b02u))));r0.x=nativeValue21.x;
vec4 nativeValue22=vec4(dot(((r0).xxxx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r0.y=nativeValue22.y;
vec4 nativeValue23=(-((r0).yyyy))+((r0).xxxx);r0.x=nativeValue23.x;
vec4 nativeValue24=fma((C_cb0[102]).xxxx,(r0).xxxx,(r0).yyyy);r0.x=nativeValue24.x;
vec4 nativeValue25=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.x=nativeValue25.x;
vec4 nativeValue26=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.x=nativeValue26.x;
vec4 nativeValue27=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue27.x;
vec4 nativeValue28=texture(C_t3_s1,((v0).xyxx).xy).yxzw;r0.y=nativeValue28.y;
vec4 nativeValue29=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue29.y;
vec4 nativeValue30=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.z=nativeValue30.z;
vec4 nativeValue31=inversesqrt((r0).zzzz);r0.z=nativeValue31.z;
vec4 nativeValue32=((r0).zzzz)*((v1).xyzx);r1.xyz=nativeValue32.xyz;
vec4 nativeValue33=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.z=nativeValue33.z;
vec4 nativeValue34=inversesqrt((r0).zzzz);r0.w=nativeValue34.w;
vec4 nativeValue35=sqrt((r0).zzzz);r0.z=nativeValue35.z;
vec4 nativeValue36=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x3eba2e7fu,0x3eba2e7fu,0x3eba2e7fu,0x3eba2e7fu)),uintBitsToFloat(uvec4(0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu))));r0.z=nativeValue36.z;
vec4 nativeValue37=((r0).wwww)*((v2).xyzx);r2.xyz=nativeValue37.xyz;
vec4 nativeValue38=vec4(dot(((r2).xyzx).xyz,((r1).xyzx).xyz));r0.w=nativeValue38.w;
vec4 nativeValue39=((r0).wwww)*((r0).wwww);r0.w=nativeValue39.w;
vec4 nativeValue40=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x404f1ea8u,0x404f1ea8u,0x404f1ea8u,0x404f1ea8u)),uintBitsToFloat(uvec4(0xbe36440fu,0xbe36440fu,0xbe36440fu,0xbe36440fu))));r0.w=nativeValue40.w;
vec4 nativeValue41=((r0).wwww)*((r0).zzzz);r0.z=nativeValue41.z;
vec4 nativeValue42=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue42.y;
vec4 nativeValue43=sourceSat(((r0).yyyy)*((v1).wwww));r0.y=nativeValue43.y;
vec4 nativeValue44=((r0).yyyy)*((r0).xxxx);r0.z=nativeValue44.z;
vec4 nativeValue45=((r0).xxxx)*((C_cb13[1]).wwww);r0.x=nativeValue45.x;
vec4 nativeValue46=((r0).xxxx)*((C_cb13[1]).xxxx);r0.x=nativeValue46.x;
vec4 nativeValue47=((r0).xxxx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue47.xyz;
vec4 nativeValue48=sourceSat(((r0).yyyy)*((v0).zzzz));r0.x=nativeValue48.x;
vec4 nativeValue49=((r0).xxxx)*((r1).xyxz);r0.xyw=nativeValue49.xyw;
vec4 nativeValue50=((r0).xywx)*(uintBitsToFloat(uvec4(0x40000000u,0x3f132b77u,0x3e17fd82u,0x00000000u)));o0.xyz=nativeValue50.xyz;
vec4 nativeValue51=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue51.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue52=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue52.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
