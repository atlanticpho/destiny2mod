#version 430
uniform vec4 C_cb0[128];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t3_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s1;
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
vec4 r0,r1,r2;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t3_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(C_cb0[127]).xxxx,(v0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=texture(C_t1_s1,((r0).xyxx).xy).yzxw;r0.z=nativeValue4.z;
vec4 nativeValue5=fma((r0).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r1.xy=nativeValue5.xy;
vec4 nativeValue6=fma((r0).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r0.xy=nativeValue6.xy;
vec4 nativeValue7=texture(C_t2_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue7.x;
vec4 nativeValue8=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3fa43958u,0x3fa43958u,0x3fa43958u,0x3fa43958u)),uintBitsToFloat(uvec4(0xbe10e560u,0xbe10e560u,0xbe10e560u,0xbe10e560u))));r0.x=nativeValue8.x;
vec4 nativeValue9=texture(C_t0_s1,((r1).xyxx).xy).yxzw;r0.y=nativeValue9.y;
vec4 nativeValue10=(-((r0).yyyy))+((r0).zzzz);r0.z=nativeValue10.z;
vec4 nativeValue11=fma((C_cb0[104]).xxxx,(r0).zzzz,(r0).yyyy);r0.y=nativeValue11.y;
vec4 nativeValue12=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f86a7f0u,0x3f86a7f0u,0x3f86a7f0u,0x3f86a7f0u)),uintBitsToFloat(uvec4(0xbd54fdf4u,0xbd54fdf4u,0xbd54fdf4u,0xbd54fdf4u))));r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue13.x;
vec4 nativeValue14=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue14.y;
vec4 nativeValue15=inversesqrt((r0).yyyy);r0.y=nativeValue15.y;
vec4 nativeValue16=((r0).yyyy)*((v1).xxyz);r0.yzw=nativeValue16.yzw;
vec4 nativeValue17=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.x=nativeValue17.x;
vec4 nativeValue18=inversesqrt((r1).xxxx);r1.x=nativeValue18.x;
vec4 nativeValue19=((r1).xxxx)*((v2).xyzx);r1.xyz=nativeValue19.xyz;
vec4 nativeValue20=vec4(dot(((r1).xyzx).xyz,((r0).yzwy).xyz));r0.y=nativeValue20.y;
vec4 nativeValue21=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue21.y;
vec4 nativeValue22=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x404fcacdu,0xc08bbcedu,0xc002e11eu)),uintBitsToFloat(uvec4(0x00000000u,0xbf7a2e90u,0x40811e30u,0x4002e11eu))));r0.yzw=nativeValue22.yzw;
vec4 nativeValue23=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue23.y;
vec4 nativeValue24=fma((C_cb0[13]).xyzx,(r0).wwww,(C_cb0[14]).xyzx);r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r1).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r1.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r1).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r1.xyz=nativeValue26.xyz;
vec4 nativeValue27=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue27.xyz;
vec4 nativeValue28=((v3).xxxy)*((C_cb12[12]).zzzw);r0.zw=nativeValue28.zw;
vec4 nativeValue29=((r0).zzzw)*((C_cb12[12]).xxxy);r0.zw=nativeValue29.zw;
vec4 nativeValue30=intBitsToFloat(sourceFtoi((r0).zwzz));r2.xy=nativeValue30.xy;
vec4 nativeValue31=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue31.zw;
vec4 nativeValue32=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yzxw;r0.z=nativeValue32.z;
vec4 nativeValue33=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue33.z;
vec4 nativeValue34=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue34.z;
vec4 nativeValue35=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue35.z;
vec4 nativeValue36=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ff1826fu,0x7f800000u))));r0.zw=nativeValue36.zw;
vec4 nativeValue37=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue37.y;
vec4 nativeValue38=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue38.z;
vec4 nativeValue39=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue39.z;
vec4 nativeValue40=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue40.x;
vec4 nativeValue41=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue41.x;
vec4 nativeValue42=((r0).xxxx)*((r1).xyzx);r2.xyz=nativeValue42.xyz;
vec4 nativeValue43=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue43.x;
vec4 nativeValue44=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue44.x;
vec4 nativeValue45=((r1).xxyz)*((C_cb13[1]).wwww);r0.yzw=nativeValue45.yzw;
vec4 nativeValue46=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue46.yzw;
vec4 nativeValue47=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue47.yzw;
vec4 nativeValue48=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)));r0.yzw=nativeValue48.yzw;
vec4 nativeValue49=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat(uvec4(lessThan((r2).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r0.xyz=nativeValue50.xyz;
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue51.x;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue52.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue53=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue53.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
