#version 430
uniform vec4 C_cb0[103];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s2;
uniform sampler3D C_t21_s3;
uniform sampler2D C_t20_s3;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=texture(C_t0_s1,((v0).xyxx).xy).xyzw;r0.x=nativeValue0.x;
vec4 nativeValue1=log2((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue2.x;
vec4 nativeValue3=exp2((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=texture(C_t1_s1,((v0).xyxx).xy).yxzw;r0.y=nativeValue4.y;
vec4 nativeValue5=log2((r0).yyyy);r0.y=nativeValue5.y;
vec4 nativeValue6=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue6.y;
vec4 nativeValue7=exp2((r0).yyyy);r0.y=nativeValue7.y;
vec4 nativeValue8=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue8.x;
vec4 nativeValue9=log2((r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*((C_cb0[100]).xxxx);r0.x=nativeValue10.x;
vec4 nativeValue11=exp2((r0).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=texture(C_t2_s2,((v0).xyxx).xy).yxzw;r0.y=nativeValue12.y;
vec4 nativeValue13=log2((r0).yyyy);r0.y=nativeValue13.y;
vec4 nativeValue14=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue14.y;
vec4 nativeValue15=exp2((r0).yyyy);r0.y=nativeValue15.y;
vec4 nativeValue16=sourceMin((r0).yyyy,(C_cb0[102]).xxxx);r0.y=nativeValue16.y;
vec4 nativeValue17=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue17.x;
vec4 nativeValue18=(-((C_cb0[15]).xxyz))+((C_cb0[98]).xxyz);r0.yzw=nativeValue18.yzw;
vec4 nativeValue19=fma((C_cb0[16]).wwww,(r0).yyzw,(C_cb0[15]).xxyz);r0.yzw=nativeValue19.yzw;
vec4 nativeValue20=fma((r0).yzwy,(r0).xxxx,uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r0.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r0).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r0.xyz=nativeValue21.xyz;
vec4 nativeValue22=sourceMax((r0).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyz=nativeValue22.xyz;
vec4 nativeValue23=sourceSat((v1).wwww);r0.w=nativeValue23.w;
vec4 nativeValue24=((r0).wwww)*((r0).xyzx);r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r0).xyzx)*((C_cb0[17]).xxxx);r0.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r0).xyzx)*((C_cb8[7]).xyzx);r0.xyz=nativeValue28.xyz;
vec4 nativeValue29=sourceSat(((r0).wwww)*((v0).zzzz));r0.w=nativeValue29.w;
vec4 nativeValue30=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue30.xyz;
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue31.x;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue32.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue33=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue33.x;
vec4 nativeValue34=sqrt((r1).xxxx);r1.x=nativeValue34.x;
vec4 nativeValue35=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue35.x;
vec4 nativeValue36=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue36.x;
vec4 nativeValue37=sqrt((r1).xxxx);r1.z=nativeValue37.z;
vec4 nativeValue38=((v3).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue38.xy;
vec4 nativeValue39=textureLod(C_t21_s3,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue39.z;
vec4 nativeValue40=textureLod(C_t20_s3,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.w=nativeValue40.w;
vec4 nativeValue41=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue41.xy;
vec4 nativeValue42=intBitsToFloat(sourceFtoi((r1).xyxx));r2.xy=nativeValue42.xy;
vec4 nativeValue43=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue43.x;
vec4 nativeValue44=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue44.x;
vec4 nativeValue45=((r0).wwww)*((r1).xxxx);r0.w=nativeValue45.w;
vec4 nativeValue46=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue46.zw;
vec4 nativeValue47=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue47.x;
vec4 nativeValue48=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue48.x;
vec4 nativeValue49=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue49.x;
vec4 nativeValue50=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue50.x;
vec4 nativeValue51=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r1.x=nativeValue51.x;
vec4 nativeValue52=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue52.x;
vec4 nativeValue53=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue53.x;
vec4 nativeValue54=((r0).wwww)*((r1).xxxx);r0.w=nativeValue54.w;
vec4 nativeValue55=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue55.xyz;
vec4 nativeValue56=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue56.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
