#version 430
uniform vec4 C_cb0[106];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t3_s2;
uniform sampler2D C_t0_s2;
uniform sampler2D C_t2_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=fma((v0).xyxx,(v4).xyxx,(v4).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t3_s2,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+((v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue6.zw;
vec4 nativeValue7=((v7).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue7.xy;
vec4 nativeValue8=((r2).xxxy)*((C_cb12[12]).xxxy);r0.zw=nativeValue8.zw;
vec4 nativeValue9=intBitsToFloat(sourceFtoi((r0).zwzz));r1.xy=nativeValue9.xy;
vec4 nativeValue10=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue10.z;
vec4 nativeValue11=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue12.z;
vec4 nativeValue13=texture(C_t2_s2,((v0).xyxx).xy).yzwx;r0.w=nativeValue13.w;
vec4 nativeValue14=log2((r0).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue15.w;
vec4 nativeValue16=exp2((r0).wwww);r0.w=nativeValue16.w;
vec4 nativeValue17=fma((r0).wwww,uintBitsToFloat(uvec4(0xbe083127u,0xbe083127u,0xbe083127u,0xbe083127u)),(v0).wwww);r1.x=nativeValue17.x;
vec4 nativeValue18=((r1).xxxx)+(uintBitsToFloat(uvec4(0x3e645a1du,0x3e645a1du,0x3e645a1du,0x3e645a1du)));r1.x=nativeValue18.x;
vec4 nativeValue19=((r0).zzzz)+(-((r1).xxxx));r0.z=nativeValue19.z;
vec4 nativeValue20=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f843958u,0x3f843958u,0x3f843958u,0x3f843958u)),uintBitsToFloat(uvec4(0x3ec28f5cu,0x3ec28f5cu,0x3ec28f5cu,0x3ec28f5cu)));r1.x=nativeValue20.x;
vec4 nativeValue21=sourceSat(((r0).wwww)*((v1).wwww));r0.w=nativeValue21.w;
vec4 nativeValue22=sourceSat(((r0).zzzz)/((r1).xxxx));r0.z=nativeValue22.z;
vec4 nativeValue23=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue23.y;
vec4 nativeValue24=texture(C_t1_s3,((r0).xyxx).xy).xyzw;r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue25.x;
vec4 nativeValue26=((r1).xyzx)+(uintBitsToFloat(uvec4(0xbf2e717fu,0xbf2e717fu,0xbf2e717fu,0x00000000u)));r1.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r1).xyzx)*(uintBitsToFloat(uvec4(0x4048e41au,0x4048e41au,0x4048e41au,0x00000000u)));r1.xyz=nativeValue27.xyz;
vec4 nativeValue28=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r0).wwww)*((r1).xyzx);r3.xyz=nativeValue29.xyz;
vec4 nativeValue30=sourceSat(((r0).wwww)*((v0).zzzz));r4.w=nativeValue30.w;
vec4 nativeValue31=uintBitsToFloat(uvec4(lessThan((r3).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.yzw=nativeValue31.yzw;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue32.y;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue33.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue34=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue34.y;
vec4 nativeValue35=sqrt((r0).yyyy);r0.y=nativeValue35.y;
vec4 nativeValue36=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.y=nativeValue36.y;
vec4 nativeValue37=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue37.y;
vec4 nativeValue38=sqrt((r0).yyyy);r2.z=nativeValue38.z;
vec4 nativeValue39=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r0.y=nativeValue39.y;
vec4 nativeValue40=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r0.z=nativeValue40.z;
vec4 nativeValue41=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue41.z;
vec4 nativeValue42=fma((r0).yyyy,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue42.y;
vec4 nativeValue43=(C_cb0[10]).wwww;r2.x=nativeValue43.x;
vec4 nativeValue44=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r2.z=nativeValue44.z;
vec4 nativeValue45=((r1).xyzx)*((r2).xxzx);r1.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat(uvec4(0x3dedf8b1u,0x3f087ffeu,0x00000000u,0x00000000u));r2.xy=nativeValue46.xy;
vec4 nativeValue47=(C_cb0[10]).wwww;r2.z=nativeValue47.z;
vec4 nativeValue48=((r1).xyzx)*((r2).xyzx);r4.xyz=nativeValue48.xyz;
vec4 nativeValue49=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.z=nativeValue49.z;
vec4 nativeValue50=inversesqrt((r0).zzzz);r0.z=nativeValue50.z;
vec4 nativeValue51=((r0).zzzz)*((v1).xyzx);r1.xyz=nativeValue51.xyz;
vec4 nativeValue52=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.z=nativeValue52.z;
vec4 nativeValue53=inversesqrt((r0).zzzz);r0.z=nativeValue53.z;
vec4 nativeValue54=((r0).zzzz)*((v2).xyzx);r2.xyz=nativeValue54.xyz;
vec4 nativeValue55=vec4(dot(((r2).xyzx).xyz,((r1).xyzx).xyz));r0.z=nativeValue55.z;
vec4 nativeValue56=sourceMin(abs((r0).zzzz),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue56.z;
vec4 nativeValue57=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue57.z;
vec4 nativeValue58=log2((r0).zzzz);r0.z=nativeValue58.z;
vec4 nativeValue59=((r0).zzzz)*((C_cb0[104]).xxxx);r0.z=nativeValue59.z;
vec4 nativeValue60=exp2((r0).zzzz);r0.z=nativeValue60.z;
vec4 nativeValue61=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue61.w;
vec4 nativeValue62=fma((C_cb0[105]).xxxx,(r0).wwww,(r0).zzzz);r0.z=nativeValue62.z;
vec4 nativeValue63=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue63.z;
vec4 nativeValue64=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0xbff77668u,0xbff77668u,0xbff77668u,0xbff77668u)),uintBitsToFloat(uvec4(0x3ff77668u,0x3ff77668u,0x3ff77668u,0x3ff77668u))));r0.z=nativeValue64.z;
vec4 nativeValue65=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=((r1).xyzw)*((r4).xyzw);r1.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=((r0).yyyy)*((r1).wwww);r0.y=nativeValue67.y;
vec4 nativeValue68=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue71.x;
vec4 nativeValue72=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue72.xyz;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue73.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD7).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
