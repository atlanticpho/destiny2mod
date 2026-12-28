#version 430
uniform vec4 C_cb0[16];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t4_s2;
uniform sampler2D C_t3_s2;
uniform sampler2D C_t2_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxx,(v5).xyxx,(v5).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t4_s2,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x00000000u,0x00000000u)),(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbd4ccccdu,0xbd4ccccdu,0x00000000u,0x00000000u)));r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(v4).xyxx,(v4).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t3_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=((v0).yyxy)*(uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0x3f800000u,0x00000000u)));r0.yz=nativeValue6.yz;
vec4 nativeValue7=texture(C_t2_s2,((r0).yzyy).xy).yxzw;r0.y=nativeValue7.y;
vec4 nativeValue8=log2((r0).yyyy);r0.y=nativeValue8.y;
vec4 nativeValue9=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue9.y;
vec4 nativeValue10=exp2((r0).yyyy);r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue11.x;
vec4 nativeValue12=fma((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xbf5d7732u,0x3c3e0de8u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f5d7732u,0x3db81d7eu,0x00000000u)));r0.yz=nativeValue12.yz;
vec4 nativeValue13=sourceSat(fma((r0).xxxx,(v1).wwww,uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu))));r0.x=nativeValue13.x;
vec4 nativeValue14=((r0).yyyy)*((C_cb0[15]).yyyy);r0.y=nativeValue14.y;
vec4 nativeValue15=fma((r0).zzzz,(C_cb0[15]).yyyy,(v0).wwww);r0.z=nativeValue15.z;
vec4 nativeValue16=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue16.zw;
vec4 nativeValue17=((v9).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue17.xy;
vec4 nativeValue18=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue18.xy;
vec4 nativeValue19=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue19.xy;
vec4 nativeValue20=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue20.w;
vec4 nativeValue21=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue21.w;
vec4 nativeValue22=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue22.w;
vec4 nativeValue23=(-((r0).zzzz))+((r0).wwww);r0.z=nativeValue23.z;
vec4 nativeValue24=sourceSat(((r0).zzzz)/((r0).yyyy));r0.y=nativeValue24.y;
vec4 nativeValue25=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue25.y;
vec4 nativeValue26=fma((v0).xxyx,(v3).xxyx,(v3).zzwz);r0.yz=nativeValue26.yz;
vec4 nativeValue27=texture(C_t0_s2,((r0).yzyy).xy).xyzw;r1.x=nativeValue27.x;
vec4 nativeValue28=texture(C_t1_s3,((r1).xyxx).xy).wxyz;r0.yzw=nativeValue28.yzw;
vec4 nativeValue29=(-((r1).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue29.x;
vec4 nativeValue30=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xbd420300u,0xbd420300u,0xbd420300u)));r0.yzw=nativeValue30.yzw;
vec4 nativeValue31=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f865d44u,0x3f865d44u,0x3f865d44u)));r0.yzw=nativeValue31.yzw;
vec4 nativeValue32=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue32.yzw;
vec4 nativeValue33=((r0).xxxx)*((r0).yyzw);r1.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r0).yyzw)*((C_cb0[13]).xxyz);r0.yzw=nativeValue34.yzw;
vec4 nativeValue35=((r0).yyzw)*((C_cb0[15]).zzzz);r0.yzw=nativeValue35.yzw;
vec4 nativeValue36=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue36.yzw;
vec4 nativeValue37=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue37.yzw;
vec4 nativeValue38=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue38.yzw;
vec4 nativeValue39=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue39.x;
vec4 nativeValue40=uintBitsToFloat(uvec4(lessThan((r1).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.yzw=nativeValue40.yzw;
vec4 nativeValue41=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).yyyy)));r1.y=nativeValue41.y;
vec4 nativeValue42=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r1).yyyy)));r1.y=nativeValue42.y;
if(floatBitsToUint((r1).yyyy).x!=0u)discard;
vec4 nativeValue43=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.y=nativeValue43.y;
vec4 nativeValue44=sqrt((r1).yyyy);r1.y=nativeValue44.y;
vec4 nativeValue45=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue45.y;
vec4 nativeValue46=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue46.y;
vec4 nativeValue47=sqrt((r1).yyyy);r2.z=nativeValue47.z;
vec4 nativeValue48=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue48.y;
vec4 nativeValue49=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r1.z=nativeValue49.z;
vec4 nativeValue50=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue50.z;
vec4 nativeValue51=fma((r1).yyyy,(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue51.y;
vec4 nativeValue52=((r0).xxxx)*((r1).yyyy);r0.x=nativeValue52.x;
vec4 nativeValue53=((r1).xxxx)*((r0).xxxx);r0.x=nativeValue53.x;
vec4 nativeValue54=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue54.xyz;
vec4 nativeValue55=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue55.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD9;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD9).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v9.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
