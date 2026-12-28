#version 430
uniform vec4 C_cb0[114];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t3_s1;
uniform sampler2D C_t0_s1;
uniform sampler2D C_t2_s1;
uniform sampler2D C_t1_s2;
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
vec4 r0,r1,r2;
vec4 nativeValue0=texture(C_t3_s1,((v0).xyxx).xy).xyzw;r0.xy=nativeValue0.xy;
vec4 nativeValue1=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x00000000u,0x00000000u)),(v0).xyxx);r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbe000000u,0xbe000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue3.xy;
vec4 nativeValue4=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue4.x;
vec4 nativeValue5=((v7).xxxy)*((C_cb12[12]).zzzw);r0.zw=nativeValue5.zw;
vec4 nativeValue6=((r0).zzzw)*((C_cb12[12]).xxxy);r0.zw=nativeValue6.zw;
vec4 nativeValue7=intBitsToFloat(sourceFtoi((r0).zwzz));r1.xy=nativeValue7.xy;
vec4 nativeValue8=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue8.zw;
vec4 nativeValue9=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue9.z;
vec4 nativeValue10=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue10.z;
vec4 nativeValue11=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue11.z;
vec4 nativeValue12=texture(C_t2_s1,((v0).xyxx).xy).yzwx;r0.w=nativeValue12.w;
vec4 nativeValue13=fma((r0).wwww,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue13.xy;
vec4 nativeValue14=sourceSat(((r0).wwww)*((v6).yyyy));r0.w=nativeValue14.w;
vec4 nativeValue15=fma((r1).yyyy,(v6).xxxx,(v0).wwww);r1.y=nativeValue15.y;
vec4 nativeValue16=((r1).xxxx)*((v6).xxxx);r1.x=nativeValue16.x;
vec4 nativeValue17=((r0).zzzz)+(-((r1).yyyy));r0.z=nativeValue17.z;
vec4 nativeValue18=sourceSat(((r0).zzzz)/((r1).xxxx));r0.z=nativeValue18.z;
vec4 nativeValue19=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue19.z;
vec4 nativeValue20=((r0).zzzz)+((v5).wwww);r0.y=nativeValue20.y;
vec4 nativeValue21=texture(C_t1_s2,((r0).xyxx).xy).xyzw;r1.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r1).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r1.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r1).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r1.xyz=nativeValue23.xyz;
vec4 nativeValue24=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r0).wwww)*((r1).xyzx);r2.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r1).xyzx)*((v4).xyzx);r1.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r1).xyzx)*((v6).zzzz);r1.xyz=nativeValue27.xyz;
vec4 nativeValue28=sourceSat(((r0).wwww)*((v0).zzzz));r1.w=nativeValue28.w;
vec4 nativeValue29=uintBitsToFloat(uvec4(lessThan((r2).xyxz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x358637bdu))))*0xffffffffu);r0.xyw=nativeValue29.xyw;
vec4 nativeValue30=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue30.x;
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue31.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue32=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue32.x;
vec4 nativeValue33=inversesqrt((r0).xxxx);r0.x=nativeValue33.x;
vec4 nativeValue34=((r0).xxxx)*((v1).xyxz);r0.xyw=nativeValue34.xyw;
vec4 nativeValue35=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r2.x=nativeValue35.x;
vec4 nativeValue36=inversesqrt((r2).xxxx);r2.x=nativeValue36.x;
vec4 nativeValue37=((r2).xxxx)*((v2).xyzx);r2.xyz=nativeValue37.xyz;
vec4 nativeValue38=vec4(dot(((r2).xyzx).xyz,((r0).xywx).xyz));r0.x=nativeValue38.x;
vec4 nativeValue39=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue39.x;
vec4 nativeValue40=(-((r0).xxzx))+(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f800000u,0x00000000u)));r0.xz=nativeValue40.xz;
vec4 nativeValue41=log2((r0).xxxx);r0.x=nativeValue41.x;
vec4 nativeValue42=((r0).xxxx)*((C_cb0[112]).xxxx);r0.x=nativeValue42.x;
vec4 nativeValue43=exp2((r0).xxxx);r0.x=nativeValue43.x;
vec4 nativeValue44=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue44.y;
vec4 nativeValue45=fma((C_cb0[113]).xxxx,(r0).yyyy,(r0).xxxx);r0.x=nativeValue45.x;
vec4 nativeValue46=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue46.x;
vec4 nativeValue47=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0xc02c6fe3u,0xc02c6fe3u,0xc02c6fe3u,0xc02c6fe3u)),uintBitsToFloat(uvec4(0x3ffbc212u,0x3ffbc212u,0x3ffbc212u,0x3ffbc212u))));r0.x=nativeValue47.x;
vec4 nativeValue48=(-((r0).xxxx))+((C_cb0[109]).xyzw);r2.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=((r1).xyzw)*((r2).xyzw);r1.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=((r0).zzzz)*((r1).wwww);r0.x=nativeValue50.x;
vec4 nativeValue51=((r1).xxyz)*((C_cb13[1]).wwww);r0.yzw=nativeValue51.yzw;
vec4 nativeValue52=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue52.yzw;
vec4 nativeValue53=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue53.yzw;
vec4 nativeValue54=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue54.xyz;
vec4 nativeValue55=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue55.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyz=(Native_TEXCOORD6).xyz;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
