#version 430
uniform vec4 C_cb0[128];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t20_s2;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t15_s3;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxy,(C_cb0[9]).xyzw,(v0).yxyx);r0.xyzw=nativeValue0.xyzw;
vec4 nativeValue1=fract((r0).xyzw);r0.xyzw=nativeValue1.xyzw;
vec4 nativeValue2=((r0).xyzw)*((r0).xyzw);r0.xyzw=nativeValue2.xyzw;
vec4 nativeValue3=vec4(dot(((r0).xyzw).xyzw,(uintBitsToFloat(uvec4(0x437b0000u,0x437b0000u,0x437b0000u,0x437b0000u))).xyzw));r0.x=nativeValue3.x;
vec4 nativeValue4=fract((r0).xxxx);r0.x=nativeValue4.x;
vec4 nativeValue5=(-((r0).xxxx))+((C_cb0[101]).xxxx);r0.y=nativeValue5.y;
vec4 nativeValue6=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.z=nativeValue6.z;
vec4 nativeValue7=sqrt((r0).zzzz);r0.z=nativeValue7.z;
vec4 nativeValue8=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e93f6c2u,0x3e2aaac1u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbe1fb656u,0xbe2aaac1u))));r0.zw=nativeValue8.zw;
vec4 nativeValue9=fma((r0).wwww,(r0).yyyy,(r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=texture(C_t0_s1,((v0).xyxx).xy).yxzw;r0.y=nativeValue10.y;
vec4 nativeValue11=log2((r0).yyyy);r0.w=nativeValue11.w;
vec4 nativeValue12=((r0).yyyy)+(-((C_cb0[103]).xxxx));r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).zzzz,(r0).yyyy,(C_cb0[103]).xxxx);r0.y=nativeValue13.y;
vec4 nativeValue14=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue14.z;
vec4 nativeValue15=exp2((r0).zzzz);r0.z=nativeValue15.z;
vec4 nativeValue16=fma((r0).zzzz,(r0).xxxx,uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.x=nativeValue16.x;
vec4 nativeValue17=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.x=nativeValue17.x;
vec4 nativeValue18=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue18.x;
vec4 nativeValue19=sourceSat(((r0).yyyy)*((v3).wwww));r0.z=nativeValue19.z;
vec4 nativeValue20=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x403bafb8u,0x00000000u,0x3ed4a234u)),uintBitsToFloat(uvec4(0x00000000u,0x3d8a0903u,0x00000000u,0x3d378034u)));r0.yw=nativeValue20.yw;
vec4 nativeValue21=((r0).zzzz)*((r0).xxxx);r1.x=nativeValue21.x;
vec4 nativeValue22=sourceSat(((r0).zzzz)*((v0).zzzz));r0.z=nativeValue22.z;
vec4 nativeValue23=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.x=nativeValue23.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue24=((r0).yyyy)*((v3).zzzz);r0.y=nativeValue24.y;
vec4 nativeValue25=fma((r0).wwww,(v3).zzzz,(v0).wwww);r0.w=nativeValue25.w;
vec4 nativeValue26=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue26.zw;
vec4 nativeValue27=((v4).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue27.xy;
vec4 nativeValue28=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue28.xy;
vec4 nativeValue29=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue29.xy;
vec4 nativeValue30=sourceLoad_t10(floatBitsToUint((r1).xyzw)).xyzw;r1.x=nativeValue30.x;
vec4 nativeValue31=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue31.x;
vec4 nativeValue32=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue32.x;
vec4 nativeValue33=(-((r0).wwww))+((r1).xxxx);r0.w=nativeValue33.w;
vec4 nativeValue34=sourceSat(((r0).wwww)/((r0).yyyy));r0.y=nativeValue34.y;
vec4 nativeValue35=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue35.y;
vec4 nativeValue36=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue36.y;
vec4 nativeValue37=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.w=nativeValue37.w;
vec4 nativeValue38=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue38.w;
vec4 nativeValue39=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue39.x;
vec4 nativeValue40=sqrt((r1).xxxx);r1.x=nativeValue40.x;
vec4 nativeValue41=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue41.y;
vec4 nativeValue42=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue42.y;
vec4 nativeValue43=sqrt((r1).yyyy);r2.z=nativeValue43.z;
vec4 nativeValue44=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue44.y;
vec4 nativeValue45=fma((r1).yyyy,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue45.w;
vec4 nativeValue46=((r0).wwww)*((r0).zzzz);r0.z=nativeValue46.z;
vec4 nativeValue47=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue47.y;
vec4 nativeValue48=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[127]).xxxx);r0.z=nativeValue48.z;
vec4 nativeValue49=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue49.z;
vec4 nativeValue50=(-((r0).zzzz))+((r1).xxxx);r0.z=nativeValue50.z;
vec4 nativeValue51=(-((v2).zzzz))/((r1).xxxx);r0.w=nativeValue51.w;
vec4 nativeValue52=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.y=nativeValue52.y;
vec4 nativeValue53=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x37a7c5acu,0x37a7c5acu,0x37a7c5acu,0x37a7c5acu))));r0.z=nativeValue53.z;
vec4 nativeValue54=sqrt((r0).zzzz);r1.x=nativeValue54.x;
vec4 nativeValue55=textureLod(C_t15_s3,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.xyz=nativeValue55.xyz;
vec4 nativeValue56=(C_cb0[15]).wwww;r2.xy=nativeValue56.xy;
vec4 nativeValue57=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r2.z=nativeValue57.z;
vec4 nativeValue58=((r0).xxxx)*((r2).xxyz);r0.xzw=nativeValue58.xzw;
vec4 nativeValue59=(C_cb13[1]).wwww;r2.xy=nativeValue59.xy;
vec4 nativeValue60=(C_cb0[15]).wwww;r2.z=nativeValue60.z;
vec4 nativeValue61=((r0).xxzw)*((r2).xxyz);r0.xzw=nativeValue61.xzw;
vec4 nativeValue62=((r0).xxzw)*((C_cb13[1]).xxxw);r0.xzw=nativeValue62.xzw;
vec4 nativeValue63=uintBitsToFloat(uvec4(0x3da44a62u,0x3e90f8e8u,0x00000000u,0x00000000u));r2.xy=nativeValue63.xy;
vec4 nativeValue64=(C_cb13[1]).xxxx;r2.z=nativeValue64.z;
vec4 nativeValue65=((r0).xxzw)*((r2).xxyz);r0.xzw=nativeValue65.xzw;
vec4 nativeValue66=((r1).xxyz)*((r0).xxzw);r0.xzw=nativeValue66.xzw;
vec4 nativeValue67=((r0).yyyy)*((r0).xzwx);o0.xyz=nativeValue67.xyz;
vec4 nativeValue68=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue68.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
