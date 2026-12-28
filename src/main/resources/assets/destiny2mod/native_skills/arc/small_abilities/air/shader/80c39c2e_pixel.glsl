#version 430
uniform vec4 C_cb0[98];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t3_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s3;
uniform sampler2D C_t0_s1;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxx,(v4).xyxx,(v4).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t3_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,(v8).wwww,(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((v8).wwww,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue6.zw;
vec4 nativeValue7=((v10).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue7.xy;
vec4 nativeValue8=((r2).xxxy)*((C_cb12[12]).xxxy);r0.zw=nativeValue8.zw;
vec4 nativeValue9=intBitsToFloat(sourceFtoi((r0).zwzz));r1.xy=nativeValue9.xy;
vec4 nativeValue10=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue10.z;
vec4 nativeValue11=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue12.z;
vec4 nativeValue13=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue13.z;
vec4 nativeValue14=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x3eaaaaabu,0x3eaaaaabu,0x3eaaaaabu,0x3eaaaaabu))));r0.z=nativeValue14.z;
vec4 nativeValue15=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue15.z;
vec4 nativeValue16=((r0).zzzz)+((v9).xxxx);r0.y=nativeValue16.y;
vec4 nativeValue17=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue17.z;
vec4 nativeValue18=texture(C_t2_s3,((r0).xyxx).xy).xywz;r0.xyw=nativeValue18.xyw;
vec4 nativeValue19=sourceMax((v9).yyyy,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r1.x=nativeValue19.x;
vec4 nativeValue20=log2((r1).xxxx);r1.x=nativeValue20.x;
vec4 nativeValue21=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue21.x;
vec4 nativeValue22=exp2((r1).xxxx);r1.x=nativeValue22.x;
vec4 nativeValue23=((r0).xyxw)+(-((r1).xxxx));r0.xyw=nativeValue23.xyw;
vec4 nativeValue24=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue24.x;
vec4 nativeValue25=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.x=nativeValue25.x;
vec4 nativeValue26=((r0).xyxw)/((r1).xxxx);r0.xyw=nativeValue26.xyw;
vec4 nativeValue27=sourceMax((r0).xyxw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyw=nativeValue27.xyw;
vec4 nativeValue28=((r0).xywx)*((v1).wwww);r1.xyz=nativeValue28.xyz;
vec4 nativeValue29=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue29.x;
vec4 nativeValue30=inversesqrt((r0).xxxx);r0.x=nativeValue30.x;
vec4 nativeValue31=((r0).xxxx)*((v1).xyxz);r0.xyw=nativeValue31.xyw;
vec4 nativeValue32=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r2.w=nativeValue32.w;
vec4 nativeValue33=inversesqrt((r2).wwww);r2.w=nativeValue33.w;
vec4 nativeValue34=((r2).wwww)*((v2).xyzx);r3.xyz=nativeValue34.xyz;
vec4 nativeValue35=vec4(dot(((r3).xyzx).xyz,((r0).xywx).xyz));r0.x=nativeValue35.x;
vec4 nativeValue36=((r0).xxxx)*((r0).xxxx);r0.y=nativeValue36.y;
vec4 nativeValue37=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue37.x;
vec4 nativeValue38=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue38.x;
vec4 nativeValue39=fma(-((r0).xxxx),(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue39.x;
vec4 nativeValue40=fma((r0).xxxx,uintBitsToFloat(uvec4(0xc2c70146u,0xc2c70146u,0xc2c70146u,0xc2c70146u)),uintBitsToFloat(uvec4(0x42c70146u,0x42c70146u,0x42c70146u,0x42c70146u)));r0.x=nativeValue40.x;
vec4 nativeValue41=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue41.x;
vec4 nativeValue42=fma((v5).xyzw,(r0).xxxx,(v6).xyzw);r3.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3fbb226cu,0x3fbb226cu,0x3fbb226cu,0x3fbb226cu)),uintBitsToFloat(uvec4(0xbeec89b1u,0xbeec89b1u,0xbeec89b1u,0xbeec89b1u))));r0.x=nativeValue43.x;
vec4 nativeValue44=texture(C_t0_s1,((v0).xyxx).xy).yxzw;r0.y=nativeValue44.y;
vec4 nativeValue45=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue45.x;
vec4 nativeValue46=sourceSat(fma((r0).xxxx,(v9).wwww,(v9).zzzz));r0.x=nativeValue46.x;
vec4 nativeValue47=sourceSat(((r0).xxxx)*((v0).zzzz));r1.w=nativeValue47.w;
vec4 nativeValue48=((r1).xyzw)*((r3).xyzw);r1.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=vec4(dot(((C_cb8[7]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r0.x=nativeValue49.x;
vec4 nativeValue50=((r0).xxxx)*((r1).wwww);r0.x=nativeValue50.x;
vec4 nativeValue51=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue52.xyz;
vec4 nativeValue53=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue53.y;
vec4 nativeValue54=sqrt((r0).yyyy);r0.y=nativeValue54.y;
vec4 nativeValue55=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.y=nativeValue55.y;
vec4 nativeValue56=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue56.y;
vec4 nativeValue57=sqrt((r0).yyyy);r2.z=nativeValue57.z;
vec4 nativeValue58=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r0.y=nativeValue58.y;
vec4 nativeValue59=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.w=nativeValue59.w;
vec4 nativeValue60=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue60.w;
vec4 nativeValue61=fma((r0).yyyy,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue61.y;
vec4 nativeValue62=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue62.x;
vec4 nativeValue63=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue63.x;
vec4 nativeValue64=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue64.xyz;
vec4 nativeValue65=sourceSat((C_cb0[97]).xxxx);r0.y=nativeValue65.y;
vec4 nativeValue66=((r0).yyyy)*((r0).xxxx);o0.w=nativeValue66.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD10;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD8;
in vec4 Native_TEXCOORD9;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD10).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v8.xyzw=(Native_TEXCOORD8).xyzw;v9.xyzw=(Native_TEXCOORD9).xyzw;v10.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
