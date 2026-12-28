#version 430
uniform vec4 C_cb0[119];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t3_s2,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x00000000u,0x00000000u)),(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbe4ccccdu,0xbe4ccccdu,0x00000000u,0x00000000u)));r0.xy=nativeValue3.xy;
vec4 nativeValue4=((v4).yyyy)*((C_cb0[118]).xxxx);r0.z=nativeValue4.z;
vec4 nativeValue5=floor((r0).zzzz);r0.z=nativeValue5.z;
vec4 nativeValue6=((r0).zzzz)*((C_cb0[115]).xxxy);r0.zw=nativeValue6.zw;
vec4 nativeValue7=fma((r0).xyxx,(C_cb0[114]).xyxx,(r0).zwzz);r0.xy=nativeValue7.xy;
vec4 nativeValue8=texture(C_t2_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue8.x;
vec4 nativeValue9=log2((r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue10.x;
vec4 nativeValue11=exp2((r0).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f297247u,0x3f297247u,0x3f297247u,0x3f297247u)),(v0).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue13.zw;
vec4 nativeValue14=((v5).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue14.xy;
vec4 nativeValue15=((r2).xxxy)*((C_cb12[12]).xxxy);r0.zw=nativeValue15.zw;
vec4 nativeValue16=intBitsToFloat(sourceFtoi((r0).zwzz));r1.xy=nativeValue16.xy;
vec4 nativeValue17=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue17.z;
vec4 nativeValue18=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue18.z;
vec4 nativeValue19=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue19.z;
vec4 nativeValue20=(-((r0).yyyy))+((r0).zzzz);r0.y=nativeValue20.y;
vec4 nativeValue21=sourceSat(((r0).yyyy)/((r0).xxxx));r0.y=nativeValue21.y;
vec4 nativeValue22=sourceSat(fma((r0).xxxx,(v4).wwww,uintBitsToFloat(uvec4(0xbef73eabu,0xbef73eabu,0xbef73eabu,0xbef73eabu))));r0.x=nativeValue22.x;
vec4 nativeValue23=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue23.y;
vec4 nativeValue24=((v0).xxyx)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r0.yz=nativeValue24.yz;
vec4 nativeValue25=texture(C_t0_s2,((r0).yzyy).xy).xyzw;r1.x=nativeValue25.x;
vec4 nativeValue26=texture(C_t1_s3,((r1).xyxx).xy).wxyz;r0.yzw=nativeValue26.yzw;
vec4 nativeValue27=(-((r1).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue27.x;
vec4 nativeValue28=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue28.yzw;
vec4 nativeValue29=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue29.yzw;
vec4 nativeValue30=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue30.yzw;
vec4 nativeValue31=((r0).xxxx)*((r0).yyzw);r1.yzw=nativeValue31.yzw;
vec4 nativeValue32=((r0).yyzw)*((v3).xxyz);r0.yzw=nativeValue32.yzw;
vec4 nativeValue33=((r0).yyzw)*((C_cb0[14]).wwww);r0.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue34.yzw;
vec4 nativeValue35=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue35.yzw;
vec4 nativeValue36=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue36.yzw;
vec4 nativeValue37=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue37.x;
vec4 nativeValue38=uintBitsToFloat(uvec4(lessThan((r1).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.yzw=nativeValue38.yzw;
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).yyyy)));r1.y=nativeValue39.y;
vec4 nativeValue40=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r1).yyyy)));r1.y=nativeValue40.y;
if(floatBitsToUint((r1).yyyy).x!=0u)discard;
vec4 nativeValue41=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.y=nativeValue41.y;
vec4 nativeValue42=sqrt((r1).yyyy);r1.y=nativeValue42.y;
vec4 nativeValue43=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue43.y;
vec4 nativeValue44=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue44.y;
vec4 nativeValue45=sqrt((r1).yyyy);r2.z=nativeValue45.z;
vec4 nativeValue46=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue46.y;
vec4 nativeValue47=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r1.z=nativeValue47.z;
vec4 nativeValue48=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue48.z;
vec4 nativeValue49=fma((r1).yyyy,(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue49.y;
vec4 nativeValue50=((r0).xxxx)*((r1).yyyy);r0.x=nativeValue50.x;
vec4 nativeValue51=((r1).xxxx)*((r0).xxxx);r0.x=nativeValue51.x;
vec4 nativeValue52=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue53.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
