#version 430
uniform vec4 C_cb0[12];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s2,((r0).xyxx).xy).yzxw;r0.z=nativeValue1.z;
vec4 nativeValue2=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue2.zw;
vec4 nativeValue3=((v3).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue3.xy;
vec4 nativeValue4=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue4.xy;
vec4 nativeValue5=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue5.xy;
vec4 nativeValue6=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue6.w;
vec4 nativeValue7=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue7.w;
vec4 nativeValue8=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue8.w;
vec4 nativeValue9=texture(C_t2_s2,((v0).xyxx).xy).xyzw;r1.x=nativeValue9.x;
vec4 nativeValue10=log2((r1).xxxx);r1.x=nativeValue10.x;
vec4 nativeValue11=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue11.x;
vec4 nativeValue12=exp2((r1).xxxx);r1.x=nativeValue12.x;
vec4 nativeValue13=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3d4a57a7u,0x3d4a57a7u,0x3d4a57a7u,0x3d4a57a7u)),(v0).wwww);r1.y=nativeValue13.y;
vec4 nativeValue14=((r0).wwww)+(-((r1).yyyy));r0.w=nativeValue14.w;
vec4 nativeValue15=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3d7837b5u,0x3d7837b5u,0x3d7837b5u,0x3d7837b5u)));r1.y=nativeValue15.y;
vec4 nativeValue16=sourceSat(((r1).xxxx)*((v1).wwww));r1.x=nativeValue16.x;
vec4 nativeValue17=sourceSat(((r0).wwww)/((r1).yyyy));r0.w=nativeValue17.w;
vec4 nativeValue18=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f943958u,0x00000000u,0x00000000u)));r0.xy=nativeValue18.xy;
vec4 nativeValue19=texture(C_t1_s3,((r0).zyzz).xy).wxyz;r0.yzw=nativeValue19.yzw;
vec4 nativeValue20=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue20.x;
vec4 nativeValue21=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue21.yzw;
vec4 nativeValue22=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue22.yzw;
vec4 nativeValue23=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue23.yzw;
vec4 nativeValue24=((r1).xxxx)*((r0).yyzw);r1.yzw=nativeValue24.yzw;
vec4 nativeValue25=((r0).yyzw)*((C_cb0[11]).xxyz);r0.yzw=nativeValue25.yzw;
vec4 nativeValue26=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue26.yzw;
vec4 nativeValue27=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue27.yzw;
vec4 nativeValue28=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue28.yzw;
vec4 nativeValue29=((r0).yyzw)+((r0).yyzw);r0.yzw=nativeValue29.yzw;
vec4 nativeValue30=sourceSat(((r1).xxxx)*((v0).zzzz));r1.x=nativeValue30.x;
vec4 nativeValue31=uintBitsToFloat(uvec4(lessThan((r1).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.yzw=nativeValue31.yzw;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).yyyy)));r1.y=nativeValue32.y;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r1).yyyy)));r1.y=nativeValue33.y;
if(floatBitsToUint((r1).yyyy).x!=0u)discard;
vec4 nativeValue34=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.y=nativeValue34.y;
vec4 nativeValue35=sqrt((r1).yyyy);r1.y=nativeValue35.y;
vec4 nativeValue36=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue36.y;
vec4 nativeValue37=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue37.y;
vec4 nativeValue38=sqrt((r1).yyyy);r2.z=nativeValue38.z;
vec4 nativeValue39=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue39.y;
vec4 nativeValue40=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r1.z=nativeValue40.z;
vec4 nativeValue41=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue41.z;
vec4 nativeValue42=fma((r1).yyyy,(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue42.y;
vec4 nativeValue43=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue43.x;
vec4 nativeValue44=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue44.x;
vec4 nativeValue45=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue46.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
