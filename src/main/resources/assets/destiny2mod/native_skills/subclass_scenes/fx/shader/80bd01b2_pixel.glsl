#version 430
uniform vec4 C_cb0[115];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler3D C_t21_s3;
uniform sampler2D C_t20_s3;
uniform sampler2D C_t11_s2;
uniform sampler2D C_t13_s2;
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
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[12]).xyxx,(C_cb0[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(C_cb0[99]).xxxx,(v0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=texture(C_t1_s1,((r0).xyxx).xy).yzxw;r0.z=nativeValue4.z;
vec4 nativeValue5=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue5.xy;
vec4 nativeValue6=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue6.x;
vec4 nativeValue7=sqrt((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=fma((r0).xxxx,uintBitsToFloat(uvec4(0xc051267cu,0xc051267cu,0xc051267cu,0xc051267cu)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue8.x;
vec4 nativeValue9=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue9.x;
vec4 nativeValue10=fma((C_cb0[97]).xyxz,(r0).xxxx,uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0x00000000u,0xb486db1bu)));r0.xyw=nativeValue10.xyw;
vec4 nativeValue11=((r0).xyxw)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x00000000u,0x3f800002u)));r0.xyw=nativeValue11.xyw;
vec4 nativeValue12=sourceMax((r0).xyxw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyw=nativeValue12.xyw;
vec4 nativeValue13=((r0).xyxw)*((C_cb13[1]).wwww);r0.xyw=nativeValue13.xyw;
vec4 nativeValue14=((r0).xyxw)*((C_cb13[1]).xxxx);r0.xyw=nativeValue14.xyw;
vec4 nativeValue15=((r0).xyxw)*((C_cb8[7]).xyxz);r0.xyw=nativeValue15.xyw;
vec4 nativeValue16=sourceSat((r0).zzzz);r0.z=nativeValue16.z;
vec4 nativeValue17=((r0).zzzz)*((v1).wwww);r1.x=nativeValue17.x;
vec4 nativeValue18=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r1.x=nativeValue18.x;
vec4 nativeValue19=((r1).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r1.y=nativeValue19.y;
vec4 nativeValue20=sourceSat(((r1).xxxx)*((v0).zzzz));r1.x=nativeValue20.x;
vec4 nativeValue21=uintBitsToFloat(uvec4(lessThan((r1).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.y=nativeValue21.y;
if(floatBitsToUint((r1).yyyy).x!=0u)discard;
vec4 nativeValue22=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.y=nativeValue22.y;
vec4 nativeValue23=sqrt((r1).yyyy);r1.y=nativeValue23.y;
vec4 nativeValue24=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.z=nativeValue24.z;
vec4 nativeValue25=sourceSat(fma((r1).yyyy,(C_cb0[114]).xxxx,(C_cb0[114]).yyyy));r1.y=nativeValue25.y;
vec4 nativeValue26=sourceMin((r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue26.z;
vec4 nativeValue27=sqrt((r1).zzzz);r2.z=nativeValue27.z;
vec4 nativeValue28=((v3).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue28.xy;
vec4 nativeValue29=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue29.z;
vec4 nativeValue30=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=fma((r1).zzzz,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r0).xyxw)*((r3).wwww);r0.xyw=nativeValue33.xyw;
vec4 nativeValue34=fma((r0).xyxw,uintBitsToFloat(uvec4(0x447a0000u,0x447a0000u,0x00000000u,0x447a0000u)),(r3).xyxz);r0.xyw=nativeValue34.xyw;
vec4 nativeValue35=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=((r2).xxxy)*((C_cb12[12]).xxxy);r1.zw=nativeValue37.zw;
vec4 nativeValue38=intBitsToFloat(sourceFtoi((r1).zwzz));r2.xy=nativeValue38.xy;
vec4 nativeValue39=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=fma((r1).yyyy,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=((r3).xxyz)*((C_cb8[5]).xxyz);r1.yzw=nativeValue41.yzw;
vec4 nativeValue42=fma((r3).wwww,(C_cb8[6]).xxyz,(r1).yyzw);r1.yzw=nativeValue42.yzw;
vec4 nativeValue43=fma((r1).yzyw,(C_cb13[1]).xxxx,(r0).xyxw);r0.xyw=nativeValue43.xyw;
vec4 nativeValue44=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue44.zw;
vec4 nativeValue45=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yxzw;r1.y=nativeValue45.y;
vec4 nativeValue46=fma((r1).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.y=nativeValue46.y;
vec4 nativeValue47=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).yyyy);r1.y=nativeValue47.y;
vec4 nativeValue48=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbd343958u,0xbd343958u,0xbd343958u,0xbd343958u)),(v0).wwww);r1.z=nativeValue48.z;
vec4 nativeValue49=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbc8b4398u,0xbc8b4398u,0xbc8b4398u,0xbc8b4398u)),uintBitsToFloat(uvec4(0x3ebae148u,0x3ebae148u,0x3ebae148u,0x3ebae148u)));r0.z=nativeValue49.z;
vec4 nativeValue50=((r1).zzzz)+(uintBitsToFloat(uvec4(0x3db43958u,0x3db43958u,0x3db43958u,0x3db43958u)));r1.z=nativeValue50.z;
vec4 nativeValue51=(-((r1).zzzz))+((r1).yyyy);r1.y=nativeValue51.y;
vec4 nativeValue52=sourceSat(((r1).yyyy)/((r0).zzzz));r0.z=nativeValue52.z;
vec4 nativeValue53=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue53.z;
vec4 nativeValue54=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue54.z;
vec4 nativeValue55=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue55.z;
vec4 nativeValue56=((r0).zzzz)*((r0).xywx);o0.xyz=nativeValue56.xyz;
vec4 nativeValue57=(r0).zzzz;o0.w=nativeValue57.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
