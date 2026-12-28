#version 430
uniform vec4 C_cb0[130];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s3;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=fma((v0).xyxx,(v4).xyxx,(v4).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t2_s3,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,(v8).yyyy,(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((v8).yyyy,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=texture(C_t1_s3,((r0).xyxx).xy).xyzw;r0.x=nativeValue4.x;
vec4 nativeValue5=log2((r0).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue6.x;
vec4 nativeValue7=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[129]).xxxx);r0.y=nativeValue7.y;
vec4 nativeValue8=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue8.x;
vec4 nativeValue9=exp2((r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=sourceSat(fma((r0).xxxx,(v8).wwww,(v8).zzzz));r0.x=nativeValue10.x;
vec4 nativeValue11=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue11.y;
vec4 nativeValue12=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue13.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue14=fma((v0).xxyx,(v3).xxyx,(v3).zzwz);r0.yz=nativeValue14.yz;
vec4 nativeValue15=texture(C_t0_s3,((r0).yzyy).xy).wxyz;r0.yzw=nativeValue15.yzw;
vec4 nativeValue16=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue16.yzw;
vec4 nativeValue17=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue17.yzw;
vec4 nativeValue18=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue18.yzw;
vec4 nativeValue19=((r0).yyzw)*((v5).xxyz);r0.yzw=nativeValue19.yzw;
vec4 nativeValue20=((r0).yyzw)*((v1).wwww);r0.yzw=nativeValue20.yzw;
vec4 nativeValue21=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue21.yzw;
vec4 nativeValue22=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue22.yzw;
vec4 nativeValue23=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue23.yzw;
vec4 nativeValue24=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue24.x;
vec4 nativeValue25=sqrt((r1).xxxx);r1.x=nativeValue25.x;
vec4 nativeValue26=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue26.y;
vec4 nativeValue27=sourceSat(fma((r1).xxxx,(C_cb0[116]).xxxx,(C_cb0[116]).yyyy));r1.x=nativeValue27.x;
vec4 nativeValue28=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue28.y;
vec4 nativeValue29=sqrt((r1).yyyy);r2.z=nativeValue29.z;
vec4 nativeValue30=((v9).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue30.xy;
vec4 nativeValue31=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue31.y;
vec4 nativeValue32=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=fma((r0).yyzw,(r3).wwww,(r3).xxyz);r0.yzw=nativeValue35.yzw;
vec4 nativeValue36=texture(C_t11_s1,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=texture(C_t13_s1,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=((r2).xxyx)*((C_cb12[12]).xxyx);r1.yz=nativeValue38.yz;
vec4 nativeValue39=intBitsToFloat(sourceFtoi((r1).yzyy));r2.xy=nativeValue39.xy;
vec4 nativeValue40=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=fma((r1).xxxx,(r3).xyzw,(r4).xyzw);r1.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue44.yzw;
vec4 nativeValue45=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue45.zw;
vec4 nativeValue46=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue46.x;
vec4 nativeValue47=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue47.x;
vec4 nativeValue48=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue48.x;
vec4 nativeValue49=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue49.x;
vec4 nativeValue50=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x3ee38e39u,0x3ee38e39u,0x3ee38e39u,0x3ee38e39u))));r1.x=nativeValue50.x;
vec4 nativeValue51=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue51.x;
vec4 nativeValue52=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue52.x;
vec4 nativeValue53=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue53.x;
vec4 nativeValue54=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue54.xyz;
vec4 nativeValue55=(r0).xxxx;o0.w=nativeValue55.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD9;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD8;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD9).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v8.xyzw=(Native_TEXCOORD8).xyzw;v9.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
