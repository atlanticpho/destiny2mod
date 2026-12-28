#version 430
uniform vec4 C_cb0[98];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s2;
uniform sampler2D C_t1_s3;
uniform sampler2D C_t2_s2;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;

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
vec4 nativeValue0=fma((v0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(0x3f0fdf3bu,0x3f0fdf3bu,0x3f0fdf3bu,0x3f0fdf3bu));r0.y=nativeValue2.y;
vec4 nativeValue3=texture(C_t1_s3,((r0).xyxx).xy).xyzw;r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=sourceMax((v4).wwww,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue4.w;
vec4 nativeValue5=log2((r0).wwww);r0.w=nativeValue5.w;
vec4 nativeValue6=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue6.w;
vec4 nativeValue7=exp2((r0).wwww);r0.w=nativeValue7.w;
vec4 nativeValue8=(-((r0).wwww))+((r0).xyzx);r0.xyz=nativeValue8.xyz;
vec4 nativeValue9=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue9.w;
vec4 nativeValue10=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue10.w;
vec4 nativeValue11=((r0).xyzx)/((r0).wwww);r0.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceMax((r0).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyz=nativeValue12.xyz;
vec4 nativeValue13=fma((v0).xyxx,uintBitsToFloat(uvec4(0x3f400000u,0x3f800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbe78d4feu,0x00000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue13.xy;
vec4 nativeValue14=texture(C_t2_s2,((r1).xyxx).xy).yzwx;r0.w=nativeValue14.w;
vec4 nativeValue15=log2((r0).wwww);r0.w=nativeValue15.w;
vec4 nativeValue16=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue16.w;
vec4 nativeValue17=exp2((r0).wwww);r0.w=nativeValue17.w;
vec4 nativeValue18=sourceSat(((r0).wwww)*((v1).wwww));r0.w=nativeValue18.w;
vec4 nativeValue19=((r0).wwww)*((r0).xyzx);r1.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r0).xyzx)*(uintBitsToFloat(uvec4(0x437a0000u,0x428fb872u,0x41946d91u,0x00000000u)));r2.xyz=nativeValue20.xyz;
vec4 nativeValue21=sourceSat(((r0).wwww)*((v0).zzzz));r2.w=nativeValue21.w;
vec4 nativeValue22=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r0.xyz=nativeValue22.xyz;
vec4 nativeValue23=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue23.x;
vec4 nativeValue24=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue24.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue25=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue25.x;
vec4 nativeValue26=inversesqrt((r0).xxxx);r0.x=nativeValue26.x;
vec4 nativeValue27=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue27.xyz;
vec4 nativeValue28=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue28.w;
vec4 nativeValue29=inversesqrt((r0).wwww);r0.w=nativeValue29.w;
vec4 nativeValue30=((r0).wwww)*((v2).xyzx);r1.xyz=nativeValue30.xyz;
vec4 nativeValue31=vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue31.x;
vec4 nativeValue32=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue32.x;
vec4 nativeValue33=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue33.x;
vec4 nativeValue34=fma(-((r0).xxxx),(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue34.x;
vec4 nativeValue35=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0xc080d9b6u,0xc080d9b6u,0xc080d9b6u,0xc080d9b6u)),uintBitsToFloat(uvec4(0x404ac8e7u,0x404ac8e7u,0x404ac8e7u,0x404ac8e7u))));r0.x=nativeValue35.x;
vec4 nativeValue36=(-((r0).xxxx))+((C_cb0[97]).xyzw);r0.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=((r0).xyzw)*((r2).xyzw);r0.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r0).xyzx)*((C_cb8[7]).xyzx);r0.xyz=nativeValue40.xyz;
vec4 nativeValue41=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue41.x;
vec4 nativeValue42=sqrt((r1).xxxx);r1.x=nativeValue42.x;
vec4 nativeValue43=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue43.x;
vec4 nativeValue44=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue44.x;
vec4 nativeValue45=sqrt((r1).xxxx);r1.z=nativeValue45.z;
vec4 nativeValue46=((v5).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue46.xy;
vec4 nativeValue47=textureLod(C_t21_s1,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue47.z;
vec4 nativeValue48=textureLod(C_t20_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).wxyz;r1.x=nativeValue48.x;
vec4 nativeValue49=((r1).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue49.x;
vec4 nativeValue50=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue50.x;
vec4 nativeValue51=((r0).wwww)*((r1).xxxx);r0.w=nativeValue51.w;
vec4 nativeValue52=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue53.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD5).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
