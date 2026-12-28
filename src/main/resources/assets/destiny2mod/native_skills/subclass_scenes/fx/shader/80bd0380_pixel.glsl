#version 430
uniform vec4 C_cb0[111];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t2_s1;
uniform sampler2D C_t1_s1;
uniform sampler3D C_t21_s3;
uniform sampler2D C_t20_s3;
uniform sampler2D C_t11_s2;
uniform sampler2D C_t13_s2;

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
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(C_cb0[98]).xxxx,(v0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xxxy,(C_cb0[10]).xxxy,(C_cb0[10]).zzzw);r0.zw=nativeValue4.zw;
vec4 nativeValue5=texture(C_t2_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=sourceSat((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=texture(C_t1_s1,((r0).zwzz).xy).yxzw;r0.y=nativeValue7.y;
vec4 nativeValue8=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu)),uintBitsToFloat(uvec4(0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu))));r0.y=nativeValue8.y;
vec4 nativeValue9=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue9.x;
vec4 nativeValue10=((v0).xxyx)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue10.yz;
vec4 nativeValue11=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.y=nativeValue11.y;
vec4 nativeValue12=sqrt((r0).yyyy);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x40bc3c3cu,0x40bc3c3cu,0x40bc3c3cu,0x40bc3c3cu)),uintBitsToFloat(uvec4(0xbf49c9c5u,0xbf49c9c5u,0xbf49c9c5u,0xbf49c9c5u))));r0.y=nativeValue13.y;
vec4 nativeValue14=log2((r0).yyyy);r0.y=nativeValue14.y;
vec4 nativeValue15=((r0).yyyy)*((C_cb0[106]).xxxx);r0.y=nativeValue15.y;
vec4 nativeValue16=exp2((r0).yyyy);r0.y=nativeValue16.y;
vec4 nativeValue17=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue17.x;
vec4 nativeValue18=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue18.x;
vec4 nativeValue19=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue19.y;
vec4 nativeValue20=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue20.x;
vec4 nativeValue21=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue21.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue22=((C_cb13[1]).xxxx)*((C_cb13[1]).wwww);r0.y=nativeValue22.y;
vec4 nativeValue23=((r0).yyyy)*((C_cb8[7]).xxyz);r0.yzw=nativeValue23.yzw;
vec4 nativeValue24=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue24.x;
vec4 nativeValue25=sqrt((r1).xxxx);r1.x=nativeValue25.x;
vec4 nativeValue26=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue26.y;
vec4 nativeValue27=sourceSat(fma((r1).xxxx,(C_cb0[110]).xxxx,(C_cb0[110]).yyyy));r1.x=nativeValue27.x;
vec4 nativeValue28=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue28.y;
vec4 nativeValue29=sqrt((r1).yyyy);r2.z=nativeValue29.z;
vec4 nativeValue30=((v3).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue30.xy;
vec4 nativeValue31=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue31.y;
vec4 nativeValue32=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=((r0).yyzw)*((r3).wwww);r0.yzw=nativeValue35.yzw;
vec4 nativeValue36=fma((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3fc00000u,0x3edcc132u,0x3de3fc40u)),(r3).xxyz);r0.yzw=nativeValue36.yzw;
vec4 nativeValue37=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=fma((r1).xxxx,(r3).xyzw,(r2).xyzw);r1.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue44.xyz;
vec4 nativeValue45=(r0).xxxx;o0.w=nativeValue45.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
