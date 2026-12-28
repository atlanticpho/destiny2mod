#version 430
uniform vec4 C_cb0[98];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=(v8).xxxx;r0.y=nativeValue0.y;
vec4 nativeValue1=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r0.x=nativeValue1.x;
vec4 nativeValue2=fma((v0).yxyy,(r0).xyxx,(v7).zwzz);r0.xy=nativeValue2.xy;
vec4 nativeValue3=roundEven((r0).xxxy);r0.zw=nativeValue3.zw;
vec4 nativeValue4=(-((r0).zwzz))+((r0).xyxx);r0.xy=nativeValue4.xy;
vec4 nativeValue5=fma(abs((r0).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41000000u,0x41000000u)));r0.zw=nativeValue5.zw;
vec4 nativeValue6=((r0).zwzz)*((r0).xyxx);r0.xy=nativeValue6.xy;
vec4 nativeValue7=fma(abs((r0).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f466666u,0x3f466666u)));r0.zw=nativeValue7.zw;
vec4 nativeValue8=((r0).zwzz)*((r0).xyxx);r0.xy=nativeValue8.xy;
vec4 nativeValue9=fma((v7).xyxx,(r0).xyxx,(v0).xyxx);r0.xy=nativeValue9.xy;
vec4 nativeValue10=texture(C_t1_s2,((r0).xyxx).xy).yzxw;r0.z=nativeValue10.z;
vec4 nativeValue11=fma((r0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue11.xy;
vec4 nativeValue12=texture(C_t0_s2,((r0).xyxx).xy).xywz;r0.xyw=nativeValue12.xyw;
vec4 nativeValue13=log2((r0).zzzz);r0.z=nativeValue13.z;
vec4 nativeValue14=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue14.z;
vec4 nativeValue15=exp2((r0).zzzz);r0.z=nativeValue15.z;
vec4 nativeValue16=sourceSat(((r0).zzzz)*((v8).zzzz));r0.z=nativeValue16.z;
vec4 nativeValue17=sourceSat(((r0).zzzz)*((v0).zzzz));r0.z=nativeValue17.z;
vec4 nativeValue18=vec4(dot(((C_cb8[7]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.x=nativeValue18.x;
vec4 nativeValue19=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue19.z;
vec4 nativeValue20=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue20.x;
vec4 nativeValue21=sqrt((r1).xxxx);r1.x=nativeValue21.x;
vec4 nativeValue22=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue22.x;
vec4 nativeValue23=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue23.x;
vec4 nativeValue24=sqrt((r1).xxxx);r1.z=nativeValue24.z;
vec4 nativeValue25=((v9).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue25.xy;
vec4 nativeValue26=textureLod(C_t21_s1,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue26.z;
vec4 nativeValue27=textureLod(C_t20_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.w=nativeValue27.w;
vec4 nativeValue28=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue28.xy;
vec4 nativeValue29=intBitsToFloat(sourceFtoi((r1).xyxx));r2.xy=nativeValue29.xy;
vec4 nativeValue30=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue30.x;
vec4 nativeValue31=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue31.x;
vec4 nativeValue32=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue32.z;
vec4 nativeValue33=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue33.zw;
vec4 nativeValue34=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue34.x;
vec4 nativeValue35=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue35.x;
vec4 nativeValue36=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue36.x;
vec4 nativeValue37=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue37.x;
vec4 nativeValue38=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r1.x=nativeValue38.x;
vec4 nativeValue39=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue39.x;
vec4 nativeValue40=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue40.x;
vec4 nativeValue41=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue41.z;
vec4 nativeValue42=sourceMax((v8).yyyy,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r1.x=nativeValue42.x;
vec4 nativeValue43=log2((r1).xxxx);r1.x=nativeValue43.x;
vec4 nativeValue44=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue44.x;
vec4 nativeValue45=exp2((r1).xxxx);r1.x=nativeValue45.x;
vec4 nativeValue46=((r0).xyxw)+(-((r1).xxxx));r0.xyw=nativeValue46.xyw;
vec4 nativeValue47=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue47.x;
vec4 nativeValue48=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.x=nativeValue48.x;
vec4 nativeValue49=((r0).xyxw)/((r1).xxxx);r0.xyw=nativeValue49.xyw;
vec4 nativeValue50=sourceMax((r0).xyxw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyw=nativeValue50.xyw;
vec4 nativeValue51=((r0).xyxw)*((v4).xyxz);r0.xyw=nativeValue51.xyw;
vec4 nativeValue52=((r0).xyxw)*((v8).wwww);r0.xyw=nativeValue52.xyw;
vec4 nativeValue53=((r0).xyxw)*((C_cb13[1]).wwww);r0.xyw=nativeValue53.xyw;
vec4 nativeValue54=((r0).xyxw)*((C_cb13[1]).xxxx);r0.xyw=nativeValue54.xyw;
vec4 nativeValue55=((r0).zzzz)*((r0).xywx);o0.xyz=nativeValue55.xyz;
vec4 nativeValue56=sourceSat((C_cb0[97]).xxxx);r0.x=nativeValue56.x;
vec4 nativeValue57=((r0).xxxx)*((r0).zzzz);o0.w=nativeValue57.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD8;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v8.xyzw=(Native_TEXCOORD8).xyzw;v9.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
