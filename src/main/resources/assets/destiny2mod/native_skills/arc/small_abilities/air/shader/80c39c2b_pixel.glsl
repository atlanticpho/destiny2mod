#version 430
uniform vec4 C_cb0[113];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue0.x;
vec4 nativeValue1=inversesqrt((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue3.w;
vec4 nativeValue4=inversesqrt((r0).wwww);r0.w=nativeValue4.w;
vec4 nativeValue5=((r0).wwww)*((v2).xyzx);r1.xyz=nativeValue5.xyz;
vec4 nativeValue6=vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue6.x;
vec4 nativeValue7=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue7.y;
vec4 nativeValue8=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue8.x;
vec4 nativeValue9=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3fca3633u,0x3fca3633u,0x3fca3633u,0x3fca3633u)),uintBitsToFloat(uvec4(0xbe558927u,0xbe558927u,0xbe558927u,0xbe558927u))));r0.x=nativeValue9.x;
vec4 nativeValue10=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue10.y;
vec4 nativeValue11=log2((r0).yyyy);r0.y=nativeValue11.y;
vec4 nativeValue12=((r0).yyyy)*((C_cb0[111]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=exp2((r0).yyyy);r0.y=nativeValue13.y;
vec4 nativeValue14=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue14.z;
vec4 nativeValue15=fma((C_cb0[112]).xxxx,(r0).zzzz,(r0).yyyy);r0.y=nativeValue15.y;
vec4 nativeValue16=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue16.y;
vec4 nativeValue17=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0xbf7ffcb9u,0xbf7ffcb9u,0xbf7ffcb9u,0xbf7ffcb9u)),uintBitsToFloat(uvec4(0x3f7ffcb9u,0x3f7ffcb9u,0x3f7ffcb9u,0x3f7ffcb9u))));r0.y=nativeValue17.y;
vec4 nativeValue18=fma((C_cb0[9]).xyzw,(r0).yyyy,(C_cb0[10]).xyzw);r1.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=fma((v0).xxyx,(v4).xxyx,(v4).zzwz);r0.yz=nativeValue19.yz;
vec4 nativeValue20=texture(C_t3_s1,((r0).yzyy).xy).zxyw;r0.yz=nativeValue20.yz;
vec4 nativeValue21=fma((r0).yyzy,(v6).wwww,(v0).xxyx);r0.yz=nativeValue21.yz;
vec4 nativeValue22=fma((v6).wwww,uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)),(r0).yyzy);r0.yz=nativeValue22.yz;
vec4 nativeValue23=fma((r0).yyzy,(v3).xxyx,(v3).zzwz);r0.yz=nativeValue23.yz;
vec4 nativeValue24=texture(C_t1_s1,((r0).yzyy).xy).zxyw;r0.y=nativeValue24.y;
vec4 nativeValue25=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue25.zw;
vec4 nativeValue26=((v8).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue26.xy;
vec4 nativeValue27=((r3).xyxx)*((C_cb12[12]).xyxx);r4.xy=nativeValue27.xy;
vec4 nativeValue28=intBitsToFloat(sourceFtoi((r4).xyxx));r2.xy=nativeValue28.xy;
vec4 nativeValue29=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yzwx;r0.w=nativeValue29.w;
vec4 nativeValue30=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue30.w;
vec4 nativeValue31=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue31.w;
vec4 nativeValue32=((r0).wwww)+(-((v0).wwww));r0.w=nativeValue32.w;
vec4 nativeValue33=sourceSat(((r0).wwww)*(uintBitsToFloat(uvec4(0x3eaaaaabu,0x3eaaaaabu,0x3eaaaaabu,0x3eaaaaabu))));r0.w=nativeValue33.w;
vec4 nativeValue34=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue34.w;
vec4 nativeValue35=((r0).wwww)+((v7).xxxx);r0.z=nativeValue35.z;
vec4 nativeValue36=texture(C_t2_s3,((r0).yzyy).xy).xyzw;r2.xyz=nativeValue36.xyz;
vec4 nativeValue37=sourceMax((v7).yyyy,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.y=nativeValue37.y;
vec4 nativeValue38=log2((r0).yyyy);r0.y=nativeValue38.y;
vec4 nativeValue39=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue39.y;
vec4 nativeValue40=exp2((r0).yyyy);r0.y=nativeValue40.y;
vec4 nativeValue41=(-((r0).yyyy))+((r2).xyzx);r2.xyz=nativeValue41.xyz;
vec4 nativeValue42=(-((r0).yyyw))+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x3f800000u)));r0.yw=nativeValue42.yw;
vec4 nativeValue43=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.y=nativeValue43.y;
vec4 nativeValue44=((r2).xyzx)/((r0).yyyy);r2.xyz=nativeValue44.xyz;
vec4 nativeValue45=sourceMax((r2).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r2).xyzx)*((v1).wwww);r2.xyz=nativeValue46.xyz;
vec4 nativeValue47=texture(C_t0_s1,((v0).xyxx).xy).yxzw;r0.y=nativeValue47.y;
vec4 nativeValue48=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue48.x;
vec4 nativeValue49=sourceSat(fma((r0).xxxx,(v7).wwww,(v7).zzzz));r0.x=nativeValue49.x;
vec4 nativeValue50=sourceSat(((r0).xxxx)*((v0).zzzz));r2.w=nativeValue50.w;
vec4 nativeValue51=((r1).xyzw)*((r2).xyzw);r1.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=vec4(dot(((C_cb8[7]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r0.x=nativeValue52.x;
vec4 nativeValue53=((r0).xxxx)*((r1).wwww);r0.x=nativeValue53.x;
vec4 nativeValue54=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue55.xyz;
vec4 nativeValue56=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue56.y;
vec4 nativeValue57=sqrt((r0).yyyy);r0.y=nativeValue57.y;
vec4 nativeValue58=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.y=nativeValue58.y;
vec4 nativeValue59=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue59.y;
vec4 nativeValue60=sqrt((r0).yyyy);r3.z=nativeValue60.z;
vec4 nativeValue61=textureLod(C_t21_s2,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r0.y=nativeValue61.y;
vec4 nativeValue62=textureLod(C_t20_s2,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r0.z=nativeValue62.z;
vec4 nativeValue63=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue63.z;
vec4 nativeValue64=fma((r0).yyyy,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue64.y;
vec4 nativeValue65=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue65.x;
vec4 nativeValue66=((r0).wwww)*((r0).xxxx);r0.x=nativeValue66.x;
vec4 nativeValue67=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue67.xyz;
vec4 nativeValue68=sourceSat((C_cb0[97]).xxxx);r0.y=nativeValue68.y;
vec4 nativeValue69=((r0).yyyy)*((r0).xxxx);o0.w=nativeValue69.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD8;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD7;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD8).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v8.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
