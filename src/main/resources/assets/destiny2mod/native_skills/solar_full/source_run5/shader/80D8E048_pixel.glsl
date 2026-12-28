#version 430
uniform vec4 C_cb0[122];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s2;
uniform sampler2D C_t1_s2;
uniform sampler2D C_t0_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=fma((v0).xyxx,(v4).xyxx,(v4).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t2_s2,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,(v9).wwww,(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((v9).wwww,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f800000u)));r0.zw=nativeValue4.zw;
vec4 nativeValue5=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue5.x;
vec4 nativeValue6=roundEven((v8).wwww);r1.y=nativeValue6.y;
vec4 nativeValue7=fma((r1).xyxx,(r0).zwzz,(r0).xyxx);r0.xy=nativeValue7.xy;
vec4 nativeValue8=((v10).yyyy)*((C_cb0[121]).xxxx);r0.z=nativeValue8.z;
vec4 nativeValue9=floor((r0).zzzz);r0.z=nativeValue9.z;
vec4 nativeValue10=((r0).zzzz)*((C_cb0[118]).xxxy);r0.zw=nativeValue10.zw;
vec4 nativeValue11=fma((r0).xyxx,(C_cb0[117]).xyxx,(r0).zwzz);r0.xy=nativeValue11.xy;
vec4 nativeValue12=texture(C_t1_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue12.x;
vec4 nativeValue13=sourceSat(fma((r0).xxxx,(v11).yyyy,(v11).xxxx));r0.x=nativeValue13.x;
vec4 nativeValue14=fma((v0).xxyx,(v3).xxyx,(v3).zzwz);r0.yz=nativeValue14.yz;
vec4 nativeValue15=texture(C_t0_s2,((r0).yzyy).xy).wxyz;r0.yzw=nativeValue15.yzw;
vec4 nativeValue16=sourceMax((v10).zzzz,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r1.x=nativeValue16.x;
vec4 nativeValue17=log2((r1).xxxx);r1.x=nativeValue17.x;
vec4 nativeValue18=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue18.x;
vec4 nativeValue19=exp2((r1).xxxx);r1.x=nativeValue19.x;
vec4 nativeValue20=((r0).yyzw)+(-((r1).xxxx));r0.yzw=nativeValue20.yzw;
vec4 nativeValue21=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue21.x;
vec4 nativeValue22=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.x=nativeValue22.x;
vec4 nativeValue23=((r0).yyzw)/((r1).xxxx);r0.yzw=nativeValue23.yzw;
vec4 nativeValue24=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue24.yzw;
vec4 nativeValue25=((r0).xxxx)*((r0).yzwy);r1.xyz=nativeValue25.xyz;
vec4 nativeValue26=sourceSat(((r0).xxxx)+(-((v0).zzzz)));r0.x=nativeValue26.x;
vec4 nativeValue27=((r0).yyzw)*((v5).xxyz);r0.yzw=nativeValue27.yzw;
vec4 nativeValue28=((r0).yyzw)*((v11).zzzz);r0.yzw=nativeValue28.yzw;
vec4 nativeValue29=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue29.yzw;
vec4 nativeValue30=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue30.yzw;
vec4 nativeValue31=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue31.yzw;
vec4 nativeValue32=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue32.xyz;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue33.x;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue34.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue35=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue35.x;
vec4 nativeValue36=sqrt((r1).xxxx);r1.x=nativeValue36.x;
vec4 nativeValue37=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue37.x;
vec4 nativeValue38=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue38.x;
vec4 nativeValue39=sqrt((r1).xxxx);r1.z=nativeValue39.z;
vec4 nativeValue40=((v12).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue40.xy;
vec4 nativeValue41=textureLod(C_t21_s1,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue41.z;
vec4 nativeValue42=textureLod(C_t20_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.w=nativeValue42.w;
vec4 nativeValue43=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue43.xy;
vec4 nativeValue44=intBitsToFloat(sourceFtoi((r1).xyxx));r2.xy=nativeValue44.xy;
vec4 nativeValue45=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue45.x;
vec4 nativeValue46=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue46.x;
vec4 nativeValue47=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue47.x;
vec4 nativeValue48=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue48.zw;
vec4 nativeValue49=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue49.x;
vec4 nativeValue50=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue50.x;
vec4 nativeValue51=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue51.x;
vec4 nativeValue52=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue52.x;
vec4 nativeValue53=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r1.x=nativeValue53.x;
vec4 nativeValue54=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue54.x;
vec4 nativeValue55=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue55.x;
vec4 nativeValue56=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue56.x;
vec4 nativeValue57=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue57.xyz;
vec4 nativeValue58=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue58.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD8;
in vec4 Native_TEXCOORD9;
in vec4 Native_TEXCOORD10;
in vec4 Native_TEXCOORD11;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v8.xyzw=(Native_TEXCOORD8).xyzw;v9.xyzw=(Native_TEXCOORD9).xyzw;v10.xyzw=(Native_TEXCOORD10).xyzw;v11.xyz=(Native_TEXCOORD11).xyz;v12.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
