#version 430
uniform vec4 C_cb0[119];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t1_s3;
uniform sampler2D C_t0_s3;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
uniform sampler2D C_t11_s1;
uniform sampler2D C_t13_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=texture(C_t1_s3,((v0).xyxx).xy).xyzw;r0.xy=nativeValue0.xy;
vec4 nativeValue1=fma((r0).xyxx,(v6).yyyy,(v0).xyxx);r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((v6).yyyy,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue3.xy;
vec4 nativeValue4=texture(C_t0_s3,((r0).xyxx).xy).xyzw;r0.xyzw=nativeValue4.xyzw;
vec4 nativeValue5=((r0).wwww)*((v7).yyyy);r0.w=nativeValue5.w;
vec4 nativeValue6=((r0).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r0.xyz=nativeValue6.xyz;
vec4 nativeValue7=sourceSat(((v4).wwww)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u))));r1.x=nativeValue7.x;
vec4 nativeValue8=sourceSat(((r0).wwww)*((r1).xxxx));r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r1.x=nativeValue9.x;
vec4 nativeValue10=sourceSat(((r0).wwww)*((v0).zzzz));r0.w=nativeValue10.w;
vec4 nativeValue11=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.x=nativeValue11.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue12=log2((v6).wwww);r1.x=nativeValue12.x;
vec4 nativeValue13=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue13.x;
vec4 nativeValue14=exp2((r1).xxxx);r1.x=nativeValue14.x;
vec4 nativeValue15=((r1).xxxx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r1.x=nativeValue15.x;
vec4 nativeValue16=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.x=nativeValue16.x;
vec4 nativeValue17=((r0).xyzx)/((r1).xxxx);r0.xyz=nativeValue17.xyz;
vec4 nativeValue18=sourceMax((r0).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r0).xyzx)*((v4).xyzx);r0.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r0).xyzx)*((v7).zzzz);r0.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r0).xyzx)*((C_cb8[7]).xyzx);r0.xyz=nativeValue23.xyz;
vec4 nativeValue24=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue24.x;
vec4 nativeValue25=sqrt((r1).xxxx);r1.x=nativeValue25.x;
vec4 nativeValue26=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue26.y;
vec4 nativeValue27=sourceSat(fma((r1).xxxx,(C_cb0[118]).xxxx,(C_cb0[118]).yyyy));r1.x=nativeValue27.x;
vec4 nativeValue28=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue28.y;
vec4 nativeValue29=sqrt((r1).yyyy);r2.z=nativeValue29.z;
vec4 nativeValue30=((v8).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue30.xy;
vec4 nativeValue31=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue31.y;
vec4 nativeValue32=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=fma((r0).xyzx,(r3).wwww,(r3).xyzx);r0.xyz=nativeValue35.xyz;
vec4 nativeValue36=texture(C_t11_s1,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=texture(C_t13_s1,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=((r2).xxyx)*((C_cb12[12]).xxyx);r1.yz=nativeValue38.yz;
vec4 nativeValue39=intBitsToFloat(sourceFtoi((r1).yzyy));r2.xy=nativeValue39.xy;
vec4 nativeValue40=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=fma((r1).xxxx,(r3).xyzw,(r4).xyzw);r1.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r1).xyzx,(C_cb13[1]).xxxx,(r0).xyzx);r0.xyz=nativeValue44.xyz;
vec4 nativeValue45=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue45.zw;
vec4 nativeValue46=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue46.x;
vec4 nativeValue47=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue47.x;
vec4 nativeValue48=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue48.x;
vec4 nativeValue49=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue49.x;
vec4 nativeValue50=sourceSat(((r1).xxxx)+((r1).xxxx));r1.x=nativeValue50.x;
vec4 nativeValue51=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue51.x;
vec4 nativeValue52=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue52.x;
vec4 nativeValue53=((r0).wwww)*((r1).xxxx);r0.w=nativeValue53.w;
vec4 nativeValue54=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue54.xyz;
vec4 nativeValue55=(r0).wwww;o0.w=nativeValue55.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD7;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyz=(Native_TEXCOORD7).xyz;v8.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
