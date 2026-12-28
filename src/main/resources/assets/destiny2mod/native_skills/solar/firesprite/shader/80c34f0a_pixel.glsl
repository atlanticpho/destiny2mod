#version 430
uniform vec4 C_cb0[120];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t3_s2;
uniform sampler2D C_t2_s2;
uniform sampler2D C_t4_s2;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;
uniform sampler2D C_t0_s2;
uniform sampler2D C_t1_s3;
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
vec4 nativeValue0=fma((v0).xyxx,(v5).xyxx,(v5).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t3_s2,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,(v10).yyyy,(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=((r0).xyxx)+(-((v10).yyyy));r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(v4).xyxx,(v4).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=((v10).wwww)*((C_cb0[119]).xxxx);r0.z=nativeValue5.z;
vec4 nativeValue6=floor((r0).zzzz);r0.z=nativeValue6.z;
vec4 nativeValue7=((r0).zzzz)*((C_cb0[116]).xxxy);r0.zw=nativeValue7.zw;
vec4 nativeValue8=fma((r0).xyxx,(C_cb0[115]).xyxx,(r0).zwzz);r0.xy=nativeValue8.xy;
vec4 nativeValue9=texture(C_t2_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue9.x;
vec4 nativeValue10=log2((r0).xxxx);r0.x=nativeValue10.x;
vec4 nativeValue11=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue11.x;
vec4 nativeValue12=exp2((r0).xxxx);r0.x=nativeValue12.x;
vec4 nativeValue13=texture(C_t4_s2,((v0).xyxx).xy).yxzw;r0.y=nativeValue13.y;
vec4 nativeValue14=log2((r0).yyyy);r0.y=nativeValue14.y;
vec4 nativeValue15=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue15.y;
vec4 nativeValue16=exp2((r0).yyyy);r0.y=nativeValue16.y;
vec4 nativeValue17=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue17.x;
vec4 nativeValue18=sourceSat(fma((r0).xxxx,(v11).wwww,(v11).zzzz));r0.y=nativeValue18.y;
vec4 nativeValue19=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbf400000u,0x00000000u,0xbe19999au,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3e19999au,0x00000000u)));r0.xz=nativeValue19.xz;
vec4 nativeValue20=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue20.y;
vec4 nativeValue21=vec4(dot(((C_cb8[7]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r0.w=nativeValue21.w;
vec4 nativeValue22=((r0).wwww)*((r0).yyyy);r0.y=nativeValue22.y;
vec4 nativeValue23=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue23.w;
vec4 nativeValue24=sqrt((r0).wwww);r0.w=nativeValue24.w;
vec4 nativeValue25=((r0).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.w=nativeValue25.w;
vec4 nativeValue26=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue26.w;
vec4 nativeValue27=sqrt((r0).wwww);r1.z=nativeValue27.z;
vec4 nativeValue28=((v12).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue28.xy;
vec4 nativeValue29=textureLod(C_t21_s1,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzwx;r0.w=nativeValue29.w;
vec4 nativeValue30=textureLod(C_t20_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r1.z=nativeValue30.z;
vec4 nativeValue31=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue31.xy;
vec4 nativeValue32=intBitsToFloat(sourceFtoi((r1).xyxx));r2.xy=nativeValue32.xy;
vec4 nativeValue33=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue33.x;
vec4 nativeValue34=fma((r0).wwww,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue34.w;
vec4 nativeValue35=((r0).wwww)*((r0).yyyy);r0.y=nativeValue35.y;
vec4 nativeValue36=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue36.zw;
vec4 nativeValue37=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yzwx;r0.w=nativeValue37.w;
vec4 nativeValue38=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue38.w;
vec4 nativeValue39=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue39.w;
vec4 nativeValue40=fma((r0).zzzz,(v11).yyyy,(v0).wwww);r0.z=nativeValue40.z;
vec4 nativeValue41=((r0).xxxx)*((v11).yyyy);r0.x=nativeValue41.x;
vec4 nativeValue42=(-((r0).zzzz))+((r0).wwww);r0.z=nativeValue42.z;
vec4 nativeValue43=sourceSat(((r0).zzzz)/((r0).xxxx));r0.x=nativeValue43.x;
vec4 nativeValue44=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue44.y;
vec4 nativeValue45=(-((r1).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue45.x;
vec4 nativeValue46=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue46.x;
vec4 nativeValue47=fma((v0).xxyx,(v3).xxyx,(v3).zzwz);r0.yz=nativeValue47.yz;
vec4 nativeValue48=texture(C_t0_s2,((r0).yzyy).xy).xyzw;r1.x=nativeValue48.x;
vec4 nativeValue49=texture(C_t1_s3,((r1).xyxx).xy).wxyz;r0.yzw=nativeValue49.yzw;
vec4 nativeValue50=sourceMax((v11).xxxx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r1.x=nativeValue50.x;
vec4 nativeValue51=log2((r1).xxxx);r1.x=nativeValue51.x;
vec4 nativeValue52=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue52.x;
vec4 nativeValue53=exp2((r1).xxxx);r1.x=nativeValue53.x;
vec4 nativeValue54=((r0).yyzw)+(-((r1).xxxx));r0.yzw=nativeValue54.yzw;
vec4 nativeValue55=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue55.x;
vec4 nativeValue56=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.x=nativeValue56.x;
vec4 nativeValue57=((r0).yyzw)/((r1).xxxx);r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue58.yzw;
vec4 nativeValue59=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.x=nativeValue59.x;
vec4 nativeValue60=(v1).wwww;r1.yz=nativeValue60.yz;
vec4 nativeValue61=((r0).yyzw)*((r1).xxyz);r0.yzw=nativeValue61.yzw;
vec4 nativeValue62=(v1).wwww;r1.x=nativeValue62.x;
vec4 nativeValue63=(C_cb13[1]).wwww;r1.yz=nativeValue63.yz;
vec4 nativeValue64=((r0).yyzw)*((r1).xxyz);r0.yzw=nativeValue64.yzw;
vec4 nativeValue65=((r0).yyzw)*((C_cb13[1]).wwxx);r0.yzw=nativeValue65.yzw;
vec4 nativeValue66=(C_cb13[1]).xxxx;r1.x=nativeValue66.x;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x00000000u,0x3e932b77u,0x3d97fd82u,0x00000000u));r1.yz=nativeValue67.yz;
vec4 nativeValue68=((r0).yyzw)*((r1).xxyz);r0.yzw=nativeValue68.yzw;
vec4 nativeValue69=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue69.xyz;
vec4 nativeValue70=sourceSat((C_cb0[97]).xxxx);r0.y=nativeValue70.y;
vec4 nativeValue71=((r0).yyyy)*((r0).xxxx);o0.w=nativeValue71.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD12;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD10;
in vec4 Native_TEXCOORD11;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD12).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v10.xyzw=(Native_TEXCOORD10).xyzw;v11.xyzw=(Native_TEXCOORD11).xyzw;v12.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
