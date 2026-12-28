#version 430
uniform vec4 C_cb0[118];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s2;
uniform sampler2D C_t3_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=((v6).yyyy)*((C_cb0[117]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=floor((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((C_cb0[114]).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((v0).xyxx,(C_cb0[113]).xyxx,(r0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=texture(C_t2_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue4.x;
vec4 nativeValue5=log2((r0).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue6.x;
vec4 nativeValue7=exp2((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=fma((v0).xxyx,(C_cb0[9]).xxyx,(C_cb0[9]).zzwz);r0.yz=nativeValue8.yz;
vec4 nativeValue9=texture(C_t3_s2,((r0).yzyy).xy).yxzw;r0.y=nativeValue9.y;
vec4 nativeValue10=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue10.x;
vec4 nativeValue11=fma((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f9428f6u,0xbda0f909u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e37e910u,0x3da0f909u,0x00000000u)));r0.yz=nativeValue11.yz;
vec4 nativeValue12=sourceSat(fma((r0).xxxx,(v7).yyyy,(v7).xxxx));r0.x=nativeValue12.x;
vec4 nativeValue13=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3f266666u,0x3f266666u,0x3f266666u,0x3f266666u)));r0.y=nativeValue13.y;
vec4 nativeValue14=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f266666u,0x3f266666u,0x3f266666u,0x3f266666u)),(v0).wwww);r0.z=nativeValue14.z;
vec4 nativeValue15=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue15.zw;
vec4 nativeValue16=((v8).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue16.xy;
vec4 nativeValue17=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue17.xy;
vec4 nativeValue18=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue18.xy;
vec4 nativeValue19=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue19.w;
vec4 nativeValue20=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue20.w;
vec4 nativeValue21=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue21.w;
vec4 nativeValue22=(-((r0).zzzz))+((r0).wwww);r0.z=nativeValue22.z;
vec4 nativeValue23=sourceSat(((r0).zzzz)/((r0).yyyy));r0.y=nativeValue23.y;
vec4 nativeValue24=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue24.y;
vec4 nativeValue25=((r0).yyyy)+((v6).zzzz);r1.y=nativeValue25.y;
vec4 nativeValue26=fma((v0).xxxy,(v3).xxxy,(v3).zzzw);r0.zw=nativeValue26.zw;
vec4 nativeValue27=texture(C_t0_s2,((r0).zwzz).xy).xyzw;r1.x=nativeValue27.x;
vec4 nativeValue28=texture(C_t1_s3,((r1).xyxx).xy).xyzw;r1.xyz=nativeValue28.xyz;
vec4 nativeValue29=sourceMax((v6).wwww,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.z=nativeValue29.z;
vec4 nativeValue30=log2((r0).zzzz);r0.z=nativeValue30.z;
vec4 nativeValue31=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue31.z;
vec4 nativeValue32=exp2((r0).zzzz);r0.z=nativeValue32.z;
vec4 nativeValue33=(-((r0).zzzz))+((r1).xyzx);r1.xyz=nativeValue33.xyz;
vec4 nativeValue34=(-((r0).yyzy))+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)));r0.yz=nativeValue34.yz;
vec4 nativeValue35=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.z=nativeValue35.z;
vec4 nativeValue36=((r1).xyzx)/((r0).zzzz);r1.xyz=nativeValue36.xyz;
vec4 nativeValue37=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r0).xxxx)*((r1).xyzx);r3.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r1).xyzx)*((v4).xyzx);r1.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r1).xyzx)*((v7).zzzz);r1.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue43.xyz;
vec4 nativeValue44=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue44.x;
vec4 nativeValue45=uintBitsToFloat(uvec4(lessThan((r3).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r3.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r3).yyyy))&(floatBitsToUint((r3).xxxx)));r0.z=nativeValue46.z;
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r3).zzzz))&(floatBitsToUint((r0).zzzz)));r0.z=nativeValue47.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue48=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue48.z;
vec4 nativeValue49=sqrt((r0).zzzz);r0.z=nativeValue49.z;
vec4 nativeValue50=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue50.z;
vec4 nativeValue51=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue51.z;
vec4 nativeValue52=sqrt((r0).zzzz);r2.z=nativeValue52.z;
vec4 nativeValue53=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue53.z;
vec4 nativeValue54=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.w=nativeValue54.w;
vec4 nativeValue55=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue55.w;
vec4 nativeValue56=fma((r0).zzzz,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue56.z;
vec4 nativeValue57=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue57.x;
vec4 nativeValue58=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue58.x;
vec4 nativeValue59=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue59.xyz;
vec4 nativeValue60=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue60.w;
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
