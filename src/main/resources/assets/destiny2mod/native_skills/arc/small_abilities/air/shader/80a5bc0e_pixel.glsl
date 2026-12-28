#version 430
uniform vec4 C_cb0[119];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s2;
uniform sampler2D C_t2_s2;
uniform sampler2D C_t1_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=sourceMax((v5).zzzz,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue2.w;
vec4 nativeValue3=log2((r0).wwww);r0.w=nativeValue3.w;
vec4 nativeValue4=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue4.w;
vec4 nativeValue5=exp2((r0).wwww);r0.w=nativeValue5.w;
vec4 nativeValue6=(-((r0).wwww))+((r0).xyzx);r0.xyz=nativeValue6.xyz;
vec4 nativeValue7=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue7.w;
vec4 nativeValue8=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).xyzx)/((r0).wwww);r0.xyz=nativeValue9.xyz;
vec4 nativeValue10=sourceMax((r0).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyz=nativeValue10.xyz;
vec4 nativeValue11=(v6).zzzz;r1.x=nativeValue11.x;
vec4 nativeValue12=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.z=nativeValue12.z;
vec4 nativeValue13=((r0).xyzx)*((r1).xxzx);r0.xyz=nativeValue13.xyz;
vec4 nativeValue14=(C_cb13[1]).wwww;r1.x=nativeValue14.x;
vec4 nativeValue15=(v6).zzzz;r1.z=nativeValue15.z;
vec4 nativeValue16=((r0).xyzx)*((r1).xxzx);r0.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r0).xyzx)*((C_cb13[1]).xxwx);r0.xyz=nativeValue17.xyz;
vec4 nativeValue18=uintBitsToFloat(uvec4(0x3ebe50e7u,0x3f0431adu,0x00000000u,0x00000000u));r1.xy=nativeValue18.xy;
vec4 nativeValue19=(C_cb13[1]).xxxx;r1.z=nativeValue19.z;
vec4 nativeValue20=((r0).xyzx)*((r1).xyzx);r0.xyz=nativeValue20.xyz;
vec4 nativeValue21=fma((v0).xyxx,(v3).xyxx,(v3).zwzz);r1.xy=nativeValue21.xy;
vec4 nativeValue22=texture(C_t2_s2,((r1).xyxx).xy).xyzw;r1.xy=nativeValue22.xy;
vec4 nativeValue23=fma((r1).xyxx,(v5).xxxx,(v0).xyxx);r1.xy=nativeValue23.xy;
vec4 nativeValue24=fma((v5).xxxx,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),(r1).xyxx);r1.xy=nativeValue24.xy;
vec4 nativeValue25=((C_cb0[12]).zzzz)*((C_cb0[118]).xxxx);r0.w=nativeValue25.w;
vec4 nativeValue26=floor((r0).wwww);r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*((C_cb0[115]).xxxy);r1.zw=nativeValue27.zw;
vec4 nativeValue28=fma((r1).xyxx,(C_cb0[114]).xyxx,(r1).zwzz);r1.xy=nativeValue28.xy;
vec4 nativeValue29=texture(C_t1_s2,((r1).xyxx).xy).yzwx;r0.w=nativeValue29.w;
vec4 nativeValue30=log2((r0).wwww);r0.w=nativeValue30.w;
vec4 nativeValue31=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue31.w;
vec4 nativeValue32=exp2((r0).wwww);r0.w=nativeValue32.w;
vec4 nativeValue33=sourceSat(fma((r0).wwww,(v6).yyyy,(v6).xxxx));r1.x=nativeValue33.x;
vec4 nativeValue34=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e99999au,0xbf4ccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f4ccccdu,0x00000000u)));r1.yz=nativeValue34.yz;
vec4 nativeValue35=sourceSat(((r1).xxxx)*((v0).zzzz));r0.w=nativeValue35.w;
vec4 nativeValue36=vec4(dot(((C_cb8[7]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.x=nativeValue36.x;
vec4 nativeValue37=((r0).wwww)*((r1).xxxx);r0.w=nativeValue37.w;
vec4 nativeValue38=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue38.x;
vec4 nativeValue39=sqrt((r1).xxxx);r1.x=nativeValue39.x;
vec4 nativeValue40=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue40.x;
vec4 nativeValue41=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue41.x;
vec4 nativeValue42=sqrt((r1).xxxx);r2.z=nativeValue42.z;
vec4 nativeValue43=((v7).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue43.xy;
vec4 nativeValue44=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue44.x;
vec4 nativeValue45=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.w=nativeValue45.w;
vec4 nativeValue46=((r2).xyxx)*((C_cb12[12]).xyxx);r2.xy=nativeValue46.xy;
vec4 nativeValue47=intBitsToFloat(sourceFtoi((r2).xyxx));r2.xy=nativeValue47.xy;
vec4 nativeValue48=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.w=nativeValue48.w;
vec4 nativeValue49=fma((r1).xxxx,(r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue49.x;
vec4 nativeValue50=((r0).wwww)*((r1).xxxx);r0.w=nativeValue50.w;
vec4 nativeValue51=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue51.zw;
vec4 nativeValue52=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue52.x;
vec4 nativeValue53=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue53.x;
vec4 nativeValue54=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue54.x;
vec4 nativeValue55=fma((r1).zzzz,(v5).wwww,(v0).wwww);r1.z=nativeValue55.z;
vec4 nativeValue56=((r1).yyyy)*((v5).wwww);r1.y=nativeValue56.y;
vec4 nativeValue57=(-((r1).zzzz))+((r1).xxxx);r1.x=nativeValue57.x;
vec4 nativeValue58=sourceSat(((r1).xxxx)/((r1).yyyy));r1.x=nativeValue58.x;
vec4 nativeValue59=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue59.x;
vec4 nativeValue60=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue60.x;
vec4 nativeValue61=((r0).wwww)*((r1).xxxx);r0.w=nativeValue61.w;
vec4 nativeValue62=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue62.xyz;
vec4 nativeValue63=sourceSat((C_cb0[97]).xxxx);r0.x=nativeValue63.x;
vec4 nativeValue64=((r0).xxxx)*((r0).wwww);o0.w=nativeValue64.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyz=(Native_TEXCOORD6).xyz;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
